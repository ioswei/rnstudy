package com.sisyphe.market.activity.view

import android.app.Activity
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.view.CenterLayoutManager
import com.sisyphe.gaea.pojo.market.response.MarketFrontCategoryResponse
import com.sisyphe.market.activity.view.adapter.NewBookCategoryBarAdapter
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonCategoryBarBinding
import dagger.hilt.android.AndroidEntryPoint


/**
 * 商品列表分类工具栏
 */
@AndroidEntryPoint
class NewBookCategoryBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private var parentActivity: Activity? = null
    private lateinit var commitBlock: (MarketFrontCategoryResponse.FrontCategoryEntity) -> Unit

    /**
     * 0：图书、1：文创
     */
    private var productType = false

    /**
     * 分类
     */
    private var categoryBeans: MutableList<MarketFrontCategoryResponse.FrontCategoryEntity> =
        mutableListOf()

    /**
     * 当前选中分类
     */
    private var currentCategory: MarketFrontCategoryResponse.FrontCategoryEntity =
        MarketFrontCategoryResponse.FrontCategoryEntity(
            name = "全部",
            frontCategoryCode = "-1", _isChecked = true
        )


    private val mCategoryAdapter by lazy {
        NewBookCategoryBarAdapter(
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
        categoryBeans: MutableList<MarketFrontCategoryResponse.FrontCategoryEntity>,
        position: Int,
        productType: Boolean,
        block: (MarketFrontCategoryResponse.FrontCategoryEntity) -> Unit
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

    fun update(
        productType: Boolean,
        categoryBeans: MutableList<MarketFrontCategoryResponse.FrontCategoryEntity>
    ) {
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