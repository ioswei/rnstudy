package com.sisyphe.framework.viewModel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.framework.Cache
import com.sisyphe.gaea.exec.IExecutor
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderRequest
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderResponse
import com.sisyphe.gaea.pojo.request.IntegralListRequest
import com.sisyphe.gaea.pojo.response.IntegralListResponse
import com.sisyphe.gaea.pojo.response.UserExtInfoResponse
import com.sisyphe.gaea.pojo.user.request.CheckIntegralProductPageRequest
import com.sisyphe.gaea.pojo.user.request.DelIntegralProductRequest
import com.sisyphe.gaea.pojo.user.request.FindIntegralProductPageRequest
import com.sisyphe.gaea.pojo.user.request.LogoutAccount2ReasonRequest
import com.sisyphe.gaea.pojo.user.request.LogoutAccount2RevokeRequest
import com.sisyphe.gaea.pojo.user.request.SetBatchIntegralProductPageRequest
import com.sisyphe.gaea.pojo.user.request.SetIntegralProductPageRequest
import com.sisyphe.gaea.pojo.user.request.UserAddIntegralProductRequest
import com.sisyphe.gaea.pojo.user.request.UserIntegralProductDetailRequest
import com.sisyphe.gaea.pojo.user.request.UserIntegralRecordConversionRequest
import com.sisyphe.gaea.pojo.user.response.LogoutAccountStatusResponse
import com.sisyphe.gaea.pojo.user.response.LogoutItemStatusResponse
import com.sisyphe.gaea.pojo.user.response.QueryRetainResponse
import com.sisyphe.gaea.pojo.user.response.ShoppingBagCountResponse
import com.sisyphe.gaea.pojo.user.response.UserIntegralProductDetailResponse
import com.sisyphe.gaea.pojo.user.response.UserIntegralRecordConversionResponse
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagListResponse
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagWarnListResponse
import com.sisyphe.gaea.provider.UserProvider
import kotlinx.coroutines.launch
import javax.inject.Inject

class UserViewModel @Inject constructor() : ViewModel() {

    @Inject
    lateinit var provider: UserProvider

    @Inject
    lateinit var executor: IExecutor

    /**
     * 用户扩展信息
     */
    fun getExtUserInfo(): MutableLiveData<RemoteWrapResponse<UserExtInfoResponse>> {
        return MutableLiveData<RemoteWrapResponse<UserExtInfoResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(UserExtInfoResponse.serializer(), provider.getUserInfo(Cache.userInfo?.userCode ?: ""))
                it.value = response
            }
        }
    }

    fun getUserIntegralList(request: IntegralListRequest): MutableLiveData<RemoteWrapResponse<IntegralListResponse>> {
        return MutableLiveData<RemoteWrapResponse<IntegralListResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(IntegralListResponse.serializer(), provider.getUserIntegralList(request))
                it.value = response
            }
        }
    }

    /**
     * 查询积分兑换商品详情
     */
    fun queryIntegralProductDetail(request: UserIntegralProductDetailRequest): MutableLiveData<RemoteWrapResponse<UserIntegralProductDetailResponse>> {
        return MutableLiveData<RemoteWrapResponse<UserIntegralProductDetailResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(UserIntegralProductDetailResponse.serializer(), provider.queryIntegralProductDetail(request))
                it.value = response
            }
        }
    }

    /**
     * 加入购物袋
     */
    fun addIntegralProduct(request: UserAddIntegralProductRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(SuperResponse.serializer(), provider.addIntegralProduct(request))
                it.value = response
            }
        }
    }


    /**
     * 购物袋总数量
     */
    fun findAllIntegralIntegralProduct(): MutableLiveData<RemoteWrapResponse<ShoppingBagCountResponse>> {
        return MutableLiveData<RemoteWrapResponse<ShoppingBagCountResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(ShoppingBagCountResponse.serializer(), provider.findAllIntegralIntegralProduct())
                it.value = response
            }
        }
    }


    /**
     * 购物袋分页查询
     */
    fun findIntegralIntegralProductPage(request: FindIntegralProductPageRequest): MutableLiveData<RemoteWrapResponse<UserIntegralShoppingBagListResponse>> {
        return MutableLiveData<RemoteWrapResponse<UserIntegralShoppingBagListResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(UserIntegralShoppingBagListResponse.serializer(), provider.findIntegralIntegralProductPage(request))
                it.value = response
            }
        }
    }

    /**
     * 积分袋检查
     */
    fun checkIntegralBagProduct(request: CheckIntegralProductPageRequest): MutableLiveData<RemoteWrapResponse<UserIntegralShoppingBagWarnListResponse>> {
        return MutableLiveData<RemoteWrapResponse<UserIntegralShoppingBagWarnListResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(UserIntegralShoppingBagWarnListResponse.serializer(), provider.checkIntegralBagProduct(request))
                it.value = response
            }
        }
    }


    /**
     * 设置商品数量
     */
    fun exchangeIntegralProductPage(request: SetIntegralProductPageRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(SuperResponse.serializer(), provider.exchangeIntegralProductPage(request))
                it.value = response
            }
        }
    }


    /**
     * 批量设置商品数量
     */
    fun exchangePatchIntegralProductPage(request: SetBatchIntegralProductPageRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(SuperResponse.serializer(), provider.exchangeBatchIntegralProductPage(request))
                it.value = response
            }
        }
    }

    /**
     * 清空购物袋
     */
    fun delAllIntegralProduct(): MutableLiveData<RemoteWrapResponse<UserIntegralProductDetailResponse>> {
        return MutableLiveData<RemoteWrapResponse<UserIntegralProductDetailResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(UserIntegralProductDetailResponse.serializer(), provider.delAllIntegralProduct())
                it.value = response
            }
        }
    }


    /**
     * 购物袋删除指定商品
     */
    fun delIntegralIntegralProduct(request: DelIntegralProductRequest): MutableLiveData<RemoteWrapResponse<UserIntegralProductDetailResponse>> {
        return MutableLiveData<RemoteWrapResponse<UserIntegralProductDetailResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(UserIntegralProductDetailResponse.serializer(), provider.delIntegralIntegralProduct(request))
                it.value = response
            }
        }
    }


    /**
     * 创建积分订单
     */
    fun createConversionProduct2Integral(request: CreateIntegralOrderRequest): MutableLiveData<RemoteWrapResponse<CreateIntegralOrderResponse>> {
        return MutableLiveData<RemoteWrapResponse<CreateIntegralOrderResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(CreateIntegralOrderResponse.serializer(), provider.createConversionProduct2Integral(request))
                it.value = response
            }
        }
    }


    /**
     * 积分兑换记录列表
     */
    fun requestIntegralRecordConversion(request: UserIntegralRecordConversionRequest): MutableLiveData<RemoteWrapResponse<UserIntegralRecordConversionResponse>> {
        return MutableLiveData<RemoteWrapResponse<UserIntegralRecordConversionResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(UserIntegralRecordConversionResponse.serializer(), provider.requestIntegralRecordConversion(request))
                it.value = response
            }
        }
    }

    /**
     * 账号注销撤销申请
     */
    fun requestLogoutRevoke(request: LogoutAccount2RevokeRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(SuperResponse.serializer(), provider.requestLogoutRevoke(request))
                it.value = response
            }
        }
    }

    /**
     * 账号注销申请（原因）
     */
    fun requestLogoutReason(request: LogoutAccount2ReasonRequest): MutableLiveData<RemoteWrapResponse<SuperResponse>> {
        return MutableLiveData<RemoteWrapResponse<SuperResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(SuperResponse.serializer(), provider.requestLogoutReason(request))
                it.value = response
            }
        }
    }

    /**
     * 注销账号挽留
     */
    fun requestQueryRetain2LogoutAccount(): MutableLiveData<RemoteWrapResponse<QueryRetainResponse>> {
        return MutableLiveData<RemoteWrapResponse<QueryRetainResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(QueryRetainResponse.serializer(), provider.requestQueryRetain2LogoutAccount())
                it.value = response
            }
        }
    }

    /**
     * 账号注销项状态
     */
    fun requestLogoutItemStatus(): MutableLiveData<RemoteWrapResponse<LogoutItemStatusResponse>> {
        return MutableLiveData<RemoteWrapResponse<LogoutItemStatusResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(LogoutItemStatusResponse.serializer(), provider.requestLogoutItemStatus())
                it.value = response
            }
        }
    }

    /**
     * 账号注销状态
     */
    fun requestLogoutStatus(): MutableLiveData<RemoteWrapResponse<LogoutAccountStatusResponse>> {
        return MutableLiveData<RemoteWrapResponse<LogoutAccountStatusResponse>>().also {
            viewModelScope.launch {
                val response = executor.run(LogoutAccountStatusResponse.serializer(), provider.requestLogoutStatus())
                it.value = response
            }
        }
    }

}