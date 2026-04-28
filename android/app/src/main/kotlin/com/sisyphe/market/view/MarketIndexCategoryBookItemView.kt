package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemCategoryBookListItemBinding
import com.sisyphe.market.fragment.adapter.MarketCategoryBookItemAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城首页-分类找书商品控件
 */
@AndroidEntryPoint
class MarketIndexCategoryBookItemView(context: Context) : ConstraintLayout(context) {

    var mAdapter: MarketCategoryBookItemAdapter? = null

    var binding: LibMarketIndexAdapterItemCategoryBookListItemBinding? = null

    init {
        binding = LibMarketIndexAdapterItemCategoryBookListItemBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        mAdapter = MarketCategoryBookItemAdapter(context)

        initView()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemCategoryBookListItemRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.HORIZONTAL
            this?.layoutManager = layoutManager
            this?.adapter = mAdapter
        }
        binding?.libMarketIndexAdapterItemCategoryBookListItemChild?.setRepeatClickListener {
            //少儿馆首页
            ARouter.getInstance().build(Router.ActivityScope.CHILDREN_BOOK_ACTIVITY)
                .navigation()
        }
    }

    fun updateBookItem(floorBookEntity: MarketHomeConvertEntity) {
        binding?.libMarketIndexAdapterItemCategoryBookListItemRecyclerView?.scrollToPosition(0)
        val bookEntity = floorBookEntity.floorBook
        val title = bookEntity?.title
        val name = bookEntity?.name
        val code = bookEntity?.code
        val imgUrl = bookEntity?.imgUrl
        if ("A1" == code) {
            binding?.libMarketIndexAdapterItemCategoryBookListItemChild?.loadSrcImage(
                url = imgUrl ?: "",
                placeResource = R.drawable.lib_market_index_item_child_normal_pld,
                errorResource = R.drawable.lib_market_index_item_child_normal_pld,
            )

            if (imgUrl.isNullOrEmpty()) {
                binding?.libMarketIndexAdapterItemCategoryBookListItemChildRectangleShadow?.visibility = GONE
                binding?.libMarketIndexAdapterItemCategoryBookListItemChildRectangle?.visibility = GONE

                binding?.libMarketIndexAdapterItemCategoryBookListItemRecyclerView?.apply {
                    layoutParams = (this.layoutParams as LayoutParams).apply {
                        setMargins(0, 0, 0, 0)
                    }
                }
            } else {
                binding?.libMarketIndexAdapterItemCategoryBookListItemChildRectangleShadow?.visibility =
                    VISIBLE
                binding?.libMarketIndexAdapterItemCategoryBookListItemChildRectangle?.visibility =
                    VISIBLE

                binding?.libMarketIndexAdapterItemCategoryBookListItemRecyclerView?.apply {
                    layoutParams = (this.layoutParams as LayoutParams).apply {
                        setMargins(0, (-16).roundPx(), 0, 0)
                    }
                }
            }
            mAdapter?.setCoverType(MarketCategoryBookItemAdapter.CoverType.CHILD)
        } else {
            binding?.libMarketIndexAdapterItemCategoryBookListItemChildRectangle?.visibility = GONE
            binding?.libMarketIndexAdapterItemCategoryBookListItemChildRectangleShadow?.visibility =
                GONE
            binding?.libMarketIndexAdapterItemCategoryBookListItemRecyclerView?.apply {
                layoutParams = (this.layoutParams as LayoutParams).apply {
                    setMargins(0, 0, 0, 0)
                }
            }
            mAdapter?.setCoverType(MarketCategoryBookItemAdapter.CoverType.RECTANGLE)
        }
        if (bookEntity?.isFirst == true) {
            binding?.libMarketIndexAdapterItemCategoryBookListItemCategoryTitle?.visibility =
                VISIBLE
            binding?.libMarketIndexAdapterItemCategoryBookListItemLine?.visibility = GONE
        } else {
            binding?.libMarketIndexAdapterItemCategoryBookListItemCategoryTitle?.visibility = GONE
            binding?.libMarketIndexAdapterItemCategoryBookListItemLine?.visibility = VISIBLE
        }
        val subTitle = if (title?.length == 2) {
            val chars = title.toList()
            chars[0] + " " + chars[1]
        } else {
            title
        }
        binding?.libMarketIndexAdapterItemCategoryBookListItemTitle?.text = subTitle

        val productBeans = bookEntity?.productBeans ?: mutableListOf()
        mAdapter?.code = code
        mAdapter?.name = name
        mAdapter?.setData(productBeans)

        jumpPage(categoryCode = code, categoryName = name)
    }

    private fun jumpPage(categoryCode: String?, categoryName: String?) {
        binding?.libMarketIndexAdapterItemCategoryBookListItemAll?.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.productCategoryList)
                .withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, false)
                .withString(CommonConstant.BundleKey.CATEGORY_NAME, categoryName)
                .withString(CommonConstant.BundleKey.CATEGORY_CODE, categoryCode)
                .navigation()
        }
    }
}