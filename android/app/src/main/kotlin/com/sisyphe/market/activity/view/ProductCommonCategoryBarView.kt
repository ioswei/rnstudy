package com.sisyphe.market.activity.view

import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.view.CenterLayoutManager
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.market.activity.view.adapter.ProductCommonCategoryBarAdapter
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonCategoryBarBinding
import dagger.hilt.android.AndroidEntryPoint


/**
 * 商品列表分类工具栏
 */
@AndroidEntryPoint
class ProductCommonCategoryBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private var parentActivity: Activity? = null
    private lateinit var commitBlock: (MarketCategoryBean) -> Unit

    /**
     * 0：图书、1：文创
     */
    private var productType = false

    /**
     * 分类
     */
    private var categoryBeans: MutableList<MarketCategoryBean> = mutableListOf()

    /**
     * 当前选中分类
     */
    private var currentCategory: MarketCategoryBean =
        MarketCategoryBean(
            categoryName = "全部", categoryFullName = "全部",
            categoryCode = "-1", isSelect = true
        )


    private val mCategoryAdapter by lazy {
        ProductCommonCategoryBarAdapter(
            block = { position, it ->
                currentCategory = it
                commitBlock.invoke(currentCategory)
                scrollCenter2Position(position)
            }
        )
    }

    private val binding: LibMarketLayoutProductCommonCategoryBarBinding =
        LibMarketLayoutProductCommonCategoryBarBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )

    init {
        binding.libMarketLayoutProductCommonCategoryBarRecyclerView.apply {
            //layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            layoutManager = CenterLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = mCategoryAdapter
        }
    }

    fun initBar(
        activity: Activity,
        categoryBeans: MutableList<MarketCategoryBean>,
        position: Int,
        productType: Boolean,
        block: (MarketCategoryBean) -> Unit
    ) {
        this.parentActivity = activity
        this.categoryBeans = categoryBeans
        this.productType = productType
        this.commitBlock = block

        mCategoryAdapter.setProductType(productType)
        mCategoryAdapter.setAllData(categoryBeans)


        this.postDelayed({
            scrollCenter2Position(
                if (position < 0) {
                    0
                } else {
                    position
                }
            )
        }, 100)

    }

    fun update(productType: Boolean, categoryBeans: MutableList<MarketCategoryBean>) {
        this.categoryBeans = categoryBeans
        this.productType = productType

        mCategoryAdapter.setProductType(productType)
        mCategoryAdapter.setAllData(categoryBeans)


        binding.libMarketLayoutProductCommonCategoryBarRecyclerView.apply {
            postDelayed(
                {
                    smoothScrollToPosition(0)
                },
                50
            )

        }
    }

    private fun scrollCenter2Position(position: Int) {
        (binding.libMarketLayoutProductCommonCategoryBarRecyclerView.layoutManager as CenterLayoutManager)
            .smoothScrollToPosition(
                binding.libMarketLayoutProductCommonCategoryBarRecyclerView,
                RecyclerView.State(),
                position
            )
    }

}