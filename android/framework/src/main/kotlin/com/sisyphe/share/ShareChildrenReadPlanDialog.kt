package com.sisyphe.share

import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.core.content.res.ResourcesCompat
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.Cache
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkShareDialogChildrenReadPlanBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.listener.ClickShareListener
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.urlDecode

/**
 * 少儿馆阅读计划分享
 */
class ShareChildrenReadPlanDialog @JvmOverloads constructor(
    private val data: ShareObject?,
    shareListener: ClickShareListener?,
    activity: AppCompatActivity,
    block: ((ShareEnum.DestType) -> Unit)? = null,
) : ShareFrameworkDialog(null, shareListener, activity, block) {

    private var customBinding: LibFrameworkShareDialogChildrenReadPlanBinding? = null

    override fun getCustomView(): View? {
        customBinding = LibFrameworkShareDialogChildrenReadPlanBinding.inflate(LayoutInflater.from(context))
        return customBinding?.root
    }

    override fun bandDataView() {
        customBinding?.libShareDialogShareReadPlanClose?.setRepeatClickListener {
            dialog?.dismiss()
        }

        customBinding?.libShareDialogShareReadPlanCover?.apply {
            setImageUrl(data?.normalObject?.coverUrl, null, null, from = 1)
            setScaleType(ImageView.ScaleType.CENTER_CROP)
        }

        customBinding?.libShareDialogShareReadUserName?.text = SpannableString(String.format("%s 推荐给你", Cache.userInfo?.nickName)).apply {
            setSpan(StyleSpan(Typeface.BOLD), 0, (Cache.userInfo?.nickName ?: "").length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
            setSpan(ForegroundColorSpan(Color.parseColor("#000000")), 0, (Cache.userInfo?.nickName ?: "").length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
        }

        customBinding?.libShareDialogShareReadPlanTitle?.text = data?.normalObject?.title
        customBinding?.libShareDialogShareReadPlanRightContent?.text = data?.normalObject?.authorPress

        customBinding?.libShareDialogShareReadPlanAvater?.loadSrcImage(
            url = Cache.userInfo?.avatarUrl ?: "",
            errorResource = R.drawable.lib_framework_man,
            placeResource = R.drawable.lib_framework_man
        )

        customBinding?.libShareDialogShareReadPlanLeftContent?.text = SpannableString(String.format("看看这个《%s》 ，适龄引导很关键！", data?.normalObject?.title ?: "")).apply {
            setSpan(StyleSpan(Typeface.BOLD), 4, (data?.normalObject?.title ?: "").length + 6, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
            setSpan(ForegroundColorSpan(Color.parseColor("#000000")), 4, (data?.normalObject?.title ?: "").length + 6, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
        }

        customBinding?.libShareDialogShareReadPlanTro?.apply {
            layoutParams = (layoutParams as LayoutParams).apply {
                width = screenWidth - 72f.roundPx()
            }
            text = SpannableString(String.format("「%s」 %s", data?.normalObject?.title ?: "", data?.normalObject?.desc)).apply {
                setSpan(StyleSpan(Typeface.BOLD), 0, (data?.normalObject?.title ?: "").length + 2, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                setSpan(ForegroundColorSpan(Color.parseColor("#000000")), 0, (data?.normalObject?.title ?: "").length + 2, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
            }
        }

        //5、处理二维码
        var shareUrl = data?.qrUrl ?: "" // 二维码地址
        if (shareUrl.isNotEmpty()) {
            shareUrl = shareUrl.urlDecode()
        }
        customBinding?.libFrameworkShareMarkQrImage?.setImageBitmap(createQR(false, shareUrl))

        setCustomBackground(local = ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_share_read_plan_bg, null))
    }


    /**
     * 获取分享内容图片
     */
    override fun getView2ShareImage(): Bitmap? {
        // 分享显示分享背景，因为微信不支持圆角图片，会有黑色背景
        customBinding?.libShareDialogShareReadPlanContainer?.setBackgroundColor(Color.parseColor("#C5A382"))
        customBinding?.libShareDialogShareReadPlanClose?.visibility = View.GONE
        return BitmapUtil.loadBitmapFromView(customBinding?.libShareDialogShareReadPlanContainer)
    }

    override fun onDestroy() {
        customBinding = null
        super.onDestroy()
    }
}