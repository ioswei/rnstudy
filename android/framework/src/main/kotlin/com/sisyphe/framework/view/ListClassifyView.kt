package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.*
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkAdapterListClassifyViewBinding
import com.sisyphe.framework.databinding.LibFrameworkViewListClassifyBinding
import com.sisyphe.framework.databinding.LibFrameworkWindowListClassifyViewBinding
import com.sisyphe.framework.view.adapter.ListClassifyViewAdapter
import com.sisyphe.gaea.entity.ClassifyEntity
import com.sisyphe.toolkit.computeTextLen
import com.sisyphe.toolkit.roundPx

/**
 * 列表顶部分类器
 */
class ListClassifyView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding = LibFrameworkViewListClassifyBinding.inflate(LayoutInflater.from(context), this, true)
    private val mAdapter = ListClassifyViewAdapter { position, entity ->
        refreshData(position)
        mClickBlock?.invoke(position, entity)
    }
    private val mData = mutableListOf<ClassifyEntity>()
    private var mClickBlock: ((Int, ClassifyEntity) -> Unit)? = null

    init {
        binding.libFrameworkViewListClassifyContent.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = mAdapter
        }
        binding.libFrameworkViewListClassifyFold.setRepeatClickListener {
            changeFold()
        }
    }

    fun refresh(data: MutableList<ClassifyEntity>, clickBlock: ((Int, ClassifyEntity) -> Unit)? = null) {
        mData.clear()
        mData.addAll(data)
        mClickBlock = clickBlock
        mAdapter.setData(mData)
        val itemBinding = LibFrameworkAdapterListClassifyViewBinding.inflate(LayoutInflater.from(context), null, false)

        // 计算所有item的宽度之和
        var itemsWidth = 0f
        mData.forEach {
            itemsWidth += (itemBinding.libFrameworkAdapterListClassifyViewContent.computeTextLen(it.getClassifyName()) + 36f.roundPx())
        }
        // 加上RecyclerView的左右两边padding
        if ((itemsWidth + 12f.roundPx()) > binding.root.measuredWidth) {
            binding.libFrameworkViewListClassifyFold.visibility = VISIBLE
        }
    }

    /**
     * 修改折叠状态
     */
    private fun changeFold() {
        if (binding.libFrameworkViewListClassifyFold.isSelected) {
            binding.libFrameworkViewListClassifyFold.apply {
                isSelected = false
                text = "展开"
            }
            popupWindow?.dismiss()
            binding.libFrameworkViewListClassifyContent.visibility = View.VISIBLE
            mAdapter.setData(mData)
            // 获取选中的分类
            val selEntity = mData.filter { it.isClassifySelected == true }.let {
                if (it.isEmpty()) {
                    null
                } else {
                    it[0]
                }
            }
            // 滚动到选中的分类
            binding.libFrameworkViewListClassifyContent.layoutManager?.let {
                if (it is LinearLayoutManager) {
                    it.scrollToPositionWithOffset(selEntity?.let { it1 -> mData.indexOf(it1) } ?: 0, binding.libFrameworkViewListClassifyContent.measuredWidth / 2)
                }
            }
        } else {
            binding.libFrameworkViewListClassifyFold.apply {
                isSelected = true
                text = "收起"
            }
            binding.libFrameworkViewListClassifyContent.visibility = View.INVISIBLE
            showPopupWindowClassify()
        }
    }

    /**
     * 刷新选中数据
     */
    private fun refreshData(position: Int) {
        mData.forEach {
            it.isClassifySelected = mData.indexOf(it) == position
        }
    }

    /**
     * 显示跟多弹框
     */
    private var popupWindow: PopupWindow? = null
    private val windowAdapter = ListClassifyViewAdapter { position, entity ->
        refreshData(position)
        mClickBlock?.invoke(position, entity)
        popupWindow?.dismiss()
    }
    private var windowBinding: LibFrameworkWindowListClassifyViewBinding? = null

    /**
     * 显示展开后的分类样式
     */
    private fun showPopupWindowClassify() {
        if (popupWindow == null) {
            popupWindow = PopupWindow(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            popupWindow?.setOnDismissListener {
                changeFold()
            }
            windowBinding = LibFrameworkWindowListClassifyViewBinding.inflate(LayoutInflater.from(context), null, false)

            windowBinding?.libFrameworkWindowListClassifyViewContent?.apply {
                layoutManager = FlexboxLayoutManager(context).apply {
                    flexDirection = FlexDirection.ROW
                    flexWrap = FlexWrap.WRAP
                    alignItems = AlignItems.CENTER
                    justifyContent = JustifyContent.FLEX_START
                }
                adapter = windowAdapter
            }

            popupWindow?.apply {
                setBackgroundColor(ResourcesCompat.getColor(resources, android.R.color.transparent, null))
                contentView = windowBinding?.root
                isOutsideTouchable = true
                isFocusable = true

                val w = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                val h = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                windowBinding?.root?.measure(w, h)
//                animationStyle = com.sisyphe.framework.R.style.lib_framework_theme_popup_top_animation
            }
        }
        windowAdapter.setData(mData)
        popupWindow?.showAsDropDown(binding.root, 0, 0)
    }

}