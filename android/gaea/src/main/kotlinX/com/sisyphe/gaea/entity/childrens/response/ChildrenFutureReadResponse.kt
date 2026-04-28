package com.sisyphe.gaea.entity.childrens.response

import android.os.Parcelable
import com.sisyphe.gaea.entity.GoodsEntity
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 少儿馆-首页-向前阅读
 */

@Serializable
data class ChildrenFutureReadResponse(val data: ArrayList<ChildrenFutureReadData>) : SuperResponse()


/**
 * 少儿馆-首页-向前阅读数据
 */
@Serializable
@Parcelize
data class ChildrenFutureReadData(
    /**
     * 标签编码
     */
    var tagCode: String = "",
    /**
     * 标签名称
     */
    var tagName: String = "",
    /**
     * 向前阅读此分类下的商品
     */
    var goods: ArrayList<GoodsEntity> = arrayListOf()
) : Parcelable