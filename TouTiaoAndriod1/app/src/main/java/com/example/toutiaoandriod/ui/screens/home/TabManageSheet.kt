package com.example.toutiaoandriod.ui.screens.home

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateIntOffsetAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.toutiaoandriod.R
import com.example.toutiaoandriod.model.TabItem
import com.example.toutiaoandriod.ui.theme.TouTiaoAndriodTheme
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue
import kotlin.math.roundToInt

private const val COLUMNS = 4
private val ITEM_HEIGHT = 40.dp
private val ITEM_SPACING = 12.dp
private val ROW_SPACING = 8.dp
/**
 * 标签管理页面，使用底部弹出层
 * */
@Composable
fun TabManageSheet(
    myChannelTabs: List<TabItem>,
    recommendTabs: List<TabItem>,
    isEditMode: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onToggleEditMode: () -> Unit,
    onMoveTab: (Int, Int) -> Unit,
    onRemoveTab: (Int) -> Unit,
    onAddTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        TabManageContent(
            myChannelTabs, recommendTabs, isEditMode, onDismiss, onConfirm,
            onToggleEditMode, onMoveTab, onRemoveTab, onAddTab, modifier
        )
    }
}

@Composable
fun TabManageContent(
    myChannelTabs: List<TabItem>,
    recommendTabs: List<TabItem>,
    isEditMode: Boolean,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit,
    onToggleEditMode: () -> Unit,
    onMoveTab: (Int, Int) -> Unit,
    onRemoveTab: (Int) -> Unit,
    onAddTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding()
            .clip(RoundedCornerShape(5.dp)).then(modifier)
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth().height(25.dp).background(Color.White), horizontalArrangement = Arrangement.SpaceBetween) {
                IconButton(onClick = onConfirm, modifier = Modifier.background(Color.White).size(25.dp)) {
                    Icon(painter = painterResource(R.drawable.x), contentDescription = "退出")
                }
                IconButton(onClick = { }, modifier = Modifier.background(Color.White).size(25.dp)) {
                    Icon(painter = painterResource(R.drawable.search), contentDescription = "搜索")
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(text = "我的频道", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
                Text(text = if (isEditMode) "完成" else "编辑", fontSize = 16.sp, color = Color.Red, modifier = Modifier.clickable { onToggleEditMode() })
            }
            Spacer(modifier = Modifier.height(18.dp))
            DraggableChannelGrid(tabs = myChannelTabs, isEditMode = isEditMode, onRemove = onRemoveTab, onReorder = onMoveTab)
            Spacer(modifier = Modifier.height(24.dp))
            Text(text = "热门精选", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF333333))
            Spacer(modifier = Modifier.height(12.dp))
            DraggableRecommendGrid(tabs = recommendTabs, onAdd = onAddTab, modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}
/**
 * 可拖拽排序的频道网格布局组件。
 *
 * 该组件在固定列数的网格中展示频道标签列表，支持编辑模式下的拖拽排序与移除操作。
 * 拖拽交互仅在编辑模式且当前项非固定时生效，拖拽过程中其他项会通过动画平滑补位。
 *
 * 实现要点：
 * - 利用 BoxWithConstraints 获取可用宽度，结合常量列数与间距动态计算每个项的宽度（像素）。
 * - 手动使用 Row/Column 构建网格，并通过 onGloballyPositioned 记录每个项在父容器中的原始位置。
 * - 拖拽手势通过 Modifier.pointerInput + detectDragGestures 处理，实时计算手指位置对应的网格槽位。
 * - 拖拽结束后，根据起始索引与最终目标索引的差异，按步调用 onReorder 完成逐次交换。
 * - 非拖拽项通过 animateIntOffsetAsState 实现弹性补位动画，避免视觉上的跳动。
 *
 * @param tabs 频道标签数据列表，每个元素包含 id、isFixed 等属性。
 * @param isEditMode 是否处于编辑模式。编辑模式下展示删除按钮，且非固定项可触发拖拽排序。
 * @param onRemove 删除回调，参数为被删除项的 id。
 * @param onReorder 排序回调，参数为被拖拽项的 id 与移动方向（1 表示向后移动一个位置，-1 表示向前移动一个位置）。
 */
@Composable
private fun DraggableChannelGrid(
    tabs: List<TabItem>,
    isEditMode: Boolean,
    onRemove: (Int) -> Unit,
    onReorder: (Int, Int) -> Unit
) {
    // 获取父容器可用宽度，用于后续尺寸计算
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val density = LocalDensity.current

        // ---------- 尺寸与间距定义 ----------
        val itemH = ITEM_HEIGHT                         // 每项固定高度（dp）
        val itemHpx = with(density) { itemH.toPx() }    // 每项高度（px）
        // 计算每个网格单元格的宽度（px）：总宽减去列间距后平分
        val colWpx = with(density) {
            ((maxWidth - ITEM_SPACING * (COLUMNS - 1)) / COLUMNS).toPx()
        }
        val spacingXpx = with(density) { ITEM_SPACING.toPx() }  // 列间距（px）
        val spacingYpx = with(density) { ROW_SPACING.toPx() }   // 行间距（px）
        // 单个槽位（含间距）在水平与垂直方向上的步长，用于将手指位置映射到网格索引
        val slotW = colWpx + spacingXpx
        val slotH = itemHpx + spacingYpx

        // ---------- 拖拽相关状态 ----------
        var draggingId by remember { mutableIntStateOf(-1) }     // 当前拖拽项的 id，-1 表示无拖拽
        var dragOffset by remember { mutableStateOf(IntOffset.Zero) } // 被拖拽项相对于原始位置的累计偏移
        var gapTarget by remember { mutableIntStateOf(-1) }      // 手指当前对应的目标槽位索引
        var dragFrom by remember { mutableIntStateOf(-1) }       // 拖拽开始时项所在的原始索引
        var itemPosMap by remember { mutableStateOf<Map<Int, Offset>>(emptyMap()) } // 记录各项在父容器中的原始位置

        // 使用 Column + Row 手动绘制网格，以支持精确的槽位定位与动画
        Column(verticalArrangement = Arrangement.spacedBy(ROW_SPACING)) {
            for (rowIdx in 0 until rowCount(tabs.size)) { // rowCount 根据总项数与列数计算行数
                Row(horizontalArrangement = Arrangement.spacedBy(ITEM_SPACING)) {
                    for (colIdx in 0 until COLUMNS) {
                        val itemIdx = rowIdx * COLUMNS + colIdx
                        if (itemIdx < tabs.size) {
                            val tab = tabs[itemIdx]
                            val isDragging = draggingId == tab.id

                            // 外层 Box 负责尺寸约束与位置监听
                            Box(
                                modifier = Modifier
                                    .width(with(density) { colWpx.toDp() })
                                    .height(itemH)
                                    // 记录该项在父容器中的原始偏移，用于后续拖拽时的槽位计算
                                    .onGloballyPositioned { coords ->
                                        val map = itemPosMap.toMutableMap()
                                        map[tab.id] = coords.positionInParent()
                                        itemPosMap = map
                                    }
                                    // 条件附加拖拽手势：仅在编辑模式且非固定项时生效
                                    .then(
                                        if (isEditMode && !tab.isFixed) {
                                            Modifier.pointerInput(tab.id) {
                                                detectDragGestures(
                                                    onDragStart = {
                                                        // 开始拖拽：记录 id、原始索引，初始化偏移与目标槽位
                                                        draggingId = tab.id
                                                        dragFrom = itemIdx
                                                        gapTarget = itemIdx
                                                        dragOffset = IntOffset.Zero
                                                    },
                                                    onDragEnd = {
                                                        // 拖拽结束：若目标槽位与起始位置不同，按步执行 onReorder
                                                        if (draggingId == tab.id) {
                                                            val fromIdx = dragFrom
                                                            if (gapTarget != fromIdx) {
                                                                val steps = (gapTarget - fromIdx).absoluteValue
                                                                val dir = if (gapTarget > fromIdx) 1 else -1
                                                                // 每次移动一个位置，逐步调整排序，保证动画连续性
                                                                repeat(steps) { onReorder(tab.id, dir) }
                                                            }
                                                        }
                                                        // 重置所有拖拽状态
                                                        draggingId = -1
                                                        gapTarget = -1
                                                        dragFrom = -1
                                                        dragOffset = IntOffset.Zero
                                                    },
                                                    onDragCancel = {
                                                        // 拖拽取消时同样重置状态，防止状态残留
                                                        draggingId = -1
                                                        gapTarget = -1
                                                        dragFrom = -1
                                                        dragOffset = IntOffset.Zero
                                                    },
                                                    onDrag = { change, delta ->
                                                        change.consume()
                                                        // 累加手指移动增量
                                                        dragOffset = IntOffset(
                                                            (dragOffset.x + delta.x).roundToInt(),
                                                            (dragOffset.y + delta.y).roundToInt()
                                                        )
                                                        // 根据当前偏移量计算手指对应的网格槽位索引
                                                        val origin = itemPosMap[tab.id]
                                                        if (origin != null) {
                                                            val targetPos = Offset(
                                                                (origin.x + dragOffset.x).coerceAtLeast(0f),
                                                                (origin.y + dragOffset.y).coerceAtLeast(0f)
                                                            )
                                                            gapTarget = findSlot(targetPos, itemPosMap, slotW, slotH, tabs.size)
                                                        }
                                                    }
                                                )
                                            }
                                        } else Modifier // 非拖拽情形不附加手势
                                    )
                            ) {
                                // 决定当前项显示位置的偏移量：
                                // - 拖拽项跟随手指，使用 dragOffset
                                // - 非拖拽项根据拖拽起点和目标槽位计算补位偏移，并通过 animateIntOffsetAsState 动画化
                                val slotOffset by animateIntOffsetAsState(
                                    targetValue = computeSlotOffset(
                                        itemIdx, dragFrom, gapTarget, slotW, slotH, isDragging
                                    ),
                                    animationSpec = spring(stiffness = 400f, dampingRatio = 0.85f),
                                    label = "slotOffset"
                                )

                                // 内层 Box 应用偏移并承载实际内容
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .offset { if (isDragging) dragOffset else slotOffset }
                                ) {
                                    ChannelTabItem(
                                        tab = tab,
                                        isEditMode = isEditMode,
                                        onRemove = { onRemove(tab.id) }
                                    )
                                }
                            }
                        } else {
                            // 占位项：当最后一行不满时，填充空白以保证布局稳定
                            Spacer(modifier = Modifier.width(with(density) { colWpx.toDp() }))
                        }
                    }
                }
            }
        }
    }
}
/**
 * 计算网格布局所需的总行数。
 *
 * 根据总项数[size]与全局常量[COLUMNS]每行列数）进行向上取整除法，
 * 确保即使最后一行未满，也能预留出完整的行空间。
 *
 * @param size 频道标签的总数量。
 * @return 网格行数，最小为 1（当 size <= COLUMNS 时）。
 */

private fun rowCount(size: Int) = (size + COLUMNS - 1) / COLUMNS

/**
 * 根据手指拖拽时的位置 [target] 计算其当前所在的网格槽位索引。
 *
 * 该函数将手指的绝对像素坐标映射为网格中的线性索引，是拖拽过程中实时判定插入位置的核心。
 *
 * 计算逻辑：
 * - 根据 [target].y 除以槽位高度 [slotH] 得到所在行索引，并限制在有效行范围内。
 * - 使用第一个位置 [positions].first() 的 x 作为列方向参考起点，将 [target].x 减去该起点后除以槽位宽度 [slotW]
 *   得到列索引，并限制在 [0, COLUMNS-1]。
 * - 最后将行、列索引组合为线性索引，并确保其不超过 [tabsSize] - 1。
 *
 * @param target 手指当前的绝对坐标（相对于父容器，由 itemPosMap 原点 + dragOffset 得出）。
 * @param positions 所有项在父容器中的原始位置映射（id -> Offset）。
 * @param slotW 单个槽位的水平步长（项宽 + 列间距，像素）。
 * @param slotH 单个槽位的垂直步长（项高 + 行间距，像素）。
 * @param tabsSize 频道列表总项数。
 * @return 目标槽位索引，范围 [0, tabsSize - 1]。
 */
private fun findSlot(target: Offset, positions: Map<Int, Offset>, slotW: Float, slotH: Float, tabsSize: Int): Int {
    if (positions.isEmpty()) return 0
    val first = positions.values.first()
    val row = (target.y / slotH).toInt().coerceIn(0, rowCount(tabsSize) - 1)
    val col = ((target.x - first.x) / slotW).toInt().coerceIn(0, COLUMNS - 1)
    return (row * COLUMNS + col).coerceIn(0, tabsSize - 1)
}
/**
 * 计算非拖拽项在拖拽过程中的补位偏移量。
 *
 * 当用户拖拽某一项时，其余项需要根据当前拖拽起始位置 [dragFrom] 和目标槽位 [gapTarget]
 * 自动移动，为被拖拽项留出空位。该函数根据每个项自身的索引 [itemIdx] 决定其是否以及如何偏移。
 *
 * 规则详述：
 * - 若当前正在拖拽该自身、或拖拽状态无效（dragFrom == -1）、或目标与起始相同，则无偏移。
 * - 同行移动：被拖拽项在同一行内移动，则位于起始与目标之间的项在水平方向上整体平移一个槽位宽度。
 *   方向由移动方向决定（向左拖拽时右侧项右移，向右拖拽时右侧项左移）。
 * - 跨行移动：逻辑较为复杂，移动项会根据其所在行与起始、目标行的关系，在垂直方向或水平方向产生偏移。
 *   - 位于起始行与目标行之间的整行项整体垂直移动一个槽位高度。
 *   - 起始行中位于拖拽起始列右侧的项向左移动一个槽位宽度。
 *   - 目标行中位于插入列及之前的项向右移动一个槽位宽度。
 *
 * @param itemIdx 当前计算偏移的项在网格中的原始索引（从 0 开始）。
 * @param dragFrom 拖拽开始时项所在的原始索引。
 * @param gapTarget 手指当前对应的目标槽位索引（即拖拽项的期望插入位置）。
 * @param slotW 单个槽位水平步长（像素）。
 * @param slotH 单个槽位垂直步长（像素）。
 * @param isDragging 当前项是否即为被拖拽项（被拖拽项直接跟随手指，不参与补位动画）。
 * @return 当前项应施加的偏移量（像素），用于 [Modifier.offset]。
 */
private fun computeSlotOffset(itemIdx: Int, dragFrom: Int, gapTarget: Int, slotW: Float, slotH: Float, isDragging: Boolean): IntOffset {
    if (isDragging || dragFrom == -1 || gapTarget == -1 || gapTarget == dragFrom) return IntOffset.Zero

    val fromRow = dragFrom / COLUMNS
    val toRow = gapTarget / COLUMNS

    return if (fromRow == toRow) {
        val lo = minOf(dragFrom, gapTarget)
        val hi = maxOf(dragFrom, gapTarget)
        if (itemIdx in (lo + 1)..hi) {
            IntOffset(if (gapTarget > dragFrom) (-slotW).roundToInt() else slotW.roundToInt(), 0)
        } else IntOffset.Zero
    } else {
        val itemRow = itemIdx / COLUMNS
        val itemCol = itemIdx % COLUMNS
        val fromCol = dragFrom % COLUMNS
        val toCol = gapTarget % COLUMNS
        when {
            itemRow > fromRow && itemRow <= toRow -> IntOffset(0, (-slotH).roundToInt())
            itemRow < toRow && itemRow >= fromRow -> IntOffset(0, slotH.roundToInt())
            itemRow == fromRow && itemCol > fromCol -> IntOffset((-slotW).roundToInt(), 0)
            itemRow == toRow && itemCol <= toCol -> IntOffset(slotW.roundToInt(), 0)
            else -> IntOffset.Zero
        }
    }
}

/**
 * 单个频道标签项的 UI 组件。
 *
 * 负责绘制频道项的视觉外观，包括标题文本、固定项样式区分以及在编辑模式下展示删除按钮。
 * 非固定项在编辑模式下会添加抖动动画，以视觉提示可拖拽或可删除状态。
 *
 * 实现细节：
 * - 使用 [Animatable] 控制 x 轴抖动值，通过 [LaunchedEffect] 在编辑状态变化时启动或停止无限重复的抖动动画。
 * - 删除按钮通过 [Modifier.pointerInput] 捕获点击事件，触发 [onRemove] 回调。
 * - 固定项的标题颜色较浅，且不显示删除按钮，也不参与抖动。
 *
 * @param tab 频道标签数据，包含 id、title、isFixed 等字段。
 * @param isEditMode 当前是否处于编辑模式，决定是否显示删除按钮及抖动动画。
 * @param onRemove 点击删除按钮时的回调。
 */
@Composable
private fun ChannelTabItem(tab: TabItem, isEditMode: Boolean, onRemove: () -> Unit) {
    // 抖动动画值，单位 dp，只在编辑模式且非固定时从 0 到 3 循环往复
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(isEditMode, tab.isFixed) {
        if (isEditMode && !tab.isFixed) {
            // 启动无限重复抖动动画：在 80ms 内线性从 0 到 3，然后反向回到 0，循环
            scope.launch {
                shake.animateTo(3f, infiniteRepeatable(tween(80, easing = LinearEasing), RepeatMode.Reverse))
            }
        } else {
            // 退出编辑模式或为固定项时，停止抖动并回到 0
            scope.launch { shake.animateTo(0f) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(5.dp)) // 圆角裁剪
            .background(Color(0xFFF5F5F5)),   // 浅灰背景
        contentAlignment = Alignment.Center
    ) {
        // 频道标题
        Text(
            text = tab.title,
            fontSize = 14.sp,
            color = if (tab.isFixed) Color(0xFF999999) else Color(0xFF333333) // 固定项浅色，普通项深色
        )

        // 编辑模式且非固定项时显示删除按钮（带抖动）
        if (isEditMode && !tab.isFixed) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 2.dp, end = 2.dp)
                    .offset(x = shake.value.dp, y = 0.dp) // 应用水平抖动
                    .size(16.dp)
                    .pointerInput(Unit) {
                        detectTapGestures(onTap = { onRemove() })
                    }
            ) {
                Image(
                    painter = painterResource(R.drawable.x_tab),
                    contentDescription = "删除",
                    modifier = Modifier
                        .size(8.dp)
                        .align(Alignment.Center),
                    contentScale = ContentScale.Fit
                )
            }
        }
    }
}


/**
 * 可添加的推荐频道网格布局组件。
 *
 * 该组件以固定列数的网格形式展示推荐频道列表，用户可以点击任意项触发添加操作。
 * 布局与 [DraggableChannelGrid] 保持一致（相同的列数、间距和项高度），以维持视觉统一性。
 * 与可拖拽的已添加频道网格不同，此组件仅负责展示和点击添加，不涉及任何拖拽交互。
 *
 * 实现要点：
 * - 使用 Column + Row 手动构建网格，计算项索引通过 `rowIdx * COLUMNS + colIdx`。
 * - 每项的宽度通过Modifier.weight均分剩余空间，确保在可用宽度内自适应。
 * - 当最后一行未满时，使用 [Spacer] 填补空白，保持整体布局的稳定性。
 * - 项的点击事件通过 [RecommendTabItem] 内部的 [Modifier.clickable] 处理，最终调用 [onAdd] 并传入项 id。
 *
 * @param tabs 推荐频道数据列表，每个元素至少包含 id 和 title。
 * @param onAdd 添加回调，参数为被点击推荐项的 id。
 * @param modifier 应用于根布局的 [Modifier]，可用于外部控制该网格的尺寸或位置。
 */
@Composable
private fun DraggableRecommendGrid(tabs: List<TabItem>, onAdd: (Int) -> Unit, modifier: Modifier = Modifier) {
    Column(verticalArrangement = Arrangement.spacedBy(ROW_SPACING), modifier = modifier) {
        for (rowIdx in 0 until rowCount(tabs.size)) {
            Row(horizontalArrangement = Arrangement.spacedBy(ITEM_SPACING)) {
                for (colIdx in 0 until COLUMNS) {
                    val itemIdx = rowIdx * COLUMNS + colIdx
                    if (itemIdx < tabs.size) {
                        RecommendTabItem(tab = tabs[itemIdx], onClick = { onAdd(tabs[itemIdx].id) }, modifier = Modifier.weight(1f))
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/**
 * 推荐频道项 UI 组件。
 *
 * 展示单个推荐频道的标题，并在右上角提供加号图标用于添加操作。
 * 整体使用浅灰色背景、圆角，并带有灰色边框，通过点击触发 [onClick] 回调。
 *
 * 视觉构成：
 * - 最外层 [Box] 固定高度为 [ITEM_HEIGHT]（与已添加频道项保持一致），应用圆角背景和边框。
 * - 点击处理通过 [Modifier.clickable] 附加到整个 Box，使用 [MutableInteractionSource] 避免默认水波纹等效果。
 * - 右上角放置一个 12dp 的加号图标（`R.drawable.plus_tab`），作为可添加的视觉提示。
 * - 标题文本居中显示，字号 14sp，深灰色。
 *
 * @param tab 推荐频道数据项，提供标题等信息。
 * @param onClick 点击该项时的回调，通常触发添加逻辑。
 * @param modifier 应用于根容器 [Box] 的修饰符，可从外部控制布局权重等。
 */

@Composable
private fun RecommendTabItem(tab: TabItem, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val src = remember { MutableInteractionSource() }
    Box(
        modifier = modifier.height(ITEM_HEIGHT).clip(RoundedCornerShape(5.dp)).background(Color(0xFFF5F5F5))
            .border(1.dp, Color.Gray, RoundedCornerShape(5.dp))
            .clickable(src, null, onClick = onClick)
    ) {
        Box(modifier = Modifier.align(Alignment.TopEnd).padding(top = 2.dp, end = 2.dp)) {
            Image(painter = painterResource(R.drawable.plus_tab), contentDescription = "添加",
                modifier = Modifier.size(12.dp), contentScale = ContentScale.Fit)
        }
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(text = tab.title, fontSize = 14.sp, color = Color(0xFF333333))
        }
    }
}

//@Preview(showBackground = true)
//@Composable
//private fun TabManageSheetPreview() {
//    TouTiaoAndriodTheme {
//        TabManageContent(
//            myChannelTabs = listOf(
//                TabItem(id = 0, title = "推荐", isMychannel = true, isFixed = true),
//                TabItem(id = 1, title = "视频", isMychannel = true, isFixed = false),
//                TabItem(id = 2, title = "热点", isMychannel = true, isFixed = false),
//                TabItem(id = 3, title = "社会", isMychannel = true, isFixed = false),
//                TabItem(id = 4, title = "娱乐", isMychannel = true, isFixed = false),
//                TabItem(id = 5, title = "科技", isMychannel = true, isFixed = false),
//                TabItem(id = 6, title = "美食", isMychannel = true, isFixed = false),
//                TabItem(id = 7, title = "体育", isMychannel = true, isFixed = false),
//                TabItem(id = 8, title = "游戏", isMychannel = true, isFixed = false),
//                TabItem(id = 9, title = "国际", isMychannel = true, isFixed = false)
//            ),
//            recommendTabs = listOf(
//                TabItem(id = 10, title = "军事", isMychannel = false),
//                TabItem(id = 11, title = "财经", isMychannel = false),
//                TabItem(id = 12, title = "汽车", isMychannel = false),
//                TabItem(id = 13, title = "房产", isMychannel = false),
//                TabItem(id = 14, title = "健康", isMychannel = false)
//            ),
//            isEditMode = true,
//            onDismiss = {}, onConfirm = {}, onToggleEditMode = {},
//            onMoveTab = { _, _ -> }, onRemoveTab = {}, onAddTab = {}
//        )
//    }
//}
