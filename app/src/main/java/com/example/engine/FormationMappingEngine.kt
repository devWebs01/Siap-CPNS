package com.example.engine

import com.example.model.CentralInstitutionSpec
import com.example.model.EducationLevel
import com.example.model.FormationPositionSpec
import com.example.model.HistoricalTrendDirection
import com.example.model.RatioCompetitionTier
import com.example.model.UserStudyProfile
import java.util.Locale
import kotlin.math.roundToInt

enum class FormationFilterMode(val label: String) {
    LAYAK_SAJA("Layak Syarat"),
    SEMUA("Semua Jabatan"),
    RASIO_RENDAH("Rasio <= 1:15"),
    SESUAI_JURUSAN("Sesuai Rumpun"),
}

enum class FormationSortMode(val label: String) {
    RASIO_TERENDAH("Rasio Terendah"),
    PELUANG_TERTINGGI("Peluang Tertinggi"),
    KUOTA_TERBESAR("Kuota 2026 Terbesar"),
}

data class MappedPositionRecommendation(
    val position: FormationPositionSpec,
    val institution: CentralInstitutionSpec,
    val avgHistoricalRatio: Double,
    val latestRatio2024: Double,
    val historicalMedianCutoffSkd: Int,
    val trendDirection: HistoricalTrendDirection,
    val competitionTier: RatioCompetitionTier,
    val isEligible: Boolean,
    val eligibilityBlockers: List<String>,
    val isMajorLinear: Boolean,
    val passingChancePct: Int,
    val scoreGapToCutoff: Int?,
    val activeAdvantages: List<String>,
)

object FormationMappingEngine {

    private const val SELECTION_YEAR = 2026
    private val ID_LOCALE = Locale.forLanguageTag("id-ID")

    fun formatRatio(ratio: Double): String =
        "1 : ${String.format(ID_LOCALE, "%.1f", ratio.coerceAtLeast(1.0))}"

    fun mapAllPositions(
        profile: UserStudyProfile,
        latestSkdScore: Int? = null,
    ): List<MappedPositionRecommendation> {
        val edu = profile.educationLevelEnum()
        val major = profile.majorGroupEnum()
        val age = (SELECTION_YEAR - profile.birthYear).toInt()
        val verifiedSkd2024 = if (profile.skd2024Eligible && profile.skd2024Score > 0L) {
            profile.skd2024Score.toInt()
        } else {
            0
        }
        val effectiveSkd = listOfNotNull(latestSkdScore?.takeIf { it > 0 }, verifiedSkd2024.takeIf { it > 0 })
            .maxOrNull()

        return FormationRatioCatalog.positions.map { position ->
            val inst = Cpns2026Catalog.findInstitution(position.institutionId)
            val blockers = mutableListOf<String>()

            if (edu !in position.educationLevels) {
                blockers += "Jenjang ${edu.name.replace("_", "-")} belum dibuka (butuh ${position.educationLevels.joinToString { it.name.replace("_", "-") }})"
            }

            val effectiveMaxAge = when {
                position.institutionId == "kemenkum" && edu == EducationLevel.SMA_SMK -> 28
                position.institutionId == "kemenkum" && edu == EducationLevel.D_III -> 30
                edu == EducationLevel.S_3 -> maxOf(position.maxAge, 40)
                else -> position.maxAge
            }
            if (age !in 18..effectiveMaxAge) {
                blockers += "Usia $age th melebihi batas $effectiveMaxAge th"
            }

            if (edu != EducationLevel.SMA_SMK && profile.gpa < position.minGpa) {
                blockers += "IPK ${String.format(ID_LOCALE, "%.2f", profile.gpa)} < min ${String.format(ID_LOCALE, "%.2f", position.minGpa)}"
            }

            if (position.minToefl > 0 && profile.toeflScore < position.minToefl) {
                val predNote = if (!position.acceptsToeflPrediction) " (ITP/IELTS resmi)" else ""
                blockers += "Butuh TOEFL >= ${position.minToefl}$predNote"
            }

            if (position.minHeightCm > 0 && profile.heightCm > 0 && profile.heightCm < position.minHeightCm) {
                blockers += "Tinggi ${profile.heightCm} cm < syarat min ${position.minHeightCm} cm"
            }

            if (!profile.readyFor5YearBond) {
                blockers += "Wajib bersedia ikatan kerja 5 tahun"
            }

            val isEligible = blockers.isEmpty()
            val isMajorLinear = major in position.majorGroups

            val cycles = position.historicalCycles.sortedBy { it.year }
            val totalApplicants = cycles.sumOf { it.applicants }
            val totalQuota = cycles.sumOf { it.quota }.coerceAtLeast(1)
            val avgRatio = (totalApplicants.toDouble() / totalQuota.toDouble()).coerceAtLeast(1.0)
            val latestRatio = cycles.lastOrNull()?.ratio ?: avgRatio
            val earliestRatio = cycles.firstOrNull()?.ratio ?: avgRatio
            val medianCutoff = if (cycles.isNotEmpty()) {
                cycles.map { it.cutoffSkd3x }.average().roundToInt()
            } else {
                375
            }

            val trend = when {
                latestRatio <= earliestRatio * 0.94 -> HistoricalTrendDirection.MENURUN
                latestRatio >= earliestRatio * 1.08 -> HistoricalTrendDirection.MENINGKAT
                else -> HistoricalTrendDirection.STABIL
            }

            val tier = when {
                avgRatio <= 8.0 -> RatioCompetitionTier.SANGAT_LONGGAR
                avgRatio <= 18.0 -> RatioCompetitionTier.MINIM_PESAING
                avgRatio <= 35.0 -> RatioCompetitionTier.SEDANG
                else -> RatioCompetitionTier.KETAT
            }

            val ratioBaseOdds = when {
                avgRatio <= 4.0 -> 76.0 - ((avgRatio - 2.5).coerceAtLeast(0.0) * 3.5)
                avgRatio <= 10.0 -> 70.0 - ((avgRatio - 4.0) * 3.0)
                avgRatio <= 20.0 -> 52.0 - ((avgRatio - 10.0) * 1.5)
                avgRatio <= 40.0 -> 37.0 - ((avgRatio - 20.0) * 0.7)
                else -> (23.0 - ((avgRatio - 40.0) * 0.25)).coerceAtLeast(10.0)
            }

            var bonusPoints = 0
            if (isMajorLinear) bonusPoints += 8
            val hasFilterAdvantage =
                (position.minToefl >= 450 && profile.toeflScore >= position.minToefl) ||
                    (position.minHeightCm >= 160 && profile.heightCm >= position.minHeightCm) ||
                    ((edu == EducationLevel.S_2 || edu == EducationLevel.S_3) && EducationLevel.S_1 !in position.educationLevels)
            if (hasFilterAdvantage) bonusPoints += 7
            if (trend == HistoricalTrendDirection.MENURUN) bonusPoints += 4
            if (position.quota2026 >= 5_000) bonusPoints += 4

            val scoreGap = effectiveSkd?.let { it - medianCutoff }
            val scoreDelta = if (scoreGap != null) {
                (scoreGap * 0.30).roundToInt().coerceIn(-16, 14)
            } else {
                0
            }

            val rawChance = (ratioBaseOdds.roundToInt() + bonusPoints + scoreDelta).coerceIn(10, 95)
            val finalChance = if (isEligible) rawChance else minOf(rawChance, 8)

            val advantages = buildList {
                if (avgRatio <= 8.0) {
                    add("Rasio historis sangat rendah (${formatRatio(avgRatio)}): rata-rata kurang dari 8 pelamar per kursi")
                } else if (avgRatio <= 18.0) {
                    add("Persaingan historis relatif ringan (${formatRatio(avgRatio)}) dibanding rata-rata nasional")
                }
                if (position.minToefl >= 450 && profile.toeflScore >= position.minToefl) {
                    val strictLabel = if (!position.acceptsToeflPrediction) "resmi (non-Prediction)" else ""
                    add("Anda lolos filter TOEFL $strictLabel >= ${position.minToefl} yang menyaring mayoritas pelamar")
                }
                if (position.minHeightCm >= 160 && profile.heightCm >= position.minHeightCm) {
                    add("Tinggi ${profile.heightCm} cm memenuhi syarat fisik min ${position.minHeightCm} cm")
                }
                if (isMajorLinear) {
                    add("Linier dengan rumpun ${major.label.substringBefore(",")}")
                }
                if (scoreGap != null) {
                    if (scoreGap >= 0) {
                        add("Skor SKD Anda ($effectiveSkd) +$scoreGap poin di atas ambang historis 3x formasi ($medianCutoff)")
                    } else {
                        add("Butuh +${-scoreGap} poin SKD lagi untuk menyamai median historis 3x formasi ($medianCutoff)")
                    }
                }
            }.ifEmpty {
                listOf(position.barrierFactors.firstOrNull().orEmpty())
            }

            MappedPositionRecommendation(
                position = position,
                institution = inst,
                avgHistoricalRatio = avgRatio,
                latestRatio2024 = latestRatio,
                historicalMedianCutoffSkd = medianCutoff,
                trendDirection = trend,
                competitionTier = tier,
                isEligible = isEligible,
                eligibilityBlockers = blockers,
                isMajorLinear = isMajorLinear,
                passingChancePct = finalChance,
                scoreGapToCutoff = scoreGap,
                activeAdvantages = advantages,
            )
        }
    }

    fun filterAndSort(
        mapped: List<MappedPositionRecommendation>,
        query: String = "",
        filterMode: FormationFilterMode = FormationFilterMode.LAYAK_SAJA,
        sortMode: FormationSortMode = FormationSortMode.RASIO_TERENDAH,
    ): List<MappedPositionRecommendation> {
        val trimmed = query.trim()
        val filtered = mapped.filter { item ->
            val matchesQuery = trimmed.isEmpty() ||
                item.position.positionTitle.contains(trimmed, ignoreCase = true) ||
                item.institution.name.contains(trimmed, ignoreCase = true) ||
                item.position.unitPlacement.contains(trimmed, ignoreCase = true)

            val matchesFilter = when (filterMode) {
                FormationFilterMode.LAYAK_SAJA -> item.isEligible
                FormationFilterMode.SEMUA -> true
                FormationFilterMode.RASIO_RENDAH -> item.isEligible && item.avgHistoricalRatio <= 15.0
                FormationFilterMode.SESUAI_JURUSAN -> item.isEligible && item.isMajorLinear
            }
            matchesQuery && matchesFilter
        }

        val comparator = when (sortMode) {
            FormationSortMode.RASIO_TERENDAH -> compareByDescending<MappedPositionRecommendation> { it.isEligible }
                .thenBy { it.avgHistoricalRatio }
                .thenByDescending { it.passingChancePct }

            FormationSortMode.PELUANG_TERTINGGI -> compareByDescending<MappedPositionRecommendation> { it.isEligible }
                .thenByDescending { it.passingChancePct }
                .thenBy { it.avgHistoricalRatio }

            FormationSortMode.KUOTA_TERBESAR -> compareByDescending<MappedPositionRecommendation> { it.isEligible }
                .thenByDescending { it.position.quota2026 }
                .thenBy { it.avgHistoricalRatio }
        }

        return filtered.sortedWith(comparator)
    }

    fun topLowestRatioEligible(
        profile: UserStudyProfile,
        latestSkdScore: Int? = null,
        limit: Int = 5,
    ): List<MappedPositionRecommendation> {
        val all = mapAllPositions(profile, latestSkdScore)
        val eligible = filterAndSort(
            mapped = all,
            filterMode = FormationFilterMode.LAYAK_SAJA,
            sortMode = FormationSortMode.RASIO_TERENDAH,
        )
        return if (eligible.isNotEmpty()) {
            eligible.take(limit)
        } else {
            filterAndSort(
                mapped = all,
                filterMode = FormationFilterMode.SEMUA,
                sortMode = FormationSortMode.RASIO_TERENDAH,
            ).take(limit)
        }
    }
}
