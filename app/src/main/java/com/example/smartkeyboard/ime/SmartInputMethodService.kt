package com.example.smartkeyboard.ime

import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import com.example.smartkeyboard.data.KeyboardPrefs
import com.example.smartkeyboard.data.KeyboardTheme
import com.example.smartkeyboard.features.ai.GroqRepository
import com.example.smartkeyboard.features.clipboard.ClipboardManagerStore
import com.example.smartkeyboard.ui.KeyboardPanelView
import com.example.smartkeyboard.ui.SettingsActivity
import com.example.smartkeyboard.ui.ThemePalette
import com.example.smartkeyboard.ui.paletteFor
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class SmartInputMethodService : InputMethodService() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    private lateinit var prefs: KeyboardPrefs
    private lateinit var groqRepo: GroqRepository
    private lateinit var clipboardStore: ClipboardManagerStore
    private var keyboardView: KeyboardPanelView? = null
    private var shifted = false

    override fun onCreate() {
        super.onCreate()
        prefs = KeyboardPrefs(this)
        groqRepo = GroqRepository()
        clipboardStore = ClipboardManagerStore(this)
    }

    override fun onCreateInputView(): View {
        shifted = prefs.autoCapitalize
        val view = KeyboardPanelView(
            context = this,
            onCommitText = { text ->
                vibrateLight()
                currentInputConnection?.commitText(text, 1)
                if (shifted && text.isNotBlank()) {
                    shifted = false
                    keyboardView?.updateShiftState(false)
                }
            },
            onBackspace = {
                vibrateLight()
                val ic = currentInputConnection ?: return@KeyboardPanelView
                val selected = ic.getSelectedText(0)
                if (!selected.isNullOrEmpty()) {
                    ic.commitText("", 1)
                } else {
                    ic.deleteSurroundingText(1, 0)
                }
            },
            onEnter = {
                vibrateLight()
                val ic = currentInputConnection ?: return@KeyboardPanelView
                val imeAction = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
                if (imeAction != null &&
                    imeAction != EditorInfo.IME_ACTION_NONE &&
                    imeAction != EditorInfo.IME_ACTION_UNSPECIFIED
                ) {
                    ic.performEditorAction(imeAction)
                } else {
                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                    ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                }
            },
            onToggleShift = {
                shifted = !shifted
                shifted
            },
            onTriggerAi = { onStatus ->
                triggerGroqAssistant(onStatus)
            },
            onGetClipboardItems = {
                clipboardStore.syncFromSystem()
            },
            onCycleTheme = {
                cycleTheme()
            },
            onOpenSettings = {
                val intent = Intent(this, SettingsActivity::class.java).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(intent)
            }
        )
        view.applyPalette(paletteFor(prefs.theme))
        view.updateShiftState(shifted)
        keyboardView = view
        return view
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        clipboardStore.syncFromSystem()
        shifted = prefs.autoCapitalize
        keyboardView?.applyPalette(paletteFor(prefs.theme))
        keyboardView?.updateShiftState(shifted)
    }

    private fun triggerGroqAssistant(onStatus: (String) -> Unit) {
        if (!prefs.license.isLicensed()) {
            onStatus("Lisensi Piizx belum aktif")
            return
        }

        val ic = currentInputConnection
        val beforeCursor = ic?.getTextBeforeCursor(500, 0)?.toString().orEmpty()
        val prompt = beforeCursor.ifBlank {
            clipboardStore.syncFromSystem().firstOrNull().orEmpty()
        }

        serviceScope.launch {
            val result = groqRepo.generateReply(
                apiKey = prefs.groqApiKey,
                model = prefs.groqModel,
                promptText = prompt
            )
            result.onSuccess { reply ->
                currentInputConnection?.commitText(reply, 1)
                onStatus("Selesai")
            }.onFailure { err ->
                onStatus(err.message?.take(32) ?: "Error Groq")
            }
        }
    }

    private fun cycleTheme(): ThemePalette {
        val themes = KeyboardTheme.entries
        val nextIndex = (themes.indexOf(prefs.theme) + 1) % themes.size
        val nextTheme = themes[nextIndex]
        prefs.theme = nextTheme
        return paletteFor(nextTheme)
    }

    private fun vibrateLight() {
        if (!prefs.vibrateOnKey) return
        val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val manager = getSystemService(VIBRATOR_MANAGER_SERVICE) as VibratorManager
            manager.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(VIBRATOR_SERVICE) as Vibrator
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(18, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(18)
        }
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }
}
