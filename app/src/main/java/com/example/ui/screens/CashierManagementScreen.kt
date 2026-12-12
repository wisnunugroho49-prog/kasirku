package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.domain.model.PhoneNormalizer
import com.example.domain.model.UserAccount
import com.example.ui.components.UserAvatar
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PrimaryBlue
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SlateBackground
import com.example.ui.theme.SlateBorder
import com.example.ui.theme.SlateTextMuted
import com.example.ui.theme.SlateTextPrimary
import com.example.ui.theme.SlateTextSecondary
import com.example.ui.viewmodel.KasirViewModel

@Composable
fun CashierManagementScreen(viewModel: KasirViewModel) {
    val users by viewModel.users.collectAsStateWithLifecycle()
    val cashiers = remember(users) { users.filter { !it.isAdmin } }

    var showDialog by remember { mutableStateOf(false) }
    var editingCashier by remember { mutableStateOf<UserAccount?>(null) }
    var generatedTokenPopup by remember { mutableStateOf<String?>(null) }

    val clipboardManager = LocalClipboardManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(SlateBackground)
    ) {
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Text(
                    text = "Daftar Akun Karyawan (${cashiers.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = SlateTextPrimary
                )
            }

            if (cashiers.isEmpty()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Belum ada akun karyawan. Klik 'Tambah Karyawan Baru' di bawah untuk membuat akun Karyawan.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateTextSecondary,
                            modifier = Modifier.padding(20.dp)
                        )
                    }
                }
            } else {
                items(cashiers, key = { it.id }) { kasir ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = PureWhite),
                        border = BorderStroke(1.dp, SlateBorder)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserAvatar(fotoUrl = kasir.fotoUrl, name = kasir.nama, sizeDp = 48)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(kasir.nama, style = MaterialTheme.typography.titleMedium, color = SlateTextPrimary)
                                Text(
                                    buildString {
                                        append("Token: ${kasir.tokenKasir.ifBlank { "KASIR-XXXXXX" }}")
                                        if (kasir.noTelepon.isNotBlank()) {
                                            append(" • HP: ${kasir.noTelepon}")
                                        }
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = PrimaryBlue,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                            IconButton(
                                onClick = {
                                    val token = kasir.tokenKasir.ifBlank { "KASIR-000000" }
                                    clipboardManager.setText(AnnotatedString(token))
                                    viewModel.emitMessage("Token berhasil disalin!")
                                },
                                modifier = Modifier.testTag("cashier_copy_token_${kasir.id}")
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = "Salin Token", tint = PrimaryBlue)
                            }
                            IconButton(
                                onClick = {
                                    viewModel.resetCashierToken(kasir.id) { newToken ->
                                        clipboardManager.setText(AnnotatedString(newToken))
                                        generatedTokenPopup = newToken
                                    }
                                },
                                modifier = Modifier.testTag("cashier_reset_token_${kasir.id}")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset Token", tint = PrimaryBlue)
                            }
                            IconButton(
                                onClick = {
                                    editingCashier = kasir
                                    showDialog = true
                                },
                                modifier = Modifier.testTag("cashier_edit_${kasir.id}")
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = "Edit Karyawan", tint = PrimaryBlue)
                            }
                            IconButton(
                                onClick = { viewModel.deleteCashier(kasir) },
                                modifier = Modifier.testTag("cashier_delete_${kasir.id}")
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Hapus Karyawan", tint = DangerRed)
                            }
                        }
                    }
                }
            }
        }

        Surface(
            color = PureWhite,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, SlateBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(
                onClick = {
                    editingCashier = null
                    showDialog = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding()
                    .height(52.dp)
                    .testTag("cashier_add_button"),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
            ) {
                Icon(Icons.Default.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text("Tambah Karyawan Baru", fontWeight = FontWeight.SemiBold)
            }
        }
    }

    if (showDialog) {
        CashierFormDialog(
            initial = editingCashier,
            viewModel = viewModel,
            onDismiss = { showDialog = false },
            onSave = { nama, username, password, noTelepon, fotoUrl ->
                viewModel.saveCashier(
                    existingId = editingCashier?.id,
                    nama = nama,
                    username = username,
                    password = password,
                    noTelepon = noTelepon,
                    fotoUrl = fotoUrl
                ) { token ->
                    showDialog = false
                    generatedTokenPopup = token
                    clipboardManager.setText(AnnotatedString(token))
                }
            }
        )
    }

    if (generatedTokenPopup != null) {
        AlertDialog(
            onDismissRequest = { generatedTokenPopup = null },
            title = { Text("Token Kasir Berhasil Dibuat") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Bagikan token berikut kepada karyawan untuk login ke aplikasi:")
                    Surface(
                        color = SlateBackground,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, SlateBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = generatedTokenPopup.orEmpty(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryBlue,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                    Text("Token telah disalin otomatis ke clipboard.", style = MaterialTheme.typography.bodySmall, color = SlateTextMuted)
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        clipboardManager.setText(AnnotatedString(generatedTokenPopup.orEmpty()))
                        viewModel.emitMessage("Token berhasil disalin!")
                        generatedTokenPopup = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
                ) {
                    Text("Salin & Tutup")
                }
            }
        )
    }
}

@Composable
private fun CashierFormDialog(
    initial: UserAccount?,
    viewModel: KasirViewModel,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String) -> Unit
) {
    var nama by remember { mutableStateOf(initial?.nama ?: "") }
    var username by remember { mutableStateOf(initial?.username ?: "") }
    var password by remember { mutableStateOf(initial?.password ?: "") }
    var noTelepon by remember { mutableStateOf(initial?.noTelepon ?: "") }
    var fotoUrl by remember { mutableStateOf(initial?.fotoUrl ?: "") }
    var showPass by remember { mutableStateOf(false) }

    val phoneValid = PhoneNormalizer.isValidIndonesianPhone(noTelepon)
    val canSubmit = nama.trim().isNotEmpty() &&
        username.trim().isNotEmpty() &&
        password.isNotEmpty() &&
        phoneValid

    val picker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.uploadImage(uri, "kasir") { url ->
                fotoUrl = url
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Akun Karyawan" else "Edit Akun Karyawan") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama Lengkap Karyawan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("cashier_name_input")
                )
                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Username Login Karyawan") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("cashier_username_input")
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Kata Sandi") },
                    singleLine = true,
                    trailingIcon = {
                        IconButton(onClick = { showPass = !showPass }) {
                            Icon(
                                imageVector = if (showPass) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                                contentDescription = null
                            )
                        }
                    },
                    visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth().testTag("cashier_password_input")
                )
                OutlinedTextField(
                    value = noTelepon,
                    onValueChange = { noTelepon = it },
                    label = { Text("Nomor WhatsApp / HP (08...)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    isError = noTelepon.isNotBlank() && !phoneValid,
                    modifier = Modifier.fillMaxWidth().testTag("cashier_phone_input")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(nama, username, password, noTelepon, fotoUrl) },
                enabled = canSubmit,
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue),
                modifier = Modifier.testTag("cashier_save_button")
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
