package com.sisyphe.market.view

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewScreenBinding
import com.sisyphe.mobile.databinding.LibMarketWindowCategoryBinding

/**
 * 商城筛选
 */
class MarketScreenView(context: Context, attrs: AttributeSet?) : ConstraintLayout(context, attrs) {

    // entity 选中分类 sort 排序方式
    private var clickBlock: ((entity: MarketCategoryBean?, sort: Int) -> Unit)? = null
    private var binding = LibMarketViewScreenBinding.inflate(LayoutInflater.from(context), this, true)
    private var parentCategoryEntity: MarketCategoryBean? = null
    private var categoryEntity: MarketCategoryBean? = null

    private var nowSort = SORT_DEFAULT

    init {
        binding.libMarketViewScreenCategoryScreen.setRepeatClickListener {
            parentCategoryEntity?.let { showCategory(categoryEntity, it) }
        }
        binding.libMarketViewScreenDefault.setRepeatClickListener {
            nowSort = SORT_DEFAULT
            clickBlock?.invoke(categoryEntity, SORT_DEFAULT)
            upView(SORT_DEFAULT)
        }
        binding.libMarketViewScreenSales.setRepeatClickListener {
            clickBlock?.invoke(categoryEntity, SORT_SALES)
            nowSort = SORT_SALES
            upView(SORT_SALES)
        }
    }

    /**
     * 初始化分类数据
     *
     * @param categoryEntity 选中的类型code
     * @param firstCategory 第一级分类实体
     * @param clickBlock 全部分类数据
     */
    fun initCategoryData(categoryEntity: MarketCategoryBean? = null, firstCategory: MarketCategoryBean, clickBlock: ((entity: MarketCategoryBean?, sort: Int) -> Unit)) {
        this.categoryEntity = categoryEntity ?: firstCategory
        this.parentCategoryEntity = firstCategory
        this.clickBlock = clickBlock
        val categoryName = categoryEntity?.categoryName ?: "全部${firstCategory.categoryName}"
        setScreenCategoryName(categoryName)
        upView(1)
    }

    /**
     * @param type 1默认 2销量
     */
    private fun upView(type: Int) {
        binding.libMarketViewScreenCategory.isSelected = true
        binding.libMarketViewScreenCategoryIcon.isSelected = true
        when (type) {
            1 -> {
                binding.libMarketViewScreenDefault.isSelected = true
                binding.libMarketViewScreenSales.isSelected = false
            }
            2 -> {
                binding.libMarketViewScreenDefault.isSelected = false
                binding.libMarketViewScreenSales.isSelected = true
            }
        }
    }

    /**
     * 显示跟多弹框
     */
    private var popupWindow: PopupWindow? = null
    private var dismissTimeMillis = 0L
    private var windowBinding: LibMarketWindowCategoryBinding? = null

    @SuppressLint("UseCompatLoadingForDrawables")
    private fun showCategory(categoryEntity: MarketCategoryBean? = null, firstCategory: MarketCategoryBean) {
        if (System.currentTimeMillis() - dismissTimeMillis < 500) {
            return
        }
        popupWindow = null
        if (popupWindow == null) {
            popupWindow = PopupWindow(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            popupWindow?.setOnDismissListener {
                dismissTimeMillis = System.currentTimeMillis()
                binding.libMarketViewScreenCategoryIcon.text = resources.getString(R.string.lib_framework_icon_down_arrow)//"@string/lib_framework_icon_down_arrow"
            }
            windowBinding = LibMarketWindowCategoryBinding.inflate(LayoutInflater.from(context), null, false)

            windowBinding?.libMarketWindowCategoryContent?.initCategoryData(categoryEntity, firstCategory)

            windowBinding?.libMarketWindowCategoryContent?.clickBlock = { entity ->
                this.categoryEntity = entity
                val level = entity?.level
                clickBlock?.invoke(this.categoryEntity, nowSort)
                val categoryName = if (level == 2) {
                    this.categoryEntity?.categoryName?.replace("全部", "") ?: "全部${firstCategory.categoryName}"
                } else {
                    this.categoryEntity?.categoryName ?: "全部${firstCategory.categoryName}"
                }
                setScreenCategoryName(categoryName)

                popupWindow?.dismiss()
                popupWindow = null
            }

            windowBinding?.libMarketWindowCategoryBg?.setRepeatClickListener {
                popupWindow?.dismiss()
                popupWindow = null
            }
            popupWindow?.apply {
                setBackgroundDrawable(resources.getDrawable(android.R.color.transparent, null))
                contentView = windowBinding?.root
                isOutsideTouchable = true
//                isFocusable = true

                val w = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                val h = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                windowBinding?.root?.measure(w, h)
//                animationStyle = com.sisyphe.framework.R.style.lib_framework_theme_popup_top_animation
            }
        }
        popupWindow?.showAsDropDown(binding.root, 0, 0)
        if (popupWindow?.isShowing == true) {
            binding.libMarketViewScreenCategoryIcon.text = resources.getString(R.string.lib_framework_icon_top_arrow)
        }
    }

    private fun setScreenCategoryName(categoryName: String) {
        var name = categoryName
        if (categoryName.length > 10) {
            name = "${categoryName.substring(0, 10)}..."
        }
        binding.libMarketViewScreenCategory.text = name
    }

    companion object {
        /**
         * 默认排序
         */
        const val SORT_DEFAULT = 1

        /**
         * 销量排序
         */
        const val SORT_SALES = 2
    }
}