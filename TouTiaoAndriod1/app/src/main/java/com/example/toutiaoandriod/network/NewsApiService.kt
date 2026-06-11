package com.example.toutiaoandriod.network

import com.example.toutiaoandriod.model.Article
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApiService {
    @GET(".")
    suspend fun getNews(
        @Query("page") page: Int = 1,
        @Query("page_size") pageSize: Int = 20,
        @Query("category") category: String? = null
    ): NewsResponse

    @GET("refresh")
    suspend fun refresh(
        @Query("page_size") pageSize: Int = 20,
        @Query("category") category: String? = null
    ): NewsResponse

    @GET("load-more")
    suspend fun loadMore(
        @Query("last_id") lastId: Int,
        @Query("page_size") pageSize: Int = 20,
        @Query("category") category: String? = null
    ): NewsResponse
}

data class NewsResponse(
    val data: List<Article>
)
