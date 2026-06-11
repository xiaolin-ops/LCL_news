package com.example.toutiaoandriod.ui.screens.home

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.toutiaoandriod.R
import com.example.toutiaoandriod.ui.components.NewsCard
import com.example.toutiaoandriod.ui.theme.TouTiaoAndriodTheme
import com.example.toutiaoandriod.viewmodel.NewsState
import com.example.toutiaoandriod.viewmodel.NewsViewModel
import com.example.toutiaoandriod.viewmodel.TabViewModel
import com.example.toutiaoandriod.viewmodel.WeatherState
import com.example.toutiaoandriod.viewmodel.WeatherViewModel
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import com.example.toutiaoandriod.model.TabItem
import com.example.toutiaoandriod.ui.components.TabBar

@Composable
fun HomeScreen(
    tabViewModel: TabViewModel = viewModel(
        factory = TabViewModel.Factory(LocalContext.current)
    ),
    weatherViewModel: WeatherViewModel = viewModel(
        factory = WeatherViewModel.Factory(LocalContext.current)
    ),
    newsViewModel: NewsViewModel = viewModel(
        factory = NewsViewModel.Factory()
    ),
    modifier: Modifier = Modifier
) {
    val tabData by tabViewModel.tabData.collectAsState()
    val selectedTabId by tabViewModel.selectedTabId.collectAsState()
    val showManageSheet by tabViewModel.showManageSheet.collectAsState()
    val isEditMode by tabViewModel.isEditMode.collectAsState()
    val visibleTabs = tabData.myChannelTabs
    val weatherState by weatherViewModel.weatherState.collectAsState()
    val newsState by newsViewModel.newsState.collectAsState()

    val selectedTab = visibleTabs.find { it.id == selectedTabId }
    LaunchedEffect(selectedTabId) {
        selectedTab?.let {
            newsViewModel.setCategory(it.category)
        }
    }

    val activity = androidx.compose.ui.platform.LocalContext.current as? android.app.Activity
    activity?.let {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            it.window.insetsController?.setSystemBarsAppearance(0, android.view.WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS)
        } else {
            @Suppress("DEPRECATION")
            it.window.decorView.systemUiVisibility = it.window.decorView.systemUiVisibility and android.view.View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        }
        it.window.statusBarColor = android.graphics.Color.parseColor("#FF5757")
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        TopHeader(weatherState = weatherState, newsState = newsState)
        TabBarRow(
            visibleTabs = visibleTabs,
            selectedTabId = selectedTabId,
            tabViewModel = tabViewModel
        )
        ContentArea(
            newsState = newsState,
            newsViewModel = newsViewModel,
            modifier = Modifier.weight(1f)
        )
    }

    if (showManageSheet) {
        TabManageSheet(
            myChannelTabs = tabViewModel.myChannelTabs,
            recommendTabs = tabViewModel.recommendTabs,
            isEditMode = isEditMode,
            onDismiss = { tabViewModel.closeManageSheet() },
            onConfirm = { tabViewModel.confirmAndClose() },
            onToggleEditMode = { tabViewModel.toggleEditMode() },
            onMoveTab = { tabId, direction -> tabViewModel.moveTabById(tabId, direction) },
            onRemoveTab = { tabId -> tabViewModel.removeFromMyChannel(tabId) },
            onAddTab = { tabId -> tabViewModel.addToMyChannel(tabId) }
        )
    }
}
//头部按键
@Composable
private fun TopHeader(weatherState: WeatherState, newsState: NewsState) {
    val weatherText = when (weatherState) {
        is WeatherState.Loading -> "加载中..."
        is WeatherState.Error -> "天气加载失败"
        is WeatherState.Success -> "${weatherState.weather.city} ${weatherState.weather.dayweather}"
    }
    val tempText = when (weatherState) {
        is WeatherState.Success -> "${weatherState.weather.daytemp}\u00b0"
        else -> ""
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(Color(0xFFFF5757))
            .padding(10.dp, 0.dp, 10.dp, 0.dp)
    ) {
        Spacer(modifier = Modifier.height(20.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .height(40.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.redbag),
                contentDescription = "红包",
                modifier = Modifier
                    .height(40.dp)
                    .width(40.dp))
            Spacer(Modifier.width(10.dp))
            Text(
                text = tempText,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Spacer(Modifier.width(5.dp))
            Column(Modifier.width(120.dp)) {
                Text(
                    text = weatherText,
                    fontSize = 16.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 12.sp)
                Text(
                    text = "空气质量良好",
                    fontSize = 12.sp,
                    color = Color.White,
                    fontWeight = FontWeight.Normal,
                    lineHeight = 10.sp
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            Box(
                Modifier.width(70.dp).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ){
                Image(
                    painter = painterResource(R.drawable.aic),
                    contentDescription = "ai回答",
                    Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = "AI回答",
                    fontSize = 12.sp,
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Box(
                Modifier.width(30.dp).fillMaxHeight(),
                contentAlignment = Alignment.Center
            ){
                Image(
                    painter = painterResource(R.drawable.plus),
                    contentDescription = "发布",
                    Modifier.fillMaxSize(),
                    contentScale = ContentScale.Fit
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        SearchBar(newsState = newsState)
    }
}

//搜索按键
@Composable
private fun SearchBar(newsState: NewsState) {
    val hotTitles = newsState.articles.take(2).joinToString(" | ") { it.title }

    Box(
        Modifier
            .fillMaxWidth()
            .height(40.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(Color(0xffffffff)),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(40.dp)
            ) {
                Text(
                    text = hotTitles.ifEmpty { "搜索感兴趣的内容" },
                    fontSize = 16.sp,
                    maxLines = 1,
                    color = Color.Black,
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.CenterStart)
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .align(Alignment.CenterEnd)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color.Transparent,
                                    Color(0xffffffff)
                                ),
                                startX = 0f,
                                endX = Float.POSITIVE_INFINITY
                            )
                        )
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "搜索",
                fontSize = 18.sp,
                color = Color(0xFFff5757)
            )
        }
    }
}

@Composable
private fun TabBarRow(
    visibleTabs: List<TabItem>,
    selectedTabId: Int,
    tabViewModel: TabViewModel
) {
    TabBar(
        tabs = visibleTabs,
        selectedTabId = selectedTabId,
        onTabSelected = { tab -> tabViewModel.selectTab(tab.id) },
        onManageClick = { tabViewModel.openManageSheet() },
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContentArea(
    newsState: NewsState,
    newsViewModel: NewsViewModel,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val currentNewsState by rememberUpdatedState(newsState)

    var showLoadMoreAnimation by remember { mutableStateOf(false) }
    var wasLoading by remember { mutableStateOf(false) }

    var lastSavedPosition by remember { mutableStateOf(0) }

    LaunchedEffect(newsState.scrollPosition) {
        if (newsState.scrollPosition > 0 && listState.firstVisibleItemIndex == 0 && listState.layoutInfo.totalItemsCount > 0) {
            listState.scrollToItem(newsState.scrollPosition)
        }
    }

    LaunchedEffect(newsState.isRefreshing, newsState.isInitialLoading) {
        if (!newsState.isRefreshing && !newsState.isInitialLoading && newsState.scrollPosition == 0) {
            listState.scrollToItem(0)
        }
    }

    LaunchedEffect(listState.firstVisibleItemIndex, listState.isScrollInProgress) {
        if (!listState.isScrollInProgress) {
            val currentPosition = listState.firstVisibleItemIndex
            if (currentPosition != lastSavedPosition && currentPosition > 0) {
                lastSavedPosition = currentPosition
                newsViewModel.saveScrollPosition(currentPosition)
            }
        }
    }

    LaunchedEffect(newsState.isLoadingMore) {
        if (newsState.isLoadingMore) {
            showLoadMoreAnimation = true
            wasLoading = true
        } else if (wasLoading) {
            delay(1000)
            showLoadMoreAnimation = false
            wasLoading = false
        }
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            val total = listState.layoutInfo.totalItemsCount
            lastVisible >= total - 1 && total > 0
        }.collect { shouldTrigger ->
            if (shouldTrigger &&
                !currentNewsState.isLoadingMore &&
                !currentNewsState.isRefreshing &&
                currentNewsState.hasMoreData
            ) {
                newsViewModel.loadMore()
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        when {
            newsState.isInitialLoading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Color(0xFFFF5757))
                }
            }
            newsState.errorMessage != null && newsState.articles.isEmpty() -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "加载失败: ${newsState.errorMessage}", fontSize = 16.sp, color = Color.Gray)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "点击重试",
                            fontSize = 14.sp,
                            color = Color(0xFFFF5757),
                            modifier = Modifier.clickable { newsViewModel.refresh() }
                        )
                    }
                }
            }
            newsState.isEmpty -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(text = "暂无数据", fontSize = 16.sp, color = Color.Gray)
                }
            }
            else -> {
                PullToRefreshBox(
                    isRefreshing = newsState.isRefreshing,
                    onRefresh = { newsViewModel.refresh() },
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(state = listState) {
                        items(
                            items = newsState.articles,
                            key = { article -> article.id }
                        ) { article ->
                            NewsCard(article = article, onClick = { })
                        }
                        when {
                            showLoadMoreAnimation -> {
                                item(key = "load_more_indicator") {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        horizontalArrangement = Arrangement.Center,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(20.dp),
                                            color = Color(0xFFFF5757),
                                            strokeWidth = 2.dp,
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "加载中...",
                                            fontSize = 14.sp,
                                            color = Color.Gray,
                                        )
                                    }
                                }
                            }
                            !newsState.hasMoreData -> {
                                item(key = "no_more_data") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 16.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = "没有更多数据",
                                            fontSize = 14.sp,
                                            color = Color.Gray,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
@Preview(showBackground = true)
@Composable
fun HomescreenPreview(){
    TouTiaoAndriodTheme() {
        HomeScreen()
    }
}
