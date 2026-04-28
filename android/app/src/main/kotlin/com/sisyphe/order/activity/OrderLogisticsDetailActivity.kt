package com.sisyphe.order.activity

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gyf.immersionbar.ImmersionBar
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dial
import com.sisyphe.gaea.entity.DeliveryMode
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.order.activity.adapter.OrderLogisticsDetailAdapter
import com.sisyphe.order.bean.OrderChangeType
import com.sisyphe.mobile.databinding.*
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import java.text.SimpleDateFormat
import java.util.*

@Route(path = Router.ActivityScope.orderLogisticsDetailNew, name = "订单物流详情-新")
@AndroidEntryPoint
class OrderLogisticsDetailActivity : AppCompatActivity() {

    lateinit var binding: LibOrderActivityOrderLogisticsDetailBinding

    // 已发货的状态集
    private val storedList = mutableListOf("STORED", "DELIVERED", "TRANSPORTING", "SIGNED", "RETURN", "RETURN_SIGNED", "EXCEPTION")

    private val mAdapter by lazy {
        OrderLogisticsDetailAdapter(null, onBlock = { phoneStr ->
            dial(phoneStr, false)
        })
    }

    @Autowired(name = CommonConstant.BundleKey.DATA)
    lateinit var packageInfoNo: String

    @Autowired(name = CommonConstant.BundleKey.ORDER_DETAIL_ENTITY)
    @JvmField
    var orderDetailBean: OrderDetailV2lResponseX.DataBean? = null

    @Autowired(name = CommonConstant.BundleKey.NUM)
    @JvmField
    var logisticsItemNum: Int = 0

    /**
     * logisticsType 售后换货为1 ，其他情况为0
     */
    @Autowired(name = CommonConstant.BundleKey.LOGISTICS_TYPE)
    @JvmField
    var logisticsType: Int? = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityOrderLogisticsDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ImmersionBar.with(this)
            .statusBarView(binding.libOrderImmersionTopBar)
            .statusBarDarkFont(true)
            .autoNavigationBarDarkModeEnable(true)
            .init()
        ARouter.getInstance().inject(this)

        binding.libOrderActivityOrderListNavBack.setRepeatClickListener {
            finish()
        }
        with(binding.libOrderLogisticsDetailRecycler) {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        dealData()
    }

    /**
     * App下单信息+出货详细信息流+物流包裹跟踪信息
     */
    private fun dealData() {
        orderDetailBean?.appOrderDeliveryDetailsDTOS?.let { orderShipmentList ->
            if (orderShipmentList.size > logisticsItemNum) {
                orderShipmentList[logisticsItemNum].let { appOrderDeliveryDetails ->
                    val headerView2 = LibOrderLogisticsListItemStatusBinding.inflate(LayoutInflater.from(this), binding.libOrderLogisticsDetailRecycler, false)
                    val headerView1 = if (storedList.contains(appOrderDeliveryDetails.detailsRunningWaterDTOS[0].deliveryType)) {
                        // 已发货
                        val headerViewBinding = LibOrderLayoutLogisticsDetailSignHeaderBinding.inflate(
                            LayoutInflater.from(this),
                            binding.libOrderLogisticsDetailRecycler, false
                        )

//                        headerViewBinding.libOrderLogisticsDetailSign.text = appOrderDeliveryDetails.detailsRunningWaterDTOS[0].stateStr
                        headerViewBinding.libOrderLogisticsDetailSign.text = appOrderDeliveryDetails.orderLogisticsEntity?.deliveryTypeDesc ?: appOrderDeliveryDetails.detailsRunningWaterDTOS[0].stateStr
                        if (appOrderDeliveryDetails.isChange == OrderChangeType.YES.name) {
                            headerViewBinding.libOrderLogisticsDetailEndorse.visibility = View.VISIBLE
                        } else {
                            headerViewBinding.libOrderLogisticsDetailEndorse.visibility = View.GONE
                        }
                        if (appOrderDeliveryDetails.detailsRunningWaterDTOS[0].stateStr.contains("异常")) {
                            headerViewBinding.libOrderLogisticsDetailSign.setTextColor(Color.parseColor("#E91331"))
                        } else {
                            headerViewBinding.libOrderLogisticsDetailSign.setTextColor(Color.parseColor("#000000"))
                        }

                        // 获取当前物流信息实体
                        val logisticsEntity = appOrderDeliveryDetails.orderLogisticsEntity
                        if (null != logisticsEntity) {
                            val deliverModeStr = logisticsEntity.deliveryModeDesc ?: run {
                                when (logisticsEntity.deliveryMode) {
                                    DeliveryMode.EXPRESS -> {
                                        "快递"
                                    }
                                    DeliveryMode.FAST_EXPRESS -> {
                                        "门店急送"
                                    }
                                    DeliveryMode.SELF_DELIVERY -> {
                                        "门店配送"
                                    }
                                }
                            }
                            headerViewBinding.libOrderLayoutLogisticsDetailSignHeaderDeliveryNumberContainer.apply {
                                visibility = when (logisticsEntity.deliveryMode) {
                                    DeliveryMode.EXPRESS -> {
                                        View.VISIBLE
                                    }
                                    DeliveryMode.FAST_EXPRESS, DeliveryMode.SELF_DELIVERY -> {
                                        View.GONE
                                    }
                                }
                            }
                            headerViewBinding.libOrderLayoutLogisticsDetailSignHeaderDeliveryMethod.text = deliverModeStr

                            headerViewBinding.libOrderLogisticsDetailCompany.text = logisticsEntity.logisticsCompanyName

                            if (packageInfoNo.isNotEmpty()) {
                                headerViewBinding.libOrderLogisticsDetailCode.text = packageInfoNo
                            } else {
                                headerViewBinding.libOrderLogisticsDetailCode.text = logisticsEntity.packageInfoNo
                            }

                            headerViewBinding.libOrderLogisticsDetailContact.text = logisticsEntity.logisticsCompanyPhone

                            headerViewBinding.libOrderLogisticsDetailContact.setOnClickListener {
                                dial(headerViewBinding.libOrderLogisticsDetailContact.text.toString())
                            }

                            headerViewBinding.libOrderLogisticsDetailCopy.setOnClickListener {
                                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                val mClipData = ClipData.newPlainText("Label", headerViewBinding.libOrderLogisticsDetailCode.text.toString())
                                cm.setPrimaryClip(mClipData)
                                toast("复制成功")
                            }
                        } else {
                            headerViewBinding.libOrderLayoutLogisticsDetailSignHeaderDeliveryMethod.text = "门店配送"

                            headerViewBinding.libOrderLogisticsDetailCompany.text = "其他"

                            headerViewBinding.libOrderLayoutLogisticsDetailSignHeaderDeliveryNumberContainer.visibility = View.GONE

                            headerViewBinding.libOrderLogisticsDetailContact.text = ""
                        }

                        if (!logisticsEntity?.expectArriveTime.isNullOrEmpty()) {
                            // 预计到达时间不为空
                            headerView2.libOrderLogisticsDetailHeader2Empty.visibility = View.GONE
                            headerView2.libOrderLogisticsDetailHeader2ArriveTime.visibility = View.VISIBLE
                            val oldFormatter = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.CHINA)
                            val date = oldFormatter.parse(logisticsEntity?.expectArriveTime)
                            val newFormatter = SimpleDateFormat("MM月dd日", Locale.CHINA)
                            val monthDay = newFormatter.format(date)
                            headerView2.libOrderLogisticsStatusDay.text = monthDay
                        }
                        headerViewBinding.root
                    } else {
                        // 未发货
                        val headerViewBinding = LibOrderLayoutLogisticsDetailPackageHeaderBinding.inflate(
                            LayoutInflater.from(this),
                            binding.libOrderLogisticsDetailRecycler, false
                        )
                        if (logisticsType == 1) {
                            //售后换货物流
                            headerViewBinding.libOrderLogisticsDetail1.text = "售后单编号"
                        } else {
                            headerViewBinding.libOrderLogisticsDetail1.text = "订单编号"
                        }
                        if ((orderDetailBean?.appOrderCreateInfoDTOS?.size ?: 0) > 0) {
                            val orderCode = orderDetailBean?.appOrderCreateInfoDTOS?.get(0)?.orderCode
                            headerViewBinding.libOrderLogisticsDetailCode.text = orderCode
                        }
                        if (appOrderDeliveryDetails.isChange == OrderChangeType.YES.name) {
                            headerViewBinding.libOrderLogisticsDetailEndorse.visibility = View.VISIBLE
                        } else {
                            headerViewBinding.libOrderLogisticsDetailEndorse.visibility = View.GONE
                        }
                        val addressStr = StringBuffer()
                        addressStr.append(orderDetailBean?.orderConsigneeInfoV2DTO?.provinceName)
                        addressStr.append(orderDetailBean?.orderConsigneeInfoV2DTO?.cityName)
                        addressStr.append(orderDetailBean?.orderConsigneeInfoV2DTO?.districtName)
                        addressStr.append(" ")
                        addressStr.append(orderDetailBean?.orderConsigneeInfoV2DTO?.addressDetail)
                        headerViewBinding.libOrderLogisticsDetailAddress.text = addressStr.toString()
                        headerViewBinding.libOrderLogisticsDetailCodeCopy.setOnClickListener {
                            val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val mClipData = ClipData.newPlainText("Label", headerViewBinding.libOrderLogisticsDetailCode.text.toString())
                            cm.setPrimaryClip(mClipData)
                            toast("复制成功")
                        }
                        headerViewBinding.root
                    }
                    mAdapter.setHeaderView(headerView1, 0)
                    mAdapter.setHeaderView(headerView2.root, 1)
                    val footerView = LibOrderLayoutLogisticsDetailBottomBinding.inflate(
                        LayoutInflater.from(this),
                        binding.libOrderLogisticsDetailRecycler, false
                    )
                    mAdapter.setFooterView(footerView.root)
                    mAdapter.setNewData(appOrderDeliveryDetails.detailsRunningWaterDTOS)
                }
            }
        }
    }
}