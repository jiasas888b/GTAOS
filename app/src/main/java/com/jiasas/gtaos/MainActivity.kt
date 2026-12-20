package com.jiasas.gtaos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            GtaPhoneHomeScreen()
        }
    }
}

// 颜色定义（取色自截图）
val PhoneBg = Color(0xFF0D0D0D)       // 手机外壳黑底
val TileRed = Color(0xFF8B1A1A)       // 磁贴暗红
val TileSelected = Color(0xFFE6E1DC)  // 选中磁贴灰白
val IconWhite = Color(0xFFFFFFFF)
val IconDark = Color(0xFF3A1010)      // 选中磁贴上的深色图标
val TextWhite = Color(0xFFE6E6E6)
val GreenPlus = Color(0xFF3FA34D)
val RedBack = Color(0xFF9E2020)

// 磁贴数据模型
data class TileItem(
    val icon: ImageVector,
    val badge: Int? = null,
    val selected: Boolean = false
)

@Composable
fun GtaPhoneHomeScreen() {
    // 磁贴数据：按截图从左到右、从上到下排列（截图里只有8个，第9格留空）
    val tiles = listOf(
        TileItem(Icons.Default.Email, badge = 16),
        TileItem(Icons.Default.Chat, badge = 3),
        TileItem(Icons.Default.CheckBox),
        TileItem(Icons.Default.Cloud),
        TileItem(Icons.Default.Person, selected = true), // 联系人：选中状态
        TileItem(Icons.Default.Build),
        TileItem(Icons.Default.PhotoCamera),
        TileItem(Icons.Default.Language)
    )

    // 外层黑底（模拟手机屏幕）
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(PhoneBg)
            .padding(12.dp)
    ) {
        // 核心手机面板，靠右下角放置（还原游戏里手机在右下角的设定）
        Column(
            modifier = Modifier
                .width(220.dp)                 // 手机宽度
                .align(Alignment.BottomEnd)    // 放右下角
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xFF0A0A0A))
                .padding(10.dp)
        ) {
            // ========= 1. 顶部状态栏 =========
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                // 信号格（4根小柱子，用纯 Box 画）
                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(1.5.dp)
                ) {
                    val heights = listOf(4.dp, 7.dp, 10.dp, 13.dp)
                    heights.forEach { h ->
                        Box(
                            modifier = Modifier
                                .width(2.dp)
                                .height(h)
                                .background(TextWhite)
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                Text("周三", color = TextWhite, fontSize = 11.sp)
                Spacer(Modifier.width(10.dp))
                // 电池图标（简单矩形 + 正极）
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .width(14.dp)
                            .height(8.dp)
                            .border(1.dp, TextWhite, RoundedCornerShape(1.dp))
                            .padding(1.5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(TextWhite)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .width(1.5.dp)
                            .height(4.dp)
                            .background(TextWhite)
                    )
                }
                Spacer(Modifier.width(6.dp))
                Text("20:23", color = TextWhite, fontSize = 11.sp)
            }

            Spacer(Modifier.height(8.dp))

            // ========= 2. 标题 =========
            Text(
                text = "联系人",
                color = TextWhite,
                fontSize = 20.sp,
                fontWeight = FontWeight.Normal
            )

            Spacer(Modifier.height(8.dp))

            // ========= 3. 磁贴网格（3列） =========
            // 固定高度，避免 LazyVerticalGrid 高度无限问题
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp),
                userScrollEnabled = false
            ) {
                itemsIndexed(tiles) { _, item ->
                    GtaTile(item)
                }
            }

            Spacer(Modifier.height(6.dp))

            // 分割线
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFF333333))
            )

            Spacer(Modifier.height(4.dp))

            // ========= 4. 底部操作栏 =========
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 绿色加号
                Text(
                    text = "+",
                    color = GreenPlus,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.width(28.dp))
                // 红色返回弯箭头（用旋转的 Return 图标模拟）
                Icon(
                    imageVector = Icons.Default.Reply,
                    contentDescription = null,
                    tint = RedBack,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(4.dp))
            }
        }
    }
}

@Composable
fun GtaTile(item: TileItem) {
    val bg = if (item.selected) TileSelected else TileRed
    val fg = if (item.selected) IconDark else IconWhite

    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .background(bg)
            .padding(6.dp)
    ) {
        // 中央图标
        Icon(
            imageVector = item.icon,
            contentDescription = null,
            tint = fg,
            modifier = Modifier
                .size(30.dp)
                .align(Alignment.Center)
        )

        // 右上角角标
        if (item.badge != null && item.badge > 0) {
            Text(
                text = item.badge.toString(),
                color = fg,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.align(Alignment.TopEnd)
            )
        }
    }
}