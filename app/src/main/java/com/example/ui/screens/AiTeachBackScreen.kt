package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.ui.AiStreamState
import com.example.ui.TeachBackMessage
import com.example.ui.components.AiResponseBox
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.CpnsTextStyles
import com.example.ui.theme.SiapCpnsTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TeachBackSessionScreen(
    topicTitle: String,
    turnNumber: Int,
    lastScore: Int?,
    messages: List<TeachBackMessage>,
    aiState: AiStreamState,
    onSelectTopic: (String) -> Unit,
    onSendExplanation: (String) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var inputText by remember { mutableStateOf("") }
    val presetTopics = listOf(
        "TKP Adaptasi TIK Etis: Mengapa Opsi C Skor 5 vs Opsi A",
        "TIU Perbandingan 3 Variabel (P, Q, R) & Penalaran Induktif",
        "TWK Empat Konsensus Kebangsaan & Integritas ASN",
        "TIU Penalaran Matriks 3x3 & Rotasi Figural",
    )

    val turnLabel = when {
        lastScore != null -> "Selesai • Skor Pemahaman: $lastScore/100"
        turnNumber == 1 -> "Putaran 1/3: Penjelasan Awal Tutup Buku"
        turnNumber == 2 -> "Putaran 2/3: Uji Kasus Ekstrem AI"
        else -> "Putaran 3/3: Penilaian Akhir (0–100)"
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column(modifier = Modifier.statusBarsPadding()) {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    title = {
                        Column {
                            Text(
                                text = "Tutor AI • Teach-Back Tutup Buku",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = turnLabel,
                                style = CpnsTextStyles.timerStyle,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                )
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Visual Lock Banner
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lock,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Mode Tutup Buku Aktif — Catatan Materi Disembunyikan",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                }

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    presetTopics.forEach { t ->
                        FilterChip(
                            selected = topicTitle == t,
                            onClick = { onSelectTopic(t) },
                            label = { Text(t.take(30) + if (t.length > 30) "…" else "") },
                        )
                    }
                }

                if (lastScore != null) {
                    val needsRepeat = lastScore < 75
                    Surface(
                        color = if (needsRepeat) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (needsRepeat) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f),
                        ),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Skor Pemahaman: $lastScore/100",
                                style = CpnsTextStyles.scoreStyle,
                                color = if (needsRepeat) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                            StatusBadgePill(
                                text = if (needsRepeat) "Antrean Ulang +1 Hari" else "Tuntas • Siap Lanjut",
                                containerColor = MaterialTheme.colorScheme.surface,
                                contentColor = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    messages.forEach { msg ->
                        Surface(
                            color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(12.dp),
                            border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Text(
                                    text = if (msg.isUser) "Penjelasan Anda" else "Penguji Kritis AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.primary,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = msg.text,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }

                    if (aiState is AiStreamState.Loading || aiState is AiStreamState.Streaming || aiState is AiStreamState.Error) {
                        AiResponseBox(state = aiState)
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .navigationBarsPadding(),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = inputText,
                        onValueChange = { inputText = it },
                        label = { Text("Tulis penjelasan tutup buku Anda…") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("teachback_input"),
                    )
                    Button(
                        onClick = {
                            val payload = inputText.trim()
                            if (payload.isNotEmpty()) {
                                inputText = ""
                                onSendExplanation(payload)
                            }
                        },
                        enabled = aiState !is AiStreamState.Loading,
                        modifier = Modifier
                            .height(52.dp)
                            .testTag("teachback_send_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim Penjelasan")
                    }
                }
            }
        }
    }
}

@Preview(name = "1. Small Phone 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "2. Standard Phone 390dp", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "3. Large Font Accessibility", widthDp = 360, heightDp = 800, fontScale = 1.3f, showBackground = true)
@Preview(name = "4. Tablet / Foldable 840dp", widthDp = 840, heightDp = 600, showBackground = true)
@Composable
private fun AiTeachBackMultiDevicePreview() {
    val sampleMessages = listOf(
        TeachBackMessage(
            isUser = false,
            text = "Putaran 1/3 — TKP Adaptasi TIK Etis: Jelaskan mengapa Opsi C (melapor ke tim keamanan siber internal & memutus akses darurat sesuai SOP) bernilai 5 poin dibandingkan Opsi A (menunggu arahan lisan atasan keesokan hari)?",
        ),
        TeachBackMessage(
            isUser = true,
            text = "Karena dalam TKP Adaptasi TIK Etis, kebocoran data publik butuh mitigasi langsung berbasis SOP resmi, bukan menunda sampai besok yang memperluas risiko.",
        ),
        TeachBackMessage(
            isUser = false,
            text = "Tepat! Putaran 2/3 (Uji Kasus Ekstrem): Bagaimana jika tim keamanan siber sedang cuti dan hanya ada prosedur darurat tertulis—apakah Anda tetap memutus akses atau mempublikasikan peringatan di media sosial?",
        ),
    )
    SiapCpnsTheme {
        TeachBackSessionScreen(
            topicTitle = "TKP Adaptasi TIK Etis: Mengapa Opsi C Skor 5 vs Opsi A",
            turnNumber = 3,
            lastScore = 82,
            messages = sampleMessages,
            aiState = AiStreamState.Idle,
            onSelectTopic = {},
            onSendExplanation = {},
            onBack = {},
        )
    }
}
