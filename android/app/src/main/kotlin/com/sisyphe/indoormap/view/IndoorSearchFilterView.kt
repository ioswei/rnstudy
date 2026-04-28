package com.sisyphe.indoormap.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.PopupWindow
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.databinding.LibIndoorLayoutIndoorSearchFilterBinding
import com.sisyphe.mobile.databinding.LibIndoorLayoutSearchFilterBinding
import com.sisyphe.toolkit.roundPx

class IndoorSearchFilterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var currentFilterState = FilterState.DEFAULT

    private val binding = LibIndoorLayoutIndoorSearchFilterBinding.inflate(LayoutInflater.from(context), this, true)

    private var onFilterItemCheckListener: (FilterState) -> Unit = {}

    private var isPopupWindowOpen = false

    fun setOnFilterItemCheckListener(onFilterItemCheckListener: (FilterState) -> Unit) {
        this.onFilterItemCheckListener = onFilterItemCheckListener
    }

    init {
        binding.libIndoorLayoutIndoorSearchFilterDefault.setOnClickListener {
            if (!isPopupWindowOpen) {
                isPopupWindowOpen = true
                openPopupWindow()
            }
        }
    }

    private fun openPopupWindow() {
        val popupWindowBinding = LibIndoorLayoutSearchFilterBinding.inflate(LayoutInflater.from(context), this, false)
        PopupWindow(popupWindowBinding.root, 132.roundPx(), 160.roundPx()).apply {
            isOutsideTouchable = true
            setOnDismissListener {
                isPopupWindowOpen = false
            }
            showAsDropDown(binding.libIndoorLayoutIndoorSearchFilterDefault, (-10).roundPx(), (-16).roundPx())

            when (currentFilterState) {
                FilterState.DEFAULT -> {
                    popupWindowBinding.libIndoorLayoutSearchFilterDefaultIcIndicator.visibility = View.VISIBLE
                    popupWindowBinding.libIndoorLayoutSearchFilterSaleAmountIcIndicator.visibility = View.INVISIBLE
                }

                FilterState.SALE_VOLUME -> {
                    popupWindowBinding.libIndoorLayoutSearchFilterDefaultIcIndicator.visibility = View.INVISIBLE
                    popupWindowBinding.libIndoorLayoutSearchFilterSaleAmountIcIndicator.visibility = View.VISIBLE
                }
            }

            popupWindowBinding.libIndoorLayoutSearchFilterDefault.setOnClickListener {
                currentFilterState = FilterState.DEFAULT
                binding.libIndoorLayoutIndoorSearchFilterDefault.text = String.format("%s", "默认排序")
                onFilterItemCheckListener(currentFilterState)
                dismiss()
            }
            popupWindowBinding.libIndoorLayoutSearchFilterSaleAmount.setOnClickListener {
                currentFilterState = FilterState.SALE_VOLUME
                binding.libIndoorLayoutIndoorSearchFilterDefault.text = String.format("%s", "销量由高到低")
                onFilterItemCheckListener(currentFilterState)
                dismiss()
            }
        }
    }

    enum class FilterState {
        DEFAULT,
        SALE_VOLUME
    }

}