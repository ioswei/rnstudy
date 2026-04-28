package com.sisyphe.framework.view

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.viewModels
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.gaea.viewModel.WorkManagerViewModel
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkAddressDialogSelectCityBinding
import com.sisyphe.framework.widget.AddressPickerView
import dagger.hilt.android.AndroidEntryPoint

/**
 * 由于是使用Dialog实现，所以不可以添加其他的fragment
 */
@AndroidEntryPoint
class CitySlidDialogFragment(
    private val provinceCode: String?,
    private val cityCode: String?,
    private val areaCode: String?,
    private val iDialogResultListener: IDialogResultListener<String>,
    private val isShowArea: Boolean = true,
    private val titleStr: String? = null
) : BottomSheetDialogFragment(), View.OnClickListener {

    private var dialog: MyDialog? = null

    private val workManagerViewModel: WorkManagerViewModel by viewModels()

    private var binding: LibFrameworkAddressDialogSelectCityBinding? = null

    override fun onCreateDialog(savedInstanceState: Bundle?): Dialog {
        return MyDialog(context, theme).also { dialog = it }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibFrameworkAddressDialogSelectCityBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        workManagerViewModel.getAddressList().observe(viewLifecycleOwner) {
            val data = it.response
            if (null != data) {
                val addressPickerView = view.findViewById<AddressPickerView>(R.id.picker_view)
                addressPickerView.insertData(data.data, isShowArea)
                addressPickerView.setCode(provinceCode, cityCode, areaCode)
                addressPickerView.setOnSelectAddressCallBack { address ->
                    iDialogResultListener.onDataResult(address)
                    dismiss()
                }
            }
        }
        binding?.libFrameworkAddressDialogSelectCityTitle?.apply {
            text = if (titleStr.isNullOrEmpty()) {
                "选择地区"
            } else {
                titleStr
            }
        }

        //去掉父布局的背景
        val parent = view.parent as View
        parent.setBackgroundColor(Color.TRANSPARENT)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.iv_close -> dialog?.cancel()
            else -> {
            }
        }
    }

    private inner class MyDialog(context: Context?, theme: Int) :
        BottomSheetDialog(context!!, theme) {

        override fun cancel() {
            val behavior: BottomSheetBehavior<*> = behavior
            if (behavior.state == BottomSheetBehavior.STATE_HIDDEN) {
                super.cancel()
            } else {
                behavior.setState(BottomSheetBehavior.STATE_HIDDEN)
            }
        }

        override fun onStart() {
            setup()
            super.onStart()
            val behavior: BottomSheetBehavior<*> = behavior
            view?.postDelayed(
                { behavior.setState(BottomSheetBehavior.STATE_EXPANDED) },
                300
            )
        }

        private fun setup() {
            val behavior: BottomSheetBehavior<*> = behavior
            behavior.skipCollapsed = true
            behavior.peekHeight = 0
        }
    }

    interface IDialogResultListener<T> {
        fun onDataResult(result: T)
    }
}
