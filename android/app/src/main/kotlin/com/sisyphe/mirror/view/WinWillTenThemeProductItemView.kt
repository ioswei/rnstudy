package com.sisyphe.mirror.view

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Resources
import android.graphics.Rect
import android.os.Build
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.mirror.event.NetRecoveryEvent
import com.sisyphe.mirror.event.UnRegisterEvent
import com.sisyphe.mirror.recyclerGallery.GalleryLayoutManager
import com.sisyphe.mirror.recyclerGallery.GallerySnapHelper
import com.sisyphe.mirror.recyclerGallery.RecyclerGalleryAdapter
import com.sisyphe.mirror.recyclerGallery.RecyclerGalleryContentAdapter
import com.sisyphe.mirror.recyclerGallery.RecyclerViewDisabler
import com.sisyphe.mirror.recyclerGallery.TranslationCycleLayoutManager
import com.sisyphe.mirror.recyclerGallery.TranslationCycleSnapHelper
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillTenThemeItemXProductBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.util.Arrays
import javax.inject.Inject
import kotlin.math.abs
import kotlin.math.roundToInt

@AndroidEntryPoint
class WinWillTenThemeProductItemView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private var mStationCode = ""

    private var categoryCode = ""

    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = ""

    //特殊型号手机触摸事件按下和抬起误差过大，这里需要添加有问题的手机型号
    private val mobileProductNameKeywords = arrayOf("samsung")

    @Inject
    lateinit var viewModel: MirrorDetailViewModel
    private var mDataChangListener: DataChangListener? = null
    private val entities by lazy { mutableListOf<GoodsEntity>() }

    private var mainBinding: LibMirrorActivityWinWillTenThemeItemXProductBinding? = null
    private val mGalleryAdapter by lazy { RecyclerGalleryAdapter(context) }
    private val mContentAdapter by lazy { RecyclerGalleryContentAdapter(context) }

    private val mGalleryLayoutManager by lazy {
        GalleryLayoutManager(
            context,
            GalleryLayoutManager.HORIZONTAL
        )
    }
    private val mContentLayoutManager by lazy {
        TranslationCycleLayoutManager(
            context,
            TranslationCycleLayoutManager.HORIZONTAL
        )
    }

    private val gallerySnapHelper by lazy {
        GallerySnapHelper()
    }
    private val translationCycleSnapHelper by lazy {
        TranslationCycleSnapHelper()
    }

    private val scrollListeners = arrayOfNulls<RecyclerView.OnScrollListener>(2)


    init {
        mainBinding = LibMirrorActivityWinWillTenThemeItemXProductBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        initGallery()
        initContent()
    }

    /**
     * 初始化商品封面部分
     */
    private fun initGallery() {
        mGalleryLayoutManager.setItemSpace(12.roundPx())
        mGalleryLayoutManager.setSpace2Left(38.roundPx())
        mGalleryLayoutManager.infinite = true
        mGalleryLayoutManager.maxVisibleItemCount = 8
        mGalleryLayoutManager.setIsScaleMode(false)
        mainBinding?.libMirrorActivityWinWillTenThemeItemXGalleryRecyclerView.apply {
            this?.itemAnimator = null
            this?.layoutManager = mGalleryLayoutManager
            //去掉惯性
            gallerySnapHelper
                .attachToRecyclerView(this, true)
            this?.isNestedScrollingEnabled = false
            this?.adapter = mGalleryAdapter
        }

        mGalleryLayoutManager.setOnPageChangeListener(object :
            GalleryLayoutManager.OnPageChangeListener {
            var mDelta = 0
            override fun onPageSelected(position: Int) {
                val contentPosition = mContentLayoutManager.currentPosition
                if (contentPosition != position) {
                    mContentLayoutManager.smoothScrollToPosition(
                        mainBinding?.libMirrorActivityWinWillTenThemeItemXGalleryDescRecyclerView,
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
                    mainBinding?.libMirrorActivityWinWillTenThemeItemXGalleryDescRecyclerView?.smoothScrollBy(
                        dx,
                        0
                    )
                }
                mDelta = 0
            }

            override fun onPageScrollStateChanged(state: Int) {
            }

            override fun onPageScroll(delta: Int) {
                mDelta = delta
                if (abs(delta) < screenWidth / 4) {
                    mainBinding?.libMirrorActivityWinWillTenThemeItemXGalleryDescRecyclerView?.smoothScrollBy(
                        -delta,
                        0
                    )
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

                trojan.debug("dx:$dx dy:$dy percentage:$percentage scrollVal:$scrollVal screenWidth:$screenWidth")
                mainBinding?.libMirrorActivityWinWillTenThemeItemXGalleryDescRecyclerView?.scrollBy(scrollVal.roundToInt(), dy)
            }
        }
        scrollListeners[0] = scrollListener
        scrollListeners[0]?.let {
            mainBinding?.libMirrorActivityWinWillTenThemeItemXGalleryRecyclerView?.addOnScrollListener(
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
        mainBinding?.libMirrorActivityWinWillTenThemeItemXGalleryDescRecyclerView.apply {
            this?.itemAnimator = null
            this?.layoutManager = mContentLayoutManager
            //禁用手动滑动(如果使用上下同时滑动联动方式，请注释掉改行代码)
            this?.addOnItemTouchListener(RecyclerViewDisabler())
            //去掉惯性
            translationCycleSnapHelper.attachToRecyclerView(this, true)
            this?.layoutManager = mContentLayoutManager
            this?.isNestedScrollingEnabled = false
            this?.adapter = mContentAdapter
        }
    }

    /**
     * 单向联动（顶部商品封面覆盖底部内容控件，实现只滑动顶部封面控件即可实现封面与内容同步联动）点击与滑动事件分发处理（所有点击和跳转均在改出处理）
     */
    @SuppressLint("ClickableViewAccessibility")
    private fun dealTouchClickListener() {
        var xDown = 0f
        mainBinding?.libMirrorActivityWinWillTenThemeItemXGalleryRecyclerView?.setOnTouchListener { _, event ->
            if (event.action == MotionEvent.ACTION_DOWN) {
                xDown = event.x
            } else if (event.action == MotionEvent.ACTION_UP) {// 松开处理
                val xUp = event.x
                //val yUp = event.y
                val position = mContentLayoutManager.currentPosition
                val subVal = abs(xDown - xUp)
                val mobileProductName = Build.MANUFACTURER.lowercase()
                val found = Arrays.stream(mobileProductNameKeywords)
                    .anyMatch { t -> t == mobileProductName }
                val isClick = if (found && subVal < 5f) {
                    true
                } else !found && 0f == subVal

                //这里做误差处理，差值10以内，主要解决三星手机问题
                if (isClick && entities.size > position) {
                    val productInfo: GoodsEntity = entities[position]
                    val spuCode = productInfo.spuCode
                    if (isItemAddressArea(event)) {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.indoorMapShowActivity)
                            .withString(CommonConstant.BundleKey.STATION_CODE, mStationCode)
                            .withString(CommonConstant.BundleKey.SPU_CODE, productInfo.spuCode)
                            .navigation()
                    } else if (isItemDescArea(event)) {
                        jumpGoodsDetails(
                            spuCode = spuCode,
                            storeCode = mStationCode,
                            sourceFrom = this.sourceName,
                            isGift = 1 == productInfo.openSearch
                        )
                    }

                }
            }
            false
        }
    }

    /**
     * 是否item内容展示区
     */
    private fun isItemDescArea(event: MotionEvent): Boolean {
        val position = mContentLayoutManager.currentPosition
        val itemView = mContentLayoutManager.findViewByPosition(position)

        val clickX = event.rawX
        val clickY = event.rawY

        val itemDescRect = Rect()
        itemView?.getGlobalVisibleRect(itemDescRect)

        val xDescStart = itemDescRect.left.toFloat()
        val yDescStart = itemDescRect.top.toFloat()
        val xDescEnd = itemDescRect.right.toFloat()
        val yDescEnd = itemDescRect.bottom.toFloat()
        trojan.debug("xDescStart:$xDescStart clickX:$clickX xDescEnd:$xDescEnd       yDescStart:$yDescStart clickY:$clickY yDescEnd:$yDescEnd")
        return (clickX in xDescStart..xDescEnd) && (clickY in yDescStart..yDescEnd)
    }

    /**
     * 是否item地址区位展示区
     */
    private fun isItemAddressArea(event: MotionEvent): Boolean {
        val position = mContentLayoutManager.currentPosition
        val itemView = mContentLayoutManager.findViewByPosition(position)
        val addressView =
            itemView?.findViewById<View>(R.id.lib_mirror_win_will_ten_theme_gallery_recycler_view_desc_item_address)

        val clickX = event.rawX
        val clickY = event.rawY

        val addressRect = Rect()
        addressView?.getGlobalVisibleRect(addressRect)

        val xAddressStart = addressRect.left.toFloat()
        val yAddressStart = addressRect.top.toFloat()
        val xAddressEnd = addressRect.right.toFloat()
        val yAddressEnd = addressRect.bottom.toFloat()
        trojan.debug("xAddressStart:$xAddressStart clickX:$clickX xAddressEnd:$xAddressEnd       yAddressStart:$yAddressStart clickY:$clickY yAddressEnd:$yAddressEnd")
        return (clickX in xAddressStart..xAddressEnd) && (clickY in yAddressStart..yAddressEnd)
    }

    /**
     * 处理数据请求
     */
    fun dealRequest(stationCode: String, code: String) {
        if (stationCode == "") {
            return
        }
        mGalleryAdapter.categoryCode = code
        mGalleryAdapter.sourceName = sourceName
        mStationCode = stationCode
        mGalleryAdapter.storeCurrentCode = mStationCode
        categoryCode = code
        val request = MirrorProductRequest(
            type = 2,
            stationCode = stationCode,
            frontCategoryCode = code,
            pageSize = 30
        )

        if (request.stationCode.isNotEmpty()) {
            request.let { mRequest ->
                viewModel.doStoreProducts(mRequest).observeForever {
                    var products: MutableList<GoodsEntity> = mutableListOf()
                    if (it?.response != null && it.response?.data != null) {
                        products = it.response?.data?.records ?: mutableListOf()
                        mDataChangListener?.updateData(categoryCode, products)
                    }

                    setDatas(products)
                }
            }
        } else {
            trojan.debug("request stationCode is empty!")
        }
    }

    /**
     * 根据请求数据处理layoutmanager的可见数据和是否支持循环滚动
     */
    private fun dealLayoutManager(products: MutableList<GoodsEntity>) {
        val count = if (products.size > 4) {
            8
        } else if (products.size < 3) {
            3
        } else {
            products.size
        }
        if (count < 5) {
            mGalleryLayoutManager.infinite = false
            mContentLayoutManager.infinite = false
        } else {
            mGalleryLayoutManager.infinite = true
            mContentLayoutManager.infinite = true
        }
        mGalleryLayoutManager.maxVisibleItemCount = count
        mContentLayoutManager.maxVisibleItemCount = count
    }

    fun setDatas(productInfos: MutableList<GoodsEntity> = mutableListOf()) {
        entities.clear()
        productInfos.let { entities.addAll(it) }
        if (entities.size > 0) {
            this.visibility = View.VISIBLE
            dealLayoutManager(entities)
            mGalleryAdapter.setDatas(entities)
            mContentAdapter.setDatas(entities)
        } else {
            this.visibility = View.GONE
        }

        mainBinding?.libMirrorActivityWinWillTenThemeItemXGalleryRecyclerView?.post {
            mainBinding?.libMirrorActivityWinWillTenThemeItemXGalleryRecyclerView?.requestLayout()
            if (mGalleryAdapter.itemCount > 0) {
                mGalleryAdapter.notifyItemRangeChanged(0, 1)
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun refresh(event: Any) {
        when (event) {
            is NetRecoveryEvent -> {
                if (mGalleryAdapter.itemCount == 0) {
                    dealRequest(stationCode = mStationCode, code = categoryCode)
                }
            }

            is UnRegisterEvent -> {
                unRegister()
            }
        }
    }

    fun unRegister() {
        EventBus.getDefault().unregister(this)
    }

    /**
     * 解决数据复用问题
     */
    fun setDataChangListener(listener: DataChangListener) {
        mDataChangListener = listener
    }

    interface DataChangListener {
        fun updateData(_categoryCode: String, productInfos: MutableList<GoodsEntity>)
    }

}