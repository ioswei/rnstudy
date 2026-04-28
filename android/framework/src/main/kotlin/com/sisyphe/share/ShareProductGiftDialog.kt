package com.sisyphe.share

import android.graphics.Bitmap
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.Cache
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibShareLayoutSisypheShareProductGiftBaseLayoutBinding
import com.sisyphe.framework.databinding.LibShareLayoutSisypheShareProductGiftBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.listener.ClickShareListener
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.urlDecode

/**
 * 商品详情分享（文创）
 * */
class ShareProductGiftDialog @JvmOverloads constructor(
    private val data: ShareObject?,
    private val picType: Int? = null,
    shareListener: ClickShareListener?,
    activity: AppCompatActivity,
    block: ((ShareEnum.DestType) -> Unit)? = null,
) : ShareFrameworkDialog(null, shareListener, activity, block) {


    private var childBinding: LibShareLayoutSisypheShareProductGiftBaseLayoutBinding? = null

    private var posterBinding: LibShareLayoutSisypheShareProductGiftBinding? = null

    override fun getCustomView(): View? {
        childBinding = LibShareLayoutSisypheShareProductGiftBaseLayoutBinding.inflate(
            LayoutInflater.from(context), null, false
        )
        initPosterView()
        return childBinding?.root
    }


    private fun initPosterView() {
        childBinding?.apply {
            libShareDialogPosterMainTitleBar.apply {
                layoutParams = (layoutParams as ConstraintLayout.LayoutParams).apply {
                    setMargins(0, statusBarHeight(), 0, 0)
                }
            }
            libShareDialogPosterMainClose.setRepeatClickListener {
                dismiss()
            }
        }

        binding?.libFrameworkShareCustomLayout?.setBackgroundColor(Color.parseColor("#65543E"))
    }

    override fun bandDataView() {
        posterBinding =
            LibShareLayoutSisypheShareProductGiftBinding.inflate(LayoutInflater.from(context))

        val posterLayoutParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.MATCH_PARENT,
            ConstraintLayout.LayoutParams.WRAP_CONTENT
        )
        childBinding?.libShareDialogShareCommonTopFrameView?.apply {
            removeAllViews()
            addView(posterBinding?.root, posterLayoutParams)
        }

        posterBinding?.libFrameworkLayoutSisypheShareProductGiftAvatar?.loadSrcImage(
            url = Cache.userInfo?.avatarUrl ?: "",
            errorResource = R.drawable.lib_framework_man,
            placeResource = R.drawable.lib_framework_man,
            radius = 16
        )
        val nickname = Cache.userInfo?.nickName
        if (true == nickname?.isNotEmpty()) {
            posterBinding?.libFrameworkLayoutSisypheShareProductGiftUsername?.text = nickname
        }

        //祝福语
        val description = data?.normalObject?.desc
        posterBinding?.libFrameworkLayoutSisypheShareProductGiftWishesView?.text =
            if (description == null || "null".equals(description, ignoreCase = true)) {
                ""
            } else {
                description
            }

        var shareUrl = data?.qrUrl ?: ""
        if (shareUrl.isNotEmpty()) {
            shareUrl = shareUrl.urlDecode()
        }

        createQR(isShowLogo = false, url = shareUrl, color = "#004F23").let {
            posterBinding?.libFrameworkShareMarkQrImage?.setImageBitmap(it)
        }

        //设置分享封面
        val coverImageUrl = data?.normalObject?.coverUrl

        posterBinding?.libFrameworkShareIcProductStationeryCoverImage?.apply {
            if (picType == 2) {
                setWeight(120.px(), 180.px())
            } else {
                setWeight(174.px(), 174.px())
            }
            val spuType = if (picType == 1) {
                3
            } else {
                1
            }
            setImageUrl(
                url = coverImageUrl,
                local = null,
                spuType = spuType,
                from = spuType,
                placeDrawableRes = R.mipmap.lib_framework_ic_book_right_angle_default,
                errorDrawableRes = R.mipmap.lib_framework_ic_book_right_angle_default
            )
            if (spuType == 1) {
                setBookCoverRadius(0f)
                setShadowCoverRadius(0f)
            } else {
                setBookCoverRadius(6f.px())
                setShadowCoverRadius(6f.px())
            }

            setScaleType(ImageView.ScaleType.CENTER_CROP)
            setShowPresale(false)
        }
    }

    override fun shareChannel(channel: String) {
    }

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