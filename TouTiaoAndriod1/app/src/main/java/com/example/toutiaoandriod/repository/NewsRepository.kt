package com.example.toutiaoandriod.repository

import android.util.Log
import com.example.toutiaoandriod.model.Article
import com.example.toutiaoandriod.model.Resource
import com.example.toutiaoandriod.network.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class NewsRepository {
    private val apiService = RetrofitClient.newsApiService
    private val tag = "NewsRepository"

    suspend fun getNews(
        page: Int = 1,
        pageSize: Int = 20,
        category: String? = null
    ): Resource<List<Article>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.getNews(page, pageSize, category)
            Log.d(tag, "getNews success: ${response.data.size} items")
            Resource.Success(response.data)
        } catch (e: Exception) {
            Log.e(tag, "getNews error: ${e.message}")
            Resource.Error(e.message ?: "获取新闻失败", e)
        }
    }

    suspend fun refresh(
        pageSize: Int = 20,
        category: String? = null
    ): Resource<List<Article>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.refresh(pageSize, category)
            Log.d(tag, "refresh success: ${response.data.size} items")
            Resource.Success(response.data)
        } catch (e: Exception) {
            Log.e(tag, "refresh error: ${e.message}")
            Resource.Error(e.message ?: "刷新失败", e)
        }
    }

    suspend fun loadMore(
        lastId: Int,
        pageSize: Int = 20,
        category: String? = null
    ): Resource<List<Article>> = withContext(Dispatchers.IO) {
        try {
            val response = apiService.loadMore(lastId, pageSize, category)
            Log.d(tag, "loadMore success: ${response.data.size} items")
            Resource.Success(response.data)
        } catch (e: Exception) {
            Log.e(tag, "loadMore error: ${e.message}")
            Resource.Error(e.message ?: "加载更多失败", e)
        }
    }
}
