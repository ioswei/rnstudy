package com.sisyphe.share.view.bus

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.view.SisypheBookShadowCover
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import kotlin.math.roundToInt

/**
 * 水平锯齿状排列书封
 */
class SerratedHorizontalView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private companion object {
        val ids = arrayOf(
            R.id.lib_share_poster_books_cover1,
            R.id.lib_share_poster_books_cover2,
            R.id.lib_share_poster_books_cover3,
            R.id.lib_share_poster_books_cover4,
            R.id.lib_share_poster_books_cover5,
            R.id.lib_share_poster_books_cover6,
            R.id.lib_share_poster_books_cover7,
        )

        val guideIds = arrayOf(
            R.id.lib_share_poster_books_guide1,
            R.id.lib_share_poster_books_guide2,
            R.id.lib_share_poster_books_guide3,
            R.id.lib_share_poster_books_guide4,
            R.id.lib_share_poster_books_guide5,
            R.id.lib_share_poster_books_guide6,
        )
    }

    fun insertData(arrayList: List<String>) {
        removeAllViews()

        val count = if (arrayList.size > 7) 7 else arrayList.size
        //根据倍数获取每门书的右间距
        var tempCount = 0
        if (count > 0) {
            for (i in 0 until count) {
                val imageView = SisypheBookShadowCover(context).apply {
                    id = ids[i]
                    setScaleType(ImageView.ScaleType.CENTER_CROP)
                    setImageUrl(arrayList[i], null, null)
                    setShadow(
                        shadowOffX = 4f.px(),
                        shadowOffY = 4f.px(),
                        showTopShadow = false,
                        cornerRadius = 0,
                        shadowLimit = 4f.roundPx(),
                        shadowColor = Color.parseColor("#4D000000")
                    )
                    isShowLeftShadow(false)
                }
                val width: Float
                val height: Float
                if (i % 2 == 0) {
                    width = 70f.px()
                    height = 105f.px()
                } else {
                    width = 64f.px()
                    height = 96f.px()
                }
                imageView.setWeight(width, height)

                if (i == 0) {
                    addView(imageView, 0, LayoutParams(width.roundToInt() + 8f.roundPx(), height.roundToInt() + 4f.roundPx()).apply {
                        bottomToBottom = LayoutParams.PARENT_ID
                        leftToLeft = LayoutParams.PARENT_ID
                    })
                } else {
                    addView(imageView, 0, LayoutParams(width.roundToInt() + 8f.roundPx(), height.roundToInt() + 4f.roundPx()).apply {
                        bottomToBottom = LayoutParams.PARENT_ID
                        leftToRight = guideIds[i - 1]
                    })
                }

                if (i < count - 1) {
                    val guideLine = View(context).apply {
                        id = guideIds[i]
                    }
                    if (i == 5) {
                        addView(guideLine, 0, LayoutParams(0, 0).apply {
                            bottomToBottom = LayoutParams.PARENT_ID
                            rightToRight = ids[i]
                            setMargins(0, 0, 52f.roundPx(), 0)
                        })
                    } else {
                        if (i % 2 == 0) {
                            addView(guideLine, 0, LayoutParams(0, 0).apply {
                                bottomToBottom = LayoutParams.PARENT_ID
                                rightToRight = ids[i]
                                setMargins(0, 0, (10 * tempCount + 24).roundPx(), 0)
                            })
                            tempCount++
                        } else {
                            addView(guideLine, 0, LayoutParams(0, 0).apply {
                                bottomToBottom = LayoutParams.PARENT_ID
                                rightToRight = ids[i]
                                setMargins(0, 0, (10 * tempCount + 24).roundPx(), 0)
                            })
                        }
                    }
                }
            }
        }
    }

}