package com.sisyphe.im

import android.content.Context
import android.text.TextUtils
import androidx.core.net.toUri
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.Cache
import com.sisyphe.framework.R
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.gaea.pojo.order.response.OfflineAfterSaleOrderRecordEntity
import com.sisyphe.gaea.pojo.order.response.OfflineOrderDetailResponse
import com.sisyphe.gaea.pojo.order.response.OfflineOrderListResponse
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity.DiscountTag
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.order.response.OrderNewListResponseX
import com.sisyphe.gaea.pojo.order.response.OrderProductType
import com.sisyphe.gaea.pojo.order.response.OrderStatus
import com.sisyphe.im.bean.GoodsBean
import com.sisyphe.im.bean.OrderBean
import com.sisyphe.im.widget.GoodsDialog
import com.sisyphe.im.widget.OrderDialog
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.TimeUtil
import com.sobot.chat.SobotUIConfig
import com.sobot.chat.ZCSobotApi
import com.sobot.chat.api.enumtype.SobotChatTitleDisplayMode
import com.sobot.chat.api.model.ConsultingContent
import com.sobot.chat.api.model.Information
import com.sobot.chat.api.model.OrderCardContentModel
import com.sobot.chat.api.model.OrderCardContentModel.Goods
import com.sobot.chat.conversation.SobotChatActivity
import com.sobot.chat.listener.NewHyperlinkListener
import com.sobot.chat.listener.SobotPlusMenuListener
import com.sobot.chat.widget.kpswitch.view.ChattingPanelUploadView
import java.util.*
import kotlin.math.roundToInt

/**
 *Created by chm
 *on 2020/11/12
 */
class SisypheRobotUtil {

    companion object {
        const val ENTER_ORDER = 0
        const val ENTER_GOOD = 1
        const val ENTER_PERSONAL = 2

        // 待付款
        const val unPay = 1

        //待发货
        const val unSend = 2

        //部分发货
        const val partSend = 3

        //待收货
        const val unRecive = 4

        // 已完成(交易成功)
        const val success = 5

        // 已取消(分两种情况，一种是付款以后，一种是未付款)
        const val cancel = 6

        // 退款中
        const val refund = 7

    }

    private var goodsBean = GoodsBean()
    private var orderBean = OrderBean()

    //当前入口
    private var currentEnterType = 0

    /**
     * 设置人工客户的参数
     */
    fun initSisypheRobot(
        context: Context,
        enterType: Int,
        sourceName: String,
        orderType: Int? = -1
    ) {
        SobotUIConfig.sobot_moreBtnImgId =
            R.drawable.lib_im_manual_phone_icon//R.drawable.lib_im_manual_service_icon
        val info = Information()
        currentEnterType = enterType
        info.app_key = context.getString(R.string.lib_im_app_key)
        info.partnerid = Cache.userInfo?.userCode
        //隐藏留言功能 true 隐藏,false 显示,默认false
        info.isHideMenuLeave = true
        //隐藏评价功能 true 隐藏,false 显示,默认false
        info.isHideMenuSatisfaction = true
        if (enterType != ENTER_PERSONAL) {
            info.service_mode = 4
        }
        ZCSobotApi.openZCChat(context, info)
        initData(context, sourceName, orderType)
        customMenu()
    }


    /**
     * 设置自定义的功能
     */
    private fun initData(context: Context, sourceName: String, orderType: Int? = -1) {
        ZCSobotApi.setChatTitleDisplayMode(context, SobotChatTitleDisplayMode.Default, "", true)

        ZCSobotApi.setNewHyperlinkListener(object : NewHyperlinkListener {
            override fun onUrlClick(url: String): Boolean {
                //举例
                if (url.contains("申请售后")) {
                    ARouter.getInstance().build(Router.ActivityScope.afterSaleOrderList)
                        .navigation()
                    return true
                }
                //举例
                if (url.contains("物流查询")) {
                    ARouter.getInstance().build(Router.ActivityScope.orderListActivity)
                        .withInt(CommonConstant.BundleKey.POSITION, 3)
                        .navigation()
                    return true
                }
                if (url.contains("门店查询")) {
                    ARouter.getInstance().build(Router.ActivityScope.shopSearch)
                        .navigation()
                    return true
                }
                if (url.contains("发票服务")) {
                    ARouter.getInstance().build(Router.ActivityScope.receiptSearch)
                        .navigation()
                    return true
                }
                if (url.contains("spuCode")) {
                    val split = "&"
                    val strToken = StringTokenizer(url, split)
                    val spuStr = strToken.nextToken()
                    val spuCode = spuStr.substring(8, spuStr.length)
                    jumpGoodsDetails(
                        spuCode = spuCode,
                        sourceFrom = sourceName
                    )
                    return true
                }
                if (url.contains("orderCode")) {
                    val orderCode: String
                    var orderType = "0"
                    var isAfterSale = "0"
                    if (url.contains("isAfterSale")) {
                        val split = "&"
                        val strToken = StringTokenizer(url, split)
                        val orderCodeStr = strToken.nextToken()
                        orderCode = orderCodeStr.substring(10, orderCodeStr.length)
                        orderType = url.substring(url.length - 1, url.length)
                        val uri = "content://$url"
                        isAfterSale = uri.toUri().getQueryParameter("isAfterSale") ?: "0"
                    } else {
                        orderCode = url.substring(url.indexOf("=") + 1)
                    }

                    when (orderType) {
                        "0" -> {
                            //跳转到线上订单
                            if (isAfterSale == "0") {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.onlineOrderDetailActivity)
                                    .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                                    .navigation()
                            } else {
                                //售后
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.onlineAfterSaleOrderDetail)
                                    .withString(
                                        CommonConstant.BundleKey.AFTER_SALE_ORDERNO,
                                        orderCode
                                    )
                                    .navigation()
                            }
                        }

                        "1" -> {
                            //跳转到线下订单
                            if (isAfterSale == "0") {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.offlineOrderDetailActivity)
                                    .withString(CommonConstant.BundleKey.ORDERNO, orderCode)
                                    .navigation()
                            } else {
                                //售后
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.offlineAfterSaleOrderDetail)
                                    .withString(
                                        CommonConstant.BundleKey.AFTER_SALE_ORDERNO,
                                        orderCode
                                    )
                                    .navigation()
                            }
                        }

                        else -> {
                            ARouter.getInstance()
                                .build(Router.ActivityScope.onlineAfterSaleOrderDetail)
                                .withString(CommonConstant.BundleKey.AFTER_SALE_ORDERNO, orderCode)
                                .navigation()
                        }
                    }

                    return true
                }

                return false
            }

            override fun onEmailClick(email: String): Boolean {
                return false
            }

            override fun onPhoneClick(phone: String): Boolean {
                return false
            }
        })

        ZCSobotApi.setChatInitSuccessListener {
            when (currentEnterType) {
                ENTER_ORDER -> {
                    sendOrder(orderType ?: -1)
                }

                ENTER_GOOD -> {
                    sendGoods(goodsBean)
                }
            }
        }
        ZCSobotApi.setChatCustomerOnLineListener {
            when (currentEnterType) {
                ENTER_ORDER -> {
                    sendOrder(orderType ?: -1)
                }

                ENTER_GOOD -> {
                    sendGoods(goodsBean)
                }
            }
        }

    }

    /**
     * 智齿科技自定义菜单
     */
    private fun customMenu() {
        //添加扩展菜单数据
        val objects = arrayListOf<ChattingPanelUploadView.SobotPlusEntity>()
        /**
         * SobotPlusEntity为自定义菜单实体类
         * @param iconResId 菜单图标 drawableId
         * @param name      菜单名称
         * @param action    菜单动作 当点击按钮时会将对应action返回给callback
         * 以此作为依据，判断用户点击了哪个按钮
         */
        objects.add(
            ChattingPanelUploadView.SobotPlusEntity(
                R.drawable.lib_im_album_icon,
                "照片",
                "sobot_action_pic"
            )
        )
        objects.add(
            ChattingPanelUploadView.SobotPlusEntity(
                R.drawable.lib_im_camera_icon,
                "相机",
                "sobot_action_camera"
            )
        )
        objects.add(
            ChattingPanelUploadView.SobotPlusEntity(
                R.drawable.lib_im_order_icon,
                "订单",
                "action_order"
            )
        )
        objects.add(
            ChattingPanelUploadView.SobotPlusEntity(
                R.drawable.lib_im_goods_icon,
                "商品",
                "action_goods"
            )
        )
        //添加数据
        SobotUIConfig.pulsMenu.menus = objects
        //设置回调
        SobotUIConfig.pulsMenu.sSobotPlusMenuListener =
            SobotPlusMenuListener { _, action -> //action与实体类中的action对应
                when (action) {
                    "sobot_action_pic" -> {
                        SobotChatActivity.activity.chatFragment.btnPicture()
                    }

                    "sobot_action_camera" -> {
                        SobotChatActivity.activity.chatFragment.btnCameraPicture()
                    }

                    "action_order" -> {
                        OrderDialog().apply {
                            setOnDialogCallback { _, data ->
                                var skuName: String? = ""
                                var skuImageUrl: String? = ""
                                var orderCode: String? = ""
                                var orderOnlineStatus = 0
                                var orderOfflineStatus = OrderStatus.WAIT_PAY
                                var tradeAmount = 0.0
                                var totalCount = 0
                                var orderUrl: String? = ""
                                var createTime: String? = ""
                                if (data is OrderNewListResponseX.DataBean) {
                                    skuName = data.orderListInfoV2DTO?.get(0)?.skuName
                                    skuImageUrl = data.orderListInfoV2DTO?.get(0)?.skuImageUrl
                                    orderCode = data.orderMainInfoDTO?.orderCode
                                    orderOnlineStatus = data.orderMainInfoDTO?.orderStatus ?: 0
                                    tradeAmount =
                                        data.orderMainInfoDTO?.tradeAmount?.toDouble() ?: 0.0
                                    if (data.orderListInfoV2DTO != null && (data.orderListInfoV2DTO?.size
                                            ?: 0) > 0
                                    ) {
                                        for (index in 0 until (data.orderListInfoV2DTO?.size
                                            ?: 0)) {
                                            totalCount += data.orderListInfoV2DTO?.get(index)?.amount
                                                ?: 0
                                        }
                                    }
                                    orderUrl =
                                        "orderCode=${data.orderMainInfoDTO?.orderCode}&isAfterSale=0&orderType=0"
                                    createTime = (TimeUtil.convertStringToDate(
                                        data.orderMainInfoDTO?.createTime,
                                        TimeUtil.MYYYYM_MDDHHMM_FORMAT
                                    ).time).toString()
                                } else if (data is OfflineOrderListResponse.OfflineOrderListEntity) {
                                    skuName = data.goodsList[0].name
                                    skuImageUrl = dealCover(data.goodsList[0])
                                    orderCode = data.orderCode
                                    orderOfflineStatus = data.orderStatus
                                    tradeAmount = data.tradeAmount
                                    totalCount = data.productTotalNum
                                    orderUrl =
                                        "orderCode=${data.orderCode}&isAfterSale=0&orderType=1"
                                    createTime = (TimeUtil.convertStringToDate(
                                        data.createTime,
                                        TimeUtil.MYYYYM_MDDHHMM_FORMAT
                                    ).time).toString()
                                }
                                val goodsList: MutableList<Goods> = ArrayList()
                                goodsList.add(Goods(skuName, skuImageUrl))
                                val orderCardContent = OrderCardContentModel()
                                //订单编号（必填）
                                orderCardContent.orderCode = orderCode
                                //订单状态
                                //待付款:1 待发货:2 运输中:3 派送中:4 已完成:5 待评价:6 已取消:7
                                if (data is OrderNewListResponseX.DataBean) {
                                    //线上订单状态转换为三方订单状态
                                    orderCardContent.orderStatus =
                                        switchOnlineOrderStatus(orderOnlineStatus)
                                } else if (data is OfflineOrderListResponse.OfflineOrderListEntity) {
                                    //线下订单状态转换为三方订单状态
                                    orderCardContent.orderStatus =
                                        switchOfflineOrderStatus(orderOfflineStatus)
                                }
                                //订单总金额(单位是分)
                                orderCardContent.totalFee = (tradeAmount * 100).toInt()
                                //订单商品总数
                                orderCardContent.goodsCount = totalCount.toString()
                                //订单链接
                                orderCardContent.orderUrl = orderUrl
                                //订单创建时间
                                orderCardContent.createTime = createTime
                                //订单商品集合
                                orderCardContent.goods = goodsList
                                ZCSobotApi.sendOrderGoodsInfo(
                                    SobotChatActivity.activity,
                                    orderCardContent
                                )

                                dismiss()
                            }
                        }.open(SobotChatActivity.activity.supportFragmentManager)
                    }

                    "action_goods" -> {
                        GoodsDialog(SobotChatActivity.activity).apply {
                            setOnDialogCallback { _, data ->
                                sendGoods(data)
                            }
                        }.open(SobotChatActivity.activity.supportFragmentManager)
                    }
                }
            }

    }

    /**
     * 线上订单客服咨询
     */
    fun setOnlineOrderDetail(context: Context, data: OrderDetailV2lResponseX.DataBean?) {
        if (data != null) {
            orderBean.orderCode = data.orderMainInfoDTO?.orderCode ?: ""
            orderBean.isAfterSale = 0

            //转状态
            //待付款:1 待发货:2 运输中:3 派送中:4 已完成:5 待评价:6 已取消:7
            orderBean.orderStatus = switchOnlineOrderStatus(data.orderMainInfoDTO?.orderStatus ?: 0)
            orderBean.createTime = data.orderMainInfoDTO?.createTime ?: "0"

            if (data.orderDetailV2DTOList != null && (data.orderDetailV2DTOList?.size ?: 0) > 0) {
                if (data.orderDetailV2DTOList?.get(0) != null && (data.orderDetailV2DTOList?.size
                        ?: 0) > 0
                ) {
                    var skuName = data.orderDetailV2DTOList?.get(0)?.appShowName ?: ""
                    if (TextUtils.isEmpty(skuName)) {
                        skuName = data.orderDetailV2DTOList?.get(0)?.skuName ?: ""
                    }
                    orderBean.skuName = skuName
                    orderBean.skuImageUrl = data.orderDetailV2DTOList?.get(0)?.skuImageUrl ?: ""
                }
            }

            var totalSize = 0
            data.orderDetailV2DTOList?.forEach {
                totalSize += it.amount
            }

            orderBean.goodsCount = totalSize.toString()
            val newTotal: Double = data.orderMainInfoDTO?.tradeAmount?.toDouble() ?: 0.0
            orderBean.totalFee = (newTotal * 100).toInt()

            initSisypheRobot(
                context = context,
                enterType = ENTER_ORDER,
                sourceName = "订单详情页",
                orderType = 0
            )
        }
    }

    /**
     * 线下订单咨询客服
     */
    fun setOfflineOrderDetail(
        context: Context,
        offlineOrderDetailEntity: OfflineOrderDetailResponse.OfflineOrderDetailEntity
    ) {
        orderBean.orderCode = offlineOrderDetailEntity.orderCode
        orderBean.isAfterSale = 0

        //转状态
        //待付款:1 待发货:2 运输中:3 派送中:4 已完成:5 待评价:6 已取消:7
        orderBean.orderStatus = when (offlineOrderDetailEntity.orderStatus) {
            OrderStatus.PART_OF_DELIVER -> 2
            OrderStatus.WAIT_RECEIVING -> 3
            OrderStatus.REFUNDING -> 5
            OrderStatus.TRADE_CANCELED -> 7
            else -> 1
        }
        orderBean.createTime = offlineOrderDetailEntity.createTime
        orderBean.goodsCount = String.format("%d", offlineOrderDetailEntity.goodsList.size)
        orderBean.totalFee = (offlineOrderDetailEntity.totalAmount * 100).roundToInt()

        if (offlineOrderDetailEntity.goodsList.isNotEmpty()) {
            val skuName = offlineOrderDetailEntity.goodsList[0].name
            orderBean.skuName = skuName

            dealCover(offlineOrderDetailEntity.goodsList[0])
        } else if (offlineOrderDetailEntity.askCardList.size > 0) {
            //阅读卡/储值卡
            orderBean.skuName = offlineOrderDetailEntity.askCardList[0].askCardTypeName
            orderBean.skuImageUrl = "VC"

            var count = 0
            offlineOrderDetailEntity.askCardList.forEach {
                count += it.num
            }
            orderBean.goodsCount = String.format("%d", count)
        }

        initSisypheRobot(
            context = context,
            enterType = ENTER_ORDER,
            sourceName = "订单详情页",
            orderType = 1
        )
    }

    /**
     * 线上订单售后客服咨询
     */
    fun setOnlineAfterSaleOderDetail(context: Context, data: OrderEntity) {
        orderBean.isAfterSale = 1
        orderBean.orderCode = data.afterSaleOrderCode ?: ""
        orderBean.orderStatus = 8
        orderBean.createTime = data.createTime ?: ""

        if (data.detailList.isNotEmpty()) {
            orderBean.skuName = data.detailList[0].skuName
            orderBean.skuImageUrl = data.detailList[0].skuImageUrl
        }

        var totalSize = 0
        data.detailList.forEach {
            totalSize += it.afterSaleAmount
        }

        orderBean.goodsCount = totalSize.toString()
        when (data.orderStatus) {
            1, 2, 7, 8 -> {
                orderBean.totalFee =
                    ((data.applyFreightRefundAmount + data.applyProductRefundAmount) * 100).toInt()
            }

            3, 4, 5 -> {
                orderBean.totalFee =
                    ((data.actualProductRefundAmount + data.actualFreightRefundAmount) * 100).toInt()
            }

            6 -> {
                orderBean.totalFee = (data.actualTotalRefundAmount * 100).toInt()
            }
        }
        initSisypheRobot(context = context, enterType = ENTER_ORDER, sourceName = "", orderType = 0)
    }

    /**
     * 线下订单售后客服咨询
     */
    fun setOfflineAfterSaleOderDetail(context: Context, data: OfflineAfterSaleOrderRecordEntity) {
        orderBean.isAfterSale = 1
        orderBean.orderCode = data.afterSaleOrderCode
        orderBean.orderStatus = 8
        orderBean.createTime = data.createTime
        orderBean.goodsCount = String.format("%d", data.goodsList.size)
        orderBean.totalFee = (data.actualProductRefundAmount * 100).toInt()

        if (data.goodsList.isNotEmpty()) {
            orderBean.skuName = data.goodsList[0].name
            dealCover(data.goodsList[0])
        } else if (data.askCardList.size > 0) {
            //阅读卡/储值卡
            orderBean.skuName = data.askCardList[0].askCardTypeName
            orderBean.skuImageUrl = "VC"

            var count = 0
            data.askCardList.forEach {
                count += it.num
            }
            orderBean.goodsCount = String.format("%d", count)
        }
        initSisypheRobot(context = context, enterType = ENTER_ORDER, sourceName = "", orderType = 1)
    }

    private fun dealCover(offlineEntity: OfflineOrderProductEntity?): String {
        if (offlineEntity?.imgUrl?.isNotEmpty() == true) {
            orderBean.skuImageUrl = offlineEntity.imgUrl
        } else if (offlineEntity?.discountTag == DiscountTag.EXCITATION_GIFT) {
            orderBean.skuImageUrl = "EXCITATION_GIFT"
        } else if (offlineEntity?.discountTag == DiscountTag.EXCITATION_COUPON) {
            orderBean.skuImageUrl = "EXCITATION_COUPON"
        } else if (offlineEntity?.discountTag == DiscountTag.EXCITATION_USER) {
            orderBean.skuImageUrl = "EXCITATION_USER"
        } else if (offlineEntity?.firstCategory == OrderProductType.VC) {
            orderBean.skuImageUrl = "VC"
        } else if (offlineEntity?.firstCategory == OrderProductType.CF) {
            orderBean.skuImageUrl = "CF"
        } else if (offlineEntity?.firstCategory == OrderProductType.CP) {
            orderBean.skuImageUrl = "CP"
        } else {
            orderBean.skuImageUrl = offlineEntity?.imgUrl
        }
        return orderBean.skuImageUrl ?: ""
    }

    /**
     * 发送订单
     */
    fun sendOrder(orderType: Int) {
        val goodsList: MutableList<Goods> = ArrayList()
        goodsList.add(Goods(orderBean.skuName, orderBean.skuImageUrl))
        val orderCardContent = OrderCardContentModel()
        //订单编号（必填）
        orderCardContent.orderCode = orderBean.orderCode
        //订单状态
        //待付款:1 待发货:2 运输中:3 派送中:4 已完成:5 待评价:6 已取消:7
        orderCardContent.orderStatus = orderBean.orderStatus
        //订单总金额(单位是分)
        orderCardContent.totalFee = orderBean.totalFee
        //订单商品总数
        orderCardContent.goodsCount = orderBean.goodsCount
        //订单链接
        if (orderType != -1) {
            orderCardContent.orderUrl =
                "orderCode=${orderBean.orderCode}&isAfterSale=${orderBean.isAfterSale}&orderType=${orderType}"
        } else {
            orderCardContent.orderUrl =
                "orderCode=${orderBean.orderCode}&isAfterSale=${orderBean.isAfterSale}"
        }
        //订单创建时间
        orderCardContent.createTime = (TimeUtil.convertStringToDate(
            orderBean.createTime,
            TimeUtil.MYYYYM_MDDHHMMSS_FORMAT
        ).time).toString()
        //订单商品集合
        orderCardContent.goods = goodsList
        ZCSobotApi.sendOrderGoodsInfo(SobotChatActivity.activity, orderCardContent)
    }

    /**
     * 添加商品
     */
    fun setGoodDetail(context: Context, data: GoodsBean) {
        goodsBean = data
        initSisypheRobot(context = context, enterType = ENTER_GOOD, sourceName = "商品页")
    }

    /**
     * 发送商品
     */
    fun sendGoods(data: GoodsBean) {
        //咨询内容
        val consultingContent = ConsultingContent()
        //咨询内容标题，必填
        consultingContent.sobotGoodsTitle = data.spuName
        //咨询内容图片，选填 但必须是图片地址
        consultingContent.sobotGoodsImgUrl = data.imgUrl
        //咨询来源页，必填
        consultingContent.sobotGoodsFromUrl = "spuCode=${data.spuCode}&spuType=${data.spuType}"
        //描述，选填
        consultingContent.sobotGoodsDescribe = data.describe
        //标签，选填
        consultingContent.sobotGoodsLable = "¥ " + data.salePrice

        ZCSobotApi.sendProductInfo(SobotChatActivity.activity, consultingContent)
    }

    /**
     * 转换线上订单状态给第三方
     * 三方状态：待付款:1 待发货:2 运输中:3 派送中:4 已完成:5 待评价:6 已取消:7
     */
    private fun switchOnlineOrderStatus(status: Int): Int {
        return when (status) {
            partSend -> 2
            unRecive -> 3
            cancel -> 7
            refund -> 5
            else -> status
        }
    }


    /**
     * 转换线下订单状态给第三方
     * 三方状态：待付款:1 待发货:2 运输中:3 派送中:4 已完成:5 待评价:6 已取消:7
     */
    private fun switchOfflineOrderStatus(status: OrderStatus): Int {
        return when (status) {
            OrderStatus.WAIT_PAY -> 1
            OrderStatus.WAIT_DELIVER -> 2
            OrderStatus.PART_OF_DELIVER -> 3
            OrderStatus.WAIT_RECEIVING -> 4
            OrderStatus.TRADE_SUCCEED -> 5
            OrderStatus.TRADE_CANCELED -> 7
            else -> 0
        }
    }


}