package com.sisyphe.market.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.click.click
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibMarketThemeBookAnimExitAlertViewBinding


/**
 * 主题找书主页-退出弹框
 */
class ThemeSearchBookExitAlertDialog : BaseDialogFragment() {

    private lateinit var mBinding: LibMarketThemeBookAnimExitAlertViewBinding
    private var mCallback: ThemeBookExitClick? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mBinding = LibMarketThemeBookAnimExitAlertViewBinding.inflate(inflater, container, false)
        initView()
        return mBinding.root
    }

    private fun initView() {
        mBinding.libMarketThemeBookAnimAlertViewTextviewExit.setOnClickListener {
            mCallback?.clickExit()
            dismiss()
        }

        mBinding.libMarketThemeBookAnimAlertViewTextviewCancel.setOnClickListener {
            dismiss()
        }

    }

    interface ThemeBookExitClick {
        fun clickExit()
    }


    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    fun open(fm: FragmentManager, themeBookSubscriptionClick: ThemeBookExitClick?) {
        mCallback = themeBookSubscriptionClick
        show(fm, ThemeSearchBookExitAlertDialog::class.simpleName)
    }


}