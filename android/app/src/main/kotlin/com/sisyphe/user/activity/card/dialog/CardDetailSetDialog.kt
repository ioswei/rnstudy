package com.sisyphe.user.activity.card.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.mobile.databinding.LibUserDialogCardDetailSetBinding

/**
 * 储值卡详情-设置
 */
class CardDetailSetDialog(
    private val cardEntity: StoredValueCardEntity? = null,
    private val backBlock: ((Int) -> Unit)? = null
) : BaseDialogFragment() {

    private var binding: LibUserDialogCardDetailSetBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserDialogCardDetailSetBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        initView()
    }

    private fun initView() {
        if (cardEntity?.certificateStatus == "NORMAL") {
            if (cardEntity.controlDetails?.filter { str -> str == "BLOCK" }.isNullOrEmpty()) {
                binding?.libUserDialogCardDetailSetModifyPassword?.visibility = View.VISIBLE
                binding?.libUserDialogCardDetailSetModifyPasswordLine?.visibility = View.VISIBLE
                binding?.libUserDialogCardDetailSetForgetPassword?.visibility = View.VISIBLE
                binding?.libUserDialogCardDetailSetForgetPasswordLine?.visibility = View.VISIBLE
            }

            if (!cardEntity.controlDetails?.filter { str -> str == "LOCK" }.isNullOrEmpty() &&
                cardEntity.controlDetails?.filter { str -> str == "BLOCK" }.isNullOrEmpty()
            ) {
                /*锁定且非冻结*/
                binding?.libUserDialogCardDetailSetLock?.visibility = View.VISIBLE
                binding?.libUserDialogCardDetailSetLockLine?.visibility = View.VISIBLE
            }

            when {
                cardEntity.controlDetails.isNullOrEmpty() -> {
                    binding?.libUserDialogCardDetailSetLoss?.apply {
                        text = "挂失"
                        visibility = View.VISIBLE
                    }
                    binding?.libUserDialogCardDetailSetLossLine?.visibility = View.VISIBLE
                }

                !cardEntity.controlDetails?.filter { str -> str == "LOSS" }.isNullOrEmpty() &&
                        cardEntity.controlDetails?.filter { str -> str == "BLOCK" }.isNullOrEmpty() -> {
                    /*挂失且非冻结*/
                    binding?.libUserDialogCardDetailSetLoss?.apply {
                        text = "解除挂失"
                        visibility = View.VISIBLE
                    }
                    binding?.libUserDialogCardDetailSetLossLine?.visibility = View.VISIBLE
                }

                else -> {
                    binding?.libUserDialogCardDetailSetLoss?.visibility = View.GONE
                    binding?.libUserDialogCardDetailSetLossLine?.visibility = View.GONE
                }
            }
            binding?.libUserDialogCardDetailSetUnbind?.visibility = View.VISIBLE
            binding?.libUserDialogCardDetailSetUnbindLine?.visibility = View.VISIBLE
        }
        binding?.libUserDialogCardDetailSetRecords?.visibility = View.VISIBLE

        binding?.libUserDialogCardDetailSetModifyPassword?.setRepeatClickListener {
            backBlock?.invoke(CLICK_MODIFY_PASSWORD)
        }
        binding?.libUserDialogCardDetailSetForgetPassword?.setRepeatClickListener {
            backBlock?.invoke(CLICK_FORGET_PASSWORD)
        }
        binding?.libUserDialogCardDetailSetLock?.setRepeatClickListener {
            backBlock?.invoke(CLICK_LOCK)
        }
        binding?.libUserDialogCardDetailSetLoss?.setRepeatClickListener {
            if (binding?.libUserDialogCardDetailSetLoss?.text.toString() == "挂失") {
                backBlock?.invoke(CLICK_LOSS)
            } else {
                backBlock?.invoke(CLICK_UN_LOSS)
            }
        }
        binding?.libUserDialogCardDetailSetUnbind?.setRepeatClickListener {
            backBlock?.invoke(CLICK_UNBIND)
        }
        binding?.libUserDialogCardDetailSetRecords?.setRepeatClickListener {
            backBlock?.invoke(CLICK_RECORDS)
        }
    }

    companion object {
        const val CLICK_MODIFY_PASSWORD = 0
        const val CLICK_FORGET_PASSWORD = 1
        const val CLICK_LOCK = 2
        const val CLICK_LOSS = 3
        const val CLICK_UN_LOSS = 6
        const val CLICK_UNBIND = 4
        const val CLICK_RECORDS = 5
    }

}