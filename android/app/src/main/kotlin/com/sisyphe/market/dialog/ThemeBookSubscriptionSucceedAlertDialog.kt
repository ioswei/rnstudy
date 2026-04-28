package com.sisyphe.market.dialog

import android.graphics.Color
import android.os.Bundle
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibMarketThemeBookAnimSubscriptionSucceedAlertViewBinding


/**
 * 主题找书-订阅弹框
 * 1 订阅成功
 */
class ThemeBookSubscriptionSucceedAlertDialog : BaseDialogFragment() {

    private lateinit var mBinding: LibMarketThemeBookAnimSubscriptionSucceedAlertViewBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mBinding = LibMarketThemeBookAnimSubscriptionSucceedAlertViewBinding.inflate(inflater, container, false)
        mBinding.libMarketThemeBookAnimSubscriptionSucceedAlertNowToSubscription.setOnClickListener {
            dismiss()
        }
        initView()
        return mBinding.root
    }


    private fun initView() {
        val title = "你可以在「我的主题」中查看你订阅的主题"
        val spannableString = SpannableString(title)
        spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#333333")), 4, 10, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        mBinding.libMarketThemeBookAnimSubscriptionSucceedAlertContent.text = spannableString
    }


    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    fun open(fm: FragmentManager) {
        show(fm, ThemeBookSubscriptionSucceedAlertDialog::class.simpleName)
    }


}