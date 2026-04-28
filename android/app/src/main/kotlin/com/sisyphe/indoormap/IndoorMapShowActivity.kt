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
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.pocket.doraemon.statusBarHeight
import com.gaea.viewModel.NdoorViewModel
import com.gaea.viewModel.ProductViewModel

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.gaea.pojo.request.ProductDetailRequest
import com.sisyphe.mobile.databinding.LibIndoorActivityIndoorMapShowBinding
import com.sisyphe.indoormap.library.MapView
import com.sisyphe.indoormap.library.MarkerView
import com.sisyphe.indoormap.library.listener.OnMapViewLoadListener
import com.sisyphe.indoormap.view.IndoorFloorSwitchView
import com.sisyphe.indoormap.view.IndoorProductShowView
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@AndroidEntryPoint
@Route(path = Router.ActivityScope.indoorMapShowActivity, name = "门店地图-展示商品")
class IndoorMapShowActivity : IndoorMapActivity(), IndoorMapActivity.OnShowBehaviorStateChangeListener, OnMapViewLoadListener {

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String? = ""

    @Autowired(name = CommonConstant.BundleKey.SPU_CODE)
    @JvmField
    var spuCode: String? = ""

    @Autowired(name = CommonConstant.BundleKey.COME_FROM_INFO)
    @JvmField
    var isComeFromProductDetail: Boolean = false

    private val productViewModel: ProductViewModel by viewModels()

    private val inDoorViewModel: NdoorViewModel by viewModels()

    private lateinit var binding: LibIndoorActivityIndoorMapShowBinding

    override fun getShowBehaviorView(): IndoorProductShowView {
        return binding.libIndoorActivityIndoorMapShowShowBehaviorView.apply {
            setSkipToProductDetailAvailable(isComeFromProductDetail)
            setCollapsedButtonVisibility(View.GONE)
        }
    }

    override fun getOnShowBehaviorStateChangeListener(): OnShowBehaviorStateChangeListener {
        return this
    }

    override fun getMapViewForFirstFloor(): MapView {
        return binding.libIndoorActivityIndoorMapShowFloorOneView
    }

    override fun getMapViewForSecondFloor(): MapView {
        return binding.libIndoorActivityIndoorMapShowFloorTwoView
    }

    override fun getSwitchFloorView(): IndoorFloorSwitchView {
        return binding.libIndoorActivityIndoorMapShowFloorSwitchView
    }

    override fun getStationCode(): String? {
        return stationCode
    }

    override fun getMarker(): MarkerView {
        return binding.libIndoorActivityIndoorMapShowMarker
    }

    override fun getMaskView(): View {
        return binding.libIndoorActivityIndoorMapShowMaskView.apply {
            setOnClickListener {
                if (BottomSheetBehavior.STATE_EXPANDED == showBehavior.state) {
                    showBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
                }
            }
        }
    }

    override fun getOnMapViewLoadListener(): OnMapViewLoadListener {
        return this
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        if (WIN_WILL_STATION_CODE == this.stationCode) {
            setTheme(R.style.lib_indoor_theme_activity_animation_dark)
        } else {
            setTheme(R.style.lib_indoor_theme_activity_animation_light)
        }

        binding = LibIndoorActivityIndoorMapShowBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()

        setMapViewTheme()

        inShowProductStatus = true

        initShowBehavior(behaviorState = BottomSheetBehavior.STATE_HALF_EXPANDED)

        binding.libIndoorActivityIndoorMapShowNavBack.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(16.roundPx(), statusBarHeight() + 16.roundPx(), 0, 0)
            }
            setOnClickListener {
                finish()
            }
        }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (BottomSheetBehavior.STATE_HIDDEN != showBehavior.state) {
                    showBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                } else {
                    isEnabled = false
                    onBackPressed()
                }
            }
        })
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        mixRequest()
    }

    /**
     * 同步请求数据（商品落位信息和站点道具等信息）
     */
    private fun mixRequest() {
        val productLocationDeferred = lifecycleScope.async { productViewModel.requestProductBriefInfoWithoutSchedule(ProductDetailRequest(spuCode = spuCode, stationCode = stationCode)) }
        val propLocationDeferred = lifecycleScope.async { inDoorViewModel.getIndoorZonePropWithoutSchedule(stationCode ?: "") }
        lifecycleScope.launch(Dispatchers.IO) {
            val productLocationWrapResponse = productLocationDeferred.await()
            val propLocationWrapResponse = propLocationDeferred.await()

            withContext(Dispatchers.Main) {
                val goodsEntity = productLocationWrapResponse.response?.data
                goodsEntity?.let {
                    with(binding.libIndoorActivityIndoorMapShowShowBehaviorView) {
                        setOnCollapsedClickListener {
                            showBehavior.state = BottomSheetBehavior.STATE_HIDDEN
                        }
                        renderProductDetailDialog(it)
                    }
                }

                propLocationWrapResponse.response?.let {
                    val indoorEntityList = it.data

                    if (indoorEntityList.size > 0) {
                        covertEntity(indoorEntityList)
                        val spuCode = goodsEntity?.spuCode
                        if (null != spuCode) {
                            requestProductCoordinate(spuCode) { markBean ->
                                initFloorParameter(isFirst = false, currentMarkBean = markBean)
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onStateChange(state: Int) {
        when (state) {
            BottomSheetBehavior.STATE_HIDDEN -> {
                onBackPressedDispatcher.onBackPressed()
            }

            BottomSheetBehavior.STATE_EXPANDED -> {
                getMaskView().visibility = View.VISIBLE
            }

            BottomSheetBehavior.STATE_HALF_EXPANDED, BottomSheetBehavior.STATE_COLLAPSED -> {
                getMaskView().visibility = View.GONE
            }

            else -> {}
        }
    }

    override fun onMapViewLoadSuccess() {

    }

    override fun onMapViewLoadFailure() {
    }

}