package com.memovault.app

import kotlin.math.pow

import android.os.Bundle
import android.os.Build
import android.os.Environment
import android.provider.Settings
import android.content.Intent
import android.content.Context
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import android.app.Activity
import android.graphics.BitmapFactory
import androidx.compose.foundation.Canvas
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.key
import androidx.compose.runtime.SideEffect
import androidx.core.view.WindowCompat
import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.compositeOver
import io.github.rosemoe.sora.widget.CodeEditor
import io.github.rosemoe.sora.text.Content
import io.github.rosemoe.sora.widget.SelectionMovement
import io.github.rosemoe.sora.event.ContentChangeEvent

import io.github.rosemoe.sora.event.PublishSearchResultEvent
import io.github.rosemoe.sora.event.SelectionChangeEvent
import io.github.rosemoe.sora.event.ScrollEvent
import io.github.rosemoe.sora.widget.EditorSearcher
import io.github.rosemoe.sora.widget.schemes.EditorColorScheme
import android.content.SharedPreferences
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.rounded.StickyNote2
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Slider
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.draw.blur
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.withLock
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.io.File

class MainActivity : ComponentActivity() {
    private var launchIntentState by mutableStateOf<Intent?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        launchIntentState = intent
        val notesRoot = File(filesDir, "MemoVault/Notes").apply { mkdirs() }
        val startupThemePrefs = getSharedPreferences("document_themes", MODE_PRIVATE)
        cleanupOrphanedThemeImages(File(filesDir, "themes"), startupThemePrefs.all.values)
        setContent {
            val launchIntent = launchIntentState
            val themePrefs = remember { getSharedPreferences("document_themes", MODE_PRIVATE) }
            var darkTheme by remember { mutableStateOf(themePrefs.getBoolean("setting_dark_theme", false)) }
            val lightColors = lightColorScheme(
                primary = Color(0xFF626B73), secondary = Color(0xFF687780),
                background = Color(0xFFF5F6F7), surface = Color(0xFFFFFFFF),
                surfaceVariant = Color(0xFFEBEEF0), primaryContainer = Color(0xFFE1E6E9)
            )
            val darkColors = darkColorScheme(
                primary = Color(0xFFC2CBD1), secondary = Color(0xFFAAB7BE),
                background = Color(0xFF15191D), surface = Color(0xFF20262B),
                surfaceVariant = Color(0xFF2B3238), primaryContainer = Color(0xFF384148)
            )
            MaterialTheme(colorScheme = if (darkTheme) darkColors else lightColors) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MemoVaultApp(
                        notesRoot, darkTheme,
                        { darkTheme = it; themePrefs.edit().putBoolean("setting_dark_theme", it).apply() },
                        themePrefs, resolveIncomingDocumentUri(launchIntent), launchIntent?.flags ?: 0
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        launchIntentState = intent
    }
}

private fun resolveIncomingDocumentUri(intent: Intent?): Uri? {
    if (intent == null) return null
    intent.data?.let { return it }
    val streamUri = if (Build.VERSION.SDK_INT >= 33) {
        intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
    } else {
        @Suppress("DEPRECATION")
        intent.getParcelableExtra(Intent.EXTRA_STREAM) as? Uri
    }
    streamUri?.let { return it }
    val clip = intent.clipData
    if (clip != null && clip.itemCount > 0) {
        clip.getItemAt(0).uri?.let { return it }
    }
    return null
}

private val File.uri: Uri get() = Uri.fromFile(this)
private fun File.findFile(name: String): File? = File(this, name).takeIf { it.exists() }

private data class OpenDocument(
    var file: File,
    var title: String,
    val savedText: androidx.compose.runtime.MutableState<String>,
    val textState: androidx.compose.runtime.MutableState<String>,
    val savedState: androidx.compose.runtime.MutableState<Boolean>,
    val editorTheme: androidx.compose.runtime.MutableState<String>,
    var encoding: TextEncoding = TextEncoding(Charsets.UTF_8, byteArrayOf()),
    val isExternal: Boolean = false,
    var externalUri: Uri? = null,
    val externalCanWrite: Boolean = true,
    var returnExternalFolder: File? = null,
    var editor: CodeEditor? = null,
    var scrollX: Int = 0,
    var scrollY: Int = 0,
    var requestInputOnNextEdit: Boolean = false,
    val editorRevision: androidx.compose.runtime.MutableState<Int> = mutableStateOf(0),
    val saveMutex: kotlinx.coroutines.sync.Mutex = kotlinx.coroutines.sync.Mutex(),
    val searchResultCount: androidx.compose.runtime.MutableState<Int> = mutableStateOf(0),
    var pendingSearchJump: Boolean = false
) {
    // Retain the Sora document model while its AndroidView is temporarily detached.
    var content: Content? = null
    var isClosed: Boolean = false
    val editingState = mutableStateOf(false)
    var savedEncoding: TextEncoding = encoding
    var externalContentHash: String? = null
    var selectionAnchorLine: Int? = null
    var selectionAnchorColumn: Int? = null
    var selectionLeftLine: Int? = null
    var selectionLeftColumn: Int? = null
    var selectionRightLine: Int? = null
    var selectionRightColumn: Int? = null
}

internal class MemoVaultCodeEditor(context: Context) : CodeEditor(context) {
    private val activeInputConnections = mutableSetOf<InputConnection>()
    private var windowHadFocus = false

    override fun onCreateInputConnection(outAttrs: EditorInfo): InputConnection? {
        return super.onCreateInputConnection(outAttrs)?.also(activeInputConnections::add)
    }

    override fun onWindowFocusChanged(hasWindowFocus: Boolean) {
        super.onWindowFocusChanged(hasWindowFocus)
        val regainedWindowFocus = hasWindowFocus && !windowHadFocus
        windowHadFocus = hasWindowFocus
        if (regainedWindowFocus && hasFocus() && isEditable) {
            // Rebind the IME to the existing editor after returning from another app.
            // Restarting the connection does not request that the keyboard be shown.
            post {
                if (isAttachedToWindow && this.hasWindowFocus() && hasFocus() && isEditable) {
                    restartInput()
                }
            }
        }
    }

    fun captureSelectionAnchor(): Pair<Int, Int>? = selectionAnchor?.let { it.line to it.column }

    fun restoreSelectionAnchor(line: Int, column: Int) {
        val currentText = text
        val safeLine = line.coerceIn(0, currentText.lineCount - 1)
        val safeColumn = column.coerceIn(0, currentText.getColumnCount(safeLine))
        selectionAnchor = currentText.getIndexer().getCharPosition(safeLine, safeColumn)
    }

    fun prepareForDetach() {
        val wasFocused = hasFocus()
        val wasComposing = hasComposingText()
        if (wasComposing) {
            activeInputConnections.lastOrNull()?.let { connection ->
                runCatching { connection.finishComposingText() }
            }
        }
        // Old IME connections must not be able to mutate this document after it is detached.
        setEditable(false)
        activeInputConnections.toList().forEach { connection ->
            runCatching { connection.closeConnection() }
        }
        activeInputConnections.clear()
        clearFocus()
        if (wasFocused || wasComposing) {
            val inputMethodManager = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            windowToken?.let { token -> inputMethodManager?.hideSoftInputFromWindow(token, 0) }
        }
    }
}

private fun restoreEditorViewport(editor: CodeEditor, scrollX: Int, scrollY: Int) {
    editor.post {
        if (!editor.isAttachedToWindow) return@post
        val targetX = scrollX.coerceIn(0, editor.getScrollMaxX())
        val targetY = scrollY.coerceIn(0, editor.getScrollMaxY())
        val editorScroller = editor.scroller
        editorScroller.forceFinished(true)
        editorScroller.startScroll(targetX, targetY, 0, 0, 0)
        editorScroller.abortAnimation()
        editor.invalidate()
    }
}

private fun memoVaultEditorColorScheme(foreground: Color, accent: Color): EditorColorScheme {
    return EditorColorScheme().apply {
        setColor(EditorColorScheme.WHOLE_BACKGROUND, android.graphics.Color.TRANSPARENT)
        setColor(EditorColorScheme.TEXT_NORMAL, foreground.toArgb())
        setColor(EditorColorScheme.LINE_NUMBER_BACKGROUND, android.graphics.Color.TRANSPARENT)
        setColor(EditorColorScheme.LINE_NUMBER, foreground.copy(alpha = 0.55f).toArgb())
        setColor(EditorColorScheme.LINE_NUMBER_CURRENT, accent.toArgb())
        setColor(EditorColorScheme.CURRENT_LINE, accent.copy(alpha = 0.07f).toArgb())
        setColor(EditorColorScheme.MATCHED_TEXT_BACKGROUND, android.graphics.Color.argb(58, 235, 35, 55))
        setColor(EditorColorScheme.MATCHED_TEXT_BORDER, android.graphics.Color.rgb(220, 30, 50))
        setColor(EditorColorScheme.SELECTED_TEXT_BACKGROUND, accent.copy(alpha = 0.28f).toArgb())
        // Hide Sora's IME-composing underline without disabling Vietnamese IME composition.
        setColor(EditorColorScheme.UNDERLINE, android.graphics.Color.TRANSPARENT)
    }
}

private data class EditorUiConfig(
    val editable: Boolean,
    val fontSize: Int,
    val fontFamily: String,
    val lineNumbers: Boolean,
    val colorScheme: EditorColorScheme
)

private enum class CreateMode { FILE, FOLDER }
private enum class FileAction { RENAME }

private data class AppSettingsSnapshot(val darkTheme: Boolean, val appTheme: String, val defaultMemoIcon: String, val defaultFolderIcon: String)
private data class EditorSettingsSnapshot(
    val document: OpenDocument?,
    val lineNumbers: Boolean,
    val fontSize: Int,
    val fontFamily: String,
    val editorTheme: String?,
    val savedThemes: List<String>
)
internal fun normalizeAppTheme(savedTheme: String?): String {
    val value = savedTheme ?: "Lavender"
    if (Regex("Custom:#[0-9A-Fa-f]{6}").matches(value)) return value
    val legacyAliases = mapOf(
        "SoftRose" to "Rose", "Rosewood" to "Rose", "Pink" to "Rose",
        "Blush" to "Rose", "Raspberry" to "Rose", "Fuchsia" to "Rose",
        "Mulberry" to "Plum", "Berry" to "Plum", "Orchid" to "Lilac",
        "Mauve" to "Lilac", "Sky" to "Periwinkle",
        "Sunset" to "Terracotta", "Copper" to "Terracotta",
        "Orange" to "Terracotta", "Vermilion" to "Terracotta",
        "Mahogany" to "Terracotta", "Ochre" to "Honey", "Bronze" to "Sand",
        "DeepOcean" to "Ocean", "OceanDeep" to "Ocean", "Steel" to "Ocean",
        "SteelBlue" to "Ocean", "Charcoal" to "Ocean", "Graphite" to "Ocean",
        "Gray" to "Ocean", "Slate" to "Ocean",
        "Yellow" to "Honey", "Citron" to "Lime", "Citrus" to "Lime",
        "Red" to "Terracotta", "Ruby" to "Terracotta", "Wine" to "Terracotta", "Garnet" to "Terracotta",
        "Green" to "Moss", "Emerald" to "Pine", "Jade" to "Pine",
        "Forest" to "Pine", "Evergreen" to "Pine", "Spring" to "Lime",
        "Teal" to "Moss", "Sage" to "Olive",
        "Blue" to "Azure", "Navy" to "Sapphire", "Cobalt" to "Sapphire",
        "Indigo" to "Sapphire", "RoyalBlue" to "Azure",
        "Brown" to "Sand", "Sandstone" to "Sand", "Taupe" to "Sand",
        "Mocha" to "Sand", "Cocoa" to "Sand",
        "Cloud" to "IceBlue", "Silver" to "IceBlue", "Mint" to "IceBlue",
        "Aqua" to "Turquoise", "Lagoon" to "Turquoise",
        "Iris" to "Violet", "Amethyst" to "Violet",
        "Apricot" to "Coral", "PaleGold" to "Champagne"
    )
    val normalized = legacyAliases[value] ?: value
    return normalized.takeIf { name -> appThemePalette.any { it.first == name } } ?: "Lavender"
}

internal val appThemePalette = listOf(
    "Lavender" to Color(0xFF8067B7),
    "Turquoise" to Color(0xFF62D0D0),
    "Moss" to Color(0xFF5F7F39),
    "Ocean" to Color(0xFF396A7F),
    "Champagne" to Color(0xFFC9BC87),
    "Rose" to Color(0xFFC987AF),
    "Pine" to Color(0xFF328671),
    "Periwinkle" to Color(0xFF799FD7),
    "Coral" to Color(0xFFC99187),
    "Lime" to Color(0xFF90C86A),
    "Sapphire" to Color(0xFF324F86),
    "Plum" to Color(0xFF7F395C),
    "IceBlue" to Color(0xFF87B5C9),
    "Azure" to Color(0xFF4377C7),
    "Violet" to Color(0xFF55397F),
    "Terracotta" to Color(0xFFA45C3D),
    "Honey" to Color(0xFFC8C36A),
    "Sand" to Color(0xFFB38E56),
    "Olive" to Color(0xFFACC987),
    "Lilac" to Color(0xFFB287C9),
)

internal val fileThemePresets = listOf(
    "Default", "Paper", "Mint", "Lavender", "Ocean", "Rose", "Sage", "Mocha",
    "Midnight", "Peach", "Plum", "Aqua", "Lemon", "Gray", "Blue", "Red",
    "Blossom", "Lagoon"
)

internal enum class SortMode { NAME, MODIFIED, SIZE }

internal fun compareVietnameseNames(first: String, second: String): Int {
    val locale = java.util.Locale("vi", "VN")
    return java.text.Collator.getInstance(locale).compare(first.lowercase(locale), second.lowercase(locale))
}

internal fun <T> sortBrowserEntries(
    entries: List<T>,
    mode: SortMode,
    descending: Boolean,
    isDirectory: (T) -> Boolean,
    name: (T) -> String,
    lastModified: (T) -> Long,
    size: (T) -> Long,
    isPinned: (T) -> Boolean
): List<T> {
    val sorted = when (mode) {
        SortMode.NAME -> entries.sortedWith(Comparator { first, second ->
            val typeOrder = (!isDirectory(first)).compareTo(!isDirectory(second))
            if (typeOrder != 0) typeOrder else compareVietnameseNames(name(first), name(second))
        })
        SortMode.MODIFIED -> entries.sortedByDescending(lastModified)
        SortMode.SIZE -> entries.sortedByDescending(size)
    }
    return (if (descending) sorted.reversed() else sorted)
        .sortedByDescending { !isDirectory(it) && isPinned(it) }
}


internal fun <T> areAllEntriesSelected(selected: Collection<T>, entries: Collection<T>): Boolean =
    entries.isNotEmpty() && selected.size == entries.size && selected.toSet() == entries.toSet()

internal fun isSupportedSharedText(displayName: String, mimeType: String?): Boolean =
    displayName.endsWith(".txt", ignoreCase = true) || mimeType.equals("text/plain", ignoreCase = true)

internal enum class BrowserEntryAction { SELECT, OPEN_FOLDER, OPEN_FILE }

internal fun resolveMemoTileIcon(isMemo: Boolean, customIcon: String?): String? =
    if (isMemo) customIcon?.takeIf { it.isNotBlank() } else null

internal fun resolveBrowserEntryAction(isDirectory: Boolean, selectionMode: Boolean, allowDirectorySelection: Boolean): BrowserEntryAction = when {
    selectionMode && (!isDirectory || allowDirectorySelection) -> BrowserEntryAction.SELECT
    isDirectory -> BrowserEntryAction.OPEN_FOLDER
    else -> BrowserEntryAction.OPEN_FILE
}

internal fun resolveExternalBrowserEntryAction(isDirectory: Boolean, selectionMode: Boolean): BrowserEntryAction =
    resolveBrowserEntryAction(isDirectory, selectionMode, allowDirectorySelection = true)

internal fun nextSortDirectionLabel(mode: SortMode, sortReversed: Boolean): String {
    val nextOrderIsDescending = when (mode) {
        SortMode.NAME -> !sortReversed
        SortMode.MODIFIED, SortMode.SIZE -> sortReversed
    }
    return if (nextOrderIsDescending) "Giảm dần" else "Tăng dần"
}


private fun themeAccent(theme: String, fallback: Color = Color(0xFF59636D)): Color {
    val parts = theme.split("|")
    if (parts.firstOrNull() == "Custom") {
        return runCatching { Color(android.graphics.Color.parseColor(parts.getOrNull(1) ?: "")) }.getOrDefault(fallback)
    }
    if (parts.firstOrNull() == "Photo") {
        return runCatching { Color(android.graphics.Color.parseColor(parts.getOrNull(7) ?: parts.getOrNull(2) ?: "")) }.getOrDefault(fallback)
    }
    return when (parts.firstOrNull()) {
        "Default" -> fallback
        "Paper" -> Color(0xFFB58A46)
        "Mint", "Emerald" -> Color(0xFF34856A)
        "Lavender" -> Color(0xFF8067B7)
        "Red" -> Color(0xFFC4514D)
        "Night", "Midnight" -> Color(0xFF7186B8)
        "Ocean" -> Color(0xFF267DAB)
        "Rose" -> Color(0xFFC76D85)
        "Sage" -> Color(0xFF6D8B68)
        "Mocha" -> Color(0xFF9A6F4E)
        "Cloud" -> Color(0xFF687783)
        "Sky" -> Color(0xFF4F83B2)
        "Peach" -> Color(0xFFC77D58)
        "Plum" -> Color(0xFF916A91)
        "Cocoa" -> Color(0xFF92715D)
        "Aqua" -> Color(0xFF438D89)
        "Slate" -> Color(0xFF627789)
        "Lemon" -> Color(0xFF9A843E)
        "Yellow" -> Color(0xFFB38B16)
        "Blue" -> Color(0xFF477BBE)
        "Gray" -> Color(0xFF59636D)
        "Blossom" -> Color(0xFFBC6F8F)
        "Lagoon" -> Color(0xFF3E8F8A)
        "Citrine" -> Color(0xFFB8942E)
        "Carbon" -> Color(0xFF59636D)
        else -> fallback
    }
}

private fun themeTileColors(theme: String, fallback: Color): Pair<Color, Color> {
    val parts = theme.split("|")
    if (parts.firstOrNull() == "Custom") {
        val dark = runCatching { Color(android.graphics.Color.parseColor(parts.getOrNull(1) ?: "")) }.getOrDefault(fallback)
        val light = runCatching { Color(android.graphics.Color.parseColor(parts.getOrNull(2) ?: "")) }.getOrDefault(fallback.copy(alpha = 0.14f).compositeOver(Color.White))
        return dark to light
    }
    if (parts.firstOrNull() == "Photo") {
        val accent = runCatching { Color(android.graphics.Color.parseColor(parts.getOrNull(7) ?: parts.getOrNull(2) ?: "")) }.getOrDefault(fallback)
        val background = runCatching { Color(android.graphics.Color.parseColor(parts.getOrNull(8) ?: "")) }.getOrDefault(fallback.copy(alpha = 0.14f).compositeOver(Color.White))
        return accent to background
    }
    if (parts.firstOrNull() == "Default") {
        return fallback to fallback.copy(alpha = 0.14f).compositeOver(Color.White)
    }
    val base = themeAccent(theme, fallback)
    return base.copy(alpha = 0.78f).compositeOver(Color.Black) to base.copy(alpha = 0.14f).compositeOver(Color.White)
}
private fun relativeLuminance(color: Color): Float {
    fun linear(channel: Float): Float = if (channel <= 0.04045f) channel / 12.92f else ((channel + 0.055f) / 1.055f).toDouble().pow(2.4).toFloat()
    return 0.2126f * linear(color.red) + 0.7152f * linear(color.green) + 0.0722f * linear(color.blue)
}
private fun contrastRatio(first: Color, second: Color): Float {
    val l1 = relativeLuminance(first)
    val l2 = relativeLuminance(second)
    return (maxOf(l1, l2) + 0.05f) / (minOf(l1, l2) + 0.05f)
}
private fun customMemoTextColor(background: Color): Color {
    // Dark backgrounds use white text, independent of the background hue.
    if (contrastRatio(Color.White, background) >= 4.5f) return Color.White

    // For lighter backgrounds, retain the background hue and deepen it
    // until the text reaches readable contrast.
    val hsl = colorToHsl(background)
    val saturation = if (hsl.s < 0.08f) hsl.s else hsl.s.coerceIn(0.28f, 0.85f)
    var lightness = minOf(hsl.l * 0.55f, 0.38f)
    repeat(50) {
        val candidate = hslToColor(hsl.h, saturation, lightness)
        if (contrastRatio(candidate, background) >= 4.5f) return candidate
        lightness = (lightness - 0.01f).coerceAtLeast(0f)
    }
    return Color(0xFF202020)
}

private fun blendTitleSurface(background: Color, foreground: Color, amount: Float = 0.22f): Color {
    val t = amount.coerceIn(0.12f, 0.82f)
    return Color(
        red = background.red * (1f - t) + foreground.red * t,
        green = background.green * (1f - t) + foreground.green * t,
        blue = background.blue * (1f - t) + foreground.blue * t
    )
}

private fun fileThemeContentBackgroundColor(theme: String, darkTheme: Boolean, fallbackBackground: Color): Color {
    val parts = theme.split("|")
    val id = parts.firstOrNull() ?: "Default"
    if (darkTheme && id != "Photo" && id != "Custom") return Color(0xFF171C20)
    return when (id) {
        "Default" -> Color.White
        "Paper" -> Color(0xFFFFF8E9)
        "Mint" -> Color(0xFFECF8F2)
        "Lavender" -> Color(0xFFF2EEFC)
        "Red" -> Color(0xFFFFECEB)
        "Night" -> Color(0xFF1D2029)
        "Ocean" -> Color(0xFFEAF4FA)
        "Rose" -> Color(0xFFFFF0F2)
        "Sage" -> Color(0xFFEEF4EC)
        "Mocha" -> Color(0xFFF4EDE4)
        "Midnight" -> Color(0xFF171F32)
        "Emerald" -> Color(0xFFE9F4EF)
        "Cloud" -> Color(0xFFF1F3F5)
        "Sky" -> Color(0xFFEAF3FB)
        "Peach" -> Color(0xFFFFF1E8)
        "Plum" -> Color(0xFFF5EDF5)
        "Cocoa" -> Color(0xFFF2EAE3)
        "Aqua" -> Color(0xFFE8F5F4)
        "Slate" -> Color(0xFFE9EEF2)
        "Lemon" -> Color(0xFFFFF8DE)
        "Yellow" -> Color(0xFFFFF7D6)
        "Blue" -> Color(0xFFEAF2FC)
        "Gray" -> Color(0xFFEFF1F3)
        "Blossom" -> Color(0xFFFFF0F5)
        "Lagoon" -> Color(0xFFE5F5F4)
        "Citrine" -> Color(0xFFFFF8D9)
        "Carbon" -> Color(0xFFE8EAED)
        "Custom" -> themeTileColors(theme, fallbackBackground).second
        "Photo" -> Color(0xFFE8E8E8)
        else -> fallbackBackground
    }
}

private fun softenLightThemeBackground(color: Color): Color {
    // Keep a faint trace of the selected theme hue while bringing the reading
    // canvas close to the near-white mint tint shown in the reference.
    val keep = 0.65f
    return Color(
        red = color.red * keep + (1f - keep),
        green = color.green * keep + (1f - keep),
        blue = color.blue * keep + (1f - keep)
    )
}

private fun themeSurfaceShade(color: Color, value: Float): Color {
    val argb = color.toArgb()
    val hsv = FloatArray(3)
    android.graphics.Color.colorToHSV(argb, hsv)
    hsv[2] = value.coerceIn(0.08f, 0.98f)
    return Color(android.graphics.Color.HSVToColor(android.graphics.Color.alpha(argb), hsv))
}

private data class FileThemePalette(
    val background: Color,
    val toolbarBackground: Color,
    val text: Color,
    val secondaryText: Color,
    val accent: Color,
    val divider: Color,
    val saved: Color,
    val unsaved: Color
)

private fun fileThemePalette(
    theme: String,
    darkTheme: Boolean,
    fallbackBackground: Color,
    fallbackAccent: Color = Color(0xFF59636D)
): FileThemePalette {
    val parts = theme.split("|")
    val id = parts.firstOrNull() ?: "Default"
    val themeBaseBackground = when (id) {
        "Photo" -> {
            val base = runCatching { Color(android.graphics.Color.parseColor(parts.getOrNull(2) ?: "")) }
                .getOrDefault(fallbackBackground)
            val brightness = (parts.getOrNull(10)?.toFloatOrNull()
                ?: -(parts.getOrNull(6)?.toFloatOrNull() ?: 0.18f)).coerceIn(-0.90f, 0.90f)
            if (brightness < 0f) Color(base.red * (1f + brightness), base.green * (1f + brightness), base.blue * (1f + brightness))
            else Color(
                base.red + (1f - base.red) * brightness,
                base.green + (1f - base.green) * brightness,
                base.blue + (1f - base.blue) * brightness
            )
        }
        else -> if (id == "Default" && darkTheme) fallbackBackground
            else fileThemeContentBackgroundColor(theme, false, fallbackBackground)
    }
    val rawBackground = when {
        id == "Default" || id == "Photo" || id == "Custom" -> themeBaseBackground
        darkTheme -> themeSurfaceShade(themeBaseBackground, 0.20f)
        else -> blendTitleSurface(themeBaseBackground, Color.White, 0.10f)
    }
    val themedBackground = when {
        id == "Midnight" && darkTheme -> Color(0xFF111A2B)
        id == "Midnight" && !darkTheme -> Color(0xFF1B2942)
        !darkTheme && id != "Photo" && id != "Custom" && id != "Default" ->
            softenLightThemeBackground(rawBackground)
        else -> rawBackground
    }
    // In dark mode, every non-Default file theme shares the Default reader canvas.
    // Keep the theme-derived surface separately so its toolbar can retain its own tint.
    val background = if (darkTheme && id != "Default") Color(0xFF15191D) else themedBackground
    val text = when {
        id == "Midnight" -> Color(0xFFE8EFFB)
        id == "Custom" -> customMemoTextColor(if (darkTheme) background else themeTileColors(theme, fallbackAccent).second)
        id == "Photo" -> if (relativeLuminance(background) > 0.48f) Color(0xFF242424) else Color(0xFFF5F7F8)
        id == "Default" && !darkTheme -> Color(0xFF202020)
        darkTheme -> Color(0xFFE5E9EC)
        else -> when (id) {
            "Paper" -> Color(0xFF332F29)
            "Mint" -> Color(0xFF29463B)
            "Lavender" -> Color(0xFF39314F)
            "Red" -> Color(0xFF67302E)
            "Night" -> Color(0xFFE6E8F0)
            "Ocean" -> Color(0xFF18394F)
            "Rose" -> Color(0xFF56313D)
            "Sage" -> Color(0xFF2F4433)
            "Mocha" -> Color(0xFF49372C)
            "Midnight" -> Color(0xFFE8EDF8)
            "Emerald" -> Color(0xFF1D4638)
            "Cloud", "Gray" -> Color(0xFF39434B)
            "Sky" -> Color(0xFF294761)
            "Peach" -> Color(0xFF593B2D)
            "Plum" -> Color(0xFF4C354B)
            "Cocoa" -> Color(0xFF4B392E)
            "Aqua", "Lagoon" -> Color(0xFF254B49)
            "Slate" -> Color(0xFF344653)
            "Lemon", "Citrine" -> Color(0xFF514722)
            "Yellow" -> Color(0xFF57451A)
            "Blue" -> Color(0xFF263D5C)
            "Blossom" -> Color(0xFF583746)
            "Carbon" -> Color(0xFF303941)
            else -> MaterialColorFallback.onSurface(fallbackAccent)
        }
    }
    val accentCandidate = themeAccent(theme, fallbackAccent)
    // Midnight keeps a deliberate deep-blue reading surface and restrained blue controls.
    // Default file theme uses neutral black for active reader controls across every app theme.
    val accent = when {
        id == "Midnight" -> Color(0xFFAFC8F2)
        id == "Default" && !darkTheme -> Color(0xFF202020)
        else -> readableForeground(accentCandidate, background, 3.0f)
    }
    val secondary = if (id == "Midnight") Color(0xFFB8C8E0)
        else readableForeground(text.copy(alpha = 0.72f), background, 4.0f)
    val divider = text.copy(alpha = if (id == "Midnight") 0.09f else if (darkTheme) 0.16f else 0.12f)
    val saved = readableForeground(if (darkTheme) Color(0xFF83B99A) else Color(0xFF47765B), background, 3.0f)
    val unsaved = readableForeground(if (darkTheme) Color(0xFFE5A09A) else Color(0xFFB4534B), background, 3.0f)
    // The title/toolbar surface uses a more saturated tint derived from the
    // theme accent, while the reading canvas remains deliberately near-white.
    val toolbarBackground = when {
        id == "Midnight" && darkTheme -> Color(0xFF1B2A43)
        id == "Midnight" && !darkTheme -> Color(0xFF263A59)
        darkTheme -> themeSurfaceShade(themedBackground, 0.23f)
        else -> {
        // Keep the theme hue as a restrained tint: the reading canvas is near-white,
        // and the title/toolbar surface should separate from it without becoming a
        // large saturated color block.
        blendTitleSurface(accentCandidate, Color.White, 0.88f)
        }
    }
    return FileThemePalette(background, toolbarBackground, text, secondary, accent, divider, saved, unsaved)
}

private object MaterialColorFallback {
    fun onSurface(fallback: Color): Color = if (relativeLuminance(fallback) < 0.45f) Color(0xFF332F29) else Color(0xFF303941)
}

private fun bestContrastingForeground(background: Color): Color {
    val dark = Color(0xFF202020)
    return if (contrastRatio(Color.White, background) >= contrastRatio(dark, background)) Color.White else dark
}
internal fun readableForeground(preferred: Color, background: Color, minimumContrast: Float = 4.5f): Color =
    if (contrastRatio(preferred, background) >= minimumContrast) preferred else bestContrastingForeground(background)

internal fun bestOnColor(background: Color): Color = bestContrastingForeground(background)
private fun themeTileTextColor(theme: String, fallback: Color, surface: Color): Color =
    readableForeground(themeTileColors(theme, fallback).first, surface)

internal fun resolveMemoFilenameColor(theme: String, folderTextColor: Color, themedTextColor: Color): Color =
    if (theme.substringBefore('|') == "Default") folderTextColor else themedTextColor

private data class HslColor(val h: Float, val s: Float, val l: Float)
private fun colorToHsl(color: Color): HslColor {
    val r=color.red; val g=color.green; val b=color.blue
    val max=maxOf(r,g,b); val min=minOf(r,g,b); val d=max-min; val l=(max+min)/2f
    val sat=if(d==0f) 0f else d/(1f-kotlin.math.abs(2f*l-1f)).coerceAtLeast(0.0001f)
    val h=when { d==0f->0f; max==r->60f*(((g-b)/d)%6f); max==g->60f*((b-r)/d+2f); else->60f*((r-g)/d+4f) }.let{if(it<0f)it+360f else it}
    return HslColor(h,sat.coerceIn(0f,1f),l.coerceIn(0f,1f))
}
private fun hslToColor(h:Float,s:Float,l:Float):Color {
    val hue=((h%360f)+360f)%360f; val sat=s.coerceIn(0f,1f); val light=l.coerceIn(0f,1f)
    val c=(1f-kotlin.math.abs(2f*light-1f))*sat; val x=c*(1f-kotlin.math.abs((hue/60f)%2f-1f)); val m=light-c/2f
    val (r,g,b)=when { hue<60f->Triple(c,x,0f); hue<120f->Triple(x,c,0f); hue<180f->Triple(0f,c,x); hue<240f->Triple(0f,x,c); hue<300f->Triple(x,0f,c); else->Triple(c,0f,x) }
    return Color(r+m,g+m,b+m)
}
@Composable
private fun ColorHslPicker(title:String, selectedColor:Color, darkTheme:Boolean, onColorChange:(Color)->Unit) {
    val hsl=colorToHsl(selectedColor)
    val pickerBackground = if (darkTheme) Color(0xFF252C32) else Color(0xFFF0F2F3)
    val labelColor = MaterialTheme.colorScheme.onSurface
    val sliderColors = if (darkTheme) {
        SliderDefaults.colors(thumbColor=Color(0xFFC2CBD1),activeTrackColor=Color(0xFF9EADB7),inactiveTrackColor=Color(0xFF48535C))
    } else {
        SliderDefaults.colors(thumbColor=Color(0xFF59636D),activeTrackColor=Color(0xFF687780),inactiveTrackColor=Color(0xFFD9DEE1))
    }
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(pickerBackground).padding(8.dp),verticalArrangement=Arrangement.spacedBy(2.dp)) {
        Text(title,style=MaterialTheme.typography.titleSmall,color=labelColor)
        Box(Modifier.fillMaxWidth().height(34.dp).clip(RoundedCornerShape(8.dp)).background(selectedColor))
        Text("H – Sắc độ: "+hsl.h.toInt()+"°",style=MaterialTheme.typography.labelSmall,color=labelColor)
        Slider(value=hsl.h,onValueChange={onColorChange(hslToColor(it,hsl.s,hsl.l))},valueRange=0f..360f,colors=sliderColors)
        Text("S – Độ bão hòa: "+(hsl.s*100).toInt()+"%",style=MaterialTheme.typography.labelSmall,color=labelColor)
        Slider(value=hsl.s,onValueChange={onColorChange(hslToColor(hsl.h,it,hsl.l))},valueRange=0f..1f,colors=sliderColors)
        Text("L – Độ sáng: "+(hsl.l*100).toInt()+"%",style=MaterialTheme.typography.labelSmall,color=labelColor)
        Slider(value=hsl.l,onValueChange={onColorChange(hslToColor(hsl.h,hsl.s,it))},valueRange=0f..1f,colors=sliderColors)
    }
}

private fun extractPhotoTilePalette(bitmap: android.graphics.Bitmap, zoom: Float, panX: Float, panY: Float): Triple<String, String, String> {
    val targetAspect = 0.56f
    val imageAspect = bitmap.width.toFloat() / bitmap.height.toFloat()
    var cropWidth: Float
    var cropHeight: Float
    if (imageAspect > targetAspect) {
        cropHeight = bitmap.height / zoom.coerceIn(1f, 2.5f)
        cropWidth = cropHeight * targetAspect
    } else {
        cropWidth = bitmap.width / zoom.coerceIn(1f, 2.5f)
        cropHeight = cropWidth / targetAspect
    }
    cropWidth = cropWidth.coerceAtMost(bitmap.width.toFloat())
    cropHeight = cropHeight.coerceAtMost(bitmap.height.toFloat())
    val centerX = (bitmap.width / 2f + panX.coerceIn(-1f, 1f) * (bitmap.width - cropWidth) * 0.35f).coerceIn(cropWidth / 2f, bitmap.width - cropWidth / 2f)
    val centerY = (bitmap.height / 2f + panY.coerceIn(-1f, 1f) * (bitmap.height - cropHeight) * 0.35f).coerceIn(cropHeight / 2f, bitmap.height - cropHeight / 2f)
    val left = (centerX - cropWidth / 2f).toInt().coerceAtLeast(0)
    val top = (centerY - cropHeight / 2f).toInt().coerceAtLeast(0)
    val right = (centerX + cropWidth / 2f).toInt().coerceAtMost(bitmap.width)
    val bottom = (centerY + cropHeight / 2f).toInt().coerceAtMost(bitmap.height)
    val stepX = ((right - left) / 32).coerceAtLeast(1)
    val stepY = ((bottom - top) / 32).coerceAtLeast(1)
    var red = 0L; var green = 0L; var blue = 0L; var count = 0L
    for (y in top until bottom step stepY) for (x in left until right step stepX) {
        val pixel = bitmap.getPixel(x, y)
        red += android.graphics.Color.red(pixel)
        green += android.graphics.Color.green(pixel)
        blue += android.graphics.Color.blue(pixel)
        count++
    }
    val base = android.graphics.Color.rgb((red / count).toInt(), (green / count).toInt(), (blue / count).toInt())
    val dark = android.graphics.Color.rgb(
        (android.graphics.Color.red(base) * 0.66f).toInt(),
        (android.graphics.Color.green(base) * 0.66f).toInt(),
        (android.graphics.Color.blue(base) * 0.66f).toInt()
    )
    val pale = android.graphics.Color.rgb(
        (255 - (255 - android.graphics.Color.red(base)) * 0.13f).toInt(),
        (255 - (255 - android.graphics.Color.green(base)) * 0.13f).toInt(),
        (255 - (255 - android.graphics.Color.blue(base)) * 0.13f).toInt()
    )
    fun hex(color: Int) = String.format("#%06X", 0xFFFFFF and color)
    return Triple(hex(base), hex(dark), hex(pale))
}

private fun documentThemeKey(doc: OpenDocument): String =
    if (doc.isExternal && doc.externalUri != null) "external_theme:${doc.externalUri}" else doc.file.absolutePath
private fun displayEntryName(name: String?, isDirectory: Boolean): String {
    val value = name ?: "(không tên)"
    return if (!isDirectory && value.endsWith(".txt", ignoreCase = true)) value.dropLast(4) else value
}

private fun formatFileSize(bytes: Long): String {
    if (bytes < 1024L) return "$bytes B"
    val units = listOf("KB", "MB", "GB", "TB")
    var value = bytes.toDouble()
    var unit = -1
    do { value /= 1024.0; unit++ } while (value >= 1024.0 && unit < units.lastIndex)
    return String.format(java.util.Locale.getDefault(), "%.1f %s", value, units[unit])
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)


@Composable
private fun PhotoThemeImage(
    bitmap: androidx.compose.ui.graphics.ImageBitmap,
    zoom: Float,
    panX: Float,
    panY: Float,
    blurRadius: Float,
    modifier: Modifier = Modifier,
    onPanChange: ((Float, Float) -> Unit)? = null,
    fixedViewport: androidx.compose.ui.unit.DpSize? = null
) {
    val density = androidx.compose.ui.platform.LocalDensity.current
    val fixedWidthPx = fixedViewport?.let { with(density) { it.width.toPx() } }
    val fixedHeightPx = fixedViewport?.let { with(density) { it.height.toPx() } }
    val safeZoom = zoom.coerceIn(1f, 2.5f)
    val safeX = panX.coerceIn(-1f, 1f)
    val safeY = panY.coerceIn(-1f, 1f)
    val dragModifier = if (onPanChange != null) {
        Modifier.pointerInput(bitmap, safeZoom, safeX, safeY) {
            detectDragGestures { change, dragAmount ->
                change.consume()
                val width = (fixedWidthPx ?: size.width.toFloat()).coerceAtLeast(1f)
                val height = (fixedHeightPx ?: size.height.toFloat()).coerceAtLeast(1f)
                val baseScale = maxOf(width / bitmap.width.toFloat(), height / bitmap.height.toFloat())
                val maxPanX = ((bitmap.width * baseScale * safeZoom - width) / 2f).coerceAtLeast(0f)
                val maxPanY = ((bitmap.height * baseScale * safeZoom - height) / 2f).coerceAtLeast(0f)
                val nextX = if (maxPanX > 0.5f) (safeX + dragAmount.x / maxPanX).coerceIn(-1f, 1f) else safeX
                val nextY = if (maxPanY > 0.5f) (safeY + dragAmount.y / maxPanY).coerceIn(-1f, 1f) else safeY
                onPanChange(nextX, nextY)
            }
        }
    } else Modifier
    val blurModifier = if (android.os.Build.VERSION.SDK_INT >= 31 && blurRadius > 0f) Modifier.blur(blurRadius.dp) else Modifier
    Canvas(modifier = modifier.then(blurModifier).then(dragModifier)) {
        // When the IME resizes the editor, draw against the original viewport
        // dimensions and let the smaller Canvas clip the lower part naturally.
        val width = (fixedWidthPx ?: size.width).coerceAtLeast(1f)
        val height = (fixedHeightPx ?: size.height).coerceAtLeast(1f)
        val baseScale = maxOf(width / bitmap.width.toFloat(), height / bitmap.height.toFloat())
        val renderedWidth = bitmap.width * baseScale * safeZoom
        val renderedHeight = bitmap.height * baseScale * safeZoom
        val maxPanX = ((renderedWidth - width) / 2f).coerceAtLeast(0f)
        val maxPanY = ((renderedHeight - height) / 2f).coerceAtLeast(0f)
        val left = (width - renderedWidth) / 2f + safeX * maxPanX
        val top = (height - renderedHeight) / 2f + safeY * maxPanY
        drawImage(
            image = bitmap,
            dstOffset = androidx.compose.ui.unit.IntOffset(left.toInt(), top.toInt()),
            dstSize = androidx.compose.ui.unit.IntSize(renderedWidth.toInt().coerceAtLeast(1), renderedHeight.toInt().coerceAtLeast(1)),
            alpha = 1f
        )
    }
}

@Composable
private fun ThemeSwatch(theme: String, selected: Boolean, fallback: Color, onClick: () -> Unit) {
    val parts = theme.split("|")
    val photo = parts.firstOrNull() == "Photo"
    val bitmap = remember(theme) { if (photo) parts.getOrNull(1)?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() } else null }
    val colors = themeTileColors(theme, fallback)
    Box(Modifier.size(36.dp).clip(CircleShape).background(colors.second)
        .clickable(onClick = onClick)
        .then(if (selected) Modifier.drawBehind {
            drawCircle(colors.first, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3.dp.toPx()))
        } else Modifier), contentAlignment = Alignment.Center) {
        if (bitmap != null) {
            PhotoThemeImage(bitmap, parts.getOrNull(3)?.toFloatOrNull() ?: 1f, parts.getOrNull(4)?.toFloatOrNull() ?: 0f, parts.getOrNull(5)?.toFloatOrNull() ?: 0f, if (parts.getOrNull(11) == "blur-v1") parts.getOrNull(9)?.toFloatOrNull() ?: 0f else 0f, Modifier.fillMaxSize())
            val previewBrightness = (parts.getOrNull(10)?.toFloatOrNull()
                ?: -(parts.getOrNull(6)?.toFloatOrNull() ?: 0.18f)).coerceIn(-0.90f, 0.90f)
            if (previewBrightness < 0f) {
                Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = -previewBrightness)))
            } else if (previewBrightness > 0f) {
                Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = previewBrightness)))
            }
        } else {
            Box(Modifier.fillMaxSize().padding(5.dp).clip(CircleShape).background(colors.first))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun MemoVaultApp(
    root: File, darkTheme: Boolean, onThemeChange: (Boolean) -> Unit,
    themePrefs: SharedPreferences,
    incomingUri: Uri? = null,
    incomingFlags: Int = 0
) {
    var currentFolder by remember { mutableStateOf(root) }
    var selectedDocument by remember { mutableStateOf<OpenDocument?>(null) }
    val pendingInternalOpenPaths = remember { mutableSetOf<String>() }
    var internalOpenRequestId by remember { mutableStateOf(0L) }
    var gridMode by remember { mutableStateOf(themePrefs.getBoolean("setting_grid_mode", true)) }
    var gridColumns by remember { mutableStateOf(themePrefs.getInt("setting_grid_columns", 3).coerceIn(2, 4)) }
    var createMode by remember { mutableStateOf<CreateMode?>(null) }
    var infoFile by remember { mutableStateOf<File?>(null) }
    var infoExternal by remember { mutableStateOf<File?>(null) }
    var infoProviderDocument by remember { mutableStateOf<OpenDocument?>(null) }
    var renameExternalFile by remember { mutableStateOf<File?>(null) }
    var renameExternalInput by remember { mutableStateOf("") }
    var showThemeManager by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf("") }
    var showUnsavedDialog by remember { mutableStateOf(false) }
    var documentToClose by remember { mutableStateOf<OpenDocument?>(null) }
    val tabs = remember { mutableStateListOf<OpenDocument>() }
    var refreshKey by remember { mutableStateOf(0) }
    var actionFile by remember { mutableStateOf<File?>(null) }
    var fileAction by remember { mutableStateOf<FileAction?>(null) }
    var actionInput by remember { mutableStateOf("") }
    var showEditorSettings by remember { mutableStateOf(false) }
    var showMemoIconPicker by remember { mutableStateOf(false) }
    var showOpenFilesMenu by remember { mutableStateOf(false) }
    var showDocumentActionsMenu by remember { mutableStateOf(false) }
    var showAppSettings by remember { mutableStateOf(false) }
    var appSettingsSnapshot by remember { mutableStateOf<AppSettingsSnapshot?>(null) }
    var editorSettingsSnapshot by remember { mutableStateOf<EditorSettingsSnapshot?>(null) }
    var showDefaultIconPicker by remember { mutableStateOf(false) }
    var defaultIconPickerTarget by remember { mutableStateOf("memo") }
    var defaultMemoIcon by remember { mutableStateOf(themePrefs.getString("setting_default_memo_icon", "notebook_pen") ?: "notebook_pen") }
    var defaultFolderIcon by remember { mutableStateOf(themePrefs.getString("setting_default_folder_icon", "folder") ?: "folder") }
    var appTheme by remember {
        mutableStateOf(normalizeAppTheme(themePrefs.getString("setting_app_theme", "Lavender")))
    }
    var showColorPicker by remember { mutableStateOf(false) }
    var colorPickerTarget by remember { mutableStateOf("app") }
    var pickerColor by remember { mutableStateOf(Color(0xFFD0B45D)) }
    var pickerDarkColor by remember { mutableStateOf(Color(0xFF59636D)) }
    var pickerLightColor by remember { mutableStateOf(Color(0xFFEFF1F2)) }
    var pickerColorSlot by remember { mutableStateOf("dark") }
    var showFindDialog by remember { mutableStateOf(false) }
    var searchActive by remember { mutableStateOf(false) }
    var searchResultIndex by remember { mutableStateOf(0) }
    var pendingSaveAs by remember { mutableStateOf<File?>(null) }
    var showSaveAsDialog by remember { mutableStateOf(false) }
    var saveAsName by remember { mutableStateOf("") }
    var saveAsTarget by remember { mutableStateOf("internal") }
    var saveAsFolder by remember { mutableStateOf<File?>(null) }
    var saveAsInternalFolder by remember { mutableStateOf<File?>(null) }
    var showSaveAsFolderPicker by remember { mutableStateOf(false) }
    var showSaveAsInternalFolderPicker by remember { mutableStateOf(false) }
    var saveAsNewFolderName by remember { mutableStateOf("") }
    var showEncodingMenu by remember { mutableStateOf(false) }
    var showCalculator by remember { mutableStateOf(false) }
    var showLineNumbers by remember { mutableStateOf(themePrefs.getBoolean("setting_line_numbers", false)) }
    var findQuery by remember { mutableStateOf("") }
    var findCaseSensitive by remember { mutableStateOf(false) }
    var fontSize by remember { mutableStateOf(themePrefs.getInt("setting_font_size", 18).coerceIn(10, 20)) }
    var fontFamily by remember { mutableStateOf(themePrefs.getString("setting_font_family", "Sans") ?: "Sans") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    androidx.compose.runtime.LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            kotlinx.coroutines.delay(2800)
            statusMessage = null
        }
    }
    val fallbackEditingState = remember { mutableStateOf(false) }
    var isEditing by (selectedDocument?.editingState ?: fallbackEditingState)
    androidx.compose.runtime.LaunchedEffect(selectedDocument) {
        searchActive = false
        searchResultIndex = 0
    }
    val selectedFiles = remember { mutableStateListOf<File>() }
    val selectedExternalFiles = remember { mutableStateListOf<File>() }
    val clipboardFiles = remember { mutableStateListOf<File>() }
    val clipboardExternalFiles = remember { mutableStateListOf<File>() }
    var clipboardIsCut by remember { mutableStateOf(false) }
    var pasteInProgress by remember { mutableStateOf(false) }
    var deleteInProgress by remember { mutableStateOf(false) }
    var pinnedMemoKeys by remember { mutableStateOf(themePrefs.getString("pinned_memo_keys", "").orEmpty().split("\\n").filter { it.isNotBlank() }.toSet()) }
    fun isMemoPinned(key: String): Boolean = key in pinnedMemoKeys
    fun persistPinnedMemoKeys() {
        themePrefs.edit().putString("pinned_memo_keys", pinnedMemoKeys.joinToString("\\n")).apply()
    }
    fun toggleMemoPin(key: String): Boolean {
        val nowPinned = key !in pinnedMemoKeys
        pinnedMemoKeys = if (nowPinned) pinnedMemoKeys + key else pinnedMemoKeys - key
        persistPinnedMemoKeys()
        return nowPinned
    }
    fun migratePinnedMemoKeys(oldKey: String, newKey: String, isDirectory: Boolean = false) {
        val migrated = migratePinnedMemoKeySet(pinnedMemoKeys, oldKey, newKey, isDirectory)
        if (migrated == pinnedMemoKeys) return
        pinnedMemoKeys = migrated
        persistPinnedMemoKeys()
    }
    var sortMode by remember { mutableStateOf(runCatching { SortMode.valueOf(themePrefs.getString("setting_sort_mode", "NAME") ?: "NAME") }.getOrDefault(SortMode.NAME)) }
    var sortDescending by remember { mutableStateOf(themePrefs.getBoolean("setting_sort_descending", false)) }
    var showSortMenu by remember { mutableStateOf(false) }
    var showActionMenu by remember { mutableStateOf(false) }
    var showExternalBulkDeleteConfirm by remember { mutableStateOf(false) }
    var showExternalFolderDeleteConfirm by remember { mutableStateOf(false) }
    var externalFolderNonTxtCount by remember { mutableStateOf(0) }
    var externalFolderScanIncomplete by remember { mutableStateOf(false) }
    var externalFolderDeleteTargets by remember { mutableStateOf<List<File>>(emptyList()) }
    var internalQuery by remember { mutableStateOf("") }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }
    var showPasteConflictDialog by remember { mutableStateOf(false) }
    val pasteConflictNames = remember { mutableStateListOf<String>() }
    val context = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val pendingExternalOpenUris = remember { mutableSetOf<String>() }
    var externalOpenRequestId by remember { mutableStateOf(0L) }
    val appThemeAccent = if (appTheme.startsWith("Custom:")) runCatching { Color(android.graphics.Color.parseColor(appTheme.substringAfter("Custom:"))) }.getOrDefault(Color(0xFF59636D)) else appThemePalette.firstOrNull { it.first == appTheme }?.second ?: Color(0xFF59636D)
    val appBarColor = appThemeAccent
    val appSurfaceColor = if (darkTheme) Color(0xFF15191D) else Color(0xFFF7F8FA)
    val selectedEditorPalette = selectedDocument?.let {
        fileThemePalette(it.editorTheme.value, darkTheme, appSurfaceColor, appThemeAccent)
    }
    val editorNavigationBarColor = selectedEditorPalette?.toolbarBackground ?: appBarColor
    val appThemeOnAccent = bestOnColor(appThemeAccent)
    val appThemeAccentOnSurface = readableForeground(appThemeAccent, MaterialTheme.colorScheme.surface)
    val statusBarColor = selectedEditorPalette?.toolbarBackground ?: appBarColor
    SideEffect {
        val window = (context as? Activity)?.window
        if (window != null) {
            window.statusBarColor = statusBarColor.toArgb()
            window.navigationBarColor = editorNavigationBarColor.toArgb()
            val luminance = 0.2126f * statusBarColor.red + 0.7152f * statusBarColor.green + 0.0722f * statusBarColor.blue
            WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightStatusBars = luminance > 0.5f
            val navLuminance = 0.2126f * editorNavigationBarColor.red + 0.7152f * editorNavigationBarColor.green + 0.0722f * editorNavigationBarColor.blue
            WindowCompat.getInsetsController(window, window.decorView).isAppearanceLightNavigationBars = navLuminance > 0.5f
        }
    }
    androidx.compose.runtime.LaunchedEffect(gridMode, gridColumns, appTheme, showLineNumbers, fontSize, fontFamily, sortMode, sortDescending) {
        themePrefs.edit()
            .putBoolean("setting_grid_mode", gridMode)
            .putInt("setting_grid_columns", gridColumns)
            .putString("setting_app_theme", appTheme)
            .putBoolean("setting_line_numbers", showLineNumbers)
            .putInt("setting_font_size", fontSize)
            .putString("setting_font_family", fontFamily)
            .putString("setting_sort_mode", sortMode.name)
            .putBoolean("setting_sort_descending", sortDescending)
            .apply()
    }
    val savedThemes = remember { mutableStateListOf<String>().apply { addAll(themePrefs.getString("_saved_theme_list", "").orEmpty().split("\n").filter { it.isNotBlank() }) } }
    val externalAccessPrefs = remember { context.getSharedPreferences("external_access", android.content.Context.MODE_PRIVATE) }
    var hasAllFilesAccess by remember {
        mutableStateOf(Build.VERSION.SDK_INT >= 30 && Environment.isExternalStorageManager())
    }
    var showAllFilesPermissionDialog by remember { mutableStateOf(false) }
    var externalRoot by remember {
        mutableStateOf(if (hasAllFilesAccess) Environment.getExternalStorageDirectory() else null)
    }
    var externalFolder by remember { mutableStateOf(externalRoot) }
    var externalItems by remember { mutableStateOf<List<File>>(emptyList()) }
    var externalItemsLoading by remember { mutableStateOf(false) }
    var showExternal by remember { mutableStateOf(false) }
    var externalQuery by remember { mutableStateOf("") }
    var filterExternalTxt by remember { mutableStateOf(externalAccessPrefs.getBoolean("filter_txt_only", false)) }

    fun isAllowedDevicePath(candidate: File, allowStorageRoot: Boolean = false): Boolean {
        val canonical = runCatching { candidate.canonicalFile }.getOrNull() ?: return false
        val storage = runCatching { Environment.getExternalStorageDirectory().canonicalFile }.getOrNull() ?: return false
        if (isInsideRecycleDirectory(canonical)) return false
        if (allowStorageRoot && canonical == storage) return !hasSymbolicLinkInPath(candidate, storage)
        return listOf(File(storage, "Documents"), File(storage, "Download")).any { allowed ->
            val root = runCatching { allowed.canonicalFile }.getOrNull() ?: return@any false
            if (root == storage || !isWithinDirectory(storage, root)) return@any false
            val inside = canonical == root || canonical.path.startsWith(root.path.trimEnd(File.separatorChar) + File.separator)
            inside && !hasSymbolicLinkInPath(candidate, storage)
        }
    }

    fun deviceFolder(name: String): File? {
        if (!hasAllFilesAccess) return null
        val file = File(Environment.getExternalStorageDirectory(), name)
        return file.takeIf { it.isDirectory && isAllowedDevicePath(it) }
    }

    fun stableFileCreationTime(file: File): Long? {
        val key = fileCreationTimeKey(file.absolutePath)
        themePrefs.getLong(key, 0L).takeIf { it > 0L }?.let { return it }
        val created = runCatching {
            java.nio.file.Files.readAttributes(
                file.toPath(),
                java.nio.file.attribute.BasicFileAttributes::class.java
            ).creationTime().toMillis()
        }.getOrNull()?.takeIf { it > 0L } ?: return null
        themePrefs.edit().putLong(key, created).apply()
        return created
    }

    fun removeExternalMetadata(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val editor = themePrefs.edit()
        val removePins = uris.map { "external:$it" }.toSet()
        uris.forEach { uri ->
            editor.remove("external_theme:$uri").remove("memo_icon:external:$uri")
            uri.path?.let { editor.remove(fileCreationTimeKey(it)) }
        }
        editor.apply()
        if (pinnedMemoKeys.any { it in removePins }) {
            pinnedMemoKeys = pinnedMemoKeys - removePins
            persistPinnedMemoKeys()
        }
    }

    fun isExternalRootFolder(item: File): Boolean {
        val storage = runCatching { Environment.getExternalStorageDirectory().canonicalFile }.getOrNull() ?: return false
        val canonical = runCatching { item.canonicalFile }.getOrNull() ?: return false
        return canonical.parentFile == storage &&
            (canonical.name.equals("Documents", true) || canonical.name.equals("Download", true))
    }

    fun externalTreePaths(source: File): List<File>? {
        val result = mutableListOf<File>()
        val visited = mutableSetOf<String>()
        fun visit(item: File): Boolean {
            if (runCatching { java.nio.file.Files.isSymbolicLink(item.toPath()) }.getOrDefault(true) || !isAllowedDevicePath(item)) return false
            val canonical = runCatching { item.canonicalFile }.getOrNull() ?: return false
            if (!visited.add(canonical.path)) return false
            result.add(item)
            if (item.isDirectory) {
                val children = item.listFiles() ?: return false
                for (child in children) {
                    if (child.name.equals(".recycle", true) || !visit(child)) return false
                }
            } else if (!item.isFile) return false
            return true
        }
        return if (visit(source)) result else null
    }

    fun copyExternalTreeSafely(source: File, target: File): Boolean {
        if (target.exists() || isExternalRootFolder(source)) return false
        val sourcePaths = externalTreePaths(source) ?: return false
        val parent = target.parentFile ?: return false
        if (!isAllowedDevicePath(parent) || !isAllowedDevicePath(target) ||
            java.nio.file.Files.isSymbolicLink(target.toPath()) ||
            !runCatching { target.canonicalFile.parentFile == parent.canonicalFile }.getOrDefault(false) ||
            (source.isDirectory && runCatching { target.canonicalPath.startsWith(source.canonicalPath + File.separator) }.getOrDefault(true))
        ) return false
        val created = mutableListOf<File>()
        fun copyNode(src: File, dst: File): Boolean {
            if (!isAllowedDevicePath(src) ||
                runCatching { java.nio.file.Files.isSymbolicLink(src.toPath()) }.getOrDefault(true)) return false
            if (src.isDirectory) {
                if (!dst.mkdir()) return false
                created.add(dst)
                for (child in src.listFiles() ?: return false) {
                    if (child.name.equals(".recycle", true) || !copyNode(child, File(dst, child.name))) return false
                }
                return true
            }
            if (!src.isFile || !copyStreamToNewFileSafely(dst) { src.inputStream() }) return false
            created.add(dst)
            return true
        }
        val ok = runCatching { copyNode(source, target) }.getOrDefault(false)
        if (!ok) created.asReversed().forEach { runCatching { it.delete() } }
        return ok && sourcePaths.isNotEmpty()
    }

    fun deleteExternalTreeSafely(source: File): List<File> {
        if (isExternalRootFolder(source)) return emptyList()
        val paths = externalTreePaths(source) ?: return emptyList()
        if (paths.isEmpty()) return emptyList()
        val deleted = mutableListOf<File>()
        for (item in paths.sortedByDescending { it.absolutePath.length }) {
            val removed = runCatching {
                isAllowedDevicePath(item) && !java.nio.file.Files.isSymbolicLink(item.toPath()) && item.delete()
            }.getOrDefault(false)
            if (!removed) break
            deleted.add(item)
        }
        return deleted
    }

    fun performExternalDelete(targets: List<File>) {
        if (deleteInProgress || pasteInProgress) return
        val normalizedTargets = topLevelFileSelection(targets)
        val hasOpen = normalizedTargets.any { item ->
            tabs.any { doc -> doc.isExternal && isSameOrDescendantPath(item, doc.file) }
        }
        val hasSaving = normalizedTargets.any { item ->
            tabs.any { doc -> doc.isExternal && doc.saveMutex.isLocked && isSameOrDescendantPath(item, doc.file) }
        }
        if (hasOpen || hasSaving) {
            statusMessage = if (hasSaving) "Đang lưu tệp trong mục đã chọn; hãy đợi thao tác lưu hoàn tất"
                else "Hãy đóng các tệp đang mở trong mục đã chọn trước khi xóa"
            showExternalBulkDeleteConfirm = false
            showExternalFolderDeleteConfirm = false
            return
        }
        val selectedSnapshot = selectedExternalFiles.toList()
        deleteInProgress = true
        scope.launch {
            try {
                val outcomes = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    normalizedTargets.map { item ->
                        if (isExternalRootFolder(item)) {
                            Triple(item, emptyList<File>(), false)
                        } else {
                            // deleteExternalTreeSafely performs the complete fail-closed
                            // tree validation immediately before deleting any entry.
                            val deletedPaths = deleteExternalTreeSafely(item)
                            Triple(item, deletedPaths, deletedPaths.isNotEmpty() && !item.exists())
                        }
                    }
                }
                val failed = mutableListOf<File>()
                outcomes.forEach { (item, deletedPaths, rootDeleted) ->
                    val removedPaths = deletedPaths.filterNot { it.exists() }
                    if (removedPaths.isNotEmpty()) removeExternalMetadata(removedPaths.map { it.uri })
                    if (!rootDeleted) failed.add(item)
                }
                if (selectedExternalFiles.toList() == selectedSnapshot) {
                    selectedExternalFiles.clear()
                    selectedExternalFiles.addAll(failed)
                    showActionMenu = failed.isNotEmpty()
                }
                statusMessage = if (failed.isEmpty()) "Đã xóa các mục đã chọn"
                    else "Không thể xóa hoàn toàn: ${failed.mapNotNull { it.name }.joinToString()}"
                showExternalBulkDeleteConfirm = false
                showExternalFolderDeleteConfirm = false
            } finally {
                deleteInProgress = false
                refreshKey++
            }
        }
    }

    fun copyExternalMetadata(source: File, target: File) {
        val paths = externalTreePaths(source) ?: listOf(source)
        val editor = themePrefs.edit()
        paths.forEach { old ->
            val relative = if (old == source) "." else old.relativeTo(source).path
            val new = if (relative == ".") target else File(target, relative)
            themePrefs.getString("external_theme:${old.uri}", null)?.let { editor.putString("external_theme:${new.uri}", it) }
            themePrefs.getString("memo_icon:external:${old.uri}", null)?.let { editor.putString("memo_icon:external:${new.uri}", it) }
            if (isMemoPinned("external:${old.uri}")) pinnedMemoKeys = pinnedMemoKeys + "external:${new.uri}"
        }
        editor.apply()
        persistPinnedMemoKeys()
    }

    fun migrateExternalMetadata(
        source: File,
        target: File,
        pathsBeforeRename: List<File>,
        sourceWasDirectory: Boolean
    ) {
        val editor = themePrefs.edit()
        pathsBeforeRename.forEach { old ->
            val relative = if (old == source) "." else old.relativeTo(source).path
            val new = if (relative == ".") target else File(target, relative)
            themePrefs.getString("external_theme:${old.uri}", null)?.let {
                editor.remove("external_theme:${old.uri}").putString("external_theme:${new.uri}", it)
            }
            themePrefs.getString("memo_icon:external:${old.uri}", null)?.let {
                editor.remove("memo_icon:external:${old.uri}").putString("memo_icon:external:${new.uri}", it)
            }
            val oldCreatedKey = fileCreationTimeKey(old.absolutePath)
            val newCreatedKey = fileCreationTimeKey(new.absolutePath)
            val createdAt = themePrefs.getLong(oldCreatedKey, 0L)
            if (createdAt > 0L) editor.remove(oldCreatedKey).putLong(newCreatedKey, createdAt)
        }
        editor.apply()
        migratePinnedMemoKeys("external:${source.uri}", "external:${target.uri}", sourceWasDirectory)
    }

    fun openStorageInputStream(uri: Uri): java.io.InputStream? {
        return if (uri.scheme == "file") {
            uri.path?.let { path -> runCatching { File(path).inputStream() }.getOrNull() }
        } else context.contentResolver.openInputStream(uri)
    }

    fun resetBrowserInteractionState() {
        selectedFiles.clear()
        selectedExternalFiles.clear()
        showActionMenu = false
        showSortMenu = false
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        val doc = selectedDocument
        if (uri != null && doc != null) {
            runCatching {
                val dir = File(context.filesDir, "themes").apply { mkdirs() }
                val photo = File(dir, "theme_${System.currentTimeMillis()}.jpg")
                try {
                    check(copyStreamToNewFileSafely(photo) {
                        context.contentResolver.openInputStream(uri) ?: error("Không đọc được ảnh")
                    }) { "Không thể lưu ảnh giao diện đầy đủ" }
                    val bitmap = BitmapFactory.decodeFile(photo.absolutePath) ?: error("Ảnh không hợp lệ")
                    val palette = try {
                        extractPhotoTilePalette(bitmap, 1.2f, 0f, 0f)
                    } finally {
                        bitmap.recycle()
                    }
                    doc.editorTheme.value = "Photo|${photo.absolutePath}|${palette.first}|1.0|0|0|0.18|${palette.second}|${palette.third}|0.0|0|blur-v1"
                    themePrefs.edit().putString(documentThemeKey(doc), doc.editorTheme.value).apply()
                    cleanupOrphanedThemeImages(File(context.filesDir, "themes"), themePrefs.all.values)
                } catch (error: Throwable) {
                    photo.delete()
                    throw error
                }
            }.onFailure { statusMessage = "Không thể tạo giao diện từ ảnh" }
        }
    }
    val allFilesSettingsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.StartActivityForResult()) {
        val granted = Build.VERSION.SDK_INT >= 30 && Environment.isExternalStorageManager()
        hasAllFilesAccess = granted
        if (granted) {
            val rootDoc = Environment.getExternalStorageDirectory()
            externalRoot = rootDoc
            externalFolder = rootDoc
            showExternal = true
            statusMessage = null
            refreshKey++
        } else {
            externalRoot = null
            externalFolder = null
            showExternal = false
            statusMessage = "Chưa được cấp quyền truy cập bộ nhớ thiết bị"
        }
    }

    fun requestAllFilesAccess() {
        if (Build.VERSION.SDK_INT >= 30) {
            showAllFilesPermissionDialog = false
            val intent = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION, Uri.parse("package:" + context.packageName))
            runCatching { allFilesSettingsLauncher.launch(intent) }.onFailure {
                allFilesSettingsLauncher.launch(Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION))
            }
        }
    }

    fun setExternalFolder(folder: File?) {
        val target = folder?.uri?.path?.let(::File)
        val valid = target != null && isAllowedDevicePath(target, allowStorageRoot = true)
        val next = if (valid) folder else externalRoot
        if (externalFolder?.uri != next?.uri) {
            selectedExternalFiles.clear()
            showActionMenu = false
        }
        externalFolder = next
        if (next?.uri?.scheme == "file") externalAccessPrefs.edit().putString("last_folder_path", next.uri.path).apply()
    }

    androidx.compose.runtime.LaunchedEffect(hasAllFilesAccess) {
        if (hasAllFilesAccess) {
            val savedPath = externalAccessPrefs.getString("last_folder_path", null)
            val savedFolder = savedPath?.let(::File)
            if (savedFolder != null && savedFolder.isDirectory && isAllowedDevicePath(savedFolder, allowStorageRoot = true)) {
                setExternalFolder(savedFolder)
            }
        }
    }

    fun openFile(file: File, editImmediately: Boolean = false) {
        if (pasteInProgress || deleteInProgress) {
            statusMessage = "Đang xử lý thao tác tệp; hãy đợi hoàn tất"
            return
        }
        val path = file.absolutePath
        val existing = tabs.firstOrNull { it.file.absolutePath == path }
        if (existing != null) {
            internalOpenRequestId++
            val session = resolveExistingDocumentEditorState(
                isEditing = existing.editingState.value,
                requestInputOnNextEdit = existing.requestInputOnNextEdit,
                isSelected = selectedDocument === existing,
                editImmediately = editImmediately,
                canWrite = true
            )
            existing.editingState.value = session.isEditing
            existing.requestInputOnNextEdit = session.requestInputOnNextEdit
            selectedDocument = existing
            return
        }
        if (!pendingInternalOpenPaths.add(path)) return
        val requestId = internalOpenRequestId + 1L
        internalOpenRequestId = requestId
        val selectedAtRequest = selectedDocument

        scope.launch {
            try {
                val decoded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    decodeTextBytes(file.readBytes())
                }
                val content = decoded.first
                val opened = tabs.firstOrNull { it.file.absolutePath == path } ?: OpenDocument(
                    file = file,
                    title = displayEntryName(file.name, false),
                    savedText = mutableStateOf(content),
                    textState = mutableStateOf(content),
                    savedState = mutableStateOf(true),
                    editorTheme = mutableStateOf(themePrefs.getString(path, "Default") ?: "Default"),
                    encoding = decoded.second
                ).also { tabs.add(it) }

                if (requestId == internalOpenRequestId && selectedDocument == selectedAtRequest) {
                    opened.editingState.value = editImmediately
                    opened.requestInputOnNextEdit = editImmediately
                    selectedDocument = opened
                }
            } catch (error: Throwable) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                if (requestId == internalOpenRequestId && selectedDocument == selectedAtRequest) {
                    statusMessage = "Không thể đọc tệp ${file.name}: ${error.message ?: "lỗi truy cập"}"
                }
            } finally {
                pendingInternalOpenPaths.remove(path)
            }
        }
    }

    fun openExternalDocumentUri(uri: Uri, displayName: String, grantedWrite: Boolean? = null, editImmediately: Boolean = false) {
        if (pasteInProgress || deleteInProgress) {
            statusMessage = "Đang xử lý thao tác tệp; hãy đợi hoàn tất"
            return
        }
        val uriKey = uri.toString()
        when (uri.scheme) {
            "file" -> {
                val source = uri.path?.let(::File)
                if (source == null || !source.isFile || !source.extension.equals("txt", ignoreCase = true) || !isAllowedDevicePath(source)) {
                    statusMessage = "Chỉ hỗ trợ mở tệp TXT trong Documents hoặc Download"
                    return
                }
            }
            "content" -> if (!isSupportedSharedText(displayName, "text/plain")) {
                statusMessage = "MemoVault chỉ hỗ trợ mở tệp văn bản TXT"
                return
            }
            else -> {
                statusMessage = "Địa chỉ tệp được chia sẻ không được hỗ trợ"
                return
            }
        }
        if (!pendingExternalOpenUris.add(uriKey)) return
        val requestId = externalOpenRequestId + 1L
        externalOpenRequestId = requestId
        val selectedAtRequest = selectedDocument
        val alreadyOpen = tabs.firstOrNull { it.isExternal && it.externalUri == uri }
        if (alreadyOpen != null) {
            val session = resolveExistingDocumentEditorState(
                isEditing = alreadyOpen.editingState.value,
                requestInputOnNextEdit = alreadyOpen.requestInputOnNextEdit,
                isSelected = selectedDocument === alreadyOpen,
                editImmediately = editImmediately,
                canWrite = alreadyOpen.externalCanWrite
            )
            alreadyOpen.editingState.value = session.isEditing
            alreadyOpen.requestInputOnNextEdit = session.requestInputOnNextEdit
            selectedDocument = alreadyOpen
            pendingExternalOpenUris.remove(uriKey)
            if (!alreadyOpen.externalCanWrite) {
                statusMessage = if (uri.scheme == "content") {
                    "Tệp được chia sẻ chỉ mở đọc. Dùng Lưu thành để tạo bản có thể chỉnh sửa."
                } else "Nguồn tệp chỉ cấp quyền đọc"
            }
            return
        }
        scope.launch {
            var temporaryBackingFile: File? = null
            try {
                val loaded = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val bytes = openStorageInputStream(uri)?.use { it.readBytes() }
                        ?: error("Không đọc được nội dung tệp")
                    val decoded = decodeTextBytes(bytes)
                    val backingFile = externalDocumentBackingFile(uri, context.cacheDir, bytes)
                    Triple(backingFile, decoded, if (uri.scheme == "file") sha256Bytes(bytes) else null)
                }
                if (uri.scheme == "content") temporaryBackingFile = loaded.first
                val canWrite = uri.scheme == "file" &&
                    (grantedWrite ?: loaded.first.canWrite()) && loaded.first.canWrite()
                val opened = tabs.firstOrNull { it.isExternal && it.externalUri == uri } ?: OpenDocument(
                    file = loaded.first,
                    title = displayEntryName(displayName, false),
                    savedText = mutableStateOf(loaded.second.first),
                    textState = mutableStateOf(loaded.second.first),
                    savedState = mutableStateOf(true),
                    editorTheme = mutableStateOf(themePrefs.getString("external_theme:$uriKey", "Default") ?: "Default"),
                    encoding = loaded.second.second,
                    isExternal = true,
                    externalUri = uri,
                    externalCanWrite = canWrite,
                    returnExternalFolder = externalFolder
                ).also { tabs.add(it) }

                if (requestId == externalOpenRequestId && selectedDocument == selectedAtRequest) {
                    opened.editingState.value = editImmediately && canWrite
                    opened.requestInputOnNextEdit = editImmediately && canWrite
                    selectedDocument = opened
                } else {
                    opened.editingState.value = false
                    opened.requestInputOnNextEdit = false
                }
                opened.externalContentHash = loaded.third
                if (!canWrite) {
                    statusMessage = if (uri.scheme == "content") {
                        "Tệp được chia sẻ chỉ mở đọc. Dùng Lưu thành để tạo bản có thể chỉnh sửa."
                    } else "Nguồn tệp chỉ cấp quyền đọc"
                }
                temporaryBackingFile = null
            } catch (error: Throwable) {
                if (error is kotlinx.coroutines.CancellationException) throw error
                if (requestId == externalOpenRequestId && selectedDocument == selectedAtRequest) {
                    statusMessage = error.message ?: "Không thể đọc tệp này"
                }
            } finally {
                pendingExternalOpenUris.remove(uriKey)
                if (uri.scheme == "content" && temporaryBackingFile != null &&
                    tabs.none { it.file == temporaryBackingFile }
                ) temporaryBackingFile?.delete()
            }
        }
    }

    fun openExternalDocument(item: File, grantedWrite: Boolean? = null, editImmediately: Boolean = false) {
        openExternalDocumentUri(item.uri, item.name, grantedWrite ?: item.canWrite(), editImmediately)
    }

    androidx.compose.runtime.LaunchedEffect(incomingUri) {
        val uri = incomingUri ?: return@LaunchedEffect
        try {
            if (uri.scheme != "content") error("MemoVault chỉ nhận tệp văn bản được chia sẻ từ ứng dụng khác")
            val displayName = context.contentResolver.query(
                uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null
            )?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }
                ?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                ?: "Memo.txt"
            val mimeType = context.contentResolver.getType(uri).orEmpty()
            if (!isSupportedSharedText(displayName, mimeType)) {
                error("MemoVault chỉ hỗ trợ mở tệp văn bản TXT")
            }
            val writeFlag = incomingFlags and android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION != 0
            val writePermission = context.checkUriPermission(
                uri, android.os.Process.myPid(), android.os.Process.myUid(),
                android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION
            ) == android.content.pm.PackageManager.PERMISSION_GRANTED
            val canWrite = writeFlag || writePermission
            openExternalDocumentUri(uri, displayName, canWrite)
        } catch (error: kotlinx.coroutines.CancellationException) {
            throw error
        } catch (error: Exception) {
            statusMessage = error.message ?: "Không thể mở tệp được chia sẻ"
        }
    }

    suspend fun saveDocument(doc: OpenDocument) {
        if (deleteInProgress || pasteInProgress) {
            statusMessage = "Đang thao tác tệp; hãy đợi hoàn tất trước khi lưu"
            return
        }
        if (doc.externalUri?.scheme == "content") {
            statusMessage = "Tệp được chia sẻ qua URI chỉ mở đọc. Hãy dùng Lưu thành để tạo bản có thể chỉnh sửa."
            return
        }
        try {
            doc.saveMutex.withLock {
                // Take the snapshot only after acquiring this document's save lock.
                // Queued saves must never write an older snapshot after a newer one.
                val text = doc.editor?.text?.toString() ?: doc.content?.toString() ?: doc.textState.value
                val encodingAtStart = doc.encoding
                val fileAtStart = doc.file
                val uriAtStart = doc.externalUri
                val expectedExternalHash = doc.externalContentHash
                val updatedExternalHash = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    val uri = uriAtStart
                    if (uri != null && uri.scheme == "file") {
                        val externalFile = File(uri.path ?: error("Không xác định được đường dẫn tệp ngoài"))
                        if (externalFile.canonicalFile != fileAtStart.canonicalFile ||
                            !externalFile.isFile || !isAllowedDevicePath(externalFile)
                        ) {
                            throw java.io.IOException("Tệp nguồn không còn ở vị trí hợp lệ. Nội dung chưa được ghi.")
                        }
                        stableFileCreationTime(externalFile)
                        saveTextSafely(externalFile, text, encodingAtStart, expectedExternalHash)
                        sha256File(externalFile)
                    } else {
                        stableFileCreationTime(fileAtStart)
                        saveTextSafely(fileAtStart, text, encodingAtStart)
                        null
                    }
                }
                if (uriAtStart?.scheme == "file") doc.externalContentHash = updatedExternalHash
                doc.savedText.value = text
                doc.savedEncoding = encodingAtStart
                val currentText = doc.editor?.text?.toString() ?: doc.content?.toString() ?: doc.textState.value
                val unchangedSinceSaveStarted =
                    isSameTextEncoding(doc.encoding, encodingAtStart) &&
                    currentText == text
                if (unchangedSinceSaveStarted) {
                    doc.textState.value = text
                    doc.savedState.value = true
                } else {
                    doc.savedState.value = false
                }
            }
        } catch (error: kotlinx.coroutines.CancellationException) {
            doc.savedState.value = false
            throw error
        } catch (error: Exception) {
            doc.savedState.value = false
            throw error
        }
    }

    fun isDocumentAtSavedSnapshot(doc: OpenDocument): Boolean {
        val currentText = doc.editor?.text?.toString() ?: doc.content?.toString() ?: doc.textState.value
        return currentText == doc.savedText.value && isSameTextEncoding(doc.encoding, doc.savedEncoding)
    }

    fun releaseDocumentResources(doc: OpenDocument) {
        doc.content?.release()
        doc.content = null
        if (doc.externalUri?.scheme == "content") doc.file.delete()
    }

    fun disposeDocument(doc: OpenDocument) {
        doc.isClosed = true
        if (doc.editor == null) releaseDocumentResources(doc)
    }

    fun closeTab(doc: OpenDocument) {
        if (!doc.savedState.value) {
            documentToClose = doc
            showUnsavedDialog = true
            return
        }
        val index = tabs.indexOf(doc)
        disposeDocument(doc)
        tabs.remove(doc)
        if (selectedDocument == doc) {
            selectedDocument = if (tabs.isEmpty()) null else tabs.getOrNull(index.coerceAtMost(tabs.lastIndex))
            val active = selectedDocument
            showExternal = active?.isExternal ?: doc.isExternal
            if (active?.isExternal == true && active.returnExternalFolder != null) externalFolder = active.returnExternalFolder
            else if (active == null && doc.isExternal && doc.returnExternalFolder != null) externalFolder = doc.returnExternalFolder
        }
    }

    fun exitCurrentDocument() {
        val doc = selectedDocument ?: return
        if (!doc.savedState.value) {
            documentToClose = doc
            showUnsavedDialog = true
        } else {
            selectedDocument = null
            showExternal = doc.isExternal
            if (doc.isExternal && doc.returnExternalFolder != null) externalFolder = doc.returnExternalFolder
        }
    }

    fun copyThemePrefsRecursively(source: File, target: File) {
        val editor = themePrefs.edit()
        var hasMetadata = false
        val copiedPins = mutableSetOf<String>()
        collectFileTreePathPairs(source, target).forEach { (oldPath, newPath) ->
            themePrefs.getString(oldPath.absolutePath, null)?.let {
                editor.putString(newPath.absolutePath, it)
                hasMetadata = true
            }
            themePrefs.getString("memo_icon:internal:${oldPath.absolutePath}", null)?.let {
                editor.putString("memo_icon:internal:${newPath.absolutePath}", it)
                hasMetadata = true
            }
            if (oldPath.isFile && isMemoPinned("internal:${oldPath.absolutePath}")) {
                copiedPins.add("internal:${newPath.absolutePath}")
            }
        }
        if (hasMetadata) editor.apply()
        if (copiedPins.isNotEmpty()) {
            pinnedMemoKeys = pinnedMemoKeys + copiedPins
            persistPinnedMemoKeys()
        }
    }

    fun moveThemePrefsRecursively(source: File, target: File) {
        val mappings = mutableListOf<Triple<String, String, String>>()
        collectFileTreePaths(target).forEach { newPath ->
            val relativePath = newPath.relativeTo(target).path
            val oldPath = if (relativePath.isEmpty() || relativePath == ".") source else File(source, relativePath)
            themePrefs.getString(oldPath.absolutePath, null)?.let { value ->
                mappings.add(Triple(oldPath.absolutePath, newPath.absolutePath, value))
            }
            themePrefs.getString("memo_icon:internal:${oldPath.absolutePath}", null)?.let { value ->
                mappings.add(Triple("memo_icon:internal:${oldPath.absolutePath}", "memo_icon:internal:${newPath.absolutePath}", value))
            }
        }
        val creationMappings = mutableListOf<Pair<String, String>>()
        collectFileTreePaths(target).forEach { newPath ->
            val relativePath = newPath.relativeTo(target).path
            val oldPath = if (relativePath.isEmpty() || relativePath == ".") source else File(source, relativePath)
            val oldKey = fileCreationTimeKey(oldPath.absolutePath)
            val newKey = fileCreationTimeKey(newPath.absolutePath)
            if (themePrefs.getLong(oldKey, 0L) > 0L) creationMappings.add(oldKey to newKey)
        }
        if (mappings.isNotEmpty() || creationMappings.isNotEmpty()) {
            val editor = themePrefs.edit()
            mappings.forEach { (oldKey, newKey, value) ->
                editor.remove(oldKey).putString(newKey, value)
            }
            creationMappings.forEach { (oldKey, newKey) ->
                val createdAt = themePrefs.getLong(oldKey, 0L)
                if (createdAt > 0L) editor.remove(oldKey).putLong(newKey, createdAt)
            }
            editor.apply()
        }
    }

    fun collectThemeKeysRecursively(source: File): List<String> =
        collectFileTreePaths(source).map { it.absolutePath }

    fun removeThemePrefs(keys: List<String>) {
        if (keys.isEmpty()) return
        val editor = themePrefs.edit()
        keys.forEach {
            editor.remove(it)
            editor.remove("memo_icon:internal:$it")
            editor.remove(fileCreationTimeKey(it))
        }
        editor.apply()
        val removedPins = keys.map { "internal:$it" }.toSet()
        if (pinnedMemoKeys.any { it in removedPins }) {
            pinnedMemoKeys = pinnedMemoKeys - removedPins
            persistPinnedMemoKeys()
        }
    }

    fun moveRecursivelySafe(source: File, target: File): Boolean {
        if (target.exists() || !isSafeInternalTreeForMutation(source, root) ||
            !isSafeChildPath(root, target.parentFile ?: return false, target) ||
            (source.isDirectory && isWithinDirectory(source, target))) return false
        // Internal Notes stays on one filesystem. The move refuses an existing
        // destination instead of relying on File.renameTo() overwrite semantics.
        return movePathWithoutReplacing(source, target)
    }

    suspend fun pasteClipboardAsync() {
        val cutMode = clipboardIsCut
        val internalClipboardSnapshot = clipboardFiles.toList()
        val externalClipboardSnapshot = clipboardExternalFiles.toList()
        if (internalClipboardSnapshot.isEmpty() && externalClipboardSnapshot.isEmpty()) return
        internalOpenRequestId++
        externalOpenRequestId++
        var success = 0
        var moveDeleteFailed = false
        var blockedReason: String? = null
        val completed = mutableListOf<File>()
        val completedExternal = mutableListOf<File>()
        pasteConflictNames.clear()
        if (showExternal && internalClipboardSnapshot.isNotEmpty()) {
            val destination = externalFolder
            val destinationPath = destination?.uri?.path?.let(::File)
            if (destination == null || destinationPath == null || !isAllowedDevicePath(destinationPath)) {
                statusMessage = "Chỉ có thể dán TXT bên trong Documents hoặc Download"
                return
            }
            internalClipboardSnapshot.forEach { src ->
                if (!src.isFile || !src.extension.equals("txt", true)) blockedReason = "Bộ nhớ thiết bị chỉ nhận tệp TXT"
                else if (cutMode && tabs.any { it.file.absolutePath == src.absolutePath }) blockedReason = "Hãy đóng tệp ${src.name} trước khi di chuyển"
                else if (destination.findFile(src.name) != null) pasteConflictNames.add(src.name)
                else {
                    var createdTarget: File? = null
                    val copied = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { runCatching {
                        val targetFile = File(destinationPath, src.name)
                        check(isSafeChildName(src.name) && !java.nio.file.Files.isSymbolicLink(targetFile.toPath()) && isAllowedDevicePath(targetFile) &&
                            runCatching { targetFile.canonicalFile.parentFile == destinationPath.canonicalFile }.getOrDefault(false)
                        ) { "Đường dẫn đích không hợp lệ" }
                        check(copyStreamToNewFileSafely(targetFile) { src.inputStream() }) {
                            "Không thể sao chép đầy đủ tệp đích"
                        }
                        createdTarget = targetFile
                        true
                    }.getOrElse { false } }
                    if (copied) {
                        success++
                        val targetUri = createdTarget?.uri
                        val sourceTheme = themePrefs.getString(src.absolutePath, null)
                        val sourceIcon = themePrefs.getString("memo_icon:internal:${src.absolutePath}", null)
                        if (targetUri != null) {
                            val editor = themePrefs.edit()
                            sourceTheme?.let { editor.putString("external_theme:$targetUri", it) }
                            sourceIcon?.let { editor.putString("memo_icon:external:$targetUri", it) }
                            editor.apply()
                            if (isMemoPinned("internal:${src.absolutePath}")) {
                                pinnedMemoKeys = pinnedMemoKeys + "external:$targetUri"
                                persistPinnedMemoKeys()
                            }
                        }
                        val sourceCreatedAt = if (cutMode) stableFileCreationTime(src) else null
                        completed.add(src)
                        if (cutMode) {
                            if (kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { src.delete() }) {
                                val metadataEditor = themePrefs.edit()
                                    .remove(src.absolutePath)
                                    .remove("memo_icon:internal:${src.absolutePath}")
                                    .remove(fileCreationTimeKey(src.absolutePath))
                                if (sourceCreatedAt != null && createdTarget != null) {
                                    metadataEditor.putLong(fileCreationTimeKey(createdTarget!!.absolutePath), sourceCreatedAt)
                                }
                                metadataEditor.apply()
                                pinnedMemoKeys = pinnedMemoKeys - "internal:${src.absolutePath}"
                                persistPinnedMemoKeys()
                            } else moveDeleteFailed = true
                        }
                    }
                }
            }
            clipboardFiles.removeAll(completed.toSet())
        } else if (showExternal && externalClipboardSnapshot.isNotEmpty()) {
            val destination = externalFolder
            val destinationPath = destination?.uri?.path?.let(::File)
            if (destination == null || destinationPath == null || !isAllowedDevicePath(destinationPath)) {
                statusMessage = "Chỉ có thể dán bên trong Documents hoặc Download"
                return
            }
            externalClipboardSnapshot.forEach { src ->
                val sourcePath = src.uri.path?.let(::File)
                val name = sourcePath?.name ?: src.name ?: "Mục"
                val openSource = tabs.any { doc ->
                    doc.isExternal && doc.externalUri?.path?.let { openPath ->
                        openPath == sourcePath?.absolutePath ||
                            (sourcePath?.isDirectory == true && openPath.startsWith(sourcePath.absolutePath.trimEnd(File.separatorChar) + File.separator))
                    } == true
                }
                val target = File(destinationPath, name)
                when {
                    sourcePath == null || !isAllowedDevicePath(sourcePath) || isExternalRootFolder(sourcePath) ->
                        blockedReason = "Nguồn không nằm trong Documents hoặc Download"
                    sourcePath.isFile && !sourcePath.extension.equals("txt", true) ->
                        blockedReason = "Chỉ hỗ trợ tệp TXT và thư mục"
                    cutMode && openSource ->
                        blockedReason = "Hãy đóng các tệp đang mở trong ${name} trước khi di chuyển"
                    destination.findFile(name) != null -> pasteConflictNames.add(name)
                    sourcePath.isDirectory && runCatching { destinationPath.canonicalPath.startsWith(sourcePath.canonicalPath + File.separator) }.getOrDefault(true) ->
                        blockedReason = "Không thể dán thư mục vào bên trong chính nó"
                    !isSafeChildName(name) || !isAllowedDevicePath(target) ||
                        java.nio.file.Files.isSymbolicLink(target.toPath()) ||
                        !runCatching { target.canonicalFile.parentFile == destinationPath.canonicalFile }.getOrDefault(false) ->
                        blockedReason = "Đường dẫn đích không hợp lệ"
                    else -> {
                        if (cutMode) {
                            // A move needs a stable pre-move path list for metadata migration.
                            val pathsBefore = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { externalTreePaths(sourcePath) }
                            if (pathsBefore == null) {
                                blockedReason = "Không thể truy cập đầy đủ nội dung ${name}"
                            } else {
                                val sourceWasDirectory = sourcePath.isDirectory
                                val moved = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    movePathWithoutReplacing(sourcePath, target)
                                }
                                if (moved) {
                                    migrateExternalMetadata(sourcePath, target, pathsBefore, sourceWasDirectory)
                                    completedExternal.add(src)
                                    success++
                                } else blockedReason = "Không thể di chuyển ${name}"
                            }
                        } else {
                            // The safe-copy routine performs its own complete preflight.
                            // Avoid walking the same source tree twice before that copy.
                            val copied = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { copyExternalTreeSafely(sourcePath, target) }
                            if (copied) {
                                copyExternalMetadata(sourcePath, target)
                                completedExternal.add(src)
                                success++
                            } else blockedReason = "Không thể sao chép ${name}"
                        }
                    }
                }
            }
            clipboardExternalFiles.removeAll(completedExternal.toSet())
        } else if (!showExternal && externalClipboardSnapshot.isNotEmpty()) {
            externalClipboardSnapshot.forEach { src ->
                val sourceFile = src.uri.takeIf { it.scheme == "file" }?.path?.let(::File)
                val name = src.name ?: "Memo.txt"
                val dst = File(currentFolder, name)
                val openSource = tabs.any { it.isExternal && it.externalUri == src.uri }
                if (cutMode && openSource) blockedReason = "Hãy đóng tệp ${name} trước khi di chuyển"
                else if (dst.exists()) pasteConflictNames.add(name)
                else if (!isSafeChildName(name) || !isSafeChildPath(root, currentFolder, dst)) blockedReason = "Đường dẫn đích không hợp lệ"
                else {
                    val copied = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        copyStreamToNewFileSafely(dst) {
                            openStorageInputStream(src.uri) ?: error("Không đọc được tệp nguồn")
                        }
                    }
                    if (copied) {
                        success++
                        val oldUri = src.uri
                        val editor = themePrefs.edit()
                        themePrefs.getString("external_theme:$oldUri", null)?.let { editor.putString(dst.absolutePath, it) }
                        themePrefs.getString("memo_icon:external:$oldUri", null)?.let { editor.putString("memo_icon:internal:${dst.absolutePath}", it) }
                        editor.apply()
                        if (isMemoPinned("external:$oldUri")) {
                            pinnedMemoKeys = pinnedMemoKeys + "internal:${dst.absolutePath}"
                            persistPinnedMemoKeys()
                        }
                        val sourceCreatedAt = if (cutMode) sourceFile?.let(::stableFileCreationTime) else null
                        completedExternal.add(src)
                        if (cutMode) {
                            if (kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { src.delete() }) {
                                val metadataEditor = themePrefs.edit()
                                    .remove("external_theme:$oldUri")
                                    .remove("memo_icon:external:$oldUri")
                                sourceFile?.let { metadataEditor.remove(fileCreationTimeKey(it.absolutePath)) }
                                if (sourceCreatedAt != null) {
                                    metadataEditor.putLong(fileCreationTimeKey(dst.absolutePath), sourceCreatedAt)
                                }
                                metadataEditor.apply()
                                pinnedMemoKeys = pinnedMemoKeys - "external:$oldUri"
                                persistPinnedMemoKeys()
                            } else moveDeleteFailed = true
                        }
                    }
                }
            }
            clipboardExternalFiles.removeAll(completedExternal.toSet())
        } else if (!showExternal && internalClipboardSnapshot.isNotEmpty()) {
            internalClipboardSnapshot.forEach { src ->
                val dst = File(currentFolder, src.name)
                val sourceWasDirectory = src.isDirectory
                val affectedDocs = tabs.filter { doc -> isSameOrDescendantPath(src, doc.file) }
                val dirtyCut = cutMode && affectedDocs.any { !it.savedState.value }
                val savingCut = cutMode && affectedDocs.any { it.saveMutex.isLocked }
                val openFolderCut = cutMode && src.isDirectory && affectedDocs.isNotEmpty()
                if (openFolderCut) blockedReason = "Hãy đóng các ghi chú đang mở trong thư mục ${src.name} trước khi di chuyển"
                else if (savingCut) blockedReason = "Đang lưu một ghi chú trong ${src.name}; hãy thử lại sau"
                else if (dirtyCut) blockedReason = "Hãy lưu hoặc đóng ${src.name} trước khi di chuyển"
                else if (dst.exists()) pasteConflictNames.add(src.name)
                else if (!isSafeChildName(src.name) || !isSafeChildPath(root, currentFolder, dst)) blockedReason = "Đường dẫn đích không hợp lệ"
                else if (kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { if (cutMode) moveRecursivelySafe(src, dst) else copyFileTreeSafely(src, dst, root) }) {
                    success++; completed.add(src)
                    if (cutMode) {
                        moveThemePrefsRecursively(src, dst)
                        migratePinnedMemoKeys("internal:" + src.absolutePath, "internal:" + dst.absolutePath, sourceWasDirectory)
                        affectedDocs.forEach { doc ->
                            val relative = doc.file.relativeTo(src).path
                            val newFile = if (relative == ".") dst else File(dst, relative)
                            doc.file = newFile
                            doc.title = displayEntryName(newFile.name, false)
                        }
                    } else copyThemePrefsRecursively(src, dst)
                }
            }
            clipboardFiles.removeAll(completed.toSet())
        }
        if (clipboardFiles.isEmpty() && clipboardExternalFiles.isEmpty()) clipboardIsCut = false
        statusMessage = when {
            success > 0 && moveDeleteFailed -> "Đã sao chép $success mục nhưng chưa xóa được một số bản gốc"
            success > 0 && blockedReason != null -> "Đã dán $success mục; $blockedReason"
            success > 0 -> "Đã dán $success mục"
            pasteConflictNames.isNotEmpty() -> "Có tệp trùng tên"
            else -> blockedReason ?: "Không thể dán: thao tác thất bại"
        }
        if (pasteConflictNames.isNotEmpty()) showPasteConflictDialog = true
        selectedFiles.clear(); refreshKey++
    }

    fun pasteClipboard() {
        if (pasteInProgress || deleteInProgress || (clipboardFiles.isEmpty() && clipboardExternalFiles.isEmpty())) return
        pasteInProgress = true
        scope.launch {
            try {
                pasteClipboardAsync()
            } finally {
                pasteInProgress = false
            }
        }
    }

    fun canMutateFiles(): Boolean {
        if (pasteInProgress || deleteInProgress) {
            statusMessage = "Đang xử lý thao tác tệp; hãy đợi hoàn tất"
            return false
        }
        return true
    }

    fun createItem() {
        if (!canMutateFiles()) return
        val name = newName.trim()
        if (name.isBlank()) return
        val mode = createMode ?: return
        if (showExternal) {
            val parent = externalFolder?.uri?.path?.let(::File)
            if (parent == null || !isAllowedDevicePath(parent)) {
                statusMessage = "Chỉ có thể thao tác bên trong Documents hoặc Download"
            } else {
                val safeName = if (mode == CreateMode.FILE && !name.endsWith(".txt", true)) "$name.txt" else name
                val target = File(parent, safeName)
                if (mode == CreateMode.FOLDER && isReservedRecycleFolderName(safeName)) {
                    statusMessage = "Tên thư mục này được dành riêng"
                } else if (!isSafeChildName(safeName) || java.nio.file.Files.isSymbolicLink(target.toPath()) || !isAllowedDevicePath(target) ||
                    runCatching { target.canonicalFile.parentFile == parent.canonicalFile }.getOrDefault(false).not()
                ) statusMessage = "Tên không hợp lệ"
                else if (target.exists()) statusMessage = "Tên đã tồn tại"
                else if (mode == CreateMode.FOLDER) {
                    if (!target.mkdir()) statusMessage = "Không thể tạo thư mục tại vị trí này"
                    else statusMessage = "Đã tạo thư mục"
                } else if (target.createNewFile()) {
                    openExternalDocument(target, grantedWrite = true, editImmediately = true)
                } else statusMessage = "Không thể tạo ghi chú tại vị trí này"
            }
        } else {
            val safeName = when (mode) {
                CreateMode.FILE -> if (name.endsWith(".txt", true)) name else "$name.txt"
                CreateMode.FOLDER -> name
            }
            val target = File(currentFolder, safeName)
            if (mode == CreateMode.FOLDER && isReservedRecycleFolderName(safeName)) {
                statusMessage = "Tên thư mục này được dành riêng"
            } else if (!isSafeChildName(safeName) || !isSafeChildPath(root, currentFolder, target)) {
                statusMessage = "Tên không hợp lệ"
            } else if (!target.exists()) {
                if (mode == CreateMode.FILE) {
                    target.parentFile?.mkdirs()
                    if (target.createNewFile()) openFile(target, editImmediately = true)
                    else statusMessage = "Không thể tạo ghi chú"
                } else if (!target.mkdir()) statusMessage = "Không thể tạo thư mục"
            } else statusMessage = "Tên đã tồn tại"
        }
        refreshKey++
        createMode = null
        newName = ""
    }

    BackHandler(enabled = selectedDocument != null || showExternal || currentFolder != root || selectedFiles.isNotEmpty() || selectedExternalFiles.isNotEmpty() || clipboardFiles.isNotEmpty() || clipboardExternalFiles.isNotEmpty() || showActionMenu || showSortMenu) {
        when {
            showSortMenu -> showSortMenu = false
            showActionMenu || selectedFiles.isNotEmpty() || selectedExternalFiles.isNotEmpty() -> {
                selectedFiles.clear()
                selectedExternalFiles.clear()
                showActionMenu = false
            }
            selectedDocument != null -> exitCurrentDocument()
            clipboardFiles.isNotEmpty() || clipboardExternalFiles.isNotEmpty() -> {
                if (canMutateFiles()) {
                    clipboardFiles.clear(); clipboardExternalFiles.clear(); clipboardIsCut = false
                    statusMessage = "Đã hủy thao tác sao chép/cắt"
                }
            }
            showExternal -> {
                val folder = externalFolder
                if (folder != null && externalRoot != null && folder.uri != externalRoot!!.uri) {
                    setExternalFolder(folder.parentFile ?: externalRoot)
                    externalQuery = ""
                } else {
                    showExternal = false
                    setExternalFolder(externalRoot)
                    externalQuery = ""
                }
            }
            currentFolder != root -> currentFolder = currentFolder.parentFile ?: root
        }
    }

    Scaffold(
        containerColor = appSurfaceColor,
        floatingActionButton = {
            if (selectedDocument == null && (!showExternal || (externalFolder != null && externalFolder?.uri != externalRoot?.uri))) {
                FloatingActionButton(
                    onClick = { createMode = CreateMode.FILE },
                    modifier = Modifier.padding(end = 14.dp, bottom = 18.dp),
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) { Text("📝", fontSize = 21.sp) }
            }
        },
        topBar = {
            Column {
                if (selectedDocument == null) {
                    TopAppBar(
                        title = {
                            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                                Text("MemoVault", fontWeight = FontWeight.SemiBold)
                                Text(
                                    if (showExternal) "Bộ nhớ thiết bị" else "Không gian ghi chú",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = appThemeOnAccent.copy(alpha = 0.86f)
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = appBarColor,
                            titleContentColor = appThemeOnAccent,
                            actionIconContentColor = appThemeOnAccent
                        ),
                        actions = {
                            IconButton(onClick = {
                                appSettingsSnapshot = AppSettingsSnapshot(darkTheme, appTheme, defaultMemoIcon, defaultFolderIcon)
                                showAppSettings = true
                            }) { Icon(Icons.Default.Settings, contentDescription = "Cài đặt chung") }
                            IconButton(onClick = {
                                if (!gridMode) { gridMode = true; gridColumns = 2 }
                                else if (gridColumns < 4) gridColumns += 1
                                else gridMode = false
                            }) {
                                Box(Modifier.size(24.dp), contentAlignment = Alignment.Center) {
                                    Icon(
                                        if (gridMode) Icons.Default.GridView else Icons.Default.List,
                                        modifier = Modifier.fillMaxSize(),
                                        contentDescription = if (!gridMode) "Danh sách; chạm để chuyển sang lưới 2 cột" else "Lưới $gridColumns cột; chạm để chuyển chế độ"
                                    )
                                    if (gridMode) Box(Modifier.align(Alignment.BottomEnd).size(12.dp).background(appBarColor), contentAlignment = Alignment.Center) {
                                        Text(gridColumns.toString(), style = MaterialTheme.typography.labelSmall, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = appThemeOnAccent)
                                    }
                                }
                            }
                            if (!showExternal || (externalFolder != null && externalFolder?.uri != externalRoot?.uri)) {
                                IconButton(onClick = { createMode = CreateMode.FOLDER }) { Icon(Icons.Default.CreateNewFolder, contentDescription = "Tạo thư mục") }
                            }
                        }
                    )
                }
                if (tabs.isNotEmpty() && selectedDocument == null) {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val tabWidth = ((maxWidth - 26.dp) / 3).coerceAtLeast(96.dp)
                        Row(
                            modifier = Modifier.fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .horizontalScroll(rememberScrollState())
                                .padding(horizontal = 8.dp, vertical = 2.dp),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            tabs.forEach { tab ->
                                val isActiveTab = selectedDocument == tab
                                val tabAccent = if (darkTheme) MaterialTheme.colorScheme.outline else themeAccent(tab.editorTheme.value, appThemeAccent)
                                Surface(
                                    modifier = Modifier.width(tabWidth),
                                    shape = RoundedCornerShape(13.dp),
                                    color = if (isActiveTab && !darkTheme) tabAccent.copy(alpha = 0.16f)
                                    else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(
                                        width = if (isActiveTab) 1.2.dp else 0.8.dp,
                                        color = if (isActiveTab && !darkTheme) tabAccent.copy(alpha = 0.9f)
                                        else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.9f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(start = 7.dp, end = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = tab.title + if (!tab.savedState.value) " •" else "",
                                            modifier = Modifier.weight(1f).clickable { if (canMutateFiles()) selectedDocument = tab }.padding(vertical = 5.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        IconButton(onClick = { if (canMutateFiles()) closeTab(tab) }, modifier = Modifier.size(23.dp)) {
                                            Icon(Icons.Default.Close, contentDescription = "Đóng thẻ", modifier = Modifier.size(13.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                }
                val activeDoc = selectedDocument
                if (activeDoc != null) {
                    val toolbarPalette = fileThemePalette(activeDoc.editorTheme.value, darkTheme, appSurfaceColor, appThemeAccent)
                    Column(
                        modifier = Modifier.fillMaxWidth().background(toolbarPalette.toolbarBackground)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(34.dp)
                                .padding(horizontal = 10.dp, vertical = 0.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(7.dp)
                        ) {
                            IconButton(onClick = { exitCurrentDocument() }, modifier = Modifier.size(32.dp)) {
                                Icon(LucideIcons.ArrowLeft, contentDescription = "Thoát tệp về danh sách", tint = toolbarPalette.text, modifier = Modifier.size(18.dp))
                            }
                            Box(Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier.weight(1f).fillMaxWidth()
                                            .clickable { showOpenFilesMenu = true }
                                            .padding(vertical = 5.dp),
                                        contentAlignment = Alignment.CenterStart
                                    ) {
                                        Text(
                                            activeDoc.title,
                                            modifier = Modifier.fillMaxWidth(),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 16.sp, lineHeight = 20.sp),
                                            fontWeight = FontWeight.SemiBold,
                                            color = if (darkTheme) toolbarPalette.text else themeTileColors(activeDoc.editorTheme.value, appThemeAccent).first
                                        )
                                    }
                                    Box {
                                        IconButton(
                                            onClick = { showDocumentActionsMenu = true },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(LucideIcons.ChevronDown, contentDescription = "Thao tác với tệp", tint = toolbarPalette.accent, modifier = Modifier.size(20.dp))
                                        }
                                        DropdownMenu(
                                            expanded = showDocumentActionsMenu,
                                            onDismissRequest = { showDocumentActionsMenu = false },
                                            containerColor = MaterialTheme.colorScheme.surface,
                                            tonalElevation = 0.dp
                                        ) {
                                            val documentPinKey = if (activeDoc.isExternal) "external:${activeDoc.externalUri ?: activeDoc.file.uri}" else "internal:${activeDoc.file.absolutePath}"
                                            val documentIsPinned = isMemoPinned(documentPinKey)
                                            DropdownMenuItem(
                                                text = { Text(if (documentIsPinned) "Bỏ ghim" else "Ghim") },
                                                onClick = {
                                                    if (canMutateFiles()) {
                                                        val nowPinned = toggleMemoPin(documentPinKey)
                                                        statusMessage = if (nowPinned) "Đã ghim ghi chú" else "Đã bỏ ghim ghi chú"
                                                        showDocumentActionsMenu = false
                                                    }
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Đổi tên") },
                                                onClick = {
                                                    showDocumentActionsMenu = false
                                                    if (!canMutateFiles()) {
                                            Unit
                                        } else if (activeDoc.externalUri?.scheme == "content") {
                                                        statusMessage = "Tệp được chia sẻ chỉ mở đọc; không hỗ trợ đổi tên trực tiếp."
                                                        } else if (activeDoc.isExternal) {
                                                        renameExternalFile = activeDoc.file
                                                        renameExternalInput = activeDoc.title.removeSuffix(".txt").removeSuffix(".TXT")
                                                    } else {
                                                        actionFile = activeDoc.file
                                                        actionInput = activeDoc.title.removeSuffix(".txt").removeSuffix(".TXT")
                                                        fileAction = FileAction.RENAME
                                                    }
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Di chuyển") },
                                                onClick = {
                                                    showDocumentActionsMenu = false
                                                    if (!canMutateFiles()) {
                                                        Unit
                                                    } else if (activeDoc.externalUri?.scheme == "content") {
                                                        statusMessage = "Tệp được chia sẻ chỉ mở đọc; hãy dùng Lưu thành để tạo bản có thể di chuyển."
                                                        } else if (!activeDoc.savedState.value) {
                                                        statusMessage = "Hãy lưu tệp trước khi di chuyển"
                                                    } else {
                                                        clipboardFiles.clear()
                                                        clipboardExternalFiles.clear()
                                                        if (activeDoc.isExternal) clipboardExternalFiles.add(activeDoc.file)
                                                        else clipboardFiles.add(activeDoc.file)
                                                        clipboardIsCut = true
                                                        val wasExternal = activeDoc.isExternal
                                                        closeTab(activeDoc)
                                                        selectedDocument = null
                                                        showExternal = wasExternal
                                                        if (wasExternal && activeDoc.returnExternalFolder != null) externalFolder = activeDoc.returnExternalFolder
                                                        statusMessage = "Đã chuẩn bị di chuyển. Mở thư mục đích rồi chọn Dán."
                                                    }
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Thông tin") },
                                                onClick = {
                                                    showDocumentActionsMenu = false
                                                    if (activeDoc.externalUri?.scheme == "content") infoProviderDocument = activeDoc
                                                    else if (activeDoc.isExternal) infoExternal = activeDoc.file else infoFile = activeDoc.file
                                                }
                                            )
                                            DropdownMenuItem(
                                                text = { Text("Xóa") },
                                                onClick = {
                                                    showDocumentActionsMenu = false
                                                    if (activeDoc.externalUri?.scheme == "content") {
                                                        statusMessage = "Tệp được chia sẻ chỉ mở đọc; không hỗ trợ xóa trực tiếp."
                                                        } else if (!activeDoc.savedState.value) {
                                                        statusMessage = "Hãy lưu hoặc đóng tệp chưa lưu trước khi xóa"
                                                    } else {
                                                        val wasExternal = activeDoc.isExternal
                                                        closeTab(activeDoc)
                                                        selectedDocument = null
                                                        showExternal = wasExternal
                                                        if (wasExternal) {
                                                            selectedExternalFiles.clear()
                                                            selectedExternalFiles.add(activeDoc.file)
                                                            showExternalBulkDeleteConfirm = true
                                                        } else {
                                                            selectedFiles.clear()
                                                            selectedFiles.add(activeDoc.file)
                                                            showBulkDeleteConfirm = true
                                                        }
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                                DropdownMenu(
                                    expanded = showOpenFilesMenu,
                                    onDismissRequest = { showOpenFilesMenu = false },
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp
                                ) {
                                    tabs.forEach { tab ->
                                        DropdownMenuItem(
                                            text = {
                                                Text(
                                                    tab.title + if (!tab.savedState.value) " •" else "",
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            },
                                            onClick = {
                                                selectedDocument = tab
                                                showOpenFilesMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            Text(
                                if (activeDoc.isExternal && !activeDoc.externalCanWrite) "CHỈ ĐỌC" else if (isEditing) "CHỈNH SỬA" else "ĐỌC",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, letterSpacing = 0.4.sp, fontWeight = FontWeight.SemiBold),
                                color = toolbarPalette.text,
                                modifier = Modifier.clip(RoundedCornerShape(50)).background(toolbarPalette.accent.copy(alpha = 0.12f))
                                    .padding(horizontal = 9.dp, vertical = 6.dp)
                            )
                        }
                        HorizontalDivider(color = toolbarPalette.divider)
                        Row(
                            modifier = Modifier.fillMaxWidth().height(32.dp)
                                .padding(horizontal = 10.dp, vertical = 0.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(1.dp)
                        ) {
                            activeDoc.editorRevision.value
                            IconButton(onClick = { showMemoIconPicker = true }, modifier = Modifier.size(32.dp)) {
                                Icon(LucideIcons.Image, contentDescription = "Chọn biểu tượng cho ghi chú", tint = toolbarPalette.accent, modifier = Modifier.size(16.dp))
                            }
                            Box(Modifier.padding(horizontal = 3.dp).width(1.dp).height(18.dp).background(toolbarPalette.divider))
                            IconButton(enabled = !activeDoc.isExternal || activeDoc.externalCanWrite, onClick = {
                                scope.launch {
                                    runCatching { saveDocument(activeDoc) }
                                        .onSuccess {
                                            statusMessage = if (activeDoc.savedState.value) "Đã lưu"
                                                else "Có chỉnh sửa mới phát sinh trong lúc lưu. Bạn hãy lưu lại."
                                        }
                                        .onFailure { statusMessage = "Lưu tệp thất bại: ${it.message ?: "không rõ nguyên nhân"}" }
                                }
                            }, modifier = Modifier.size(32.dp)) {
                                Icon(LucideIcons.Save, contentDescription = "Lưu", tint = toolbarPalette.accent, modifier = Modifier.size(16.dp))
                            }
                            Text(
                                if (activeDoc.savedState.value) "Đã lưu" else "Chưa lưu",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp, fontWeight = FontWeight.Medium),
                                color = if (activeDoc.savedState.value) toolbarPalette.saved else toolbarPalette.unsaved,
                                maxLines = 1
                            )
                            Spacer(Modifier.weight(1f))
                            IconButton(enabled = activeDoc.editor?.canUndo() == true && isEditing, onClick = {
                                activeDoc.editor?.undo()
                                activeDoc.editor?.text?.toString()?.let {
                                    activeDoc.textState.value = it
                                    activeDoc.savedState.value = it == activeDoc.savedText.value && isSameTextEncoding(activeDoc.encoding, activeDoc.savedEncoding)
                                }
                            }, modifier = Modifier.size(32.dp)) {
                                Icon(LucideIcons.Undo2, contentDescription = "Hoàn tác", tint = if (activeDoc.editor?.canUndo() == true && isEditing) toolbarPalette.text else toolbarPalette.text.copy(alpha = 0.38f), modifier = Modifier.size(16.dp))
                            }
                            IconButton(enabled = activeDoc.editor?.canRedo() == true && isEditing, onClick = {
                                activeDoc.editor?.redo()
                                activeDoc.editor?.text?.toString()?.let {
                                    activeDoc.textState.value = it
                                    activeDoc.savedState.value = it == activeDoc.savedText.value && isSameTextEncoding(activeDoc.encoding, activeDoc.savedEncoding)
                                }
                            }, modifier = Modifier.size(32.dp)) {
                                Icon(LucideIcons.Redo2, contentDescription = "Làm lại", tint = if (activeDoc.editor?.canRedo() == true && isEditing) toolbarPalette.text else toolbarPalette.text.copy(alpha = 0.38f), modifier = Modifier.size(16.dp))
                            }
                            Box(Modifier.padding(horizontal = 3.dp).width(1.dp).height(18.dp).background(toolbarPalette.divider))
                            IconButton(enabled = !activeDoc.isExternal || activeDoc.externalCanWrite, onClick = { isEditing = !isEditing }, modifier = Modifier.size(32.dp)) {
                                Icon(LucideIcons.Pencil, contentDescription = if (isEditing) "Kết thúc chỉnh sửa" else "Chỉnh sửa", tint = toolbarPalette.accent, modifier = Modifier.size(16.dp))
                            }
                            Box(Modifier.padding(horizontal = 3.dp).width(1.dp).height(18.dp).background(toolbarPalette.divider))
                            IconButton(onClick = { showFindDialog = true; findQuery = "" }, modifier = Modifier.size(32.dp)) {
                                Icon(LucideIcons.Search, contentDescription = "Tìm và thay thế", tint = toolbarPalette.text, modifier = Modifier.size(16.dp))
                            }
                            if (searchActive && activeDoc.searchResultCount.value > 0) {
                                IconButton(onClick = {
                                    activeDoc.editor?.searcher?.gotoPrevious()
                                    searchResultIndex = runCatching { (activeDoc.editor?.searcher?.currentMatchedPositionIndex ?: -1) + 1 }.getOrDefault(0)
                                }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.KeyboardArrowUp, contentDescription = "Kết quả trước", tint = toolbarPalette.text, modifier = Modifier.size(16.dp))
                                }
                                Text(
                                    "${searchResultIndex.coerceAtLeast(1)}/${activeDoc.searchResultCount.value}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = toolbarPalette.secondaryText,
                                    maxLines = 1
                                )
                                IconButton(onClick = {
                                    activeDoc.editor?.searcher?.gotoNext()
                                    searchResultIndex = runCatching { (activeDoc.editor?.searcher?.currentMatchedPositionIndex ?: -1) + 1 }.getOrDefault(0)
                                }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.KeyboardArrowDown, contentDescription = "Kết quả tiếp", tint = toolbarPalette.text, modifier = Modifier.size(16.dp))
                                }
                                IconButton(onClick = {
                                    activeDoc.editor?.searcher?.stopSearch()
                                    activeDoc.searchResultCount.value = 0
                                    searchActive = false
                                    searchResultIndex = 0
                                }, modifier = Modifier.size(32.dp)) {
                                    Icon(Icons.Default.Close, contentDescription = "Bỏ đánh dấu", tint = toolbarPalette.text, modifier = Modifier.size(16.dp))
                                }
                            }
                            Box(Modifier.padding(horizontal = 3.dp).width(1.dp).height(18.dp).background(toolbarPalette.divider))
                            IconButton(onClick = {
                                editorSettingsSnapshot = EditorSettingsSnapshot(
                                    selectedDocument, showLineNumbers, fontSize, fontFamily, selectedDocument?.editorTheme?.value, savedThemes.toList()
                                )
                                showEditorSettings = true
                            }, modifier = Modifier.size(32.dp)) {
                                Icon(LucideIcons.Palette, contentDescription = "Tùy chỉnh giao diện", tint = toolbarPalette.accent, modifier = Modifier.size(16.dp))
                            }
                        }
                        HorizontalDivider(color = toolbarPalette.divider)
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().background(appSurfaceColor).padding(padding)) {
            val doc = selectedDocument
            if (doc != null) {
                val themeId = doc.editorTheme.value.substringBefore("|")
                val photoParts = doc.editorTheme.value.split("|")
                val photoPath = if (themeId == "Photo") photoParts.getOrNull(1) else null
                val photoScale = photoParts.getOrNull(3)?.toFloatOrNull()?.coerceIn(1f, 2.5f) ?: 1f
                val photoPanX = photoParts.getOrNull(4)?.toFloatOrNull()?.coerceIn(-1f, 1f) ?: 0f
                val photoPanY = photoParts.getOrNull(5)?.toFloatOrNull()?.coerceIn(-1f, 1f) ?: 0f
                val photoDim = photoParts.getOrNull(6)?.toFloatOrNull()?.coerceIn(0f, 0.65f) ?: 0.18f
                val photoBrightness = photoParts.getOrNull(10)?.toFloatOrNull()?.coerceIn(-0.90f, 0.90f) ?: -photoDim
                val photoBlur = if (photoParts.getOrNull(11) == "blur-v1") photoParts.getOrNull(9)?.toFloatOrNull()?.coerceIn(0f, 24f) ?: 0f else 0f
                val editorPalette = fileThemePalette(doc.editorTheme.value, darkTheme, MaterialTheme.colorScheme.background, appThemeAccent)
                val editorColors = editorPalette.background to editorPalette.text
                val photoBitmap = remember(photoPath) { photoPath?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() } }
                Surface(modifier = Modifier.fillMaxSize(), color = editorColors.first) {
                    BoxWithConstraints(Modifier.fillMaxSize()) {
                        // Capture this document's original photo viewport before the IME resizes
                        // the window. Keep that exact height while the keyboard is visible; the
                        // window clips the lower part naturally instead of scaling the image.
                        val photoViewportSize = remember(doc, photoPath) {
                            androidx.compose.ui.unit.DpSize(maxWidth, maxHeight)
                        }
                        if (photoBitmap != null) {
                            Box(Modifier.fillMaxSize()) {
                                PhotoThemeImage(
                                    photoBitmap, photoScale, photoPanX, photoPanY, photoBlur,
                                    Modifier.fillMaxSize(), fixedViewport = photoViewportSize
                                )
                                if (photoBrightness < 0f) {
                                    Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = -photoBrightness)))
                                } else if (photoBrightness > 0f) {
                                    Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = photoBrightness)))
                                }
                            }
                        }
                        val soraColorScheme = remember(doc, doc.editorTheme.value, editorColors.first, editorColors.second) {
                            memoVaultEditorColorScheme(editorColors.second, themeAccent(doc.editorTheme.value, appThemeAccent))
                        }
                        fun activateEditorInput(editor: CodeEditor) {
                            editor.post {
                                if (editor.isAttachedToWindow && editor.isEditable) {
                                    editor.requestFocusFromTouch()
                                    editor.showSoftInput()
                                }
                            }
                        }
                        fun activateEditorInputIfRequested(editor: CodeEditor) {
                            if (doc.requestInputOnNextEdit && editor.isEditable) {
                                doc.requestInputOnNextEdit = false
                                activateEditorInput(editor)
                            }
                        }
                        key(doc) {
                            AndroidView(
                                modifier = Modifier.fillMaxSize().imePadding().padding(start = 16.dp, end = 14.dp, top = 16.dp, bottom = 40.dp),
                                factory = { viewContext ->
                                    MemoVaultCodeEditor(viewContext).apply {
                                        val retainedContent = doc.content ?: Content(doc.textState.value)
                                        setText(retainedContent, true, null)
                                        doc.content = retainedContent
                                        val selectionLeftLine = doc.selectionLeftLine
                                        val selectionLeftColumn = doc.selectionLeftColumn
                                        val selectionRightLine = doc.selectionRightLine
                                        val selectionRightColumn = doc.selectionRightColumn
                                        if (selectionLeftLine != null && selectionLeftColumn != null &&
                                            selectionRightLine != null && selectionRightColumn != null
                                        ) {
                                            val lastLine = (retainedContent.lineCount - 1).coerceAtLeast(0)
                                            val safeLeftLine = selectionLeftLine.coerceIn(0, lastLine)
                                            val safeRightLine = selectionRightLine.coerceIn(0, lastLine)
                                            val safeLeftColumn = selectionLeftColumn.coerceIn(0, retainedContent.getColumnCount(safeLeftLine))
                                            val safeRightColumn = selectionRightColumn.coerceIn(0, retainedContent.getColumnCount(safeRightLine))
                                            setSelectionRegion(safeLeftLine, safeLeftColumn, safeRightLine, safeRightColumn, false)
                                        }
                                        if (doc.selectionAnchorLine != null && doc.selectionAnchorColumn != null) {
                                            restoreSelectionAnchor(doc.selectionAnchorLine!!, doc.selectionAnchorColumn!!)
                                        }
                                        doc.editor = this
                                        val editableNow = isEditing && (!doc.isExternal || doc.externalCanWrite)
                                        setEditable(editableNow)
                                        setTextSize(fontSize.toFloat())
                                        setTypefaceText(when (fontFamily) {
                                            "Serif" -> android.graphics.Typeface.SERIF
                                            "Monospace" -> android.graphics.Typeface.MONOSPACE
                                            else -> android.graphics.Typeface.SANS_SERIF
                                        })
                                        setWordwrap(true)
                                        setLineNumberEnabled(showLineNumbers)
                                        setTypefaceLineNumber(android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.NORMAL))
                                        setLineNumberMarginLeft(1f * resources.displayMetrics.density)
                                        setDividerMargin(1f * resources.displayMetrics.density, 1f * resources.displayMetrics.density)
                                        setDividerWidth(0.5f * resources.displayMetrics.density)
                                        setScrollBarEnabled(true)
                                        if (android.os.Build.VERSION.SDK_INT >= 29) setScrollBarSize((2f * resources.displayMetrics.density).toInt())
                                        setColorScheme(soraColorScheme)
                                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                                        if (doc.scrollX > 0 || doc.scrollY > 0) restoreEditorViewport(this, doc.scrollX, doc.scrollY)
                                        tag = EditorUiConfig(editableNow, fontSize, fontFamily, showLineNumbers, soraColorScheme)
                                        searcher.setCyclicJumping(true)
                                        subscribeEvent(ContentChangeEvent::class.java) { event, _ ->
                                            if (event.action != ContentChangeEvent.ACTION_SET_NEW_TEXT) {
                                                doc.savedState.value = false
                                                doc.editorRevision.value++
                                            }
                                        }
                                        subscribeEvent(PublishSearchResultEvent::class.java) { _, _ ->
                                            post {
                                                val count = runCatching { searcher.matchedPositionCount }.getOrDefault(0)
                                                doc.searchResultCount.value = count
                                                if (doc.pendingSearchJump) {
                                                    if (count > 0) {
                                                        searcher.gotoNext()
                                                        searchResultIndex = 1
                                                    }
                                                    doc.pendingSearchJump = false
                                                }
                                            }
                                        }
                                        subscribeEvent(SelectionChangeEvent::class.java) { _, _ ->
                                            if (searchActive) {
                                                searchResultIndex = runCatching { searcher.currentMatchedPositionIndex + 1 }.getOrDefault(0)
                                            }
                                        }
                                        subscribeEvent(ScrollEvent::class.java) { event, _ ->
                                            // Keep the reading viewport independent from Sora's automatic
                                            // caret visibility scroll when the IME resizes the editor.
                                            if (event.cause != ScrollEvent.CAUSE_MAKE_POSITION_VISIBLE) {
                                                doc.scrollY = event.endY.coerceAtLeast(0)
                                            }
                                        }
                                        doc.editorRevision.value++
                                        if (editableNow) activateEditorInputIfRequested(this)
                                    }
                                },
                                update = { editor ->
                                    doc.editor = editor
                                    val editableNow = isEditing && (!doc.isExternal || doc.externalCanWrite)
                                    val previous = editor.tag as? EditorUiConfig
                                    if (previous?.editable != editableNow) {
                                        // Changing READ/EDIT mode must not steal focus or reveal
                                        // the IME: either action makes Sora scroll to its caret.
                                        // Preserve the visible viewport independently of selection.
                                        val visibleScrollX = editor.offsetX.toInt().coerceAtLeast(0)
                                        val visibleScrollY = editor.offsetY.toInt().coerceAtLeast(0)
                                        doc.scrollX = visibleScrollX
                                        doc.scrollY = visibleScrollY
                                        if (editableNow) {
                                            editor.setEditable(true)
                                        } else if (editor is MemoVaultCodeEditor) {
                                            // Finish any IME composition and invalidate its old connection
                                            // before this same editor is kept in READ mode.
                                            editor.prepareForDetach()
                                        } else {
                                            editor.setEditable(false)
                                        }
                                        restoreEditorViewport(editor, visibleScrollX, visibleScrollY)
                                        if (editableNow) activateEditorInputIfRequested(editor)
                                    }
                                    if (previous?.fontSize != fontSize) editor.setTextSize(fontSize.toFloat())
                                    if (previous?.fontFamily != fontFamily) {
                                        editor.setTypefaceText(when (fontFamily) {
                                            "Serif" -> android.graphics.Typeface.SERIF
                                            "Monospace" -> android.graphics.Typeface.MONOSPACE
                                            else -> android.graphics.Typeface.SANS_SERIF
                                        })
                                    }
                                    if (previous?.lineNumbers != showLineNumbers) editor.setLineNumberEnabled(showLineNumbers)
                                    editor.setTypefaceLineNumber(android.graphics.Typeface.create("sans-serif-condensed", android.graphics.Typeface.NORMAL))
                                    editor.setLineNumberMarginLeft(1f * editor.resources.displayMetrics.density)
                                    editor.setDividerMargin(1f * editor.resources.displayMetrics.density, 1f * editor.resources.displayMetrics.density)
                                    editor.setDividerWidth(0.5f * editor.resources.displayMetrics.density)
                                    if (android.os.Build.VERSION.SDK_INT >= 29) editor.setScrollBarSize((2f * editor.resources.displayMetrics.density).toInt())
                                    if (previous?.colorScheme !== soraColorScheme) editor.setColorScheme(soraColorScheme)
                                    editor.tag = EditorUiConfig(editableNow, fontSize, fontFamily, showLineNumbers, soraColorScheme)
                                },
                                onRelease = { editor ->
                                    runCatching { editor.searcher.stopSearch() }
                                    val content = editor.text
                                    doc.scrollX = editor.offsetX.toInt().coerceAtLeast(0)
                                    // doc.scrollY is updated only by user-driven viewport scrolling.
                                    // Do not overwrite it here: the live editor offset may include
                                    // automatic caret scrolling caused by the keyboard.
                                    if (editor is MemoVaultCodeEditor) {
                                        editor.prepareForDetach()
                                        val cursor = editor.cursor
                                        val left = cursor.left()
                                        val right = cursor.right()
                                        doc.selectionLeftLine = left.line
                                        doc.selectionLeftColumn = left.column
                                        doc.selectionRightLine = right.line
                                        doc.selectionRightColumn = right.column
                                        editor.captureSelectionAnchor()?.let { anchor ->
                                            doc.selectionAnchorLine = anchor.first
                                            doc.selectionAnchorColumn = anchor.second
                                        }
                                    } else {
                                        editor.setEditable(false)
                                    }
                                    // Keep this exact Content instance alive: Sora undo actions
                                    // remain associated with it across editor detach/reattach.
                                    doc.content = content
                                    doc.textState.value = content.toString()
                                    if (doc.editor === editor) doc.editor = null
                                    doc.editorRevision.value++
                                    editor.release()
                                    if (doc.isClosed) releaseDocumentResources(doc)
                                }
                            )
                        }
                        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth()) {
                            HorizontalDivider(color = editorPalette.divider)
                            Row(Modifier.fillMaxWidth().background(editorPalette.toolbarBackground).padding(start = 14.dp, end = 4.dp, top = 2.dp, bottom = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                                val encodingLabel = if (doc.encoding.charset.name().equals("UTF-8", true) && doc.encoding.bom.isNotEmpty()) "UTF-8 BOM" else doc.encoding.charset.name()
                                val currentDocumentText = doc.editor?.text?.toString() ?: doc.content?.toString() ?: doc.textState.value
                                val lineEnding = if (currentDocumentText.contains("\r\n")) "CRLF" else if (currentDocumentText.contains("\n")) "LF" else "—"
                                Text("$encodingLabel · $lineEnding · TXT", style = MaterialTheme.typography.labelSmall, color = editorPalette.secondaryText, maxLines = 1)
                                Spacer(Modifier.width(6.dp))
                                IconButton(
                                    onClick = {
                                        doc.editor?.let { editor ->
                                            editor.requestFocus()
                                            if (editor.cursor.isSelected) {
                                                editor.extendSelection(SelectionMovement.LEFT)
                                            } else {
                                                editor.moveSelection(SelectionMovement.LEFT)
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Text("<", fontSize = 18.sp, fontWeight = FontWeight.Normal, color = editorPalette.text)
                                }
                                IconButton(
                                    onClick = {
                                        doc.editor?.let { editor ->
                                            editor.requestFocus()
                                            if (editor.cursor.isSelected) {
                                                editor.extendSelection(SelectionMovement.RIGHT)
                                            } else {
                                                editor.moveSelection(SelectionMovement.RIGHT)
                                            }
                                        }
                                    },
                                    modifier = Modifier.size(30.dp)
                                ) {
                                    Text(">", fontSize = 18.sp, fontWeight = FontWeight.Normal, color = editorPalette.text)
                                }
                                Spacer(Modifier.weight(1f))
                                Text(
                                    "Paste",
                                    modifier = Modifier.clickable(
                                        enabled = isEditing && (!doc.isExternal || doc.externalCanWrite)
                                    ) {
                                        doc.editor?.let { editor ->
                                            editor.requestFocus()
                                            val clipboardManager = context.getSystemService(Context.CLIPBOARD_SERVICE) as? android.content.ClipboardManager
                                            if (clipboardManager == null || !pasteClipboardText(editor, clipboardManager)) {
                                                statusMessage = "Không có văn bản để dán"
                                            }
                                        }
                                    }.padding(horizontal = 10.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isEditing && (!doc.isExternal || doc.externalCanWrite)) editorPalette.accent
                                        else editorPalette.secondaryText.copy(alpha = 0.45f)
                                )
                                Spacer(Modifier.width(6.dp))
                                Box(Modifier.offset(x = (-5).dp).width(1.dp).height(18.dp).background(editorPalette.divider))
                                Text(
                                    "Edit",
                                    modifier = Modifier.clickable(enabled = !doc.isExternal || doc.externalCanWrite) {
                                        isEditing = !isEditing
                                    }.padding(horizontal = 10.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = editorPalette.accent
                                )
                                Text(
                                    "Save",
                                    modifier = Modifier.clickable(enabled = isEditing && (!doc.isExternal || doc.externalCanWrite)) {
                                        scope.launch {
                                            runCatching { saveDocument(doc) }
                                                .onSuccess {
                                                    statusMessage = if (doc.savedState.value) "Đã lưu"
                                                        else "Có chỉnh sửa mới phát sinh trong lúc lưu. Bạn hãy lưu lại."
                                                }
                                                .onFailure { statusMessage = "Lưu tệp thất bại: ${it.message ?: "không rõ nguyên nhân"}" }
                                        }
                                    }.padding(horizontal = 10.dp, vertical = 5.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isEditing && (!doc.isExternal || doc.externalCanWrite)) editorPalette.accent else editorPalette.secondaryText.copy(alpha = 0.55f)
                                )
                                Spacer(Modifier.width(7.dp))
                                Box(Modifier.width(1.dp).height(18.dp).background(editorPalette.divider))
                                Box {
                                    IconButton(onClick = { showEncodingMenu = true }, modifier = Modifier.size(30.dp)) { Icon(Icons.Default.MoreVert, "Tùy chọn tệp", tint = editorPalette.text) }
                                DropdownMenu(
                                    expanded = showEncodingMenu,
                                    onDismissRequest = { showEncodingMenu = false },
                                    containerColor = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 0.dp
                                ) {
                                    DropdownMenuItem(text = { Text("UTF-8") }, onClick = { doc.encoding = TextEncoding(Charsets.UTF_8, byteArrayOf()); doc.savedState.value = isDocumentAtSavedSnapshot(doc); showEncodingMenu = false })
                                    DropdownMenuItem(text = { Text("UTF-8 BOM") }, onClick = { doc.encoding = TextEncoding(Charsets.UTF_8, byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())); doc.savedState.value = isDocumentAtSavedSnapshot(doc); showEncodingMenu = false })
                                    DropdownMenuItem(text = { Text("UTF-16 LE") }, onClick = { doc.encoding = TextEncoding(java.nio.charset.Charset.forName("UTF-16LE"), byteArrayOf(0xFF.toByte(), 0xFE.toByte())); doc.savedState.value = isDocumentAtSavedSnapshot(doc); showEncodingMenu = false })
                                    DropdownMenuItem(text = { Text("UTF-16 BE") }, onClick = { doc.encoding = TextEncoding(java.nio.charset.Charset.forName("UTF-16BE"), byteArrayOf(0xFE.toByte(), 0xFF.toByte())); doc.savedState.value = isDocumentAtSavedSnapshot(doc); showEncodingMenu = false })
                                    HorizontalDivider()
                                    DropdownMenuItem(text = { Text("Máy tính") }, onClick = {
                                        showCalculator = true
                                        showEncodingMenu = false
                                    })
                                    DropdownMenuItem(enabled = doc.savedState.value, text = { Text("Lưu thành…") }, onClick = {
                                        pendingSaveAs = doc.file
                                        saveAsName = doc.title
                                        saveAsInternalFolder = currentFolder
                                        saveAsFolder = externalFolder?.takeIf { it.uri != externalRoot?.uri && it.canWrite() && it.uri.path?.let(::File)?.let { f -> isAllowedDevicePath(f) } == true }
                                            ?: deviceFolder("Documents") ?: deviceFolder("Download")
                                        saveAsTarget = if (saveAsFolder?.canWrite() == true) "device" else "internal"
                                        showSaveAsDialog = true
                                        showEncodingMenu = false
                                    })
                                    DropdownMenuItem(text = { Text("Close") }, onClick = {
                                        showEncodingMenu = false
                                        closeTab(doc)
                                    })
                                    HorizontalDivider()
                                }
                                }
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f))
                        }

                }
                }
            } else if (showExternal) {
                val folder = externalFolder
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 5.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(Modifier.fillMaxWidth().height(60.dp), verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(10.dp)).clickable { resetBrowserInteractionState(); showExternal = false; currentFolder = root }.padding(start = 9.dp, top = 2.dp, end = 9.dp, bottom = 7.dp)) {
                                Row(Modifier.height(26.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Sổ ghi chú", style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp), color = appThemeAccent, fontWeight = FontWeight.SemiBold)
                                }
                                Text("Không gian ghi chú", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                            Box(Modifier.width(1.dp).height(34.dp).offset(y = (-5).dp).align(Alignment.CenterVertically).background(MaterialTheme.colorScheme.outlineVariant))
                            Row(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(10.dp)).clickable {
                                if (folder != null && folder.uri != externalRoot?.uri) setExternalFolder(folder.parentFile ?: externalRoot)
                                else Unit
                            }.padding(horizontal = 9.dp, vertical = 2.dp), verticalAlignment = Alignment.Top) {
                                Column(Modifier.weight(1f)) {
                                    Row(Modifier.height(26.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Text("Bộ nhớ thiết bị", style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp), color = appThemeAccent, fontWeight = FontWeight.SemiBold)
                                        Spacer(Modifier.width(44.dp))
                                        Icon(Icons.Default.FolderOpen, contentDescription = "Thư mục thiết bị", tint = appThemeAccentOnSurface, modifier = Modifier.size(24.dp))
                                    }
                                    Text(folder?.name ?: "Chưa chọn thư mục", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                        HorizontalDivider(
                            modifier = Modifier.offset(y = -(5.dp + with(LocalDensity.current) { 3f.toDp() })),
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                        )
                        val deviceRelativePath = folder?.uri?.path?.let(::File)
                            ?.relativeToOrNull(Environment.getExternalStorageDirectory())?.path
                        val devicePathLabel = if (deviceRelativePath.isNullOrBlank() || deviceRelativePath == ".") {
                            "Thiết bị /"
                        } else {
                            "Thiết bị / " + deviceRelativePath.split(File.separatorChar).filter { it.isNotBlank() }.joinToString(" / ")
                        }
                        Row(
                            Modifier.fillMaxWidth()
                                .offset(y = -with(LocalDensity.current) { 6f.toDp() })
                                .padding(start = 9.dp, end = 9.dp, top = 3.dp, bottom = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                enabled = folder != null && folder.uri != externalRoot?.uri,
                                onClick = { setExternalFolder(folder?.parentFile ?: externalRoot); externalQuery = "" },
                                modifier = Modifier.size(30.dp)
                            ) { Icon(Icons.Default.ArrowBack, "Thư mục trước", modifier = Modifier.size(18.dp)) }
                            TailEllipsizedText(
                                devicePathLabel,
                                modifier = Modifier.weight(1f).padding(start = 8.dp, end = 6.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.clip(RoundedCornerShape(8.dp)).clickable {
                                    filterExternalTxt = !filterExternalTxt
                                    selectedExternalFiles.clear()
                                    showActionMenu = false
                                    externalAccessPrefs.edit().putBoolean("filter_txt_only", filterExternalTxt).apply()
                                }.padding(horizontal = 7.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Rounded.StickyNote2, contentDescription = "Lọc TXT", tint = appThemeAccentOnSurface, modifier = Modifier.size(16.dp))
                                Text("Chỉ TXT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Icon(
                                    Icons.Default.CheckCircle,
                                    contentDescription = if (filterExternalTxt) "Đang bật lọc TXT" else "Đang tắt lọc TXT",
                                    tint = if (filterExternalTxt) appThemeAccent else MaterialTheme.colorScheme.outlineVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
                OutlinedTextField(value = externalQuery, onValueChange = { query -> if (query != externalQuery) { externalQuery = query; selectedExternalFiles.clear(); showActionMenu = false } }, modifier = Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 14.dp), singleLine = true, textStyle = MaterialTheme.typography.bodySmall, placeholder = { Text("Tìm TXT trong Documents và Download", style = MaterialTheme.typography.bodySmall) }, leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp)) })
                androidx.compose.runtime.LaunchedEffect(folder, filterExternalTxt, hasAllFilesAccess, refreshKey, externalQuery, sortMode, sortDescending, pinnedMemoKeys) {
                    externalItemsLoading = true
                    externalItems = emptyList()
                    val currentFolderSnapshot = folder
                    val querySnapshot = externalQuery
                    val filterSnapshot = filterExternalTxt
                    val sortModeSnapshot = sortMode
                    val sortDescendingSnapshot = sortDescending
                    val pinnedSnapshot = pinnedMemoKeys
                    val sortedItems = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        val found = mutableListOf<File>()
                        fun containsMatchingTxt(directory: File): Boolean =
                            containsExternalTxtMemo(directory, ::isAllowedDevicePath)
                        val visitedSearchDirectories = mutableSetOf<String>()
                        fun searchMatchingEntries(directory: File) {
                            val canonicalPath = runCatching { directory.canonicalPath }.getOrNull() ?: return
                            if (!visitedSearchDirectories.add(canonicalPath)) return
                            val children = runCatching { directory.listFiles().orEmpty() }.getOrDefault(emptyArray())
                            children.forEach { child ->
                                if (!isAllowedDevicePath(child) || child.name.equals(".recycle", true)) return@forEach
                                if (child.isDirectory) {
                                    if (child.name.contains(querySnapshot, true) &&
                                        (!filterSnapshot || containsMatchingTxt(child))) {
                                        found.add(child)
                                    }
                                    searchMatchingEntries(child)
                                } else if (child.isFile && child.extension.equals("txt", true) &&
                                    child.name.contains(querySnapshot, true)) {
                                    found.add(child)
                                }
                            }
                        }
                        if (currentFolderSnapshot != null && hasAllFilesAccess && currentFolderSnapshot.uri.scheme == "file") {
                            val currentPath = runCatching { File(currentFolderSnapshot.uri.path ?: "/").canonicalFile }.getOrNull()
                            val storagePath = runCatching { Environment.getExternalStorageDirectory().canonicalFile }.getOrNull()
                            if (currentPath != null && storagePath != null && currentPath == storagePath) {
                                listOf(File(storagePath, "Documents"), File(storagePath, "Download")).forEach { rootDir ->
                                    if (rootDir.isDirectory && isAllowedDevicePath(rootDir)) {
                                        if (querySnapshot.isNotBlank()) {
                                            searchMatchingEntries(rootDir)
                                        } else if (!filterSnapshot || containsMatchingTxt(rootDir)) {
                                            found.add(rootDir)
                                        }
                                    }
                                }
                            } else if (currentPath != null && isAllowedDevicePath(currentPath)) {
                                if (querySnapshot.isNotBlank()) {
                                    searchMatchingEntries(currentPath)
                                } else {
                                    currentPath.listFiles().orEmpty().forEach { child ->
                                        if (!isAllowedDevicePath(child) || child.name.equals(".recycle", true)) return@forEach
                                        if (child.isDirectory) {
                                            if (!filterSnapshot || containsMatchingTxt(child)) found.add(child)
                                        } else if (child.isFile && child.extension.equals("txt", true)) {
                                            found.add(child)
                                        }
                                    }
                                }
                            }
                        }
                        sortBrowserEntries(
                            found,
                            sortModeSnapshot,
                            sortDescendingSnapshot,
                            isDirectory = { it.isDirectory },
                            name = { it.name.orEmpty() },
                            lastModified = { it.lastModified() },
                            size = { it.length() },
                            isPinned = { "external:${it.uri}" in pinnedSnapshot }
                        )
                    }
                    externalItems = sortedItems
                    externalItemsLoading = false
                }
                val hasExternalSelection = selectedExternalFiles.isNotEmpty()
                val oneExternalEntry = selectedExternalFiles.singleOrNull()
                val oneExternalFile = oneExternalEntry?.takeIf { it.isFile }
                val hasClipboard = clipboardFiles.isNotEmpty() || clipboardExternalFiles.isNotEmpty()
                FileBrowserToolbar(
                    itemCount = externalItems.size,
                    horizontalPadding = 14,
                    verticalPadding = 2,
                    showActionMenu = showActionMenu,
                    showSortMenu = showSortMenu,
                    onToggleActionMenu = { showActionMenu = !showActionMenu },
                    onDismissSort = { showSortMenu = false },
                    accent = appThemeAccent,
                    selectAllEnabled = externalItems.any { !isExternalRootFolder(it) },
                    selectAllDescription = if (areAllEntriesSelected(selectedExternalFiles, externalItems.filterNot(::isExternalRootFolder))) "Bỏ chọn tất cả" else "Chọn tất cả",
                    onSelectAll = {
                        val selectableItems = externalItems.filterNot(::isExternalRootFolder)
                        if (areAllEntriesSelected(selectedExternalFiles, selectableItems)) selectedExternalFiles.clear()
                        else { selectedExternalFiles.clear(); selectedExternalFiles.addAll(selectableItems) }
                    },
                    hasSelection = hasExternalSelection,
                    canPaste = hasClipboard && folder?.uri != externalRoot?.uri,
                    canShowInfo = oneExternalEntry != null,
                    canRename = oneExternalEntry != null,
                    canTogglePin = oneExternalFile != null,
                    isPinned = oneExternalFile?.let { isMemoPinned("external:${it.uri}") } == true,
                    onTogglePin = {
                        if (canMutateFiles()) {
                            oneExternalFile?.let { file ->
                                val pinned = toggleMemoPin("external:${file.uri}")
                                statusMessage = if (pinned) "Đã ghim ghi chú" else "Đã bỏ ghim ghi chú"
                            }
                            selectedExternalFiles.clear()
                            showActionMenu = false
                        }
                    },
                    hasClipboard = hasClipboard,
                    onCopy = {
                        if (canMutateFiles()) {
                        val selection = topLevelFileSelection(selectedExternalFiles.toList())
                        val invalidRoot = selection.firstOrNull(::isExternalRootFolder)
                        val unsafeTree = selection.firstOrNull { externalTreePaths(it) == null }
                        val savingExternal = selection.firstOrNull { item ->
                            tabs.any { doc ->
                                doc.isExternal && doc.externalUri?.path?.let { isSameOrDescendantPath(item, File(it)) } == true &&
                                    doc.saveMutex.isLocked
                            }
                        }
                        val dirtyExternal = selection.firstOrNull { item ->
                            tabs.any { doc ->
                                doc.isExternal && doc.externalUri?.path?.let { isSameOrDescendantPath(item, File(it)) } == true &&
                                    !doc.savedState.value
                            }
                        }
                        when {
                            invalidRoot != null -> statusMessage = "Không thể sao chép trực tiếp Documents hoặc Download"
                            unsafeTree != null -> statusMessage = "Không thể sao chép thư mục có liên kết tượng trưng hoặc nội dung không thể truy cập đầy đủ"
                            savingExternal != null -> statusMessage = "Đang lưu ${savingExternal.name}; hãy thử lại sau"
                            dirtyExternal != null -> statusMessage = "Hãy lưu ${dirtyExternal.name} trước khi sao chép"
                            else -> {
                                clipboardFiles.clear(); clipboardExternalFiles.clear()
                                clipboardExternalFiles.addAll(selection)
                                clipboardIsCut = false; selectedExternalFiles.clear()
                                statusMessage = "Đã sao chép vào bộ nhớ tạm"; showActionMenu = false
                            }
                        }
                        }
                    },
                    onCut = {
                        if (canMutateFiles()) {
                        val selection = topLevelFileSelection(selectedExternalFiles.toList())
                        val invalidRoot = selection.firstOrNull(::isExternalRootFolder)
                        val unsafeTree = selection.firstOrNull { externalTreePaths(it) == null }
                        val openExternal = selection.firstOrNull { item ->
                            tabs.any { doc ->
                                doc.isExternal && doc.externalUri?.path?.let { isSameOrDescendantPath(item, File(it)) } == true
                            }
                        }
                        when {
                            invalidRoot != null -> statusMessage = "Không thể cắt trực tiếp Documents hoặc Download"
                            unsafeTree != null -> statusMessage = "Không thể di chuyển thư mục có liên kết tượng trưng hoặc nội dung không thể truy cập đầy đủ"
                            openExternal != null -> statusMessage = "Hãy đóng ${openExternal.name} trước khi di chuyển"
                            else -> {
                                clipboardFiles.clear(); clipboardExternalFiles.clear()
                                clipboardExternalFiles.addAll(selection)
                                clipboardIsCut = true; selectedExternalFiles.clear()
                                statusMessage = "Đã cắt vào bộ nhớ tạm"; showActionMenu = false
                            }
                        }
                        }
                    },
                    onPaste = { pasteClipboard(); showActionMenu = false },
                    onInfo = { infoExternal = oneExternalEntry; selectedExternalFiles.clear(); showActionMenu = false },
                    onRename = {
                        if (canMutateFiles()) {
                            renameExternalFile = oneExternalEntry
                            renameExternalInput = oneExternalEntry?.name?.let { if (oneExternalEntry.isFile && it.endsWith(".txt", true)) it.dropLast(4) else it }.orEmpty()
                            selectedExternalFiles.clear(); showActionMenu = false
                        }
                    },
                    onDelete = {
                        showActionMenu = false
                        if (selectedExternalFiles.any { it.isDirectory }) {
                            val selectedSnapshot = selectedExternalFiles.toList()
                            externalFolderDeleteTargets = selectedSnapshot
                            scope.launch {
                                val scan = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                    var nonTxtCount = selectedSnapshot.count { it.isFile && !it.extension.equals("txt", true) }
                                    var incomplete = false
                                    selectedSnapshot.filter { it.isDirectory }.forEach { folder ->
                                        val paths = externalTreePaths(folder)
                                        if (paths == null) incomplete = true
                                        else nonTxtCount += paths.count { it.isFile && !it.extension.equals("txt", true) }
                                    }
                                    nonTxtCount to incomplete
                                }
                                externalFolderNonTxtCount = scan.first
                                externalFolderScanIncomplete = scan.second
                                showExternalFolderDeleteConfirm = true
                            }
                        } else {
                            showExternalBulkDeleteConfirm = true
                        }
                    },
                    onCancelClipboard = {
                        if (canMutateFiles()) {
                            clipboardFiles.clear(); clipboardExternalFiles.clear(); clipboardIsCut = false
                            statusMessage = "Đã hủy thao tác sao chép/cắt"; showActionMenu = false
                        }
                    },
                    onOpenSort = { showSortMenu = true },
                    sortMode = sortMode,
                    sortDescending = sortDescending,
                    onSortModeChange = { sortMode = it },
                    onSortDescendingChange = { sortDescending = it }
                )
                if (statusMessage != null) Text(statusMessage!!, Modifier.padding(horizontal = 16.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                FileBrowserStatusRow(
                    selectedCount = selectedExternalFiles.size,
                    clipboardCount = clipboardFiles.size + clipboardExternalFiles.size,
                    clipboardIsCut = clipboardIsCut,
                    showActionMenu = showActionMenu,
                    onCancelClipboard = {
                        if (canMutateFiles()) {
                            clipboardFiles.clear(); clipboardExternalFiles.clear(); clipboardIsCut = false
                            statusMessage = "Đã hủy thao tác sao chép/cắt"
                        }
                    }
                )
                if (gridMode) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(externalItems, key = { it.uri.toString() }) { item ->
                            val theme = themePrefs.getString("external_theme:${item.uri}", "Default") ?: "Default"
                            ExternalFileTile(item, theme, selected = item in selectedExternalFiles, fileIcon = themePrefs.getString("memo_icon:external:${item.uri}", null), pinned = isMemoPinned("external:${item.uri}"), columns = gridColumns, folderTint = appThemeAccent, folderTextColor = if (darkTheme) MaterialTheme.colorScheme.onSurface else Color.Black, defaultMemoIcon = defaultMemoIcon, defaultFolderIcon = defaultFolderIcon, onClick = {
                                if (isExternalRootFolder(item)) {
                                    setExternalFolder(item); externalQuery = ""
                                } else when (resolveExternalBrowserEntryAction(item.isDirectory, showActionMenu || selectedExternalFiles.isNotEmpty())) {
                                    BrowserEntryAction.SELECT -> if (item in selectedExternalFiles) selectedExternalFiles.remove(item) else selectedExternalFiles.add(item)
                                    BrowserEntryAction.OPEN_FOLDER -> { setExternalFolder(item); externalQuery = "" }
                                    BrowserEntryAction.OPEN_FILE -> openExternalDocument(item)
                                }
                            }, onLongClick = { if (!isExternalRootFolder(item)) { if (item !in selectedExternalFiles) selectedExternalFiles.add(item); showActionMenu = true } })
                        }
                    }
                } else {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        externalItems.forEachIndexed { index, item ->
                            val theme = themePrefs.getString("external_theme:${item.uri}", "Default") ?: "Default"
                            val colors = themeTileColors(theme, appThemeAccent)
                            val tileTextColor = themeTileTextColor(theme, appThemeAccent, appSurfaceColor)
                            Row(
                                Modifier.fillMaxWidth().combinedClickable(onClick = {
                                    if (isExternalRootFolder(item)) {
                                        setExternalFolder(item); externalQuery = ""
                                    } else when (resolveExternalBrowserEntryAction(item.isDirectory, showActionMenu || selectedExternalFiles.isNotEmpty())) {
                                        BrowserEntryAction.SELECT -> if (item in selectedExternalFiles) selectedExternalFiles.remove(item) else selectedExternalFiles.add(item)
                                        BrowserEntryAction.OPEN_FOLDER -> { setExternalFolder(item); externalQuery = "" }
                                        BrowserEntryAction.OPEN_FILE -> openExternalDocument(item)
                                    }
                                }, onLongClick = { if (!isExternalRootFolder(item)) { if (item !in selectedExternalFiles) selectedExternalFiles.add(item); showActionMenu = true } }).background(if (item in selectedExternalFiles) appThemeAccent.copy(alpha = 0.12f) else Color.Transparent).padding(horizontal = 18.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val customIcon = if (item.isFile) themePrefs.getString("memo_icon:external:${item.uri}", null) else null
                                Box(
                                    modifier = Modifier.width(30.dp).height(30.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!customIcon.isNullOrBlank()) {
                                        Text(customIcon, fontSize = 21.sp, modifier = Modifier.size(26.dp), textAlign = TextAlign.Center)
                                    } else {
                                        MemoVaultFileIcon(
                                            isFolder = item.isDirectory,
                                            tint = if (item.isDirectory) appThemeAccent else colors.first,
                                            modifier = Modifier.size(26.dp),
                                            iconStyle = if (item.isDirectory) defaultFolderIcon else defaultMemoIcon
                                        )
                                    }
                                }
                                Text(displayEntryName(item.name, item.isDirectory), Modifier.weight(1f).padding(start = 10.dp),
                                    style = if (item.isDirectory) MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium) else MaterialTheme.typography.bodyMedium,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis, color = if (item.isDirectory) { if (darkTheme) MaterialTheme.colorScheme.onSurface else Color.Black } else resolveMemoFilenameColor(theme, if (darkTheme) MaterialTheme.colorScheme.onSurface else Color.Black, colors.first))
                                if (item.isFile && isMemoPinned("external:${item.uri}")) Icon(Icons.Default.Star, "Đã ghim", tint = Color(0xFFE0A52B), modifier = Modifier.padding(start = 8.dp).size(16.dp))
                                if (item in selectedExternalFiles) Icon(Icons.Default.CheckCircle, "Đã chọn", tint = if (item.isDirectory) appThemeAccentOnSurface else themeAccent(theme, appThemeAccent), modifier = Modifier.padding(start = 10.dp).size(18.dp))
                            }
                            if (index < externalItems.lastIndex) MemoSeparator(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        }
                    }
                }
                if (externalItems.isEmpty() && !externalItemsLoading) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 20.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Icon(Icons.Default.FolderOpen, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(30.dp))
                            Text("Thư mục đang trống", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Không tìm thấy tệp TXT hoặc thư mục con trong vị trí này.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            } else {
                val entries = remember(currentFolder, refreshKey, sortMode, sortDescending, internalQuery, pinnedMemoKeys) {
                    val base = collectInternalBrowserEntries(root, currentFolder, internalQuery)
                    sortBrowserEntries(
                        base,
                        sortMode,
                        sortDescending,
                        isDirectory = { it.isDirectory },
                        name = { it.name },
                        lastModified = { it.lastModified() },
                        size = { it.length() },
                        isPinned = { isMemoPinned("internal:${it.absolutePath}") }
                    )
                }
                Surface(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                ) {
                    Column(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().height(60.dp).padding(horizontal = 6.dp, vertical = 5.dp), verticalAlignment = Alignment.Top) {
                        Column(Modifier.weight(1f).fillMaxHeight().clip(RoundedCornerShape(10.dp)).clickable { resetBrowserInteractionState(); currentFolder = root; showExternal = false }.padding(start = 9.dp, top = 2.dp, end = 9.dp, bottom = 7.dp)) {
                            val relativePath = currentFolder.relativeTo(root).path
                            val notesPath = if (relativePath == ".") "Notes /" else "Notes / " + relativePath.split(File.separatorChar).joinToString(" / ")
                            Row(Modifier.height(26.dp), verticalAlignment = Alignment.CenterVertically) {
                                Text("Sổ ghi chú", style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp), color = appThemeAccent, fontWeight = FontWeight.SemiBold)
                                Box(Modifier.size(26.dp), contentAlignment = Alignment.Center) {
                                    if (currentFolder != root) IconButton(onClick = { resetBrowserInteractionState(); currentFolder = currentFolder.parentFile ?: root }, modifier = Modifier.size(26.dp)) {
                                        Icon(Icons.Default.ArrowBack, contentDescription = "Lên thư mục", modifier = Modifier.size(16.dp))
                                    }
                                }
                            }
                            TailEllipsizedText(notesPath, modifier = Modifier.fillMaxWidth(), style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = Color.Black)
                        }
                        Box(Modifier.width(1.dp).height(34.dp).align(Alignment.CenterVertically).background(MaterialTheme.colorScheme.outlineVariant))
                        Row(Modifier.weight(1f).clip(RoundedCornerShape(10.dp)).clickable {
                            if (hasAllFilesAccess) {
                                val rootDoc = Environment.getExternalStorageDirectory()
                                externalRoot = rootDoc
                                resetBrowserInteractionState()
                                showExternal = true
                                setExternalFolder(externalFolder ?: rootDoc)
                            } else if (externalRoot != null) {
                                resetBrowserInteractionState()
                                showExternal = true
                                setExternalFolder(externalFolder ?: externalRoot)
                            } else {
                                showAllFilesPermissionDialog = true
                            }
                            }.padding(horizontal = 9.dp, vertical = 2.dp), verticalAlignment = Alignment.Top) {
                            Column(Modifier.weight(1f)) {
                                Row(Modifier.height(26.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Text("Bộ nhớ thiết bị", style = MaterialTheme.typography.titleSmall.copy(fontSize = 14.sp), color = appThemeAccent, fontWeight = FontWeight.SemiBold)
                                    Spacer(Modifier.width(44.dp))
                                    Icon(Icons.Default.FolderOpen, contentDescription = "Bộ nhớ thiết bị", tint = appThemeAccent, modifier = Modifier.size(24.dp))
                                }
                                Text("Mở thư mục thiết bị", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                            }
                        }
                    }
                    Spacer(Modifier.height(4.dp - with(LocalDensity.current) { 3f.toDp() }))
                    }
                }
                OutlinedTextField(value = internalQuery, onValueChange = { query -> if (query != internalQuery) { internalQuery = query; selectedFiles.clear(); showActionMenu = false } }, modifier = Modifier.fillMaxWidth().height(46.dp).padding(horizontal = 14.dp), singleLine = true, textStyle = MaterialTheme.typography.bodySmall, placeholder = { Text("Tìm tệp và thư mục", style = MaterialTheme.typography.bodySmall) }, leadingIcon = { Icon(Icons.Default.Search, null, modifier = Modifier.size(18.dp)) })
                val hasSelection = selectedFiles.isNotEmpty()
                val oneEntry = selectedFiles.singleOrNull()
                val hasClipboard = clipboardFiles.isNotEmpty() || clipboardExternalFiles.isNotEmpty()
                FileBrowserToolbar(
                    itemCount = entries.size,
                    horizontalPadding = 12,
                    verticalPadding = 4,
                    showActionMenu = showActionMenu,
                    showSortMenu = showSortMenu,
                    onToggleActionMenu = { showActionMenu = !showActionMenu },
                    onDismissSort = { showSortMenu = false },
                    accent = appThemeAccent,
                    selectAllEnabled = entries.isNotEmpty(),
                    selectAllDescription = if (areAllEntriesSelected(selectedFiles, entries)) "Bỏ chọn tất cả" else "Chọn tất cả",
                    onSelectAll = {
                        if (areAllEntriesSelected(selectedFiles, entries)) selectedFiles.clear()
                        else { selectedFiles.clear(); selectedFiles.addAll(entries) }
                    },
                    hasSelection = hasSelection,
                    canPaste = hasClipboard,
                    canShowInfo = oneEntry != null,
                    canRename = oneEntry != null,
                    canTogglePin = oneEntry?.isFile == true,
                    isPinned = oneEntry?.let { isMemoPinned("internal:${it.absolutePath}") } == true,
                    onTogglePin = {
                        if (canMutateFiles()) {
                            oneEntry?.takeIf { it.isFile }?.let { file ->
                                val pinned = toggleMemoPin("internal:${file.absolutePath}")
                                statusMessage = if (pinned) "Đã ghim ghi chú" else "Đã bỏ ghim ghi chú"
                            }
                            selectedFiles.clear()
                            showActionMenu = false
                        }
                    },
                    hasClipboard = hasClipboard,
                    onCopy = {
                        if (canMutateFiles()) {
                        val selection = topLevelFileSelection(selectedFiles.toList())
                        val unsafeTree = selection.firstOrNull { !isSafeInternalTreeForMutation(it, root) }
                        val saving = selection.firstOrNull { item ->
                            tabs.any { doc -> isSameOrDescendantPath(item, doc.file) && doc.saveMutex.isLocked }
                        }
                        val dirty = selection.firstOrNull { item ->
                            tabs.any { doc -> isSameOrDescendantPath(item, doc.file) && !doc.savedState.value }
                        }
                        when {
                            unsafeTree != null -> statusMessage = "Không thể sao chép mục chứa .recycle, liên kết tượng trưng hoặc nội dung không thể truy cập đầy đủ"
                            saving != null -> statusMessage = "Đang lưu ${saving.name}; hãy thử lại sau"
                            dirty != null -> statusMessage = "Hãy lưu ${dirty.name} trước khi sao chép"
                            else -> {
                                clipboardFiles.clear(); clipboardExternalFiles.clear(); clipboardFiles.addAll(selection)
                                clipboardIsCut = false; selectedFiles.clear()
                                statusMessage = "Đã sao chép vào bộ nhớ tạm"; showActionMenu = false
                            }
                        }
                        }
                    },
                    onCut = {
                        if (canMutateFiles()) {
                        val selection = topLevelFileSelection(selectedFiles.toList())
                        val unsafeTree = selection.firstOrNull { !isSafeInternalTreeForMutation(it, root) }
                        val saving = selection.firstOrNull { item ->
                            tabs.any { doc -> isSameOrDescendantPath(item, doc.file) && doc.saveMutex.isLocked }
                        }
                        val openFolder = selection.firstOrNull { item ->
                            item.isDirectory && tabs.any { doc -> isSameOrDescendantPath(item, doc.file) }
                        }
                        val dirty = selection.firstOrNull { item ->
                            tabs.any { doc -> isSameOrDescendantPath(item, doc.file) && !doc.savedState.value }
                        }
                        when {
                            unsafeTree != null -> statusMessage = "Không thể di chuyển mục chứa .recycle, liên kết tượng trưng hoặc nội dung không thể truy cập đầy đủ"
                            openFolder != null -> statusMessage = "Hãy đóng các ghi chú đang mở trong thư mục ${openFolder.name} trước khi di chuyển"
                            saving != null -> statusMessage = "Đang lưu ${saving.name}; hãy thử lại sau"
                            dirty != null -> statusMessage = "Hãy lưu ${dirty.name} trước khi di chuyển"
                            else -> {
                                clipboardFiles.clear(); clipboardExternalFiles.clear(); clipboardFiles.addAll(selection)
                                clipboardIsCut = true; selectedFiles.clear()
                                statusMessage = "Đã cắt vào bộ nhớ tạm"; showActionMenu = false
                            }
                        }
                        }
                    },
                    onPaste = { pasteClipboard(); showActionMenu = false },
                    onInfo = { infoFile = oneEntry; selectedFiles.clear(); showActionMenu = false },
                    onRename = {
                        if (canMutateFiles()) {
                            actionFile = oneEntry
                            actionInput = oneEntry?.let { entry -> if (entry.isFile && entry.name.endsWith(".txt", true)) entry.name.dropLast(4) else entry.name }.orEmpty()
                            fileAction = FileAction.RENAME
                            selectedFiles.clear(); showActionMenu = false
                        }
                    },
                    onDelete = { showBulkDeleteConfirm = true; showActionMenu = false },
                    onCancelClipboard = {
                        if (canMutateFiles()) {
                            clipboardFiles.clear(); clipboardExternalFiles.clear(); clipboardIsCut = false
                            statusMessage = "Đã hủy thao tác sao chép/cắt"; showActionMenu = false
                        }
                    },
                    onOpenSort = { showSortMenu = true },
                    sortMode = sortMode,
                    sortDescending = sortDescending,
                    onSortModeChange = { sortMode = it },
                    onSortDescendingChange = { sortDescending = it }
                )
                if (statusMessage != null) Text(statusMessage!!, Modifier.padding(horizontal = 16.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                FileBrowserStatusRow(
                    selectedCount = selectedFiles.size,
                    clipboardCount = clipboardFiles.size + clipboardExternalFiles.size,
                    clipboardIsCut = clipboardIsCut,
                    showActionMenu = showActionMenu,
                    onCancelClipboard = {
                        if (canMutateFiles()) {
                            clipboardFiles.clear(); clipboardExternalFiles.clear(); clipboardIsCut = false
                            statusMessage = "Đã hủy thao tác sao chép/cắt"
                        }
                    }
                )
                if (entries.isEmpty()) {
                    Surface(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 22.dp),
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    ) {
                        Column(Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 28.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Icon(Icons.Rounded.StickyNote2, null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(30.dp))
                            Text(if (internalQuery.isBlank()) "Chưa có ghi chú nào" else "Không tìm thấy kết quả", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text(if (internalQuery.isBlank()) "Tạo một ghi chú mới để bắt đầu." else "Thử tìm bằng tên khác.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                if (gridMode) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(entries, key = { it.absolutePath }) { file ->
                            FileTile(file = file, selected = file in selectedFiles, fileIcon = themePrefs.getString("memo_icon:internal:${file.absolutePath}", null), pinned = isMemoPinned("internal:${file.absolutePath}"), theme = themePrefs.getString(file.absolutePath, "Default") ?: "Default", columns = gridColumns, folderTint = appThemeAccent, folderTextColor = if (darkTheme) MaterialTheme.colorScheme.onSurface else Color.Black, defaultMemoIcon = defaultMemoIcon, defaultFolderIcon = defaultFolderIcon, onClick = {
                                when (resolveBrowserEntryAction(file.isDirectory, showActionMenu || selectedFiles.isNotEmpty(), allowDirectorySelection = true)) {
                                    BrowserEntryAction.SELECT -> if (file in selectedFiles) selectedFiles.remove(file) else selectedFiles.add(file)
                                    BrowserEntryAction.OPEN_FOLDER -> { internalQuery = ""; currentFolder = file }
                                    BrowserEntryAction.OPEN_FILE -> openFile(file)
                                }
                            }, onLongClick = { if (file !in selectedFiles) selectedFiles.add(file); showActionMenu = true })
                        }
                    }
                } else {
                    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                        entries.forEachIndexed { index, file ->
                            val theme = themePrefs.getString(file.absolutePath, "Default") ?: "Default"
                            val colors = themeTileColors(theme, appThemeAccent)
                            val tileTextColor = themeTileTextColor(theme, appThemeAccent, appSurfaceColor)
                            Row(
                                modifier = Modifier.fillMaxWidth().combinedClickable(onClick = {
                                    when (resolveBrowserEntryAction(file.isDirectory, showActionMenu || selectedFiles.isNotEmpty(), allowDirectorySelection = true)) {
                                        BrowserEntryAction.SELECT -> if (file in selectedFiles) selectedFiles.remove(file) else selectedFiles.add(file)
                                        BrowserEntryAction.OPEN_FOLDER -> { internalQuery = ""; currentFolder = file }
                                        BrowserEntryAction.OPEN_FILE -> openFile(file)
                                    }
                                }, onLongClick = { if (file !in selectedFiles) selectedFiles.add(file); showActionMenu = true }).padding(horizontal = 18.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val customIcon = if (file.isFile) themePrefs.getString("memo_icon:internal:${file.absolutePath}", null) else null
                                Box(
                                    modifier = Modifier.width(30.dp).height(30.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (!customIcon.isNullOrBlank()) {
                                        Text(customIcon, fontSize = 21.sp, modifier = Modifier.size(26.dp), textAlign = TextAlign.Center)
                                    } else {
                                        MemoVaultFileIcon(
                                            isFolder = file.isDirectory,
                                            tint = if (file.isDirectory) appThemeAccent else colors.first,
                                            modifier = Modifier.size(26.dp),
                                            iconStyle = if (file.isDirectory) defaultFolderIcon else defaultMemoIcon
                                        )
                                    }
                                }
                                Text(displayEntryName(file.name, file.isDirectory), modifier = Modifier.weight(1f).padding(start = 10.dp),
                                    style = if (file.isDirectory) MaterialTheme.typography.bodyMedium.copy(fontSize = 14.sp, fontWeight = FontWeight.Medium) else MaterialTheme.typography.bodyMedium,
                                    maxLines = 1, overflow = TextOverflow.Ellipsis, color = if (file.isDirectory) { if (darkTheme) MaterialTheme.colorScheme.onSurface else Color.Black } else resolveMemoFilenameColor(theme, if (darkTheme) MaterialTheme.colorScheme.onSurface else Color.Black, tileTextColor))
                                if (file.isFile && isMemoPinned("internal:${file.absolutePath}")) Icon(Icons.Default.Star, "Đã ghim", tint = Color(0xFFE0A52B), modifier = Modifier.padding(start = 8.dp).size(16.dp))
                                if (file in selectedFiles) Icon(Icons.Default.CheckCircle, "Đã chọn", tint = if (file.isDirectory) appThemeAccent else themeAccent(theme, appThemeAccent), modifier = Modifier.padding(start = 10.dp).size(18.dp))
                            }
                            if (index < entries.lastIndex) Box(Modifier.fillMaxWidth().padding(horizontal = 28.dp).height(1.dp).background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)))
                        }
                    }
                }
            }
        }
    }

    if (showAllFilesPermissionDialog) {
        AlertDialog(
            onDismissRequest = {
                showAllFilesPermissionDialog = false
            },
            title = { Text("Cho phép truy cập tất cả tệp?") },
            text = { Text("Để thao tác trực tiếp trong Documents và Download, MemoVault cần quyền truy cập bộ nhớ thiết bị do Android quản lý. Trong trình duyệt MemoVault, chỉ hai thư mục này được hiển thị và cho phép thao tác bên trong.") },
            containerColor = if (darkTheme) Color(0xFF2B3238) else Color(0xFFEBEEF0),
            tonalElevation = 0.dp,
            confirmButton = {
                Button(onClick = { requestAllFilesAccess() }) { Text("Mở cài đặt quyền") }
            },
            dismissButton = {
                TextButton(onClick = { showAllFilesPermissionDialog = false }) { Text("Để sau") }
            }
        )
    }

    if (showPasteConflictDialog) {
        AlertDialog(onDismissRequest = { showPasteConflictDialog = false }, title = { Text("Có tên tệp bị trùng") }, text = { Text(pasteConflictNames.distinct().joinToString("\n") + "\n\nMemoVault không ghi đè tệp có sẵn. Hãy đổi tên tệp đích hoặc chọn thư mục khác rồi dán lại.") }, containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = { Button(onClick = { showPasteConflictDialog = false }) { Text("Đã hiểu") } })
    }

    if (showBulkDeleteConfirm) {
        AlertDialog(onDismissRequest = { showBulkDeleteConfirm = false }, title = { Text("Xóa ${selectedFiles.size} mục?") }, text = { Text(selectedFiles.take(6).joinToString("\n") { it.name } + if (selectedFiles.size > 6) "\n… và ${selectedFiles.size - 6} mục khác" else "") }, containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = { Button(onClick = {
            if (deleteInProgress || pasteInProgress) return@Button
            val snapshot = topLevelFileSelection(selectedFiles.toList())
            val openDocument = snapshot.firstOrNull { file ->
                tabs.any { doc -> isSameOrDescendantPath(file, doc.file) }
            }
            val savingDocument = snapshot.firstOrNull { file ->
                tabs.any { doc -> doc.saveMutex.isLocked && isSameOrDescendantPath(file, doc.file) }
            }
            val recycleProtected = snapshot.firstOrNull { file ->
                file.isDirectory && containsRecycleDirectory(file, { isWithinDirectory(root, it) })
            }
            val unsafe = snapshot.firstOrNull { !isSafeInternalTreeForMutation(it, root) }
            when {
                savingDocument != null -> {
                    statusMessage = "Đang lưu ${savingDocument.name}; hãy đợi thao tác lưu hoàn tất"
                    showBulkDeleteConfirm = false
                }
                openDocument != null -> {
                    statusMessage = "Hãy đóng ${openDocument.name} trước khi xóa để bảo toàn nội dung"
                    showBulkDeleteConfirm = false
                }
                recycleProtected != null -> {
                    statusMessage = "Không xóa thư mục chứa .recycle để bảo toàn dữ liệu"
                    showBulkDeleteConfirm = false
                }
                unsafe != null -> {
                    statusMessage = "Không thể xác minh an toàn toàn bộ cây thư mục của ${unsafe.name}; không xóa mục này"
                    showBulkDeleteConfirm = false
                }
                else -> {
                    showBulkDeleteConfirm = false
                    deleteInProgress = true
                    scope.launch {
                        try {
                            val result = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                val failed = mutableListOf<File>()
                                val removedPaths = mutableListOf<String>()
                                var recycleBlocked = false
                                var unsafeBlocked = false
                                snapshot.forEach { file ->
                                    when {
                                        file.isDirectory && containsRecycleDirectory(file, { isWithinDirectory(root, it) }) -> {
                                            recycleBlocked = true
                                            failed.add(file)
                                        }
                                        !isSafeInternalTreeForMutation(file, root) -> {
                                            unsafeBlocked = true
                                            failed.add(file)
                                        }
                                        else -> {
                                            val themeKeys = collectThemeKeysRecursively(file)
                                            val deleted = runCatching { file.deleteRecursively() }.getOrDefault(false)
                                            removedPaths.addAll(themeKeys.filter { !File(it).exists() })
                                            if (!deleted || file.exists()) failed.add(file)
                                        }
                                    }
                                }
                                Triple(failed, recycleBlocked to unsafeBlocked, removedPaths)
                            }
                            removeThemePrefs(result.third)
                            selectedFiles.clear()
                            selectedFiles.addAll(result.first)
                            showActionMenu = result.first.isNotEmpty()
                            statusMessage = when {
                                result.second.first -> "Không xóa thư mục chứa .recycle để bảo toàn dữ liệu"
                                result.second.second -> "Một số mục không vượt qua kiểm tra an toàn và đã được giữ nguyên"
                                result.first.isEmpty() -> "Đã xóa các mục đã chọn"
                                else -> "Không thể xóa hoàn toàn: ${result.first.joinToString { it.name }}"
                            }
                            refreshKey++
                        } finally {
                            deleteInProgress = false
                        }
                    }
                }
            }
        }, enabled = !deleteInProgress && !pasteInProgress) { Text("Xóa") } }, dismissButton = { TextButton(onClick = { showBulkDeleteConfirm = false }) { Text("Hủy") } })
    }

    if (showExternalBulkDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showExternalBulkDeleteConfirm = false },
            title = { Text("Xóa ${selectedExternalFiles.size} tệp?") },
            text = {
                Text(selectedExternalFiles.take(6).joinToString("\n") { it.name ?: "(không tên)" } +
                    if (selectedExternalFiles.size > 6) "\n… và ${selectedExternalFiles.size - 6} tệp khác" else "")
            },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            confirmButton = {
                Button(onClick = { performExternalDelete(selectedExternalFiles.toList()) }) { Text("Xóa") }
            },
            dismissButton = { TextButton(onClick = { showExternalBulkDeleteConfirm = false }) { Text("Hủy") } }
        )
    }

    if (showExternalFolderDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showExternalFolderDeleteConfirm = false },
            title = { Text(if (externalFolderDeleteTargets.size == 1) "Xóa thư mục và nội dung?" else "Xóa các mục đã chọn?") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(externalFolderDeleteTargets.take(6).joinToString("\n") { it.name ?: "(không tên)" } +
                        if (externalFolderDeleteTargets.size > 6) "\n… và ${externalFolderDeleteTargets.size - 6} mục khác" else "")
                    when {
                        externalFolderScanIncomplete -> Text("Không thể kiểm tra đầy đủ nội dung của ít nhất một thư mục. MemoVault sẽ từ chối xóa thư mục không thể kiểm tra an toàn.", color = MaterialTheme.colorScheme.error)
                        externalFolderNonTxtCount > 0 -> Text("Cảnh báo: có ${externalFolderNonTxtCount} tệp không phải TXT trong các mục đang chọn hoặc bên trong thư mục đã chọn. Những tệp này cũng sẽ bị xóa.", color = MaterialTheme.colorScheme.error)
                        else -> Text("Các thư mục đã chọn chỉ chứa tệp TXT hoặc thư mục con. Toàn bộ nội dung bên trong sẽ bị xóa.")
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            confirmButton = {
                Button(onClick = { performExternalDelete(externalFolderDeleteTargets) }, enabled = !externalFolderScanIncomplete) { Text(if (externalFolderDeleteTargets.size == 1 && externalFolderDeleteTargets.single().isDirectory) "Xóa thư mục" else "Xóa mục đã chọn") }
            },
            dismissButton = { TextButton(onClick = { showExternalFolderDeleteConfirm = false }) { Text("Hủy") } }
        )
    }

    if (infoFile != null) {
        val file = infoFile!!
        val dateFormat = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
        val created = stableFileCreationTime(file)
        val modified = file.lastModified().takeIf { it > 0L }
        AlertDialog(
            onDismissRequest = { infoFile = null },
            title = { Text("Thông tin tệp") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Tên: ${displayEntryName(file.name, file.isDirectory)}")
                    Text("Ngày tạo: ${created?.let { dateFormat.format(java.util.Date(it)) } ?: "Không khả dụng"}")
                    Text("Chỉnh sửa: ${modified?.let { dateFormat.format(java.util.Date(it)) } ?: "Không khả dụng"}")
                    Text("Dung lượng: ${if (file.isDirectory) "Thư mục" else formatFileSize(file.length())}")
                    Text("Định dạng: ${if (file.isDirectory) "Thư mục" else file.extension.ifBlank { "Không xác định" }}")
                    Text("Vị trí: MemoVault")
                    Text("Đường dẫn: ${file.absolutePath}", style = MaterialTheme.typography.bodySmall)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = { Button(onClick = { infoFile = null }) { Text("Đóng") } }
        )
    }
    if (infoProviderDocument != null) {
        val doc = infoProviderDocument!!
        val uri = doc.externalUri
        AlertDialog(
            onDismissRequest = { infoProviderDocument = null },
            title = { Text("Thông tin tệp được chia sẻ") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Tên: ${doc.title}")
                    Text("Ngày tạo: Nhà cung cấp không cung cấp")
                    Text("Chỉnh sửa: Nhà cung cấp không cung cấp")
                    Text("Dung lượng: ${formatFileSize(doc.file.length())}")
                    Text("Định dạng: TXT")
                    Text("Vị trí: Ứng dụng chia sẻ")
                    Text("Nguồn: ${uri ?: "Không xác định"}", style = MaterialTheme.typography.bodySmall)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = { Button(onClick = { infoProviderDocument = null }) { Text("Đóng") } }
        )
    }
    if (infoExternal != null) {
        val item = infoExternal!!
        val dateFormat = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm", java.util.Locale.getDefault())
        val created = stableFileCreationTime(item)
        val modified = item.lastModified().takeIf { it > 0L }
        AlertDialog(
            onDismissRequest = { infoExternal = null },
            title = { Text(if (item.isDirectory) "Thông tin thư mục" else "Thông tin tệp") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("Tên: ${displayEntryName(item.name, item.isDirectory)}")
                    Text("Ngày tạo: ${created?.let { dateFormat.format(java.util.Date(it)) } ?: "Không khả dụng"}")
                    Text("Chỉnh sửa: ${modified?.let { dateFormat.format(java.util.Date(it)) } ?: "Không khả dụng"}")
                    Text("Dung lượng: ${if (item.isDirectory) "Thư mục" else formatFileSize(item.length())}")
                    Text("Định dạng: ${if (item.isDirectory) "Thư mục" else item.extension.uppercase().ifBlank { "TXT" }}")
                    Text("Vị trí: Bộ nhớ thiết bị")
                    Text("Đường dẫn: ${item.absolutePath}", style = MaterialTheme.typography.bodySmall)
                }
            },
            containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = { Button(onClick = { infoExternal = null }) { Text("Đóng") } }
        )
    }
    if (createMode != null) {
        val memoNameFocusRequester = remember(createMode) { FocusRequester() }
        val keyboardController = LocalSoftwareKeyboardController.current
        androidx.compose.runtime.LaunchedEffect(createMode) {
            if (createMode == CreateMode.FILE) {
                memoNameFocusRequester.requestFocus()
                keyboardController?.show()
            }
        }
        AlertDialog(
            onDismissRequest = { createMode = null; newName = "" },
            title = { Text(if (createMode == CreateMode.FILE) "📝 Tạo ghi chú" else "Tạo thư mục") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    modifier = if (createMode == CreateMode.FILE) Modifier.focusRequester(memoNameFocusRequester) else Modifier,
                    singleLine = true,
                    label = { Text("Tên") }
                )
            },
            containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = { Button(onClick = ::createItem) { Text("Tạo") } },
            dismissButton = { TextButton(onClick = { createMode = null; newName = "" }) { Text("Hủy") } }
        )
    }

    if (fileAction != null) {
        val renameFocusRequester = remember(actionFile) { FocusRequester() }
        val renameKeyboard = LocalSoftwareKeyboardController.current
        androidx.compose.runtime.LaunchedEffect(actionFile) {
            if (actionFile != null) {
                renameFocusRequester.requestFocus()
                renameKeyboard?.show()
            }
        }
        AlertDialog(onDismissRequest = { fileAction = null; actionFile = null },
            title = { Text("Đổi tên") },
            text = { OutlinedTextField(value = androidx.compose.ui.text.input.TextFieldValue(actionInput, androidx.compose.ui.text.TextRange(actionInput.length)), onValueChange = { actionInput = it.text }, modifier = Modifier.focusRequester(renameFocusRequester), singleLine = true, label = { Text("Tên mới") }, suffix = { if (actionFile?.isFile == true && actionFile?.extension.equals("txt", true)) Text(".txt") }) },
            containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = { Button(onClick = {
                if (canMutateFiles()) {
                val src = actionFile!!
                val entered = actionInput.trim()
                val baseName = if (src.isFile && src.extension.equals("txt", true) && entered.endsWith(".txt", true)) entered.dropLast(4) else entered
                val renamed = File(src.parentFile, if (src.isFile && src.extension.equals("txt", true)) "$baseName.txt" else entered)
                val sourceWasDirectory = src.isDirectory
                val oldRoot = src.absolutePath
                val matchingOpenDocs = tabs.filter { doc -> isSameOrDescendantPath(src, doc.file) }
                val openFolderDoc = if (sourceWasDirectory) matchingOpenDocs.firstOrNull() else null
                val savingDoc = matchingOpenDocs.firstOrNull { it.saveMutex.isLocked }
                val safeRename = isSafeInternalTreeForMutation(src, root) &&
                    !(sourceWasDirectory && isReservedRecycleFolderName(entered)) &&
                    isSafeChildName(entered) &&
                    isSafeChildName(renamed.name) &&
                    isSafeChildPath(root, src.parentFile ?: root, renamed)
                val ok = safeRename && openFolderDoc == null && savingDoc == null &&
                    movePathWithoutReplacing(src, renamed)
                if (openFolderDoc != null) statusMessage = "Hãy đóng các ghi chú đang mở trong thư mục ${src.name} trước khi đổi tên"
                else if (savingDoc != null) statusMessage = "Đang lưu ${savingDoc.title}; hãy thử lại sau"
                else if (ok) {
                    moveThemePrefsRecursively(src, renamed)
                    migratePinnedMemoKeys("internal:$oldRoot", "internal:" + renamed.absolutePath, sourceWasDirectory)
                    tabs.filter { doc -> doc.file.absolutePath == oldRoot || (sourceWasDirectory && doc.file.absolutePath.startsWith(oldRoot + File.separator)) }.forEach { doc ->
                        val relative = doc.file.relativeTo(src).path
                        val newFile = if (relative == ".") renamed else File(renamed, relative)
                        doc.file = newFile
                        doc.title = displayEntryName(newFile.name, false)
                    }
                    refreshKey++
                }
                else statusMessage = "Không thể thực hiện thao tác"
                actionFile = null; fileAction = null; actionInput = ""
                }
            }) { Text("Xác nhận") } },
            dismissButton = { TextButton(onClick = { actionFile = null; fileAction = null }) { Text("Hủy") } })
    }
    if (renameExternalFile != null) {
        val externalRenameFocusRequester = remember(renameExternalFile) { FocusRequester() }
        val externalRenameKeyboard = LocalSoftwareKeyboardController.current
        androidx.compose.runtime.LaunchedEffect(renameExternalFile) {
            if (renameExternalFile != null) {
                externalRenameFocusRequester.requestFocus()
                externalRenameKeyboard?.show()
            }
        }
        val renamingDirectory = renameExternalFile?.isDirectory == true
        AlertDialog(
            onDismissRequest = { renameExternalFile = null; renameExternalInput = "" },
            title = { Text(if (renamingDirectory) "Đổi tên thư mục" else "Đổi tên tệp") },
            text = {
                OutlinedTextField(
                    value = androidx.compose.ui.text.input.TextFieldValue(renameExternalInput, androidx.compose.ui.text.TextRange(renameExternalInput.length)),
                    onValueChange = { renameExternalInput = it.text },
                    modifier = Modifier.focusRequester(externalRenameFocusRequester),
                    singleLine = true,
                    label = { Text("Tên mới") },
                    suffix = { if (!renamingDirectory) Text(".txt") }
                )
            },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            confirmButton = {
                Button(onClick = {
                    if (canMutateFiles()) {
                    val source = renameExternalFile
                    val entered = renameExternalInput.trim()
                    val baseName = if (source?.isFile == true && entered.endsWith(".txt", true)) entered.dropLast(4) else entered
                    val newName = if (source?.isFile == true) "$baseName.txt" else entered
                    val sourcePath = source?.uri?.path?.let(::File)
                    val destination = if (sourcePath?.parentFile != null) File(sourcePath.parentFile, newName) else null
                    val pathsBefore = sourcePath?.let(::externalTreePaths)
                    val matchingOpenDocs = if (sourcePath == null) emptyList() else tabs.filter { doc ->
                        doc.isExternal && doc.externalUri?.scheme == "file" && doc.externalUri?.path?.let { openPath ->
                            openPath == sourcePath.absolutePath ||
                                (sourcePath.isDirectory && openPath.startsWith(sourcePath.absolutePath.trimEnd(File.separatorChar) + File.separator))
                        } == true
                    }
                    val wasDirectory = sourcePath?.isDirectory == true
                    val openFolderDoc = if (wasDirectory) matchingOpenDocs.firstOrNull() else null
                    val dirtyOpenDoc = matchingOpenDocs.firstOrNull { !it.savedState.value }
                    val savingOpenDoc = matchingOpenDocs.firstOrNull { it.saveMutex.isLocked }
                    val valid = source != null && sourcePath != null && source?.uri?.scheme == "file" && destination != null &&
                        !isExternalRootFolder(sourcePath) && isAllowedDevicePath(sourcePath) &&
                        isSafeChildName(newName) &&
                        !(sourcePath.isDirectory && isReservedRecycleFolderName(newName)) &&
                        sourcePath.parentFile?.let { parent ->
                            isAllowedDevicePath(parent) && isAllowedDevicePath(destination) &&
                                !java.nio.file.Files.isSymbolicLink(destination.toPath()) &&
                                runCatching { destination.canonicalFile.parentFile == parent.canonicalFile }.getOrDefault(false)
                        } == true
                    when {
                        !valid -> statusMessage = "Tên hoặc vị trí không hợp lệ"
                        openFolderDoc != null -> statusMessage = "Hãy đóng các ghi chú đang mở trong thư mục ${sourcePath!!.name} trước khi đổi tên"
                        savingOpenDoc != null -> statusMessage = "Đang lưu ${savingOpenDoc.title}; hãy thử lại sau"
                        dirtyOpenDoc != null -> statusMessage = "Hãy lưu ${dirtyOpenDoc.title} trước khi đổi tên"
                        destination!!.exists() -> statusMessage = "Tên đã tồn tại"
                        pathsBefore == null -> statusMessage = "Không thể truy cập đầy đủ nội dung thư mục"
                        else -> {
                            val ok = movePathWithoutReplacing(sourcePath!!, destination!!)
                            if (ok) {
                                matchingOpenDocs.forEach { doc ->
                                    val oldPath = File(doc.externalUri?.path ?: return@forEach)
                                    val relative = if (oldPath == sourcePath) null else oldPath.relativeTo(sourcePath!!)
                                    val updatedFile = if (relative == null) destination!! else File(destination!!, relative.path)
                                    doc.externalUri = updatedFile.uri
                                    doc.file = updatedFile
                                    if (relative == null) doc.title = displayEntryName(updatedFile.name, false)
                                    if (wasDirectory) {
                                        val returnFolder = doc.returnExternalFolder
                                        if (returnFolder != null && (returnFolder.absolutePath == sourcePath!!.absolutePath ||
                                            returnFolder.absolutePath.startsWith(sourcePath!!.absolutePath.trimEnd(File.separatorChar) + File.separator))) {
                                            val returnRelative = if (returnFolder == sourcePath) null else returnFolder.relativeTo(sourcePath!!)
                                            doc.returnExternalFolder = if (returnRelative == null) destination!! else File(destination!!, returnRelative.path)
                                        }
                                    }
                                }
                                migrateExternalMetadata(sourcePath!!, destination!!, pathsBefore!!, wasDirectory)
                                statusMessage = if (wasDirectory) "Đã đổi tên thư mục" else "Đã đổi tên tệp"
                                refreshKey++
                            } else statusMessage = "Không thể đổi tên tại vị trí này"
                        }
                    }
                    renameExternalFile = null
                    renameExternalInput = ""
                    }
                }) { Text("Đổi tên") }
            },
            dismissButton = {
                TextButton(onClick = { renameExternalFile = null; renameExternalInput = "" }) { Text("Hủy") }
            }
        )
    }

    if (showSaveAsDialog && pendingSaveAs != null) {
        val defaultDeviceFolder = externalFolder?.takeIf { it.uri != externalRoot?.uri && it.canWrite() && it.uri.path?.let(::File)?.let { f -> isAllowedDevicePath(f) } == true }
            ?: deviceFolder("Documents") ?: deviceFolder("Download")
        val deviceFolder = saveAsFolder ?: defaultDeviceFolder
        val canSaveToDevice = deviceFolder?.canWrite() == true
        AlertDialog(
            onDismissRequest = { showSaveAsDialog = false; pendingSaveAs = null; showSaveAsFolderPicker = false },
            title = { Text("Xuất bản sao") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = saveAsName,
                        onValueChange = { saveAsName = it },
                        singleLine = true,
                        label = { Text("Tên tệp") },
                        suffix = { Text(".txt") }
                    )
                    Text("Vị trí lưu", style = MaterialTheme.typography.labelLarge)
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = saveAsTarget == "internal",
                            onClick = { saveAsTarget = "internal" },
                            shape = SegmentedButtonDefaults.itemShape(0, if (canSaveToDevice) 2 else 1),
                            colors = SegmentedButtonDefaults.colors(
                                activeContainerColor = if (darkTheme) Color(0xFF3A4147) else Color(0xFFE1E6E9),
                                activeContentColor = MaterialTheme.colorScheme.onSurface,
                                inactiveContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        ) { Text("MemoVault") }
                        if (canSaveToDevice) {
                            SegmentedButton(
                                selected = saveAsTarget == "device",
                                onClick = { saveAsTarget = "device"; if (saveAsFolder == null || saveAsFolder?.uri == externalRoot?.uri) saveAsFolder = defaultDeviceFolder },
                                shape = SegmentedButtonDefaults.itemShape(1, 2),
                                colors = SegmentedButtonDefaults.colors(
                                    activeContainerColor = if (darkTheme) Color(0xFF3A4147) else Color(0xFFE1E6E9),
                                    activeContentColor = MaterialTheme.colorScheme.onSurface,
                                    inactiveContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                                    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) { Text("Thiết bị") }
                        }
                    }
                    val destinationLabel = if (saveAsTarget == "device" && canSaveToDevice) {
                        "Bộ nhớ thiết bị · ${deviceFolder?.name ?: "thư mục hiện tại"}"
                    } else {
                        "MemoVault / Notes / ${(saveAsInternalFolder ?: currentFolder).relativeToOrNull(root)?.path ?: ""}"
                    }
                    Text(destinationLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    if (saveAsTarget == "device" && canSaveToDevice) {
                        TextButton(onClick = { showSaveAsFolderPicker = true }) { Text("Chọn thư mục lưu…") }
                    } else {
                        TextButton(onClick = { showSaveAsInternalFolderPicker = true }) { Text("Chọn thư mục lưu…") }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            confirmButton = {
                Button(onClick = {
                    val source = pendingSaveAs
                    val typedName = saveAsName.trim()
                    val baseName = if (typedName.endsWith(".txt", ignoreCase = true)) typedName.dropLast(4).trim() else typedName
                    if (source == null || baseName.isBlank() || baseName.contains('/') || baseName.contains('\\')) {
                        statusMessage = "Tên tệp không hợp lệ"
                    } else {
                        val fileName = "$baseName.txt"
                        val targetMode = saveAsTarget
                        val targetDeviceFolder = deviceFolder
                        val targetInternalFolder = saveAsInternalFolder ?: currentFolder
                        val rootSnapshot = root
                        val canWriteDevice = canSaveToDevice
                        scope.launch {
                            val outcome = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                                runCatching {
                                    if (targetMode == "device") {
                                        check(canWriteDevice && targetDeviceFolder != null && targetDeviceFolder.uri.path?.let(::File)?.let { isAllowedDevicePath(it) } == true) { "Chỉ có thể lưu bên trong Documents hoặc Download" }
                                        val destinationFile = File(targetDeviceFolder!!.uri.path ?: error("Không xác định được thư mục đích"), fileName)
                                        check(!java.nio.file.Files.isSymbolicLink(destinationFile.toPath()) && isAllowedDevicePath(destinationFile) &&
                                            runCatching { destinationFile.canonicalFile.parentFile == targetDeviceFolder.canonicalFile }.getOrDefault(false)
                                        ) { "Chỉ có thể lưu trực tiếp trong Documents hoặc Download" }
                                        check(copyStreamToNewFileSafely(destinationFile) { source.inputStream() }) {
                                            "Không thể ghi bản sao đầy đủ vào vị trí đã chọn"
                                        }
                                    } else {
                                        check(runCatching { val path = targetInternalFolder.canonicalPath; val base = rootSnapshot.canonicalPath; path == base || path.startsWith(base + File.separator) }.getOrDefault(false)) { "Chỉ có thể lưu trong MemoVault" }
                                        val destination = File(targetInternalFolder, fileName)
                                        check(isSafeChildPath(rootSnapshot, targetInternalFolder, destination)) { "Chỉ có thể lưu trực tiếp trong thư mục MemoVault đã chọn" }
                                        check(copyStreamToNewFileSafely(destination) { source.inputStream() }) {
                                            "Không thể ghi bản sao đầy đủ vào MemoVault"
                                        }
                                    }
                                }
                            }
                            outcome.onSuccess {
                                refreshKey++
                                statusMessage = "Đã xuất bản sao TXT"
                            }.onFailure {
                                if (it is kotlinx.coroutines.CancellationException) throw it
                                statusMessage = it.message ?: "Không thể lưu bản sao TXT"
                            }
                        }
                    }
                    showSaveAsDialog = false
                    pendingSaveAs = null
                }) { Text("Xuất bản sao") }
            },
            dismissButton = {
                TextButton(onClick = { showSaveAsDialog = false; pendingSaveAs = null; showSaveAsFolderPicker = false }) { Text("Hủy") }
            }
        )
    }

    if (showSaveAsFolderPicker) {
        val pickerRoot = externalRoot
        val pickerFolder = saveAsFolder ?: deviceFolder("Documents") ?: deviceFolder("Download") ?: pickerRoot
        val pickerPath = pickerFolder?.uri?.path?.let(::File)
        val pickerIsStorageRoot = pickerPath != null && runCatching { pickerPath.canonicalFile == Environment.getExternalStorageDirectory().canonicalFile }.getOrDefault(false)
        val childFolders = if (pickerIsStorageRoot) listOfNotNull(deviceFolder("Documents"), deviceFolder("Download")) else pickerFolder?.listFiles()
            ?.filter { it.isDirectory && !it.name.equals(".recycle", true) && it.uri.path?.let(::File)?.let { f -> isAllowedDevicePath(f) } == true }
            ?.sortedWith(Comparator { a, b -> compareVietnameseNames(a.name.orEmpty(), b.name.orEmpty()) })
            .orEmpty()
        AlertDialog(
            onDismissRequest = { showSaveAsFolderPicker = false },
            title = { Text("Chọn thư mục lưu") },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        if (pickerFolder?.uri?.scheme == "file") pickerFolder.uri.path.orEmpty()
                        else pickerFolder?.name ?: "Bộ nhớ thiết bị",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pickerFolder != null && pickerRoot != null && pickerFolder.uri != pickerRoot.uri) {
                        TextButton(onClick = { saveAsFolder = pickerFolder.parentFile ?: pickerRoot }) { Text("↑ Thư mục cha") }
                    }
                    OutlinedTextField(value = saveAsNewFolderName, onValueChange = { saveAsNewFolderName = it }, singleLine = true, label = { Text("Tên thư mục mới") })
                    TextButton(
                        enabled = pickerPath != null && isAllowedDevicePath(pickerPath) && saveAsNewFolderName.isNotBlank(),
                        onClick = {
                            val parent = pickerPath
                            val name = saveAsNewFolderName.trim()
                            if (parent == null || !isAllowedDevicePath(parent) || !isSafeChildName(name) || isReservedRecycleFolderName(name)) {
                                statusMessage = "Tên thư mục không hợp lệ"
                            } else {
                                val created = File(parent, name)
                                if (java.nio.file.Files.isSymbolicLink(created.toPath()) || !isAllowedDevicePath(created) ||
                                    runCatching { created.canonicalFile.parentFile != parent.canonicalFile }.getOrDefault(true)
                                ) statusMessage = "Tên thư mục không hợp lệ"
                                else if (created.exists()) statusMessage = "Tên thư mục đã tồn tại"
                                else if (!created.mkdir()) statusMessage = "Không thể tạo thư mục tại vị trí này"
                                else {
                                    saveAsFolder = created
                                    saveAsNewFolderName = ""
                                    refreshKey++
                                    statusMessage = "Đã tạo thư mục"
                                }
                            }
                        }
                    ) { Text("Tạo thư mục mới") }
                    if (childFolders.isEmpty()) Text("Không có thư mục con.", style = MaterialTheme.typography.bodySmall)
                    childFolders.forEach { child ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                .clickable { saveAsFolder = child }
                                .padding(horizontal = 8.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.FolderOpen, null, tint = appThemeAccent)
                            Text(child.name ?: "Thư mục", Modifier.padding(start = 10.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            confirmButton = {
                Button(enabled = pickerPath != null && isAllowedDevicePath(pickerPath), onClick = { saveAsTarget = "device"; saveAsFolder = pickerFolder; showSaveAsFolderPicker = false }) { Text("Chọn thư mục này") }
            },
            dismissButton = { TextButton(onClick = { showSaveAsFolderPicker = false }) { Text("Hủy") } }
        )
    }

    if (showSaveAsInternalFolderPicker) {
        val pickerFolder = (saveAsInternalFolder ?: currentFolder).canonicalFile
        val rootFolder = root.canonicalFile
        val childFolders = pickerFolder.listFiles()
            ?.filter { it.isDirectory && !isInsideRecycleDirectory(it) && !it.name.equals(".recycle", true) && runCatching { val path = it.canonicalPath; val base = rootFolder.canonicalPath; path == base || path.startsWith(base + File.separator) }.getOrDefault(false) }
            ?.sortedWith(Comparator { a, b -> compareVietnameseNames(a.name, b.name) })
            .orEmpty()
        AlertDialog(
            onDismissRequest = { showSaveAsInternalFolderPicker = false },
            title = { Text("Chọn thư mục lưu") },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    Text(
                        "MemoVault / Notes / ${pickerFolder.relativeToOrNull(rootFolder)?.path ?: ""}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (pickerFolder != rootFolder) {
                        TextButton(onClick = { saveAsInternalFolder = pickerFolder.parentFile?.takeIf { parent -> runCatching { val path = parent.canonicalPath; val base = rootFolder.canonicalPath; path == base || path.startsWith(base + File.separator) }.getOrDefault(false) } ?: rootFolder }) { Text("↑ Thư mục cha") }
                    }
                    if (childFolders.isEmpty()) Text("Không có thư mục con.", style = MaterialTheme.typography.bodySmall)
                    childFolders.forEach { child ->
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                                .clickable { saveAsInternalFolder = child }
                                .padding(horizontal = 8.dp, vertical = 11.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.FolderOpen, null, tint = appThemeAccent)
                            Text(child.name, Modifier.padding(start = 10.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp,
            confirmButton = {
                Button(onClick = { saveAsInternalFolder = pickerFolder; saveAsTarget = "internal"; showSaveAsInternalFolderPicker = false }) { Text("Chọn thư mục này") }
            },
            dismissButton = { TextButton(onClick = { showSaveAsInternalFolderPicker = false }) { Text("Hủy") } }
        )
    }

    if (showCalculator) {
        CalculatorDialog(onDismiss = { showCalculator = false })
    }

    if (showFindDialog && selectedDocument != null) {
        val doc = selectedDocument!!
        val editorRevision = doc.editorRevision.value
        val matchCount = remember(editorRevision, findQuery, findCaseSensitive) {
            val source = doc.editor?.text?.toString() ?: doc.content?.toString() ?: doc.textState.value
            if (findQuery.isBlank()) 0 else Regex(Regex.escape(findQuery), if (findCaseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)).findAll(source).count()
        }
        AlertDialog(onDismissRequest = { showFindDialog = false }, title = { Text("Tìm trong văn bản") }, text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = findQuery, onValueChange = { findQuery = it }, singleLine = true, label = { Text("Từ hoặc cụm từ cần tìm") })
                Row(verticalAlignment = Alignment.CenterVertically) { Text("Phân biệt hoa thường", Modifier.weight(1f)); Switch(checked = findCaseSensitive, onCheckedChange = { findCaseSensitive = it }) }
                Text("Tìm thấy $matchCount kết quả · Sora Editor sẽ đánh dấu các vị trí khớp", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
            }
        }, containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(enabled = findQuery.isNotBlank() && matchCount > 0, onClick = {
                    searchActive = true
                    searchResultIndex = 0
                    doc.pendingSearchJump = true
                    doc.editor?.searcher?.search(findQuery, EditorSearcher.SearchOptions(!findCaseSensitive, false))
                    showFindDialog = false
                }) { Text("Tìm và đánh dấu") }
            }
        }, dismissButton = { TextButton(onClick = { showFindDialog = false }) { Text("Đóng") } })
    }


    fun cancelAppSettings() {
        val snapshot = appSettingsSnapshot
        if (snapshot != null) {
            onThemeChange(snapshot.darkTheme)
            appTheme = snapshot.appTheme
            defaultMemoIcon = snapshot.defaultMemoIcon
            defaultFolderIcon = snapshot.defaultFolderIcon
            themePrefs.edit()
                .putString("setting_app_theme", snapshot.appTheme)
                .putString("setting_default_memo_icon", snapshot.defaultMemoIcon)
                .putString("setting_default_folder_icon", snapshot.defaultFolderIcon)
                .apply()
            refreshKey++
        }
        appSettingsSnapshot = null
        showAppSettings = false
    }

    fun cancelEditorSettings() {
        val snapshot = editorSettingsSnapshot
        if (snapshot != null) {
            showLineNumbers = snapshot.lineNumbers
            fontSize = snapshot.fontSize
            fontFamily = snapshot.fontFamily
            snapshot.document?.let { doc ->
                snapshot.editorTheme?.let { theme ->
                    doc.editorTheme.value = theme
                    themePrefs.edit().putString(documentThemeKey(doc), theme).apply()
                }
            }
            savedThemes.clear()
            savedThemes.addAll(snapshot.savedThemes)
            themePrefs.edit()
                .putBoolean("setting_line_numbers", snapshot.lineNumbers)
                .putInt("setting_font_size", snapshot.fontSize)
                .putString("setting_font_family", snapshot.fontFamily)
                .putString("_saved_theme_list", snapshot.savedThemes.joinToString("\n"))
                .apply()
        }
        editorSettingsSnapshot = null
        showEditorSettings = false
    }

    if (showAppSettings) {
        AlertDialog(onDismissRequest = { cancelAppSettings() }, title = { Text("Cài đặt MemoVault") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Giao diện sáng/tối", Modifier.weight(1f))
                        Switch(checked = darkTheme, onCheckedChange = onThemeChange, colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF59636D), checkedTrackColor = Color(0xFFCFD6DA), uncheckedThumbColor = Color(0xFF89939B), uncheckedTrackColor = Color(0xFFE6E9EB)))
                    }
                    Text("Giao diện ứng dụng")
                    Text("Chỉ áp dụng cho màn hình chờ, quản lý ghi chú và thanh điều hướng.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                        columns = GridCells.Fixed(5),
                        modifier = Modifier.fillMaxWidth().height(196.dp),
                        horizontalArrangement = Arrangement.spacedBy(9.dp),
                        verticalArrangement = Arrangement.spacedBy(9.dp)
                    ) {
                        items(appThemePalette) { option ->
                            val theme = option.first
                            val tint = option.second
                            val selectionOutline = MaterialTheme.colorScheme.onSurface
                            Box(
                                modifier = Modifier.fillMaxWidth().height(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier.size(30.dp).clip(CircleShape).background(tint)
                                        .clickable { appTheme = theme }
                                        .then(if (appTheme == theme) Modifier.drawBehind {
                                            drawCircle(selectionOutline, style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
                                            drawCircle(tint, radius = size.minDimension / 2f - 2.dp.toPx(), style = androidx.compose.ui.graphics.drawscope.Stroke(width = 2.dp.toPx()))
                                        } else Modifier)
                                )
                            }
                        }
                    }
                    HorizontalDivider()
                    TextButton(onClick = {
                        colorPickerTarget = "app"
                        pickerColor = appThemeAccent
                        showColorPicker = true
                    }) { Icon(Icons.Default.Palette, null); Text("  Chọn màu tùy chỉnh") }
                    Text("Biểu tượng mặc định", style = MaterialTheme.typography.titleSmall)
                    Text("Đổi biểu tượng mặc định cho thư mục và TXT. Biểu tượng đã tùy chỉnh riêng được giữ nguyên.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("Thư mục", Modifier.weight(1f))
                        MemoVaultFileIcon(true, MaterialTheme.colorScheme.onSurface, Modifier.size(36.dp), defaultFolderIcon)
                        TextButton(onClick = { defaultIconPickerTarget = "folder"; showDefaultIconPicker = true }) { Text("Thay đổi") }
                    }
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text("TXT / Ghi chú", Modifier.weight(1f))
                        MemoVaultFileIcon(false, MaterialTheme.colorScheme.onSurface, Modifier.size(36.dp), defaultMemoIcon)
                        TextButton(onClick = { defaultIconPickerTarget = "memo"; showDefaultIconPicker = true }) { Text("Thay đổi") }
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = { Button(onClick = { appSettingsSnapshot = null; showAppSettings = false }) { Text("Hoàn tất") } },
            dismissButton = { TextButton(onClick = { cancelAppSettings() }) { Text("Hủy") } }
        )
    }

    if (showDefaultIconPicker) {
        val memoTarget = defaultIconPickerTarget == "memo"
        val options = if (memoTarget) defaultMemoIconOptions else defaultFolderIconOptions
        AlertDialog(onDismissRequest = { showDefaultIconPicker = false },
            title = { Text(if (memoTarget) "Biểu tượng mặc định cho TXT / Ghi chú" else "Biểu tượng mặc định cho thư mục") },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.chunked(3).forEach { optionRow ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            optionRow.forEach { option ->
                                val chosen = (if (memoTarget) defaultMemoIcon else defaultFolderIcon) == option.first
                                val optionBackground = when {
                                    chosen && darkTheme -> Color(0xFF3A4147)
                                    chosen -> Color(0xFFDCE3E7)
                                    darkTheme -> Color(0xFF252B30)
                                    else -> Color(0xFFECEFF1)
                                }
                                Column(Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(optionBackground)
                                    .clickable {
                                        if (memoTarget) { defaultMemoIcon = option.first; themePrefs.edit().putString("setting_default_memo_icon", option.first).apply() }
                                        else { defaultFolderIcon = option.first; themePrefs.edit().putString("setting_default_folder_icon", option.first).apply() }
                                        refreshKey++
                                        showDefaultIconPicker = false
                                    }.padding(vertical = 12.dp, horizontal = 5.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    MemoVaultFileIcon(!memoTarget, MaterialTheme.colorScheme.onSurface, Modifier.size(40.dp), option.first)
                                }
                            }
                            repeat(3-optionRow.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }, confirmButton = { TextButton(onClick = { showDefaultIconPicker = false }) { Text("Đóng") } },
            containerColor = if (darkTheme) Color(0xFF20262B) else Color(0xFFF5F6F7),
            tonalElevation = 0.dp
        )
    }

    if (showColorPicker) {
        AlertDialog(
            onDismissRequest = { showColorPicker = false },
            title = { Text("Chọn màu giao diện") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (colorPickerTarget == "app") {
                        ColorHslPicker("Màu chủ đạo của ứng dụng", pickerColor, darkTheme) { pickerColor = it }
                        Text("Chỉ màu chủ đạo của ứng dụng thay đổi; các vùng khác giữ nguyên.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    } else {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { pickerColorSlot = "dark" }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp), colors = ButtonDefaults.buttonColors(containerColor = pickerDarkColor)) { Text("Tên file", color = bestOnColor(pickerDarkColor), maxLines = 1) }
                            Button(onClick = { pickerColorSlot = "light" }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp), colors = ButtonDefaults.buttonColors(containerColor = pickerLightColor)) { Text("Nền nội dung", color = bestOnColor(pickerLightColor), maxLines = 1) }
                        }
                        val selectedPickerColor = when (pickerColorSlot) {
                            "dark" -> pickerDarkColor
                            "light" -> pickerLightColor
                            else -> pickerDarkColor
                        }
                        ColorHslPicker(
                            when (pickerColorSlot) { "dark" -> "Chỉnh màu tên file"; else -> "Chỉnh màu nền nội dung" },
                            selectedPickerColor,
                            darkTheme
                        ) { color ->
                            when (pickerColorSlot) {
                                "dark" -> pickerDarkColor = color
                                "light" -> pickerLightColor = color
                                else -> pickerDarkColor = color
                            }
                        }
                        Row(Modifier.fillMaxWidth().height(38.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(7.dp)).background(pickerDarkColor))
                            Box(Modifier.weight(1f).fillMaxSize().clip(RoundedCornerShape(7.dp)).background(pickerLightColor))
                        }
                        Text("Hai màu lần lượt dùng cho tên file và nền nội dung.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (colorPickerTarget == "app") {
                        appTheme = "Custom:#%06X".format(pickerColor.toArgb() and 0xFFFFFF)
                    } else {
                        selectedDocument?.let { doc ->
                            val darkHex = "#%06X".format(pickerDarkColor.toArgb() and 0xFFFFFF)
                            val lightHex = "#%06X".format(pickerLightColor.toArgb() and 0xFFFFFF)
                            doc.editorTheme.value = "Custom|$darkHex|$lightHex"
                            themePrefs.edit().putString(documentThemeKey(doc), doc.editorTheme.value).apply()
                            statusMessage = "Đã áp dụng giao diện màu tùy chỉnh"
                        }
                    }
                    showColorPicker = false
                }) { Text("Áp dụng") }
            },
            dismissButton = { TextButton(onClick = { showColorPicker = false }) { Text("Hủy") } },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        )
    }

    if (showMemoIconPicker) {
        val activeDoc = selectedDocument
        val iconKey = activeDoc?.let { if (it.isExternal) "memo_icon:external:${it.externalUri}" else "memo_icon:internal:${it.file.absolutePath}" }
        AlertDialog(
            onDismissRequest = { showMemoIconPicker = false },
            title = { Text("Biểu tượng ghi chú") },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    Text("Chọn biểu tượng hiển thị cho tệp trên màn hình MemoVault.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    memoIconCategories.forEach { (category, icons) ->
                        if (icons.isNotEmpty()) {
                            Text(category, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 3.dp))
                            icons.chunked(6).forEach { row ->
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
                                    row.forEach { glyph ->
                                        TextButton(onClick = {
                                            if (iconKey != null) themePrefs.edit().putString(iconKey, glyph).apply()
                                            showMemoIconPicker = false
                                            refreshKey++
                                        }, contentPadding = PaddingValues(3.dp), modifier = Modifier.size(44.dp)) {
                                            Text(glyph, fontSize = 23.sp)
                                        }
                                    }
                                    repeat(6 - row.size) { Spacer(Modifier.size(44.dp)) }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (iconKey != null) themePrefs.edit().remove(iconKey).apply()
                    showMemoIconPicker = false
                    refreshKey++
                }) { Text("Dùng biểu tượng mặc định") }
            },
            dismissButton = { TextButton(onClick = { showMemoIconPicker = false }) { Text("Đóng") } },
            containerColor = MaterialTheme.colorScheme.surface,
            tonalElevation = 0.dp
        )
    }

    if (showEditorSettings) {
        AlertDialog(onDismissRequest = { cancelEditorSettings() }, title = { Text("Cài đặt trình soạn thảo") },
            text = { Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Text("Hiển thị số dòng", Modifier.weight(1f))
                    Switch(checked = showLineNumbers, onCheckedChange = { showLineNumbers = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color(0xFF59636D), checkedTrackColor = Color(0xFFCFD6DA), uncheckedThumbColor = Color(0xFF89939B), uncheckedTrackColor = Color(0xFFE6E9EB)))
                }
                Text("Cỡ chữ: $fontSize sp")
                Slider(value = fontSize.toFloat(), onValueChange = { fontSize = it.toInt().coerceIn(10, 20) }, valueRange = 10f..20f, steps = 9, colors = SliderDefaults.colors(thumbColor = Color(0xFF59636D), activeTrackColor = Color(0xFF687780), inactiveTrackColor = Color(0xFFD9DEE1)))
                Text("Phông chữ")
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf("Sans", "Serif", "Monospace").forEachIndexed { i, f ->
                        SegmentedButton(selected = fontFamily == f, onClick = { fontFamily = f },
                            shape = SegmentedButtonDefaults.itemShape(i, 3), colors = SegmentedButtonDefaults.colors(activeContainerColor = Color(0xFFE1E6E9), activeContentColor = Color(0xFF39434B), inactiveContainerColor = Color(0xFFF0F2F3), inactiveContentColor = Color(0xFF59636D))) { Text(when (f) { "Sans" -> "Sans"; "Serif" -> "Serif"; else -> "Code" }) }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("Màu nền riêng cho tệp đang mở", style = MaterialTheme.typography.titleSmall)
                    Text("Giao diện tối sẽ tạm dùng nền tối.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                val activeDoc = selectedDocument
                val fileThemes = fileThemePresets
                androidx.compose.foundation.lazy.grid.LazyVerticalGrid(
                    columns = GridCells.Fixed(6),
                    modifier = Modifier.fillMaxWidth().height(144.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(fileThemes) { theme ->
                        ThemeSwatch(theme, activeDoc?.editorTheme?.value == theme, appThemeAccent, onClick = {
                            activeDoc?.let { doc ->
                                doc.editorTheme.value = theme
                                themePrefs.edit().putString(documentThemeKey(doc), theme).apply()
                            }
                        })
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                TextButton(onClick = {
                    colorPickerTarget = "memo"
                    val initialColors = activeDoc?.let { themeTileColors(it.editorTheme.value, appThemeAccent) }
                    pickerDarkColor = initialColors?.first ?: appThemeAccent
                    pickerLightColor = initialColors?.second ?: appThemeAccent.copy(alpha = 0.14f).compositeOver(Color.White)
                    pickerColorSlot = "dark"
                    showColorPicker = true
                }, enabled = activeDoc != null) { Icon(Icons.Default.Palette, null); Text("  Tạo giao diện từ màu") }
                TextButton(onClick = { photoPicker.launch(androidx.activity.result.PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }, enabled = activeDoc != null) { Icon(Icons.Default.Palette, null); Text("  Chọn ảnh làm giao diện") }
                }
                if (activeDoc?.editorTheme?.value?.startsWith("Photo|") == true) {
                    val parts = activeDoc.editorTheme.value.split("|")
                    var cropZoom by remember(activeDoc.editorTheme.value) { mutableStateOf(parts.getOrNull(3)?.toFloatOrNull() ?: 1f) }
                    var cropX by remember(activeDoc.editorTheme.value) { mutableStateOf(parts.getOrNull(4)?.toFloatOrNull() ?: 0f) }
                    var cropY by remember(activeDoc.editorTheme.value) { mutableStateOf(parts.getOrNull(5)?.toFloatOrNull() ?: 0f) }
                    var cropBlur by remember(activeDoc.editorTheme.value) { mutableStateOf(if (parts.getOrNull(11) == "blur-v1") parts.getOrNull(9)?.toFloatOrNull()?.coerceIn(0f, 24f) ?: 0f else 0f) }
                    var cropBrightness by remember(activeDoc.editorTheme.value) {
                        mutableStateOf(parts.getOrNull(10)?.toFloatOrNull() ?: -(parts.getOrNull(6)?.toFloatOrNull() ?: 0.18f))
                    }
                    val cropPreview = remember(parts.getOrNull(1)) { parts.getOrNull(1)?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() } }
                    if (cropPreview != null) {
                        Box(Modifier.width(112.dp).height(196.dp).align(Alignment.CenterHorizontally).clip(RoundedCornerShape(12.dp))) {
                            PhotoThemeImage(cropPreview, cropZoom, cropX, cropY, cropBlur, Modifier.fillMaxSize(), onPanChange = { x, y -> cropX = x; cropY = y })
                            if (cropBrightness < 0f) Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = -cropBrightness)))
                            else if (cropBrightness > 0f) Box(Modifier.fillMaxSize().background(Color.White.copy(alpha = cropBrightness)))
                        }
                    }
                    Text("Điều chỉnh vùng ảnh nền", style = MaterialTheme.typography.titleSmall)
                    Text("Thu phóng: ${"%.1f".format(cropZoom)}×")
                    Slider(value = cropZoom, onValueChange = { cropZoom = it }, valueRange = 1f..2.5f, colors = SliderDefaults.colors(thumbColor = Color(0xFF59636D), activeTrackColor = Color(0xFF687780), inactiveTrackColor = Color(0xFFD9DEE1)))
                    Text("Dịch ngang")
                    Slider(value = cropX, onValueChange = { cropX = it }, valueRange = -1f..1f, colors = SliderDefaults.colors(thumbColor = Color(0xFF59636D), activeTrackColor = Color(0xFF687780), inactiveTrackColor = Color(0xFFD9DEE1)))
                    Text("Dịch dọc")
                    Slider(value = cropY, onValueChange = { cropY = it }, valueRange = -1f..1f, colors = SliderDefaults.colors(thumbColor = Color(0xFF59636D), activeTrackColor = Color(0xFF687780), inactiveTrackColor = Color(0xFFD9DEE1)))
                    Text("Độ sáng / tối: ${(50 + cropBrightness * 50 / 0.90f).toInt().coerceIn(0, 100)}%")
                    Slider(value = cropBrightness, onValueChange = { cropBrightness = it }, valueRange = -0.90f..0.90f, colors = SliderDefaults.colors(thumbColor = Color(0xFF59636D), activeTrackColor = Color(0xFF687780), inactiveTrackColor = Color(0xFFD9DEE1)))
                    Text("Độ nhòe ảnh: ${"%.1f".format(cropBlur)} dp")
                    Slider(value = cropBlur, onValueChange = { cropBlur = it }, valueRange = 0f..24f, colors = SliderDefaults.colors(thumbColor = Color(0xFF59636D), activeTrackColor = Color(0xFF687780), inactiveTrackColor = Color(0xFFD9DEE1)))
                    TextButton(onClick = {
                        val cropBitmap = parts.getOrNull(1)?.let { BitmapFactory.decodeFile(it) }
                        val palette = cropBitmap?.let { bitmap ->
                            try {
                                extractPhotoTilePalette(bitmap, cropZoom, cropX, cropY)
                            } finally {
                                bitmap.recycle()
                            }
                        }
                        activeDoc.editorTheme.value = "Photo|${parts.getOrNull(1)}|${palette?.first ?: parts.getOrNull(2)}|$cropZoom|$cropX|$cropY|${parts.getOrNull(6)?.toFloatOrNull() ?: 0.18f}|${palette?.second ?: parts.getOrNull(7) ?: parts.getOrNull(2)}|${palette?.third ?: parts.getOrNull(8) ?: "#FFFFFF"}|$cropBlur|$cropBrightness|blur-v1"
                        themePrefs.edit().putString(documentThemeKey(activeDoc), activeDoc.editorTheme.value).apply()
                    }) { Text("Áp dụng vùng cắt") }
                }
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                TextButton(onClick = {
                    activeDoc?.let { doc ->
                        if (savedThemes.none { it == doc.editorTheme.value }) {
                            savedThemes.add(doc.editorTheme.value)
                            themePrefs.edit().putString("_saved_theme_list", savedThemes.joinToString("\n")).apply()
                        }
                        statusMessage = "Đã lưu giao diện"
                    }
                }, enabled = activeDoc != null) { Text("Lưu giao diện này") }
                TextButton(onClick = {
                    editorSettingsSnapshot = null
                    showEditorSettings = false
                    showThemeManager = true
                }) { Text("Quản lý giao diện đã lưu (${savedThemes.size})") }
                }
                Text("Màu nền được lưu riêng theo từng tệp. Chữ tự chuyển sáng/tối theo độ sáng của giao diện; độ nhòe ảnh độc lập với độ sáng/tối và không làm ảnh trong suốt.",
                    style = MaterialTheme.typography.bodySmall)
            } }, containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = { Button(onClick = { editorSettingsSnapshot = null; showEditorSettings = false }) { Text("Hoàn tất") } },
            dismissButton = { TextButton(onClick = { cancelEditorSettings() }) { Text("Hủy") } })
    }
    if (showThemeManager) {
        AlertDialog(
            onDismissRequest = { showThemeManager = false },
            title = { Text("Quản lý giao diện riêng") },
            text = {
                if (savedThemes.isEmpty()) Text("Chưa có giao diện nào được lưu.")
                else Column(Modifier.verticalScroll(rememberScrollState())) {
                    savedThemes.chunked(4).forEach { group ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            group.forEach { entry ->
                                val value = resolveSavedFileTheme(entry)
                                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                                    ThemeSwatch(value, selectedDocument?.editorTheme?.value == value, appThemeAccent, onClick = {
                                        selectedDocument?.let { doc ->
                                            doc.editorTheme.value = value
                                            themePrefs.edit().putString(documentThemeKey(doc), value).apply()
                                            statusMessage = "Đã áp dụng giao diện"
                                        }
                                    })
                                    IconButton(onClick = {
                                        savedThemes.remove(entry)
                                        themePrefs.edit().putString("_saved_theme_list", savedThemes.joinToString("\n")).apply()
                                        cleanupOrphanedThemeImages(File(context.filesDir, "themes"), themePrefs.all.values)
                                    }, modifier = Modifier.align(Alignment.TopEnd).size(22.dp)) {
                                        Icon(Icons.Default.Close, contentDescription = "Xóa giao diện", modifier = Modifier.size(13.dp))
                                    }
                                }
                            }
                            repeat(4 - group.size) { Spacer(Modifier.weight(1f)) }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            },
            containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = { Button(onClick = { showThemeManager = false }) { Text("Hoàn tất") } }
        )
    }
    if (showUnsavedDialog) {
        val closingDoc = documentToClose
        AlertDialog(
            onDismissRequest = {
                showUnsavedDialog = false
                documentToClose = null
            },
            title = { Text("Có thay đổi chưa lưu") },
            text = { Text("Bạn muốn lưu nội dung trước khi đóng thẻ này không?") },
            containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp,
            confirmButton = {
                Button(onClick = {
                    val doc = closingDoc
                    if (doc != null) {
                        scope.launch {
                            val saveResult = runCatching {
                                saveDocument(doc)
                                doc.savedState.value
                            }
                            if (saveResult.getOrNull() == true) {
                                val index = tabs.indexOf(doc)
                                disposeDocument(doc)
                                tabs.remove(doc)
                                if (selectedDocument == doc) {
                                    selectedDocument = if (tabs.isEmpty()) null
                                    else tabs.getOrNull(index.coerceAtMost(tabs.lastIndex))
                                }
                                showUnsavedDialog = false
                                documentToClose = null
                            } else if (saveResult.isFailure) {
                                statusMessage = "Không thể lưu tệp: ${saveResult.exceptionOrNull()?.message ?: "lỗi không xác định"}"
                            } else {
                                statusMessage = "Có thay đổi mới phát sinh trong lúc lưu. Hãy lưu lại trước khi đóng."
                            }
                        }
                    }
                }) { Text("Lưu và đóng") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        val doc = closingDoc
                        if (doc != null) {
                            val index = tabs.indexOf(doc)
                            disposeDocument(doc)
                            tabs.remove(doc)
                            if (selectedDocument == doc) {
                                selectedDocument = if (tabs.isEmpty()) null
                                else tabs.getOrNull(index.coerceAtMost(tabs.lastIndex))
                            }
                        }
                        showUnsavedDialog = false
                        documentToClose = null
                    }) { Text("Bỏ thay đổi") }
                    TextButton(onClick = {
                        showUnsavedDialog = false
                        documentToClose = null
                    }) { Text("Ở lại") }
                }
            }
        )
    }
}

@Composable
private fun MemoSeparator(color: Color) {
    Box(
        Modifier.fillMaxWidth().padding(horizontal = 28.dp).height(1.dp).drawBehind {
            drawLine(
                color = color,
                start = androidx.compose.ui.geometry.Offset(0f, size.height / 2f),
                end = androidx.compose.ui.geometry.Offset(size.width, size.height / 2f),
                strokeWidth = 0f
            )
        }
    )
}

@Composable
private fun FileBrowserToolbar(
    itemCount: Int,
    horizontalPadding: Int,
    verticalPadding: Int,
    showActionMenu: Boolean,
    showSortMenu: Boolean,
    onToggleActionMenu: () -> Unit,
    onDismissSort: () -> Unit,
    accent: Color,
    selectAllEnabled: Boolean,
    selectAllDescription: String,
    onSelectAll: () -> Unit,
    hasSelection: Boolean,
    canPaste: Boolean,
    canShowInfo: Boolean,
    canRename: Boolean,
    canTogglePin: Boolean,
    isPinned: Boolean,
    onTogglePin: () -> Unit,
    hasClipboard: Boolean,
    onCopy: () -> Unit,
    onCut: () -> Unit,
    onPaste: () -> Unit,
    onInfo: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onCancelClipboard: () -> Unit,
    onOpenSort: () -> Unit,
    sortMode: SortMode,
    sortDescending: Boolean,
    onSortModeChange: (SortMode) -> Unit,
    onSortDescendingChange: (Boolean) -> Unit
) {
    Row(Modifier.fillMaxWidth().padding(horizontal = horizontalPadding.dp, vertical = verticalPadding.dp), verticalAlignment = Alignment.CenterVertically) {
        if (!showActionMenu) Text("$itemCount mục", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Start) {
            if (showActionMenu && canTogglePin) {
                Row(
                    modifier = Modifier
                        .height(40.dp)
                        .clickable(onClick = onTogglePin)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        Icons.Default.Star,
                        if (isPinned) "Bỏ ghim" else "Ghim",
                        tint = Color(0xFFE0A52B),
                        modifier = Modifier.size(24.dp)
                    )
                    Text("Ghim", style = MaterialTheme.typography.labelMedium, color = Color.Black)
                }
                Spacer(Modifier.width(4.dp))
                Box(
                    Modifier.width(1.dp).height(18.dp)
                        .background(MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f))
                )
                Spacer(Modifier.width(12.dp))
            }
            if (showActionMenu) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.End)) {
                    IconButton(modifier = Modifier.size(30.dp), enabled = selectAllEnabled, onClick = onSelectAll) { Icon(Icons.Default.CheckCircle, selectAllDescription, tint = accent) }
                    IconButton(modifier = Modifier.size(30.dp), enabled = hasSelection, onClick = onCopy) { Icon(Icons.Default.ContentCopy, "Sao chép") }
                    IconButton(modifier = Modifier.size(30.dp), enabled = hasSelection, onClick = onCut) { Icon(Icons.Default.ContentCut, "Cắt") }
                    IconButton(modifier = Modifier.size(30.dp), enabled = canShowInfo, onClick = onInfo) { Icon(Icons.Rounded.StickyNote2, "Thông tin", tint = if (canShowInfo) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)) }
                    IconButton(modifier = Modifier.size(30.dp), enabled = canRename, onClick = onRename) { RenameIBeamIcon(if (canRename) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)) }
                    IconButton(modifier = Modifier.size(30.dp), enabled = hasSelection, onClick = onDelete) { Icon(Icons.Default.Delete, "Xóa", tint = if (hasSelection) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f)) }
                    if (hasClipboard) IconButton(modifier = Modifier.size(30.dp), onClick = onCancelClipboard) { Icon(Icons.Default.Close, "Hủy cắt/sao chép") }
                }
            } else {
                Spacer(Modifier.weight(1f))
            }
            if (canPaste) IconButton(modifier = Modifier.size(30.dp), onClick = onPaste) {
                Icon(Icons.Default.ContentPaste, "Dán", tint = accent)
            }
            IconButton(modifier = Modifier.size(30.dp), onClick = onToggleActionMenu) { Icon(Icons.Default.MoreVert, "Thao tác") }
            Box {
                IconButton(modifier = Modifier.size(30.dp), onClick = onOpenSort) { Icon(Icons.Default.Sort, "Sắp xếp") }
                DropdownMenu(expanded = showSortMenu, onDismissRequest = onDismissSort, containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                    DropdownMenuItem(text = { Text(if (sortMode == SortMode.NAME) "✓ Tên" else "Tên") }, onClick = { onSortModeChange(SortMode.NAME); onDismissSort() })
                    DropdownMenuItem(text = { Text(if (sortMode == SortMode.MODIFIED) "✓ Ngày sửa đổi" else "Ngày sửa đổi") }, onClick = { onSortModeChange(SortMode.MODIFIED); onDismissSort() })
                    DropdownMenuItem(text = { Text(if (sortMode == SortMode.SIZE) "✓ Dung lượng" else "Dung lượng") }, onClick = { onSortModeChange(SortMode.SIZE); onDismissSort() })
                    DropdownMenuItem(text = { Text(nextSortDirectionLabel(sortMode, sortDescending)) }, onClick = { onSortDescendingChange(!sortDescending); onDismissSort() })
                }
            }
        }
    }
}

@Composable
private fun RenameIBeamIcon(tint: Color) {
    Canvas(Modifier.size(20.dp)) {
        val stroke = 2.dp.toPx()
        val centerX = size.width / 2f
        val top = 2.dp.toPx()
        val bottom = size.height - top
        val cap = 6.dp.toPx()
        drawLine(tint, androidx.compose.ui.geometry.Offset(centerX, top), androidx.compose.ui.geometry.Offset(centerX, bottom), strokeWidth = stroke)
        drawLine(tint, androidx.compose.ui.geometry.Offset(centerX - cap / 2f, top), androidx.compose.ui.geometry.Offset(centerX + cap / 2f, top), strokeWidth = stroke)
        drawLine(tint, androidx.compose.ui.geometry.Offset(centerX - cap / 2f, bottom), androidx.compose.ui.geometry.Offset(centerX + cap / 2f, bottom), strokeWidth = stroke)
    }
}

@Composable
private fun FileBrowserStatusRow(
    selectedCount: Int,
    clipboardCount: Int,
    clipboardIsCut: Boolean,
    showActionMenu: Boolean,
    onCancelClipboard: () -> Unit
) {
    if (selectedCount > 0 || clipboardCount > 0) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                buildString {
                    if (selectedCount > 0) append("$selectedCount mục đã chọn")
                    if (clipboardCount > 0) {
                        if (isNotEmpty()) append(" · ")
                        append("Đang ${if (clipboardIsCut) "cắt" else "sao chép"} $clipboardCount mục")
                    }
                },
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary
            )
            if (clipboardCount > 0 && !showActionMenu) TextButton(onClick = onCancelClipboard) { Text("Hủy") }
        }
    }
}

internal val defaultMemoIconOptions = listOf(
    "file_text" to "Tờ giấy có dòng", "file_blank" to "Tờ giấy trơn",
    "notebook_pen" to "Sổ ghi chú", "notebook" to "Quyển sổ", "clipboard" to "Bảng ghi chép",
    "sticky_note" to "Giấy ghi chú", "file_pen" to "Tờ giấy có bút"
)
internal val defaultFolderIconOptions = listOf(
    "folder" to "Thư mục", "folder_open" to "Thư mục mở",
    "folder_check" to "Thư mục đã đánh dấu", "folder_heart" to "Thư mục yêu thích"
)

internal val memoIconOptions = listOf("💥", "💦", "💫", "👑", "💎", "💍", "💣", "🍇", "🍈", "🍉", "🍊", "🍎", "🥝", "🥕", "🌽", "🌶️", "🥦", "🍄", "🍻", "🍹", "🍺", "🍰", "🎂", "🍧", "🍥", "🧁", "🍪", "🍭", "🍬", "✨", "🎁", "🎀", "🏆", "🔮", "🎯", "🎮", "🎲", "🧩", "🖼️", "🎨", "🎭", "🃏", "⛳", "🎏", "🎄", "🎉", "🌐", "🧭", "🏔️", "⛰️", "🌋", "🗻", "🏕️", "🏖️", "🏝️", "🏜️", "🏞️", "🏟️", "🏗️", "🧱", "🏘️", "🏡", "🏦", "🏣", "🏨", "🗽", "🏰", "🕌", "⛪", "⛩️", "🏙️", "🌆", "🌄", "🌅", "🌇", "🌉", "♨️", "🌌", "🚃", "💈", "🎠", "🎢", "⏰", "⏱️", "⌛", "⏳", "⭐", "☀️", "🌟", "🌦️", "⛅", "🌛", "🌜", "🌕", "🌠", "☁️", "⚡", "🌈", "❄️", "☄️", "🔥", "💧", "🌊", "🌀", "🛸", "🚀", "🛎️", "⛵", "🏠", "🍃", "🍂", "🍁", "☘️", "🌿", "🌾", "🌲", "🌵", "🌳", "🌼", "🌺", "🌻", "🌹", "🌷", "💮", "🌸", "💐", "🕸️", "📖", "📃", "📜", "📄", "📑", "📙", "📚", "✉️", "📊", "📉", "📈", "📋", "✂️", "📌", "🗒️", "🗓️", "⚜️", "🔱", "🔆", "❇️", "✳️", "✴️", "〽️", "💠", "😀", "😃", "😄", "😁", "😆", "😅", "😂", "🤣", "😊", "😇", "🙂", "🙃", "😉", "😍", "🥰", "😘", "😗", "😙", "😚", "😋", "😛", "😜", "🤪", "😝", "🤗", "🤭", "🫢", "🫣", "🤫", "🤔", "🫡", "🤐", "🤨", "😐", "😑", "😶", "🫥", "😏", "😒", "🙄", "😬", "🤥", "😌", "😔", "😪", "🤤", "😴", "😷", "🤒", "🤕", "🤢", "🤮", "🥵", "🥶", "🥴", "😵", "🤯", "🥳", "😎", "🤓", "🧐", "😕", "🫤", "😟", "🙁", "☹️", "😮", "😯", "😲", "😳", "🥺", "😦", "😧", "😨", "😰", "😥", "😢", "😭", "😱", "😖", "😣", "😞", "😓", "😩", "😫", "🥱", "😤", "😡", "😠", "🤬", "😈", "👿", "💀", "☠️", "💩", "🤡", "👻", "👽", "👾", "🤖", "🎃", "😺", "😸", "😹", "😻", "😼", "😽", "🙀", "😿", "😾", "👋", "🤚", "🖐️", "✋", "🖖", "🫱", "🫲", "🫳", "🫴", "👌", "🤌", "🤏", "✌️", "🤞", "🫰", "🤟", "🤘", "🤙", "👈", "👉", "👆", "👇", "☝️", "🫵", "👍", "👎", "✊", "👊", "🤛", "🤜", "👏", "🙌", "🫶", "👐", "🤲", "🤝", "🙏", "✍️", "💅", "🤳", "💪", "🦾", "🦿", "🦵", "🦶", "👂", "🦻", "👃", "🧠", "🫀", "🫁", "🦷", "🦴", "👀", "👁️", "👅", "👄", "💋", "🩷", "❤️", "🧡", "💛", "💚", "💙", "🩵", "💜", "🤎", "🖤", "🩶", "🤍", "💔", "❤️‍🔥", "❤️‍🩹", "💕", "💞", "💓", "💗", "💖", "💘", "💝", "💟", "❣️", "💌", "🐶", "🐱", "🐭", "🐹", "🐰", "🦊", "🐻", "🐼", "🐻‍❄️", "🐨", "🐯", "🦁", "🐮", "🐷", "🐸", "🐵", "🙈", "🙉", "🙊", "🐒", "🐔", "🐧", "🐦", "🐤", "🐣", "🐥", "🦆", "🦅", "🦉", "🦇", "🐺", "🐗", "🐴", "🦄", "🐝", "🪱", "🐛", "🦋", "🐌", "🐞", "🐜", "🪰", "🪲", "🪳", "🦟", "🦗", "🕷️", "🦂", "🐢", "🐍", "🦎", "🦖", "🦕", "🐙", "🦑", "🦐", "🦞", "🦀", "🐡", "🐠", "🐟", "🐬", "🐳", "🐋", "🦈", "🦭", "🐊", "🐅", "🐆", "🦓", "🦍", "🦧", "🦣", "🐘", "🦛", "🦏", "🐪", "🐫", "🦒", "🦘", "🦬", "🐃", "🐂", "🐄", "🐎", "🐖", "🐏", "🐑", "🦙", "🐐", "🦌", "🐕", "🐩", "🦮", "🐈", "🐈‍⬛", "🪽", "🪶", "🐓", "🦃", "🦚", "🦜", "🦢", "🪿", "🦩", "🕊️", "🐇", "🦝", "🦨", "🦡", "🦫", "🦦", "🦥", "🐁", "🐀", "🐿️", "🦔", "🍏", "🍐", "🍋", "🍌", "🍍", "🥭", "🍑", "🍒", "🍓", "🫐", "🥥", "🥑", "🍆", "🥔", "🍠", "🧄", "🧅", "🥜", "🫘", "🌰", "🍞", "🥐", "🥖", "🫓", "🥨", "🥯", "🥞", "🧇", "🧀", "🍖", "🍗", "🥩", "🥓", "🍔", "🍟", "🍕", "🌭", "🥪", "🌮", "🌯", "🫔", "🥙", "🧆", "🥚", "🍳", "🥘", "🍲", "🫕", "🥣", "🥗", "🍿", "🧈", "🧂", "🥫", "🍱", "🍘", "🍙", "🍚", "🍛", "🍜", "🍝", "🍣", "🍤", "🥟", "🥠", "🥡", "🦪", "🍦", "🍨", "🍩", "🍫", "🍿", "🍮", "🍯", "🍼", "🥛", "☕", "🫖", "🍵", "🧃", "🥤", "🧋", "🧉", "🍶", "🥂", "🥃", "🫗", "🍾", "🍷", "🍸", "🍽️", "🍴", "🥄", "🔪", "🫙", "⚽", "🏀", "🏈", "⚾", "🥎", "🎾", "🏐", "🏉", "🥏", "🎱", "🏓", "🏸", "🏒", "🏑", "🥍", "🏏", "🪃", "🥅", "⛸️", "🎣", "🤿", "🎽", "🎿", "🛷", "🥌", "🎳", "🛹", "🛼", "🛝", "⛷️", "🏂", "🏋️", "🤼", "🤸", "⛹️", "🤺", "🤾", "🏌️", "🏇", "🧘", "🏄", "🏊", "🚴", "🚵", "🧗", "🏆", "🥇", "🥈", "🥉", "🏅", "🎖️", "🎟️", "🎫", "🎪", "🤹", "🎤", "🎧", "🎼", "🎵", "🎶", "🎹", "🥁", "🪘", "🎷", "🎺", "🪗", "🎸", "🪕", "🎻", "🪈", "🎬", "🎥", "📷", "📸", "📹", "📼", "🔍", "🔎", "🕯️", "💡", "🔦", "🏮", "🪔", "🧯", "🛢️", "🚗", "🚕", "🚙", "🚌", "🚎", "🏎️", "🚓", "🚑", "🚒", "🚐", "🛻", "🚚", "🚛", "🚜", "🦯", "🦽", "🦼", "🛴", "🚲", "🛵", "🏍️", "🛺", "🚨", "🚔", "🚍", "🚘", "🚖", "🚡", "🚠", "🚟", "🚃", "🚋", "🚞", "🚝", "🚄", "🚅", "🚈", "🚂", "🚆", "🚇", "🚊", "🚉", "✈️", "🛫", "🛬", "🛩️", "💺", "🛰️", "🛸", "🚀", "🛶", "⛴️", "🛥️", "🚤", "🚢", "🛟", "⚓", "🪝", "⛽", "🚧", "🚦", "🚥", "🚏", "🗺️", "🗿", "🗼", "🛕", "🛤️", "🛣️", "🛖", "🏛️", "⛲", "⛺", "🌁", "🌃", "🌍", "🌎", "🌏", "🌑", "🌒", "🌓", "🌔", "🌖", "🌗", "🌘", "🌙", "🌚", "🌝", "🌞", "🪐", "💫", "🌪️", "🌫️", "🌬️", "🪨", "🌱", "🪴", "🌱", "🪹", "🪺", "🍀", "🪻", "🪷", "🪸", "🪼", "🪷", "📱", "📲", "💻", "🖥️", "🖨️", "⌨️", "🖱️", "🖲️", "💽", "💾", "💿", "📀", "🧮", "🎛️", "🎚️", "📻", "📡", "🔋", "🪫", "🔌", "🧰", "🪛", "🔧", "🔨", "⚒️", "🛠️", "⛏️", "🪚", "🔩", "⚙️", "🪤", "🧲", "🪜", "🧪", "🧫", "🧬", "🔬", "🔭", "📡", "💉", "🩸", "🩹", "🩺", "🩻", "🚪", "🪞", "🪟", "🛏️", "🛋️", "🪑", "🚽", "🪠", "🚿", "🛁", "🪤", "🧴", "🧷", "🧹", "🧺", "🧻", "🪣", "🧼", "🫧", "🪥", "🧽", "🧯", "🛒", "🚬", "⚰️", "🪦", "⚱️", "🧿", "🪬", "🪭", "🪮", "🪇", "🪈", "🪩", "🪫", "🪪", "🧳", "🌂", "☂️", "🧵", "🪡", "🧶", "🪢", "👓", "🕶️", "🥽", "🥼", "🦺", "👔", "👕", "👖", "🧣", "🧤", "🧥", "🧦", "👗", "🥻", "🩱", "🩲", "🩳", "👙", "👚", "🪷", "👛", "👜", "👝", "🎒", "🩴", "👞", "👟", "🥾", "🥿", "👠", "👡", "🩰", "👢", "👑", "💍", "💄", "💎", "📿", "🎩", "🧢", "🪖", "⛑️", "📁", "📂", "🗂️", "🗃️", "🗄️", "🗑️", "📇", "🗳️", "🗒️", "🗓️", "📆", "📅", "📈", "📉", "📊", "📋", "📌", "📍", "📎", "🖇️", "📏", "📐", "✏️", "✒️", "🖋️", "🖊️", "🖌️", "🖍️", "📝", "💼", "📂", "📦", "📫", "📪", "📬", "📭", "📮", "🗞️", "📰", "📓", "📔", "📒", "📕", "📗", "📘", "📚", "📖", "🔖", "🧾", "📜", "📃", "📄", "📑", "📧", "📨", "📩", "📤", "📥", "📦", "📮", "🗝️", "🔑", "🔒", "🔓", "🔏", "🔐", "🛡️", "⚔️", "🪄", "🔮", "🧸", "🪆", "🪅", "🎎", "🎐", "🪁", "🪀", "🧩", "🪄", "🪙", "💰", "🪙", "💳", "🧾", "💸", "💵", "💴", "💶", "💷", "🪙", "🪧", "📯", "🔔", "🔕", "📣", "📢", "🪇", "🪈", "🎀", "🎗️", "🎁", "🎊", "🎉", "🪄", "🪩", "🎈", "🎏", "🎐", "🎍", "🎎", "🎑", "🧧", "🎃", "🔴", "🟠", "🟡", "🟢", "🔵", "🟣", "🟤", "⚫", "⚪", "🟥", "🟧", "🟨", "🟩", "🟦", "🟪", "🟫", "⬛", "⬜", "◼️", "◻️", "▪️", "▫️", "🔶", "🔷", "🔸", "🔹", "🔺", "🔻", "💬", "🗨️", "🗯️", "💭", "🕳️", "♠️", "♥️", "♦️", "♣️", "🃏", "🀄", "🎴", "🔰", "♻️", "✅", "❌", "❎", "➕", "➖", "➗", "✖️", "♾️", "‼️", "⁉️", "❓", "❔", "❕", "❗", "〰️", "➰", "➿", "🔃", "🔄", "🔁", "🔂", "▶️", "⏩", "⏭️", "⏯️", "◀️", "⏪", "⏮️", "🔼", "⏫", "🔽", "⏬", "⏸️", "⏹️", "⏺️", "⏏️", "🔀", "🔅", "🔆", "🔱", "⚜️", "🔝", "🔚", "🔙", "🔛", "🔜", "🔝", "🆕", "🆓", "🆒", "🆗", "🆙", "🆘", "🆔", "🆚", "🈁", "🈂️", "🈷️", "🈶", "🈯", "🉐", "🈹", "🈚", "🈲", "🉑", "🈸", "🈴", "🈳", "㊗️", "㊙️", "🔟", "🔢", "🔣", "🔠", "🔡", "🔤", "🔡", "🔤", "🔒", "🔓", "🔐", "🔑", "🛑", "🚫", "⛔", "⚠️", "🚸", "🔞", "☢️", "☣️", "⬆️", "⬇️", "⬅️", "➡️", "↗️", "↘️", "↙️", "↖️", "↔️", "↕️", "⤴️", "⤵️", "↩️", "↪️", "⏫", "⏬", "⏮️", "⏭️", "⏯️", "🔚", "🔙", "🔛", "🔜", "🔝", "🛗", "🪧").filterNot { it in setOf("👋", "🤚", "🖐️", "✋", "🖖", "🫱", "🫲", "🫳", "🫴", "👌", "🤌", "🤏", "✌️", "🤞", "🫰", "🤟", "🤘", "🤙", "👈", "👉", "👆", "👇", "☝️", "🫵", "👍", "👎", "✊", "👊", "🤛", "🤜", "👏", "🙌", "🫶", "👐", "🤲", "🤝", "🙏", "✍️", "💅", "🤳", "💪", "🦾", "🦿", "🦵", "🦶", "👂", "🦻", "👃", "🧠", "🫀", "🫁", "🦷", "🦴", "👀", "👁️", "👅", "👄", "🆕", "🆓", "🆒", "🆗", "🆙", "🆘", "🆔", "🆚", "🈁", "🈂️", "🈷️", "🈶", "🈯", "🉐", "🈹", "🈚", "🈲", "🉑", "🈸", "🈴", "🈳", "㊗️", "㊙️") }.distinct()

private val memoIconCategoryNames = listOf(
    "Biểu cảm và khuôn mặt", "Trái tim và tình cảm", "Động vật",
    "Thiên nhiên và thời tiết", "Trái cây, rau củ và thực phẩm",
    "Thể thao và trò chơi", "Nghệ thuật và âm nhạc",
    "Du lịch, địa điểm và phương tiện", "Đồ vật và công nghệ",
    "Sách, tài liệu và văn phòng", "Tiền bạc, quà tặng và phụ kiện",
    "Biểu tượng và ký hiệu"
)

internal fun memoIconCategory(glyph: String): String {
    val cp = glyph.codePointAt(0)

    // Resolve semantic exceptions before broad Unicode ranges. Several emoji
    // blocks interleave unrelated subjects (for example sports, food and tools).
    val explicitCategory = when (glyph) {
        // Faces, fantasy creatures and facial expressions.
        "☹️", "👿", "💀", "☠️", "💩", "🤡", "👻", "👽", "👾", "🤖", "🫢", "🫣", "🫡", "🫥", "🫤",
        "🎃", "😺", "😸", "😹", "😻", "😼", "😽", "🙀", "😿", "😾" -> memoIconCategoryNames[0]

        // Affectionate colored hearts.
        "🩷", "🩵", "🩶", "🤎" -> memoIconCategoryNames[1]

        // Animals and animal-related natural life.
        "🪱", "🪰", "🪲", "🪳", "🕷️", "🪿", "🪽", "🪶" -> memoIconCategoryNames[2]

        // Food and kitchenware, including food placed in the scenery block.
        "🌭", "🌮", "🌯", "🫔", "🥙", "🧆", "🫕", "🥣", "🥗", "🍿",
        "🧈", "🧂", "🥫", "🍱", "🍘", "🍙", "🍚", "🍛", "🍜", "🍝",
        "🍣", "🍤", "🥟", "🥠", "🥡", "🦪", "🍦", "🍨", "🍩", "🍫",
        "🍮", "🍯", "🍼", "🥛", "☕", "🫖", "🍵", "🧃", "🥤", "🧋",
        "🧉", "🍶", "🥂", "🥃", "🫗", "🍾", "🍷", "🍸", "🍽️", "🍴",
        "🥄", "🔪", "🫙", "🫘", "🫓" -> memoIconCategoryNames[4]

        // Sports equipment and activities scattered outside the main sports block.
        "🏸", "🪃", "🥅", "🤿", "🛷", "🛹", "🛼", "🛝", "⛷️", "🏂",
        "🏋️", "🤼", "🤸", "⛹️", "🤺", "🤾", "🏌️", "🏇", "🧘",
        "🏄", "🏊", "🚴", "🚵", "🧗", "🎖️" -> memoIconCategoryNames[5]

        // Event and performance objects; tickets and circus belong with arts/events.
        "🎫", "🎟️", "🎪", "🤹" -> memoIconCategoryNames[6]

        // Fountains, tents and other places are not nature.
        "⛲", "⛺" -> memoIconCategoryNames[7]

        // Computing and office equipment embedded in the money/objects blocks.
        "💻", "💽", "💾", "💿", "📀", "🎛️", "🎚️", "📡" -> memoIconCategoryNames[8]

        // Periodicals and desk calendars are office/document items.
        "🗒️", "🗓️", "🗞️", "📰" -> memoIconCategoryNames[9]

        // Wearables and personal accessories.
        "🎩", "🧢", "🪖", "⛑️", "👓", "🕶️", "🥽", "🥼", "🦺",
        "👔", "👕", "👖", "🧣", "🧤", "🧥", "🧦", "👗", "🥻",
        "🩱", "🩲", "🩳", "👙", "👚", "👛", "👜", "👝", "🎒",
        "🩴", "👞", "👟", "🥾", "🥿", "👠", "👡", "🩰", "👢",
        "👑", "💄", "📿", "🪭", "🪮" -> memoIconCategoryNames[10]

        // Natural phenomena and plant/stone/air details that sit in object blocks.
        "💦", "💧", "🪨", "🪴", "🫧", "🪐" -> memoIconCategoryNames[3]

        // Sea life and natural webs are animals, not generic objects.
        "🪸", "🪼", "🕸️" -> memoIconCategoryNames[2]

        // Office tools and correspondence.
        "✉️", "✂️" -> memoIconCategoryNames[9]

        // Art, image-making and musical instruments outside the legacy art ranges.
        "🖼️", "🪇", "🪈", "🪩" -> memoIconCategoryNames[6]

        // Toys and card games.
        "🪁", "🪀", "🎴" -> memoIconCategoryNames[5]

        // Timekeeping, keys, lighting, search, medical and household equipment.
        "⏰", "⏱️", "⌛", "⏳", "💈", "🛎️", "🔮", "🔍", "🔎",
        "🔑", "🔒", "🔓", "🔏", "🔐", "🛡️", "⚔️", "🪄",
        "🧸", "🪆", "🧮", "🦯", "🦽", "🦼", "🪝", "🪪" -> memoIconCategoryNames[8]

        // Hearts and card-suit symbols need semantic treatment before the broad
        // Miscellaneous Symbols scenery range.
        "♥️" -> memoIconCategoryNames[1]
        "♠️", "♦️", "♣️", "🔱", "❇️", "✳️", "✴️", "〽️", "💥", "✨" -> memoIconCategoryNames[11]

        // Miscellaneous marks that otherwise fall through the scenery range.
        "⚜️", "💠" -> memoIconCategoryNames[11]
        else -> null
    }
    if (explicitCategory != null) return explicitCategory

    return when {
        // Faces and emotional expressions.
        cp in 0x1F600..0x1F64F || cp in 0x1F910..0x1F92F || cp in 0x1F970..0x1F97A || cp in 0x1F9D0..0x1F9E6 -> memoIconCategoryNames[0]
        "💐" == glyph -> memoIconCategoryNames[3]
        glyph in setOf("💎", "💍") -> memoIconCategoryNames[10]
        glyph.contains("❤") || cp in 0x1F490..0x1F49F || cp in 0x1F48B..0x1F48F || cp in 0x1F495..0x1F49B -> memoIconCategoryNames[1]
        cp in 0x1F400..0x1F43F || cp in 0x1F980..0x1F9AE || cp in 0x1F990..0x1F9A9 -> memoIconCategoryNames[2]
        glyph in setOf("🌽", "🌶️", "🍄", "🎂", "🌰", "🫐") ||
            cp in 0x1F345..0x1F37F || cp in 0x1F950..0x1F96F || cp in 0x1F9C0..0x1F9CB -> memoIconCategoryNames[4]
        cp in 0x1F3A0..0x1F3A3 || cp in 0x1F3AE..0x1F3B4 ||
            cp in 0x1F3BD..0x1F3D3 || cp in 0x1F947..0x1F94F ||
            cp in setOf(0x26BD, 0x26BE, 0x26F3, 0x26F8) ||
            glyph in setOf("🃏", "🧩", "🀄") -> memoIconCategoryNames[5]
        cp in 0x1F3A4..0x1F3BB || cp == 0x1F3BC ||
            glyph in setOf("🎬", "🎥", "📷", "📸", "📹", "📼", "🎨", "🎭") -> memoIconCategoryNames[6]
        cp in 0x1F680..0x1F6FF || cp in 0x1F3E0..0x1F3F0 || cp in 0x1F5FA..0x1F5FF ||
            glyph in setOf("🏗️", "🏘️", "🏚️", "🏛️", "🏟️", "🏙️", "⛪", "⛩️", "🕌", "🕍", "🛕", "🕋", "🗽", "🗼", "🗿", "⛵", "⚓", "⛴️", "🛥️", "🚤", "🚢", "🛶", "⛽", "🚧", "🚦", "🚥", "🚏", "🧭", "🧳") -> memoIconCategoryNames[7]
        cp in 0x1F4C0..0x1F4CF || cp in 0x1F4D0..0x1F4EF ||
            glyph in setOf("📖", "📄", "📚", "📃", "📜", "📑", "📓", "📔", "📒", "📕", "📗", "📘", "📝", "🧾", "📋", "📇", "🗂️", "🗃️", "🗄️", "📁", "📂") -> memoIconCategoryNames[9]
        glyph == "🎄" -> memoIconCategoryNames[3]
        cp in 0x1F4B0..0x1F4BF || cp in 0x1F380..0x1F39F || cp in 0x1F451..0x1F487 -> memoIconCategoryNames[10]
        glyph in setOf("⚠️", "☢️", "☣️", "♻️", "✅", "❌", "❎", "❓", "❔", "❕", "❗", "‼️", "⁉️", "➕", "➖", "➗", "✖️", "♾️", "🚫", "⛔", "🔞", "🛑", "⬆️", "⬇️", "⬅️", "➡️", "↗️", "↘️", "↙️", "↖️", "↔️", "↕️", "⤴️", "⤵️", "↩️", "↪️", "🔁", "🔂", "🔃", "🔄", "▶️", "◀️", "⏩", "⏪", "⏭️", "⏮️", "⏯️", "⏸️", "⏹️", "⏺️", "⏏️", "🔀", "🔝", "🔚", "🔙", "🔛", "🔜", "🔢", "🔣", "🔠", "🔡", "🔤") -> memoIconCategoryNames[11]
        cp in 0x1F300..0x1F32F || cp in 0x2600..0x26FF ||
            cp in 0x1F330..0x1F343 || cp in 0x1F3D4..0x1F3DF -> memoIconCategoryNames[3]
        cp in 0x1F4A0..0x1F4FF || cp in 0x1F5A5..0x1F5FF -> memoIconCategoryNames[8]
        else -> memoIconCategoryNames[11]
    }
}

internal val memoIconCategories: List<Pair<String, List<String>>>
    get() = memoIconCategoryNames.map { name -> name to memoIconOptions.filter { memoIconCategory(it) == name } }


@Composable
private fun MemoVaultFileIcon(
    isFolder: Boolean,
    tint: Color,
    modifier: Modifier = Modifier,
    iconStyle: String = if (isFolder) "folder" else "notebook_pen"
) {
    val imageVector = when (iconStyle) {
        "binder" -> LucideIcons.Binder
        "journal" -> LucideIcons.Journal
        "index_cards" -> LucideIcons.IndexCards
        "paper_stack" -> LucideIcons.PaperStack
        "paper_sheet" -> LucideIcons.PaperSheet
        "storage_bin" -> LucideIcons.StorageBin
        "file_tray" -> LucideIcons.FileTray
        "shelf" -> LucideIcons.Shelf
        "box_stack" -> LucideIcons.BoxStack
        "archive_drawer" -> LucideIcons.ArchiveDrawer
        "storage_case" -> LucideIcons.StorageCase
        "archive_box" -> LucideIcons.ArchiveBox
        "package_box" -> LucideIcons.PackageBox
        "briefcase" -> LucideIcons.Briefcase
        "drawer" -> LucideIcons.Drawer
        "filing_cabinet" -> LucideIcons.FilingCabinet
        "bookshelf" -> LucideIcons.Bookshelf
        "library" -> LucideIcons.Library
        "book" -> LucideIcons.Book
        "books" -> LucideIcons.Books
        "database" -> LucideIcons.Database
        "hard_drive" -> LucideIcons.HardDrive
        "server" -> LucideIcons.Server
        "layers" -> LucideIcons.Layers
        "warehouse" -> LucideIcons.Warehouse
        "safe" -> LucideIcons.Safe
        "archive_crate" -> LucideIcons.ArchiveCrate
        "folders" -> LucideIcons.Folders
        "crate" -> LucideIcons.Crate
        "vault" -> LucideIcons.Vault
        "cabinet" -> LucideIcons.Cabinet
        "storage_folder" -> LucideIcons.StorageFolder
        "folder_box" -> LucideIcons.FolderBox
        "scroll" -> LucideIcons.Scroll
        "newspaper" -> LucideIcons.Newspaper
        "receipt" -> LucideIcons.Receipt
        "list_sheet" -> LucideIcons.ListSheet
        "message_text" -> LucideIcons.MessageText
        "text_page" -> LucideIcons.TextPage
        "notepad" -> LucideIcons.Notepad
        "memo_page" -> LucideIcons.MemoPage
        "book_marked" -> LucideIcons.BookMarked
        "text_card" -> LucideIcons.TextCard
        "booklet" -> LucideIcons.Booklet
        "tabbed_page" -> LucideIcons.TabbedPage
        "document_stack" -> LucideIcons.DocumentStack
        "folder_open" -> LucideIcons.FolderOpen
        "folder_check" -> LucideIcons.FolderCheck
        "folder_heart" -> LucideIcons.FolderHeart
        "folder_plus" -> LucideIcons.FolderPlus
        "folder_minus" -> LucideIcons.FolderMinus
        "folder_x" -> LucideIcons.FolderX
        "folder_lock" -> LucideIcons.FolderLock
        "folder_key" -> LucideIcons.FolderKey
        "folder_search" -> LucideIcons.FolderSearch
        "folder_cog" -> LucideIcons.FolderCog
        "folder_clock" -> LucideIcons.FolderClock
        "folder_code" -> LucideIcons.FolderCode
        "folder_git" -> LucideIcons.FolderGit
        "folder_tree" -> LucideIcons.FolderTree
        "folder_sync" -> LucideIcons.FolderSync
        "folder_up" -> LucideIcons.FolderUp
        "folder_down" -> LucideIcons.FolderDown
        "folder_archive" -> LucideIcons.FolderArchive
        "folder_dot" -> LucideIcons.FolderDot
        "folder_pen" -> LucideIcons.FolderPen
        "folder_bookmark" -> LucideIcons.FolderBookmark
        "folder_input" -> LucideIcons.FolderInput
        "folder_output" -> LucideIcons.FolderOutput
        "folder" -> LucideIcons.Folder
        "file_blank" -> LucideIcons.File
        "notebook_pen" -> LucideIcons.NotebookPen
        "notebook" -> LucideIcons.Notebook
        "clipboard" -> LucideIcons.ClipboardList
        "sticky_note" -> LucideIcons.StickyNote
        "file_pen" -> LucideIcons.FilePenLine
        "file_text" -> LucideIcons.FileText
        "file_plus" -> LucideIcons.FilePlus
        "file_check" -> LucideIcons.FileCheck
        "file_x" -> LucideIcons.FileX
        "file_clock" -> LucideIcons.FileClock
        "file_search" -> LucideIcons.FileSearch
        "file_code" -> LucideIcons.FileCode
        "file_json" -> LucideIcons.FileJson
        "file_image" -> LucideIcons.FileImage
        "file_audio" -> LucideIcons.FileAudio
        "file_video" -> LucideIcons.FileVideo
        "file_archive" -> LucideIcons.FileArchive
        "file_lock" -> LucideIcons.FileLock
        "file_key" -> LucideIcons.FileKey
        "file_heart" -> LucideIcons.FileHeart
        "file_chart" -> LucideIcons.FileChart
        "file_spreadsheet" -> LucideIcons.FileSpreadsheet
        "file_question" -> LucideIcons.FileQuestion
        else -> if (isFolder) LucideIcons.Folder else LucideIcons.FileText
    }
    Icon(
        imageVector = imageVector,
        contentDescription = null,
        tint = tint,
        modifier = modifier
    )
}
@Composable
private fun TailEllipsizedText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle,
    color: Color
) {
    val textMeasurer = rememberTextMeasurer()
    BoxWithConstraints(modifier = modifier) {
        val availableWidth = constraints.maxWidth
        val displayText = remember(text, availableWidth, style) {
            if (textMeasurer.measure(AnnotatedString(text), style = style, maxLines = 1).size.width <= availableWidth) {
                text
            } else {
                var low = 0
                var high = text.length
                while (low < high) {
                    val mid = (low + high + 1) / 2
                    val candidate = "…${text.takeLast(mid)}"
                    val candidateWidth = textMeasurer.measure(AnnotatedString(candidate), style = style, maxLines = 1).size.width
                    if (candidateWidth <= availableWidth) low = mid else high = mid - 1
                }
                "…${text.takeLast(low)}"
            }
        }
        Text(
            displayText,
            modifier = Modifier.fillMaxWidth(),
            style = style,
            color = color,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Clip
        )
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun FileTile(
    file: File,
    selected: Boolean,
    pinned: Boolean,
    fileIcon: String?,
    theme: String,
    columns: Int,
    folderTint: Color,
    folderTextColor: Color,
    defaultMemoIcon: String,
    defaultFolderIcon: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val colors = themeTileColors(theme, folderTint)
    BrowserGridTile(
        entryName = file.name,
        isMemo = file.isFile,
        selected = selected,
        pinned = pinned,
        fileIcon = fileIcon,
        theme = theme,
        columns = columns,
        folderTint = folderTint,
        folderTextColor = folderTextColor,
        defaultMemoIcon = defaultMemoIcon,
        defaultFolderIcon = defaultFolderIcon,
        selectedBorderColor = if (file.isFile) colors.first else folderTint,
        onClick = onClick,
        onLongClick = onLongClick
    )
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun ExternalFileTile(
    item: File,
    theme: String,
    selected: Boolean,
    pinned: Boolean,
    fileIcon: String?,
    columns: Int,
    folderTint: Color,
    folderTextColor: Color,
    defaultMemoIcon: String,
    defaultFolderIcon: String,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    BrowserGridTile(
        entryName = item.name.orEmpty(),
        isMemo = item.isFile,
        selected = selected,
        pinned = pinned,
        fileIcon = fileIcon,
        theme = theme,
        columns = columns,
        folderTint = folderTint,
        folderTextColor = folderTextColor,
        defaultMemoIcon = defaultMemoIcon,
        defaultFolderIcon = defaultFolderIcon,
        selectedBorderColor = folderTint,
        onClick = onClick,
        onLongClick = onLongClick
    )
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun BrowserGridTile(
    entryName: String,
    isMemo: Boolean,
    selected: Boolean,
    pinned: Boolean,
    fileIcon: String?,
    theme: String,
    columns: Int,
    folderTint: Color,
    folderTextColor: Color,
    defaultMemoIcon: String,
    defaultFolderIcon: String,
    selectedBorderColor: Color,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val colors = themeTileColors(theme, folderTint)
    val tileHeight = when (columns) { 2 -> 48.dp; 3 -> 72.dp; else -> 96.dp }
    Card(
        modifier = Modifier.fillMaxWidth().requiredHeight(tileHeight),
        shape = RoundedCornerShape(13.dp),
        border = if (selected) BorderStroke(2.dp, selectedBorderColor) else null,
        colors = CardDefaults.cardColors(containerColor = if (selected) folderTint.copy(alpha = 0.10f).compositeOver(MaterialTheme.colorScheme.surface) else MaterialTheme.colorScheme.surface)
    ) {
        Box(
            modifier = Modifier.fillMaxSize().combinedClickable(onClick = onClick, onLongClick = onLongClick)
                .background(if (selected) folderTint.copy(alpha = 0.06f) else Color.Transparent)
                .padding(horizontal = 6.dp)
        ) {
            if (columns == 2) {
                Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                    val memoIcon = resolveMemoTileIcon(isMemo, fileIcon)
                    Box(
                        modifier = Modifier.width(34.dp).height(34.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        if (memoIcon != null) {
                            Text(memoIcon, fontSize = 21.sp, modifier = Modifier.size(26.dp), textAlign = TextAlign.Center)
                        } else {
                            MemoVaultFileIcon(
                                isFolder = !isMemo,
                                tint = if (isMemo) colors.first else folderTint,
                                modifier = Modifier.size(if (isMemo) 28.dp else 34.dp),
                                iconStyle = if (isMemo) defaultMemoIcon else defaultFolderIcon
                            )
                        }
                    }
                    Spacer(Modifier.width(7.dp))
                    Text(
                        displayEntryName(entryName, !isMemo),
                        modifier = Modifier.weight(1f),
                        style = if (isMemo) MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.Normal)
                            else MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium),
                        color = if (isMemo) resolveMemoFilenameColor(theme, folderTextColor, colors.first) else folderTextColor,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            } else {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    val memoIcon = resolveMemoTileIcon(isMemo, fileIcon)
                    if (memoIcon != null) {
                        Text(memoIcon, fontSize = 21.sp, modifier = Modifier.height(26.dp))
                    } else {
                        MemoVaultFileIcon(
                            isFolder = !isMemo,
                            tint = if (isMemo) colors.first else folderTint,
                            modifier = Modifier.size(if (isMemo) 28.dp else 34.dp),
                            iconStyle = if (isMemo) defaultMemoIcon else defaultFolderIcon
                        )
                    }
                    Spacer(Modifier.height(3.dp))
                    Text(
                        displayEntryName(entryName, !isMemo),
                        modifier = Modifier.fillMaxWidth().then(
                            if (columns == 4) Modifier.heightIn(min = if (isMemo) 26.dp else 32.dp) else Modifier
                        ),
                        style = if (isMemo) MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.Normal)
                            else MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.Medium),
                        color = if (isMemo) resolveMemoFilenameColor(theme, folderTextColor, colors.first) else folderTextColor,
                        textAlign = TextAlign.Center,
                        maxLines = if (columns == 4) 2 else 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            if (pinned && isMemo) {
                Icon(Icons.Default.Star, "Đã ghim", tint = Color(0xFFE0A52B), modifier = Modifier.size(16.dp).align(Alignment.TopEnd))
            }
        }
    }
}
