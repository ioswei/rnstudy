package com.sisyphe.user.activity.integral

import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.PopupWindow
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.SimpleItemAnimator
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.ReadViewModel
import com.gaea.viewModel.UserViewModel
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.scwang.smart.refresh.layout.listener.OnRefreshLoadMoreListener
import com.sisyphe.framework.Cache
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.manager.YearJudgmentManage
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.pojo.response.IntegralCategoryResponse
import com.sisyphe.gaea.pojo.response.IntegralStatisticsResponse
import com.sisyphe.gaea.pojo.response.LuckyDrawActivityResponse
import com.sisyphe.gaea.pojo.user.bean.IntegralConversionEntity
import com.sisyphe.gaea.pojo.user.bean.IntegralProductInfoEntity
import com.sisyphe.gaea.pojo.user.request.UserIntegralProductRequest
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityPersonalIntegralBinding
import com.sisyphe.mobile.databinding.LibUserPopwindowPersonalIntegralScreenSortBinding
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getIntegralRule
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.user.activity.integral.adapter.PersonalIntegralAdapter
import com.sisyphe.user.activity.integral.adapter.PersonalIntegralAdapter.OnIntegralChangeHideListener
import com.sisyphe.user.activity.integral.bean.IntegralActionBean
import com.sisyphe.user.activity.integral.bean.IntegralProductBean
import com.sisyphe.user.activity.integral.bean.IntegralValBean
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * 我的（用户个人/会员）积分
 */
@Route(path = Router.ActivityScope.vipIntegral, name = "我的积分")
@AndroidEntryPoint
class PersonalIntegralActivity : AppCompatActivity() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private lateinit var mainBinding: LibUserActivityPersonalIntegralBinding

    @Inject
    lateinit var mAdapter: PersonalIntegralAdapter

    private val userViewModel: UserViewModel by viewModels()

    private val readViewModel: ReadViewModel by viewModels()

    @Inject
    lateinit var customUserViewModel: com.sisyphe.framework.viewModel.UserViewModel

    /**
     * 当前请求数据请求页码
     */
    private var currentRequestPageNum = 1

    /**
     * 当前请求数据响应页码
     */
    private var currentResultPageNum = 1

    private var currentProductRequest = UserIntegralProductRequest(
        integralShopCategoryIds = null,
        orderBy = PersonalIntegralAdapter.ScreenSort.Normal.params,
        pageNum = currentRequestPageNum,
        pageSize = 20
    )

    private var skeleton: ViewSkeletonScreen? = null

    private var currentIntegralValBean: IntegralValBean? = null

    private var initFinished = false


    private var mScrollY = 0f
    private var allowScrollHeight = 500f

    //筛选排序弹窗
    private var mPopupWindow: PopupWindow? = null
    private var mWindowBinding: LibUserPopwindowPersonalIntegralScreenSortBinding? = null

    private var mScreenSort: PersonalIntegralAdapter.ScreenSort = PersonalIntegralAdapter.ScreenSort.Normal
    private var mJustStock: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityPersonalIntegralBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()
        ARouter.getInstance().inject(this)

        skeleton = SkeletonUtil.show(
            mainBinding.libUserPersonalIntegralSmartRefresh,
            R.layout.lib_skeleton_activity_personal_integral
        )

        initTitle()
        initRecyclerView()

        currentRequestPageNum = 1
        currentResultPageNum = 1
        requestRefresh()

        initFailed()
        onFailed(FailedView.FAILED_DEFAULT)

        mainBinding.libUserPersonalIntegralTitle.layoutParams =
            (mainBinding.libUserPersonalIntegralTitle.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }

        mAdapter.setOnSignInClick {
            LoginJumpUtils.isLoginJump(this) {
                if (YearJudgmentManage.isNewYear) {
                    readViewModel.unlockDragonWordAchievement().observe(this) { response ->
                        when (response) {
                            is RemoteWrapResponse.Error -> {}
                            is RemoteWrapResponse.Success -> {
                                val localLitUp = response.response?.data?.litUp ?: false
                                ARouter.getInstance()
                                    .build(Router.ActivityScope.CALENDAR_ACHIEVEMENT_ACTIVITY)
                                    .withBoolean(
                                        CommonConstant.BundleKey.IS_LIT_UP,
                                        localLitUp
                                    )
                                    .navigation()
                            }
                        }
                    }
                } else {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.calendarDragonWordAchievementActivity)
                        .navigation()
                }
            }
        }
    }

    /**
     * 处理积分页面数据更新的问题
     */
    override fun onPostResume() {
        super.onPostResume()
        if (initFinished) {
            if (isFirstPositionItem()) {
                trojan.debug("当前页面列表处于顶部")
                requestIntegralStatistics(isInit = false, isIntegralUpdate = true)
            } else {
                trojan.debug("当前页面列表处于非顶部")
                requestIntegralStatistics()
            }
        }

        //初始化完成，用于处理第一次不执行上述代码
        if (!initFinished) {
            initFinished = true
        }
    }

    private fun initTitle() {
        mainBinding.libUserPersonalIntegralTitle.apply {
            setTitleLeft(1)
            setStateBarVisible(View.GONE)
            setBgColor(Color.parseColor("#00000000"))
            setTitleContent(
                contentStr = "我的积分",
                contentColor = Color.parseColor("#FFFFFF"),
                fontSize = 18f
            )
            setTitleRightStr(
                content = "规则说明",
                textColor = Color.parseColor("#FFFFFF"),
                fontSize = 14f
            )
            setClickBlock {
                when (it) {
                    NormalTitleView.CLICK_LEFT -> finish()
                    NormalTitleView.CLICK_RIGHT -> {
                        ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                            .withString(CommonConstant.BundleKey.TITLE, "积分规则说明")
                            .withString(CommonConstant.BundleKey.TURN_URL, getIntegralRule())
                            .navigation()
                    }
                }
            }

            this.measure(View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED), View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED))
            val titleStatusHeight: Int = statusBarHeight() + this.measuredHeight

            mAdapter.setPageTitleStatusHeight(titleStatusHeight)
        }
    }

    private fun initRecyclerView() {
        mainBinding.libUserPersonalIntegralSmartRefresh.setEnableHeaderTranslationContent(false)
        //val layoutManager = GridLayoutManager(this, 2)
        val layoutManager = StaggeredGridLayoutManager(2, StaggeredGridLayoutManager.VERTICAL)
        layoutManager.gapStrategy = StaggeredGridLayoutManager.GAP_HANDLING_NONE
        mainBinding.libUserPersonalIntegralRecyclerView.layoutManager = layoutManager
        (mainBinding.libUserPersonalIntegralRecyclerView.itemAnimator as SimpleItemAnimator).supportsChangeAnimations =
            false

        mainBinding.libUserPersonalIntegralRecyclerView.addItemDecoration(object :
            RecyclerView.ItemDecoration() {
            override fun getItemOffsets(
                outRect: Rect,
                view: View,
                parent: RecyclerView,
                state: RecyclerView.State
            ) {
                val position = parent.getChildAdapterPosition(view)
                val itemCount = state.itemCount


                if (mAdapter.getItemViewType(parent.getChildAdapterPosition(view)) == PersonalIntegralAdapter.TYPE_INTEGRAL_PRODUCT) {
                    val layoutParams = view.layoutParams as StaggeredGridLayoutManager.LayoutParams
                    val spanIndex: Int = layoutParams.spanIndex
                    val divider = 12.roundPx()
                    val interval = 2.roundPx()
                    outRect.top = 4.roundPx()

                    if (position == itemCount - 1) {
                        outRect.bottom = 32.roundPx()
                    }

                    if (spanIndex == 0) {
                        outRect.left = divider
                        outRect.right = interval
                    } else {
                        outRect.right = divider
                        outRect.left = interval
                    }
                }
            }

        })
        mainBinding.libUserPersonalIntegralRecyclerView.adapter = mAdapter

        mainBinding.libUserPersonalIntegralRecyclerView.addOnScrollListener(object :
            RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                super.onScrollStateChanged(recyclerView, newState)
                if (mainBinding.libUserPersonalIntegralRecyclerView.scrollState == RecyclerView.SCROLL_STATE_IDLE) {
                    if (isFirstPositionItem() && currentIntegralValBean != null) {
                        mAdapter.updateIntegralItem(currentIntegralValBean, true)
                    }
                }
            }

            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                mScrollY += dy.toFloat()
                val percent = mScrollY / allowScrollHeight
                val variation = if (percent < 0) {
                    0f
                } else if (percent > 1) {
                    1f
                } else {
                    percent
                }
                mainBinding.libUserPersonalIntegralTitleCeiling.alpha = variation
                val colorType = if (variation > 0.8f) {
                    0
                } else {
                    1
                }
                mainBinding.libUserPersonalIntegralTitle.apply {
                    val colorVal = if (colorType == 0) {
                        this@PersonalIntegralActivity.statusBarLightModeFullScreen()
                        setTitleLeft(0)
                        "#000000"
                    } else {
                        this@PersonalIntegralActivity.statusBarDarkModeFullScreen()
                        setTitleLeft(1)
                        "#FFFFFF"
                    }

                    setTitleContent(
                        contentStr = "我的积分",
                        contentColor = Color.parseColor(colorVal),
                        fontSize = 18f
                    )
                    setTitleRightStr(
                        content = "规则说明",
                        textColor = Color.parseColor(colorVal),
                        fontSize = 14f
                    )
                }
            }
        })

        mainBinding.libUserPersonalIntegralSmartRefresh.setOnRefreshLoadMoreListener(object :
            OnRefreshLoadMoreListener {
            override fun onRefresh(refreshLayout: RefreshLayout) {
                requestAllIntegral()
                currentResultPageNum = 1
                updateScreenSort(
                    categoryIds = currentProductRequest.integralShopCategoryIds,
                    screenSort = mScreenSort,
                    isSwitchSort = false,
                    isRefresh = true
                )
            }

            override fun onLoadMore(refreshLayout: RefreshLayout) {
                requestIntegralProducts(categoryIds = currentProductRequest.integralShopCategoryIds)
            }

        })

        mAdapter.setScreenSortClickListener(object :
            PersonalIntegralAdapter.ScreenSortClickListener {
            override fun onCategorySwitch(
                entity: IntegralCategoryResponse.DataBean,
                position: Int
            ) {
                // 积分兑换分类切换请求,需要添加分类参数
                val categoryIds: MutableList<String> = mutableListOf()
                if (entity.id.isNotEmpty()) {
                    categoryIds.add(entity.id)
                } else {
                    categoryIds.clear()
                }
                updateScreenSort(
                    categoryIds = categoryIds,
                    screenSort = mScreenSort,
                    isSwitchSort = true,
                    isRefresh = false
                )
            }

            override fun onScreenSort(view: View, position: Int) {
                // 积分兑换商品排序
                showScreenMenuPopWindow(view, position)
            }

            override fun onJustStock(isJustStock: Boolean) {
                mJustStock = isJustStock
                updateScreenSort(
                    categoryIds = currentProductRequest.integralShopCategoryIds,
                    screenSort = mScreenSort,
                    isRefresh = true
                )
            }
        })
        mAdapter.setOnHideListener(object : OnIntegralChangeHideListener {
            override fun onHide() {
                requestAllIntegral()
            }
        })
    }

    /**
     * 是否第一条item可见
     */
    private fun isFirstPositionItem(): Boolean {
        val layoutManager =
            mainBinding.libUserPersonalIntegralRecyclerView.layoutManager as StaggeredGridLayoutManager
        val positions = IntArray(layoutManager.spanCount)
        layoutManager.findFirstVisibleItemPositions(positions)

        val index = positions[0]
        trojan.debug("$index")
        return index == 0
    }

    /**
     * 检查24h内是否显示过积分即将过期提示
     */
    private fun expireNotify(willDueAmount: Double) {
        //处理即将过期提示时间
        val millisUid =
            Poseidon.getString(CommonConstant.SpKey.INTEGRAL_EXPIRE_TIME, "0" + ",")
        val millisUidArr = millisUid.split(",")
        var lastNotifyTime: Long = 0
        var uid = ""
        if (millisUidArr.size == 1) {
            lastNotifyTime = millisUidArr[0].toLong()
        } else if (millisUidArr.size > 1) {
            lastNotifyTime = millisUidArr[0].toLong()
            uid = millisUidArr[1]
        }
        //24小时内不能提示
        val dateMillis = 60 * 60 * 60 * 24
        val currentMillis = System.currentTimeMillis()
        val isOnlyShow2Date = (lastNotifyTime == 0L || currentMillis - lastNotifyTime > dateMillis)
        if (uid != Cache.userInfo?.userCode) {
            if (willDueAmount > 0) {
                Poseidon.putBoolean(CommonConstant.SpKey.INTEGRAL_EXPIRE_NOTIFY_SHOW, true)
            } else {
                Poseidon.putBoolean(CommonConstant.SpKey.INTEGRAL_EXPIRE_NOTIFY_SHOW, false)
            }
        } else {
            if (willDueAmount > 0 && isOnlyShow2Date) {
                Poseidon.putBoolean(CommonConstant.SpKey.INTEGRAL_EXPIRE_NOTIFY_SHOW, true)
            } else {
                Poseidon.putBoolean(CommonConstant.SpKey.INTEGRAL_EXPIRE_NOTIFY_SHOW, false)
            }
        }
    }

    /**
     * 积分统计请求
     * @param isInit 是否初始化完成
     * @param isIntegralUpdate 是否需要添加数据更通知Adapter刷新item
     */
    private fun requestIntegralStatistics(
        isInit: Boolean = false,
        isIntegralUpdate: Boolean = false
    ) {
        userViewModel.getUserIntegralStatistics().observe(this) {
            val integralInfo = it.response?.data
            mAdapter.setMyIntegralNum(integralInfo?.validAmount ?: 0.0)
            currentIntegralValBean =
                integralInfo?.let { integralInfoBean -> convertIntegralNum(integralInfo = integralInfoBean) }
            expireNotify(integralInfo?.willDueAmount ?: 0.0)
            //置换方式更新
            if (isInit) {
                mAdapter.updateIntegralItem(integralVal = currentIntegralValBean, isIntegralUpdate)
                skeleton?.hide()
                skeleton = null
            } else if (isIntegralUpdate) {
                mAdapter.updateIntegralItem(integralVal = currentIntegralValBean, isIntegralUpdate)
            }
        }
    }

    /**
     * 积分兑换商品
     */
    private fun requestIntegralProducts(
        categoryIds: MutableList<String>? = null,
        screenSort: PersonalIntegralAdapter.ScreenSort? = null,
        isSwitchSort: Boolean = false,
        isRefresh: Boolean = false
    ) {
        // 积分兑换商品筛选
        //请求分页数据，所以排除第一页请求
//        if (currentRequestPageNum <= 1 && !isSwitchSort && !isRefresh) {
//            mainBinding.libUserPersonalIntegralSmartRefresh.finishLoadMore()
//            return
//        }
        userViewModel.queryIntegralProduct(
            currentProductRequest.apply {
                integralShopCategoryIds = categoryIds
                if (isSwitchSort || isRefresh) {
                    currentRequestPageNum = 1
                }
                if (isSwitchSort && screenSort != null) {
                    //重置排序参数和分页参数
                    this.orderBy = screenSort.params
                }
                this.pageNum = currentRequestPageNum
                this.queryStockType = if (mJustStock) "IN_STOCK" else "ALL"
            }
        ).observe(this) {
            val response = it.response
            if (null != response) {
                currentResultPageNum = response.data?.current ?: currentRequestPageNum
                //正常加载数据
                val productBeans = response.data?.records
                val integralProducts =
                    productBeans?.let { products -> convertIntegralProducts(products) }
                if (isSwitchSort || isRefresh) {
                    mAdapter.update2SwitchSort(integralProducts)
                } else {
                    mAdapter.addItemProduct(integralProducts)
                }
                onFailed(FailedView.FAILED_NORMAL)
            } else {
                //加载失败
                if (mAdapter.getProducts().size == 0) {
                    toast("加载失败...")
                }
            }

            //加载完成，结束加载动画
            mainBinding.libUserPersonalIntegralSmartRefresh.finishRefresh()
            mainBinding.libUserPersonalIntegralSmartRefresh.finishLoadMore()

            dealLoadPageNum(response?.data)
        }
    }

    private fun syncRequest() {
        val integralStatisticsBean = lifecycleScope.async {
            //积分统计
            with(userViewModel.getUserIntegralStatisticsWithoutSchedule()) {
                when (response) {
                    null -> {
                        null
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }

        val integralActivityBean = lifecycleScope.async {
            //积分活动
            with(userViewModel.luckyDrawActivityWithoutSchedule()) {
                when (response) {
                    null -> {
                        null
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }
        val integralProductBean = lifecycleScope.async {
            //积分兑换商品
            with(
                userViewModel.queryIntegralProductWithoutSchedule(
                    currentProductRequest.apply {
                        this.pageNum = currentRequestPageNum
                    }
                )
            ) {
                when {
                    response == null -> {
                        null
                    }

                    response?.data == null -> {
                        null
                    }

                    else -> {
                        response?.data
                    }
                }
            }
        }
        lifecycleScope.launch {
            val integralStatisticsEntity = integralStatisticsBean.await()
            val integralActivityEntity = integralActivityBean.await()
            val integralProductEntity = integralProductBean.await()
            withContext(Dispatchers.Main) {
                val integralValBean = dealIntegralStatistics(integralStatisticsEntity)
                val integralActBean = integralActivityEntity?.let { dealIntegralActivity(it) }
                val integralProductBeans = integralProductEntity?.let { dealIntegralProduct(it) }

                mAdapter.syncData(
                    integralVal = integralValBean,
                    actionBean = integralActBean,
                    productList = integralProductBeans
                )

                //撤销骨架屏
                skeleton?.hide()
                skeleton = null
                //加载完成，结束加载动画
                mainBinding.libUserPersonalIntegralSmartRefresh.finishRefresh()

                if (integralValBean == null && integralActBean == null && (integralProductBeans == null || integralProductBeans.size == 0)) {
                    onFailed(FailedView.V2_FAILED_FAIL)
                } else {
                    onFailed(FailedView.FAILED_NORMAL)
                }
            }
        }
    }

    private fun requestCategory() {
        //这里写分类请求接口
        userViewModel.userIntegralCategory().observe(this) {
            val beans = it.response?.data
            mAdapter.updateIntegralCategorySwitch(beans)
        }
    }

    /**
     * 处理积分统计数据
     */
    private fun dealIntegralStatistics(integralInfo: IntegralStatisticsResponse.DataBean?): IntegralValBean {
        mAdapter.setMyIntegralNum(integralInfo?.validAmount ?: 0.0)
        currentIntegralValBean =
            integralInfo?.let { integralInfoBean -> convertIntegralNum(integralInfo = integralInfoBean) }
        expireNotify(integralInfo?.willDueAmount ?: 0.0)

        return currentIntegralValBean ?: IntegralValBean()
    }

    /**
     * 处理积分活动数据
     */
    private fun dealIntegralActivity(activityInfos: MutableList<LuckyDrawActivityResponse.DataBean>): IntegralActionBean? {
        if (activityInfos.size == 0) {
            return null
        }
        return IntegralActionBean(activityInfos)
    }

    /**
     * 处理积分商品数据
     */
    private fun dealIntegralProduct(productBean: IntegralConversionEntity): MutableList<IntegralProductBean>? {
        currentResultPageNum = productBean.current ?: currentRequestPageNum
        //正常加载数据
        val productBeans = productBean.records
        val integralProducts =
            productBeans?.let { products -> convertIntegralProducts(products) }

        dealLoadPageNum(productBean)

        return integralProducts
    }

    /**
     * 处理分页
     */
    private fun dealLoadPageNum(integralConversionBean: IntegralConversionEntity?) {
        val totalPages = integralConversionBean?.pages

        //判断是否最后一页
        currentRequestPageNum = if (currentResultPageNum == totalPages) {
            currentResultPageNum
        } else {
            currentResultPageNum + 1
        }
        if (currentResultPageNum == totalPages || totalPages == 0) {
            //最后一页
            mainBinding.libUserPersonalIntegralSmartRefresh.finishLoadMoreWithNoMoreData()
        } else {
            mainBinding.libUserPersonalIntegralSmartRefresh.setNoMoreData(false)
        }
    }

    /**
     * 转换积分信息
     */
    private fun convertIntegralNum(integralInfo: IntegralStatisticsResponse.DataBean): IntegralValBean {
        val integralNumVal = integralInfo.totalAmount
        val ineffectiveIntegralNumVal = integralInfo.waitAmount
        val expireIntegralNumVal = integralInfo.willDueAmount
        val expireIntegralDateVal = integralInfo.willDueDate

        return IntegralValBean(
            integralNum = integralNumVal,
            ineffectiveIntegralNum = ineffectiveIntegralNumVal,
            expireIntegralNum = expireIntegralNumVal,
            expireIntegralDate = expireIntegralDateVal
        )
    }

    /**
     * 转换积分兑换信息
     */
    private fun convertIntegralProducts(productInfos: MutableList<IntegralProductInfoEntity>): MutableList<IntegralProductBean> {
        val integralProducts = mutableListOf<IntegralProductBean>()
        productInfos.forEach { productBean ->
            //传递内容
            val code = productBean.productCode
            val type = productBean.productType
            val id = productBean.stateInfoDTO?.ruleId
            val isSellOut = productBean.stateInfoDTO?.isSellOut
            //展示内容
            val integralNumVal = productBean.stateInfoDTO?.needValue.toString()
            val name = productBean.productName
            val imageUrl = if (productBean.productImgList?.size != 0) {
                productBean.productImgList?.get(0)
            } else {
                ""
            }
            val integralProductBean = IntegralProductBean(
                titleName = name,
                integralVal = integralNumVal,
                coverImageUrl = imageUrl,
                productCode = code,
                productType = type,
                ruleId = id,
                isFinish = isSellOut
            )

            integralProducts.add(integralProductBean)
        }

        return integralProducts
    }

    /**
     *  筛选菜单
     */
    private fun showScreenMenuPopWindow(view: View, position: Int) {
        if (mPopupWindow == null) {
            mPopupWindow = PopupWindow(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
            mWindowBinding = LibUserPopwindowPersonalIntegralScreenSortBinding.inflate(
                LayoutInflater.from(this),
                null,
                false
            )
            mPopupWindow?.apply {
                setBackgroundDrawable(
                    ResourcesCompat.getDrawable(
                        resources,
                        android.R.color.transparent,
                        null
                    )
                )
                contentView = mWindowBinding?.root
                isOutsideTouchable = true

                val w = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                val h = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
                mWindowBinding?.root?.measure(w, h)
                when (mAdapter.getCurrentScreenSort()) {
                    null -> {
                        mWindowBinding?.libUserPopwindowPersonalIntegralScreenSortRadiogroup?.check(
                            R.id.lib_user_popwindow_personal_integral_screen_sort_radio1
                        )
                    }

                    PersonalIntegralAdapter.ScreenSort.Normal -> {
                        mWindowBinding?.libUserPopwindowPersonalIntegralScreenSortRadiogroup?.check(
                            R.id.lib_user_popwindow_personal_integral_screen_sort_radio1
                        )
                    }

                    PersonalIntegralAdapter.ScreenSort.FromLowToHigh -> {
                        mWindowBinding?.libUserPopwindowPersonalIntegralScreenSortRadiogroup?.check(
                            R.id.lib_user_popwindow_personal_integral_screen_sort_radio2
                        )
                    }

                    PersonalIntegralAdapter.ScreenSort.FromHighToLow -> {
                        mWindowBinding?.libUserPopwindowPersonalIntegralScreenSortRadiogroup?.check(
                            R.id.lib_user_popwindow_personal_integral_screen_sort_radio3
                        )
                    }

                    PersonalIntegralAdapter.ScreenSort.InStockFirst -> {
                        mWindowBinding?.libUserPopwindowPersonalIntegralScreenSortRadiogroup?.check(
                            R.id.lib_user_popwindow_personal_integral_screen_sort_radio4
                        )
                    }
                }

                mWindowBinding?.libUserPopwindowPersonalIntegralScreenSortRadiogroup?.setOnCheckedChangeListener { _, checkedId ->
                    when (checkedId) {
                        R.id.lib_user_popwindow_personal_integral_screen_sort_radio1 -> {
                            // 默认排序
                            mScreenSort = PersonalIntegralAdapter.ScreenSort.Normal.apply {
                                this.position = position
                            }
                            updateScreenSort(
                                categoryIds = currentProductRequest.integralShopCategoryIds,
                                screenSort = mScreenSort,
                                isSwitchSort = true
                            )
                        }

                        R.id.lib_user_popwindow_personal_integral_screen_sort_radio2 -> {
                            // 所需积分从低到高
                            mScreenSort =
                                PersonalIntegralAdapter.ScreenSort.FromLowToHigh.apply {
                                    this.position = position
                                }
                            updateScreenSort(
                                categoryIds = currentProductRequest.integralShopCategoryIds,
                                screenSort = mScreenSort,
                                isSwitchSort = true
                            )
                        }

                        R.id.lib_user_popwindow_personal_integral_screen_sort_radio3 -> {
                            // 所需积分从高到低
                            mScreenSort =
                                PersonalIntegralAdapter.ScreenSort.FromHighToLow.apply {
                                    this.position = position
                                }
                            updateScreenSort(
                                categoryIds = currentProductRequest.integralShopCategoryIds,
                                screenSort = mScreenSort,
                                isSwitchSort = true
                            )
                        }

                        R.id.lib_user_popwindow_personal_integral_screen_sort_radio4 -> {
                            // 有货优先（1.7.5暂时不处理，该筛选选项隐藏）
                            mScreenSort = PersonalIntegralAdapter.ScreenSort.InStockFirst.apply {
                                this.position = position
                            }
                            updateScreenSort(
                                categoryIds = currentProductRequest.integralShopCategoryIds,
                                screenSort = mScreenSort,
                                isSwitchSort = true
                            )
                        }
                    }
                    mPopupWindow?.dismiss()
                }
            }
        }

        mPopupWindow?.showAsDropDown(view, 0, 0)
    }


    override fun onResume() {
        super.onResume()
        requestAllIntegral()
    }


    private fun requestAllIntegral() {
        customUserViewModel.findAllIntegralIntegralProduct().observe(this) { response ->
            if (null != response) {
                val count = response.response?.data ?: 0
                mAdapter.insertShoppingBagCount(count)
            }
        }
    }


    /**
     * 更新筛选排序
     */
    private fun updateScreenSort(
        categoryIds: MutableList<String>? = null,
        screenSort: PersonalIntegralAdapter.ScreenSort,
        isSwitchSort: Boolean = false,
        isRefresh: Boolean = false
    ) {
        mAdapter.updateScreenBar(screenSort)
        currentRequestPageNum = 1
        currentResultPageNum = 1

        requestIntegralProducts(
            categoryIds = categoryIds,
            screenSort = screenSort,
            isSwitchSort = isSwitchSort,
            isRefresh = isRefresh
        )
    }


    private fun initFailed() {
        val drawable =
            ResourcesCompat.getDrawable(resources, R.mipmap.lib_framework_v2_no_integral, null)
        mainBinding.libUserPersonalIntegralFaile.setFailedDataIco(drawable)
        mainBinding.libUserPersonalIntegralFaile.setRefreshShow(true)
        mainBinding.libUserPersonalIntegralFaile.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                mainBinding.libUserPersonalIntegralSmartRefresh.autoRefresh()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            skeleton?.hide()
            skeleton = null
            //没有网络
            mainBinding.libUserPersonalIntegralSmartRefresh.finishRefresh()
            onFailed(FailedView.FAILED_NORMAL)
            toast("网络不可用，请稍后再试")
        } else {//有网
            syncRequest()
            requestCategory()
        }
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            mainBinding.libUserPersonalIntegralFaile.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (mAdapter.itemCount == 0) {
                mainBinding.libUserPersonalIntegralFaile.setFailedType(failType)
            } else {
                mainBinding.libUserPersonalIntegralFaile.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }

}