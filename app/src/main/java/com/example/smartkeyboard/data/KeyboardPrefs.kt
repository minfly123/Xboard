package com.example.smartkeyboard.data

import android.content.Context
import android.content.SharedPreferences

enum class KeyboardTheme(val id: String, val label: String) {
    DARK("dark", "Gelap Modern"),
    LIGHT("light", "Terang Bersih"),
    OCEAN("ocean", "Biru Samudra");

    companion object {
        fun fromId(id: String?): KeyboardTheme =
            entries.find { it.id == id } ?: DARK
    }
}

class KeyboardPrefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("smart_keyboard_prefs", Context.MODE_PRIVATE)

    val license: LicenseManager = LicenseManager(context)

    var groqApiKey: String
        get() = prefs.getString("groq_api_key", "") ?: ""
        set(value) = prefs.edit().putString("groq_api_key", value.trim()).apply()

    var groqModel: String
        get() = prefs.getString("groq_model", "llama-3.3-70b-versatile") ?: "llama-3.3-70b-versatile"
        set(value) = prefs.edit().putString("groq_model", value.trim()).apply()

    var theme: KeyboardTheme
        get() = KeyboardTheme.fromId(prefs.getString("theme_id", KeyboardTheme.DARK.id))
        set(value) = prefs.edit().putString("theme_id", value.id).apply()

    var vibrateOnKey: Boolean
        get() = prefs.getBoolean("vibrate_on_key", true)
        set(value) = prefs.edit().putBoolean("vibrate_on_key", value).apply()

    var autoCapitalize: Boolean
        get() = prefs.getBoolean("auto_capitalize", true)
        set(value) = prefs.edit().putBoolean("auto_capitalize", value).apply()
}
