package com.sisyphe.share.view.bus

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibShareLayoutPosterFooterBinding
import com.sisyphe.toolkit.roundPx

/**
 * 海报页脚
 */
class PosterFooterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibShareLayoutPosterFooterBinding.inflate(LayoutInflater.from(context), this, true)

    init {
//        binding.root.setBackgroundResource(R.drawable.lib_share_ic_bottom_corner_white)

        setTitle()
        setDescription()

        binding.libShareLayoutPosterFooterQrCodeView.visibility = View.INVISIBLE
    }

    fun setTitle(title: String = "打开西西弗APP") {
        binding.libShareLayoutPosterFooterTitleView.text = String.format("%s", title)
    }

    fun setDescription(description: String = "") {
        binding.libShareLayoutPosterFooterDescriptionView.text = String.format("%s", description)
    }

    /**
     * 设置生成二维码的链接
     */
    fun setUrl(url: String) {
        if (url.isNotEmpty()) {
            binding.libShareLayoutPosterFooterQrCodeView.apply {
                setImageBitmap(createQRCodeBitmap(url))
                visibility = View.VISIBLE
            }
        } else {
            binding.libShareLayoutPosterFooterQrCodeView.visibility = View.INVISIBLE
        }
    }

    private fun createQRCodeBitmap(url: String): Bitmap {
        val bmp = BitmapFactory.decodeResource(resources, R.mipmap.lib_share_layout_poster_footer_ic_logo)
        return QRCodeCreate.createQRCodeWithLogo(url, 420f.roundPx(), bmp, 0, true).apply {
            bmp.recycle()
        }
    }

    fun setTheme(theme: Theme = Theme.WHITE) {
        when (theme) {
            Theme.WHITE -> {
//                binding.root.setBackgroundResource(R.drawable.lib_share_ic_bottom_corner_white)
                binding.root.setBackgroundColor(Color.WHITE)
            }

            Theme.BLACK -> {
//                binding.root.setBackgroundResource(R.drawable.lib_share_ic_bottom_corner_black)
                binding.root.setBackgroundColor(Color.BLACK)
            }
        }
    }

    enum class Theme {
        WHITE,
        BLACK
    }
}