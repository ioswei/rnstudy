package com.sisyphe.order.activity.view.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.adapter.OfflineOrderDiscountDetailDialogAdapter
import com.sisyphe.mobile.databinding.LibOrderDialogOfflineOrderDiscountDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 优惠金额明细弹窗
 *
 * 父页面 @see [com.sisyphe.order.activity.view.OfflineOrderDetailDailyAccountView]
 *
 * 明细列表 @see [com.sisyphe.order.activity.adapter.OfflineOrderDiscountDetailDialogAdapter]
 */
@AndroidEntryPoint
class OfflineOrderDiscountDetailDialog(private val offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity) : BaseDialogFragment() {

    private var binding: LibOrderDialogOfflineOrderDiscountDetailBinding? = null

    @Inject
    lateinit var offlineOrderDiscountDetailDialogAdapter: OfflineOrderDiscountDetailDialogAdapter

    private var isExpand = false

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibOrderDialogOfflineOrderDiscountDetailBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.text = String.format("%.2f", offlineOrderDetailEntity.preferentialAmount)

        binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = offlineOrderDiscountDetailDialogAdapter
            layoutParams = ConstraintLayout.LayoutParams(0, 0).apply {
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                topToBottom = R.id.lib_order_dialog_discount_in_order_detail_good_discount_price_title
            }
            isExpand = false
        }

        /* 排除掉特殊优惠金额 */
        offlineOrderDetailEntity.preferentialDetailList.removeIf { OfflineOrderDetailResponse.OfflineOrderDetailEntity.PreferentialDetailEntity.DiscountType.PRODUCT_PECULIAR_DISCOUNT == it.discountType }
        offlineOrderDiscountDetailDialogAdapter.insert(offlineOrderDetailEntity.preferentialDetailList)

        /* 讲特殊优惠金额单独提到外面 */
        var specialDiscountPrice = 0.0
        offlineOrderDetailEntity.preferentialDetailList.filter { OfflineOrderDetailResponse.OfflineOrderDetailEntity.PreferentialDetailEntity.DiscountType.PRODUCT_PECULIAR_DISCOUNT == it.discountType }
            .forEach {
                specialDiscountPrice += it.amount
            }

        if (0.0 == specialDiscountPrice) {
            binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPriceTitle?.visibility = View.GONE
            binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPriceSymbol?.visibility = View.GONE
            binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPrice?.visibility = View.GONE
        } else {
            binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPriceTitle?.visibility = View.VISIBLE
            binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPriceSymbol?.visibility = View.VISIBLE
            binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPrice?.visibility = View.VISIBLE

            binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPrice?.text = String.format("%.2f", specialDiscountPrice)
        }

        binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.setOnClickListener {
            if (isExpand) {
                isExpand = false
                binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.apply {
                    layoutParams = ConstraintLayout.LayoutParams(0, 0).apply {
                        leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                        rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                        topToBottom = R.id.lib_order_dialog_discount_in_order_detail_good_discount_price_title
                    }
                }
            } else {
                isExpand = true
                binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.apply {
                    layoutParams = ConstraintLayout.LayoutParams(0, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
                        leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                        rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                        topToBottom = R.id.lib_order_dialog_discount_in_order_detail_good_discount_price_title
                    }
                }
            }
        }


        binding?.libOrderDialogDiscountInOrderDetailTotalPrice?.text = String.format("%.2f", offlineOrderDetailEntity.preferentialAmount)
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    fun open(fm: FragmentManager) {
        show(fm, OfflineOrderDiscountDetailDialog::class.simpleName)
    }

}