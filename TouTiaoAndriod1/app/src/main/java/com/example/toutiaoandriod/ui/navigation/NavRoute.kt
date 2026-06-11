package com.example.toutiaoandriod.ui.navigation

import com.example.toutiaoandriod.model.NavConstants

/**
 * 应用导航路由的密封类。
 *
 * 使用 [sealed class]声明所有一级页面路由，
 * 保证路由集合的封闭性与类型安全，便于在导航框架或底部导航栏中通过 `route` 字符串进行匹配与跳转。
 * 每个 [data object] 子类代表一个顶级目的地，其 `route` 值均引用自 [NavConstants] 中定义的路由常量，
 * 集中管理，避免硬编码散落。
 *
 * 路由项说明：
 * - [Home]：首页（ROUTE_HOME）
 * - [Video]：视频页（ROUTE_VIDEO）
 * - [SEARCH]：搜索页（ROUTE_SEARCH，大写命名强调搜索功能入口）
 * - [Shopping]：任务/购物页（ROUTE_TASK，实际对应任务模块）
 * - [Mine]：个人中心（ROUTE_MINE）
 */
sealed class NavRoute(val route: String) {
    data object Home : NavRoute(NavConstants.ROUTE_HOME)
    data object Video : NavRoute(NavConstants.ROUTE_VIDEO)
    data object SEARCH : NavRoute(NavConstants.ROUTE_SEARCH)
    data object Shopping : NavRoute(NavConstants.ROUTE_TASK)
    data object Mine : NavRoute(NavConstants.ROUTE_MINE)
}
