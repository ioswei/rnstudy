package com.sisyphe.gaea.pojo.mirror.response

import com.sisyphe.gaea.entity.StoreInfoEntity
import com.gaea.ext.exec.entity.SuperResponse
import com.gaea.ext.response.PageEntity
import kotlinx.serialization.Serializable

/**
 *Created by chm
 *on 2021/3/18
 */
@Serializable
class MirrorSearchResponse(var data: PageEntity<StoreInfoEntity> = PageEntity()) : SuperResponse()