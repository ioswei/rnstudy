package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mobile.databinding.LibMarketViewBookDetailFindClassifyBinding
import com.sisyphe.market.view.adapter.BookDetailFindClassifyAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 图书详情-发现-分类
 */
class BookDetailFindClassifyView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMarketViewBookDetailFindClassifyBinding.inflate(LayoutInflater.from(context), this, true)

    private val mAdapter = BookDetailFindClassifyAdapter()

    init {
        binding.libMarketViewBookDetailFindClassifyBook.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = mAdapter
        }
    }

    fun bindData(goodsEntity: GoodsEntity, stationCode: String?, mirrorType: StoreInfoEntity.MirrorType, goodsList: MutableList<GoodsEntity>) {
        var categoryName = ""
        val categoryEntity = goodsEntity.frontCategoryTree.last()
        goodsEntity.frontCategoryTree.forEach { frontCategoryTree ->
            categoryName += frontCategoryTree.categoryName + "/"
        }
        if (categoryName.isNotEmpty()) {
            categoryName = categoryName.substring(0, categoryName.length - 1)
        }
        binding.libMarketViewBookDetailFindClassifyContent.apply {
            text = categoryName
            setRepeatClickListener {
                if (!stationCode.isNullOrEmpty()) {
                    if (StoreInfoEntity.MirrorType.WINWILL == mirrorType) {
                        /* 跳转概念店分类商品列表 */
                        ARouter.getInstance().build(Router.ActivityScope.mirrorWinWillProducts)
                            .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, categoryEntity.categoryName)
                            .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, categoryEntity.categoryCode)
                            .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                            .navigation()
                    } else {
                        /* 跳转普通店分类商品列表 */
                        ARouter.getInstance()
                            .build(Router.ActivityScope.mirrorGoodsList)
                            .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, categoryEntity.categoryName)
                            .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, categoryEntity.categoryCode)
                            .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                            .navigation()
                    }
                } else {
                    /* 跳转商城分类商品列表 */
                    if (goodsEntity.frontCategoryTree.size > 0) {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.productCategoryList)
                            .withString(CommonConstant.BundleKey.CATEGORY_NAME, goodsEntity.frontCategoryTree[0].categoryName)
                            .withString(CommonConstant.BundleKey.CATEGORY_CODE, categoryEntity.categoryCode)
                            .navigation()
                    } else {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.productCategoryList)
                            .withString(CommonConstant.BundleKey.CATEGORY_NAME, categoryEntity.categoryName)
                            .withString(CommonConstant.BundleKey.CATEGORY_CODE, categoryEntity.categoryCode)
                            .navigation()
                    }
                }
            }
        }
        mAdapter.setData(goodsList)
        if (goodsEntity.frontCategoryTree.isNotEmpty()) {
            mAdapter.setFrontCategory(goodsEntity.frontCategoryTree[0])
        }
    }

}