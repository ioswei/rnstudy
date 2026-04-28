package com.sisyphe.mirror

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MirrorDetailViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.WinWillHotThemeEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.mirror.adapter.WinWillHotThemeAdapter
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillHotThemeBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.winWillHotTheme, name = "问闻书店-热门主题")
@AndroidEntryPoint
class WinWillHotThemeActivity : AppCompatActivity(), View.OnClickListener {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private val mirrorDetailViewModel: MirrorDetailViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String = ""

    private var synRequestCount: Int = 0

    private lateinit var mainBinding: LibMirrorActivityWinWillHotThemeBinding
    private val mHotThemeAdapter by lazy { WinWillHotThemeAdapter(stationCode) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibMirrorActivityWinWillHotThemeBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)
        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()
        ARouter.getInstance().inject(this)

        initView()
        setClickListener()

        initFailed()

        requestHotTheme()
    }

    private fun initView() {
        val mLayoutManager =
            LinearLayoutManager(this@WinWillHotThemeActivity, LinearLayoutManager.VERTICAL, false)
        mLayoutManager.isSmoothScrollbarEnabled = true
        mLayoutManager.isAutoMeasureEnabled = true
        mainBinding.libMirrorActivityWinWillHotThemeRecyclerView.apply {
            adapter = mHotThemeAdapter
            layoutManager = mLayoutManager
            isNestedScrollingEnabled = false
            setHasFixedSize(true)
        }
    }

    private fun setClickListener() {
        mainBinding.libMirrorActivityWinWillHotThemeTitleBarBack.setRepeatClickListener(this)
        mainBinding.libMirrorActivityWinWillHotThemeTitleBarMore.setRepeatClickListener(this)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.lib_mirror_activity_win_will_hot_theme_title_bar_back -> {
                finish()
            }

            R.id.lib_mirror_activity_win_will_hot_theme_title_bar_more -> {
                // 全部
                ARouter.getInstance().build(Router.ActivityScope.winWillHotThemeTag)
                    .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                    .navigation()
            }
        }
    }

    var startTime = 0L

    /**
     * 获取热门主题分类数据（仅仅用于显示热门主题标题和请求热门主题商品的code）
     * 一次请求全部热门主题数据（大概50条，每次随机取10条）
     */
    private fun requestHotTheme() {
        startTime = System.currentTimeMillis()
        mirrorDetailViewModel.getMirrorWinWillHotTheme().observe(this) {
            if (it.response != null) {
                val hotThemes = it?.response?.data ?: mutableListOf()
                val themeDatas = hotThemeDatas(hotThemes)
                synRequestCount = 0
                themeDatas.forEach { theme ->
                    val tagCode = theme.tagCode
                    requestProduct(tagCode, themeDatas)
                }

                if (hotThemes.size == 0) {
                    onFailed(FailedView.V2_NO_DATA)
                }

            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    private fun requestProduct(tagCode: String, themeDatas: MutableList<WinWillHotThemeEntity>) {
        if (stationCode.isNotEmpty()) {
            val request = MirrorProductRequest(
                type = 3,
                stationCode = stationCode,
                tagCode = tagCode,
                pageSize = 3
            )

            request.let { mRequest ->
                mirrorDetailViewModel.postStoreProducts(mRequest).observeForever {
                    synRequestCount += 1
                    // 站点门店信息
                    val products = it.response?.data?.records ?: mutableListOf()

                    themeDatas.forEach { theme ->
                        if (tagCode == theme.tagCode) {
                            theme.productInfos = products
                        }
                    }
                    if (synRequestCount == themeDatas.size) {
                        mHotThemeAdapter.setDatas(themeDatas)
                        onFailed(FailedView.FAILED_NORMAL)
                    }
                }
            }
        } else {
            trojan.warn("request stationCode is empty!")
        }
    }

    /**
     * 分页算法
     */
    private fun hotThemeDatas(allThemeDatas: MutableList<WinWillHotThemeEntity>): MutableList<WinWillHotThemeEntity> {

        val resultDatas = mutableListOf<WinWillHotThemeEntity>()
        val index = Poseidon.getString(CommonConstant.SpKey.ALLOW_SWTICH_TEN_HOT_THEME_INDEX, "0-9")
        //是否允许切换分页数据（只在APP重新启动，才会切换改变分页数据，处于后台恢复到前台，仍然展示原来的分页数据）
        val allowSwitch =
            Poseidon.getBoolean(CommonConstant.SpKey.ALLOW_SWTICH_TEN_HOT_THEME, false)

        val indexs = index.split("-")
        var startIndex = indexs[0].toInt()
        val lastIndex = indexs[1].toInt()
        var endIndex = lastIndex

        val len = allThemeDatas.size
        val totalIndex = len - 1
        if (allThemeDatas.size <= 0) {
            return resultDatas
        }
        //允许切换不同的加载数据
        if (allowSwitch) {
            startIndex = lastIndex + 1
            if (startIndex > totalIndex) {
                startIndex = 0
            }
            endIndex = startIndex + 9
            if (endIndex > totalIndex) {
                endIndex -= totalIndex + 1
            }
        }

        //处理极端情况，以下两种情况有可能是数据类目发送变化，需要重新循环轮询
        if (len < 10) {
            startIndex = 0
            endIndex = totalIndex
        } else if (startIndex > totalIndex || endIndex > totalIndex) {
            startIndex = 0
            endIndex = startIndex + 9
        }

        Poseidon.putBoolean(CommonConstant.SpKey.ALLOW_SWTICH_TEN_HOT_THEME, false)
        Poseidon.putString(
            CommonConstant.SpKey.ALLOW_SWTICH_TEN_HOT_THEME_INDEX,
            "$startIndex-$endIndex"
        )

        if (endIndex < startIndex) {
            for (i in startIndex..totalIndex) {
                resultDatas.add(allThemeDatas[i])
            }
            for (i in 0..endIndex) {
                resultDatas.add(allThemeDatas[i])
            }
        } else {
            for (i in startIndex..endIndex) {
                resultDatas.add(allThemeDatas[i])
            }
        }

        return resultDatas
    }

    private fun initFailed() {
        mainBinding.libMirrorActivityWinWillHotThemeFail.setRefreshShow(true)
        mainBinding.libMirrorActivityWinWillHotThemeFail.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                //这里刷新界面数据
                requestHotTheme()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            mainBinding.libMirrorActivityWinWillHotThemeFail.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (mainBinding.libMirrorActivityWinWillHotThemeRecyclerView.adapter?.itemCount == 0) {
                mainBinding.libMirrorActivityWinWillHotThemeFail.setFailedType(failType)
            } else {
                mainBinding.libMirrorActivityWinWillHotThemeFail.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }
}