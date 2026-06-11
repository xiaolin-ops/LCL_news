package com.example.toutiaoandriod.model
// 底部导航栏元素数据类
/**
 *  底部导航栏元素数据类
 *  route       String  路径
 *  title       String  名称
 *  iconResId   int     图标资源 ID
 * */
data class NavItem(
    val route: String,
    val title: String,
    val iconResId: Int
)

object NavConstants {
    const val ROUTE_HOME = "home"
    const val ROUTE_VIDEO = "video"
    const val ROUTE_SEARCH = "Search"
    const val ROUTE_TASK = "Task"
    const val ROUTE_MINE = "mine"
}
