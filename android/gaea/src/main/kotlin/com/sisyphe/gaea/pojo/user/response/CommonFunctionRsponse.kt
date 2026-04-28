package com.sisyphe.gaea.pojo.user.response

import android.os.Parcelable
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable


/**
 * 常用功能-查询
 */
@Serializable
@Parcelize
data class CommonFunctionRsponse(
    var data: MutableList<CommonFunction> = mutableListOf()
) : Parcelable, SuperResponse() {

    @Serializable
    @Parcelize
    data class CommonFunction(

        /**
         * 功能类型type值
         */
        var functionType: String = "",
    ) : Parcelable

}
