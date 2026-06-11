package com.example.toutiaoandriod.ui.components

import android.text.Layout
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.VerticalAlignmentLine
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.toutiaoandriod.model.Article
import com.example.toutiaoandriod.ui.screens.home.HomeScreen
import com.example.toutiaoandriod.ui.theme.TouTiaoAndriodTheme

/**
 * 新闻卡片入口组件。
 *
 * 根据 [article] 的图片数量 [imageCount] 自动选择对应的卡片布局：
 * - 0 张图片：[NewsCardNoImage]（纯标题 + 来源信息）
 * - 1 张图片：[NewsCardOneImage]（左侧标题与来源，右侧单图）
 * - 3 张及以上：[NewsCardThreeImages]（标题 + 下方三图横向排列）
 *
 * 该设计实现了同一数据模型下的多态布局，保持列表视觉多样性，同时避免使用复杂的分支判断内联在同一个组件中。
 *
 * @param article 文章数据模型，需提供标题、图片列表、来源、发布时间、评论数以及图片数量（imageCount）。
 * @param onClick 点击卡片的回调，通常用于跳转文章详情页。
 * @param modifier 应用于根容器的修饰符，外部可控制布局间距、背景等。
 */
@Composable
fun NewsCard(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (article.imageCount) {
        0 -> NewsCardNoImage(article = article, onClick = onClick, modifier = modifier)
        1 -> NewsCardOneImage(article = article, onClick = onClick, modifier = modifier)
        else -> NewsCardThreeImages(article = article, onClick = onClick, modifier = modifier)
    }
}

/**
 * 无图新闻卡片布局。
 *
 * 垂直布局，上方为大标题（最多 3 行，超出省略），下方为来源、发布时间与评论数的单行灰色信息。
 * 整体左右各留白 10dp，上下内边距 5dp，卡片整体可点击。
 *
 * 视觉特点：纯文字，无分割线（底部注释掉的分割线可取消注释以恢复视觉分隔）。
 *
 * @param article 文章数据，展示标题、来源、发布时间与评论数。
 * @param onClick 卡片点击回调。
 * @param modifier 外部修饰符。
 */
@Composable
private fun NewsCardNoImage(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 5.dp)
            .clickable(onClick = onClick)
    ) {
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = article.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 20.sp
        )
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = article.source,
                fontSize = 12.sp,
                color = Color(0xFF999999),
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text ="${article.publishedAt}发布" ,
                fontSize = 12.sp,
                color = Color(0xFF999999),
                lineHeight = 16.sp
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${article.viewCount}评论",
                fontSize = 12.sp,
                color = Color(0xFF999999),
                lineHeight = 16.sp
            )
        }
//        Spacer(modifier = Modifier.height(5.dp))
//        Box(
//            modifier = Modifier
//                .fillMaxWidth()
//                .height(1.dp)
//                .background(Color(0xFFF0F0F0))
//        )
    }
}

/**
 * 单图新闻卡片布局。
 *
 * 水平排列：左侧为标题与来源信息（垂直分布，占据剩余空间），右侧显示 120dp × 90dp 的图片。
 * 卡片整体高度 125dp，左右留白 10dp，底部带一条浅灰色分割线。
 *
 * @param article 文章数据，图片列表需至少包含一项。
 * @param onClick 卡片点击回调。
 * @param modifier 外部修饰符。
 */
@Composable
private fun NewsCardOneImage(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(125.dp)
            .padding(horizontal = 10.dp)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .height(90.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier=Modifier.height(10.dp))
            Text(
                text = article.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1A1A1A),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )
            Spacer(modifier=Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = article.source,
                    fontSize = 12.sp,
                    color = Color(0xFF999999),
                    lineHeight = 14.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text ="${article.publishedAt}发布" ,
                    fontSize = 12.sp,
                    color = Color(0xFF999999),
                    lineHeight = 14.sp
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${article.viewCount}评论",
                    fontSize = 12.sp,
                    color = Color(0xFF999999),
                    lineHeight = 14.sp
                )
            }
        }
        Spacer(modifier = Modifier.width(12.dp))
        AsyncImage(
            model = article.images[0],
            contentDescription = null,
            modifier = Modifier
                .size(width = 120.dp, height = 90.dp),
            contentScale = ContentScale.Crop
        )
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .height(1.dp)
            .background(Color(0xFFF0F0F0))
    )
}

/**
 * 三图新闻卡片布局。
 *
 * 垂直排列：顶部标题（最多 2 行），中间一排三张图片（等比宽度，高度固定 90dp），底部信息行。
 * 整体左右留白 10dp，底部附有一条浅灰色分割线。
 *
 * 图片展示逻辑：始终取 [article.images] 的前三张，通过 [Row] 水平均分宽度。
 *
 * @param article 文章数据，需至少包含 3 张图片。
 * @param onClick 卡片点击回调。
 * @param modifier 外部修饰符。
 */
@Composable
private fun NewsCardThreeImages(
    article: Article,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp)
            .clickable(onClick = onClick)
    ) {
        Spacer(Modifier.height(10.dp))
        Text(
            text = article.title,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1A1A1A),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            lineHeight = 20.sp
        )
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            article.images.take(3).forEach { imageUrl ->
                AsyncImage(
                    model = imageUrl,
                    contentDescription = null,
                    modifier = Modifier
                        .weight(1f)
                        .height(90.dp),
                    contentScale = ContentScale.Crop
                )
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = article.source,
                fontSize = 12.sp,
                color = Color(0xFF999999)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text ="${article.publishedAt}发布" ,
                fontSize = 12.sp,
                color = Color(0xFF999999)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "${article.viewCount}评论",
                fontSize = 12.sp,
                color = Color(0xFF999999)
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFFF0F0F0))
        )
    }
}
//@Composable
//private fun ContentArea(modifier: Modifier = Modifier) {
//    val sampleArticles = listOf(
//        Article(1, "习近平会见德国总理朔尔茨", "人民日报", 3420, "10分钟前", emptyList()),
//        Article(2, "苹果发布新一代iPhone，性能大幅提升，售价保持不变", "科技日报", 8921, "25分钟前", listOf("https://picsum.photos/seed/iphone/400/300")),
//        Article(3, "中国乒乓球队在世乒赛上包揽全部金牌，展现强大实力", "体育频道", 15632, "1小时前", listOf("https://picsum.photos/seed/pingpong1/400/300", "https://picsum.photos/seed/pingpong2/400/300", "https://picsum.photos/seed/pingpong3/400/300")),
//        Article(4, "科学家发现新物种：深海中出现罕见蓝色水母", "自然探索", 2108, "2小时前", listOf("https://picsum.photos/seed/jellyfish1/400/300")),
//        Article(5, "全国多地迎来强降雨天气，防汛部门启动应急响应", "社会新闻", 5670, "3小时前", emptyList()),
//        Article(6, "618购物节即将来临，各大电商平台推出巨额优惠", "财经周刊", 12045, "4小时前", listOf("https://picsum.photos/seed/shopping1/400/300", "https://picsum.photos/seed/shopping2/400/300", "https://picsum.photos/seed/shopping3/400/300")),
//        Article(7, "国际油价持续下跌，国内油价迎来年内最大降幅", "能源资讯", 4321, "5小时前", listOf("https://picsum.photos/seed/oil/400/300")),
//        Article(8, "端午节假期预计发送旅客超1亿人次", "交通出行", 3200, "6小时前", emptyList()),
//        Article(9, "国内旅游市场持续升温，热门景区一票难求", "旅游资讯", 9876, "7小时前", listOf("https://picsum.photos/seed/travel1/400/300", "https://picsum.photos/seed/travel2/400/300", "https://picsum.photos/seed/travel3/400/300")),
//        Article(10, "教育部发布新规：中小学课外培训时间受限", "教育观察", 15890, "8小时前", listOf("https://picsum.photos/seed/edu/400/300")),
//        Article(11, "新冠疫苗接种工作有序推进，覆盖人群持续扩大", "健康中国", 7650, "9小时前", emptyList()),
//        Article(12, "全球气候变暖加剧，北极冰盖融化速度创纪录", "环境时报", 5430, "10小时前", listOf("https://picsum.photos/seed/climate1/400/300", "https://picsum.photos/seed/climate2/400/300", "https://picsum.photos/seed/climate3/400/300"))
//    )
//
//    LazyColumn(modifier = modifier) {
//        items(sampleArticles, key = { it.id }) { article ->
//            NewsCard(article = article, onClick = { })
//        }
//    }
//}
//@Preview(showBackground = true)
//@Composable
//fun ContentAreaPreview(){
//    TouTiaoAndriodTheme() {
//        ContentArea()
//    }
//}
