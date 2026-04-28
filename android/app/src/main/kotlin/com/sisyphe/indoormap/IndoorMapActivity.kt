package com.sisyphe.indoormap

import android.graphics.Color
import android.graphics.PointF
import android.graphics.drawable.ColorDrawable
import android.view.View
import androidx.activity.viewModels
import androidx.annotation.IntDef
import androidx.annotation.RestrictTo
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.lifecycleScope
import com.gaea.viewModel.MirrorViewModel
import com.google.android.material.bottomsheet.BottomSheetBehavior
import com.pocket.doraemon.statusBarHeight
import com.sisyphe.framework.MirrorStoreType
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.IndoorEntity
import com.sisyphe.indoormap.library.MapView
import com.sisyphe.indoormap.library.MarkerView
import com.sisyphe.indoormap.library.bean.MapBean
import com.sisyphe.indoormap.library.bean.MarkBean
import com.sisyphe.indoormap.library.layer.ILayer
import com.sisyphe.indoormap.library.layer.MapLayer
import com.sisyphe.indoormap.library.layer.MarkerLayer
import com.sisyphe.indoormap.library.layer.PropLayer
import com.sisyphe.indoormap.library.listener.OnMapViewLoadListener
import com.sisyphe.indoormap.view.IndoorFloorSwitchView
import com.sisyphe.indoormap.view.IndoorProductShowView
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * 门店地图基类
 */
@AndroidEntryPoint
abstract class IndoorMapActivity : AppCompatActivity(), MarkerLayer.OnMarkerLayerUpdateListener {

    private val trojan by lazy { Trojan.getFactory(IndoorMapActivity::class.java) }

    private var currentFloor = IndoorFloorSwitchView.Floor.FLOOR_FIRST

    private val maps = arrayListOf<MapBean>()

    /**
     * 是否处于显示模式
     */
    protected var inShowProductStatus = false

    private val mirrorViewModel: MirrorViewModel by viewModels()

    companion object {
        /**
         * 问闻书店编码
         */
        const val WIN_WILL_STATION_CODE = "HDQB01"
    }

    protected abstract fun getShowBehaviorView(): IndoorProductShowView

    protected abstract fun getOnShowBehaviorStateChangeListener(): OnShowBehaviorStateChangeListener

    protected abstract fun getMapViewForFirstFloor(): MapView

    protected abstract fun getMapViewForSecondFloor(): MapView

    protected abstract fun getSwitchFloorView(): IndoorFloorSwitchView

    protected abstract fun getStationCode(): String?

    protected abstract fun getMarker(): MarkerView

    protected abstract fun getMaskView(): View

    protected abstract fun getOnMapViewLoadListener(): OnMapViewLoadListener

    protected lateinit var showBehavior: BottomSheetBehavior<out View>

    /**
     * 页面 Behavior 显示状态
     */
    protected var behaviorStatus = BehaviorStatus.BEHAVIOR_PIN_BOTTOM

    enum class BehaviorStatus {
        /**
         * 页面初始状态，底部显示搜索栏
         */
        BEHAVIOR_PIN_BOTTOM,

        /**
         * 搜索栏弹出-显示搜索历史
         */
        BEHAVIOR_SEARCH_HISTORY,

        /**
         * 搜索栏弹出-显示关联词
         */
        BEHAVIOR_SEARCH_RELATION_WORDS,

        /**
         * 搜索栏弹出-显示搜索结果页
         */
        BEHAVIOR_SEARCH_RESULT,

        /**
         * 搜索栏弹出-显示商品信息
         */
        BEHAVIOR_SEARCH_SHOW_PRODUCT,
    }

    /**
     * 清除图中标记点
     */
    protected fun clearMarker() {
        getMapViewForFirstFloor().clearMarker()
        getMapViewForSecondFloor().clearMarker()
    }

    override fun onMarkerType(type: Int) {
        getMarker().visibility = if (0 == type) View.GONE else View.VISIBLE
    }

    override fun onMarkerUpdate(propName: String, x: Float, y: Float) {
        if (propName.isNotEmpty()) {
            getMarker().apply {
                visibility = View.VISIBLE

                layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                    leftMargin = (x - 52.px()).roundToInt()
                    topMargin = (y - 188.px()).roundToInt()
                }

                setPropName(propName)
            }
        } else {
            getMarker().visibility = View.GONE
        }
    }

    private var currentShowBehavior = BottomSheetBehavior.STATE_HIDDEN

    protected fun initShowBehavior(behaviorState: Int = BottomSheetBehavior.STATE_HIDDEN) {
        val behaviorView = getShowBehaviorView()
        showBehavior = BottomSheetBehavior.from(behaviorView)
        with(showBehavior) {
            isHideable = true
            peekHeight = 176.roundPx()
            isFitToContents = false
            halfExpandedRatio = 0.45f
            expandedOffset = statusBarHeight() + 50.roundPx()
            addBottomSheetCallback(object : BottomSheetBehavior.BottomSheetCallback() {

                override fun onStateChanged(bottomSheet: View, newState: Int) {
                    currentShowBehavior = newState

                    if (BottomSheetBehavior.STATE_HIDDEN == newState) {
//                        getResetButton().visibility = View.GONE
                        getShowBehaviorView().setResetButtonVisibility(View.GONE)
                        getMaskView().visibility = View.GONE
                        inShowProductStatus = false
                    }

                    getOnShowBehaviorStateChangeListener().onStateChange(newState)
                }

                override fun onSlide(bottomSheet: View, slideOffset: Float) {
                    behaviorView.post {
                        behaviorView.requestLayout()
                        behaviorView.invalidate()
                    }

                    getShowBehaviorView().updateSlideOffset(slideOffset)
                }
            })
            state = behaviorState
        }

        initResetButton()
    }

    /**
     * 将远程数据转换成本地数据并放到 maps 中
     *
     * @param indoorBean 远程数据
     */
    protected fun covertEntity(indoorBean: ArrayList<IndoorEntity>) {
        maps.clear()
        indoorBean.forEach { floorBean ->
            val floor = floorBean.floor
            val zones = floorBean.zones
            val props = floorBean.props

            val marks = arrayListOf<MarkBean>()
            zones.forEach { zone ->
                val name = zone.zoneName
                val frontCategoryCode = zone.frontCategoryCode ?: ""
                val geo = zone.geo

                val x = geo?.coordinates?.get(0) ?: 0f
                val y = geo?.coordinates?.get(1) ?: 0f
                val pointF = PointF(x, y)

                val markBean = MarkBean(
                    zonesName = name,
                    propCode = null,
                    type = 1,
                    frontCategoryCode = frontCategoryCode,
                    pointF = pointF,
                    floor = floor
                )
                marks.add(markBean)
            }
            props.forEach { prop ->
                val code = prop.propCode
                val geo = prop.geo

                val x = geo?.coordinates?.get(0) ?: 0f
                val y = geo?.coordinates?.get(1) ?: 0f
                val pointF = PointF(x, y)

                val markBean = MarkBean(
                    zonesName = null,
                    propCode = code,
                    type = 2,
                    pointF = pointF,
                    floor = floor
                )
                marks.add(markBean)
            }
            val map = MapBean(
                stationCode = floorBean.stationCode,
                imgUrl = floorBean.imgUrl,
                floor = floorBean.floor,
                proportion = floorBean.proportion,
                marks = marks
            )
            maps.add(map)
        }
    }

    protected fun setMapViewTheme() {
        if (WIN_WILL_STATION_CODE == getStationCode()) {
            getMapViewForFirstFloor().setBackgroundColor("#23262D")
            getMapViewForSecondFloor().setBackgroundColor("#23262D")
            window.setBackgroundDrawable(ColorDrawable(Color.parseColor("#23262D")))
        } else {
            getMapViewForFirstFloor().setBackgroundColor("#B3B2B3")
            getMapViewForSecondFloor().setBackgroundColor("#B3B2B3")
            window.setBackgroundDrawable(ColorDrawable(Color.parseColor("#B3B2B3")))
        }
    }

    protected fun resetMatrix() {
        getMapViewForFirstFloor().resetMatrix()
        getMapViewForSecondFloor().resetMatrix()
    }

    /**
     * 初始化楼层参数
     *
     * @param currentMarkBean 图层中的 Mark 对象
     */
    protected fun initFloorParameter(isFirst: Boolean = true, currentMarkBean: MarkBean? = null) {
        if (null != currentMarkBean) {
            val markFloor = currentMarkBean.floor
            if (markFloor == 1) {
                currentFloor = IndoorFloorSwitchView.Floor.FLOOR_FIRST
            } else if (markFloor == 2) {
                currentFloor = IndoorFloorSwitchView.Floor.FLOOR_SECOND
            }
        }

        /* 设置楼层切换控件 */
        getSwitchFloorView().apply {
            this.layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight() + 20.roundPx(), 12.roundPx(), 0)
            }

            setCurrentFloor(currentFloor)
        }

//        setMapViewTheme()

        when (maps.size) {
            1 -> {
                getSwitchFloorView().visibility = View.GONE
            }

            2 -> {
                getSwitchFloorView().visibility = View.VISIBLE
            }
        }

        getSwitchFloorView().setOnItemClickListener {
            currentFloor = when (it) {
                IndoorFloorSwitchView.Floor.FLOOR_FIRST -> {
                    getMapViewForFirstFloor().visibility = View.VISIBLE
                    getMapViewForSecondFloor().visibility = View.GONE
                    IndoorFloorSwitchView.Floor.FLOOR_FIRST
                }

                IndoorFloorSwitchView.Floor.FLOOR_SECOND -> {
                    getMapViewForFirstFloor().visibility = View.GONE
                    getMapViewForSecondFloor().visibility = View.VISIBLE
                    IndoorFloorSwitchView.Floor.FLOOR_SECOND
                }
            }

            when (currentFloor) {
                IndoorFloorSwitchView.Floor.FLOOR_FIRST -> {
                    lifecycleScope.launch {
                        delay(500)
                        withContext(Dispatchers.Main) {
                            animateMapView()
                            if (1 == this@IndoorMapActivity.currentMarkBean?.floor) {
                                onMarkerType(1)
                            } else {
                                onMarkerType(0)
                            }
                        }
                    }
                }

                IndoorFloorSwitchView.Floor.FLOOR_SECOND -> {
                    lifecycleScope.launch {
                        delay(500)
                        withContext(Dispatchers.Main) {
                            animateMapView()
                            if (2 == this@IndoorMapActivity.currentMarkBean?.floor) {
                                onMarkerType(1)
                            } else {
                                onMarkerType(0)
                            }
                        }
                    }
                }
            }

            dealAnchorPoint(isFirst = false, mapView = null, currentMarkBean = this.currentMarkBean)
        }

        getMapViewForFirstFloor().apply {
            visibility = View.VISIBLE
        }
        getMapViewForSecondFloor().apply {
            visibility = View.GONE
        }

        maps.forEach { mapBean ->
            val loadFloor = mapBean.floor
            if (loadFloor == 1) {
//                currentFloor = IndoorFloorSwitchView.Floor.FLOOR_FIRST
                loadMap2Init(isFirst = isFirst, mapView = getMapViewForFirstFloor(), floor = loadFloor, currentMarkBean = currentMarkBean)
            } else if (loadFloor == 2) {
//                currentFloor = IndoorFloorSwitchView.Floor.FLOOR_SECOND
                loadMap2Init(isFirst = isFirst, mapView = getMapViewForSecondFloor(), floor = loadFloor, currentMarkBean = currentMarkBean)
            }
        }

        when (currentFloor) {
            IndoorFloorSwitchView.Floor.FLOOR_FIRST -> {
                getMapViewForFirstFloor().visibility = View.VISIBLE
                getMapViewForSecondFloor().visibility = View.GONE
            }

            IndoorFloorSwitchView.Floor.FLOOR_SECOND -> {
                getMapViewForFirstFloor().visibility = View.GONE
                getMapViewForSecondFloor().visibility = View.VISIBLE
            }
        }
    }

    /**
     * 加载楼层地图
     */
    private fun loadMap2Init(isFirst: Boolean, mapView: MapView, floor: Int, currentMarkBean: MarkBean? = null) {
        var mapBean: MapBean? = null
        maps.forEach { map ->
            if (map.floor == floor) {
                mapBean = map
            }
        }
        val imgUrl = mapBean?.imgUrl
        val points = mapBean?.marks ?: arrayListOf()

        mapView.addLayer(ILayer.Layer.MAP_LAYER, MapLayer(mapView))

        mapView.loadSrcImage(
            url = imgUrl ?: "",
            onResourceReady = { view, bitmap ->
                view.loadMap(bitmap)
            }
        )

        mapView.setMapViewListener(object : OnMapViewLoadListener {
            override fun onMapViewLoadSuccess() {
                /* 加入道具图层 */
                mapView.addLayer(ILayer.Layer.PROP_LAYER, PropLayer(mapView, MirrorStoreType.WinWill).apply {
                    insertPropList(points)
                })

                /* 加入标记点图层 */
                mapView.addLayer(ILayer.Layer.MARKER_LAYER, MarkerLayer(mapView, this@IndoorMapActivity))

                dealAnchorPoint(isFirst = isFirst, mapView = mapView, currentMarkBean = currentMarkBean)

                mapView.refresh()

                getOnMapViewLoadListener().onMapViewLoadSuccess()
            }

            override fun onMapViewLoadFailure() {
                getOnMapViewLoadListener().onMapViewLoadFailure()
            }
        })

        mapView.setOnMapViewRefreshListener {

        }

        mapView.setOnMapViewStateChangeListener {
//            if (!getResetButton().isShown && inShowProductStatus) {
            if (!getShowBehaviorView().getResetButton().isShown && inShowProductStatus) {
                inShowProductStatus = false
//                getResetButton().visibility = View.VISIBLE
                getShowBehaviorView().setResetButtonVisibility(View.VISIBLE)
            }

            if (BottomSheetBehavior.STATE_EXPANDED == showBehavior.state || BottomSheetBehavior.STATE_HALF_EXPANDED == showBehavior.state) {
                showBehavior.state = BottomSheetBehavior.STATE_COLLAPSED
            }
        }
    }

    private var currentMarkBean: MarkBean? = null

    /**
     * 处理锚点
     */
    protected fun dealAnchorPoint(isFirst: Boolean, mapView: MapView?, currentMarkBean: MarkBean?) {
        this.currentMarkBean = currentMarkBean

        if (null != currentMarkBean) {
            val floor = currentMarkBean.floor
            trojan.debug("数据所在楼层: $floor")
            trojan.debug("视图所在楼层: $currentFloor")

            val currentFloorNumber = when (currentFloor) {
                IndoorFloorSwitchView.Floor.FLOOR_FIRST -> 1
                IndoorFloorSwitchView.Floor.FLOOR_SECOND -> 2
            }

            /* 查询出来的商品和当前楼层不在同一层时不渲染 */
            if (floor != currentFloorNumber) {
                trojan.warn("楼层不匹配，停止渲染并返回")
                return
            }

            trojan.debug("开始渲染")

            when (currentFloor) {
                IndoorFloorSwitchView.Floor.FLOOR_FIRST -> {
                    getMapViewForFirstFloor().getLayer<MarkerLayer>(ILayer.Layer.MARKER_LAYER)?.addMarkBean(currentMarkBean)
                    getMapViewForFirstFloor().mapCenterWithPoint(currentMarkBean.pointF.x, currentMarkBean.pointF.y)
                    getMapViewForFirstFloor().refresh()
                }

                IndoorFloorSwitchView.Floor.FLOOR_SECOND -> {
                    getMapViewForSecondFloor().getLayer<MarkerLayer>(ILayer.Layer.MARKER_LAYER)?.addMarkBean(currentMarkBean)
                    getMapViewForSecondFloor().mapCenterWithPoint(currentMarkBean.pointF.x, currentMarkBean.pointF.y)
                    getMapViewForSecondFloor().refresh()
                }
            }
        } else {
            if (!isFirst) {
                mapView?.getLayer<MarkerLayer>(ILayer.Layer.MARKER_LAYER)?.addMarkBean(MarkBean(type = 0, pointF = PointF(1720F, 2600F)))
            }

            mapView?.refresh()
        }
    }

    /**
     * 请求商品落位信息
     */
    protected fun requestProductCoordinate(spuCode: String, block: (MarkBean?) -> Unit) {
        val stationCode = getStationCode()
        if (null != stationCode) {
            mirrorViewModel.requestProductCoordinate(spuCode, stationCode).observe(this) { response ->
                response?.response?.let {
                    val productCoordinateEntity = it.data
                    block(
                        MarkBean(
                            zonesName = productCoordinateEntity.zonesName,
                            frontCategoryCode = productCoordinateEntity.frontCategoryCode,
                            propCode = productCoordinateEntity.propCode,
                            type = productCoordinateEntity.type,
                            floor = productCoordinateEntity.floor,
                            pointF = PointF(productCoordinateEntity.pointF.x, productCoordinateEntity.pointF.y)
                        )
                    )
                } ?: response?.errorResponse?.let {
                    block(null)
                }
            }
        } else {
            block(null)
        }
    }

    protected fun animateMapView() {
        getMapViewForFirstFloor().animateMapView()
        getMapViewForSecondFloor().animateMapView()
    }

    private fun initResetButton() {
        getShowBehaviorView().setResetButtonVisibility(View.GONE)
        getShowBehaviorView().getResetButton().setOnClickListener {
            if (it.isShown) {
                it.visibility = View.GONE
                animateMapView()
            }

            inShowProductStatus = true
            showBehavior.state = BottomSheetBehavior.STATE_HALF_EXPANDED
        }
    }

    interface OnShowBehaviorStateChangeListener {
        fun onStateChange(
            @State
            state: Int
        )
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY)
    @IntDef(
        value = [BottomSheetBehavior.STATE_EXPANDED, BottomSheetBehavior.STATE_COLLAPSED, BottomSheetBehavior.STATE_DRAGGING,
            BottomSheetBehavior.STATE_SETTLING, BottomSheetBehavior.STATE_HIDDEN, BottomSheetBehavior.STATE_HALF_EXPANDED]
    )
    @Target(AnnotationTarget.VALUE_PARAMETER)
    @Retention(AnnotationRetention.SOURCE)
    protected annotation class State

}