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
import com.sisyphe.mobile.databinding.LibMarketThemeBookAnimSubscriptionAlertViewBinding


/**
 * 主题找书-订阅弹框
 */
class ThemeBookSubscriptionAlertDialog : BaseDialogFragment() {

    private lateinit var mBinding: LibMarketThemeBookAnimSubscriptionAlertViewBinding
    private var mCallback: ThemeBookSubscriptionClick? = null
    private var mTitle = ""


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mBinding = LibMarketThemeBookAnimSubscriptionAlertViewBinding.inflate(inflater, container, false)
        initView()
        return mBinding.root
    }


    private fun initView() {
        val title = String.format("你想订阅「%s」吗？", mTitle)
        val spannableString = SpannableString(title)
        spannableString.setSpan(ForegroundColorSpan(Color.parseColor("#333333")), 4, 6 + mTitle.length, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
        mBinding.libMarketThemeBookAnimAlertViewTextViewContent2.text = spannableString
        mBinding.libMarketThemeBookAnimAlertViewTextViewNowToExit.setOnClickListener {
            mCallback?.clickExit()
            dismiss()
        }

        mBinding.libMarketThemeBookAnimAlertViewTextViewNowToBuy.setOnClickListener {
            mCallback?.clickSubscription()
            dismiss()
        }
    }


    /**
     * 主动点击
     */
    interface ThemeBookSubscriptionClick {

        fun clickExit()
        fun clickSubscription()

    }


    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    fun open(fm: FragmentManager, title: String = "", themeBookSubscriptionClick: ThemeBookSubscriptionClick?) {
        mCallback = themeBookSubscriptionClick
        this.mTitle = title
        show(fm, ThemeBookSubscriptionAlertDialog::class.simpleName)
    }


}