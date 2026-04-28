package com.sisyphe.mirror.fragment.view

import android.content.Context
import android.graphics.Bitmap
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreAvatarMarkerBinding

/**
 * 镜像店地图头像气泡
 *
 * Used in: @see [com.sisyphe.mirror.fragment.MirrorStoreIndexFragment]
 */
class MirrorStoreAvatarMarkerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutStoreAvatarMarkerBinding.inflate(LayoutInflater.from(context), this, true)

    fun setData(bitmap: Bitmap?) {
        if (null != bitmap) {
            binding.libMirrorLayoutStoreAvatarMarkerIcAvatar.setImageBitmap(bitmap)
        } else {
            binding.libMirrorLayoutStoreAvatarMarkerIcAvatar.setImageResource(R.drawable.lib_framework_man)
        }
    }
}