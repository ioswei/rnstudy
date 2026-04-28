package com.sisyphe.mirror.view

import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.pocket.doraemon.screenHeight
import com.scwang.smart.refresh.layout.SmartRefreshLayout
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.gaea.pojo.market.response.MarketProductResponse
import com.sisyphe.gaea.pojo.mirror.request.MirrorStoreNewRequest
import com.sisyphe.mobile.R
import com.sisyphe.mirror.adapter.StoreDynamicDetailAdapter
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.databinding.LibMirrorLayoutDynamicViewBinding
import com.sisyphe.toolkit.isNavigationBarExist
import com.sisyphe.toolkit.roundDp
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class DynamicDetailDialog @JvmOverloads constructor(
    private val activity: AppCompatActivity,
    private val manager: FragmentManager,
    private val productViewModel: ProductViewModel,
    private val shoppingCartViewModel: ShoppingCartViewModel,
    private val isCanceledOnTouchOutside: Boolean = true,
    private var stationCode: String? = "",
    private var arrivalTime: String? = " "
) : BottomSheetDialogFragment() {

    private var binding: LibMirrorLayoutDynamicViewBinding? = null

    private val mirrorViewModel: MirrorViewModel by viewModels()

    @Inject
    lateinit var mirrorDetailViewModel: MirrorDetailViewModel

    @Inject
    lateinit var mAdapter: StoreDynamicDetailAdapter

    private var pageNum = 1

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMirrorLayoutDynamicViewBinding.inflate(layoutInflater, container, false)
        return binding?.root
    }

    override fun onStart() {
        super.onStart()
        val dialog = dialog as BottomSheetDialog
        val bottomSheet = dialog.delegate.findViewById<View>(R.id.design_bottom_sheet)
        bottomSheet?.layoutParams?.height = screenHeight
        val view = view
        view?.post {
            val parent = view.parent as View
            val params = parent.layoutParams as CoordinatorLayout.LayoutParams
            val behavior = params.behavior
            val bottomSheetBehavior = behavior as BottomSheetBehavior<*>?
            bottomSheetBehavior?.peekHeight = view.measuredHeight
        }

        if ("HUAWEI" != Build.BRAND) {
            if (isNavigationBarExist(activity)) {
                val layoutParams = binding?.recyclerView?.layoutParams as SmartRefreshLayout.LayoutParams

                binding?.recyclerView?.layoutParams = layoutParams.apply {
                    setMargins(0, 0, 0, 32f.roundDp())
                }
            }
        }
    }

    override fun getTheme(): Int {
        return R.style.lib_share_custom_dialog_new
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        dialog?.setCanceledOnTouchOutside(isCanceledOnTouchOutside)
        dialog?.window?.setWindowAnimations(R.style.lib_share_animation)
        initView()
    }

    fun open(fragmentManager: FragmentManager) {
        show(fragmentManager, SisypheFragmentDialog::class.java.simpleName)
    }

    private fun initView() {
        initFailedView()
        arrivalTime?.let {
            if (it.split("-").size > 2) {
                binding?.title?.text = "${it.split("-")[0]}.${it.split("-")[1]}.${it.split("-")[2]} 上新"
            } else {
                binding?.title?.text = "$it 上新"
            }
        }

        binding?.recyclerView?.apply {
            mAdapter.storeCurrentCode = stationCode
            mAdapter.fragmentManager = manager
            mAdapter.productViewModel = productViewModel
            mAdapter.shoppingCartViewModel = shoppingCartViewModel
            mAdapter.mirrorViewModel = mirrorViewModel
            adapter = mAdapter.apply {
                sourceName = "镜像店动态页弹窗"
            }
            layoutManager =
                LinearLayoutManager(activity, RecyclerView.VERTICAL, false)
        }
        mAdapter.setClickBlock { _, _, _ ->
            dismiss()
        }
        binding?.vClose?.setRepeatClickListener {
            dismiss()
        }
        binding?.smartRefresh?.setEnableRefresh(false)
        binding?.smartRefresh?.setOnLoadMoreListener {
            loadData()
        }
        loadData()
    }

    private fun loadData() {
        val requestEntity = MirrorStoreNewRequest(
            stationCode = stationCode,
            arrivalDate = arrivalTime,
            pageNum = pageNum,
            pageSize = 10
        )
        mirrorDetailViewModel.getStoreNewsDetail(requestEntity).observe(this) {
            if (it.response != null) {
                getSuccess(it.response)
            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    private fun getSuccess(response: MarketProductResponse?) {
        val dataEntity = response?.data
        if (dataEntity == null) {
            onFailed(FailedView.V2_NO_DATA)
            return
        }
        onFailed(FailedView.FAILED_NORMAL)
        if (dataEntity.total > 10 * pageNum) {
            binding?.smartRefresh?.setEnableLoadMore(true)
        } else {
            binding?.smartRefresh?.setEnableLoadMore(false)
        }
        if (pageNum == 1) {
            if (binding?.smartRefresh != null) {
                binding?.smartRefresh?.finishRefresh()
            }
            mAdapter.insertData(dataEntity.records)
        } else {
            if (binding?.smartRefresh != null) {
                binding?.smartRefresh?.finishLoadMore()
            }
            if (dataEntity.records.size > 0) {
                mAdapter.addData(dataEntity.records)
            }
        }
        pageNum++
    }

    private fun initFailedView() {
        binding?.libMirrorActivityWinWillProductsEmptyView?.setRefreshShow(true)
        binding?.libMirrorActivityWinWillProductsEmptyView?.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                pageNum = 1
                loadData()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (!activity.networkAvailable()) {
            /*没有网络*/
            binding?.libMirrorActivityWinWillProductsEmptyView?.setFailedType(FailedView.V2_NET_FAIL)
            requireContext().toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (binding?.recyclerView?.adapter?.itemCount == 0) {
                binding?.libMirrorActivityWinWillProductsEmptyView?.setFailedType(failType)
            } else {
                binding?.libMirrorActivityWinWillProductsEmptyView?.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }

}