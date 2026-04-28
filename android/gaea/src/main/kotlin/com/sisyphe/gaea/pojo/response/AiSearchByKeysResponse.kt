package com.sisyphe.gaea.pojo.response

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.mirror.request.AiSearchProductResponse.AiSearchProductEntity

/**
 * CouponResponse
 *
 * @author : Snow
 * @date : 2019-11-11 11:28
 */
data class AiSearchByKeysResponse(val data: AiSearchByKeysResult) : SuperResponse() {

    data class AiSearchByKeysResult(
        /**
         * 搜索结果
         */
        var searchResult: SnapshotStateList<AiSearchProductEntity> = mutableStateListOf(),
        /**
         * 推荐结果
         */
        var recommendResult: SnapshotStateList<AiSearchProductEntity> = mutableStateListOf(),

        /**
         * 是否已经请求了数据
         */
        val isRequestData: MutableState<Boolean> = mutableStateOf(false)
    )


}