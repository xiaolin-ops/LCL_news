package com.example.toutiaoandriod.network

import com.example.toutiaoandriod.model.Weather
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {
    @GET("weatherInfo")
    suspend fun getWeather(
        @Query("city") city: String = "430100",
        @Query("extensions") extensions: String = "all",
        @Query("key") key: String = "21202f4fea666131c4af5221a0f6d170"
    ): WeatherResponse
}

data class WeatherResponse(
    val forecasts: List<ForecastData>
)

data class ForecastData(
    val city: String,
    val province: String,
    val casts: List<CastData>
)

data class CastData(
    val dayweather: String,
    val daytemp: String
)

fun WeatherResponse.toWeather(): Weather? {
    val firstForecast = forecasts.firstOrNull() ?: return null
    val firstCast = firstForecast.casts.firstOrNull() ?: return null
    return Weather(
        city = firstForecast.city,
        province = firstForecast.province,
        dayweather = firstCast.dayweather,
        daytemp = firstCast.daytemp
    )
}
