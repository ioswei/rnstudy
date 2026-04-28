package com.sisyphe.gaea

import com.gaea.ext.exec.entity.SuperResponse

interface IConverter {
    suspend fun <T : SuperResponse> run(response: T?): Int
}