package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.model.CpnsQuestion
import com.example.model.SessionType
import com.example.model.SkillTier
import com.example.model.StudySessionRecord
import com.example.model.Subtest
import com.example.model.UserStudyProfile
import com.example.ui.AiStreamState
import com.example.ui.components.AiResponseBox
import com.example.ui.components.EditorialCard
import com.example.ui.components.FiguralMatrixBoard
import com.example.ui.components.MatrixOptionPreview
import com.example.ui.components.RadarAxisMetric
import com.example.ui.components.StatusBadgePill
import com.example.ui.components.TierRadarChart
import com.example.ui.theme.CpnsTextStyles
import com.example.ui.theme.SiapCpnsTheme
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActiveQuizScreen(
    title: String,
    sessionType: SessionType,
    questions: List<CpnsQuestion>,
    totalMinutesBudget: Int,
    totalSecondsOverride: Int? = null,
    isExamMode: Boolean,
    isSpeedDrill: Boolean = false,
    profile: UserStudyProfile,
    bridgingAiState: AiStreamState,
    bridgingEvalAiState: AiStreamState,
    onRequestBridgingForBlock: (String) -> Unit,
    onEvaluateBridgingAnswer: (String, String) -> Unit,
    onLaunchRemediation: (Subtest) -> Unit,
    onFinishSession: (Map<Int, Int>, Int, Int, (StudySessionRecord) -> Unit) -> Unit,
    onExit: () -> Unit,
) {
    BackHandler { onExit() }

    var currentIndex by remember { mutableIntStateOf(0) }
    val selectedAnswers = remember { mutableStateMapOf<Int, Int>() }
    val answerSwitchCounts = remember { mutableStateMapOf<Int, Int>() }
    val flaggedIndices = remember { mutableStateMapOf<Int, Boolean>() }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var questionElapsed by remember { mutableIntStateOf(0) }
    var showExplanation by remember { mutableStateOf(false) }
    var showScratchpadOverlay by remember { mutableStateOf(false) }
    var isPromptCollapsed by remember { mutableStateOf(false) }
    var showNumberGridSheet by remember { mutableStateOf(false) }
    var showBridgingBottomSheet by remember { mutableStateOf(false) }
    var completedResult by remember { mutableStateOf<StudySessionRecord?>(null) }

    val strokes = remember(currentIndex) { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember(currentIndex) { mutableStateOf<List<Offset>>(emptyList()) }

    val totalBudgetSeconds = totalSecondsOverride ?: (totalMinutesBudget * 60)

    fun countTkpSwitchNoise(): Int = answerSwitchCounts.count { (qIdx, switches) ->
        questions.getOrNull(qIdx)?.subtest == Subtest.TKP && switches >= 2
    }

    fun finishCurrentQuiz() {
        onFinishSession(selectedAnswers.toMap(), elapsedSeconds, countTkpSwitchNoise()) { rec ->
            completedResult = rec
            if (sessionType == SessionType.INTERLEAVED_DRILL) {
                val mainTopic = questions.firstOrNull()?.topicLabel ?: "Kisi-Kisi CPNS 2026"
                onRequestBridgingForBlock(mainTopic)
                showBridgingBottomSheet = true
            }
        }
    }

    LaunchedEffect(completedResult) {
        while (completedResult == null) {
            delay(1000L)
            elapsedSeconds++
            questionElapsed++
            if (isExamMode && elapsedSeconds >= totalBudgetSeconds) {
                finishCurrentQuiz()
                break
            }
        }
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
                    title = {
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            val remaining = (totalBudgetSeconds - elapsedSeconds).coerceAtLeast(0)
                            val min = remaining / 60
                            val sec = remaining % 60
                            Text(
                                text = "Soal ${currentIndex + 1}/${questions.size} • Sisa ${min}:${sec.toString().padStart(2, '0')}",
                                style = CpnsTextStyles.timerStyle,
                                color = if (remaining <= 300) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onExit) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                        }
                    },
                    actions = {
                        if (completedResult == null) {
                            TextButton(
                                onClick = { showScratchpadOverlay = !showScratchpadOverlay },
                                modifier = Modifier.testTag("toggle_scratchpad_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = "Coretan",
                                    tint = if (showScratchpadOverlay) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Coretan",
                                    color = if (showScratchpadOverlay) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.primary,
                                )
                            }
                            if (questions.size > 5) {
                                IconButton(
                                    onClick = { showNumberGridSheet = true },
                                    modifier = Modifier.testTag("open_number_grid_button"),
                                ) {
                                    Icon(Icons.Filled.GridView, contentDescription = "Daftar Nomor")
                                }
                            }
                            if (isExamMode) {
                                TextButton(
                                    onClick = { finishCurrentQuiz() },
                                    modifier = Modifier.testTag("finish_exam_top_button"),
                                ) {
                                    Text("Selesai")
                                }
                            }
                        }
                    },
                )
                val progressFraction = (currentIndex + 1).toFloat() / questions.size.toFloat()
                LinearProgressIndicator(
                    progress = { progressFraction },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                )
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
            }
        },
        bottomBar = {
            if (completedResult == null) {
                val question = questions[currentIndex]
                val suggestFlag = (!isExamMode && questionElapsed >= 60) ||
                    (isExamMode && questionElapsed >= 60 && question.subtest == Subtest.TIU)
                val isFlagged = flaggedIndices[currentIndex] == true

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .navigationBarsPadding()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (currentIndex > 0) {
                                        currentIndex--
                                        questionElapsed = 0
                                        isPromptCollapsed = false
                                        showExplanation = !isExamMode && selectedAnswers.containsKey(currentIndex)
                                    }
                                },
                                enabled = currentIndex > 0,
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(52.dp),
                            ) {
                                Text("Sebelumnya", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }

                            OutlinedButton(
                                onClick = {
                                    flaggedIndices[currentIndex] = !isFlagged
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    containerColor = if (isFlagged || suggestFlag) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        Color.Transparent
                                    },
                                    contentColor = if (isFlagged || suggestFlag) {
                                        MaterialTheme.colorScheme.onSecondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(0.95f)
                                    .height(52.dp),
                            ) {
                                Icon(
                                    imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Filled.OutlinedFlag,
                                    contentDescription = "Tandai Ragu-Ragu",
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isFlagged) "Ditandai" else "Ragu-Ragu", maxLines = 1)
                            }

                            Button(
                                onClick = {
                                    if (currentIndex < questions.lastIndex) {
                                        currentIndex++
                                        questionElapsed = 0
                                        isPromptCollapsed = false
                                        showExplanation = !isExamMode && selectedAnswers.containsKey(currentIndex)
                                    } else {
                                        finishCurrentQuiz()
                                    }
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier
                                    .weight(1.15f)
                                    .height(52.dp)
                                    .testTag(if (currentIndex < questions.lastIndex) "next_question_button" else "finish_quiz_button"),
                            ) {
                                Text(
                                    text = if (currentIndex < questions.lastIndex) "Simpan & Lanjutkan" else "Selesai & Skor",
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val result = completedResult
            if (result != null) {
                if (sessionType == SessionType.DIAGNOSTIC_2026) {
                    DiagnosticResultScreen(
                        result = result,
                        profile = profile,
                        onStartDayOne = onExit,
                    )
                } else {
                    QuizResultSummary(
                        result = result,
                        profile = profile,
                        questions = questions,
                        selectedAnswers = selectedAnswers.toMap(),
                        onLaunchRemediation = { subtest ->
                            onExit()
                            onLaunchRemediation(subtest)
                        },
                        onClose = onExit,
                    )
                }
            } else {
                val question = questions[currentIndex]
                val chosen = selectedAnswers[currentIndex]
                val remainingTotal = (totalBudgetSeconds - elapsedSeconds).coerceAtLeast(0)
                val speedDrillLocked = isSpeedDrill && questionElapsed > 45 && !showExplanation

                if (isExamMode) {
                    CatSimulationContent(
                        questions = questions,
                        currentIndex = currentIndex,
                        selectedAnswers = selectedAnswers,
                        flaggedIndices = flaggedIndices,
                        remainingSeconds = remainingTotal,
                        questionElapsedSeconds = questionElapsed,
                        showScratchpadOverlay = showScratchpadOverlay,
                        isPromptCollapsed = isPromptCollapsed,
                        strokes = strokes,
                        currentStroke = currentStroke,
                        onUpdateStroke = { currentStroke = it },
                        onCommitStroke = {
                            if (currentStroke.isNotEmpty()) {
                                strokes.add(currentStroke)
                                currentStroke = emptyList()
                            }
                        },
                        onClearStrokes = {
                            strokes.clear()
                            currentStroke = emptyList()
                        },
                        onCloseScratchpad = { showScratchpadOverlay = false },
                        onTogglePromptCollapse = { isPromptCollapsed = !isPromptCollapsed },
                        onJumpToIndex = { qIdx ->
                            currentIndex = qIdx
                            questionElapsed = 0
                            isPromptCollapsed = false
                        },
                        onSelectOption = { idx ->
                            val prev = selectedAnswers[currentIndex]
                            if (prev != null && prev != idx) {
                                answerSwitchCounts[currentIndex] = (answerSwitchCounts[currentIndex] ?: 0) + 1
                            }
                            selectedAnswers[currentIndex] = idx
                        },
                    )
                } else {
                    PracticeWorkspaceContent(
                        question = question,
                        currentIndex = currentIndex,
                        totalQuestions = questions.size,
                        chosenOption = chosen,
                        questionElapsedSeconds = questionElapsed,
                        showExplanation = showExplanation,
                        speedDrillLocked = speedDrillLocked,
                        showScratchpadOverlay = showScratchpadOverlay,
                        isPromptCollapsed = isPromptCollapsed,
                        strokes = strokes,
                        currentStroke = currentStroke,
                        onUpdateStroke = { currentStroke = it },
                        onCommitStroke = {
                            if (currentStroke.isNotEmpty()) {
                                strokes.add(currentStroke)
                                currentStroke = emptyList()
                            }
                        },
                        onClearStrokes = {
                            strokes.clear()
                            currentStroke = emptyList()
                        },
                        onCloseScratchpad = { showScratchpadOverlay = false },
                        onTogglePromptCollapse = { isPromptCollapsed = !isPromptCollapsed },
                        onSkipQuestion = {
                            if (currentIndex < questions.lastIndex) {
                                flaggedIndices[currentIndex] = true
                                currentIndex++
                                questionElapsed = 0
                                isPromptCollapsed = false
                                showExplanation = selectedAnswers.containsKey(currentIndex)
                            }
                        },
                        onSelectOption = { idx ->
                            val prev = selectedAnswers[currentIndex]
                            if (prev != null && prev != idx) {
                                answerSwitchCounts[currentIndex] = (answerSwitchCounts[currentIndex] ?: 0) + 1
                            }
                            selectedAnswers[currentIndex] = idx
                            showExplanation = true
                        },
                    )
                }
            }
        }
    }

    if (showNumberGridSheet) {
        CatNumberGridBottomSheet(
            totalQuestions = questions.size,
            currentIndex = currentIndex,
            selectedAnswers = selectedAnswers,
            flaggedIndices = flaggedIndices,
            onJump = { qIdx ->
                currentIndex = qIdx
                questionElapsed = 0
                isPromptCollapsed = false
                showExplanation = !isExamMode && selectedAnswers.containsKey(qIdx)
                showNumberGridSheet = false
            },
            onDismiss = { showNumberGridSheet = false },
        )
    }

    if (showBridgingBottomSheet) {
        var bridgingAnswerText by remember { mutableStateOf("") }
        ModalBottomSheet(
            onDismissRequest = { showBridgingBottomSheet = false },
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Penghubung Konsep & Imajinasi AI", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "Kaitkan materi blok belajar barusan dengan kasus nyata ASN 2026:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AiResponseBox(state = bridgingAiState)
                val scenarioText = (bridgingAiState as? AiStreamState.Success)?.text
                if (!scenarioText.isNullOrBlank()) {
                    OutlinedTextField(
                        value = bridgingAnswerText,
                        onValueChange = { bridgingAnswerText = it },
                        label = { Text("Tulis jawaban 2–3 kalimat Anda…") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { onEvaluateBridgingAnswer(scenarioText, bridgingAnswerText) },
                        enabled = bridgingAnswerText.isNotBlank() && bridgingEvalAiState !is AiStreamState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                    ) {
                        Text("Evaluasi 3 Rubrik AI (<=80 Kata)")
                    }
                    AiResponseBox(state = bridgingEvalAiState)
                }
                OutlinedButton(
                    onClick = { showBridgingBottomSheet = false },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                ) {
                    Text("Selesai & Lihat Ringkasan Blok")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun PracticeWorkspaceContent(
    question: CpnsQuestion,
    currentIndex: Int,
    totalQuestions: Int,
    chosenOption: Int?,
    questionElapsedSeconds: Int,
    showExplanation: Boolean,
    speedDrillLocked: Boolean,
    showScratchpadOverlay: Boolean,
    isPromptCollapsed: Boolean,
    strokes: List<List<Offset>>,
    currentStroke: List<Offset>,
    onUpdateStroke: (List<Offset>) -> Unit,
    onCommitStroke: () -> Unit,
    onClearStrokes: () -> Unit,
    onCloseScratchpad: () -> Unit,
    onTogglePromptCollapse: () -> Unit,
    onSkipQuestion: () -> Unit,
    onSelectOption: (Int) -> Unit,
) {
    val isAmberPace = questionElapsedSeconds in 46..59
    val isRedPace = questionElapsedSeconds >= 60

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Topic Tag + Tabular Per-Item Timer (00:42 / 01:00)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            StatusBadgePill(
                text = "${question.subtest.code} • ${question.topicLabel}",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )

            val minItem = questionElapsedSeconds / 60
            val secItem = questionElapsedSeconds % 60
            val budgetMin = question.recommendedSeconds / 60
            val budgetSec = question.recommendedSeconds % 60
            val timerText = "${minItem.toString().padStart(2, '0')}:${secItem.toString().padStart(2, '0')} / " +
                "${budgetMin.toString().padStart(2, '0')}:${budgetSec.toString().padStart(2, '0')}"

            Surface(
                color = when {
                    isRedPace -> MaterialTheme.colorScheme.errorContainer
                    isAmberPace -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                },
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(
                    1.dp,
                    when {
                        isRedPace -> MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                        isAmberPace -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.5f)
                        else -> MaterialTheme.colorScheme.outlineVariant
                    }
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = when {
                            isRedPace -> MaterialTheme.colorScheme.error
                            isAmberPace -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier.size(14.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = timerText,
                        style = CpnsTextStyles.timerStyle,
                        color = when {
                            isRedPace -> MaterialTheme.colorScheme.error
                            isAmberPace -> MaterialTheme.colorScheme.secondary
                            else -> MaterialTheme.colorScheme.onSurface
                        },
                    )
                }
            }
        }

        if (isRedPace || speedDrillLocked) {
            Surface(
                color = if (speedDrillLocked) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = if (speedDrillLocked) {
                            "Speed-Drill: Opsi terkunci di detik ke-45! Tandai & Lewati."
                        } else {
                            "Batas 60 detik putaran pertama terlampaui. Tandai Ragu-Ragu & lewati?"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (speedDrillLocked) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.weight(1f),
                    )
                    if (currentIndex < totalQuestions - 1) {
                        TextButton(onClick = onSkipQuestion) {
                            Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Lewati")
                        }
                    }
                }
            }
        }

        // Question Card + Interactive Floating Scratchpad Canvas Overlay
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

        // 5 Tactile Radio-Style Option Rows with Spring Physics
        val letters = listOf("A", "B", "C", "D", "E")
        question.options.forEachIndexed { idx, optionText ->
            val isSelected = chosenOption == idx
            val isCorrectOption = idx == question.correctIndex
            TactileOptionRow(
                letter = letters.getOrElse(idx) { "${idx + 1}" },
                text = optionText,
                isSelected = isSelected,
                showCorrectness = showExplanation,
                isCorrectOption = isCorrectOption,
                enabled = !speedDrillLocked,
                optionGridCell = question.figuralMatrix?.optionGrids?.getOrNull(idx),
                onClick = { onSelectOption(idx) },
            )
        }

        // Flat Hairline Explanation Surface (no nested card)
        if (showExplanation) {
            val tkpScoreText = if (question.subtest == Subtest.TKP && chosenOption != null && chosenOption in question.tkpWeights.indices) {
                "Skor Pilihan Anda: ${question.tkpWeights[chosenOption]}/5. "
            } else ""
            EditorialCard(
                containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                borderColor = MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f),
                contentPadding = 14.dp,
            ) {
                Text("Pembahasan Logika 2026 & Pembedah Pengecoh", style = MaterialTheme.typography.titleSmall)
                Text("$tkpScoreText${question.explanation}", style = MaterialTheme.typography.bodySmall)
                if (question.subtest != Subtest.TKP) {
                    val distractorIndices = question.options.indices.filter { it != question.correctIndex }.take(2)
                    Text(
                        text = "Mengapa Pengecoh Salah (${distractorIndices.joinToString(" & ") { letters[it] }}): Pengecoh mengandalkan asumsi luar premis atau mengabaikan batasan regulasi 2026.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
fun QuestionCardWithScratchpad(
    question: CpnsQuestion,
    isPromptCollapsed: Boolean,
    showScratchpadOverlay: Boolean,
    strokes: List<List<Offset>>,
    currentStroke: List<Offset>,
    onTogglePromptCollapse: () -> Unit,
    onUpdateStroke: (List<Offset>) -> Unit,
    onCommitStroke: () -> Unit,
    onClearStrokes: () -> Unit,
    onCloseScratchpad: () -> Unit,
) {
    val isLongPrompt = question.prompt.length > 160
    Box(modifier = Modifier.fillMaxWidth()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text(
                    text = question.prompt,
                    style = CpnsTextStyles.passageStyle,
                    maxLines = if (isLongPrompt && isPromptCollapsed) 3 else Int.MAX_VALUE,
                    overflow = TextOverflow.Ellipsis,
                )
                if (isLongPrompt) {
                    TextButton(
                        onClick = onTogglePromptCollapse,
                        contentPadding = PaddingValues(0.dp),
                        modifier = Modifier.height(34.dp),
                    ) {
                        Icon(
                            imageVector = if (isPromptCollapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isPromptCollapsed) "Lihat Teks Soal Lengkap" else "Lipat Teks Soal",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    }
                }
                if (question.figuralMatrix != null && !isPromptCollapsed) {
                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        FiguralMatrixBoard(spec = question.figuralMatrix)
                    }
                }
            }
        }

        if (showScratchpadOverlay) {
            val inkColor = MaterialTheme.colorScheme.primary
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.78f))
                    .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(14.dp))
                    .pointerInput(question.id) {
                        detectDragGestures(
                            onDragStart = { start -> onUpdateStroke(listOf(start)) },
                            onDrag = { change, _ ->
                                change.consume()
                                onUpdateStroke(currentStroke + change.position)
                            },
                            onDragEnd = { onCommitStroke() },
                            onDragCancel = { onCommitStroke() },
                        )
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    fun drawPts(pts: List<Offset>) {
                        if (pts.size < 2) return
                        val p = Path().apply {
                            moveTo(pts.first().x, pts.first().y)
                            for (i in 1 until pts.size) lineTo(pts[i].x, pts[i].y)
                        }
                        drawPath(
                            path = p,
                            color = inkColor,
                            style = Stroke(width = 5f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                    strokes.forEach { drawPts(it) }
                    drawPts(currentStroke)
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Surface(
                        onClick = onClearStrokes,
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Clear, contentDescription = "Hapus Coretan", modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Hapus", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Surface(
                        onClick = onCloseScratchpad,
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Selesai", tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Selesai", style = MaterialTheme.typography.labelSmall, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TactileOptionRow(
    letter: String,
    text: String,
    isSelected: Boolean,
    showCorrectness: Boolean,
    isCorrectOption: Boolean,
    enabled: Boolean,
    optionGridCell: com.example.model.MatrixCell? = null,
    onClick: () -> Unit,
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 0.99f else 1f,
        animationSpec = spring(dampingRatio = 0.75f, stiffness = 400f),
        label = "option_spring",
    )

    val borderColor = when {
        showCorrectness && isCorrectOption -> MaterialTheme.colorScheme.tertiary
        showCorrectness && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
        isSelected -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.outlineVariant
    }

    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, borderColor),
        color = when {
            !enabled -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
            showCorrectness && isCorrectOption -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.35f)
            isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
            else -> MaterialTheme.colorScheme.surface
        },
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                shape = RoundedCornerShape(8.dp),
            ) {
                Text(
                    text = letter,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            if (optionGridCell != null) {
                MatrixOptionPreview(cell = optionGridCell)
                Spacer(modifier = Modifier.width(10.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DiagnosticResultScreen(
    result: StudySessionRecord,
    profile: UserStudyProfile,
    onStartDayOne: () -> Unit,
) {
    val tier = when {
        result.totalScore >= 410L && result.passedGate -> SkillTier.LANJUTAN
        result.totalScore >= 355L && result.passedGate -> SkillTier.MENENGAH
        else -> SkillTier.PEMULA
    }
    val speedRatio = (45f / result.avgSecondsPerItem.coerceAtLeast(25L).toFloat()).coerceIn(0.25f, 1f)
    val tkpRatio = (result.tkpScore.toFloat() / 225f).coerceIn(0.2f, 1f)
    val radarMetrics = listOf(
        RadarAxisMetric("TWK", (result.twkScore / 150f).coerceIn(0.2f, 1f), "${result.twkScore}"),
        RadarAxisMetric("TIU", (result.tiuScore / 175f).coerceIn(0.2f, 1f), "${result.tiuScore}"),
        RadarAxisMetric("TKP", tkpRatio, "${result.tkpScore}"),
        RadarAxisMetric("Cepat", speedRatio, "${result.avgSecondsPerItem}d"),
        RadarAxisMetric("TIK", (tkpRatio * 0.95f).coerceIn(0.2f, 1f), if (tkpRatio >= 0.75f) "Kuat" else "Latih"),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        EditorialCard(borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)) {
            StatusBadgePill(
                text = "JALUR DITETAPKAN: ${tier.label.uppercase()}",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = "Proyeksi Awal: ${result.totalScore} / 550",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "${tier.targetScoreLabel} • ${profile.scheduleModeEnum().label}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        EditorialCard {
            Text("Peta Kekuatan 5 Dimensi Kisi-Kisi 2026", style = MaterialTheme.typography.titleMedium)
            TierRadarChart(axes = radarMetrics)
            Text(
                text = result.weaknessSummary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }

        Button(
            onClick = onStartDayOne,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("start_day_one_button"),
        ) {
            Text("Mulai Hari Pertama")
        }
    }
}

@Composable
private fun QuizResultSummary(
    result: StudySessionRecord,
    profile: UserStudyProfile,
    questions: List<CpnsQuestion>,
    selectedAnswers: Map<Int, Int>,
    onLaunchRemediation: (Subtest) -> Unit,
    onClose: () -> Unit,
) {
    val pathway = profile.pathwayEnum()
    val competitivenessProgress = (result.totalScore.toFloat() / 420f).coerceIn(0f, 1f)
    val weakestSubtest = when {
        result.tiuScore < pathway.tiuGate -> Subtest.TIU
        result.twkScore < pathway.twkGate -> Subtest.TWK
        result.tkpScore < pathway.tkpGate -> Subtest.TKP
        result.tiuScore <= result.twkScore -> Subtest.TIU
        else -> Subtest.TWK
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 720.dp)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        EditorialCard(
            containerColor = if (result.passedGate) MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f) else MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
            borderColor = if (result.passedGate) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
        ) {
            Text("LAPIS 1 • GERBANG AMBANG BATAS", style = MaterialTheme.typography.labelSmall)
            Text(
                text = if (result.passedGate) "MEMENUHI GERBANG AMBANG BATAS!" else "BELUM LOLOS AMBANG BATAS SUBTES",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "TWK ${result.twkScore}/${pathway.twkGate} • TIU ${result.tiuScore}/${pathway.tiuGate} • TKP ${result.tkpScore}/${pathway.tkpGate}",
                style = CpnsTextStyles.timerStyle,
            )
            if (!result.passedGate) {
                Text(
                    text = "Gatekeeping Lock 55% aktif pada ${weakestSubtest.code}: kenaikan level topik lain ditahan sampai PG subtes tercapai.",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        EditorialCard {
            Text("LAPIS 2 • DAYA SAING 3X FORMASI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Skor Proyeksi: ${result.totalScore} / 550", style = CpnsTextStyles.scoreStyle)
                Text("Target Aman: 391–410+", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
            }
            LinearProgressIndicator(
                progress = { competitivenessProgress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(999.dp)),
            )
            Text(
                text = "Pemecah seri peringkat (Pasal 28 ayat 6): TKP -> TIU -> TWK. Integrasi akhir: SKD 40% + SKB 60%.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        EditorialCard(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.4f),
            borderColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
        ) {
            Text("LAPIS 3 • REKOMENDASI INTERVENSI OTOMATIS", style = MaterialTheme.typography.labelSmall)
            Text(text = result.weaknessSummary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Button(
                onClick = { onLaunchRemediation(weakestSubtest) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("one_tap_remediation_button"),
            ) {
                Text("1-Ketuk Mulai Paket Penguatan ${weakestSubtest.code}")
            }
        }

        Text("Pembahasan & Pembedah Pengecoh (Skor 5 vs 4):", style = MaterialTheme.typography.titleMedium)
        val letters = listOf("A", "B", "C", "D", "E")
        questions.take(15).forEachIndexed { idx, q ->
            val chosen = selectedAnswers[idx]
            EditorialCard(contentPadding = 14.dp) {
                Text(
                    text = "${idx + 1}. [${q.subtest.code}] ${q.topicLabel}",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "Pilihan Anda: ${chosen?.let { letters.getOrNull(it) } ?: "Kosong"} • Kunci: ${letters.getOrNull(q.correctIndex)}",
                    style = MaterialTheme.typography.labelSmall,
                )
                Text(q.explanation, style = MaterialTheme.typography.bodySmall)
            }
        }

        OutlinedButton(
            onClick = onClose,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
        ) {
            Text("Kembali ke Dasbor")
        }
    }
}

@Preview(name = "1. Small Phone 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "2. Standard Phone 390dp", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "3. Large Font Accessibility", widthDp = 360, heightDp = 800, fontScale = 1.3f, showBackground = true)
@Preview(name = "4. Tablet / Foldable 840dp", widthDp = 840, heightDp = 600, showBackground = true)
@Composable
private fun PracticeWorkspaceScreenPreview() {
    val sampleQ = CpnsQuestion(
        id = "prev_tiu_3var",
        subtest = Subtest.TIU,
        topicId = "tiu_perbandingan_3",
        topicLabel = "TIU • Perbandingan 3 Variabel",
        isNew2026Pattern = true,
        prompt = "Sebuah instansi pusat mengalokasikan anggaran pelatihan digital untuk 3 unit vertikal. Diketahui P = 3/4 dari Rp 240 juta, Q = 25% lebih besar dari 140 juta, dan R = rata-rata P dan Q ditambah 5 juta. Hubungan kuantitatif paling tepat antara P, Q, dan R adalah…",
        options = listOf(
            "P > R > Q",
            "R > P > Q",
            "P = R > Q",
            "Q > R > P",
            "P + Q < 2R - 15 juta",
        ),
        correctIndex = 0,
        explanation = "P = 180 juta, Q = 175 juta, R = (180+175)/2 + 5 = 182,5 juta. Dengan demikian R > P > Q.",
        recommendedSeconds = 60,
    )
    val strokes = remember { mutableStateListOf<List<Offset>>() }
    var currentStroke by remember { mutableStateOf<List<Offset>>(emptyList()) }
    var chosen by remember { mutableStateOf<Int?>(null) }
    var scratchpad by remember { mutableStateOf(false) }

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
                            OutlinedButton(onClick = {}, modifier = Modifier.weight(1f).height(52.dp)) {
                                Text("Sebelumnya")
                            }
                            Button(onClick = {}, modifier = Modifier.weight(1.2f).height(52.dp)) {
                                Text("Simpan & Lanjutkan")
                            }
                        }
                    }
                }
            },
        ) { padding ->
            Column(modifier = Modifier.padding(padding)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Soal 4/15", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { scratchpad = !scratchpad }) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Coretan")
                    }
                }
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outlineVariant)
                PracticeWorkspaceContent(
                    question = sampleQ,
                    currentIndex = 3,
                    totalQuestions = 15,
                    chosenOption = chosen,
                    questionElapsedSeconds = 48, // >45s -> Warning Amber demo
                    showExplanation = chosen != null,
                    speedDrillLocked = false,
                    showScratchpadOverlay = scratchpad,
                    isPromptCollapsed = false,
                    strokes = strokes,
                    currentStroke = currentStroke,
                    onUpdateStroke = { currentStroke = it },
                    onCommitStroke = {
                        if (currentStroke.isNotEmpty()) {
                            strokes.add(currentStroke)
                            currentStroke = emptyList()
                        }
                    },
                    onClearStrokes = {
                        strokes.clear()
                        currentStroke = emptyList()
                    },
                    onCloseScratchpad = { scratchpad = false },
                    onTogglePromptCollapse = {},
                    onSkipQuestion = {},
                    onSelectOption = { chosen = it },
                )
            }
        }
    }
}
