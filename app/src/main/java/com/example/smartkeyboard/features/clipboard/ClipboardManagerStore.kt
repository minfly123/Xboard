package com.example.smartkeyboard.features.clipboard

import android.content.ClipboardManager
import android.content.Context

class ClipboardManagerStore(context: Context) {
    private val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    private val history = ArrayDeque<String>(25)

    fun syncFromSystem(): List<String> {
        val clip = clipboard.primaryClip
        if (clip != null && clip.itemCount > 0) {
            val text = clip.getItemAt(0).coerceToText(null)?.toString()
            if (!text.isNullOrBlank()) {
                addItem(text.trim())
            }
        }
        return history.toList()
    }

    fun addItem(text: String) {
        if (text.isBlank()) return
        history.remove(text)
        history.addFirst(text)
        while (history.size > 25) {
            history.removeLast()
        }
    }

    fun getItems(): List<String> = history.toList()
}
