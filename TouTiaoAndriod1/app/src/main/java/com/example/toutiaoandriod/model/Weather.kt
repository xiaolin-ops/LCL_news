package com.example.toutiaoandriod.model

import com.google.gson.annotations.SerializedName

/**
 * 天气领域模型数据类。
 *
 * 用于表示单个城市当天的基本天气信息，从高德天气 API 返回的数据中解析而来。
 * 所有字段均使用 [@SerializedName] 注解，以匹配 JSON 响应中的字段名，
 * 即使字段名完全相同也保留注解，便于后续可能的字段名变更或混淆保护。
 *
 * @property city 城市名称，
 * @property province 所属省份
 * @property dayweather 白天天气现象描述
 * @property daytemp 白天温度（。
 */
data class Weather(
    @SerializedName("city")
    val city: String = "",

    @SerializedName("province")
    val province: String = "",

    @SerializedName("dayweather")
    val dayweather: String = "",

    @SerializedName("daytemp")
    val daytemp: String = ""
)