package com.sisyphe.gaea.provider

import com.gaea.ext.exec.entity.SuperResponse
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
import com.sisyphe.gaea.retrofit.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProvider @Inject constructor() {

    @Inject
    lateinit var retrofitClient: RetrofitClient

    suspend fun getUserInfo(userCode: String): Call<UserExtInfoResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.userInfo(userCode)
        }
    }

    /**
     * 查询积分兑换商品详情
     */
    suspend fun queryIntegralProductDetail(request: UserIntegralProductDetailRequest): Call<UserIntegralProductDetailResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.queryIntegralProductDetail(request)
        }
    }

    /**
     * 加入购物袋
     */
    suspend fun addIntegralProduct(request: UserAddIntegralProductRequest): Call<SuperResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.addIntegralProduct(request)
        }
    }

    /**
     * 购物袋总数量
     */
    suspend fun findAllIntegralIntegralProduct(): Call<ShoppingBagCountResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.findAllIntegralIntegralProduct()
        }
    }

    /**
     * 兑换袋分页查询
     */
    suspend fun findIntegralIntegralProductPage(request: FindIntegralProductPageRequest): Call<UserIntegralShoppingBagListResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.findIntegralIntegralProductPage(request)
        }
    }

    /**
     * 兑换袋检查
     */
    suspend fun checkIntegralBagProduct(request: CheckIntegralProductPageRequest): Call<UserIntegralShoppingBagWarnListResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.checkIntegralBagProduct(request)
        }
    }

    /**
     * 设置商品数量
     */
    suspend fun exchangeIntegralProductPage(request: SetIntegralProductPageRequest): Call<SuperResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.exchangeIntegralProductPage(request)
        }
    }

    /**
     * 批量设置商品数量
     */
    suspend fun exchangeBatchIntegralProductPage(request: SetBatchIntegralProductPageRequest): Call<SuperResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.exchangeBatchIntegralProductPage(request)
        }
    }

    /**
     * 清空数据
     */
    suspend fun delAllIntegralProduct(): Call<UserIntegralProductDetailResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.delAllIntegralProduct()
        }
    }

    /**
     * 购物袋，删除指定商品
     */
    suspend fun delIntegralIntegralProduct(request: DelIntegralProductRequest): Call<UserIntegralProductDetailResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.delIntegralIntegralProduct(request)
        }
    }

    /**
     * 创建积分订单
     */
    suspend fun createConversionProduct2Integral(request: CreateIntegralOrderRequest): Call<CreateIntegralOrderResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.createConversionProduct2Integral(request)
        }
    }

    /**
     * 积分兑换记录列表
     */
    suspend fun requestIntegralRecordConversion(request: UserIntegralRecordConversionRequest): Call<UserIntegralRecordConversionResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.requestIntegralRecordConversion(request)
        }
    }

    /**
     * 账号注销撤销申请
     */
    suspend fun requestLogoutRevoke(request: LogoutAccount2RevokeRequest): Call<SuperResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.requestLogoutRevoke(request)
        }
    }

    /**
     * 账号注销申请（原因）
     */
    suspend fun requestLogoutReason(request: LogoutAccount2ReasonRequest): Call<SuperResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.requestLogoutReason(request)
        }
    }

    /**
     * 账号注销项状态
     */
    suspend fun requestLogoutItemStatus(): Call<LogoutItemStatusResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.requestLogoutItemStatus()
        }
    }

    /**
     * 账号注销状态
     */
    suspend fun requestLogoutStatus(): Call<LogoutAccountStatusResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.requestLogoutStatus()
        }
    }

    /**
     * 用户挽留页查询
     */
    suspend fun requestQueryRetain2LogoutAccount(): Call<QueryRetainResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.requestQueryRetain2LogoutAccount()
        }
    }

    suspend fun getUserIntegralList(request: IntegralListRequest): Call<IntegralListResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.userApi.getUserIntegralList(request)
        }
    }

}