package com.example.toutiaoandriod.viewmodel

import androidx.lifecycle.ViewModel
import com.example.toutiaoandriod.model.NavItem
import com.example.toutiaoandriod.model.NavConstants
import com.example.toutiaoandriod.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
/**
 * 底部导航状态管理 ViewModel。
 *
 * 负责维护当前选中的底部导航路由以及底部导航项列表，
 * 供主界面（如 HomeScreen）订阅和更新导航状态。
 *
 * 核心职责：
 * - 持有当前路由 [_currentRoute] 与导航项列表 [_navItems] 两个状态。
 * - 通过 [currentRoute] 和 [navItems] 对外暴露只读的 StateFlow。
 * - 提供 [navigateTo] 方法供 UI 层调用，以切换当前路由。
 */
class NavdataModel : ViewModel() {

    private val _currentRoute = MutableStateFlow(NavConstants.ROUTE_HOME)
    val currentRoute: StateFlow<String> = _currentRoute.asStateFlow()

    /**
     * 底部导航项列表。
     *
     * 默认包含五个一级页面入口，顺序与底部导航栏展示顺序一致：
     * 1. 主页 (ROUTE_HOME)
     * 2. 视频 (ROUTE_VIDEO)
     * 3. 搜索 (ROUTE_SEARCH)
     * 4. 任务 (ROUTE_TASK)
     * 5. 我的 (ROUTE_MINE)
     *
     * 每个 [NavItem] 包含路由标识、标题文本和对应图标资源 ID。
     */
    private val _navItems = MutableStateFlow(
//        定义默认的路径 首次进入后直接跳转到主页 页面
        listOf(
            // 底部导航栏 各个元素顺序
            NavItem(NavConstants.ROUTE_HOME, "主页", R.drawable.home),
            NavItem(NavConstants.ROUTE_VIDEO, "视频", R.drawable.video),
            NavItem(NavConstants.ROUTE_SEARCH, "搜索", R.drawable.search),
            NavItem(NavConstants.ROUTE_TASK, "任务", R.drawable.task),
            NavItem(NavConstants.ROUTE_MINE, "我的", R.drawable.mine)
        )
    )

    /**
     * 对外暴露的只读导航项列表状态。
     *
     * UI 层（如 [BottomNavBar]）通过收集此属性渲染底部导航项，
     * 并利用 [currentRoute] 确定当前高亮项。
     */
    val navItems: StateFlow<List<NavItem>> = _navItems.asStateFlow()

    /**
     * 切换到指定路由。
     *
     * 通常在底部导航栏点击时调用，更新 [_currentRoute] 的值，
     * 进而触发 UI 重组以切换显示的页面内容。
     *
     * @param route 目标路由字符串，应取自 [NavConstants] 或 [NavRoute] 中定义的常量。
     */
    fun navigateTo(route: String) {
        _currentRoute.value = route
    }
}
