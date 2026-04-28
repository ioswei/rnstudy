package com.sisyphe.framework.bean

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class PreviewEntity(val url: String = "", val tag: String = "") : Parcelable