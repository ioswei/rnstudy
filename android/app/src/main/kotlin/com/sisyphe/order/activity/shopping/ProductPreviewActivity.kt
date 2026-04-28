package com.sisyphe.order.activity.shopping

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gyf.immersionbar.ImmersionBar
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.gaea.entity.shoppingcart.ProductBean
import com.sisyphe.mobile.databinding.LibOrderActivityProductPreviewBinding
import com.sisyphe.order.activity.shopping.adapter.ProductPreviewAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Route(path = Router.ActivityScope.productPreviewAct, name = "商品预览")
class ProductPreviewActivity : AppCompatActivity() {

    private val productPreviewAdapter by lazy { ProductPreviewAdapter(this@ProductPreviewActivity) }

    lateinit var binding: LibOrderActivityProductPreviewBinding

    @Autowired(name = CommonConstant.BundleKey.PARCELABLE_JSON)
    @JvmField
    var productList: ArrayList<ProductBean>? = null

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
        productList?.let { productList ->
            lifecycleScope.launch(Dispatchers.IO) {
                // 携程开启数据解析
                val newList = mutableListOf<ProductBean>()
                productList.forEach { productBean ->
                    if (productBean.comboDetail?.isNotEmpty() == true) {
                        // 组合商品
                        productBean.comboDetail?.let { comboDetail ->
                            newList.add(
                                ProductBean(
                                    previewType = 1,
                                    quantity = productBean.quantity,
                                    skuName = productBean.skuName,
                                )
                            )
                            comboDetail.forEach {
                                it.previewType = 2
                            }
                            newList.addAll(comboDetail)
                            newList.add(
                                ProductBean(
                                    previewType = 3,
                                    price = productBean.price,
                                )
                            )
                        }
                    } else {
                        // 单商品
                        newList.add(productBean.apply { previewType = 0 })
                    }
                }
                withContext(Dispatchers.Main) {
                    // 主程设置数据
                    productPreviewAdapter.setData(newList, confirmFrom)
                }
            }
        }
    }

    private fun initTitle() {
        binding.libOrderTitleStatusBar.layoutParams.height = statusBarHeight()
        binding.ivNavBack.setOnClickListener { finish() }
        if (confirmFrom == 2) binding.tvNavTitle.text = "赠品"
        else binding.tvNavTitle.text = "商品"
    }

}