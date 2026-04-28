package com.sisyphe.gaea.exec

import com.gaea.CacheEntity
import com.gaea.ext.exec.entity.SuperResponse
import retrofit2.Call

/**
 * 缓存处理器
 */
@Deprecated("")
interface ICacheHandler {
    /**
     * 获取当前请求是否存在有效缓存
     * 有效缓存判断策略 （是否存在缓存 -> 缓存类型 -> 缓存是否过期）
     *
     * @param call 请求句柄
     * @param expired 是否关注过期
     *
     * @return 有效缓存
     */
    suspend fun <T : SuperResponse> handle(call: Call<T>, expired: Boolean = true): CacheEntity?
}