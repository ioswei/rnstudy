package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.request.AddressShippingAllRequest
import com.sisyphe.gaea.pojo.request.DeleteUserAddressRequest
import com.sisyphe.gaea.pojo.request.UserAddressRequest
import com.sisyphe.gaea.pojo.response.AddEditAddressResponseX
import com.sisyphe.gaea.pojo.response.AddressShippingAllResponse
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.gaea.pojo.response.UserAddressResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * 优惠券接口
 */
@Provider
@ViewModel
interface AddressApi {

    /**
     * 查询所有收货地址
     */
    @GET("/app-application-common-api-v2/address/list/all")
    fun userAddressList(): Call<UserAddressListResponseX>

    /**
     * 拉取全部的收货地址-针对于修改地址
     */
    @POST("/app-application-common-api-v2/address/shipping/all")
    fun addressShippingAll(@Body request: AddressShippingAllRequest): Call<AddressShippingAllResponse>

    /**
     * 获取收货地址
     */
    @GET("/app-application-mall-api-v2/order/query/user-address-default")
    fun userAddress(): Call<UserAddressResponse>

    /**
     * 删除用户地址
     */
    @POST("/app-application-common-api-v2/address/remove")
    fun deleteAddressList(@Body request: DeleteUserAddressRequest): Call<SuperResponse>

    /**
     * 新增地址
     */
    @POST("/app-application-common-api-v2/address/save")
    fun addSaveUserAddress(@Body request: UserAddressRequest): Call<AddEditAddressResponseX>

    /**
     * 编辑地址
     */
    @POST("/app-application-common-api-v2/address/update")
    fun addEditUserAddress(@Body request: UserAddressRequest): Call<AddEditAddressResponseX>

}