package com.example.smartkeyboard.ui

import android.content.Context
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.TextView
import com.example.smartkeyboard.data.KeyboardTheme

data class ThemePalette(
    val background: Int,
    val keyBg: Int,
    val keyText: Int,
    val accentBg: Int,
    val statusText: Int
)

fun paletteFor(theme: KeyboardTheme): ThemePalette = when (theme) {
    KeyboardTheme.DARK -> ThemePalette(
        background = Color.parseColor("#121316"),
        keyBg = Color.parseColor("#24262B"),
        keyText = Color.parseColor("#F3F4F6"),
        accentBg = Color.parseColor("#3B82F6"),
        statusText = Color.parseColor("#9CA3AF")
    )
    KeyboardTheme.LIGHT -> ThemePalette(
        background = Color.parseColor("#ECEFF4"),
        keyBg = Color.parseColor("#FFFFFF"),
        keyText = Color.parseColor("#111827"),
        accentBg = Color.parseColor("#2563EB"),
        statusText = Color.parseColor("#4B5563")
    )
    KeyboardTheme.OCEAN -> ThemePalette(
        background = Color.parseColor("#0B2239"),
        keyBg = Color.parseColor("#153A5F"),
        keyText = Color.parseColor("#E0F2FE"),
        accentBg = Color.parseColor("#0EA5E9"),
        statusText = Color.parseColor("#7DD3FC")
    )
}

class KeyboardPanelView(
    context: Context,
    private val onCommitText: (String) -> Unit,
    private val onBackspace: () -> Unit,
    private val onEnter: () -> Unit,
    private val onToggleShift: () -> Boolean,
    private val onTriggerAi: (onResultStatus: (String) -> Unit) -> Unit,
    private val onGetClipboardItems: () -> List<String>,
    private val onCycleTheme: () -> ThemePalette,
    private val onOpenSettings: () -> Unit
) : LinearLayout(context) {

    private var palette: ThemePalette = paletteFor(KeyboardTheme.DARK)
    private var isShifted: Boolean = false
    private val statusLabel = TextView(context)
    private val subPanel = LinearLayout(context)
    private val rowsContainer = LinearLayout(context)
    private val letterButtons = mutableListOf<Button>()

    private val rows = listOf(
        listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p"),
        listOf("a", "s", "d", "f", "g", "h", "j", "k", "l"),
        listOf("z", "x", "c", "v", "b", "n", "m")
    )

    init {
        orientation = VERTICAL
        setPadding(8, 8, 8, 12)
        buildTopBar()
        buildSubPanel()
        buildQwertyRows()
        applyPalette(palette)
    }

    fun applyPalette(newPalette: ThemePalette) {
        palette = newPalette
        setBackgroundColor(palette.background)
        statusLabel.setTextColor(palette.statusText)
        for (btn in letterButtons) {
            styleKey(btn, palette.keyBg, palette.keyText)
        }
    }

    fun updateShiftState(shifted: Boolean) {
        isShifted = shifted
        for (btn in letterButtons) {
            val base = btn.tag as? String ?: continue
            btn.text = if (isShifted) base.uppercase() else base.lowercase()
        }
    }

    private fun buildTopBar() {
        val scroll = HorizontalScrollView(context).apply {
            isHorizontalScrollBarEnabled = false
        }
        val bar = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }

        val btnAi = makeChipButton("AI Groq") {
            statusLabel.text = "Memproses ke Groq..."
            onTriggerAi { msg -> statusLabel.text = msg }
        }
        val btnClip = makeChipButton("Papan Klip") {
            toggleClipboardPanel()
        }
        val btnTheme = makeChipButton("Tema") {
            applyPalette(onCycleTheme())
            statusLabel.text = "Tema diganti"
        }
        val btnSettings = makeChipButton("Setting") {
            onOpenSettings()
        }

        statusLabel.text = "Siap"
        statusLabel.textSize = 12f
        statusLabel.setPadding(16, 0, 8, 0)

        bar.addView(btnAi)
        bar.addView(spacer(8))
        bar.addView(btnClip)
        bar.addView(spacer(8))
        bar.addView(btnTheme)
        bar.addView(spacer(8))
        bar.addView(btnSettings)
        bar.addView(statusLabel)

        scroll.addView(bar)
        addView(scroll)
    }

    private fun buildSubPanel() {
        subPanel.orientation = HORIZONTAL
        subPanel.visibility = View.GONE
        subPanel.setPadding(0, 8, 0, 4)
        addView(subPanel)
    }

    private fun toggleClipboardPanel() {
        if (subPanel.visibility == View.VISIBLE) {
            subPanel.visibility = View.GONE
            subPanel.removeAllViews()
            return
        }
        subPanel.removeAllViews()
        val items = onGetClipboardItems()
        if (items.isEmpty()) {
            val empty = TextView(context).apply {
                text = "Belum ada riwayat papan klip"
                setTextColor(palette.statusText)
                textSize = 12f
                setPadding(8, 6, 8, 6)
            }
            subPanel.addView(empty)
        } else {
            val hScroll = HorizontalScrollView(context).apply {
                isHorizontalScrollBarEnabled = false
            }
            val row = LinearLayout(context).apply { orientation = HORIZONTAL }
            for (item in items) {
                val preview = item.replace("\n", " ").take(24)
                val chip = makeChipButton(preview) {
                    onCommitText(item)
                    subPanel.visibility = View.GONE
                }
                row.addView(chip)
                row.addView(spacer(6))
            }
            hScroll.addView(row)
            subPanel.addView(hScroll)
        }
        subPanel.visibility = View.VISIBLE
    }

    private fun buildQwertyRows() {
        rowsContainer.orientation = VERTICAL
        rowsContainer.setPadding(0, 8, 0, 0)

        for (rowKeys in rows) {
            val rowLayout = LinearLayout(context).apply {
                orientation = HORIZONTAL
                gravity = Gravity.CENTER
                setPadding(0, 4, 0, 4)
            }
            for (ch in rowKeys) {
                val btn = Button(context).apply {
                    text = ch
                    tag = ch
                    textSize = 16f
                    minWidth = 0
                    minimumWidth = 0
                    setPadding(0, 22, 0, 22)
                    layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1f).apply {
                        setMargins(4, 0, 4, 0)
                    }
                    setOnClickListener {
                        val out = if (isShifted) ch.uppercase() else ch
                        onCommitText(out)
                    }
                }
                styleKey(btn, palette.keyBg, palette.keyText)
                letterButtons.add(btn)
                rowLayout.addView(btn)
            }
            rowsContainer.addView(rowLayout)
        }

        val bottomRow = LinearLayout(context).apply {
            orientation = HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, 4, 0, 0)
        }

        val shiftBtn = Button(context).apply {
            text = "⇧"
            minWidth = 0
            minimumWidth = 0
            setPadding(16, 22, 16, 22)
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1.3f).apply {
                setMargins(4, 0, 4, 0)
            }
            setOnClickListener {
                updateShiftState(onToggleShift())
            }
        }
        styleKey(shiftBtn, palette.keyBg, palette.keyText)

        val spaceBtn = Button(context).apply {
            text = "Spasi"
            minWidth = 0
            minimumWidth = 0
            setPadding(0, 22, 0, 22)
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 4.5f).apply {
                setMargins(4, 0, 4, 0)
            }
            setOnClickListener { onCommitText(" ") }
        }
        styleKey(spaceBtn, palette.keyBg, palette.keyText)

        val delBtn = Button(context).apply {
            text = "⌫"
            minWidth = 0
            minimumWidth = 0
            setPadding(16, 22, 16, 22)
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1.3f).apply {
                setMargins(4, 0, 4, 0)
            }
            setOnClickListener { onBackspace() }
        }
        styleKey(delBtn, palette.keyBg, palette.keyText)

        val enterBtn = Button(context).apply {
            text = "↵"
            minWidth = 0
            minimumWidth = 0
            setPadding(16, 22, 16, 22)
            layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT, 1.4f).apply {
                setMargins(4, 0, 4, 0)
            }
            setOnClickListener { onEnter() }
        }
        styleKey(enterBtn, palette.accentBg, Color.WHITE)

        bottomRow.addView(shiftBtn)
        bottomRow.addView(spaceBtn)
        bottomRow.addView(delBtn)
        bottomRow.addView(enterBtn)
        rowsContainer.addView(bottomRow)

        addView(rowsContainer)
    }

    private fun makeChipButton(label: String, onClick: () -> Unit): Button =
        Button(context).apply {
            text = label
            textSize = 12f
            minHeight = 0
            minimumHeight = 0
            minWidth = 0
            minimumWidth = 0
            setPadding(24, 12, 24, 12)
            styleKey(this, palette.accentBg, Color.WHITE)
            setOnClickListener { onClick() }
        }

    private fun styleKey(btn: Button, bgColor: Int, textColor: Int) {
        btn.setTextColor(textColor)
        btn.background = GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = 16f
            setColor(bgColor)
        }
    }

    private fun spacer(widthDp: Int): View = View(context).apply {
        layoutParams = LayoutParams(widthDp, 1)
    }
}
