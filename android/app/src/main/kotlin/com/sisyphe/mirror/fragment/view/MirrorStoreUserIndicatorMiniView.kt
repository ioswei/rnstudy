package com.sisyphe.mirror.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.Cache
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreUserIndicatorMiniBinding

/**
 * 镜像店地图用户指示器微型控件
 *
 * Used in: @see [com.sisyphe.mirror.fragment.MirrorStoreIndexFragment]
 */
class MirrorStoreUserIndicatorMiniView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutStoreUserIndicatorMiniBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        binding.libMirrorLayoutStoreUserIndicatorMiniAvatar.loadSrcImage(
            url = Cache.userInfo?.avatarUrl ?: "",
            errorResource = R.drawable.lib_framework_default_man,
            placeResource = R.drawable.lib_framework_default_man,
            radius = 12
        )
    }

}