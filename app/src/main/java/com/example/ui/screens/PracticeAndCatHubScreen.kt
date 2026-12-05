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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.Icon
import com.example.ui.AppWindowSize
import com.example.ui.ResponsiveTokens
import com.example.ui.rememberAppWindowSize
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.engine.SpacedRepetitionEngine
import com.example.model.CpnsQuestion
import com.example.model.SelectionPathway
import com.example.model.SpacedCardProgress
import com.example.model.Subtest
import com.example.ui.DashboardDerivedState
import com.example.ui.components.AccordionHeader
import com.example.ui.components.EditorialCard
import com.example.ui.components.IconBadgeSquare
import com.example.ui.components.ScoreTrendChart
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.SiapCpnsTheme

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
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
    var selectedSegmentIndex by remember { mutableIntStateOf(0) }
    var selectedSubtestFilter by remember { mutableStateOf<Subtest?>(null) }
    var showExamSlotModal by remember { mutableStateOf(false) }
    var showCatSettings by remember { mutableStateOf(false) }

    val pathway = state.profile.pathwayEnum()
    val durationLabel = if (pathway == SelectionPathway.DISABILITAS || pathway == SelectionPathway.PAPUA) {
        "${pathway.durationMinutes} menit"
    } else {
        "100 menit"
    }

    val filteredCards = state.allCards.filter {
        selectedSubtestFilter == null || it.subtestEnum() == selectedSubtestFilter
    }

    val windowSize = rememberAppWindowSize()
    val isCompactSmall = windowSize == AppWindowSize.CompactSmall
    val isExpanded = windowSize == AppWindowSize.Expanded
    val horizontalMargin = ResponsiveTokens.horizontalScreenMargin(windowSize)

    val catSegmentLabel = if (isCompactSmall) "CAT" else "Simulasi CAT"
    val deckSegmentLabel = if (isCompactSmall) "Kartu (${state.allCards.size})" else "Kartu Ulangan (${state.allCards.size})"
    val skbSegmentLabel = if (isCompactSmall) "SKB 60%" else "SKB (60%)"

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 760.dp),
            contentPadding = PaddingValues(horizontal = horizontalMargin, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Segmented Button Row (Simulasi CAT | Dek Spaced | SKB)
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = selectedSegmentIndex == 0,
                        onClick = { selectedSegmentIndex = 0 },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                    ) {
                        Text(catSegmentLabel, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    SegmentedButton(
                        selected = selectedSegmentIndex == 1,
                        onClick = { selectedSegmentIndex = 1 },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                    ) {
                        Text(deckSegmentLabel, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    SegmentedButton(
                        selected = selectedSegmentIndex == 2,
                        onClick = { selectedSegmentIndex = 2 },
                        shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                    ) {
                        Text(skbSegmentLabel, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                }
            }

            when (selectedSegmentIndex) {
                0 -> {
                    // 1. SIMULASI CAT BKN MOBILE
                    item {
                        EditorialCard {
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
                                    Text(
                                        text = "Simulasi CAT BKN 2026",
                                        style = MaterialTheme.typography.titleLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                                FilledTonalButton(
                                    onClick = { showExamSlotModal = true },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                    modifier = Modifier.height(40.dp),
                                ) {
                                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Sesi $selectedSessionSlot", maxLines = 1, softWrap = false)
                                }
                            }

                            Text(
                                text = "Jadwal $examDateLabel, sesi $selectedSessionSlot. 110 soal ($durationLabel) dengan navigasi grid 1–110.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )

                            Text("Mulai simulasi", style = MaterialTheme.typography.labelLarge)
                            Button(
                                onClick = onStartFullCat,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("start_full_cat_button"),
                            ) {
                                Text("Mulai Full CAT 110 Soal", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilledTonalButton(
                                    onClick = onStartMiniCat,
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("start_mini_cat_button"),
                                ) {
                                    Text("Mini CAT", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onStartSpeedDrill,
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("speed_drill_button"),
                                ) {
                                    Text("Speed-Drill", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onStartDiagnostic,
                                    contentPadding = PaddingValues(horizontal = 6.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                ) {
                                    Text("Diagnostik", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                            AccordionHeader(
                                title = "Pengaturan mode",
                                subtitle = "Tapering H-7 sampai H-2 dan mode tenang H-1",
                                expanded = showCatSettings,
                                onToggle = { showCatSettings = !showCatSettings },
                                icon = Icons.Filled.Tune,
                            )
                            if (showCatSettings) {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("Mode Tapering (H-7 hingga H-2)", style = MaterialTheme.typography.labelLarge)
                                        Switch(checked = taperingMode, onCheckedChange = onToggleTaperingMode, modifier = Modifier.testTag("tapering_switch"))
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text("Mode Tenang H-1 dan Hari-H", style = MaterialTheme.typography.labelLarge)
                                        Switch(checked = h1CalmMode, onCheckedChange = onToggleH1CalmMode, modifier = Modifier.testTag("h1_calm_switch"))
                                    }
                                }
                            }
                        }
                    }

                    if (state.sessions.any { it.totalScore > 0L }) {
                        item {
                            EditorialCard {
                                ScoreTrendChart(sessions = state.sessions)
                            }
                        }
                    }
                }

                1 -> {
                    // 2. DEK SPACED REPETITION (List with ListItem)
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Dek Pengulangan Berjeda", style = MaterialTheme.typography.titleLarge)
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                item {
                                    FilterChip(
                                        selected = selectedSubtestFilter == null,
                                        onClick = { selectedSubtestFilter = null },
                                        label = { Text("Semua (${state.allCards.size})", maxLines = 1, softWrap = false) },
                                    )
                                }
                                items(listOf(Subtest.TWK, Subtest.TIU, Subtest.TKP)) { st ->
                                    FilterChip(
                                        selected = selectedSubtestFilter == st,
                                        onClick = { selectedSubtestFilter = st },
                                        label = { Text(st.code, maxLines = 1, softWrap = false) },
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
                                        Button(
                                            onClick = { onLaunchTransferQuestion(transferQuestion) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp),
                                        ) {
                                            Text("Kerjakan Soal Transfer AI", maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            if (isExpanded && filteredCards.size > 2) {
                                val half = (filteredCards.size + 1) / 2
                                val col1 = filteredCards.take(half)
                                val col2 = filteredCards.drop(half)
                                Row(modifier = Modifier.fillMaxWidth()) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        col1.forEachIndexed { idx, card ->
                                            SpacedCardListItem(
                                                card = card,
                                                onPracticeTopic = onPracticeTopic,
                                                onGenerateTransferQuestion = onGenerateTransferQuestion,
                                            )
                                            if (idx < col1.lastIndex) {
                                                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                            }
                                        }
                                    }
                                    VerticalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                    Column(modifier = Modifier.weight(1f)) {
                                        col2.forEachIndexed { idx, card ->
                                            SpacedCardListItem(
                                                card = card,
                                                onPracticeTopic = onPracticeTopic,
                                                onGenerateTransferQuestion = onGenerateTransferQuestion,
                                            )
                                            if (idx < col2.lastIndex) {
                                                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                            }
                                        }
                                    }
                                }
                            } else {
                                Column {
                                    filteredCards.forEachIndexed { idx, card ->
                                        SpacedCardListItem(
                                            card = card,
                                            onPracticeTopic = onPracticeTopic,
                                            onGenerateTransferQuestion = onGenerateTransferQuestion,
                                        )
                                        if (idx < filteredCards.lastIndex) {
                                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // 3. SKB ACCELERATOR (BOBOT 60%)
                    item {
                        val inst = state.eligibility.institution
                        val baseSkbRaw = 360
                        val kdkmpBonus = if (kdkmpTpkScore >= 120) 50 else 0
                        val finalSkbDemo = (baseSkbRaw + kdkmpBonus).coerceAtMost(500)
                        var physDone1 by remember { mutableStateOf(false) }
                        var physDone2 by remember { mutableStateOf(false) }

                        EditorialCard {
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
                                        text = "Akselerator SKB dan Non-CAT",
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
                                Text("Simulasi SKB CAT, 90 Menit", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }

                            HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)

                            if (inst.minHeightCm > 0) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text("Kesamaptaan ${inst.name.substringBefore(" (")}, tinggi minimal ${inst.minHeightCm} cm", style = MaterialTheme.typography.labelLarge)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = physDone1, onCheckedChange = { physDone1 = it })
                                        Text("Lari 12 menit, push-up, sit-up, 3 kali per minggu", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Checkbox(checked = physDone2, onCheckedChange = { physDone2 = it })
                                        Text("Cek BMI ideal 18,5–25 dan bebas buta warna", style = MaterialTheme.typography.bodySmall)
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
                                            Text("Bonus TPK minimal 120 KDKMP", style = MaterialTheme.typography.labelLarge)
                                        }
                                        StatusBadgePill(
                                            text = if (kdkmpBonus > 0) "Bonus 10%" else "Belum tercapai",
                                            containerColor = if (kdkmpBonus > 0) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.surface,
                                            contentColor = if (kdkmpBonus > 0) MaterialTheme.colorScheme.onTertiary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = "Nilai TPK $kdkmpTpkScore, simulasi SKB $finalSkbDemo dari 500",
                                        style = MaterialTheme.typography.bodySmall,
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
                }
            }
        }
    }

    if (showExamSlotModal) {
        AlertDialog(
            onDismissRequest = { showExamSlotModal = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Kunci Jadwal dan Sesi Ujian SKD") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Sesuaikan jam tryout mingguan Anda tepat dengan jam sesi resmi BKN:",
                        style = MaterialTheme.typography.bodySmall,
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Selasa, 2 Feb 2027", "Sabtu, 6 Feb 2027", "Rabu, 10 Feb 2027").forEach { dt ->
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
                    Text("Simpan Jadwal", maxLines = 1, softWrap = false)
                }
            },
        )
    }
}

@Composable
private fun SpacedCardListItem(
    card: SpacedCardProgress,
    onPracticeTopic: (String) -> Unit,
    onGenerateTransferQuestion: (SpacedCardProgress) -> Unit,
) {
    val today = SpacedRepetitionEngine.currentEpochDay()
    val daysUntil = (card.nextDueEpochDay - today).coerceAtLeast(0L)
    val isDue = card.nextDueEpochDay <= today

    ListItem(
        headlineContent = {
            Text(
                card.conceptTitle,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        overlineContent = {
            Text(
                card.categoryLabel,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        supportingContent = {
            Text(
                "Tahap ${card.stageIndex + 1}, ${if (isDue) "jatuh tempo" else "H+$daysUntil"}, akurasi ${card.lastAccuracyPct}%",
                style = MaterialTheme.typography.bodySmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingContent = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                FilledTonalButton(
                    onClick = { onPracticeTopic(card.topicId) },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    modifier = Modifier.height(36.dp),
                ) {
                    Text("Latih", maxLines = 1, softWrap = false)
                }
                IconButton(
                    onClick = { onGenerateTransferQuestion(card) },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        Icons.Filled.AutoAwesome,
                        contentDescription = "Buat soal transfer dengan AI",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surface),
    )
}

@Preview(name = "1. Small Phone 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "2. Standard Phone 390dp", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "3. Large Font Accessibility", widthDp = 360, heightDp = 800, fontScale = 1.3f, showBackground = true)
@Preview(name = "4. Tablet / Foldable 840dp", widthDp = 840, heightDp = 600, showBackground = true)
@Composable
private fun PracticeHubMultiDevicePreview() {
    SiapCpnsTheme {
        PracticeAndCatHubScreen(
            state = DashboardDerivedState(
                profile = com.example.model.UserStudyProfile(displayName = "Budi"),
                eligibility = com.example.engine.EligibilityReport(
                    institution = com.example.model.CentralInstitutionSpec(
                        id = "kemenhut",
                        name = "Kementerian Kehutanan",
                        sector = "Pusat",
                        quota2026 = 18500,
                        minGpa = 2.75,
                        minToefl = 0,
                        toeflNote = "",
                        acceptsToeflPrediction = true,
                        maxGeneralAge = 35,
                        specialAgeNote = "",
                        minHeightCm = 162,
                        skbTypeNote = "CAT",
                        salaryRangeLabel = "Rp 5-8 jt",
                        supportedLevels = emptyList(),
                    ),
                    overallEligible = true,
                    findings = emptyList(),
                    recommendations = emptyList(),
                    curriculumFocusAdvice = "Fokus TWK dan TIU",
                    skd2024Decision = com.example.engine.Skd2024Decision("", "", true),
                ),
                dueCards = emptyList(),
                allCards = listOf(
                    SpacedCardProgress(topicId = "t1", categoryLabel = "TWK", conceptTitle = "Pancasila dan UUD 1945", stageIndex = 1, lastAccuracyPct = 80),
                    SpacedCardProgress(topicId = "t2", categoryLabel = "TIU", conceptTitle = "Matriks 3x3 Figural", stageIndex = 0, lastAccuracyPct = 50),
                ),
                sessions = emptyList(),
                weaknesses = emptyList(),
                loadStatus = com.example.engine.CognitiveLoadStatus(0, 90, 0, false, false, 0, "", null),
            ),
            h1CalmMode = false,
            taperingMode = false,
            selectedSessionSlot = 2,
            examDateLabel = "Sabtu, 6 Feb 2027",
            kdkmpTpkScore = 125,
            transferQuestion = null,
            transferLoading = false,
            transferError = null,
            onToggleH1CalmMode = {},
            onToggleTaperingMode = {},
            onSelectSessionSlot = {},
            onSelectExamDateLabel = {},
            onChangeKdkmpTpkScore = {},
            onStartDiagnostic = {},
            onStartSpeedDrill = {},
            onStartMiniCat = {},
            onStartFullCat = {},
            onStartSkbCat = {},
            onPracticeTopic = {},
            onGenerateTransferQuestion = {},
            onLaunchTransferQuestion = {},
            onOpenTeachBack = {},
        )
    }
}
