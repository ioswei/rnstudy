package com.sisyphe.framework.widget

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.utils.widget.ImageFilterView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.toolkit.roundPx

class InteractionSmallView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    companion object {
        private const val thumbsNumberId = 0x01
        private const val thumbsIconId = 0x02
        private const val browseNumberId = 0x03
        private const val browseIconId = 0x04
    }

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    fun setData(interactionEntity: InteractionView.InteractionEntity, smallType: Boolean? = false, bookType: Boolean? = true) {
        removeAllViews()
        val iconWidth = if (smallType == true) 16.roundPx() else 18.roundPx()
        val textSize = if (smallType == true) 12f else 14f

        /* 点赞数 */
        addView(TextView(context).apply {
            id = thumbsNumberId
            val thumbsCount = interactionEntity.thumbsNumber
            val thumbsNumber = if (999 < thumbsCount) {
                "999+"
            } else {
                if (0L == thumbsCount) {
                    visibility = View.GONE
                    String.format("%d", 0)
                } else {
                    visibility = View.VISIBLE
                    String.format("%d", thumbsCount)
                }
            }
            text = String.format("%s", thumbsNumber)

            setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSize)
            setTextColor(Color.parseColor("#C4C4C4"))
        }, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
            if (smallType == true) {
                setMargins(0, 0, 3.roundPx(), 0)
            } else {
                setMargins(0, 0, 6.roundPx(), 0)
            }
        })

        /* 点赞图标 */
        addView(ImageFilterView(context).apply {
            id = thumbsIconId
            setImageResource(R.drawable.lib_read_ic_interaction_thumbs)
        }, LayoutParams(iconWidth, iconWidth).apply {
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            rightToLeft = thumbsNumberId
            setMargins(0, 0, 3.roundPx(), 0)
        })

        /* 浏览数 */
        addView(TextView(context).apply {
            id = browseNumberId
            val browseCount = interactionEntity.browseNumber
            val browseNumber = if (999 < browseCount) {
                "999+"
            } else {
                if (0L == browseCount) {
                    visibility = View.GONE
                    String.format("%d", 0)
                } else {
                    visibility = View.VISIBLE
                    String.format("%d", browseCount)
                }
            }
            text = String.format("%s", browseNumber)

            setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSize)
            setTextColor(Color.parseColor("#C4C4C4"))
        }, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            rightToLeft = thumbsIconId
            setMargins(0, 0, 4.roundPx(), 0)
        })

        /* 浏览图标 */
        addView(ImageFilterView(context).apply {
            id = browseIconId
            setImageResource(R.drawable.lib_read_ic_interaction_browse)
        }, LayoutParams(iconWidth, iconWidth).apply {
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            rightToLeft = browseNumberId
            setMargins(0, 0, 3.roundPx(), 0)
        })
    }
}