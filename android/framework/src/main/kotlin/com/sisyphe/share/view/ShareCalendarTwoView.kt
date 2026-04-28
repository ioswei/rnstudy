package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterCalenderTwoStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx


/**
 * 惜福阅历海报 样式二
 */
class ShareCalendarTwoView(
    context: Context,
    block: (posterBitmap: PosterBitmapEntity) -> Unit
) : BaseSharePosterView(context, block) {

    private var contentBinding: LibFrameworkSharePosterCalenderTwoStyleBinding? = null

    init {
        layoutParams = LayoutParams(300f.roundPx(), ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?, todayImageUrl: String?) {
        contentBinding = LibFrameworkSharePosterCalenderTwoStyleBinding.inflate(LayoutInflater.from(context))
        data?.let { shareObject ->
            contentBinding?.apply {
                val month = shareObject.calendarObject?.month?.toInt()
                val week = shareObject.calendarObject?.week

                val lunar = if ((shareObject.calendarObject?.holidayName ?: "").isEmpty())
                    shareObject.calendarObject?.lunar
                else
                    shareObject.calendarObject?.holidayName


                val day = shareObject.calendarObject?.day?.toInt()
                val problemToday = shareObject.calendarObject?.problemToday
                val productCoverUrl = shareObject.calendarObject?.productCoverUrl
                val productName = shareObject.calendarObject?.productName
                val productDesc = shareObject.calendarObject?.productDesc
                val productPublish = shareObject.calendarObject?.productPublish
                val productAuthorName = shareObject.calendarObject?.productAuthorName
                //阅历部分
                libSharePosterCalenderOneStyleWeek.text = "$month" + "月/$week"
                libSharePosterCalenderOneStyleDay.text = day.toString()
                libSharePosterCalenderOneStyleLunar.text = lunar

                libSharePosterCalenderTwoStyleBookCover.loadSrcImage(
                    url = productCoverUrl ?: "",
                    onResourceReady = { view, bitmap ->
                        val width = bitmap.width
                        val height = bitmap.height
                        if (width >= height) {
                            view.scaleType = ImageView.ScaleType.FIT_CENTER
                        } else {
                            view.scaleType = ImageView.ScaleType.CENTER_CROP
                        }
                        view.setImageBitmap(bitmap)
                    },
                    onLoadCleared = { view ->
                        view.apply {
                            setImageResource(R.mipmap.lib_framework_new_book_pld)
                            scaleType = ImageView.ScaleType.FIT_XY
                        }
                    }
                )

                libSharePosterCalenderOneStyleTitle.text = problemToday
                libSharePosterCalenderTwoStyleBookTitle.text = "《$productName》"
                libSharePosterCalenderTwoStyleDes.text = productDesc
                libSharePosterCalenderTwoStyleBookPress.text = productPublish
                libSharePosterCalenderTwoStyleBookAuthor.text = productAuthorName
                qrcodeBitmap?.let {
                    libSharePosterBottomView.setRqcode(it, "发现更多阅历书摘")
                }
                val posterView = root
                setRatio(posterView)
                libSharePosterCalenderTwoStyleBg.apply {
                    layoutParams = (layoutParams as LayoutParams).apply {
                        height = libSharePosterCalenderTwoStyleContentShadow.measuredHeight + 40f.roundPx()
                    }
                }
                todayImageUrl?.let {
                    setBackground(it)
                }
                //防止书封未加载完成
                postDelayedView(posterView)
            }
        }
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_TWO

    private fun setBackground(todayImageUrl: String) {
        binding.libShareCalendarCoverShadow.setBackgroundColor(Color.parseColor("#00000000"))

        contentBinding?.libSharePosterCalenderTwoStyleBg?.loadSrcImage(
            url = todayImageUrl,
            placeResource = R.mipmap.lib_framework_new_book_pld,
            errorResource = R.mipmap.lib_framework_new_book_pld,
            radius = 8
        )

        contentBinding?.libSharePosterCalenderTwoStyleCover?.loadSrcImage(
            url = todayImageUrl,
            onResourceReady = { view, bitmap ->
                try {
                    view.setImageBitmap(bitmap)
                } catch (ex: Exception) {
                    ex.printStackTrace()
                }
            },
            transform = { bitmap ->
                //裁剪获取（0, 0, maxWidth, maxHeight）范围的图像
                val maxWidth = bitmap.width
                val maxHeight = bitmap.width + 50
                Bitmap.createBitmap(bitmap, 0, 0, maxWidth, maxHeight)
            }
        )
    }
}
