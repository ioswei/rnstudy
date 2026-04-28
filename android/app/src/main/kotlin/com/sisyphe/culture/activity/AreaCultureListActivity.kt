package com.sisyphe.culture.activity

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.CultureViewModel
import com.sisyphe.mobile.R
import com.sisyphe.culture.adapter.AreaCultureListAdapter
import com.sisyphe.mobile.databinding.LibCultureActivityAreaCultureListBinding
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.pojo.request.CityCultureActivityListRequest

import com.sisyphe.framework.networkAvailable
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getCityCultureListProtocol
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.areaCultureList, name = "地区文化活动列表")
class AreaCultureListActivity : AppCompatActivity() {

    lateinit var binding: LibCultureActivityAreaCultureListBinding

    private val cultureViewModel: CultureViewModel by viewModels()

    @Inject
    lateinit var mAdapter: AreaCultureListAdapter

    @Autowired(name = CommonConstant.BundleKey.CULTURE_ACTIVITY_CITY)
    @JvmField
    var cultureActivityCity: String? = "全国"

    private var pageIndex: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        binding = LibCultureActivityAreaCultureListBinding.inflate(this.layoutInflater)
        setContentView(binding.root)

        ARouter.getInstance().inject(this)

        initView()
        initData()
    }

    private fun initView() {
        binding.libCultureActivityAreaCultureListTitle.apply {
            setTitleContent(contentStr = "${cultureActivityCity?.replace("市", "")} 文化活动", fontSize = 18f)
            titleShareView(true)
            setClickBlock {
                when (it) {
                    NormalTitleView.CLICK_LEFT -> {
                        finish()
                    }

                    NormalTitleView.CLICK_RIGHT -> {
                        ShareNaviBarDialog(shareDataConverter(), true, this@AreaCultureListActivity) {}.apply {
                            isPosterShow = false
                            open()
                        }
                    }
                }
            }
        }
        binding.libCultureActivityAreaCultureListRefreshView.apply {
            setOnRefreshListener {
                getData(true)
            }
            setOnLoadMoreListener {
                getData()
            }
        }
        mAdapter.clickBlock = {
            when (it["type"]) {
            }
        }
        binding.libCultureActivityAreaCultureListRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@AreaCultureListActivity, RecyclerView.VERTICAL, false)
            adapter = mAdapter
        }

        initFailed()
    }

    private fun initData() {
        getData(true)
    }

    private fun getData(isFirstPage: Boolean = false) {
        if (isFirstPage) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        cultureViewModel.getCityCultureActivityList(
            CityCultureActivityListRequest(
                cityName = if (cultureActivityCity == "全国") {
                    ""
                } else {
                    cultureActivityCity?.replace("市", "")
                },
                pageNum = pageIndex
            )
        ).observe(this) {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    mAdapter.insertData(response.data.records)
                } else {
                    mAdapter.updateData(response.data.records)
                }
                onFailed(FailedView.FAILED_NORMAL)
                if (response.data.hasNextPage) {
                    binding.libCultureActivityAreaCultureListRefreshView.setEnableLoadMore(true)
                } else {
                    binding.libCultureActivityAreaCultureListRefreshView.setEnableLoadMore(false)
                }
            } ?: it.errorResponse?.let {
                onFailed(FailedView.FAILED_FAIL)
            }
            binding.libCultureActivityAreaCultureListRefreshView.apply {
                finishLoadMore()
                finishRefresh()
            }
        }
    }

    /**
     * 分享数据转换器
     */
    private fun shareDataConverter(): ShareObject {
        val mCoverBitmap = BitmapUtil.drawable2Bitmap(this, R.mipmap.lib_culture_ic_area_culture_list_share_cover)
        //处理分享链接
        val linkObject = ShareObject.LinkObject(
            "${cultureActivityCity}文化活动预告",
            "${cultureActivityCity}文化活动预告",
            "${cultureActivityCity}文化活动预告",
            "点击查看${cultureActivityCity}最近三个月的精彩文化活动",
            getCityCultureListProtocol(cultureActivityCity ?: "全国"),
            null,
            mCoverBitmap
        )

        val cityCultureListObject = ShareObject.CityCultureListObject(
            cityName = cultureActivityCity,
            title = "${cultureActivityCity}文化活动预告",
            description = "点击查看${cultureActivityCity}最近三个月的精彩文化活动",
        )

        val personalLetterObj = ShareObject.PersonalLetterObject(type = ShareObject.MessageType.CityCultureList, cityCultureListObject = cityCultureListObject)

        return ShareObject(
            stype = ShareEnum.SourceType.CITY_CULTURE_LIST,
            null,
            null,
            null,
            null,
            null,
            null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObj,
        )
    }

    private fun initFailed() {
        binding.libCultureActivityAreaCultureListEmptyView.apply {
            setFailedDataTips("该城市暂无文化活动")
            setViewBackGround(Color.parseColor("#00000000"))
            setRefreshShow(true)
            setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
                override fun onRefresh() {
                    binding.libCultureActivityAreaCultureListRefreshView.autoRefresh()
                }
            })
        }
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if ((binding.libCultureActivityAreaCultureListRecyclerView.adapter?.itemCount ?: 0) <= 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libCultureActivityAreaCultureListEmptyView.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libCultureActivityAreaCultureListEmptyView.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libCultureActivityAreaCultureListEmptyView.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if ((binding.libCultureActivityAreaCultureListRecyclerView.adapter?.itemCount ?: 0) <= 0) {
                binding.libCultureActivityAreaCultureListEmptyView.setFailedType(FailedView.V2_NET_FAIL)
            }
            toast("网络不可用，请稍后再试")
        }
    }
}