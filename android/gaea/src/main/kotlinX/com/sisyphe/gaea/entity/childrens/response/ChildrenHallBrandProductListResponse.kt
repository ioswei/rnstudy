package com.sisyphe.gaea.entity.childrens.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity

@kotlinx.serialization.Serializable
data class ChildrenHallBrandProductListResponse(var data: PageEntity<GoodsEntity> = PageEntity()) : SuperResponse()