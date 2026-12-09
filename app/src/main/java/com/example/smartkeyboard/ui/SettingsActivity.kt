package com.example.smartkeyboard.ui

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.smartkeyboard.data.KeyboardPrefs
import com.example.smartkeyboard.data.KeyboardTheme
import com.example.smartkeyboard.data.LicenseManager

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = KeyboardPrefs(this)

        setContent {
            var licenseInput by remember { mutableStateOf(prefs.license.getSavedLicenseKey()) }
            var isLicensed by remember { mutableStateOf(prefs.license.isLicensed()) }
            var licenseStatus by remember {
                mutableStateOf(
                    if (prefs.license.isLicensed()) "Status: Lisensi Piizx Aktif"
                    else "Status: Belum Berlisensi (Piizx)"
                )
            }

            var apiKey by remember { mutableStateOf(prefs.groqApiKey) }
            var model by remember { mutableStateOf(prefs.groqModel) }
            var selectedTheme by remember { mutableStateOf(prefs.theme) }
            var vibrateOnKey by remember { mutableStateOf(prefs.vibrateOnKey) }
            var autoCapitalize by remember { mutableStateOf(prefs.autoCapitalize) }

            Scaffold { innerPadding ->
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Smart Keyboard — ${LicenseManager.VENDOR_NAME}", style = MaterialTheme.typography.headlineSmall)

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                startActivity(Intent(Settings.ACTION_INPUT_METHOD_SETTINGS))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Aktifkan IME")
                        }
                        OutlinedButton(
                            onClick = {
                                val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
                                imm.showInputMethodPicker()
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Pilih Keyboard")
                        }
                    }

                    Text("Lisensi Aplikasi (${LicenseManager.VENDOR_NAME})", style = MaterialTheme.typography.titleMedium)
                    Text(licenseStatus, style = MaterialTheme.typography.bodyMedium)

                    OutlinedTextField(
                        value = licenseInput,
                        onValueChange = { licenseInput = it },
                        label = { Text("Kode Lisensi (PIIZX-XXXX-XXXX-XXXX)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val res = prefs.license.activateLicense(licenseInput)
                                res.onSuccess { msg ->
                                    isLicensed = true
                                    licenseStatus = "Status: $msg"
                                    Toast.makeText(this@SettingsActivity, msg, Toast.LENGTH_SHORT).show()
                                }.onFailure { err ->
                                    licenseStatus = "Status: ${err.message}"
                                    Toast.makeText(
                                        this@SettingsActivity,
                                        err.message ?: "Lisensi tidak valid",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Aktivasi")
                        }
                        OutlinedButton(
                            onClick = {
                                prefs.license.clearLicense()
                                isLicensed = false
                                licenseInput = ""
                                licenseStatus = "Status: Lisensi dihapus"
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Reset")
                        }
                    }

                    Text("Tema Keyboard", style = MaterialTheme.typography.titleMedium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        KeyboardTheme.entries.forEach { theme ->
                            FilterChip(
                                selected = selectedTheme == theme,
                                onClick = {
                                    selectedTheme = theme
                                    prefs.theme = theme
                                },
                                label = { Text(theme.label) }
                            )
                        }
                    }

                    Text("Pengaturan Umum", style = MaterialTheme.typography.titleMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Getar saat menekan tombol")
                        Switch(
                            checked = vibrateOnKey,
                            onCheckedChange = {
                                vibrateOnKey = it
                                prefs.vibrateOnKey = it
                            }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Huruf kapital otomatis di awal")
                        Switch(
                            checked = autoCapitalize,
                            onCheckedChange = {
                                autoCapitalize = it
                                prefs.autoCapitalize = it
                            }
                        )
                    }

                    Text("AI (Groq API)", style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = apiKey,
                        onValueChange = { apiKey = it },
                        label = { Text("Groq API Key (gsk_...)") },
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text("Model Groq") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = {
                            prefs.groqApiKey = apiKey
                            prefs.groqModel = model
                            prefs.theme = selectedTheme
                            prefs.vibrateOnKey = vibrateOnKey
                            prefs.autoCapitalize = autoCapitalize
                            Toast.makeText(this@SettingsActivity, "Pengaturan disimpan", Toast.LENGTH_SHORT).show()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Simpan Pengaturan AI & Preferensi")
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
