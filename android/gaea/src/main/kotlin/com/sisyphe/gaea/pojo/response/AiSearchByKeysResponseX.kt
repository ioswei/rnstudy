package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity
import kotlinx.serialization.Serializable

/**
 * CouponResponse
 *
 * @author : Snow
 * @date : 2019-11-11 11:28
 */
@Serializable
data class AiSearchByKeysResponseX(val data: AiSearchByKeysResult = AiSearchByKeysResult()) : SuperResponse() {

    @Serializable
    data class AiSearchByKeysResult(

        val searchResult: List<AiSearchProductEntity> = arrayListOf(),
        val recommendResult: List<AiSearchProductEntity> = arrayListOf(),
    )

}