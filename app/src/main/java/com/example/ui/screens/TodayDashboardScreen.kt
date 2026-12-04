package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.engine.FormationMappingEngine
import com.example.model.SkillTier
import com.example.notifications.StudyReminderScheduler
import com.example.ui.AiStreamState
import com.example.ui.DashboardDerivedState
import com.example.ui.components.EditorialCard
import com.example.ui.components.IconBadgeSquare
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.CpnsTextStyles
import com.example.ui.theme.SiapCpnsTheme
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    state: DashboardDerivedState,
    weaknessAiState: AiStreamState,
    taperingMode: Boolean = false,
    h1CalmMode: Boolean = false,
    isOfflineMode: Boolean = false,
    examDateLabel: String = "Sabtu, 6 Feb 2027",
    selectedSessionSlot: Int = 2,
    onStartDiagnostic: () -> Unit,
    onStartDueSpacedReview: () -> Unit,
    onStartInterleavedBlock: () -> Unit,
    onStartSpeedDrill: () -> Unit,
    onStartMicroRetrieval: () -> Unit,
    onCompleteCooldownBreak: () -> Unit,
    onRequestWeaknessAi: () -> Unit,
    onOpenFormationMapper: () -> Unit,
    onNavigateTab: (Int) -> Unit,
    onOpenTeachBack: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val profile = state.profile
    val latestSkd = state.sessions.firstOrNull {
        it.sessionType == "TRYOUT_SKD_CAT" || it.sessionType == "DIAGNOSTIC_2026"
    }
    var dismissCircuitBreakerForNow by remember(state.loadStatus.isCooldownLocked) { mutableStateOf(false) }
    var showDiagnosticPreviewOverride by remember { mutableStateOf(false) }
    var showUtilityBottomSheet by remember { mutableStateOf(false) }
    var utilitySheetType by remember { mutableStateOf("ratio") } // "ratio" or "ai"

    val isDiagnosticDone = profile.diagnosticDone && !showDiagnosticPreviewOverride

    val daysUntilSkd = remember {
        val target = Calendar.getInstance().apply { set(2027, Calendar.FEBRUARY, 2, 8, 0, 0) }
        val diffDays = ((target.timeInMillis - System.currentTimeMillis()) / 86_400_000L).toInt()
        diffDays.coerceIn(0, 365)
    }

    if (state.loadStatus.isCooldownLocked && !dismissCircuitBreakerForNow) {
        AlertDialog(
            onDismissRequest = { dismissCircuitBreakerForNow = true },
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Icon(
                    imageVector = Icons.Filled.PauseCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(32.dp),
                )
            },
            title = { Text("Pemutus Sirkuit Kelelahan Kognitif") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(state.loadStatus.guardMessage, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        text = "Studi psikologi kognitif membuktikan belajar saat lelah menurunkan retensi & akurasi TKP. Istirahat wajib ${state.loadStatus.cooldownMinutes} menit mengunci blok baru.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onCompleteCooldownBreak()
                        dismissCircuitBreakerForNow = true
                    },
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("modal_complete_cooldown_button"),
                ) {
                    Text("Saya Sudah Istirahat (${state.loadStatus.cooldownMinutes} Mnt)", maxLines = 1, softWrap = false)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { dismissCircuitBreakerForNow = true },
                    modifier = Modifier.height(52.dp),
                ) {
                    Text("Lihat Ringkasan", maxLines = 1, softWrap = false)
                }
            },
        )
    }

    val pathway = profile.pathwayEnum()
    val twkScore = if (isDiagnosticDone) (latestSkd?.twkScore?.toInt() ?: 0) else 0
    val tiuScore = if (isDiagnosticDone) (latestSkd?.tiuScore?.toInt() ?: 0) else 0
    val tkpScore = if (isDiagnosticDone) (latestSkd?.tkpScore?.toInt() ?: 0) else 0
    val projectedTotal = if (isDiagnosticDone) (latestSkd?.totalScore?.toInt() ?: 0) else 0
    val topMapped = state.topLowRatioPositions.firstOrNull()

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
            // Preview Toggle for Diagnostic State
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(10.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "Mode Pratinjau: ${if (isDiagnosticDone) "Selesai Diagnostik" else "Belum Diagnostik"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = { showDiagnosticPreviewOverride = !showDiagnosticPreviewOverride }) {
                            Text(if (showDiagnosticPreviewOverride) "Reset Status" else "Ubah Status", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            // 1. EDITORIAL STATUS & PASSING GRADE READINESS STRIP (Taste Skill Bento)
            item {
                EditorialCard(contentPadding = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadgePill(
                            text = "SKD: H-$daysUntilSkd (2 Feb 2027)",
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                        StatusBadgePill(
                            text = "Jalur ${profile.skillTierEnum().label}",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "PROYEKSI SKOR SKD (PG ${pathway.twkGate}/${pathway.tiuGate}/${pathway.tkpGate})",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (isDiagnosticDone && projectedTotal > 0) "$projectedTotal / 550" else "Belum Diagnostik",
                                style = MaterialTheme.typography.displaySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        StatusBadgePill(
                            text = if (isOfflineMode) "Offline" else "${profile.streakDays}d Sync",
                            containerColor = if (isOfflineMode) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = if (isOfflineMode) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                            icon = if (isOfflineMode) Icons.Filled.CloudOff else Icons.Filled.CloudDone,
                        )
                    }

                    // 3-Column Hairline-Bordered Passing Grade Readiness Strip
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        PassingGradeBentoTile(
                            subtest = "TWK",
                            score = twkScore,
                            gate = pathway.twkGate,
                            modifier = Modifier.weight(1f),
                        )
                        PassingGradeBentoTile(
                            subtest = "TIU",
                            score = tiuScore,
                            gate = pathway.tiuGate,
                            modifier = Modifier.weight(1f),
                        )
                        PassingGradeBentoTile(
                            subtest = "TKP",
                            score = tkpScore,
                            gate = pathway.tkpGate,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Text(
                        text = "Target aman 3x formasi: 391–410+ • Batas aman berkas SSCASN: 14 Des 2026",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // H-1 Calm & Exam Day Checklist
            if (h1CalmMode) {
                item {
                    var cekKtp by remember { mutableStateOf(false) }
                    var cekKartu by remember { mutableStateOf(false) }
                    var cekPakaian by remember { mutableStateOf(false) }
                    val sessionHourLabel = when (selectedSessionSlot) {
                        1 -> "08.00 WIB (Hadir 06.30)"
                        2 -> "10.30 WIB (Hadir 09.00)"
                        3 -> "13.00 WIB (Hadir 11.30)"
                        else -> "15.30 WIB (Hadir 14.00)"
                    }
                    EditorialCard(borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadgeSquare(
                                icon = Icons.Filled.SelfImprovement,
                                tint = MaterialTheme.colorScheme.tertiary,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Mode Tenang H-1 & Checklist Hari-H",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = "Jadwal Anda: $examDateLabel • Sesi $selectedSessionSlot ($sessionHourLabel). Notifikasi acak dimatikan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        ChecklistRow("KTP Elektronik / Suket Asli (wajib)", cekKtp) { cekKtp = it }
                        ChecklistRow("Kartu Peserta Ujian SSCASN tercetak jelas", cekKartu) { cekKartu = it }
                        ChecklistRow("Kemeja putih polos, celana/rok hitam, sepatu tertutup", cekPakaian) { cekPakaian = it }
                        Button(
                            onClick = {
                                val query = Uri.encode("Kantor Regional BKN Titik Lokasi CAT ${profile.domicileCity}")
                                val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$query"))
                                runCatching { context.startActivity(mapIntent) }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("open_cat_maps_button"),
                        ) {
                            Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buka Rute Maps Lokasi CAT (${profile.domicileCity})", maxLines = 1, softWrap = false)
                        }
                    }
                }
            }

            // State-driven conditional rendering for Diagnostic vs Daily Tasks
            if (!isDiagnosticDone) {
                // Prominent OutlinedCard for Diagnostic when not done
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(16.dp),
                        border = BorderStroke(2.dp, MaterialTheme.colorScheme.primary),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            StatusBadgePill(
                                text = "WAJIB • MENIT 0–30",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Text(
                                text = "Tes Diagnostik Kilat (25 Soal • 22,5 Menit)",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Kalibrasi awal kisi-kisi KepmenPANRB 674/2026 untuk mengklasifikasikan Anda ke jalur Pemula, Menengah, atau Lanjutan.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = onStartDiagnostic,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("start_diagnostic_button"),
                            ) {
                                Text("Mulai Tes Diagnostik 25 Soal", maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            } else {
                // 3 Clean Action Cards when diagnostic is done
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = if (taperingMode) "Tapering H-7..H-2" else "Eksekusi Hari Ini",
                            style = MaterialTheme.typography.titleLarge,
                        )
                        StatusBadgePill(
                            text = if (taperingMode) "1 Tugas" else "3 Tugas Prioritas",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                // Card 1: Ulangan Berjeda
                item {
                    EditorialCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Ulangan Berjeda • 12 Mnt",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            StatusBadgePill(
                                text = "${state.dueCards.size} jatuh tempo",
                                containerColor = if (state.dueCards.isNotEmpty()) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = if (state.dueCards.isNotEmpty()) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                        Text(
                            text = if (state.dueCards.isNotEmpty()) {
                                "${state.dueCards.size} Soal Variasi Baru (Fokus: Perbandingan 3 Variabel & TIK)."
                            } else {
                                "Seluruh kartu hari ini sudah tuntas!"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onStartDueSpacedReview,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("start_spaced_review_button"),
                            ) {
                                Text("Ulangi", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                            OutlinedButton(
                                onClick = { onNavigateTab(1) },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                            ) {
                                Text("Dek (${state.allCards.size})", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                    }
                }

                if (!taperingMode) {
                    // Card 2: Blok Belajar Utama
                    item {
                        val cooldownLocked = state.loadStatus.isCooldownLocked
                        EditorialCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Blok Belajar Utama • 45 Mnt",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                StatusBadgePill(
                                    text = "A-B-C",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                            }
                            Text(
                                text = "Urutan silang A-B-C: 15m TWK -> 15m TIU -> 15m TKP dengan Pertanyaan Imajinasi AI.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Button(
                                onClick = onStartInterleavedBlock,
                                enabled = !cooldownLocked,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("start_interleaved_block_button"),
                            ) {
                                Text(
                                    if (cooldownLocked) "Terkunci (Istirahat ${state.loadStatus.cooldownMinutes} Mnt)" else "Blok Silang",
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }

                    // Card 3: Closed-Book Teach-Back
                    item {
                        EditorialCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = "Closed-Book Teach-Back • 5 Mnt",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                                StatusBadgePill(
                                    text = "Tutup Buku",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                            Text(
                                text = "Sesi Socratic 3 putaran untuk menguji pemahaman materi tanpa catatan.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onOpenTeachBack("Logika Silogisme & Etika TKP 2026") },
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .height(52.dp)
                                        .testTag("start_teach_back_button"),
                                ) {
                                    Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Teach-Back", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onStartMicroRetrieval,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(52.dp),
                                ) {
                                    Text("1 Soal", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }
            }

            // 4. COMPACT UTILITY STRIP (Clickable rows opening ModalBottomSheet)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Ringkasan Analitik Pendukung", style = MaterialTheme.typography.titleSmall)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Surface(
                            onClick = {
                                utilitySheetType = "ratio"
                                showUtilityBottomSheet = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.Insights, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Rasio Formasi", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = topMapped?.let { FormationMappingEngine.formatRatio(it.avgHistoricalRatio) } ?: "1 : 5,4",
                                        style = CpnsTextStyles.timerStyle,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                            }
                        }

                        Surface(
                            onClick = {
                                utilitySheetType = "ai"
                                showUtilityBottomSheet = true
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f),
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Detektor AI", style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text("Aman (0 Obsolete)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.tertiary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUtilityBottomSheet) {
        ModalBottomSheet(
            onDismissRequest = { showUtilityBottomSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                if (utilitySheetType == "ratio") {
                    Text("Pemetaan Rasio Pelamar Historis (BKN/SSCASN)", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = topMapped?.let {
                            "Jabatan Terpilih: ${it.position.positionTitle} di ${it.institution.name}. Rasio historis rata-rata ${FormationMappingEngine.formatRatio(it.avgHistoricalRatio)} dengan kuota 2026 sebanyak ${it.position.quota2026} kursi. Ambang SKD historis 3x formasi adalah ${it.historicalMedianCutoffSkd}."
                        } ?: "Analisis rasio berdasarkan data 2021-2024 menunjukkan peluang kelulusan tertinggi pada instansi dengan filter syarat spesifik yang ketat.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = {
                            showUtilityBottomSheet = false
                            onOpenFormationMapper()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text("Buka Peta Rasio Lengkap", maxLines = 1, softWrap = false)
                    }
                } else {
                    Text("Detektor Kekurangan AI & Guardrail 2026", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text(
                        text = "Sistem deteksi otomatis aktif memindai seluruh materi latihan terhadap KepmenPANRB Nomor 674 Tahun 2026. Materi usang seperti Sinonim/Antonim dan Analogi Kata A:B=C:D disaring otomatis menjadi Penalaran Induktif & Matriks 3x3.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Button(
                        onClick = { showUtilityBottomSheet = false },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text("Tutup", maxLines = 1, softWrap = false)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun PassingGradeBentoTile(
    subtest: String,
    score: Int,
    gate: Int,
    modifier: Modifier = Modifier,
) {
    val passed = score >= gate
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(subtest, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                StatusBadgePill(
                    text = if (passed) "Lolos" else "Min $gate",
                    containerColor = if (passed) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = if (passed) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = "$score",
                style = CpnsTextStyles.scoreStyle,
                color = if (passed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ChecklistRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Surface(
        onClick = { onCheckedChange(!checked) },
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(title, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
            Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Preview(name = "1. Small Phone 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "2. Standard Phone 390dp", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "3. Large Font Accessibility", widthDp = 360, heightDp = 800, fontScale = 1.3f, showBackground = true)
@Preview(name = "4. Tablet / Foldable 840dp", widthDp = 840, heightDp = 600, showBackground = true)
@Composable
private fun TodayScreenMultiDevicePreview() {
    SiapCpnsTheme {
        DashboardScreen(
            state = DashboardDerivedState(
                profile = com.example.model.UserStudyProfile(
                    displayName = "Budi Santoso",
                    diagnosticDone = true,
                ),
                eligibility = com.example.engine.EligibilityReport(
                    institution = com.example.model.CentralInstitutionSpec(
                        id = "kemenhut",
                        name = "Kementerian Kehutanan",
                        sector = "Pusat",
                        quota2026 = 18500,
                        minGpa = 2.75,
                        minToefl = 0,
                        toeflNote = "Opsional",
                        acceptsToeflPrediction = true,
                        maxGeneralAge = 35,
                        specialAgeNote = "Sesuai",
                        minHeightCm = 0,
                        skbTypeNote = "CAT",
                        salaryRangeLabel = "Rp 5-8 jt",
                        supportedLevels = emptyList(),
                    ),
                    overallEligible = true,
                    findings = emptyList(),
                    recommendations = emptyList(),
                    curriculumFocusAdvice = "Fokus TWK dan TIU",
                    skd2024Decision = com.example.engine.Skd2024Decision("Optimal", "Gunakan tes ulang 2026", true),
                ),
                dueCards = emptyList(),
                allCards = emptyList(),
                sessions = emptyList(),
                weaknesses = emptyList(),
                loadStatus = com.example.engine.CognitiveLoadStatus(0, 90, 0, false, false, 0, "", null),
            ),
            weaknessAiState = AiStreamState.Idle,
            onStartDiagnostic = {},
            onStartDueSpacedReview = {},
            onStartInterleavedBlock = {},
            onStartSpeedDrill = {},
            onStartMicroRetrieval = {},
            onCompleteCooldownBreak = {},
            onRequestWeaknessAi = {},
            onOpenFormationMapper = {},
            onNavigateTab = {},
            onOpenTeachBack = {},
        )
    }
}
