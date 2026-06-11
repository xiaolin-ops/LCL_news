package com.example.toutiaoandriod.ui.navigation

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.toutiaoandriod.model.NavItem


/**
 * 底部导航栏组件。
 *
 * 在屏幕底部展示一组导航项，用户点击可切换页面路由。选中项与未选中项通过图标染色和文字颜色、粗细进行视觉区分。
 *
 * 实现要点：
 * - 图标染色使用[ColorFilter.colorMatrix]配合自定义颜色矩阵实现，不依赖简单的 `tint` 属性。
 *   - 选中项：矩阵将图标颜色渲染为亮红色（仅保留红色通道，其他通道归零）。
 *   - 未选中项：矩阵将图标渲染为黑色（同样通过矩阵清零颜色分量后得到黑色）。
 * - 文字颜色与字重直接根据选中状态赋值。
 * - 导航项等宽分布，通过[Modifier.weight]均匀占据水平空间。
 * - 点击事件通过[Modifier.clickable]处理，无默认点击特效（`indication = null`），确保交互简洁。
 *
 * @param navItems 底部导航项列表，每个项包含图标资源、标题文本和对应的路由标识。
 * @param selectedRoute 当前选中的路由标识，用于匹配[NavItem.route]以确定高亮项。
 * @param onItemClick 点击导航项时的回调，传入被点击的[NavItem]。
 * @param modifier 应用于根 Row 的修饰符，用于外部控制尺寸、内边距等。
 */
@Composable
fun BottomNavBar(
    navItems: List<NavItem>,
    selectedRoute: String,
    onItemClick: (NavItem) -> Unit,
    modifier: Modifier = Modifier
) {
    // 选中状态下的颜色矩阵：将图标完全渲染为红色（#FF0000）
    val selectedColor = ColorFilter.tint(Color.Red)
    // 未选中状态下的颜色矩阵：将图标渲染为黑色
    val unselectedColor = ColorFilter.tint(Color.Black)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically
    ) {
        navItems.forEach { item ->
            val isSelected = item.route == selectedRoute
            // 根据选中状态选择颜色滤镜与文字颜色
            val colorFilter = if (isSelected) selectedColor else unselectedColor
            val textColor = if (isSelected) {Color(0xFFFF0000)
            } else {Color(0xFF000000)}
            // 交互源，用于 clickable 修饰符
            val interactionSource = remember { MutableInteractionSource() }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .weight(1f)
                    .clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        onClick = { onItemClick(item) }
                    )
                    .padding(horizontal = 4.dp)
            ) {
                // 图标容器
                Box(
                    modifier = Modifier.size(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = item.iconResId),
                        contentDescription = item.title,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit,
                        colorFilter = colorFilter
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                // 导航标题
                Text(
                    text = item.title,
                    fontSize = 11.sp,
                    color = textColor,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
