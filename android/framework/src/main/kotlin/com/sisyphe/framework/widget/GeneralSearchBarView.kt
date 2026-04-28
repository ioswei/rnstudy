package com.sisyphe.framework.widget

import android.content.Context
import android.graphics.Color
import android.graphics.LightingColorFilter
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewTreeObserver.OnGlobalLayoutListener
import android.view.WindowManager
import android.widget.PopupWindow
import androidx.annotation.DrawableRes
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.FragmentActivity
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewGeneralBarBinding
import com.sisyphe.framework.databinding.LibFrameworkWindowMarketMoreBinding
import com.sisyphe.framework.trackLambda
import com.sisyphe.gaea.pojo.request.AllMessageCountRequest
import com.sisyphe.gaea.pojo.request.SearchShadingRequest
import com.sisyphe.scan.dialog.ScanISBNBottomSheetDialog
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 通用搜索栏
 */
@AndroidEntryPoint
class GeneralSearchBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), CoroutineScope by MainScope(), ViewModelAccessor by ViewModelInjector(context) {

    private var binding = LibFrameworkViewGeneralBarBinding.inflate(LayoutInflater.from(context), this, true)

    private var mPageType: PageType? = null

    private var mActivity: FragmentActivity? = null

    private val shadingList = mutableListOf<String>()

    private var isPreMenuClick = true

    private var mHeight = 0

    private val repeatRecord = mutableMapOf<String, Long>()

    init {
        viewTreeObserver.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                mHeight = height
                viewTreeObserver.removeGlobalOnLayoutListener(this)
            }
        })
    }

    override fun onVisibilityAggregated(isVisible: Boolean) {
        super.onVisibilityAggregated(isVisible)
        if (mPageType == null) {
            return
        }
        if (isVisible) {
            //防止快速请求，这样的请求是错误的
            val lastTimeMillis = repeatRecord[mPageType?.name ?: ""] ?: 0L
            val currentTimeMillis = System.currentTimeMillis()
            val diff = currentTimeMillis - lastTimeMillis
            if (diff < 500) {
                return
            }
            mPageType?.name?.let { repeatRecord.put(it, currentTimeMillis) }
            //首页和发现页显示消息信息
            if (mPageType == PageType.Home || mPageType == PageType.Find) {
                requestNotifyNum()
            } else if (mPageType == PageType.Child || mPageType == PageType.Culture || mPageType == PageType.Market) {
                requestShoppingCartCount()
            }

        }
    }

    /**
     * 获取搜索滚动数据
     */
    private fun requestMarqueeSearch() {
        val channel = when (mPageType) {
            PageType.Market -> {
                "1"
            }

            PageType.Child -> {
                "3"
            }

            PageType.Culture -> {
                "5"
            }

            PageType.Home, PageType.Find -> {
                "2"
            }

            else -> {
                ""
            }
        }
        if (mPageType == PageType.Home || mPageType == PageType.Find) {
            if (shadingList.isEmpty()) shadingList.add("搜索")
        } else if (mPageType == PageType.Culture) {
            if (shadingList.isEmpty()) shadingList.add("搜文创好物")
        } else if (mPageType == PageType.Child) {
            if (shadingList.isEmpty()) shadingList.add("搜少儿图书")
        } else {
            if (shadingList.isEmpty()) shadingList.add("搜书名/搜作者/搜分类")
        }
        binding.libFrameworkViewGeneralBarMarquee.startWithList(shadingList)
        launch(Dispatchers.IO) {
            delay(3000)
            withContext(Dispatchers.Main) {
                mActivity?.let { compatActivity ->
                    searchViewModel.getShadingByChannel(SearchShadingRequest(searchShadingChannel = channel))
                        .observe(compatActivity) { response ->
                            response.cacheResponse?.data.let { list ->
                                shadingList.clear()
                                list?.forEach { shading ->
                                    shadingList.add(shading.shadingKey)
                                }
                            }
                            binding.libFrameworkViewGeneralBarMarquee.startWithList(shadingList)
                        }
                }
            }
        }
    }

    /**
     * 获取购物车商品数量
     */
    private fun requestShoppingCartCount() {
        // 获取购物车数量，因为购物车数量需要在界面现实是刷新，所以写在这里
        binding.libFrameworkViewGeneralBarCarNum.visibility = GONE
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {
            mActivity?.let { compatActivity ->
                shoppingCartViewModel.getShoppingCartNumber().observe(compatActivity) { wrapResponse ->
                    val response = wrapResponse.response
                    if (null != response && response.data > 0) {
                        binding.libFrameworkViewGeneralBarCarNum.setBadgeText(response.data)
                        binding.libFrameworkViewGeneralBarCarNum.visibility = VISIBLE
                    } else {
                        binding.libFrameworkViewGeneralBarCarNum.visibility = GONE
                    }
                }
            }
        } else {
            binding.libFrameworkViewGeneralBarCarNum.visibility = GONE
        }
    }

    /**
     * 通知消息数量获取
     * */
    private fun requestMessageNum() {
        if (mActivity == null) {
            showMore(binding.libFrameworkViewGeneralBarMoreMenu, 0)
        } else {
            mActivity?.let { compatActivity ->
                if (LoginJumpUtils.isLoginJump(context, false)) {
                    messageViewmodel.getAllMessageCount(AllMessageCountRequest(arrayListOf(1, 2, 5, 7, 8, 9, 10))).observe(compatActivity) {
                        var messageNum = 0
                        if (it.response != null) {
                            messageNum = it.response?.data?.total ?: 0
                        }
                        showMore(binding.libFrameworkViewGeneralBarMoreMenu, messageNum)
                    }
                } else {
                    showMore(binding.libFrameworkViewGeneralBarMoreMenu, 0)
                }
            }
        }
    }

    private fun requestNotifyNum() {
        if (mActivity == null) {
            binding.libFrameworkViewGeneralBarMessageMark.visibility = INVISIBLE
        } else {
            mActivity?.let { compatActivity ->
                if (LoginJumpUtils.isLoginJump(context, false)) {
                    messageViewmodel.getAllMessageCount(AllMessageCountRequest(arrayListOf(1, 2, 5, 7, 8, 9, 10))).observe(compatActivity) {
                        var messageNum = 0
                        if (it.response != null) {
                            messageNum = it.response?.data?.total ?: 0
                        }

                        if (messageNum > 0) {
                            binding.libFrameworkViewGeneralBarMessageMark.setBadgeText(messageNum)
                            binding.libFrameworkViewGeneralBarMessageMark.visibility = VISIBLE
                        } else {
                            binding.libFrameworkViewGeneralBarMessageMark.visibility = INVISIBLE
                        }
                    }
                }
            }
        }
    }

    fun getSearchHeight(): Int {
        return mHeight
    }

    fun setSearchAlpha(alphaValue: Float) {
        binding.libFrameworkViewGeneralBarSearchBoxShadow.alpha = alphaValue
        binding.libFrameworkViewGeneralBarScan.alpha = alphaValue
    }

    /**
     * 暗色工具按钮
     */
    private fun setDarkBarTools() {
        setShopCartColor("#000000")
        setMoreMenuColor("#000000")
        setMessageColor("#000000")
        setCalendarColor("#000000")
        setCollectColor("#000000")
    }

    /**
     * 亮色工具按钮
     */
    private fun setLightBarTools() {
        setShopCartColor("#FFFFFF")
        setMoreMenuColor("#FFFFFF")
        setMessageColor("#FFFFFF")
        setCalendarColor("#FFFFFF")
        setCollectColor("#FFFFFF")
    }

    /**
     * 显示搜索栏工具按钮
     */
    private fun showBarTools(pageType: PageType) {
        binding.libFrameworkViewGeneralBarSearchModelCarBar.visibility = GONE
        binding.libFrameworkViewGeneralBarMoreMenu.visibility = GONE
        binding.libFrameworkViewGeneralBarCalendarBar.visibility = GONE
        binding.libFrameworkViewGeneralBarCollect.visibility = GONE
        binding.libFrameworkViewGeneralBarMessageBar.visibility = GONE

        when (pageType) {
            PageType.Home -> {
                binding.libFrameworkViewGeneralBarCalendarBar.visibility = VISIBLE
                binding.libFrameworkViewGeneralBarMessageBar.visibility = VISIBLE

                binding.libFrameworkViewGeneralBarSearchIcon.colorFilter = LightingColorFilter(Color.parseColor("#FFFFFF"), Color.parseColor("#66000000"))
                binding.libFrameworkViewGeneralBarMarquee.setTextColor(Color.parseColor("#66000000"))
                binding.libFrameworkViewGeneralBarScan.colorFilter = LightingColorFilter(Color.parseColor("#FFFFFF"), Color.parseColor("#CC000000"))
                setCalendarColor("#000000")
                setMessageColor("#000000")
            }

            PageType.Find -> {
                binding.libFrameworkViewGeneralBarCollect.visibility = VISIBLE
                binding.libFrameworkViewGeneralBarMessageBar.visibility = VISIBLE
                setDarkBarTools()
            }

            PageType.Market -> {
                binding.libFrameworkViewGeneralBarSearchModelCarBar.visibility = GONE
                binding.libFrameworkViewGeneralBarMoreMenu.visibility = VISIBLE
            }

            PageType.Child -> {
                binding.libFrameworkViewGeneralBarSearchModelCarBar.visibility = VISIBLE
                setShopCartColor("#000000")
            }

            PageType.Culture -> {
                binding.libFrameworkViewGeneralBarSearchModelCarBar.visibility = VISIBLE
                setShopCartColor("#000000")
            }
        }
    }

    /**
     * 是否显示阅历小红点通知
     */
    fun showCalendarNotify(isShow: Boolean) {
        if (isShow) {
            binding.libFrameworkViewGeneralBarCalendarPoint.visibility = VISIBLE
        } else {
            binding.libFrameworkViewGeneralBarCalendarPoint.visibility = INVISIBLE
        }
    }

    /**
     * 设置购物车隐藏显示
     */
    fun setShopCartVisibility(visibility: Int) {
        binding.libFrameworkViewGeneralBarSearchModelCarBar.visibility = visibility
    }

    /**
     * 设置页面跳转等
     * @param pageType: Home,Market,Child,Culture,Find,
     * @param isPreClick: 是否使用控件提供的默认点击跳转事件，默认true
     * @param isShowExtButton: 是否显示扩展按钮，如：购物车、收藏、菜单、消息、阅读等，默认true会根据pageTpye显示
     * @param block:如果使用默认跳转事件，该监听失效
     */
    fun setSearchBar(
        pageType: PageType,
        activity: FragmentActivity? = null,
        isPreClick: Boolean,
        isShowExtButton: Boolean? = true,
        block: ((type: ClickType) -> Unit?)? = null
    ) {
        mPageType = pageType
        mActivity = activity

        dealStatistics()

        showBarTools(pageType)
        //请求搜索词
        requestMarqueeSearch()

        if (isShowExtButton == true) {
            setShowExtButton(VISIBLE)
        } else {
            setShowExtButton(GONE)
        }

        // 扫一扫入口
        binding.libFrameworkViewGeneralBarScan.setRepeatClickListener {
            if (binding.libFrameworkViewGeneralBarScan.alpha < 0.5f) {
                return@setRepeatClickListener
            }
            mActivity?.supportFragmentManager?.let { fragmentManager ->
                ScanISBNBottomSheetDialog().showNow(
                    fragmentManager,
                    "ScanISBNBottomSheetDialog"
                )
            }
            dealScanClickStatistics()
        }
        binding.libFrameworkViewGeneralBarSearchModelCarBar.setRepeatClickListener {
            if (isPreClick && (pageType == PageType.Market || pageType == PageType.Child || pageType == PageType.Culture)) {
                ARouter.getInstance()
                    .build(Router.ActivityScope.shoppingCart)
                    .navigation()
            } else if (!isPreClick) {
                block?.invoke(ClickType.ShopCart)
            }
            dealShoppingCartClickStatistics()
        }

        binding.libFrameworkViewGeneralBarMarquee.setOnItemClickListener { position, _ ->
            if (binding.libFrameworkViewGeneralBarSearchBoxShadow.alpha < 0.5f) {
                return@setOnItemClickListener
            }
            val fromValue = when (pageType) {
                PageType.Home -> {
                    "首页"
                }

                PageType.Find -> {
                    "发现页"
                }

                PageType.Market -> {
                    "商城页"
                }

                PageType.Child -> {
                    "少儿馆页"
                }

                PageType.Culture -> {
                    "文创馆页"
                }
            }

            val shadingVal = if (shadingList.size > position) {
                shadingList[position]
            } else {
                "搜索"
            }

            when (mPageType) {
                PageType.Child -> {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.searchChildrenActivity)
                        .withString(
                            CommonConstant.BundleKey.SEARCH_SHADING, shadingVal
                        )
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, fromValue)
                        .navigation()
                }

                PageType.Culture -> {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.searchChildrenActivity)
                        .withString(CommonConstant.BundleKey.SEARCH_SHADING, shadingVal)
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, fromValue)
                        .withString(
                            CommonConstant.BundleKey.SOURCE_FROM_ROUTER,
                            Router.FragmentScope.marketCulturalFragment
                        )
                        .navigation()
                }

                else -> {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.searchNewActivity)
                        .withString(
                            CommonConstant.BundleKey.SEARCH_SHADING, shadingVal
                        )
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, fromValue)
                        .navigation()
                }
            }
            dealSearchClickStatistics()
        }

        binding.libFrameworkViewGeneralBarMoreMenu.setRepeatClickListener {
            if (isPreClick && isPreMenuClick && pageType == PageType.Market) {
                // 弹窗菜单窗口
                requestMessageNum()
            } else if (!isPreClick) {
                block?.invoke(ClickType.Menu)
            }
            dealMenuClickStatistics()
        }

        binding.libFrameworkViewGeneralBarCollect.setRepeatClickListener {
            if (isPreClick && pageType == PageType.Find) {
                // 跳转我的收藏
                ARouter.getInstance()
                    .build(Router.ActivityScope.myFavoritesList)
                    .withString(CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE, Cache.userInfo?.userCode)
                    .withInt(CommonConstant.BundleKey.SET_CURRENT_ITEM_INDEX, 0)
                    .navigation()
            } else if (!isPreClick) {
                block?.invoke(ClickType.Collect)
            }
        }

        binding.libFrameworkViewGeneralBarMessageBar.setRepeatClickListener {
            if (isPreClick && (pageType == PageType.Home || pageType == PageType.Market || pageType == PageType.Find)) {
                //跳转消息页
                ARouter.getInstance().build(Router.ActivityScope.messageNotify).navigation()
            } else if (!isPreClick) {
                block?.invoke(ClickType.Message)
            }
            dealNotifyClickStatistics()
        }

        binding.libFrameworkViewGeneralBarCalendarBar.setRepeatClickListener {
            if (isPreClick && (pageType == PageType.Home || pageType == PageType.Find)) {
                //跳转阅历页
                ARouter.getInstance().build(Router.ActivityScope.calendarActivity)
                    .navigation()
            } else if (!isPreClick) {
                block?.invoke(ClickType.Calendar)
            }
            binding.libFrameworkViewGeneralBarCalendarPoint.visibility = INVISIBLE
            dealCalendarClickStatistics()
        }
    }

    /**
     * 菜单页面点击事件
     */
    fun setMenuOnClickListener(block: () -> Unit) {
        isPreMenuClick = false
        binding.libFrameworkViewGeneralBarMoreMenu.setRepeatClickListener {
            block.invoke()
            dealMenuClickStatistics()
        }
    }


    /**
     * 显示更多弹框
     */
    private var popupWindow: PopupWindow? = null
    private var dismissTimeMillis = 0L
    private var windowBinding: LibFrameworkWindowMarketMoreBinding? = null

    private fun showMore(clickView: View, messageNum: Int) {
        if (System.currentTimeMillis() - dismissTimeMillis < 500) {
            return
        }
        if (popupWindow == null) {
            popupWindow = PopupWindow(this)
            popupWindow?.setOnDismissListener {
                isBackground(false)
                dismissTimeMillis = System.currentTimeMillis()
            }
            windowBinding = LibFrameworkWindowMarketMoreBinding.inflate(LayoutInflater.from(context), null, false)
            windowBinding?.libFrameworkWindowMarketMoreOrder?.setRepeatClickListener {
                //我的订单
                if (LoginJumpUtils.isLoginJump(context, true)) {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.orderListActivity)
                        .withInt(CommonConstant.BundleKey.POSITION, 0)
                        .navigation()
                }
                popupWindow?.dismiss()
            }
            windowBinding?.libFrameworkWindowMarketMoreCoupon?.setRepeatClickListener {
                //优惠券
                ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                    .withString(CommonConstant.BundleKey.MEMBERCODE, Cache.userInfo?.userCode)
                    .navigation()
                popupWindow?.dismiss()
            }
            windowBinding?.libFrameworkWindowMarketMoreHistory?.setRepeatClickListener {
                //浏览历史
                if (LoginJumpUtils.isLoginJump(context, true)) {
                    ARouter.getInstance().build(Router.ActivityScope.myFootprintActivity).navigation()
                }
                popupWindow?.dismiss()
            }
            windowBinding?.libFrameworkWindowMarketMoreMessage?.setRepeatClickListener {
                //通知消息
                ARouter.getInstance().build(Router.ActivityScope.messageNotify).navigation()
                popupWindow?.dismiss()
            }
            val drawable = ResourcesCompat.getDrawable(resources, android.R.color.transparent, null)
            popupWindow?.apply {
                setBackgroundDrawable(drawable)
                contentView = windowBinding?.root
                isOutsideTouchable = true
                isFocusable = true

                val w = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                val h = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                windowBinding?.root?.measure(w, h)
                animationStyle = R.style.lib_framework_theme_popup_scale_animation
            }
        }

        windowBinding?.libFrameworkWindowMarketMoreMessageNum?.visibility = if (messageNum > 0) {
            VISIBLE
        } else {
            INVISIBLE
        }
        popupWindow?.showAsDropDown(clickView, 0, 0)
        isBackground(true)
    }

    /**
     * 设置背景是否启用蒙层
     */
    private fun isBackground(isShow: Boolean) {
        val lp = mActivity?.window?.attributes
        if (isShow) {
            lp?.alpha = 0.8f
        } else {
            lp?.alpha = 1f
        }
        mActivity?.window?.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        mActivity?.window?.attributes = lp
    }

    /**
     * 设置搜索编辑框背景
     */
    fun setSearchEditorBackgroundResource(rid: Int) {
        binding.libFrameworkViewGeneralBarSearchEditorBackground.setBackgroundResource(rid)
    }

    /**
     * 设置购物车图标颜色值
     */
    private fun setShopCartColor(colorValue: String) {
        binding.libFrameworkViewGeneralBarSearchModelCar.setColorFilter(Color.parseColor(colorValue))
    }

    /**
     * 设置更多菜单图标颜色值
     */
    private fun setMoreMenuColor(colorValue: String) {
        binding.libFrameworkViewGeneralBarMoreMenu.setColorFilter(Color.parseColor(colorValue))
    }

    /**
     * 设置更多菜单图标颜色值
     */
    fun setMoreMenuIcon(@DrawableRes drawableRes: Int) {
        binding.libFrameworkViewGeneralBarMoreMenu.setImageResource(drawableRes)
    }

    /**
     * 设置更多按钮图片
     */
    fun setMessageColor(colorValue: String) {
        binding.libFrameworkViewGeneralBarMessage.setColorFilter(Color.parseColor(colorValue))
    }

    /**
     * 设置消息数量
     */
    fun setMessageCount(messageCount: Int) {
        if (0 < messageCount) {
            binding.libFrameworkViewGeneralBarMessageMark.setBadgeText(messageCount)
            binding.libFrameworkViewGeneralBarMessageBar.visibility = View.VISIBLE
            binding.libFrameworkViewGeneralBarMessageMark.visibility = View.VISIBLE
        } else {
            binding.libFrameworkViewGeneralBarMessageBar.visibility = View.GONE
            binding.libFrameworkViewGeneralBarMessageMark.visibility = View.GONE
        }
    }

    /**
     * 设置阅历图标颜色值
     */
    private fun setCalendarColor(colorValue: String) {
        binding.libFrameworkViewGeneralBarCalendar.setColorFilter(Color.parseColor(colorValue))
    }

    /**
     * 设置收藏图标颜色值
     */
    fun setCollectColor(colorValue: String) {
        binding.libFrameworkViewGeneralBarCollect.setColorFilter(Color.parseColor(colorValue))
    }

    /**
     * 是否显示扩展按钮,如：购物车、收藏、菜单、消息、阅读等，默认true会根据pageTpye显示
     */
    private fun setShowExtButton(visibility: Int) {
        binding.libFrameworkViewGeneralBarSearchModelBtnContainer.visibility = visibility
    }

    /**
     * 处理曝光统计
     */
    private fun dealStatistics() {
        val sourceName = when (mPageType) {
            PageType.Home -> {
                "首页"
            }

            PageType.Find -> {
                "发现页"
            }

            PageType.Market -> {
                "商城页"
            }

            PageType.Culture -> {
                "文创馆页"
            }

            PageType.Child -> {
                "少儿馆页"
            }

            else -> {
                ""
            }
        }
        //埋点处理
        trackLambda("SearchPageView") {
            buildJsonObject {
                put("SourcePage", sourceName)
            }
        }
    }

    /**
     * 处理搜索点击统计
     */
    private fun dealSearchClickStatistics() {
        val eventName = when (mPageType) {
            PageType.Home -> {
                "MainPageSearchBoxClick"
            }

            PageType.Find -> {
                "DiscoverPageSearchBoxClick"
            }

            PageType.Market -> {
                "OnlineStorePageSearchBoxClick"
            }

            PageType.Culture -> {
                "CCStorePageSearchBoxClick"
            }

            PageType.Child -> {
                "KidsStorePageSearchBoxClick"
            }

            else -> {
                ""
            }
        }
        //埋点处理
        trackLambda(eventName)
    }

    /**
     * 处理扫码点击统计
     */
    private fun dealScanClickStatistics() {
        val eventName = when (mPageType) {
            PageType.Home -> {
                "MainPageSearchBoxScanButtonClick"
            }

            PageType.Find -> {
                "DiscoverPageSearchBoxScanButtonClick"
            }

            PageType.Market -> {
                "OnlineStorePageSearchBoxScanButtonClick"
            }

            PageType.Culture -> {
                "CCStorePageSearchBoxScanButtonClick"
            }

            PageType.Child -> {
                "KidsStorePageSearchBoxScanButtonClick"
            }

            else -> {
                ""
            }
        }
        //埋点处理
        trackLambda(eventName)
    }

    /**
     * 处理购物车点击统计
     */
    private fun dealShoppingCartClickStatistics() {
        val eventName = when (mPageType) {
            PageType.Home -> {
                ""
            }

            PageType.Find -> {
                ""
            }

            PageType.Market -> {
                "OnlineStorePageCartButtonClick"
            }

            PageType.Culture -> {
                ""
            }

            PageType.Child -> {
                ""
            }

            else -> {
                ""
            }
        }
        //埋点处理
        trackLambda(eventName)
    }

    /**
     * 更多菜单点击统计
     */
    private fun dealMenuClickStatistics() {
        val eventName = when (mPageType) {
            PageType.Home -> {
                ""
            }

            PageType.Find -> {
                ""
            }

            PageType.Market -> {
                "OnlineStorePageMoreButtonClick"
            }

            PageType.Culture -> {
                ""
            }

            PageType.Child -> {
                ""
            }

            else -> {
                ""
            }
        }
        //埋点处理
        trackLambda(eventName)
    }

    /**
     * 处理通知点击统计
     */
    private fun dealNotifyClickStatistics() {
        val eventName = when (mPageType) {
            PageType.Home -> {
                "MainPageNoticeButtonClick"
            }

            PageType.Find -> {
                ""
            }

            PageType.Market -> {
                ""
            }

            PageType.Culture -> {
                ""
            }

            PageType.Child -> {
                ""
            }

            else -> {
                ""
            }
        }
        //埋点处理
        trackLambda(eventName)
    }

    /**
     * 处理阅历点击统计
     */
    private fun dealCalendarClickStatistics() {
        val eventName = when (mPageType) {
            PageType.Home -> {
                "MainPageCalendarButtonClick"
            }

            PageType.Find -> {
                ""
            }

            PageType.Market -> {
                ""
            }

            PageType.Culture -> {
                ""
            }

            PageType.Child -> {
                ""
            }

            else -> {
                ""
            }
        }
        //埋点处理
        trackLambda(eventName)
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        cancel()
    }

    /**
     * 当前控件支持：首页、商城、少儿馆、文创馆、发现等页面顶部搜索栏，后续需要，请自行扩展
     */
    enum class PageType {
        Home,
        Market,
        Child,
        Culture,
        Find,
    }

    enum class ClickType {
        Calendar,
        Message,
        Collect,
        ShopCart,
        Menu,
    }

}