package com.sisyphe.order.activity

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.SimpleItemAnimator
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AfterSaleViewModel

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.gaea.entity.OrderEntity
import com.sisyphe.gaea.entity.OrderProductEntity
import com.sisyphe.gaea.exec.entity.ErrorType
import com.sisyphe.gaea.pojo.order.request.SubmitPostBackInfoRequest
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.order.activity.adapter.ApplyAfterSaleProductBackAdapter
import com.sisyphe.order.activity.shopping.CovertToEntity
import com.sisyphe.order.activity.view.SelectExpressBottomSheetDialog
import com.sisyphe.mobile.databinding.LibOrderActivityApplyAfterSalePostBackBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode


@Route(path = Router.ActivityScope.applyAfterSalePostBack, name = "申请售后商品寄回页")
@AndroidEntryPoint
class ApplyAfterSalePostBackActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.SERIALIZABLE_OBJECT)
    @JvmField
    var afterSaleOrderDetailBean: OrderEntity? = null

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    private var expressCode: String? = null

    lateinit var binding: LibOrderActivityApplyAfterSalePostBackBinding

    private val productAdapter by lazy { ApplyAfterSaleProductBackAdapter(this) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityApplyAfterSalePostBackBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        initView()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: LoginResultEvent) {
        //是否登录成功，登录成功者取用户信息保存，并通知更新用户信息
        val resultCode = event.resultCode
        if (resultCode == 0) {
            loadData()
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        loadData()
    }

    private fun initView() {
        with(binding.libOrderActivityApplyAfterSalePostBackProductRecyclerView) {
            this.layoutManager = LinearLayoutManager(context)
            this.adapter = productAdapter
            (this.itemAnimator as SimpleItemAnimator).supportsChangeAnimations = false
        }

        binding.libOrderActivityApplyAfterSalePostBackNavBack.setOnClickListener { onBackPressed() }

        binding.libOrderActivityApplyAfterSalePostBackExpressCompany.setOnClickListener {
            SelectExpressBottomSheetDialog {
                binding.libOrderActivityApplyAfterSalePostBackExpressCompany.text = it.companyName
                this.expressCode = it.companyCode
            }.showNow(supportFragmentManager, "SelectExpressBottomSheetDialog")
        }
    }

    /**
     * 加载显示页面数据
     */
    private fun loadData() {
        val products = mutableListOf<OrderProductEntity>()
        val goodsSkus = afterSaleOrderDetailBean?.detailList ?: mutableListOf()
        goodsSkus.forEach { goodsSkuEntity ->
            products.add(CovertToEntity.covertSkuToOrderProductEntity(goodsSkuEntity))
        }
        productAdapter.setData(products)

        binding.libOrderActivityApplyAfterSalePostBackAddressCity.text =
            String.format("%s", afterSaleOrderDetailBean?.shortAddress)

        binding.libOrderActivityApplyAfterSalePostBackAddressStreet.text =
            String.format("%s", afterSaleOrderDetailBean?.address)

        binding.libOrderActivityApplyAfterSalePostBackPhone.text = String.format(
            "%s     %s",
            afterSaleOrderDetailBean?.consignee,
            afterSaleOrderDetailBean?.consigneePhone
        )

        binding.libOrderActivityApplyAfterSalePostBackSubmit.setRepeatClickListener {
            val expressNo =
                binding.libOrderActivityApplyAfterSalePostBackExpressOrder.text.toString().trim()
            if (true == expressCode?.isNotEmpty() && expressNo.isNotEmpty()) {
                afterSaleViewModel.submitPostBackInfo(
                    SubmitPostBackInfoRequest(
                        afterSaleOrderCode = afterSaleOrderDetailBean?.afterSaleOrderCode,
                        logisticsCompanyCode = expressCode,
                        packageInfoNo = expressNo
                    )
                ).observe(this) {
                    val response = it.response
                    if (null != response) {
                        toast("操作成功")
                        onBackPressed()
                    } else {
                        toast(it.errorResponse?.errorMessage ?: ErrorType.OTHER.errorMessage)
                    }
                }
            } else {
                toast("请完善快递信息")
            }
        }
        binding.libOrderActivityApplyAfterSalePostBackAddressCopy.setRepeatClickListener {
            //复制地址 模板：收件人+电话+省市区+详细地址 示例：张三  15695953699  重庆市重庆市渝中区  瑞天路58号西西弗办公大楼
            val copyAddress =
                afterSaleOrderDetailBean?.consignee + "  " + afterSaleOrderDetailBean?.consigneePhone + "  " + afterSaleOrderDetailBean?.shortAddress + "  " + afterSaleOrderDetailBean?.address
            copyContentToClipboard(this, copyAddress)
        }
    }

    /**
     * 复制内容到剪贴板
     */
    private fun copyContentToClipboard(context: Context, content: String) {
        //获取剪贴板管理器：
        val cm: ClipboardManager =
            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        // 创建普通字符型ClipData
        val mClipData = ClipData.newPlainText("Label", content)
        // 将ClipData内容放到系统剪贴板里。
        cm.setPrimaryClip(mClipData)
        Toast.makeText(context.applicationContext, "复制成功", Toast.LENGTH_SHORT).show()
    }
}