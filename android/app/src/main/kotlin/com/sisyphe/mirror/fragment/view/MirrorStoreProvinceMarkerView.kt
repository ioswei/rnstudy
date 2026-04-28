package com.sisyphe.mirror.fragment.view

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.R
import com.sisyphe.mirror.fragment.util.overlay.RegionItem
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreProvinceMarkerBinding

/**
 * 镜像店地图省门店气泡
 *
 * MirrorStoreProvinceMarkerView
 * 不仅承接省分的显示
 * 还承接城市叠加效果的展示
 * Used in: @see [com.sisyphe.mirror.fragment.MirrorStoreIndexFragment]
 */
class MirrorStoreProvinceMarkerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutStoreProvinceMarkerBinding.inflate(LayoutInflater.from(context), this, true)


    /**
     * 聚合
     */
    fun setData(count: UInt = 0U, datas: ArrayList<RegionItem> = arrayListOf(), mapZoom: Float = 0f, resource: Drawable? = null) {
        if (0u == count) {
            binding.libMirrorLayoutStoreProvinceMarkerBubble.setImageResource(R.mipmap.lib_mirror_fragment_mirror_store_index_ic_store_bubble)
            binding.libMirrorLayoutStoreProvinceMarkerCount.visibility = View.GONE
        } else {
            binding.libMirrorLayoutStoreProvinceMarkerBubble.setImageResource(R.mipmap.lib_mirror_fragment_mirror_store_index_ic_store_bubble_without_icon)
            binding.libMirrorLayoutStoreProvinceMarkerCount.visibility = View.VISIBLE
            if (count in 1u..9u) {
                binding.libMirrorLayoutStoreProvinceMarkerCount.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            } else {
                binding.libMirrorLayoutStoreProvinceMarkerCount.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
            }
        }
        binding.libMirrorLayoutStoreProvinceMarkerCount.text = String.format("%d", count.toInt())

        if (datas.size > 0) {
            binding.libMirrorLayoutStoreProvinceMarkerName.text = String.format("%s", datas[0].getStoreInfoEntity().showName)
            binding.libMirrorLayoutStoreProvinceMarkerName.visibility = View.VISIBLE
            if (datas.size > 1) {
                binding.libMirrorLayoutStoreProvinceMarkerCountDes.text = String.format("+还有%d家", datas.size - 1)
                binding.libMirrorLayoutStoreProvinceMarkerCountDes.visibility = View.VISIBLE
                showCityThirtyYearsHead(resource)
            } else {
                binding.libMirrorLayoutStoreProvinceMarkerCountDes.visibility = View.GONE
            }

        } else {
            binding.libMirrorLayoutStoreProvinceMarkerName.visibility = View.GONE
            binding.libMirrorLayoutStoreProvinceMarkerCountDes.visibility = View.GONE
        }


        //产品要求，当地图级别小于12的并且是显示的叠加城市，不在显示图层下面名称和还有多少家
        if (mapZoom <= 12.5f && mapZoom != 0f && datas.size > 0) {
            if (binding.libMirrorLayoutStoreProvinceMarkerCountDes.visibility == View.VISIBLE) {
                binding.libMirrorLayoutStoreProvinceMarkerCountDes.visibility = View.INVISIBLE
            }
            if (binding.libMirrorLayoutStoreProvinceMarkerName.visibility == View.VISIBLE) {
                binding.libMirrorLayoutStoreProvinceMarkerName.visibility = View.INVISIBLE
            }
        }
    }


    /**
     * 设置初音未来数据，如果有头像就显示头像
     * 用于隐叠起来城市的情况
     */
    private fun showCityThirtyYearsHead(resource: Drawable? = null) {
        if (resource != null) {
            binding.libMirrorLayoutStoreProvinceMarkerThirtyYears.visibility = View.VISIBLE
            binding.libMirrorLayoutStoreProvinceMarkerThirtyYears.setImageDrawable(resource)
        }
    }


    /**
     * 设置初音未来数据，如果有头像就显示头像
     * 用于全国省份
     */
    fun setProvinceThirtyYearsHead(resource: Drawable) {
        binding.libMirrorLayoutStoreProvinceMarkerThirtyYears.setImageDrawable(resource)
        binding.libMirrorLayoutStoreProvinceMarkerThirtyYears.visibility = View.VISIBLE
    }

}