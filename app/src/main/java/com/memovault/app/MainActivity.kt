package com.memovault.app

import android.os.Bundle
import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.documentfile.provider.DocumentFile
import android.content.SharedPreferences
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.BackHandler
import androidx.activity.result.contract.ActivityResultContracts.CreateDocument
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TextRange
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.foundation.layout.height
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.offset
import androidx.compose.ui.Alignment as ComposeAlignment
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.consume
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material.icons.filled.Redo
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Switch
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Slider
import androidx.compose.material3.ListItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.io.File
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val notesRoot = File(filesDir, "MemoVault/Notes").apply { mkdirs() }
        setContent {
            var darkTheme by remember { mutableStateOf(false) }
            val themePrefs = remember { getSharedPreferences("document_themes", MODE_PRIVATE) }
            val lightColors = lightColorScheme(
                primary = Color(0xFF6255A5), secondary = Color(0xFF287F78),
                background = Color(0xFFF7F6FB), surface = Color(0xFFFFFEFF),
                surfaceVariant = Color(0xFFECE9F5), primaryContainer = Color(0xFFE5E0FA)
            )
            val darkColors = darkColorScheme(
                primary = Color(0xFFC6BDF7), secondary = Color(0xFF8DD5C9),
                background = Color(0xFF15141B), surface = Color(0xFF201F28),
                surfaceVariant = Color(0xFF302E3A), primaryContainer = Color(0xFF39334F)
            )
            MaterialTheme(colorScheme = if (darkTheme) darkColors else lightColors) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MemoVaultApp(notesRoot, darkTheme, { darkTheme = it }, themePrefs)
                }
            }
        }
    }
}

private data class OpenDocument(
    var file: File,
    var title: String,
    val savedText: androidx.compose.runtime.MutableState<String>,
    val textState: androidx.compose.runtime.MutableState<String>,
    val savedState: androidx.compose.runtime.MutableState<Boolean>,
    val editorTheme: androidx.compose.runtime.MutableState<String>,
    val undoStack: MutableList<String> = mutableStateListOf(),
    val redoStack: MutableList<String> = mutableStateListOf(),
    var encoding: TextEncoding = TextEncoding(Charsets.UTF_8, byteArrayOf()),
    val isExternal: Boolean = false
)

private enum class CreateMode { FILE, FOLDER }
private enum class FileAction { RENAME, MOVE, DELETE }
private enum class SortMode { NAME, MODIFIED, SIZE }

private fun themeAccent(theme: String): Color {
    val parts = theme.split("|")
    if (parts.firstOrNull() == "Photo") {
        return runCatching { Color(android.graphics.Color.parseColor(parts.getOrNull(2) ?: "#6255A5")) }.getOrDefault(Color(0xFF6255A5))
    }
    return when (parts.firstOrNull()) {
        "Paper" -> Color(0xFFB58A46)
        "Mint", "Emerald" -> Color(0xFF34856A)
        "Lavender" -> Color(0xFF8067B7)
        "Night", "Midnight" -> Color(0xFF7186B8)
        "Ocean" -> Color(0xFF267DAB)
        "Rose" -> Color(0xFFC76D85)
        "Sage" -> Color(0xFF6D8B68)
        "Mocha" -> Color(0xFF9A6F4E)
        else -> Color(0xFF6255A5)
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun MemoVaultApp(
    root: File, darkTheme: Boolean, onThemeChange: (Boolean) -> Unit,
    themePrefs: SharedPreferences
) {
    var currentFolder by remember { mutableStateOf(root) }
    var selectedDocument by remember { mutableStateOf<OpenDocument?>(null) }
    var gridMode by remember { mutableStateOf(true) }
    var gridColumns by remember { mutableStateOf(3) }
    var createMode by remember { mutableStateOf<CreateMode?>(null) }
    var newName by remember { mutableStateOf("") }
    var showUnsavedDialog by remember { mutableStateOf(false) }
    var exitToHomeAfterClose by remember { mutableStateOf(false) }
    var documentToClose by remember { mutableStateOf<OpenDocument?>(null) }
    val tabs = remember { mutableStateListOf<OpenDocument>() }
    var refreshKey by remember { mutableStateOf(0) }
    var actionFile by remember { mutableStateOf<File?>(null) }
    var fileAction by remember { mutableStateOf<FileAction?>(null) }
    var actionInput by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }
    var showFindDialog by remember { mutableStateOf(false) }
    var showStatusMenu by remember { mutableStateOf(false) }
    var showEncodingMenu by remember { mutableStateOf(false) }
    var showLineNumbers by remember { mutableStateOf(false) }
    var findResultIndex by remember { mutableStateOf(0) }
    var pendingFindPosition by remember { mutableStateOf<Int?>(null) }
    var activeSearchQuery by remember { mutableStateOf("") }
    var findQuery by remember { mutableStateOf("") }
    var replaceQuery by remember { mutableStateOf("") }
    var findCaseSensitive by remember { mutableStateOf(false) }
    var fontSize by remember { mutableStateOf(18) }
    var fontFamily by remember { mutableStateOf("Sans") }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var isEditing by remember { mutableStateOf(false) }
    androidx.compose.runtime.LaunchedEffect(selectedDocument) { isEditing = false }
    val selectedFiles = remember { mutableStateListOf<File>() }
    val clipboardFiles = remember { mutableStateListOf<File>() }
    var clipboardIsCut by remember { mutableStateOf(false) }
    var sortMode by remember { mutableStateOf(SortMode.NAME) }
    var sortDescending by remember { mutableStateOf(false) }
    var showSortMenu by remember { mutableStateOf(false) }
    var internalQuery by remember { mutableStateOf("") }
    var showBulkDeleteConfirm by remember { mutableStateOf(false) }
    var showPasteConflictDialog by remember { mutableStateOf(false) }
    val pasteConflictNames = remember { mutableStateListOf<String>() }
    val context = LocalContext.current
    val savedThemes = remember { mutableStateListOf<String>().apply { addAll(themePrefs.getString("_saved_theme_list", "").orEmpty().split("\n").filter { it.isNotBlank() }) } }
    val externalAccessPrefs = remember { context.getSharedPreferences("external_access", android.content.Context.MODE_PRIVATE) }
    var externalRoot by remember { mutableStateOf(externalAccessPrefs.getString("tree_uri", null)?.let { DocumentFile.fromTreeUri(context, Uri.parse(it)) }) }
    var externalFolder by remember { mutableStateOf<DocumentFile?>(null) }
    var showExternal by remember { mutableStateOf(false) }
    var externalQuery by remember { mutableStateOf("") }
    var externalAction by remember { mutableStateOf<DocumentFile?>(null) }
    var externalActionDialog by remember { mutableStateOf(false) }
    var saveAsDocument by remember { mutableStateOf<OpenDocument?>(null) }
    var moveAfterExport by remember { mutableStateOf(false) }
    val saveAsLauncher = rememberLauncherForActivityResult(CreateDocument("text/plain")) { uri: Uri? ->
        val doc = saveAsDocument
        if (uri != null && doc != null) {
            runCatching {
                context.contentResolver.openOutputStream(uri, "w")?.use { output ->
                    output.write(doc.encoding.bom)
                    output.write(doc.textState.value.toByteArray(doc.encoding.charset))
                    output.flush()
                } ?: error("Không thể mở tệp đích")
                if (moveAfterExport && doc.file.delete()) {
                    tabs.remove(doc)
                    if (selectedDocument == doc) selectedDocument = null
                    themePrefs.edit().remove(doc.file.absolutePath).apply()
                    statusMessage = "Đã chuyển ${doc.title} ra ngoài và xóa bản trong MemoVault"
                } else if (moveAfterExport) {
                    statusMessage = "Đã xuất file nhưng không xóa được bản trong MemoVault"
                } else statusMessage = "Đã xuất bản sao của ${doc.title}"
            }.onFailure { statusMessage = "Xuất file thất bại: ${it.message ?: "lỗi ghi tệp"}" }
        }
        saveAsDocument = null
        moveAfterExport = false
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        val doc = selectedDocument
        if (uri != null && doc != null && !doc.isExternal) {
            runCatching {
                val dir = File(context.filesDir, "themes").apply { mkdirs() }
                val photo = File(dir, "theme_${System.currentTimeMillis()}.jpg")
                context.contentResolver.openInputStream(uri)?.use { input -> photo.outputStream().use { output -> input.copyTo(output) } } ?: error("Không đọc được ảnh")
                val bitmap = BitmapFactory.decodeFile(photo.absolutePath) ?: error("Ảnh không hợp lệ")
                var red = 0L; var green = 0L; var blue = 0L; var count = 0L
                val stepX = (bitmap.width / 32).coerceAtLeast(1); val stepY = (bitmap.height / 32).coerceAtLeast(1)
                for (y in 0 until bitmap.height step stepY) for (x in 0 until bitmap.width step stepX) {
                    val px = bitmap.getPixel(x, y); red += android.graphics.Color.red(px); green += android.graphics.Color.green(px); blue += android.graphics.Color.blue(px); count++
                }
                val avg = android.graphics.Color.rgb((red / count).toInt(), (green / count).toInt(), (blue / count).toInt())
                val hex = String.format("#%06X", 0xFFFFFF and avg)
                doc.editorTheme.value = "Photo|${photo.absolutePath}|$hex|0.0|0.0|0.48|1.0"
                themePrefs.edit().putString(doc.file.absolutePath, doc.editorTheme.value).apply()
            }.onFailure { statusMessage = "Không thể tạo theme từ ảnh" }
        }
    }
    val treePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri: Uri? ->
        if (uri != null) {
            runCatching { context.contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION) }
            externalRoot = DocumentFile.fromTreeUri(context, uri)
            externalAccessPrefs.edit().putString("tree_uri", uri.toString()).apply()
            externalFolder = externalRoot
            showExternal = true
            refreshKey++
        }
    }

    fun openFile(file: File) {
        val existing = tabs.firstOrNull { it.file.absolutePath == file.absolutePath }
        selectedDocument = existing ?: run {
            val decoded = runCatching { decodeTextBytes(file.readBytes()) }.getOrElse { "" to TextEncoding(Charsets.UTF_8, byteArrayOf()) }
            val content = decoded.first
            OpenDocument(
                file = file,
                title = file.name,
                savedText = mutableStateOf(content),
                textState = mutableStateOf(content),
                savedState = mutableStateOf(true),
                editorTheme = mutableStateOf(themePrefs.getString(file.absolutePath, "Default") ?: "Default"),
                encoding = decoded.second
            ).also { tabs.add(it) }
        }
    }

    fun openExternalDocument(item: DocumentFile) {
        runCatching {
            val bytes = context.contentResolver.openInputStream(item.uri)?.use { it.readBytes() } ?: byteArrayOf()
            val decoded = decodeTextBytes(bytes)
            val text = decoded.first
            val temp = File(context.cacheDir, "external_read_${item.name?.hashCode() ?: System.nanoTime()}.txt")
            temp.writeText(text, Charsets.UTF_8)
            val existing = tabs.firstOrNull { it.isExternal && it.title == item.name }
            selectedDocument = existing ?: OpenDocument(temp, item.name ?: "Tệp TXT", mutableStateOf(text), mutableStateOf(text), mutableStateOf(true), mutableStateOf("Default"), encoding = decoded.second, isExternal = true).also { tabs.add(it) }
            isEditing = false
        }.onFailure { statusMessage = "Không thể đọc tệp này" }
    }

    fun closeTab(doc: OpenDocument) {
        exitToHomeAfterClose = false
        if (!doc.savedState.value) {
            documentToClose = doc
            showUnsavedDialog = true
            return
        }
        val index = tabs.indexOf(doc)
        tabs.remove(doc)
        if (selectedDocument == doc) {
            selectedDocument = if (tabs.isEmpty()) null else tabs.getOrNull(index.coerceAtMost(tabs.lastIndex))
        }
    }

    fun copyRecursivelySafe(source: File, target: File): Boolean {
        if (target.exists()) return false
        return runCatching {
            if (source.isDirectory) {
                val copied = target.mkdirs() && source.listFiles().orEmpty().all { child -> copyRecursivelySafe(child, File(target, child.name)) }
                if (!copied) target.deleteRecursively()
                copied
            } else {
                source.copyTo(target, overwrite = false); true
            }
        }.getOrDefault(false)
    }

    fun copyThemePrefsRecursively(source: File, target: File) {
        if (source.isDirectory) source.listFiles().orEmpty().forEach { child -> copyThemePrefsRecursively(child, File(target, child.name)) }
        else themePrefs.getString(source.absolutePath, null)?.let { themePrefs.edit().putString(target.absolutePath, it).apply() }
    }

    fun pasteClipboard() {
        if (clipboardFiles.isEmpty()) return
        var success = 0
        val completed = mutableListOf<File>()
        pasteConflictNames.clear()
        clipboardFiles.toList().forEach { src ->
            val dst = File(currentFolder, src.name)
            val affectedDocs = tabs.filter { doc -> doc.file.absolutePath == src.absolutePath || (src.isDirectory && doc.file.absolutePath.startsWith(src.absolutePath + File.separator)) }
            val dirtyCut = clipboardIsCut && affectedDocs.any { !it.savedState.value }
            if (dirtyCut) {
                statusMessage = "Hãy lưu hoặc đóng ${src.name} trước khi di chuyển"
            } else if (dst.exists()) {
                pasteConflictNames.add(src.name)
            } else if ((if (clipboardIsCut) {
                runCatching { src.renameTo(dst) || (copyRecursivelySafe(src, dst) && src.deleteRecursively()) }.getOrDefault(false)
            } else copyRecursivelySafe(src, dst))) {
                success++
                completed.add(src)
                if (!clipboardIsCut) copyThemePrefsRecursively(src, dst)
                if (clipboardIsCut) affectedDocs.forEach { doc ->
                    val oldKey = doc.file.absolutePath
                    val relative = doc.file.relativeTo(src).path
                    val newFile = if (relative == ".") dst else File(dst, relative)
                    doc.file = newFile; doc.title = newFile.name
                    themePrefs.getString(oldKey, null)?.let { themePrefs.edit().remove(oldKey).putString(newFile.absolutePath, it).apply() }
                }
            }
        }
        if (clipboardIsCut) { clipboardFiles.removeAll(completed.toSet()); if (clipboardFiles.isEmpty()) clipboardIsCut = false }
        statusMessage = if (success > 0) "Đã dán $success mục${if (clipboardIsCut) "; còn ${clipboardFiles.size} mục chưa dán" else ""}" else "Không thể dán: tên trùng hoặc thao tác thất bại"
        if (pasteConflictNames.isNotEmpty()) showPasteConflictDialog = true
        selectedFiles.clear(); refreshKey++
    }

    fun createItem() {
        val name = newName.trim()
        if (name.isBlank()) return
        val safeName = when (createMode) {
            CreateMode.FILE -> if (name.endsWith(".txt", true)) name else "$name.txt"
            CreateMode.FOLDER -> name
            null -> return
        }
        val target = File(currentFolder, safeName)
        if (!target.exists()) {
            if (createMode == CreateMode.FILE) {
                target.parentFile?.mkdirs()
                target.createNewFile()
                openFile(target)
            } else {
                target.mkdirs()
            }
            refreshKey++
        }
        createMode = null
        newName = ""
    }

    BackHandler(enabled = selectedDocument != null || showExternal) {
        val active = selectedDocument
        if (active != null) {
            if (!active.savedState.value) {
                documentToClose = active
                exitToHomeAfterClose = true
                showUnsavedDialog = true
            } else {
                tabs.remove(active)
                selectedDocument = null
                activeSearchQuery = ""
            }
        } else showExternal = false
    }

    Scaffold(
        topBar = {
            Column {
                TopAppBar(
                    title = { Text("MemoVault", fontWeight = FontWeight.SemiBold) },
                    actions = {
                        if (selectedDocument == null) {
                            IconButton(onClick = { if (externalRoot == null) treePicker.launch(null) else { showExternal = true; externalFolder = externalRoot } }) { Icon(Icons.Default.FolderOpen, contentDescription = "Bộ nhớ thiết bị") }
                            IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, contentDescription = "Cài đặt") }
                            IconButton(onClick = { gridMode = !gridMode }) { Icon(if (gridMode) Icons.Default.List else Icons.Default.GridView, contentDescription = "Đổi kiểu hiển thị") }
                            IconButton(onClick = { createMode = CreateMode.FOLDER }) { Icon(Icons.Default.CreateNewFolder, contentDescription = "Tạo thư mục") }
                            IconButton(onClick = { createMode = CreateMode.FILE }) { Icon(Icons.Default.Add, contentDescription = "Tạo tệp") }
                        }
                    }
                )
                if (tabs.isNotEmpty() && selectedDocument != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        tabs.forEach { tab ->
                            Surface(
                                shape = RoundedCornerShape(13.dp),
                                color = if (selectedDocument == tab) themeAccent(tab.editorTheme.value).copy(alpha = 0.18f)
                                else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(start = 11.dp, end = 3.dp)
                                ) {
                                    Text(
                                        text = tab.title + if (!tab.savedState.value) " •" else "",
                                        modifier = Modifier.widthIn(max = 124.dp).clickable { selectedDocument = tab }.padding(vertical = 8.dp),
                                        style = MaterialTheme.typography.labelLarge,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    IconButton(onClick = { closeTab(tab) }, modifier = Modifier.size(30.dp)) {
                                        Icon(Icons.Default.Close, contentDescription = "Đóng tab", modifier = Modifier.size(15.dp))
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                }
                val activeDoc = selectedDocument
                if (activeDoc != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 5.dp, vertical = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        IconButton(enabled = activeDoc.undoStack.isNotEmpty() && isEditing, onClick = {
                            if (activeDoc.undoStack.isNotEmpty()) {
                                activeDoc.redoStack.add(activeDoc.textState.value)
                                activeDoc.textState.value = activeDoc.undoStack.removeAt(activeDoc.undoStack.lastIndex)
                                activeDoc.savedState.value = activeDoc.textState.value == activeDoc.savedText.value
                            }
                        }) { Icon(Icons.Default.Undo, contentDescription = "Hoàn tác") }
                        IconButton(enabled = activeDoc.redoStack.isNotEmpty() && isEditing, onClick = {
                            if (activeDoc.redoStack.isNotEmpty()) {
                                activeDoc.undoStack.add(activeDoc.textState.value)
                                activeDoc.textState.value = activeDoc.redoStack.removeAt(activeDoc.redoStack.lastIndex)
                                activeDoc.savedState.value = activeDoc.textState.value == activeDoc.savedText.value
                            }
                        }) { Icon(Icons.Default.Redo, contentDescription = "Làm lại") }
                        if (!activeDoc.isExternal) IconButton(onClick = { isEditing = !isEditing }) {
                            Icon(Icons.Default.Edit, contentDescription = if (isEditing) "Kết thúc chỉnh sửa" else "Chỉnh sửa", tint = themeAccent(activeDoc.editorTheme.value))
                        }
                        IconButton(onClick = { showFindDialog = true; findQuery = ""; replaceQuery = "" }) { Icon(Icons.Default.Search, contentDescription = "Tìm và thay thế") }
                        IconButton(onClick = { showSettings = true }) {
                            Icon(Icons.Default.Palette, contentDescription = "Tùy chỉnh giao diện", tint = themeAccent(activeDoc.editorTheme.value))
                        }
                        Spacer(Modifier.weight(1f))
                        Text(
                            if (activeDoc.savedState.value) "Đã lưu" else "Chưa lưu",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (activeDoc.savedState.value) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
                        )
                        IconButton(enabled = !activeDoc.isExternal && !activeDoc.savedState.value, onClick = {
                            runCatching {
                                saveTextSafely(activeDoc.file, activeDoc.textState.value, activeDoc.encoding)
                                activeDoc.savedText.value = activeDoc.textState.value
                                activeDoc.savedState.value = true
                            }.onFailure { statusMessage = "Lưu tệp thất bại" }
                        }) { Icon(Icons.Default.Save, contentDescription = "Lưu", tint = themeAccent(activeDoc.editorTheme.value)) }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.85f))
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 12.dp, top = 5.dp, bottom = 5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            if (!activeDoc.savedState.value) {
                                documentToClose = activeDoc
                                exitToHomeAfterClose = true
                                showUnsavedDialog = true
                            } else {
                                tabs.remove(activeDoc)
                                selectedDocument = null
                                activeSearchQuery = ""
                            }
                        }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Về danh sách tệp")
                        }
                        Text(activeDoc.title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold, color = themeAccent(activeDoc.editorTheme.value), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(if (activeDoc.isExternal) "CHỈ ĐỌC" else if (isEditing) "EDIT" else "READ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f))
                }
            }
        },
        bottomBar = {
            val active = selectedDocument
            if (active != null) {
                Row(Modifier.fillMaxWidth().height(28.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${active.encoding.charset.name()}${if (active.encoding.bom.isNotEmpty()) " BOM" else ""} · ${if (active.textState.value.contains("\r\n")) "CRLF" else "LF"}", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    Box {
                        IconButton(onClick = { showStatusMenu = true }, modifier = Modifier.size(28.dp)) { Icon(Icons.Default.MoreVert, contentDescription = "Tùy chọn nâng cao", modifier = Modifier.size(18.dp)) }
                        DropdownMenu(expanded = showStatusMenu, onDismissRequest = { showStatusMenu = false }) {
                            DropdownMenuItem(text = { Text("Lưu thành bản sao…") }, onClick = { moveAfterExport = false; saveAsDocument = active; saveAsLauncher.launch(active.title); showStatusMenu = false })
                            if (!active.isExternal) DropdownMenuItem(text = { Text("Chuyển file ra ngoài…") }, onClick = { moveAfterExport = true; saveAsDocument = active; saveAsLauncher.launch(active.title); showStatusMenu = false })
                            DropdownMenuItem(text = { Text("Đổi encoding") }, onClick = { showEncodingMenu = true; showStatusMenu = false })
                            DropdownMenuItem(text = { Text(if (showLineNumbers) "Ẩn số dòng khi đọc" else "Hiện số dòng khi đọc") }, onClick = { showLineNumbers = !showLineNumbers; showStatusMenu = false })
                        }
                        DropdownMenu(expanded = showEncodingMenu, onDismissRequest = { showEncodingMenu = false }) {
                            listOf("UTF-8", "UTF-8 BOM", "UTF-16LE", "UTF-16BE").forEach { label ->
                                DropdownMenuItem(text = { Text(label) }, onClick = {
                                    val charset = when (label) { "UTF-16LE" -> java.nio.charset.Charset.forName("UTF-16LE"); "UTF-16BE" -> java.nio.charset.Charset.forName("UTF-16BE"); else -> Charsets.UTF_8 }
                                    val bom = when (label) { "UTF-8 BOM" -> byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte()); "UTF-16LE" -> byteArrayOf(0xFF.toByte(), 0xFE.toByte()); "UTF-16BE" -> byteArrayOf(0xFE.toByte(), 0xFF.toByte()); else -> byteArrayOf() }
                                    active.encoding = TextEncoding(charset, bom)
                                    active.savedState.value = false
                                    statusMessage = "Đã chọn $label; nhấn Lưu để ghi lại theo encoding mới"
                                    showEncodingMenu = false
                                })
                            }
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            val doc = selectedDocument
            if (doc != null) {
                val themeId = doc.editorTheme.value.substringBefore("|")
                val photoParts = doc.editorTheme.value.split("|")
                val photoPath = if (themeId == "Photo") photoParts.getOrNull(1) else null
                val photoHex = if (themeId == "Photo") photoParts.getOrNull(2) else null
                val photoAlignX = photoParts.getOrNull(3)?.toFloatOrNull() ?: 0f
                val photoAlignY = photoParts.getOrNull(4)?.toFloatOrNull() ?: 0f
                val photoDarken = (photoParts.getOrNull(5)?.toFloatOrNull() ?: 0.48f).coerceIn(0f, 0.85f)
                val photoZoom = (photoParts.getOrNull(6)?.toFloatOrNull() ?: 1f).coerceIn(1f, 3f)
                val photoColor = runCatching { photoHex?.let { Color(android.graphics.Color.parseColor(it)) } }.getOrNull()
                val editorColors = when (themeId) {
                    "Paper" -> Color(0xFFFFF8E9) to Color(0xFF40382D)
                    "Mint" -> Color(0xFFECF8F2) to Color(0xFF24463B)
                    "Lavender" -> Color(0xFFF2EEFC) to Color(0xFF39314F)
                    "Night" -> Color(0xFF1D2029) to Color(0xFFE6E8F0)
                    "Ocean" -> Color(0xFFEAF4FA) to Color(0xFF18394F)
                    "Rose" -> Color(0xFFFFF0F2) to Color(0xFF56313D)
                    "Sage" -> Color(0xFFEEF4EC) to Color(0xFF2F4433)
                    "Mocha" -> Color(0xFFF4EDE4) to Color(0xFF49372C)
                    "Midnight" -> Color(0xFF171F32) to Color(0xFFE8EDF8)
                    "Emerald" -> Color(0xFFE9F4EF) to Color(0xFF1D4638)
                    "Photo" -> {
                        val c = photoColor ?: MaterialTheme.colorScheme.background
                        val sourceLum = 0.2126f * c.red + 0.7152f * c.green + 0.0722f * c.blue
                        val renderedLum = sourceLum * (1f - photoDarken)
                        c to if (renderedLum > 0.45f) Color(0xFF171923) else Color(0xFFF7F8FC)
                    }
                    else -> MaterialTheme.colorScheme.background to MaterialTheme.colorScheme.onBackground
                }
                val photoBitmap = remember(photoPath) { photoPath?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() } }
                val lineStarts = remember(if (isEditing) "" else doc.textState.value) {
                    val displayText = if (isEditing) "" else doc.textState.value
                    val starts = ArrayList<Int>()
                    starts.add(0)
                    displayText.forEachIndexed { index, char -> if (char == '\n') starts.add(index + 1) }
                    starts.toIntArray()
                }
                val readerListState = rememberLazyListState()
                val readerScrollScope = rememberCoroutineScope()
                Surface(modifier = Modifier.fillMaxSize().imePadding(), color = editorColors.first) {
                    Box(Modifier.fillMaxSize()) {
                        if (photoBitmap != null) {
                            Image(photoBitmap, contentDescription = "Ảnh nền theme", modifier = Modifier.fillMaxSize().clipToBounds().graphicsLayer(scaleX = photoZoom, scaleY = photoZoom), contentScale = ContentScale.Crop, alignment = androidx.compose.ui.Alignment(photoAlignX, photoAlignY))
                            Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = photoDarken)))
                        }
                        if (!isEditing) {
                            androidx.compose.runtime.LaunchedEffect(pendingFindPosition, lineStarts, doc) {
                                val position = pendingFindPosition
                                if (position != null) {
                                    val found = lineStarts.binarySearch(position)
                                    val lineIndex = if (found >= 0) found else (-found - 2).coerceAtLeast(0)
                                    readerListState.scrollToItem(lineIndex)
                                    pendingFindPosition = null
                                }
                            }
                            SelectionContainer {
                            LazyColumn(state = readerListState, modifier = Modifier.fillMaxSize().padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 10.dp)) {
                                items(lineStarts.size) { lineIndex ->
                                    val start = lineStarts[lineIndex]
                                    var end = if (lineIndex + 1 < lineStarts.size) lineStarts[lineIndex + 1] - 1 else doc.textState.value.length
                                    if (end > start && doc.textState.value[end - 1] == '\r') end--
                                    val lineText = doc.textState.value.substring(start.coerceAtMost(end), end)
                                    val annotatedLine = remember(lineText, activeSearchQuery, findCaseSensitive) {
                                        androidx.compose.ui.text.buildAnnotatedString {
                                            append(lineText)
                                            if (activeSearchQuery.isNotBlank()) {
                                                val options = if (findCaseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)
                                                Regex(Regex.escape(activeSearchQuery), options).findAll(lineText).forEach { match ->
                                                    addStyle(SpanStyle(color = Color.Red, textDecoration = TextDecoration.Underline), match.range.first, match.range.last + 1)
                                                }
                                            }
                                        }
                                    }
                                    Row(Modifier.fillMaxWidth().padding(vertical = 1.dp), verticalAlignment = Alignment.Top) {
                                        if (showLineNumbers) Text((lineIndex + 1).toString(), modifier = Modifier.width(42.dp).padding(end = 8.dp), color = editorColors.second.copy(alpha = 0.48f), fontSize = (fontSize - 2).coerceAtLeast(8).sp, fontFamily = FontFamily.Monospace, textAlign = androidx.compose.ui.text.style.TextAlign.End)
                                        Text(annotatedLine, color = editorColors.second, fontSize = fontSize.sp, fontFamily = when (fontFamily) { "Serif" -> FontFamily.Serif; "Monospace" -> FontFamily.Monospace; else -> FontFamily.SansSerif })
                                    }
                                }
                            }
                            }
                            val totalLines = lineStarts.size.coerceAtLeast(1)
                            BoxWithConstraints(
                                Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(12.dp)
                                    .pointerInput(totalLines) {
                                        detectVerticalDragGestures { change, dragAmount ->
                                            change.consume()
                                            val visibleNow = readerListState.layoutInfo.visibleItemsInfo.size.coerceAtLeast(1)
                                            val maxIndexNow = (totalLines - visibleNow).coerceAtLeast(1)
                                            val delta = (dragAmount / size.height * maxIndexNow).roundToInt()
                                            val target = (readerListState.firstVisibleItemIndex + delta).coerceIn(0, totalLines - 1)
                                            readerScrollScope.launch { readerListState.scrollToItem(target) }
                                        }
                                    }
                                    .padding(vertical = 8.dp)
                            ) {
                                val total = totalLines
                                val visible = readerListState.layoutInfo.visibleItemsInfo.size.coerceAtLeast(1)
                                val fraction = (visible.toFloat() / total).coerceIn(0.04f, 1f)
                                val thumbHeight = (maxHeight * fraction).coerceAtLeast(28.dp).coerceAtMost(maxHeight)
                                val maxIndex = (total - visible).coerceAtLeast(1)
                                val scrollFraction = (readerListState.firstVisibleItemIndex.toFloat() / maxIndex).coerceIn(0f, 1f)
                                Box(Modifier.align(Alignment.TopCenter).offset(y = (maxHeight - thumbHeight) * scrollFraction).width(3.dp).height(thumbHeight).clip(RoundedCornerShape(3.dp)).background(MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)))
                            }
                        } else {
                        var editorValue by remember(doc) { mutableStateOf(TextFieldValue(doc.textState.value)) }
                        androidx.compose.runtime.LaunchedEffect(doc.textState.value) {
                            if (editorValue.text != doc.textState.value) editorValue = editorValue.copy(text = doc.textState.value, selection = TextRange(doc.textState.value.length))
                        }
                        androidx.compose.runtime.LaunchedEffect(pendingFindPosition, activeSearchQuery, doc) {
                            val position = pendingFindPosition
                            if (position != null) {
                                val end = (position + activeSearchQuery.length).coerceAtMost(editorValue.text.length)
                                editorValue = editorValue.copy(selection = TextRange(position.coerceAtMost(editorValue.text.length), end))
                                pendingFindPosition = null
                            }
                        }
                        BasicTextField(
                        value = editorValue,
                        readOnly = !isEditing,
                        onValueChange = { next ->
                            editorValue = next
                            if (next.text != doc.textState.value) {
                                doc.undoStack.add(doc.textState.value)
                                if (doc.undoStack.size > 100) doc.undoStack.removeAt(0)
                                doc.redoStack.clear()
                                doc.textState.value = next.text
                                doc.savedState.value = next.text == doc.savedText.value
                            }
                        },
                        visualTransformation = VisualTransformation { source ->
                            val builder = AnnotatedString.Builder(source.text)
                            if (activeSearchQuery.isNotBlank()) {
                                val options = if (findCaseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)
                                Regex(Regex.escape(activeSearchQuery), options).findAll(source.text).forEach { match ->
                                    builder.addStyle(SpanStyle(color = Color.Red, textDecoration = TextDecoration.Underline), match.range.first, match.range.last + 1)
                                }
                            }
                            TransformedText(builder.toAnnotatedString(), OffsetMapping.Identity)
                        },
                        modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 12.dp),
                        textStyle = androidx.compose.ui.text.TextStyle(
                            color = editorColors.second,
                            fontSize = fontSize.sp,
                            fontFamily = when (fontFamily) {
                                "Serif" -> FontFamily.Serif
                                "Monospace" -> FontFamily.Monospace
                                else -> FontFamily.SansSerif
                            }
                        )
                        }
                    }
                }
            } else if (showExternal) {
                val folder = externalFolder
                Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { if (folder != null && folder.uri != externalRoot?.uri) externalFolder = folder.parentFile ?: externalRoot else showExternal = false }) { Text("‹  Quay lại") }
                    Text("Bộ nhớ thiết bị", modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    IconButton(onClick = { treePicker.launch(null) }) { Icon(Icons.Default.FolderOpen, "Chọn thư mục khác") }
                }
                OutlinedTextField(value = externalQuery, onValueChange = { externalQuery = it }, modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp), singleLine = true, label = { Text("Tìm TXT trong thư mục được cấp quyền") }, leadingIcon = { Icon(Icons.Default.Search, null) })
                val externalItems = remember(folder, refreshKey, externalQuery) {
                    fun collect(dir: DocumentFile, out: MutableList<DocumentFile>) {
                        dir.listFiles().forEach { child ->
                            if (child.isDirectory) { if (externalQuery.isBlank()) out.add(child) else collect(child, out) }
                            else if (child.name?.endsWith(".txt", true) == true && (externalQuery.isBlank() || child.name.orEmpty().contains(externalQuery, true))) out.add(child)
                        }
                    }
                    val found = mutableListOf<DocumentFile>()
                    if (folder != null) collect(folder, found)
                    found.sortedBy { it.name?.lowercase().orEmpty() }
                }
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    externalItems.forEach { item ->
                        Row(Modifier.fillMaxWidth().clickable { if (item.isDirectory) { externalFolder = item; externalQuery = "" } else openExternalDocument(item) }.padding(horizontal = 16.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(if (item.isDirectory) Icons.Default.Folder else Icons.Default.Description, null, tint = MaterialTheme.colorScheme.primary)
                            Text(item.name ?: "(không tên)", Modifier.weight(1f).padding(start = 12.dp))
                            if (item.isFile) IconButton(onClick = { externalAction = item; externalActionDialog = true }) { Icon(Icons.Default.MoreVert, "Thao tác") }
                        }
                    }
                    if (externalItems.isEmpty()) Text("Không tìm thấy file TXT hoặc thư mục.", Modifier.padding(20.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                val entries = remember(currentFolder, refreshKey, sortMode, sortDescending, internalQuery) {
                    val base = currentFolder.listFiles()?.toList().orEmpty()
                    val sorted = when (sortMode) {
                        SortMode.NAME -> base.sortedWith(compareBy<File> { !it.isDirectory }.thenBy { it.name.lowercase() })
                        SortMode.MODIFIED -> base.sortedByDescending { it.lastModified() }
                        SortMode.SIZE -> base.sortedByDescending { it.length() }
                    }
                    (if (sortDescending) sorted.reversed() else sorted).filter { internalQuery.isBlank() || it.name.contains(internalQuery, true) }
                }
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (currentFolder != root) {
                        TextButton(onClick = { currentFolder = currentFolder.parentFile ?: root }) {
                            Text("‹  Lên thư mục")
                        }
                    }
                    Text(
                        currentFolder.relativeTo(root).path.let { if (it == ".") "Notes" else "Notes/$it" },
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
                OutlinedTextField(value = internalQuery, onValueChange = { internalQuery = it }, modifier = Modifier.fillMaxWidth().height(52.dp).padding(horizontal = 14.dp, vertical = 2.dp), singleLine = true, label = { Text("Tìm file và thư mục") }, leadingIcon = { Icon(Icons.Default.Search, null) })
                Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (selectedFiles.isNotEmpty()) {
                        Text("${selectedFiles.size} mục đã chọn", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelLarge)
                        IconButton(onClick = { selectedFiles.clear() }) { Icon(Icons.Default.Close, "Bỏ chọn") }
                        IconButton(onClick = {
                            val dirty = selectedFiles.firstOrNull { file -> tabs.any { doc -> !doc.savedState.value && (doc.file.absolutePath == file.absolutePath || (file.isDirectory && doc.file.absolutePath.startsWith(file.absolutePath + File.separator))) } }
                            if (dirty != null) statusMessage = "Hãy lưu ${dirty.name} trước khi sao chép" else { clipboardFiles.clear(); clipboardFiles.addAll(selectedFiles); clipboardIsCut = false; selectedFiles.clear() }
                        }) { Icon(Icons.Default.ContentCopy, "Sao chép") }
                        IconButton(onClick = {
                            val dirty = selectedFiles.firstOrNull { file -> tabs.any { doc -> !doc.savedState.value && (doc.file.absolutePath == file.absolutePath || (file.isDirectory && doc.file.absolutePath.startsWith(file.absolutePath + File.separator))) } }
                            if (dirty != null) statusMessage = "Hãy lưu ${dirty.name} trước khi di chuyển" else { clipboardFiles.clear(); clipboardFiles.addAll(selectedFiles); clipboardIsCut = true; selectedFiles.clear() }
                        }) { Icon(Icons.Default.ContentCut, "Cắt") }
                        IconButton(onClick = { showBulkDeleteConfirm = true }) { Icon(Icons.Default.Delete, "Xóa") }
                        if (selectedFiles.size == 1) IconButton(onClick = { actionFile = selectedFiles.first(); actionInput = selectedFiles.first().name; fileAction = FileAction.RENAME; selectedFiles.clear() }) { Icon(Icons.Default.Edit, "Đổi tên") }
                    } else {
                        Text("${entries.size} mục", modifier = Modifier.weight(1f), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        IconButton(onClick = { selectedFiles.clear(); selectedFiles.addAll(entries) }, enabled = entries.isNotEmpty()) { Icon(Icons.Default.CheckCircle, "Chọn tất cả") }
                    }
                    Box {
                        IconButton(onClick = { showSortMenu = true }) { Icon(Icons.Default.Sort, "Sắp xếp") }
                        DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                            DropdownMenuItem(text = { Text("Tên") }, onClick = { sortMode = SortMode.NAME; showSortMenu = false })
                            DropdownMenuItem(text = { Text("Ngày sửa đổi") }, onClick = { sortMode = SortMode.MODIFIED; showSortMenu = false })
                            DropdownMenuItem(text = { Text("Dung lượng") }, onClick = { sortMode = SortMode.SIZE; showSortMenu = false })
                            DropdownMenuItem(text = { Text(if (sortDescending) "Tăng dần" else "Giảm dần") }, onClick = { sortDescending = !sortDescending; showSortMenu = false })
                        }
                    }
                    IconButton(enabled = clipboardFiles.isNotEmpty(), onClick = ::pasteClipboard) { Icon(Icons.Default.ContentPaste, "Dán") }
                }
                if (statusMessage != null) Text(statusMessage!!, Modifier.padding(horizontal = 16.dp, vertical = 3.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                if (clipboardFiles.isNotEmpty()) {
                    Text("Clipboard: ${clipboardFiles.size} mục · ${if (clipboardIsCut) "Đã cắt" else "Đã sao chép"}", modifier = Modifier.padding(horizontal = 16.dp, vertical = 2.dp), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                }
                if (gridMode) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(gridColumns),
                        modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(entries, key = { it.absolutePath }) { file ->
                            FileTile(file = file, selected = file in selectedFiles, onClick = {
                                if (selectedFiles.isNotEmpty()) { if (file in selectedFiles) selectedFiles.remove(file) else selectedFiles.add(file) }
                                else if (file.isDirectory) currentFolder = file else openFile(file)
                            }, onLongClick = { if (file in selectedFiles) selectedFiles.remove(file) else selectedFiles.add(file) }, onMore = { actionFile = file })
                        }
                    }
                } else {
                    Column(Modifier.fillMaxSize()) {
                        entries.forEach { file ->
                            Row(
                                modifier = Modifier.fillMaxWidth().combinedClickable(onClick = {
                                    if (selectedFiles.isNotEmpty()) { if (file in selectedFiles) selectedFiles.remove(file) else selectedFiles.add(file) }
                                    else if (file.isDirectory) currentFolder = file else openFile(file)
                                }, onLongClick = { if (file in selectedFiles) selectedFiles.remove(file) else selectedFiles.add(file) }).padding(horizontal = 18.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                if (file in selectedFiles) Icon(Icons.Default.CheckCircle, contentDescription = "Đã chọn", tint = MaterialTheme.colorScheme.primary)
                                Icon(
                                    if (file.isDirectory) Icons.Default.Folder else Icons.Default.Description,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(14.dp))
                                Text(file.name, modifier = Modifier.weight(1f))
                                IconButton(onClick = { actionFile = file }) { Icon(Icons.Default.MoreVert, contentDescription = "Thao tác") }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showPasteConflictDialog) {
        AlertDialog(onDismissRequest = { showPasteConflictDialog = false }, title = { Text("Có tên file bị trùng") }, text = { Text(pasteConflictNames.distinct().joinToString("\n") + "\n\nMemoVault không ghi đè file có sẵn. Hãy đổi tên file đích hoặc chọn thư mục khác rồi dán lại.") }, confirmButton = { Button(onClick = { showPasteConflictDialog = false }) { Text("Đã hiểu") } })
    }

    if (showBulkDeleteConfirm) {
        AlertDialog(onDismissRequest = { showBulkDeleteConfirm = false }, title = { Text("Xóa ${selectedFiles.size} mục?") }, text = { Text(selectedFiles.take(6).joinToString("\n") { it.name } + if (selectedFiles.size > 6) "\n… và ${selectedFiles.size - 6} mục khác" else "") }, confirmButton = { Button(onClick = {
            val dirty = selectedFiles.firstOrNull { file -> tabs.any { doc -> !doc.savedState.value && (doc.file.absolutePath == file.absolutePath || (file.isDirectory && doc.file.absolutePath.startsWith(file.absolutePath + File.separator))) } }
            if (dirty != null) statusMessage = "Hãy lưu hoặc đóng ${dirty.name} trước khi xóa"
            else { selectedFiles.toList().forEach { file -> file.deleteRecursively(); tabs.filter { doc -> doc.file.absolutePath == file.absolutePath || (file.isDirectory && doc.file.absolutePath.startsWith(file.absolutePath + File.separator)) }.forEach { doc -> tabs.remove(doc); if (selectedDocument == doc) selectedDocument = null; themePrefs.edit().remove(doc.file.absolutePath).apply() }; themePrefs.edit().remove(file.absolutePath).apply() }; selectedFiles.clear(); refreshKey++ }
            showBulkDeleteConfirm = false
        }) { Text("Xóa") } }, dismissButton = { TextButton(onClick = { showBulkDeleteConfirm = false }) { Text("Hủy") } })
    }

    if (externalActionDialog && externalAction != null) {
        val item = externalAction!!
        AlertDialog(onDismissRequest = { externalActionDialog = false; externalAction = null }, title = { Text(item.name ?: "Tệp") }, text = { Text("Bạn có thể chuyển TXT vào MemoVault hoặc xóa file trong phạm vi đã cấp quyền.") }, confirmButton = {
            Column {
                TextButton(onClick = {
                    val target = File(currentFolder, item.name ?: "Imported.txt")
                    val copied = runCatching {
                        if (target.exists()) false else {
                            context.contentResolver.openInputStream(item.uri)?.use { input -> target.outputStream().use { output -> input.copyTo(output) } } ?: error("Không đọc được")
                            true
                        }
                    }.getOrDefault(false)
                    if (copied) { if (!item.delete()) statusMessage = "Đã sao chép vào MemoVault nhưng chưa xóa được bản gốc" else statusMessage = "Đã chuyển vào MemoVault"; refreshKey++ } else statusMessage = "Chuyển thất bại hoặc tên file đã tồn tại"
                    externalActionDialog = false; externalAction = null
                }) { Text("Di chuyển vào MemoVault") }
                TextButton(onClick = { if (item.delete()) statusMessage = "Đã xóa file" else statusMessage = "Không thể xóa file"; refreshKey++; externalActionDialog = false; externalAction = null }) { Text("Xóa file") }
            }
        }, dismissButton = { TextButton(onClick = { externalActionDialog = false; externalAction = null }) { Text("Đóng") } })
    }

    if (createMode != null) {
        AlertDialog(
            onDismissRequest = { createMode = null; newName = "" },
            title = { Text(if (createMode == CreateMode.FILE) "Tạo tệp TXT" else "Tạo thư mục") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    singleLine = true,
                    label = { Text("Tên") }
                )
            },
            confirmButton = { Button(onClick = ::createItem) { Text("Tạo") } },
            dismissButton = { TextButton(onClick = { createMode = null; newName = "" }) { Text("Hủy") } }
        )
    }

    if (actionFile != null && fileAction == null) {
        AlertDialog(onDismissRequest = { actionFile = null }, title = { Text(actionFile!!.name) },
            text = { Column {
                TextButton(onClick = { actionInput = actionFile!!.name; fileAction = FileAction.RENAME }) { Icon(Icons.Default.Edit, null); Text("  Đổi tên") }
                TextButton(onClick = { actionInput = ""; fileAction = FileAction.MOVE }) { Icon(Icons.Default.FolderOpen, null); Text("  Di chuyển") }
                TextButton(onClick = { fileAction = FileAction.DELETE }) { Icon(Icons.Default.Delete, null); Text("  Xóa") }
            } }, confirmButton = { TextButton(onClick = { actionFile = null }) { Text("Đóng") } })
    }
    if (fileAction != null) {
        val mode = fileAction!!
        AlertDialog(onDismissRequest = { fileAction = null; actionFile = null },
            title = { Text(when(mode) { FileAction.RENAME -> "Đổi tên"; FileAction.MOVE -> "Di chuyển"; FileAction.DELETE -> "Xóa mục?" }) },
            text = { if (mode == FileAction.DELETE) Text("Mục này sẽ bị xóa khỏi MemoVault.") else OutlinedTextField(value = actionInput, onValueChange = { actionInput = it }, singleLine = true, label = { Text(if (mode == FileAction.RENAME) "Tên mới" else "Đường dẫn đích trong Notes") }) },
            confirmButton = { Button(onClick = {
                val src = actionFile!!
                val ok = runCatching { when(mode) {
                    FileAction.RENAME -> { val entered = actionInput.trim(); val name = if (src.isFile && src.extension.equals("txt", true) && !entered.endsWith(".txt", true)) "$entered.txt" else entered; val dst = File(src.parentFile, name); actionInput.isNotBlank() && !dst.exists() && src.renameTo(dst) }
                    FileAction.MOVE -> { val dir = File(root, actionInput.trim()).canonicalFile; val insideRoot = dir == root || dir.path.startsWith(root.canonicalPath + File.separator); val notInsideSelf = !src.isDirectory || (dir != src.canonicalFile && !dir.path.startsWith(src.canonicalPath + File.separator)); val dst = File(dir, src.name); insideRoot && notInsideSelf && actionInput.isNotBlank() && !dst.exists() && (dir.mkdirs() || dir.isDirectory) && src.renameTo(dst) }
                    FileAction.DELETE -> { val affected = tabs.filter { doc -> doc.file.absolutePath == src.absolutePath || (src.isDirectory && doc.file.absolutePath.startsWith(src.absolutePath + File.separator)) }; if (affected.any { !it.savedState.value }) false else src.deleteRecursively() }
                } }.getOrDefault(false)
                if (ok) {
                    if (mode == FileAction.DELETE) {
                        tabs.filter { doc -> doc.file.absolutePath == src.absolutePath || (src.isDirectory && doc.file.absolutePath.startsWith(src.absolutePath + File.separator)) }.forEach { doc -> tabs.remove(doc); if (selectedDocument == doc) selectedDocument = null; themePrefs.edit().remove(doc.file.absolutePath).apply() }
                        themePrefs.edit().remove(src.absolutePath).apply()
                    } else {
                        val oldRoot = src.absolutePath
                        val renamed = if (mode == FileAction.RENAME) { val entered = actionInput.trim(); File(src.parentFile, if (src.isFile && src.extension.equals("txt", true) && !entered.endsWith(".txt", true)) "$entered.txt" else entered) } else File(File(root, actionInput.trim()).canonicalFile, src.name)
                        tabs.filter { doc -> doc.file.absolutePath == oldRoot || (src.isDirectory && doc.file.absolutePath.startsWith(oldRoot + File.separator)) }.forEach { doc ->
                            val oldKey = doc.file.absolutePath
                            val relative = doc.file.relativeTo(src).path
                            val newFile = if (relative == ".") renamed else File(renamed, relative)
                            themePrefs.getString(oldKey, null)?.let { themePrefs.edit().remove(oldKey).putString(newFile.absolutePath, it).apply() }
                            doc.file = newFile; doc.title = newFile.name
                        }
                    }
                    refreshKey++
                }
                else statusMessage = "Không thể thực hiện thao tác"
                actionFile = null; fileAction = null; actionInput = ""
            }) { Text(if (mode == FileAction.DELETE) "Xóa" else "Xác nhận") } },
            dismissButton = { TextButton(onClick = { actionFile = null; fileAction = null }) { Text("Hủy") } })
    }
    if (showFindDialog && selectedDocument != null) {
        val doc = selectedDocument!!
        val matchCount = remember(doc.textState.value, findQuery, findCaseSensitive) {
            if (findQuery.isBlank()) 0 else Regex(Regex.escape(findQuery), if (findCaseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)).findAll(doc.textState.value).count()
        }
        AlertDialog(onDismissRequest = { showFindDialog = false }, title = { Text("Tìm và thay thế") }, text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = findQuery, onValueChange = { findQuery = it }, singleLine = true, label = { Text("Từ hoặc cụm từ cần tìm") })
                OutlinedTextField(value = replaceQuery, onValueChange = { replaceQuery = it }, singleLine = true, label = { Text("Thay bằng") })
                Row(verticalAlignment = Alignment.CenterVertically) { Text("Phân biệt hoa thường", Modifier.weight(1f)); Switch(checked = findCaseSensitive, onCheckedChange = { findCaseSensitive = it }) }
                Text("Kết quả ${if (matchCount == 0) 0 else findResultIndex + 1}/$matchCount", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(enabled = matchCount > 0, onClick = {
                        val matches = Regex(Regex.escape(findQuery), if (findCaseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)).findAll(doc.textState.value).toList()
                        if (matches.isNotEmpty()) { findResultIndex = (findResultIndex - 1 + matches.size) % matches.size; activeSearchQuery = findQuery; pendingFindPosition = matches[findResultIndex].range.first }
                    }) { Text("‹ Trước") }
                    TextButton(enabled = matchCount > 0, onClick = {
                        val matches = Regex(Regex.escape(findQuery), if (findCaseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)).findAll(doc.textState.value).toList()
                        if (matches.isNotEmpty()) { findResultIndex = (findResultIndex + 1) % matches.size; activeSearchQuery = findQuery; pendingFindPosition = matches[findResultIndex].range.first }
                    }) { Text("Tiếp ›") }
                }
            }
        }, confirmButton = {
            Button(enabled = findQuery.isNotBlank() && matchCount > 0, onClick = {
                val matches = Regex(Regex.escape(findQuery), if (findCaseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE)).findAll(doc.textState.value).toList()
                findResultIndex = 0
                activeSearchQuery = findQuery
                pendingFindPosition = matches.firstOrNull()?.range?.first
                showFindDialog = false
            }) { Text("Đến kết quả đầu") }
        }, dismissButton = {
            Row {
                TextButton(enabled = findQuery.isNotBlank() && matchCount > 0 && isEditing && !doc.isExternal, onClick = {
                    val regex = Regex(Regex.escape(findQuery), if (findCaseSensitive) emptySet() else setOf(RegexOption.IGNORE_CASE))
                    val updated = regex.replace(doc.textState.value, replaceQuery)
                    if (updated != doc.textState.value) {
                        doc.undoStack.add(doc.textState.value)
                        if (doc.undoStack.size > 100) doc.undoStack.removeAt(0)
                        doc.redoStack.clear()
                        doc.textState.value = updated
                        doc.savedState.value = updated == doc.savedText.value
                    }
                    activeSearchQuery = ""
                    showFindDialog = false
                }) { Text("Thay tất cả") }
                TextButton(onClick = { showFindDialog = false }) { Text("Đóng") }
            }
        })
    }

    if (showSettings) {
        AlertDialog(onDismissRequest = { showSettings = false }, title = { Text("Tùy chỉnh trình soạn thảo") },
            text = { Column {
                Row(verticalAlignment = Alignment.CenterVertically) { Text("Giao diện tối", Modifier.weight(1f)); Switch(checked = darkTheme, onCheckedChange = onThemeChange) }
                Text("Số cột lưới")
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf(2, 3, 4).forEachIndexed { i, count -> SegmentedButton(selected = gridColumns == count, onClick = { gridColumns = count }, shape = SegmentedButtonDefaults.itemShape(i, 3)) { Text(count.toString()) } }
                }
                Text("Cỡ chữ: $fontSize sp")
                Slider(value = fontSize.toFloat(), onValueChange = { fontSize = it.toInt().coerceIn(10, 20) }, valueRange = 10f..20f, steps = 9)
                Text("Phông chữ")
                SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                    listOf("Sans", "Serif", "Monospace").forEachIndexed { i, f ->
                        SegmentedButton(selected = fontFamily == f, onClick = { fontFamily = f },
                            shape = SegmentedButtonDefaults.itemShape(i, 3)) { Text(if (f == "Monospace") "Code" else f) }
                    }
                }
                Text("Màu nền riêng cho tệp đang mở", style = MaterialTheme.typography.titleSmall)
                val activeDoc = selectedDocument
                listOf(
                    listOf("Default" to "Mặc định", "Paper" to "Giấy", "Mint" to "Bạc hà"),
                    listOf("Lavender" to "Lavender", "Ocean" to "Ocean", "Rose" to "Rose"),
                    listOf("Sage" to "Sage", "Mocha" to "Mocha", "Midnight" to "Midnight"),
                    listOf("Emerald" to "Emerald", "Night" to "Đêm")
                ).forEach { group ->
                    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                        group.forEachIndexed { index, option ->
                            SegmentedButton(
                                selected = activeDoc?.editorTheme?.value == option.first,
                                onClick = {
                                    activeDoc?.let { document ->
                                        document.editorTheme.value = option.first
                                        themePrefs.edit().putString(document.file.absolutePath, option.first).apply()
                                    }
                                },
                                shape = SegmentedButtonDefaults.itemShape(index, group.size)
                            ) { Text(option.second) }
                        }
                    }
                }
                TextButton(onClick = { photoPicker.launch(arrayOf("image/*")) }, enabled = activeDoc != null && activeDoc?.isExternal == false) { Icon(Icons.Default.Palette, null); Text("  Chọn ảnh làm theme") }
                if (activeDoc?.editorTheme?.value?.startsWith("Photo|") == true) {
                    val photoParts = activeDoc.editorTheme.value.split("|")
                    var cropX by remember(activeDoc) { mutableStateOf(photoParts.getOrNull(3)?.toFloatOrNull() ?: 0f) }
                    var cropY by remember(activeDoc) { mutableStateOf(photoParts.getOrNull(4)?.toFloatOrNull() ?: 0f) }
                    var darken by remember(activeDoc) { mutableStateOf(photoParts.getOrNull(5)?.toFloatOrNull() ?: 0.48f) }
                    var zoom by remember(activeDoc) { mutableStateOf(photoParts.getOrNull(6)?.toFloatOrNull() ?: 1f) }
                    val previewPath = photoParts.getOrNull(1)
                    val previewBitmap = remember(previewPath) { previewPath?.let { BitmapFactory.decodeFile(it)?.asImageBitmap() } }
                    Text("Xem trước vùng ảnh")
                    Box(Modifier.fillMaxWidth().height(124.dp).clipToBounds()) {
                        if (previewBitmap != null) Image(previewBitmap, contentDescription = "Xem trước theme", modifier = Modifier.fillMaxSize().graphicsLayer(scaleX = zoom, scaleY = zoom), contentScale = ContentScale.Crop, alignment = androidx.compose.ui.Alignment(cropX, cropY))
                        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = darken)))
                    }
                    Text("Vị trí vùng ảnh")
                    Text("Ngang")
                    Slider(value = cropX, onValueChange = { cropX = it; activeDoc.editorTheme.value = photoParts.take(3).joinToString("|") + "|$cropX|$cropY|$darken|$zoom"; themePrefs.edit().putString(activeDoc.file.absolutePath, activeDoc.editorTheme.value).apply() }, valueRange = -1f..1f)
                    Text("Dọc")
                    Slider(value = cropY, onValueChange = { cropY = it; activeDoc.editorTheme.value = photoParts.take(3).joinToString("|") + "|$cropX|$cropY|$darken|$zoom"; themePrefs.edit().putString(activeDoc.file.absolutePath, activeDoc.editorTheme.value).apply() }, valueRange = -1f..1f)
                    Text("Mức tối: ${(darken * 100).toInt()}%")
                    Slider(value = darken, onValueChange = { darken = it; activeDoc.editorTheme.value = photoParts.take(3).joinToString("|") + "|$cropX|$cropY|$darken|$zoom"; themePrefs.edit().putString(activeDoc.file.absolutePath, activeDoc.editorTheme.value).apply() }, valueRange = 0.25f..0.80f)
                    Text("Thu phóng: ${"%.1f".format(zoom)}×")
                    Slider(value = zoom, onValueChange = { zoom = it; activeDoc.editorTheme.value = photoParts.take(3).joinToString("|") + "|$cropX|$cropY|$darken|$zoom"; themePrefs.edit().putString(activeDoc.file.absolutePath, activeDoc.editorTheme.value).apply() }, valueRange = 1f..3f)
                }
                TextButton(onClick = {
                    activeDoc?.let { doc ->
                        val entry = "Theme ${savedThemes.size + 1}|${doc.editorTheme.value}"
                        savedThemes.add(entry)
                        themePrefs.edit().putString("_saved_theme_list", savedThemes.joinToString("\n")).apply()
                    }
                }, enabled = activeDoc != null && activeDoc?.isExternal == false) { Text("Lưu theme để dùng lại") }
                if (savedThemes.isNotEmpty()) {
                    Text("Theme của tôi", style = MaterialTheme.typography.titleSmall)
                    savedThemes.forEach { entry ->
                        val parts = entry.split("|", limit = 2)
                        TextButton(onClick = {
                            activeDoc?.let { doc ->
                                val value = parts.getOrNull(1) ?: "Default"
                                doc.editorTheme.value = value
                                themePrefs.edit().putString(doc.file.absolutePath, value).apply()
                            }
                        }, enabled = activeDoc != null && activeDoc?.isExternal == false) { Text(parts.firstOrNull() ?: "Theme đã lưu") }
                    }
                }
                Text("Màu nền được lưu riêng theo từng tệp. Chữ tự chuyển sáng/tối theo độ sáng của theme; ảnh được làm dịu để giữ độ dễ đọc.",
                    style = MaterialTheme.typography.bodySmall)
            } }, confirmButton = { Button(onClick = { showSettings = false }) { Text("Áp dụng") } }, dismissButton = { TextButton(onClick = { showSettings = false }) { Text("Đóng") } })
    }
    if (showUnsavedDialog) {
        val closingDoc = documentToClose
        AlertDialog(
            onDismissRequest = {
                showUnsavedDialog = false
                documentToClose = null
                exitToHomeAfterClose = false
            },
            title = { Text("Có thay đổi chưa lưu") },
            text = { Text("Bạn muốn lưu nội dung trước khi đóng tab này không?") },
            confirmButton = {
                Button(onClick = {
                    val doc = closingDoc
                    val saved = doc?.let {
                        runCatching {
                            saveTextSafely(it.file, it.textState.value, it.encoding)
                            it.savedText.value = it.textState.value
                            it.savedState.value = true
                        }.isSuccess
                    } ?: false
                    if (saved && doc != null) {
                        val index = tabs.indexOf(doc)
                        tabs.remove(doc)
                        if (selectedDocument == doc) {
                            selectedDocument = if (exitToHomeAfterClose || tabs.isEmpty()) null
                            else tabs.getOrNull(index.coerceAtMost(tabs.lastIndex))
                        }
                        showUnsavedDialog = false
                        documentToClose = null
                        exitToHomeAfterClose = false
                    }
                }) { Text("Lưu và đóng") }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = {
                        val doc = closingDoc
                        if (doc != null) {
                            val index = tabs.indexOf(doc)
                            tabs.remove(doc)
                            if (selectedDocument == doc) {
                                selectedDocument = if (exitToHomeAfterClose || tabs.isEmpty()) null
                                else tabs.getOrNull(index.coerceAtMost(tabs.lastIndex))
                            }
                        }
                        showUnsavedDialog = false
                        documentToClose = null
                        exitToHomeAfterClose = false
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
@OptIn(ExperimentalFoundationApi::class)
private fun FileTile(file: File, selected: Boolean, onClick: () -> Unit, onLongClick: () -> Unit, onMore: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Box {
        if (selected) Icon(Icons.Default.CheckCircle, contentDescription = "Đã chọn", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.TopStart).padding(5.dp))
        Column(
            modifier = Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongClick).padding(horizontal = 6.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Icon(
                if (file.isDirectory) Icons.Default.Folder else Icons.Default.Description,
                contentDescription = null,
                modifier = Modifier.size(30.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                file.name,
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2,
                minLines = 2
            )
        }
        IconButton(onClick = onMore, modifier = Modifier.align(Alignment.TopEnd).size(34.dp)) { Icon(Icons.Default.MoreVert, contentDescription = "Thao tác") }
        }
    }
}
