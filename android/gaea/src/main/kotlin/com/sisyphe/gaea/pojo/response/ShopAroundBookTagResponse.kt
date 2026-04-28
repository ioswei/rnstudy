package com.sisyphe.gaea.pojo.response

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.serialization.Serializable

@Serializable
data class ShopAroundBookTagResponse(var data: ArrayList<ShopAroundBookTagItem>) : SuperResponse() {

    @Serializable
    data class ShopAroundBookTagItem(
        var code: String = "",
        var children: ArrayList<ShopAroundBookChildrenItem>?=null,
        var checked: Boolean = false,
        var title: String = "",
        //0可不选
        var minSelectionCount: Int = 0,
        var maxSelectionCount: Int = 0
    ) {

        @Serializable
        data class ShopAroundBookChildrenItem(
            var code: String = "",
            var checked: Boolean = false,
            var title: String = "",
            //0可不选
            var minSelectionCount: Int = 0,
            var maxSelectionCount: Int = 0,
            var children: ArrayList<ShopAroundBookChildrenItem>?=null,
        )
    }

    data class LocalShopAroundBookTagItem(
        var code: String = "",
        val children: SnapshotStateList<LocalShopAroundBookChildrenItem> = mutableStateListOf(),
        var checked: MutableState<Boolean> = mutableStateOf(false),
        var title: MutableState<String> = mutableStateOf(""),
        //0可不选
        var minSelectionCount: Int = 0,
        var maxSelectionCount: Int = 0
    ) {

        data class LocalShopAroundBookChildrenItem(
            var code: String = "",
            var checked: MutableState<Boolean> = mutableStateOf(false),
            var title: MutableState<String> = mutableStateOf(""),
            //0可不选
            var minSelectionCount: Int = 0,
            var maxSelectionCount: Int = 0,
            val children: SnapshotStateList<LocalShopAroundBookChildrenItem> = mutableStateListOf(),
        )
    }


}