package com.sisyphe.gaea.pojo.market.response

import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.pojo.market.entity.MarketHomeHotWordEntity
import kotlinx.serialization.Serializable

/**
 * 商城首页大家都在看（搜索热词）请求响应
 */
@Serializable
data class MarketHomeHotWordResponse(var data: MutableList<MarketHomeHotWordEntity> = mutableListOf()) : SuperResponse()
