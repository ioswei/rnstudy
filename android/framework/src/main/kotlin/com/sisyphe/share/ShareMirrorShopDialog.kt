package com.sisyphe.share

import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.R
import com.sisyphe.framework.StoreTypeEnum
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibShareDialogShareCommonTopFrameBinding
import com.sisyphe.framework.databinding.LibShareLayoutSisypheShareMirrorShopBinding
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.listener.ClickShareListener

/**
 *Created by chm
 *on 2021/3/22
 */
class ShareMirrorShopDialog(
    private val data: ShareObject?,
    shareListener: ClickShareListener?,
    activity: AppCompatActivity,
    block: ((ShareEnum.DestType) -> Unit)? = null,
) : ShareFrameworkDialog("#2c2c2c", shareListener, activity, block) {

    private var childBinding: LibShareDialogShareCommonTopFrameBinding? = null

    override fun getCustomView(): View? {
        childBinding = LibShareDialogShareCommonTopFrameBinding.inflate(LayoutInflater.from(context))
        return childBinding?.root
    }

    private var posterBinding: LibShareLayoutSisypheShareMirrorShopBinding? = null

    override fun bandDataView() {
        super.bandDataView()
        posterBinding = LibShareLayoutSisypheShareMirrorShopBinding.inflate(LayoutInflater.from(context))

        val posterLayoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
        childBinding?.libShareDialogShareCommonTopFrameView?.apply {
            removeAllViews()
            addView(posterBinding?.root, posterLayoutParams)
        }

        val title = data?.normalObject?.title
        val description = data?.normalObject?.desc
        posterBinding?.libShareMirrorDialogShopNameTv?.text = title
        posterBinding?.libShareMirrorDialogShopAddressTv?.text = String.format("%s", description)
        posterBinding?.libFrameworkShareMarkQrImage?.setImageBitmap(createQR(false, data?.qrUrl ?: ""))

        when (data?.normalObject?.mirrorType) {
            StoreTypeEnum.SourceType.Red -> {
                posterBinding?.libShareMirrorCoverImage?.setImageResource(R.mipmap.lib_mirror_ic_share_red)
            }

            StoreTypeEnum.SourceType.Black -> {
                posterBinding?.libShareMirrorCoverImage?.setImageResource(R.mipmap.lib_mirror_ic_share_black)
            }

            else -> {
                posterBinding?.libShareMirrorCoverImage?.setImageResource(R.mipmap.lib_mirror_ic_share_green)
            }
        }

        childBinding?.libShareDialogShareCommonTopFrameClose?.setRepeatClickListener { dismiss() }
    }

    /**
     * 获取分享内容图片
     */
    override fun getView2ShareImage(): Bitmap? {
        // 分享显示分享背景，因为微信不支持圆角图片，会有黑色背景
        posterBinding?.libShareMirrorShopBg?.visibility = View.VISIBLE
        return BitmapUtil.loadBitmapFromView(posterBinding?.root)
    }

    override fun onDestroy() {
        posterBinding = null
        super.onDestroy()
    }
}