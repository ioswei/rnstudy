package com.sisyphe.order.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.order.activity.adapter.ApplyAfterSaleMoreProductAdapter
import com.sisyphe.order.bean.AfterSaleRefundBean
import com.sisyphe.mobile.databinding.LibOrderActivityApplyAfterSaleMoreProductBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.applyAfterSaleMoreProduct, name = "批量售后-商品选择")
@AndroidEntryPoint
class ApplyAfterSaleMoreProductActivity : AppCompatActivity() {

    private val mAdapter by lazy {
        ApplyAfterSaleMoreProductAdapter()
    }

    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    @JvmField
    var orderNo: String? = null

    @Autowired(name = CommonConstant.BundleKey.PARCELABLE_OBJECT)
    @JvmField
    var afterSaleRefundBean: AfterSaleRefundBean? = null

    lateinit var binding: LibOrderActivityApplyAfterSaleMoreProductBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityApplyAfterSaleMoreProductBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        binding.libOrderActivityApplyAfterSaleMoreProductBack.setOnClickListener {
            onBackPressed()
        }
        binding.libOrderActivityApplyAfterSaleMoreProductCommit.setRepeatClickListener {
            val checkProducts = mAdapter.getCheckProducts()
            val count = checkProducts.size
            if (count > 0) {
                // 调整填写售后信息页面
                val afterSaleRefundBean = AfterSaleRefundBean(checkProducts)
                ARouter.getInstance().build(Router.ActivityScope.applyAfterSale)
                    .withString(CommonConstant.BundleKey.ORDERNO, orderNo)
                    .withParcelable(
                        CommonConstant.BundleKey.PARCELABLE_OBJECT_1,
                        afterSaleRefundBean
                    )
                    .navigation()
                finish()
            } else {
                toast("请选择需售后的商品")
            }
        }

        with(binding.libOrderActivityApplyAfterSaleMoreProductRecyclerView) {
            layoutManager = LinearLayoutManager(this@ApplyAfterSaleMoreProductActivity)
            adapter = mAdapter
            afterSaleRefundBean?.orderDetailV2DTOList?.let { beans -> mAdapter.putDatas(beans) }
        }
    }

}