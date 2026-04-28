package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import androidx.constraintlayout.utils.widget.ImageFilterView
import com.sisyphe.framework.R
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.UserEntity

/**
 * 用户头像
 */
class UserIdentityView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ImageFilterView(context, attrs) {

    init {
        scaleType = ScaleType.CENTER_CROP
    }

    fun bindData(userEntity: UserEntity?) {
        val mUrl = userEntity?.attestationIconUrl
        visibility = if (userEntity?.isAttestation == true && userEntity.status != "WRITE_OFF") {
            VISIBLE
        } else {
            GONE
        }

        loadSrcImage(
            url = mUrl ?: "",
            placeResource = R.drawable.lib_framework_ic_attestation_14,
            errorResource = R.drawable.lib_framework_ic_attestation_14
        )
    }

}