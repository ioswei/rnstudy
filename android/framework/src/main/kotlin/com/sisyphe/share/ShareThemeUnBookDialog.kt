package com.sisyphe.share

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.poseidon.Poseidon
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibShareDialogShareCommonTopFrameBinding
import com.sisyphe.framework.databinding.LibShareLayoutSisypheShareThemeUnbookPosterBinding
import com.sisyphe.framework.image.blurSrcImage
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.listener.ClickShareListener
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.TimeUtil
import java.util.Calendar

/**
 * 书单详情分享（背景为后台配置-趣谈/话题/榜单-无商品）
 * */
class ShareThemeUnBookDialog @JvmOverloads constructor(
    private val data: ShareObject?,
    shareListener: ClickShareListener?,
    activity: AppCompatActivity,
    block: ((ShareEnum.DestType) -> Unit)? = null
) : ShareFrameworkDialog(null, shareListener, activity, block) {

    private var childBinding: LibShareDialogShareCommonTopFrameBinding? = null

    override fun getCustomView(): View? {
        childBinding = LibShareDialogShareCommonTopFrameBinding.inflate(LayoutInflater.from(context))
        return childBinding?.root
    }

    private var posterBinding: LibShareLayoutSisypheShareThemeUnbookPosterBinding? = null

    override fun bandDataView() {
        posterBinding = LibShareLayoutSisypheShareThemeUnbookPosterBinding.inflate(LayoutInflater.from(context))

        val posterLayoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)

        childBinding?.libShareDialogShareCommonTopFrameView?.apply {
            removeAllViews()
            addView(posterBinding?.root, posterLayoutParams)
        }

        Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)

        val stringToDate = getStandTime()
        val year = TimeUtil.getShareDate(stringToDate, 1)
        val month = TimeUtil.getShareDate(stringToDate, 2)
        val day = TimeUtil.getShareDateTwo(stringToDate, 3)
        val week = TimeUtil.getShareWeek(stringToDate)

        posterBinding?.libFrameworkShareTimeDate?.text = day
        posterBinding?.libFrameworkShareTimeWeek?.text = week
        posterBinding?.libFrameworkShareTimeYearMonth?.text = String.format("%s.%s", year, month)

        //绑定数据
        val title = data?.normalObject?.title
        val description = data?.normalObject?.desc
        posterBinding?.libFrameworkShareContentTitle?.text = title
        posterBinding?.libFrameworkShareContentDesc?.text = if (description == null || "null".equals(description, ignoreCase = true)) "" else description

        posterBinding?.libFrameworkShareMarkQrImage?.setImageBitmap(createQR(false, data?.qrUrl ?: ""))

        //设置分享封面
        binding?.libShareIvBg?.visibility = View.VISIBLE
        val mDrawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_default_bg, null)
        binding?.libFrameworkShareBlurLayout?.visibility = View.GONE

        val coverUrl = data?.normalObject?.coverUrl

        mDrawable?.let {
            binding?.libShareIvBg?.blurSrcImage(
                url = coverUrl ?: "",
                placeDrawable = it,
                errorDrawable = it,
                blurRadius = 20,
                scale = 1
            )
        }

        mDrawable?.let {
            posterBinding?.libFrameworkShareCoverImage?.loadSrcImage(
                url = coverUrl ?: "",
                placeDrawable = it,
                errorDrawable = it,
            )
            posterBinding?.libShareThemeNoBookPosterBg?.loadSrcImage(
                url = coverUrl ?: "",
                placeDrawable = it,
                errorDrawable = it,
            )
        }

        childBinding?.libShareDialogShareCommonTopFrameClose?.setRepeatClickListener { dismiss() }
    }

    /**
     * 获取标准时间
     */
    private fun getStandTime(): Long {
        val timeDifference = Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
        return ((Calendar.getInstance().time.time / 1000L) - timeDifference).apply {
        }
    }

    override fun shareChannel(channel: String) {
    }

    /**
     * 获取分享内容图片
     */
    override fun getView2ShareImage(): Bitmap? {
        // 分享显示分享背景，因为微信不支持圆角图片，会有黑色背景
        posterBinding?.libShareThemeNoBookPosterBg?.visibility = View.VISIBLE
        posterBinding?.libShareThemeNoBookPosterBgBottom?.visibility = View.VISIBLE
        return BitmapUtil.loadBitmapFromView(posterBinding?.root)
    }

    override fun onDestroy() {
        childBinding = null
        posterBinding = null
        super.onDestroy()
    }
}