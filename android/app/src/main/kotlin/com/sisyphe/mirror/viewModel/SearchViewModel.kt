package com.sisyphe.mirror.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisyphe.mirror.storage.SearchGoodsHistoryDao
import com.sisyphe.mirror.storage.SearchGoodsHistoryEntity
import com.sisyphe.mirror.storage.SearchStoreHistoryDao
import com.sisyphe.mirror.storage.SearchStoreHistoryEntity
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
    fun getSearchHistory(searchHistoryDao: SearchGoodsHistoryDao): MutableLiveData<MutableList<SearchGoodsHistoryEntity>> {
        return MutableLiveData<MutableList<SearchGoodsHistoryEntity>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val searchHistoryEntityList = searchHistoryDao.queryAll()
                withContext(Dispatchers.Main) {
                    it.value = searchHistoryEntityList
                }
            }
        }
    }

    /**
     * 搜索历史置顶
     */
    fun moveHistoryToFirst(keyWord: String, searchHistoryDao: SearchGoodsHistoryDao) {
        viewModelScope.launch(Dispatchers.IO) {
            searchHistoryDao.deleteOriginInsertNew(keyWord)
        }
    }

    /**
     * 清除搜索历史
     */
    fun clearSearchHistory(searchHistoryDao: SearchGoodsHistoryDao): MutableLiveData<Boolean> {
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
     * 获取搜索历史
     */
    fun getSearchStoreHistory(searchHistoryDao: SearchStoreHistoryDao): MutableLiveData<MutableList<SearchStoreHistoryEntity>> {
        return MutableLiveData<MutableList<SearchStoreHistoryEntity>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val searchHistoryEntityList = searchHistoryDao.queryAll()
                withContext(Dispatchers.Main) {
                    it.value = searchHistoryEntityList
                }
            }
        }
    }

    /**
     * 搜索历史置顶
     */
    fun moveStoreHistoryToFirst(keyWord: String, searchHistoryDao: SearchStoreHistoryDao) {
        viewModelScope.launch(Dispatchers.IO) {
            searchHistoryDao.deleteOriginInsertNew(keyWord)
        }
    }

    /**
     * 清除搜索历史
     */
    fun clearStoreSearchHistory(searchHistoryDao: SearchStoreHistoryDao): MutableLiveData<Boolean> {
        return MutableLiveData<Boolean>().also {
            viewModelScope.launch(Dispatchers.IO) {
                searchHistoryDao.clear()
                withContext(Dispatchers.Main) {
                    it.value = true
                }
            }
        }
    }
}