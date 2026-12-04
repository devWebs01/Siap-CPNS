package com.example.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

inline fun <reified T : Enum<T>> safeEnumValueOf(raw: String?, default: T): T {
    if (raw.isNullOrBlank()) return default
    return enumValues<T>().firstOrNull { it.name == raw } ?: default
}

enum class EducationLevel(val label: String, val formasi2026Count: String) {
    SMA_SMK("SMA / SMK Sederajat", "33.009 formasi (10 instansi)"),
    D_III("Diploma III (D-III)", "30.529 formasi"),
    D_IV("Diploma IV (D-IV)", "38.945 formasi"),
    S_1("Sarjana (S-1)", "49.439 formasi"),
    S_2("Magister / Profesi (S-2)", "18.103 formasi"),
    S_3("Doktor / Subspesialis (S-3)", "769 formasi"),
}

enum class MajorGroup(val label: String, val curriculumHint: String) {
    SAINS_TEKNIK("Sains, Teknik, MIPA, TI", "Fokus tambahan TWK & TKP untuk mengungguli sesama rumpun eksakta"),
    SOSIAL_HUKUM("Sosial, Hukum, Ekonomi, Adm.", "Fokus tambahan TIU Numerik 3-Data & Penalaran Matriks 3x3"),
    PENDIDIKAN("Kependidikan / Keguruan", "Cek linieritas sertifikat pendidik & Literasi B. Inggris SKB 15%"),
    KESEHATAN("Kesehatan & Kedokteran", "Cek STR aktif, batas usia Dokter Spesialis 40 th & SKB bidang"),
    UMUM("Umum / Lintas Jurusan", "Porsi seimbang TWK, TIU 2026, dan TKP Etis"),
}

enum class AccreditationLevel(val label: String) {
    UNGGUL_A("Unggul / A"),
    BAIK_SEKALI_B("Baik Sekali / B"),
    BAIK_C("Baik / C"),
    BELUM_DIKETAHUI("Belum Dipastikan"),
}

enum class EmploymentStatus(val label: String) {
    UMUM("Pelamar Umum (Non-ASN)"),
    PPPK_AKTIF("PPPK Aktif (Boleh daftar tanpa izin PPK di Permen 18/2026)"),
    PPPK_PARUH_WAKTU("PPPK Paruh Waktu (Wajib izin PPK/PyB)"),
}

enum class SelectionPathway(
    val label: String,
    val twkGate: Int,
    val tiuGate: Int,
    val tkpGate: Int,
    val minTotalGate: Int? = null,
    val durationMinutes: Int = 100
) {
    UMUM("Jalur Umum", 65, 80, 166, null, 100),
    CUM_LAUDE("Lulusan Terbaik (Cum Laude)", 0, 85, 0, 311, 100),
    DIASPORA("Diaspora", 0, 85, 0, 311, 100),
    DISABILITAS("Penyandang Disabilitas", 0, 60, 0, 286, 130),
    PAPUA("Putra/Putri Papua", 0, 60, 0, 286, 130),
}

enum class SkillTier(val label: String, val targetScoreLabel: String) {
    BELUM_DIAGNOSTIK("Belum Diagnostik", "Ikuti Tes Diagnostik 2026"),
    PEMULA("Pemula", "Amankan Ambang Batas 65 / 80 / 166"),
    MENENGAH("Menengah", "Stabilkan Skor Peringkat 391–400+"),
    LANJUTAN("Lanjutan", "Tembus 410+ & Siapkan SKB (60%)"),
}

enum class ScheduleMode(val label: String, val subtitle: String) {
    SPRINT_60_HARI("Mode Sprint 60 Hari", "Menuju SKD CPNS 2–21 Feb 2027 (jeda +1, +3, +9, +18 hari)"),
    JANGKA_PANJANG_2027("Mode Jangka Panjang", "Persiapan 4–12 bulan (jeda +1, +5, +14, +30 hari)"),
}

enum class Subtest(val code: String, val fullName: String, val questionCount: Int, val maxScore: Int) {
    TWK("TWK", "Tes Wawasan Kebangsaan", 30, 150),
    TIU("TIU", "Tes Intelegensia Umum", 35, 175),
    TKP("TKP", "Tes Karakteristik Pribadi", 45, 225),
    SKB("SKB", "Seleksi Kompetensi Bidang", 80, 500),
}

enum class SessionType(val label: String) {
    DIAGNOSTIC_2026("Tes Diagnostik 2026"),
    TRYOUT_SKD_CAT("Tryout SKD CAT BKN"),
    TRYOUT_SKB_CAT("Simulasi SKB CAT"),
    INTERLEAVED_DRILL("Latihan Silang (Interleaving)"),
    MICRO_RETRIEVAL("Micro-Retrieval Acak"),
    TEACH_BACK("Sesi Teach-Back AI"),
    BRIDGING_SCENARIO("Skenario Penghubung Konsep"),
}

@Keep
@IgnoreExtraProperties
data class UserStudyProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Peserta CPNS",
    val educationLevel: String = EducationLevel.S_1.name,
    val majorGroup: String = MajorGroup.UMUM.name,
    val studyProgram: String = "",
    val gpa: Double = 3.20,
    val graduationYear: Long = 2024L,
    val accreditationAtGrad: String = AccreditationLevel.UNGGUL_A.name,
    val birthYear: Long = 2000L,
    val employmentStatus: String = EmploymentStatus.UMUM.name,
    val targetInstitutionId: String = "kemenhut",
    val pathway: String = SelectionPathway.UMUM.name,
    val toeflScore: Long = 0L,
    val heightCm: Long = 165L,
    val skd2024Score: Long = 0L,
    val skd2024Eligible: Boolean = false,
    val readyFor5YearBond: Boolean = true,
    val domicileCity: String = "Jakarta",
    val skillTier: String = SkillTier.BELUM_DIAGNOSTIK.name,
    val scheduleMode: String = ScheduleMode.SPRINT_60_HARI.name,
    val studyMinutesToday: Long = 0L,
    val dailyStudyCapMinutes: Long = 90L,
    val streakDays: Long = 1L,
    val onboardingDone: Boolean = false,
    val diagnosticDone: Boolean = false,
    val reminderHour: Long = 19L,
    val reminderMinute: Long = 30L,
    val microRetrievalPerDay: Long = 2L,
    val customGeminiApiKey: String = "",
    val aiTokenProviderMode: String = "AUTO",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun hasCustomGeminiKey(): Boolean = customGeminiApiKey.trim().isNotEmpty()
    fun isUsingGoogleAccountToken(): Boolean = aiTokenProviderMode != "MANUAL_KEY" || !hasCustomGeminiKey()
    fun educationLevelEnum(): EducationLevel = safeEnumValueOf(educationLevel, EducationLevel.S_1)
    fun majorGroupEnum(): MajorGroup = safeEnumValueOf(majorGroup, MajorGroup.UMUM)
    fun accreditationEnum(): AccreditationLevel = safeEnumValueOf(accreditationAtGrad, AccreditationLevel.UNGGUL_A)
    fun employmentStatusEnum(): EmploymentStatus = safeEnumValueOf(employmentStatus, EmploymentStatus.UMUM)
    fun pathwayEnum(): SelectionPathway = safeEnumValueOf(pathway, SelectionPathway.UMUM)
    fun skillTierEnum(): SkillTier = safeEnumValueOf(skillTier, SkillTier.BELUM_DIAGNOSTIK)
    fun scheduleModeEnum(): ScheduleMode = safeEnumValueOf(scheduleMode, ScheduleMode.SPRINT_60_HARI)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "displayName" to displayName.trim().take(80).ifEmpty { "Peserta CPNS" },
        "educationLevel" to educationLevelEnum().name,
        "majorGroup" to majorGroupEnum().name,
        "studyProgram" to studyProgram.trim().take(100),
        "gpa" to gpa.coerceIn(0.0, 4.0),
        "graduationYear" to graduationYear.coerceIn(1990L, 2030L),
        "accreditationAtGrad" to accreditationEnum().name,
        "birthYear" to birthYear.coerceIn(1980L, 2012L),
        "employmentStatus" to employmentStatusEnum().name,
        "targetInstitutionId" to targetInstitutionId.trim().take(40),
        "pathway" to pathwayEnum().name,
        "toeflScore" to toeflScore.coerceIn(0L, 677L),
        "heightCm" to heightCm.coerceIn(0L, 230L),
        "skd2024Score" to skd2024Score.coerceIn(0L, 550L),
        "skd2024Eligible" to skd2024Eligible,
        "readyFor5YearBond" to readyFor5YearBond,
        "domicileCity" to domicileCity.trim().take(80),
        "skillTier" to skillTierEnum().name,
        "scheduleMode" to scheduleModeEnum().name,
        "studyMinutesToday" to studyMinutesToday.coerceIn(0L, 600L),
        "dailyStudyCapMinutes" to dailyStudyCapMinutes.coerceIn(30L, 240L),
        "streakDays" to streakDays.coerceIn(0L, 1000L),
        "onboardingDone" to onboardingDone,
        "diagnosticDone" to diagnosticDone,
        "reminderHour" to reminderHour.coerceIn(0L, 23L),
        "reminderMinute" to reminderMinute.coerceIn(0L, 59L),
        "microRetrievalPerDay" to microRetrievalPerDay.coerceIn(0L, 5L),
        "customGeminiApiKey" to customGeminiApiKey.trim(),
        "aiTokenProviderMode" to aiTokenProviderMode.trim(),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun toProfileUpdateMap(): Map<String, Any> = mapOf(
        "displayName" to displayName.trim().take(80).ifEmpty { "Peserta CPNS" },
        "educationLevel" to educationLevelEnum().name,
        "majorGroup" to majorGroupEnum().name,
        "studyProgram" to studyProgram.trim().take(100),
        "gpa" to gpa.coerceIn(0.0, 4.0),
        "graduationYear" to graduationYear.coerceIn(1990L, 2030L),
        "accreditationAtGrad" to accreditationEnum().name,
        "birthYear" to birthYear.coerceIn(1980L, 2012L),
        "employmentStatus" to employmentStatusEnum().name,
        "targetInstitutionId" to targetInstitutionId.trim().take(40),
        "pathway" to pathwayEnum().name,
        "toeflScore" to toeflScore.coerceIn(0L, 677L),
        "heightCm" to heightCm.coerceIn(0L, 230L),
        "skd2024Score" to skd2024Score.coerceIn(0L, 550L),
        "skd2024Eligible" to skd2024Eligible,
        "readyFor5YearBond" to readyFor5YearBond,
        "domicileCity" to domicileCity.trim().take(80),
        "scheduleMode" to scheduleModeEnum().name,
        "dailyStudyCapMinutes" to dailyStudyCapMinutes.coerceIn(30L, 240L),
        "onboardingDone" to onboardingDone,
        "reminderHour" to reminderHour.coerceIn(0L, 23L),
        "reminderMinute" to reminderMinute.coerceIn(0L, 59L),
        "microRetrievalPerDay" to microRetrievalPerDay.coerceIn(0L, 5L),
        "customGeminiApiKey" to customGeminiApiKey.trim(),
        "aiTokenProviderMode" to aiTokenProviderMode.trim(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class SpacedCardProgress(
    @DocumentId val id: String = "",
    val userId: String = "",
    val topicId: String = "",
    val subtest: String = Subtest.TIU.name,
    val categoryLabel: String = "",
    val conceptTitle: String = "",
    val stageIndex: Long = 0L,
    val intervalDays: Long = 1L,
    val nextDueEpochDay: Long = 20426L,
    val consecutiveFastCorrect: Long = 0L,
    val totalAttempts: Long = 0L,
    val correctAttempts: Long = 0L,
    val lastAccuracyPct: Long = 0L,
    val avgSecondsPerQuestion: Long = 0L,
    val flaggedForTeachBack: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun subtestEnum(): Subtest = safeEnumValueOf(subtest, Subtest.TIU)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "topicId" to topicId.trim().take(64),
        "subtest" to subtestEnum().name,
        "categoryLabel" to categoryLabel.trim().take(80),
        "conceptTitle" to conceptTitle.trim().take(140),
        "stageIndex" to stageIndex.coerceIn(0L, 10L),
        "intervalDays" to intervalDays.coerceIn(0L, 60L),
        "nextDueEpochDay" to nextDueEpochDay.coerceIn(19000L, 30000L),
        "consecutiveFastCorrect" to consecutiveFastCorrect.coerceIn(0L, 100L),
        "totalAttempts" to totalAttempts.coerceIn(0L, 1000L),
        "correctAttempts" to correctAttempts.coerceIn(0L, 1000L),
        "lastAccuracyPct" to lastAccuracyPct.coerceIn(0L, 100L),
        "avgSecondsPerQuestion" to avgSecondsPerQuestion.coerceIn(0L, 600L),
        "flaggedForTeachBack" to flaggedForTeachBack,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )

    fun toReviewUpdateMap(): Map<String, Any> = mapOf(
        "stageIndex" to stageIndex.coerceIn(0L, 10L),
        "intervalDays" to intervalDays.coerceIn(0L, 60L),
        "nextDueEpochDay" to nextDueEpochDay.coerceIn(19000L, 30000L),
        "consecutiveFastCorrect" to consecutiveFastCorrect.coerceIn(0L, 100L),
        "totalAttempts" to totalAttempts.coerceIn(0L, 1000L),
        "correctAttempts" to correctAttempts.coerceIn(0L, 1000L),
        "lastAccuracyPct" to lastAccuracyPct.coerceIn(0L, 100L),
        "avgSecondsPerQuestion" to avgSecondsPerQuestion.coerceIn(0L, 600L),
        "flaggedForTeachBack" to flaggedForTeachBack,
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class StudySessionRecord(
    @DocumentId val id: String = "",
    val userId: String = "",
    val sessionType: String = SessionType.TRYOUT_SKD_CAT.name,
    val title: String = "",
    val twkScore: Long = 0L,
    val tiuScore: Long = 0L,
    val tkpScore: Long = 0L,
    val totalScore: Long = 0L,
    val passedGate: Boolean = false,
    val durationSeconds: Long = 0L,
    val avgSecondsPerItem: Long = 0L,
    val weaknessSummary: String = "",
    val aiFeedback: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
) {
    fun sessionTypeEnum(): SessionType = safeEnumValueOf(sessionType, SessionType.TRYOUT_SKD_CAT)

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "sessionType" to sessionTypeEnum().name,
        "title" to title.trim().take(120).ifEmpty { sessionTypeEnum().label },
        "twkScore" to twkScore.coerceIn(0L, 150L),
        "tiuScore" to tiuScore.coerceIn(0L, 175L),
        "tkpScore" to tkpScore.coerceIn(0L, 225L),
        "totalScore" to totalScore.coerceIn(0L, 550L),
        "passedGate" to passedGate,
        "durationSeconds" to durationSeconds.coerceIn(0L, 10800L),
        "avgSecondsPerItem" to avgSecondsPerItem.coerceIn(0L, 600L),
        "weaknessSummary" to weaknessSummary.trim().take(600),
        "aiFeedback" to aiFeedback.trim().take(2000),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp(),
    )
}

data class CentralInstitutionSpec(
    val id: String,
    val name: String,
    val sector: String,
    val quota2026: Int,
    val minGpa: Double,
    val minToefl: Int,
    val toeflNote: String,
    val acceptsToeflPrediction: Boolean,
    val maxGeneralAge: Int,
    val specialAgeNote: String,
    val minHeightCm: Int,
    val skbTypeNote: String,
    val salaryRangeLabel: String,
    val supportedLevels: List<EducationLevel>,
)

data class TimelinePhase(
    val title: String,
    val dateRange: String,
    val actionTip: String,
    val isUrgentNow: Boolean = false,
)

enum class AuditStatus2026 { BARU, DIPERBARUI, USANG }

data class TopicAuditItem(
    val id: String,
    val subtest: Subtest,
    val title: String,
    val status: AuditStatus2026,
    val policyBasis: String,
    val guidance: String,
)

enum class MatrixShape { CIRCLE, TRIANGLE, SQUARE, DIAMOND, PLUS, STAR }

data class MatrixCell(
    val shape: MatrixShape,
    val count: Int = 1,
    val filled: Boolean = false,
    val rotationDeg: Int = 0,
)

data class FiguralMatrixSpec(
    val cells: List<MatrixCell?>, // 9 cells for 3x3 grid; index 8 is null ("?")
    val optionGrids: List<MatrixCell>, // 5 candidate cells for A..E
)

data class CpnsQuestion(
    val id: String,
    val subtest: Subtest,
    val topicId: String,
    val topicLabel: String,
    val isNew2026Pattern: Boolean,
    val prompt: String,
    val options: List<String>, // 5 options A..E
    val correctIndex: Int = 0, // For TWK/TIU/SKB
    val tkpWeights: List<Int> = emptyList(), // 5 weights (1..5) for TKP
    val explanation: String,
    val recommendedSeconds: Int,
    val figuralMatrix: FiguralMatrixSpec? = null,
)

data class HistoricalCycleRatio(
    val year: Int,
    val applicants: Int,
    val quota: Int,
    val cutoffSkd3x: Int,
) {
    val ratio: Double
        get() = applicants.toDouble() / quota.coerceAtLeast(1)
}

enum class HistoricalTrendDirection(val label: String) {
    MENURUN("Rasio Menurun"),
    STABIL("Stabil"),
    MENINGKAT("Pesaing Naik"),
}

enum class RatioCompetitionTier(val label: String) {
    SANGAT_LONGGAR("Sangat Longgar"),
    MINIM_PESAING("Minim Pesaing"),
    SEDANG("Persaingan Sedang"),
    KETAT("Sangat Ketat"),
}

data class FormationPositionSpec(
    val id: String,
    val institutionId: String,
    val positionTitle: String,
    val unitPlacement: String,
    val educationLevels: List<EducationLevel>,
    val majorGroups: List<MajorGroup>,
    val minGpa: Double,
    val minToefl: Int,
    val acceptsToeflPrediction: Boolean,
    val maxAge: Int,
    val minHeightCm: Int,
    val quota2026: Int,
    val historicalCycles: List<HistoricalCycleRatio>,
    val barrierFactors: List<String>,
    val tmsRiskNote: String,
    val salaryRangeLabel: String,
    val specialAdvantageNote: String? = null,
)

