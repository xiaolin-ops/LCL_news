package com.example.toutiaoandriod.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.toutiaoandriod.model.Article
import com.example.toutiaoandriod.model.Resource
import com.example.toutiaoandriod.repository.NewsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NewsState(
    val articles: List<Article> = emptyList(),
    val isInitialLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoadingMore: Boolean = false,
    val hasMoreData: Boolean = true,
    val errorMessage: String? = null,
    val isEmpty: Boolean = false,
    val lastId: Int = 0,
    val scrollPosition: Int = 0
)

data class CategoryNewsData(
    val articles: List<Article> = emptyList(),
    val hasMoreData: Boolean = true,
    val lastId: Int = 0,
    val scrollPosition: Int = 0
)

class NewsViewModel(
    private val repository: NewsRepository = NewsRepository()
) : ViewModel() {

    private val _newsState = MutableStateFlow(NewsState())
    val newsState: StateFlow<NewsState> = _newsState.asStateFlow()

    private var loadMoreJob: kotlinx.coroutines.Job? = null
    private var currentCategory: String? = null

    private val categoryCache = mutableMapOf<String?, CategoryNewsData>()
    private var isInitialized = false

    fun setCategory(category: String?) {
        if (!isInitialized) {
            isInitialized = true
        } else if (currentCategory == category) {
            return
        }

        currentCategory = category

        val cached = categoryCache[category]
        if (cached != null && cached.articles.isNotEmpty()) {
            val uniqueArticles = cached.articles.distinctBy { it.id }
            _newsState.value = NewsState(
                articles = uniqueArticles,
                isInitialLoading = false,
                hasMoreData = cached.hasMoreData,
                lastId = uniqueArticles.lastOrNull()?.id ?: 0,
                isEmpty = uniqueArticles.isEmpty(),
                scrollPosition = cached.scrollPosition
            )
            return
        }

        fetchNews()
    }

    fun saveScrollPosition(position: Int) {
        if (position <= 0) return
        val current = currentCategory ?: return
        val cached = categoryCache[current]
        if (cached != null) {
            categoryCache[current] = cached.copy(scrollPosition = position)
        } else {
            categoryCache[current] = CategoryNewsData(scrollPosition = position)
        }
    }

    fun getScrollPosition(): Int {
        return _newsState.value.scrollPosition
    }

    fun fetchNews(page: Int = 1, pageSize: Int = 20) {
        _newsState.update { it.copy(isInitialLoading = true, isRefreshing = false, errorMessage = null, hasMoreData = true, isEmpty = false) }
        viewModelScope.launch {
            when (val result = repository.getNews(page, pageSize, currentCategory)) {
                is Resource.Success -> {
                    val data = result.data
                    val lastArticleId = data.lastOrNull()?.id ?: 0
                    val cachedScrollPosition = categoryCache[currentCategory]?.scrollPosition ?: 0
                    _newsState.update {
                        it.copy(
                            articles = data,
                            isInitialLoading = false,
                            errorMessage = null,
                            isEmpty = data.isEmpty(),
                            hasMoreData = data.isNotEmpty(),
                            lastId = lastArticleId,
                            scrollPosition = cachedScrollPosition
                        )
                    }
                    categoryCache[currentCategory] = CategoryNewsData(
                        articles = data,
                        hasMoreData = data.isNotEmpty(),
                        lastId = lastArticleId,
                        scrollPosition = cachedScrollPosition
                    )
                }
                is Resource.Error -> {
                    _newsState.update { it.copy(isInitialLoading = false, errorMessage = result.message) }
                }
                is Resource.Loading -> { }
            }
        }
    }

    fun refresh(pageSize: Int = 20) {
        _newsState.update { it.copy(isRefreshing = true, errorMessage = null, hasMoreData = true, isEmpty = false) }
        viewModelScope.launch {
            when (val result = repository.refresh(pageSize, currentCategory)) {
                is Resource.Success -> {
                    val data = result.data
                    val lastArticleId = data.lastOrNull()?.id ?: 0
                    _newsState.update {
                        it.copy(
                            articles = data,
                            isRefreshing = false,
                            errorMessage = null,
                            isEmpty = data.isEmpty(),
                            hasMoreData = data.isNotEmpty(),
                            lastId = lastArticleId,
                            scrollPosition = 0
                        )
                    }
                    categoryCache[currentCategory] = CategoryNewsData(
                        articles = data,
                        hasMoreData = data.isNotEmpty(),
                        lastId = lastArticleId,
                        scrollPosition = 0
                    )
                }
                is Resource.Error -> {
                    _newsState.update { it.copy(isRefreshing = false, errorMessage = result.message) }
                }
                is Resource.Loading -> { }
            }
        }
    }

    fun loadMore(pageSize: Int = 20) {
        val current = _newsState.value
        if (current.articles.isEmpty() || current.isLoadingMore || !current.hasMoreData) return

        val lastId = current.lastId
        if (lastId == 0) return

        Log.d("NewsAPI", "loadMore start: lastId=$lastId, currentSize=${current.articles.size}")
        _newsState.update { it.copy(isLoadingMore = true) }

        loadMoreJob?.cancel()
        loadMoreJob = viewModelScope.launch {
            when (val result = repository.loadMore(lastId, pageSize, currentCategory)) {
                is Resource.Success -> {
                    val data = result.data
                    Log.d("NewsAPI", "loadMore received: ${data.size} items")
                    if (data.isEmpty()) {
                        _newsState.update { it.copy(isLoadingMore = false, hasMoreData = false) }
                        categoryCache[currentCategory] = categoryCache[currentCategory]?.copy(hasMoreData = false)
                            ?: CategoryNewsData(hasMoreData = false)
                        return@launch
                    }
                    val existingIds = current.articles.map { it.id }.toSet()
                    val trulyNewArticles = data.filterNot { it.id in existingIds }
                    if (trulyNewArticles.isEmpty()) {
                        _newsState.update { it.copy(isLoadingMore = false, hasMoreData = false) }
                        return@launch
                    }
                    val combined = (current.articles + trulyNewArticles).distinctBy { it.id }
                    val newLastId = combined.lastOrNull()?.id ?: lastId
                    _newsState.update {
                        it.copy(
                            articles = combined,
                            isLoadingMore = false,
                            hasMoreData = true,
                            lastId = newLastId
                        )
                    }
                    categoryCache[currentCategory] = CategoryNewsData(
                        articles = combined,
                        hasMoreData = true,
                        lastId = newLastId,
                        scrollPosition = current.scrollPosition
                    )
                    Log.d("NewsAPI", "loadMore complete: total size=${combined.size}")
                }
                is Resource.Error -> {
                    Log.e("NewsAPI", "loadMore failed: ${result.message}")
                    _newsState.update { it.copy(isLoadingMore = false, errorMessage = result.message) }
                }
                is Resource.Loading -> { }
            }
        }
    }

    class Factory(private val repository: NewsRepository? = null) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NewsViewModel(repository ?: NewsRepository()) as T
        }
    }
}
