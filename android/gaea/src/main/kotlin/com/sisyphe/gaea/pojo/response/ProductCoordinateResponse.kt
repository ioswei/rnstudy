package com.sisyphe.gaea.pojo.response

import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ProductCoordinateResponse(var data: ProductCoordinateEntity) : SuperResponse() {

    @Serializable
    data class ProductCoordinateEntity(
        var zonesName: String = "",
        var propCode: String = "",
        var type: Int = 1,
        var canvasProportion: Int = 0,
        var pointF: Axis = Axis(),
        var floor: Int = 1,
        var frontCategoryCode: String = ""
    ) {

        @Serializable
        data class Axis(
            var x: Float = 0.0F,
            var y: Float = 0.0F
        )
    }
}