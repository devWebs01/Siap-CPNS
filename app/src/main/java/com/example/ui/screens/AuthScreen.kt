package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.auth.GoogleSignInButton
import com.example.ui.components.EditorialCard
import com.example.ui.components.IconBadgeSquare
import com.example.ui.components.StatusBadgePill
import com.example.ui.theme.HeroSkyEnd
import com.example.ui.theme.HeroSkyStart
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

@Composable
fun AuthScreen(
    onAuthSuccess: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showEmailDialog by remember { mutableStateOf(false) }
    var emailInput by remember { mutableStateOf("") }
    var passwordInput by remember { mutableStateOf("") }
    var isRegisterMode by remember { mutableStateOf(false) }
    var emailLoading by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .padding(horizontal = 20.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                // Light Editorial Gateway Hero Card
                Surface(
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shadowElevation = 2.dp,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.verticalGradient(listOf(HeroSkyStart, HeroSkyEnd)))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_cpns_1796389218683),
                            contentDescription = "Ilustrasi Persiapan CPNS 2026",
                            modifier = Modifier
                                .matchParentSize()
                                .clip(MaterialTheme.shapes.large),
                            contentScale = ContentScale.Crop,
                            alpha = 0.14f,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(22.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            StatusBadgePill(
                                text = "PERMENPANRB 18/2026 • KEPMENPANRB 674/2026",
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                icon = Icons.Filled.VerifiedUser,
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = "Siap CPNS 2026",
                                    style = MaterialTheme.typography.displaySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold,
                                )
                                Text(
                                    text = "Audit Syarat 24 Instansi • 154.052 Formasi • CAT BKN & Tutor AI",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusBadgePill(
                                    text = "Target PG +400",
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                                StatusBadgePill(
                                    text = "SKD 2–21 Feb 2027",
                                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                                )
                            }
                        }
                    }
                }

                // Editorial Value Card
                EditorialCard(elevation = 1.dp, contentPadding = 20.dp) {
                    Text(
                        text = "Masuk & Siap Belajar Kurang dari 30 Menit",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    FeatureRow(
                        icon = Icons.Filled.VerifiedUser,
                        title = "Audit Syarat & Formasi Minim Pesaing",
                        subtitle = "Validasi IPK, akreditasi tanggal lulus, TOEFL, ikatan 5 th, & kalkulator SKD 2024.",
                    )
                    FeatureRow(
                        icon = Icons.Filled.CheckCircle,
                        title = "Kurikulum Resmi Kisi-Kisi 674/2026",
                        subtitle = "Penalaran Induktif, Perbandingan 3 Data, Matriks 3x3, & TKP TIK Etis (tanpa soal usang).",
                    )
                    FeatureRow(
                        icon = Icons.Filled.Schedule,
                        title = "Simulasi CAT BKN 110 Soal & SKB 60%",
                        subtitle = "Mode Sprint 60 Hari menuju SKD 2–21 Feb 2027 dengan penjaga beban kognitif.",
                    )
                    FeatureRow(
                        icon = Icons.Filled.AutoAwesome,
                        title = "Tutor AI Gemini & Pemindai Foto Soal",
                        subtitle = "Teach-Back tutup buku 3 putaran serta audit foto/teks soal lawas otomatis.",
                    )
                }

                if (errorMessage != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f)),
                    ) {
                        Text(
                            text = errorMessage!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(14.dp),
                        )
                    }
                }

                // Primary Auth CTA (Layar 1.1)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    GoogleSignInButton(
                        onAuthSuccess = {
                            errorMessage = null
                            onAuthSuccess()
                        },
                        onAuthError = { msg -> errorMessage = msg },
                    )

                    OutlinedButton(
                        onClick = {
                            errorMessage = null
                            showEmailDialog = true
                        },
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("email_sign_in_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Email,
                            contentDescription = "Lanjutkan dengan Email",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Lanjutkan dengan Email", style = MaterialTheme.typography.titleSmall)
                    }
                }

                Text(
                    text = "Data kelayakan, kartu pengulangan berjeda Cepeda, dan riwayat Tryout CAT disinkronkan aman ke akun Anda.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }

    if (showEmailDialog) {
        AlertDialog(
            onDismissRequest = { if (!emailLoading) showEmailDialog = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(if (isRegisterMode) "Daftar Akun Email" else "Masuk dengan Email")
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = emailInput,
                        onValueChange = { emailInput = it },
                        label = { Text("Alamat Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    OutlinedTextField(
                        value = passwordInput,
                        onValueChange = { passwordInput = it },
                        label = { Text("Kata Sandi (min 6 karakter)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                    TextButton(onClick = { isRegisterMode = !isRegisterMode }) {
                        Text(
                            if (isRegisterMode) "Sudah punya akun? Masuk di sini"
                            else "Belum punya akun? Buat akun baru"
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    enabled = !emailLoading && emailInput.isNotBlank() && passwordInput.length >= 6,
                    onClick = {
                        emailLoading = true
                        scope.launch {
                            try {
                                val email = emailInput.trim()
                                if (isRegisterMode) {
                                    Firebase.auth.createUserWithEmailAndPassword(email, passwordInput).await()
                                } else {
                                    Firebase.auth.signInWithEmailAndPassword(email, passwordInput).await()
                                }
                                emailLoading = false
                                showEmailDialog = false
                                errorMessage = null
                                onAuthSuccess()
                            } catch (e: Exception) {
                                emailLoading = false
                                showEmailDialog = false
                                errorMessage = e.localizedMessage ?: "Autentikasi email gagal."
                            }
                        }
                    },
                ) {
                    if (emailLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                    } else {
                        Text(if (isRegisterMode) "Daftar" else "Masuk")
                    }
                }
            },
            dismissButton = {
                TextButton(enabled = !emailLoading, onClick = { showEmailDialog = false }) {
                    Text("Batal")
                }
            },
        )
    }
}

@Composable
private fun FeatureRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
    ) {
        IconBadgeSquare(
            icon = icon,
            tint = MaterialTheme.colorScheme.primary,
            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            size = 34.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
