package com.sisyphe.im.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.R
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibImDialogOrderAdapterOrderItemBinding
import com.sisyphe.framework.view.SisypheBookCover
import com.sisyphe.gaea.pojo.order.response.OfflineOrderListResponse
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity
import com.sisyphe.gaea.pojo.order.response.OrderNewListResponseX
import com.sisyphe.gaea.pojo.order.response.OrderProductType
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px

class OrderDialogChildAdapter(
    val context: Context,
    val tabType: String,
    val block: (position: Int, data: Any) -> Unit
) : RecyclerView.Adapter<OrderDialogChildAdapter.ViewHolder>() {

    private var datas = mutableListOf<Any>()//mutableListOf<OrderNewListResponseX.DataBean>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(
            LibImDialogOrderAdapterOrderItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        //处理线上订单和线下订单不同UI的显示和隐藏
        if (tabType == "线上订单") {
            holder.binding.libImOrderStore.visibility = View.GONE
            holder.binding.libImOrderStoreLine.visibility = View.GONE
            holder.binding.libImOrderHeadLayoutLine.visibility = View.VISIBLE
            dealBindingOnline(holder, position)
        } else if (tabType == "线下订单") {
            holder.binding.libImOrderStore.visibility = View.VISIBLE
            holder.binding.libImOrderStoreLine.visibility = View.VISIBLE
            holder.binding.libImOrderHeadLayoutLine.visibility = View.GONE
            dealBindingOffline(holder, position)
        }

        holder.binding.libImOrderItemSend.setOnClickListener {
            //发送订单给客服
            block.invoke(position, datas[position])
        }
        holder.itemView.setOnClickListener {
            /*
            //跳转订单详情
            if (tabType == "线上订单") {
                //跳转到线上订单
                val orderEntity = datas[position] as OrderNewListResponseX.DataBean
                ARouter.getInstance().build(Router.ActivityScope.onlineOrderDetailActivity)
                    .withString(CommonConstant.BundleKey.ORDERNO, orderEntity.orderMainInfoDTO?.orderCode).navigation()
            } else if (tabType == "线下订单") {
                //跳转到线下订单
                val orderEntity = datas[position] as OfflineOrderListResponse.OfflineOrderListEntity
                ARouter.getInstance().build(Router.ActivityScope.offlineOrderDetailActivity)
                    .withString(CommonConstant.BundleKey.ORDERNO, orderEntity.orderCode).navigation()
            }
             */

            block.invoke(position, datas[position])
        }
    }

    override fun getItemCount(): Int {
        return datas.size
    }

    fun addOnlineData(list: MutableList<OrderNewListResponseX.DataBean>) {
        datas = list.toMutableList()
        notifyDataSetChanged()
    }

    fun addMoreOnlineData(list: MutableList<OrderNewListResponseX.DataBean>) {
        if (list.size < 1) {
            return
        }
        datas.addAll(list)
        notifyDataSetChanged()
    }

    fun addOfflineData(arrayList: ArrayList<OfflineOrderListResponse.OfflineOrderListEntity>) {
        datas.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, datas.size)
    }

    fun addMoreOfflineData(arrayList: ArrayList<OfflineOrderListResponse.OfflineOrderListEntity>) {
        val endPoint = datas.size - 1
        datas.apply {
            addAll(arrayList)
        }

        notifyItemRangeChanged(endPoint, arrayList.size)
    }

    /**
     * 处理绑定线上订单数据
     */
    private fun dealBindingOnline(holder: ViewHolder, position: Int) {
        val orderEntity = datas[position] as OrderNewListResponseX.DataBean
        holder.binding.libImOrderCodeText.text =
            String.format("%s", "订单号：${orderEntity.orderMainInfoDTO?.orderCode}")
        /*
        if (!TextUtils.isEmpty(orderEntity.orderMainInfoDTO?.createTime)) {
            holder.orderTimeTv.text = TimeUtil.getDateFromDate(
                orderEntity.orderMainInfoDTO?.createTime
                    ?: "0", MYYYYM_MDDHHMM_FORMAT
            )
        }
         */
        holder.binding.libImOrderPriceTv.text =
            BigDecimalUtils.formatPrice(orderEntity.orderMainInfoDTO?.tradeAmount)
        var total = 0
        if (orderEntity.orderListInfoV2DTO != null && (orderEntity.orderListInfoV2DTO?.size
                ?: 0) > 0
        ) {
            for (index in 0 until (orderEntity.orderListInfoV2DTO?.size ?: 0)) {
                total += orderEntity.orderListInfoV2DTO?.get(index)?.amount ?: 0
            }
        }

        holder.binding.libImOrderTimeTv.text = String.format("%s", "共${total}件")
        when (orderEntity.orderMainInfoDTO?.orderStatus) {
            //订单状态1:待付款;2:待发货;3:已部分发货;4:待收货;5:交易成功;6:交易取消;7:退款中 ,
            1 -> {
                //只显示付款按钮
                holder.binding.libImOrderStatusTv.text = "待付款"
            }

            2 -> {
                //根据发票显示
                holder.binding.libImOrderStatusTv.text = "待发货"
            }

            3 -> {
                //根据发票显示
                holder.binding.libImOrderStatusTv.text = "部分发货"
            }

            4 -> {
                //发票，延长，确认
                holder.binding.libImOrderStatusTv.text = "待收货"
            }

            5 -> {
                //发票
                holder.binding.libImOrderStatusTv.text = "已完成"
            }

            6 -> {
                //删除订单
                holder.binding.libImOrderStatusTv.text = "已取消"
            }

            7 -> {
                holder.binding.libImOrderStatusTv.text = "退款中"
            }
        }

        holder.binding.libImOrderItemSecondImg.visibility = View.GONE
        holder.binding.libImOrderItemThirdImg.visibility = View.GONE
        if ((orderEntity.orderListInfoV2DTO?.size ?: 0) > 0) {
            orderEntity.orderListInfoV2DTO?.forEach { child ->
                child.isPresell = if (child.preSalesActivityId.isNotEmpty()) {
                    1
                } else {
                    0
                }
            }
            holder.binding.libImOrderItemFirstImg.apply {
                setImageUrl(
                    orderEntity.orderListInfoV2DTO?.get(0)?.skuImageUrl,
                    R.mipmap.lib_im_pld_book,
                    if ((orderEntity.orderListInfoV2DTO?.size ?: 0) > 1) {
                        1
                    } else {
                        orderEntity.orderListInfoV2DTO?.get(0)?.skuType ?: 1
                    }
                )
                if ((orderEntity.orderListInfoV2DTO?.size ?: 0) > 1) {
                    setShowStyleOne(1)
                } else {
                    setShowStyleTwo(orderEntity.orderListInfoV2DTO?.get(0)?.skuType ?: 1)
                }

                if (orderEntity.orderListInfoV2DTO?.get(0)?.skuType != 3) {
                    setBookRatioRadius(radius = 1.5f, ratio = 0.px())
                } else {
                    setBookRadius(4.px())
                }
            }
            holder.binding.libImOrderItemFirstImg.setShowPresale(
                orderEntity.orderListInfoV2DTO?.get(
                    0
                )?.isPresell != 0
            )

            if ((orderEntity.orderListInfoV2DTO?.size ?: 0) > 1) {
                //显示多本书图片
                holder.binding.libImOrderItemSecondImg.visibility = View.VISIBLE
                holder.binding.libImOrderItemSecondImg.setShowPresale(
                    orderEntity.orderListInfoV2DTO?.get(
                        1
                    )?.isPresell != 0
                )
                holder.binding.libImOrderItemSecondImg.apply {
                    setImageUrl(
                        orderEntity.orderListInfoV2DTO?.get(1)?.skuImageUrl,
                        R.mipmap.lib_im_pld_book,
                        1
                    )
                    setShowStyleOne(1)

                    if (orderEntity.orderListInfoV2DTO?.get(0)?.skuType != 3) {
                        setBookRatioRadius(radius = 1.5f, ratio = 0.px())
                    } else {
                        setBookRadius(4.px())
                    }
                }

                if ((orderEntity.orderListInfoV2DTO?.size ?: 0) > 2) {
                    holder.binding.libImOrderItemThirdImg.visibility = View.VISIBLE
                    holder.binding.libImOrderItemThirdImg.setShowPresale(
                        orderEntity.orderListInfoV2DTO?.get(
                            2
                        )?.isPresell != 0
                    )
                    holder.binding.libImOrderItemThirdImg.apply {
                        setImageUrl(
                            orderEntity.orderListInfoV2DTO?.get(2)?.skuImageUrl,
                            R.mipmap.lib_im_pld_book,
                            1
                        )
                        setShowStyleOne(1)

                        if (orderEntity.orderListInfoV2DTO?.get(0)?.skuType != 3) {
                            setBookRatioRadius(radius = 1.5f, ratio = 0.px())
                        } else {
                            setBookRadius(4.px())
                        }
                    }
                }

                holder.binding.libImOrderTitleTv.visibility = View.GONE
                holder.binding.libImOrderAuthorTv.visibility = View.GONE
                holder.binding.libImOrderPressTv.visibility = View.GONE
                holder.binding.libImShoppingAttributeTv.visibility = View.GONE

            } else {
                holder.binding.libImOrderTitleTv.visibility = View.VISIBLE
                holder.binding.libImOrderTitleTv.apply {
                    text = orderEntity.orderListInfoV2DTO?.get(0)?.appShowName
                    maxLines = if (orderEntity.orderListInfoV2DTO?.get(0)?.skuType == 3) 1 else 2
                }
                if (orderEntity.orderListInfoV2DTO?.get(0)?.skuType == 1 || orderEntity.orderListInfoV2DTO?.get(
                        0
                    )?.skuType == 4
                ) {
                    //1图书 3文创
                    val authorSb =
                        orderEntity.orderListInfoV2DTO?.get(0)?.authorAdapter.appendAuthorName()
                    holder.binding.libImOrderAuthorTv.apply {
                        text = authorSb
                        visibility = if (authorSb.isEmpty()) {
                            View.GONE
                        } else {
                            View.VISIBLE
                        }
                    }
                    holder.binding.libImShoppingAttributeTv.visibility = View.GONE
                    holder.binding.libImOrderPressTv.apply {
                        text = orderEntity.orderListInfoV2DTO?.get(0)?.publisher
                        visibility = View.VISIBLE
                    }
                } else if (orderEntity.orderListInfoV2DTO?.get(0)?.skuType == 3) {
                    holder.binding.libImOrderAuthorTv.visibility = View.GONE
                    holder.binding.libImOrderPressTv.visibility = View.GONE
                    holder.binding.libImShoppingAttributeTv.visibility = View.VISIBLE
                    if (orderEntity.orderListInfoV2DTO?.get(0)?.skuAttribute != null) {
                        val skuAttributeS =
                            orderEntity.orderListInfoV2DTO?.get(0)?.skuAttribute?.replace("|", "  ")
                        holder.binding.libImShoppingAttributeTv.text = skuAttributeS?.trimEnd()
                    }
                }
            }
        }
//        holder.itemView.setRepeatClickListener {
//            ARouter.getInstance()
//                .build(Router.ActivityScope.onlineOrderDetailActivity)
//                .withString(CommonConstant.BundleKey.ORDERNO, orderEntity.orderMainInfoDTO?.orderCode)
//                .navigation()
//        }
    }

    /**
     * 处理绑定线下订单数据
     */
    private fun dealBindingOffline(holder: ViewHolder, position: Int) {
        val orderEntity = datas[position] as OfflineOrderListResponse.OfflineOrderListEntity
        holder.binding.libImOrderStore.text = String.format("%s", orderEntity.stationName)
        holder.binding.libImOrderCodeText.text =
            String.format("%s", "订单号：${orderEntity.orderCode}")
        holder.binding.libImOrderPriceTv.text =
            BigDecimalUtils.formatPrice(orderEntity.tradeAmount.toString())

        holder.binding.libImOrderTimeTv.text =
            String.format("%s", "共${orderEntity.productTotalNum}件")
        holder.binding.libImOrderStatusTv.text = String.format("%s", orderEntity.orderStatusMark)

        holder.binding.libImOrderItemSecondImg.visibility = View.GONE
        holder.binding.libImOrderItemThirdImg.visibility = View.GONE

        orderEntity.goodsList.forEachIndexed { index, bean ->
            when (index) {
                0 -> {
                    dealCoverImage(
                        coverImageView = holder.binding.libImOrderItemFirstImg,
                        productEntity = bean,
                        isSimple = orderEntity.goodsList.size == 1,
                        count = orderEntity.goodsList.size
                    )
                }

                1 -> {
                    holder.binding.libImOrderItemSecondImg.visibility = View.VISIBLE
                    dealCoverImage(
                        coverImageView = holder.binding.libImOrderItemSecondImg,
                        productEntity = bean,
                        isSimple = false,
                        count = orderEntity.goodsList.size
                    )
                }

                2 -> {
                    holder.binding.libImOrderItemThirdImg.visibility = View.VISIBLE
                    dealCoverImage(
                        coverImageView = holder.binding.libImOrderItemThirdImg,
                        productEntity = bean,
                        isSimple = false,
                        count = orderEntity.goodsList.size
                    )
                }
            }
        }

        if (orderEntity.goodsList.size > 1) {
            //一单多商品
            holder.binding.libImOrderTitleTv.visibility = View.GONE
            holder.binding.libImOrderAuthorTv.visibility = View.GONE
            holder.binding.libImOrderPressTv.visibility = View.GONE
            holder.binding.libImShoppingAttributeTv.visibility = View.GONE
        } else {
            //一单单商品
            val productEntity = orderEntity.goodsList[0]
            //标题
            holder.binding.libImOrderTitleTv.apply {
                text = String.format("%s", productEntity.name)
                maxLines = 1
                visibility = View.VISIBLE
            }
            //作者
            holder.binding.libImOrderAuthorTv.apply {
                val authorSb = productEntity.authorAdapter.appendAuthorName()
                text = String.format("%s", authorSb)
                visibility = if (authorSb.isEmpty()) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
            }
            //出版社
            holder.binding.libImOrderPressTv.apply {
                text = String.format("%s", productEntity.publisherName)
                visibility = if (productEntity.publisherName.isNotEmpty()) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            //属性
            holder.binding.libImShoppingAttributeTv.apply {
                val attribute = productEntity.specsName
                text = String.format("%s", attribute)
                visibility = if (attribute.isNotEmpty()) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        }
//        holder.itemView.setRepeatClickListener {
//            ARouter.getInstance()
//                .build(Router.ActivityScope.offlineOrderDetailActivity)
//                .withString(CommonConstant.BundleKey.ORDERNO, orderEntity.orderCode)
//                .navigation()
//        }
    }

    private fun dealCoverImage(
        coverImageView: SisypheBookCover,
        productEntity: OfflineOrderProductEntity,
        isSimple: Boolean,
        count: Int
    ) {
        when (productEntity.firstCategory) {
            OrderProductType.CF -> {
                val imgUrl = if ("" == productEntity.imgUrl) {
                    null
                } else {
                    productEntity.imgUrl
                }
                coverImageView.apply {
                    setBookWidth(80.px())
                    setImageUrl(
                        url = imgUrl,
                        localDrawableRes = R.mipmap.lib_framework_pld_food_corner,
                        spuType = 0,
                        placeDrawableRes = R.mipmap.lib_framework_pld_food_corner,
                        errorDrawableRes = R.mipmap.lib_framework_pld_food_corner,
                        isChildrenHall = false
                    )
                    if (count > 1) {
                        setShowStyleOne(1)
                    } else {
                        setShowStyleTwo(1)
                    }
//                    setBookRatioRadius(radius = 1.5f, ratio = 0.px())
                }
            }

            OrderProductType.VC -> {
                coverImageView.apply {
                    setBookWidth(80.px())
                    setImageUrl(
                        url = null,
                        localDrawableRes = R.mipmap.lib_framework_pld_card_corner,
                        spuType = 0,
                        placeDrawableRes = R.mipmap.lib_framework_pld_card_corner,
                        errorDrawableRes = R.mipmap.lib_framework_pld_card_corner,
                        isChildrenHall = false
                    )
                    if (count > 1) {
                        setShowStyleOne(1)
                    } else {
                        setShowStyleTwo(1)
                    }
//                    setBookRatioRadius(radius = 1.5f, ratio = 0.px())
                }
            }

            OrderProductType.CP -> {
                coverImageView.apply {
                    setBookWidth(80.px())
                    setImageUrl(
                        url = null,
                        localDrawableRes = R.mipmap.lib_framework_pld_coupon_corner,
                        spuType = 0,
                        placeDrawableRes = R.mipmap.lib_framework_pld_coupon_corner,
                        errorDrawableRes = R.mipmap.lib_framework_pld_coupon_corner,
                        isChildrenHall = false
                    )
                    if (count > 1) {
                        setShowStyleOne(1)
                    } else {
                        setShowStyleTwo(1)
                    }
//                    setBookRatioRadius(radius = 1.5f, ratio = 0.px())
                }
            }

            else -> {
                when (productEntity.showStyleType) {
                    1 -> {
                        coverImageView.apply {
                            setBookWidth(80.px())
                            setImageUrl(
                                url = productEntity.imgUrl,
                                localDrawableRes = R.mipmap.lib_framework_pld_product,
                                spuType = 1,
                                placeDrawableRes = R.mipmap.lib_framework_pld_product,
                                errorDrawableRes = R.mipmap.lib_framework_pld_product,
                                isChildrenHall = false
                            )
                            if (count > 1) {
                                setShowStyleOne(1)
                            } else {
                                setShowStyleTwo(1)
                            }
//                            setBookRatioRadius(radius = 1.5f, ratio = 0.px())
                        }
                    }

                    2 -> {
                        coverImageView.apply {
                            setBookWidth(80.px())
                            setImageUrl(
                                url = productEntity.imgUrl,
                                spuType = 3,
                            )
                            if (count > 1) {
                                setShowStyleOne(3)
                            } else {
                                setShowStyleTwo(3)
                            }
                            setBookRadius(4.px())
                        }
                    }

                    else -> {
                        coverImageView.apply {
                            setBookWidth(80.px())
                            setImageUrl(
                                url = productEntity.imgUrl,
                                localDrawableRes = R.mipmap.lib_framework_pld_product,
                                spuType = 0,
                                placeDrawableRes = R.mipmap.lib_framework_pld_product,
                                errorDrawableRes = R.mipmap.lib_framework_pld_product,
                                isChildrenHall = false
                            )
                            if (count > 1) {
                                setShowStyleOne(1)
                            } else {
                                setShowStyleTwo(1)
                            }
//                            setBookRatioRadius(radius = 1.5f, ratio = 0.px())
                        }
                    }
                }

            }
        }
    }

    inner class ViewHolder(val binding: LibImDialogOrderAdapterOrderItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface OnItemClickListener {
        fun onItemClick(position: Int, data: Any)
    }
}