package com.sisyphe.framework.widget

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import android.widget.TextView
import androidx.annotation.ColorInt
import androidx.constraintlayout.utils.widget.ImageFilterView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.toolkit.roundPx

/**
 * 互动按钮
 */
class InteractionView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    companion object {
        private const val thumbsNumberId = 0x01
        private const val thumbsIconId = 0x02
        private const val collectionNumberId = 0x03
        private const val collectionIconId = 0x04
        private const val browseNumberId = 0x05
        private const val browseIconId = 0x06
    }

    /**
     * 文字颜色
     */
    @ColorInt
    private var textColor: Int = Color.parseColor("#C4C4C4")

    /**
     * 图标颜色
     */
    @ColorInt
    private var iconColor: Int = Color.parseColor("#E2E2E2")

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
    }

    fun setTextColor(@ColorInt textColor: Int) {
        this.textColor = textColor
    }

    fun setIconColor(@ColorInt iconColor: Int) {
        this.iconColor = iconColor
    }

    fun setData(interactionEntity: InteractionEntity, smallType: Boolean? = false, bookType: Boolean? = true) {
        removeAllViews()
        val iconWidth = if (smallType == true) 16.roundPx() else 16.roundPx()
        val textSize = if (smallType == true) 12f else 13f

        /* 点赞数 */
        addView(TextView(context).apply {
            id = thumbsNumberId
            val thumbsNumber = if (999 < interactionEntity.thumbsNumber) {
                "999+"
            } else {
                String.format("%d", interactionEntity.thumbsNumber)
            }
            text = String.format("%s", thumbsNumber)

            setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSize)
            setTextColor(textColor)
            visibility = if (interactionEntity.thumbsNumber == 0L) View.GONE else View.VISIBLE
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
            setMargins(0, 0, 2.roundPx(), 0)
        })

        /* 收藏数 */
        addView(TextView(context).apply {
            id = collectionNumberId
            val collectionNum = if (999 < interactionEntity.collectionNum) {
                "999+"
            } else {
                String.format("%d", interactionEntity.collectionNum)
            }
            text = String.format("%s", collectionNum)

            setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSize)
            setTextColor(textColor)

            visibility = if (interactionEntity.collectionNum == 0L) View.GONE else View.VISIBLE
        }, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            rightToLeft = thumbsIconId
            setMargins(0, 0, 8.roundPx(), 0)
        })

        /* 收藏图标 */
        addView(ImageFilterView(context).apply {
            id = collectionIconId
            setImageResource(R.drawable.lib_framework_ic_collection_select)
        }, LayoutParams(iconWidth, iconWidth).apply {
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            rightToLeft = collectionNumberId
            setMargins(0, 0, 2.roundPx(), 0)
        })

        if (smallType == false) {

            /* 浏览数 */
            addView(TextView(context).apply {
                id = browseNumberId
                val browseNumber = if (999 < interactionEntity.browseNumber) {
                    "999+"
                } else {
                    String.format("%d", interactionEntity.browseNumber)
                }
                text = if (bookType == true) {
                    String.format("%s次阅读", browseNumber)
                } else {
                    String.format("%s次播放", browseNumber)
                }

                setTextSize(TypedValue.COMPLEX_UNIT_DIP, textSize)
                setTextColor(textColor)
            }, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                topToTop = LayoutParams.PARENT_ID
                bottomToBottom = LayoutParams.PARENT_ID
                leftToRight = browseIconId
                setMargins(3.roundPx(), 0, 0, 0)
            })

            /* 浏览图标 */
            addView(ImageFilterView(context).apply {
                id = browseIconId
                if (bookType == true) {
                    setImageResource(R.mipmap.lib_read_ic_interaction_browse_book)
                } else {
                    setImageResource(R.mipmap.lib_read_ic_interaction_browse_eye)
                }
            }, LayoutParams(iconWidth, iconWidth).apply {
                topToTop = LayoutParams.PARENT_ID
                bottomToBottom = LayoutParams.PARENT_ID
                leftToLeft = LayoutParams.PARENT_ID
                setMargins(0, 0, 0, 0)
            })
        }
    }

    class InteractionEntity(
        /**
         * 浏览数
         */
        val browseNumber: Long = 0,
        /**
         * 点赞数
         */
        val thumbsNumber: Long = 0,
        /**
         * 评论数
         */
        val commentNum: Long = 0,
        /**
         * 收藏数
         */
        val collectionNum: Long = 0
    )

}