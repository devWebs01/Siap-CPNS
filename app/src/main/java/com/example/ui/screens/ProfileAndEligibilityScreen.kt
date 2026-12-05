package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import com.example.ui.components.AiResponseBox
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import com.example.auth.signOutUser
import com.example.engine.CheckSeverity
import com.example.engine.Cpns2026Catalog
import com.example.engine.FormationMappingEngine
import com.example.engine.MappedPositionRecommendation
import com.example.model.AccreditationLevel
import com.example.model.EducationLevel
import com.example.model.EmploymentStatus
import com.example.model.FormationPositionSpec
import com.example.model.MajorGroup
import com.example.model.RatioCompetitionTier
import com.example.model.ScheduleMode
import com.example.model.SelectionPathway
import com.example.model.UserStudyProfile
import com.example.notifications.StudyReminderScheduler
import com.example.ui.AiStreamState
import com.example.ui.DashboardDerivedState
import com.example.ui.components.AccordionHeader
import com.example.ui.components.EditorialCard
import com.example.ui.components.IconBadgeSquare
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.CpnsTextStyles

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileAndEligibilityScreen(
    state: DashboardDerivedState,
    selectedPositionId: String?,
    formationAdviceAiState: AiStreamState,
    onRequestFormationAdvice: (String) -> Unit,
    onRequestPositionRatioComparison: (List<MappedPositionRecommendation>) -> Unit,
    onSelectTargetPosition: (FormationPositionSpec) -> Unit,
    onOpenFormationMapper: () -> Unit,
    onOpenWizard: () -> Unit,
    onSaveProfile: (UserStudyProfile) -> Unit,
    onSignedOut: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val p = state.profile
    var displayName by remember(p) { mutableStateOf(p.displayName) }
    var education by remember(p) { mutableStateOf(p.educationLevelEnum()) }
    var majorGroup by remember(p) { mutableStateOf(p.majorGroupEnum()) }
    var studyProgram by remember(p) { mutableStateOf(p.studyProgram) }
    var gpaText by remember(p) { mutableStateOf(p.gpa.toString()) }
    var gradYearText by remember(p) { mutableStateOf(p.graduationYear.toString()) }
    var accreditation by remember(p) { mutableStateOf(p.accreditationEnum()) }
    var birthYearText by remember(p) { mutableStateOf(p.birthYear.toString()) }
    var empStatus by remember(p) { mutableStateOf(p.employmentStatusEnum()) }
    var targetInstId by remember(p) { mutableStateOf(p.targetInstitutionId) }
    var pathway by remember(p) { mutableStateOf(p.pathwayEnum()) }
    var toeflText by remember(p) { mutableStateOf(p.toeflScore.toString()) }
    var heightText by remember(p) { mutableStateOf(p.heightCm.toString()) }
    var skd2024Eligible by remember(p) { mutableStateOf(p.skd2024Eligible) }
    var skd2024ScoreText by remember(p) { mutableStateOf(p.skd2024Score.toString()) }
    var readyFor5YearBond by remember(p) { mutableStateOf(p.readyFor5YearBond) }
    var domicileCity by remember(p) { mutableStateOf(p.domicileCity) }
    var scheduleMode by remember(p) { mutableStateOf(p.scheduleModeEnum()) }
    var dailyCapText by remember(p) { mutableStateOf(p.dailyStudyCapMinutes.toString()) }
    var reminderHourText by remember(p) { mutableStateOf(p.reminderHour.toString()) }
    var microPerDay by remember(p) { mutableStateOf(p.microRetrievalPerDay.toInt()) }
    var notifFeedback by remember { mutableStateOf<String?>(null) }
    var customApiKeyInput by remember(p) { mutableStateOf(p.customGeminiApiKey) }
    var aiTokenMode by remember(p) { mutableStateOf(if (p.aiTokenProviderMode.isBlank()) "AUTO" else p.aiTokenProviderMode) }
    var showApiKey by remember { mutableStateOf(false) }
    var academicExpanded by remember { mutableStateOf(true) }
    var targetExpanded by remember { mutableStateOf(false) }
    var scheduleExpanded by remember { mutableStateOf(false) }
    var showAllInstitutions by remember { mutableStateOf(false) }
    var aiTokenExpanded by remember { mutableStateOf(false) }
    var timelineExpanded by remember { mutableStateOf(false) }
    var evidenceExpanded by remember { mutableStateOf(false) }
    val isGoogleUser = remember {
        Firebase.auth.currentUser?.providerData?.any { it.providerId == "google.com" } == true
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            val hour = reminderHourText.toIntOrNull()?.coerceIn(0, 23) ?: 19
            if (granted) {
                StudyReminderScheduler.scheduleReminders(context, hour, p.reminderMinute.toInt(), microPerDay)
                notifFeedback = "Pengingat terjadwal pukul $hour:${p.reminderMinute.toString().padStart(2, '0')}. $microPerDay soal acak per hari diaktifkan."
            } else {
                notifFeedback = "Izin notifikasi ditolak; latihan tetap dapat diakses manual lewat Dasbor."
            }
        }
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 720.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // 1. Live Eligibility Report Summary
            item {
                val report = state.eligibility
                EditorialCard(
                    borderColor = if (report.overallEligible) {
                        MaterialTheme.colorScheme.tertiary.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.error.copy(alpha = 0.45f)
                    },
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            IconBadgeSquare(
                                icon = Icons.Filled.VerifiedUser,
                                tint = if (report.overallEligible) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                                containerColor = if (report.overallEligible) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = report.institution.name,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadgePill(
                            text = if (report.overallEligible) "LAYAK" else "KENDALA",
                            containerColor = if (report.overallEligible) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.errorContainer,
                            contentColor = if (report.overallEligible) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onErrorContainer,
                        )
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

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "Kalkulator Skor SKD 2024 vs Tes 2026: ${report.skd2024Decision.recommendationTitle}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = report.skd2024Decision.recommendationBody,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onOpenWizard,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("reopen_wizard_button"),
                    ) {
                        Text("Buka Wizard Pengaturan Profil 4 Langkah")
                    }
                }
            }

            // 1B. Pemetaan Formasi & Rasio Pelamar Historis (2021-2024 vs Kuota 2026)
            item {
                val topMapped = state.topLowRatioPositions.take(3)
                EditorialCard {
                    Text(
                        text = "Pemetaan Formasi dan Rasio Pelamar",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Peringkat posisi dengan rasio pelamar historis BKN/SSCASN (2021–2024) paling longgar sesuai kualifikasi Anda, dipadukan kuota 2026.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    if (topMapped.isNotEmpty()) {
                        topMapped.forEach { rec ->
                            val isSelectedTarget = selectedPositionId == rec.position.id ||
                                (selectedPositionId == null && targetInstId == rec.institution.id)
                            val badgeBg = when (rec.competitionTier) {
                                RatioCompetitionTier.SANGAT_LONGGAR,
                                RatioCompetitionTier.MINIM_PESAING -> MaterialTheme.colorScheme.tertiaryContainer
                                RatioCompetitionTier.SEDANG -> MaterialTheme.colorScheme.secondaryContainer
                                RatioCompetitionTier.KETAT -> MaterialTheme.colorScheme.errorContainer
                            }
                            val badgeFg = when (rec.competitionTier) {
                                RatioCompetitionTier.SANGAT_LONGGAR,
                                RatioCompetitionTier.MINIM_PESAING -> MaterialTheme.colorScheme.onTertiaryContainer
                                RatioCompetitionTier.SEDANG -> MaterialTheme.colorScheme.onSecondaryContainer
                                RatioCompetitionTier.KETAT -> MaterialTheme.colorScheme.onErrorContainer
                            }
                            Surface(
                                color = if (isSelectedTarget) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.24f)
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                border = BorderStroke(
                                    width = if (isSelectedTarget) 1.5.dp else 1.dp,
                                    color = if (isSelectedTarget) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant,
                                ),
                                shape = RoundedCornerShape(14.dp),
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = rec.position.positionTitle,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                            )
                                            Text(
                                                text = rec.institution.name.substringBefore(" ("),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        StatusBadgePill(
                                            text = FormationMappingEngine.formatRatio(rec.avgHistoricalRatio),
                                            containerColor = badgeBg,
                                            contentColor = badgeFg,
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Text(
                                            text = "Peluang ${rec.passingChancePct}%, kuota 2026 ${rec.position.quota2026}",
                                            style = CpnsTextStyles.timerStyle,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = "Ambang SKD ~${rec.historicalMedianCutoffSkd}",
                                            style = CpnsTextStyles.timerStyle,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    rec.activeAdvantages.firstOrNull()?.let { adv ->
                                        Text(
                                            text = "Keunggulan: $adv",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = rec.position.salaryRangeLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        OutlinedButton(
                                            onClick = {
                                                targetInstId = rec.institution.id
                                                onSelectTargetPosition(rec.position)
                                            },
                                            enabled = !isSelectedTarget,
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("select_rec_${rec.position.id}"),
                                        ) {
                                            Text(if (isSelectedTarget) "Target Aktif" else "Pilih Jabatan")
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = onOpenFormationMapper,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("open_formation_mapper_button"),
                    ) {
                        Text("Buka Peta Rasio Pelamar Lengkap")
                    }

                    OutlinedButton(
                        onClick = {
                            if (topMapped.isNotEmpty()) {
                                onRequestPositionRatioComparison(topMapped)
                            } else {
                                onRequestFormationAdvice("Analisis jabatan minim pesaing untuk ${p.educationLevelEnum().label}")
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("request_formation_ai_button"),
                    ) {
                        Text("Bandingkan Top 3 Jabatan (AI Gemini)")
                    }
                    AiResponseBox(state = formationAdviceAiState)
                }
            }

            // 2. Profile & Eligibility Scanner Form
            item {
                EditorialCard {
                    Text(
                        text = "Pemindai Profil dan Kelayakan Formasi 2026",
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(
                        text = "Lengkapi data inti lebih dulu. Bagian target dan jadwal bisa dibuka saat diperlukan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    AccordionHeader(
                        title = "Identitas dan Pendidikan",
                        subtitle = "Nama, jenjang, jurusan, IPK, dan akreditasi",
                        expanded = academicExpanded,
                        onToggle = { academicExpanded = !academicExpanded },
                        icon = Icons.Filled.School,
                    )
                    if (academicExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it },
                        label = { Text("Nama Lengkap") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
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

                    Text("Rumpun Jurusan (Penyeimbang Materi):", style = MaterialTheme.typography.labelLarge)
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
                        label = { Text("IPK (0–4.0)") },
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

                    Text("Akreditasi pada Tanggal Kelulusan:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        AccreditationLevel.entries.forEach { acc ->
                            FilterChip(
                                selected = accreditation == acc,
                                onClick = { accreditation = acc },
                                label = { Text(acc.label) },
                            )
                        }
                    }

                        }
                    }

                    AccordionHeader(
                        title = "Target dan Kelayakan",
                        subtitle = "Instansi, jalur, TOEFL, tinggi, dan skor 2024",
                        expanded = targetExpanded,
                        onToggle = { targetExpanded = !targetExpanded },
                        icon = Icons.Filled.VerifiedUser,
                    )
                    if (targetExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Target Instansi Pusat:", style = MaterialTheme.typography.labelLarge)
                    val institutionsToShow = if (showAllInstitutions) {
                        Cpns2026Catalog.institutions
                    } else {
                        val selected = Cpns2026Catalog.institutions.firstOrNull { it.id == targetInstId }
                        (listOfNotNull(selected) +
                            Cpns2026Catalog.institutions.filter { it.id != targetInstId }.take(6))
                            .distinctBy { it.id }
                    }
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        institutionsToShow.forEach { inst ->
                            FilterChip(
                                selected = targetInstId == inst.id,
                                onClick = { targetInstId = inst.id },
                                label = { Text("${inst.name.substringBefore(" (")} (${inst.quota2026})") },
                            )
                        }
                    }
                    TextButton(onClick = { showAllInstitutions = !showAllInstitutions }) {
                        Text(
                            text = if (showAllInstitutions) {
                                "Ringkas daftar instansi"
                            } else {
                                "Tampilkan semua instansi (${Cpns2026Catalog.institutions.size})"
                            },
                            maxLines = 1,
                        )
                    }

                    Text("Jalur Kebutuhan:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SelectionPathway.entries.forEach { pw ->
                            FilterChip(
                                selected = pathway == pw,
                                onClick = { pathway = pw },
                                label = { Text(pw.label) },
                            )
                        }
                    }

                    Text("Status Kepegawaian:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        EmploymentStatus.entries.forEach { es ->
                            FilterChip(
                                selected = empStatus == es,
                                onClick = { empStatus = es },
                                label = { Text(es.label.substringBefore(" (")) },
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = toeflText,
                            onValueChange = { toeflText = it },
                            label = { Text("Skor TOEFL (0=Belum)") },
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

                    OutlinedTextField(
                        value = domicileCity,
                        onValueChange = { domicileCity = it },
                        label = { Text("Kota Domisili (Pemetaan 143 Titik CAT)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Siap tidak pindah minimal 5 tahun (Pasal 55)",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = readyFor5YearBond,
                            onCheckedChange = { readyFor5YearBond = it },
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Checkbox(
                            checked = skd2024Eligible,
                            onCheckedChange = { skd2024Eligible = it },
                        )
                        Text("Punya Skor SKD 2024 Memenuhi PG", style = MaterialTheme.typography.bodySmall)
                    }

                    if (skd2024Eligible) {
                        OutlinedTextField(
                            value = skd2024ScoreText,
                            onValueChange = { skd2024ScoreText = it },
                            label = { Text("Skor Total SKD 2024 (0–550)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }

                        }
                    }

                    AccordionHeader(
                        title = "Jadwal Belajar dan Pengingat",
                        subtitle = "Batas menit, jam pengingat, dan notifikasi acak",
                        expanded = scheduleExpanded,
                        onToggle = { scheduleExpanded = !scheduleExpanded },
                        icon = Icons.Filled.Tune,
                    )
                    if (scheduleExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Kalender dan Batas Belajar Efektif", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        ScheduleMode.entries.forEach { sm ->
                            FilterChip(
                                selected = scheduleMode == sm,
                                onClick = { scheduleMode = sm },
                                label = { Text(sm.label) },
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = dailyCapText,
                            onValueChange = { dailyCapText = it },
                            label = { Text("Menit/Hari") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                        OutlinedTextField(
                            value = reminderHourText,
                            onValueChange = { reminderHourText = it },
                            label = { Text("Jam Pengingat") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Text("Frekuensi Notifikasi Micro-Retrieval Acak/Hari: $microPerDay x", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 2, 3).forEach { freq ->
                            FilterChip(
                                selected = microPerDay == freq,
                                onClick = { microPerDay = freq },
                                label = { Text("$freq x/hari") },
                            )
                        }
                    }

                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val updated = p.copy(
                                    displayName = displayName.ifBlank { "Peserta CPNS" },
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
                                    skd2024Eligible = skd2024Eligible,
                                    skd2024Score = (skd2024ScoreText.toLongOrNull() ?: 0L).coerceIn(0L, 550L),
                                    readyFor5YearBond = readyFor5YearBond,
                                    domicileCity = domicileCity,
                                    scheduleMode = scheduleMode.name,
                                    dailyStudyCapMinutes = (dailyCapText.toLongOrNull() ?: 90L).coerceIn(30L, 240L),
                                    reminderHour = (reminderHourText.toLongOrNull() ?: 19L).coerceIn(0L, 23L),
                                    microRetrievalPerDay = microPerDay.toLong(),
                                    customGeminiApiKey = customApiKeyInput.trim(),
                                    aiTokenProviderMode = aiTokenMode.trim(),
                                    onboardingDone = true,
                                )
                                onSaveProfile(updated)
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_profile_button"),
                        ) {
                            Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Simpan", maxLines = 1)
                        }

                        OutlinedButton(
                            onClick = {
                                val hour = reminderHourText.toIntOrNull()?.coerceIn(0, 23) ?: 19
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    StudyReminderScheduler.scheduleReminders(context, hour, p.reminderMinute.toInt(), microPerDay)
                                    notifFeedback = "Pengingat harian pukul $hour:${p.reminderMinute.toString().padStart(2, '0')}. $microPerDay soal acak aktif."
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("enable_notifications_button"),
                        ) {
                            Icon(Icons.Filled.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pengingat", maxLines = 1)
                        }
                    }

                    if (notifFeedback != null) {
                        Text(
                            text = notifFeedback!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.tertiary,
                        )
                    }
                }
            }

            // 3. Sumber Kuota & Kunci Token AI Google (BYOK)
            item {
                EditorialCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconBadgeSquare(
                                icon = Icons.Filled.AutoAwesome,
                                tint = MaterialTheme.colorScheme.primary,
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                size = 32.dp,
                            )
                            Text(
                                text = "Kuota dan Token AI",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        StatusBadgePill(
                            text = if (aiTokenMode == "MANUAL_KEY" && customApiKeyInput.isNotBlank()) {
                                "Kunci Manual Aktif"
                            } else if (isGoogleUser) {
                                "Akun Google Otomatis"
                            } else {
                                "Perlu Kunci Manual"
                            },
                            containerColor = if (aiTokenMode == "MANUAL_KEY" && customApiKeyInput.isNotBlank()) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else if (isGoogleUser) {
                                MaterialTheme.colorScheme.tertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.secondaryContainer
                            },
                            contentColor = if (aiTokenMode == "MANUAL_KEY" && customApiKeyInput.isNotBlank()) {
                                MaterialTheme.colorScheme.onPrimaryContainer
                            } else if (isGoogleUser) {
                                MaterialTheme.colorScheme.onTertiaryContainer
                            } else {
                                MaterialTheme.colorScheme.onSecondaryContainer
                            },
                        )
                    }

                    AccordionHeader(
                        title = "Atur sumber token",
                        subtitle = "Pilih akun Google otomatis atau kunci Gemini pribadi",
                        expanded = aiTokenExpanded,
                        onToggle = { aiTokenExpanded = !aiTokenExpanded },
                        icon = Icons.Filled.AutoAwesome,
                    )
                    if (aiTokenExpanded) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = if (isGoogleUser) {
                            "Saat login dengan akun Google, aplikasi menggunakan kuota AI dari akun Google Anda sendiri. Jika menggunakan email biasa, Anda perlu menambahkan Kunci API Gemini pribadi agar tidak menghabiskan kuota token aplikasi."
                        } else {
                            "Anda saat ini login dengan email biasa. Silakan masukkan Kunci API Gemini gratis dari Google AI Studio agar kuota AI terhubung langsung ke akun Anda sendiri."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = aiTokenMode != "MANUAL_KEY",
                            onClick = {
                                aiTokenMode = "GOOGLE_ACCOUNT"
                                onSaveProfile(p.copy(aiTokenProviderMode = "GOOGLE_ACCOUNT"))
                            },
                            label = { Text("Akun Google Otomatis", maxLines = 1) },
                        )
                        FilterChip(
                            selected = aiTokenMode == "MANUAL_KEY",
                            onClick = {
                                aiTokenMode = "MANUAL_KEY"
                                onSaveProfile(p.copy(aiTokenProviderMode = "MANUAL_KEY"))
                            },
                            label = { Text("Kunci Gemini Manual (BYOK)", maxLines = 1) },
                        )
                    }

                    if (aiTokenMode == "MANUAL_KEY" || !isGoogleUser) {
                        OutlinedTextField(
                            value = customApiKeyInput,
                            onValueChange = { customApiKeyInput = it },
                            label = { Text("Kunci API Gemini Pribadi") },
                            placeholder = { Text("AIzaSy...") },
                            visualTransformation = if (showApiKey) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { showApiKey = !showApiKey }) {
                                    Icon(
                                        imageVector = if (showApiKey) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        contentDescription = if (showApiKey) "Sembunyikan" else "Tampilkan",
                                    )
                                }
                            },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("custom_api_key_input"),
                        )
                        Text(
                            text = "Dapatkan API Key gratis di Google AI Studio (aistudio.google.com). Kunci disimpan secara aman di profil Anda.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                        }
                    }
                }
            }

            // 3. Checklist Penyederhanaan Berkas 2026
            item {
                EditorialCard {
                    Text(
                        text = "Checklist Penyederhanaan Berkas CPNS 2026",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                    )
                    Cpns2026Catalog.documentChecklist2026.forEach { tip ->
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier
                                    .padding(top = 2.dp)
                                    .size(14.dp),
                            )
                            Text(tip, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // 4. Timeline Resmi CPNS 2026-2027
            item {
                AccordionHeader(
                    title = "Jadwal Resmi CPNS 2026",
                    subtitle = "Tahapan resmi BKN 7758/2026",
                    expanded = timelineExpanded,
                    onToggle = { timelineExpanded = !timelineExpanded },
                    icon = Icons.Filled.VerifiedUser,
                )
            }

            if (timelineExpanded) {
            items(Cpns2026Catalog.officialTimeline) { phase ->
                EditorialCard(
                    borderColor = if (phase.isUrgentNow) {
                        MaterialTheme.colorScheme.secondary.copy(alpha = 0.55f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    },
                    contentPadding = 14.dp,
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(phase.title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadgePill(
                            text = phase.dateRange,
                            containerColor = if (phase.isUrgentNow) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                            contentColor = if (phase.isUrgentNow) MaterialTheme.colorScheme.onSecondaryContainer else MaterialTheme.colorScheme.onPrimaryContainer,
                        )
                    }
                    Text(phase.actionTip, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            }

            // 5. Ringkasan Standar Bukti & Tingkat Keyakinan
            item {
                AccordionHeader(
                    title = "Standar Bukti dan Tingkat Keyakinan",
                    subtitle = "Acuan resmi per 4 Des 2026",
                    expanded = evidenceExpanded,
                    onToggle = { evidenceExpanded = !evidenceExpanded },
                    icon = Icons.Filled.CheckCircle,
                )
            }

            if (evidenceExpanded) {
            items(Cpns2026Catalog.evidenceStandards2026) { ev ->
                val isHighConfidence = ev.confidence.startsWith("Tinggi")
                EditorialCard(contentPadding = 14.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = ev.group,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        StatusBadgePill(
                            text = ev.confidence,
                            containerColor = if (isHighConfidence) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                            contentColor = if (isHighConfidence) MaterialTheme.colorScheme.onTertiaryContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                    }
                    Text(
                        text = "Sumber: ${ev.sourceAndYear}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = ev.caveat,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            }

            // 6. Sign Out
            item {
                OutlinedButton(
                    onClick = {
                        signOutUser(credentialManager, scope, onSignOutComplete = onSignedOut)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("sign_out_button"),
                ) {
                    Icon(Icons.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Keluar dari Akun Google")
                }
            }
        }
    }
}

@Preview(name = "1. Small Phone 320dp", widthDp = 320, heightDp = 640, showBackground = true)
@Preview(name = "2. Standard Phone 390dp", widthDp = 390, heightDp = 844, showBackground = true)
@Preview(name = "3. Large Font Accessibility", widthDp = 360, heightDp = 800, fontScale = 1.3f, showBackground = true)
@Preview(name = "4. Tablet / Foldable 840dp", widthDp = 840, heightDp = 600, showBackground = true)
@Composable
private fun ProfileScreenMultiDevicePreview() {
    com.example.ui.theme.SiapCpnsTheme {
        ProfileAndEligibilityScreen(
            state = DashboardDerivedState(
                profile = UserStudyProfile(displayName = "Budi Santoso", customGeminiApiKey = "AIzaSyFakeKey"),
                eligibility = com.example.engine.EligibilityReport(
                    institution = com.example.model.CentralInstitutionSpec(
                        id = "kemenhut",
                        name = "Kementerian Kehutanan",
                        sector = "Pusat",
                        quota2026 = 18500,
                        minGpa = 2.75,
                        minToefl = 0,
                        toeflNote = "",
                        acceptsToeflPrediction = true,
                        maxGeneralAge = 35,
                        specialAgeNote = "",
                        minHeightCm = 0,
                        skbTypeNote = "CAT",
                        salaryRangeLabel = "Rp 5-8 jt",
                        supportedLevels = emptyList(),
                    ),
                    overallEligible = true,
                    findings = emptyList(),
                    recommendations = emptyList(),
                    curriculumFocusAdvice = "Fokus TWK dan TIU",
                    skd2024Decision = com.example.engine.Skd2024Decision("", "", true),
                ),
                dueCards = emptyList(),
                allCards = emptyList(),
                sessions = emptyList(),
                weaknesses = emptyList(),
                loadStatus = com.example.engine.CognitiveLoadStatus(0, 90, 0, false, false, 0, "", null),
            ),
            selectedPositionId = null,
            formationAdviceAiState = AiStreamState.Idle,
            onRequestFormationAdvice = {},
            onRequestPositionRatioComparison = {},
            onSelectTargetPosition = {},
            onOpenFormationMapper = {},
            onOpenWizard = {},
            onSaveProfile = {},
            onSignedOut = {},
        )
    }
}
