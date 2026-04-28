package com.sisyphe.order.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibOrderDialogReceivingStatusBinding
import com.sisyphe.toolkit.toast

/**
 * 选择收货状态
 */
class ReceivingStatusDialog(var selState: Int? = null, var clickBlock: ((Int) -> Unit)? = null) : BaseDialogFragment() {

    private var binding: LibOrderDialogReceivingStatusBinding? = null

    /**
     * 收货状态 0未收到货 1已收到货
     */
    private var selectStatus: Int? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderDialogReceivingStatusBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
    }

    private fun initView() {
        setView(selState)
        binding?.libOrderDialogReceivingStatusNo?.setRepeatClickListener {
            setView()
        }
        binding?.libOrderDialogReceivingStatusYes?.setRepeatClickListener {
            setView(1)
        }
        binding?.libOrderDialogReceivingStatusLose?.setRepeatClickListener {
            setView(3)
        }
        binding?.libOrderDialogReceivingStatusConfirm?.setRepeatClickListener {
            selectStatus?.let {
                clickBlock?.invoke(it)
            } ?: run {
                context?.toast("请选择货物状态")
            }
        }
    }

    private fun setView(status: Int? = 2) {
        status?.let {
            selectStatus = it
            binding?.libOrderDialogReceivingStatusYes?.isSelected = (it == 1)
            binding?.libOrderDialogReceivingStatusNo?.isSelected = (it == 2)
            binding?.libOrderDialogReceivingStatusLose?.isSelected = (it == 3)
        }
    }
}