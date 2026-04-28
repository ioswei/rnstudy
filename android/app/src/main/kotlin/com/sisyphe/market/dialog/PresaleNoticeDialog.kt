package com.sisyphe.market.dialog

import android.os.Bundle
import android.view.*
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.gaea.viewModel.MarketViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.market.request.PresaleRemindRequest
import com.sisyphe.mobile.databinding.LibMarketDialogPresaleNoticeBinding
import com.sisyphe.toolkit.toast

class PresaleNoticeDialog : BaseDialogFragment() {

    private lateinit var binding: LibMarketDialogPresaleNoticeBinding

    private val marketViewModel: MarketViewModel by viewModels()

    private var onSure: (isRemind: Boolean) -> Unit = {}

    private var onRefresh: () -> Unit = {}

    fun setOnActionListener(onSure: (isRemind: Boolean) -> Unit = {}, onRefresh: () -> Unit = {}) {
        this.onSure = onSure
        this.onRefresh = onRefresh
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = LibMarketDialogPresaleNoticeBinding.inflate(inflater, container, false)
        return binding.root
    }

    fun show(manager: FragmentManager) {
        val ft = manager.beginTransaction()
        if (this.isAdded || manager.findFragmentByTag(javaClass.name) != null) {
            ft.remove(this).commitAllowingStateLoss()
        }
        ft.add(this, System.currentTimeMillis().toString())
        ft.commitAllowingStateLoss()
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        initView()
    }

    private fun initView() {
        val isRemind = arguments?.getBoolean("isRemind", false) ?: false
        val spuCode = arguments?.getString("spuCode", "") ?: ""
        if (!isRemind) {
            binding.libMarketDialogPresaleNoticeTitle.text = "开售提醒"
            binding.libMarketDialogPresaleNoticeContent.text = "预售开始时，通知我"
        } else {
            binding.libMarketDialogPresaleNoticeTitle.text = "取消提醒"
            binding.libMarketDialogPresaleNoticeContent.text = "取消后，将不接收预售开始提醒通知"
        }
        binding.libMarketDialogPresaleNoticeCancel.setRepeatClickListener {
            dismiss()
        }
        binding.libMarketDialogPresaleNoticeSure.setRepeatClickListener {
            marketViewModel.presaleRemind(PresaleRemindRequest(spuCode)).observe(viewLifecycleOwner) {
                val errorResponse = it.errorResponse
                if (errorResponse != null) {
                    when (errorResponse.errorType) {
                        200102, 200105 -> {
                            onRefresh()
                        }
                    }
                    context?.toast(errorResponse.errorMessage)
                } else {
                    onSure(it.response?.data ?: isRemind)
                }
                dismiss()
            }
        }
    }

    override fun getAnimationRes(): Int {
        return -1
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getWidth(): Int {
        return WindowManager.LayoutParams.WRAP_CONTENT
    }
}