package com.example.engine

import com.example.model.MajorGroup
import com.example.model.SkillTier
import com.example.model.SpacedCardProgress
import com.example.model.StudySessionRecord
import com.example.model.Subtest
import com.example.model.UserStudyProfile

data class DetectedWeakness(
    val id: String,
    val title: String,
    val signal: String,
    val intervention: String,
    val actionRoute: String,
    val isCritical: Boolean,
)

data class CognitiveLoadStatus(
    val minutesToday: Int,
    val dailyCapMinutes: Int,
    val continuousSessionMinutes: Int,
    val shouldRecommendBreak: Boolean,
    val isCooldownLocked: Boolean,
    val cooldownMinutes: Int,
    val guardMessage: String,
    val deficitSubtest: Subtest? = null,
)

object WeaknessAndLoadEngine {

    fun detectDeficitSubtest(
        profile: UserStudyProfile,
        sessions: List<StudySessionRecord>,
    ): Subtest? {
        val recentTwo = sessions.filter {
            it.sessionType == "TRYOUT_SKD_CAT" || it.sessionType == "DIAGNOSTIC_2026"
        }.take(2)
        if (recentTwo.isEmpty() || recentTwo.all { it.passedGate }) return null
        val pathway = profile.pathwayEnum()
        val latest = recentTwo.first()
        return when {
            pathway.tiuGate > 0 && latest.tiuScore < pathway.tiuGate + 15 -> Subtest.TIU
            pathway.twkGate > 0 && latest.twkScore < pathway.twkGate + 15 -> Subtest.TWK
            pathway.tkpGate > 0 && latest.tkpScore < pathway.tkpGate + 15 -> Subtest.TKP
            else -> null
        }
    }

    fun detectWeaknesses(
        profile: UserStudyProfile,
        cards: List<SpacedCardProgress>,
        sessions: List<StudySessionRecord>,
        eligibility: EligibilityReport,
        tkpSwitchNoiseCount: Int = 0,
    ): List<DetectedWeakness> {
        val list = mutableListOf<DetectedWeakness>()
        val recentSkd = sessions.filter {
            it.sessionType == "TRYOUT_SKD_CAT" || it.sessionType == "DIAGNOSTIC_2026"
        }.take(2)
        val latestSkd = recentSkd.firstOrNull()

        // 1. RULE_PG_DEFICIT (2 simulasi terakhir < PG -> Subtest Gatekeeping Lock 55%)
        if (recentSkd.any { !it.passedGate } && latestSkd != null) {
            val pathway = profile.pathwayEnum()
            val deficits = buildList {
                if (pathway.twkGate > 0 && latestSkd.twkScore < pathway.twkGate) add("TWK (${latestSkd.twkScore}/${pathway.twkGate})")
                if (pathway.tiuGate > 0 && latestSkd.tiuScore < pathway.tiuGate) add("TIU (${latestSkd.tiuScore}/${pathway.tiuGate})")
                if (pathway.tkpGate > 0 && latestSkd.tkpScore < pathway.tkpGate) add("TKP (${latestSkd.tkpScore}/${pathway.tkpGate})")
            }
            if (deficits.isNotEmpty()) {
                list += DetectedWeakness(
                    id = "pg_deficit",
                    title = "Defisit Ambang Batas (Subtest Gatekeeping Lock)",
                    signal = "Terdeteksi di bawah PG pada: ${deficits.joinToString(", ")}.",
                    intervention = "Kenaikan level topik lain ditahan; porsi blok silang dikunci 55% pada subtes defisit hingga mencapai PG + 15 poin.",
                    actionRoute = "practice",
                    isCritical = true,
                )
            }
        }

        // 2. RULE_TIME_SINK (>65 detik/soal -> Speed Drill 45 detik dengan kunci opsi)
        val slowCards = cards.filter { it.avgSecondsPerQuestion > 65L && it.totalAttempts > 0L }
        if (slowCards.isNotEmpty()) {
            list += DetectedWeakness(
                id = "time_sink",
                title = "Pemborosan Waktu / Time Sink (>65 detik/soal)",
                signal = "Rerata >65 dtk pada ${slowCards.joinToString { it.topicId }} (maks ${slowCards.maxOf { it.avgSecondsPerQuestion }} dtk).",
                intervention = "Aktifkan Speed-Drill 45 Detik (opsi terkunci otomatis di detik ke-45 untuk melatih skip-and-flag).",
                actionRoute = "speed_drill",
                isCritical = true,
            )
        }

        // 3. RULE_2026_GAP (<60% pada 4 tag baru)
        val new2026Ids = setOf("tiu_induktif", "tiu_perbandingan_3", "tiu_matriks", "tkp_tik_etis")
        val weak2026 = cards.filter { it.topicId in new2026Ids && it.totalAttempts > 0L && it.lastAccuracyPct < 60L }
        if (weak2026.isNotEmpty()) {
            list += DetectedWeakness(
                id = "gap_2026",
                title = "Kesenjangan Kisi-Kisi Baru 2026",
                signal = "Akurasi < 60% pada pola baru: ${weak2026.joinToString { it.conceptTitle }}.",
                intervention = "Sisipkan mikro-materi visual + 5 soal bertingkat dasar dan tuntaskan Teach-Back AI sebelum soal transfer.",
                actionRoute = "teachback",
                isCritical = true,
            )
        }

        // 4. RULE_TKP_NOISE (answer_switch_count >= 2 pada TKP atau turun skor 5->3/4)
        val tkpCard = cards.firstOrNull { it.subtest == Subtest.TKP.name }
        if (tkpSwitchNoiseCount > 0 || (tkpCard != null && tkpCard.totalAttempts > 0L && tkpCard.lastAccuracyPct < 75L)) {
            list += DetectedWeakness(
                id = "tkp_noise",
                title = "Keraguan & Noise Jawaban TKP",
                signal = if (tkpSwitchNoiseCount > 0) {
                    "Terdeteksi $tkpSwitchNoiseCount kali pergantian jawaban TKP (>= 2x klik ulang) yang rawan menurunkan skor 5 menjadi 3/4."
                } else {
                    "Konsistensi TKP skor 5 masih di bawah 75%."
                },
                intervention = "Tinjau perbandingan berdampingan Opsi Skor 5 vs Skor 4 & patuhi batas jawab TKP maks 35 detik tanpa ganti di menit akhir.",
                actionRoute = "teachback",
                isCritical = false,
            )
        }

        // 5. Ketimpangan Latar Jurusan
        when (profile.majorGroupEnum()) {
            MajorGroup.SAINS_TEKNIK -> {
                val twkTkpCards = cards.filter { it.subtest == Subtest.TWK.name || it.subtest == Subtest.TKP.name }
                if (twkTkpCards.any { it.totalAttempts == 0L || it.lastAccuracyPct < 70L }) {
                    list += DetectedWeakness(
                        id = "major_imbalance",
                        title = "Ketimpangan Rumpun Sains/Teknik",
                        signal = "Sesama pelamar eksakta kuat di TIU; keunggulan peringkat 3x formasi ditentukan TWK & TKP.",
                        intervention = "Porsi blok silang memperbesar TWK Empat Konsensus & TKP Adaptasi TIK Etis (pemecah seri pertama).",
                        actionRoute = "practice",
                        isCritical = false,
                    )
                }
            }
            MajorGroup.SOSIAL_HUKUM -> {
                val tiuCards = cards.filter { it.subtest == Subtest.TIU.name }
                if (tiuCards.any { it.totalAttempts == 0L || it.lastAccuracyPct < 70L }) {
                    list += DetectedWeakness(
                        id = "major_imbalance",
                        title = "Ketimpangan Rumpun Sosial/Hukum",
                        signal = "Perlu penguatan TIU Numerik 3-Data (P, Q, R) dan Penalaran Matriks 3x3.",
                        intervention = "Gunakan Kertas Buram Digital (Dual Coding) & substitusi batas nilai tanpa menghitung desimal tuntas.",
                        actionRoute = "practice",
                        isCritical = false,
                    )
                }
            }
            else -> Unit
        }

        // 6. RULE_SKB_READY (Skor >= 395 2x berturut-turut + lulus PG) & Risiko Administrasi
        val adminBlockers = eligibility.findings.filter { it.severity == CheckSeverity.BLOCKER }
        val twoConsecutive395 = recentSkd.size >= 2 && recentSkd.all { it.passedGate && it.totalScore >= 395L }
        if (adminBlockers.isNotEmpty()) {
            list += DetectedWeakness(
                id = "admin_risk",
                title = "Risiko Gugur Administrasi / Syarat Khusus",
                signal = adminBlockers.first().title,
                intervention = adminBlockers.first().detail,
                actionRoute = "profile",
                isCritical = true,
            )
        } else if (twoConsecutive395 || profile.skillTierEnum() == SkillTier.LANJUTAN) {
            list += DetectedWeakness(
                id = "skb_unlock",
                title = "Modul SKB Accelerator Terbuka (Bobot 60%)",
                signal = if (twoConsecutive395) {
                    "Skor tryout stabil >= 395 sebanyak 2x berturut-turut dan seluruh subtes lolos PG!"
                } else {
                    "Profil Lanjutan siap mencicil kurikulum SKB lebih awal daripada pesaing."
                },
                intervention = "Aktifkan simulasi SKB CAT (BerAKHLAK + teknis jabatan) sesuai catatan instansi: ${eligibility.institution.skbTypeNote}.",
                actionRoute = "tryout",
                isCritical = false,
            )
        }

        return list
    }

    fun evaluateCognitiveLoad(
        profile: UserStudyProfile,
        continuousMinutes: Int,
        sessionAccuracyDropPct: Int = 0,
        deficitSubtest: Subtest? = null,
    ): CognitiveLoadStatus {
        val cap = profile.dailyStudyCapMinutes.toInt().coerceIn(30, 240)
        val today = profile.studyMinutesToday.toInt()
        val hitCap = today >= cap
        val hitSittingLimit = continuousMinutes >= 60
        val hitAccuracyDrop = sessionAccuracyDropPct > 15
        val locked = hitCap || hitSittingLimit || hitAccuracyDrop
        val cooldownMins = when {
            hitAccuracyDrop || hitCap -> 45
            hitSittingLimit -> 30
            else -> 0
        }

        val msg = when {
            hitAccuracyDrop -> "Akurasi 10 soal terakhir turun $sessionAccuracyDropPct% (>15% kelelahan kognitif). Kunci Jeda Wajib $cooldownMins menit aktif — hindari belajar kebut semalam."
            hitSittingLimit -> "Batas duduk fokus 60 menit tercapai. Kunci Jeda Wajib $cooldownMins menit aktif (wajib jeda min 2 jam antar sesi 45–60 menit)."
            hitCap -> "Batas efektif harian $cap menit tercapai! Kunci Jeda Wajib aktif agar konsolidasi memori berjalan optimal."
            else -> "Ritme aman (${today}/$cap mnt • 6 hari aktif + 1 hari libur penuh/minggu)."
        }

        return CognitiveLoadStatus(
            minutesToday = today,
            dailyCapMinutes = cap,
            continuousSessionMinutes = continuousMinutes,
            shouldRecommendBreak = locked,
            isCooldownLocked = locked,
            cooldownMinutes = cooldownMins,
            guardMessage = msg,
            deficitSubtest = deficitSubtest,
        )
    }
}
