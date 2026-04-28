package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.util.AttributeSet
import android.util.TypedValue
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.utils.widget.ImageFilterView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.toolkit.roundPx

/**
 * 分享底部-二维码
 *
 * @see [com.sisyphe.share.view.bus.PosterFooterView]
 */
@Deprecated(
    message = "旧版分享底部控件，随着旧版分享已废弃",
    replaceWith = ReplaceWith(imports = arrayOf("com.sisyphe.share.view.bus.PosterFooterView"), expression = "PosterFooterView"),
    level = DeprecationLevel.WARNING
)
class ShareBottomViewTwo @JvmOverloads constructor(context: Context, attributeSet: AttributeSet? = null) : ConstraintLayout(context, attributeSet) {

    private var appLogoView: ImageFilterView
    private var openText: TextView
    private var openDes: TextView

    private var rqcodeImage: ImageFilterView


    init {
        appLogoView = ImageFilterView(context).apply {
            id = R.id.lib_share_poster_bottom_view_app_logo
            scaleType = ImageView.ScaleType.FIT_XY
            setImageResource(R.mipmap.ic_share_download_logo)
        }
        addView(appLogoView, 0, LayoutParams(38f.roundPx(), 38f.roundPx()).apply {
            leftToLeft = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            setMargins(24f.roundPx(), 0, 0, 0)
        })


        openText = TextView(context).apply {
            id = R.id.lib_share_poster_bottom_view_open_text
            text = "打开西西弗APP"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 13f)
            setTextColor(Color.parseColor("#000000"))
            typeface = Typeface.defaultFromStyle(Typeface.BOLD)
        }
        addView(openText, 1, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            leftToRight = R.id.lib_share_poster_bottom_view_app_logo
            topToTop = R.id.lib_share_poster_bottom_view_app_logo
            bottomToTop = R.id.lib_share_poster_bottom_view_open_des
            verticalChainStyle = LayoutParams.CHAIN_SPREAD_INSIDE
            setMargins(9f.roundPx(), 0, 0, 0)
        })

        openDes = TextView(context).apply {
            id = R.id.lib_share_poster_bottom_view_open_des
            text = "查看更多书单"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
            setTextColor(Color.parseColor("#000000"))
        }
        addView(openDes, 2, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            leftToLeft = R.id.lib_share_poster_bottom_view_open_text
            topToBottom = R.id.lib_share_poster_bottom_view_open_text
            bottomToBottom = R.id.lib_share_poster_bottom_view_app_logo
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


    fun setQrcode(bitmap: Bitmap, descrip: String) {
        rqcodeImage.setImageBitmap(bitmap)
        openDes.text = descrip
    }
}