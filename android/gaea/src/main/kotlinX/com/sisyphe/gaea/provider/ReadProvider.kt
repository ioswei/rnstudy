package com.sisyphe.gaea.provider

import com.sisyphe.gaea.pojo.request.ArticleFabulousListRequest
import com.sisyphe.gaea.pojo.response.FabulousArticleListResponse
import com.sisyphe.gaea.retrofit.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ReadProvider @Inject constructor() {

    @Inject
    lateinit var retrofitClient: RetrofitClient

    /**
     * 主客态-文章点赞列表
     */
    suspend fun getFabulousArticle(params: ArticleFabulousListRequest): Call<FabulousArticleListResponse> {
        return withContext(Dispatchers.IO) {
            retrofitClient.readApi.getFabulousArticle(params)
        }
    }
}