package com.sisyphe.order.dialog

import android.animation.Animator
import android.animation.ObjectAnimator
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.LinearInterpolator
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.dialog.IDiscountDetailDialog
import com.sisyphe.gaea.entity.OptimalPriceCalculatorResponse
import com.sisyphe.gaea.entity.OrderDiscountInfoDTOEntity
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.response.ConfirmOrderMoneyResponseX
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderAdapterDiscountDialogInOrderConfirmBinding
import com.sisyphe.mobile.databinding.LibOrderDialogDiscountInOrderConfirmBinding
import com.sisyphe.mobile.databinding.LibOrderDialogDiscountInOrderDetailBinding
import com.sisyphe.toolkit.px
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale
import javax.inject.Inject

class DiscountDetailDialog @Inject constructor() : IDiscountDetailDialog {

    private val discountDialogInOrderDetail = "DiscountDialogInOrderDetail"

    private val discountDialogInOrderConfirm = "DiscountDialogInOrderConfirm"

    private val discountDialogInChild = "DiscountDialogInChild"

    override fun openDialogInOrderDetail(
        activity: AppCompatActivity,
        dataBean: OrderDetailV2lResponseX.DataBean,
        type: IDiscountDetailDialog.SignType?
    ) {
        createDialogInOrderDetail(activity.supportFragmentManager, dataBean, type)
    }

    private fun createDialogInOrderDetail(
        fm: FragmentManager,
        dataBean: OrderDetailV2lResponseX.DataBean,
        type: IDiscountDetailDialog.SignType? = null
    ) {
        DiscountDetailDialogInOrderDetail(dataBean, type).show(fm, discountDialogInOrderDetail)
    }

    override fun openDialogInOrderDetail(
        fragment: Fragment,
        dataBean: OrderDetailV2lResponseX.DataBean
    ) {
        createDialogInOrderDetail(fragment.childFragmentManager, dataBean)
    }

    class DiscountDetailDialogInOrderDetail(
        private val dataBean: OrderDetailV2lResponseX.DataBean,
        private val type: IDiscountDetailDialog.SignType?
    ) : DialogFragment() {

        private var binding: LibOrderDialogDiscountInOrderDetailBinding? = null

        override fun onStart() {
            super.onStart()
            dialog?.apply {
                setCanceledOnTouchOutside(true)
                setCancelable(true)

                val lp = window?.attributes
                lp?.width = WindowManager.LayoutParams.MATCH_PARENT
                lp?.height = WindowManager.LayoutParams.MATCH_PARENT
                window?.attributes = lp
                window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            }
        }

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View? {
            binding = LibOrderDialogDiscountInOrderDetailBinding.inflate(inflater, container, false)
            return binding?.root
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)
            val dataList = dataBean.orderDiscountInfoDTO
            if (null != dataList && dataList.isNotEmpty()) {
                binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.setData(dataList)

                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.visibility =
                    View.VISIBLE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.visibility =
                    View.VISIBLE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountCutLine?.visibility =
                    View.INVISIBLE
            } else {
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.visibility =
                    View.GONE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.visibility =
                    View.GONE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountCutLine?.visibility =
                    View.GONE
            }

            binding?.libOrderDialogDiscountInOrderDetailTitle?.apply {
                text = when (type) {
                    IDiscountDetailDialog.SignType.SIGN_ORDER_DETAIL_FREE_SHIPPING -> "运费优惠"
                    else -> "优惠明细"
                }
            }

            val topDrawable = ResourcesCompat.getDrawable(
                resources,
                R.drawable.lib_order_dialog_discount_in_order_detail_arrow_top,
                null
            )?.apply {
                this.setBounds(0, 0, this.minimumWidth, this.minimumHeight)
            }
            val bottomDrawable = ResourcesCompat.getDrawable(
                resources,
                R.drawable.lib_order_dialog_discount_in_order_detail_arrow_bottom,
                null
            )?.apply {
                this.setBounds(0, 0, this.minimumWidth, this.minimumHeight)
            }

            binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.setOnClickListener {
                when (binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.visibility) {
                    View.GONE -> {
                        binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.visibility =
                            View.VISIBLE

                        (it as TextView).setCompoundDrawables(null, null, topDrawable, null)
                    }

                    View.VISIBLE -> {
                        binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.visibility =
                            View.GONE

                        (it as TextView).setCompoundDrawables(null, null, bottomDrawable, null)
                    }

                    else -> {
                        binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.visibility =
                            View.VISIBLE

                        (it as TextView).setCompoundDrawables(null, null, topDrawable, null)
                    }
                }
            }

            var goodTotalDiscountPrice = 0.0
            dataBean.orderDiscountInfoDTO?.forEach {
                goodTotalDiscountPrice += it.discountAmount
            }
            if (0.0 == goodTotalDiscountPrice) {
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.visibility =
                    View.GONE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.visibility =
                    View.GONE
            } else {
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.text =
                    String.format(Locale.CHINA, "%.2f", goodTotalDiscountPrice)

                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.visibility =
                    View.VISIBLE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.visibility =
                    View.VISIBLE
            }

            val goodDiscountPrice = dataBean.orderMainInfoDTO?.productPeculiarDiscount ?: 0.0
            if (0.0 == goodDiscountPrice) {
                binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPriceTitle?.visibility =
                    View.GONE
                binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPrice?.visibility =
                    View.GONE
                binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountCutLine?.visibility =
                    View.GONE
            } else {
                binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPrice?.text =
                    String.format(Locale.CHINA, "%.2f", goodDiscountPrice)

                binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPriceTitle?.visibility =
                    View.VISIBLE
                binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPrice?.visibility =
                    View.VISIBLE
                binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountCutLine?.visibility =
                    View.INVISIBLE
            }

            val postagePrice = dataBean.orderMainInfoDTO?.freightPeculiarDiscount ?: 0.0
            var discountAmount = 0.0
            dataBean.orderDiscountInfoDTO?.forEach {
                discountAmount += it.discountAmount
            }
            if (0.0 == postagePrice) {
                binding?.libOrderDialogDiscountInOrderDetailSpecialPostageDiscountPriceTitle?.visibility =
                    View.GONE
                binding?.libOrderDialogDiscountInOrderDetailSpecialPostageDiscountPrice?.visibility =
                    View.GONE
//                binding?.libOrderDialogDiscountInOrderDetailSpecialPostageDiscountCutLine?.visibility =
//                    View.GONE
            } else {
                binding?.libOrderDialogDiscountInOrderDetailSpecialPostageDiscountPrice?.text =
                    String.format(Locale.CHINA, "%.2f", postagePrice)

                binding?.libOrderDialogDiscountInOrderDetailSpecialPostageDiscountPriceTitle?.visibility =
                    View.VISIBLE
                binding?.libOrderDialogDiscountInOrderDetailSpecialPostageDiscountPrice?.visibility =
                    View.VISIBLE
//                binding?.libOrderDialogDiscountInOrderDetailSpecialPostageDiscountCutLine?.visibility =
//                    View.VISIBLE
            }

            var bg = BigDecimal(0.0)
//            dataList?.filter { 6 != it.discountType && 4 != it.discountType }?.forEach {
//                bg = bg.add(BigDecimal(it.discountAmount))
//            }
            bg = bg.add(BigDecimal(discountAmount))
            bg = bg.add(BigDecimal(goodDiscountPrice))
            bg = bg.add(BigDecimal(postagePrice))
            binding?.libOrderDialogDiscountInOrderDetailTotalPrice?.text = String.format(
                Locale.CHINA,
                "%.2f",
                bg.setScale(2, RoundingMode.HALF_EVEN).toDouble()
            )

            dialog?.setOnShowListener {
                /* 执行显示动画 */
                ObjectAnimator.ofFloat(
                    binding?.libOrderDialogDiscountInOrderDetailContainer,
                    "translationY",
                    436f.px(),
                    0f
                )
                    .apply {
                        duration = 200
                        interpolator = LinearInterpolator()
                    }
                    .start()
            }

            binding?.libOrderDialogDiscountInOrderDetailContainer?.setOnClickListener(null)

            binding?.root?.setOnClickListener {
                /* 执行消失动画 */
                ObjectAnimator.ofFloat(
                    binding?.libOrderDialogDiscountInOrderDetailContainer,
                    "translationY",
                    0f,
                    436f.px()
                )
                    .apply {
                        duration = 200
                        interpolator = LinearInterpolator()
                        addListener(object : Animator.AnimatorListener {
                            override fun onAnimationStart(animation: Animator) {
                            }

                            override fun onAnimationEnd(animation: Animator) {
                                dismiss()
                            }

                            override fun onAnimationCancel(animation: Animator) {
                            }

                            override fun onAnimationRepeat(animation: Animator) {
                            }
                        })
                    }
                    .start()
            }
        }

        override fun onDestroy() {
            binding = null
            super.onDestroy()
        }

    }

    override fun openDialogInOrderConfirm(
        activity: AppCompatActivity,
        discountGoodsDetailList: MutableList<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>,
        type: IDiscountDetailDialog.SignType?
    ) {
        createDialogInOrderConfirm(activity.supportFragmentManager, discountGoodsDetailList, type)
    }

    override fun openDialogInOrderConfirm(
        fragment: Fragment,
        discountGoodsDetailList: MutableList<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>
    ) {
        createDialogInOrderConfirm(fragment.childFragmentManager, discountGoodsDetailList)
    }

    private fun createDialogInOrderConfirm(
        fm: FragmentManager,
        dataList: MutableList<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>,
        type: IDiscountDetailDialog.SignType? = null
    ) {
        DiscountDetailDialogInOrderConfirm(dataList, type).show(fm, discountDialogInOrderConfirm)
    }

    class DiscountDetailDialogInOrderConfirm(
        private val dataList: MutableList<ConfirmOrderMoneyResponseX.DiscountGoodsEntity>,
        private val type: IDiscountDetailDialog.SignType?
    ) :
        DialogFragment() {

        private var binding: LibOrderDialogDiscountInOrderConfirmBinding? = null

        override fun onStart() {
            super.onStart()
            dialog?.apply {
                setCanceledOnTouchOutside(true)
                setCancelable(true)

                val lp = window?.attributes
                lp?.width = WindowManager.LayoutParams.MATCH_PARENT
                lp?.height = WindowManager.LayoutParams.MATCH_PARENT
                window?.attributes = lp
                window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            }
        }

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View? {
            binding = LibOrderDialogDiscountInOrderConfirmBinding.inflate(inflater, container, false)
            return binding?.root
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)
            binding?.libOrderDialogDiscountInOrderConfirmTitle?.apply {
                text = when (type?.type) {
                    IDiscountDetailDialog.SignType.SIGN_ORDER_CONFIRM_ACTIVITY.type -> {
                        "活动优惠"
                    }

                    IDiscountDetailDialog.SignType.SIGN_ORDER_CONFIRM_COMBO.type -> {
                        "组合优惠"
                    }

                    IDiscountDetailDialog.SignType.SIGN_ORDER_CONFIRM_FREE_SHIPPING.type -> {
                        "运费优惠"
                    }

                    else -> {
                        "优惠明细"
                    }
                }
            }
            binding?.libOrderDialogDiscountInOrderConfirmRecyclerView?.apply {

                layoutManager = LinearLayoutManager(context)
                adapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

                    override fun onCreateViewHolder(
                        parent: ViewGroup,
                        viewType: Int
                    ): RecyclerView.ViewHolder {
                        return Holder(
                            LibOrderAdapterDiscountDialogInOrderConfirmBinding.inflate(
                                LayoutInflater.from(parent.context),
                                parent,
                                false
                            )
                        )
                    }

                    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                        if (holder is Holder) {
                            val discountGoodsEntity = dataList[position]
                            holder.adapterHolderBinding.libOrderAdapterDiscountDialogInOrderConfirmTitle.text =
                                String.format(Locale.CHINA, "%s", discountGoodsEntity.activityName)
                            holder.adapterHolderBinding.libOrderAdapterDiscountDialogInOrderConfirmPrice.text =
                                String.format(Locale.CHINA, "%.2f", discountGoodsEntity.discountPrice)
                        }
                    }

                    override fun getItemCount(): Int {
                        return dataList.size
                    }

                    inner class Holder(val adapterHolderBinding: LibOrderAdapterDiscountDialogInOrderConfirmBinding) :
                        RecyclerView.ViewHolder(adapterHolderBinding.root)

                }
            }

            var bg = BigDecimal(0.0)
            dataList.forEach {
                bg = bg.add(BigDecimal(it.discountPrice))
            }
            binding?.libOrderDialogDiscountInOrderConfirmTotalPrice?.text = String.format(
                Locale.CHINA, "%.2f", bg.setScale(2, RoundingMode.HALF_EVEN).toDouble()
            )

            dialog?.setOnShowListener {
                /* 执行显示动画 */
                ObjectAnimator.ofFloat(
                    binding?.libOrderDialogDiscountInOrderConfirmContainer,
                    "translationY",
                    screenHeight / 2f,
                    0f
                ).apply {
                    duration = 300
                    interpolator = LinearInterpolator()
                }.start()
            }

            binding?.libOrderDialogDiscountInOrderConfirmContainer?.setOnClickListener(null)

            binding?.root?.setOnClickListener {
                /* 执行消失动画 */
                ObjectAnimator.ofFloat(
                    binding?.libOrderDialogDiscountInOrderConfirmContainer,
                    "translationY",
                    0f,
                    screenHeight / 2f
                ).apply {
                    duration = 300
                    interpolator = LinearInterpolator()
                    addListener(object : Animator.AnimatorListener {
                        override fun onAnimationStart(animation: Animator) = Unit

                        override fun onAnimationEnd(animation: Animator) {
                            dismiss()
                        }

                        override fun onAnimationCancel(animation: Animator) = Unit

                        override fun onAnimationRepeat(animation: Animator) = Unit
                    })
                }.start()
            }
        }

        override fun onDestroy() {
            binding = null
            super.onDestroy()
        }

    }


    override fun openDialogInChild(
        activity: AppCompatActivity,
        discountGoodsDetailBean: OptimalPriceCalculatorResponse.DataEntity
    ) {
        createDialogInChild(activity.supportFragmentManager, discountGoodsDetailBean)
    }

    override fun openDialogInChild(
        fragment: Fragment,
        discountGoodsDetailBean: OptimalPriceCalculatorResponse.DataEntity
    ) {
        createDialogInChild(fragment.childFragmentManager, discountGoodsDetailBean)
    }

    private fun createDialogInChild(
        fm: FragmentManager,
        discountGoodsDetailBean: OptimalPriceCalculatorResponse.DataEntity
    ) {
        DiscountDetailDialogInChild(discountGoodsDetailBean).show(fm, discountDialogInChild)
    }

    class DiscountDetailDialogInChild(private val dataBean: OptimalPriceCalculatorResponse.DataEntity) :
        DialogFragment() {

        private var binding: LibOrderDialogDiscountInOrderDetailBinding? = null

        override fun onStart() {
            super.onStart()
            dialog?.apply {
                setCanceledOnTouchOutside(true)
                setCancelable(true)

                val lp = window?.attributes
                lp?.width = WindowManager.LayoutParams.MATCH_PARENT
                lp?.height = WindowManager.LayoutParams.MATCH_PARENT
                window?.attributes = lp
                window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            }
        }

        override fun onCreateView(
            inflater: LayoutInflater,
            container: ViewGroup?,
            savedInstanceState: Bundle?
        ): View? {
            binding = LibOrderDialogDiscountInOrderDetailBinding.inflate(inflater, container, false)
            return binding?.root
        }

        override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
            super.onViewCreated(view, savedInstanceState)
            //转换数据
            val dataList: MutableList<OrderDiscountInfoDTOEntity> = mutableListOf()
            dataBean.discountGoodsDetailList?.forEach {
                dataList.add(
                    OrderDiscountInfoDTOEntity(
                        afterDiscountOrderAmount = 0.00,
                        discountAmount = it.discountPrice,
                        discountDesc = it.activityName,
                        discountDetails = null,
                        discountId = null,
                        discountInstanceId = null,
                        discountType = 0,
                        id = null,
                        indexNum = 0,
                        joinTimes = 0,
                        memo = null
                    )
                )
            }
            if (dataList.isNotEmpty()) {
                binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.setData(dataList)

                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.visibility =
                    View.VISIBLE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.visibility =
                    View.VISIBLE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountCutLine?.visibility =
                    View.INVISIBLE
            } else {
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.visibility =
                    View.GONE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.visibility =
                    View.GONE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountCutLine?.visibility =
                    View.GONE
            }

            val topDrawable = ResourcesCompat.getDrawable(
                resources,
                R.drawable.lib_order_dialog_discount_in_order_detail_arrow_top,
                null
            )?.apply {
                this.setBounds(0, 0, this.minimumWidth, this.minimumHeight)
            }
            val bottomDrawable = ResourcesCompat.getDrawable(
                resources,
                R.drawable.lib_order_dialog_discount_in_order_detail_arrow_bottom,
                null
            )?.apply {
                this.setBounds(0, 0, this.minimumWidth, this.minimumHeight)
            }

            binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.setOnClickListener {
                when (binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.visibility) {
                    View.GONE -> {
                        binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.visibility =
                            View.VISIBLE

                        (it as TextView).setCompoundDrawables(null, null, topDrawable, null)
                    }

                    View.VISIBLE -> {
                        binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.visibility =
                            View.GONE

                        (it as TextView).setCompoundDrawables(null, null, bottomDrawable, null)
                    }

                    else -> {
                        binding?.libOrderDialogDiscountInOrderDetailDiscountDetailView?.visibility =
                            View.VISIBLE

                        (it as TextView).setCompoundDrawables(null, null, topDrawable, null)
                    }
                }
            }

            val goodTotalDiscountPrice = dataBean.discountAmount
            if (0.0 == goodTotalDiscountPrice) {
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.visibility =
                    View.GONE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.visibility =
                    View.GONE
            } else {
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.text =
                    String.format(Locale.CHINA, "%.2f", goodTotalDiscountPrice)

                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPriceTitle?.visibility =
                    View.VISIBLE
                binding?.libOrderDialogDiscountInOrderDetailGoodDiscountPrice?.visibility =
                    View.VISIBLE
            }
            //商品特殊优惠金额隐藏（无）
            binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPriceTitle?.visibility =
                View.GONE
            binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountPrice?.visibility =
                View.GONE
            binding?.libOrderDialogDiscountInOrderDetailSpecialGoodDiscountCutLine?.visibility =
                View.GONE

            //运费特殊优惠金额隐藏（无）
            binding?.libOrderDialogDiscountInOrderDetailSpecialPostageDiscountPriceTitle?.visibility =
                View.GONE
            binding?.libOrderDialogDiscountInOrderDetailSpecialPostageDiscountPrice?.visibility =
                View.GONE
            binding?.libOrderDialogDiscountInOrderDetailSpecialPostageDiscountCutLine?.visibility =
                View.GONE

            val bg = BigDecimal(goodTotalDiscountPrice)
            binding?.libOrderDialogDiscountInOrderDetailTotalPrice?.text = String.format(
                Locale.CHINA,
                "%.2f",
                bg.setScale(2, RoundingMode.HALF_EVEN).toDouble()
            )

            dialog?.setOnShowListener {
                /* 执行显示动画 */
                ObjectAnimator.ofFloat(
                    binding?.libOrderDialogDiscountInOrderDetailContainer,
                    "translationY",
                    436f.px(),
                    0f
                )
                    .apply {
                        duration = 200
                        interpolator = LinearInterpolator()
                    }
                    .start()
            }

            binding?.libOrderDialogDiscountInOrderDetailContainer?.setOnClickListener(null)

            binding?.root?.setOnClickListener {
                /* 执行消失动画 */
                ObjectAnimator.ofFloat(
                    binding?.libOrderDialogDiscountInOrderDetailContainer,
                    "translationY",
                    0f,
                    436f.px()
                )
                    .apply {
                        duration = 200
                        interpolator = LinearInterpolator()
                        addListener(object : Animator.AnimatorListener {
                            override fun onAnimationStart(animation: Animator) {
                            }

                            override fun onAnimationEnd(animation: Animator) {
                                dismiss()
                            }

                            override fun onAnimationCancel(animation: Animator) {
                            }

                            override fun onAnimationRepeat(animation: Animator) {
                            }
                        })
                    }
                    .start()
            }
        }

        override fun onDestroy() {
            binding = null
            super.onDestroy()
        }

    }

}