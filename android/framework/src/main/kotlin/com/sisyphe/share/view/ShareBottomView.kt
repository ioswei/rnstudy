package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.text.TextUtils
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.utils.widget.ImageFilterView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.utils.QRCodeCreate
import com.sisyphe.toolkit.roundPx

/**
 * 分享底部-二维码
 */
class ShareBottomView @JvmOverloads constructor(context: Context, attributeSet: AttributeSet? = null) : ConstraintLayout(context, attributeSet) {


    private var logoImageView: ImageFilterView

    private var divLine: View
    private var appLogoView: ImageFilterView
    private var openText: TextView
    private var openDes: TextView


    private var rqcodeImage: ImageFilterView


    init {
        logoImageView = ImageFilterView(context).apply {
            id = R.id.lib_share_poster_bottom_view_logo
            scaleType = ImageView.ScaleType.CENTER_INSIDE
            setImageResource(R.drawable.lib_share_dialog_sisyphe_logo)
        }
        addView(logoImageView, 0, LayoutParams(77.56f.roundPx(), 34f.roundPx()).apply {
            leftToLeft = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            setMargins(24f.roundPx(), 0, 0, 0)
        })

        divLine = View(context).apply {
            id = R.id.lib_share_poster_bottom_view_div_line
            setBackgroundColor(Color.parseColor("#c4c4c4"))
        }
        addView(divLine, 1, LayoutParams(1f.roundPx(), 27f.roundPx()).apply {
            leftToRight = R.id.lib_share_poster_bottom_view_logo
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            setMargins(16.44f.roundPx(), 0, 0, 0)
        })
        appLogoView = ImageFilterView(context).apply {
            id = R.id.lib_share_poster_bottom_view_app_logo
            scaleType = ImageView.ScaleType.FIT_XY
            setImageResource(R.mipmap.ic_share_download_logo)
        }
        addView(appLogoView, 2, LayoutParams(38f.roundPx(), 38f.roundPx()).apply {
            leftToRight = R.id.lib_share_poster_bottom_view_div_line
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            setMargins(16f.roundPx(), 0, 0, 0)
        })


        openText = TextView(context).apply {
            id = R.id.lib_share_poster_bottom_view_open_text
            text = "打开西西弗APP"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
            setTextColor(Color.parseColor("#000000"))
            typeface = Typeface.defaultFromStyle(Typeface.BOLD)
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        addView(openText, 3, LayoutParams(0, LayoutParams.WRAP_CONTENT).apply {
            leftToRight = R.id.lib_share_poster_bottom_view_app_logo
            topToTop = R.id.lib_share_poster_bottom_view_app_logo
            bottomToTop = R.id.lib_share_poster_bottom_view_open_des
            rightToLeft = R.id.lib_share_poster_bottom_view_rqcode
            verticalChainStyle = LayoutParams.CHAIN_SPREAD_INSIDE
            setMargins(9f.roundPx(), 0, 4f.roundPx(), 0)
        })

        openDes = TextView(context).apply {
            id = R.id.lib_share_poster_bottom_view_open_des
            text = "发现更多阅历书摘"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
            setTextColor(Color.parseColor("#000000"))
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
        addView(openDes, 4, LayoutParams(0, LayoutParams.WRAP_CONTENT).apply {
            leftToLeft = R.id.lib_share_poster_bottom_view_open_text
            topToBottom = R.id.lib_share_poster_bottom_view_open_text
            bottomToBottom = R.id.lib_share_poster_bottom_view_app_logo
            rightToLeft = R.id.lib_share_poster_bottom_view_rqcode
            setMargins(0, 0, 4f.roundPx(), 0)
        })

        rqcodeImage = ImageFilterView(context).apply {
            id = R.id.lib_share_poster_bottom_view_rqcode
            scaleType = ImageView.ScaleType.FIT_XY
        }
        addView(rqcodeImage, LayoutParams(40f.roundPx(), 40f.roundPx()).apply {
            rightToRight = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            setMargins(0, 0, 24f.roundPx(), 0)
        })

    }


    fun setRqcode(bitmap: Bitmap? = null, descrip: String, qrUrl: String = "", isShowLogo: Boolean = false) {
        bitmap?.let {
            rqcodeImage.setImageBitmap(it)
        } ?: run {
            val qrBitmap = createQR(isShowLogo, qrUrl, false, color = "#046626")
            rqcodeImage.setImageBitmap(qrBitmap)
        }
        openDes.text = descrip
    }


    /**
     * 设置左边的边距
     */
    fun setLeftMargin(leftMargin: Int) {
        logoImageView.apply {
            layoutParams = (layoutParams as LayoutParams).apply {
                setMargins(leftMargin, 0, 0, 0)
            }
        }
    }


    /**
     * 设置右边的边距
     */
    fun setRightMargin(rightMargin: Int) {
        rqcodeImage.apply {
            layoutParams = (layoutParams as LayoutParams).apply {
                setMargins(0, 0, rightMargin, 0)
            }
        }
    }

    /**
     * 生成分享二维码
     * */
    fun createQR(isShowLogo: Boolean, url: String, isShowBackground: Boolean? = true, color: String = "#000000"): Bitmap {
        //创建二维码图片
        val downloadUrl = url.ifEmpty { "https://m.sisyphe.cn" }
        return if (isShowLogo) {
            val bmp = BitmapFactory.decodeResource(resources, R.mipmap.lib_framework_ic_share_download_logo)
            QRCodeCreate.createQRCodeWithLogo(downloadUrl, 420f.roundPx(), bmp, 0, isShowBackground ?: true)
        } else {
            QRCodeCreate.createQRCode(downloadUrl, 420f.roundPx(), 420f.roundPx(), 0, isShowBackground ?: true, color)
        }
    }


}