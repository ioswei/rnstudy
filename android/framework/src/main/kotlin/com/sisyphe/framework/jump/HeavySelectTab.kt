package com.sisyphe.framework.jump

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

@Serializable
@Parcelize
enum class HeavySelectTab : Parcelable {
    /**
     * 重磅
     */
    Heavy,

    /**
     * 超高人气
     */
    HighPopular,

    /**
     * 独家定制
     */
    ExclusiveSpecial,

    /**
     * 新书推荐
     */
    NewBooks,

    /**
     * 即将上架
     */
    ComingSoon,

    /**
     * 高值珍藏
     */
    HeightValue
}