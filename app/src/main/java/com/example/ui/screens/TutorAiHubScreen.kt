package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import com.example.ui.components.AiResponseBox
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NewReleases
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Transform
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.engine.Cpns2026Catalog
import com.example.model.AuditStatus2026
import com.example.model.CpnsQuestion
import com.example.ui.AiStreamState
import com.example.ui.DashboardDerivedState
import com.example.ui.components.AccordionHeader
import com.example.ui.components.EditorialCard
import com.example.ui.components.IconBadgeSquare
import com.example.ui.components.StatusBadgePill

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TutorAiHubScreen(
    state: DashboardDerivedState,
    bridgingAiState: AiStreamState,
    bridgingEvalAiState: AiStreamState,
    auditAiState: AiStreamState,
    auditObsoleteDetected: Boolean,
    transferQuestion: CpnsQuestion?,
    transferLoading: Boolean,
    transferError: String?,
    onOpenTeachBack: (String) -> Unit,
    onAuditPastedQuestion: (String) -> Unit,
    onAuditImageQuestion: (Bitmap, String) -> Unit,
    onConvertAuditedTo2026: (String, String) -> Unit,
    onLaunchConvertedQuestion: (CpnsQuestion) -> Unit,
    onGenerateBridgingScenario: (String) -> Unit,
    onEvaluateBridgingAnswer: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    var pastedQuestionText by remember {
        mutableStateOf("Matahari : Terang = Api : ... (A. Panas B. Dingin C. Abu D. Asap E. Kayu)")
    }
    var scannedPreviewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var scannerInfoExpanded by remember { mutableStateOf(false) }
    var showKisiKisi by remember { mutableStateOf(false) }

    var selectedBridgingTopic by remember {
        mutableStateOf("Integritas, Pasal 33, dan Anti Radikalisme (Ikatan Dinas 5 Tahun)")
    }
    var bridgingAnswerText by remember { mutableStateOf("") }
    val bridgingTopics = listOf(
        "Integritas, Pasal 33, dan Anti Radikalisme (Ikatan Dinas 5 Tahun)",
        "TKP Adaptasi TIK Etis dan Kebocoran Data Layanan Publik",
        "TIU Penalaran Induktif dan Pemetaan Kertas Buram",
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            scannedPreviewBitmap = bitmap
            onAuditImageQuestion(bitmap, pastedQuestionText)
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val decoded = runCatching {
                val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
                } else {
                    @Suppress("DEPRECATION")
                    BitmapFactory.decodeStream(context.contentResolver.openInputStream(uri))
                }
                val maxSide = 1024
                if (bmp.width > maxSide || bmp.height > maxSide) {
                    val scale = maxSide.toFloat() / maxOf(bmp.width, bmp.height)
                    Bitmap.createScaledBitmap(bmp, (bmp.width * scale).toInt(), (bmp.height * scale).toInt(), true)
                } else {
                    bmp
                }
            }.getOrNull()
            if (decoded != null) {
                scannedPreviewBitmap = decoded
                onAuditImageQuestion(decoded, pastedQuestionText)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. CLOSED-BOOK TEACH-BACK AI
            item {
                EditorialCard {
                    Image(
                        painter = painterResource(id = R.drawable.img_ai_teachback_1796389218608),
                        contentDescription = "Ilustrasi Teach-Back AI",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(14.dp)),
                        contentScale = ContentScale.Crop,
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadgeSquare(
                            icon = Icons.Filled.RecordVoiceOver,
                            tint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Sesi Teach-Back AI (Tutup Buku)", style = MaterialTheme.typography.titleLarge)
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSecondaryContainer, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Catatan materi disembunyikan, 3 putaran. Skor di bawah 75 diulang besok.",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onOpenTeachBack("Mengapa Opsi TKP Bernilai 5 vs 3 (Adaptasi TIK Etis)") },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("start_teachback_tkp_button"),
                        ) {
                            Text("Teach-Back TKP")
                        }
                        OutlinedButton(
                            onClick = { onOpenTeachBack("Logika Silogisme dan Perbandingan 3 Variabel P, Q, R") },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Text("Teach-Back TIU")
                        }
                    }
                }
            }

            // 2. PEMINDAI FOTO & TEKS SOAL (FILTER MATERI USANG + KONVERSI 1-KETUK)
            item {
                EditorialCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadgeSquare(
                            icon = Icons.Filled.DocumentScanner,
                            tint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Pemindai Foto dan Teks Soal",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    AccordionHeader(
                        title = "Cara kerja pemindai",
                        subtitle = "Pilih sumber soal, audit, lalu konversi bila materi usang",
                        expanded = scannerInfoExpanded,
                        onToggle = { scannerInfoExpanded = !scannerInfoExpanded },
                        icon = Icons.Filled.DocumentScanner,
                    )
                    if (scannerInfoExpanded) {
                        Text(
                            text = "Pindai soal dari buku lama, foto, atau teks untuk membedah logika pengecoh dan mendeteksi materi usang seperti sinonim, antonim, analogi kata, dan ketidaksamaan gambar.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    Text("1. Sumber soal", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { cameraLauncher.launch(null) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("scan_camera_button"),
                        ) {
                            Icon(Icons.Filled.CameraAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Foto Soal")
                        }
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("scan_gallery_button"),
                        ) {
                            Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pilih Galeri")
                        }
                    }

                    val previewBmp = scannedPreviewBitmap
                    if (previewBmp != null) {
                        Image(
                            bitmap = previewBmp.asImageBitmap(),
                            contentDescription = "Pratinjau Foto Soal",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop,
                        )
                    }

                    OutlinedTextField(
                        value = pastedQuestionText,
                        onValueChange = { pastedQuestionText = it },
                        label = { Text("Atau tempel butir soal / pertanyaan bedah logika") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                    Text("2. Audit soal", style = MaterialTheme.typography.labelLarge)
                    Button(
                        onClick = { onAuditPastedQuestion(pastedQuestionText) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("audit_question_button"),
                    ) {
                        Text("Audit dan Bedah Logika Soal")
                    }

                    AnimatedVisibility(visible = auditObsoleteDetected, enter = fadeIn() + expandVertically()) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "[MATERI USANG — DIHAPUS DI KEPMENPANRB 674/2026]",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                                Text("3. Konversi ke pola 2026", style = MaterialTheme.typography.labelLarge)
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = { onConvertAuditedTo2026(pastedQuestionText, "Penalaran Induktif 2026") },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("convert_induktif_button"),
                                    ) {
                                        Icon(Icons.Filled.Transform, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Konversi Induktif")
                                    }
                                    OutlinedButton(
                                        onClick = { onConvertAuditedTo2026(pastedQuestionText, "Penalaran Matriks 3x3 / 3-Data") },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("convert_matriks_button"),
                                    ) {
                                        Text("Matriks 3x3")
                                    }
                                }
                            }
                        }
                    }

                    AiResponseBox(state = auditAiState)

                    if (transferLoading || transferError != null || transferQuestion != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                if (transferLoading) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Mengonversi ke pola resmi 2026…", style = MaterialTheme.typography.bodySmall)
                                    }
                                } else if (transferError != null) {
                                    Text(transferError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                                } else if (transferQuestion != null) {
                                    Text("Hasil Konversi 2026 Siap: ${transferQuestion.topicLabel}", style = MaterialTheme.typography.labelLarge)
                                    Text(transferQuestion.prompt.take(110) + "…", style = MaterialTheme.typography.bodySmall)
                                    Button(
                                        onClick = { onLaunchConvertedQuestion(transferQuestion) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp),
                                    ) {
                                        Text("Kerjakan Soal Hasil Konversi")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. PENGHUBUNG KONSEP & IMAJINASI AI
            item {
                EditorialCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadgeSquare(
                            icon = Icons.Filled.Lightbulb,
                            tint = MaterialTheme.colorScheme.secondary,
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Penghubung Konsep dan Imajinasi ASN", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Latih menghubungkan konsep dengan kasus nyata dan gambaran visual untuk target ${state.eligibility.institution.name}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text("1. Pilih topik", style = MaterialTheme.typography.labelLarge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        bridgingTopics.forEach { topic ->
                            FilterChip(
                                selected = selectedBridgingTopic == topic,
                                onClick = { selectedBridgingTopic = topic },
                                label = { Text(topic.take(36) + if (topic.length > 36) "…" else "") },
                            )
                        }
                    }
                    Text("2. Buat skenario", style = MaterialTheme.typography.labelLarge)
                    Button(
                        onClick = { onGenerateBridgingScenario(selectedBridgingTopic) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("generate_bridging_button"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buat Skenario Imajinatif AI")
                    }
                    AiResponseBox(state = bridgingAiState)
                    val generatedScenario = (bridgingAiState as? AiStreamState.Success)?.text
                    if (!generatedScenario.isNullOrBlank()) {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        Text("3. Jawab dan evaluasi", style = MaterialTheme.typography.labelLarge)
                        OutlinedTextField(
                            value = bridgingAnswerText,
                            onValueChange = { bridgingAnswerText = it },
                            label = { Text("Tulis jawaban 2–3 kalimat untuk skenario di atas") },
                            minLines = 2,
                            maxLines = 4,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("bridging_answer_input"),
                        )
                        OutlinedButton(
                            onClick = { onEvaluateBridgingAnswer(generatedScenario, bridgingAnswerText) },
                            enabled = bridgingAnswerText.isNotBlank() && bridgingEvalAiState !is AiStreamState.Loading,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("evaluate_bridging_button"),
                        ) {
                            Text("Evaluasi Jawaban AI (3 rubrik, maks. 80 kata)")
                        }
                        AiResponseBox(state = bridgingEvalAiState)
                    }
                }
            }

            // 4. PETA KISI-KISI RESMI VS MATERI USANG
            item {
                AccordionHeader(
                    title = "Peta Kisi-Kisi KepmenPANRB 674/2026",
                    subtitle = "Lihat materi resmi 2026 dan daftar materi usang",
                    expanded = showKisiKisi,
                    onToggle = { showKisiKisi = !showKisiKisi },
                    icon = Icons.Filled.Lightbulb,
                )
            }
            if (showKisiKisi) {
            items(Cpns2026Catalog.kisiKisiAudit2026, key = { it.id }) { audit ->
                val isObsolete = audit.status == AuditStatus2026.USANG
                EditorialCard(
                    borderColor = if (isObsolete) {
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.4f)
                    },
                    contentPadding = 16.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (isObsolete) Icons.Filled.Block else Icons.Filled.NewReleases,
                                contentDescription = null,
                                tint = if (isObsolete) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(audit.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadgePill(
                            text = audit.status.name,
                            containerColor = if (isObsolete) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = if (isObsolete) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                    Text(audit.policyBasis, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text(audit.guidance, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            }
        }
    }
}
