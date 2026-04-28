package com.sisyphe.share

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibShareDialogShareCommonTopFrameBinding
import com.sisyphe.framework.databinding.LibShareLayoutSisypheShareTravelShopBinding
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.listener.ClickShareListener

class ShareTravelShopDialog @JvmOverloads constructor(
    private val data: ShareObject?,
    shareListener: ClickShareListener?,
    activity: AppCompatActivity,
    block: ((ShareEnum.DestType) -> Unit)? = null,
) : ShareFrameworkDialog("#383838", shareListener, activity, block) {

    private var childBinding: LibShareDialogShareCommonTopFrameBinding? = null

    private var posterBinding: LibShareLayoutSisypheShareTravelShopBinding? = null

    override fun getCustomView(): View? {
        childBinding = LibShareDialogShareCommonTopFrameBinding.inflate(LayoutInflater.from(context))
        return childBinding?.root
    }

    override fun bandDataView() {
        posterBinding = LibShareLayoutSisypheShareTravelShopBinding.inflate(LayoutInflater.from(context))

        val posterLayoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
        childBinding?.libShareDialogShareCommonTopFrameView?.apply {
            removeAllViews()
            addView(posterBinding?.root, posterLayoutParams)
        }

        val title = data?.normalObject?.title
        val description = data?.normalObject?.desc
        posterBinding?.libShareMirrorDialogShopNameTv?.text = title
        posterBinding?.libShareMirrorDialogShopAddressTv?.text = String.format("$description")
        posterBinding?.libFrameworkShareMarkQrImage?.setImageBitmap(createQR(false, data?.qrUrl ?: ""))

        childBinding?.libShareDialogShareCommonTopFrameClose?.setRepeatClickListener { dismiss() }
    }

    /**
     * 获取分享内容图片
     */
    override fun getView2ShareImage(): Bitmap? {
        // 分享显示分享背景，因为微信不支持圆角图片，会有黑色背景
        posterBinding?.libShareMirrorBg?.visibility = View.VISIBLE
        posterBinding?.libShareMirrorBgBottom?.visibility = View.VISIBLE
        return BitmapUtil.loadBitmapFromView(posterBinding?.root)
    }

    override fun onDestroy() {
        posterBinding = null
        childBinding = null
        super.onDestroy()
    }
}