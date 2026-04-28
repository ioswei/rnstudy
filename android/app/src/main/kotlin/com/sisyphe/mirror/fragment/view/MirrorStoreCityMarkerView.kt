package com.sisyphe.mirror.fragment.view

import android.content.Context
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreCityMarkerBinding

/**
 * 镜像店地图城市门店气泡
 *
 * Used in: @see [com.sisyphe.mirror.fragment.MirrorStoreIndexFragment]
 */
class MirrorStoreCityMarkerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutStoreCityMarkerBinding.inflate(LayoutInflater.from(context), this, true)

    fun setData(storeInfoEntity: StoreInfoEntity, mapZoom: Float, drawable: Drawable? = null) {
        binding.libMirrorLayoutStoreCityMarkerStoreName.text = String.format("%s", storeInfoEntity.showName)
        if (storeInfoEntity.hasGuideAd && drawable != null) {
            binding.libMirrorLayoutStoreCityMarkerThirtyYears.visibility = View.VISIBLE
            binding.libMirrorLayoutStoreCityMarkerThirtyYears.setImageDrawable(drawable)
        }
        if (mapZoom <= 12.5f) {
            binding.libMirrorLayoutStoreCityMarkerStoreName.visibility = View.INVISIBLE
        }

    }
}

