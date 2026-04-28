package com.sisyphe.market.fragment.view

import android.app.ActionBar
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayoutManager
import com.pocket.doraemon.screenWidth
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.view.CenterLayoutManager
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryFloorEntity
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibMarketHomeCategoryCeilingBinding
import com.sisyphe.mobile.databinding.LibMarketHomeCategoryCeilingPopwindowBinding
import com.sisyphe.market.fragment.view.adapter.MarketHomeCategoryCeilingAdapter
import dagger.hilt.android.AndroidEntryPoint


/**
 * 商城首页-热门策划控件(吸顶)
 */
@AndroidEntryPoint
class MarketHomeCategoryCeilingView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {
    private var floorCategoryList: MutableList<MarketHomeCategoryFloorEntity> = mutableListOf()
    private var categoryPopupWindow: PopupWindow? = null
    private var mBlock: ((Int, MarketHomeCategoryFloorEntity) -> Unit) = { _, _ -> }

    //popupwindow背景颜色
    private var popupWindowBackgroundColor = "#FFFFFF"

    //当前选中选项
    private var currentSelectPosition = 0

    private var popupBinding: LibMarketHomeCategoryCeilingPopwindowBinding? = null


    private val mAdapter by lazy {
        MarketHomeCategoryCeilingAdapter(block = { position, it ->
            scrollTo(position, it)
        })
    }

    var binding = LibMarketHomeCategoryCeilingBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        binding.libMarketHomeCeilingRecyclerView.apply {
            layoutManager = CenterLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = mAdapter
        }

        binding.libMarketHomeCeilingMoreExt.setRepeatClickListener {
            showPopupWindow()
        }

        binding.libMarketHomeCeilingRecyclerView.apply {
            postDelayed(
                {
                    smoothScrollToPosition(0)
                }, 50
            )

        }
    }

    private fun scrollTo(position: Int, entity: MarketHomeCategoryFloorEntity?) {
        scrollCenter2Position(position)
        if (entity != null) {
            mBlock.invoke(position, entity)
        } else {
            mBlock.invoke(position, mAdapter.getItem(position))
        }
        categoryPopupWindow?.dismiss()
    }

    fun setBlock(block: ((Int, MarketHomeCategoryFloorEntity) -> Unit)) {
        mBlock = block
    }

    fun dealCeilingColor(isCeiling: Boolean, color: String = "#00000000") {
        if (!mAdapter.getCeilingStatus() && isCeiling) {
            //吸顶状态
            mAdapter.setDealCeiling(true)
            binding.libMarketHomeCeilingRootView.setBackgroundColor(Color.parseColor("#00000000"))
            binding.libMarketHomeCeilingMoreExt.setBackgroundColor(Color.parseColor(color))
            binding.libMarketHomeCeilingMoreExtArrow.setColorFilter(Color.parseColor("#FFFFFF"))

            popupWindowBackgroundColor = color
            dynamicsChangePopupWindowColor()
        } else if (!isCeiling) {
            //未吸顶状态
            mAdapter.setDealCeiling(false)
            binding.libMarketHomeCeilingRootView.setBackgroundColor(Color.parseColor("#FFFFFF"))
            binding.libMarketHomeCeilingMoreExt.setBackgroundColor(Color.parseColor("#FFFFFF"))
            binding.libMarketHomeCeilingMoreExtArrow.setColorFilter(Color.parseColor("#1A4C4C4C"))

            popupWindowBackgroundColor = "#FFFFFF"
            dynamicsChangePopupWindowColor()
        }
    }

    /**
     * 供外部调用的选中item
     */
    fun selectItem(position: Int? = null, floorId: String) {
        if (position == currentSelectPosition || position == -1) {
            return
        }
        if (position != null) {
            floorCategoryList.forEachIndexed { index, bean ->
                bean.isSelect = position == index
            }
            mAdapter.setAllData(floorCategoryList)
            scrollCenter2Position(position)
            currentSelectPosition = position
        } else if (floorId.isNotEmpty()) {
            var position = -1
            floorCategoryList.forEachIndexed { index, bean ->
                bean.isSelect = bean.id == floorId
                if (bean.id == floorId) {
                    position = index
                }
            }
            if (position != -1) {
                mAdapter.setAllData(floorCategoryList)
                scrollCenter2Position(position)
            }
            currentSelectPosition = position
        }
    }

    fun getCurrentPosition(): Int {
        return currentSelectPosition
    }

    private fun scrollCenter2Position(position: Int) {
        (binding.libMarketHomeCeilingRecyclerView.layoutManager as CenterLayoutManager).smoothScrollToPosition(
            binding.libMarketHomeCeilingRecyclerView, RecyclerView.State(), position
        )
        currentSelectPosition = position
    }

    private fun dynamicsChangePopupWindowColor() {
        popupBinding?.libMarketHomeCategoryCeilingPopupRootView?.setBackgroundColor(Color.parseColor(popupWindowBackgroundColor))
        if (popupWindowBackgroundColor == "#FFFFFF") {
            popupBinding?.libMarketHomeCategoryCeilingPopupMoreExt?.setBackgroundColor(Color.parseColor("#FFFFFF"))
            popupBinding?.libMarketHomeCategoryCeilingPopupMoreExtArrow?.setColorFilter(Color.parseColor("#1A4C4C4C"))
        } else {
            popupBinding?.libMarketHomeCategoryCeilingPopupMoreExt?.setBackgroundColor(Color.parseColor(popupWindowBackgroundColor))
            popupBinding?.libMarketHomeCategoryCeilingPopupMoreExtArrow?.setColorFilter(Color.parseColor("#FFFFFF"))
        }
    }

    private fun showPopupWindow() {
        if (categoryPopupWindow != null && categoryPopupWindow?.isShowing == true) {
            if (categoryPopupWindow != null) {
                categoryPopupWindow?.dismiss()
            }
            return
        }

        val inflater = activity.getSystemService(Context.LAYOUT_INFLATER_SERVICE) as LayoutInflater
        popupBinding = LibMarketHomeCategoryCeilingPopwindowBinding.inflate(inflater, null, false)

        dynamicsChangePopupWindowColor()

        popupBinding?.libMarketHomeCategoryCeilingPopupRecyclerView.apply {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            this?.layoutManager = FlexboxLayoutManager(context).apply {
                flexDirection = FlexDirection.ROW;//主轴为水平方向，起点在左端。
                flexWrap = FlexWrap.WRAP;//按正常方向换行
            }
            this?.adapter = mAdapter
        }

        popupBinding?.libMarketHomeCategoryCeilingPopupMoreExt?.setRepeatClickListener {
            categoryPopupWindow?.dismiss()
        }
        categoryPopupWindow = PopupWindow(popupBinding?.root, ActionBar.LayoutParams.MATCH_PARENT, ActionBar.LayoutParams.WRAP_CONTENT, true)
        categoryPopupWindow?.animationStyle = 0 //默认动画
        categoryPopupWindow?.isOutsideTouchable = true
        popupBinding?.root?.measure(MeasureSpec.UNSPECIFIED, MeasureSpec.UNSPECIFIED)
        categoryPopupWindow?.showAsDropDown(
            this, 0, -(this.measuredHeight)
        )
    }

    fun setData(dataList: MutableList<MarketHomeCategoryFloorEntity>) {
        floorCategoryList.clear()
        if (dataList.isNotEmpty()) {
            floorCategoryList.addAll(dataList)
        }
        mAdapter.setAllData(floorCategoryList)
    }

}
