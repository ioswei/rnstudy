package com.sisyphe.framework.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.sisyphe.gaea.exec.IExecutor
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.sisyphe.gaea.pojo.response.BannerResponseX
import com.sisyphe.gaea.provider.FocusCardViewProvider
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * 年度榜单活动
 */
@Singleton
class TopActivityViewModel @Inject constructor() : ViewModel() {

    @Inject
    lateinit var provider: FocusCardViewProvider

    @Inject
    lateinit var executor: IExecutor

    fun getBannerList(type: FocusCardViewProvider.BannerType): MutableLiveData<RemoteWrapResponse<BannerResponseX>> {
        return MutableLiveData<RemoteWrapResponse<BannerResponseX>>().also {
            viewModelScope.launch {
                val response = executor.run(BannerResponseX.serializer(), provider.getBannerList(type))
                it.value = response
            }
        }
    }

}