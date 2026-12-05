package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.engine.CheckSeverity
import com.example.engine.CompetitionLevel
import com.example.engine.Cpns2026Catalog
import com.example.engine.EligibilityAndDecisionEngine
import com.example.engine.FormationMappingEngine
import com.example.model.AccreditationLevel
import com.example.model.EducationLevel
import com.example.model.EmploymentStatus
import com.example.model.MajorGroup
import com.example.model.ScheduleMode
import com.example.model.SelectionPathway
import com.example.model.UserStudyProfile
import com.example.ui.components.EditorialCard
import com.example.ui.components.StatusBadgePill

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun OnboardingWizardScreen(
    initialProfile: UserStudyProfile,
    onSaveAndProceedToDiagnostic: (UserStudyProfile) -> Unit,
    onSaveAndGoToDashboard: (UserStudyProfile) -> Unit,
    onCancelIfReopened: (() -> Unit)? = null,
) {
    var step by remember { mutableIntStateOf(0) }

    var experienceChoice by remember { mutableIntStateOf(if (initialProfile.skd2024Eligible) 2 else 0) }
    var hasSkd2024 by remember { mutableStateOf(initialProfile.skd2024Eligible) }
    var twk2024Text by remember { mutableStateOf(if (initialProfile.skd2024Score > 0) "95" else "") }
    var tiu2024Text by remember { mutableStateOf(if (initialProfile.skd2024Score > 0) "120" else "") }
    var tkp2024Text by remember {
        mutableStateOf(
            if (initialProfile.skd2024Score > 215) (initialProfile.skd2024Score - 215).toString() else ""
        )
    }

    var displayName by remember { mutableStateOf(initialProfile.displayName) }
    var education by remember { mutableStateOf(initialProfile.educationLevelEnum()) }
    var majorGroup by remember { mutableStateOf(initialProfile.majorGroupEnum()) }
    var studyProgram by remember { mutableStateOf(initialProfile.studyProgram) }
    var gpaText by remember { mutableStateOf(initialProfile.gpa.toString()) }
    var gradYearText by remember { mutableStateOf(initialProfile.graduationYear.toString()) }
    var accreditation by remember { mutableStateOf(initialProfile.accreditationEnum()) }
    var birthYearText by remember { mutableStateOf(initialProfile.birthYear.toString()) }
    var heightText by remember { mutableStateOf(initialProfile.heightCm.toString()) }
    var toeflText by remember { mutableStateOf(initialProfile.toeflScore.toString()) }
    var toeflType by remember { mutableStateOf("ITP / Resmi") }
    var empStatus by remember { mutableStateOf(initialProfile.employmentStatusEnum()) }

    var instSearchQuery by remember { mutableStateOf("") }
    var showAllInstitutions by remember { mutableStateOf(false) }
    var targetInstId by remember { mutableStateOf(initialProfile.targetInstitutionId) }
    var pathway by remember { mutableStateOf(initialProfile.pathwayEnum()) }
    var domicileCity by remember { mutableStateOf(initialProfile.domicileCity) }
    var readyFor5YearBond by remember { mutableStateOf(initialProfile.readyFor5YearBond) }

    var isIntensiveBudget by remember { mutableStateOf(initialProfile.dailyStudyCapMinutes >= 120L) }
    var scheduleMode by remember { mutableStateOf(initialProfile.scheduleModeEnum()) }
    var reminderHour by remember { mutableIntStateOf(initialProfile.reminderHour.toInt().coerceIn(5, 22)) }
    var microPerDay by remember { mutableIntStateOf(initialProfile.microRetrievalPerDay.toInt().coerceIn(1, 3)) }

    BackHandler(enabled = step > 0 || onCancelIfReopened != null) {
        if (step > 0) step-- else onCancelIfReopened?.invoke()
    }

    fun buildDraftProfile(markDone: Boolean): UserStudyProfile {
        val computed2024 = if (hasSkd2024) {
            val sum = (twk2024Text.toLongOrNull() ?: 0L) +
                (tiu2024Text.toLongOrNull() ?: 0L) +
                (tkp2024Text.toLongOrNull() ?: 0L)
            if (sum > 0L) sum.coerceIn(0L, 550L) else initialProfile.skd2024Score
        } else {
            0L
        }
        return initialProfile.copy(
            displayName = displayName.ifBlank { "Peserta CPNS 2026" },
            educationLevel = education.name,
            majorGroup = majorGroup.name,
            studyProgram = studyProgram,
            gpa = (gpaText.toDoubleOrNull() ?: 3.2).coerceIn(0.0, 4.0),
            graduationYear = (gradYearText.toLongOrNull() ?: 2024L).coerceIn(1990L, 2030L),
            accreditationAtGrad = accreditation.name,
            birthYear = (birthYearText.toLongOrNull() ?: 2000L).coerceIn(1980L, 2012L),
            employmentStatus = empStatus.name,
            targetInstitutionId = targetInstId,
            pathway = pathway.name,
            toeflScore = (toeflText.toLongOrNull() ?: 0L).coerceIn(0L, 677L),
            heightCm = (heightText.toLongOrNull() ?: 165L).coerceIn(0L, 230L),
            skd2024Eligible = hasSkd2024,
            skd2024Score = computed2024,
            readyFor5YearBond = readyFor5YearBond,
            domicileCity = domicileCity.ifBlank { "Jakarta" },
            scheduleMode = scheduleMode.name,
            dailyStudyCapMinutes = if (isIntensiveBudget) 150L else 90L,
            reminderHour = reminderHour.toLong(),
            microRetrievalPerDay = microPerDay.toLong(),
            onboardingDone = markDone,
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    title = {
                        Column {
                            Text(
                                text = if (step < 4) "Pengaturan Profil (${step + 1}/4)" else "Hasil Audit Syarat 2026",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                            Text(
                                text = when (step) {
                                    0 -> "Langkah 1: Pengalaman dan Riwayat Skor"
                                    1 -> "Langkah 2: Kualifikasi Akademik dan Status ASN"
                                    2 -> "Langkah 3: Target Formasi dan Domisili"
                                    3 -> "Langkah 4: Anggaran Waktu dan Jam Notifikasi"
                                    else -> "Langkah 5: Kelayakan PermenPANRB 18/2026"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    },
                    navigationIcon = {
                        if (step > 0 || onCancelIfReopened != null) {
                            IconButton(onClick = {
                                if (step > 0) step-- else onCancelIfReopened?.invoke()
                            }) {
                                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                            }
                        }
                    },
                    actions = {
                        if (step < 4) {
                            TextButton(
                                onClick = { onSaveAndGoToDashboard(buildDraftProfile(markDone = true)) },
                            ) {
                                Text("Lewati")
                            }
                        }
                    },
                )
                HorizontalDivider(thickness = 1.dp, color = MaterialTheme.colorScheme.outline)
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 680.dp)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                LinearProgressIndicator(
                    progress = { ((step + 1).coerceAtMost(5) / 5f) },
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp)),
                )

                when (step) {
                    0 -> {
                        Text(
                            text = "Bagaimana pengalaman seleksi CPNS Anda sebelumnya?",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        OutlinedTextField(
                            value = displayName,
                            onValueChange = { displayName = it },
                            label = { Text("Nama Panggilan / Peserta") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        val expOptions = listOf(
                            0 to ("Belum pernah ikut CPNS" to "Mulai terarah dari pemetaan kisi-kisi terbaru 2026."),
                            1 to ("Pernah ikut belajar tapi belum lolos" to "Fokus menyaring soal usang dan memperbaiki ambang subtes."),
                            2 to ("Pernah lolos PG dan kejar peringkat atas" to "Stabilkan skor 400+ dan cicil SKB berbobot 60%."),
                        )
                        expOptions.forEach { (idx, pair) ->
                            val selected = experienceChoice == idx
                            Surface(
                                onClick = { experienceChoice = idx },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                color = if (selected) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
                                } else {
                                    MaterialTheme.colorScheme.surface
                                },
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(pair.first, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(pair.second, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }

                        EditorialCard(contentPadding = 16.dp) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Punya Sertifikat SKD 2024?", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Untuk menghitung keputusan pakai skor 2024 atau tes ulang 2026.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                Switch(checked = hasSkd2024, onCheckedChange = { hasSkd2024 = it })
                            }
                            if (hasSkd2024) {
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = twk2024Text,
                                        onValueChange = { twk2024Text = it },
                                        label = { Text("TWK") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedTextField(
                                        value = tiu2024Text,
                                        onValueChange = { tiu2024Text = it },
                                        label = { Text("TIU") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                    OutlinedTextField(
                                        value = tkp2024Text,
                                        onValueChange = { tkp2024Text = it },
                                        label = { Text("TKP") },
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.weight(1f),
                                    )
                                }
                                val total2024 = (twk2024Text.toIntOrNull() ?: 0) +
                                    (tiu2024Text.toIntOrNull() ?: 0) +
                                    (tkp2024Text.toIntOrNull() ?: 0)
                                Text(
                                    text = "Total Skor SKD 2024: $total2024 / 550",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }

                    1 -> {
                        Text(
                            text = "Kualifikasi Akademik dan Status ASN",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        EditorialCard(contentPadding = 16.dp) {
                            Text(
                                text = "Data akademik",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text("Jenjang Pendidikan:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                EducationLevel.entries.forEach { lvl ->
                                    FilterChip(
                                        selected = education == lvl,
                                        onClick = { education = lvl },
                                        label = { Text(lvl.name.replace("_", "-")) },
                                    )
                                }
                            }
                            Text("Rumpun Jurusan:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                MajorGroup.entries.forEach { grp ->
                                    FilterChip(
                                        selected = majorGroup == grp,
                                        onClick = { majorGroup = grp },
                                        label = { Text(grp.label.substringBefore(",")) },
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = studyProgram,
                                onValueChange = { studyProgram = it },
                                label = { Text("Program Studi Persis di Transkrip") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            OutlinedTextField(
                                value = gpaText,
                                onValueChange = { gpaText = it },
                                label = { Text("IPK") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = gradYearText,
                                    onValueChange = { gradYearText = it },
                                    label = { Text("Tahun Lulus") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = birthYearText,
                                    onValueChange = { birthYearText = it },
                                    label = { Text("Tahun Lahir") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }

                        EditorialCard(contentPadding = 16.dp) {
                            Text(
                                text = "Akreditasi dan skor pendukung",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                            )
                            Text("Akreditasi Prodi Saat Tanggal Lulus:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                AccreditationLevel.entries.forEach { acc ->
                                    FilterChip(
                                        selected = accreditation == acc,
                                        onClick = { accreditation = acc },
                                        label = { Text(acc.label) },
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = toeflText,
                                    onValueChange = { toeflText = it },
                                    label = { Text("TOEFL (0=Belum)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                                OutlinedTextField(
                                    value = heightText,
                                    onValueChange = { heightText = it },
                                    label = { Text("Tinggi (cm)") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf("ITP / Resmi", "TOEFL Prediction", "IELTS").forEach { kind ->
                                    FilterChip(
                                        selected = toeflType == kind,
                                        onClick = { toeflType = kind },
                                        label = { Text(kind) },
                                    )
                                }
                            }
                            Text("Status Kepegawaian Saat Ini:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                EmploymentStatus.entries.forEach { es ->
                                    FilterChip(
                                        selected = empStatus == es,
                                        onClick = { empStatus = es },
                                        label = { Text(es.label.substringBefore(" (")) },
                                    )
                                }
                            }
                        }
                    }

                    2 -> {
                        val draft = buildDraftProfile(markDone = false)
                        val mappedTop = FormationMappingEngine.topLowestRatioEligible(draft, limit = 3)
                        val filteredInstitutions = Cpns2026Catalog.institutions.filter { inst ->
                            val levelMatches = education in inst.supportedLevels
                            val queryMatches = instSearchQuery.isBlank() ||
                                inst.name.contains(instSearchQuery, ignoreCase = true) ||
                                inst.sector.contains(instSearchQuery, ignoreCase = true)
                            levelMatches && queryMatches
                        }

                        Text(
                            text = "Target Formasi dan Domisili",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Text(
                                    text = "Rasio Pelamar Historis Terendah untuk ${education.label}:",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                mappedTop.forEach { rec ->
                                    val ratio = FormationMappingEngine.formatRatio(rec.avgHistoricalRatio)
                                    Text(
                                        text = "${rec.position.positionTitle.substringBefore(" (")} (${rec.institution.name.substringBefore(" (")}), rasio $ratio, peluang ${rec.passingChancePct}%",
                                        style = MaterialTheme.typography.bodySmall,
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = instSearchQuery,
                            onValueChange = { instSearchQuery = it },
                            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                            label = { Text("Cari instansi atau bidang (terfilter jenjang ${education.name.replace("_", "-")})") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        val visibleInstitutions = if (instSearchQuery.isBlank() && !showAllInstitutions) {
                            filteredInstitutions.take(6)
                        } else {
                            filteredInstitutions
                        }
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            visibleInstitutions.forEach { inst ->
                                FilterChip(
                                    selected = targetInstId == inst.id,
                                    onClick = { targetInstId = inst.id },
                                    label = { Text("${inst.name.substringBefore(" (")} (${inst.quota2026})") },
                                )
                            }
                        }
                        if (instSearchQuery.isBlank() && filteredInstitutions.size > 6) {
                            TextButton(onClick = { showAllInstitutions = !showAllInstitutions }) {
                                Text(
                                    text = if (showAllInstitutions) {
                                        "Ringkas daftar instansi"
                                    } else {
                                        "Tampilkan semua instansi (${filteredInstitutions.size})"
                                    },
                                    maxLines = 1,
                                )
                            }
                        }

                        Text("Jalur Pendaftaran:", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            SelectionPathway.entries.forEach { pw ->
                                FilterChip(
                                    selected = pathway == pw,
                                    onClick = { pathway = pw },
                                    label = { Text(pw.label) },
                                )
                            }
                        }

                        OutlinedTextField(
                            value = domicileCity,
                            onValueChange = { domicileCity = it },
                            label = { Text("Kota Domisili (Pemetaan 143 Titik CAT BKN/Mandiri)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Checkbox(
                                    checked = readyFor5YearBond,
                                    onCheckedChange = { readyFor5YearBond = it },
                                )
                                Text(
                                    text = "Saya bersedia tidak pindah instansi/unit kerja minimal 5 tahun sesuai Pasal 55 PermenPANRB 18/2026.",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }

                    3 -> {
                        Text(
                            text = "Anggaran Waktu Harian dan Pengingat Belajar",
                            style = MaterialTheme.typography.headlineSmall,
                        )
                        listOf(
                            false to ("Jalur Reguler (60–90 menit/hari)" to "Cocok untuk pekerja atau kuliah: satu blok silang dan ulangan berjeda tanpa kelelahan kognitif."),
                            true to ("Jalur Intensif (120–180 menit/hari)" to "Sprint penuh 2–3 blok terpisah jeda wajib minimal 2 jam per sesi."),
                        ).forEach { (intensive, pair) ->
                            val selected = isIntensiveBudget == intensive
                            Surface(
                                onClick = { isIntensiveBudget = intensive },
                                shape = RoundedCornerShape(16.dp),
                                border = BorderStroke(
                                    if (selected) 2.dp else 1.dp,
                                    if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                                ),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f) else MaterialTheme.colorScheme.surface,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp),
                                    ) {
                                        Text(pair.first, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(pair.second, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (selected) {
                                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                        }

                        EditorialCard(contentPadding = 16.dp) {
                            Text("Jadwal Pengulangan Berjeda", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                ScheduleMode.entries.forEach { sm ->
                                    FilterChip(
                                        selected = scheduleMode == sm,
                                        onClick = { scheduleMode = sm },
                                        label = { Text(sm.label) },
                                    )
                                }
                            }

                            Text("Pilih Jam Utama Belajar:", style = MaterialTheme.typography.labelLarge)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(5 to "05.30 Subuh", 12 to "12.30 Siang", 19 to "19.30 Malam", 21 to "21.00 Malam").forEach { (h, label) ->
                                    FilterChip(
                                        selected = reminderHour == h,
                                        onClick = { reminderHour = h },
                                        label = { Text(label) },
                                    )
                                }
                            }

                            Text("Notifikasi Micro-Retrieval Acak (1–3x/hari):", style = MaterialTheme.typography.labelLarge)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 2, 3).forEach { f ->
                                    FilterChip(
                                        selected = microPerDay == f,
                                        onClick = { microPerDay = f },
                                        label = { Text("$f x/hari") },
                                    )
                                }
                            }
                        }
                    }

                    else -> {
                        val draft = buildDraftProfile(markDone = true)
                        val report = EligibilityAndDecisionEngine.evaluate(draft)

                        EditorialCard(
                            containerColor = MaterialTheme.colorScheme.surface,
                            borderColor = if (report.overallEligible) {
                                MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)
                            } else {
                                MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                            },
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                    Icon(
                                        imageVector = Icons.Filled.VerifiedUser,
                                        contentDescription = null,
                                        tint = if (report.overallEligible) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = report.institution.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                    )
                                }
                                StatusBadgePill(
                                    text = if (report.overallEligible) "LAYAK" else "PERINGATAN",
                                    containerColor = if (report.overallEligible) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                                    contentColor = if (report.overallEligible) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }

                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.CalendarMonth,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "Batas Aman Unggah Berkas: 14 Des 2026 (H-7 Penutupan SSCASN)",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    )
                                }
                            }

                            report.findings.forEach { finding ->
                                val icon = when (finding.severity) {
                                    CheckSeverity.PASS -> Icons.Filled.CheckCircle
                                    CheckSeverity.WARNING -> Icons.Filled.Warning
                                    CheckSeverity.BLOCKER -> Icons.Filled.Error
                                }
                                val tint = when (finding.severity) {
                                    CheckSeverity.PASS -> MaterialTheme.colorScheme.tertiary
                                    CheckSeverity.WARNING -> MaterialTheme.colorScheme.secondary
                                    CheckSeverity.BLOCKER -> MaterialTheme.colorScheme.error
                                }
                                Row(verticalAlignment = Alignment.Top) {
                                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(finding.title, style = MaterialTheme.typography.titleSmall)
                                        Text(finding.detail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        EditorialCard(contentPadding = 16.dp) {
                            Text(
                                text = "Kalkulator Keputusan SKD 2024 vs 2026",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = report.skd2024Decision.recommendationTitle,
                                style = MaterialTheme.typography.labelLarge,
                            )
                            Text(
                                text = report.skd2024Decision.recommendationBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        val topRec = report.recommendations.firstOrNull { it.competitionLevel == CompetitionLevel.MINIM_PESAING }
                        if (topRec != null) {
                            EditorialCard(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                borderColor = MaterialTheme.colorScheme.outline,
                                contentPadding = 14.dp,
                            ) {
                                Text(
                                    text = "Alternatif Minim Pesaing Terbaik: ${topRec.institution.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = "${topRec.suggestedRoleHint}. ${topRec.lowCompetitionReasons.firstOrNull().orEmpty()}",
                                    style = MaterialTheme.typography.bodySmall,
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                if (step < 4) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        if (step > 0) {
                            OutlinedButton(
                                onClick = { step-- },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp),
                            ) {
                                Text("Sebelumnya")
                            }
                        }
                        Button(
                            onClick = { step++ },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("wizard_next_button"),
                        ) {
                            Text(if (step == 3) "Lihat Hasil Audit" else "Lanjutkan", maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                } else {
                    Button(
                        onClick = { onSaveAndProceedToDiagnostic(buildDraftProfile(markDone = true)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("wizard_to_diagnostic_button"),
                    ) {
                        Text("Lanjut ke Diagnostik 25 Soal", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    OutlinedButton(
                        onClick = { onSaveAndGoToDashboard(buildDraftProfile(markDone = true)) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                    ) {
                        Text("Simpan dan Masuk")
                    }
                }
            }
        }
    }
}
