package com.sisyphe.user.activity

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.sisyphe.gaea.pojo.response.CouponResponseX
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CouponGiveViewModel @Inject constructor (
    private val repository: CouponRepository
) : ViewModel() {

    //记录当前被点击的索引(默认值设为0默认选中第一个，设为-1默认都不选中)
    private var _uiSelectedIndex = MutableStateFlow(-1)
    val uiSelectedIndex: StateFlow<Int> = _uiSelectedIndex.asStateFlow()

    private var _uiCouponList = MutableStateFlow(mutableListOf<CouponResponseX.ListBean>())
    val uiCouponList: StateFlow<MutableList<CouponResponseX.ListBean>> = _uiCouponList.asStateFlow()


    private var _uiShowToast = MutableStateFlow("")
    val uiShowToast: StateFlow<String> = _uiShowToast.asStateFlow()


    private var _uiShowLoading = MutableStateFlow(true)
    val uiShowLoading: StateFlow<Boolean> = _uiShowLoading.asStateFlow()

    fun initData() {
        refreshData()
    }

    fun updateSelect(index: Int) {
        _uiSelectedIndex.value = index
    }

    /**
     * 刷新数据
     */
    fun refreshData() {
        _uiShowLoading.value = true
        viewModelScope.launch {
            repository.getCouponList(true) {
                formatData(true, it)
            }
        }
    }

    /**
     * 加载更多
     */
    fun loadMoreData() {
        _uiShowLoading.value = true
        viewModelScope.launch {
            repository.getCouponList {
                formatData(false, it)
            }
        }
    }

    /**
     * 格式化数据
     */
    private fun formatData(isRefresh: Boolean, response: RemoteWrapResponse<CouponResponseX>) {
        viewModelScope.launch {
            response.response?.let {
                if (isRefresh) {
                    _uiCouponList.value.clear()
                }
                val newList = _uiCouponList.value.toMutableList() // 创建当前列表的副本
                newList.addAll(it.data.records)
                _uiCouponList.value = newList
            } ?: response.errorResponse?.let {
                _uiShowToast.value = it.errorMessage
            }
            _uiShowLoading.value = false
        }
    }

}