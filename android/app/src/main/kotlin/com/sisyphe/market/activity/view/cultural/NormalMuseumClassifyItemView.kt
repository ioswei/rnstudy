package com.sisyphe.market.activity.view.cultural

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.os.Build
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.adapter.GalleryLayoutManager
import com.sisyphe.framework.adapter.GallerySnapHelper
import com.sisyphe.framework.adapter.RecyclerViewDisabler
import com.sisyphe.framework.adapter.TranslationCycleLayoutManager
import com.sisyphe.framework.adapter.TranslationCycleSnapHelper
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.market.activity.view.adapter.NormalMuseumClassifyContentAdapter
import com.sisyphe.market.activity.view.adapter.NormalMuseumClassifyCoverAdapter
import com.sisyphe.mobile.databinding.LibMarketViewNormalMuseumClassifyItemBinding
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import java.util.Arrays
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * 通用馆分类楼层控件
 */
@AndroidEntryPoint
class NormalMuseumClassifyItemView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val binding = LibMarketViewNormalMuseumClassifyItemBinding.inflate(LayoutInflater.from(context), this, true)

    //特殊型号手机触摸事件按下和抬起误差过大，这里需要添加有问题的手机型号
    private val mobileProductNameKeywords = arrayOf("samsung")

    private var mCoverAdapter = NormalMuseumClassifyCoverAdapter()
    private var mContentAdapter = NormalMuseumClassifyContentAdapter()

    private val mGalleryLayoutManager = GalleryLayoutManager(context, GalleryLayoutManager.HORIZONTAL)
    private val mContentLayoutManager = TranslationCycleLayoutManager(context, TranslationCycleLayoutManager.HORIZONTAL)

    private val gallerySnapHelper = GallerySnapHelper()
    private val translationCycleSnapHelper = TranslationCycleSnapHelper()

    private val scrollListeners = arrayOfNulls<RecyclerView.OnScrollListener>(2)

    private val goodsList = mutableListOf<GoodsEntity>()

    init {
        initGallery()
        initContent()
    }

    fun bindData(data: MutableList<GoodsEntity>) {
        goodsList.apply {
            clear()
            addAll(data)
        }
        mCoverAdapter.setData(goodsList)
        mContentAdapter.setData(goodsList)
        binding.libMarketViewNormalMuseumClassifyItemCover.post {
            binding.libMarketViewNormalMuseumClassifyItemCover.requestLayout()
            if (mCoverAdapter.itemCount > 0) {
                mCoverAdapter.notifyItemRangeChanged(0, 1)
            }
        }
    }

    /**
     * 初始化商品封面部分
     */
    private fun initGallery() {
        mGalleryLayoutManager.setItemSpace(4.roundPx())
        mGalleryLayoutManager.setSpace2Left(38.roundPx())
        mGalleryLayoutManager.infinite = true
        mGalleryLayoutManager.maxVisibleItemCount = 8
        mGalleryLayoutManager.setIsScaleMode(false)
        binding.libMarketViewNormalMuseumClassifyItemCover.apply {
            itemAnimator = null
            layoutManager = mGalleryLayoutManager
            //去掉惯性
            gallerySnapHelper.attachToRecyclerView(this, true)
            isNestedScrollingEnabled = false
            adapter = mCoverAdapter
        }

        mGalleryLayoutManager.setOnPageChangeListener(object :
            GalleryLayoutManager.OnPageChangeListener {
            var mDelta = 0
            override fun onPageSelected(position: Int) {
                //粗略校准（防止封面与内容描述item之间不对呀，这是由于滑动上下两个横向列表联动问题，无法处理每次只滑动一个所致）
//                val galleryPosition = mGalleryLayoutManager.currentPosition
                val contentPosition = mContentLayoutManager.currentPosition
                if (contentPosition != position) {
                    mContentLayoutManager.smoothScrollToPosition(
                        binding.libMarketViewNormalMuseumClassifyItemContent,
                        RecyclerView.State(),
                        position
                    )
                }

                //精确校准（防止封面与内容描述item联动时，底部列表出现左右距离不对称问题，参数原因是由于滑动偏移量为float类型计算转换成百分比仍为float，但是scrollBy只接受int类型，导致精度丢失造成的误差）
                val itemView = mContentLayoutManager.findViewByPosition(position)

                val location = IntArray(2)
                itemView?.getLocationOnScreen(location)
                val dx = location[0] // view距离 屏幕左边的距离（即x轴方向）

                if (mDelta == 0) {
                    binding.libMarketViewNormalMuseumClassifyItemContent.apply {
                        smoothScrollBy(dx, 0)
                    }
                }
                mDelta = 0
            }

            override fun onPageScrollStateChanged(state: Int) {
            }

            override fun onPageScroll(delta: Int) {
                mDelta = delta
                if (abs(delta) < screenWidth / 4) {
                    binding.libMarketViewNormalMuseumClassifyItemContent.apply {
                        smoothScrollBy(-delta, 0)
                    }
                }
                trojan.debug("delta:$delta")
            }
        })

        val scrollListener = object : RecyclerView.OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val percentage = mGalleryLayoutManager.percentageItem2Scroll
                val screenWidth = Resources.getSystem().displayMetrics.widthPixels.toFloat()
                val scrollVal = screenWidth * percentage

                binding.libMarketViewNormalMuseumClassifyItemContent.apply {
                    scrollBy(scrollVal.roundToInt(), dy)
                }
            }
        }
        scrollListeners[0] = scrollListener
        scrollListeners[0]?.let {
            binding.libMarketViewNormalMuseumClassifyItemCover.addOnScrollListener(
                it
            )
        }

        dealTouchClickListener()
    }

    /**
     * 初始化商品内容描述
     */
    private fun initContent() {
        mContentLayoutManager.setItemSpace(0.roundPx())
        mContentLayoutManager.infinite = true
        mContentLayoutManager.maxVisibleItemCount = 3
        mContentLayoutManager.setIsScaleMode(false)
        binding.libMarketViewNormalMuseumClassifyItemContent.apply {
            itemAnimator = null
            layoutManager = mContentLayoutManager
            //禁用手动滑动(如果使用上下同时滑动联动方式，请注释掉改行代码)
            addOnItemTouchListener(RecyclerViewDisabler())
            //去掉惯性
            translationCycleSnapHelper.attachToRecyclerView(this, true)
            layoutManager = mContentLayoutManager
            isNestedScrollingEnabled = false
            adapter = mContentAdapter
        }
    }

    /**
     * 单向联动（顶部商品封面覆盖底部内容控件，实现只滑动顶部封面控件即可实现封面与内容同步联动）点击与滑动事件分发处理（所有点击和跳转均在改出处理）
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun dealTouchClickListener() {
        var xDown = 0f
        binding.libMarketViewNormalMuseumClassifyItemCover.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                xDown = event.x
            } else if (event.action == MotionEvent.ACTION_UP) {// 松开处理
                val xUp = event.x
                //val yUp = event.y
                val position = mContentLayoutManager.currentPosition
                val subVal = abs(xDown - xUp)
                val mobileProductName = Build.MANUFACTURER.lowercase()
                val found = Arrays.stream(mobileProductNameKeywords).anyMatch { t -> t == mobileProductName }
                val isClick = if (found && subVal < 5f) {
                    true
                } else !found && 0f == subVal

                //这里做误差处理，差值10以内，主要解决三星手机问题
                if (isClick && goodsList.size > position) {
                    val productInfo: GoodsEntity = goodsList[position]
                    jumpGoodsDetails(
                        spuCode = productInfo.spuCode,
                        sourceFrom = "通用馆首页",
                        isGift = 1 == productInfo.openSearch
                    )
                }
            }
            false
        }
    }

}