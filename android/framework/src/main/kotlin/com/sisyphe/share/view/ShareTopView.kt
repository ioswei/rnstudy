package com.sisyphe.share.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.widget.ImageView
import androidx.constraintlayout.utils.widget.ImageFilterView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.widget.SongTypefaceTextView
import com.sisyphe.framework.widget.fonts.enumetation.ConstantEnum
import com.sisyphe.toolkit.roundPx

/**
 * 分享海报-头部
 *
 * @see [com.sisyphe.share.view.bus.PosterHeaderView]
 */
@Deprecated(
    message = "旧版分享头部控件，随着旧版分享已废弃",
    replaceWith = ReplaceWith(imports = arrayOf("com.sisyphe.share.view.bus.PosterHeaderView"), expression = "PosterHeaderView"),
    level = DeprecationLevel.WARNING
)
class ShareTopView(context: Context, attributeSet: AttributeSet? = null) : ConstraintLayout(context, attributeSet, -1) {

    private val logoImageView: ImageFilterView
    private val lineView: View
    private val textView: SongTypefaceTextView

    init {
        logoImageView = ImageFilterView(context).apply {
            id = R.id.lib_share_view_poster_top_logo
            setImageResource(R.drawable.lib_share_dialog_sisyphe_logo)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
        }
        addView(logoImageView, 0, LayoutParams(64f.roundPx(), 28f.roundPx()).apply {
            leftToLeft = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            rightToLeft = R.id.lib_share_view_poster_top_line
            horizontalChainStyle = LayoutParams.CHAIN_PACKED
        })

        lineView = View(context).apply {
            id = R.id.lib_share_view_poster_top_line
            setBackgroundColor(Color.parseColor("#999999"))
        }
        addView(lineView, 1, LayoutParams(0.5f.roundPx(), 0).apply {
            leftToRight = R.id.lib_share_view_poster_top_logo
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            rightToLeft = R.id.lib_share_view_poster_top_title
            setMargins(14f.roundPx(), 24f.roundPx(), 11f.roundPx(), 24f.roundPx())
        })


        textView = SongTypefaceTextView(context).apply {
            id = R.id.lib_share_view_poster_top_title
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 22f)
            setTextColor(Color.parseColor("#056626"))
            setTypeFace(ConstantEnum.TextTypeFaceEnum.BOLD)
        }
        addView(textView, 2, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            leftToRight = R.id.lib_share_view_poster_top_line
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
        })
    }


    fun setTitle(title: String) {
        textView.text = title
    }

}