package com.sisyphe.gaea.entity

import kotlinx.serialization.Serializable

@Serializable
data class CheckVersionRequest(var versionNo: String, var platform: Int)