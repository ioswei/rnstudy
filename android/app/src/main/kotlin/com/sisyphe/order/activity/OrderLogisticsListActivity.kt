package com.sisyphe.order.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gyf.immersionbar.ImmersionBar
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.order.response.OrderDetailV2lResponseX
import com.sisyphe.order.activity.adapter.OrderLogisticsListAdapter
import com.sisyphe.mobile.databinding.LibOrderActivityLogisticsListBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.orderLogisticsList, name = "订单物流列表")
@AndroidEntryPoint
class OrderLogisticsListActivity : AppCompatActivity() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    lateinit var binding: LibOrderActivityLogisticsListBinding

    @Autowired(name = CommonConstant.BundleKey.ORDER_DETAIL_ENTITY)
    @JvmField
    var orderDetailBean: OrderDetailV2lResponseX.DataBean? = null

    /**
     * logisticsType 售后换货为1 ，其他情况为0
     */
    @Autowired(name = CommonConstant.BundleKey.LOGISTICS_TYPE)
    @JvmField
    var logisticsType: Int? = 0

    private val productAdapter by lazy {
        OrderLogisticsListAdapter(this, isShowPress = logisticsType == 0, onBlock = { num, packageInfoNo ->
            ARouter.getInstance().build(Router.ActivityScope.orderLogisticsDetailNew)
                .withParcelable(CommonConstant.BundleKey.ORDER_DETAIL_ENTITY, orderDetailBean)
                .withInt(CommonConstant.BundleKey.NUM, num)
                .withString(CommonConstant.BundleKey.DATA, packageInfoNo)
                .withInt(CommonConstant.BundleKey.LOGISTICS_TYPE, logisticsType ?: 0)
                .navigation()
        })
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityLogisticsListBinding.inflate(layoutInflater)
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
        with(binding.libOrderLogisticsList) {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = productAdapter
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)

        orderDetailBean?.appOrderDeliveryDetailsDTOS?.let {
            it.forEach { bean ->
                trojan.debug("packageInfoNo: ${bean.packageInfoNo}")
            }
        }

        orderDetailBean?.appOrderDeliveryDetailsDTOS?.let {
            productAdapter.setData(it, orderDetailBean?.orderLogisticsV2DTOS, orderDetailBean?.orderDetailV2DTOList)
        }
    }
}