package com.sisyphe.mobile.activity.shop_around.data

import kotlinx.serialization.Serializable

@Serializable
data class UserAutographRequest(val name: String, val imageResId: Int)