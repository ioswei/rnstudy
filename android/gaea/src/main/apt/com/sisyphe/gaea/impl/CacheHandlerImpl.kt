package com.sisyphe.gaea.impl

import android.app.Application
import com.gaea.CacheConstant
import com.gaea.CacheEntity
import com.gaea.cache.CacheMap
import com.gaea.cache.Policy
import com.gaea.ext.exec.entity.SuperResponse
import com.sisyphe.gaea.ICacheHandler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okio.Buffer
import retrofit2.Call
import java.nio.charset.StandardCharsets

class CacheHandlerImpl(application: Application) : ICacheHandler {

    private val dao by lazy { CacheConstant.dao(application.applicationContext) }

    override suspend fun <T : SuperResponse> handle(call: Call<T>, expired: Boolean): CacheEntity? {
        return withContext(Dispatchers.Default) {
            val request = call.request()
            val url = request.url
            val path = url.encodedPath
            val requestBody = request.body
            val requestMethod = request.method
            if (CacheMap.cacheMap.containsKey(path)) {
                val policy = CacheMap.cacheMap[path] as Policy
                val maxAge = policy.maxAge * 1000

                val cacheEntity = when (requestMethod) {
                    "GET" -> {
                        getCache(url.toString().hashCode())
                    }

                    "POST" -> {
                        if (null != requestBody) {
                            val buffer = Buffer()
                            requestBody.writeTo(buffer)
                            val str = buffer.clone().readString(charset = StandardCharsets.UTF_8)
                            if (str.isNotEmpty()) {
                                getCache(str.hashCode())
                            } else {
                                getCache(url.hashCode())
                            }
                        } else {
                            null
                        }
                    }

                    else -> {
                        null
                    }
                }

                if (null != cacheEntity) {
                    if (expired) {
                        val cacheTime = cacheEntity.updateTime ?: 0L
                        if (maxAge >= System.currentTimeMillis() - cacheTime) {
                            val isRefresh = policy.isRefresh
                            if (isRefresh) {
                                val id = cacheEntity.id
                                expiredReset(id)
                            }
                            cacheEntity
                        } else {
                            null
                        }
                    } else {
                        cacheEntity
                    }
                } else {
                    null
                }
            } else {
                null
            }
        }
    }

    private fun getCache(tag: Int): CacheEntity? {
        val cacheEntityList = dao.query(tag)
        return if (cacheEntityList.isNotEmpty()) {
            cacheEntityList[0]
        } else {
            null
        }
    }

    private fun expiredReset(id: Long) {
        dao.expiredReset(id, System.currentTimeMillis())
    }

}