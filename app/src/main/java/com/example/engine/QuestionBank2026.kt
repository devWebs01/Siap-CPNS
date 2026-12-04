package com.example.engine

import com.example.model.CpnsQuestion
import com.example.model.FiguralMatrixSpec
import com.example.model.MajorGroup
import com.example.model.MatrixCell
import com.example.model.MatrixShape
import com.example.model.SelectionPathway
import com.example.model.Subtest
import kotlin.math.roundToInt

object QuestionBank2026 {

    val coreQuestions: List<CpnsQuestion> = listOf(
        // ==================== TWK (8 Butir: Empat Konsensus & Bahasa Indonesia Evaluatif) ====================
        CpnsQuestion(
            id = "twk_01",
            subtest = Subtest.TWK,
            topicId = "twk_konsensus",
            topicLabel = "Empat Konsensus • Pasal 33 UUD 1945",
            isNew2026Pattern = true,
            prompt = "Dalam program penguatan koperasi desa, seorang pejabat daerah mengusulkan agar hak suara rapat anggota ditentukan berdasarkan besarnya modal investor swasta supaya keputusan lebih cepat, sementara pihak lain meminta voting bebas tanpa edukasi konstitusi. Tindakan paling tepat sesuai Pasal 33 ayat (1) UUD 1945 adalah...",
            options = listOf(
                "Menyetujui hak suara berbasis modal agar efisiensi koperasi segera tercapai",
                "Membiarkan anggota melakukan voting bebas tanpa menjelaskan asas koperasi",
                "Menolak perubahan hak suara dan tetap menjaga prinsip satu anggota satu suara melalui skema kemitraan yang sah",
                "Membubarkan koperasi desa dan menggantinya dengan perseroan terbatas murni",
                "Menunda seluruh aktivitas usaha hingga undang-undang baru disahkan DPR",
            ),
            correctIndex = 2,
            explanation = "Pasal 33 ayat (1) UUD 1945 menegaskan perekonomian disusun sebagai usaha bersama berdasar atas asas kekeluargaan. Opsi C menjaga demokrasi ekonomi (satu anggota satu suara) sekaligus membuka kemitraan yang sah.",
            recommendedSeconds = 40,
        ),
        CpnsQuestion(
            id = "twk_02",
            subtest = Subtest.TWK,
            topicId = "twk_konsensus",
            topicLabel = "Nasionalisme & Ikatan Dinas 5 Tahun",
            isNew2026Pattern = false,
            prompt = "Semangat pendirian Budi Utomo pada 1908 menggeser perjuangan kedaerahan menjadi gerakan terorganisasi berbasis pendidikan dan kesadaran kolektif. Dalam konteks tugas ASN unit vertikal daerah dengan ikatan kerja 5 tahun (Pasal 55 PermenPANRB 18/2026), relevansi paling tepat adalah...",
            options = listOf(
                "Mengutamakan pembangunan di daerah asal saja agar aspirasi warga lebih cepat terserap",
                "Membangun jejaring kolaborasi lintas budaya di lokasi penempatan guna mempercepat pemerataan layanan publik",
                "Mengajukan mutasi ke kota besar setelah dua tahun agar kompetensi pribadi lebih berkembang",
                "Membatasi inovasi pelayanan pada petunjuk teknis lama agar terhindar dari risiko audit",
                "Menyerahkan seluruh sosialisasi kebijakan pusat kepada tokoh adat tanpa pendampingan hukum",
            ),
            correctIndex = 1,
            explanation = "Nasionalisme modern menuntut pengabdian lintas daerah demi pemerataan layanan publik sesuai komitmen penempatan unit vertikal 5 tahun.",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "twk_03",
            subtest = Subtest.TWK,
            topicId = "twk_bahasa_evaluatif",
            topicLabel = "TWK • Bahasa Indonesia Evaluatif 2026",
            isNew2026Pattern = true,
            prompt = "Bacalah klaim berikut: \"Laporan BKN 2024 mencatat 245.381 pelamar berstatus Tidak Memenuhi Syarat (TMS) dari total 3,9 juta pendaftar. Oleh karena itu, lebih dari separuh pelamar CPNS selalu gagal di tahap administrasi.\" Evaluasi paling akurat terhadap simpulan tersebut adalah...",
            options = listOf(
                "Simpulan valid karena angka 245.381 merupakan jumlah kegagalan yang sangat besar",
                "Simpulan tidak akurat karena 245.381 dari 3,9 juta hanya sekitar 6,3%, bukan lebih dari separuh",
                "Simpulan akurat apabila digabungkan dengan peserta yang tidak hadir pada hari ujian CAT",
                "Simpulan tidak dapat dinilai karena angka pendaftar tidak relevan dengan kelulusan administrasi",
                "Simpulan valid karena standar penilaian administrasi tahun 2026 jauh lebih longgar",
            ),
            correctIndex = 1,
            explanation = "Kisi-kisi TWK Bahasa Indonesia 2026 menuntut evaluasi keakuratan klaim. Proporsi 245.381 / 3.900.000 ≈ 6,3%, sehingga klaim 'lebih dari separuh (>50%)' keliru secara data dan logika.",
            recommendedSeconds = 40,
        ),
        CpnsQuestion(
            id = "twk_04",
            subtest = Subtest.TWK,
            topicId = "twk_bahasa_evaluatif",
            topicLabel = "TWK • Struktur SPOK & EYD Surat Dinas",
            isNew2026Pattern = true,
            prompt = "Manakah kalimat baku yang berpola efektif (memiliki Subjek dan Predikat jelas) untuk pengumuman resmi instansi pusat?",
            options = listOf(
                "Dalam pengumuman resmi BKN menyatakan bahwa jadwal SKD dimulai pada awal Februari 2027.",
                "Bagi seluruh pelamar yang lulus administrasi diwajibkan mencetak kartu peserta ujian.",
                "Panitia seleksi instansi pusat memverifikasi transkrip nilai asli pelamar secara bertahap.",
                "Dikarenakan kepadatan server SSCASN, maka unggah dokumen dilakukan sebelum 14 Desember.",
                "Kepada para peserta seleksi diharapkan hadir sembilan puluh menit sebelum sesi dimulai.",
            ),
            correctIndex = 2,
            explanation = "Kalimat C memiliki Subjek ('Panitia seleksi instansi pusat'), Predikat ('memverifikasi'), Objek ('transkrip nilai asli pelamar'), dan Keterangan. Opsi A, B, E kehilangan subjek akibat preposisi di awal kalimat; D rancu ('dikarenakan... maka').",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "twk_05",
            subtest = Subtest.TWK,
            topicId = "twk_konsensus",
            topicLabel = "Bela Negara & Integritas Anti-Korupsi",
            isNew2026Pattern = false,
            prompt = "Ketika melakukan pengadaan sistem layanan publik digital, seorang rekan menyarankan memilih vendor milik kerabat dengan alasan prosesnya cepat dan nilainya masih di bawah pagu anggaran. Sikap Bela Negara sekaligus Integritas yang tepat adalah...",
            options = listOf(
                "Menyetujui selama harga penawaran berada di bawah pagu agar penyerapan anggaran tinggi",
                "Menolak konflik kepentingan dan mewajibkan seleksi vendor terbuka sesuai prinsip akuntabilitas",
                "Melimpahkan penandatanganan kontrak ke pejabat lain agar tidak ikut menanggung risiko",
                "Menggunakan vendor kerabat untuk proyek percontohan terlebih dahulu tanpa tender",
                "Meminta potongan harga tambahan secara informal agar kas negara lebih hemat",
            ),
            correctIndex = 1,
            explanation = "Integritas dan Bela Negara di era birokrasi modern menuntut pencegahan konflik kepentingan serta kepatuhan pada pengadaan transparan dan akuntabel.",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "twk_06",
            subtest = Subtest.TWK,
            topicId = "twk_konsensus",
            topicLabel = "Empat Konsensus • Kewenangan Konstitusi & BPUPKI",
            isNew2026Pattern = true,
            prompt = "Komite Nasional Indonesia Pusat (KNIP) dibentuk pada awal kemerdekaan untuk membantu tugas Presiden sebelum MPR dan DPR terbentuk. Dalam sistem ketatanegaraan Indonesia pasca-amandemen UUD 1945, fungsi pengawasan dan pembentukan undang-undang terhadap Presiden dijalankan secara seimbang melalui mekanisme checks and balances oleh...",
            options = listOf(
                "Mahkamah Agung melalui pemberian grasi dan rehabilitasi tanpa pertimbangan lembaga lain",
                "Dewan Perwakilan Rakyat melalui fungsi legislasi, anggaran, dan pengawasan",
                "Badan Pemeriksa Keuangan melalui hak interpelasi di sidang paripurna",
                "Majelis Permusyawaratan Rakyat melalui pengangkatan langsung seluruh menteri kabinet",
                "Komisi Yudisial melalui pembatalan peraturan pemerintah pengganti undang-undang",
            ),
            correctIndex = 1,
            explanation = "Alih-alih hafalan tanggal mentah, TWK 2026 menguji pemahaman kewenangan lembaga negara: DPR memegang kekuasaan membentuk UU serta fungsi anggaran dan pengawasan dalam sistem checks and balances.",
            recommendedSeconds = 40,
        ),
        CpnsQuestion(
            id = "twk_07",
            subtest = Subtest.TWK,
            topicId = "twk_bahasa_evaluatif",
            topicLabel = "TWK • Kata Serapan Baku & Penulisan Gelar (EYD)",
            isNew2026Pattern = true,
            prompt = "Manakah penulisan kata serapan dan gelar akademik yang sepenuhnya tepat sesuai kaidah EYD V pada dokumen kepegawaian?",
            options = listOf(
                "Dr. Ratna Wijaya, M.Si melakukan analisa resiko sistem informasi secara efektif.",
                "Dr. Ratna Wijaya, M.Si. melakukan analisis risiko sistem informasi secara efektif.",
                "Dr Ratna Wijaya, MSi. melakukan analisis resiko sistem informasi secara efektip.",
                "Dr. Ratna Wijaya, M.Si melakukan analisis risiko sistim informasi secara efektif.",
                "Dr. Ratna Wijaya, M. Si. melakukan analisa risiko sistem informasi secara efektif.",
            ),
            correctIndex = 1,
            explanation = "Bentuk baku sesuai KBBI & EYD V: gelar di akhir nama diakhiri tanda titik ('M.Si.'), serta kata baku 'analisis', 'risiko', 'sistem', dan 'efektif'.",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "twk_08",
            subtest = Subtest.TWK,
            topicId = "twk_bahasa_evaluatif",
            topicLabel = "TWK • Refleksi Informasi & Gagasan Utama",
            isNew2026Pattern = true,
            prompt = "Cermati paragraf berikut: \"Penyederhanaan dokumen CPNS 2026 membebaskan pelamar dari keharusan mengunggah pasfoto terpisah dan ijazah pada tahap pendaftaran awal. Namun, transkrip nilai tetap wajib memuat nama program studi dan IPK secara terbaca jelas, sementara ijazah asli harus siap ditunjukkan saat pemberkasan akhir.\" Refleksi paling tepat dari paragraf tersebut adalah...",
            options = listOf(
                "Pelamar CPNS 2026 tidak perlu lagi memiliki ijazah asli sampai pensiun",
                "Kemudahan unggah awal mengurangi kendala teknis pendaftaran, tetapi ketelitian verifikasi data transkrip tetap menentukan kelulusan administrasi",
                "Swafoto akun SSCASN sepenuhnya menggantikan verifikasi identitas fisik saat ujian CAT",
                "Semua pelamar yang mengunggah transkrip nilai otomatis dinyatakan Memenuhi Syarat",
                "Meterai tempel tidak lagi diakui sah sejak aturan penyederhanaan dokumen diterbitkan",
            ),
            correctIndex = 1,
            explanation = "Refleksi informasi menuntut penangkapan makna inti sekaligus batas syaratnya: penyederhanaan unggah awal tetap menuntut ketelitian transkrip dan kesiapan ijazah asli saat pemberkasan.",
            recommendedSeconds = 40,
        ),

        // ==================== TIU VERBAL (6 Butir: Penalaran Induktif BARU 2026, Silogisme, Analitis) ====================
        CpnsQuestion(
            id = "tiu_v_01",
            subtest = Subtest.TIU,
            topicId = "tiu_induktif",
            topicLabel = "TIU Verbal • Penalaran Induktif (BARU 2026)",
            isNew2026Pattern = true,
            prompt = "Fakta 1: Pada CPNS 2026, seluruh formasi terbuka di 24 instansi pusat dengan penempatan unit vertikal di berbagai provinsi.\nFakta 2: Pasal 55 PermenPANRB 18/2026 melarang PNS mengajukan pindah alasan pribadi selama minimal 5 tahun.\nFakta 3: Pelamar yang hanya menargetkan bekerja di kota domisili asal sering mengundurkan diri setelah penetapan NIP.\nGeneralisasi induktif paling tepat dari ketiga fakta tersebut adalah...",
            options = listOf(
                "Pelamar CPNS 2026 dilarang memilih formasi di luar provinsi tempat tinggalnya",
                "Kesiapan mobilitas dan tinggal di wilayah penempatan selama 5 tahun menjadi faktor penentu keberlanjutan karier pelamar CPNS 2026",
                "Semua unit vertikal instansi pusat selalu mengalami kekurangan pelamar akibat aturan 5 tahun",
                "Pelamar yang mengundurkan diri setelah NIP otomatis dapat mendaftar kembali di tahun berikutnya",
                "Pemerintah daerah membuka formasi khusus bagi pelamar yang menolak pindah domisili",
            ),
            correctIndex = 1,
            explanation = "Penalaran Induktif (pengganti Analogi Kata di KepmenPANRB 674/2026) menguji perumusan prinsip umum dari fakta terpisah tanpa asumsi luar. Opsi B merangkum keterkaitan ketiga fakta secara akurat.",
            recommendedSeconds = 45,
        ),
        CpnsQuestion(
            id = "tiu_v_02",
            subtest = Subtest.TIU,
            topicId = "tiu_induktif",
            topicLabel = "TIU Verbal • Penalaran Induktif (BARU 2026)",
            isNew2026Pattern = true,
            prompt = "Data uji coba belajar menunjukkan:\n1) Kelompok A belajar 4 jam nonstop pada H-1 sebelum ujian memperoleh retensi 32% setelah 4 minggu.\n2) Kelompok B memecah latihan menjadi sesi 30 menit setiap 3–9 hari dengan kuis aktif memperoleh retensi 64%.\n3) Kelompok C membaca ulang catatan sebanyak 4 kali tanpa kuis memperoleh retensi 38%.\nPrinsip umum yang paling didukung oleh data di atas adalah...",
            options = listOf(
                "Total durasi jam belajar dalam satu duduk merupakan penentu utama daya ingat jangka panjang",
                "Membaca ulang catatan lebih unggul daripada latihan terpisah jika dilakukan empat kali",
                "Kombinasi pengulangan berjeda dan penarikan memori aktif menghasilkan retensi jangka panjang lebih tinggi dibanding belajar maraton atau baca ulang pasif",
                "Ujian tunda 4 minggu hanya cocok untuk materi hitungan dan tidak berlaku pada hafalan",
                "Kelompok A gagal karena kurang membaca ulang catatan setelah sesi 4 jam",
            ),
            correctIndex = 2,
            explanation = "Ketiga observasi membandingkan cramming (A), spacing + retrieval (B), dan re-reading (C). Simpulan induktif paling akurat adalah keunggulan kombinasi pengulangan berjeda dan kuis aktif.",
            recommendedSeconds = 45,
        ),
        CpnsQuestion(
            id = "tiu_v_03",
            subtest = Subtest.TIU,
            topicId = "twk_konsensus",
            topicLabel = "TIU Verbal • Silogisme Modus Tollens",
            isNew2026Pattern = false,
            prompt = "Premis 1: Semua peserta yang berhak mengikuti SKB wajib memenuhi nilai ambang batas seluruh subtes SKD.\nPremis 2: Sebagian peserta dengan total skor SKD di atas 400 gagal memenuhi nilai ambang batas TKP.\nKesimpulan yang paling sah adalah...",
            options = listOf(
                "Semua peserta dengan skor SKD di atas 400 berhak mengikuti SKB",
                "Sebagian peserta dengan total skor SKD di atas 400 tidak berhak mengikuti SKB",
                "Peserta yang gagal TKP dapat digantikan oleh tingginya nilai TIU",
                "Tidak ada peserta berskor di atas 400 yang lolos ke tahap SKB",
                "Semua peserta yang gagal mengikuti SKB memiliki skor di bawah 400",
            ),
            correctIndex = 1,
            explanation = "Dari Premis 1 (SKB -> Lulus semua ambang batas) dan Premis 2 (Sebagian skor >400 tidak lulus TKP), secara modus tollens sebagian peserta berskor >400 tersebut tidak berhak mengikuti SKB.",
            recommendedSeconds = 40,
        ),
        CpnsQuestion(
            id = "tiu_v_04",
            subtest = Subtest.TIU,
            topicId = "tiu_analitis",
            topicLabel = "TIU Verbal • Penalaran Analitis Melingkar",
            isNew2026Pattern = false,
            prompt = "Enam peserta (A, B, C, D, E, F) duduk melingkar menghadap meja rapat. B duduk berhadapan dengan E. C duduk tepat di sebelah kanan B. Jika A duduk di sebelah kiri E, dan D duduk berhadapan dengan C, siapakah yang duduk tepat di sebelah kiri B?",
            options = listOf("A", "C", "D", "F", "E"),
            correctIndex = 3,
            explanation = "Buat sketsa 6 kursi melingkar (Dual Coding): B(1) berhadapan E(4). Kanan B = C(6). Berhadapan C(6) = D(3). Kiri E(4) adalah posisi ke-5 = A. Tersisa kursi ke-2 tepat di sebelah kiri B untuk F.",
            recommendedSeconds = 55,
        ),
        CpnsQuestion(
            id = "tiu_v_05",
            subtest = Subtest.TIU,
            topicId = "tiu_analitis",
            topicLabel = "TIU Verbal • Penalaran Analitis Jadwal",
            isNew2026Pattern = false,
            prompt = "Lima sub-topik (TWK, Induktif, 3-Data, Matriks, TKP) dipelajari Senin–Jumat, satu topik per hari. Matriks harus dipelajari sebelum Induktif, tetapi setelah TWK. TKP tidak dipelajari pada hari pertama atau terakhir. Jika 3-Data dipelajari pada hari Jumat, topik apa yang pasti dipelajari pada hari Senin?",
            options = listOf("TWK", "Matriks", "Induktif", "TKP", "3-Data"),
            correctIndex = 0,
            explanation = "Jumat = 3-Data. Urutan wajib: TWK < Matriks < Induktif (3 slot di Senin–Kamis). TKP tidak boleh Senin atau Jumat. Karena TKP bukan Senin dan TWK mendahului Matriks serta Induktif, maka Senin wajib TWK.",
            recommendedSeconds = 55,
        ),
        CpnsQuestion(
            id = "tiu_v_06",
            subtest = Subtest.TIU,
            topicId = "tiu_induktif",
            topicLabel = "TIU Verbal • Penalaran Induktif Tren Formasi (BARU 2026)",
            isNew2026Pattern = true,
            prompt = "Pengamatan rekaman seleksi:\n• Pada instansi A (kuota kecil), nilai terendah pelamar yang lolos 3x formasi adalah 408.\n• Pada instansi B (kuota sedang), median nilai terendah pelamar lolos 3x formasi adalah 391.\n• Secara umum pada 18 instansi, hanya 8% formasi yang meloloskan peserta dengan skor total di bawah 350 ke tahap SKB.\nSimpulan induktif yang paling tepat adalah...",
            options = listOf(
                "Peserta yang melamar di instansi manapun pasti gugur jika nilainya di bawah 408",
                "Melampaui ambang batas minimal (311) saja umumnya belum cukup menjamin peringkat 3x formasi untuk masuk SKB",
                "Semua peserta dengan skor 391 otomatis menjadi ASN tanpa mengikuti tahap SKB",
                "Instansi berkuota kecil tidak menerapkan nilai ambang batas TKP sebesar 166",
                "Sebanyak 92% peserta yang gagal memenuhi ambang batas tetap masuk ke daftar 3x formasi",
            ),
            correctIndex = 1,
            explanation = "Dari tren ketiga fakta, skor lolos ambang batas minimal (65+80+166 = 311) berada jauh di bawah rentang kompetitif 391–408 sehingga hanya 8% formasi meloloskan di bawah 350.",
            recommendedSeconds = 45,
        ),

        // ==================== TIU NUMERIK (6 Butir: Perbandingan 2–3 Data DIPERLUAS 2026, Deret Ratusan Ribu, Cerita) ====================
        CpnsQuestion(
            id = "tiu_n_01",
            subtest = Subtest.TIU,
            topicId = "tiu_perbandingan_3",
            topicLabel = "TIU Numerik • Perbandingan 3 Data P, Q, R (BARU 2026)",
            isNew2026Pattern = true,
            prompt = "Diketahui bilangan x > 3. Ditetapkan tiga nilai kuantitatif:\nP = (x^2 - 4) / (x - 2)\nQ = x + 2\nR = 2x - 1\nHubungan paling tepat antara P, Q, dan R untuk semua x > 3 adalah...",
            options = listOf(
                "P = Q < R",
                "P > Q > R",
                "P = Q > R",
                "P < Q < R",
                "Hubungan P, Q, dan R tidak dapat ditentukan",
            ),
            correctIndex = 0,
            explanation = "Untuk x > 3, (x - 2) tidak nol sehingga P = (x-2)(x+2)/(x-2) = x + 2 = Q. Selisih R - Q = (2x - 1) - (x + 2) = x - 3 > 0 karena x > 3. Jadi pasti P = Q < R.",
            recommendedSeconds = 45,
        ),
        CpnsQuestion(
            id = "tiu_n_02",
            subtest = Subtest.TIU,
            topicId = "tiu_perbandingan_3",
            topicLabel = "TIU Numerik • Perbandingan 3 Data Persentase (DIPERLUAS 2026)",
            isNew2026Pattern = true,
            prompt = "Tiga peserta mengerjakan tryout:\n• P = Persentase benar TWK Dita jika benar 21 dari 30 soal.\n• Q = Persentase benar TIU Bima jika benar 28 dari 35 soal.\n• R = Persentase skor TKP Sari jika meraih 180 dari skor maksimal 225.\nManakah hubungan yang benar?",
            options = listOf(
                "P < Q = R",
                "P = Q < R",
                "R < P < Q",
                "Q < P < R",
                "P = Q = R",
            ),
            correctIndex = 0,
            explanation = "P = 21/30 = 7/10 = 70%. Q = 28/35 = 4/5 = 80%. R = 180/225 = 4/5 = 80%. Maka P (70%) < Q (80%) = R (80%).",
            recommendedSeconds = 45,
        ),
        CpnsQuestion(
            id = "tiu_n_03",
            subtest = Subtest.TIU,
            topicId = "tiu_perbandingan_3",
            topicLabel = "TIU Numerik • Perbandingan 3 Data Bilangan Negatif",
            isNew2026Pattern = true,
            prompt = "Diketahui a adalah bilangan bulat negatif (-5 <= a <= -2). Nilai:\nP = a^2\nQ = a^3\nR = -2a\nPernyataan hubungan yang paling tepat adalah...",
            options = listOf(
                "Q < P < R",
                "Q < R < P",
                "R < Q < P",
                "P < R < Q",
                "Q paling kecil, sedangkan urutan P dan R bergantung pada nilai a",
            ),
            correctIndex = 4,
            explanation = "Q = a^3 selalu negatif sehingga Q pasti terkecil. Namun jika a = -2 maka P = 4 dan R = 4 (P = R), sedangkan jika a = -3 maka P = 9 > R = 6. Hubungan P dan R bergantung pada nilai a.",
            recommendedSeconds = 50,
        ),
        CpnsQuestion(
            id = "tiu_n_04",
            subtest = Subtest.TIU,
            topicId = "tiu_perbandingan_3",
            topicLabel = "TIU Numerik • Deret Angka (Hingga Ratusan Ribu)",
            isNew2026Pattern = false,
            prompt = "Tentukan angka berikutnya pada deret skala besar: 1.500, 3.000, 2.997, 8.991, 8.987, 35.948, ...",
            options = listOf("35.943", "35.953", "71.896", "143.792", "35.940"),
            correctIndex = 0,
            explanation = "Pola bergantian kali dan kurang bertingkat: x2 (3.000), -3 (2.997), x3 (8.991), -4 (8.987), x4 (35.948), lalu -5 = 35.943.",
            recommendedSeconds = 40,
        ),
        CpnsQuestion(
            id = "tiu_n_05",
            subtest = Subtest.TIU,
            topicId = "tiu_perbandingan_3",
            topicLabel = "TIU Numerik • Perbandingan Berbalik Nilai",
            isNew2026Pattern = false,
            prompt = "Sebuah tim verifikator berkas beranggotakan 12 orang dapat memeriksa 1.200 berkas dalam 15 hari. Jika setelah 5 hari bekerja, 4 orang dipindahkan ke unit lain, berapa total hari yang dibutuhkan untuk menyelesaikan seluruh berkas?",
            options = listOf("15 hari", "18 hari", "20 hari", "22 hari", "25 hari"),
            correctIndex = 2,
            explanation = "Sisa beban setelah 5 hari = 12 orang x (15 - 5) hari = 120 orang-hari. Sisa pekerja = 12 - 4 = 8 orang -> butuh 120 / 8 = 15 hari lagi. Total hari = 5 + 15 = 20 hari.",
            recommendedSeconds = 55,
        ),
        CpnsQuestion(
            id = "tiu_n_06",
            subtest = Subtest.TIU,
            topicId = "tiu_perbandingan_3",
            topicLabel = "TIU Numerik • Perbandingan Senilai & Pecahan",
            isNew2026Pattern = false,
            prompt = "Sebuah kendaraan dinas menempuh jarak 144 km dengan menghabiskan 12 liter BBM. Berapakah jarak yang dapat ditempuh jika tangki hanya terisi 0,75 dari kapasitas 20 liter?",
            options = listOf("160 km", "180 km", "192 km", "210 km", "240 km"),
            correctIndex = 1,
            explanation = "Konsumsi = 144 / 12 = 12 km/liter. BBM tersedia = 0,75 x 20 = 15 liter. Jarak tempuh = 15 x 12 = 180 km.",
            recommendedSeconds = 40,
        ),

        // ==================== TIU FIGURAL (3 Butir: Penalaran Matriks 3x3 BARU 2026) ====================
        CpnsQuestion(
            id = "tiu_f_01",
            subtest = Subtest.TIU,
            topicId = "tiu_matriks",
            topicLabel = "TIU Figural • Penalaran Matriks 3x3 (BARU 2026)",
            isNew2026Pattern = true,
            prompt = "Perhatikan pola perubahan bentuk, isi (kosong/penuh), dan jumlah elemen pada Matriks 3x3 berikut. Gambar manakah yang tepat mengisi kotak tanda tanya (?) di kanan bawah?",
            options = listOf(
                "3 Segitiga Kosong",
                "3 Segitiga Penuh",
                "2 Segitiga Penuh",
                "3 Lingkaran Penuh",
                "1 Persegi Penuh",
            ),
            correctIndex = 1,
            explanation = "Aturan baris & kolom Matriks 3x3: Setiap baris memuat ketiga bentuk (Lingkaran, Persegi, Segitiga) sekali, jumlah elemen bertambah 1 -> 2 -> 3 ke kanan, dan seluruh baris ke-3 berpola penuh (filled). Kotak (?) = 3 Segitiga Penuh.",
            recommendedSeconds = 50,
            figuralMatrix = FiguralMatrixSpec(
                cells = listOf(
                    MatrixCell(MatrixShape.CIRCLE, count = 1, filled = false),
                    MatrixCell(MatrixShape.SQUARE, count = 2, filled = false),
                    MatrixCell(MatrixShape.TRIANGLE, count = 3, filled = false),
                    MatrixCell(MatrixShape.SQUARE, count = 1, filled = false),
                    MatrixCell(MatrixShape.TRIANGLE, count = 2, filled = true),
                    MatrixCell(MatrixShape.CIRCLE, count = 3, filled = false),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = true),
                    MatrixCell(MatrixShape.CIRCLE, count = 2, filled = true),
                    null,
                ),
                optionGrids = listOf(
                    MatrixCell(MatrixShape.TRIANGLE, count = 3, filled = false),
                    MatrixCell(MatrixShape.TRIANGLE, count = 3, filled = true),
                    MatrixCell(MatrixShape.TRIANGLE, count = 2, filled = true),
                    MatrixCell(MatrixShape.CIRCLE, count = 3, filled = true),
                    MatrixCell(MatrixShape.SQUARE, count = 1, filled = true),
                ),
            ),
        ),
        CpnsQuestion(
            id = "tiu_f_02",
            subtest = Subtest.TIU,
            topicId = "tiu_matriks",
            topicLabel = "TIU Figural • Matriks Rotasi 3x3 (BARU 2026)",
            isNew2026Pattern = true,
            prompt = "Amati rotasi segitiga dan perubahan isi pada Matriks 3x3 berikut. Setiap langkah ke kanan memutar bentuk sebesar 90° searah jarum jam dan menukar isi (kosong <-> penuh). Manakah pengisi kotak (?)?",
            options = listOf(
                "Segitiga 180° Penuh",
                "Segitiga 180° Kosong",
                "Segitiga 90° Penuh",
                "Segitiga 270° Kosong",
                "Segitiga 0° Penuh",
            ),
            correctIndex = 0,
            explanation = "Baris 3 dimulai dari Segitiga 0° Penuh -> kanan 1: 90° Kosong -> kanan 2 (?): 180° Penuh (Opsi A).",
            recommendedSeconds = 50,
            figuralMatrix = FiguralMatrixSpec(
                cells = listOf(
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = false, rotationDeg = 0),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = true, rotationDeg = 90),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = false, rotationDeg = 180),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = true, rotationDeg = 90),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = false, rotationDeg = 180),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = true, rotationDeg = 270),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = true, rotationDeg = 0),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = false, rotationDeg = 90),
                    null,
                ),
                optionGrids = listOf(
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = true, rotationDeg = 180),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = false, rotationDeg = 180),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = true, rotationDeg = 90),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = false, rotationDeg = 270),
                    MatrixCell(MatrixShape.TRIANGLE, count = 1, filled = true, rotationDeg = 0),
                ),
            ),
        ),
        CpnsQuestion(
            id = "tiu_f_03",
            subtest = Subtest.TIU,
            topicId = "tiu_matriks",
            topicLabel = "TIU Figural • Matriks Latin Square 3x3 (BARU 2026)",
            isNew2026Pattern = true,
            prompt = "Pada Matriks 3x3 berikut, setiap baris dan kolom memuat tepat satu kali masing-masing bentuk (Bintang, Belah Ketupat, Plus), jumlah simbol naik 1 -> 2 -> 3 dari kiri ke kanan, dan baris ke-3 berpola penuh. Tentukan pengisi kotak (?)!",
            options = listOf(
                "3 Belah Ketupat Penuh",
                "3 Bintang Penuh",
                "2 Belah Ketupat Kosong",
                "3 Plus Penuh",
                "1 Belah Ketupat Penuh",
            ),
            correctIndex = 0,
            explanation = "Kolom ke-3 berisi Plus (Baris 1) dan Bintang (Baris 2), sedangkan Baris ke-3 berisi Plus (Kolom 1) dan Bintang (Kolom 2). Maka agar baris & kolom lengkap (Latin square), kotak (?) wajib Belah Ketupat berjumlah 3 dan terisi Penuh.",
            recommendedSeconds = 50,
            figuralMatrix = FiguralMatrixSpec(
                cells = listOf(
                    MatrixCell(MatrixShape.STAR, count = 1, filled = false),
                    MatrixCell(MatrixShape.DIAMOND, count = 2, filled = false),
                    MatrixCell(MatrixShape.PLUS, count = 3, filled = false),
                    MatrixCell(MatrixShape.DIAMOND, count = 1, filled = true),
                    MatrixCell(MatrixShape.PLUS, count = 2, filled = true),
                    MatrixCell(MatrixShape.STAR, count = 3, filled = false),
                    MatrixCell(MatrixShape.PLUS, count = 1, filled = true),
                    MatrixCell(MatrixShape.STAR, count = 2, filled = true),
                    null,
                ),
                optionGrids = listOf(
                    MatrixCell(MatrixShape.DIAMOND, count = 3, filled = true),
                    MatrixCell(MatrixShape.STAR, count = 3, filled = true),
                    MatrixCell(MatrixShape.DIAMOND, count = 2, filled = false),
                    MatrixCell(MatrixShape.PLUS, count = 3, filled = true),
                    MatrixCell(MatrixShape.DIAMOND, count = 1, filled = true),
                ),
            ),
        ),

        // ==================== TKP (6 Butir: 6 Aspek Resmi termasuk Adaptasi TIK Etis 2026) ====================
        CpnsQuestion(
            id = "tkp_01",
            subtest = Subtest.TKP,
            topicId = "tkp_tik_etis",
            topicLabel = "TKP • Adaptasi TIK Berprinsip Etis (2026)",
            isNew2026Pattern = true,
            prompt = "Instansi Anda meluncurkan aplikasi layanan masyarakat baru berbasis cloud. Anda menemukan celah konfigurasi yang berpotensi membuka data NIK pemohon ke publik, namun atasan meminta sistem tetap dipakai hari ini agar target serapan layanan tercapai. Tindakan Anda...",
            options = listOf(
                "Menonaktifkan akses publik sementara secara sepihak dan menyebarkan temuan ke media sosial agar segera ditindak",
                "Membiarkan sistem berjalan sesuai perintah atasan karena tanggung jawab keamanan berada di tim IT pusat",
                "Segera melaporkan bukti celah ke atasan beserta rekomendasi mitigasi darurat pembatasan akses data sensitif sesuai etika perlindungan data",
                "Menggunakan sistem baru khusus untuk berkas internal saja tanpa memberi tahu atasan",
                "Menyarankan pemohon mengirim data lewat pesan instan pribadi sambil menunggu perbaikan minggu depan",
            ),
            correctIndex = 2,
            tkpWeights = listOf(2, 1, 5, 4, 3),
            explanation = "Aspek Adaptasi TIK 2026 menuntut kepatuhan prinsip etis dan keamanan data. Opsi C (skor 5) menggabungkan ketegasan perlindungan data publik, komunikasi hierarki yang konstruktif, dan mitigasi nyata.",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "tkp_02",
            subtest = Subtest.TKP,
            topicId = "tkp_tik_etis",
            topicLabel = "TKP • Adaptasi TIK & Jejaring Kerja",
            isNew2026Pattern = true,
            prompt = "Rekan senior di unit pelayanan menolak memakai sistem e-arsip terbaru karena merasa nyaman dengan pencatatan manual dan khawatir salah input, sehingga memperlambat antrean warga. Sikap Anda adalah...",
            options = listOf(
                "Mengambil alih seluruh tugas input digitalnya tanpa perlu mengajarinya agar antrean cepat selesai",
                "Melaporkan ketidaksiapan rekan tersebut ke bagian kepegawaian untuk diberi sanksi disiplin",
                "Mengajak rekan senior berlatih bertahap di sela jam lengang dengan panduan ringkas langkah demi langkah agar mandiri",
                "Membiarkannya memakai buku manual sementara Anda fokus pada berkas antrean Anda sendiri",
                "Meminta pimpinan memindahkan rekan tersebut ke unit non-pelayanan",
            ),
            correctIndex = 2,
            tkpWeights = listOf(4, 2, 5, 1, 3),
            explanation = "Skor 5 ada pada Opsi C karena menggabungkan adaptasi teknologi, kolaborasi empatik (Jejaring Kerja), dan kemandirian tim pelayanan publik.",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "tkp_03",
            subtest = Subtest.TKP,
            topicId = "tkp_tik_etis",
            topicLabel = "TKP • Pelayanan Publik & Profesionalisme",
            isNew2026Pattern = false,
            prompt = "Lima menit sebelum jam layanan tutup, seorang warga dari daerah terpencil datang dengan berkas permohonan kurang satu dokumen pendukung yang dapat diunduh lewat portal resmi, namun ia kesulitan memakai ponsel. Sementara itu Anda memiliki janji keluarga. Tindakan Anda...",
            options = listOf(
                "Menolak berkas dengan sopan dan memintanya kembali besok pagi karena jam layanan hampir habis",
                "Menjelaskan syarat yang kurang secara lisan lalu bergegas pulang tepat waktu",
                "Membantu memandu warga tersebut mengunduh dokumen resmi melalui perangkat layanan unit hingga berkasnya tuntas terproses dengan ramah",
                "Menitipkan warga tersebut kepada petugas keamanan agar dibantu setelah Anda pulang",
                "Menerima berkas tidak lengkap tersebut agar warga senang meski berpotensi ditolak sistem",
            ),
            correctIndex = 2,
            tkpWeights = listOf(3, 2, 5, 4, 1),
            explanation = "Opsi C (skor 5) memprioritaskan pelayanan publik dan solusi nyata tanpa melanggar prosedur kelengkapan dokumen.",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "tkp_04",
            subtest = Subtest.TKP,
            topicId = "tkp_tik_etis",
            topicLabel = "TKP • Anti Radikalisme & Sosial Budaya",
            isNew2026Pattern = false,
            prompt = "Dalam grup komunikasi internal kantor, seorang pegawai baru membagikan artikel yang memaksakan tafsir eksklusif dan merendahkan pegawai berlatar budaya lain sebagai syarat kelayakan pemimpin unit. Respons terbaik Anda adalah...",
            options = listOf(
                "Langsung keluar dari grup komunikasi agar tidak terlibat perdebatan",
                "Membalas dengan nada keras dan menuduhnya intoleran di hadapan seluruh anggota grup",
                "Menegur secara bijak berlandaskan nilai Bhinneka Tunggal Ika serta kode etik ASN dan melaporkan ke pembina kepegawaian bila berulang",
                "Mengabaikan pesan tersebut selama tidak mengganggu pekerjaan teknis harian Anda",
                "Mengajak rekan lain membuat grup terpisah tanpa mengikutsertakan pegawai baru tersebut",
            ),
            correctIndex = 2,
            tkpWeights = listOf(2, 3, 5, 1, 4),
            explanation = "Anti Radikalisme ASN menuntut ketegasan terhadap pemaksaan kehendak sekaligus kebijaksanaan menjaga harmoni kerja (skor 5 pada Opsi C).",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "tkp_05",
            subtest = Subtest.TKP,
            topicId = "tkp_tik_etis",
            topicLabel = "TKP • Keamanan Perangkat Digital & Anti Spionase (2026)",
            isNew2026Pattern = true,
            prompt = "Seorang kenalan dari pihak eksternal menawarkan komisi pribadi apabila Anda bersedia membagikan daftar rancangan kebutuhan pengadaan internal unit Anda sebelum diumumkan di portal resmi. Sikap Anda...",
            options = listOf(
                "Memberikan garis besarnya saja tanpa dokumen rincian anggaran agar tetap menjaga hubungan baik",
                "Menolak tegas dengan menjelaskan bahwa dokumen pra-pengumuman bersifat rahasia jabatan dan melaporkan indikasi pelanggaran integritas bila terus didesak",
                "Mengalihkan permintaan tersebut ke pegawai junior agar Anda tidak terlihat menolak langsung",
                "Menerima tawaran selama perusahaan kenalan tersebut berpengalaman dan berkualitas baik",
                "Memblokir nomor kenalan tersebut tanpa memberi penjelasan apa pun",
            ),
            correctIndex = 1,
            tkpWeights = listOf(2, 5, 1, 1, 4),
            explanation = "Penjagaan kerahasiaan data instansi (anti spionase & integritas) menempatkan Opsi B sebagai skor 5 karena tegas menolak, menjaga regulasi keterbukaan informasi, dan menyiapkan pelaporan etis.",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "tkp_06",
            subtest = Subtest.TKP,
            topicId = "tkp_tik_etis",
            topicLabel = "TKP • Profesionalisme & Prioritas Tugas (Tie-Breaker 2026)",
            isNew2026Pattern = false,
            prompt = "Pada akhir pekan, pimpinan mendadak meminta revisi laporan realisasi kinerja unit untuk rapat esok pagi karena ada koreksi angka dari pusat, padahal Anda sudah merencanakan acara keluarga. Tindakan Anda...",
            options = listOf(
                "Menolak mengerjakan karena dilakukan di luar jam kerja resmi hari Senin–Jumat",
                "Menyerahkan seluruh revisi kepada rekan satu tim yang kebetulan tinggal dekat kantor",
                "Menyampaikan secara baik kepada keluarga, menyelesaikan revisi laporan secara cermat tepat waktu, dan memverifikasi ulang akurasi datanya",
                "Mengerjakan seadanya lewat ponsel agar cepat selesai sebelum acara dimulai",
                "Meminta penundaan rapat pimpinan hingga hari Selasa agar tidak mengganggu jadwal pribadi",
            ),
            correctIndex = 2,
            tkpWeights = listOf(2, 3, 5, 4, 1),
            explanation = "Sesuai Pasal 28 ayat (6) PermenPANRB 18/2026, TKP adalah pemecah seri peringkat pertama! Opsi C meraih skor 5 karena menunjukkan akuntabilitas, komunikasi baik, dan kecermatan penuh.",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "tkp_07",
            subtest = Subtest.TKP,
            topicId = "tkp_tik_etis",
            topicLabel = "TKP • Adaptasi TIK & Layanan Tanpa Diskriminasi (2026)",
            isNew2026Pattern = true,
            prompt = "Sistem antrean daring unit layanan Anda mengalami gangguan sementara sehingga puluhan pemohon lanjut usia kebingungan karena tidak terbiasa memindai kode QR cadangan. Langkah paling tepat Anda adalah...",
            options = listOf(
                "Menutup loket hingga sistem antrean daring pulih total agar pencatatan tetap seragam",
                "Meminta para pemohon mencari bantuan anggota keluarga masing-masing di luar gedung",
                "Membuka meja pendampingan cepat dan menyiapkan daftar bantu sementara yang langsung disinkronkan saat sistem pulih",
                "Mendahulukan pemohon muda yang sudah berhasil memindai kode QR terlebih dahulu",
                "Menyerahkan penanganan keluhan kepada petugas keamanan tanpa mencatat antrean",
            ),
            correctIndex = 2,
            tkpWeights = listOf(1, 2, 5, 3, 2),
            explanation = "Opsi C (skor 5) menggabungkan empati pelayanan publik inklusif, solusi mitigasi operasional nyata, dan ketertiban sinkronisasi data digital.",
            recommendedSeconds = 35,
        ),
        CpnsQuestion(
            id = "tkp_08",
            subtest = Subtest.TKP,
            topicId = "tkp_tik_etis",
            topicLabel = "TKP • Jejaring Kerja & Etika AI/Otomasi (2026)",
            isNew2026Pattern = true,
            prompt = "Untuk mempercepat penyusunan draf surat dinas antar-instansi, rekan tim menyarankan mengunggah dokumen nota dinas rahasia ke situs AI publik gratis agar langsung diringkas. Sikap Anda...",
            options = listOf(
                "Setuju mengunggah langsung seluruh dokumen karena situs tersebut cepat dan gratis",
                "Melarang penggunaan teknologi apa pun secara permanen dan tetap mengetik manual semua arsip",
                "Menolak pengunggahan data rahasia ke platform eksternal serta mengusulkan penggunaan perangkat internal terotorisasi dengan anonimisasi data",
                "Menyetujui asal nama pejabat pada surat dihapus secara garis besar saja",
                "Membiarkan rekan melakukannya sendiri agar bukan Anda yang bertanggung jawab",
            ),
            correctIndex = 2,
            tkpWeights = listOf(1, 2, 5, 3, 2),
            explanation = "Adaptasi TIK berprinsip etis (skor 5 pada Opsi C) menuntut keseimbangan inovasi kerja dengan kepatuhan mutlak pada keamanan informasi dan tata kelola data resmi.",
            recommendedSeconds = 35,
        ),

        // ==================== SKB CAT (Bobot 60% - BerAKHLAK, Hitungan Anggaran, KDKMP, Literasi B.Inggris) ====================
        CpnsQuestion(
            id = "skb_01",
            subtest = Subtest.SKB,
            topicId = "skb_berakhlak",
            topicLabel = "SKB CAT • Nilai Dasar ASN BerAKHLAK",
            isNew2026Pattern = true,
            prompt = "Core Values ASN BerAKHLAK memuat tujuh nilai utama. Dalam implementasi transformasi layanan publik 2026, indikator perilaku paling tepat untuk nilai 'Akuntabel' adalah...",
            options = listOf(
                "Menyelesaikan keluhan masyarakat secara cepat meski melewati mekanisme pencatatan resmi",
                "Menggunakan kekayaan dan barang milik negara secara bertanggung jawab, efektif, dan efisien tanpa menyalahgunakan kewenangan jabatan",
                "Membantu rekan kerja hanya apabila atasan langsung memberikan surat tugas tertulis",
                "Menghindari setiap inovasi digital yang berisiko mengubah prosedur kerja lama",
                "Mengutamakan loyalitas pribadi kepada pimpinan di atas ketentuan perundang-undangan",
            ),
            correctIndex = 1,
            explanation = "Panduan perilaku Akuntabel dalam BerAKHLAK meliputi jujur, bertanggung jawab, cermat, disiplin, berintegritas tinggi, menggunakan BMN secara efektif/efisien, dan tidak menyalahgunakan kewenangan.",
            recommendedSeconds = 40,
        ),
        CpnsQuestion(
            id = "skb_02",
            subtest = Subtest.SKB,
            topicId = "skb_berakhlak",
            topicLabel = "SKB CAT (80 Soal Hitungan) • Realisasi Anggaran & Median",
            isNew2026Pattern = false,
            prompt = "Pagu anggaran kegiatan sosialisasi unit sebesar Rp 240.000.000. Hingga triwulan III terserap Rp 168.000.000. Sementara data skor SKD 7 peserta adalah: 382, 410, 391, 365, 404, 395, 388. Berapakah persentase sisa anggaran dan nilai median skor peserta?",
            options = listOf(
                "Sisa 30% dan Median 391",
                "Sisa 70% dan Median 391",
                "Sisa 30% dan Median 395",
                "Sisa 25% dan Median 388",
                "Sisa 30% dan Median 365",
            ),
            correctIndex = 0,
            explanation = "Sisa anggaran = 240 - 168 = 72 juta -> 72/240 = 30%. Urutkan 7 skor: 365, 382, 388, [391], 395, 404, 410 -> median = 391.",
            recommendedSeconds = 55,
        ),
        CpnsQuestion(
            id = "skb_03",
            subtest = Subtest.SKB,
            topicId = "skb_berakhlak",
            topicLabel = "SKB CAT • Integrasi 40/60 & Bonus TPK KDKMP 10%",
            isNew2026Pattern = true,
            prompt = "Sesuai PermenPANRB 18/2026 dan KepmenPANRB 674/2026, seorang peserta seleksi jabatan KDKMP/KNMP memperoleh nilai SKB CAT awal sebesar 390 (dari skala maksimal 500) dan memiliki nilai TPK sebesar 125. Berapakah skor SKB setelah penambahan bonus jalur prioritas dan berapa bobot SKB terhadap nilai integrasi akhir?",
            options = listOf(
                "Skor SKB menjadi 440 dengan bobot akhir SKB 60%",
                "Skor SKB menjadi 429 dengan bobot akhir SKB 40%",
                "Skor SKB menjadi 440 dengan bobot akhir SKB 50%",
                "Skor SKB tetap 390 karena TPK maksimal adalah 120",
                "Skor SKB menjadi 515 (melampaui batas 500) dengan bobot 60%",
            ),
            correctIndex = 0,
            explanation = "Nilai TPK >= 120 memberi tambahan 10% dari nilai maksimal SKB (10% x 500 = +50 poin, sehingga 390 + 50 = 440 tanpa melampaui batas maks), sedangkan integrasi akhir berbobot SKD 40% + SKB 60%.",
            recommendedSeconds = 50,
        ),
        CpnsQuestion(
            id = "skb_04",
            subtest = Subtest.SKB,
            topicId = "skb_berakhlak",
            topicLabel = "SKB Tambahan (100 Soal Non-Hitungan / Literasi B. Inggris 15%)",
            isNew2026Pattern = true,
            prompt = "Read the excerpt from a public service briefing: \"Although digital workflows accelerate permit verification, transparent audit trails and human oversight remain essential to prevent biased automated rejections.\" The main implication of this statement for public educators and civil servants is...",
            options = listOf(
                "Digital systems should completely replace human verification in public service",
                "Speed of automated processing outweighs the need for fairness and documentation",
                "Technology adoption must be paired with accountability logs and human supervision to ensure fair outcomes",
                "Paper-based permits are always more accurate than automated workflows",
                "Audit trails are only required when manual systems fail",
            ),
            correctIndex = 2,
            explanation = "Soal model SKB Literasi Bahasa Inggris (bobot 15% pada jabatan Guru/Pendidik) menguji sintesis makna: adopsi digital harus tetap disertai rekam audit transparan dan pengawasan manusia (Opsi C).",
            recommendedSeconds = 45,
        ),
    )

    // Fase 1 Spec: Paket Diagnostik Kilat Kisi-Kisi 2026 = TEPAT 25 SOAL dalam 22,5 Menit (54 dtk/soal):
    // 5 TWK + 12 TIU + 8 TKP
    fun getDiagnosticSet(): List<CpnsQuestion> = listOf(
        // 5 TWK (Empat Konsensus berbasis kasus & Bahasa Indonesia Evaluatif)
        "twk_01", "twk_02", "twk_03", "twk_04", "twk_06",
        // 12 TIU (Penalaran Induktif, Silogisme, Analitis, Numerik 3-Data, Deret, Matriks 3x3)
        "tiu_v_01", "tiu_v_02", "tiu_v_03", "tiu_v_04", "tiu_v_05", "tiu_v_06",
        "tiu_n_01", "tiu_n_02", "tiu_n_04",
        "tiu_f_01", "tiu_f_02", "tiu_f_03",
        // 8 TKP (Adaptasi TIK Etis, Profesionalisme, Anti Radikalisme)
        "tkp_01", "tkp_02", "tkp_03", "tkp_04", "tkp_05", "tkp_06", "tkp_07", "tkp_08",
    ).mapNotNull { id -> coreQuestions.firstOrNull { it.id == id } }

    fun getInterleavedBlock(
        majorGroup: MajorGroup,
        topicFilter: String? = null,
        deficitSubtest: Subtest? = null,
    ): List<CpnsQuestion> {
        if (topicFilter != null) {
            val matched = coreQuestions.filter { it.topicId == topicFilter }
            if (matched.isNotEmpty()) return matched
        }
        val twk = coreQuestions.filter { it.subtest == Subtest.TWK }
        val tiu = coreQuestions.filter { it.subtest == Subtest.TIU }
        val tkp = coreQuestions.filter { it.subtest == Subtest.TKP }

        // RULE_PG_DEFICIT: Subtest Gatekeeping Lock allocates >= 55% (5 of 9) to the deficit subtest
        if (deficitSubtest != null) {
            return when (deficitSubtest) {
                Subtest.TIU -> listOfNotNull(
                    tiu.getOrNull(0), twk.getOrNull(0), tiu.getOrNull(6), tkp.getOrNull(0),
                    tiu.getOrNull(12), twk.getOrNull(2), tiu.getOrNull(3), tkp.getOrNull(4), tiu.getOrNull(13)
                )
                Subtest.TWK -> listOfNotNull(
                    twk.getOrNull(0), tiu.getOrNull(0), twk.getOrNull(2), tkp.getOrNull(0),
                    twk.getOrNull(3), tiu.getOrNull(6), twk.getOrNull(5), tkp.getOrNull(4), twk.getOrNull(7)
                )
                Subtest.TKP -> listOfNotNull(
                    tkp.getOrNull(0), tiu.getOrNull(0), tkp.getOrNull(4), twk.getOrNull(0),
                    tkp.getOrNull(5), tiu.getOrNull(6), tkp.getOrNull(6), twk.getOrNull(2), tkp.getOrNull(7)
                )
                Subtest.SKB -> coreQuestions.filter { it.subtest == Subtest.SKB } + tkp.take(2) + tiu.take(2)
            }
        }

        // A-B-C Interleaving weighted by academic major group
        return when (majorGroup) {
            MajorGroup.SAINS_TEKNIK ->
                listOfNotNull(twk.getOrNull(0), tkp.getOrNull(0), tiu.getOrNull(0), twk.getOrNull(2), tkp.getOrNull(4), twk.getOrNull(5), tkp.getOrNull(5), tiu.getOrNull(6))
            MajorGroup.SOSIAL_HUKUM ->
                listOfNotNull(tiu.getOrNull(6), tiu.getOrNull(12), twk.getOrNull(0), tiu.getOrNull(7), tkp.getOrNull(0), tiu.getOrNull(13), tiu.getOrNull(9), tkp.getOrNull(1))
            else ->
                listOfNotNull(twk.getOrNull(2), tiu.getOrNull(0), tkp.getOrNull(0), tiu.getOrNull(6), tiu.getOrNull(12), tkp.getOrNull(2), twk.getOrNull(6), tiu.getOrNull(14))
        }
    }

    // Mode Speed-Drill 45 detik per soal untuk mengatasi Time Sink (>65 detik/soal)
    fun getSpeedDrillSet(): List<CpnsQuestion> = listOf(
        "tiu_v_04", "tiu_v_05", "tiu_n_01", "tiu_n_02", "tiu_n_04", "tiu_f_01", "tiu_f_02", "twk_03"
    ).mapNotNull { id -> coreQuestions.firstOrNull { it.id == id }?.copy(recommendedSeconds = 45) }

    fun getMicroRetrievalQuestion(): CpnsQuestion {
        val prioritized2026 = coreQuestions.filter { it.isNew2026Pattern && it.subtest != Subtest.SKB }
        return prioritized2026.random()
    }

    fun getMiniCatTryout(): List<CpnsQuestion> {
        val twk = coreQuestions.filter { it.subtest == Subtest.TWK }.take(6)
        val tiu = coreQuestions.filter { it.subtest == Subtest.TIU }.take(8)
        val tkp = coreQuestions.filter { it.subtest == Subtest.TKP }.take(6)
        return twk + tiu + tkp // 20 distinct CAT items
    }

    fun getFull110CatTryout(): List<CpnsQuestion> {
        val twkPool = coreQuestions.filter { it.subtest == Subtest.TWK }
        val tiuPool = coreQuestions.filter { it.subtest == Subtest.TIU }
        val tkpPool = coreQuestions.filter { it.subtest == Subtest.TKP }
        val list = mutableListOf<CpnsQuestion>()
        repeat(30) { idx ->
            val src = twkPool[idx % twkPool.size]
            list += src.copy(id = "${src.id}_cat_$idx")
        }
        repeat(35) { idx ->
            val src = tiuPool[idx % tiuPool.size]
            list += src.copy(id = "${src.id}_cat_$idx")
        }
        repeat(45) { idx ->
            val src = tkpPool[idx % tkpPool.size]
            list += src.copy(id = "${src.id}_cat_$idx")
        }
        return list
    }

    fun getSkbCatSet(): List<CpnsQuestion> =
        coreQuestions.filter { it.subtest == Subtest.SKB } +
            coreQuestions.filter { it.subtest == Subtest.TKP }.take(2)

    fun scoreSkdSession(
        questions: List<CpnsQuestion>,
        selectedAnswers: Map<Int, Int>,
        pathway: SelectionPathway,
    ): Triple<Triple<Int, Int, Int>, Int, Boolean> {
        var twkRaw = 0
        var twkCount = 0
        var tiuRaw = 0
        var tiuCount = 0
        var tkpRaw = 0
        var tkpCount = 0

        questions.forEachIndexed { idx, q ->
            val chosen = selectedAnswers[idx]
            when (q.subtest) {
                Subtest.TWK -> {
                    twkCount++
                    if (chosen != null && chosen == q.correctIndex) twkRaw += 5
                }
                Subtest.TIU -> {
                    tiuCount++
                    if (chosen != null && chosen == q.correctIndex) tiuRaw += 5
                }
                Subtest.TKP -> {
                    tkpCount++
                    if (chosen != null && chosen in q.tkpWeights.indices) {
                        tkpRaw += q.tkpWeights[chosen]
                    }
                }
                Subtest.SKB -> {
                    tiuCount++
                    if (chosen != null && chosen == q.correctIndex) tiuRaw += 5
                }
            }
        }

        // Scale proportionally to official 30 / 35 / 45 SKD scale when running diagnostic or mini sets
        val twkScaled = if (twkCount > 0 && twkCount != 30) {
            ((twkRaw.toDouble() / (twkCount * 5)) * 150.0).roundToInt()
        } else twkRaw
        val tiuScaled = if (tiuCount > 0 && tiuCount != 35) {
            ((tiuRaw.toDouble() / (tiuCount * 5)) * 175.0).roundToInt()
        } else tiuRaw
        val tkpScaled = if (tkpCount > 0 && tkpCount != 45) {
            ((tkpRaw.toDouble() / (tkpCount * 5)) * 225.0).roundToInt()
        } else tkpRaw

        val total = twkScaled + tiuScaled + tkpScaled
        val passed = if (pathway.minTotalGate != null) {
            total >= pathway.minTotalGate && tiuScaled >= pathway.tiuGate
        } else {
            twkScaled >= pathway.twkGate && tiuScaled >= pathway.tiuGate && tkpScaled >= pathway.tkpGate
        }
        return Triple(Triple(twkScaled, tiuScaled, tkpScaled), total, passed)
    }
}
