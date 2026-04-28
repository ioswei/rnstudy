package com.sisyphe.gaea.pojo.request

import kotlinx.serialization.Serializable

/**
 * 用户推荐
 * @param pageNum:默认为1，请求数据页，客户端第一次和刷新时为随机数（服务端是一个取模页数），后面分页为累加，无最大值不受控，请求数据的真实页码，客户端每次做累加，一直会叠加到等于后端传回的pages总页码数为止\n
 * @param pageSize:默认为12，请求页数据条数，与后端一致为每页12条
 * */
@Serializable
data class RecommendProductPagingRequest(var pageNum: Int = 1, var pageSize: Int = 12)