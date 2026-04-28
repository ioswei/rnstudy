package com.sisyphe.framework.widget

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import com.sisyphe.framework.databinding.LibFrameworkLayoutBrandDetailFilterPopupWindowBinding
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.toolkit.roundPx

/**
 * 榜单详情筛选器弹窗
 *
 * @see [com.sisyphe.market.activity.BrandDetailActivity]
 */
class BrandDetailFilterPopupWindow {

    private var onItemSelected: (BrandDetailFilterType) -> Unit = {}

    fun setOnItemSelectListener(onItemSelected: (BrandDetailFilterType) -> Unit): BrandDetailFilterPopupWindow {
        this.onItemSelected = onItemSelected
        return this
    }

    private var selectedType = BrandDetailFilterType.DAY

    fun setFilterType(filterType: BrandDetailFilterType = BrandDetailFilterType.DAY): BrandDetailFilterPopupWindow {
        this.selectedType = filterType
        return this
    }

    private var onPopupWindowStatus: (Boolean) -> Unit = {}

    fun setOnPopupWindowStatusListener(onPopupWindowStatus: (Boolean) -> Unit): BrandDetailFilterPopupWindow {
        this.onPopupWindowStatus = onPopupWindowStatus
        return this
    }

    fun openWindow(parentView: ViewGroup, anchorView: View) {
        val binding = LibFrameworkLayoutBrandDetailFilterPopupWindowBinding.inflate(LayoutInflater.from(parentView.context), parentView, false)
        val popupWindow = PopupWindow(binding.root, 110.roundPx(), 130.roundPx()).apply {
            isOutsideTouchable = true
            isFocusable = true
            setOnDismissListener {
                onPopupWindowStatus(false)
            }
        }
        popupWindow.showAsDropDown(anchorView, -(4.roundPx()), -(8.roundPx()))
        onPopupWindowStatus(true)

        binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestDay.setOnClickListener {
            if (BrandDetailFilterType.DAY != selectedType) {
                selectedType = BrandDetailFilterType.DAY
                markSelected(selectedType, binding)
                onItemSelected(selectedType)
            }
            popupWindow.dismiss()
        }
        binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestWeek.setOnClickListener {
            if (BrandDetailFilterType.WEEK != selectedType) {
                selectedType = BrandDetailFilterType.WEEK
                markSelected(selectedType, binding)
                onItemSelected(selectedType)
            }
            popupWindow.dismiss()
        }
        binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestMonth.setOnClickListener {
            if (BrandDetailFilterType.MONTH != selectedType) {
                selectedType = BrandDetailFilterType.MONTH
                markSelected(selectedType, binding)
                onItemSelected(selectedType)
            }
            popupWindow.dismiss()
        }

        markSelected(selectedType, binding)
    }

    private fun markSelected(filterType: BrandDetailFilterType, binding: LibFrameworkLayoutBrandDetailFilterPopupWindowBinding) {
        when (filterType) {
            BrandDetailFilterType.DAY -> {
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestDay.setTextColor(Color.BLACK)
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestDayIndicator.visibility = View.VISIBLE

                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestWeek.setTextColor(Color.parseColor("#666666"))
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestWeekIndicator.visibility = View.GONE
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestMonth.setTextColor(Color.parseColor("#666666"))
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestMonthIndicator.visibility = View.GONE
            }
            BrandDetailFilterType.WEEK -> {
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestDay.setTextColor(Color.parseColor("#666666"))
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestDayIndicator.visibility = View.GONE

                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestWeek.setTextColor(Color.BLACK)
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestWeekIndicator.visibility = View.VISIBLE

                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestMonth.setTextColor(Color.parseColor("#666666"))
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestMonthIndicator.visibility = View.GONE
            }
            BrandDetailFilterType.MONTH -> {
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestDay.setTextColor(Color.parseColor("#666666"))
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestDayIndicator.visibility = View.GONE
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestWeek.setTextColor(Color.parseColor("#666666"))
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestWeekIndicator.visibility = View.GONE

                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestMonth.setTextColor(Color.BLACK)
                binding.libFrameworkLayoutBrandDetailFilterPopupWindowLatestMonthIndicator.visibility = View.VISIBLE
            }
        }
    }
}