package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
                    Text("Saya Sudah Istirahat (${state.loadStatus.cooldownMinutes} Mnt)")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { dismissCircuitBreakerForNow = true },
                    modifier = Modifier.height(52.dp),
                ) {
                    Text("Lihat Ringkasan")
                }
            },
        )
    }

    val pathway = profile.pathwayEnum()
    val twkScore = latestSkd?.twkScore?.toInt() ?: 0
    val tiuScore = latestSkd?.tiuScore?.toInt() ?: 0
    val tkpScore = latestSkd?.tkpScore?.toInt() ?: 0
    val projectedTotal = latestSkd?.totalScore?.toInt() ?: 0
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
            // 1. EDITORIAL STATUS & PASSING GRADE READINESS STRIP (Taste Skill Bento)
            item {
                EditorialCard(contentPadding = 18.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StatusBadgePill(
                            text = "SKD 2026: H-$daysUntilSkd (2 Feb 2027)",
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
                                text = if (projectedTotal > 0) "$projectedTotal / 550" else "Belum Diagnostik",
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
                            Text("Buka Rute Maps Lokasi CAT (${profile.domicileCity})")
                        }
                    }
                }
            }

            // Diagnostic Prompt if not completed
            if (!profile.diagnosticDone || profile.skillTierEnum() == SkillTier.BELUM_DIAGNOSTIK) {
                item {
                    EditorialCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f),
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f),
                    ) {
                        Text(
                            text = "Tes Diagnostik Kilat Kisi-Kisi 2026 (22,5 Menit)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "25 soal kalibrasi (5 TWK, 12 TIU, 8 TKP • 54 dtk/soal) untuk mengunci jalur Pemula, Menengah, atau Lanjutan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onStartDiagnostic,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("start_diagnostic_button"),
                        ) {
                            Text("Mulai Tes Diagnostik 25 Soal")
                        }
                    }
                }
            }

            // 2. PEMETAAN FORMASI RASIO TERENDAH (Quick Entry)
            if (topMapped != null) {
                item {
                    EditorialCard(
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        contentPadding = 16.dp,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                IconBadgeSquare(
                                    icon = Icons.Filled.Insights,
                                    tint = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    size = 34.dp,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Pemetaan Formasi Rasio Terendah",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = topMapped.position.positionTitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusBadgePill(
                                text = "${FormationMappingEngine.formatRatio(topMapped.avgHistoricalRatio)} • ${topMapped.passingChancePct}%",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                        OutlinedButton(
                            onClick = onOpenFormationMapper,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("dashboard_open_mapper_button"),
                        ) {
                            Text("Eksplor Peta Rasio Pelamar (2021–2024)")
                        }
                    }
                }
            }

            // 3. MAX 3 DAILY ACTION CARDS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (taperingMode) "Tapering H-7..H-2 (1 Review)" else "Eksekusi Hari Ini",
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
                            text = "Ulangan Berjeda • 12 Menit",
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
                            "${state.dueCards.size} Soal Variasi Baru Jatuh Tempo (Fokus: Perbandingan 3 Variabel & TIK): ${state.dueCards.take(2).joinToString { it.conceptTitle }}."
                        } else {
                            "Seluruh kartu hari ini sudah tuntas! Kerjakan tinjauan ringan atau cek dek Cepeda."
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
                            Text(if (state.dueCards.isNotEmpty()) "Ulangi Sekarang" else "Review Ringan")
                        }
                        OutlinedButton(
                            onClick = { onNavigateTab(1) },
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                        ) {
                            Text("Buka Dek (${state.allCards.size})")
                        }
                    }
                }
            }

            if (!taperingMode) {
                // Card 2: Blok Belajar Utama (Interleaved A-B-C + Imajinasi AI)
                item {
                    val cooldownLocked = state.loadStatus.isCooldownLocked
                    EditorialCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Blok Belajar Utama • 45 Menit",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            StatusBadgePill(
                                text = "Imajinasi AI",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                        Text(
                            text = "Urutan silang A-B-C: 15m TWK Empat Konsensus -> 15m TIU Matriks 3x3 -> 15m TKP TIK Etis. Termasuk Pertanyaan Imajinasi AI.",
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
                                if (cooldownLocked) {
                                    "Terkunci (Istirahat Wajib ${state.loadStatus.cooldownMinutes} Mnt)"
                                } else {
                                    "Mulai Blok Silang A-B-C"
                                }
                            )
                        }
                    }
                }

                // Card 3: Closed-Book Teach-Back
                item {
                    EditorialCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Filled.RecordVoiceOver,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Closed-Book Teach-Back • 5 Menit",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Text(
                            text = "Jelaskan konsep secara tutup buku kepada Tutor AI untuk memverifikasi penguasaan TKP Adaptasi TIK Etis (0–100).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = { onOpenTeachBack("TKP Adaptasi TIK Etis vs Skor 4 & 5") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                            ) {
                                Text("Mulai Teach-Back")
                            }
                            OutlinedButton(
                                onClick = onStartMicroRetrieval,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp)
                                    .testTag("micro_retrieval_button"),
                            ) {
                                Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("1 Soal Acak")
                            }
                        }
                    }
                }
            }

            // 4. Anggaran Belajar Harian
            item {
                val load = state.loadStatus
                val ratio = (load.minutesToday.toFloat() / load.dailyCapMinutes.toFloat()).coerceIn(0f, 1f)
                EditorialCard(
                    borderColor = if (load.shouldRecommendBreak) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.outlineVariant,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadgeSquare(
                                icon = Icons.Filled.Timer,
                                tint = if (load.shouldRecommendBreak) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                                containerColor = if (load.shouldRecommendBreak) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.primaryContainer,
                                size = 34.dp,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Anggaran Belajar Harian", style = MaterialTheme.typography.titleMedium)
                        }
                        Text(
                            text = "${load.minutesToday}/${load.dailyCapMinutes} mnt",
                            style = CpnsTextStyles.timerStyle,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { ratio },
                        color = if (load.shouldRecommendBreak) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(999.dp)),
                    )
                    Text(load.guardMessage, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (load.isCooldownLocked) {
                        Button(
                            onClick = onCompleteCooldownBreak,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp)
                                .testTag("complete_cooldown_button"),
                        ) {
                            Text("Buka Kunci Jeda")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { StudyReminderScheduler.triggerImmediateMicroNotification(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(52.dp),
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Uji Notifikasi Micro-Retrieval")
                        }
                    }
                }
            }

            // 5. Detektor Kelemahan & Intervensi AI
            item {
                EditorialCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadgeSquare(
                            icon = Icons.Filled.Psychology,
                            tint = MaterialTheme.colorScheme.primary,
                            containerColor = MaterialTheme.colorScheme.primaryContainer,
                            size = 34.dp,
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("Detektor Kekurangan & Solusi AI", style = MaterialTheme.typography.titleMedium)
                    }
                    if (state.weaknesses.isEmpty()) {
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.3f)),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Belum ada sinyal risiko kritis. Lanjutkan simulasi CAT berkala!", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    } else {
                        state.weaknesses.forEach { w ->
                            Surface(
                                color = if (w.isCritical) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (w.isCritical) MaterialTheme.colorScheme.error.copy(alpha = 0.4f) else MaterialTheme.colorScheme.outlineVariant,
                                ),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Filled.Warning,
                                            contentDescription = null,
                                            tint = if (w.isCritical) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(w.title, style = MaterialTheme.typography.titleSmall)
                                    }
                                    Text(w.signal, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        text = "Solusi: ${w.intervention}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Medium,
                                    )
                                    if (w.actionRoute == "speed_drill") {
                                        OutlinedButton(
                                            onClick = onStartSpeedDrill,
                                            modifier = Modifier.height(52.dp),
                                        ) {
                                            Text("Mulai Speed-Drill 45s")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = onRequestWeaknessAi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("request_weakness_ai_button"),
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Buat Rencana Intervensi AI (Gemini)")
                    }
                    AiResponseBox(state = weaknessAiState)
                }
            }
        }
    }
}

@Composable
fun PassingGradeBentoTile(
    subtest: String,
    score: Int,
    gate: Int,
    modifier: Modifier = Modifier,
) {
    val passed = score >= gate && score > 0
    val isWarning = score in 1 until gate
    val borderColor = when {
        passed -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.55f)
        isWarning -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    val bgColor = when {
        passed -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)
        isWarning -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.45f)
        else -> MaterialTheme.colorScheme.surface
    }
    val statusColor = when {
        passed -> MaterialTheme.colorScheme.tertiary
        isWarning -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = subtest,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Icon(
                    imageVector = if (passed) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                    contentDescription = null,
                    tint = statusColor,
                    modifier = Modifier.size(14.dp),
                )
            }
            Text(
                text = "$score / $gate",
                style = CpnsTextStyles.scoreStyle,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = when {
                    score == 0 -> "Target PG"
                    passed -> "Lolos PG"
                    else -> "Kurang ${gate - score}"
                },
                style = MaterialTheme.typography.labelSmall,
                color = statusColor,
            )
        }
    }
}

@Composable
fun TodayDashboardContent(
    countdownText: String,
    tierLabel: String,
    twkScore: Int,
    tiuScore: Int,
    tkpScore: Int,
    twkGate: Int,
    tiuGate: Int,
    tkpGate: Int,
    dueCardsCount: Int,
    onStartDueReview: () -> Unit,
    onStartMainBlock: () -> Unit,
    onOpenTeachBack: () -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            EditorialCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    StatusBadgePill(
                        text = countdownText,
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    StatusBadgePill(
                        text = tierLabel,
                        containerColor = MaterialTheme.colorScheme.surfaceVariant,
                        contentColor = MaterialTheme.colorScheme.onSurface,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    PassingGradeBentoTile("TWK", twkScore, twkGate, Modifier.weight(1f))
                    PassingGradeBentoTile("TIU", tiuScore, tiuGate, Modifier.weight(1f))
                    PassingGradeBentoTile("TKP", tkpScore, tkpGate, Modifier.weight(1f))
                }
            }
        }

        item {
            EditorialCard {
                Text("Ulangan Berjeda • 12 Menit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("$dueCardsCount Soal Variasi Baru Jatuh Tempo (Fokus: Perbandingan 3 Variabel & TIK)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onStartDueReview, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("Mulai Ulangan Berjeda")
                }
            }
        }

        item {
            EditorialCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Blok Belajar Utama • 45 Menit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    StatusBadgePill("Imajinasi AI", MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
                }
                Text("15m TWK Empat Konsensus -> 15m TIU Matriks 3x3 -> 15m TKP TIK Etis • Termasuk Pertanyaan Imajinasi AI.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onStartMainBlock, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("Mulai Blok Belajar A-B-C")
                }
            }
        }

        item {
            EditorialCard {
                Text("Closed-Book Teach-Back • 5 Menit", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Jelaskan konsep secara tutup buku kepada Tutor AI.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                OutlinedButton(onClick = onOpenTeachBack, modifier = Modifier.fillMaxWidth().height(52.dp)) {
                    Text("Buka Tutor AI (Tutup Buku)")
                }
            }
        }
    }
}

@Composable
private fun ChecklistRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
        Text(label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
fun AiResponseBox(
    state: AiStreamState,
    modifier: Modifier = Modifier,
) {
    AnimatedVisibility(
        visible = state !is AiStreamState.Idle,
        enter = fadeIn() + expandVertically(),
        exit = fadeOut() + shrinkVertically(),
    ) {
        when (state) {
            AiStreamState.Idle -> Unit
            AiStreamState.Loading -> {
                Row(
                    modifier = modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text("Gemini sedang menganalisis...", style = MaterialTheme.typography.bodySmall)
                }
            }
            is AiStreamState.Streaming -> {
                Surface(
                    modifier = modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = state.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
            is AiStreamState.Success -> {
                Surface(
                    modifier = modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = state.text,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
            is AiStreamState.Error -> {
                Surface(
                    modifier = modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.errorContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Text(
                        text = state.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(14.dp),
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TodayDashboardScreenPreview() {
    SiapCpnsTheme {
        TodayDashboardContent(
            countdownText = "SKD 2026: H-60 (2 Feb 2027)",
            tierLabel = "Jalur Menengah",
            twkScore = 75,
            tiuScore = 75,
            tkpScore = 173,
            twkGate = 65,
            tiuGate = 80,
            tkpGate = 166,
            dueCardsCount = 8,
            onStartDueReview = {},
            onStartMainBlock = {},
            onOpenTeachBack = {},
        )
    }
}
