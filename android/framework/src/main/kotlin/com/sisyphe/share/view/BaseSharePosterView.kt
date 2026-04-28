package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.databinding.LibFrameworkSharePosterBaseStyleViewBinding
import com.sisyphe.framework.dismissLoading
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.px


/**
 * 分享海报的view 基类
 */
abstract class BaseSharePosterView(context: Context, private val block: (posterBitmap: PosterBitmapEntity) -> Unit) : ConstraintLayout(context) {

    protected val binding = LibFrameworkSharePosterBaseStyleViewBinding.inflate(LayoutInflater.from(context), this, true)

    fun setData(data: ShareObject?, qrcodeBitmap: Bitmap?, todayImageUrl: String? = null) {
        if (isShowShadow()) {
            binding.libShareCalendarCoverShadow.visibility = View.VISIBLE
        } else {
            binding.libShareCalendarCoverShadow.visibility = View.GONE
        }
        if (todayImageUrl.isNullOrEmpty()) {
            bindPosterData(data, qrcodeBitmap)
        } else {
            bindPosterData(data, qrcodeBitmap, todayImageUrl)
        }
    }


    /**
     * 设置海报的内容
     * @param data 分享数据
     * @param qrcodeBitmap 分享二维码
     */
    abstract fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?)

    /**
     * 设置海报的内容
     * @param data 分享数据
     * @param qrcodeBitmap 分享二维码
     * @param todayImageUrl 今日画题
     */
    open fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?, todayImageUrl: String? = null) {

    }


    /**
     * 设置 MyRectangle 的宽高比
     * @param view 海报
     */
    fun setRatio(view: View) {
        val widthMeasureSpec = MeasureSpec.makeMeasureSpec((1 shl 30) - 1, MeasureSpec.AT_MOST)
        val heightMeasureSpec = MeasureSpec.makeMeasureSpec((1 shl 30) - 1, MeasureSpec.AT_MOST)
        view.measure(widthMeasureSpec, heightMeasureSpec)
        binding.libShareCalendarCoverLayout.apply {
            setWeight(view.measuredWidth.toFloat(), view.measuredHeight.toFloat())
        }
        binding.libShareCalendarCoverView.addView(view)
    }


    fun postDelayedView(view: View) {
        //防止书封未加载完成
        view.postDelayed({
            loadCalculatePoster(view)
            view.visibility = View.GONE
        }, 1000)
    }


    /**
     * 设置MyRectangle 的宽高比 和生成海报bitmap 同时进行
     */
    fun setRationAndPostDelayed(view: View) {
        setRatio(view)
        postDelayedView(view)
    }

    /**
     * 计算加载分享海报
     * */
    fun loadCalculatePoster(posterView: View) {
        val posterBmp = BitmapUtil.view2ClusterBitmap(posterView)
        if (posterBmp != null) {
            binding.libShareCalendarCoverPoster.apply {
                setImageBitmap(posterBmp)
                if (showPosterBorder()) {
                    borderWidth = 1f.px()
                    borderColor = Color.parseColor("#5B9375")

                } else {
                    borderWidth = 0f
                    borderColor = Color.TRANSPARENT
                }
            }
        }
        block.invoke(PosterBitmapEntity(getPosterStyleWay(), posterBmp))
        context.dismissLoading()
    }


    /**
     * 是否展示卡片边缘的白边
     */
    open fun showPosterBorder() = false


    abstract fun getPosterStyleWay(): PosterStyleWay

    open fun isShowShadow() = false
}