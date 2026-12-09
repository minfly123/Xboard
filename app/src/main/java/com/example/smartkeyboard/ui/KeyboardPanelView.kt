package com.example.smartkeyboard.ui

import android.annotation.SuppressLint
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import com.example.smartkeyboard.R
import com.example.smartkeyboard.model.ClipboardEntry
import kotlinx.coroutines.delay
import java.net.URLEncoder

private enum class PanelScreen {
    KEYBOARD,
    MENU,
    AI,
    CLIPBOARD,
    GOOGLE_PANEL,
    EMOJI,
    THEME,
    INFO_LICENSE
}

private enum class KeyPage {
    LETTERS,
    SYMBOLS_1,
    SYMBOLS_2
}

private enum class ShiftMode {
    OFF,
    ONCE,
    CAPS
}

private data class PiizxGboardTheme(
    val name: String,
    val bg: Color,
    val surfaceBg: Color,
    val keyBg: Color,
    val modKeyBg: Color,
    val accentBg: Color,
    val accentText: Color,
    val textColor: Color,
    val subTextColor: Color
)

private val piizxThemes = listOf(
    PiizxGboardTheme(
        name = "Gboard Gelap",
        bg = Color(0xFF191A1D),
        surfaceBg = Color(0xFF23252A),
        keyBg = Color(0xFF32353B),
        modKeyBg = Color(0xFF26282D),
        accentBg = Color(0xFFA8C7FA),
        accentText = Color(0xFF062E6F),
        textColor = Color(0xFFECEEF1),
        subTextColor = Color(0xFF9AA0A6)
    ),
    PiizxGboardTheme(
        name = "Gboard Terang",
        bg = Color(0xFFECEFF3),
        surfaceBg = Color(0xFFE0E5EC),
        keyBg = Color(0xFFFFFFFF),
        modKeyBg = Color(0xFFD3D9E2),
        accentBg = Color(0xFF1A73E8),
        accentText = Color(0xFFFFFFFF),
        textColor = Color(0xFF1F1F1F),
        subTextColor = Color(0xFF5F6368)
    ),
    PiizxGboardTheme(
        name = "Hitam AMOLED",
        bg = Color(0xFF000000),
        surfaceBg = Color(0xFF121316),
        keyBg = Color(0xFF1E2025),
        modKeyBg = Color(0xFF14161A),
        accentBg = Color(0xFF8AB4F8),
        accentText = Color(0xFF041E49),
        textColor = Color(0xFFF1F3F4),
        subTextColor = Color(0xFF80868B)
    )
)

// ---- Data emoji berkategori (menggantikan quickEmojis lama yang cuma 24 item) ----
private data class EmojiCategory(val icon: String, val label: String, val emojis: List<String>)

private val emojiCategories = listOf(
    EmojiCategory(
        icon = "😀", label = "Senyum",
        emojis = listOf(
            "😀", "😃", "😄", "😁", "😆", "😅", "🤣", "😂", "🙂", "🙃",
            "😉", "😊", "😇", "🥰", "😍", "🤩", "😘", "😗", "😚", "😙",
            "😋", "😛", "😜", "🤪", "😝", "🤑", "🤗", "🤭", "🤫", "🤔",
            "🤐", "🤨", "😐", "😑", "😶", "😏", "😒", "🙄", "😬", "🤥",
            "😌", "😔", "😪", "🤤", "😴", "😷", "🤒", "🤕", "🤢", "🤮",
            "🤧", "🥵", "🥶", "🥴", "😵", "🤯", "🤠", "🥳", "🥸", "😎",
            "🤓", "🧐", "😕", "😟", "🙁", "☹️", "😮", "😯", "😲", "😳",
            "🥺", "😦", "😧", "😨", "😰", "😥", "😢", "😭", "😱", "😖",
            "😣", "😞", "😓", "😩", "😫", "🥱", "😤", "😡", "😠", "🤬",
            "😈", "👿", "💀", "☠️", "💩", "🤡"
        )
    ),
    EmojiCategory(
        icon = "👍", label = "Orang",
        emojis = listOf(
            "👋", "🤚", "🖐️", "✋", "🖖", "👌", "🤌", "🤏", "✌️", "🤞",
            "🤟", "🤘", "🤙", "👈", "👉", "👆", "🖕", "👇", "☝️", "👍",
            "👎", "✊", "👊", "🤛", "🤜", "👏", "🙌", "👐", "🤲", "🤝",
            "🙏", "💪", "🦾", "🦵", "🦿", "🦶", "👣", "👂", "🦻", "👃",
            "🧠", "🫀", "🫁", "🦷", "🦴", "👀", "👁️", "👅", "👄", "💋",
            "🩸", "👶", "🧒", "👦", "👧", "🧑", "👱", "👨", "👩", "🧓",
            "👴", "👵"
        )
    ),
    EmojiCategory(
        icon = "🐶", label = "Hewan",
        emojis = listOf(
            "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐨", "🐯",
            "🦁", "🐮", "🐷", "🐽", "🐸", "🐵", "🙈", "🙉", "🙊", "🐒",
            "🐔", "🐧", "🐦", "🐤", "🐣", "🐥", "🦆", "🦅", "🦉", "🦇",
            "🐺", "🐗", "🐴", "🦄", "🐝", "🐛", "🦋", "🐌", "🐞", "🐜",
            "🦟", "🕷️", "🕸️", "🐢", "🐍", "🦎", "🦖", "🦕", "🐙", "🦑",
            "🦐", "🦞", "🦀", "🐡", "🐠", "🐟", "🐬", "🐳", "🐋", "🦈",
            "🐊", "🐅", "🐆", "🦓", "🦍", "🐘", "🦛", "🦏", "🐪", "🐫",
            "🦒", "🦘", "🐃", "🐂", "🐄", "🐎", "🐖", "🐏", "🐑", "🦙",
            "🐐", "🦌", "🐕", "🐩", "🐈", "🦃", "🦚", "🦜", "🦢", "🕊️",
            "🐇", "🦨", "🦔", "🐾", "🐉", "🐲"
        )
    ),
    EmojiCategory(
        icon = "🍔", label = "Makanan",
        emojis = listOf(
            "🍏", "🍎", "🍐", "🍊", "🍋", "🍌", "🍉", "🍇", "🍓", "🫐",
            "🍈", "🍒", "🍑", "🥭", "🍍", "🥥", "🥝", "🍅", "🥑", "🥦",
            "🥬", "🥒", "🌶️", "🫑", "🌽", "🥕", "🧄", "🧅", "🥔", "🍠",
            "🥐", "🥯", "🍞", "🥖", "🥨", "🧀", "🥚", "🍳", "🧈", "🥞",
            "🧇", "🥓", "🥩", "🍗", "🍖", "🌭", "🍔", "🍟", "🍕", "🥪",
            "🌮", "🌯", "🥗", "🍝", "🍜", "🍲", "🍛", "🍣", "🍱", "🥟",
            "🦪", "🍤", "🍙", "🍚", "🍘", "🍥", "🥠", "🍢", "🍧", "🍨",
            "🍦", "🥧", "🧁", "🍰", "🎂", "🍮", "🍭", "🍬", "🍫", "🍿",
            "🍩", "🍪", "🌰", "🥜", "🍯", "🥛", "🍼", "☕", "🍵", "🧃",
            "🧋", "🍶", "🍺", "🍻", "🥂", "🍷", "🥃", "🍸", "🍹", "🧉", "🍾"
        )
    ),
    EmojiCategory(
        icon = "✈️", label = "Jalan",
        emojis = listOf(
            "🚗", "🚕", "🚙", "🚌", "🚎", "🏎️", "🚓", "🚑", "🚒", "🚐",
            "🚚", "🚛", "🚜", "🛴", "🚲", "🛵", "🏍️", "🚨", "🚔", "🚍",
            "🚘", "🚖", "🚡", "🚠", "🚃", "🚋", "🚞", "🚄", "🚅", "🚈",
            "🚂", "🚆", "🚇", "🚊", "✈️", "🛫", "🛬", "🛩️", "💺", "🚀",
            "🛸", "🚁", "⛵", "🚤", "🛥️", "🛳️", "⛴️", "🚢", "⚓", "⛽",
            "🚧", "🚦", "🚥", "🗺️", "🗽", "🗼", "🏰", "🏯", "🎡", "🎢",
            "🎠", "⛲", "🏖️", "🏝️", "🏜️", "🌋", "⛰️", "🏔️", "🗻", "🏕️",
            "⛺", "🏠", "🏡", "🏢", "🏬", "🏥", "🏦", "🏨", "🏪", "🏫",
            "💒", "⛪", "🕌", "🕍", "🕋", "⛩️"
        )
    ),
    EmojiCategory(
        icon = "⚽", label = "Aktivitas",
        emojis = listOf(
            "⚽", "🏀", "🏈", "⚾", "🥎", "🎾", "🏐", "🏉", "🥏", "🎱",
            "🪀", "🏓", "🏸", "🏒", "🏑", "🥍", "🏏", "🥅", "⛳", "🪁",
            "🏹", "🎣", "🤿", "🥊", "🥋", "🎽", "🛹", "🛷", "⛸️", "🥌",
            "🎿", "⛷️", "🏂", "🏋️", "🤼", "🤸", "⛹️", "🤺", "🤾", "🏌️",
            "🏇", "🧘", "🏄", "🏊", "🤽", "🚣", "🧗", "🚵", "🚴", "🏆",
            "🥇", "🥈", "🥉", "🏅", "🎖️", "🎗️", "🎫", "🎪", "🤹", "🎭",
            "🎨", "🎬", "🎤", "🎧", "🎼", "🎹", "🥁", "🎷", "🎺", "🎸",
            "🎻", "🎲", "♟️", "🎯", "🎳", "🎮", "🎰", "🧩"
        )
    ),
    EmojiCategory(
        icon = "💡", label = "Objek",
        emojis = listOf(
            "⌚", "📱", "💻", "⌨️", "🖥️", "🖨️", "🖱️", "🕹️", "💽", "💾",
            "💿", "📀", "📷", "📸", "📹", "🎥", "📞", "☎️", "📺", "📻",
            "🎙️", "🧭", "⏱️", "⏰", "🕰️", "⌛", "⏳", "🔋", "🔌", "💡",
            "🔦", "🕯️", "🧯", "💸", "💵", "💴", "💶", "💷", "💰", "💳",
            "💎", "⚖️", "🧰", "🔧", "🔨", "⚒️", "🛠️", "🔩", "⚙️", "🧱",
            "⛓️", "🧲", "🔫", "💣", "🔪", "🗡️", "⚔️", "🛡️", "🚬", "⚰️",
            "⚱️", "🏺", "🔮", "📿", "💈", "🔭", "🔬", "💊", "💉", "🩹",
            "🩺", "🚪", "🪞", "🪟", "🛏️", "🛋️", "🪑", "🚽", "🚿", "🛁",
            "🧴", "🧷", "🧹", "🧺", "🧻", "🧼", "🧽", "🛒"
        )
    ),
    EmojiCategory(
        icon = "❤️", label = "Simbol",
        emojis = listOf(
            "❤️", "🧡", "💛", "💚", "💙", "💜", "🖤", "🤍", "🤎", "💔",
            "❣️", "💕", "💞", "💓", "💗", "💖", "💘", "💝", "💟", "☮️",
            "✝️", "☪️", "🕉️", "☸️", "✡️", "🔯", "☯️", "🔆", "🔅", "✴️",
            "✅", "❌", "⭕", "🛑", "⛔", "📛", "🚫", "💯", "♨️", "🚷",
            "🚯", "🚳", "🚱", "🔞", "📵", "❗", "❓", "❕", "❔", "‼️",
            "⁉️", "〽️", "⚠️", "🚸", "🔱", "⚜️", "♻️", "📛", "🆗", "🆕",
            "🆒", "🆓", "🆙", "🔝", "🔙", "🔛", "🔜", "🔠", "🔡", "🔢",
            "🔣", "🔤", "🅰️", "🅱️", "🆎", "🅾️", "🌐", "💠", "Ⓜ️", "🌀",
            "💤", "♿", "🅿️"
        )
    ),
    EmojiCategory(
        icon = "🏳️", label = "Bendera",
        emojis = listOf(
            "🏁", "🚩", "🎌", "🏴", "🏳️", "🏳️‍🌈", "🇮🇩", "🇺🇸", "🇬🇧", "🇯🇵",
            "🇰🇷", "🇨🇳", "🇸🇦", "🇦🇪", "🇮🇳", "🇩🇪", "🇫🇷", "🇮🇹", "🇪🇸", "🇵🇹",
            "🇷🇺", "🇧🇷", "🇲🇽", "🇨🇦", "🇦🇺", "🇳🇿", "🇳🇱", "🇧🇪", "🇨🇭", "🇸🇪",
            "🇳🇴", "🇩🇰", "🇫🇮", "🇹🇭", "🇻🇳", "🇲🇾", "🇸🇬", "🇵🇭", "🇹🇷", "🇬🇷"
        )
    )
)

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun KeyboardPanelView(
    clipboardEntries: List<ClipboardEntry>,
    onKeyPress: (String) -> Unit,
    onBackspace: () -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
    onInsertText: (String) -> Unit,
    onTogglePinClip: (ClipboardEntry) -> Unit,
    onDeleteClip: (ClipboardEntry) -> Unit,
    onClearUnpinnedClips: () -> Unit,
    onCopyToSystemClipboard: (String) -> Unit,
    onAiPrompt: (String, String, (String) -> Unit) -> Unit,
    onOpenSettings: () -> Unit
) {
    val haptics = LocalHapticFeedback.current
    var screen by remember { mutableStateOf(PanelScreen.KEYBOARD) }
    var keyPage by remember { mutableStateOf(KeyPage.LETTERS) }
    var shiftMode by remember { mutableStateOf(ShiftMode.OFF) }
    var themeIndex by remember { mutableIntStateOf(0) }
    var continuousDelete by remember { mutableStateOf(false) }
    var emojiCategoryIndex by remember { mutableIntStateOf(0) }

    val theme = piizxThemes[themeIndex]

    LaunchedEffect(continuousDelete) {
        if (continuousDelete) {
            delay(350)
            while (continuousDelete) {
                onBackspace()
                delay(55)
            }
        }
    }

    val topRowPairs = listOf(
        "q" to "1", "w" to "2", "e" to "3", "r" to "4", "t" to "5",
        "y" to "6", "u" to "7", "i" to "8", "o" to "9", "p" to "0"
    )
    val midRow = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    val botRow = listOf("z", "x", "c", "v", "b", "n", "m")

    val sym1R1 = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
    val sym1R2 = listOf("@", "#", "Rp", "_", "&", "-", "+", "(", ")", "/")
    val sym1R3 = listOf("*", "\"", "'", ":", ";", "!", "?")

    val sym2R1 = listOf("~", "`", "|", "•", "√", "π", "÷", "×", "§", "Δ")
    val sym2R2 = listOf("£", "¢", "€", "¥", "^", "°", "=", "{", "}", "\\")
    val sym2R3 = listOf("%", "©", "®", "™", "✓", "[", "]")

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(theme.bg)
            .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(38.dp)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (screen == PanelScreen.MENU) theme.accentBg else theme.surfaceBg)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        screen = if (screen == PanelScreen.KEYBOARD) PanelScreen.MENU else PanelScreen.KEYBOARD
                    }
            ) {
                Text(
                    text = if (screen == PanelScreen.KEYBOARD) "⊞" else "←",
                    color = if (screen == PanelScreen.MENU) theme.accentText else theme.textColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (screen == PanelScreen.KEYBOARD) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { screen = PanelScreen.INFO_LICENSE }
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_xboard_logo),
                            contentDescription = "Logo Xboard",
                            modifier = Modifier
                                .size(18.dp)
                                .clip(RoundedCornerShape(5.dp))
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Xboard",
                            color = theme.textColor,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    VerticalSeparator(theme.subTextColor)
                    ToolbarQuickText("AI", theme.textColor) { screen = PanelScreen.AI }
                    VerticalSeparator(theme.subTextColor)
                    ToolbarQuickText("Klip", theme.textColor) { screen = PanelScreen.CLIPBOARD }
                    VerticalSeparator(theme.subTextColor)
                    ToolbarQuickText("Google", theme.textColor) { screen = PanelScreen.GOOGLE_PANEL }
                }
            } else {
                Text(
                    text = when (screen) {
                        PanelScreen.MENU -> "Menu Fitur Xboard"
                        PanelScreen.AI -> "Asisten AI Groq"
                        PanelScreen.CLIPBOARD -> "Papan Klip (${clipboardEntries.size})"
                        PanelScreen.GOOGLE_PANEL -> "Google Panel"
                        PanelScreen.EMOJI -> "Emoji"
                        PanelScreen.THEME -> "Tema Keyboard"
                        PanelScreen.INFO_LICENSE -> "Informasi & Hak Cipta"
                        else -> ""
                    },
                    color = theme.textColor,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 10.dp)
                )
            }

            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(if (screen == PanelScreen.INFO_LICENSE) theme.accentBg else theme.surfaceBg)
                    .clickable {
                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        screen = if (screen == PanelScreen.INFO_LICENSE) PanelScreen.KEYBOARD else PanelScreen.INFO_LICENSE
                    }
            ) {
                Text(
                    text = "!",
                    color = if (screen == PanelScreen.INFO_LICENSE) theme.accentText else theme.textColor,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        when (screen) {
            PanelScreen.KEYBOARD -> {
                when (keyPage) {
                    KeyPage.LETTERS -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            topRowPairs.forEach { (letter, digit) ->
                                val displayChar = if (shiftMode != ShiftMode.OFF) letter.uppercase() else letter
                                GboardTopLetterKey(
                                    letter = displayChar,
                                    hintDigit = digit,
                                    bgColor = theme.keyBg,
                                    textColor = theme.textColor,
                                    hintColor = theme.subTextColor,
                                    modifier = Modifier.weight(1f),
                                    onTap = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onKeyPress(displayChar)
                                        if (shiftMode == ShiftMode.ONCE) shiftMode = ShiftMode.OFF
                                    },
                                    onLongPress = {
                                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onKeyPress(digit)
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(7.dp))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            midRow.forEach { letter ->
                                val displayChar = if (shiftMode != ShiftMode.OFF) letter.uppercase() else letter
                                GboardKey(
                                    label = displayChar,
                                    bgColor = theme.keyBg,
                                    textColor = theme.textColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onKeyPress(displayChar)
                                        if (shiftMode == ShiftMode.ONCE) shiftMode = ShiftMode.OFF
                                    }
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(7.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val shiftIcon = when (shiftMode) {
                                ShiftMode.OFF -> "⇧"
                                ShiftMode.ONCE -> "⬆"
                                ShiftMode.CAPS -> "⇪"
                            }
                            GboardActionKey(
                                label = shiftIcon,
                                bgColor = if (shiftMode != ShiftMode.OFF) theme.accentBg else theme.modKeyBg,
                                textColor = if (shiftMode != ShiftMode.OFF) theme.accentText else theme.textColor,
                                modifier = Modifier.weight(1.45f),
                                onClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    shiftMode = when (shiftMode) {
                                        ShiftMode.OFF -> ShiftMode.ONCE
                                        ShiftMode.ONCE -> ShiftMode.OFF
                                        ShiftMode.CAPS -> ShiftMode.OFF
                                    }
                                },
                                onDoubleClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    shiftMode = ShiftMode.CAPS
                                }
                            )

                            botRow.forEach { letter ->
                                val displayChar = if (shiftMode != ShiftMode.OFF) letter.uppercase() else letter
                                GboardKey(
                                    label = displayChar,
                                    bgColor = theme.keyBg,
                                    textColor = theme.textColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onKeyPress(displayChar)
                                        if (shiftMode == ShiftMode.ONCE) shiftMode = ShiftMode.OFF
                                    }
                                )
                            }

                            GboardActionKey(
                                label = "⌫",
                                bgColor = theme.modKeyBg,
                                textColor = theme.textColor,
                                modifier = Modifier.weight(1.45f),
                                onClick = {
                                    continuousDelete = false
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    onBackspace()
                                },
                                onLongClick = { continuousDelete = true }
                            )
                        }
                    }

                    KeyPage.SYMBOLS_1 -> {
                        SymbolRow(sym1R1, theme.keyBg, theme.textColor) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onKeyPress(it)
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        SymbolRow(sym1R2, theme.keyBg, theme.textColor) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onKeyPress(it)
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            GboardActionKey(
                                label = "=\\<",
                                bgColor = theme.modKeyBg,
                                textColor = theme.textColor,
                                modifier = Modifier.weight(1.45f),
                                onClick = { keyPage = KeyPage.SYMBOLS_2 }
                            )
                            sym1R3.forEach { sym ->
                                GboardKey(
                                    label = sym,
                                    bgColor = theme.keyBg,
                                    textColor = theme.textColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onKeyPress(sym)
                                    }
                                )
                            }
                            GboardActionKey(
                                label = "⌫",
                                bgColor = theme.modKeyBg,
                                textColor = theme.textColor,
                                modifier = Modifier.weight(1.45f),
                                onClick = onBackspace
                            )
                        }
                    }

                    KeyPage.SYMBOLS_2 -> {
                        SymbolRow(sym2R1, theme.keyBg, theme.textColor) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onKeyPress(it)
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        SymbolRow(sym2R2, theme.keyBg, theme.textColor) {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onKeyPress(it)
                        }
                        Spacer(modifier = Modifier.height(7.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            GboardActionKey(
                                label = "?123",
                                bgColor = theme.modKeyBg,
                                textColor = theme.textColor,
                                modifier = Modifier.weight(1.45f),
                                onClick = { keyPage = KeyPage.SYMBOLS_1 }
                            )
                            sym2R3.forEach { sym ->
                                GboardKey(
                                    label = sym,
                                    bgColor = theme.keyBg,
                                    textColor = theme.textColor,
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onKeyPress(sym)
                                    }
                                )
                            }
                            GboardActionKey(
                                label = "⌫",
                                bgColor = theme.modKeyBg,
                                textColor = theme.textColor,
                                modifier = Modifier.weight(1.45f),
                                onClick = onBackspace
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(7.dp))

                // --- Baris bawah (space/enter): padding akhir ditambah + Enter sedikit
                // dipersempit supaya ada jarak napas dari tepi kanan / ikon globe sistem. ---
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(end = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GboardActionKey(
                        label = if (keyPage == KeyPage.LETTERS) "?123" else "ABC",
                        bgColor = theme.modKeyBg,
                        textColor = theme.textColor,
                        modifier = Modifier.weight(1.45f),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            keyPage = if (keyPage == KeyPage.LETTERS) KeyPage.SYMBOLS_1 else KeyPage.LETTERS
                        }
                    )

                    GboardActionKey(
                        label = ",",
                        bgColor = theme.modKeyBg,
                        textColor = theme.textColor,
                        modifier = Modifier.weight(0.95f),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onKeyPress(",")
                        }
                    )

                    GboardActionKey(
                        label = "☺",
                        bgColor = theme.modKeyBg,
                        textColor = theme.textColor,
                        modifier = Modifier.weight(1.05f),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            screen = PanelScreen.EMOJI
                        }
                    )

                    GboardKey(
                        label = "Indonesia",
                        fontSize = 13,
                        bgColor = theme.keyBg,
                        textColor = theme.subTextColor,
                        modifier = Modifier.weight(3.8f),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onSpace()
                        }
                    )

                    GboardActionKey(
                        label = ".",
                        bgColor = theme.modKeyBg,
                        textColor = theme.textColor,
                        modifier = Modifier.weight(0.95f),
                        onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            onKeyPress(".")
                        }
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1.4f)
                            .height(45.dp)
                            .clip(CircleShape)
                            .background(theme.accentBg)
                            .clickable {
                                haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                onEnter()
                            }
                    ) {
                        Text(
                            text = "↵",
                            color = theme.accentText,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Spacer tambahan: ruang kosong yang disediakan di ujung kanan
                    // supaya tidak "berdempet" dengan tombol globe/ganti-bahasa sistem.
                    Spacer(modifier = Modifier.width(8.dp))
                }
            }

            PanelScreen.MENU -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                        .background(theme.surfaceBg, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FeatureMenuButton(
                            icon = "✦",
                            title = "AI Groq",
                            desc = "Tulis, koreksi & balas",
                            bg = theme.keyBg,
                            textColor = theme.textColor,
                            subColor = theme.subTextColor,
                            modifier = Modifier.weight(1f),
                            onClick = { screen = PanelScreen.AI }
                        )
                        FeatureMenuButton(
                            icon = "📋",
                            title = "Papan Klip",
                            desc = "${clipboardEntries.size} tersimpan • Pin",
                            bg = theme.keyBg,
                            textColor = theme.textColor,
                            subColor = theme.subTextColor,
                            modifier = Modifier.weight(1f),
                            onClick = { screen = PanelScreen.CLIPBOARD }
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FeatureMenuButton(
                            icon = "G",
                            title = "Google Panel",
                            desc = "Cari cepat di keyboard",
                            bg = theme.keyBg,
                            textColor = theme.textColor,
                            subColor = theme.subTextColor,
                            modifier = Modifier.weight(1f),
                            onClick = { screen = PanelScreen.GOOGLE_PANEL }
                        )
                        FeatureMenuButton(
                            icon = "🎨",
                            title = "Tema & Setelan",
                            desc = theme.name,
                            bg = theme.keyBg,
                            textColor = theme.textColor,
                            subColor = theme.subTextColor,
                            modifier = Modifier.weight(1f),
                            onClick = { screen = PanelScreen.THEME }
                        )
                    }
                }
            }

            PanelScreen.INFO_LICENSE -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(225.dp)
                        .background(theme.surfaceBg, RoundedCornerShape(14.dp))
                        .padding(14.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_xboard_logo),
                                contentDescription = "Logo Xboard",
                                modifier = Modifier
                                    .size(24.dp)
                                    .clip(RoundedCornerShape(6.dp))
                            )
                            Text(
                                text = "Xboard • v1.0",
                                color = theme.textColor,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        HorizontalDivider(color = theme.keyBg)
                        Text(
                            text = "Xboard merupakan perangkat lunak berbayar dan dibuat secara eksklusif oleh Piizx.",
                            color = theme.textColor,
                            fontSize = 12.sp,
                            lineHeight = 17.sp
                        )
                        Text(
                            text = "PERINGATAN HAK CIPTA:\nDilarang keras memperjualbelikan kembali, menggandakan, memodifikasi untuk dijual, atau mendistribusikan ulang Xboard dalam bentuk apa pun tanpa izin resmi dari Piizx.",
                            color = Color(0xFFFCA5A5),
                            fontSize = 11.5.sp,
                            lineHeight = 16.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        OutlinedButton(onClick = onOpenSettings) {
                            Text("Buka Setelan API", color = theme.textColor, fontSize = 12.sp)
                        }
                        Button(
                            colors = ButtonDefaults.buttonColors(containerColor = theme.accentBg),
                            onClick = { screen = PanelScreen.KEYBOARD }
                        ) {
                            Text("Mengerti", color = theme.accentText, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            PanelScreen.CLIPBOARD -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .background(theme.surfaceBg, RoundedCornerShape(14.dp))
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Ketuk untuk tempel • Pin agar tidak terhapus",
                            color = theme.subTextColor,
                            fontSize = 11.sp
                        )
                        if (clipboardEntries.any { !it.isPinned }) {
                            TextButton(onClick = onClearUnpinnedClips) {
                                Text("Bersihkan", color = Color(0xFFF87171), fontSize = 11.sp)
                            }
                        }
                    }

                    if (clipboardEntries.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Belum ada teks yang disalin.",
                                color = theme.subTextColor,
                                fontSize = 13.sp
                            )
                        }
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(
                                items = clipboardEntries,
                                key = { entry -> entry.text }
                            ) { entry ->
                                Surface(
                                    color = theme.keyBg,
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onInsertText(entry.text)
                                            screen = PanelScreen.KEYBOARD
                                        }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (entry.isPinned) "📌 ${entry.text}" else entry.text,
                                            color = theme.textColor,
                                            fontSize = 12.sp,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (entry.isPinned) "Lepas" else "Pin",
                                            color = theme.accentBg,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            modifier = Modifier
                                                .clickable { onTogglePinClip(entry) }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                        Text(
                                            text = "Salin",
                                            color = theme.subTextColor,
                                            fontSize = 11.sp,
                                            modifier = Modifier
                                                .clickable { onCopyToSystemClipboard(entry.text) }
                                                .padding(horizontal = 4.dp, vertical = 4.dp)
                                        )
                                        Text(
                                            text = "✕",
                                            color = Color(0xFFF87171),
                                            fontSize = 12.sp,
                                            modifier = Modifier
                                                .clickable { onDeleteClip(entry) }
                                                .padding(horizontal = 6.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            PanelScreen.AI -> {
                var prompt by remember { mutableStateOf("") }
                var selectedModel by remember { mutableStateOf("openai/gpt-oss-20b") }
                var resultText by remember { mutableStateOf("") }
                var isLoading by remember { mutableStateOf(false) }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(theme.surfaceBg, RoundedCornerShape(14.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        listOf("openai/gpt-oss-20b", "openai/gpt-oss-120b").forEach { m ->
                            val isSelected = selectedModel == m
                            Box(
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(if (isSelected) theme.accentBg else theme.keyBg)
                                    .clickable { selectedModel = m }
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            ) {
                                Text(
                                    text = m.substringAfterLast("/"),
                                    color = if (isSelected) theme.accentText else theme.textColor,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                        Spacer(modifier = Modifier.weight(1f))
                        Text(
                            text = "Hapus",
                            color = Color(0xFFF87171),
                            fontSize = 10.sp,
                            modifier = Modifier
                                .clickable { prompt = ""; resultText = "" }
                                .padding(horizontal = 4.dp)
                        )
                    }

                    Surface(
                        color = theme.keyBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (prompt.isEmpty()) "Ketik perintah AI pakai papan tombol di bawah..." else prompt,
                            color = if (prompt.isEmpty()) theme.subTextColor else theme.textColor,
                            fontSize = 12.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        listOf("Rapikan bahasa", "Terjemahkan ID", "Ringkas").forEach { preset ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(theme.modKeyBg)
                                    .clickable { prompt = preset }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(preset, color = theme.textColor, fontSize = 10.sp)
                            }
                        }
                    }

                    if (resultText.isNotBlank()) {
                        Surface(
                            color = theme.bg,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = resultText,
                                    color = theme.textColor,
                                    fontSize = 11.5.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                if (!isLoading) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Button(
                                        onClick = {
                                            onInsertText(resultText)
                                            screen = PanelScreen.KEYBOARD
                                        }
                                    ) {
                                        Text("Sisipkan", fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }

                    MiniPanelKeyboard(
                        theme = theme,
                        actionLabel = if (isLoading) "..." else "Kirim AI",
                        onChar = { prompt += it },
                        onSpace = { prompt += " " },
                        onBackspace = { if (prompt.isNotEmpty()) prompt = prompt.dropLast(1) },
                        onAction = {
                            if (!isLoading && prompt.isNotBlank()) {
                                isLoading = true
                                resultText = "Menghubungi Groq AI..."
                                onAiPrompt(prompt, selectedModel) { reply ->
                                    resultText = reply
                                    isLoading = false
                                }
                            }
                        }
                    )
                }
            }

            PanelScreen.GOOGLE_PANEL -> {
                var query by remember { mutableStateOf("") }
                var targetUrl by remember { mutableStateOf("https://www.google.com") }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(theme.surfaceBg, RoundedCornerShape(14.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = theme.keyBg,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (query.isEmpty()) "Ketik kata kunci Google pakai tombol di bawah..." else "Cari: $query",
                            color = if (query.isEmpty()) theme.subTextColor else theme.textColor,
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                        )
                    }

                    // Panel Google diperbesar (145.dp -> 260.dp) supaya lebih nyaman dibaca.
                    // Ini murni ukuran di dalam window keyboard sendiri, tidak perlu
                    // AccessibilityService maupun izin overlay apa pun.
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color.White)
                    ) {
                        GoogleMiniWebView(
                            url = targetUrl,
                            onShareUrlToInput = { url ->
                                onInsertText(url)
                                screen = PanelScreen.KEYBOARD
                            }
                        )
                    }

                    MiniPanelKeyboard(
                        theme = theme,
                        actionLabel = "Cari",
                        onChar = { query += it },
                        onSpace = { query += " " },
                        onBackspace = { if (query.isNotEmpty()) query = query.dropLast(1) },
                        onAction = {
                            val q = query.trim()
                            if (q.isNotEmpty()) {
                                targetUrl = "https://www.google.com/search?q=${URLEncoder.encode(q, "UTF-8")}"
                            }
                        }
                    )
                }
            }

            PanelScreen.EMOJI -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(240.dp)
                        .background(theme.surfaceBg, RoundedCornerShape(14.dp))
                        .padding(8.dp)
                ) {
                    // Tab kategori emoji (menggantikan daftar datar quickEmojis lama)
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        items(emojiCategories.indices.toList()) { idx ->
                            val active = idx == emojiCategoryIndex
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (active) theme.accentBg else theme.keyBg)
                                    .clickable { emojiCategoryIndex = idx }
                            ) {
                                Text(text = emojiCategories[idx].icon, fontSize = 16.sp)
                            }
                        }
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(8),
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(emojiCategories[emojiCategoryIndex].emojis) { emoji ->
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .height(38.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable {
                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                        onKeyPress(emoji)
                                    }
                            ) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        TextButton(onClick = { screen = PanelScreen.KEYBOARD }) {
                            Text("ABC", color = theme.textColor, fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = onBackspace) {
                            Text("⌫ Hapus", color = theme.textColor)
                        }
                    }
                }
            }

            PanelScreen.THEME -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(216.dp)
                        .background(theme.surfaceBg, RoundedCornerShape(14.dp))
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    piizxThemes.forEachIndexed { idx, item ->
                        val active = idx == themeIndex
                        Surface(
                            color = if (active) theme.accentBg else theme.keyBg,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { themeIndex = idx }
                        ) {
                            Text(
                                text = if (active) "✓ ${item.name}" else item.name,
                                color = if (active) theme.accentText else theme.textColor,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(11.dp)
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Buka Pengaturan Groq API Key", color = theme.textColor, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MiniPanelKeyboard(
    theme: PiizxGboardTheme,
    actionLabel: String,
    onChar: (String) -> Unit,
    onSpace: () -> Unit,
    onBackspace: () -> Unit,
    onAction: () -> Unit
) {
    val r1 = listOf("q", "w", "e", "r", "t", "y", "u", "i", "o", "p")
    val r2 = listOf("a", "s", "d", "f", "g", "h", "j", "k", "l")
    val r3 = listOf("z", "x", "c", "v", "b", "n", "m")

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            r1.forEach { k ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(theme.keyBg)
                        .clickable { onChar(k) }
                ) {
                    Text(k, color = theme.textColor, fontSize = 14.sp)
                }
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            r2.forEach { k ->
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .weight(1f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(theme.keyBg)
                        .clickable { onChar(k) }
                ) {
                    Text(k, color = theme.textColor, fontSize = 14.sp)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1.2f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(theme.modKeyBg)
                    .clickable(onClick = onBackspace)
            ) {
                Text("⌫", color = theme.textColor, fontSize = 13.sp)
            }
            Row(
                modifier = Modifier.weight(4.5f),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                r3.forEach { k ->
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(34.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(theme.keyBg)
                            .clickable { onChar(k) }
                    ) {
                        Text(k, color = theme.textColor, fontSize = 13.sp)
                    }
                }
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1.6f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(theme.keyBg)
                    .clickable(onClick = onSpace)
            ) {
                Text("Spasi", color = theme.subTextColor, fontSize = 11.sp)
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .weight(1.7f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(theme.accentBg)
                    .clickable(onClick = onAction)
            ) {
                Text(
                    text = actionLabel,
                    color = theme.accentText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun GoogleMiniWebView(
    url: String,
    onShareUrlToInput: (String) -> Unit
) {
    var currentLoadedUrl by remember { mutableStateOf(url) }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { context ->
                WebView(context).apply {
                    settings.javaScriptEnabled = true
                    settings.domStorageEnabled = true
                    webViewClient = object : WebViewClient() {
                        override fun onPageFinished(view: WebView?, loadedUrl: String?) {
                            if (loadedUrl != null) currentLoadedUrl = loadedUrl
                        }
                    }
                    loadUrl(url)
                }
            },
            update = { webView ->
                if (webView.url != url) {
                    webView.loadUrl(url)
                }
            }
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp)
                .clip(CircleShape)
                .background(Color(0xDD1A73E8))
                .clickable { onShareUrlToInput(currentLoadedUrl) }
                .padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Text("Tempel Link", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ToolbarQuickText(
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Text(
        text = label,
        color = color.copy(alpha = 0.85f),
        fontSize = 13.sp,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 4.dp)
    )
}

@Composable
private fun VerticalSeparator(color: Color) {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(14.dp)
            .background(color.copy(alpha = 0.35f))
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GboardTopLetterKey(
    letter: String,
    hintDigit: String,
    bgColor: Color,
    textColor: Color,
    hintColor: Color,
    modifier: Modifier = Modifier,
    onTap: () -> Unit,
    onLongPress: () -> Unit
) {
    Box(
        modifier = modifier
            .height(45.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bgColor)
            .combinedClickable(
                onClick = onTap,
                onLongClick = onLongPress
            )
            .padding(horizontal = 3.dp, vertical = 2.dp)
    ) {
        Text(
            text = hintDigit,
            color = hintColor,
            fontSize = 9.sp,
            modifier = Modifier.align(Alignment.TopEnd)
        )
        Text(
            text = letter,
            color = textColor,
            fontSize = 19.sp,
            fontWeight = FontWeight.Normal,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun GboardKey(
    label: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    fontSize: Int = 19,
    onClick: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(45.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bgColor)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = fontSize.sp,
            fontWeight = FontWeight.Normal,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GboardActionKey(
    label: String,
    bgColor: Color,
    textColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onDoubleClick: (() -> Unit)? = null,
    onLongClick: (() -> Unit)? = null
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .height(45.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(bgColor)
            .combinedClickable(
                onClick = onClick,
                onDoubleClick = onDoubleClick,
                onLongClick = onLongClick
            )
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun SymbolRow(
    symbols: List<String>,
    keyBg: Color,
    textColor: Color,
    onKeyClick: (String) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        symbols.forEach { sym ->
            GboardKey(
                label = sym,
                bgColor = keyBg,
                textColor = textColor,
                modifier = Modifier.weight(1f),
                onClick = { onKeyClick(sym) }
            )
        }
    }
}

@Composable
private fun FeatureMenuButton(
    icon: String,
    title: String,
    desc: String,
    bg: Color,
    textColor: Color,
    subColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = "$icon  $title", color = textColor, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = desc,
                color = subColor,
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
