package com.sisyphe.gaea.exec

import com.gaea.ext.exec.entity.SuperResponse

@Deprecated("")
interface IConverter {
    suspend fun <T : SuperResponse> run(response: T?): Int
}