package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.databinding.LibFrameworkLayoutShareAnniversaryBottomBinding

/**
 * 分享底部-二维码
 */
class ShareAnniversaryBottomView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding: LibFrameworkLayoutShareAnniversaryBottomBinding = LibFrameworkLayoutShareAnniversaryBottomBinding.inflate(LayoutInflater.from(context), this, true)

    fun setRqcode(bitmap: Bitmap) {
        binding.libFrameworkLayoutShareAnniversaryBottomQrCode.setImageBitmap(bitmap)
    }

}