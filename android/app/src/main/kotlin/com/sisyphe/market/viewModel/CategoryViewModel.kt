package com.sisyphe.market.viewModel

import android.content.Context
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisyphe.framework.workmanager.storage.ListCategoryConstant
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.framework.workmanager.storage.MarketCategoryConstant
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

class CategoryViewModel @Inject constructor(@ApplicationContext private val context: Context) : ViewModel() {

    private val dao by lazy { MarketCategoryConstant.dao(context) }

    private val listCategoryDao by lazy { ListCategoryConstant.dao(context) }

    /**
     * 查询分类（所有分类）
     */
    fun queryMarketCategoryListWithAll(): MutableLiveData<MutableList<MarketCategoryBean>> {
        return MutableLiveData<MutableList<MarketCategoryBean>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val categories = dao.queryAll()
                withContext(Dispatchers.Main) {
                    it.value = categories
                }
            }
        }
    }


    /**
     * 查询分类
     * @param parentCode 父级 Code
     */
    fun queryMarketCategoryListWithParent(parentCode: String = ""): MutableLiveData<MutableList<MarketCategoryBean>> {
        return MutableLiveData<MutableList<MarketCategoryBean>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val categories = dao.queryWithParent(parentCode)
                withContext(Dispatchers.Main) {
                    it.value = categories
                }
            }
        }
    }

    /**
     * 查询分类
     * @param level 层级
     */
    fun queryMarketCategoryListWithLevel(level: String = "-1"): MutableLiveData<MutableList<MarketCategoryBean>> {
        return MutableLiveData<MutableList<MarketCategoryBean>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val categories = dao.queryWithLevel(level)
                withContext(Dispatchers.Main) {
                    it.value = categories
                }
            }
        }
    }

    /**
     * 榜单分类列表查询分类
     * @param parentCode 父级 Code
     */
    fun queryListCategoryListWithParent(parentCode: String = ""): MutableLiveData<MutableList<MarketCategoryBean>> {
        return MutableLiveData<MutableList<MarketCategoryBean>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val categories = listCategoryDao.queryWithParent(parentCode)
                withContext(Dispatchers.Main) {
                    it.value = categories
                }
            }
        }
    }

    /**
     * 榜单分类列表查询分类
     * @param level 层级
     */
    fun queryListCategoryListWithLevel(level: String = "-1"): MutableLiveData<MutableList<MarketCategoryBean>> {
        return MutableLiveData<MutableList<MarketCategoryBean>>().also {
            viewModelScope.launch(Dispatchers.IO) {
                val categories = listCategoryDao.queryWithLevel(level)
                withContext(Dispatchers.Main) {
                    it.value = categories
                }
            }
        }
    }

}