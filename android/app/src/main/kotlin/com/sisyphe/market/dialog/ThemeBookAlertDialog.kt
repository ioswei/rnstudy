package com.sisyphe.market.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibMarketThemeBookAnimAlertViewBinding



/**
 * 主题找书首页显示弹框
 */
class ThemeBookAlertDialog : BaseDialogFragment() {

    private var binding: LibMarketThemeBookAnimAlertViewBinding? = null
    private var mClickBtnListener: ClickBtnListener? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketThemeBookAnimAlertViewBinding.inflate(inflater, container, false)
        binding!!.libMarketThemeBookAnimAlertViewTextViewNowToBuy.setOnClickListener {
            mClickBtnListener?.click()
            dismiss()
        }
        this.dialog?.setOnDismissListener {
            dismiss()
            mClickBtnListener?.click()
        }
        return binding?.root
    }


    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }


    interface ClickBtnListener {
        fun click()
    }


    fun open(fm: FragmentManager, clickBtnListener: ClickBtnListener) {
        mClickBtnListener = clickBtnListener
        show(fm, ThemeBookAlertDialog::class.simpleName)
    }
}