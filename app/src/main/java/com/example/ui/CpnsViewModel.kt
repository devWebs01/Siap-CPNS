package com.example.ui

import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.CpnsAiCoachService
import com.example.data.CpnsRepository
import com.example.engine.CognitiveLoadStatus
import com.example.engine.Cpns2026Catalog
import com.example.engine.DetectedWeakness
import com.example.engine.EligibilityAndDecisionEngine
import com.example.engine.EligibilityReport
import com.example.engine.FormationMappingEngine
import com.example.engine.MappedPositionRecommendation
import com.example.engine.QuestionBank2026
import com.example.engine.SpacedRepetitionEngine
import com.example.engine.WeaknessAndLoadEngine
import com.example.model.CpnsQuestion
import com.example.model.FormationPositionSpec
import com.example.model.SessionType
import com.example.model.SkillTier
import com.example.model.SpacedCardProgress
import com.example.model.StudySessionRecord
import com.example.model.Subtest
import com.example.model.UserStudyProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.content
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface FirestoreUiState<out T> {
    data object Loading : FirestoreUiState<Nothing>
    data class Success<T>(val data: T) : FirestoreUiState<T>
    data class Error(val message: String) : FirestoreUiState<Nothing>
}

sealed interface AiStreamState {
    data object Idle : AiStreamState
    data object Loading : AiStreamState
    data class Streaming(val text: String) : AiStreamState
    data class Success(val text: String) : AiStreamState
    data class Error(val message: String) : AiStreamState
}

data class TeachBackMessage(
    val isUser: Boolean,
    val text: String,
)

data class DashboardDerivedState(
    val profile: UserStudyProfile,
    val eligibility: EligibilityReport,
    val dueCards: List<SpacedCardProgress>,
    val allCards: List<SpacedCardProgress>,
    val sessions: List<StudySessionRecord>,
    val weaknesses: List<DetectedWeakness>,
    val loadStatus: CognitiveLoadStatus,
    val latestSkdScore: Int? = null,
    val topLowRatioPositions: List<MappedPositionRecommendation> = emptyList(),
)

class CpnsViewModel(
    private val repository: CpnsRepository,
    private val aiService: CpnsAiCoachService,
    private val currentUserId: String,
) : ViewModel() {

    private companion object {
        const val TAG = "CpnsViewModel"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }

    private val _continuousMinutes = MutableStateFlow(0)
    private val _sessionAccuracyDrop = MutableStateFlow(0)
    private val _tkpSwitchNoiseCount = MutableStateFlow(0)
    private var lastSessionAccuracyPct: Int? = null
    private val _h1CalmMode = MutableStateFlow(false)
    val h1CalmMode: StateFlow<Boolean> = _h1CalmMode.asStateFlow()
    private val _taperingMode = MutableStateFlow(false)
    val taperingMode: StateFlow<Boolean> = _taperingMode.asStateFlow()
    private val _selectedExamSessionSlot = MutableStateFlow(2) // Sesi 2 (10.30 WIB) default
    val selectedExamSessionSlot: StateFlow<Int> = _selectedExamSessionSlot.asStateFlow()
    private val _examDateLabel = MutableStateFlow("Sabtu, 6 Feb 2027")
    val examDateLabel: StateFlow<String> = _examDateLabel.asStateFlow()
    private val _reopenOnboardingWizard = MutableStateFlow(false)
    val reopenOnboardingWizard: StateFlow<Boolean> = _reopenOnboardingWizard.asStateFlow()
    private val _kdkmpTpkScore = MutableStateFlow(125)
    val kdkmpTpkScore: StateFlow<Int> = _kdkmpTpkScore.asStateFlow()
    private val _auditObsoleteDetected = MutableStateFlow(false)
    val auditObsoleteDetected: StateFlow<Boolean> = _auditObsoleteDetected.asStateFlow()
    private val _selectedPositionId = MutableStateFlow<String?>(null)
    val selectedPositionId: StateFlow<String?> = _selectedPositionId.asStateFlow()
    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    val profileState: StateFlow<FirestoreUiState<UserStudyProfile>> =
        repository.observeProfile(currentUserId)
            .map<UserStudyProfile?, FirestoreUiState<UserStudyProfile>> { profile ->
                FirestoreUiState.Success(
                    profile ?: UserStudyProfile(
                        userId = currentUserId,
                        displayName = Firebase.auth.currentUser?.displayName ?: "Peserta CPNS 2026"
                    )
                )
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing profile", root)
                emit(FirestoreUiState.Error(root.localizedMessage ?: "Gagal memuat profil CPNS."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = FirestoreUiState.Loading
            )

    val cardsState: StateFlow<FirestoreUiState<List<SpacedCardProgress>>> =
        repository.observeSpacedCards(currentUserId)
            .map<List<SpacedCardProgress>, FirestoreUiState<List<SpacedCardProgress>>> {
                FirestoreUiState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing spaced cards", root)
                emit(FirestoreUiState.Error(root.localizedMessage ?: "Gagal memuat jadwal ulangan berjeda."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = FirestoreUiState.Loading
            )

    val sessionsState: StateFlow<FirestoreUiState<List<StudySessionRecord>>> =
        repository.observeStudySessions(currentUserId)
            .map<List<StudySessionRecord>, FirestoreUiState<List<StudySessionRecord>>> {
                FirestoreUiState.Success(it)
            }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Error observing study sessions", root)
                emit(FirestoreUiState.Error(root.localizedMessage ?: "Gagal memuat riwayat sesi."))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = FirestoreUiState.Loading
            )

    val dashboardState: StateFlow<FirestoreUiState<DashboardDerivedState>> = combine(
        profileState,
        cardsState,
        sessionsState,
        _continuousMinutes,
        _sessionAccuracyDrop,
        _tkpSwitchNoiseCount,
    ) { array ->
        @Suppress("UNCHECKED_CAST")
        val pState = array[0] as FirestoreUiState<UserStudyProfile>
        @Suppress("UNCHECKED_CAST")
        val cState = array[1] as FirestoreUiState<List<SpacedCardProgress>>
        @Suppress("UNCHECKED_CAST")
        val sState = array[2] as FirestoreUiState<List<StudySessionRecord>>
        val contMin = array[3] as Int
        val accDrop = array[4] as Int
        val tkpNoise = array[5] as Int

        when {
            pState is FirestoreUiState.Error -> FirestoreUiState.Error(pState.message)
            cState is FirestoreUiState.Error -> FirestoreUiState.Error(cState.message)
            sState is FirestoreUiState.Error -> FirestoreUiState.Error(sState.message)
            pState is FirestoreUiState.Success &&
                cState is FirestoreUiState.Success &&
                sState is FirestoreUiState.Success -> {
                val profile = pState.data
                val cards = cState.data
                val sessions = sState.data
                val eligibility = EligibilityAndDecisionEngine.evaluate(profile)
                val today = SpacedRepetitionEngine.currentEpochDay()
                val dueCards = cards.filter { it.nextDueEpochDay <= today }
                val deficitSubtest = WeaknessAndLoadEngine.detectDeficitSubtest(profile, sessions)
                val weaknesses = WeaknessAndLoadEngine.detectWeaknesses(
                    profile = profile,
                    cards = cards,
                    sessions = sessions,
                    eligibility = eligibility,
                    tkpSwitchNoiseCount = tkpNoise,
                )
                val load = WeaknessAndLoadEngine.evaluateCognitiveLoad(
                    profile = profile,
                    continuousMinutes = contMin,
                    sessionAccuracyDropPct = accDrop,
                    deficitSubtest = deficitSubtest,
                )
                val latestSkd = sessions.firstOrNull {
                    it.sessionType == "TRYOUT_SKD_CAT" || it.sessionType == "DIAGNOSTIC_2026"
                }?.totalScore?.toInt()
                val topLowRatio = FormationMappingEngine.topLowestRatioEligible(
                    profile = profile,
                    latestSkdScore = latestSkd,
                    limit = 5,
                )
                FirestoreUiState.Success(
                    DashboardDerivedState(
                        profile = profile,
                        eligibility = eligibility,
                        dueCards = dueCards,
                        allCards = cards,
                        sessions = sessions,
                        weaknesses = weaknesses,
                        loadStatus = load,
                        latestSkdScore = latestSkd,
                        topLowRatioPositions = topLowRatio,
                    )
                )
            }
            else -> FirestoreUiState.Loading
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = FirestoreUiState.Loading
    )

    // AI States
    private val _bridgingAiState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val bridgingAiState: StateFlow<AiStreamState> = _bridgingAiState.asStateFlow()

    private val _bridgingEvalAiState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val bridgingEvalAiState: StateFlow<AiStreamState> = _bridgingEvalAiState.asStateFlow()

    private val _weaknessAiState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val weaknessAiState: StateFlow<AiStreamState> = _weaknessAiState.asStateFlow()

    private val _formationAdviceAiState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val formationAdviceAiState: StateFlow<AiStreamState> = _formationAdviceAiState.asStateFlow()

    private val _auditAiState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val auditAiState: StateFlow<AiStreamState> = _auditAiState.asStateFlow()

    private val _teachBackMessages = MutableStateFlow<List<TeachBackMessage>>(emptyList())
    val teachBackMessages: StateFlow<List<TeachBackMessage>> = _teachBackMessages.asStateFlow()

    private val _teachBackAiState = MutableStateFlow<AiStreamState>(AiStreamState.Idle)
    val teachBackAiState: StateFlow<AiStreamState> = _teachBackAiState.asStateFlow()

    private val _teachBackTopic = MutableStateFlow("TKP Adaptasi TIK Etis dan Skor 4 atau 5")
    val teachBackTopic: StateFlow<String> = _teachBackTopic.asStateFlow()

    private val _teachBackTurn = MutableStateFlow(1)
    val teachBackTurn: StateFlow<Int> = _teachBackTurn.asStateFlow()

    private val _teachBackScore = MutableStateFlow<Int?>(null)
    val teachBackScore: StateFlow<Int?> = _teachBackScore.asStateFlow()

    private val _transferQuestion = MutableStateFlow<CpnsQuestion?>(null)
    val transferQuestion: StateFlow<CpnsQuestion?> = _transferQuestion.asStateFlow()

    private val _transferQuestionLoading = MutableStateFlow(false)
    val transferQuestionLoading: StateFlow<Boolean> = _transferQuestionLoading.asStateFlow()

    private val _transferQuestionError = MutableStateFlow<String?>(null)
    val transferQuestionError: StateFlow<String?> = _transferQuestionError.asStateFlow()

    private val teachBackHistory = mutableListOf<Content>()

    init {
        viewModelScope.launch {
            val name = Firebase.auth.currentUser?.displayName ?: "Peserta CPNS 2026"
            repository.ensureInitialSetup(name).onFailure { err ->
                _statusBanner.value = err.localizedMessage ?: "Gagal menyiapkan data awal."
            }
        }
        viewModelScope.launch {
            profileState.collect { uiState ->
                if (uiState is FirestoreUiState.Success) {
                    val p = uiState.data
                    val manualKey = if (p.aiTokenProviderMode == "MANUAL_KEY") {
                        p.customGeminiApiKey.trim().takeIf { it.isNotEmpty() }
                    } else {
                        null
                    }
                    aiService.setCustomApiKey(manualKey)
                }
            }
        }
    }

    fun setCustomGeminiApiKey(key: String, mode: String) {
        val current = (profileState.value as? FirestoreUiState.Success)?.data ?: return
        viewModelScope.launch {
            val updated = current.copy(
                customGeminiApiKey = key.trim(),
                aiTokenProviderMode = mode.trim(),
            )
            repository.saveProfile(updated)
            aiService.setCustomApiKey(if (mode == "MANUAL_KEY") key.trim().ifEmpty { null } else null)
            _statusBanner.value = if (mode == "MANUAL_KEY" && key.isNotBlank()) {
                "Kunci Gemini API Pribadi aktif: kuota token memakai akun Google AI Studio Anda."
            } else {
                "Mode Akun Google aktif: kuota AI memakai akun Google login Anda."
            }
        }
    }

    fun clearBanner() {
        _statusBanner.value = null
    }

    fun setH1CalmMode(enabled: Boolean) {
        _h1CalmMode.value = enabled
        if (enabled) {
            _statusBanner.value = "Mode Tenang H-1 aktif: notifikasi acak dan umpan bocoran FR dinonaktifkan."
        }
    }

    fun setTaperingMode(enabled: Boolean) {
        _taperingMode.value = enabled
        if (enabled) {
            _statusBanner.value = "Tapering H-7 sampai H-2 aktif: materi baru dihentikan, fokus spaced review ringan 30–45 menit."
        }
    }

    fun setSelectedExamSessionSlot(slot: Int) {
        _selectedExamSessionSlot.value = slot.coerceIn(1, 4)
    }

    fun setExamDateLabel(label: String) {
        _examDateLabel.value = label
    }

    fun setReopenOnboardingWizard(open: Boolean) {
        _reopenOnboardingWizard.value = open
    }

    fun setKdkmpTpkScore(score: Int) {
        _kdkmpTpkScore.value = score.coerceIn(0, 200)
    }

    fun clearBridgingStates() {
        _bridgingAiState.value = AiStreamState.Idle
        _bridgingEvalAiState.value = AiStreamState.Idle
    }

    fun completeCooldownBreak() {
        _continuousMinutes.value = 0
        _sessionAccuracyDrop.value = 0
        _statusBanner.value = "Jeda istirahat kognitif selesai. Anda siap memulai blok belajar berikutnya!"
    }

    fun saveProfile(updated: UserStudyProfile) {
        viewModelScope.launch {
            repository.saveProfile(updated)
                .onSuccess {
                    _statusBanner.value = "Profil dan kelayakan CPNS 2026 tersimpan."
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Gagal menyimpan profil."
                }
        }
    }

    fun selectTargetPosition(position: FormationPositionSpec, currentProfile: UserStudyProfile) {
        _selectedPositionId.value = position.id
        viewModelScope.launch {
            val updated = currentProfile.copy(
                targetInstitutionId = position.institutionId,
                onboardingDone = true,
            )
            repository.saveProfile(updated)
                .onSuccess {
                    _statusBanner.value = "Target jabatan dikunci: ${position.positionTitle.substringBefore(" (")}."
                }
                .onFailure { err ->
                    _statusBanner.value = err.localizedMessage ?: "Gagal mengunci jabatan target."
                }
        }
    }

    fun completePracticeOrExamSession(
        sessionType: SessionType,
        title: String,
        questions: List<CpnsQuestion>,
        selectedAnswers: Map<Int, Int>,
        durationSeconds: Int,
        tkpSwitchNoiseCount: Int = 0,
        currentProfile: UserStudyProfile,
        allCards: List<SpacedCardProgress>,
        onFinished: (StudySessionRecord) -> Unit = {},
    ) {
        viewModelScope.launch {
            if (tkpSwitchNoiseCount > 0) {
                _tkpSwitchNoiseCount.value += tkpSwitchNoiseCount
            }
            val (subScores, total, passedGate) = QuestionBank2026.scoreSkdSession(
                questions = questions,
                selectedAnswers = selectedAnswers,
                pathway = currentProfile.pathwayEnum(),
            )
            val avgSec = if (questions.isNotEmpty()) (durationSeconds / questions.size).coerceAtLeast(1) else 0

            // Compute weakness summary & update spaced repetition cards
            val missedTopics = mutableListOf<String>()
            val topicBuckets = questions.indices.groupBy { questions[it].topicId }
            topicBuckets.forEach { (topicId, indices) ->
                var correctInBucket = 0
                indices.forEach { qIdx ->
                    val q = questions[qIdx]
                    val chosen = selectedAnswers[qIdx]
                    val isOk = if (q.subtest == Subtest.TKP) {
                        chosen != null && chosen in q.tkpWeights.indices && q.tkpWeights[chosen] >= 4
                    } else {
                        chosen != null && chosen == q.correctIndex
                    }
                    if (isOk) correctInBucket++ else missedTopics += q.topicLabel
                }
                val wasTopicPassed = correctInBucket * 2 >= indices.size
                val existingCard = allCards.firstOrNull { it.topicId == topicId }
                if (existingCard != null) {
                    val updatedCard = SpacedRepetitionEngine.scheduleReview(
                        card = existingCard,
                        wasCorrect = wasTopicPassed,
                        elapsedSeconds = avgSec,
                        mode = currentProfile.scheduleModeEnum(),
                    )
                    repository.saveSpacedCardReview(updatedCard)
                }
            }

            val totalCorrect = questions.indices.count { qIdx ->
                val q = questions[qIdx]
                val chosen = selectedAnswers[qIdx]
                if (q.subtest == Subtest.TKP) {
                    chosen != null && chosen in q.tkpWeights.indices && q.tkpWeights[chosen] >= 4
                } else {
                    chosen != null && chosen == q.correctIndex
                }
            }
            val currentAccPct = if (questions.isNotEmpty()) (totalCorrect * 100) / questions.size else 0
            val prevAcc = lastSessionAccuracyPct
            if (prevAcc != null && questions.size >= 4) {
                val drop = (prevAcc - currentAccPct).coerceAtLeast(0)
                if (drop >= 15) {
                    _sessionAccuracyDrop.value = drop
                }
            }
            if (questions.size >= 4) {
                lastSessionAccuracyPct = currentAccPct
            }

            // Determine tier if diagnostic or tryout
            val newTier = when {
                total >= 410 && passedGate -> SkillTier.LANJUTAN
                total >= 355 && passedGate -> SkillTier.MENENGAH
                else -> SkillTier.PEMULA
            }
            val addedMinutes = (durationSeconds / 60).coerceAtLeast(1)
            _continuousMinutes.value += addedMinutes

            val weaknessText = if (missedTopics.isEmpty()) {
                "Tidak ada kelemahan mencolok pada sesi ini."
            } else {
                "Perlu penguatan: ${missedTopics.distinct().take(3).joinToString("; ")}"
            }

            val record = StudySessionRecord(
                userId = currentUserId,
                sessionType = sessionType.name,
                title = title,
                twkScore = subScores.first.toLong(),
                tiuScore = subScores.second.toLong(),
                tkpScore = subScores.third.toLong(),
                totalScore = total.toLong(),
                passedGate = passedGate,
                durationSeconds = durationSeconds.toLong(),
                avgSecondsPerItem = avgSec.toLong(),
                weaknessSummary = weaknessText,
                aiFeedback = if (passedGate) {
                    "Memenuhi gerbang ambang batas (${subScores.first}/${subScores.second}/${subScores.third}). Target berikutnya: stabilkan >= 391–400+."
                } else {
                    "Belum lolos seluruh ambang batas subtes. Fokus pada $weaknessText sebelum mengejar skor tinggi."
                },
            )

            repository.recordStudySession(record)
            val updatedTier = if (sessionType == SessionType.DIAGNOSTIC_2026 || !currentProfile.diagnosticDone) {
                newTier.name
            } else {
                currentProfile.skillTier
            }
            repository.updateDiagnosticAndProgress(
                skillTier = updatedTier,
                diagnosticDone = currentProfile.diagnosticDone || sessionType == SessionType.DIAGNOSTIC_2026,
                studyMinutesToday = (currentProfile.studyMinutesToday + addedMinutes).coerceAtMost(600L),
                streakDays = currentProfile.streakDays.coerceAtLeast(1L),
            )
            onFinished(record)
        }
    }

    fun generateBridgingScenario(profile: UserStudyProfile, topicTitle: String) {
        viewModelScope.launch {
            _bridgingAiState.value = AiStreamState.Loading
            _bridgingEvalAiState.value = AiStreamState.Idle
            try {
                val inst = Cpns2026Catalog.findInstitution(profile.targetInstitutionId)
                var latest = ""
                aiService.streamBridgingScenario(profile, inst.name, topicTitle).collect { partial ->
                    latest = partial
                    _bridgingAiState.value = AiStreamState.Streaming(partial)
                }
                _bridgingAiState.value = AiStreamState.Success(latest)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Bridging scenario timed out", e)
                _bridgingAiState.value = AiStreamState.Error("Permintaan AI habis waktu. Silakan coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Bridging scenario failed", e)
                _bridgingAiState.value = AiStreamState.Error(e.localizedMessage ?: "Gagal memuat skenario AI.")
            }
        }
    }

    fun evaluateBridgingAnswer(scenarioText: String, userAnswer: String) {
        if (userAnswer.isBlank()) return
        viewModelScope.launch {
            _bridgingEvalAiState.value = AiStreamState.Loading
            try {
                var latest = ""
                aiService.streamBridgingEvaluation(scenarioText, userAnswer).collect { partial ->
                    latest = partial
                    _bridgingEvalAiState.value = AiStreamState.Streaming(partial)
                }
                _bridgingEvalAiState.value = AiStreamState.Success(latest)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Bridging evaluation timed out", e)
                _bridgingEvalAiState.value = AiStreamState.Error("Evaluasi jawaban AI habis waktu. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Bridging evaluation failed", e)
                _bridgingEvalAiState.value = AiStreamState.Error(e.localizedMessage ?: "Gagal mengevaluasi jawaban.")
            }
        }
    }

    fun generateFormationMatchAdvice(profile: UserStudyProfile, summary: String) {
        viewModelScope.launch {
            _formationAdviceAiState.value = AiStreamState.Loading
            try {
                var latest = ""
                aiService.streamFormationMatchAdvice(profile, summary).collect { partial ->
                    latest = partial
                    _formationAdviceAiState.value = AiStreamState.Streaming(partial)
                }
                _formationAdviceAiState.value = AiStreamState.Success(latest)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Formation match AI timed out", e)
                _formationAdviceAiState.value = AiStreamState.Error("Analisis formasi AI habis waktu. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Formation match AI failed", e)
                _formationAdviceAiState.value = AiStreamState.Error(e.localizedMessage ?: "Gagal menganalisis rekomendasi formasi.")
            }
        }
    }

    fun generatePositionRatioComparison(
        profile: UserStudyProfile,
        positions: List<MappedPositionRecommendation>,
        latestSkdScore: Int?,
    ) {
        if (positions.isEmpty()) return
        val summary = positions.take(3).joinToString("\n") { rec ->
            val ratioLabel = FormationMappingEngine.formatRatio(rec.avgHistoricalRatio)
            "- ${rec.position.positionTitle} (${rec.institution.name}): Rasio historis $ratioLabel, Peluang ${rec.passingChancePct}%, Kuota 2026 ${rec.position.quota2026}, Ambang SKD historis ${rec.historicalMedianCutoffSkd}, Risiko TMS: ${rec.position.tmsRiskNote}"
        }
        viewModelScope.launch {
            _formationAdviceAiState.value = AiStreamState.Loading
            try {
                var latest = ""
                aiService.streamPositionRatioComparison(profile, summary, latestSkdScore).collect { partial ->
                    latest = partial
                    _formationAdviceAiState.value = AiStreamState.Streaming(partial)
                }
                _formationAdviceAiState.value = AiStreamState.Success(latest)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Position ratio AI timed out", e)
                _formationAdviceAiState.value = AiStreamState.Error("Perbandingan jabatan AI habis waktu. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Position ratio AI failed", e)
                _formationAdviceAiState.value = AiStreamState.Error(e.localizedMessage ?: "Gagal membandingkan jabatan.")
            }
        }
    }

    fun generateWeaknessPlan(profile: UserStudyProfile, weaknesses: List<DetectedWeakness>) {
        viewModelScope.launch {
            _weaknessAiState.value = AiStreamState.Loading
            try {
                val notes = if (weaknesses.isEmpty()) {
                    "Belum ada kelemahan kritis; siap naik ke target skor 400+ dan SKB."
                } else {
                    weaknesses.joinToString(" | ") { "${it.title}: ${it.signal}" }
                }
                var latest = ""
                aiService.streamWeaknessDiagnosis(profile, notes).collect { partial ->
                    latest = partial
                    _weaknessAiState.value = AiStreamState.Streaming(partial)
                }
                _weaknessAiState.value = AiStreamState.Success(latest)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Weakness AI timed out", e)
                _weaknessAiState.value = AiStreamState.Error("Analisis AI habis waktu. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Weakness AI failed", e)
                _weaknessAiState.value = AiStreamState.Error(e.localizedMessage ?: "Gagal menjalankan diagnosis AI.")
            }
        }
    }

    fun auditPastedQuestion(pastedText: String) {
        if (pastedText.isBlank()) return
        val lower = pastedText.lowercase()
        val isLocalObsolete =
            "sinonim" in lower || "antonim" in lower || "lawan kata" in lower || "persamaan kata" in lower ||
                (":" in pastedText && "=" in pastedText) ||
                "ketidaksamaan" in lower
        _auditObsoleteDetected.value = isLocalObsolete
        val guardrailWarning = when {
            "sinonim" in lower || "antonim" in lower || "lawan kata" in lower || "persamaan kata" in lower ->
                "[USANG - DIHAPUS DI KEPMENPANRB 674/2026: Sinonim/Antonim] Otomatis disarankan konversi ke Penalaran Induktif.\n\n"
            ":" in pastedText && "=" in pastedText ->
                "[USANG - DIHAPUS DI KEPMENPANRB 674/2026: Analogi Kata A:B=C:D] Otomatis disarankan konversi ke Penalaran Induktif.\n\n"
            "ketidaksamaan" in lower ->
                "[USANG - DIHAPUS DI KEPMENPANRB 674/2026: Ketidaksamaan Gambar] Otomatis disarankan konversi ke Penalaran Matriks 3x3.\n\n"
            else -> ""
        }
        viewModelScope.launch {
            _auditAiState.value = if (guardrailWarning.isNotEmpty()) {
                AiStreamState.Streaming(guardrailWarning)
            } else {
                AiStreamState.Loading
            }
            try {
                var latest = ""
                aiService.streamAuditPastedQuestion(pastedText).collect { partial ->
                    latest = guardrailWarning + partial
                    if ("USANG" in latest.uppercase() || "DIHAPUS" in latest.uppercase()) {
                        _auditObsoleteDetected.value = true
                    }
                    _auditAiState.value = AiStreamState.Streaming(latest)
                }
                _auditAiState.value = AiStreamState.Success(latest)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Audit question timed out", e)
                _auditAiState.value = AiStreamState.Error("Audit soal AI habis waktu. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Audit question failed", e)
                _auditAiState.value = AiStreamState.Error(e.localizedMessage ?: "Gagal mengaudit soal.")
            }
        }
    }

    fun auditImageQuestion(bitmap: Bitmap, note: String = "") {
        _auditObsoleteDetected.value = false
        viewModelScope.launch {
            _auditAiState.value = AiStreamState.Loading
            try {
                var latest = ""
                aiService.streamAuditImageQuestion(bitmap, note).collect { partial ->
                    latest = partial
                    if ("USANG" in partial.uppercase() || "DIHAPUS" in partial.uppercase()) {
                        _auditObsoleteDetected.value = true
                    }
                    _auditAiState.value = AiStreamState.Streaming(partial)
                }
                _auditAiState.value = AiStreamState.Success(latest)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Image audit timed out", e)
                _auditAiState.value = AiStreamState.Error("Pemindaian foto AI habis waktu. Coba lagi.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Image audit failed", e)
                _auditAiState.value = AiStreamState.Error(e.localizedMessage ?: "Gagal memindai foto soal.")
            }
        }
    }

    fun convertAuditedTo2026(sourceText: String, targetPattern: String) {
        viewModelScope.launch {
            _transferQuestionLoading.value = true
            _transferQuestionError.value = null
            _transferQuestion.value = null
            try {
                val q = aiService.convertTo2026Question(
                    sourceQuestion = sourceText.ifBlank { "Analogi Kata / Ketidaksamaan Gambar CPNS" },
                    targetPatternLabel = targetPattern,
                )
                _transferQuestion.value = q
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Convert 2026 timed out", e)
                _transferQuestionError.value = "Konversi ke pola 2026 habis waktu. Coba lagi."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Convert 2026 failed", e)
                _transferQuestionError.value = e.localizedMessage ?: "Gagal mengonversi soal ke pola 2026."
            } finally {
                _transferQuestionLoading.value = false
            }
        }
    }

    fun startNewTeachBack(topicTitle: String) {
        _teachBackTopic.value = topicTitle
        teachBackHistory.clear()
        _teachBackTurn.value = 1
        _teachBackScore.value = null
        _teachBackMessages.value = emptyList()
        _teachBackAiState.value = AiStreamState.Idle
    }

    fun submitTeachBackExplanation(
        explanation: String,
        allCards: List<SpacedCardProgress>,
    ) {
        if (explanation.isBlank()) return
        viewModelScope.launch {
            val topic = _teachBackTopic.value
            val currentTurn = _teachBackTurn.value.coerceIn(1, 3)
            _teachBackMessages.value = _teachBackMessages.value + TeachBackMessage(isUser = true, text = explanation)
            _teachBackAiState.value = AiStreamState.Loading
            try {
                var latest = ""
                aiService.streamTeachBackReply(
                    topicTitle = topic,
                    history = teachBackHistory.toList(),
                    userExplanation = explanation,
                    turnNumber = currentTurn,
                ).collect { partial ->
                    latest = partial
                    _teachBackAiState.value = AiStreamState.Streaming(partial)
                }
                teachBackHistory.add(content("user") { text(explanation) })
                teachBackHistory.add(content("model") { text(latest) })
                _teachBackMessages.value = _teachBackMessages.value + TeachBackMessage(isUser = false, text = latest)
                _teachBackAiState.value = AiStreamState.Success(latest)

                val scoreMatch = Regex("SKOR\\s*:\\s*(\\d{1,3})", RegexOption.IGNORE_CASE).find(latest)
                val parsedScore = scoreMatch?.groupValues?.getOrNull(1)?.toIntOrNull()?.coerceIn(0, 100)
                if (parsedScore != null) {
                    _teachBackScore.value = parsedScore
                }

                val needsRepeatTomorrow = "ULANG BESOK" in latest.uppercase() || (parsedScore != null && parsedScore < 75)
                if (currentTurn >= 3 || needsRepeatTomorrow || parsedScore != null) {
                    if (needsRepeatTomorrow) {
                        val matched = allCards.firstOrNull {
                            it.conceptTitle.contains(topic.take(12), ignoreCase = true) ||
                                topic.contains(it.subtest, ignoreCase = true)
                        }
                        if (matched != null) {
                            val tomorrow = SpacedRepetitionEngine.currentEpochDay() + 1L
                            repository.saveSpacedCardReview(
                                matched.copy(
                                    intervalDays = 1L,
                                    nextDueEpochDay = tomorrow,
                                    flaggedForTeachBack = true,
                                )
                            )
                        }
                    }
                    repository.recordStudySession(
                        StudySessionRecord(
                            userId = currentUserId,
                            sessionType = SessionType.TEACH_BACK.name,
                            title = "Teach-Back: ${topic.take(60)}",
                            passedGate = !needsRepeatTomorrow,
                            durationSeconds = 180L,
                            weaknessSummary = if (needsRepeatTomorrow) "Skor ${parsedScore ?: 60}/100 -> antrean +1 hari" else "Skor ${parsedScore ?: 85}/100 (Tuntas)",
                            aiFeedback = latest.take(1500),
                        )
                    )
                }

                if (currentTurn < 3) {
                    _teachBackTurn.value = currentTurn + 1
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Teach-Back timed out", e)
                _teachBackAiState.value = AiStreamState.Error("Respons AI habis waktu. Coba kirim ulang penjelasan Anda.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Teach-Back failed", e)
                _teachBackAiState.value = AiStreamState.Error(e.localizedMessage ?: "Sesi Teach-Back gagal.")
            }
        }
    }

    fun generateFreshTransferQuestion(card: SpacedCardProgress) {
        viewModelScope.launch {
            _transferQuestionLoading.value = true
            _transferQuestionError.value = null
            _transferQuestion.value = null
            try {
                val q = aiService.generateTransferQuestion(
                    subtest = card.subtestEnum(),
                    topicId = card.topicId,
                    topicTitle = card.conceptTitle,
                )
                _transferQuestion.value = q
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Transfer question timed out", e)
                _transferQuestionError.value = "Pembuatan soal transfer habis waktu. Coba lagi."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Transfer question failed", e)
                _transferQuestionError.value = e.localizedMessage ?: "Gagal membuat soal transfer AI."
            } finally {
                _transferQuestionLoading.value = false
            }
        }
    }

    fun clearTransferQuestion() {
        _transferQuestion.value = null
        _transferQuestionError.value = null
    }
}
