package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.StoreInfoEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
data class RecommendMirrorStoreListResponse(var data: PageEntity<StoreInfoEntity> = PageEntity()) : SuperResponse()