package com.example

import com.example.engine.FormationFilterMode
import com.example.engine.FormationMappingEngine
import com.example.engine.FormationSortMode
import com.example.model.EducationLevel
import com.example.model.MajorGroup
import com.example.model.UserStudyProfile
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FormationMappingEngineTest {

    private fun baseProfile(
        birthYear: Long = 2000L,
        gpa: Double = 3.45,
        toefl: Long = 500L,
        heightCm: Long = 168L,
        majorGroup: MajorGroup = MajorGroup.SAINS_TEKNIK,
        educationLevel: EducationLevel = EducationLevel.S_1,
        skd2024Score: Long = 0L,
        readyFor5YearBond: Boolean = true,
    ): UserStudyProfile = UserStudyProfile(
        userId = "test-user",
        displayName = "Budi Santoso",
        educationLevel = educationLevel.name,
        majorGroup = majorGroup.name,
        gpa = gpa,
        birthYear = birthYear,
        toeflScore = toefl,
        heightCm = heightCm,
        skd2024Eligible = skd2024Score > 0L,
        skd2024Score = skd2024Score,
        readyFor5YearBond = readyFor5YearBond,
        onboardingDone = true,
    )

    @Test
    fun topLowestRatioEligible_sortsByLowestHistoricalRatioFirst() {
        val profile = baseProfile(
            majorGroup = MajorGroup.SOSIAL_HUKUM,
            toefl = 520L,
            gpa = 3.5,
        )
        val top = FormationMappingEngine.topLowestRatioEligible(profile, limit = 5)
        assertTrue(top.isNotEmpty())
        assertTrue(top.all { it.isEligible })
        for (i in 0 until top.size - 1) {
            assertTrue(top[i].avgHistoricalRatio <= top[i + 1].avgHistoricalRatio)
        }
    }

    @Test
    fun eligibilityBlockers_enforceMaxAgeAndToeflStrictly() {
        // Age 26 (> 24 for Calon Jaksa), TOEFL 430 (< 550 for KKP Penerjemah, < 600 for Kemenag UIII)
        val profile = baseProfile(
            birthYear = 2000L, // 2026 - 2000 = 26 th
            toefl = 430L,
            gpa = 2.65,
        )
        val mapped = FormationMappingEngine.mapAllPositions(profile)

        val jaksa = mapped.first { it.position.id == "pos_kejaksaan_calon_jaksa" }
        assertFalse(jaksa.isEligible)
        assertTrue(jaksa.eligibilityBlockers.any { "Usia" in it })
        assertTrue(jaksa.passingChancePct <= 8)

        val kkpTranslator = mapped.first { it.position.id == "pos_kkp_penerjemah_itp" }
        assertFalse(kkpTranslator.isEligible)
        assertTrue(kkpTranslator.eligibilityBlockers.any { "TOEFL" in it })
        assertTrue(kkpTranslator.passingChancePct <= 8)

        val uiii = mapped.first { it.position.id == "pos_kemenag_uiii_dosen" }
        assertFalse(uiii.isEligible)
        assertTrue(uiii.eligibilityBlockers.any { "TOEFL" in it })
    }

    @Test
    fun kemenkumD3AgeLimit_allowsUpTo30AndBlocksAbove() {
        val d3Age29 = baseProfile(
            birthYear = 1997L, // age 29
            educationLevel = EducationLevel.D_III,
            majorGroup = MajorGroup.SOSIAL_HUKUM,
        )
        val mapped29 = FormationMappingEngine.mapAllPositions(d3Age29)
        val perancang29 = mapped29.first { it.position.id == "pos_kemenkum_perancang" }
        assertTrue(perancang29.isEligible)

        val d3Age32 = baseProfile(
            birthYear = 1994L, // age 32
            educationLevel = EducationLevel.D_III,
            majorGroup = MajorGroup.SOSIAL_HUKUM,
        )
        val mapped32 = FormationMappingEngine.mapAllPositions(d3Age32)
        val perancang32 = mapped32.first { it.position.id == "pos_kemenkum_perancang" }
        assertFalse(perancang32.isEligible)
        assertTrue(perancang32.eligibilityBlockers.any { "30 th" in it })
    }

    @Test
    fun higherSkdScore_increasesPassingChancePct() {
        val profile = baseProfile(majorGroup = MajorGroup.SAINS_TEKNIK, toefl = 480L)
        val lowScoreMap = FormationMappingEngine.mapAllPositions(profile, latestSkdScore = 315)
            .associateBy { it.position.id }
        val highScoreMap = FormationMappingEngine.mapAllPositions(profile, latestSkdScore = 435)
            .associateBy { it.position.id }

        val targetId = "pos_bps_statistisi_luar_jawa"
        val low = lowScoreMap.getValue(targetId)
        val high = highScoreMap.getValue(targetId)
        assertTrue(high.passingChancePct > low.passingChancePct)
        assertTrue((high.scoreGapToCutoff ?: 0) > (low.scoreGapToCutoff ?: 0))
    }

    @Test
    fun filterAndSort_filtersByQueryRatioAndMajor() {
        val profile = baseProfile(majorGroup = MajorGroup.SAINS_TEKNIK, toefl = 520L)
        val all = FormationMappingEngine.mapAllPositions(profile, latestSkdScore = 390)

        val lowRatioOnly = FormationMappingEngine.filterAndSort(
            mapped = all,
            filterMode = FormationFilterMode.RASIO_RENDAH,
            sortMode = FormationSortMode.RASIO_TERENDAH,
        )
        assertTrue(lowRatioOnly.isNotEmpty())
        assertTrue(lowRatioOnly.all { it.isEligible && it.avgHistoricalRatio <= 15.0 })

        val majorMatched = FormationMappingEngine.filterAndSort(
            mapped = all,
            filterMode = FormationFilterMode.SESUAI_JURUSAN,
            sortMode = FormationSortMode.KUOTA_TERBESAR,
        )
        assertTrue(majorMatched.isNotEmpty())
        assertTrue(majorMatched.all { it.isEligible && it.isMajorLinear })
        for (i in 0 until majorMatched.size - 1) {
            assertTrue(majorMatched[i].position.quota2026 >= majorMatched[i + 1].position.quota2026)
        }

        val queryFiltered = FormationMappingEngine.filterAndSort(
            mapped = all,
            query = "Pranata Komputer",
            filterMode = FormationFilterMode.SEMUA,
        )
        assertEquals(1, queryFiltered.size)
        assertEquals("pos_bps_statistisi_luar_jawa", queryFiltered.first().position.id)
    }
}
