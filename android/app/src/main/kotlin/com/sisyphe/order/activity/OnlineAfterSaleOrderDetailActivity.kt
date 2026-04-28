package com.sisyphe.order.activity

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.Message
import android.text.Html
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextPaint
import android.text.TextUtils
import android.text.style.ClickableSpan
import android.view.Gravity
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.widget.NestedScrollView
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.SimpleItemAnimator
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AfterSaleViewModel
import com.gyf.immersionbar.ImmersionBar

import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.framework.widget.GridSpacingItemDecoration
import com.sisyphe.gaea.entity.DeliveryDetailsRunningWaterEntity
import com.sisyphe.gaea.entity.LogisticsEntity
import com.sisyphe.gaea.entity.OrderCreateInfoEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.gaea.entity.OrderType
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.CancelApplyAfterSaleRequest
import com.sisyphe.gaea.pojo.order.response.AfterSaleOrderDetailResponseX
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.gaea.pojo.request.AfterSaleReceiptRequest
import com.sisyphe.gaea.pojo.response.AfterSaleShipmentEntity
import com.sisyphe.im.SisypheRobotUtil
import com.sisyphe.login.event.LoginResultEvent

import com.sisyphe.framework.networkAvailable
import com.sisyphe.mobile.R
import com.sisyphe.order.activity.adapter.AfterSaleOrderDetailPicAdapter
import com.sisyphe.order.activity.adapter.ApplyAfterSaleProductAdapter
import com.sisyphe.order.activity.shopping.CovertToEntity
import com.sisyphe.mobile.databinding.LibOrderActivityAfterSaleOrderDetailBinding
import com.sisyphe.order.fragment.adapter.orderStatusConvert
import com.sisyphe.order.widget.dialog.OrderDialogFragmentHelper
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.computeTextLen
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.Timer
import java.util.TimerTask
import kotlin.math.abs

@Route(path = Router.ActivityScope.onlineAfterSaleOrderDetail, name = "线上售后订单详情")
@AndroidEntryPoint
class OnlineAfterSaleOrderDetailActivity : AppCompatActivity() {

    private var response: AfterSaleOrderDetailResponseX? = null

    @Autowired(name = CommonConstant.BundleKey.AFTER_SALE_ORDERNO)
    @JvmField
    var afterOrderNo: String? = null

    @Autowired(name = CommonConstant.BundleKey.AFTER_SALE_ORDER_STATE)
    @JvmField
    var afterOrderState: String? = null

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    lateinit var binding: LibOrderActivityAfterSaleOrderDetailBinding

    private var afterSaleShipmentEntity: AfterSaleShipmentEntity? = null

    private val productAdapter by lazy { ApplyAfterSaleProductAdapter(this, isClick = true) }

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityAfterSaleOrderDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ImmersionBar.with(this)
            .statusBarView(binding.statusBar)
            .init()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding.libOrderActivityOrderAfterDetailFailed.setRefreshShow(true)
        binding.libOrderActivityOrderAfterDetailFailed.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                getOrderDetail()
            }
        })

        with(binding.libOrderActivityAfterSaleOrderDetailRecyclerView) {
            this.layoutManager = LinearLayoutManager(context)
            this.adapter = productAdapter
            (this.itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
        }

        afterOrderState?.let { setTitleBgColor(it) }

        binding.libOrderActivityAfterSaleOrderDetailNavBack.setOnClickListener { onBackPressed() }

        binding.libOrderActivityAfterSaleOrderDetailLinkMm.setOnClickListener {
            if (response != null) {
                val data = response?.data
                if (data != null) {
                    SisypheRobotUtil().setOnlineAfterSaleOderDetail(this, data)
                }
            } else {
                toast("没有订单数据")
            }
        }

        binding.libOrderNsvContent.setOnScrollChangeListener { _: NestedScrollView?, _: Int, scrollY: Int, _: Int, _: Int ->
            val height = binding.libOrderActivityAfterSaleOrderDetailOverride.measuredHeight / 2f
            when {
                scrollY >= height -> {
                    ImmersionBar.with(this@OnlineAfterSaleOrderDetailActivity)
                        .statusBarDarkFont(true)
                        .init()
                    binding.libOrderVBg.alpha = 1F
                    binding.libOrderActivityAfterSaleOrderDetailNavBack.loadSrcImage(R.drawable.lib_framework_ic_back_dark)
                    binding.libOrderActivityAfterSaleOrderDetailLinkMm.setTextColor(ContextCompat.getColor(this, android.R.color.black))
                    binding.libOrderTvTitle.setTextColor(ContextCompat.getColor(this@OnlineAfterSaleOrderDetailActivity, android.R.color.black))
                    binding.libOrderTvTitle.visibility = View.VISIBLE
                }

                scrollY < height && scrollY > 0 -> {
                    ImmersionBar.with(this@OnlineAfterSaleOrderDetailActivity)
                        .statusBarDarkFont(false)
                        .init()
                    binding.libOrderActivityAfterSaleOrderDetailNavBack.loadSrcImage(R.drawable.lib_framework_ic_back_light)
                    binding.libOrderActivityAfterSaleOrderDetailLinkMm.setTextColor(ContextCompat.getColor(this, android.R.color.white))
                    binding.libOrderTvTitle.setTextColor(ContextCompat.getColor(this@OnlineAfterSaleOrderDetailActivity, android.R.color.white))
                    binding.libOrderTvTitle.visibility = View.VISIBLE
                    binding.libOrderVBg.alpha = 0.1f
                }

                scrollY <= 0 -> {
                    binding.libOrderVBg.alpha = 0F
                    binding.libOrderTvTitle.visibility = View.GONE
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        getOrderDetail()
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
        if (::timer.isInitialized) {
            timer.cancel()
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: LoginResultEvent) {
        //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
        val resultCode = event.resultCode
        if (resultCode == 0) {
            getOrderDetail()
        }
    }

    /**
     * 设置标题背景色
     * @param afterOrderState 订单状态
     */
    private fun setTitleBgColor(afterOrderState: String) {
        binding.libOrderVBg.setBackgroundColor(ContextCompat.getColor(this@OnlineAfterSaleOrderDetailActivity, android.R.color.white))
        binding.libOrderVBg.alpha = 0f
        if (TextUtils.equals("7", afterOrderState) || TextUtils.equals("8", afterOrderState)) {
            binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_red)
        } else {
            binding.topBg.setImageResource(R.mipmap.lib_order_ic_detail_top_green)
        }
    }

    // 是否第一次打开
    private var isFirstOpen = true

    override fun onResume() {
        super.onResume()
        if (!isFirstOpen) {
            getOrderDetail()
        }
        isFirstOpen = false
    }

    /**
     * 获取订单详情
     */
    private fun getOrderDetail() {
        afterOrderNo?.let { afterOrderNo ->
            afterSaleViewModel.doGetAfterSaleOrderDetail(afterOrderNo).observe(this) {
                val response = it.response
                if (null != response) {
                    getAfterSaleOrderDetailSuccess(response)
                    initFailedView(type = FailedView.FAILED_NORMAL)
                } else {
                    initFailedView(type = FailedView.V2_FAILED_FAIL)
                }
            }
        }
    }

    private fun getStrTimeFen(payRemainingTime: String?, type: Int): SpannableStringBuilder {
        val builder = SpannableStringBuilder()
        if (type == 0) {
            builder.append("待寄回剩余时间：")
        } else {
            builder.append("还剩余")
        }
        if (payRemainingTime != null) {
            try {
                val interval = abs(payRemainingTime.toLong())
                val day = interval / 1000 / 60 / 60 / 24
                val hour = (interval - day * 1000 * 60 * 60 * 24) / 1000 / 60 / 60
                val minute = (interval - day * 1000 * 60 * 60 * 24 - hour * 1000 * 60 * 60) / 1000 / 60
                val second = (interval - day * 1000 * 60 * 60 * 24 - hour * 1000 * 60 * 60 - minute * 1000 * 60) / 1000

                //v1.10.0 中取消了天数前面的0
                val clickString1 = SpannableString(day.let { /*if (it < 10) "0$it" else "$it" }*/"$it" })

                clickString1.setSpan(object : ClickableSpan() {
                    override fun updateDrawState(ds: TextPaint) {
                        super.updateDrawState(ds)
                        ds.isUnderlineText = false
                        ds.color = Color.WHITE
                        ds.clearShadowLayer()
                        ds.typeface = Typeface.DEFAULT_BOLD
                        ds.textSize = 16f.roundPx().toFloat()
                    }

                    override fun onClick(widget: View) {
                    }
                }, 0, clickString1.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

                val clickString2 = SpannableString(hour.let { if (it < 10) "0$it" else "$it" })
                clickString2.setSpan(object : ClickableSpan() {
                    override fun updateDrawState(ds: TextPaint) {
                        super.updateDrawState(ds)
                        ds.isUnderlineText = false
                        ds.color = Color.WHITE
                        ds.clearShadowLayer()
                        ds.typeface = Typeface.DEFAULT_BOLD
                        ds.textSize = 16f.roundPx().toFloat()
                    }

                    override fun onClick(widget: View) {
                    }
                }, 0, clickString2.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

                val clickString3 = SpannableString(minute.let { if (it < 10) "0$it" else "$it" })
                clickString3.setSpan(object : ClickableSpan() {
                    override fun updateDrawState(ds: TextPaint) {
                        super.updateDrawState(ds)
                        ds.isUnderlineText = false
                        ds.color = Color.WHITE
                        ds.clearShadowLayer()
                        ds.typeface = Typeface.DEFAULT_BOLD
                        ds.textSize = 16f.roundPx().toFloat()
                    }

                    override fun onClick(widget: View) {
                    }
                }, 0, clickString3.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)

                val clickString4 = SpannableString(second.let { if (it < 10) "0$it" else "$it" })
                clickString4.setSpan(object : ClickableSpan() {
                    override fun updateDrawState(ds: TextPaint) {
                        super.updateDrawState(ds)
                        ds.isUnderlineText = false
                        ds.color = Color.WHITE
                        ds.clearShadowLayer()
                        ds.typeface = Typeface.DEFAULT_BOLD
                        ds.textSize = 16f.roundPx().toFloat()
                    }

                    override fun onClick(widget: View) {
                    }
                }, 0, clickString4.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                builder.append(clickString1).append("天")
                    .append(clickString2).append("小时")
                    .append(clickString3).append("分")
                if (type == 1) {
                    builder.append("自动确认")
                } else {
                    builder.append(clickString4).append("秒")
                }
            } catch (ignore: Exception) {
            }
        }

        return builder
    }

    private var mHandler: Handler = object : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            binding.libOrderActivityAfterSaleOrderDetailOrderLeftTime.text = getStrTimeFen(leftTime.toString(), msg.what)
        }
    }

    var leftTime = 0L

    lateinit var timer: Timer

    private fun countDown(payRemainingTime: String?, afterSaleType: Int, orderStatus: Int) {
        if (payRemainingTime != null) {
            val end = payRemainingTime.toLong()
            leftTime = abs(end)
            mHandler.sendEmptyMessage(
                if (afterSaleType != 3) {
                    0
                } else {
                    if (orderStatus == 19) 1 else 0
                }
            )
            //延迟0毫秒（即立即执行）开始，每隔1000毫秒执行一次
            if (::timer.isInitialized) {
                timer.cancel()
            }
            timer = Timer()
            timer.schedule(object : TimerTask() {
                override fun run() {
                    if (leftTime >= 1000) {
                        leftTime -= 1000
                        mHandler.sendEmptyMessage(
                            if (afterSaleType != 3) {
                                0
                            } else {
                                if (orderStatus == 19) 1 else 0
                            }
                        )
                    } else {
                        if (::timer.isInitialized) {
                            timer.cancel()
                        }
                        getOrderDetail()
                    }
                }
            }, 1000, 1000)
        }
    }

    private fun getAfterSaleOrderDetailSuccess(response: AfterSaleOrderDetailResponseX) {
        val afterSaleOrderDetailBean = response.data
        this.response = response
        /**
         * 补差价订单商品不能点击
         */
        if (afterSaleOrderDetailBean.orderType == OrderType.PAY_DIFFERENCE.name) {
            productAdapter.setEnableClick(false)
        }
        // 订单已删除
        if (afterSaleOrderDetailBean.orderInfo?.isDeletedClient == 1) {
            initFailedView("该订单已被删除", FailedView.V2_DELETE)
            binding.libOrderActivityAfterSaleOrderDetailNavBack.loadSrcImage(R.drawable.lib_framework_ic_back_dark)
            statusBarLightModeFullScreen()
        } else {
            binding.libOrderActivityAfterSaleOrderDetailOrderProcess.setOrderStatus(
                afterSaleOrderDetailBean,
                binding.libOrderActivityAfterSaleOrderDetailOrderDescription,
                binding.libOrderActivityAfterSaleOrderDetailOrderLeftTime
            )

            if (View.VISIBLE == binding.libOrderActivityAfterSaleOrderDetailOrderLeftTime.visibility) {// 开启定时器
                if (afterSaleOrderDetailBean.afterSaleType == 3) {
                    if (afterSaleOrderDetailBean.orderStatus == 19) {
                        if (null == response.data.receiptRemainingTime) {
                            binding.libOrderActivityAfterSaleOrderDetailOrderLeftTime.visibility = View.GONE
                        } else {
                            countDown(response.data.receiptRemainingTime, response.data.afterSaleType, response.data.orderStatus)
                        }
                    } else {
                        if (null == response.data.systemCancelDuration) {
                            binding.libOrderActivityAfterSaleOrderDetailOrderLeftTime.visibility = View.GONE
                        } else {
                            countDown(response.data.systemCancelDuration, response.data.afterSaleType, response.data.orderStatus)
                        }
                    }
                } else {
                    if (null == response.data.systemCancelDuration) {
                        binding.libOrderActivityAfterSaleOrderDetailOrderLeftTime.visibility = View.GONE
                    } else {
                        countDown(response.data.systemCancelDuration, response.data.afterSaleType, response.data.orderStatus)
                    }
                }
            }
            binding.libOrderActivityAfterSaleOrderDetailOperateButton.visibility = View.GONE
            binding.libOrderActivityAfterSaleOrderDetailBackButton.visibility = View.GONE
            when (afterSaleOrderDetailBean.afterSaleType) {
                1 -> {
                    when (afterSaleOrderDetailBean.orderStatus) {
                        1, 2, 3 -> {
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.text = "取消售后"
                        }
                    }
                }

                2 -> {
                    when (afterSaleOrderDetailBean.orderStatus) {
                        1, 2 -> {
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.text = "取消售后"
                        }

                        3 -> {
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.text = "取消售后"
                            binding.libOrderActivityAfterSaleOrderDetailBackButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailBackButton.text = "寄回商品"
                        }
                    }
                }

                3 -> {
                    //换货
                    when (afterSaleOrderDetailBean.orderStatus) {
                        15 -> {
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.text = "取消售后"
                        }

                        16 -> {
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.text = "取消售后"
                            binding.libOrderActivityAfterSaleOrderDetailBackButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailBackButton.text = "寄回商品"
                        }

                        18 -> {
                            exchangeGoodsLogistics(afterSaleOrderDetailBean.afterSaleOrderCode)
                            binding.libOrderActivityAfterSaleOrderDetailBackButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailBackButton.text = "物流信息"
                        }

                        19 -> {
                            exchangeGoodsLogistics(afterSaleOrderDetailBean.afterSaleOrderCode)
                            binding.libOrderActivityAfterSaleOrderDetailBackButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailBackButton.text = "物流信息"
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailOperateButton.text = "确认收货"
                        }

                        6 -> {
                            exchangeGoodsLogistics(afterSaleOrderDetailBean.afterSaleOrderCode)
                            binding.libOrderActivityAfterSaleOrderDetailBackButton.visibility = View.VISIBLE
                            binding.libOrderActivityAfterSaleOrderDetailBackButton.text = "物流信息"
                        }
                    }
                }
            }
            binding.libOrderActivityAfterSaleOrderDetailBackButton.setOnClickListener {
                when (afterSaleOrderDetailBean.afterSaleType) {
                    2 -> {
                        if (afterSaleOrderDetailBean.orderStatus == 3) {
                            ARouter.getInstance()
                                .build(Router.ActivityScope.applyAfterSalePostBack)
                                .withParcelable(CommonConstant.BundleKey.SERIALIZABLE_OBJECT, afterSaleOrderDetailBean)
                                .navigation()
                        }
                    }

                    3 -> {
                        //换货
                        when (afterSaleOrderDetailBean.orderStatus) {
                            16 -> {
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.applyAfterSalePostBack)
                                    .withParcelable(CommonConstant.BundleKey.SERIALIZABLE_OBJECT, afterSaleOrderDetailBean)
                                    .navigation()
                            }

                            18, 19, 6 -> {
                                //进入配送信息
                                afterSaleShipmentEntity?.let { shipments ->
                                    if (shipments.detailsDTOList.size > 1) {
                                        ARouter.getInstance()
                                            .build(Router.ActivityScope.orderLogisticsList)
                                            .withParcelable(
                                                CommonConstant.BundleKey.ORDER_DETAIL_ENTITY,
                                                OrderDetailV2lResponseX.DataBean(
                                                    appOrderDeliveryDetailsDTOS = shipments.detailsDTOList,
                                                    orderConsigneeInfoV2DTO = shipments.orderConsigneeInfoV2DTO,
                                                    appOrderCreateInfoDTOS = mutableListOf(OrderCreateInfoEntity(orderCode = shipments.afterSaleOrderCode, orderId = afterOrderNo)),
                                                    orderLogisticsV2DTOS = shipments.orderLogisticsV2DTOS as ArrayList<LogisticsEntity>,
                                                    orderDetailV2DTOList = shipments.orderDetailV2DTOList as ArrayList<OrderProductEntity>,
                                                )
                                            )
                                            .withInt(CommonConstant.BundleKey.LOGISTICS_TYPE, 1)
                                            .navigation()
                                    } else {
                                        ARouter.getInstance()
                                            .build(Router.ActivityScope.orderLogisticsDetailNew)
                                            .withParcelable(
                                                CommonConstant.BundleKey.ORDER_DETAIL_ENTITY,
                                                OrderDetailV2lResponseX.DataBean(
                                                    appOrderDeliveryDetailsDTOS = shipments.detailsDTOList,
                                                    orderConsigneeInfoV2DTO = shipments.orderConsigneeInfoV2DTO,
                                                    appOrderCreateInfoDTOS = mutableListOf(OrderCreateInfoEntity(orderCode = shipments.afterSaleOrderCode, orderId = afterOrderNo)),
                                                    orderLogisticsV2DTOS = shipments.orderLogisticsV2DTOS as ArrayList<LogisticsEntity>,
                                                    orderDetailV2DTOList = shipments.orderDetailV2DTOList as ArrayList<OrderProductEntity>,
                                                )
                                            )
                                            .withString(CommonConstant.BundleKey.DATA, "")
                                            .withInt(CommonConstant.BundleKey.LOGISTICS_TYPE, 1)
                                            .withInt(CommonConstant.BundleKey.NUM, 0)
                                            .navigation()
                                    }
                                }
                            }
                        }
                    }
                }
            }

            binding.libOrderActivityAfterSaleOrderDetailOperateButton.setOnClickListener { _ ->
                when (afterSaleOrderDetailBean.afterSaleType) {
                    1, 2 -> {
                        when (afterSaleOrderDetailBean.orderStatus) {
                            1, 2, 3 -> {
                                showCancelSale()
                            }
                        }
                    }

                    3 -> {
                        //换货
                        when (afterSaleOrderDetailBean.orderStatus) {
                            15, 16 -> {
                                showCancelSale()
                            }

                            19 -> {
                                //确认收货
                                OrderDialogFragmentHelper.showQuitDialog(this, "确认收货？") {
                                    val request = AfterSaleReceiptRequest()
                                    request.afterSaleOrderCode = afterSaleOrderDetailBean.afterSaleOrderCode
                                    afterSaleViewModel.confirmReceipt(request).observe(this) {
                                        val res = it.response
                                        if (null != res) {
                                            doCancelApplyAfterSaleSuccess()
                                        } else {
                                            toast(it.errorResponse?.errorMessage)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

            }

            binding.libOrderActivityAfterSaleOrderDetailOrderStatus.apply {
                text = afterSaleOrderDetailBean.orderStatusMark ?: orderStatusConvert(afterSaleOrderDetailBean.orderStatus, afterSaleOrderDetailBean.afterSaleType)
            }
            //orderStatus (integer, optional): 订单状态1:待退款审核;2:待退货审核;3:待退货寄回;4:待退货确认;5:退款中;6:售后成功;7:售后失败;8:售后取消;
            //3,4,5,6显示实际退款金额  actualTotalRefundAmount
            //1,2,7,8显示预计退款金额   applyFreightRefundAmount (number, optional): 申请运费退款金额 ++++++ applyProductRefundAmount (number, optional): 申请的商品退款金额
            if (afterSaleOrderDetailBean.afterSaleType == 3) {
                binding.libOrderActivityAfterSaleOrderDetailMoneyView.visibility = View.GONE
            } else {
                when (afterSaleOrderDetailBean.orderStatus) {
                    1, 2, 7, 8 -> {
                        binding.libOrderActivityAfterSaleOrderDetailMoneyView.visibility = View.VISIBLE
                        binding.libOrderActivityAfterSaleOrderDetailMoneyTitle.text = "预计退款金额"
                        binding.libOrderActivityAfterSaleOrderDetailMoney.text =
                            String.format("%.2f", afterSaleOrderDetailBean.applyFreightRefundAmount + afterSaleOrderDetailBean.applyProductRefundAmount)
                    }

                    3, 4, 5, 12 -> {
                        binding.libOrderActivityAfterSaleOrderDetailMoneyView.visibility = View.VISIBLE
                        binding.libOrderActivityAfterSaleOrderDetailMoneyTitle.text = "预计退款金额"
                        binding.libOrderActivityAfterSaleOrderDetailMoney.text =
                            String.format("%.2f", afterSaleOrderDetailBean.actualProductRefundAmount + afterSaleOrderDetailBean.actualFreightRefundAmount)
                    }

                    6 -> {
                        binding.libOrderActivityAfterSaleOrderDetailMoneyView.visibility = View.VISIBLE
                        binding.libOrderActivityAfterSaleOrderDetailMoneyTitle.text = "实际退款金额"
                        binding.libOrderActivityAfterSaleOrderDetailMoney.text = String.format("%.2f", afterSaleOrderDetailBean.actualTotalRefundAmount)
                    }

                    else -> {
                        binding.libOrderActivityAfterSaleOrderDetailMoneyView.visibility = View.GONE
                    }
                }
            }

            binding.libOrderActivityAfterSaleOrderDetailOverride.setBackgroundColor(
                when (afterSaleOrderDetailBean.orderStatus) {
                    1, 2, 3, 4, 12, 15, 16, 17, 19 -> {
                        Color.parseColor("#C59250")
                    }

                    5, 6 -> {
                        Color.parseColor("#046626")
                    }

                    7 -> {
                        Color.parseColor("#C50000")
                    }

                    8 -> {
                        Color.parseColor("#8C8C8C")
                    }

                    else -> {
                        Color.parseColor("#046626")
                    }
                }
            )

            setTitleBgColor("${afterSaleOrderDetailBean.orderStatus}")

            val products = mutableListOf<OrderProductEntity>()
            val goodsSkus = afterSaleOrderDetailBean.detailList
            goodsSkus.forEach { goodsSkuEntity ->
                products.add(CovertToEntity.covertSkuToOrderProductEntity(goodsSkuEntity))
            }
            productAdapter.setData(products)

            /*
            //反计价（获取赠送商品）
            val orderDetailId = productBean?.orderDetailId ?: ""
            val countNumber = productBean?.afterSaleAmount?:0
            val orderCode = afterSaleOrderDetailBean.sourceOrderCode ?: ""
            requestReversedCalculate(
                orderCode,
                orderDetailId,
                countNumber
            )
             */

            /*
            if(isGifts(goodsSkus)) {
                binding.libOrderActivityAfterSaleOrderDetailNotify.visibility =
                    View.VISIBLE
            }
             */

            setViewLocation(
                binding.libOrderActivityAfterSaleOrderDetailOrderNumberBg,
                binding.libOrderActivityAfterSaleOrderDetailOrderNumberLabel,
                binding.libOrderActivityAfterSaleOrderDetailOrderNumber,
                afterSaleOrderDetailBean.afterSaleOrderCode ?: ""
            )
            binding.libOrderActivityAfterSaleOrderDetailOrderNumber.apply {
                text = afterSaleOrderDetailBean.afterSaleOrderCode
                setOnClickListener {
                    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val mClipData = ClipData.newPlainText("Label", text.toString())
                    cm.setPrimaryClip(mClipData)
                    toast("复制成功")
                }
            }

            setViewLocation(
                binding.libOrderActivityAfterSaleOrderDetailApplyTimeBg,
                binding.libOrderActivityAfterSaleOrderDetailApplyTimeLabel,
                binding.libOrderActivityAfterSaleOrderDetailApplyTime,
                afterSaleOrderDetailBean.createTime ?: ""
            )
            binding.libOrderActivityAfterSaleOrderDetailApplyTime.text = afterSaleOrderDetailBean.createTime

            setViewLocation(
                binding.libOrderActivityAfterSaleOrderDetailOrderTypeBg,
                binding.libOrderActivityAfterSaleOrderDetailOrderTypeLabel,
                binding.libOrderActivityAfterSaleOrderDetailOrderType,
                afterSaleOrderDetailBean.afterSaleType.let { if (1 == it) "退款" else if (2 == it) "退货" else if (3 == it) "换货" else "" }
            )
            binding.libOrderActivityAfterSaleOrderDetailOrderType.text =
                afterSaleOrderDetailBean.afterSaleType.let { if (1 == it) "退款" else if (2 == it) "退货" else if (3 == it) "换货" else "" }

            setViewLocation(
                binding.libOrderActivityAfterSaleOrderDetailReasonTypeBg,
                binding.libOrderActivityAfterSaleOrderDetailReasonTypeLabel,
                binding.libOrderActivityAfterSaleOrderDetailReasonType,
                if (TextUtils.isEmpty(afterSaleOrderDetailBean.reason)) "暂无内容，先看看别的吧" else afterSaleOrderDetailBean.reason
                    ?: ""
            )
            binding.libOrderActivityAfterSaleOrderDetailReasonType.text =
                if (TextUtils.isEmpty(afterSaleOrderDetailBean.reason)) "暂无内容，先看看别的吧" else afterSaleOrderDetailBean.reason

            binding.libOrderActivityAfterSaleOrderDetailOrderInput.visibility = View.VISIBLE
            setViewLocation(
                binding.libOrderActivityAfterSaleOrderDetailOrderInputBg,
                binding.libOrderActivityAfterSaleOrderDetailOrderInputLabel,
                binding.libOrderActivityAfterSaleOrderDetailOrderInput,
                if (TextUtils.isEmpty(afterSaleOrderDetailBean.description)) {
                    "无"
                } else {
                    afterSaleOrderDetailBean.description ?: ""
                }
            )
            binding.libOrderActivityAfterSaleOrderDetailOrderInput.text = if (TextUtils.isEmpty(afterSaleOrderDetailBean.description)) {
                "无"
            } else {
                afterSaleOrderDetailBean.description ?: ""
            }

            if (TextUtils.isEmpty(afterSaleOrderDetailBean.failReason)) {
                binding.libOrderActivityAfterSaleOrderDetailReason.visibility = View.GONE
            } else {
                binding.libOrderActivityAfterSaleOrderDetailReason.visibility = View.VISIBLE
                binding.libOrderActivityAfterSaleOrderDetailReason.text =
                    fromHtml(String.format("<font color=\"#E91331\">拒绝原因：</font>%s", afterSaleOrderDetailBean.failReason))
            }

            setViewLocation(
                binding.libOrderActivityAfterSaleOrderDetailOriginOrderNoBg,
                binding.libOrderActivityAfterSaleOrderDetailOriginOrderNoLabel,
                binding.libOrderActivityAfterSaleOrderDetailOriginOrderNo,
                afterSaleOrderDetailBean.sourceOrderCode
            )
            binding.libOrderActivityAfterSaleOrderDetailOriginOrderNo.apply {
                text = afterSaleOrderDetailBean.sourceOrderCode
                setOnClickListener {
                    val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    val mClipData = ClipData.newPlainText("Label", text.toString())
                    cm.setPrimaryClip(mClipData)
                    toast("复制成功")
                }
            }

            setViewLocation(
                binding.libOrderActivityAfterSaleOrderDetailOriginTimeBg,
                binding.libOrderActivityAfterSaleOrderDetailOriginTimeLabel,
                binding.libOrderActivityAfterSaleOrderDetailOriginTime,
                afterSaleOrderDetailBean.orderCreateTime ?: ""
            )
            binding.libOrderActivityAfterSaleOrderDetailOriginTime.text = afterSaleOrderDetailBean.orderCreateTime
                ?: ""


            //订单为补差价订单时，收获地址隐藏
            if (afterSaleOrderDetailBean.orderType == OrderType.PAY_DIFFERENCE.name) {
                binding.libOrderActivityAfterSaleOrderDetailAddressBg.visibility = View.GONE
                binding.libOrderActivityAfterSaleOrderDetailAddressLine.visibility = View.GONE
            } else {
                binding.libOrderActivityAfterSaleOrderDetailAddressBg.visibility = View.VISIBLE
                binding.libOrderActivityAfterSaleOrderDetailAddressLine.visibility = View.VISIBLE
                val addressBean = afterSaleOrderDetailBean.orderConsigneeInfo
                setViewLocation(
                    binding.libOrderActivityAfterSaleOrderDetailAddressBg,
                    binding.libOrderActivityAfterSaleOrderDetailAddressLabel,
                    binding.libOrderActivityAfterSaleOrderDetailAddress,
                    String.format(
                        "%s  %s %s%s%s  %s",
                        addressBean?.consignee,
                        addressBean?.consigneePhone,
                        addressBean?.provinceName,
                        addressBean?.cityName,
                        addressBean?.districtName,
                        addressBean?.addressDetail
                    )
                )
                binding.libOrderActivityAfterSaleOrderDetailAddress.text = fromHtml(
                    String.format(
                        "%s  %s %s%s%s  %s",
                        addressBean?.consignee,
                        addressBean?.consigneePhone,
                        addressBean?.provinceName,
                        addressBean?.cityName,
                        addressBean?.districtName,
                        addressBean?.addressDetail
                    )
                )
            }

            val picList = afterSaleOrderDetailBean.evidenceImageUrls
            if (!picList.isNullOrEmpty()) {
                val mAdapter = AfterSaleOrderDetailPicAdapter()
                binding.libOrderLlImages.apply {
                    visibility = if (picList.isEmpty()) View.GONE else View.VISIBLE
                    layoutManager = GridLayoutManager(this@OnlineAfterSaleOrderDetailActivity, 3)
                    if (itemDecorationCount == 0) {
                        addItemDecoration(GridSpacingItemDecoration(3, 16.roundPx(), 16.roundPx(), false))
                    }
                    adapter = mAdapter
                }
                mAdapter.setData(picList)
            } else {
                binding.libOrderLlImages.visibility = View.GONE
            }
        }
    }


    /**
     * 获取换货的物流信息
     */
    private fun exchangeGoodsLogistics(code: String?) {
        showLoading()
        code?.let { afterSaleOrderCode ->
            afterSaleViewModel.getAfterSaleShipment(afterSaleOrderCode).observe(this) { response ->
                response.response?.let { shipment ->
                    afterSaleShipmentEntity = shipment.data
                    val orderDetailAllList: MutableMap<String, OrderProductEntity?> = mutableMapOf()
                    val orderDetailAllLogistics: MutableMap<String, LogisticsEntity?> = mutableMapOf()
                    shipment.data.orderDetailV2DTOList?.forEach { orderProduct ->
                        orderProduct.isPresell =
                            if (orderProduct.preSalesActivityId.isNotEmpty()) {
                                1
                            } else {
                                0
                            }
                        orderProduct.mergedIds.forEach { id ->
                            orderDetailAllList[id] = orderProduct
                        }
                    }
                    shipment.data.orderLogisticsV2DTOS?.forEach { logistics ->
                        orderDetailAllLogistics[logistics.distributionCode] = logistics
                    }
                    afterSaleShipmentEntity?.detailsDTOList?.forEach { appOrderDeliveryDetailsEntity ->
                        dealLogistics(appOrderDeliveryDetailsEntity.detailsRunningWaterDTOS)
                        // 出货订单商品明细
                        appOrderDeliveryDetailsEntity.orderDetailV2DTOList.clear()
                        appOrderDeliveryDetailsEntity.deliverTotalAmount = 0
                        appOrderDeliveryDetailsEntity.orderLogisticsDetailDTOS.forEach { productId ->
                            appOrderDeliveryDetailsEntity.deliverTotalAmount += productId.deliverAmount
                            orderDetailAllList[productId.businessDetailId]?.let {
                                appOrderDeliveryDetailsEntity.orderDetailV2DTOList.add(it)
                            }
                        }
                        // 快递公司
                        orderDetailAllLogistics[appOrderDeliveryDetailsEntity.distributionCode]?.let {
                            appOrderDeliveryDetailsEntity.orderLogisticsEntity = it
                        }
                    }
                    orderDetailAllList.clear()
                    orderDetailAllLogistics.clear()
                    dismissLoading()
                }
            }
        }
    }

    /**
     * 物流包裹跟踪信息
     */
    private fun dealLogistics(traceList: MutableList<DeliveryDetailsRunningWaterEntity>) {
        // list转Map
        val mLogisticsTrackingDetails: MutableMap<String, MutableList<DeliveryDetailsRunningWaterEntity>> =
            mutableMapOf()
        traceList.forEach {
            when (it.deliveryType) {
                "CREATE_ORDER" -> {
                    if (mLogisticsTrackingDetails["1"] == null) {
                        mLogisticsTrackingDetails["1"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["1"]?.add(it)
                }

                "TASK_CREATE_SUCCESS" -> {
                    if (mLogisticsTrackingDetails["2"] == null) {
                        mLogisticsTrackingDetails["2"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["2"]?.add(it)
                }

                "INVALID_ING" -> {
                    if (mLogisticsTrackingDetails["3"] == null) {
                        mLogisticsTrackingDetails["3"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["3"]?.add(it)
                }

                "INVALID_SUCCESS_SYSTEM", "INVALID_SUCCESS_USER" -> {
                    if (mLogisticsTrackingDetails["4"] == null) {
                        mLogisticsTrackingDetails["4"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["4"]?.add(it)
                }

                "INVALID_FAIL" -> {
                    if (mLogisticsTrackingDetails["5"] == null) {
                        mLogisticsTrackingDetails["5"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["5"]?.add(it)
                }

                "STORED" -> {
                    if (mLogisticsTrackingDetails["7"] == null) {
                        mLogisticsTrackingDetails["7"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["7"]?.add(it)
                }

                "DELIVERED" -> {
                    if (mLogisticsTrackingDetails["7"] == null) {
                        mLogisticsTrackingDetails["7"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["7"]?.add(it)
                }

                "TRANSPORTING" -> {
                    if (mLogisticsTrackingDetails["8"] == null) {
                        mLogisticsTrackingDetails["8"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["8"]?.add(it)
                }

                "SIGNED" -> {
                    if (mLogisticsTrackingDetails["9"] == null) {
                        mLogisticsTrackingDetails["9"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["9"]?.add(it)
                }

                "RETURN" -> {
                    if (mLogisticsTrackingDetails["10"] == null) {
                        mLogisticsTrackingDetails["10"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["10"]?.add(it)
                }

                "RETURN_SIGNED" -> {
                    if (mLogisticsTrackingDetails["11"] == null) {
                        mLogisticsTrackingDetails["11"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["11"]?.add(it)
                }

                else -> {
                    if (mLogisticsTrackingDetails["12"] == null) {
                        mLogisticsTrackingDetails["12"] = mutableListOf()
                    }
                    mLogisticsTrackingDetails["12"]?.add(it)
                }
            }
        }
        traceList.clear()
        mLogisticsTrackingDetails.forEach {
            val stateStr = when (it.key) {
                "7" -> "已发货"
                "8" -> "运输中"
                "9" -> "已签收"
                "10" -> "退件中"
                "11" -> "已退件签收"
                "12" -> "异常"
                else -> ""
            }
            it.value.forEach { it1 ->
                if (it.value.indexOf(it1) == 0) {
                    it1.stateStr = stateStr
                }
                traceList.add(it1)
            }
        }
    }


    private fun showCancelSale() {
        showNormalDialog(contentStr = "确认取消？", cancelStr = "取消", mFragmentManager = supportFragmentManager) { isSure ->
            if (isSure) {
                afterOrderNo?.let { afterOrderNo ->
                    afterSaleViewModel.doCancelApplyAfterSale(
                        CancelApplyAfterSaleRequest(
                            afterSaleOrderCode = afterOrderNo,
                            cancelReason = "无"
                        )
                    ).observe(this) {
                        val successResponse = it.response
                        if (null != successResponse) {
                            doCancelApplyAfterSaleSuccess()
                        } else {
                            toast(
                                it.errorResponse?.errorMessage
                                    ?: ErrorType.OTHER.errorMessage
                            )
                        }
                    }
                }
            }
        }
    }

    private fun doCancelApplyAfterSaleSuccess() {
        afterOrderNo?.let { afterOrderNo ->
            afterSaleViewModel.doGetAfterSaleOrderDetail(afterOrderNo).observe(this) {
                val successResponse = it.response
                if (null != successResponse) {
                    getAfterSaleOrderDetailSuccess(successResponse)
                }
            }
        }
    }

    /**
     * 设置订单删除提示
     */
    private fun initFailedView(tips: String? = null, type: Int) {
        binding.libOrderActivityOrderAfterDetailFailed.setFailedDataTips(tips)
        if (!this@OnlineAfterSaleOrderDetailActivity.networkAvailable()) {
            binding.libOrderActivityOrderAfterDetailFailed.setFailedType(FailedView.V2_NET_FAIL)
        } else {
            binding.libOrderActivityOrderAfterDetailFailed.setFailedType(type)
        }
    }

    /**
     * 设置内容控件宽度超过一行，换到第二行展示
     */
    private fun setViewLocation(bgView: ConstraintLayout, labelView: TextView, contentView: TextView, contentStr: String) {
        val width0 = bgView.measuredWidth - labelView.measuredWidth
        val width1 = contentView.computeTextLen(contentStr)
        trojan.debug("setViewLocation: $width0---$width1")
        if (width0 < width1) {
            val mLayoutParams = ConstraintLayout.LayoutParams(0, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                topToBottom = labelView.id
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
                setMargins(0, 8f.roundPx(), 0, 0)
            }
            contentView.apply {
                gravity = Gravity.LEFT
                layoutParams = mLayoutParams
            }
        }
    }

    private fun fromHtml(content: String): CharSequence {
        return Html.fromHtml(content, Html.FROM_HTML_MODE_LEGACY)
    }
}