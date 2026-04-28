package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.bumptech.glide.Glide
import com.bumptech.glide.load.resource.bitmap.CenterCrop
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.framework.widget.RoundImageView
import com.sisyphe.gaea.pojo.user.bean.UserIntegralOrderBean
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralRecordConversionItemBinding

/**
 * 积分兑换记录
 */
class PersonalIntegralRecordConversionAdapter(val listener: ClickListener) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var context: Context? = null

    private var arrayList: MutableList<UserIntegralOrderBean> = mutableListOf()

    //有效积分
    private var myIntegralNumVal = 0.0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        val itemBinding = LibUserAdapterPersonalIntegralRecordConversionItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(itemBinding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val orderBean = arrayList[position]
        if (holder is ViewHolder) {
            val orderCode = orderBean.orderCode
            val integralNum = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                double = orderBean.consumeIntegralAmount ?: 0.0,
                decimalNum = 2,
                isZeroRetainDecimal = false
            )

            context?.let { mContext ->
                holder.binding.libUserAdapterPersonalIntegralRecordConversionItemLinearLayout.removeAllViews()
                val width = dpToPx(mContext)
                val images = orderBean.skuImgUrlList
                val radius = 4.roundPx()
                images.forEachIndexed { index, _ ->
                    val imageView = RoundImageView(context!!).apply {
                        layoutParams = LinearLayout.LayoutParams(
                            width.toInt(),
                            width.toInt()
                        ).apply {
                            setMargins(0, 0, 8.roundPx(), 0) // 设置图片间距
                        }
                    }
                    imageView.setRadius(
                        topRightRadius = radius.toFloat(),
                        topLeftRadius = radius.toFloat(),
                        bottomLeftRadius = radius.toFloat(),
                        bottomRightRadius = radius.toFloat()
                    )
                    Glide.with(mContext).load(images[index])
                        .transform(CenterCrop())
                        .error(R.mipmap.lib_framework_pld_banner_square)
                        .placeholder(R.mipmap.lib_framework_pld_banner_square)
                        .into(imageView)

                    holder.binding.libUserAdapterPersonalIntegralRecordConversionItemLinearLayout.addView(imageView)

                    imageView.setOnClickListener {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.integralOrderDetailActivity)
                            .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                            .navigation()
                    }
                }


                //增加点击事件
                if (images.size < 3) {
                    val needSpaceCount = if (images.size < 2) {
                        2
                    } else {
                        1
                    }

                    for (i in 0 until needSpaceCount) {
                        val space = View(context!!).apply {
                            layoutParams = LinearLayout.LayoutParams(
                                width.toInt(),
                                width.toInt()
                            ).apply {
                                setMargins(0, 0, 8.roundPx(), 0) // 设置图片间距
                            }
                        }
                        space.setOnClickListener {
                            ARouter.getInstance()
                                .build(Router.ActivityScope.integralOrderDetailActivity)
                                .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                                .navigation()
                        }
                        holder.binding.libUserAdapterPersonalIntegralRecordConversionItemLinearLayout.addView(space)
                    }
                    holder.binding.libUserAdapterPersonalIntegralRecordConversionItemShadow.visibility = View.GONE
                } else {
                    holder.binding.libUserAdapterPersonalIntegralRecordConversionItemShadow.visibility = View.VISIBLE
                }
            }


            holder.binding.libUserPersonalIntegralRecordConversionItemCount.text = String.format("共%s件", orderBean.skuCount)
            holder.binding.libUserPersonalIntegralRecordConversionItemOrderId.text = orderCode
            holder.binding.libUserPersonalIntegralRecordConversionItemProductIntegral.text = integralNum
            //初始化按钮
            holder.binding.libUserPersonalIntegralRecordConversionItemProductDel.visibility = View.GONE
            holder.binding.libUserPersonalIntegralRecordConversionItemProductCoupon.visibility = View.GONE
            holder.binding.libUserPersonalIntegralRecordConversionItemProductLogistics.visibility = View.GONE
            holder.binding.libUserPersonalIntegralRecordConversionItemProductConfirm.visibility = View.GONE
            //状态说明：1.4.2无实物商品，所以状态展示为固定“已发放”
            holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.visibility = View.VISIBLE

            //订单状态（状态及按钮）处理
            dealOrderStatus(
                holder = holder,
                orderBean = orderBean
            )

            holder.binding.libUserPersonalIntegralRecordConversionItemProductDel.setRepeatClickListener {
                orderCode?.let { code ->
                    listener.onDel(code)
                }
            }
            holder.binding.libUserPersonalIntegralRecordConversionItemProductCoupon.setRepeatClickListener {
                // 查看优惠券
                val userInfo = Cache.userInfo
                ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                    .withString(CommonConstant.BundleKey.MEMBERCODE, userInfo?.userCode)
                    .navigation()
            }
            holder.binding.libUserPersonalIntegralRecordConversionItemProductLogistics.setRepeatClickListener {
                // 查看物流
                if (orderCode.isNullOrEmpty()) {
                    Toast.makeText(context?.applicationContext, "无效订单", Toast.LENGTH_SHORT).show()
                } else {
                    listener.onLogisticsDetail(orderCode)
                }
            }
            holder.binding.libUserPersonalIntegralRecordConversionItemProductConfirm.setRepeatClickListener {
                // 确认收货
                if (orderCode.isNullOrEmpty()) {
                    Toast.makeText(context?.applicationContext, "无效订单", Toast.LENGTH_SHORT).show()
                } else {
                    listener.onConfirmReceipt(orderCode)
                }
            }

            //自定义按钮1（目前仅用于查看订单）
            holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.integralOrderDetailActivity)
                    .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                    .navigation()
            }

            //自定义按钮2 （目前仅用于立即支付）
            holder.binding.libUserPersonalIntegralRecordConversionItemPlayNow.setRepeatClickListener {
                ARouter.getInstance().build(Router.ActivityScope.orderPayCashierAct)
                    .withString(CommonConstant.BundleKey.PRE_PAY_CODE, orderCode)
                    .withLong(CommonConstant.BundleKey.PRE_PAY_TIME, orderBean.payRemainingTime)
                    .withString(CommonConstant.BundleKey.PRE_PAY_MONEY, orderBean.tradeAmount.toString())
                    .withString(CommonConstant.BundleKey.PRE_PAY_INTEGRAL, orderBean.consumeIntegralAmount.toString())
                    .withBoolean(CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE, true)
                    .navigation()
            }

            //暂不开放,但功能已完善
            holder.itemView.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.integralOrderDetailActivity)
                    .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                    .navigation()
            }
        }

    }

    /**
     * 处理订单状态（状态及按钮）
     */
    private fun dealOrderStatus(
        holder: ViewHolder,
        orderBean: UserIntegralOrderBean
    ) {
        holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.visibility = View.GONE
        holder.binding.libUserPersonalIntegralRecordConversionItemPlayNow.visibility = View.GONE
        holder.binding.libUserPersonalIntegralRecordConversionItemProductDel.visibility = View.GONE
        holder.binding.libUserPersonalIntegralRecordConversionItemProductCoupon.visibility = View.GONE
        holder.binding.libUserPersonalIntegralRecordConversionItemProductLogistics.visibility = View.GONE
        holder.binding.libUserPersonalIntegralRecordConversionItemProductConfirm.visibility = View.GONE
        val orderStatus = orderBean.orderStatus
        val isCoupon = orderBean.isCouponProduct
        if (isCoupon) {
            //券包（虚拟）订单
            //统一为：已发放
            holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.text = String.format("%s", "已发放")
            holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.setTextColor(Color.parseColor("#99000000"))
            holder.binding.libUserPersonalIntegralRecordConversionItemProductCoupon.visibility =
                View.VISIBLE
            holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.visibility = View.VISIBLE
            holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.text = String.format("%s", "查看订单")
        } else {
            //实物订单
            when (orderStatus) {
                "WAIT_PAY" -> {
                    //待付款
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.text = String.format("%s", "待付款")
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.setTextColor(Color.parseColor("#C50000"))
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.text = String.format("%s", "查看订单")
                    holder.binding.libUserPersonalIntegralRecordConversionItemPlayNow.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemPlayNow.text = String.format("%s", "立即支付")
                }

                "WAIT_DELIVER" -> {
                    //待发货(查看物流)
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.text = String.format("%s", "待发货")
                    holder.binding.libUserPersonalIntegralRecordConversionItemProductLogistics.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.setTextColor(Color.parseColor("#046626"))
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.text = String.format("%s", "查看订单")
                }

                "PART_OF_DELIVER" -> {
                    //部分发货
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.text = String.format("%s", "部分发货")
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.setTextColor(Color.parseColor("#046626"))
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.text = String.format("%s", "查看订单")
                    holder.binding.libUserPersonalIntegralRecordConversionItemProductLogistics.visibility = View.VISIBLE
                }

                "WAIT_RECEIVING" -> {
                    //待收货(确认收货、查看物流)
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.text = String.format("%s", "待收货")
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.setTextColor(Color.parseColor("#046626"))
                    holder.binding.libUserPersonalIntegralRecordConversionItemProductLogistics.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemProductConfirm.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.text = String.format("%s", "查看订单")
                }

                "TRADE_SUCCEED" -> {
                    //交易完成(删除订单、查看物流)
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.text = String.format("%s", "已完成")
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.setTextColor(Color.parseColor("#99000000"))
                    holder.binding.libUserPersonalIntegralRecordConversionItemProductLogistics.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.text = String.format("%s", "查看订单")
                }

                "TRADE_CANCELED" -> {
                    //交易取消(删除订单)
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.text = String.format("%s", "已取消")
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.setTextColor(Color.parseColor("#99000000"))
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.text = String.format("%s", "查看订单")
                }

                "REFUNDING" -> {
                    //支付退款中
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.text = String.format("%s", "退款中")
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.setTextColor(Color.parseColor("#C50000"))
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.visibility = View.VISIBLE
                    holder.binding.libUserPersonalIntegralRecordConversionItemCheckOrder.text = String.format("%s", "查看订单")
                }

                "GIFT_CARD_REFUNDING" -> {
                    //礼品卡退款（原型暂无描述）
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.text = String.format("%s", "退款中")
                    holder.binding.libUserPersonalIntegralRecordConversionItemOrderStatus.setTextColor(Color.parseColor("#C50000"))
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    /**
     * 设置当前用户有效积分
     */
    fun setMyIntegralNum(integralVal: Double) {
        this.myIntegralNumVal = integralVal
    }

    fun clear() {
        this.arrayList.clear()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addAllData(
        mList: MutableList<UserIntegralOrderBean>
    ) {
        clear()
        this.arrayList.addAll(mList)
        this.notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addItemData(
        mList: MutableList<UserIntegralOrderBean>
    ) {
        this.arrayList.addAll(mList)
        this.notifyDataSetChanged()
    }

    inner class ViewHolder(var binding: LibUserAdapterPersonalIntegralRecordConversionItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface ClickListener {
        /**
         * 跳转物流详情
         */
        fun onLogisticsDetail(orderCode: String)

        /**
         * 跳转物流详情
         */
        fun onConfirmReceipt(orderCode: String)

        /**
         * 通知提示（关闭通知）
         */
        fun onDel(orderCode: String)

    }

    private fun dpToPx(context: Context): Float {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            80f,
            context.resources.displayMetrics
        )
    }

    /**
     * 用于动态删除item
     */
    fun removeItem(orderCode: String) {
        arrayList.removeIf {
            it.orderCode == orderCode
        }
        notifyDataSetChanged()
    }


}