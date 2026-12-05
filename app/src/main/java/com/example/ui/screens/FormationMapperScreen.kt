package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingFlat
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.engine.FormationFilterMode
import com.example.engine.FormationMappingEngine
import com.example.engine.FormationSortMode
import com.example.engine.MappedPositionRecommendation
import com.example.model.FormationPositionSpec
import com.example.model.HistoricalTrendDirection
import com.example.model.RatioCompetitionTier
import com.example.model.UserStudyProfile
import com.example.ui.AiStreamState
import com.example.ui.components.AccordionHeader
import com.example.ui.components.AiResponseBox
import com.example.ui.components.EditorialCard
import com.example.ui.components.FormationRatioChart
import com.example.ui.components.IconBadgeSquare
import com.example.ui.components.MetricKpiTile
import com.example.ui.components.StatusBadgePill

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FormationMapperScreen(
    profile: UserStudyProfile,
    latestSkdScore: Int?,
    selectedPositionId: String?,
    formationAdviceAiState: AiStreamState,
    onSelectPosition: (FormationPositionSpec) -> Unit,
    onRequestAiComparison: (List<MappedPositionRecommendation>) -> Unit,
    onBack: () -> Unit,
) {
    BackHandler { onBack() }

    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf(FormationFilterMode.LAYAK_SAJA) }
    var sortMode by remember { mutableStateOf(FormationSortMode.RASIO_TERENDAH) }
    var showFilters by remember { mutableStateOf(false) }

    val allMapped = remember(profile, latestSkdScore) {
        FormationMappingEngine.mapAllPositions(profile, latestSkdScore)
    }
    val filteredList = remember(allMapped, searchQuery, filterMode, sortMode) {
        FormationMappingEngine.filterAndSort(
            mapped = allMapped,
            query = searchQuery,
            filterMode = filterMode,
            sortMode = sortMode,
        )
    }

    val eligibleCount = remember(allMapped) { allMapped.count { it.isEligible } }
    val bestEligible = remember(allMapped) {
        allMapped.filter { it.isEligible }.minByOrNull { it.avgHistoricalRatio }
            ?: allMapped.minByOrNull { it.avgHistoricalRatio }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("formation_mapper_back_button"),
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = "Pemetaan Rasio Formasi",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Rekomendasi jabatan minim pesaing berbasis historis",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                )
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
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
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                // 1. KPI Ringkas Peluang Terbaik
                item {
                    EditorialCard(
                        containerColor = MaterialTheme.colorScheme.surface,
                        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                IconBadgeSquare(
                                    icon = Icons.Filled.Shield,
                                    tint = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Profil ${profile.educationLevelEnum().name.replace("_", "-")}, ${profile.majorGroupEnum().label.substringBefore(",")}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                    )
                                    Text(
                                        text = "IPK ${String.format("%.2f", profile.gpa)}, TOEFL ${profile.toeflScore}, ${latestSkdScore?.let { "SKD terakhir $it" } ?: "belum tes SKD"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            StatusBadgePill(
                                text = "Historis BKN",
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            MetricKpiTile(
                                label = "Jabatan Layak",
                                valueText = "$eligibleCount/${allMapped.size}",
                                statusText = "Sesuai syarat",
                                isPositive = eligibleCount > 0,
                                modifier = Modifier.weight(1f),
                            )
                            MetricKpiTile(
                                label = "Rasio Terendah",
                                valueText = bestEligible?.let { FormationMappingEngine.formatRatio(it.avgHistoricalRatio) } ?: "-",
                                statusText = bestEligible?.competitionTier?.label ?: "-",
                                isPositive = (bestEligible?.avgHistoricalRatio ?: 99.0) <= 18.0,
                                modifier = Modifier.weight(1f),
                            )
                            MetricKpiTile(
                                label = "Peluang Terbaik",
                                valueText = bestEligible?.let { "${it.passingChancePct}%" } ?: "-",
                                statusText = "Estimasi kelulusan",
                                isPositive = (bestEligible?.passingChancePct ?: 0) >= 50,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                // 2. Pencarian, Filter & Urutkan
                item {
                    EditorialCard(contentPadding = 14.dp) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            label = { Text("Cari jabatan, instansi, atau penempatan") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("formation_search_input"),
                        )

                        AccordionHeader(
                            title = "Filter dan urutan",
                            subtitle = "Saring kelayakan dan ubah urutan rekomendasi",
                            expanded = showFilters,
                            onToggle = { showFilters = !showFilters },
                            icon = Icons.Filled.Tune,
                        )
                        if (showFilters) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Saring Peluang:", style = MaterialTheme.typography.labelLarge)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FormationFilterMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = filterMode == mode,
                                            onClick = { filterMode = mode },
                                            label = { Text(mode.label) },
                                            modifier = Modifier.testTag("filter_mode_${mode.name}"),
                                        )
                                    }
                                }

                                Text("Urutkan Berdasarkan:", style = MaterialTheme.typography.labelLarge)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    FormationSortMode.entries.forEach { mode ->
                                        FilterChip(
                                            selected = sortMode == mode,
                                            onClick = { sortMode = mode },
                                            label = { Text(mode.label) },
                                            modifier = Modifier.testTag("sort_mode_${mode.name}"),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 3. Visual Canvas Bar Chart Rasio Pelamar
                if (filteredList.isNotEmpty()) {
                    item {
                        FormationRatioChart(items = filteredList)
                    }
                }

                // 4. Analisis Perbandingan Strategis AI Gemini
                item {
                    val topForAi = (filteredList.ifEmpty { allMapped }).take(3)
                    EditorialCard(contentPadding = 14.dp) {
                        Text(
                            text = "Konselor AI Pemilihan Jabatan",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = "Bandingkan 3 posisi rasio terendah teratas terhadap profil ijazah, risiko TMS, dan jarak ke ambang SKD 3x formasi.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Button(
                            onClick = { onRequestAiComparison(topForAi) },
                            enabled = topForAi.isNotEmpty(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("mapper_ai_compare_button"),
                        ) {
                            Icon(Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Bandingkan Top 3 Jabatan (AI Gemini)")
                        }
                        AiResponseBox(state = formationAdviceAiState)
                    }
                }

                // 5. Empty State or List Jabatan
                if (filteredList.isEmpty()) {
                    item {
                        EditorialCard {
                            Text(
                                text = "Tidak ada jabatan yang cocok dengan filter ini.",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = "Coba ubah kata kunci pencarian atau pilih filter 'Semua Jabatan' untuk melihat persyaratan yang perlu dilengkapi.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            OutlinedButton(
                                onClick = {
                                    searchQuery = ""
                                    filterMode = FormationFilterMode.SEMUA
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp),
                            ) {
                                Text("Tampilkan Semua Jabatan")
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "Daftar Rekomendasi Jabatan (${filteredList.size})",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                    }

                    items(filteredList, key = { it.position.id }) { item ->
                        PositionRatioCard(
                            item = item,
                            isActiveTarget = selectedPositionId == item.position.id ||
                                (selectedPositionId == null && profile.targetInstitutionId == item.institution.id &&
                                    filteredList.firstOrNull { it.institution.id == profile.targetInstitutionId }?.position?.id == item.position.id),
                            onSelect = { onSelectPosition(item.position) },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PositionRatioCard(
    item: MappedPositionRecommendation,
    isActiveTarget: Boolean,
    onSelect: () -> Unit,
) {
    var expanded by remember(item.position.id) { mutableStateOf(false) }

    val tierBg = when (item.competitionTier) {
        RatioCompetitionTier.SANGAT_LONGGAR -> MaterialTheme.colorScheme.tertiaryContainer
        RatioCompetitionTier.MINIM_PESAING -> MaterialTheme.colorScheme.primaryContainer
        RatioCompetitionTier.SEDANG -> MaterialTheme.colorScheme.secondaryContainer
        RatioCompetitionTier.KETAT -> MaterialTheme.colorScheme.errorContainer
    }
    val tierFg = when (item.competitionTier) {
        RatioCompetitionTier.SANGAT_LONGGAR -> MaterialTheme.colorScheme.onTertiaryContainer
        RatioCompetitionTier.MINIM_PESAING -> MaterialTheme.colorScheme.onPrimaryContainer
        RatioCompetitionTier.SEDANG -> MaterialTheme.colorScheme.onSecondaryContainer
        RatioCompetitionTier.KETAT -> MaterialTheme.colorScheme.onErrorContainer
    }

    EditorialCard(
        containerColor = if (isActiveTarget) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surface
        },
        borderColor = when {
            isActiveTarget -> MaterialTheme.colorScheme.primary
            !item.isEligible -> MaterialTheme.colorScheme.error.copy(alpha = 0.35f)
            else -> MaterialTheme.colorScheme.outlineVariant
        },
    ) {
        // Header: Title + Ratio Pill
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = item.position.positionTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "${item.institution.name}, ${item.position.unitPlacement}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadgePill(
                text = "Rasio ${FormationMappingEngine.formatRatio(item.avgHistoricalRatio)}",
                containerColor = tierBg,
                contentColor = tierFg,
            )
        }

        // Status Badges Row
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            StatusBadgePill(
                text = "Peluang ${item.passingChancePct}%",
                containerColor = if (item.passingChancePct >= 50) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                contentColor = if (item.passingChancePct >= 50) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
            )
            StatusBadgePill(
                text = "Kuota 2026: ${item.position.quota2026}",
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurface,
            )
            StatusBadgePill(
                text = item.trendDirection.label,
                icon = when (item.trendDirection) {
                    HistoricalTrendDirection.MENURUN -> Icons.AutoMirrored.Filled.TrendingDown
                    HistoricalTrendDirection.STABIL -> Icons.AutoMirrored.Filled.TrendingFlat
                    HistoricalTrendDirection.MENINGKAT -> Icons.AutoMirrored.Filled.TrendingUp
                },
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!item.isEligible) {
                StatusBadgePill(
                    text = "Belum Memenuhi Syarat",
                    containerColor = MaterialTheme.colorScheme.errorContainer,
                    contentColor = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        }

        // Probability Progress Bar & Cutoff Comparison
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = "Estimasi Peluang Lolos Berdasarkan Rasio dan Profil",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = "Ambang SKD Historis: ${item.historicalMedianCutoffSkd}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            LinearProgressIndicator(
                progress = { (item.passingChancePct / 100f).coerceIn(0.05f, 1f) },
                color = when {
                    !item.isEligible -> MaterialTheme.colorScheme.error
                    item.passingChancePct >= 55 -> MaterialTheme.colorScheme.tertiary
                    item.passingChancePct >= 35 -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.secondary
                },
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
        }

        // Historical Cycle Mini Strip (2021 -> 2023 -> 2024)
        Surface(
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "Jejak Rasio Historis BKN (Pelamar / Formasi)",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    item.position.historicalCycles.forEach { cycle ->
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.weight(1f),
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = "${cycle.year}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    text = FormationMappingEngine.formatRatio(cycle.ratio),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "${cycle.applicants}/${cycle.quota}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Key Personalized Advantage / Blocker Summary
        if (item.eligibilityBlockers.isNotEmpty()) {
            item.eligibilityBlockers.forEach { blocker ->
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 2.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = blocker,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        } else {
            item.activeAdvantages.take(2).forEach { adv ->
                Row(verticalAlignment = Alignment.Top) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier
                            .size(16.dp)
                            .padding(top = 2.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = adv,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        // Expandable Deep Dive: Barrier Factors, TMS Risk, Salary
        AnimatedVisibility(
            visible = expanded,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Text(
                    text = "Mengapa Pesaing Lebih Sedikit:",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                )
                item.position.barrierFactors.forEach { factor ->
                    Text(factor, style = MaterialTheme.typography.bodySmall)
                }
                item.position.specialAdvantageNote?.let { note ->
                    Text(
                        text = "Catatan Strategis: $note",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    )
                }
                Text(
                    text = "Risiko Gugur Administrasi (TMS): ${item.position.tmsRiskNote}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = "Jenjang dibuka ${item.position.educationLevels.joinToString { it.name.replace("_", "-") }}, kisaran gaji ${item.position.salaryRangeLabel}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Action Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            TextButton(
                onClick = { expanded = !expanded },
                modifier = Modifier.height(48.dp),
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (expanded) "Tutup Detail" else "Detail dan Risiko TMS")
            }

            OutlinedButton(
                onClick = onSelect,
                enabled = !isActiveTarget,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("pick_position_${item.position.id}"),
            ) {
                Text(if (isActiveTarget) "Target Aktif" else "Pilih Jabatan Ini")
            }
        }
    }
}
