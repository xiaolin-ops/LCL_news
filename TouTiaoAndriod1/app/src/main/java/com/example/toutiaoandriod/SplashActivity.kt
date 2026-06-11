package com.example.toutiaoandriod

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import com.example.toutiaoandriod.repository.NewsRepository
import com.example.toutiaoandriod.repository.WeatherRepository
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.delay

class SplashActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SplashScreen()
        }
    }
}

@Composable
fun SplashScreen() {
    /**
     * 启动页面
     * 加载启动页
     *
     * 调用Weather中的getWeatherAPI
     * 调用新闻的getNewsAPI
     *
     * 启动页加载一秒
     * 转向MainActivity
     * */
    val context = LocalContext.current
    val handler = CoroutineExceptionHandler { _, _ -> }

    LaunchedEffect(Unit) {
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main + handler)

        scope.async(Dispatchers.IO) {
            try {
                WeatherRepository().getWeather()
            } catch (e: Exception) {
                // 静默失败
            }
        }

        scope.async(Dispatchers.IO) {
            try {
                NewsRepository().getNews()
            } catch (e: Exception) {
                // 静默失败
            }
        }

        delay(1000)
        context.startActivity(Intent(context, MainActivity::class.java))
        (context as? ComponentActivity)?.finish()
    }

    Column(Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(R.drawable.splash),
            contentDescription = "Splash image",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
    }
}
