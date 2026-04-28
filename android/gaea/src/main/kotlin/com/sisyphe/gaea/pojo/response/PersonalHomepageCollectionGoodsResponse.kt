package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 * 用户主页-好物收藏
 */
@Serializable
data class PersonalHomepageCollectionGoodsResponse(var data: PageEntity<GoodsEntity> = PageEntity()) : SuperResponse()