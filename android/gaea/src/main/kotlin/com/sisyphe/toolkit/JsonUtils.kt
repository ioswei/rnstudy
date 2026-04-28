@file:JvmName("JsonUtils")
@file:JvmMultifileClass

package com.sisyphe.toolkit

import kotlinx.serialization.json.Json

fun jsonInit(format: Boolean = true): Json {
    return Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
        isLenient = true
        useArrayPolymorphism = true
        prettyPrint = format
        allowSpecialFloatingPointValues = true
    }
}