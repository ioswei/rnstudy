package com.sisyphe.gaea.pojo.response

import com.sisyphe.gaea.entity.AreaEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class AddressResponseX(var data: MutableList<AreaEntity>? = null) : SuperResponse() {

    @Serializable
    data class DataBean(
        var id: String? = null,
        var code: String? = null,
        var name: String? = null,
        var parent: String? = null,
        var isSelect: Boolean? = false,
        var child: MutableList<ChildBeanX>? = null
    ) {

        @Serializable
        data class ChildBeanX(
            var id: String? = null,
            var code: String? = null,
            var name: String? = null,
            var parent: String? = null,
            var isSelect: Boolean? = false,
            var child: MutableList<ChildBean>? = null
        ) {

            @Serializable
            data class ChildBean(
                var id: String? = null,
                var code: String? = null,
                var name: String? = null,
                var parent: String? = null,
//                    var child: Any? = null,
                var isSelect: Boolean? = false,
            )
        }
    }
}