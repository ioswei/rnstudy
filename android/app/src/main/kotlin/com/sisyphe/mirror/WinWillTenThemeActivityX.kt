package com.sisyphe.mirror

import android.content.IntentFilter
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MirrorViewModel
import com.sisyphe.framework.NetChangeReceiver
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.gaea.entity.MirrorCategoryListRequest
import com.sisyphe.mirror.adapter.WinWillTenThemeAdapterX
import com.sisyphe.mirror.event.NetRecoveryEvent
import com.sisyphe.mirror.event.UnRegisterEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillTenThemeXBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus


@Route(path = Router.ActivityScope.winWillTenTheme, name = "问闻书店-十大主题")
@AndroidEntryPoint
class WinWillTenThemeActivityX : AppCompatActivity(), View.OnClickListener, NetChangeReceiver.NetChangeListener {

    private val mirrorViewModel: MirrorViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String = ""

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_NAME)
    @JvmField
    var categoryName: String = ""

    @Autowired(name = CommonConstant.BundleKey.INDEX)
    @JvmField
    var index: Int = 0

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    @JvmField
    var categoryCode: String = ""

    private var synRequestCount: Int = 0

    private var netBroadcastReceiver: NetChangeReceiver? = null

    private var scrollListener: RecyclerView.OnScrollListener? = null

    private lateinit var mainBinding: LibMirrorActivityWinWillTenThemeXBinding

    private val mTenThemeAdapter by lazy { WinWillTenThemeAdapterX(stationCode, index) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibMirrorActivityWinWillTenThemeXBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)
        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()
        ARouter.getInstance().inject(this)
        initNetWorkState()

        initView()
        monitorScrollChangedListener()
        setClickListener()

        initFailed()

        requestTenTheme()
    }

    private fun initNetWorkState() {
        netBroadcastReceiver = NetChangeReceiver()
        netBroadcastReceiver?.setNetChangeListener(this)
        //实例化IntentFilter对象
        val filter = IntentFilter()
        filter.addAction("android.net.conn.CONNECTIVITY_CHANGE")
        //注册广播接收
        registerReceiver(netBroadcastReceiver, filter)
    }

    private fun initView() {
        val mLayoutManager: LinearLayoutManager = object : LinearLayoutManager(this) {
            override fun generateDefaultLayoutParams(): RecyclerView.LayoutParams {
                return RecyclerView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
            }
        }
        mLayoutManager.isAutoMeasureEnabled = true
        mLayoutManager.reverseLayout = false
        mLayoutManager.orientation = LinearLayoutManager.VERTICAL
        mainBinding.libMirrorActivityWinWillTenThemeRecyclerView.apply {
            itemAnimator = null
            adapter = mTenThemeAdapter
            layoutManager = mLayoutManager
        }

        mainBinding.libMirrorActivityWinWillTenThemeToolbarTitle.text = categoryName
    }

    private fun monitorScrollChangedListener() {
        val translationHeight = 230.0f
        scrollListener = object : RecyclerView.OnScrollListener() {
            var mDy = 0
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                mDy += dy
                val offset = mDy / translationHeight
                mainBinding.libMirrorActivityWinWillTenThemeToolbarBg.alpha = offset
                mainBinding.libMirrorActivityWinWillTenThemeToolbarTitle.alpha = offset
            }
        }
        mainBinding.libMirrorActivityWinWillTenThemeRecyclerView.addOnScrollListener(scrollListener as RecyclerView.OnScrollListener)
    }

    private fun setClickListener() {
        mainBinding.libMirrorActivityWinWillTenThemeToolbarBack.setRepeatClickListener(this)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.lib_mirror_activity_win_will_ten_theme_toolbar_back -> {
                finish()
            }
        }
    }

    /**
     * 获取十大主题分类数据
     */
    private fun requestTenTheme() {
        if (!this.networkAvailable()) {
            /*没有网络*/
            mainBinding.libMirrorActivityWinWillTenThemeFail.setFailedType(FailedView.V2_NET_FAIL)

            isShowTitleBar(true)
            toast("网络不可用，请稍后再试")
        } else {
            mirrorViewModel.queryMirrorCategoryList(MirrorCategoryListRequest(stationCode = stationCode)).observe(this) {
                if (it.response != null) {
                    val tenThemes = it?.response?.data ?: mutableListOf()
                    val mTheme = screenTheme(tenThemes)
                    mTheme?.let { theme -> showThemeInfo(theme) }

                    synRequestCount = 0
                    if (mTheme == null || tenThemes.size == 0) {
                        onFailed(FailedView.V2_NO_DATA)
                    } else {
                        val themeDatas = mTheme.childList
                        themeDatas.let { mProducts -> mTenThemeAdapter.setDatas(mProducts) }
                        onFailed(FailedView.FAILED_NORMAL)
                    }
                } else {
                    onFailed(FailedView.V2_FAILED_FAIL)
                }
            }
        }
    }

    private fun showThemeInfo(theme: GoodsClassifyEntity) {
        val themeName = theme.categoryName
        mainBinding.libMirrorActivityWinWillTenThemeToolbarTitle.text = themeName
        mTenThemeAdapter.setThemeInfo(theme)
    }

    private fun screenTheme(themes: MutableList<GoodsClassifyEntity>): GoodsClassifyEntity? {
        themes.forEach { theme ->
            val themeCode = theme.categoryCode
            if (themeCode == categoryCode) {
                return theme
            }
        }
        return null
    }

    private fun initFailed() {
        mainBinding.libMirrorActivityWinWillTenThemeFail.setRefreshShow(true)
        mainBinding.libMirrorActivityWinWillTenThemeFail.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                //这里刷新界面数据
                requestTenTheme()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            mainBinding.libMirrorActivityWinWillTenThemeFail.setFailedType(FailedView.V2_NET_FAIL)
            isShowTitleBar(true)

            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if ((mainBinding.libMirrorActivityWinWillTenThemeRecyclerView.adapter?.itemCount ?: 0) <= 1) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    mainBinding.libMirrorActivityWinWillTenThemeFail.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    mainBinding.libMirrorActivityWinWillTenThemeFail.setFailedType(FailedView.V2_NO_DATA)
                }

                isShowTitleBar(true)
            } else {
                mainBinding.libMirrorActivityWinWillTenThemeFail.setFailedType(FailedView.FAILED_NORMAL)

                isShowTitleBar(false)
            }
        }
    }

    private fun isShowTitleBar(show: Boolean) {
        if (show) {
            scrollListener?.let {
                mainBinding.libMirrorActivityWinWillTenThemeRecyclerView.removeOnScrollListener(
                    it
                )
            }
            mainBinding.libMirrorActivityWinWillTenThemeToolbarTitle.text = categoryName
            mainBinding.libMirrorActivityWinWillTenThemeToolbarBg.alpha = 1f
            mainBinding.libMirrorActivityWinWillTenThemeToolbarTitle.alpha = 1f
        } else {
            scrollListener?.let {
                mainBinding.libMirrorActivityWinWillTenThemeRecyclerView.addOnScrollListener(
                    it
                )
            }
            mainBinding.libMirrorActivityWinWillTenThemeToolbarBg.alpha = 0f
            mainBinding.libMirrorActivityWinWillTenThemeToolbarTitle.alpha = 0f
        }
    }

    override fun onChangeListener(status: Int) {
        //网络变化通知
        if (status == -1) {
            //无网络
            //toast("无网络，网络连接失败...")
        } else {
            //有网络,通知未加载的数据加载数据
            EventBus.getDefault().post(NetRecoveryEvent(true))
        }
    }

    override fun onDestroy() {
        unregisterReceiver(netBroadcastReceiver)
        EventBus.getDefault().post(UnRegisterEvent())
        super.onDestroy()
    }
}