package com.sisyphe.share

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.authorization.GenderCode
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.Cache
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibShareDialogShareCommonTopFrameBinding
import com.sisyphe.framework.databinding.LibShareLayoutPrincePosterBinding
import com.sisyphe.framework.image.blurSrcImage
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.listener.ClickShareListener
import com.sisyphe.toolkit.urlDecode

class SharePrinceDialog(
    private val data: ShareObject?,
    shareListener: ClickShareListener?,
    activity: AppCompatActivity,
    block: ((ShareEnum.DestType) -> Unit)? = null,
) : ShareFrameworkDialog(null, shareListener, activity, block) {

    private var childBinding: LibShareDialogShareCommonTopFrameBinding? = null

    private var posterBinding: LibShareLayoutPrincePosterBinding? = null

    override fun getCustomView(): View? {
        childBinding = LibShareDialogShareCommonTopFrameBinding.inflate(LayoutInflater.from(context))
        return childBinding?.root
    }

    override fun bandDataView() {
        posterBinding = LibShareLayoutPrincePosterBinding.inflate(LayoutInflater.from(context))

        val posterLayoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
        childBinding?.libShareDialogShareCommonTopFrameView?.apply {
            removeAllViews()
            addView(posterBinding?.root, posterLayoutParams)
        }

        Cache.userInfo?.let { userInfo ->
            val defaultAvatarDrawable = if (GenderCode.FEMALE == userInfo.gender) {
                ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_woman, null)
            } else {
                ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_man, null)
            }
            if (userInfo.avatarUrl == "null") {
                posterBinding?.libSharePrinceUserImage?.setImageDrawable(defaultAvatarDrawable)
            } else {
                defaultAvatarDrawable?.let {
                    posterBinding?.libSharePrinceUserImage?.loadSrcImage(
                        url = userInfo.avatarUrl ?: "",
                        errorDrawable = it,
                        placeDrawable = it
                    )
                }
            }
            val name = userInfo.nickName
            val phone = userInfo.phone
            //昵称数据
            if (name == null || name.isEmpty()) {
                if ((phone?.length ?: 0) >= 12) {
                    posterBinding?.libSharePrinceUserName?.textSize = 14f
                } else {
                    posterBinding?.libSharePrinceUserName?.textSize = 15f
                }
                posterBinding?.libSharePrinceUserName?.text = String.format("%s", phone)
            } else {
                if (name.length >= 12) {
                    posterBinding?.libSharePrinceUserName?.textSize = 14f
                } else {
                    posterBinding?.libSharePrinceUserName?.textSize = 15f
                }
                posterBinding?.libSharePrinceUserName?.text = String.format("%s", name)
            }
        } ?: let {
            posterBinding?.libSharePrinceUserImage?.setImageResource(R.drawable.lib_framework_man)
        }

        posterBinding?.libSharePrinceTitle?.text = data?.normalObject?.title

        var shareUrl = data?.qrUrl ?: ""
        if (shareUrl.isNotEmpty()) {
            shareUrl = shareUrl.urlDecode()
        }
        posterBinding?.libSharePrinceQrImage?.setImageBitmap(createQR(false, shareUrl))

        childBinding?.libShareDialogShareCommonTopFrameClose?.setRepeatClickListener { dismiss() }
        data?.normalObject?.coverUrl?.let {
            //设置分享封面
            binding?.libShareIvBg?.visibility = View.VISIBLE
            binding?.libFrameworkShareBlurLayout?.visibility = View.GONE
            displayImage(it)
        }
    }

    private fun displayImage(url: String) {
        binding?.libShareIvBg?.blurSrcImage(
            url = url,
            placeResource = R.drawable.lib_share_prince_dialog_bg_blur,
            errorResource = R.drawable.lib_share_prince_dialog_bg_blur,
            blurRadius = 25,
            scale = 4,
        )

        posterBinding?.libSharePrinceBg?.loadSrcImage(
            url = url,
            placeResource = R.drawable.lib_share_prince_dialog_bg_blur,
            errorResource = R.drawable.lib_share_prince_dialog_bg_blur
        )
    }

    override fun shareChannel(channel: String) {}

    /**
     * 获取分享内容图片
     */
    override fun getView2ShareImage(): Bitmap? {
        // 分享显示分享背景，因为微信不支持圆角图片，会有黑色背景
        return BitmapUtil.loadBitmapFromView(posterBinding?.root)
    }

    override fun onDestroy() {
        childBinding = null
        posterBinding = null
        super.onDestroy()
    }
}