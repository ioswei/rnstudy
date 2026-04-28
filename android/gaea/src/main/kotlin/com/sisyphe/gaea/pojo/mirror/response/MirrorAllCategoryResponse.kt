package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

/**
 * 镜像店-全部分类
 */
@Serializable
class MirrorAllCategoryResponse(var data: ArrayList<GoodsClassifyEntity> = arrayListOf()) : SuperResponse()