package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.mobile.databinding.LibMarketViewCategoryBinding
import com.sisyphe.market.view.adapter.MarketCategoryViewAdapter
import com.sisyphe.market.viewModel.CategoryViewModel
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope
import javax.inject.Inject

/**
 * 商城分类
 */
@AndroidEntryPoint
class MarketCategoryView(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs), CoroutineScope by MainScope() {

    @Inject
    lateinit var viewModel: CategoryViewModel

    var clickBlock: ((entity: MarketCategoryBean?) -> Unit)? = null
    private var binding = LibMarketViewCategoryBinding.inflate(LayoutInflater.from(context), this, true)
    private val oneAdapter by lazy { MarketCategoryViewAdapter() }
    private val twoAdapter by lazy { MarketCategoryViewAdapter() }
    private var parentCategoryEntity: MarketCategoryBean? = null
    private var categoryCode: String? = null
    private var categoryEntity: MarketCategoryBean? = null

    init {
        oneAdapter.clickBlock = { position, entity ->
            categoryCode = entity.categoryCode
            categoryEntity = entity.copy()
            //categoryEntity?.categoryName = "全部${categoryEntity?.categoryName}"
            categoryEntity?.categoryName = "${categoryEntity?.categoryName}"
            if (position == 0) {
                twoAdapter.insertData(null)
                binding.libMarketViewCategoryReset.visibility = View.GONE
            } else {
                getTwoList(entity)
                binding.libMarketViewCategoryReset.visibility = View.VISIBLE
            }
        }
        binding.libMarketViewCategoryOne.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = oneAdapter
        }

        twoAdapter.clickBlock = { _, entity ->
            categoryCode = entity.categoryCode
            categoryEntity = entity.copy()
        }
        binding.libMarketViewCategoryTwo.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = twoAdapter
        }

        binding.libMarketViewCategoryReset.setRepeatClickListener {
            parentCategoryEntity?.let { initCategoryData(it, it) }
            val firstCategory = parentCategoryEntity?.copy()
            firstCategory?.let {
                it.categoryName = "全部${it.categoryName}"
                clickBlock?.invoke(it)
            } ?: context.toast("请选择分类")
        }

        binding.libMarketViewCategoryConfirm.setRepeatClickListener {
            categoryEntity?.let {
                clickBlock?.invoke(it)
            } ?: context.toast("请选择分类")
        }
    }

    /**
     * 初始化分类数据
     *
     * @param categoryEntity 选中的类型code
     * @param firstCategory 第一级分类实体
     */
    fun initCategoryData(categoryEntity: MarketCategoryBean? = null, firstCategory: MarketCategoryBean) {
        this.categoryEntity = categoryEntity ?: firstCategory
        this.parentCategoryEntity = firstCategory
        setViewData()
    }

    /**
     * 设置界面数据
     */
    private fun setViewData() {
        parentCategoryEntity?.let {
            getOneList(it)
        }
    }

    /**
     * 获取二级分类列表
     */
    private fun getOneList(parentCategory: MarketCategoryBean) {
        viewModel.queryMarketCategoryListWithParent(parentCode = parentCategory.categoryCode).observeForever { it1 ->
            // 添加“全部分类”
            val categoryBean = MarketCategoryBean(categoryCode = parentCategory.categoryCode, categoryName = "全部${parentCategory.categoryName}", level = 2)
            val categoryList = mutableListOf<MarketCategoryBean>()
            val firstCategory = parentCategory.copy()
            firstCategory.categoryName = "全部${firstCategory.categoryName}"
            categoryBean.let { categoryList.add(firstCategory) }
            categoryList.addAll(it1)
            val categoryCode = when (categoryEntity?.level) {
                3 -> {
                    categoryEntity?.parentCode
                }
                1, 2 -> {
                    categoryEntity?.categoryCode
                }
                else -> {
                    null
                }
            }
            categoryCode?.let {
                categoryList.forEach { category ->
                    if (category.categoryCode == it) {
                        category.isSelect = true
                        scrollPosition(binding.libMarketViewCategoryOne, categoryList.lastIndexOf(category))
                        if (categoryList.lastIndexOf(category) == 0) {
                            this.categoryCode = category.categoryCode
                            this.categoryEntity = category
                            twoAdapter.insertData(null)
                            binding.libMarketViewCategoryReset.visibility = View.GONE
                        } else {
                            getTwoList(category)
                        }
                    } else {
                        category.isSelect = false
                    }
                }
            }
            oneAdapter.insertData(categoryList)
        }
    }

    /**
     * 获取三级分类列表
     */
    private fun getTwoList(parentCategory: MarketCategoryBean) {
        viewModel.queryMarketCategoryListWithParent(parentCode = parentCategory.categoryCode).observeForever { it1 ->
            // 添加“全部分类”
            val categoryBean = MarketCategoryBean(categoryCode = parentCategory.categoryCode, categoryName = "全部${parentCategory.categoryName}", level = 3)
            val categoryList = mutableListOf<MarketCategoryBean>()
            val firstCategory = parentCategory.copy()
            firstCategory.categoryName = "全部${firstCategory.categoryName}"
            categoryBean.let { categoryList.add(firstCategory) }
            categoryList.addAll(it1)
            val categoryCode = categoryEntity?.categoryCode
            categoryCode?.let {
                categoryList.forEach { it1 ->
                    if (it1.categoryCode == it) {
                        it1.isSelect = true
                        scrollPosition(binding.libMarketViewCategoryTwo, categoryList.lastIndexOf(it1))
                    } else {
                        it1.isSelect = false
                    }
                }
            }
            twoAdapter.insertData(categoryList)
        }
    }

    private fun scrollPosition(rv: RecyclerView, position: Int) {
        val scrollPosition = if (position < 3) {
            0
        } else {
            position - 3
        }
        rv.scrollToPosition(scrollPosition)
    }

}