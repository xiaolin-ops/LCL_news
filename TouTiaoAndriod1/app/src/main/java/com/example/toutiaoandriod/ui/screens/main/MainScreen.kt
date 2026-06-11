package com.example.toutiaoandriod.ui.screens.main

import android.util.Log
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.toutiaoandriod.model.NavConstants
import com.example.toutiaoandriod.ui.navigation.BottomNavBar
import com.example.toutiaoandriod.ui.screens.comingsoon.ComingSoonScreen
import com.example.toutiaoandriod.ui.screens.home.HomeScreen
import com.example.toutiaoandriod.viewmodel.NavdataModel

/**
 * 应用主界面组合函数，负责承载底部导航与页面路由切换。
 *
 * 该组件使用 [Scaffold] 构建标准的主界面框架，底部放置 [BottomNavBar]，
 * 内容区域根据 [NavdataModel] 提供的当前路由 [currentRoute] 动态切换对应的页面组合函数。
 *
 * - 通过 [NavdataModel] 集中管理底部导航状态（当前路由和导航项列表）。
 * - 路由切换基于 [NavConstants] 中定义的常量字符串，与 [NavRoute] 密封类保持同步。
 * - 除主页 [HomeScreen] 外，其余四个一级页面均暂时使用占位组件 [ComingSoonScreen]。
 * - 通过 `collectAsState()` 订阅 StateFlow，确保路由变化时自动重组。
 *
 * @param viewModel 底部导航状态管理的 ViewModel，默认使用 [NavdataModel] 通过 `viewModel()` 工厂创建。
 */
@Composable
fun MainScreen(
    //使用定好的底部导航栏的数据模型
    viewModel: NavdataModel = viewModel()
) {
    val currentRoute by viewModel.currentRoute.collectAsState()
    val navItems by viewModel.navItems.collectAsState()
    Log.d("navItems","currentRoute:${currentRoute},navItems${navItems}")
    Log.d("navItems","navItems${navItems}")

//  底部导航栏

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = Color.White,
        bottomBar = {
            BottomNavBar(
                navItems = navItems,
                selectedRoute = currentRoute,
                onItemClick = { item ->
                    viewModel.navigateTo(item.route)
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentRoute) {
                NavConstants.ROUTE_HOME -> HomeScreen()
                NavConstants.ROUTE_VIDEO -> ComingSoonScreen("视频")
                NavConstants.ROUTE_SEARCH -> ComingSoonScreen("搜索")
                NavConstants.ROUTE_TASK -> ComingSoonScreen("任务")
                NavConstants.ROUTE_MINE -> ComingSoonScreen("我的")
            }
        }
    }
}
