package com.jiasas.gtaos // ⚠️ 确认你的包名

import android.Manifest
import android.content.ContentUris
import android.content.ContentValues
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Reply
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            GtaOSApp()
        }
    }
}

val PhoneBg = Color(0xFF0D0D0D)
val TileRed = Color(0xFF8B1A1A)
val TileSelected = Color(0xFFE6E1DC)
val IconWhite = Color(0xFFFFFFFF)
val IconDarkRed = Color(0xFF3A1010)
val TextWhite = Color(0xFFE6E6E6)
val GreenPlus = Color(0xFF3FA34D)
val RedBack = Color(0xFF9E2020)

data class TileItem(
    val icon: ImageVector,
    val name: String
)

enum class Screen {
    HOME, CAMERA, GALLERY
}

@Composable
fun GtaOSApp() {
    var currentScreen by remember { mutableStateOf(Screen.HOME) }

    when (currentScreen) {
        Screen.HOME -> GtaPhoneHomeScreen(
            onOpenCamera = { currentScreen = Screen.CAMERA }
        )
        Screen.CAMERA -> SnapmaticScreen(
            onBack = { currentScreen = Screen.HOME },
            onOpenGallery = { currentScreen = Screen.GALLERY }
        )
        Screen.GALLERY -> GalleryScreen(
            onBack = { currentScreen = Screen.CAMERA }
        )
    }
}

@Composable
fun GtaPhoneHomeScreen(onOpenCamera: () -> Unit) {
    val context = LocalContext.current

    var currentTime by remember { mutableStateOf("") }
    var currentWeek by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        val weekFormat = SimpleDateFormat("EEE", Locale.CHINA)
        while (true) {
            val now = Date()
            currentTime = timeFormat.format(now)
            currentWeek = weekFormat.format(now)
            delay(1000)
        }
    }

    val tiles = remember {
        listOf(
            TileItem(Icons.Default.Email, "电子邮件"),
            TileItem(Icons.AutoMirrored.Filled.Chat, "短信"),
            TileItem(Icons.Default.CheckBox, "差事清单"),
            TileItem(Icons.Default.Cloud, "快速保存"),
            TileItem(Icons.Default.Person, "联系人"),
            TileItem(Icons.Default.Build, "设置"),
            TileItem(Icons.Default.PhotoCamera, "Snapmatic"),
            TileItem(Icons.Default.Language, "网络")
        )
    }

    var selectedIndex by remember { mutableIntStateOf(-1) }
    val titleText = if (selectedIndex in tiles.indices) tiles[selectedIndex].name else " "

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PhoneBg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                selectedIndex = -1
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 40.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
        ) {
            // 顶部状态栏
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(currentWeek, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        listOf(6.dp, 10.dp, 14.dp, 18.dp).forEach { h ->
                            Box(Modifier.width(3.dp).height(h).background(TextWhite))
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .width(22.dp)
                                .height(12.dp)
                                .border(1.5.dp, TextWhite, RoundedCornerShape(2.dp))
                                .padding(2.dp)
                        ) {
                            Box(Modifier.fillMaxSize().background(TextWhite))
                        }
                        Box(Modifier.width(2.5.dp).height(6.dp).background(TextWhite))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(currentTime, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                }
            }

            Spacer(Modifier.height(20.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Text(
                    text = titleText,
                    color = TextWhite,
                    fontSize = 32.sp,
                    lineHeight = 38.sp,
                    maxLines = 1,
                    fontWeight = FontWeight.Normal
                )
            }

            Spacer(Modifier.height(10.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxWidth().weight(1f),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                userScrollEnabled = false
            ) {
                itemsIndexed(tiles) { index, item ->
                    GtaTile(
                        item = item,
                        isSelected = index == selectedIndex,
                        onClick = {
                            if (selectedIndex == index) {
                                when (index) {
                                    3 -> {
                                        Toast.makeText(context, "已保存", Toast.LENGTH_SHORT).show()
                                        selectedIndex = -1
                                    }
                                    6 -> onOpenCamera()
                                    else -> {}
                                }
                            } else {
                                selectedIndex = index
                            }
                        }
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Box(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF333333)))
            Spacer(Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth().height(64.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("+", color = GreenPlus, fontSize = 42.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.width(64.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Reply,
                    contentDescription = null,
                    tint = RedBack,
                    modifier = Modifier.size(34.dp)
                )
                Spacer(Modifier.width(16.dp))
            }
        }
    }
}

@Composable
fun GtaTile(item: TileItem, isSelected: Boolean, onClick: () -> Unit) {
    val bg = if (isSelected) TileSelected else TileRed
    val fg = if (isSelected) IconDarkRed else IconWhite

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .background(bg)
            .clickable { onClick() }
            .padding(10.dp)
    ) {
        Icon(
            imageVector = item.icon,
            contentDescription = item.name,
            tint = fg,
            modifier = Modifier.size(48.dp).align(Alignment.Center)
        )
    }
}

// ================== Snapmatic 相机页面 ==================
@Composable
fun SnapmaticScreen(
    onBack: () -> Unit,
    onOpenGallery: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
        if (!granted) {
            Toast.makeText(context, "需要相机权限才能使用 Snapmatic", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var imageCapture by remember { mutableStateOf<ImageCapture?>(null) }
    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var lastPhotoBitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    val flashAnim = remember { Animatable(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        if (hasCameraPermission) {
            key(lensFacing) {
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx)
                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            val cameraProvider = cameraProviderFuture.get()
                            val preview = Preview.Builder().build().also {
                                it.setSurfaceProvider(previewView.surfaceProvider)
                            }
                            val capture = ImageCapture.Builder()
                                .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                .build()
                            imageCapture = capture

                            try {
                                cameraProvider.unbindAll()
                                val selector = if (lensFacing == CameraSelector.LENS_FACING_BACK)
                                    CameraSelector.DEFAULT_BACK_CAMERA else CameraSelector.DEFAULT_FRONT_CAMERA
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    selector,
                                    preview,
                                    capture
                                )
                            } catch (e: Exception) {
                                Toast.makeText(ctx, "相机启动失败: ${e.message}", Toast.LENGTH_SHORT).show()
                            }
                        }, ContextCompat.getMainExecutor(ctx))
                        previewView
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        } else {
            Text(
                "正在请求相机权限...",
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        // 白闪层
        if (flashAnim.value > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = flashAnim.value))
            )
        }

        // 顶部栏
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 40.dp, start = 20.dp, end = 20.dp)
                .align(Alignment.TopCenter),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Reply,
                contentDescription = "返回",
                tint = Color.White,
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onBack() }
            )
            Spacer(Modifier.width(16.dp))
            Text(
                "Snapmatic",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.weight(1f))
            Icon(
                imageVector = Icons.Default.Cameraswitch,
                contentDescription = "切换摄像头",
                tint = Color.White,
                modifier = Modifier
                    .size(32.dp)
                    .clickable {
                        lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK)
                            CameraSelector.LENS_FACING_FRONT else CameraSelector.LENS_FACING_BACK
                    }
            )
        }

        // 底部栏
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.BottomCenter)
        ) {
            // 缩略图
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = 24.dp)
                    .size(64.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(Color(0xFF222222))
                    .border(2.dp, Color.White, RoundedCornerShape(4.dp))
                    .clickable { onOpenGallery() }
            ) {
                lastPhotoBitmap?.let { bmp ->
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = "图库",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            // 快门
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(80.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(4.dp, Color(0xFF8B1A1A), CircleShape)
                    .clickable {
                        val capture = imageCapture ?: return@clickable

                        // 触发白闪（全部在协程内）
                        coroutineScope.launch {
                            flashAnim.snapTo(1f)
                            delay(150)
                            flashAnim.animateTo(0f, animationSpec = tween(200))
                        }

                        capturePhotoToGallery(
                            context = context,
                            imageCapture = capture,
                            onSuccess = { uri ->
                                lastPhotoBitmap = loadBitmapFromUri(context, uri)
                                Toast.makeText(context, "照片已保存到相册", Toast.LENGTH_SHORT).show()
                            }
                        )
                    }
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .align(Alignment.Center)
                        .clip(CircleShape)
                        .background(Color(0xFF8B1A1A))
                )
            }
        }
    }
}

private fun loadBitmapFromUri(context: Context, uri: Uri): android.graphics.Bitmap? {
    return try {
        context.contentResolver.openInputStream(uri)?.use { input ->
            BitmapFactory.decodeStream(input)
        }
    } catch (e: Exception) {
        null
    }
}

private fun capturePhotoToGallery(
    context: Context,
    imageCapture: ImageCapture,
    onSuccess: (Uri) -> Unit
) {
    val name = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, "GTAOS_$name")
        put(MediaStore.MediaColumns.MIME_TYPE, "image/jpeg")
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/GTAOS")
        }
    }

    val outputOptions = ImageCapture.OutputFileOptions.Builder(
        context.contentResolver,
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        contentValues
    ).build()

    imageCapture.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                onSuccess(outputFileResults.savedUri ?: Uri.EMPTY)
            }

            override fun onError(exception: ImageCaptureException) {
                Toast.makeText(context, "拍照失败: ${exception.message}", Toast.LENGTH_SHORT).show()
            }
        }
    )
}

// ================== 图库页 ==================
@Composable
fun GalleryScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var photos by remember { mutableStateOf<List<Uri>>(emptyList()) }

    LaunchedEffect(Unit) {
        photos = queryGalleryPhotos(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .padding(top = 40.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Reply,
                contentDescription = "返回",
                tint = Color.White,
                modifier = Modifier
                    .size(32.dp)
                    .clickable { onBack() }
            )
            Spacer(Modifier.width(16.dp))
            Text("图库", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Medium)
        }

        if (photos.isEmpty()) {
            Text(
                "还没有照片",
                color = Color(0xFF888888),
                modifier = Modifier.align(Alignment.CenterHorizontally).padding(top = 80.dp)
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier.fillMaxSize().padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(photos) { uri ->
                    val bmp = remember(uri) { loadBitmapFromUri(context, uri) }
                    Box(
                        modifier = Modifier
                            .aspectRatio(1f)
                            .background(Color(0xFF222222))
                    ) {
                        bmp?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun queryGalleryPhotos(context: Context): List<Uri> {
    val uriList = mutableListOf<Uri>()
    val projection = arrayOf(MediaStore.Images.Media._ID)
    val selection = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
        "${MediaStore.Images.Media.RELATIVE_PATH} LIKE ?"
    } else {
        "${MediaStore.Images.Media.DATA} LIKE ?"
    }
    val selectionArgs = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q) {
        arrayOf("%GTAOS%")
    } else {
        arrayOf("%Pictures/GTAOS%")
    }
    val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"

    context.contentResolver.query(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        projection,
        selection,
        selectionArgs,
        sortOrder
    )?.use { cursor ->
        val idColumn = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
        while (cursor.moveToNext()) {
            val id = cursor.getLong(idColumn)
            val contentUri = ContentUris.withAppendedId(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                id
            )
            uriList.add(contentUri)
        }
    }
    return uriList
}