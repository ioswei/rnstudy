package com.sisyphe.mobile.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.poseidon.Poseidon
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.gaea.pojo.response.AdConfigResponse
import com.sisyphe.mobile.databinding.LayoutAdBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.grayscaleFilter
import com.troy.Trojan
import java.util.Calendar

/**
 * 开屏广告页面
 *
 *- 周期：广告周期内显示广告，到期后无广告
 *- 次数：每天首次展示开机屏广告，展示后当天后不再出现（杀进程不考虑）
 *- 时长：开机屏广告 3s，点击跳过广告可以跳过
 */

class AdView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private var mBinding = LayoutAdBinding.inflate(LayoutInflater.from(context), this, true)

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    fun setViewData(associatedWordEntity: AdConfigResponse.AssociatedWordEntity, adViewListener: AdViewListener) {
        setHasShowingAd()

        if (Poseidon.getBoolean(CommonConstant.SpKey.SYSTEM_IS_GRAY_STYLE)) {
            mBinding.activityScreenAdvertising.grayscaleFilter()
        }

        associatedWordEntity.let {
            //广告显示
            val imagePath = it.operationPositionPatternUrl

            mBinding.activityScreenAdvertisingBg.loadSrcImage(imagePath)

            //文案显示
            if (it.buttonCopy.isEmpty() || it.linkType.isEmpty()) {
                mBinding.activityScreenAdvertisingTitle.visibility = View.GONE
            } else {
                mBinding.activityScreenAdvertisingTitle.text = it.buttonCopy
                mBinding.activityScreenAdvertisingTitle.visibility = View.VISIBLE
            }
        }

        //倒计时按钮
        mBinding.activityScreenAdvertisingCountDownView.setClickListener(object : AdCountdownView.ClickListener {
            override fun clickCallback() {
                adViewListener.dismiss()
            }
        })

        //页面跳转
        mBinding.activityScreenAdvertisingTitle.setOnClickListener {
            jumpNewAction(
                linkType = associatedWordEntity.linkType,
                skipName = associatedWordEntity.skipName,
                skipValue = associatedWordEntity.skipValue,
                subSkipType = associatedWordEntity.subSkipType,
                subSkipValue = associatedWordEntity.subSkipValue
            )
        }
    }


    /**
     * 广告状态位修改
     * 1: 当天是否已经显示过广告
     * 2：是否已经更新过一天
     */
    private fun setHasShowingAd() {
        // 获取当前的日期
        val calendar: Calendar = Calendar.getInstance()
        val dayOfMonth: Int = calendar.get(Calendar.DAY_OF_MONTH)
        Poseidon.putInt(CommonConstant.SpKey.HAS_SHOW_AD_DAY, dayOfMonth)
        trojan.debug("ScreenAdvertisingActivity dayOfMonth=$dayOfMonth")
    }


    interface AdViewListener {
        fun dismiss()
    }


}