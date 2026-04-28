package com.sisyphe.order.activity.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.gaea.viewModel.WorkManagerViewModel
import com.sisyphe.gaea.pojo.order.response.ExpressListResponse
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.view.adapter.ExpressListAdapter
import com.sisyphe.mobile.databinding.LibOrderDialogSelectExpressBottomSheetBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SelectExpressBottomSheetDialog(private val block: (ExpressListResponse.ExpressInfo) -> Unit) : BottomSheetDialogFragment() {

    private val workManagerViewModel: WorkManagerViewModel by viewModels()

    private var behavior: BottomSheetBehavior<FrameLayout>? = null

    private var bottomSheet: FrameLayout? = null

    private var binding: LibOrderDialogSelectExpressBottomSheetBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderDialogSelectExpressBottomSheetBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as BottomSheetDialog?
        bottomSheet = dialog!!.delegate.findViewById(R.id.design_bottom_sheet)
        if (bottomSheet != null) {
            val layoutParams: CoordinatorLayout.LayoutParams = bottomSheet!!.layoutParams as CoordinatorLayout.LayoutParams
            layoutParams.height = getHeight()
            bottomSheet!!.layoutParams = layoutParams
            behavior = BottomSheetBehavior.from(bottomSheet!!)
            behavior!!.peekHeight = getHeight()
            // 初始为展开状态
            behavior!!.state = BottomSheetBehavior.STATE_EXPANDED
        }
    }

    override fun getTheme(): Int {
        return R.style.lib_framework_bottom_sheet_dialog_anim_style
    }

    private fun getHeight(): Int {
        return resources.displayMetrics.heightPixels / 2
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        workManagerViewModel.getExpressList().observe(viewLifecycleOwner) {
            val response = it.response
            if (null != response) {
                getExpressListSuccess(response)
            }
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun getExpressListSuccess(response: ExpressListResponse) {
        binding?.libOrderDialogSelectExpressBottomSheetRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = ExpressListAdapter(response.data) {
                dismiss()
                block(it)
            }
        }
    }

}