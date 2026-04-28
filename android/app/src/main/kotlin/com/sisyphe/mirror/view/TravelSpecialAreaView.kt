package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorTravelSpecialAreaBinding

class TravelSpecialAreaView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorTravelSpecialAreaBinding.inflate(LayoutInflater.from(context), this)

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    fun renderSkeleton(locationItems: List<StoreShowLayoutModelEntity>, type: String) {
        val childStoreShowLayoutModelEntity = locationItems.find { it.refCode == "A1" }
        if (null != childStoreShowLayoutModelEntity) {
            binding.libMirrorFragmentStoreDetailSpecialAreaChildren.apply {
                renderSkeleton(childStoreShowLayoutModelEntity, R.mipmap.lib_mirror_travel_special_area_children)
                visibility = View.VISIBLE
            }
        } else {
            binding.libMirrorFragmentStoreDetailSpecialAreaChildren.visibility = View.GONE
        }

        val stationeryStoreShowLayoutModelEntity = locationItems.find { it.refCode == "BR" }
        if (null != stationeryStoreShowLayoutModelEntity) {
            binding.libMirrorFragmentStoreDetailSpecialAreaStationery.apply {
                renderSkeleton(stationeryStoreShowLayoutModelEntity, R.mipmap.lib_mirror_travel_special_area_stationery)
                visibility = View.VISIBLE
            }
        } else {
            binding.libMirrorFragmentStoreDetailSpecialAreaStationery.visibility = View.GONE
        }

        binding.libMirrorFragmentStoreDetailSpecialAreaTitle.setBackgroundResource(R.mipmap.lib_mirror_ic_travel_title_flag)
    }

    fun setChildData(storeCode: String, arrayList: List<GoodsEntity>) {
        binding.libMirrorFragmentStoreDetailSpecialAreaChildren.setData(storeCode, TravelSpecialAreaItem.TravelSpecialType.Type_Child, arrayList)
    }

    fun setStationeryData(storeCode: String, arrayList: List<GoodsEntity>) {
        binding.libMirrorFragmentStoreDetailSpecialAreaStationery.setData(storeCode, TravelSpecialAreaItem.TravelSpecialType.Type_Stationery, arrayList)
    }

}