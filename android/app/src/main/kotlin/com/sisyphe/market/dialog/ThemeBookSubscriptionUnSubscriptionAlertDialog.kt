package com.sisyphe.market.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.click.click
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibMarketThemeBookAnimSubscriptionUnSubscriptionAlertViewBinding


/**
 * 主题找书
 * 取消订阅
 */
class ThemeBookSubscriptionUnSubscriptionAlertDialog : BaseDialogFragment() {


    private lateinit var mBinding: LibMarketThemeBookAnimSubscriptionUnSubscriptionAlertViewBinding
    private var mCallback: ThemeBookSubscriptionClick? = null


    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mBinding = LibMarketThemeBookAnimSubscriptionUnSubscriptionAlertViewBinding.inflate(inflater, container, false)
        initView()
        return mBinding.root
    }


    private fun initView() {

        mBinding.libMarketThemeBookAnimSubscriptionUnSubscriptionAlertViewViewTextViewNowToExit.click {
            dismiss()
        }

        mBinding.libMarketThemeBookAnimSubscriptionUnSubscriptionAlertViewViewTextViewNowToBuy.setOnClickListener {
            mCallback?.clickUnSubscription()
            dismiss()
        }
    }


    /**
     * 主动点击
     */
    interface ThemeBookSubscriptionClick {
        fun clickUnSubscription()
    }


    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    fun open(fm: FragmentManager, themeBookSubscriptionClick: ThemeBookSubscriptionClick?) {
        mCallback = themeBookSubscriptionClick
        show(fm, ThemeBookSubscriptionUnSubscriptionAlertDialog::class.simpleName)
    }


}