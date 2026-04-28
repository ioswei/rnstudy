package com.sisyphe.indoormap

import android.os.Bundle
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.NdoorViewModel
import com.gaea.viewModel.ProductViewModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.indoormap.library.MapView
import com.sisyphe.indoormap.library.MarkerView
import com.sisyphe.indoormap.library.listener.OnMapViewLoadListener
import com.sisyphe.indoormap.view.IndoorFloorSwitchView
import com.sisyphe.indoormap.view.IndoorPinBottomView
import com.sisyphe.indoormap.view.IndoorProductShowView
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibIndoorActivityIndoorMapSearchBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.hideIME
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.showIME
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
@Route(path = Router.ActivityScope.indoorMapSearchActivity, name = "门店地图-搜索商品")
class IndoorMapSearchActivity : IndoorMapActivity(), IndoorMapActivity.OnShowBehaviorStateChangeListener, OnMapViewLoadListener {

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String? = ""

    @Autowired(name = CommonConstant.BundleKey.STATION_NAME)
    @JvmField
    var stationName: String? = ""

    @Autowired(name = CommonConstant.BundleKey.CAN_SWITCH_STORE)
    @JvmField
    var canSwitchStore: Boolean = false

    /**
     * 是否来自逛店，点击详情是进入逛店详情
     */
    @Autowired(name = CommonConstant.BundleKey.ISFROMSHOPAROUND)
    @JvmField
    var isFromShopAround: Boolean = false

    private val inDoorViewModel: NdoorViewModel by viewModels()

    private val productViewModel: ProductViewModel by viewModels()

    private lateinit var binding: LibIndoorActivityIndoorMapSearchBinding

    private lateinit var searchBehavior: BottomSheetBehavior<ConstraintLayout>

    @Autowired(name = Glue.mirrorDialogGlue)
    lateinit var mirrorDialogGlue: IMirrorDialogGlue

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        if (WIN_WILL_STATION_CODE == this.stationCode) {
            setTheme(R.style.lib_indoor_theme_activity_animation_dark)
        } else {
            setTheme(R.style.lib_indoor_theme_activity_animation_light)
        }

        binding = LibIndoorActivityIndoorMapSearchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()

        setMapViewTheme()

        searchBehavior = BottomSheetBehavior.from(binding.libIndoorActivityIndoorMapSearchBehaviorView)

        binding.libIndoorActivityIndoorMapSearchBehaviorView.setOnClickListener {
            hideIME(it)
        }

        initShowBehavior()
        initSearchBehavior()
        initBehaviorView()

        binding.libIndoorActivityIndoorMapSearchNavBack.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(16.roundPx(), statusBarHeight() + 16.roundPx(), 0, 0)
            }
            setOnClickListener {
                onBackPressedDispatcher.onBackPressed()
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (BottomSheetBehavior.STATE_HIDDEN != showBehavior.state) {
                    showBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                } else if (BottomSheetBehavior.STATE_HIDDEN != searchBehavior.state) {
                    searchBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                } else {
                    isEnabled = false
                    onBackPressed()
                }
            }
        })
    }

    private fun initBehaviorView() {
        /* 固定布局 */
        with(binding.libIndoorActivityIndoorMapSearchPinBottomView) {
            setOnChangeStoreListener {
                if(canSwitchStore){
                    openSelectStoreDialog()
                }
            }
            setOnSearchBarClickListener {
                binding.libIndoorActivityIndoorMapSearchSecondSearchBarView.openIME(this@IndoorMapSearchActivity)

                behaviorStatus = BehaviorStatus.BEHAVIOR_SEARCH_HISTORY
                close()
            }
            setOnHotWordsClickListener {
                behaviorStatus = BehaviorStatus.BEHAVIOR_SEARCH_RESULT
                close()

                binding.libIndoorActivityIndoorMapSearchSecondSearchBarView.setEditTextButNotTriggerRelatedWordRequest(it)
            }
            setOnAnimationEndListener {
                if (IndoorPinBottomView.ViewState.CLOSE == it) {
                    searchBehavior.state = BottomSheetBehavior.STATE_EXPANDED
                } else if (IndoorPinBottomView.ViewState.OPEN == it) {
                    binding.libIndoorActivityIndoorMapSearchSecondSearchBarView.release()
                    binding.libIndoorActivityIndoorMapSearchRelatedWordsView.release()
                    binding.libIndoorActivityIndoorMapSearchSearchResultView.release()

                    behaviorStatus = BehaviorStatus.BEHAVIOR_PIN_BOTTOM

                    getMapViewForFirstFloor().resetMapToCenter()
                    getMapViewForSecondFloor().resetMapToCenter()
                }
            }

            setStoreName(storeName = stationName ?: "")

            setStoreType(WIN_WILL_STATION_CODE == stationCode)
        }

        /* 商品详情弹窗 */
        binding.libIndoorActivityIndoorMapSearchShowBehaviorView.setOnCollapsedClickListener(isFromShopAround = isFromShopAround) {
            showBehavior.state = BottomSheetBehavior.STATE_HIDDEN
        }

        /* 展开-门店控件 */
        with(binding.libIndoorActivityIndoorMapSearchSecondStoreBarView) {
            setOnCollapsedListener {
                hideIME(this)
                searchBehavior.state = BottomSheetBehavior.STATE_HIDDEN
            }
            setOnChangeStoreListener {
                openSelectStoreDialog()
            }
            bindListener()

            setStoreName(stationName ?: "")

            setStoreType(WIN_WILL_STATION_CODE == stationCode)

            if (canSwitchStore) {
                setSwitchButtonVisibility(View.VISIBLE)
                binding.libIndoorActivityIndoorMapSearchPinBottomView.setSwitchButtonVisibility(View.VISIBLE)
            } else {
                setSwitchButtonVisibility(View.GONE)
                binding.libIndoorActivityIndoorMapSearchPinBottomView.setSwitchButtonVisibility(View.GONE)
            }
        }

        /* 展开-搜索框 */
        with(binding.libIndoorActivityIndoorMapSearchSecondSearchBarView) {
            setupWith(
                binding.libIndoorActivityIndoorMapSearchSearchHistoryView,
                binding.libIndoorActivityIndoorMapSearchRelatedWordsView,
                binding.libIndoorActivityIndoorMapSearchSearchResultView
            )
            bindListener()
        }

        /* 展开-搜索历史 */
        with(binding.libIndoorActivityIndoorMapSearchSearchHistoryView) {
            bindingView(supportFragmentManager)
        }

        /* 展开-关联词 */
        with(binding.libIndoorActivityIndoorMapSearchRelatedWordsView) {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setPadding(0, 0, 0, statusBarHeight() + 50.roundPx())
            }
        }

        /* 展开-搜索结果页 */
        with(binding.libIndoorActivityIndoorMapSearchSearchResultView) {
            setStationCode(stationCode)
            setOnItemClickListener {
                requestSingleGoodsLocation(spuCode = it.spuCode) { goodsEntity ->
                    with(binding.libIndoorActivityIndoorMapSearchShowBehaviorView) {
                        visibility = View.VISIBLE
                        renderProductDetailDialog(goodsEntity)
                    }
                    pinPointToMap(goodsEntity)

                    searchBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                    showBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED

                    launch(Dispatchers.IO) {
                        delay(500)
                        withContext(Dispatchers.Main) {
                            binding.libIndoorActivityIndoorMapSearchPinBottomView.close(isOpenMonitor = false)
                        }
                    }

                    inShowProductStatus = true

                    animateMapView()
                }
            }
        }
    }

    /**
     * 请求单个商品落位信息
     */
    private fun requestSingleGoodsLocation(spuCode: String, block: (GoodsEntity) -> Unit) {
        productViewModel.requestProductBriefInfo(ProductDetailRequest(spuCode = spuCode, stationCode = stationCode))
            .observe(this) { response ->
                response?.response?.let {
                    block(it.data)
                }
            }
    }

    /**
     * 初始化门店控件
     */
    private fun updateStoreName() {
        binding.libIndoorActivityIndoorMapSearchPinBottomView.setStoreName(this.stationName ?: "")
        binding.libIndoorActivityIndoorMapSearchPinBottomView.setStoreType(WIN_WILL_STATION_CODE == this.stationCode)

        binding.libIndoorActivityIndoorMapSearchSecondStoreBarView.setStoreName(this.stationName ?: "")
        binding.libIndoorActivityIndoorMapSearchSecondStoreBarView.setStoreType(WIN_WILL_STATION_CODE == this.stationCode)
    }

    private fun updateTheme() {
        if (WIN_WILL_STATION_CODE == this.stationCode) {
            setTheme(R.style.lib_indoor_theme_activity_animation_dark)
        } else {
            setTheme(R.style.lib_indoor_theme_activity_animation_light)
        }
        setMapViewTheme()
    }

    /**
     * 打开选择门店弹窗
     */
    private fun openSelectStoreDialog() {
        mirrorDialogGlue.glue(
            dialogType = IMirrorDialogGlue.DialogType.SELECT_STORE,
            fm = supportFragmentManager,
            configBean = IMirrorDialogGlue.ConfigBean(comeFromInfo = 4),
            blockBean = IMirrorDialogGlue.BlockBean(
                storeCallback = {
                    val storeEntity = it.storeInfoEntity
                    if (null != storeEntity) {
                        this.stationCode = storeEntity.stationCode
                        this.stationName = storeEntity.showName

                        requestFloorInfo()
                        updateStoreName()
                        updateTheme()

                        binding.libIndoorActivityIndoorMapSearchSearchResultView.refreshRequest(this.stationCode)
                    }
                }
            )
        )
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestFloorInfo()
    }

    private fun pinPointToMap(goodsEntity: GoodsEntity) {
        requestProductCoordinate(goodsEntity.spuCode) {
            if (1 == it?.floor) {
                dealAnchorPoint(
                    isFirst = false,
                    mapView = binding.libIndoorActivityIndoorMapSearchFloorOneView,
                    currentMarkBean = it
                )
            } else if (2 == it?.floor) {
                dealAnchorPoint(
                    isFirst = false,
                    mapView = binding.libIndoorActivityIndoorMapSearchFloorTwoView,
                    currentMarkBean = it
                )
            }
        }
    }

    private fun initSearchBehavior() {
        with(searchBehavior) {
            isHideable = true
            peekHeight = screenHeight - 50.roundPx()
            isFitToContents = false
            isDraggable = false
            halfExpandedRatio = 0.0001f
            expandedOffset = statusBarHeight() + 50.roundPx()
            addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {
                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    when (newState) {
                        BottomSheetBehavior.STATE_EXPANDED -> {
                            searchBehavior.isDraggable = true

                            if (BehaviorStatus.BEHAVIOR_PIN_BOTTOM == behaviorStatus) {
                                binding.libIndoorActivityIndoorMapSearchSecondSearchBarView.requestEditTextFocus()
                            } else if (BehaviorStatus.BEHAVIOR_SEARCH_SHOW_PRODUCT == behaviorStatus) {

                            }

                            lifecycleScope.launch(Dispatchers.IO) {
                                delay(500)
                                withContext(Dispatchers.Main) {
                                    showIME(binding.libIndoorActivityIndoorMapSearchSecondSearchBarView)
                                }
                            }

                            getMaskView().visibility = View.VISIBLE
                        }

                        BottomSheetBehavior.STATE_HIDDEN -> {
                            searchBehavior.isDraggable = false

                            binding.libIndoorActivityIndoorMapSearchSecondSearchBarView.clearEditTextFocus()
                            hideIME(binding.libIndoorActivityIndoorMapSearchSecondSearchBarView)

                            binding.libIndoorActivityIndoorMapSearchPinBottomView.open()

                            getMaskView().visibility = View.GONE
                        }

                        BottomSheetBehavior.STATE_HALF_EXPANDED -> {
                            searchBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                        }

                        else -> {

                        }
                    }

                }

                override fun onSlide(bottomSheet: View, slideOffset: Float) {
                    binding.libIndoorActivityIndoorMapSearchBehaviorView.post {
                        binding.libIndoorActivityIndoorMapSearchBehaviorView.requestLayout()
                        binding.libIndoorActivityIndoorMapSearchBehaviorView.invalidate()
                    }
                }
            })
            state = BottomSheetBehavior.STATE_HIDDEN
        }
    }

    override fun getShowBehaviorView(): IndoorProductShowView {
        return binding.libIndoorActivityIndoorMapSearchShowBehaviorView.apply {
            setCollapsedButtonVisibility(View.VISIBLE)
        }
    }

    override fun getOnShowBehaviorStateChangeListener(): OnShowBehaviorStateChangeListener = this

    override fun getMapViewForFirstFloor(): MapView {
        return binding.libIndoorActivityIndoorMapSearchFloorOneView.apply {
            setOnClickListener {
                if (!inShowProductStatus) {
                    searchBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                }
            }
        }
    }

    override fun getMapViewForSecondFloor(): MapView {
        return binding.libIndoorActivityIndoorMapSearchFloorTwoView.apply {
            setOnClickListener {
                if (!inShowProductStatus) {
                    searchBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                }
            }
        }
    }

    override fun getSwitchFloorView(): IndoorFloorSwitchView {
        return binding.libIndoorActivityIndoorMapSearchFloorSwitchView
    }

    override fun getStationCode(): String? {
        return stationCode
    }

    override fun getMarker(): MarkerView {
        return binding.libIndoorActivityIndoorMapSearchMarker
    }

    override fun getMaskView(): View {
        return binding.libIndoorActivityIndoorMapSearchMaskView.apply {
            setOnClickListener {
                if (BottomSheetBehavior.STATE_EXPANDED == showBehavior.state) {
                    showBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
                } else if (BottomSheetBehavior.STATE_HIDDEN != searchBehavior.state) {
                    searchBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                    hideIME(binding.libIndoorActivityIndoorMapSearchBehaviorView)
                }
            }
        }
    }

    override fun getOnMapViewLoadListener(): OnMapViewLoadListener {
        return this
    }

    override fun onStateChange(state: Int) {
        when (state) {
            BottomSheetBehavior.STATE_HIDDEN -> {
                searchBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                binding.libIndoorActivityIndoorMapSearchPinBottomView.open()

                behaviorStatus = BehaviorStatus.BEHAVIOR_SEARCH_RESULT

                clearMarker()

                animateMapView()
            }

            BottomSheetBehavior.STATE_EXPANDED -> {
                binding.libIndoorActivityIndoorMapSearchPinBottomView.close(isOpenMonitor = false)

                getMaskView().visibility = View.VISIBLE

                behaviorStatus = BehaviorStatus.BEHAVIOR_SEARCH_SHOW_PRODUCT
            }

            BottomSheetBehavior.STATE_HALF_EXPANDED, BottomSheetBehavior.STATE_COLLAPSED -> {
                binding.libIndoorActivityIndoorMapSearchPinBottomView.close(isOpenMonitor = false)

                getMaskView().visibility = View.GONE

                behaviorStatus = BehaviorStatus.BEHAVIOR_SEARCH_SHOW_PRODUCT
            }

            else -> {}
        }
    }

    /**
     * 请求门店地图、区位、道具等信息
     */
    private fun requestFloorInfo() {
        inDoorViewModel.getIndoorZoneProp(stationCode ?: "").observe(this) { response ->
            response?.response?.let {
                val indoorEntityList = it.data

                if (indoorEntityList.size > 0) {
                    covertEntity(indoorEntityList)
                    initFloorParameter()
                }
            }
        }
    }

    override fun onMapViewLoadSuccess() {

    }

    override fun onMapViewLoadFailure() {
    }
}