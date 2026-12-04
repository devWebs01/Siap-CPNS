package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.OutlinedFlag
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.Cpns2026Catalog
import com.example.model.CpnsQuestion
import com.example.model.SessionType
import com.example.model.SkillTier
import com.example.model.StudySessionRecord
import com.example.model.Subtest
import com.example.model.UserStudyProfile
import com.example.ui.AiStreamState
import com.example.ui.TeachBackMessage
import com.example.ui.components.FiguralMatrixBoard
import com.example.ui.components.MatrixOptionPreview
import com.example.ui.components.RadarAxisMetric
import com.example.ui.components.TierRadarChart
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
                                style = MaterialTheme.typography.labelSmall,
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
                            IconButton(
                                onClick = { showScratchpadOverlay = !showScratchpadOverlay },
                                modifier = Modifier.testTag("toggle_scratchpad_button"),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Brush,
                                    contentDescription = "Coretan Transparan",
                                    tint = if (showScratchpadOverlay) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            if (questions.size > 5) {
                                IconButton(
                                    onClick = { showNumberGridSheet = true },
                                    modifier = Modifier.testTag("open_number_grid_button"),
                                ) {
                                    Icon(Icons.Filled.GridView, contentDescription = "Daftar Semua Nomor")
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
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
            }
        },
        bottomBar = {
            if (completedResult == null) {
                val question = questions[currentIndex]
                val suggestFlag = !isExamMode && questionElapsed >= 60 ||
                    (isExamMode && questionElapsed >= 60 && question.subtest == Subtest.TIU)
                val isFlagged = flaggedIndices[currentIndex] == true

                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                ) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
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
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Text("<< Sebelumnya", maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier.weight(0.9f),
                        ) {
                            Icon(
                                imageVector = if (isFlagged) Icons.Filled.Flag else Icons.Filled.OutlinedFlag,
                                contentDescription = "Tandai Ragu-Ragu",
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isFlagged) "Ditandai" else "Ragu", maxLines = 1)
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
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag(if (currentIndex < questions.lastIndex) "next_question_button" else "finish_quiz_button"),
                        ) {
                            Text(
                                text = if (currentIndex < questions.lastIndex) "Simpan & Lanjut >>" else "Selesai & Skor",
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
                        questions = questions,
                        selectedAnswers = selectedAnswers.toMap(),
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
                val isAmberPace = questionElapsed in 45..59
                val isRedPace = questionElapsed >= 60
                val speedDrillLocked = isSpeedDrill && questionElapsed > 45 && !showExplanation
                val minute95TkpGuard = isExamMode && remainingTotal <= 600

                val answeredCount = selectedAnswers.size
                val flaggedCount = flaggedIndices.count { it.value }
                val unansweredCount = (questions.size - answeredCount).coerceAtLeast(0)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = 720.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Status counts strip (CAT BKN Mobile)
                    if (questions.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CatStatusChip(
                                label = "Dijawab: $answeredCount",
                                bg = MaterialTheme.colorScheme.tertiaryContainer,
                                fg = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            CatStatusChip(
                                label = "Ragu: $flaggedCount",
                                bg = MaterialTheme.colorScheme.secondaryContainer,
                                fg = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.weight(1f),
                            )
                            CatStatusChip(
                                label = "Belum: $unansweredCount",
                                bg = MaterialTheme.colorScheme.surfaceVariant,
                                fg = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                        }

                        // Horizontal number strip (1..N)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            itemsIndexed(questions) { qIdx, _ ->
                                val isCurrent = qIdx == currentIndex
                                val isAnswered = selectedAnswers.containsKey(qIdx)
                                val isFlag = flaggedIndices[qIdx] == true
                                val chipBg = when {
                                    isFlag -> MaterialTheme.colorScheme.secondaryContainer
                                    isAnswered -> MaterialTheme.colorScheme.tertiaryContainer
                                    else -> MaterialTheme.colorScheme.surfaceVariant
                                }
                                FilterChip(
                                    selected = isCurrent,
                                    onClick = {
                                        currentIndex = qIdx
                                        questionElapsed = 0
                                        isPromptCollapsed = false
                                        showExplanation = !isExamMode && selectedAnswers.containsKey(qIdx)
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = chipBg,
                                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                    ),
                                    label = {
                                        Text(
                                            text = "${qIdx + 1}" + (if (isFlag) "?" else if (isAnswered) "✓" else ""),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    },
                                )
                            }
                        }
                    }

                    // Topic Tag + 45s Amber / 60s Red Pace Timer
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Text(
                                text = "${question.subtest.code} • ${question.topicLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                        Surface(
                            color = when {
                                isRedPace -> MaterialTheme.colorScheme.errorContainer
                                isAmberPace -> MaterialTheme.colorScheme.secondaryContainer
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = RoundedCornerShape(999.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    Icons.Filled.Timer,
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
                                    text = when {
                                        isRedPace -> "${questionElapsed}s (>60d • Lewati!)"
                                        isAmberPace -> "${questionElapsed}s (Hampir batas!)"
                                        else -> "${questionElapsed}s / ${question.recommendedSeconds}s"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        isRedPace -> MaterialTheme.colorScheme.onErrorContainer
                                        isAmberPace -> MaterialTheme.colorScheme.onSecondaryContainer
                                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                )
                            }
                        }
                    }

                    // Skip Discipline Trigger banner
                    if (isRedPace || speedDrillLocked) {
                        Surface(
                            color = if (speedDrillLocked) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(12.dp),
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
                                        "Batas 60 detik putaran pertama terlampaui. Tandai Ragu-Ragu & lanjut?"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (speedDrillLocked) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.weight(1f),
                                )
                                if (currentIndex < questions.lastIndex) {
                                    TextButton(
                                        onClick = {
                                            flaggedIndices[currentIndex] = true
                                            currentIndex++
                                            questionElapsed = 0
                                            isPromptCollapsed = false
                                            showExplanation = !isExamMode && selectedAnswers.containsKey(currentIndex)
                                        }
                                    ) {
                                        Icon(Icons.Filled.SkipNext, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Lewati")
                                    }
                                }
                            }
                        }
                    }

                    // Minute 95+ subtle CAT warning banner
                    if (minute95TkpGuard) {
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.75f),
                            shape = RoundedCornerShape(12.dp),
                        ) {
                            Text(
                                text = if (remainingTotal <= 300) {
                                    "Menit ke-95+ Ruang CAT: Jangan ubah jawaban TKP secara impulsif! Fokus meninjau soal TIU bertanda Ragu-Ragu."
                                } else {
                                    "Sisa <= 10 menit Ruang CAT: Pertahankan jawaban TKP awal dan selesaikan tanda Ragu-Ragu."
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    }

                    // Question Stem + Floating Transparent Scratchpad Overlay (does NOT push A-E options down)
                    val isLongPrompt = question.prompt.length > 180
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = question.prompt,
                                    style = MaterialTheme.typography.bodyLarge,
                                    maxLines = if (isLongPrompt && isPromptCollapsed) 3 else Int.MAX_VALUE,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (isLongPrompt) {
                                    TextButton(
                                        onClick = { isPromptCollapsed = !isPromptCollapsed },
                                        contentPadding = PaddingValues(0.dp),
                                        modifier = Modifier.height(32.dp),
                                    ) {
                                        Icon(
                                            imageVector = if (isPromptCollapsed) Icons.Filled.ExpandMore else Icons.Filled.ExpandLess,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isPromptCollapsed) "Lihat Teks Soal Lengkap" else "Lipat Teks Soal (Fokus Opsi)",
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

                        // Floating Transparent Scratchpad Overlay
                        if (showScratchpadOverlay) {
                            val inkColor = MaterialTheme.colorScheme.secondary
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.72f))
                                    .border(2.dp, MaterialTheme.colorScheme.secondary, RoundedCornerShape(16.dp))
                                    .pointerInput(question.id) {
                                        detectDragGestures(
                                            onDragStart = { start -> currentStroke = listOf(start) },
                                            onDrag = { change, _ ->
                                                change.consume()
                                                currentStroke = currentStroke + change.position
                                            },
                                            onDragEnd = {
                                                if (currentStroke.isNotEmpty()) {
                                                    strokes.add(currentStroke)
                                                    currentStroke = emptyList()
                                                }
                                            },
                                            onDragCancel = { currentStroke = emptyList() },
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
                                        .padding(6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Surface(
                                        onClick = {
                                            strokes.clear()
                                            currentStroke = emptyList()
                                        },
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(Icons.Filled.Clear, contentDescription = "Bersihkan Coretan", modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Hapus", style = MaterialTheme.typography.labelSmall)
                                        }
                                    }
                                    Surface(
                                        onClick = { showScratchpadOverlay = false },
                                        shape = RoundedCornerShape(999.dp),
                                        color = MaterialTheme.colorScheme.secondary,
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Icon(Icons.Filled.Close, contentDescription = "Tutup Coretan", tint = Color.White, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text("Tutup", style = MaterialTheme.typography.labelSmall, color = Color.White)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // A-E Thumb-Zone Options
                    val letters = listOf("A", "B", "C", "D", "E")
                    question.options.forEachIndexed { idx, optionText ->
                        val isSelected = chosen == idx
                        val showCorrectness = !isExamMode && showExplanation
                        val isCorrectOption = idx == question.correctIndex
                        val borderColor = when {
                            showCorrectness && isCorrectOption -> MaterialTheme.colorScheme.tertiary
                            showCorrectness && isSelected && !isCorrectOption -> MaterialTheme.colorScheme.error
                            isSelected -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.outlineVariant
                        }

                        Surface(
                            onClick = {
                                val prev = selectedAnswers[currentIndex]
                                if (prev != null && prev != idx) {
                                    answerSwitchCounts[currentIndex] = (answerSwitchCounts[currentIndex] ?: 0) + 1
                                }
                                selectedAnswers[currentIndex] = idx
                                if (!isExamMode) showExplanation = true
                            },
                            enabled = !speedDrillLocked,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
                            color = when {
                                speedDrillLocked -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
                                isSelected -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            modifier = Modifier.fillMaxWidth(),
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
                                        text = letters.getOrElse(idx) { "${idx + 1}" },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                val optionGrid = question.figuralMatrix?.optionGrids?.getOrNull(idx)
                                if (optionGrid != null) {
                                    MatrixOptionPreview(cell = optionGrid)
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                Text(
                                    text = optionText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }

                    // Structured Explanation with Top 2 Distractors / TKP 5-vs-4
                    if (!isExamMode && showExplanation) {
                        val tkpScoreText = if (question.subtest == Subtest.TKP && chosen != null && chosen in question.tkpWeights.indices) {
                            "Skor Pilihan Anda: ${question.tkpWeights[chosen]}/5. "
                        } else ""
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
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
            }
        }
    }

    // Modal Grid Semua Nomor (1..110)
    if (showNumberGridSheet) {
        ModalBottomSheet(onDismissRequest = { showNumberGridSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Peta Seluruh Nomor (${selectedAnswers.size}/${questions.size} terisi)", style = MaterialTheme.typography.titleMedium)
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 54.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.height(320.dp),
                ) {
                    items(questions.indices.toList()) { qIdx ->
                        val isAnswered = selectedAnswers.containsKey(qIdx)
                        val isFlag = flaggedIndices[qIdx] == true
                        Surface(
                            onClick = {
                                currentIndex = qIdx
                                questionElapsed = 0
                                isPromptCollapsed = false
                                showExplanation = !isExamMode && selectedAnswers.containsKey(qIdx)
                                showNumberGridSheet = false
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(if (qIdx == currentIndex) 2.dp else 1.dp, if (qIdx == currentIndex) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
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
                                    style = MaterialTheme.typography.labelMedium,
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    // Layar 2.3: Bridging Concept & Imagination Bottom Sheet (Auto-triggered after Main Study Block)
    if (showBridgingBottomSheet) {
        var bridgingAnswerText by remember { mutableStateOf("") }
        ModalBottomSheet(onDismissRequest = { showBridgingBottomSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Penghubung Konsep & Imajinasi (Layar 2.3)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "Kaitkan materi blok belajar barusan dengan kasus nyata ASN 2026 (Elaborative Interrogation):",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                AiResponseBox(state = bridgingAiState)
                val scenarioText = (bridgingAiState as? AiStreamState.Success)?.text
                if (!scenarioText.isNullOrBlank()) {
                    OutlinedTextField(
                        value = bridgingAnswerText,
                        onValueChange = { bridgingAnswerText = it },
                        label = { Text("Tulis jawaban 2–3 kalimat Anda di sini…") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Button(
                        onClick = { onEvaluateBridgingAnswer(scenarioText, bridgingAnswerText) },
                        enabled = bridgingAnswerText.isNotBlank() && bridgingEvalAiState !is AiStreamState.Loading,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text("Evaluasi 3 Rubrik AI (<=80 Kata)")
                    }
                    AiResponseBox(state = bridgingEvalAiState)
                }
                OutlinedButton(
                    onClick = { showBridgingBottomSheet = false },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Selesai & Lihat Ringkasan Blok")
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun CatStatusChip(
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp),
        modifier = modifier,
    ) {
        Box(
            modifier = Modifier.padding(vertical = 6.dp, horizontal = 6.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1)
        }
    }
}

@Composable
private fun DiagnosticResultScreen(
    result: StudySessionRecord,
    profile: UserStudyProfile,
    questions: List<CpnsQuestion>,
    selectedAnswers: Map<Int, Int>,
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
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.32f))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    color = MaterialTheme.colorScheme.primary,
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "JALUR DITETAPKAN: ${tier.label.uppercase()}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                    )
                }
                Text(
                    text = "Proyeksi Awal: ${result.totalScore} / 550",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = tier.targetScoreLabel + " • " + profile.scheduleModeEnum().label,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Text("Peta Kekuatan 5 Dimensi Kisi-Kisi 2026", style = MaterialTheme.typography.titleMedium)
                TierRadarChart(axes = radarMetrics)
                Text(
                    text = result.weaknessSummary,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }

        Button(
            onClick = onStartDayOne,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("start_day_one_button"),
        ) {
            Text("Mulai Hari Pertama ->")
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
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Lapis 1: Gerbang Ambang Batas
        Card(
            colors = CardDefaults.cardColors(
                containerColor = if (result.passedGate) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer
            ),
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text("LAPIS 1 • GERBANG AMBANG BATAS", style = MaterialTheme.typography.labelSmall)
                Text(
                    text = if (result.passedGate) "MEMENUHI GERBANG AMBANG BATAS!" else "BELUM LOLOS AMBANG BATAS SUBTES",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = "TWK ${result.twkScore}/${pathway.twkGate} • TIU ${result.tiuScore}/${pathway.tiuGate} • TKP ${result.tkpScore}/${pathway.tkpGate}",
                    style = MaterialTheme.typography.titleSmall,
                )
                if (!result.passedGate) {
                    Text(
                        text = "Gatekeeping Lock 55% aktif pada ${weakestSubtest.code}: kenaikan level topik lain ditahan sampai PG subtes tercapai.",
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }
        }

        // Lapis 2: Meter Posisi Peringkat 3x Formasi
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            modifier = Modifier.border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LAPIS 2 • DAYA SAING 3X FORMASI", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Skor Proyeksi: ${result.totalScore} / 550", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Target Aman: 391–410+", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.tertiary)
                }
                LinearProgressIndicator(
                    progress = { competitivenessProgress },
                    modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(999.dp)),
                )
                Text(
                    text = "Pemecah seri peringkat (Pasal 28 ayat 6): TKP -> TIU -> TWK. Integrasi akhir: SKD 40% + SKB 60%.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Lapis 3: Intervensi Otomatis 1-Ketuk
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f)),
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LAPIS 3 • REKOMENDASI INTERVENSI OTOMATIS", style = MaterialTheme.typography.labelSmall)
                Text(text = result.weaknessSummary, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                Button(
                    onClick = { onLaunchRemediation(weakestSubtest) },
                    modifier = Modifier.fillMaxWidth().testTag("one_tap_remediation_button"),
                ) {
                    Text("1-Ketuk Mulai Paket Penguatan ${weakestSubtest.code}")
                }
            }
        }

        Text("Pembahasan & Pembedah Pengecoh (Skor 5 vs 4):", style = MaterialTheme.typography.titleMedium)
        questions.take(15).forEachIndexed { idx, q ->
            val chosen = selectedAnswers[idx]
            val letters = listOf("A", "B", "C", "D", "E")
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "${idx + 1}. [${q.subtest.code}] ${q.topicLabel}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "Pilihan Anda: ${chosen?.let { letters.getOrNull(it) } ?: "Kosong"} • Kunci: ${letters.getOrNull(q.correctIndex)}",
                        style = MaterialTheme.typography.labelSmall,
                    )
                    if (q.subtest == Subtest.TKP && q.tkpWeights.size == 5) {
                        val idx5 = q.tkpWeights.indexOfFirst { it == 5 }
                        val idx4 = q.tkpWeights.indexOfFirst { it == 4 }
                        if (idx5 >= 0 && idx4 >= 0) {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(8.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Skor 5 (${letters[idx5]})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary, fontWeight = FontWeight.Bold)
                                        Text(q.options[idx5], style = MaterialTheme.typography.labelSmall)
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Skor 4 (${letters[idx4]})", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                                        Text(q.options[idx4], style = MaterialTheme.typography.labelSmall)
                                    }
                                }
                            }
                        }
                    }
                    Text(q.explanation, style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        OutlinedButton(onClick = onClose, modifier = Modifier.fillMaxWidth()) {
            Text("Kembali ke Dasbor")
        }
    }
}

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
        "Mengapa Opsi TKP Bernilai 5 vs 3 (Adaptasi TIK Etis)",
        "Logika Silogisme & Perbandingan 3 Variabel P, Q, R",
        "Penerapan Pasal 33 UUD 1945 & Integritas ASN 5 Tahun",
        "Aturan Matriks Grid 3x3 & Rotasi Figural",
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
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    title = {
                        Column {
                            Text("Tutor AI • Teach-Back Tutup Buku", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(turnLabel, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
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
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 720.dp)
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Visual Lock "Catatan Materi Disembunyikan"
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Catatan Materi Disembunyikan (Mode Tutup Buku Aktif)",
                            style = MaterialTheme.typography.labelMedium,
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
                            label = { Text(t.take(28) + "…") },
                        )
                    }
                }

                if (lastScore != null) {
                    val needsRepeat = lastScore < 75
                    Surface(
                        color = if (needsRepeat) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.tertiaryContainer,
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "Skor Akhir: $lastScore/100",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Surface(color = MaterialTheme.colorScheme.surface, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = if (needsRepeat) "Antrean Ulang +1 Hari" else "Tuntas • Siap Lanjut",
                                    style = MaterialTheme.typography.labelSmall,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    messages.forEach { msg ->
                        Surface(
                            color = if (msg.isUser) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = if (msg.isUser) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = if (msg.isUser) "Penjelasan Anda" else "Lawan Bicara Kritis AI",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (msg.isUser) MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f) else MaterialTheme.colorScheme.secondary,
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
                    modifier = Modifier.fillMaxWidth(),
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
                            .height(56.dp)
                            .testTag("teachback_send_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim Penjelasan")
                    }
                }
            }
        }
    }
}
