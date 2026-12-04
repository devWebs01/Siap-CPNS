package com.example

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.graphics.Color as AndroidColor
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ai.CpnsAiCoachService
import com.example.auth.attemptAutoSignIn
import com.example.auth.authStateFlow
import com.example.auth.signOutUser
import com.example.data.CpnsRepository
import com.example.engine.QuestionBank2026
import com.example.firebase.configureAppCheck
import com.example.model.CpnsQuestion
import com.example.model.SessionType
import com.example.model.Subtest
import com.example.notifications.StudyReminderReceiver
import com.example.notifications.StudyReminderScheduler
import com.example.ui.CpnsViewModel
import com.example.ui.FirestoreUiState
import com.example.ui.components.IconBadgeSquare
import com.example.ui.screens.ActiveQuizScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.OnboardingWizardScreen
import com.example.ui.screens.PracticeAndCatHubScreen
import com.example.ui.screens.ProfileAndEligibilityScreen
import com.example.ui.screens.TeachBackSessionScreen
import com.example.ui.screens.TutorAiHubScreen
import com.example.ui.theme.SiapCpnsTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

private data class ActiveQuizConfig(
    val title: String,
    val sessionType: SessionType,
    val questions: List<CpnsQuestion>,
    val totalMinutesBudget: Int,
    val totalSecondsOverride: Int? = null,
    val isExamMode: Boolean,
    val isSpeedDrill: Boolean = false,
)

private data class NavTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

class MainActivity : ComponentActivity() {

    private var deepLinkTabState by mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Initialize Firebase App Check before any Firestore / Firebase AI calls.
        configureAppCheck(this, intent)
        deepLinkTabState = intent?.getStringExtra(StudyReminderReceiver.EXTRA_DEEP_LINK_TAB)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT),
        )
        setContent {
            SiapCpnsTheme(darkTheme = false) {
                SiapCpnsApp(
                    deepLinkTab = deepLinkTabState,
                    onConsumeDeepLink = { deepLinkTabState = null },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        val extra = intent.getStringExtra(StudyReminderReceiver.EXTRA_DEEP_LINK_TAB)
        if (!extra.isNullOrBlank()) {
            deepLinkTabState = extra
        }
    }
}

@Composable
private fun rememberIsOffline(): Boolean {
    val context = LocalContext.current
    val connectivityManager = remember(context) {
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    }
    var isOffline by remember {
        val active = connectivityManager?.activeNetwork
        val caps = connectivityManager?.getNetworkCapabilities(active)
        mutableStateOf(caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != true)
    }

    DisposableEffect(connectivityManager) {
        if (connectivityManager == null) return@DisposableEffect onDispose {}
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                isOffline = false
            }

            override fun onLost(network: Network) {
                val active = connectivityManager.activeNetwork
                val caps = connectivityManager.getNetworkCapabilities(active)
                isOffline = caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) != true
            }
        }
        runCatching { connectivityManager.registerDefaultNetworkCallback(callback) }
        onDispose { runCatching { connectivityManager.unregisterNetworkCallback(callback) } }
    }
    return isOffline
}

@Composable
private fun SiapCpnsApp(
    deepLinkTab: String?,
    onConsumeDeepLink: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val currentUser by Firebase.auth.authStateFlow()
        .collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    LaunchedEffect(Unit) {
        if (currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = {},
                onUnauthenticated = {},
                scope = scope,
            )
        }
    }

    val user = currentUser
    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        key(user.uid) {
            MainFeatureScreen(
                currentUserId = user.uid,
                deepLinkTab = deepLinkTab,
                onConsumeDeepLink = onConsumeDeepLink,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainFeatureScreen(
    currentUserId: String,
    deepLinkTab: String?,
    onConsumeDeepLink: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val isOffline = rememberIsOffline()

    val viewModel: CpnsViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as Application
                val db = FirebaseFirestore.getInstance(app.getString(R.string.firestore_database_id))
                CpnsViewModel(
                    repository = CpnsRepository(db),
                    aiService = CpnsAiCoachService(),
                    currentUserId = currentUserId,
                )
            }
        }
    )

    val dashboardState by viewModel.dashboardState.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val weaknessAiState by viewModel.weaknessAiState.collectAsStateWithLifecycle()
    val formationAdviceAiState by viewModel.formationAdviceAiState.collectAsStateWithLifecycle()
    val bridgingAiState by viewModel.bridgingAiState.collectAsStateWithLifecycle()
    val bridgingEvalAiState by viewModel.bridgingEvalAiState.collectAsStateWithLifecycle()
    val auditAiState by viewModel.auditAiState.collectAsStateWithLifecycle()
    val auditObsoleteDetected by viewModel.auditObsoleteDetected.collectAsStateWithLifecycle()
    val transferQuestion by viewModel.transferQuestion.collectAsStateWithLifecycle()
    val transferLoading by viewModel.transferQuestionLoading.collectAsStateWithLifecycle()
    val transferError by viewModel.transferQuestionError.collectAsStateWithLifecycle()
    val teachBackTopic by viewModel.teachBackTopic.collectAsStateWithLifecycle()
    val teachBackTurn by viewModel.teachBackTurn.collectAsStateWithLifecycle()
    val teachBackScore by viewModel.teachBackScore.collectAsStateWithLifecycle()
    val teachBackMessages by viewModel.teachBackMessages.collectAsStateWithLifecycle()
    val teachBackAiState by viewModel.teachBackAiState.collectAsStateWithLifecycle()
    val h1CalmMode by viewModel.h1CalmMode.collectAsStateWithLifecycle()
    val taperingMode by viewModel.taperingMode.collectAsStateWithLifecycle()
    val selectedExamSessionSlot by viewModel.selectedExamSessionSlot.collectAsStateWithLifecycle()
    val examDateLabel by viewModel.examDateLabel.collectAsStateWithLifecycle()
    val reopenOnboardingWizard by viewModel.reopenOnboardingWizard.collectAsStateWithLifecycle()
    val kdkmpTpkScore by viewModel.kdkmpTpkScore.collectAsStateWithLifecycle()

    var selectedTab by remember { mutableIntStateOf(0) }
    var activeQuiz by remember { mutableStateOf<ActiveQuizConfig?>(null) }
    var isTeachBackOpen by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(statusBanner) {
        val message = statusBanner
        if (!message.isNullOrBlank()) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearBanner()
        }
    }

    LaunchedEffect(deepLinkTab, dashboardState) {
        val dl = deepLinkTab
        val successData = (dashboardState as? FirestoreUiState.Success)?.data
        if (!dl.isNullOrBlank() && successData != null) {
            when (dl) {
                "micro_quiz" -> {
                    activeQuiz = ActiveQuizConfig(
                        title = "Micro-Retrieval Acak 2026",
                        sessionType = SessionType.MICRO_RETRIEVAL,
                        questions = listOf(QuestionBank2026.getMicroRetrievalQuestion()),
                        totalMinutesBudget = 2,
                        isExamMode = false,
                    )
                }
                "daily_block" -> {
                    activeQuiz = ActiveQuizConfig(
                        title = "Blok Silang A-B-C (20 Menit)",
                        sessionType = SessionType.INTERLEAVED_DRILL,
                        questions = QuestionBank2026.getInterleavedBlock(
                            majorGroup = successData.profile.majorGroupEnum(),
                            deficitSubtest = successData.loadStatus.deficitSubtest,
                        ),
                        totalMinutesBudget = 20,
                        isExamMode = false,
                    )
                }
                "practice" -> selectedTab = 1
            }
            onConsumeDeepLink()
        }
    }

    val currentUiState = dashboardState
    if (isTeachBackOpen) {
        TeachBackSessionScreen(
            topicTitle = teachBackTopic,
            turnNumber = teachBackTurn,
            lastScore = teachBackScore,
            messages = teachBackMessages,
            aiState = teachBackAiState,
            onSelectTopic = { newTopic -> viewModel.startNewTeachBack(newTopic) },
            onSendExplanation = { explanation ->
                val cards = (currentUiState as? FirestoreUiState.Success)?.data?.allCards.orEmpty()
                viewModel.submitTeachBackExplanation(explanation, cards)
            },
            onBack = { isTeachBackOpen = false },
        )
        return
    }

    val runningQuiz = activeQuiz
    if (runningQuiz != null && currentUiState is FirestoreUiState.Success) {
        val derived = currentUiState.data
        ActiveQuizScreen(
            title = runningQuiz.title,
            sessionType = runningQuiz.sessionType,
            questions = runningQuiz.questions,
            totalMinutesBudget = runningQuiz.totalMinutesBudget,
            totalSecondsOverride = runningQuiz.totalSecondsOverride,
            isExamMode = runningQuiz.isExamMode,
            isSpeedDrill = runningQuiz.isSpeedDrill,
            profile = derived.profile,
            bridgingAiState = bridgingAiState,
            bridgingEvalAiState = bridgingEvalAiState,
            onRequestBridgingForBlock = { topic ->
                viewModel.generateBridgingScenario(derived.profile, topic)
            },
            onEvaluateBridgingAnswer = { scenario, answer ->
                viewModel.evaluateBridgingAnswer(scenario, answer)
            },
            onLaunchRemediation = { subtest ->
                activeQuiz = ActiveQuizConfig(
                    title = "Paket Penguatan Otomatis ${subtest.code}",
                    sessionType = SessionType.INTERLEAVED_DRILL,
                    questions = QuestionBank2026.getInterleavedBlock(
                        majorGroup = derived.profile.majorGroupEnum(),
                        deficitSubtest = subtest,
                    ),
                    totalMinutesBudget = 15,
                    isExamMode = false,
                )
            },
            onFinishSession = { answers, elapsedSec, tkpNoise, onDone ->
                viewModel.completePracticeOrExamSession(
                    sessionType = runningQuiz.sessionType,
                    title = runningQuiz.title,
                    questions = runningQuiz.questions,
                    selectedAnswers = answers,
                    durationSeconds = elapsedSec,
                    tkpSwitchNoiseCount = tkpNoise,
                    currentProfile = derived.profile,
                    allCards = derived.allCards,
                    onFinished = onDone,
                )
            },
            onExit = {
                viewModel.clearBridgingStates()
                activeQuiz = null
            },
        )
        return
    }

    // Phase 1 Onboarding Wizard (Layar 1.2 & 1.3) automatically on first launch or when reopened
    if (currentUiState is FirestoreUiState.Success &&
        (!currentUiState.data.profile.onboardingDone || reopenOnboardingWizard)
    ) {
        val derived = currentUiState.data
        OnboardingWizardScreen(
            initialProfile = derived.profile,
            onSaveAndProceedToDiagnostic = { updated ->
                viewModel.saveProfile(updated)
                viewModel.setReopenOnboardingWizard(false)
                activeQuiz = ActiveQuizConfig(
                    title = "Tes Diagnostik Kisi-Kisi 2026 (25 Soal)",
                    sessionType = SessionType.DIAGNOSTIC_2026,
                    questions = QuestionBank2026.getDiagnosticSet(),
                    totalMinutesBudget = 23,
                    totalSecondsOverride = 1350, // 22.5 menit (54 dtk/soal)
                    isExamMode = false,
                )
            },
            onSaveAndGoToDashboard = { updated ->
                viewModel.saveProfile(updated)
                viewModel.setReopenOnboardingWizard(false)
                selectedTab = 0
            },
            onCancelIfReopened = if (reopenOnboardingWizard) {
                { viewModel.setReopenOnboardingWizard(false) }
            } else {
                null
            },
        )
        return
    }

    val tabs = remember {
        listOf(
            NavTab("Hari Ini", Icons.Filled.Home, Icons.Outlined.Home, "nav_dashboard"),
            NavTab("Latihan & CAT", Icons.Filled.AssignmentTurnedIn, Icons.Outlined.AssignmentTurnedIn, "nav_practice"),
            NavTab("Tutor AI", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome, "nav_tutor_ai"),
            NavTab("Profil & Syarat", Icons.Filled.Person, Icons.Outlined.Person, "nav_profile"),
        )
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                Column {
                    TopAppBar(
                        title = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                IconBadgeSquare(
                                    icon = Icons.Filled.VerifiedUser,
                                    tint = MaterialTheme.colorScheme.primary,
                                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                                    size = 36.dp,
                                )
                                Column {
                                    Text(
                                        text = "Siap CPNS 2026",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    if (currentUiState is FirestoreUiState.Success) {
                                        val derived = currentUiState.data
                                        Text(
                                            text = "${derived.eligibility.institution.name.substringBefore(" (")} • ${derived.profile.pathwayEnum().label}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                }
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    )
                    HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                }
            },
            bottomBar = {
                if (!useRail) {
                    Column {
                        HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                        ) {
                            tabs.forEachIndexed { index, tab ->
                                NavigationBarItem(
                                    selected = selectedTab == index,
                                    onClick = { selectedTab = index },
                                    icon = {
                                        Icon(
                                            imageVector = if (selectedTab == index) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary,
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        tabs.forEachIndexed { index, tab ->
                            NavigationRailItem(
                                selected = selectedTab == index,
                                onClick = { selectedTab = index },
                                icon = {
                                    Icon(
                                        imageVector = if (selectedTab == index) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag(tab.testTag),
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                    when (currentUiState) {
                        FirestoreUiState.Loading -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                CircularProgressIndicator()
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Memuat profil & dek CPNS 2026…",
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }

                        is FirestoreUiState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.errorContainer,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.fillMaxWidth(),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(16.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = "Kendala Koneksi Data",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                        Text(
                                            text = currentUiState.message,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onErrorContainer,
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Button(onClick = { selectedTab = 0 }) {
                                        Text("Muat Ulang")
                                    }
                                    OutlinedButton(onClick = { signOutUser(credentialManager, scope) }) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Keluar Akun")
                                    }
                                }
                            }
                        }

                        is FirestoreUiState.Success -> {
                            val derived = currentUiState.data
                            val pathway = derived.profile.pathwayEnum()
                            val launchSpeedDrill: () -> Unit = {
                                activeQuiz = ActiveQuizConfig(
                                    title = "Speed-Drill TIU & TWK (45s Auto-Lock)",
                                    sessionType = SessionType.INTERLEAVED_DRILL,
                                    questions = QuestionBank2026.getSpeedDrillSet(),
                                    totalMinutesBudget = 6,
                                    isExamMode = false,
                                    isSpeedDrill = true,
                                )
                            }
                            val launchDiagnostic2026: () -> Unit = {
                                activeQuiz = ActiveQuizConfig(
                                    title = "Tes Diagnostik Kisi-Kisi 2026 (25 Soal)",
                                    sessionType = SessionType.DIAGNOSTIC_2026,
                                    questions = QuestionBank2026.getDiagnosticSet(),
                                    totalMinutesBudget = 23,
                                    totalSecondsOverride = 1350,
                                    isExamMode = false,
                                )
                            }

                            when (selectedTab) {
                                0 -> DashboardScreen(
                                    state = derived,
                                    weaknessAiState = weaknessAiState,
                                    taperingMode = taperingMode,
                                    h1CalmMode = h1CalmMode,
                                    isOfflineMode = isOffline,
                                    examDateLabel = examDateLabel,
                                    selectedSessionSlot = selectedExamSessionSlot,
                                    onStartDiagnostic = launchDiagnostic2026,
                                    onStartSpeedDrill = launchSpeedDrill,
                                    onStartDueSpacedReview = {
                                        val topDueTopic = derived.dueCards.firstOrNull()?.topicId
                                        activeQuiz = ActiveQuizConfig(
                                            title = "Ulangan Berjeda Cepeda",
                                            sessionType = SessionType.INTERLEAVED_DRILL,
                                            questions = QuestionBank2026.getInterleavedBlock(
                                                majorGroup = derived.profile.majorGroupEnum(),
                                                topicFilter = topDueTopic,
                                                deficitSubtest = derived.loadStatus.deficitSubtest,
                                            ),
                                            totalMinutesBudget = 15,
                                            isExamMode = false,
                                        )
                                    },
                                    onStartInterleavedBlock = {
                                        activeQuiz = ActiveQuizConfig(
                                            title = "Blok Silang A-B-C (20 Menit)",
                                            sessionType = SessionType.INTERLEAVED_DRILL,
                                            questions = QuestionBank2026.getInterleavedBlock(
                                                majorGroup = derived.profile.majorGroupEnum(),
                                                deficitSubtest = derived.loadStatus.deficitSubtest,
                                            ),
                                            totalMinutesBudget = 20,
                                            isExamMode = false,
                                        )
                                    },
                                    onStartMicroRetrieval = {
                                        activeQuiz = ActiveQuizConfig(
                                            title = "Micro-Retrieval Acak 2026",
                                            sessionType = SessionType.MICRO_RETRIEVAL,
                                            questions = listOf(QuestionBank2026.getMicroRetrievalQuestion()),
                                            totalMinutesBudget = 2,
                                            isExamMode = false,
                                        )
                                    },
                                    onCompleteCooldownBreak = { viewModel.completeCooldownBreak() },
                                    onRequestWeaknessAi = {
                                        viewModel.generateWeaknessPlan(derived.profile, derived.weaknesses)
                                    },
                                    onNavigateTab = { tabIdx -> selectedTab = tabIdx },
                                    onOpenTeachBack = { topic ->
                                        viewModel.startNewTeachBack(topic)
                                        isTeachBackOpen = true
                                    },
                                )

                                1 -> PracticeAndCatHubScreen(
                                    state = derived,
                                    h1CalmMode = h1CalmMode,
                                    taperingMode = taperingMode,
                                    selectedSessionSlot = selectedExamSessionSlot,
                                    examDateLabel = examDateLabel,
                                    kdkmpTpkScore = kdkmpTpkScore,
                                    transferQuestion = transferQuestion,
                                    transferLoading = transferLoading,
                                    transferError = transferError,
                                    onToggleH1CalmMode = { enabled ->
                                        viewModel.setH1CalmMode(enabled)
                                        if (enabled) StudyReminderScheduler.cancelMicroNotifications(context)
                                    },
                                    onToggleTaperingMode = { enabled -> viewModel.setTaperingMode(enabled) },
                                    onSelectSessionSlot = { slot -> viewModel.setSelectedExamSessionSlot(slot) },
                                    onSelectExamDateLabel = { dt -> viewModel.setExamDateLabel(dt) },
                                    onChangeKdkmpTpkScore = { sc -> viewModel.setKdkmpTpkScore(sc) },
                                    onStartDiagnostic = launchDiagnostic2026,
                                    onStartSpeedDrill = launchSpeedDrill,
                                    onStartMiniCat = {
                                        activeQuiz = ActiveQuizConfig(
                                            title = "Mini CAT (Sesi $selectedExamSessionSlot)",
                                            sessionType = SessionType.TRYOUT_SKD_CAT,
                                            questions = QuestionBank2026.getMiniCatTryout(),
                                            totalMinutesBudget = 20,
                                            isExamMode = true,
                                        )
                                    },
                                    onStartFullCat = {
                                        activeQuiz = ActiveQuizConfig(
                                            title = "Full CAT 110 Soal (Sesi $selectedExamSessionSlot)",
                                            sessionType = SessionType.TRYOUT_SKD_CAT,
                                            questions = QuestionBank2026.getFull110CatTryout(),
                                            totalMinutesBudget = pathway.durationMinutes,
                                            isExamMode = true,
                                        )
                                    },
                                    onStartSkbCat = {
                                        activeQuiz = ActiveQuizConfig(
                                            title = "Simulasi SKB CAT (Bobot 60%)",
                                            sessionType = SessionType.TRYOUT_SKB_CAT,
                                            questions = QuestionBank2026.getSkbCatSet(),
                                            totalMinutesBudget = 15,
                                            isExamMode = true,
                                        )
                                    },
                                    onPracticeTopic = { topicId ->
                                        activeQuiz = ActiveQuizConfig(
                                            title = "Latihan Topik: $topicId",
                                            sessionType = SessionType.INTERLEAVED_DRILL,
                                            questions = QuestionBank2026.getInterleavedBlock(
                                                majorGroup = derived.profile.majorGroupEnum(),
                                                topicFilter = topicId,
                                            ),
                                            totalMinutesBudget = 15,
                                            isExamMode = false,
                                        )
                                    },
                                    onGenerateTransferQuestion = { card ->
                                        viewModel.generateFreshTransferQuestion(card)
                                    },
                                    onLaunchTransferQuestion = { q ->
                                        activeQuiz = ActiveQuizConfig(
                                            title = "Soal Transfer AI 2026",
                                            sessionType = SessionType.MICRO_RETRIEVAL,
                                            questions = listOf(q),
                                            totalMinutesBudget = 3,
                                            isExamMode = false,
                                        )
                                        viewModel.clearTransferQuestion()
                                    },
                                    onOpenTeachBack = { topic ->
                                        viewModel.startNewTeachBack(topic)
                                        isTeachBackOpen = true
                                    },
                                )

                                2 -> TutorAiHubScreen(
                                    state = derived,
                                    bridgingAiState = bridgingAiState,
                                    bridgingEvalAiState = bridgingEvalAiState,
                                    auditAiState = auditAiState,
                                    auditObsoleteDetected = auditObsoleteDetected,
                                    transferQuestion = transferQuestion,
                                    transferLoading = transferLoading,
                                    transferError = transferError,
                                    onOpenTeachBack = { topic ->
                                        viewModel.startNewTeachBack(topic)
                                        isTeachBackOpen = true
                                    },
                                    onAuditPastedQuestion = { pasted ->
                                        viewModel.auditPastedQuestion(pasted)
                                    },
                                    onAuditImageQuestion = { bmp, note ->
                                        viewModel.auditImageQuestion(bmp, note)
                                    },
                                    onConvertAuditedTo2026 = { src, pattern ->
                                        viewModel.convertAuditedTo2026(src, pattern)
                                    },
                                    onLaunchConvertedQuestion = { q ->
                                        activeQuiz = ActiveQuizConfig(
                                            title = "Konversi Resmi 2026",
                                            sessionType = SessionType.MICRO_RETRIEVAL,
                                            questions = listOf(q),
                                            totalMinutesBudget = 3,
                                            isExamMode = false,
                                        )
                                        viewModel.clearTransferQuestion()
                                    },
                                    onGenerateBridgingScenario = { topic ->
                                        viewModel.generateBridgingScenario(derived.profile, topic)
                                    },
                                    onEvaluateBridgingAnswer = { scenario, answer ->
                                        viewModel.evaluateBridgingAnswer(scenario, answer)
                                    },
                                )

                                else -> ProfileAndEligibilityScreen(
                                    state = derived,
                                    formationAdviceAiState = formationAdviceAiState,
                                    onRequestFormationAdvice = { summary ->
                                        viewModel.generateFormationMatchAdvice(derived.profile, summary)
                                    },
                                    onOpenWizard = {
                                        viewModel.setReopenOnboardingWizard(true)
                                    },
                                    onSaveProfile = { updated -> viewModel.saveProfile(updated) },
                                    onSignedOut = {},
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
