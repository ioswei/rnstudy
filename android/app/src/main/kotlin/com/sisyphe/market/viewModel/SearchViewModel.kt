package com.sisyphe.market.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisyphe.market.storage.SearchTopicHistoryDao
import com.sisyphe.market.storage.SearchTopicHistoryEntity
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
    fun getSearchHistory(searchHistoryDao: SearchTopicHistoryDao): MutableLiveData<MutableList<SearchTopicHistoryEntity>> {
        return MutableLiveData<MutableList<SearchTopicHistoryEntity>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val searchHistoryEntityList = searchHistoryDao.queryAll()
                withContext(Dispatchers.Main) {
                    it.value = searchHistoryEntityList
                }
            }
        }
    }

    /**
     * 清除搜索历史
     */
    fun clearSearchHistory(searchHistoryDao: SearchTopicHistoryDao): MutableLiveData<Boolean> {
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