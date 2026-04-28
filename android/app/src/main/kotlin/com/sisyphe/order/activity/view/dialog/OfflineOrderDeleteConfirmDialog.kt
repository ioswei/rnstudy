package com.sisyphe.order.activity.view.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibOrderDialogOfflineOrderDeleteConfirmBinding
import com.sisyphe.toolkit.roundPx
import kotlin.math.roundToInt

/**
 * 线下订单删除提示框
 *
 * 父页面 @see [com.sisyphe.order.activity.view.OfflineOrderDetailActionButtonView]
 */
class OfflineOrderDeleteConfirmDialog : BaseDialogFragment() {

    private var binding: LibOrderDialogOfflineOrderDeleteConfirmBinding? = null

    private val widgetWidth = screenWidth - 104.roundPx()

    private var onSureClick: () -> Unit = {}

    fun setOnSureClick(onSureClick: () -> Unit) {
        this.onSureClick = onSureClick
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderDialogOfflineOrderDeleteConfirmBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libOrderDialogOfflineOrderDeleteConfirmCancelButton?.setRepeatClickListener {
            dismiss()
        }
        binding?.libOrderDialogOfflineOrderDeleteConfirmSureButton?.setRepeatClickListener {
            dismiss()
            onSureClick()
        }
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getWidth(): Int {
        return widgetWidth
    }

    override fun getHeight(): Int {
        return (widgetWidth / 1.29).roundToInt()
    }

    fun open(fm: FragmentManager) {
        show(fm, OfflineOrderDeleteConfirmDialog::class.simpleName)
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }
}