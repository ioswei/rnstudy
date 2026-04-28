package com.sisyphe.share

import android.annotation.SuppressLint
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibShareDialogShareCommonTopFrameBinding
import com.sisyphe.framework.databinding.LibShareLayoutSisypheShareWinWillQuestionBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.view.AdaptionSizeTextView
import com.sisyphe.framework.view.MyRectangle
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.listener.ClickShareListener
import com.sisyphe.share.view.NumberImageView

class ShareWinWillQuestionDialog @JvmOverloads constructor(
    private val data: ShareObject?,
    shareListener: ClickShareListener?,
    activity: AppCompatActivity,
    block: ((ShareEnum.DestType) -> Unit)? = null,
) : ShareFrameworkDialog(null, shareListener, activity, block) {

    private var posterBinding: LibShareLayoutSisypheShareWinWillQuestionBinding? = null

    private var childBinding: LibShareDialogShareCommonTopFrameBinding? = null

    override fun getCustomView(): View? {
        childBinding = LibShareDialogShareCommonTopFrameBinding.inflate(LayoutInflater.from(context))
        return childBinding?.root
    }

    @SuppressLint("SetTextI18n")
    override fun bandDataView() {
        super.bandDataView()
        posterBinding = LibShareLayoutSisypheShareWinWillQuestionBinding.inflate(LayoutInflater.from(context))

        val posterLayoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT)
        childBinding?.libShareDialogShareCommonTopFrameView?.apply {
            removeAllViews()
            addView(posterBinding?.root, posterLayoutParams)
        }

        posterBinding?.root?.let {
            val mQrImage = it.findViewById<ImageView>(R.id.lib_framework_share_mark_qr_image)
            val numberImageView = it.findViewById<NumberImageView>(R.id.lib_mirror_item_win_will_question_number)
            val adaptionSizeTextView = it.findViewById<AdaptionSizeTextView>(R.id.lib_mirror_item_win_will_question_name)

            val imageViewContainer = it.findViewById<MyRectangle>(R.id.lib_mirror_item_win_will_image_container)
            val imageView = it.findViewById<ImageView>(R.id.lib_mirror_item_win_will_image)

            if (data?.normalObject?.coverUrl?.isNotEmpty() == true) {
                imageViewContainer.visibility = View.VISIBLE
                imageView.loadSrcImage(
                    url = data.normalObject.coverUrl,
                    placeResource = R.mipmap.lib_framework_pld_question_card,
                    errorResource = R.mipmap.lib_framework_pld_question_card,
                )
            } else {
                imageViewContainer.visibility = View.GONE
            }

            data?.normalObject?.title?.toInt()?.let { it1 -> numberImageView.setNumber(it1) }
            data?.normalObject?.desc?.let { it1 -> adaptionSizeTextView.setAdaptText(it1) }
            mQrImage.setImageBitmap(createQR(false, data?.qrUrl ?: ""))
            val mDrawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_share_win_will_shop_bg, null)
            setCustomBackground(local = mDrawable)
            childBinding?.libShareDialogShareCommonTopFrameClose?.setRepeatClickListener { dismiss() }
        }
    }

    /**
     * 获取分享内容图片
     */
    override fun getView2ShareImage(): Bitmap? {
        // 分享显示分享背景，因为微信不支持圆角图片，会有黑色背景
        posterBinding?.libShareWinWillQuestionBg?.visibility = View.VISIBLE
        posterBinding?.libShareWinWillQuestionBgBottom?.visibility = View.VISIBLE
        return BitmapUtil.loadBitmapFromView(posterBinding?.root)
    }

    override fun onDestroy() {
        childBinding = null
        posterBinding = null
        super.onDestroy()
    }
}