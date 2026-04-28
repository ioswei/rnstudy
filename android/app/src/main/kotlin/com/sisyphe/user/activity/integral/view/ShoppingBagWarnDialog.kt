package com.sisyphe.user.activity.integral.view

import android.content.Context
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.user.request.SetBatchIntegralProductPageRequest
import com.sisyphe.gaea.pojo.user.request.SetBatchIntegralProductPageRequest.productListItem
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagWarnListResponse
import com.sisyphe.user.activity.integral.adapter.ShoppingBagWarnAdapter
import com.sisyphe.mobile.databinding.LibUserViewShoppingBagWarnBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 积分兑换袋警告
 */
@AndroidEntryPoint
class ShoppingBagWarnDialog(
    private var onModifyListener: OnModifyListener,
    var list: ArrayList<UserIntegralShoppingBagWarnListResponse.ShoppingBagListInfo>,
) : BaseDialogFragment() {
    private lateinit var adapter: ShoppingBagWarnAdapter
    private lateinit var mBinding: LibUserViewShoppingBagWarnBinding

    @Inject
    lateinit var userViewModel: UserViewModel

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mBinding = LibUserViewShoppingBagWarnBinding.inflate(layoutInflater, container, false)
        initView()
        return mBinding.root
    }

    private fun initView() {
        adapter = ShoppingBagWarnAdapter()
        adapter.insertData(list)
        adapter.setContext(requireContext())
        mBinding.libUserViewShoppingBagWarnList.layoutManager = LinearLayoutManager(activity)
        mBinding.libUserViewShoppingBagWarnList.adapter = adapter
        mBinding.libUserViewShoppingBagWarnNotModify.setOnClickListener {
            dismiss()
        }
        mBinding.libUserViewShoppingBagWarnToModify.setOnClickListener {
            patchChangeGoodsCount()
        }
    }

    /**
     * 批量修改商品数量
     */
    private fun patchChangeGoodsCount() {
        val productList = arrayListOf<productListItem>()
        list.forEach {
            val data = productListItem(
                number = it.number, productCode = it.productCode,
                ruleId = it.stateInfoDTO?.ruleId ?: 0
            )
            productList.add(data)
        }

        val request = SetBatchIntegralProductPageRequest(productList)
        userViewModel.exchangePatchIntegralProductPage(request).observe(this) {
            val response = it.response
            if (null != response) {
                onModifyListener.onModify(list)
                dismiss()
            } else if (it.errorResponse != null) {
                Toast.makeText(requireContext(), it.errorResponse?.errorMessage, Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun getHeight(): Int {
        val smallHeight = dpToPx(requireContext(), 272f)
        val bigHeight = dpToPx(requireContext(), 480f)
        return if (list.size == 1) {
            smallHeight.toInt()
        } else {
            bigHeight.toInt()
        }
    }

    /**
     * 设置弹窗居中
     */
    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    fun open(fragmentManager: FragmentManager) {
        show(fragmentManager, SisypheFragmentDialog::class.java.simpleName)
    }


    interface OnModifyListener {
        fun onModify(list: ArrayList<UserIntegralShoppingBagWarnListResponse.ShoppingBagListInfo>)
    }

    private fun dpToPx(context: Context, dp: Float): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            dp,
            context.resources.displayMetrics
        )
    }


}