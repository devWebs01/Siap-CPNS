package com.example.engine

import com.example.model.ScheduleMode
import com.example.model.SpacedCardProgress
import com.example.model.Subtest
import kotlin.math.roundToInt

/**
 * Empirically calibrated Spaced Repetition Engine based on Cepeda et al. (2008, 2009):
 * - Sprint 60 Hari (RI ~60-70d): Day 1 -> +1d -> +3d -> +9d -> +18d -> Final week 1-2d
 * - Jangka Panjang 2027 (RI 180-350d): Day 1 -> +1d -> +5d -> +14d -> +30d -> +32d
 */
object SpacedRepetitionEngine {

    // 2027-02-02 UTC epoch day (1970-01-01 + 20851 days)
    const val SKD_2026_START_EPOCH_DAY = 20851L
    private val sprintIntervalsDays = listOf(1L, 3L, 9L, 18L)
    private val longTermIntervalsDays = listOf(1L, 5L, 14L, 30L)

    fun currentEpochDay(): Long = System.currentTimeMillis() / 86_400_000L

    fun retentionIntervalDays(todayEpochDay: Long = currentEpochDay()): Long =
        (SKD_2026_START_EPOCH_DAY - todayEpochDay).coerceAtLeast(1L)

    fun scheduleReview(
        card: SpacedCardProgress,
        wasCorrect: Boolean,
        elapsedSeconds: Int,
        mode: ScheduleMode,
        todayEpochDay: Long = currentEpochDay(),
    ): SpacedCardProgress {
        val ri = retentionIntervalDays(todayEpochDay)
        val effectiveMode = if (ri <= 75L) ScheduleMode.SPRINT_60_HARI else mode
        val intervals = when (effectiveMode) {
            ScheduleMode.SPRINT_60_HARI -> sprintIntervalsDays
            ScheduleMode.JANGKA_PANJANG_2027 -> longTermIntervalsDays
        }

        val newTotal = card.totalAttempts + 1L
        val newCorrect = card.correctAttempts + if (wasCorrect) 1L else 0L
        val newAccuracy = ((newCorrect.toDouble() / newTotal.toDouble()) * 100.0).roundToInt().toLong()
        val newAvgSec = if (card.totalAttempts == 0L) {
            elapsedSeconds.toLong().coerceIn(1L, 600L)
        } else {
            ((card.avgSecondsPerQuestion * card.totalAttempts + elapsedSeconds) / newTotal)
                .coerceIn(1L, 600L)
        }

        val isFastCorrect = wasCorrect && elapsedSeconds < 35
        val newFastStreak = if (isFastCorrect) card.consecutiveFastCorrect + 1L else 0L

        val nextStage: Long
        var nextInterval: Long
        val flagTeachBack: Boolean

        if (!wasCorrect) {
            // Reset interval back to step 0 (+1 day) on error or TKP < 4
            nextStage = 0L
            nextInterval = 1L
            flagTeachBack = true
        } else {
            // Fast & accurate (<35s): jump +2 stages per Pipeline 3 spec
            val stepIncrement = if (isFastCorrect) 2L else 1L
            nextStage = (card.stageIndex + stepIncrement).coerceAtMost((intervals.size - 1).toLong())
            nextInterval = if (effectiveMode == ScheduleMode.JANGKA_PANJANG_2027 && nextStage >= intervals.lastIndex) {
                (ri * 0.07).roundToInt().toLong().coerceIn(14L, 45L)
            } else {
                intervals[nextStage.toInt()]
            }
            // Final Consolidation Window (RI <= 7 days): pull borderline cards to round(0.25 * RI) (1-2 days)
            if (ri <= 7L && (newAccuracy < 85L || card.flaggedForTeachBack)) {
                nextInterval = (ri * 0.25).roundToInt().toLong().coerceIn(1L, 2L)
            }
            flagTeachBack = card.flaggedForTeachBack && newAccuracy < 75L
        }

        return card.copy(
            stageIndex = nextStage,
            intervalDays = nextInterval,
            nextDueEpochDay = todayEpochDay + nextInterval,
            consecutiveFastCorrect = newFastStreak,
            totalAttempts = newTotal,
            correctAttempts = newCorrect,
            lastAccuracyPct = newAccuracy,
            avgSecondsPerQuestion = newAvgSec,
            flaggedForTeachBack = flagTeachBack,
        )
    }

    fun initialDeck(userId: String, todayEpochDay: Long = currentEpochDay()): List<SpacedCardProgress> = listOf(
        SpacedCardProgress(
            id = "tiu_induktif",
            userId = userId,
            topicId = "tiu_induktif",
            subtest = Subtest.TIU.name,
            categoryLabel = "TIU Verbal • Kisi-Kisi Baru 2026",
            conceptTitle = "Penalaran Induktif & Generalisasi Multi-Fakta",
            stageIndex = 0L,
            intervalDays = 1L,
            nextDueEpochDay = todayEpochDay,
            flaggedForTeachBack = false,
        ),
        SpacedCardProgress(
            id = "tiu_perbandingan_3",
            userId = userId,
            topicId = "tiu_perbandingan_3",
            subtest = Subtest.TIU.name,
            categoryLabel = "TIU Numerik • Diperluas 2026",
            conceptTitle = "Perbandingan Kuantitatif 2–3 Variabel (P, Q, R)",
            stageIndex = 0L,
            intervalDays = 1L,
            nextDueEpochDay = todayEpochDay,
            flaggedForTeachBack = false,
        ),
        SpacedCardProgress(
            id = "tiu_matriks",
            userId = userId,
            topicId = "tiu_matriks",
            subtest = Subtest.TIU.name,
            categoryLabel = "TIU Figural • Kisi-Kisi Baru 2026",
            conceptTitle = "Penalaran Matriks Grid 3x3 & Transformasi Sudut",
            stageIndex = 0L,
            intervalDays = 1L,
            nextDueEpochDay = todayEpochDay,
            flaggedForTeachBack = false,
        ),
        SpacedCardProgress(
            id = "twk_konsensus",
            userId = userId,
            topicId = "twk_konsensus",
            subtest = Subtest.TWK.name,
            categoryLabel = "TWK • Empat Konsensus Kebangsaan",
            conceptTitle = "Implementasi Pasal 33, Kewenangan Lembaga & Integritas ASN",
            stageIndex = 0L,
            intervalDays = 1L,
            nextDueEpochDay = todayEpochDay,
            flaggedForTeachBack = false,
        ),
        SpacedCardProgress(
            id = "twk_bahasa_evaluatif",
            userId = userId,
            topicId = "twk_bahasa_evaluatif",
            subtest = Subtest.TWK.name,
            categoryLabel = "TWK • Bahasa Indonesia Evaluatif 2026",
            conceptTitle = "Evaluasi Klaim, Struktur SPOK & Simpulan Deduktif-Induktif",
            stageIndex = 0L,
            intervalDays = 1L,
            nextDueEpochDay = todayEpochDay,
            flaggedForTeachBack = false,
        ),
        SpacedCardProgress(
            id = "tkp_tik_etis",
            userId = userId,
            topicId = "tkp_tik_etis",
            subtest = Subtest.TKP.name,
            categoryLabel = "TKP • Adaptasi TIK Etis & Anti-Radikalisme",
            conceptTitle = "Dilema Inovasi Digital, Keamanan Data Publik & Skor 5 Konsisten",
            stageIndex = 0L,
            intervalDays = 1L,
            nextDueEpochDay = todayEpochDay,
            flaggedForTeachBack = false,
        ),
        SpacedCardProgress(
            id = "tiu_analitis",
            userId = userId,
            topicId = "tiu_analitis",
            subtest = Subtest.TIU.name,
            categoryLabel = "TIU Verbal • Manajemen Waktu",
            conceptTitle = "Penalaran Analitis Meja Melingkar & Sketsa Kertas Buram",
            stageIndex = 0L,
            intervalDays = 1L,
            nextDueEpochDay = todayEpochDay + 1L,
            flaggedForTeachBack = false,
        ),
        SpacedCardProgress(
            id = "skb_berakhlak",
            userId = userId,
            topicId = "skb_berakhlak",
            subtest = Subtest.SKB.name,
            categoryLabel = "SKB (Bobot 60%) • Nilai Dasar ASN",
            conceptTitle = "BerAKHLAK, Realisasi Anggaran & Statistika Dasar",
            stageIndex = 0L,
            intervalDays = 1L,
            nextDueEpochDay = todayEpochDay + 2L,
            flaggedForTeachBack = false,
        ),
    )

    fun stageLabel(stageIndex: Long, mode: ScheduleMode): String {
        val list = if (mode == ScheduleMode.SPRINT_60_HARI) sprintIntervalsDays else longTermIntervalsDays
        val idx = stageIndex.toInt().coerceIn(0, list.lastIndex)
        return "Tahap ${idx + 1}/${list.size} (+${list[idx]} hari)"
    }
}
