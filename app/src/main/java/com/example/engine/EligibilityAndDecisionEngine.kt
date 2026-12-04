package com.example.engine

import com.example.model.AccreditationLevel
import com.example.model.CentralInstitutionSpec
import com.example.model.EducationLevel
import com.example.model.EmploymentStatus
import com.example.model.MajorGroup
import com.example.model.UserStudyProfile

enum class CheckSeverity { PASS, WARNING, BLOCKER }

data class EligibilityFinding(
    val title: String,
    val detail: String,
    val severity: CheckSeverity,
)

data class Skd2024Decision(
    val recommendationTitle: String,
    val recommendationBody: String,
    val shouldUse2024Score: Boolean,
)

enum class CompetitionLevel(val label: String) {
    MINIM_PESAING("Minim Pesaing Relatif"),
    SEDANG("Persaingan Sedang"),
    KETAT("Kompetitif / Ketat"),
}

data class FormationRecommendation(
    val institution: CentralInstitutionSpec,
    val fitScore: Int,
    val competitionLevel: CompetitionLevel,
    val suggestedRoleHint: String,
    val lowCompetitionReasons: List<String>,
    val meetsAllBasicRules: Boolean,
    val cautionNote: String?,
)

data class EligibilityReport(
    val institution: CentralInstitutionSpec,
    val overallEligible: Boolean,
    val findings: List<EligibilityFinding>,
    val skd2024Decision: Skd2024Decision,
    val curriculumFocusAdvice: String,
    val recommendations: List<FormationRecommendation> = emptyList(),
)

object EligibilityAndDecisionEngine {

    private const val SELECTION_YEAR = 2026

    fun evaluate(profile: UserStudyProfile): EligibilityReport {
        val inst = Cpns2026Catalog.findInstitution(profile.targetInstitutionId)
        val findings = mutableListOf<EligibilityFinding>()
        val age = (SELECTION_YEAR - profile.birthYear).toInt()
        val edu = profile.educationLevelEnum()

        // 1. Jenjang pendidikan & pemetaan ke 309 jabatan SSCASN
        if (edu in inst.supportedLevels) {
            findings += EligibilityFinding(
                title = "Jenjang Pendidikan Sesuai (${edu.label})",
                detail = "${inst.name} membuka formasi ${edu.label} (dari 309 jabatan SSCASN 2026). Pastikan nama prodi di transkrip cocok persis—bahkan beda satu kata dapat memicu TMS.",
                severity = CheckSeverity.PASS,
            )
        } else {
            findings += EligibilityFinding(
                title = "Jenjang Pendidikan Belum Cocok",
                detail = "${inst.name} memprioritaskan ${inst.supportedLevels.joinToString { it.label }}. Pertimbangkan instansi lain yang membuka ${edu.formasi2026Count}.",
                severity = CheckSeverity.BLOCKER,
            )
        }

        // Khusus lulusan SMA/SMK: rapor semester I-VI >= 80,00 pada 10 instansi
        if (edu == EducationLevel.SMA_SMK) {
            findings += EligibilityFinding(
                title = "Syarat Rapor SMA/SMK (33.009 Formasi di 10 Instansi)",
                detail = "Untuk instansi seperti Kemenhut (Polhut/Manggala Agni), Kemenham, atau BSSN, pastikan nilai rapor Matematika & Bahasa Inggris semester I–VI minimal 80,00.",
                severity = CheckSeverity.WARNING,
            )
        }

        // 2. IPK & Akreditasi pada Tanggal Kelulusan
        if (profile.gpa >= inst.minGpa) {
            findings += EligibilityFinding(
                title = "IPK Memenuhi (${String.format("%.2f", profile.gpa)} >= ${String.format("%.2f", inst.minGpa)})",
                detail = "Akreditasi (${profile.accreditationEnum().label}) wajib memakai status pada tanggal kelulusan ${profile.graduationYear} di ijazah, bukan akreditasi terbaru.",
                severity = CheckSeverity.PASS,
            )
        } else {
            findings += EligibilityFinding(
                title = "IPK Di Bawah Ambang Instansi",
                detail = "IPK ${String.format("%.2f", profile.gpa)} di bawah syarat minimum ${String.format("%.2f", inst.minGpa)} untuk ${inst.name}.",
                severity = CheckSeverity.BLOCKER,
            )
        }

        if (profile.accreditationEnum() == AccreditationLevel.BELUM_DIKETAHUI) {
            findings += EligibilityFinding(
                title = "Verifikasi Akreditasi Tahun Lulus (${profile.graduationYear})",
                detail = "Cek pangkalan data BAN-PT/LAM tepat pada tanggal ijazah agar tidak gugur Tidak Memenuhi Syarat (TMS).",
                severity = CheckSeverity.WARNING,
            )
        }

        // 3. Usia Spesifik Instansi
        val effectiveMaxAge = when {
            inst.id == "kemenkum" && edu == EducationLevel.SMA_SMK -> 28
            inst.id == "kemenkum" && edu == EducationLevel.D_III -> 30
            edu == EducationLevel.S_3 -> 40
            else -> inst.maxGeneralAge
        }
        if (age in 18..effectiveMaxAge) {
            findings += EligibilityFinding(
                title = "Batas Usia Aman per 21 Des 2026 ($age th <= $effectiveMaxAge th)",
                detail = "${inst.specialAgeNote}. Umur dihitung presisi terhadap batas pendaftaran 21 Desember 2026.",
                severity = CheckSeverity.PASS,
            )
        } else {
            findings += EligibilityFinding(
                title = "Peringatan Batas Usia ($age tahun)",
                detail = "Per 21 Desember 2026, batas usia ${inst.name} untuk profil Anda maksimal $effectiveMaxAge tahun (${inst.specialAgeNote}).",
                severity = CheckSeverity.BLOCKER,
            )
        }

        // 4. TOEFL / Bahasa Inggris + masa berlaku 2 tahun
        if (inst.minToefl > 0) {
            if (profile.toeflScore >= inst.minToefl) {
                val predWarn = if (!inst.acceptsToeflPrediction) {
                    " Catatan: ${inst.name} menolak TOEFL Prediction — wajib sertifikat resmi (ITP/iBT/IELTS) yang masih berlaku <= 730 hari (2 tahun) per 21 Des 2026."
                } else {
                    " Pastikan tanggal terbit sertifikat <= 730 hari (maks 2 tahun) pada 21 Des 2026."
                }
                findings += EligibilityFinding(
                    title = "Skor TOEFL Memenuhi (${profile.toeflScore} >= ${inst.minToefl})",
                    detail = "${inst.toeflNote}$predWarn",
                    severity = if (!inst.acceptsToeflPrediction) CheckSeverity.WARNING else CheckSeverity.PASS,
                )
            } else {
                findings += EligibilityFinding(
                    title = "Syarat Bahasa Inggris Belum Terpenuhi (Min ${inst.minToefl})",
                    detail = "${inst.toeflNote}. Segera jadwalkan tes sebelum 14 Des 2026 (atau pasca-SKD khusus Mahkamah Agung).",
                    severity = if (inst.id == "mahkamah_agung") CheckSeverity.WARNING else CheckSeverity.BLOCKER,
                )
            }
        } else {
            findings += EligibilityFinding(
                title = "Bebas Unggah Sertifikat TOEFL",
                detail = inst.toeflNote,
                severity = CheckSeverity.PASS,
            )
        }

        // 5. Syarat Sertifikat Pendidik / STR / Bonus KDKMP / Tinggi Badan
        if (profile.majorGroupEnum() == MajorGroup.PENDIDIKAN || inst.id == "kemendikdasmen") {
            findings += EligibilityFinding(
                title = "Cek Sertifikat Pendidik & SKB Bahasa Inggris 15%",
                detail = "Pelamar Guru/Dosen wajib memastikan kepemilikan sertifikat pendidik linier serta menyiapkan modul Literasi Bahasa Inggris/pedagogik berbobot 15%.",
                severity = CheckSeverity.WARNING,
            )
        }
        if (profile.majorGroupEnum() == MajorGroup.KESEHATAN || inst.id == "kemenkes") {
            findings += EligibilityFinding(
                title = "Wajib STR Aktif & Batas Usia Dokter Spesialis (40 th)",
                detail = "Pastikan Surat Tanda Registrasi (STR) masih berlaku saat mendaftar formasi tenaga kesehatan.",
                severity = CheckSeverity.WARNING,
            )
        }
        if (inst.id == "kemenkop") {
            findings += EligibilityFinding(
                title = "Peluang Bonus Nilai SKB 10% (KDKMP & KNMP)",
                detail = "Pelamar jalur prioritas KDKMP/KNMP dengan nilai TPK minimal 120 memperoleh tambahan +40 s.d. +50 poin SKB (maks 400/500).",
                severity = CheckSeverity.PASS,
            )
        }

        if (inst.minHeightCm > 0) {
            if (profile.heightCm in 1 until inst.minHeightCm) {
                findings += EligibilityFinding(
                    title = "Tinggi Badan Perlu Dicek (${profile.heightCm} cm)",
                    detail = "Jabatan fisik ${inst.name} mensyaratkan tinggi minimal ${inst.minHeightCm} cm (pria) / ~5 cm lebih rendah (wanita). Cek jabatan non-fisik bila tersedia.",
                    severity = CheckSeverity.WARNING,
                )
            } else {
                findings += EligibilityFinding(
                    title = "Peta Tes SKB Lanjutan (${inst.name})",
                    detail = inst.skbTypeNote,
                    severity = CheckSeverity.WARNING,
                )
            }
        }

        // 6. Status PPPK & PPPK Paruh Waktu
        when (profile.employmentStatusEnum()) {
            EmploymentStatus.PPPK_AKTIF -> findings += EligibilityFinding(
                title = "Status PPPK Aktif (PermenPANRB 18/2026)",
                detail = "Boleh melamar tanpa syarat nasional masa kerja 1 tahun atau izin PPK di PermenPANRB 18/2026, namun wajib mundur sebelum penetapan NIP (Pasal 52).",
                severity = CheckSeverity.WARNING,
            )
            EmploymentStatus.PPPK_PARUH_WAKTU -> findings += EligibilityFinding(
                title = "PPPK Paruh Waktu Wajib Izin PPK/PyB",
                detail = "Sesuai PermenPANRB 9/2026, wajib mengurus surat persetujuan tertulis PPK/PyB sebelum mendaftar di SSCASN.",
                severity = CheckSeverity.WARNING,
            )
            EmploymentStatus.UMUM -> Unit
        }

        // 7. Ikatan Kerja 5 Tahun (Pasal 55) + 143 Titik CAT + Pemecah Seri
        if (!profile.readyFor5YearBond) {
            findings += EligibilityFinding(
                title = "Peringatan Ikatan Dinas 5 Tahun (Pasal 55)",
                detail = "CPNS 2026 hanya di instansi pusat (unit vertikal daerah) dan dilarang pindah alasan pribadi minimal 5 tahun. Pertimbangkan ulang sebelum mendaftar di luar domisili.",
                severity = CheckSeverity.BLOCKER,
            )
        } else {
            findings += EligibilityFinding(
                title = "Siap Penempatan 5 Tahun & Kisaran Gaji ${inst.salaryRangeLabel}",
                detail = "Bandingkan gaji (${inst.salaryRangeLabel}) dengan biaya hidup lokasi penempatan serta pilih titik terdekat dari ${Cpns2026Catalog.TOTAL_CAT_LOCATIONS} lokasi CAT (36 BKN + 107 mandiri) untuk ${profile.domicileCity.ifBlank { "domisili Anda" }}.",
                severity = CheckSeverity.PASS,
            )
        }

        // 8. Kalkulator Keputusan SKD 2024 vs Tes Ulang 2026
        val skdDecision = evaluateSkd2024(profile, inst)

        // 9. Saran Porsi Kurikulum Berbasis Rumpun Jurusan
        val majorAdvice = when (profile.majorGroupEnum()) {
            MajorGroup.SAINS_TEKNIK -> "Alumni Sains/Teknik umumnya kuat di TIU. Gandakan porsi TWK Empat Konsensus & TKP Adaptasi TIK (pemecah seri pertama Pasal 28 ayat 6) untuk unggul di peringkat 3x formasi."
            MajorGroup.SOSIAL_HUKUM -> "Perbanyak speed-drill TIU Numerik (Perbandingan 2–3 Data) & Penalaran Matriks 3x3 dengan kertas buram agar TIU aman jauh di atas ambang batas 80."
            MajorGroup.PENDIDIKAN -> "Perkuat TIU Penalaran Induktif & Matriks serta siapkan modul Literasi Bahasa Inggris / pedagogik berbobot 15% untuk SKB (bobot akhir 60%)."
            MajorGroup.KESEHATAN -> "Jaga konsistensi TKP skor 5 (Pelayanan Publik & Etika) serta verifikasi STR aktif sebelum batas unggah 14 Desember 2026."
            MajorGroup.UMUM -> "Terapkan pola interleaving A-B-C: 20m TWK kasus + 25m TIU campuran 2026 + 20m TKP setiap hari (6 hari aktif, 1 hari istirahat penuh)."
        }

        val hasBlocker = findings.any { it.severity == CheckSeverity.BLOCKER }
        val recommendations = buildFormationRecommendations(profile)
        return EligibilityReport(
            institution = inst,
            overallEligible = !hasBlocker,
            findings = findings,
            skd2024Decision = skdDecision,
            curriculumFocusAdvice = majorAdvice,
            recommendations = recommendations,
        )
    }

    fun buildFormationRecommendations(profile: UserStudyProfile): List<FormationRecommendation> {
        val age = (SELECTION_YEAR - profile.birthYear).toInt()
        val edu = profile.educationLevelEnum()
        val major = profile.majorGroupEnum()

        val majorTargets = when (major) {
            MajorGroup.SAINS_TEKNIK -> setOf("kemenhut", "bps", "bssn", "kkp", "kementan", "bgn", "kemendiktisaintek")
            MajorGroup.SOSIAL_HUKUM -> setOf("kemenimipas", "kemenkum", "kemenham", "kejaksaan", "mahkamah_agung", "kemenkop", "kemenkeu", "bpkp", "bpk", "bkkbn", "kemenlu", "bin")
            MajorGroup.PENDIDIKAN -> setOf("kemendikdasmen", "kemendiktisaintek", "kemenag_uiii")
            MajorGroup.KESEHATAN -> setOf("kemenkes", "bgn", "kejaksaan", "polri")
            MajorGroup.UMUM -> setOf("kemenhut", "kemenimipas", "bps", "kemenkop", "kemenham", "kementan", "kemenkop_ukm_lain")
        }

        return Cpns2026Catalog.institutions.map { inst ->
            val eduMatch = edu in inst.supportedLevels
            val effectiveMaxAge = when {
                inst.id == "kemenkum" && edu == EducationLevel.SMA_SMK -> 28
                inst.id == "kemenkum" && edu == EducationLevel.D_III -> 30
                edu == EducationLevel.S_3 -> 40
                else -> inst.maxGeneralAge
            }
            val ageMatch = age in 18..effectiveMaxAge
            val gpaMatch = profile.gpa >= inst.minGpa
            val toeflMatch = inst.minToefl == 0 || profile.toeflScore >= inst.minToefl
            val heightMatch = inst.minHeightCm == 0 || profile.heightCm <= 0 || profile.heightCm >= inst.minHeightCm
            val bondMatch = profile.readyFor5YearBond
            val meetsAllBasic = eduMatch && ageMatch && gpaMatch && toeflMatch && heightMatch && bondMatch

            var score = 30
            val reasons = mutableListOf<String>()

            if (meetsAllBasic) {
                score += 24
            } else {
                score -= 35
            }
            if (inst.id in majorTargets) {
                score += 18
                reasons += "Linier dengan rumpun ${major.label.substringBefore(",")}"
            }
            if (inst.quota2026 >= 10_000) {
                score += 22
                reasons += "Kuota jumbo ${inst.quota2026} formasi (rasio kursi lebih longgar)"
            } else if (inst.quota2026 >= 2_000) {
                score += 12
                reasons += "Kuota besar (${inst.quota2026} formasi)"
            }

            if (inst.minToefl >= 450 && profile.toeflScore >= inst.minToefl) {
                if (!inst.acceptsToeflPrediction) {
                    score += 22
                    reasons += "Filter TOEFL resmi >= ${inst.minToefl} (tolak Prediction) memangkas pesaing"
                } else {
                    score += 14
                    reasons += "Syarat TOEFL >= ${inst.minToefl} mengurangi pendaftar umum"
                }
            }
            if (inst.minHeightCm > 0 && profile.heightCm >= inst.minHeightCm) {
                score += 14
                reasons += "Tes kesamaptaan/tinggi min ${inst.minHeightCm} cm menyaring jumlah pelamar"
            }
            if ((edu == EducationLevel.S_2 || edu == EducationLevel.S_3) && inst.id == "kemendiktisaintek") {
                score += 20
                reasons += " Khusus pascasarjana S-2/S-3 (pesaing terbatas pada lulusan magister/doktor)"
            }
            if (inst.id == "kemenkes" && major == MajorGroup.KESEHATAN) {
                score += 16
                reasons += "Wajib STR aktif profesi membatasi pelamar ke nakes bersertifikat"
            }
            if (inst.id == "kemendikdasmen" && major == MajorGroup.PENDIDIKAN) {
                score += 14
                reasons += "Syarat sertifikat pendidik & SKB Bahasa Inggris 15% menyaring pelamar"
            }
            if (inst.id == "kemenkop") {
                score += 16
                reasons += "Jalur KDKMP/KNMP memberi bonus +10% skor SKB bagi pemilik TPK >= 120"
            }
            if (inst.id == "kejaksaan" && age <= 24) {
                score += 14
                reasons += "Batas usia Jaksa maks 24 th menyingkirkan pesaing usia 25–35 th"
            }
            if (inst.id in setOf("kemenhut", "kemenimipas", "bps", "kkp", "kementan", "kemenkop", "kemenkop_ukm_lain")) {
                score += 8
                reasons += "Banyak unit vertikal daerah yang umumnya lebih rendah kepadatan pelamarnya"
            }
            if (reasons.isEmpty()) {
                reasons += "Terbuka untuk jenjang ${edu.label}; utamakan unit penempatan di luar pusat kota besar"
            }

            val compLevel = when {
                inst.quota2026 >= 7_000 ||
                    (inst.minToefl >= 500 && profile.toeflScore >= inst.minToefl) ||
                    inst.id in setOf("kemendiktisaintek", "kemenhut", "kemenimipas", "kemenkes", "kemenkop", "bssn") -> CompetitionLevel.MINIM_PESAING
                inst.quota2026 >= 1_200 || inst.minHeightCm > 0 || inst.minToefl >= 450 -> CompetitionLevel.SEDANG
                else -> CompetitionLevel.KETAT
            }

            val roleHint = suggestedRoleFor(inst.id, edu, major)
            val caution = when {
                !eduMatch -> "Jenjang ${edu.label} belum masuk daftar prioritas instansi ini"
                !ageMatch -> "Usia $age th melebihi batas $effectiveMaxAge th instansi ini"
                !gpaMatch -> "IPK minimal instansi ini ${String.format("%.2f", inst.minGpa)}"
                !toeflMatch -> "Butuh sertifikat TOEFL >= ${inst.minToefl}" + if (!inst.acceptsToeflPrediction) " (Prediction ditolak)" else ""
                !heightMatch -> "Cek batas tinggi min ${inst.minHeightCm} cm untuk jabatan fisik"
                !bondMatch -> "Wajib siap ikatan kerja 5 tahun tanpa pindah"
                else -> null
            }

            FormationRecommendation(
                institution = inst,
                fitScore = score.coerceIn(0, 100),
                competitionLevel = compLevel,
                suggestedRoleHint = roleHint,
                lowCompetitionReasons = reasons.take(3),
                meetsAllBasicRules = meetsAllBasic,
                cautionNote = caution,
            )
        }
            .sortedWith(
                compareByDescending<FormationRecommendation> { it.meetsAllBasicRules }
                    .thenByDescending { it.fitScore }
                    .thenByDescending { it.institution.quota2026 }
            )
            .take(5)
    }

    private fun suggestedRoleFor(instId: String, edu: EducationLevel, major: MajorGroup): String = when (instId) {
        "kemenhut" -> if (edu == EducationLevel.SMA_SMK) "Polisi Kehutanan Pemula / Manggala Agni (unit luar Jawa)" else "Pengendali Ekosistem Hutan / Penyuluh Kehutanan Daerah"
        "kemendiktisaintek" -> "Dosen Asisten Ahli (S-2) / Lektor (S-3) PTN Wilayah Tengah & Timur"
        "kemenkes" -> "Tenaga Kesehatan Fungsional RS Vertikal / Puskesmas Penyangga (Wajib STR)"
        "kemenimipas" -> if (edu == EducationLevel.SMA_SMK) "Penjaga Tahanan / Pemeriksa Keimigrasian Wilayah" else "Pembimbing Kemasyarakatan / Analis Keimigrasian"
        "bps" -> "Statistisi / Pranata Komputer BPS Kabupaten/Kota Luar Pulau Jawa"
        "kemenkop" -> "Pengawas Koperasi Pertama (Prioritas KDKMP/KNMP dengan TPK >= 120)"
        "kemendikdasmen" -> "Guru / Pengembang Teknologi Pembelajaran (cek sertifikat pendidik)"
        "kkp" -> if (major == MajorGroup.SAINS_TEKNIK) "Pengawas Perikanan / Analis Akuakultur Daerah" else "Analis Kerja Sama / Penerjemah (Filter TOEFL ITP)"
        "bssn" -> "Manggala Informatika / Sandiman Terampil & Ahli Pertama"
        "kemenlu" -> "Diplomat / Penata Kanselerai (Filter TOEFL >= 550)"
        "kejaksaan" -> if (edu == EducationLevel.SMA_SMK) "Pengawal Tahanan / Pengelola Penanganan Perkara" else "Calon Jaksa (<=24 th) / Analis Hukum Daerah"
        "mahkamah_agung" -> if (edu == EducationLevel.SMA_SMK) "Pengamanan Persidangan / Pengadministrasi" else "Calon Hakim / Analis Perkara Peradilan (TOEFL pasca-SKD)"
        "bkkbn" -> "Penyuluh KB / Penata Kependudukan Wilayah (Filter TOEFL 450)"
        else -> if (edu == EducationLevel.SMA_SMK) "Pelaksana Teknis / Pengadministrasi Unit Vertikal Daerah" else "Jabatan Fungsional Teknis Unit Vertikal Daerah"
    }

    private fun evaluateSkd2024(
        profile: UserStudyProfile,
        inst: CentralInstitutionSpec
    ): Skd2024Decision {
        val score2024 = profile.skd2024Score.toInt()
        if (!profile.skd2024Eligible || score2024 <= 0) {
            return Skd2024Decision(
                recommendationTitle = "Ikuti Tes SKD CAT 2026",
                recommendationBody = "Anda tidak memakai skor SKD 2024. Fokus ke Mode Sprint 60 Hari menargetkan ambang batas (${profile.pathwayEnum().twkGate}/${profile.pathwayEnum().tiuGate}/${profile.pathwayEnum().tkpGate}) dan skor kompetitif 391–400+.",
                shouldUse2024Score = false,
            )
        }

        return when {
            score2024 >= 410 -> Skd2024Decision(
                recommendationTitle = "Gunakan Skor SKD 2024 ($score2024) -> Alihkan 80% ke SKB",
                recommendationBody = "Skor $score2024 (>= 410) sangat aman menembus kuota 3x formasi pada ${inst.name}. Jika jenjang pendidikan sama & memenuhi PG 2026 (65/80/166), pakai skor 2024 dan fokus ke modul SKB (bobot 60%). Catatan: pemilih skor 2024 tidak boleh ikut SKD 2026.",
                shouldUse2024Score = true,
            )
            score2024 >= 385 -> {
                val tightNote = if (inst.quota2026 <= 2000) "ketat (median 400+)" else "sedang (median 391+)"
                Skd2024Decision(
                    recommendationTitle = "Evaluasi Rasio Keketatan Formasi (Skor 2024: $score2024)",
                    recommendationBody = "Skor Anda di zona tengah (385–409) sedangkan keketatan ${inst.name} tergolong $tightNote. Bandingkan peluang kuota 3x formasi di SSCASN sebelum mengunci pakai skor 2024 atau ikut tes ulang 2026.",
                    shouldUse2024Score = score2024 >= 395 && inst.quota2026 > 2000,
                )
            }
            else -> Skd2024Decision(
                recommendationTitle = "Wajib Ikut Tes Ulang SKD 2026 (Skor 2024: $score2024 < 385)",
                recommendationBody = "Pada formasi kompetitif, batas aman peringkat 3x formasi berada di 391–400+. Skor $score2024 (< 385) berisiko besar tersingkir sebelum SKB, sehingga mengikuti SKD CAT 2026 jauh lebih menguntungkan.",
                shouldUse2024Score = false,
            )
        }
    }
}
