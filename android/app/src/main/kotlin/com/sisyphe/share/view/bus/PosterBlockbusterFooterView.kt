package com.sisyphe.share.view.bus

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.mobile.databinding.LibShareLayoutBlockbusterPosterFooterBinding
import com.sisyphe.toolkit.roundPx

/**
 * 海报页脚
 */
class PosterBlockbusterFooterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibShareLayoutBlockbusterPosterFooterBinding.inflate(LayoutInflater.from(context), this, true)

    init {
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
        return QRCodeCreate.createQRCode(url, 420f.roundPx(), 420f.roundPx(), 0, false, "#FF046626")
    }

    fun setTheme(theme: Theme = Theme.WHITE) {
        when (theme) {
            Theme.WHITE -> {
                binding.root.setBackgroundColor(Color.WHITE)
            }

            Theme.BLACK -> {
                binding.root.setBackgroundColor(Color.BLACK)
            }
        }
    }

    enum class Theme {
        WHITE,
        BLACK
    }
}