package com.sisyphe.gaea.provider

import com.sisyphe.gaea.pojo.response.BannerResponseX
import com.sisyphe.gaea.pojo.response.GetNumberResponseX
import com.sisyphe.gaea.retrofit.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Call
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FocusCardViewProvider @Inject constructor() {

    @Inject
    lateinit var retrofitClient: RetrofitClient

    suspend fun getBannerList(type: BannerType): Call<BannerResponseX> {
        return withContext(Dispatchers.IO) {
            retrofitClient.focusCardViewApi.getBannerList(type.type)
        }
    }

    open class BannerType(val type: String, val description: String) {
        object TYPE_CARD : BannerType("CARD", "卡片Banner")
        object MIRROR_NORMAL_CONCEPT : BannerType("MIRROR_NORMAL_CONCEPT", "标准店Banner")
        object MIRROR_CONCEPT : BannerType("MIRROR_CONCEPT", "概念店Banner")
        object FOCUS_FOUND : BannerType("FIND", "发现页")
        object S_PAGE : BannerType("S", "S页")
    }

    suspend fun getAppMainCommentCount(refType: Int, refId: String): Call<GetNumberResponseX> {
        return withContext(Dispatchers.IO) {
            retrofitClient.focusCardViewApi.getAppMainCommentCount(refType, refId)
        }
    }
}