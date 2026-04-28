package com.sisyphe.mobile.activity.repository

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class LocationEntity(
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long
) : Parcelable