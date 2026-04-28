package com.sisyphe.culture.activity

import android.graphics.Rect
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.CultureViewModel
import com.sisyphe.culture.adapter.MyCultureListAdapter
import com.sisyphe.framework.event.EventType
import com.sisyphe.framework.event.MyCultureListEvent
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.utils.MapUtils
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.SisypheBottomSheetDialog
import com.sisyphe.gaea.entity.CultureActivityEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibCultureActivityMyCultureListBinding
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@AndroidEntryPoint
@Route(path = Router.ActivityScope.myCultureList, name = "我的文化活动列表")
class MyCultureListActivity : AppCompatActivity() {

    private lateinit var binding: LibCultureActivityMyCultureListBinding

    private val cultureViewModel: CultureViewModel by viewModels()

    private val mAdapter = MyCultureListAdapter(this)

    private var pageIndex = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        EventBus.getDefault().register(this)

        binding = LibCultureActivityMyCultureListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        initView()
        initData()


    }

    override fun onResume() {
        super.onResume()
        getCultureList(true)
    }

    private fun initView() {
        binding.libCultureActivityMyCultureListTitle.apply {
            setTitleContent(contentStr = "我的活动", fontSize = 18f)
            setClickBlock {
                when (it) {
                    0 -> onBackPressed()
                    1 -> ARouter.getInstance().build(Router.ActivityScope.myApplicantList).navigation()
                }
            }
            setTitleRightStr(content = "报名人管理", fontSize = 12f)
        }
        binding.libCultureActivityMyCultureListRecyclerView.apply {
            layoutManager = LinearLayoutManager(context)
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, itemPosition: Int, parent: RecyclerView) {
                    if (itemPosition == 0) {
                        outRect.top = 12f.roundPx()
                    } else {
                        outRect.top = 0
                    }
                }
            })
            //点击导航
            mAdapter.setOnClickNavigationListener { cultureActivityEntity ->
                navigation(cultureActivityEntity)
            }
            adapter = mAdapter
        }


        binding.libCultureActivityMyCultureListRefreshView.apply {
            setEnableLoadMore(false)
            setOnRefreshListener { getCultureList(true) }
            setOnLoadMoreListener { getCultureList() }
        }

        initFailed()
    }


    private fun navigation(cultureActivityEntity: CultureActivityEntity) {
        val addressLocation = cultureActivityEntity.addressLocation

        SisypheBottomSheetDialog(t = Unit, layoutRes = R.layout.lib_culture_dialog_culture_detail_navi) { _, view, dialog ->
            view.findViewById<TextView>(R.id.lib_culture_dialog_culture_detail_navi_amap).setOnClickListener {
                openAMapNavi(
                    showName = cultureActivityEntity.addressDetail ?: "",
                    latitude = addressLocation.gaoDeAddress.latitude.toString() ?: "",
                    longitude = addressLocation.gaoDeAddress.longitude.toString() ?: ""
                )
                dialog.dismiss()
            }
            view.findViewById<TextView>(R.id.lib_culture_dialog_culture_detail_navi_baidu).setOnClickListener {
                openBaiduNavi(
                    showName = cultureActivityEntity.addressDetail ?: "",
                    latitude = addressLocation.baiDuAddress.latitude.toString() ?: "",
                    longitude = addressLocation.baiDuAddress.longitude.toString() ?: ""
                )
                dialog.dismiss()
            }

            view.findViewById<View>(R.id.lib_culture_dialog_culture_detail_cut_line_bottom).visibility = View.GONE
            view.findViewById<TextView>(R.id.lib_culture_dialog_culture_detail_navi_store).visibility = View.GONE
        }.open(supportFragmentManager)
    }


    private fun openAMapNavi(showName: String, latitude: String, longitude: String) {
        if (MapUtils.isAvilible(context = this, packageName = "com.autonavi.minimap")) {
            MapUtils.goToNaviMap(
                context = this,
                sourceApplication = packageName,
                dname = showName,
                lat = latitude,
                lon = longitude,
                dev = "0",
                style = "0"
            )
        } else {
            toast("请安装导航")
        }
    }

    private fun openBaiduNavi(showName: String, latitude: String, longitude: String) {
        if (MapUtils.isAvilible(context = this, packageName = "com.baidu.BaiduMap")) {
            MapUtils.goToBaiduMap(
                context = this,
                destination = showName,
                coord_type = "bd09ll",
                src = packageName,
                location = "${latitude},${longitude}"
            )
        } else {
            toast("请安装导航")
        }
    }


    private fun initData() {

    }

    /**
     * 获取活动列表
     */
    private fun getCultureList(isFirst: Boolean = false) {
        if (isFirst) {
            pageIndex = 1
            mAdapter.addData(mutableListOf())
            binding.libCultureActivityMyCultureListRefreshView.setEnableLoadMore(false)
        } else {
            pageIndex += 1
        }
        cultureViewModel.getMyCultureActivityList("$pageIndex", "10").observe(this) {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    mAdapter.setData(response.data.records)
                    binding.libCultureActivityMyCultureListRecyclerView.scrollToPosition(0)
                } else {
                    mAdapter.addData(response.data.records)
                }
                binding.libCultureActivityMyCultureListRefreshView.setEnableLoadMore(response.data.hasNextPage)
                onFailed(FailedView.FAILED_NORMAL)
            } ?: it.errorResponse?.let { response ->
                onFailed(FailedView.V2_FAILED_FAIL)
                toast(response.errorMessage)
            }
            binding.libCultureActivityMyCultureListRefreshView.apply {
                finishRefresh()
                finishLoadMore()
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: MyCultureListEvent) {
        if (EventType.CANCEL_CULTURE == event.type) {
            val activityId = event.params?.get("id")
            val isCancel = (event.params?.get("isCancel") ?: false) as Boolean
            mAdapter.items.filter { entity -> entity.activityId == activityId }.let {
                if (it.isNotEmpty()) {
                    it[0].isFavorites = !isCancel
                }
            }
            mAdapter.notifyDataSetChanged()
        }
    }

    private fun initFailed() {
        binding.libCultureActivityMyCultureListEmptyView.setRefreshShow(true)
        binding.libCultureActivityMyCultureListEmptyView.setFailedType(FailedView.V2_DEFAULT_LOADING)
        binding.libCultureActivityMyCultureListEmptyView.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                binding.libCultureActivityMyCultureListRefreshView.autoRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if (mAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libCultureActivityMyCultureListEmptyView.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libCultureActivityMyCultureListEmptyView.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libCultureActivityMyCultureListEmptyView.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (mAdapter.itemCount == 0) {
                binding.libCultureActivityMyCultureListEmptyView.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }
}