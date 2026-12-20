package com.jiasas.gtaos // ⚠️ 确认你的包名

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // 启用全面屏延伸到系统栏后面
        enableEdgeToEdge()

        // 隐藏系统状态栏和导航栏（真正的沉浸全屏）
        val windowInsetsController = WindowCompat.getInsetsController(window, window.decorView)
        windowInsetsController.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        windowInsetsController.hide(WindowInsetsCompat.Type.systemBars())

        setContent {
            GtaPhoneHomeScreen()
        }
    }
}

// 配色
val PhoneBg = Color(0xFF0D0D0D)
val TileRed = Color(0xFF8B1A1A)
val TileSelected = Color(0xFFE6E1DC)
val IconWhite = Color(0xFFFFFFFF)
val IconDarkRed = Color(0xFF3A1010)
val TextWhite = Color(0xFFE6E6E6)
val GreenPlus = Color(0xFF3FA34D)
val RedBack = Color(0xFF9E2020)

data class TileItem(
    val icon: ImageVector
)

@Composable
fun GtaPhoneHomeScreen() {
    val tiles = remember {
        listOf(
            TileItem(Icons.Default.Email),
            TileItem(Icons.AutoMirrored.Filled.Chat),
            TileItem(Icons.Default.CheckBox),
            TileItem(Icons.Default.Cloud),
            TileItem(Icons.Default.Person),
            TileItem(Icons.Default.Build),
            TileItem(Icons.Default.PhotoCamera),
            TileItem(Icons.Default.Language)
        )
    }

    var selectedIndex by remember { mutableIntStateOf(-1) }

    // 外层加 padding，底部和两侧更饱满；顶部留出 40dp 给状态栏防刘海
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PhoneBg)
            .padding(top = 40.dp, start = 20.dp, end = 20.dp, bottom = 16.dp)
    ) {
        // ========= 1. 顶部状态栏 =========
        // 高度加大到 44dp，垂直居中，防止和现代手机挖孔重叠
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("周三", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)

            Row(verticalAlignment = Alignment.CenterVertically) {
                // 信号柱
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val heights = listOf(6.dp, 10.dp, 14.dp, 18.dp)
                    heights.forEach { h ->
                        Box(
                            modifier = Modifier
                                .width(3.dp)
                                .height(h)
                                .background(TextWhite)
                        )
                    }
                }
                Spacer(Modifier.width(10.dp))
                // 电池（也稍微放大）
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(22.dp)
                            .height(12.dp)
                            .border(1.5.dp, TextWhite, RoundedCornerShape(2.dp))
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(TextWhite)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(2.5.dp)
                            .height(6.dp)
                            .background(TextWhite)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text("20:23", color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Medium)
            }
        }

        Spacer(Modifier.height(20.dp))

        // ========= 2. 标题 =========
        Text(
            text = "联系人",
            color = TextWhite,
            fontSize = 32.sp,
            fontWeight = FontWeight.Normal
        )

        Spacer(Modifier.height(18.dp))

        // ========= 3. 磁贴网格 =========
        // 间距从 4dp 加到 8dp，更饱满
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            userScrollEnabled = false
        ) {
            itemsIndexed(tiles) { index, item ->
                GtaTile(
                    item = item,
                    isSelected = index == selectedIndex,
                    onClick = {
                        selectedIndex = if (selectedIndex == index) -1 else index
                    }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // 分割线
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFF333333))
        )

        Spacer(Modifier.height(12.dp))

        // ========= 4. 底部操作栏 =========
        // 高度加大到 64dp，图标和 + 号放大，间距拉开
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(64.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "+",
                color = GreenPlus,
                fontSize = 42.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.width(64.dp)) // 按钮间距更大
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

@Composable
fun GtaTile(
    item: TileItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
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
            contentDescription = null,
            tint = fg,
            modifier = Modifier
                .size(48.dp) // 图标稍微放大
                .align(Alignment.Center)
        )
    }
}