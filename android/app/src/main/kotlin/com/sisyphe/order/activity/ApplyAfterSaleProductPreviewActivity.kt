package com.sisyphe.order.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gyf.immersionbar.ImmersionBar
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.order.activity.adapter.ApplyAfterSaleProductPreviewAdapter
import com.sisyphe.order.bean.AfterSaleRefundBean
import com.sisyphe.mobile.databinding.LibOrderActivityProductPreviewBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

@Route(path = Router.ActivityScope.afterSaleProductPreviewAct, name = "商品预览")
class ApplyAfterSaleProductPreviewActivity : AppCompatActivity() {

    private val productPreviewAdapter by lazy { ApplyAfterSaleProductPreviewAdapter() }

    lateinit var binding: LibOrderActivityProductPreviewBinding

    @Autowired(name = CommonConstant.BundleKey.PARCELABLE_OBJECT_1)
    @JvmField
    var afterSaleProductEntity: AfterSaleRefundBean? = null

    /**
     * 购物车导向
     * */
    @Autowired(name = CommonConstant.BundleKey.CONFIRM_FROM)
    @JvmField
    var confirmFrom = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityProductPreviewBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ImmersionBar.with(this)
            .statusBarView(binding.libOrderTitleStatusBar)
            .statusBarDarkFont(true)
            .autoNavigationBarDarkModeEnable(true)
            .init()

        ARouter.getInstance().inject(this)
        initView()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        loadData()
    }

    private fun initView() {
        initTitle()

        with(binding.libOrderActivityProductPreviewRecyclerView) {
            layoutManager = androidx.recyclerview.widget.LinearLayoutManager(context)
            adapter = productPreviewAdapter
        }
    }

    private fun loadData() {
        afterSaleProductEntity?.orderDetailV2DTOList?.let {
            productPreviewAdapter.setData(it)
        }
    }

    private fun initTitle() {
        binding.libOrderTitleStatusBar.layoutParams.height = statusBarHeight()
        binding.ivNavBack.setOnClickListener { finish() }
        if (confirmFrom == 2) binding.tvNavTitle.text = "赠品"
        else binding.tvNavTitle.text = "商品"
    }

}