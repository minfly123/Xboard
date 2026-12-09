package com.example.smartkeyboard.ime

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.inputmethodservice.InputMethodService
import android.os.Bundle
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.ExtractedTextRequest
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.platform.ComposeView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.smartkeyboard.GroqRepository
import com.example.smartkeyboard.SettingsActivity
import com.example.smartkeyboard.model.ClipboardEntry
import com.example.smartkeyboard.ui.KeyboardPanelView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SmartInputMethodService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)

    private lateinit var groqRepository: GroqRepository
    private val clipboardEntries = mutableStateListOf<ClipboardEntry>()

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        captureCurrentClipboard()
    }

    override val lifecycle: Lifecycle
        get() = lifecycleRegistry

    override val viewModelStore: ViewModelStore
        get() = store

    override val savedStateRegistry: SavedStateRegistry
        get() = savedStateRegistryController.savedStateRegistry

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performAttach()
        savedStateRegistryController.performRestore(Bundle())
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        groqRepository = GroqRepository(this)
        captureCurrentClipboard()

        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.addPrimaryClipChangedListener(clipListener)
    }

    override fun onCreateInputView(): View {
        if (!lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        }

        return ComposeView(this).apply {
            layoutParams = ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            setViewTreeLifecycleOwner(this@SmartInputMethodService)
            setViewTreeViewModelStoreOwner(this@SmartInputMethodService)
            setViewTreeSavedStateRegistryOwner(this@SmartInputMethodService)

            setContent {
                KeyboardPanelView(
                    clipboardEntries = clipboardEntries,
                    onKeyPress = { char ->
                        currentInputConnection?.commitText(char, 1)
                    },
                    onBackspace = {
                        val ic = currentInputConnection ?: return@KeyboardPanelView
                        val selected = ic.getSelectedText(0)
                        if (!selected.isNullOrEmpty()) {
                            ic.commitText("", 1)
                        } else {
                            ic.deleteSurroundingText(1, 0)
                        }
                    },
                    onSpace = {
                        currentInputConnection?.commitText(" ", 1)
                    },
                    onEnter = {
                        val ic = currentInputConnection ?: return@KeyboardPanelView
                        val imeAction = currentInputEditorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: 0
                        if (imeAction != EditorInfo.IME_ACTION_NONE && imeAction != EditorInfo.IME_ACTION_UNSPECIFIED) {
                            ic.performEditorAction(imeAction)
                        } else {
                            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                            ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
                        }
                    },
                    onInsertText = { text ->
                        currentInputConnection?.commitText(text, 1)
                    },
                    onTogglePinClip = { entry ->
                        val index = clipboardEntries.indexOfFirst { it.text == entry.text }
                        if (index != -1) {
                            val updated = clipboardEntries[index].copy(isPinned = !entry.isPinned)
                            clipboardEntries.removeAt(index)
                            if (updated.isPinned) {
                                clipboardEntries.add(0, updated)
                            } else {
                                val firstUnpinned = clipboardEntries.indexOfFirst { !it.isPinned }
                                if (firstUnpinned == -1) {
                                    clipboardEntries.add(updated)
                                } else {
                                    clipboardEntries.add(firstUnpinned, updated)
                                }
                            }
                        }
                    },
                    onDeleteClip = { entry ->
                        clipboardEntries.removeAll { it.text == entry.text }
                    },
                    onClearUnpinnedClips = {
                        clipboardEntries.removeAll { !it.isPinned }
                    },
                    onCopyToSystemClipboard = { text ->
                        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                        cm?.setPrimaryClip(ClipData.newPlainText("Piizx", text))
                    },
                    onAiPrompt = { prompt, model, onResult ->
                        val currentText = currentInputConnection
                            ?.getExtractedText(ExtractedTextRequest(), 0)
                            ?.text?.toString()
                            .orEmpty()

                        val fullPrompt = if (currentText.isNotBlank()) {
                            "$prompt\n\nTeks di kolom ketik: \"$currentText\""
                        } else {
                            prompt
                        }

                        serviceScope.launch {
                            val reply = withContext(Dispatchers.IO) {
                                groqRepository.generateReply(fullPrompt, model)
                            }
                            onResult(reply)
                        }
                    },
                    onOpenSettings = {
                        val intent = Intent(this@SmartInputMethodService, SettingsActivity::class.java).apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        }
                        startActivity(intent)
                    }
                )
            }
        }
    }

    override fun onStartInputView(info: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(info, restarting)
        if (!lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_START)
        }
        if (!lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
        }
        captureCurrentClipboard()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        }
    }

    private fun captureCurrentClipboard() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager ?: return
        val text = cm.primaryClip?.getItemAt(0)?.coerceToText(this)?.toString()?.trim()
        if (text.isNullOrEmpty()) return

        val existing = clipboardEntries.find { it.text == text }
        if (existing != null) {
            if (!existing.isPinned) {
                clipboardEntries.remove(existing)
                val insertPos = clipboardEntries.indexOfFirst { !it.isPinned }
                    .let { if (it == -1) clipboardEntries.size else it }
                clipboardEntries.add(insertPos, existing)
            }
        } else {
            val insertPos = clipboardEntries.indexOfFirst { !it.isPinned }
                .let { if (it == -1) clipboardEntries.size else it }
            clipboardEntries.add(insertPos, ClipboardEntry(text = text, isPinned = false))
            if (clipboardEntries.size > 30) {
                val lastUnpinned = clipboardEntries.indexOfLast { !it.isPinned }
                if (lastUnpinned != -1) clipboardEntries.removeAt(lastUnpinned)
            }
        }
    }

    override fun onDestroy() {
        val cm = getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
        cm?.removePrimaryClipChangedListener(clipListener)
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.RESUMED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
        }
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
        }
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_DESTROY)
        serviceScope.cancel()
        super.onDestroy()
    }
}
