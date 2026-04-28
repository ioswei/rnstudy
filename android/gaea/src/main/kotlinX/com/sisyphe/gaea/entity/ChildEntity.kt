package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 孩子实体
 */
@Serializable
@Parcelize
data class ChildEntity(

    /**
     * 宝贝code
     */
    var babyCode: String? = null,
    /**
     * 头像
     */
    var avatar: String = "",
    /**
     * 昵称
     */
    var name: String? = "",
    /**
     * 年龄
     */
    var age: String = "",
    /**
     * 生日
     */
    var birthdayTime: String = "",
    /**
     * 性别 1:男 2:女
     */
    var sex: Int = 0,
    /**
     * 分龄文案
     */
    var copywriting: String = "",

    ) : Parcelable