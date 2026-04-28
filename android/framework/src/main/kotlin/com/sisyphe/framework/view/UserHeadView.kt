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
class UserHeadView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ImageFilterView(context, attrs) {

    init {
        roundPercent = 1f
        scaleType = ScaleType.CENTER_CROP
    }

    fun bindData(userEntity: UserEntity?) {
        var mHeadUrl = userEntity?.avatarUrl
        if (userEntity?.status == "WRITE_OFF") {
            /*用户注销*/
            mHeadUrl = ""
        }

        loadSrcImage(
            url = mHeadUrl ?: "",
            placeResource = R.drawable.lib_framework_man,
            errorResource = R.drawable.lib_framework_man,
            isCircleCrop = true
        )
    }
}