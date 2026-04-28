package com.sisyphe.order.activity

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AfterSaleViewModel

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.OrderDiscountEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.ApplyAfterSalePackageRequest
import com.sisyphe.gaea.pojo.response.CancelOrderModel
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import com.sisyphe.login.event.LoginResultEvent

import com.sisyphe.framework.networkAvailable
import com.sisyphe.order.activity.adapter.ApplyAfterSaleAdapter
import com.sisyphe.mobile.databinding.LibOrderActivityApplyAfterSaleListBinding
import com.sisyphe.order.event.ClassCloseForAfterSale
import com.sisyphe.order.event.PaySuccessEvent
import com.sisyphe.order.widget.dialog.OrderDialogFragmentHelper
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.applyAfterSaleList, name = "售后商品选择页-部分发货")
@AndroidEntryPoint
class ApplyAfterSaleListActivity : AppCompatActivity() {

    private val applyAfterSaleAdapter by lazy {
        orderNo?.let {
            ApplyAfterSaleAdapter(it) { productEntity ->
                showRefundDialog(it, productEntity)
            }
        }
    }

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.PARCELABLE_OBJECT)
    @JvmField
    var applyAfterSaleProductEntity: OrderProductEntity? = null

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    @JvmField
    var orderNo: String? = null

    lateinit var binding: LibOrderActivityApplyAfterSaleListBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityApplyAfterSaleListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding.libOrderActivityApplyAfterSaleNavBack.setOnClickListener {
            onBackPressed()
        }

        with(binding.libOrderActivityApplyAfterSaleRecyclerView) {
            layoutManager = LinearLayoutManager(this@ApplyAfterSaleListActivity)
            adapter = applyAfterSaleAdapter
        }

        binding.libOrderActivityOrderDetailFailed.setRefreshShow(true)
        binding.libOrderActivityOrderDetailFailed.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestProduct()
            }
        })
    }

    override fun onResume() {
        super.onResume()
        requestProduct()
    }

    /**
     * 请求可售后的商品列表
     */
    private fun requestProduct() {
        orderNo?.let { orderCode ->
            afterSaleViewModel.getAfterSaleProducts(orderCode).observe(this) {
                val response = it.response
                if (null != response) {
                    val products = response.data.detailList
                    //商品列表
                    val productBeans = mutableListOf<OrderProductEntity>()
                    if (applyAfterSaleProductEntity != null) {
                        val id = applyAfterSaleProductEntity?.id
                        products.forEach { productBean ->
                            if (productBean.id == id) {
                                productBeans.add(productBean)
                            }
                        }
                    } else {
                        productBeans.addAll(screenValidProduct(products))
                    }

                    //优惠列表
                    val discountBeans = response.data.discountList
                    queryPackageToDiscount(productBeans, discountBeans)

                    applyAfterSaleAdapter?.insertData(productBeans)
                    initFailedView(type = FailedView.FAILED_NORMAL)
                } else {
                    initFailedView(type = FailedView.V2_FAILED_FAIL)
                }
            }
        }
    }

    /**
     * 筛选正常商品和换购商品
     */
    private fun screenValidProduct(productBeans: MutableList<OrderProductEntity>): MutableList<OrderProductEntity> {
        val validProductBeans = mutableListOf<OrderProductEntity>()
        productBeans.forEach { orderProductEntity ->
            val activityType = orderProductEntity.skuActivityType
            //可售后商品仅展示购买的普通商品 & 换购商品(满赠商品不展示（满赠商品不能单独售后）)
            if (activityType == "NORMAL_GOODS" || activityType == "REDEMPTION_GOODS") {
                validProductBeans.add(orderProductEntity)
            }
        }
        return validProductBeans
    }

    /**
     * 从活动优惠中查询并封装活动ID到售后商品
     */
    private fun queryPackageToDiscount(products: MutableList<OrderProductEntity>, discounts: MutableList<OrderDiscountEntity>) {
        products.forEach { product ->
            val orderDetailId = product.id
            discounts.forEach { discount ->
                val discountDetails = discount.discountDetails
                val activityId = discount.discountId
                val isExist = discountDetails.none { it.orderDetailId == orderDetailId }
                if (isExist) {
                    product.activityId = activityId
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: ClassCloseForAfterSale) {
        onBackPressed()
    }

    private fun showRefundDialog(orderId: String, productEntity: OrderProductEntity) {
        afterSaleViewModel.getRefundReasonList(
            "9"
        ).observe(this) {
            val arrayList = mutableListOf<RefundReasonListResponseX.DataBean>()
            it.response?.let { response ->
                response.data?.let { it1 -> arrayList.addAll(it1) }
            }
            OrderDialogFragmentHelper.showCancelOrderDialog(
                this@ApplyAfterSaleListActivity,
                supportFragmentManager,
                helperType = OrderDialogFragmentHelper.HelperType.CANCEL_DELIVERY,
                arrayList = arrayList
            ) { result ->
                val resultNew = result as CancelOrderModel
                val request = ApplyAfterSalePackageRequest(
                    orderCode = orderId,
                    reason = resultNew.content,
                    details = mutableListOf()
                )
                request.details.add(
                    ApplyAfterSalePackageRequest.AfterSaleProductBean(
                        orderDetailId = productEntity.id,
                        quantity = productEntity.unDeliverAmount,
                        refundAmount = productEntity.price,
                        skuCode = productEntity.skuCode
                    )
                )
                requestApplyRefund(request)
            }
        }
    }

    private fun requestApplyRefund(request: ApplyAfterSalePackageRequest) {
        afterSaleViewModel.doCancelAfterSalePackage(request).observe(this@ApplyAfterSaleListActivity) {
            val response = it.response
            if (null != response) {
                Toast.makeText(this@ApplyAfterSaleListActivity, response.message, Toast.LENGTH_SHORT).show()
                EventBus.getDefault().post(PaySuccessEvent())
                finish()
            } else {
                Toast.makeText(
                    this@ApplyAfterSaleListActivity,
                    it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage,
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    /**
     * 设置订单删除提示
     */
    private fun initFailedView(tips: String? = null, type: Int) {
        binding.libOrderActivityOrderDetailFailed.setFailedDataTips(tips)
        if (!this.networkAvailable()) {
            binding.libOrderActivityOrderDetailFailed.setFailedType(FailedView.V2_NET_FAIL)
        } else {
            binding.libOrderActivityOrderDetailFailed.setFailedType(type)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: LoginResultEvent) {
        //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
        val resultCode = event.resultCode
        if (resultCode == 0) {
        }
    }
}