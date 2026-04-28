package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.gaea.annotation.WithoutThreadSchedule
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.order.response.ExpressListResponse
import com.sisyphe.gaea.pojo.request.City30YearListRequest
import com.sisyphe.gaea.pojo.response.AdConfigResponse
import com.sisyphe.gaea.pojo.response.AddressResponseX
import com.sisyphe.gaea.pojo.response.AppConfigurationResponseX
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.gaea.pojo.response.MirrorAdConfigResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/**
 * 初始化任务接口
 */
@Provider
@ViewModel
interface WorkManagerApi {

    /**
     * 初始化接口
     */
    @GET("/app-application-common-api-v2/anonymous/common/sys/config")
    @WithoutThreadSchedule
    fun init(): Call<AppConfigurationResponseX>

    /**
     * 更新设备ID
     */
    @GET("/app-application-common-api-v2/anonymous/user/cid")
    fun updateDeviceId(): Call<SuperResponse>

    /**
     * 获取所有地址信息
     */
    @GET("/app/uploadOriginal/custom/app-region.json")
    fun getAddressList(): Call<AddressResponseX>

    /**
     * 所有快递公司列表
     */
    @GET("/app-application-common-api-v2/anonymous/common/logistics/v2/query-company")
    fun getExpressList(): Call<ExpressListResponse>

    /**
     * 城市列表
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/cities")
    fun getCityListAddress(): Call<CityListResponse>

    /**
     * 城市列表(门店找书)
     */
    @GET("/app-application-content-api-v2/anonymous/mirror/station/cities-v2")
    fun getCityListAddressV2(): Call<CityListResponse>

    /**
     * 城市列表(30周年/初音)
     */
    @POST("/app-application-content-api-v2/anonymous/mirror/station/saleable-city")
    fun get30YearCityListAddress(@Body request: City30YearListRequest): Call<CityListResponse>

    /**
     * 获取开屏广告
     */
    @POST("/app-application-content-api-v2/anonymous/anniversary/findSpreadItsTail")
    fun getAdConfig(): Call<AdConfigResponse>

    /**
     * 获取逛店广告
     */
    @POST("/app-application-content-api-v2/anonymous/store/activity/findShopTourOperate")
    fun getMirrorAdConfig(): Call<MirrorAdConfigResponse>

}