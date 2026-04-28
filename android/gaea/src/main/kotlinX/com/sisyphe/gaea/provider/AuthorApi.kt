package com.sisyphe.gaea.provider

import com.gaea.annotation.Provider
import com.gaea.annotation.ViewModel
import com.sisyphe.gaea.pojo.author.request.AuthorArticleRequest
import com.sisyphe.gaea.pojo.author.request.AuthorGoodsRequest
import com.sisyphe.gaea.pojo.author.respons.AuthorArticleResponse
import com.sisyphe.gaea.pojo.author.respons.AuthorDetailsResponse
import com.sisyphe.gaea.pojo.author.respons.AuthorGoodsResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

@Provider
@ViewModel
interface AuthorApi {

    /**
     * 根据作者编码查询作息信息
     */
    @GET("/app-application-mall-api-v2/anonymous/author/query-author-by-code")
    fun getAuthorDetails(@Query("authorCode") authorCode: String): Call<AuthorDetailsResponse>

    /**
     * 根据作者编码查询商品信息
     */
    @POST("/app-application-mall-api-v2/anonymous/author/get-goods-pages-by-author")
    fun getAuthorGoods(@Body request: AuthorGoodsRequest): Call<AuthorGoodsResponse>

    /**
     * 根据作者编码查询商品信息(取前100排序,重复的放最后,返回前10条)
     */
    @POST("/app-application-mall-api-v2/anonymous/author/get-goods-list-by-author-code")
    fun getAuthorGoodsTwo(@Body request: AuthorGoodsRequest): Call<AuthorGoodsResponse>

    /**
     * 根据作者编码查询商品信息
     */
    @POST("/app-application-mall-api-v2/anonymous/author/query-article-by-author-code")
    fun getAuthorArticle(@Body request: AuthorArticleRequest): Call<AuthorArticleResponse>

}