package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkViewListFilterBinding
import com.sisyphe.framework.view.adapter.ListFilterViewAdapter


/**
 * 列表顶部筛选器
 */
class ListFilterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding = LibFrameworkViewListFilterBinding.inflate(LayoutInflater.from(context), this, true)

    private var mBackBlock: ((Int, Boolean?) -> Unit)? = null
    private val mData = mutableListOf<FilterEntity>()
    private val mAdapter = ListFilterViewAdapter { position, entity ->
        clickFilter(position, entity)
    }

    // 主题文字样式 0：黑色问题 1：白色文字
    private var themeStyle = 0

    init {
        binding.libFrameworkViewListFilterContent.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = mAdapter
        }
    }

    /**
     * @param data
     * @param themeStyle 主题文字样式 0：黑色问题 1：白色文字
     */
    fun refresh(data: MutableList<FilterEntity>, themeStyle: Int? = 0) {
        mData.clear()
        mData.addAll(data)
        mAdapter.setData(data)
        this.themeStyle = themeStyle ?: 0
    }

    fun setBackBlock(backBlock: ((Int, Boolean?) -> Unit)? = null) {
        mBackBlock = backBlock
    }

    /**
     * 点击筛选器
     */
    private fun clickFilter(position: Int, entity: FilterEntity) {
        mBackBlock?.invoke(position, entity.isAscend)
    }

    data class FilterEntity(
        // 选择器字段-名称
        val name: String = "",
        // 选择器字段-右边图标样式 0无 1单箭头 2双箭头
        val drawableStyle: Int? = 0,
        // 是否选中
        var isSelect: Boolean? = false,
        // 是否选升序
        var isAscend: Boolean? = true,
        // 是否可以修改默认选中状态
        var isSelectChange: Boolean? = true,
    ) {
        val drawableRes: Int?
            get() {
                return when (drawableStyle) {
                    1 -> {
                        if (isSelect == true) {
                            R.drawable.lib_framework_ic_filter_one_desc
                        } else {
                            R.drawable.lib_framework_ic_filter_one_normal
                        }
                    }
                    2 -> {
                        if (isSelect == true) {
                            if (isAscend == true) {
                                R.drawable.lib_framework_ic_filter_two_asc
                            } else {
                                R.drawable.lib_framework_ic_filter_two_desc
                            }
                        } else {
                            R.drawable.lib_framework_ic_filter_two_normal
                        }
                    }
                    else -> null
                }
            }
    }

}