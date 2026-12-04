package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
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
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.SkillTier
import com.example.notifications.StudyReminderScheduler
import com.example.ui.AiStreamState
import com.example.ui.DashboardDerivedState
import com.example.ui.components.EditorialCard
import com.example.ui.components.IconBadgeSquare
import com.example.ui.components.MetricKpiTile
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HeroSkyEnd
import com.example.ui.theme.HeroSkyStart
import com.example.ui.theme.SoftSlateSurface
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
                    modifier = Modifier.size(36.dp),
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
                    modifier = Modifier.testTag("modal_complete_cooldown_button"),
                ) {
                    Text("Saya Sudah Istirahat (${state.loadStatus.cooldownMinutes} Mnt)")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { dismissCircuitBreakerForNow = true }) {
                    Text("Lihat Ringkasan Saja")
                }
            },
        )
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
            // 1. LIGHT HERO SCORECARD CARD (UI/UX Pro Max Data-Dense KPI)
            item {
                val pathway = profile.pathwayEnum()
                val projectedTotal = latestSkd?.totalScore?.toInt() ?: 0
                val readinessRatio = (projectedTotal / 410f).coerceIn(0f, 1f)
                val twkScore = latestSkd?.twkScore?.toInt() ?: 0
                val tiuScore = latestSkd?.tiuScore?.toInt() ?: 0
                val tkpScore = latestSkd?.tkpScore?.toInt() ?: 0

                Surface(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(HeroSkyStart, HeroSkyEnd)))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_cpns_1796389218683),
                            contentDescription = null,
                            modifier = Modifier
                                .matchParentSize()
                                .clip(MaterialTheme.shapes.large),
                            contentScale = ContentScale.Crop,
                            alpha = 0.08f,
                        )
                        Column(
                            modifier = Modifier.padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                StatusBadgePill(
                                    text = "SKD 2026: H-$daysUntilSkd • ${profile.skillTierEnum().label.uppercase()}",
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                )
                                StatusBadgePill(
                                    text = if (isOfflineMode) "Antrean Offline" else "${profile.streakDays}d Streak • Sync",
                                    containerColor = if (isOfflineMode) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = if (isOfflineMode) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                                    icon = if (isOfflineMode) Icons.Filled.CloudOff else Icons.Filled.CloudDone,
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Bottom,
                            ) {
                                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(
                                        text = "PROYEKSI SKOR VS TARGET 400+",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = if (projectedTotal > 0) "$projectedTotal / 550" else "Belum Diagnostik",
                                        style = MaterialTheme.typography.displaySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                StatusBadgePill(
                                    text = state.eligibility.institution.name.substringBefore(" ("),
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }

                            LinearProgressIndicator(
                                progress = { readinessRatio },
                                color = if (projectedTotal >= 400) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp)),
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                MetricKpiTile(
                                    label = "TWK",
                                    valueText = "$twkScore/${pathway.twkGate}",
                                    statusText = if (twkScore == 0) "Target PG" else if (twkScore >= pathway.twkGate) "Aman PG" else "Kejar PG",
                                    isPositive = twkScore >= pathway.twkGate && twkScore > 0,
                                    modifier = Modifier.weight(1f),
                                )
                                MetricKpiTile(
                                    label = "TIU",
                                    valueText = "$tiuScore/${pathway.tiuGate}",
                                    statusText = if (tiuScore == 0) "Target PG" else if (tiuScore >= pathway.tiuGate) "Aman PG" else "Kejar PG",
                                    isPositive = tiuScore >= pathway.tiuGate && tiuScore > 0,
                                    modifier = Modifier.weight(1f),
                                )
                                MetricKpiTile(
                                    label = "TKP",
                                    valueText = "$tkpScore/${pathway.tkpGate}",
                                    statusText = if (tkpScore == 0) "Target PG" else if (tkpScore >= pathway.tkpGate) "Aman PG" else "Kejar PG",
                                    isPositive = tkpScore >= pathway.tkpGate && tkpScore > 0,
                                    modifier = Modifier.weight(1f),
                                )
                            }

                            Surface(
                                color = SoftSlateSurface,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(16.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Batas Aman Berkas SSCASN: 14 Des 2026 • SKD: 2–21 Feb 2027",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // H-1 Zen & Checklist Hari-H (Phase 4)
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
                    EditorialCard(
                        containerColor = MaterialTheme.colorScheme.surface,
                        borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f),
                    ) {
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
                            text = "Jadwal Anda: $examDateLabel • Sesi $selectedSessionSlot ($sessionHourLabel). Umpan bocoran FR & notifikasi acak dimatikan.",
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
                                .height(48.dp)
                                .testTag("open_cat_maps_button"),
                        ) {
                            Icon(Icons.Filled.Map, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Buka Rute Google Maps ke Lokasi CAT (${profile.domicileCity})")
                        }
                    }
                }
            }

            // Diagnostic Prompt if not yet completed
            if (!profile.diagnosticDone || profile.skillTierEnum() == SkillTier.BELUM_DIAGNOSTIK) {
                item {
                    EditorialCard(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                        borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                    ) {
                        Text(
                            text = "Tes Diagnostik Kilat Kisi-Kisi 2026 (22,5 Menit)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "25 soal kalibrasi (5 TWK, 12 TIU, 8 TKP • 54 dtk/soal) untuk memetakan Radar Kekuatan & mengunci jalur Pemula, Menengah, atau Lanjutan.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Button(
                            onClick = onStartDiagnostic,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("start_diagnostic_button"),
                        ) {
                            Text("Mulai Tes Diagnostik 25 Soal")
                        }
                    }
                }
            }

            // 2. MAX 3 PRIORITY TASK CARDS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = if (taperingMode) "Tapering H-7..H-2 (1 Review Ringan)" else "Prioritas Eksekusi Hari Ini",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    StatusBadgePill(
                        text = if (taperingMode) "1 Tugas" else "3 Tugas Maks",
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }

            // Kartu 1: Ulangan Berjeda Cepeda
            item {
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            StepNumberBadge("01", MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Ulangan Berjeda Cepeda",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadgePill(
                            text = "${state.dueCards.size} kartu",
                            containerColor = if (state.dueCards.isNotEmpty()) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = if (state.dueCards.isNotEmpty()) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }
                    Text(
                        text = if (state.dueCards.isNotEmpty()) {
                            "Jatuh tempo hari ini: ${state.dueCards.take(2).joinToString { it.conceptTitle }}."
                        } else {
                            "Seluruh kartu hari ini sudah selesai! Kerjakan penguatan ringan jika masih dalam anggaran waktu."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onStartDueSpacedReview,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("start_spaced_review_button"),
                        ) {
                            Text(if (state.dueCards.isNotEmpty()) "Ulangi Sekarang" else "Review Ringan")
                        }
                        OutlinedButton(
                            onClick = { onNavigateTab(1) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Text("Buka Dek (${state.allCards.size})")
                        }
                    }
                }
            }

            if (!taperingMode) {
                // Kartu 2: Blok Belajar Utama
                item {
                    val deficit = state.loadStatus.deficitSubtest
                    val cooldownLocked = state.loadStatus.isCooldownLocked
                    EditorialCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                StepNumberBadge("02", MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.tertiaryContainer)
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = if (deficit != null) "Blok Utama • Lock 55% ${deficit.code}" else "Blok Silang A-B-C (20 Mnt)",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusBadgePill(
                                text = "+Skenario AI",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }
                        Text(
                            text = state.eligibility.curriculumFocusAdvice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = onStartInterleavedBlock,
                            enabled = !cooldownLocked,
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("start_interleaved_block_button"),
                        ) {
                            Text(if (cooldownLocked) "Terkunci (Istirahat Wajib ${state.loadStatus.cooldownMinutes} Mnt)" else "Mulai Blok Silang (20 Menit)")
                        }
                    }
                }

                // Kartu 3: Tutor AI Teach-Back Tutup Buku
                item {
                    EditorialCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StepNumberBadge("03", MaterialTheme.colorScheme.secondary, MaterialTheme.colorScheme.secondaryContainer)
                            Spacer(modifier = Modifier.width(10.dp))
                            Icon(Icons.Filled.RecordVoiceOver, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Tutor AI: Teach-Back Tutup Buku", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
                        Text(
                            text = "Jelaskan ulang 1 konsep hari ini tanpa membuka catatan untuk memvalidasi pemahaman 0–100.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = { onOpenTeachBack("TKP Adaptasi TIK Etis vs Skor 4 & 5") },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Text("Mulai Teach-Back")
                            }
                            OutlinedButton(
                                onClick = onStartMicroRetrieval,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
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

            // 3. Penjaga Beban Kognitif & Uji Notif Cepat
            item {
                val load = state.loadStatus
                val ratio = (load.minutesToday.toFloat() / load.dailyCapMinutes.toFloat()).coerceIn(0f, 1f)
                EditorialCard(
                    containerColor = if (load.shouldRecommendBreak) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                    borderColor = if (load.shouldRecommendBreak) MaterialTheme.colorScheme.error.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant,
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
                        StatusBadgePill(
                            text = "${load.minutesToday}/${load.dailyCapMinutes} mnt",
                            containerColor = MaterialTheme.colorScheme.surfaceVariant,
                            contentColor = MaterialTheme.colorScheme.onSurface,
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
                                .height(48.dp)
                                .testTag("complete_cooldown_button"),
                        ) {
                            Text("Buka Kunci Jeda")
                        }
                    } else {
                        OutlinedButton(
                            onClick = { StudyReminderScheduler.triggerImmediateMicroNotification(context) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Uji Notifikasi Micro-Retrieval (Aksi Cepat)")
                        }
                    }
                }
            }

            // 4. Detektor 5 Kelemahan & Intervensi AI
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
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(12.dp),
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
                                color = if (w.isCritical) MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f) else SoftSlateSurface,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (w.isCritical) MaterialTheme.colorScheme.error.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outline,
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
                                            modifier = Modifier.height(48.dp),
                                        ) {
                                            Text("Mulai Speed-Drill 45s")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    FilledTonalButton(
                        onClick = onRequestWeaknessAi,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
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
private fun StepNumberBadge(
    numberText: String,
    tint: androidx.compose.ui.graphics.Color,
    containerColor: androidx.compose.ui.graphics.Color,
) {
    Surface(
        color = containerColor,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.size(32.dp),
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = numberText,
                style = MaterialTheme.typography.labelMedium,
                color = tint,
                fontWeight = FontWeight.Bold,
            )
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
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(14.dp),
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
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = RoundedCornerShape(14.dp),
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
                    shape = RoundedCornerShape(14.dp),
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
