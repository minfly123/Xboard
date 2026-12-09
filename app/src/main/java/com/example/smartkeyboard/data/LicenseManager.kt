package com.example.smartkeyboard.data

import android.content.Context
import android.content.SharedPreferences
import java.security.MessageDigest

class LicenseManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("piizx_license_store", Context.MODE_PRIVATE)

    companion object {
        const val VENDOR_NAME = "Piizx"
        private const val LICENSE_SALT = "PIIZX_CHANGE_THIS_SECRET_SALT_2026"
    }

    fun isLicensed(): Boolean {
        val savedKey = prefs.getString("license_key", "").orEmpty()
        val savedSignature = prefs.getString("license_sig", "").orEmpty()
        if (savedKey.isBlank() || savedSignature.isBlank()) return false
        return savedSignature == computeSignature(savedKey)
    }

    fun getSavedLicenseKey(): String = prefs.getString("license_key", "").orEmpty()

    fun activateLicense(rawKey: String): Result<String> {
        val normalized = rawKey.trim().uppercase()
        val regex = Regex("^PIIZX-[A-Z0-9]{4}-[A-Z0-9]{4}-[A-Z0-9]{4}$")
        if (!regex.matches(normalized)) {
            return Result.failure(
                IllegalArgumentException("Format kode harus PIIZX-XXXX-XXXX-XXXX")
            )
        }

        val signature = computeSignature(normalized)
        prefs.edit()
            .putString("license_key", normalized)
            .putString("license_sig", signature)
            .apply()

        return Result.success("Lisensi $VENDOR_NAME aktif.")
    }

    fun clearLicense() {
        prefs.edit()
            .remove("license_key")
            .remove("license_sig")
            .apply()
    }

    private fun computeSignature(key: String): String {
        val input = "$VENDOR_NAME:$key:$LICENSE_SALT"
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
