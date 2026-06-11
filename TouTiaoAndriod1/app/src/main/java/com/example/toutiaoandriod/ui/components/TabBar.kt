package com.example.toutiaoandriod.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toutiaoandriod.R
import com.example.toutiaoandriod.model.TabItem
import com.example.toutiaoandriod.ui.screens.home.HomeScreen
import com.example.toutiaoandriod.ui.theme.TouTiaoAndriodTheme


/**
 * 频道标签栏组件。
 *
 * 用于首页展示已添加的频道标签，支持水平滚动以容纳超出屏幕的标签项，
 * 右侧固定显示“管理”按钮，点击后触发频道管理面板。
 *
 * 实现要点：
 * - 根容器为固定高度 37dp 的 [Row]，底部绘制一条浅灰色分隔线（通过 [drawBehind] 实现）。
 * - 标签区域使用 [horizontalScroll] 实现水平滚动，内部由多个 [TabItemView] 组成。
 * - 右侧管理按钮固定宽度 36dp，覆盖整个高度，使用无点击特效的 [clickable] 处理。
 * - 通过 [selectedTabId] 确定当前选中项，传递给 [TabItemView] 以展示高亮状态。
 *
 * @param tabs 当前已添加的频道标签列表。
 * @param selectedTabId 当前选中频道的 id。
 * @param onTabSelected 当用户点击某个标签时的回调，参数为该标签项。
 * @param onManageClick 点击管理按钮时的回调，通常用于打开管理弹窗。
 * @param modifier 应用于根 Row 的修饰符，外部可控制尺寸、内边距等。
 */
@Composable
fun TabBar(
    tabs: List<TabItem>,
    selectedTabId: Int,
    onTabSelected: (TabItem) -> Unit,
    onManageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
        val scrollState = rememberScrollState()
        val menuInteractionSource = remember { MutableInteractionSource() }

    Row(
        // 可滚动的标签区域，占据除管理按钮外的所有水平空间
        modifier = modifier
            .height(37.dp)
            .background(Color.White)
            .drawBehind{
                drawLine(
                    color = Color(0xfff4f4f4),
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .horizontalScroll(scrollState)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    TabItemView(
                        tab = tab,
                        isSelected = tab.id == selectedTabId,
                        onClick = { onTabSelected(tab) }
                    )
                }
            }
        }
        // 管理按钮，点击触发 onManageClick
        Box(
            modifier = Modifier
                .width(36.dp)
                .fillMaxHeight()
                .clickable(
                    interactionSource = menuInteractionSource,
                    indication = null,
                    onClick = { onManageClick() }
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(R.drawable.menu),
                contentDescription = "管理标签",
                modifier = Modifier.size(24.dp),
                contentScale = ContentScale.Fit
            )
        }

    }
}

/**
 * 单个频道标签项组件。
 *
 * 展示频道标题，并根据当前是否选中调整样式：选中时标题加粗并在底部显示红色指示条。
 * 点击事件通过无涟漪效果的 [clickable] 处理，确保交互简洁。
 *
 * @param tab 频道标签数据项，包含标题等信息。
 * @param isSelected 当前标签是否处于选中状态。
 * @param onClick 点击该项时的回调，通常用于切换选中频道。
 */
@Composable
private fun TabItemView(
    tab: TabItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .height(40.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = { onClick() }
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = tab.title,
            fontSize = 16.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = Color(0xFF333333)
        )
        if (isSelected) {
            Box(
                modifier = Modifier
                    .width(20.dp)
                    .height(2.dp)
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 0.dp)
                    .background(Color(0xFFFF5757))
            )
        }
    }
}
