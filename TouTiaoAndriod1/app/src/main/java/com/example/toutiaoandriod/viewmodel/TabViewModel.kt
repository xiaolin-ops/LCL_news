package com.example.toutiaoandriod.viewmodel

import android.content.Context
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.toutiaoandriod.model.TabData
import com.example.toutiaoandriod.model.TabItem
import com.example.toutiaoandriod.model.generateDefaultTabData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.ObjectInputStream
import java.io.ObjectOutputStream

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "tab_cache")

class TabViewModel(
    private val context: Context
) : ViewModel() {

    companion object {
        private val TAB_CACHE_KEY = stringPreferencesKey("tab_cache")
    }

    private val _tabData = MutableStateFlow(generateDefaultTabData())
    val tabData: StateFlow<TabData> = _tabData.asStateFlow()

    val myChannelTabs: List<TabItem>
        get() = _tabData.value.myChannelTabs

    val recommendTabs: List<TabItem>
        get() = _tabData.value.recommendTabs

    private val _selectedTabId = MutableStateFlow(1)
    val selectedTabId: StateFlow<Int> = _selectedTabId.asStateFlow()

    private val _showManageSheet = MutableStateFlow(false)
    val showManageSheet: StateFlow<Boolean> = _showManageSheet.asStateFlow()

    private val _isEditMode = MutableStateFlow(false)
    val isEditMode: StateFlow<Boolean> = _isEditMode.asStateFlow()

    init {
        loadTabDataFromCache()
    }

    private fun loadTabDataFromCache() {
        runBlocking {
            val cached = context.dataStore.data
                .map { prefs -> prefs[TAB_CACHE_KEY] }
                .first()
            if (cached != null) {
                val tabData = deserializeTabData(cached)
                val updatedTabData = updateCategoriesToChinese(tabData)
                _tabData.value = updatedTabData
                saveTabDataToCache(updatedTabData)
            } else {
                _tabData.value = generateDefaultTabData()
            }
        }
    }

    private fun updateCategoriesToChinese(tabData: TabData): TabData {
        val updateCategory: (TabItem) -> TabItem = { tab ->
            val newCategory = if (tab.title == "推荐") null else tab.title
            tab.copy(category = newCategory)
        }
        return TabData(
            myChannelTabs = tabData.myChannelTabs.map(updateCategory),
            recommendTabs = tabData.recommendTabs.map(updateCategory)
        )
    }

    private fun saveTabDataToCache(tabData: TabData = _tabData.value) {
        val data = serializeTabData(tabData)
        runBlocking {
            context.dataStore.edit { prefs ->
                prefs[TAB_CACHE_KEY] = data
            }
        }
    }

    fun selectTab(tabId: Int) {
        _selectedTabId.value = tabId
    }

    fun openManageSheet() {
        _showManageSheet.value = true
        _isEditMode.value = false
    }

    fun closeManageSheet() {
        _showManageSheet.value = false
        _isEditMode.value = false
    }

    fun confirmAndClose() {
        saveTabDataToCache()
        _showManageSheet.value = false
        _isEditMode.value = false
    }

    fun toggleEditMode() {
        _isEditMode.value = !_isEditMode.value
    }

    fun moveTabById(tabId: Int, direction: Int) {
        val myList = myChannelTabs.toMutableList()
        val currentIndex = myList.indexOfFirst { it.id == tabId }
        if (currentIndex == -1) return

        val fixedCount = myList.count { it.isFixed }
        val newIndex = currentIndex + direction

        if (direction > 0 && newIndex < myList.size && !myList.getOrNull(newIndex)?.isFixed!!) {
            val item = myList.removeAt(currentIndex)
            myList.add(newIndex, item)
            _tabData.value = TabData(myChannelTabs = myList, recommendTabs = recommendTabs)
        } else if (direction < 0 && newIndex >= fixedCount) {
            val item = myList.removeAt(currentIndex)
            myList.add(newIndex, item)
            _tabData.value = TabData(myChannelTabs = myList, recommendTabs = recommendTabs)
        }
    }

    fun removeFromMyChannel(tabId: Int) {
        val tab = myChannelTabs.find { it.id == tabId } ?: return
        val updatedTab = tab.copy(isVisible = false)
        val updatedMyChannel = myChannelTabs.filter { it.id != tabId }
        val updatedRecommend = recommendTabs + updatedTab
        _tabData.value = TabData(myChannelTabs = updatedMyChannel, recommendTabs = updatedRecommend)
    }

    fun addToMyChannel(tabId: Int) {
        val tab = recommendTabs.find { it.id == tabId } ?: return
        val updatedTab = tab.copy(isVisible = true)
        val updatedRecommend = recommendTabs.filter { it.id != tabId }
        val updatedMyChannel = myChannelTabs + updatedTab
        _tabData.value = TabData(myChannelTabs = updatedMyChannel, recommendTabs = updatedRecommend)
    }

    private fun serializeTabData(tabData: TabData): String {
        val baos = ByteArrayOutputStream()
        ObjectOutputStream(baos).use { oos ->
            oos.writeObject(tabData)
        }
        return Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
    }

    private fun deserializeTabData(data: String): TabData {
        return try {
            val bytes = Base64.decode(data, Base64.NO_WRAP)
            ObjectInputStream(ByteArrayInputStream(bytes)).use { ois ->
                ois.readObject() as TabData
            }
        } catch (e: Exception) {
            generateDefaultTabData()
        }
    }

    class Factory(private val context: Context) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return TabViewModel(context.applicationContext) as T
        }
    }
}
