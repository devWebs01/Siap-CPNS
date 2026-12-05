package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.model.CpnsQuestion
import com.example.model.Subtest
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.CpnsTextStyles
import com.example.ui.theme.SiapCpnsTheme

@Composable
fun CatSimulationContent(
    questions: List<CpnsQuestion>,
    currentIndex: Int,
    selectedAnswers: Map<Int, Int>,
    flaggedIndices: Map<Int, Boolean>,
    remainingSeconds: Int,
    questionElapsedSeconds: Int,
    showScratchpadOverlay: Boolean,
    isPromptCollapsed: Boolean,
    strokes: List<List<Offset>>,
    currentStroke: List<Offset>,
    onUpdateStroke: (List<Offset>) -> Unit,
    onCommitStroke: () -> Unit,
    onClearStrokes: () -> Unit,
    onCloseScratchpad: () -> Unit,
    onTogglePromptCollapse: () -> Unit,
    onJumpToIndex: (Int) -> Unit,
    onSelectOption: (Int) -> Unit,
) {
    val question = questions[currentIndex]
    val chosen = selectedAnswers[currentIndex]
    val answeredCount = selectedAnswers.size
    val flaggedCount = flaggedIndices.count { it.value }
    val unansweredCount = (questions.size - answeredCount).coerceAtLeast(0)

    val remMin = (remainingSeconds / 60).toString().padStart(2, '0')
    val remSec = (remainingSeconds % 60).toString().padStart(2, '0')

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Top Telemetry Bar: Countdown + Dijawab / Ragu / Belum
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Sisa Waktu CAT BKN",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "$remMin:$remSec",
                        style = CpnsTextStyles.timerStyle,
                        color = if (remainingSeconds <= 300) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    CatTelemetryCounter(
                        label = "Dijawab: $answeredCount",
                        bg = MaterialTheme.colorScheme.tertiaryContainer,
                        fg = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    CatTelemetryCounter(
                        label = "Ragu: $flaggedCount",
                        bg = MaterialTheme.colorScheme.secondaryContainer,
                        fg = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    CatTelemetryCounter(
                        label = "Belum: $unansweredCount",
                        bg = MaterialTheme.colorScheme.surfaceVariant,
                        fg = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Horizontal Question Number Strip (1..N)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            itemsIndexed(questions) { qIdx, _ ->
                val isCurrent = qIdx == currentIndex
                val isAnswered = selectedAnswers.containsKey(qIdx)
                val isFlag = flaggedIndices[qIdx] == true
                val bg = when {
                    isCurrent -> MaterialTheme.colorScheme.primary
                    isFlag -> MaterialTheme.colorScheme.secondaryContainer
                    isAnswered -> MaterialTheme.colorScheme.tertiaryContainer
                    else -> MaterialTheme.colorScheme.surface
                }
                val fg = when {
                    isCurrent -> MaterialTheme.colorScheme.onPrimary
                    isFlag -> MaterialTheme.colorScheme.onSecondaryContainer
                    isAnswered -> MaterialTheme.colorScheme.onTertiaryContainer
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Surface(
                    onClick = { onJumpToIndex(qIdx) },
                    shape = RoundedCornerShape(8.dp),
                    color = bg,
                    border = BorderStroke(1.dp, if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                ) {
                    Text(
                        text = "${qIdx + 1}",
                        style = CpnsTextStyles.timerStyle,
                        color = fg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }
        }

        // Minute 95+ Warning
        if (remainingSeconds <= 600) {
            Surface(
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
            ) {
                Text(
                    text = if (remainingSeconds <= 300) {
                        "Waktu tersisa 5 menit. Tinjau soal bertanda ragu-ragu dan hindari mengubah jawaban TKP secara impulsif."
                    } else {
                        "Waktu tersisa 10 menit. Pertahankan jawaban TKP awal dan tuntaskan soal bertanda ragu-ragu."
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusBadgePill(
                text = "Soal ${currentIndex + 1}, ${question.subtest.code}",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = "${questionElapsedSeconds}d di butir ini",
                style = CpnsTextStyles.timerStyle,
                color = if (questionElapsedSeconds >= 60) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        QuestionCardWithScratchpad(
            question = question,
            isPromptCollapsed = isPromptCollapsed,
            showScratchpadOverlay = showScratchpadOverlay,
            strokes = strokes,
            currentStroke = currentStroke,
            onTogglePromptCollapse = onTogglePromptCollapse,
            onUpdateStroke = onUpdateStroke,
            onCommitStroke = onCommitStroke,
            onClearStrokes = onClearStrokes,
            onCloseScratchpad = onCloseScratchpad,
        )

        val letters = listOf("A", "B", "C", "D", "E")
        question.options.forEachIndexed { idx, optionText ->
            TactileOptionRow(
                letter = letters.getOrElse(idx) { "${idx + 1}" },
                text = optionText,
                isSelected = chosen == idx,
                showCorrectness = false, // Exam mode hides correctness until finish
                isCorrectOption = false,
                enabled = true,
                optionGridCell = question.figuralMatrix?.optionGrids?.getOrNull(idx),
                onClick = { onSelectOption(idx) },
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatNumberGridBottomSheet(
    totalQuestions: Int,
    currentIndex: Int,
    selectedAnswers: Map<Int, Int>,
    flaggedIndices: Map<Int, Boolean>,
    onJump: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "Peta Seluruh Nomor (${selectedAnswers.size}/$totalQuestions terisi)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 54.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.height(320.dp),
            ) {
                items((0 until totalQuestions).toList()) { qIdx ->
                    val isAnswered = selectedAnswers.containsKey(qIdx)
                    val isFlag = flaggedIndices[qIdx] == true
                    Surface(
                        onClick = { onJump(qIdx) },
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            if (qIdx == currentIndex) 2.dp else 1.dp,
                            if (qIdx == currentIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                        ),
                        color = when {
                            isFlag -> MaterialTheme.colorScheme.secondaryContainer
                            isAnswered -> MaterialTheme.colorScheme.tertiaryContainer
                            else -> MaterialTheme.colorScheme.surfaceVariant
                        },
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "${qIdx + 1}" + if (isFlag) "?" else "",
                                style = CpnsTextStyles.timerStyle,
                            )
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CatTelemetryCounter(
    label: String,
    bg: androidx.compose.ui.graphics.Color,
    fg: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(8.dp),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = label, style = CpnsTextStyles.timerStyle, color = fg, maxLines = 1)
        }
    }
}

@Preview(name = "1. Small Phone 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "2. Standard Phone 390dp", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "3. Large Font Accessibility", widthDp = 360, heightDp = 800, fontScale = 1.3f, showBackground = true)
@Preview(name = "4. Tablet / Foldable 840dp", widthDp = 840, heightDp = 600, showBackground = true)
@Composable
private fun CatSimulationMultiDevicePreview() {
    val sampleQuestions = remember {
        List(110) { idx ->
            CpnsQuestion(
                id = "cat_${idx + 1}",
                subtest = when {
                    idx < 30 -> Subtest.TWK
                    idx < 65 -> Subtest.TIU
                    else -> Subtest.TKP
                },
                topicId = "cat_sample",
                topicLabel = "TWK Empat Konsensus Kebangsaan",
                isNew2026Pattern = true,
                prompt = "Seorang ASN baru di unit vertikal daerah menemukan ketidaksesuaian prosedur pelayanan digital yang berpotensi merugikan publik. Berdasarkan prinsip Empat Konsensus Kebangsaan dan etika ASN, langkah pertama paling tepat adalah…",
                options = listOf(
                    "Melaporkan temuan melalui saluran pengawasan internal disertai bukti terverifikasi",
                    "Membagikan ke grup media sosial agar segera mendapat perhatian publik",
                    "Membiarkan saja karena merupakan wewenang pimpinan sebelumnya",
                    "Mengubah sistem secara sepihak tanpa koordinasi unit TI",
                    "Menunggu laporan masyarakat masuk terlebih dahulu",
                ),
                correctIndex = 0,
                explanation = "Langkah prosedural melalui saluran pengawasan internal menjaga integritas layanan publik.",
                recommendedSeconds = 54,
            )
        }
    }
    val answers = remember {
        mutableStateMapOf<Int, Int>().apply {
            for (i in 0 until 32) put(i, 0)
        }
    }
    val flags = remember {
        mutableStateMapOf<Int, Boolean>(12 to true, 19 to true, 27 to true)
    }
    var currentIdx by remember { mutableIntStateOf(32) }
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }

    SiapCpnsTheme {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                Surface(color = MaterialTheme.colorScheme.surface) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = { if (currentIdx > 0) currentIdx-- },
                                modifier = Modifier.weight(1f).height(48.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            ) { Text("Sebelumnya", maxLines = 1) }
                            OutlinedButton(
                                onClick = { flags[currentIdx] = !(flags[currentIdx] ?: false) },
                                modifier = Modifier.weight(0.95f).height(48.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            ) { Text("Ragu-ragu", maxLines = 1) }
                            Button(
                                onClick = { if (currentIdx < sampleQuestions.lastIndex) currentIdx++ },
                                modifier = Modifier.weight(1.15f).height(48.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp),
                            ) { Text("Simpan dan Lanjutkan", maxLines = 1) }
                        }
                    }
                }
            },
        ) { padding ->
            Box(modifier = Modifier.padding(padding)) {
                CatSimulationContent(
                    questions = sampleQuestions,
                    currentIndex = currentIdx,
                    selectedAnswers = answers,
                    flaggedIndices = flags,
                    remainingSeconds = 5985, // 99:45
                    questionElapsedSeconds = 21,
                    showScratchpadOverlay = false,
                    isPromptCollapsed = false,
                    strokes = strokes,
                    currentStroke = currentStroke,
                    onUpdateStroke = { currentStroke = it },
                    onCommitStroke = {},
                    onClearStrokes = {},
                    onCloseScratchpad = {},
                    onTogglePromptCollapse = {},
                    onJumpToIndex = { currentIdx = it },
                    onSelectOption = { answers[currentIdx] = it },
                )
            }
        }
    }
}
