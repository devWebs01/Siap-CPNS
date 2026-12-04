package com.example.ai

import android.graphics.Bitmap
import android.util.Log
import com.example.model.CpnsQuestion
import com.example.model.Subtest
import com.example.model.UserStudyProfile
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "CpnsAiCoachService"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

class CpnsAiCoachService {

    private val coachSystemInstruction = content {
        text(
            "Anda adalah Pelatih AI CPNS 2026 profesional yang menguasai regulasi PermenPANRB Nomor 18 Tahun 2026 " +
                "dan KepmenPANRB Nomor 674 Tahun 2026. Selalu gunakan bahasa Indonesia yang ringkas, terstruktur, " +
                "tegas pada penalaran logis, dan tidak memuji berlebihan. Prioritaskan materi resmi 2026 " +
                "(Penalaran Induktif, Perbandingan 2-3 Data, Penalaran Matriks 3x3, Empat Konsensus Kebangsaan, " +
                "Bahasa Indonesia evaluatif, Adaptasi TIK beretika) serta tolak materi usang (Sinonim, Antonim, " +
                "Analogi Kata, Ketidaksamaan Gambar)."
        )
    }

    private fun createGeneralModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = coachSystemInstruction,
        )

    private val primaryModel by lazy {
        createGeneralModel(modelName = "gemini-4-hydrogen", level = ThinkingLevel.LOW)
    }

    private val fallbackModel by lazy {
        createGeneralModel(modelName = "gemini-3.5-flash-lite", level = ThinkingLevel.MINIMAL)
    }

    private val transferQuestionSchema = Schema.obj(
        properties = mapOf(
            "topicLabel" to Schema.string(description = "Label topik kisi-kisi 2026"),
            "prompt" to Schema.string(description = "Teks soal CPNS 2026 yang tajam dan bebas materi usang"),
            "options" to Schema.array(
                items = Schema.string(),
                description = "Tepat 5 pilihan jawaban A sampai E"
            ),
            "correctIndex" to Schema.integer(description = "Indeks jawaban benar 0 sampai 4"),
            "explanation" to Schema.string(description = "Pembahasan logika konsep dan jebakan pengecoh"),
        )
    )

    private fun transferConfig(level: ThinkingLevel) = generationConfig {
        responseMimeType = "application/json"
        responseSchema = transferQuestionSchema
        maxOutputTokens = 4096
        thinkingConfig = thinkingConfig {
            thinkingLevel = level
        }
    }

    private val primaryStructuredModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-4-hydrogen",
            generationConfig = transferConfig(ThinkingLevel.LOW),
            systemInstruction = coachSystemInstruction,
        )
    }

    private val fallbackStructuredModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = transferConfig(ThinkingLevel.MINIMAL),
            systemInstruction = coachSystemInstruction,
        )
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel = primaryModel,
        fallback: GenerativeModel = fallbackModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    fun streamBridgingScenario(
        profile: UserStudyProfile,
        institutionName: String,
        topicTitle: String,
    ): Flow<String> = flow {
        val prompt = """
            Buat 1 skenario imajinatif penghubung konsep (elaborative interrogation + concrete example + dual coding) untuk peserta CPNS 2026:
            - Target instansi: $institutionName
            - Jenjang / Rumpun: ${profile.educationLevelEnum().label} / ${profile.majorGroupEnum().label}
            - Topik fokus: $topicTitle
            - Konteks wajib: kaitkan dengan kondisi nyata ASN 2026 (misal ikatan dinas 5 tahun di unit vertikal, keamanan data layanan publik digital, atau prinsip Pasal 33 UUD 1945).
            Format jawaban:
            1) Skenario Kasus (3-4 kalimat)
            2) Pertanyaan Mengapa & Bagaimana untuk dijawab pengguna (2 poin)
            3) Panduan Sketsa/Pemetaan Konsep Singkat (Dual Coding)
        """.trimIndent()

        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            error("Model AI mengembalikan respons kosong.")
        }
    }

    fun streamBridgingEvaluation(
        scenarioText: String,
        userAnswer: String,
    ): Flow<String> = flow {
        val prompt = """
            Evaluasi jawaban 2–3 kalimat peserta CPNS 2026 terhadap skenario penghubung konsep berikut:
            Skenario:
            "${scenarioText.take(700)}"
            Jawaban peserta:
            "$userAnswer"

            Nilai berdasarkan tepat 3 rubrik:
            1) Kepatuhan Regulasi/Etika ASN 2026
            2) Solusi Konkret & Operasional
            3) Integrasi Konsep Lintas Topik
            Berikan skor ringkas tiap rubrik dan umpan balik korektif MAKSIMAL 80 KATA saja.
        """.trimIndent()

        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            error("Model AI mengembalikan respons kosong.")
        }
    }

    fun streamWeaknessDiagnosis(
        profile: UserStudyProfile,
        weaknessNotes: String,
    ): Flow<String> = flow {
        val prompt = """
            Analisis profil dan kelemahan belajar peserta CPNS 2026 ini:
            - Level saat ini: ${profile.skillTierEnum().label}
            - Target instansi: ${profile.targetInstitutionId}
            - Rumpun jurusan: ${profile.majorGroupEnum().label}
            - Catatan performa: $weaknessNotes
            Berikan rencana intervensi konkret 7 hari ke depan dalam 3 poin padat: (1) Perbaikan subtes/kecepatan prioritas, (2) Cara mengatasi jebakan Kisi-Kisi 2026, (3) Kapan harus mulai fokus ke SKB (60%).
        """.trimIndent()

        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            error("Model AI mengembalikan respons kosong.")
        }
    }

    fun streamFormationMatchAdvice(
        profile: UserStudyProfile,
        topRecommendationsSummary: String,
    ): Flow<String> = flow {
        val age = 2026 - profile.birthYear
        val prompt = """
            Anda adalah Konselor Strategi Formasi CPNS 2026 (hanya 24 instansi pusat / 154.052 formasi, tanpa Pemda).
            Profil peserta:
            - Jenjang & Prodi transkrip: ${profile.educationLevelEnum().label} — "${profile.studyProgram.ifBlank { profile.majorGroupEnum().label }}"
            - Rumpun: ${profile.majorGroupEnum().label}
            - IPK: ${String.format("%.2f", profile.gpa)} | Usia per 21 Des 2026: $age th | TOEFL: ${profile.toeflScore} | Tinggi: ${profile.heightCm} cm
            - Domisili: ${profile.domicileCity} | Ikatan dinas 5 th: ${if (profile.readyFor5YearBond) "Bersedia" else "Belum siap"}
            - Hasil saringan awal aplikasi: $topRecommendationsSummary

            Tugas Anda:
            1) Berikan 3 opsi strategi formasi/jabatan paling cocok dan relatif minim pesaing untuk profil di atas (manfaatkan filter masuk seperti TOEFL/usia/S-2/unit vertikal luar Jawa/kuota besar).
            2) Jelaskan risiko gugur administrasi (TMS) spesifik dari prodi transkrip & syarat khusus yang wajib dicek ulang di SSCASN sebelum kirim lamaran.
            Catatan jujur: jangan mengarang angka statistik pelamar 2026 yang belum dirilis SSCASN. Maksimal 140 kata, padat & terstruktur.
        """.trimIndent()

        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            error("Model AI mengembalikan respons kosong.")
        }
    }

    fun streamPositionRatioComparison(
        profile: UserStudyProfile,
        positionsSummary: String,
        latestSkdScore: Int?,
    ): Flow<String> = flow {
        val age = 2026 - profile.birthYear
        val prompt = """
            Anda adalah Analis Strategi Formasi CPNS 2026 berbasis data historis BKN (2021–2024) dan kuota 2026 (24 instansi pusat).
            Profil peserta:
            - Jenjang & Prodi: ${profile.educationLevelEnum().label} — "${profile.studyProgram.ifBlank { profile.majorGroupEnum().label }}"
            - IPK: ${String.format("%.2f", profile.gpa)} | Usia 21 Des 2026: $age th | TOEFL: ${profile.toeflScore} | Tinggi: ${profile.heightCm} cm
            - Skor SKD terbaru/2024: ${latestSkdScore?.toString() ?: "Belum tes"}
            Kandidat jabatan rasio terendah:
            $positionsSummary

            Tugas Anda (maksimal 150 kata, padat):
            1) Rekomendasikan 1 pilihan UTAMA dan 1 cadangan dengan kombinasi rasio pelamar terendah + peluang tembus 3x formasi tertinggi bagi profil ini.
            2) Bandingkan kesiapan skor SKD peserta terhadap ambang historis 3x formasi jabatan tersebut dan jelaskan poin krusial SKB (60%).
            3) Sebutkan 1 jebakan TMS paling fatal yang wajib dicek di SSCASN sebelum mengunci jabatan.
            Jangan mengarang angka pelamar 2026 yang belum dirilis SSCASN; gunakan data rasio historis 2021–2024 yang tersedia.
        """.trimIndent()

        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            error("Model AI mengembalikan respons kosong.")
        }
    }

    fun streamAuditPastedQuestion(pastedText: String): Flow<String> = flow {
        val prompt = """
            Audit soal latihan CPNS berikut terhadap kisi-kisi resmi KepmenPANRB Nomor 674 Tahun 2026:
            "$pastedText"
            
            Tugas Anda:
            1) Tentukan status: [RELEVAN 2026] atau [USANG / DIHAPUS]. Ingat: Sinonim, Antonim, Analogi Kata (A:B=C:D), Ketidaksamaan Gambar, dan hafalan nomor pasal mentah adalah USANG.
            2) Jelaskan alasan kebijakannya secara singkat.
            3) Jika USANG, berikan 1 contoh transformasi ke pola resmi 2026 (Penalaran Induktif / Matriks / Perbandingan 3 Data / Evaluasi Klaim / TIK Etis). Jika RELEVAN, bedah jebakan pengecohnya.
        """.trimIndent()

        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            model.generateContentStream(prompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            error("Model AI mengembalikan respons kosong.")
        }
    }

    fun streamAuditImageQuestion(
        bitmap: Bitmap,
        additionalNote: String = "",
    ): Flow<String> = flow {
        val imagePrompt = content {
            image(bitmap)
            text(
                """
                Anda adalah Auditor Kisi-Kisi CPNS 2026 (KepmenPANRB Nomor 674 Tahun 2026).
                Baca teks/gambar soal pada foto ini dengan cermat. ${if (additionalNote.isNotBlank()) "Catatan pengguna: $additionalNote" else ""}
                Tugas Anda:
                1) Tentukan status di baris pertama persis: [USANG / DIHAPUS] jika soal berupa Sinonim, Antonim, Analogi Kata (A:B=C:D), Ketidaksamaan Gambar, atau hafalan pasal mentah; atau [RELEVAN 2026] jika sesuai pola 2026.
                2) Jika RELEVAN, jelaskan jawaban terbaik dan bedah 2 jebakan pengecoh terkuat.
                3) Jika USANG, jelaskan alasan penghapusannya di KepmenPANRB 674/2026 dan berikan versi transformasi pola resmi 2026 (Penalaran Induktif atau Penalaran Matriks 3x3).
                Maksimal 150 kata, padat & jelas.
                """.trimIndent()
            )
        }

        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            model.generateContentStream(imagePrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            error("Model AI gagal membaca gambar soal. Pastikan foto cukup terang.")
        }
    }

    suspend fun convertTo2026Question(
        sourceQuestion: String,
        targetPatternLabel: String,
    ): CpnsQuestion {
        val prompt = """
            Ubah/konversi konteks soal berikut menjadi 1 soal BARU berstandar resmi KepmenPANRB 674/2026 dengan pola "$targetPatternLabel":
            Sumber: "${sourceQuestion.take(450)}"
            Syarat ketat:
            - Hapus total pola usang (Sinonim, Antonim, Analogi Kata, Ketidaksamaan Gambar).
            - Jika target Penalaran Induktif: sajikan 3 fakta/data terpisah lalu minta generalisasi prinsip paling sah.
            - Jika target Matriks / Perbandingan 3 Data: sajikan relasi kuantitatif P, Q, R atau aturan transformasi baris/kolom 3x3 dalam teks terstruktur.
            - Berikan tepat 5 opsi (A..E), 1 jawaban benar, dan bedah 2 pengecoh terkuat pada pembahasan.
        """.trimIndent()

        val jsonString = runWithFallback(
            primary = primaryStructuredModel,
            fallback = fallbackStructuredModel,
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            error("AI tidak mengembalikan soal konversi 2026.")
        }

        val json = JSONObject(jsonString)
        val optionsArr = json.getJSONArray("options")
        val options = (0 until optionsArr.length()).map { optionsArr.getString(it) }
            .take(5)
            .let { list -> if (list.size == 5) list else list + List(5 - list.size) { "Opsi tambahan" } }

        val correctIdx = json.optInt("correctIndex", 0).coerceIn(0, 4)
        return CpnsQuestion(
            id = "ai_conv_${System.currentTimeMillis()}",
            subtest = Subtest.TIU,
            topicId = if ("matriks" in targetPatternLabel.lowercase()) "tiu_matriks" else "tiu_induktif",
            topicLabel = json.optString("topicLabel", targetPatternLabel),
            isNew2026Pattern = true,
            prompt = json.getString("prompt"),
            options = options,
            correctIndex = correctIdx,
            explanation = json.getString("explanation"),
            recommendedSeconds = 45,
        )
    }

    suspend fun streamTeachBackReply(
        topicTitle: String,
        history: List<Content>,
        userExplanation: String,
        turnNumber: Int = 1,
    ): Flow<String> = flow {
        val promptToSend = when {
            turnNumber <= 1 || history.isEmpty() -> """
                [PUTARAN 1/3 - PROMPTING & DETEKSI CELAH LOGIKA]
                Mode Teach-Back Tutup Buku (Fiorella & Mayer 2013).
                Topik: "$topicTitle".
                Penjelasan awal peserta:
                "$userExplanation"

                Tugas Anda sebagai penguji kritis:
                1) Luruskan bagian yang kabur, asumsi luar, atau beda tipis antara skor 5 vs 4 (TKP) / langkah logika (TIU/TWK).
                2) Ajukan tepat 1 pertanyaan uji kasus ekstrem (probing edge-case) untuk Putaran 2: "Bagaimana jika kondisi X diubah menjadi Y, apakah simpulan/tindakan Anda tetap sah?".
            """.trimIndent()

            turnNumber == 2 -> """
                [PUTARAN 2/3 - PROBING EDGE-CASE]
                Jawaban lanjutan peserta atas skenario uji kasus Anda:
                "$userExplanation"

                Tugas Anda:
                1) Uji ketahanan argumen peserta terhadap pengecualian regulasi/logika (misal batas kewenangan, etika data, atau implikasi berbalik).
                2) Minta 1 pembuktian penutup paling tajam dari peserta untuk penilaian akhir di Putaran 3.
            """.trimIndent()

            else -> """
                [PUTARAN 3/3 - SCORING & SYNC SPACED REPETITION]
                Penjelasan penutup peserta pada topik "$topicTitle":
                "$userExplanation"

                Tugas Anda:
                1) Berikan nilai numerik wajib di baris pertama dengan format persis: SKOR: [angka 0-100]/100
                2) Rangkum miskonsepsi tersisa dalam 2 poin singkat.
                3) Akhiri dengan tag persis [SIAP LANJUT] jika skor >= 75, atau [ULANG BESOK] jika skor < 75.
            """.trimIndent()
        }

        val accumulated = StringBuilder()
        runWithFallback { model ->
            accumulated.clear()
            val chat = model.startChat(history = history)
            chat.sendMessageStream(promptToSend).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    accumulated.append(delta)
                    emit(accumulated.toString())
                }
            }
        }
        if (accumulated.isBlank()) {
            error("Model AI mengembalikan respons kosong.")
        }
    }

    suspend fun generateTransferQuestion(
        subtest: Subtest,
        topicId: String,
        topicTitle: String,
    ): CpnsQuestion {
        val prompt = """
            Buat 1 soal BARU (variasi transfer, bukan teks lama) berstandar KepmenPANRB 674/2026 untuk:
            - Subtes: ${subtest.code}
            - Topik: $topicTitle
            Syarat ketat:
            - Dilarang membuat soal Sinonim, Antonim, atau Analogi Kata.
            - Jika TIU Verbal, buat soal Penalaran Induktif (3 fakta -> prinsip umum) atau Silogisme 2 premis.
            - Jika TIU Numerik, buat Perbandingan 3 Data Kuantitatif P, Q, dan R.
            - Jika TWK, buat studi kasus Empat Konsensus Kebangsaan atau Evaluasi Klaim Bahasa Indonesia.
            - Berikan tepat 5 opsi (A..E) dengan 1 jawaban paling tepat dan pembahasan logika yang jelas.
        """.trimIndent()

        val jsonString = runWithFallback(
            primary = primaryStructuredModel,
            fallback = fallbackStructuredModel,
        ) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (jsonString.isBlank()) {
            error("AI tidak mengembalikan soal terstruktur.")
        }

        val json = JSONObject(jsonString)
        val optionsArr = json.getJSONArray("options")
        val options = (0 until optionsArr.length()).map { optionsArr.getString(it) }
            .take(5)
            .let { list -> if (list.size == 5) list else list + List(5 - list.size) { "Opsi tambahan" } }

        val correctIdx = json.optInt("correctIndex", 0).coerceIn(0, 4)
        return CpnsQuestion(
            id = "ai_${System.currentTimeMillis()}",
            subtest = if (subtest == Subtest.TKP) Subtest.TWK else subtest,
            topicId = topicId,
            topicLabel = json.optString("topicLabel", topicTitle),
            isNew2026Pattern = true,
            prompt = json.getString("prompt"),
            options = options,
            correctIndex = correctIdx,
            explanation = json.getString("explanation"),
            recommendedSeconds = 45,
        )
    }
}
