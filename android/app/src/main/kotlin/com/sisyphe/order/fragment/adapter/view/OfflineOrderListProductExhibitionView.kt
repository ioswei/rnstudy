package com.sisyphe.order.fragment.adapter.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.sisyphe.gaea.pojo.order.response.OfflineOrderProductEntity
import com.sisyphe.mobile.databinding.LibOrderLayoutOfflineOrderListProductExhibitionBinding
import com.sisyphe.order.fragment.adapter.view.adapter.OfflineOrderListProductExhibitionAdapter
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlin.math.abs

/**
 * 线下订单商品展示 View
 *
 * 父页面 @see [com.sisyphe.order.fragment.adapter.OfflineOrderListAdapter]
 *
 * 线下订单列表商品展示 Adapter @see [com.sisyphe.order.fragment.adapter.view.adapter.OfflineOrderListProductExhibitionAdapter]
 */
@AndroidEntryPoint
class OfflineOrderListProductExhibitionView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibOrderLayoutOfflineOrderListProductExhibitionBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    @Inject
    lateinit var offlineOrderListProductExhibitionAdapter: OfflineOrderListProductExhibitionAdapter

    init {
        with(binding.libOrderLayoutOfflineOrderListProductExhibitionRecyclerView) {
            layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
            adapter = offlineOrderListProductExhibitionAdapter
        }
    }

    /**
     * @param availableMaxWidth 最大可用宽度
     */
    fun setData(goodsList: ArrayList<OfflineOrderProductEntity>) {
        val count = goodsList.count { it.type == OfflineOrderProductEntity.Type.TITLE }
        if (count > 0) {
            binding.libOrderLayoutOfflineOrderListProductExhibitionRecyclerView.setPadding(
                0,
                0,
                0,
                0
            )
        } else {
            binding.libOrderLayoutOfflineOrderListProductExhibitionRecyclerView.setPadding(
                0,
                0,
                6.roundPx(),
                0
            )
        }
        visibility = when (goodsList.size) {
            0 -> {
                View.INVISIBLE
            }

            else -> {
                offlineOrderListProductExhibitionAdapter.insert(goodsList)
                View.VISIBLE
            }
        }
    }

    //处理套recycleview导致焦点失效无法点击和滑动的冲突问题
    private var downX = 0f
    private var downY = 0f
    private var moveX = 0f
    private var moveY  = 0f
    private var currentMS = 0L
    private var moveTime  = 0L
    override fun onInterceptTouchEvent(event: MotionEvent?): Boolean {
        var result = false
        when (event?.action) {
            MotionEvent.ACTION_DOWN -> {
                downX = event.x
                downY = event.y
                currentMS = System.currentTimeMillis()
            }
            MotionEvent.ACTION_MOVE -> {
                downX = event.x
                downY = event.y
                moveX += abs(event.rawX - downX) //x轴移动距离
                moveY += abs(event.rawY - downY) //y轴移动距离
            }
            MotionEvent.ACTION_UP -> {
                moveTime = System.currentTimeMillis() - currentMS;

                //判断是滑动还是点击操作、判断是否继续传递信号
                if (moveTime < 300 || (moveTime < 300 && moveX < 20 && moveY < 20)) {
                    //点击事件
                    result = true
                    //模拟点击
                    this.performClick()
                } else {
                    //滑动事件
                    result = false
                }
                //重置
                moveTime = 0
                currentMS = 0
                moveY = 0f
                moveX = moveY
            }
        }
        return result
    }
}