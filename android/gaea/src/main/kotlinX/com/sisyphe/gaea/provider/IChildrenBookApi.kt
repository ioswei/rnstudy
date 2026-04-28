package com.sisyphe.gaea.provider

import com.gaea.annotation.ComposeSupport
import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.entity.childrens.ChildrenBookResponse
import com.sisyphe.gaea.entity.childrens.ChildrenProductListRequest
import com.sisyphe.gaea.entity.childrens.ChildrenProductListResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

@Provider
@ViewModel
interface IChildrenBookApi {

    @GET("/app-application-mall-api-v2/anonymous/child/v2/home")
    @ComposeSupport
    fun getChildrenBookIndex(): Call<ChildrenBookResponse>

    @POST("/app-application-mall-api-v2/anonymous/child/v2/goodsPage")
    @ComposeSupport
    fun getChildrenBookProductList(@Body request: ChildrenProductListRequest): Call<ChildrenProductListResponse>
}