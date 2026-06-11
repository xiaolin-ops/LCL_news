package com.example.toutiaoandriod.repository

import android.util.Log
import com.example.toutiaoandriod.model.Resource
import com.example.toutiaoandriod.model.Weather
import com.example.toutiaoandriod.network.RetrofitClient
import com.example.toutiaoandriod.network.toWeather
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WeatherRepository {
    private val apiService = RetrofitClient.weatherApiService
    private val tag = "WeatherRepository"

    suspend fun getWeather(
        city: String = "430100"
    ): Resource<Weather> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getWeather(city)
            val weather = response.toWeather()
            if (weather != null) {
                Log.d(tag, "getWeather success: $weather")
                Resource.Success(weather)
            } else {
                Log.e(tag, "getWeather error: No weather data")
                Resource.Error("获取天气数据失败")
            }
        } catch (e: Exception) {
            Log.e(tag, "getWeather error: ${e.message}")
            Resource.Error(e.message ?: "获取天气失败", e)
        }
    }
}
