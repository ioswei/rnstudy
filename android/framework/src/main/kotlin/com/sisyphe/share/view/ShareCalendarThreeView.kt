package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Handler
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibShareDialogCalendarPosterBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.showLoading
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx


/**
 * 惜福阅历海报 样式三
 */
class ShareCalendarThreeView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {


    private var contentBinding: LibShareDialogCalendarPosterBinding? = null


    init {
        layoutParams = LayoutParams(300f.roundPx(), ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    override fun isShowShadow() = true


    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        contentBinding = LibShareDialogCalendarPosterBinding.inflate(LayoutInflater.from(context))
        data?.let { shareObject ->
            contentBinding?.apply {
                val festival = shareObject.calendarObject?.festival
                val month = shareObject.calendarObject?.month?.toInt()
                val week = shareObject.calendarObject?.week
                val lunar = shareObject.calendarObject?.lunar
                val historyToday = shareObject.calendarObject?.historyToday
                val day = shareObject.calendarObject?.day?.toInt()
                val problemToday = shareObject.calendarObject?.problemToday
                //val holiday = "$year-$month-$day"
                val dateDay = "$month" + "月$day" + "日"
                val productCoverUrl = shareObject.calendarObject?.productCoverUrl
                val productName = shareObject.calendarObject?.productName
                val productDesc = shareObject.calendarObject?.productDesc
                val productPublish = shareObject.calendarObject?.productPublish
                val productAuthorName = shareObject.calendarObject?.productAuthorName
                val qrUrl = shareObject.qrUrl
                //阅历部分
                libShareCalendarPosterMoothWeek.text = "$month" + "月/$week"
                libShareCalendarPosterDate.text = dateDay
                libShareCalendarPosterLunarCalendar.text = lunar
                if (historyToday.isNullOrEmpty()) {
                    libShareCalendarPosterHistoryToday.visibility = View.GONE
                } else {
                    libShareCalendarPosterHistoryToday.text = historyToday
                    libShareCalendarPosterHistoryToday.visibility = View.VISIBLE
                }
                libShareCalendarPosterDay.text = day.toString()
                libShareCalendarPosterProblemToday.text = problemToday

                libShareCalendarPosterBookDigestCover.loadSrcImage(
                    url = productCoverUrl ?: "",
                    placeResource = R.mipmap.lib_framework_new_book_pld,
                    errorResource = R.mipmap.lib_framework_new_book_pld,
                    radius = 8
                )

                libShareCalendarPosterBookTitle.text = "《$productName》"
                libShareCalendarPosterBookDesc.text = productDesc
                libShareCalendarPosterBookPublisher.text = productPublish
                libShareCalendarPosterBookAuthor.text = productAuthorName


                qrcodeBitmap?.let {
                    libShareCalendarPosterQrLogo.apply {
                        setRqcode(it, "发现更多阅历书摘")
                        setLeftMargin(17f.roundPx())
                        setRightMargin(17f.roundPx())
                    }
                }


                festival?.let {
                    holidayDates(it, shareObject)
                    setBackground(it)
                }

                val posterView = root

                val widthMeasureSpec = MeasureSpec.makeMeasureSpec((1 shl 30) - 1, MeasureSpec.AT_MOST)
                val heightMeasureSpec = MeasureSpec.makeMeasureSpec((1 shl 30) - 1, MeasureSpec.AT_MOST)
                posterView.measure(widthMeasureSpec, heightMeasureSpec)
                binding.libShareCalendarCoverLayout.apply {
                    setWeight(posterView.measuredWidth.toFloat(), posterView.measuredHeight.toFloat())
                }
                context.showLoading()
                //防止书封未加载完成
                Handler().postDelayed({ loadCalculatePoster(posterView) }, 500)
            }
        }
    }


    override fun getPosterStyleWay() = PosterStyleWay.STYLE_THREE


    private fun setBackground(holiday: String) {
        when (holiday) {
            //除夕、春节、元宵
            //"1-31", "2-1", "2-15" -> {
            "除夕", "春节", "元宵" -> {
                //除夕、春节或者元宵
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_red)
                binding.libShareCalendarCoverPoster.borderColor = Color.parseColor("#B95959")
                contentBinding?.libShareCalendarPosterTitle?.setImageResource(R.mipmap.lib_share_calendar_title_red)
                contentBinding?.libShareCalendarPosterRoot?.setBackgroundResource(R.mipmap.lib_share_ic_cover_bg_spring_official)
            }
            //清明、端午、中秋、七夕、国庆、重阳
            //"4-5", "6-3", "8-4", "9-10", "10-1", "10-4" -> {
            "清明", "端午", "中秋", "七夕", "国庆", "重阳" -> {
                //普通节假日
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_red)
                binding.libShareCalendarCoverPoster.borderColor = Color.parseColor("#B95959")
                contentBinding?.libShareCalendarPosterTitle?.setImageResource(R.mipmap.lib_share_calendar_title_red)
                contentBinding?.libShareCalendarPosterRoot?.setBackgroundResource(R.mipmap.lib_share_ic_cover_bg_holiday_official)
            }

            else -> {
                //普通日常
                binding.libShareCalendarCoverShadow.setBackgroundResource(R.drawable.lib_share_shape_shadow_calendar_green)
                binding.libShareCalendarCoverPoster.borderColor = Color.parseColor("#5B9375")
                contentBinding?.libShareCalendarPosterTitle?.setImageResource(R.mipmap.lib_share_calendar_title_green)
                contentBinding?.libShareCalendarPosterRoot?.setBackgroundResource(R.mipmap.lib_share_ic_cover_bg_normal_official)
            }
        }

    }


    override fun showPosterBorder() = true

    private fun holidayDates(holiday: String, data: ShareObject) {
        contentBinding?.libShareCalendarPosterDay?.visibility = View.GONE
        contentBinding?.libShareCalendarPosterDate?.visibility = View.VISIBLE
        contentBinding?.libShareCalendarPosterHoliday?.visibility = View.VISIBLE
        when (holiday) {
            //"1-31" -> {
            "除夕" -> {
                //除夕
                contentBinding?.libShareCalendarPosterHoliday?.setImageResource(R.mipmap.lib_share_calendar_chuxi)
            }
            //"2-1" -> {
            "春节" -> {
                //春节
                contentBinding?.libShareCalendarPosterHoliday?.setImageResource(R.mipmap.lib_share_calendar_chunjie)
            }
            //"2-15" -> {
            "元宵" -> {
                //元宵
                contentBinding?.libShareCalendarPosterHoliday?.setImageResource(R.mipmap.lib_share_calendar_yuanxiao)
            }
            //"4-5" -> {
            "清明" -> {
                //清明
                contentBinding?.libShareCalendarPosterHoliday?.setImageResource(R.mipmap.lib_share_calendar_qingming)
            }
            //"6-3" -> {
            "端午" -> {
                //端午
                contentBinding?.libShareCalendarPosterHoliday?.setImageResource(R.mipmap.lib_share_calendar_duanwu)
            }
            //"8-4" -> {
            "七夕" -> {
                //七夕
                contentBinding?.libShareCalendarPosterHoliday?.setImageResource(R.mipmap.lib_share_calendar_qixi)
            }
            //"9-10" -> {
            "中秋" -> {
                //中秋
                contentBinding?.libShareCalendarPosterHoliday?.setImageResource(R.mipmap.lib_share_calendar_zhongqiu)
            }
            //"10-1" -> {
            "国庆" -> {
                //国庆
                contentBinding?.libShareCalendarPosterHoliday?.setImageResource(R.mipmap.lib_share_calendar_guoqing)
            }
            //"10-4" -> {
            "重阳" -> {
                //重阳
                contentBinding?.libShareCalendarPosterHoliday?.setImageResource(R.mipmap.lib_share_calendar_chongyang)
            }

            else -> {
                val holidayName = data.calendarObject?.holidayName ?: ""
                contentBinding?.libShareCalendarPosterDate?.text = holidayName
                contentBinding?.libShareCalendarPosterHoliday?.visibility = View.GONE
                contentBinding?.libShareCalendarPosterDay?.visibility = View.VISIBLE
            }
        }
    }

}