package com.sisyphe.search.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisyphe.search.storage.SearchAnimeHistoryDao
import com.sisyphe.search.storage.SearchChildrenHistoryDao
import com.sisyphe.search.storage.SearchHistoryBaseDao
import com.sisyphe.search.storage.SearchHistoryBaseEntity
import com.sisyphe.search.storage.SearchHistoryDao
import com.sisyphe.search.storage.SearchHistoryEntity
import com.sisyphe.search.storage.SearchStoreBookHistoryDao
import com.sisyphe.search.storage.SearchStoreBookHistoryEntity
import dagger.hilt.android.scopes.ActivityScoped
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@ActivityScoped
class SearchViewModel @Inject constructor() : ViewModel() {

    /**
     * 获取搜索历史
     */
    fun getSearchHistory(searchHistoryDao: SearchHistoryDao): MutableLiveData<MutableList<SearchHistoryEntity>> {
        return MutableLiveData<MutableList<SearchHistoryEntity>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val searchHistoryEntityList = searchHistoryDao.queryAll()
                withContext(Dispatchers.Main) {
                    it.value = searchHistoryEntityList
                }
            }
        }
    }

    /**
     * 获取搜索历史-少儿馆
     */
    fun getChildrenSearchHistory(searchChildrenHistoryDao: SearchChildrenHistoryDao): MutableLiveData<MutableList<SearchHistoryEntity>> {
        return MutableLiveData<MutableList<SearchHistoryEntity>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val searchHistoryEntityList = searchChildrenHistoryDao.queryAll()
                withContext(Dispatchers.Main) {
                    it.value = searchHistoryEntityList
                }
            }
        }
    }

    /**
     * 获取搜索历史-动漫馆
     */
    fun getAnimeSearchHistory(searchChildrenHistoryDao: SearchAnimeHistoryDao): MutableLiveData<MutableList<SearchHistoryEntity>> {
        return MutableLiveData<MutableList<SearchHistoryEntity>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val searchHistoryEntityList = searchChildrenHistoryDao.queryAll()
                withContext(Dispatchers.Main) {
                    it.value = searchHistoryEntityList
                }
            }
        }
    }

    /**
     * 获取搜索历史-通用（少儿馆、文创馆、动漫馆）
     */
    fun <T : SearchHistoryBaseEntity> getSearchHistoryCommon(searchHistoryBaseDao: SearchHistoryBaseDao<T>): MutableLiveData<MutableList<T>> {
        return MutableLiveData<MutableList<T>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val searchHistoryEntityList = searchHistoryBaseDao.queryAll()
                withContext(Dispatchers.Main) {
                    it.value = searchHistoryEntityList
                }
            }
        }
    }

    /**
     * 获取搜索历史-镜像店
     */
    fun getStoreBookSearchHistory(searchStoreBookHistoryDao: SearchStoreBookHistoryDao): MutableLiveData<MutableList<SearchStoreBookHistoryEntity>> {
        return MutableLiveData<MutableList<SearchStoreBookHistoryEntity>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val searchHistoryEntityList = searchStoreBookHistoryDao.queryAll()
                withContext(Dispatchers.Main) {
                    it.value = searchHistoryEntityList
                }
            }
        }
    }

    /**
     * 清除搜索历史
     */
    fun clearSearchHistory(searchHistoryDao: SearchHistoryDao): MutableLiveData<Boolean> {
        return MutableLiveData<Boolean>().also {
            viewModelScope.launch(Dispatchers.IO) {
                searchHistoryDao.clear()
                withContext(Dispatchers.Main) {
                    it.value = true
                }
            }
        }
    }

    /**
     * 清除搜索历史-少儿馆
     */
    fun clearChildrenSearchHistory(searchChildrenHistoryDao: SearchChildrenHistoryDao): MutableLiveData<Boolean> {
        return MutableLiveData<Boolean>().also {
            viewModelScope.launch(Dispatchers.IO) {
                searchChildrenHistoryDao.clear()
                withContext(Dispatchers.Main) {
                    it.value = true
                }
            }
        }
    }

    /**
     * 清除搜索历史-通用（少儿馆、文创馆）
     */
    fun <T : SearchHistoryBaseEntity> clearSearchHistoryCommon(searchHistoryBaseDao: SearchHistoryBaseDao<T>): MutableLiveData<Boolean> {
        return MutableLiveData<Boolean>().also {
            viewModelScope.launch(Dispatchers.IO) {
                searchHistoryBaseDao.clear()
                withContext(Dispatchers.Main) {
                    it.value = true
                }
            }
        }
    }

    /**
     * 清除搜索历史-门店找书
     */
    fun clearStoreBookSearchHistory(searchStoreBookHistoryDao: SearchStoreBookHistoryDao): MutableLiveData<Boolean> {
        return MutableLiveData<Boolean>().also {
            viewModelScope.launch(Dispatchers.IO) {
                searchStoreBookHistoryDao.clear()
                withContext(Dispatchers.Main) {
                    it.value = true
                }
            }
        }
    }
}