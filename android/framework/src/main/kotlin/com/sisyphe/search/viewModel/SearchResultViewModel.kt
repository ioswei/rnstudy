package com.sisyphe.search.viewModel

import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.sisyphe.gaea.exec.IExecutor
import com.sisyphe.gaea.provider.UserProvider
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SearchResultViewModel @Inject constructor() : ViewModel() {

    @Inject
    lateinit var providerUser: UserProvider

    @Inject
    lateinit var executor: IExecutor

    //0 默认都没选中（也表示是默认都选中）1 表示图书 2 文创 3 都选
    var isChooseType = mutableIntStateOf(0)

    // 排序类型 0默认 1价格正序 2价格倒序 3销量
    var mSearchChooseFilterType = mutableIntStateOf(0)

    //仅看有货
    var mIsChooseAvailable = mutableStateOf(true)

    //购物车数量
    var nowShoppingCardCount = mutableIntStateOf(0)

    //动画执行数量
    var nowShoppingAnimCount = mutableIntStateOf(0)

    /**
     * 重置筛选条件
     */
    fun resetSearchCondition() {
        mSearchChooseFilterType.intValue = 0
        mIsChooseAvailable.value = true
        isChooseType.intValue = 0
    }

    fun cleanCacheData() {
        nowShoppingCardCount.intValue = 0
        nowShoppingAnimCount.intValue = 0
    }

    /**
     * Fragment 搜索关键字
     */
    private val fragmentSearchKeyWord: MutableLiveData<String> = MutableLiveData()

    fun setSearchKeyWord(keyWord: String) {
        this.fragmentSearchKeyWord.postValue(keyWord.trim())
    }

    fun getSearchKeyWord(): MutableLiveData<String> {
        return fragmentSearchKeyWord
    }

}