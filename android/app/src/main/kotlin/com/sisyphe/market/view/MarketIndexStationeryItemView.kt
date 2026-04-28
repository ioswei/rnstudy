package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemStationeryItemBinding
import com.sisyphe.market.fragment.adapter.MarketCategoryStationeryItemAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城首页-文创（不二生活）控件
 */
@AndroidEntryPoint
class MarketIndexStationeryItemView(context: Context) : ConstraintLayout(context) {

    private var mAdapter: MarketCategoryStationeryItemAdapter? = null

    var binding: LibMarketIndexAdapterItemStationeryItemBinding? = null

    init {
        binding = LibMarketIndexAdapterItemStationeryItemBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        mAdapter = MarketCategoryStationeryItemAdapter(
            context = context,
            coverType = MarketCategoryStationeryItemAdapter.CoverType.SQUARE
        )

        initView()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemStationeryItemRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.HORIZONTAL
            this?.layoutManager = layoutManager
            mAdapter?.code = "BR"
            mAdapter?.name = "文创"
            this?.adapter = mAdapter
        }
    }

    fun updateBookItem(stationeryEntity: MarketHomeConvertEntity) {
        binding?.libMarketIndexAdapterItemStationeryItemRecyclerView?.scrollToPosition(0)
        val productBeans = stationeryEntity.stationeryBooks

        productBeans?.let { mAdapter?.setData(it) }

        // 跳转文创（不二生活）列表
        jumpPage(categoryCode = "BR", categoryName = "文创")
    }

    private fun jumpPage(categoryCode: String, categoryName: String) {
        binding?.libMarketIndexAdapterItemStationeryItemAll?.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.productCategoryList)
                .withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, false)
                .withString(CommonConstant.BundleKey.CATEGORY_NAME, categoryName)
                .withString(CommonConstant.BundleKey.CATEGORY_CODE, categoryCode)
                .navigation()
        }
    }
}