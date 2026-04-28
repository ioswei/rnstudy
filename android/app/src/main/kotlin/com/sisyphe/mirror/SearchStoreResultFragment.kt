package com.sisyphe.mirror

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MirrorViewModel
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.utils.showCenterToast
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.MapDialog
import com.sisyphe.gaea.entity.MapBean
import com.sisyphe.gaea.pojo.mirror.request.MirrorSearchRequest
import com.sisyphe.im.utils.MapUtils
import com.sisyphe.mirror.adapter.MirrorShopSearchAdapter
import com.sisyphe.mirror.event.SearchStoreCleanEvent
import com.sisyphe.mirror.event.SearchStoreEvent
import com.sisyphe.mobile.databinding.LibMirrorFragmentSearchStoreResultBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.FragmentScope.mirrorSearchStoreResultFragment, name = "镜像店-搜索门店结果")
class SearchStoreResultFragment : Fragment() {

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private var binding: LibMirrorFragmentSearchStoreResultBinding? = null

    @Autowired(name = CommonConstant.BundleKey.KEY_WORD)
    lateinit var keyWord: String

    @Autowired(name = CommonConstant.BundleKey.TITLE)
    lateinit var cityName: String

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    @JvmField
    var storeCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.CURRENT_LOCATION_LATITUDE)
    @JvmField
    var latitude: Double = -1.0

    @Autowired(name = CommonConstant.BundleKey.CURRENT_LOCATION_LONGITUDE)
    @JvmField
    var longitude: Double = -1.0

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_TYPE)
    @JvmField
    var locationCity = ""

    /**
     * 页面来源 [Router.ActivityScope.shopSearch] [Router.FragmentScope.STORE_INDEX_FRAGMENT]
     */
    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    lateinit var sourceFrom: String

    @Inject
    lateinit var mAdapter: MirrorShopSearchAdapter

    private var newMaps = mutableListOf<MapBean>()

    private val maps = mutableListOf<MapBean>()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)
        binding = LibMirrorFragmentSearchStoreResultBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mAdapter.locationCity = locationCity
        mAdapter.sourceFrom = sourceFrom
        context?.let { context ->
            context.initMapData()
            mAdapter.setOnItemClickListener { storeInfoEntity ->
                if (newMaps.size > 0) {
                    //弹出地图
                    val mapDialog = MapDialog(context)
                    mapDialog.initData(newMaps)
                    with(mapDialog) {
                        this.mDialogCallBack = object : MapDialog.DialogCallBack {
                            override fun onCallBack(data: MapBean) {
                                when (data.name) {
                                    "百度地图" -> {
                                        MapUtils.goToBaiduMap(
                                            context,
                                            storeInfoEntity.showName,
                                            "bd09ll",
                                            context.packageName,
                                            "${storeInfoEntity.blatitude},${storeInfoEntity.blongitude}"
                                        )
                                    }

                                    "高德地图" -> {
                                        MapUtils.goToNaviMap(
                                            context,
                                            context.packageName,
                                            storeInfoEntity.showName,
                                            storeInfoEntity.glatitude.toString(),
                                            storeInfoEntity.glongitude.toString(),
                                            "0",
                                            "0"
                                        )
                                    }

                                    "腾讯地图" -> {
                                        MapUtils.goToTencentMap(
                                            context,
                                            "drive",
                                            "",
                                            "",
                                            "",
                                            storeInfoEntity.showName,
                                            "${storeInfoEntity.glatitude},${storeInfoEntity.glongitude}",
                                            "",
                                            context.packageName
                                        )
                                    }
                                }
                                mapDialog.dismiss()
                            }
                        }
                    }
                    mapDialog.show()
                } else {
                    showCenterToast(context, "暂未找到第三方导航，请先下载导航哦 ")
                }
            }
        }
    }

    private fun Context.initMapData() {
        maps.add(MapBean("com.baidu.BaiduMap", "百度地图"))
        maps.add(MapBean("com.autonavi.minimap", "高德地图"))
        maps.add(MapBean("com.tencent.map", "腾讯地图"))
        for (index in 0 until maps.size) {
            val isInstall = MapUtils.isAvilible(this, maps[index].packageName)
            if (isInstall) {
                newMaps.add(maps[index])
            }
        }
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        initView()
        getDada(true)
    }

    private fun initView() {
        binding?.libMirrorFragmentSearchStoreResultRefreshView?.apply {
            setOnRefreshListener { getDada(true) }
            setOnLoadMoreListener { getDada() }
        }

        binding?.libMirrorFragmentSearchStoreResultRecyclerView?.apply {
            mAdapter.setClickBlock { type, position, mirrorEntity ->
                when (type) {
                    MirrorShopSearchAdapter.CLICK_ITEM -> {

                    }
                }
            }
            mAdapter.cityName = cityName
            adapter = mAdapter
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
        }

        initFailedView()
    }

    private var pageIndex = 1

    private fun getDada(isFirstPage: Boolean = false) {
        // showName 不能为空，为空的时候不调用接口
        if (keyWord.isEmpty()) return
        if (isFirstPage) {
            pageIndex = 1
            binding?.libMirrorFragmentSearchStoreResultRefreshView?.setEnableLoadMore(true)
        } else {
            pageIndex += 1
        }
        val params = MirrorSearchRequest(
            cityAddressName = cityName,
            showName = keyWord,
            glatitude = if (latitude == -1.0) null else latitude,
            glongitude = if (longitude == -1.0) null else longitude,
            pageNum = pageIndex,
            pageSize = 10,
        )
        mirrorViewModel.searchMirrorList(params).observe(this.viewLifecycleOwner) {
            if (it.response != null) {
                if (pageIndex == 1) {
                    mAdapter.setData(it.response?.data?.records)
                } else {
                    it.response?.data?.records?.let { it1 -> mAdapter.addData(it1) }
                }
                if (it.response?.data?.hasNextPage == false) {
                    binding?.libMirrorFragmentSearchStoreResultRefreshView?.setEnableLoadMore(false)
                }
                onFailed(FailedView.FAILED_NORMAL)
            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
            binding?.libMirrorFragmentSearchStoreResultRefreshView?.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        when (event) {
            is SearchStoreEvent -> {
                keyWord = event.keyWord
                getDada(true)
            }

            is SearchStoreCleanEvent -> {
                mAdapter.setData(null)
            }
        }
    }

    override fun onDestroy() {
        binding = null
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    private fun initFailedView() {
        binding?.libMirrorFragmentSearchStoreResultEmptyView?.setFailedDataTips("暂未找到门店信息，请先看看别的吧")
        binding?.libMirrorFragmentSearchStoreResultEmptyView?.setRefreshShow(true)
        binding?.libMirrorFragmentSearchStoreResultEmptyView?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding?.libMirrorFragmentSearchStoreResultRefreshView?.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (isAdded) {
            if (requireActivity().networkAvailable()) {
                if (mAdapter.itemCount == 0) {
                    when (failType) {
                        FailedView.V2_FAILED_FAIL -> {
                            binding?.libMirrorFragmentSearchStoreResultEmptyView?.setFailedType(FailedView.V2_FAILED_FAIL)
                        }

                        FailedView.V2_DEFAULT_LOADING -> {
                            binding?.libMirrorFragmentSearchStoreResultEmptyView?.setFailedType(FailedView.V2_DEFAULT_LOADING)
                        }

                        else -> {
                            binding?.libMirrorFragmentSearchStoreResultEmptyView?.setFailedType(FailedView.V2_CREATE_STORE)
                        }
                    }
                } else {
                    binding?.libMirrorFragmentSearchStoreResultEmptyView?.setFailedType(FailedView.FAILED_NORMAL)
                }
            } else {
                if (mAdapter.itemCount == 0) {
                    binding?.libMirrorFragmentSearchStoreResultEmptyView?.setFailedType(FailedView.V2_NET_FAIL)
                }
                context?.toast("网络不可用，请稍后再试")
            }
        }
    }
}