package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSharePosterCalenderOneStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

/**
 * 惜福阅历海报 样式二
 */
class ShareCalendarOneView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var contentBinding: LibFrameworkSharePosterCalenderOneStyleBinding? = null

    init {
        layoutParams = LayoutParams(300f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT)
    }

    override fun isShowShadow() = true

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        contentBinding = LibFrameworkSharePosterCalenderOneStyleBinding.inflate(LayoutInflater.from(context))
        data?.let { shareObject ->
            contentBinding?.apply {
                val festival = shareObject.calendarObject?.festival
                val month = shareObject.calendarObject?.month?.toInt()
                val week = shareObject.calendarObject?.week

                val lunar = if ((shareObject.calendarObject?.holidayName ?: "").isEmpty()) {
                    shareObject.calendarObject?.lunar
                } else {
                    shareObject.calendarObject?.holidayName
                }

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

                libSharePosterCalenderOneStyleBookCover.loadSrcImage(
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
                libSharePosterCalenderOneStyleBookTitle.text = String.format("《%s》", productName)
                libSharePosterCalenderOneStyleDes.text = productDesc
                libSharePosterCalenderOneStyleBookPress.text = productPublish
                libSharePosterCalenderOneStyleBookAuthor.text = productAuthorName
                qrcodeBitmap?.let {
                    libSharePosterBottomView.setRqcode(it, "发现更多阅历书摘")
                }
                festival?.let {
                    setBackground(it)
                }
                setRationAndPostDelayed(root)
            }
        }
    }


    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

    private fun setBackground(holiday: String) {
        when (holiday) {
            //除夕、春节、元宵
            //"1-31", "2-1", "2-15" -> {
            "除夕", "春节" -> {
                //除夕、春节或者元宵
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_red)
                contentBinding?.libSharePosterCalenderOneStyleBg?.setImageResource(R.mipmap.lib_share_ic_cover_bg_cz_official)
            }

            "元宵" -> {
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_red)
                contentBinding?.libSharePosterCalenderOneStyleBg?.setImageResource(R.mipmap.lib_share_ic_cover_bg_yx_official)
            }

            "清明" -> {
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_qm)
                contentBinding?.libSharePosterCalenderOneStyleBg?.setImageResource(R.mipmap.lib_share_ic_cover_bg_qm_official)
            }

            "端午" -> {
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_dw)
                contentBinding?.libSharePosterCalenderOneStyleBg?.setImageResource(R.mipmap.lib_share_ic_cover_bg_dw_official)
            }

            "中秋" -> {
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_zq)
                contentBinding?.libSharePosterCalenderOneStyleBg?.setImageResource(R.mipmap.lib_share_ic_cover_bg_zq_official)
            }

            "七夕" -> {
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_qx)
                contentBinding?.libSharePosterCalenderOneStyleBg?.setImageResource(R.mipmap.lib_share_ic_cover_bg_qx_official)
            }

            "国庆" -> {
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_gq)
                contentBinding?.libSharePosterCalenderOneStyleBg?.setImageResource(R.mipmap.lib_share_ic_cover_bg_gq_official)
            }

            "重阳" -> {
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_cy)
                contentBinding?.libSharePosterCalenderOneStyleBg?.setImageResource(R.mipmap.lib_share_ic_cover_bg_cy_official)
            }

            else -> {
                //普通日常
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_green)
                contentBinding?.libSharePosterCalenderOneStyleRoot?.setBackgroundColor(Color.parseColor("#056626"))
            }
        }
    }

}
