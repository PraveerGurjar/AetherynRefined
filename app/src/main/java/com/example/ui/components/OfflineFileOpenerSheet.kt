package com.example.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.media.MediaPlayer
import android.net.Uri
import android.os.ParcelFileDescriptor
import android.webkit.MimeTypeMap
import android.widget.MediaController
import android.widget.Toast
import android.widget.VideoView
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Audiotrack
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material.icons.filled.ZoomOut
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.BufferedReader
import java.io.InputStreamReader

enum class OfflineFileType(val label: String, val icon: ImageVector) {
    PDF("PDF Document", Icons.Default.PictureAsPdf),
    AUDIO("Audio Track", Icons.Default.Audiotrack),
    VIDEO("Video Media", Icons.Default.Movie),
    IMAGE("Image / Graphic", Icons.Default.Image),
    TEXT("Text & Code", Icons.Default.Code),
    UNKNOWN("Unknown File", Icons.Default.InsertDriveFile)
}

data class OfflineFileItem(
    val uri: Uri,
    val name: String,
    val sizeBytes: Long,
    val mimeType: String,
    val fileType: OfflineFileType
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineFileOpenerSheet(
    onDismissRequest: () -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var currentFile by remember { mutableStateOf<OfflineFileItem?>(null) }
    var fileHistory by remember { mutableStateOf<List<OfflineFileItem>>(emptyList()) }
    var selectedFilterCategory by remember { mutableStateOf("ALL") }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri?.let { fileUri ->
            runCatching {
                // Take persistable URI permissions if available
                try {
                    context.contentResolver.takePersistableUriPermission(
                        fileUri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
                    )
                } catch (_: Exception) {}

                val fileItem = resolveOfflineFileItem(context, fileUri)
                currentFile = fileItem
                if (!fileHistory.any { it.uri == fileItem.uri }) {
                    fileHistory = listOf(fileItem) + fileHistory.take(9)
                }
            }.onFailure { e ->
                Toast.makeText(context, "Failed to open file: ${e.localizedMessage}", Toast.LENGTH_LONG).show()
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxHeight(0.92f)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            // Sheet Header Bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.FolderOpen,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Offline File Opener",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "View PDF, MP3, MP4, WEBP, PNG, Text & Code offline",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row {
                    if (currentFile != null) {
                        IconButton(
                            onClick = { currentFile = null }
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Close File")
                        }
                    }
                    IconButton(onClick = onDismissRequest) {
                        Icon(Icons.Default.Close, contentDescription = "Dismiss Sheet")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Primary Action Bar: Pick Local File
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (currentFile != null) currentFile!!.name else "No File Opened",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (currentFile != null) "${currentFile!!.fileType.label} • ${formatFileSize(currentFile!!.sizeBytes)}" else "Select any local document or media file from device",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = {
                            documentPickerLauncher.launch(
                                arrayOf(
                                    "application/pdf",
                                    "audio/*",
                                    "video/*",
                                    "image/*",
                                    "text/*",
                                    "application/json",
                                    "application/xml",
                                    "*/*"
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Default.FileOpen, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (currentFile == null) "Open File" else "Change")
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Main View Area: Either Render active file OR show History/Picker options
            val file = currentFile
            if (file != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(16.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .padding(8.dp)
                ) {
                    when (file.fileType) {
                        OfflineFileType.PDF -> PdfViewerComponent(file = file)
                        OfflineFileType.AUDIO -> AudioPlayerComponent(file = file)
                        OfflineFileType.VIDEO -> VideoPlayerComponent(file = file)
                        OfflineFileType.IMAGE -> ImageViewerComponent(file = file)
                        OfflineFileType.TEXT -> TextViewerComponent(file = file)
                        OfflineFileType.UNKNOWN -> TextViewerComponent(file = file)
                    }
                }
            } else {
                // Landing state when no file is active
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    Text(
                        text = "Supported Offline Formats:",
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormatCategoryBadge(type = OfflineFileType.PDF, extList = "PDF", modifier = Modifier.weight(1f))
                        FormatCategoryBadge(type = OfflineFileType.AUDIO, extList = "MP3, WAV, AAC, OGG", modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FormatCategoryBadge(type = OfflineFileType.VIDEO, extList = "MP4, MKV, WEBM", modifier = Modifier.weight(1f))
                        FormatCategoryBadge(type = OfflineFileType.IMAGE, extList = "PNG, WEBP, JPG, GIF", modifier = Modifier.weight(1f))
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (fileHistory.isNotEmpty()) {
                        Text(
                            text = "Recently Viewed Local Files:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(fileHistory) { historyItem ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { currentFile = historyItem }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = historyItem.fileType.icon,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(24.dp)
                                        )
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = historyItem.name,
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${historyItem.fileType.label} • ${formatFileSize(historyItem.sizeBytes)}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.ChevronRight,
                                            contentDescription = "Open",
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(16.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    imageVector = Icons.Default.FolderOpen,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f),
                                    modifier = Modifier.size(48.dp)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Tap 'Open File' to select any PDF, audio, video, image, or text file from device storage.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 24.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FormatCategoryBadge(
    type: OfflineFileType,
    extList: String,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = type.icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = type.label,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
                Text(
                    text = extList,
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 1. PDF VIEWER COMPONENT
// -----------------------------------------------------------------------------
@Composable
fun PdfViewerComponent(file: OfflineFileItem) {
    val context = LocalContext.current
    var pdfRenderer by remember(file.uri) { mutableStateOf<PdfRenderer?>(null) }
    var fileDescriptor by remember(file.uri) { mutableStateOf<ParcelFileDescriptor?>(null) }
    var pageCount by remember { mutableIntStateOf(0) }
    var currentPageIndex by remember { mutableIntStateOf(0) }
    var currentBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var zoomScale by remember { mutableFloatStateOf(1.0f) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Render PDF page
    fun renderPage(renderer: PdfRenderer, index: Int, scale: Float) {
        runCatching {
            if (index in 0 until renderer.pageCount) {
                val page = renderer.openPage(index)
                val renderWidth = (page.width * scale * 1.5f).toInt().coerceAtLeast(100)
                val renderHeight = (page.height * scale * 1.5f).toInt().coerceAtLeast(100)
                val bmp = Bitmap.createBitmap(renderWidth, renderHeight, Bitmap.Config.ARGB_8888)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                page.close()
                currentBitmap = bmp
            }
        }.onFailure { e ->
            errorMessage = "Page rendering error: ${e.localizedMessage}"
        }
    }

    DisposableEffect(file.uri) {
        runCatching {
            val pfd = context.contentResolver.openFileDescriptor(file.uri, "r")
            if (pfd != null) {
                fileDescriptor = pfd
                val renderer = PdfRenderer(pfd)
                pdfRenderer = renderer
                pageCount = renderer.pageCount
                currentPageIndex = 0
                renderPage(renderer, 0, zoomScale)
            } else {
                errorMessage = "Could not open file descriptor for PDF."
            }
        }.onFailure { e ->
            errorMessage = "Failed to load PDF: ${e.localizedMessage}"
        }

        onDispose {
            pdfRenderer?.close()
            fileDescriptor?.close()
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // PDF Controls Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (currentPageIndex > 0) {
                            currentPageIndex--
                            pdfRenderer?.let { renderPage(it, currentPageIndex, zoomScale) }
                        }
                    },
                    enabled = currentPageIndex > 0
                ) {
                    Icon(Icons.Default.ChevronLeft, contentDescription = "Previous Page")
                }

                Text(
                    text = "Page ${currentPageIndex + 1} of $pageCount",
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )

                IconButton(
                    onClick = {
                        if (currentPageIndex < pageCount - 1) {
                            currentPageIndex++
                            pdfRenderer?.let { renderPage(it, currentPageIndex, zoomScale) }
                        }
                    },
                    enabled = currentPageIndex < pageCount - 1
                ) {
                    Icon(Icons.Default.ChevronRight, contentDescription = "Next Page")
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = {
                        if (zoomScale > 0.6f) {
                            zoomScale -= 0.2f
                            pdfRenderer?.let { renderPage(it, currentPageIndex, zoomScale) }
                        }
                    }
                ) {
                    Icon(Icons.Default.ZoomOut, contentDescription = "Zoom Out")
                }
                Text(
                    text = "${(zoomScale * 100).toInt()}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(
                    onClick = {
                        if (zoomScale < 2.5f) {
                            zoomScale += 0.2f
                            pdfRenderer?.let { renderPage(it, currentPageIndex, zoomScale) }
                        }
                    }
                ) {
                    Icon(Icons.Default.ZoomIn, contentDescription = "Zoom In")
                }
            }
        }

        if (errorMessage != null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
            }
        } else {
            val bmp = currentBitmap
            if (bmp != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "PDF Page ${currentPageIndex + 1}",
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            } else {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Loading PDF Page...", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 2. AUDIO PLAYER COMPONENT
// -----------------------------------------------------------------------------
@Composable
fun AudioPlayerComponent(file: OfflineFileItem) {
    val context = LocalContext.current
    var mediaPlayer by remember { mutableStateOf<MediaPlayer?>(null) }
    var isPlaying by remember { mutableStateOf(false) }
    var currentPosition by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    DisposableEffect(file.uri) {
        val player = MediaPlayer()
        runCatching {
            player.setDataSource(context, file.uri)
            player.prepare()
            duration = player.duration.toLong()
            mediaPlayer = player
        }.onFailure { e ->
            errorMessage = "Cannot play audio track: ${e.localizedMessage}"
        }

        onDispose {
            player.release()
        }
    }

    // Playhead ticker coroutine
    LaunchedEffect(isPlaying) {
        while (isPlaying && isActive) {
            mediaPlayer?.let { player ->
                runCatching {
                    currentPosition = player.currentPosition.toLong()
                    if (!player.isPlaying) {
                        isPlaying = false
                    }
                }
            }
            delay(300)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Animated sound visualizer graphic
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.GraphicEq else Icons.Default.Audiotrack,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(52.dp)
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = file.name,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
        Text(
            text = "${file.mimeType.ifBlank { "audio/mp3" }} • ${formatFileSize(file.sizeBytes)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (errorMessage != null) {
            Text(text = errorMessage!!, color = MaterialTheme.colorScheme.error)
        } else {
            // Audio Progress Slider
            Slider(
                value = currentPosition.toFloat().coerceIn(0f, duration.toFloat().coerceAtLeast(1f)),
                onValueChange = { newPos ->
                    currentPosition = newPos.toLong()
                    mediaPlayer?.seekTo(newPos.toInt())
                },
                valueRange = 0f..duration.toFloat().coerceAtLeast(1f),
                modifier = Modifier.fillMaxWidth()
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(text = formatTimeMs(currentPosition), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(text = formatTimeMs(duration), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Playback Control Buttons
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Button(
                    onClick = {
                        mediaPlayer?.seekTo((currentPosition - 10000).coerceAtLeast(0).toInt())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Text("-10s", color = MaterialTheme.colorScheme.onSurface)
                }

                Button(
                    onClick = {
                        mediaPlayer?.let { player ->
                            if (player.isPlaying) {
                                player.pause()
                                isPlaying = false
                            } else {
                                player.start()
                                isPlaying = true
                            }
                        }
                    },
                    shape = CircleShape,
                    modifier = Modifier.size(64.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        modifier = Modifier.size(32.dp)
                    )
                }

                Button(
                    onClick = {
                        mediaPlayer?.seekTo((currentPosition + 10000).coerceAtMost(duration).toInt())
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                ) {
                    Text("+10s", color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }
    }
}

// -----------------------------------------------------------------------------
// 3. VIDEO PLAYER COMPONENT
// -----------------------------------------------------------------------------
@Composable
fun VideoPlayerComponent(file: OfflineFileItem) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        AndroidView(
            factory = { ctx ->
                VideoView(ctx).apply {
                    setVideoURI(file.uri)
                    val mediaController = MediaController(ctx)
                    mediaController.setAnchorView(this)
                    setMediaController(mediaController)
                    start()
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}

// -----------------------------------------------------------------------------
// 4. IMAGE VIEWER COMPONENT
// -----------------------------------------------------------------------------
@Composable
fun ImageViewerComponent(file: OfflineFileItem) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(12.dp))
            .background(Color.Black.copy(alpha = 0.9f)),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = file.uri,
            contentDescription = file.name,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// -----------------------------------------------------------------------------
// 5. TEXT & CODE VIEWER COMPONENT
// -----------------------------------------------------------------------------
@Composable
fun TextViewerComponent(file: OfflineFileItem) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    var textContent by remember { mutableStateOf("Loading file content...") }
    var searchQuery by remember { mutableStateOf("") }
    var isMonospace by remember { mutableStateOf(true) }

    LaunchedEffect(file.uri) {
        runCatching {
            val inputStream = context.contentResolver.openInputStream(file.uri)
            if (inputStream != null) {
                val reader = BufferedReader(InputStreamReader(inputStream, Charsets.UTF_8))
                val sb = StringBuilder()
                var line: String? = reader.readLine()
                var lineCount = 0
                while (line != null && lineCount < 2000) {
                    sb.append(line).append("\n")
                    line = reader.readLine()
                    lineCount++
                }
                reader.close()
                if (lineCount >= 2000) sb.append("\n... [Truncated after 2000 lines for performance]")
                textContent = sb.toString()
            } else {
                textContent = "Error: Failed to open text stream."
            }
        }.onFailure { e ->
            textContent = "Failed to read text file: ${e.localizedMessage}"
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Toolbar for Text Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                FilterChip(
                    selected = isMonospace,
                    onClick = { isMonospace = !isMonospace },
                    label = { Text("Monospace Font", fontSize = 11.sp) }
                )
            }

            Button(
                onClick = {
                    clipboardManager.setText(AnnotatedString(textContent))
                    Toast.makeText(context, "Copied file text to clipboard!", Toast.LENGTH_SHORT).show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
            ) {
                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurface)
                Spacer(modifier = Modifier.width(4.dp))
                Text("Copy Text", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Text(
                text = textContent,
                fontFamily = if (isMonospace) FontFamily.Monospace else FontFamily.Default,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

// -----------------------------------------------------------------------------
// HELPER UTILITIES
// -----------------------------------------------------------------------------
fun resolveOfflineFileItem(context: Context, uri: Uri): OfflineFileItem {
    var name = "Selected File"
    var size = 0L
    var mimeType = context.contentResolver.getType(uri) ?: "*/*"

    runCatching {
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            val sizeIndex = cursor.getColumnIndex(android.provider.OpenableColumns.SIZE)
            if (cursor.moveToFirst()) {
                if (nameIndex != -1) name = cursor.getString(nameIndex) ?: name
                if (sizeIndex != -1) size = cursor.getLong(sizeIndex)
            }
        }
    }

    if (mimeType == "*/*" || mimeType.isBlank()) {
        val extension = MimeTypeMap.getFileExtensionFromUrl(uri.toString())
        if (!extension.isNullOrBlank()) {
            mimeType = MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension.lowercase()) ?: "*/*"
        }
    }

    val lowerName = name.lowercase()
    val fileType = when {
        mimeType.contains("pdf") || lowerName.endsWith(".pdf") -> OfflineFileType.PDF
        mimeType.startsWith("audio") || lowerName.endsWith(".mp3") || lowerName.endsWith(".wav") || lowerName.endsWith(".aac") || lowerName.endsWith(".ogg") || lowerName.endsWith(".m4a") -> OfflineFileType.AUDIO
        mimeType.startsWith("video") || lowerName.endsWith(".mp4") || lowerName.endsWith(".mkv") || lowerName.endsWith(".webm") || lowerName.endsWith(".3gp") -> OfflineFileType.VIDEO
        mimeType.startsWith("image") || lowerName.endsWith(".png") || lowerName.endsWith(".webp") || lowerName.endsWith(".jpg") || lowerName.endsWith(".jpeg") || lowerName.endsWith(".gif") || lowerName.endsWith(".bmp") -> OfflineFileType.IMAGE
        mimeType.startsWith("text") || mimeType.contains("json") || mimeType.contains("xml") || lowerName.endsWith(".txt") || lowerName.endsWith(".log") || lowerName.endsWith(".json") || lowerName.endsWith(".xml") || lowerName.endsWith(".html") || lowerName.endsWith(".md") || lowerName.endsWith(".csv") -> OfflineFileType.TEXT
        else -> OfflineFileType.UNKNOWN
    }

    return OfflineFileItem(
        uri = uri,
        name = name,
        sizeBytes = size,
        mimeType = mimeType,
        fileType = fileType
    )
}

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0) return "0 B"
    val kb = bytes / 1024.0
    val mb = kb / 1024.0
    return when {
        mb >= 1.0 -> String.format("%.2f MB", mb)
        kb >= 1.0 -> String.format("%.1f KB", kb)
        else -> "$bytes B"
    }
}

fun formatTimeMs(millis: Long): String {
    val totalSec = millis / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format("%02d:%02d", min, sec)
}
