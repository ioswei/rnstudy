package com.sisyphe.market.fragment.view

import android.app.ActionBar
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.constraintlayout.widget.ConstraintLayout
import com.google.android.flexbox.FlexDirection
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayoutManager
import com.pocket.doraemon.screenWidth
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.view.heavyTabView.HeavyTabLayoutView
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCategoryFloorEntity
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibMarketHomeCategoryCeilingBinding
import com.sisyphe.mobile.databinding.LibMarketHomeCategoryCeilingPopwindowBinding
import com.sisyphe.market.fragment.view.adapter.MarketHomeCategoryCeilingAdapter
import com.sisyphe.market.fragment.view.adapter.MarketHomeCategoryCeilingTableAdapter
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint


/**
 * 商城首页-热门策划控件(吸顶)
 */
@AndroidEntryPoint
class MarketHomeCategoryCeilingTableView @JvmOverloads constructor(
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

    private var isCurrentCeiling = false


    private val mAdapter by lazy {
        MarketHomeCategoryCeilingTableAdapter(block = { position, it ->
            binding.libMarketHomeCeilingTableView.apply {
                setChoosePosition(position)
            }
            onTableClickSelectItem(position, it)
        })
    }
    private val popupAdapter by lazy {
        MarketHomeCategoryCeilingAdapter(block = { position, it ->
            onPopupClickSelectItem(position)
        })
    }

    var binding = LibMarketHomeCategoryCeilingBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        binding.libMarketHomeCeilingMoreExt.setRepeatClickListener {
            showPopupWindow()
        }
    }

    private fun scrollTo(position: Int, entity: MarketHomeCategoryFloorEntity?) {
        if (entity != null) {
            mBlock.invoke(position, entity)
        } else {
            mBlock.invoke(position, mAdapter.getItem(position))
        }
        if (categoryPopupWindow != null) {
            categoryPopupWindow?.dismiss()
        }
    }

    fun setBlock(block: ((Int, MarketHomeCategoryFloorEntity) -> Unit)) {
        mBlock = block
    }

    fun dealCeilingColor(isCeiling: Boolean, color: String = "#00000000") {
        if (!mAdapter.getCeilingStatus() && isCeiling) {
            //吸顶状态
            mAdapter.setDealCeiling(true)
            popupAdapter.setDealCeiling(true)
            binding.libMarketHomeCeilingRootView.setBackgroundColor(Color.parseColor("#00000000"))
            binding.libMarketHomeCeilingMoreExtArrow.setColorFilter(Color.parseColor("#FFFFFF"))

            popupWindowBackgroundColor = color
            dynamicsChangePopupWindowColor()
        } else if (!isCeiling) {
            //未吸顶状态
            mAdapter.setDealCeiling(false)
            popupAdapter.setDealCeiling(false)
            binding.libMarketHomeCeilingRootView.setBackgroundColor(Color.parseColor("#FFFFFF"))
            binding.libMarketHomeCeilingMoreExtArrow.setColorFilter(Color.parseColor("#1A4C4C4C"))

            popupWindowBackgroundColor = "#FFFFFF"
            dynamicsChangePopupWindowColor()
        }
        if (isCurrentCeiling != isCeiling) {
            isCurrentCeiling = isCeiling
            returnOrigin(isCurrentCeiling)
        }
    }

    /**
     * 供外部调用的选中item
     * @param position 吸顶使用
     * @param floorId 楼层滚动
     */
    fun onScrollSelectItem(position: Int? = null, floorId: String?) {
        if (mAdapter.getData().size == 0) {
            return
        }
        val selectPosition = if (position != null) {
            mAdapter.dealCurrentSelect(position)
        } else if (floorId != null) {
            mAdapter.dealCurrentSelect(floorId)
        } else {
            -1
        }

        if (currentSelectPosition == selectPosition || selectPosition == -1) {
            return
        }
        currentSelectPosition = selectPosition

        binding.libMarketHomeCeilingTableView.apply {
            setChoosePosition(currentSelectPosition, object : HeavyTabLayoutView.OnAnimDoneCallback {
                override fun done() {
                    mAdapter.setCurrentSelect(currentSelectPosition)
                }
            })
        }
    }

    private fun onTableClickSelectItem(position: Int, entity: MarketHomeCategoryFloorEntity?) {
        currentSelectPosition = position
        mAdapter.dealCurrentSelect(currentSelectPosition)
        mAdapter.setCurrentSelect(currentSelectPosition)
        scrollTo(currentSelectPosition, entity)
    }

    private fun onPopupClickSelectItem(position: Int) {
        mAdapter.dealCurrentSelect(position)
        setSelectItem(position)
        scrollTo(position, null)
    }

    private fun setSelectItem(position: Int) {
        if (currentSelectPosition == position || position == -1) {
            return
        }
        currentSelectPosition = position
        binding.libMarketHomeCeilingTableView.apply {
            setChoosePosition(currentSelectPosition, object : HeavyTabLayoutView.OnAnimDoneCallback {
                override fun done() {
                    mAdapter.setCurrentSelect(currentSelectPosition)
                }
            })
        }
    }


    fun getCurrentPosition(): Int {
        return currentSelectPosition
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
            categoryPopupWindow?.dismiss()
            return
        }
        popupAdapter.dealCurrentSelect(currentSelectPosition)
        if (categoryPopupWindow != null && categoryPopupWindow?.isShowing != true) {
            categoryPopupWindow?.showAsDropDown(
                this, 0, -(this.measuredHeight)
            )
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
            this?.adapter = popupAdapter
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
        //初始化默认选中第一条
        if (floorCategoryList.size > 0) {
            floorCategoryList[0].isSelect = true
        }
        mAdapter.setAllData(floorCategoryList)
        popupAdapter.setAllData(floorCategoryList)

        updateAdapter()
    }

    private fun updateAdapter() {
        if (mAdapter.getData().size == 0) {
            return
        }
        binding.libMarketHomeCeilingTableView.apply {
            setIndicatorColor(Color.parseColor("#046626"))
            setIndicatorViewHeight(2.roundPx())
            setIndicatorFixedWidth(24.roundPx())
            setIndicatorDuration(360)
            setIndicatorDirection(HeavyTabLayoutView.DirectionType.ITEM_BOTTOM)
            setAdapter(mAdapter)

            //需要添加延迟，否则无法刷新
            postDelayed({
                setChoosePosition(currentSelectPosition)
                mAdapter.setCurrentSelect(currentSelectPosition)
            }, 60)
        }
    }

    /**
     * 返回原点（刚吸顶和撤销吸顶时）
     */
    private fun returnOrigin(isCeiling: Boolean) {
        if (mAdapter.getData().size == 0) {
            return
        }
        binding.libMarketHomeCeilingTableView.apply {
            if (isCeiling) {
                setIndicatorColor(Color.parseColor("#FFFFFF"))
            } else {
                setIndicatorColor(Color.parseColor("#046626"))
            }

            //需要添加延迟，否则无法刷新
            postDelayed({
                setChoosePosition(currentSelectPosition)
                mAdapter.setCurrentSelect(currentSelectPosition)
            }, 60)
        }
    }

}
