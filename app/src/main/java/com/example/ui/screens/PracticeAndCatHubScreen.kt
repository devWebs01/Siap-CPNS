package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.SpacedRepetitionEngine
import com.example.model.CpnsQuestion
import com.example.model.SelectionPathway
import com.example.model.SpacedCardProgress
import com.example.model.Subtest
import com.example.ui.DashboardDerivedState
import com.example.ui.components.EditorialCard
import com.example.ui.components.IconBadgeSquare
import com.example.ui.components.ScoreTrendChart
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.SoftSlateSurface

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PracticeAndCatHubScreen(
    state: DashboardDerivedState,
    h1CalmMode: Boolean,
    taperingMode: Boolean,
    selectedSessionSlot: Int,
    examDateLabel: String,
    kdkmpTpkScore: Int,
    transferQuestion: CpnsQuestion?,
    transferLoading: Boolean,
    transferError: String?,
    onToggleH1CalmMode: (Boolean) -> Unit,
    onToggleTaperingMode: (Boolean) -> Unit,
    onSelectSessionSlot: (Int) -> Unit,
    onSelectExamDateLabel: (String) -> Unit,
    onChangeKdkmpTpkScore: (Int) -> Unit,
    onStartDiagnostic: () -> Unit,
    onStartSpeedDrill: () -> Unit,
    onStartMiniCat: () -> Unit,
    onStartFullCat: () -> Unit,
    onStartSkbCat: () -> Unit,
    onPracticeTopic: (String) -> Unit,
    onGenerateTransferQuestion: (SpacedCardProgress) -> Unit,
    onLaunchTransferQuestion: (CpnsQuestion) -> Unit,
    onOpenTeachBack: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedSubtestFilter by remember { mutableStateOf<Subtest?>(null) }
    var showExamSlotModal by remember { mutableStateOf(false) }

    val pathway = state.profile.pathwayEnum()
    val durationLabel = if (pathway == SelectionPathway.DISABILITAS || pathway == SelectionPathway.PAPUA) {
        "${pathway.durationMinutes} menit (khusus)"
    } else {
        "100 menit"
    }

    val filteredCards = state.allCards.filter {
        selectedSubtestFilter == null || it.subtestEnum() == selectedSubtestFilter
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
            // 1. SIMULASI CAT BKN MOBILE & JADWAL SESI ASLI
            item {
                EditorialCard(elevation = 1.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconBadgeSquare(
                                icon = Icons.Filled.AssignmentTurnedIn,
                                tint = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Simulasi CAT BKN 2026", style = MaterialTheme.typography.titleLarge)
                        }
                        FilledTonalButton(
                            onClick = { showExamSlotModal = true },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Sesi $selectedSessionSlot")
                        }
                    }

                    Text(
                        text = "Jadwal tersimpan: $examDateLabel • Sesi $selectedSessionSlot. Tryout 110 soal ($durationLabel) dilengkapi navigasi grid 1–110, Ragu-Ragu, dan alarm menit ke-95.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = onStartFullCat,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("start_full_cat_button"),
                        ) {
                            Text("Full CAT (110 Soal)")
                        }
                        FilledTonalButton(
                            onClick = onStartMiniCat,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("start_mini_cat_button"),
                        ) {
                            Text("Mini CAT (20 Soal)")
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onStartSpeedDrill,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("speed_drill_button"),
                        ) {
                            Icon(Icons.Filled.FlashOn, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Speed-Drill 45s")
                        }
                        OutlinedButton(
                            onClick = onStartDiagnostic,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(Icons.Filled.Quiz, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Diagnostik 25")
                        }
                    }

                    Surface(
                        color = SoftSlateSurface,
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Mode Tapering (H-7 s.d. H-2)", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                Switch(checked = taperingMode, onCheckedChange = onToggleTaperingMode, modifier = Modifier.testTag("tapering_switch"))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text("Mode Tenang H-1 & Checklist Hari-H", style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f))
                                Switch(checked = h1CalmMode, onCheckedChange = onToggleH1CalmMode, modifier = Modifier.testTag("h1_calm_switch"))
                            }
                        }
                    }
                }
            }

            // 2. SKB ACCELERATOR (BOBOT 60%) & TRACKER NON-CAT KHUSUS
            item {
                val inst = state.eligibility.institution
                val baseSkbRaw = 360
                val kdkmpBonus = if (kdkmpTpkScore >= 120) 50 else 0
                val finalSkbDemo = (baseSkbRaw + kdkmpBonus).coerceAtMost(500)
                var physDone1 by remember { mutableStateOf(false) }
                var physDone2 by remember { mutableStateOf(false) }

                EditorialCard(elevation = 1.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconBadgeSquare(
                                icon = Icons.Filled.School,
                                tint = MaterialTheme.colorScheme.tertiary,
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Akselerator SKB & Non-CAT",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        StatusBadgePill(
                            text = "Bobot 60%",
                            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                    }

                    Text(
                        text = "Fokus ${inst.name}: ${inst.skbTypeNote}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    OutlinedButton(
                        onClick = onStartSkbCat,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("start_skb_cat_button"),
                    ) {
                        Text("Simulasi SKB CAT (80/100 Soal • 90 Mnt • Bobot 60%)")
                    }

                    if (inst.id == "mahkamah_agung") {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)),
                        ) {
                            Text(
                                text = "Tracker Khusus Mahkamah Agung: Jangan lupa unggah sertifikat TOEFL resmi (475 Hakim / 450 Analis, BUKAN Prediction) tepat pada jeda pasca-SKD!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(12.dp),
                            )
                        }
                    }

                    if (inst.minHeightCm > 0) {
                        Surface(
                            color = SoftSlateSurface,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = "Tracker Kesamaptaan & Fisik (${inst.name.substringBefore(" (")} • Min ${inst.minHeightCm} cm):",
                                    style = MaterialTheme.typography.labelLarge,
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = physDone1, onCheckedChange = { physDone1 = it })
                                    Text("Lari 12 menit, push-up, sit-up & shuttle run (3x/minggu)", style = MaterialTheme.typography.bodySmall)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Checkbox(checked = physDone2, onCheckedChange = { physDone2 = it })
                                    Text("Cek BMI ideal (18,5–25), bebas buta warna & gigi sehat", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.38f),
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.28f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(Icons.Filled.Calculate, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.tertiary)
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Bonus TPK >= 120 KDKMP/KNMP", style = MaterialTheme.typography.labelLarge)
                                }
                                StatusBadgePill(
                                    text = if (kdkmpBonus > 0) "+10% SKB" else "Belum",
                                    containerColor = if (kdkmpBonus > 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface,
                                    contentColor = if (kdkmpBonus > 0) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Text(
                                text = "Nilai TPK: $kdkmpTpkScore • Bonus: ${if (kdkmpBonus > 0) "+50 poin" else "< 120"} • Simulasi SKB: $finalSkbDemo/500",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Slider(
                                value = kdkmpTpkScore.toFloat(),
                                onValueChange = { onChangeKdkmpTpkScore(it.toInt()) },
                                valueRange = 80f..160f,
                            )
                        }
                    }
                }
            }

            // 3. BANK SOAL KISI-KISI 674/2026 & SPACED REPETITION DECK
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Bank Soal KepmenPANRB 674/2026 & Dek Cepeda",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(
                            selected = selectedSubtestFilter == null,
                            onClick = { selectedSubtestFilter = null },
                            label = { Text("Semua (${state.allCards.size})") },
                        )
                        listOf(Subtest.TWK, Subtest.TIU, Subtest.TKP).forEach { st ->
                            FilterChip(
                                selected = selectedSubtestFilter == st,
                                onClick = { selectedSubtestFilter = st },
                                label = { Text(st.code) },
                            )
                        }
                    }
                }
            }

            if (transferLoading || transferError != null || transferQuestion != null) {
                item {
                    AnimatedVisibility(visible = true, enter = fadeIn() + expandVertically()) {
                        EditorialCard(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                            borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        ) {
                            if (transferLoading) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Membuat soal variasi transfer 2026…", style = MaterialTheme.typography.bodySmall)
                                }
                            } else if (transferError != null) {
                                Text(transferError, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                            } else if (transferQuestion != null) {
                                Text("Soal Baru 2026 Siap (${transferQuestion.topicLabel})", style = MaterialTheme.typography.titleSmall)
                                Text(transferQuestion.prompt.take(120) + "…", style = MaterialTheme.typography.bodySmall)
                                Button(
                                    onClick = { onLaunchTransferQuestion(transferQuestion) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp),
                                ) {
                                    Text("Kerjakan Soal Transfer AI")
                                }
                            }
                        }
                    }
                }
            }

            items(filteredCards, key = { it.topicId }) { card ->
                val today = SpacedRepetitionEngine.currentEpochDay()
                val daysUntil = (card.nextDueEpochDay - today).coerceAtLeast(0L)
                val isDue = card.nextDueEpochDay <= today

                EditorialCard(contentPadding = 16.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(card.categoryLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        StatusBadgePill(
                            text = if (isDue) "Jatuh Tempo" else "H+$daysUntil",
                            containerColor = if (isDue) MaterialTheme.colorScheme.secondaryContainer else SoftSlateSurface,
                            contentColor = if (isDue) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Text(card.conceptTitle, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(
                        text = "${SpacedRepetitionEngine.stageLabel(card.stageIndex, state.profile.scheduleModeEnum())} • Akurasi ${card.lastAccuracyPct}% • Rerata ${card.avgSecondsPerQuestion} dtk",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { onPracticeTopic(card.topicId) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(Icons.Filled.Repeat, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Latih")
                        }
                        OutlinedButton(
                            onClick = { onGenerateTransferQuestion(card) },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Variasi AI")
                        }
                        if (card.flaggedForTeachBack) {
                            FilledTonalButton(
                                onClick = { onOpenTeachBack(card.conceptTitle) },
                                modifier = Modifier.height(48.dp),
                            ) {
                                Text("Teach")
                            }
                        }
                    }
                }
            }

            // 4. Grafik Tren & Riwayat Tryout
            if (state.sessions.any { it.totalScore > 0L }) {
                item {
                    EditorialCard {
                        ScoreTrendChart(sessions = state.sessions)
                    }
                }
            }

            item {
                Text("Riwayat Tryout & Sesi CAT", style = MaterialTheme.typography.titleLarge)
            }

            if (state.sessions.isEmpty()) {
                item {
                    EditorialCard(containerColor = SoftSlateSurface) {
                        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Psychology, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text("Belum ada riwayat Tryout CAT. Mulai Mini CAT 20 soal untuk melihat laporan 3 lapis!", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            } else {
                items(state.sessions.take(10), key = { it.id.ifBlank { "${it.title}_${it.createdAt?.nanoseconds}" } }) { session ->
                    EditorialCard(contentPadding = 14.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(session.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusBadgePill(
                                text = if (session.totalScore > 0L) "Skor ${session.totalScore}" else session.sessionTypeEnum().label,
                                containerColor = if (session.passedGate) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                                contentColor = if (session.passedGate) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                            )
                        }
                        if (session.totalScore > 0L) {
                            Text(
                                text = "TWK ${session.twkScore} • TIU ${session.tiuScore} • TKP ${session.tkpScore}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        if (session.aiFeedback.isNotBlank()) {
                            Text(session.aiFeedback, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (showExamSlotModal) {
        AlertDialog(
            onDismissRequest = { showExamSlotModal = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Kunci Jadwal & Sesi Ujian SKD Asli") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Sesuaikan jam tryout mingguan Anda tepat dengan jam sesi resmi (rilis 27 Jan – 1 Feb 2027):",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Selasa, 2 Feb 2027", "Sabtu, 6 Feb 2027", "Rabu, 10 Feb 2027", "Senin, 15 Feb 2027").forEach { dt ->
                            FilterChip(
                                selected = examDateLabel == dt,
                                onClick = { onSelectExamDateLabel(dt) },
                                label = { Text(dt, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(
                            1 to "Sesi 1 (08.00)",
                            2 to "Sesi 2 (10.30)",
                            3 to "Sesi 3 (13.00)",
                            4 to "Sesi 4 (15.30)",
                        ).forEach { (slot, lbl) ->
                            FilterChip(
                                selected = selectedSessionSlot == slot,
                                onClick = { onSelectSessionSlot(slot) },
                                label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showExamSlotModal = false }) {
                    Text("Simpan Jadwal")
                }
            },
        )
    }
}
