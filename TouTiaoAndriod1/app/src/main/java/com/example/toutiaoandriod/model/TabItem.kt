package com.example.toutiaoandriod.model

import java.io.Serializable

data class TabItem(
    val id: Int,
    val title: String,
    val isVisible: Boolean = true,
    val isFixed: Boolean = false,
    val category: String? = null
) : Serializable

private val allTabNames = listOf(
    "关注", "推荐", "视频", "热点", "社会", "娱乐",
    "科技", "美食", "体育", "游戏", "国际",
    "军事", "财经", "汽车", "房产", "健康",
    "情感", "旅游", "教育", "三农", "养生",
    "家居", "数码", "时尚", "彩票", "影视",
    "音乐", "历史", "星座", "宗教", "宠物"
)

private val fixedTabNames = setOf("关注","推荐")

private const val MY_CHANNEL_COUNT = 20
private const val RECOMMEND_COUNT = 11

data class TabData(
    val myChannelTabs: List<TabItem>,
    val recommendTabs: List<TabItem>
) : Serializable {
    val allTabs: List<TabItem>
        get() = myChannelTabs + recommendTabs
}

fun generateDefaultTabData(): TabData {
    val myChannel = allTabNames.take(MY_CHANNEL_COUNT).mapIndexed { index, name ->
        TabItem(
            id = index,
            title = name,
            isVisible = true,
            isFixed = name in fixedTabNames,
            category = if (name == "推荐") null else name
        )
    }
    val recommend = allTabNames.drop(MY_CHANNEL_COUNT).take(RECOMMEND_COUNT).mapIndexed { index, name ->
        TabItem(
            id = index + MY_CHANNEL_COUNT,
            title = name,
            isVisible = false,
            isFixed = false,
            category = name
        )
    }
    return TabData(myChannelTabs = myChannel, recommendTabs = recommend)
}

fun generateDefaultTabs(): List<TabItem> = generateDefaultTabData().allTabs

fun generateMyChannelTabs(): List<TabItem> = generateDefaultTabData().myChannelTabs

fun generateRecommendTabs(): List<TabItem> = generateDefaultTabData().recommendTabs
