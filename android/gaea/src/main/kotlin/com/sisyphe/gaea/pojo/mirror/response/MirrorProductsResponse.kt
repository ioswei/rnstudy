package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

@Serializable
class MirrorProductsResponse(var data: PageEntity<GoodsEntity> = PageEntity()) : SuperResponse()