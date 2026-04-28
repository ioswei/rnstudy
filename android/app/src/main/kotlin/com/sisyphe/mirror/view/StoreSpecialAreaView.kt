package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorStoreDetailSpecialAreaBinding

/**
 * 特色专区
 */
class StoreSpecialAreaView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorStoreDetailSpecialAreaBinding.inflate(LayoutInflater.from(context), this)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    fun renderSkeleton(locationItems: List<StoreShowLayoutModelEntity>) {
        val childStoreShowLayoutModelEntity = locationItems.find { it.refCode == "A1" }
        if (null != childStoreShowLayoutModelEntity) {
            binding.libMirrorFragmentStoreDetailSpecialAreaChildren.apply {
                renderSkeleton(childStoreShowLayoutModelEntity, R.mipmap.lib_mirror_store_special_area_children)
                visibility = View.VISIBLE
            }
        } else {
            binding.libMirrorFragmentStoreDetailSpecialAreaChildren.visibility = View.GONE
        }

        val stationeryStoreShowLayoutModelEntity = locationItems.find { it.refCode == "BR" }
        if (null != stationeryStoreShowLayoutModelEntity) {
            binding.libMirrorFragmentStoreDetailSpecialAreaStationery.apply {
                renderSkeleton(stationeryStoreShowLayoutModelEntity, R.mipmap.lib_mirror_store_special_area_stationery)
                visibility = View.VISIBLE
            }
        } else {
            binding.libMirrorFragmentStoreDetailSpecialAreaStationery.visibility = View.GONE
        }
        binding.libMirrorFragmentStoreDetailSpecialAreaTitle.setLeftDrawable(R.drawable.lib_mirror_ic_store_title_left_wing_green)
        binding.libMirrorFragmentStoreDetailSpecialAreaTitle.setRightDrawable(R.drawable.lib_mirror_ic_store_title_right_wing_green)
    }

    fun setChildData(storeCode: String, arrayList: List<GoodsEntity>) {
        binding.libMirrorFragmentStoreDetailSpecialAreaChildren.setData(storeCode, StoreSpecialAreaItem.StoreSpecialType.Type_Child, arrayList)
    }

    fun setStationeryData(storeCode: String, arrayList: List<GoodsEntity>) {
        binding.libMirrorFragmentStoreDetailSpecialAreaStationery.setData(storeCode, StoreSpecialAreaItem.StoreSpecialType.Type_Stationery, arrayList)
    }

}