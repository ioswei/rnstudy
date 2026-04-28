package com.sisyphe.mirror.fragment.view

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.databinding.LibMirrorLayoutCampaignStoreViewBinding

/**
 * 镜像店30周年详情展开收起的样式布局
 */
class MirrorCampaignStoreView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var mIsCollapsed = true
    private val mBinding = LibMirrorLayoutCampaignStoreViewBinding.inflate(LayoutInflater.from(context), this, true)
    private var mCallback: SetSpreadCallback? = null

    init {
        initView()
    }

    private fun initView() {
        mBinding.libMirrorLayoutCampaignStoreViewSpread.setOnClickListener {
            if (mIsCollapsed) {
                mBinding.libMirrorLayoutCampaignStoreViewSpread.text = "收起"
                mIsCollapsed = false
                mBinding.libMirrorLayoutCampaignStoreViewIntroductionContent.maxLines = Int.MAX_VALUE
            } else {
                mBinding.libMirrorLayoutCampaignStoreViewSpread.text = "展开"
                mIsCollapsed = true
                mBinding.libMirrorLayoutCampaignStoreViewIntroductionContent.maxLines = 4
            }

            //加延迟的原因是调用方有个高度计算，页面没渲染出来的高度是不正确的
            Handler(Looper.getMainLooper()).postDelayed({
                mCallback?.isOpen(mIsCollapsed)
            }, 200)
        }

        if (mIsCollapsed) {
            mBinding.libMirrorLayoutCampaignStoreViewSpread.text = "展开"
            mBinding.libMirrorLayoutCampaignStoreViewIntroductionContent.maxLines = 4
            return
        }
        mBinding.libMirrorLayoutCampaignStoreViewSpread.text = "收起"
        mBinding.libMirrorLayoutCampaignStoreViewIntroductionContent.maxLines = Int.MAX_VALUE
    }


    fun setContent(content: String) {
        mBinding.libMirrorLayoutCampaignStoreViewIntroductionContent.text = content
        if (mBinding.libMirrorLayoutCampaignStoreViewIntroductionContent.lineCount < 4) {
            mBinding.libMirrorLayoutCampaignStoreViewSpread.visibility = View.GONE
        }
    }


    fun setSpreadListener(callback: SetSpreadCallback) {
        mCallback = callback
    }


    interface SetSpreadCallback {
        fun isOpen(isOpen: Boolean)

    }

}