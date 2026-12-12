package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.VpnKey
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.PhoneNormalizer
import com.example.domain.model.UserAccount
import com.example.ui.theme.DangerRed
import com.example.ui.theme.DangerRedContainer
import com.example.ui.theme.OnDangerRedContainer
import com.example.ui.theme.OnSuccessGreenContainer
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenContainer
import com.example.ui.viewmodel.KasirViewModel

@Composable
fun LoginScreen(
    viewModel: KasirViewModel,
    onLoginSuccess: (UserAccount) -> Unit
) {
    var selectedRole by remember { mutableStateOf("Admin") } // "Admin" or "Kasir"
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var cashierToken by remember { mutableStateOf("") }

    var showRegisterDialog by remember { mutableStateOf(false) }
    var loginBannerMessage by remember { mutableStateOf<String?>(null) }
    var loginBannerIsError by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            if (!showRegisterDialog) {
                val lower = msg.lowercase()
                loginBannerIsError = "gagal" in lower || "salah" in lower || "tidak valid" in lower ||
                    "wajib" in lower || "error" in lower || "ditolak" in lower
                loginBannerMessage = msg
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Column(
                modifier = Modifier.widthIn(max = 440.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Logo
                Image(
                    painter = painterResource(id = R.drawable.logo_mahika_tech),
                    contentDescription = "Logo Mahika Tech",
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(24.dp)),
                    contentScale = ContentScale.Fit
                )
                Spacer(Modifier.height(14.dp))
                Text(
                    text = "Kasir KU",
                    style = MaterialTheme.typography.headlineMedium,
                    color = SlateTextPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Sistem Kasir Pintar & Profesional",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateTextSecondary,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))

                if (!loginBannerMessage.isNullOrBlank()) {
                    Surface(
                        color = if (loginBannerIsError) DangerRedContainer else SuccessGreenContainer,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            1.dp,
                            if (loginBannerIsError) DangerRed.copy(alpha = 0.5f) else SuccessGreen.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp)
                            .testTag("login_feedback_banner")
                    ) {
                        Text(
                            text = loginBannerMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (loginBannerIsError) OnDangerRedContainer else OnSuccessGreenContainer,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = PureWhite),
                    border = BorderStroke(1.dp, SlateBorder),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        // Top Small Role Switcher (Pill Buttons)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(SlateBackground, RoundedCornerShape(10.dp))
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val isAdminSelected = selectedRole.equals("Admin", ignoreCase = true)
                            Button(
                                onClick = { selectedRole = "Admin" },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("login_tab_admin"),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isAdminSelected) PrimaryBlue else PureWhite,
                                    contentColor = if (isAdminSelected) PureWhite else SlateTextSecondary
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Admin", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }

                            Button(
                                onClick = { selectedRole = "Kasir" },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .testTag("login_tab_kasir"),
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (!isAdminSelected) PrimaryBlue else PureWhite,
                                    contentColor = if (!isAdminSelected) PureWhite else SlateTextSecondary
                                ),
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Kasir", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }

                        if (selectedRole.equals("Admin", ignoreCase = true)) {
                            OutlinedTextField(
                                value = username,
                                onValueChange = { username = it },
                                label = { Text("Email / Username Admin") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_username_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Kata Sandi") },
                                leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                                trailingIcon = {
                                    IconButton(
                                        onClick = { passwordVisible = !passwordVisible },
                                        modifier = Modifier.testTag("login_toggle_password")
                                    ) {
                                        Icon(
                                            imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                            contentDescription = null
                                        )
                                    }
                                },
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Password,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { viewModel.login(username, password, onLoginSuccess) }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_password_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(Modifier.height(4.dp))

                            Button(
                                onClick = { viewModel.login(username, password, onLoginSuccess) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("login_submit_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text("Masuk", fontWeight = FontWeight.SemiBold)
                            }
                        } else {
                            OutlinedTextField(
                                value = cashierToken,
                                onValueChange = { cashierToken = it },
                                label = { Text("Masukkan Kode Token Kasir") },
                                leadingIcon = { Icon(Icons.Default.VpnKey, contentDescription = null) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Text,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { viewModel.loginByCashierToken(cashierToken, onLoginSuccess) }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("login_cashier_token_input"),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(Modifier.height(4.dp))

                            Button(
                                onClick = { viewModel.loginByCashierToken(cashierToken, onLoginSuccess) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("login_cashier_submit_button"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                            ) {
                                Text("Masuk Kasir", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Bottom Small Register Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Belum punya akun Admin?", style = MaterialTheme.typography.bodySmall, color = SlateTextMuted)
                    Spacer(Modifier.width(4.dp))
                    TextButton(
                        onClick = {
                            loginBannerMessage = null
                            showRegisterDialog = true
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("login_register_button"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Daftar", style = MaterialTheme.typography.bodyMedium, color = PrimaryBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    if (showRegisterDialog) {
        AdminRegistrationDialog(
            viewModel = viewModel,
            onDismiss = { showRegisterDialog = false },
            onRegistered = { acc ->
                showRegisterDialog = false
                onLoginSuccess(acc)
            }
        )
    }
}

@Composable
private fun AdminRegistrationDialog(
    viewModel: KasirViewModel,
    onDismiss: () -> Unit,
    onRegistered: (UserAccount) -> Unit
) {
    var email by remember { mutableStateOf("") }
    var storeName by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var otpCode by remember { mutableStateOf("") }
    var codeSent by remember { mutableStateOf(false) }
    var dialogBannerMessage by remember { mutableStateOf<String?>(null) }
    var dialogBannerIsError by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { msg ->
            val lower = msg.lowercase()
            dialogBannerIsError = "gagal" in lower || "tidak valid" in lower || "wajib" in lower ||
                "minimal" in lower || "salah" in lower || "tidak ada koneksi" in lower ||
                "sudah terdaftar" in lower || "kedaluwarsa" in lower || "error" in lower
            dialogBannerMessage = msg
        }
    }

    val normalizedPhone628 = remember(phone) { PhoneNormalizer.normalize628(phone) }
    val normalizedPhone08 = remember(phone) { PhoneNormalizer.normalize08OrNull(phone).orEmpty() }
    val isPhoneValid = normalizedPhone628.isNotBlank() && normalizedPhone08.isNotBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Pendaftaran Akun Admin Baru") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!dialogBannerMessage.isNullOrBlank()) {
                    Surface(
                        color = if (dialogBannerIsError) DangerRedContainer else SuccessGreenContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (dialogBannerIsError) DangerRed.copy(alpha = 0.5f) else SuccessGreen.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier.fillMaxWidth().testTag("reg_feedback_banner")
                    ) {
                        Text(
                            text = dialogBannerMessage.orEmpty(),
                            style = MaterialTheme.typography.bodySmall,
                            color = if (dialogBannerIsError) OnDangerRedContainer else OnSuccessGreenContainer,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }

                OutlinedTextField(
                    value = storeName,
                    onValueChange = { storeName = it },
                    label = { Text("Nama Toko / Usaha *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("reg_store_name")
                )
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = { Text("Email Admin *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    modifier = Modifier.fillMaxWidth().testTag("reg_email")
                )
                OutlinedTextField(
                    value = phone,
                    onValueChange = { raw ->
                        phone = raw.filter { ch -> ch.isDigit() || ch == '+' }
                    },
                    label = { Text("Nomor HP / WhatsApp *") },
                    placeholder = { Text("081234567890 atau +6281234567890") },
                    isError = phone.isNotBlank() && !isPhoneValid,
                    supportingText = {
                        Text(
                            text = if (phone.isNotBlank() && !isPhoneValid) {
                                "Format tidak valid. Gunakan 08... atau +628... (10–14 digit)."
                            } else if (isPhoneValid) {
                                "Tervalidasi: +$normalizedPhone628 ($normalizedPhone08)"
                            } else {
                                "Wajib diisi untuk sinkronisasi akun & Pusat Coin server."
                            }
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier.fillMaxWidth().testTag("reg_phone")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata Sandi *") },
                    supportingText = {
                        Text("Minimal 6 karakter.")
                    },
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = if (passwordVisible) "Sembunyikan kata sandi" else "Tampilkan kata sandi"
                            )
                        }
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().testTag("reg_password")
                )

                if (!codeSent) {
                    Button(
                        onClick = {
                            dialogBannerMessage = null
                            if (storeName.trim().isBlank()) {
                                dialogBannerIsError = true
                                dialogBannerMessage = "Nama toko / usaha wajib diisi terlebih dahulu."
                                return@Button
                            }
                            if (password.length < 6) {
                                dialogBannerIsError = true
                                dialogBannerMessage = "Kata sandi minimal 6 karakter."
                                return@Button
                            }
                            viewModel.sendAdminRegistrationOtp(
                                email = email,
                                phone = phone,
                                onCodeSent = { codeSent = true },
                                onError = { err ->
                                    dialogBannerIsError = true
                                    dialogBannerMessage = err
                                }
                            )
                        },
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reg_send_code_button"),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                    ) {
                        Text("Kirim Kode Verifikasi", fontWeight = FontWeight.SemiBold)
                    }
                } else {
                    OutlinedTextField(
                        value = otpCode,
                        onValueChange = { otpCode = it },
                        label = { Text("Kode Verifikasi (OTP) *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("reg_otp_input")
                    )
                    TextButton(
                        onClick = {
                            dialogBannerMessage = null
                            viewModel.sendAdminRegistrationOtp(
                                email = email,
                                phone = phone,
                                onCodeSent = {
                                    dialogBannerIsError = false
                                    dialogBannerMessage = "Kode OTP baru dikirim ulang."
                                },
                                onError = { err ->
                                    dialogBannerIsError = true
                                    dialogBannerMessage = err
                                }
                            )
                        },
                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                    ) {
                        Text("Kirim Ulang Kode", style = MaterialTheme.typography.bodySmall, color = PrimaryBlue)
                    }
                }
            }
        },
        confirmButton = {
            if (codeSent) {
                Button(
                    onClick = {
                        dialogBannerMessage = null
                        viewModel.registerAdmin(
                            email = email,
                            storeName = storeName,
                            phone = phone,
                            password = password,
                            otpCode = otpCode,
                            onSuccess = onRegistered,
                            onError = { err ->
                                dialogBannerIsError = true
                                dialogBannerMessage = err
                            }
                        )
                    },
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("reg_verify_submit_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Verifikasi & Daftar")
                }
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
                Text("Batal")
            }
        }
    )
}
