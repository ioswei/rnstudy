package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
data class DiscountComboEntity(var comboCode: String = "", var comboName: String = "", var totalDiscountAmount: Double = 0.0) : Parcelable