package com.sisyphe.mirror

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MirrorDetailViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.WinWillHotThemeEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillHotThemeTagBinding
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillHotThemeTagItemBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.zhy.view.flowlayout.FlowLayout
import com.zhy.view.flowlayout.TagAdapter
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.winWillHotThemeTag, name = "问闻书店-热门主题-标题列表")
@AndroidEntryPoint
class WinWillHotThemeTagActivity : AppCompatActivity(), View.OnClickListener {

    private val mirrorWinWillViewModel: MirrorDetailViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String = ""

    private lateinit var mainBinding: LibMirrorActivityWinWillHotThemeTagBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibMirrorActivityWinWillHotThemeTagBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)
        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()
        ARouter.getInstance().inject(this)

        setClickListener()

        initFailed()
        onFailed(FailedView.V2_NO_DATA)

        requestHotTheme()
    }

    private fun setTags(tags: MutableList<WinWillHotThemeEntity>) {
        mainBinding.libMirrorActivityWinWillHotThemeTagFlow.adapter = object : TagAdapter<WinWillHotThemeEntity>(tags) {
            override fun getView(parent: FlowLayout?, position: Int, dataBean: WinWillHotThemeEntity?): View {
                val tagBinding = LibMirrorActivityWinWillHotThemeTagItemBinding.inflate(LayoutInflater.from(this@WinWillHotThemeTagActivity), parent, false)
                if (dataBean != null) {
                    tagBinding.libMirrorActivityWinWillHotThemeTagItem.apply {
                        text = dataBean.tagName
                        isSelected = dataBean.isSelected
                    }
                }
                return tagBinding.root
            }
        }
        var lastClickTimeMillis = 0L
        mainBinding.libMirrorActivityWinWillHotThemeTagFlow.setOnTagClickListener { view, position, parent ->
            val currentMillis = System.currentTimeMillis()
            if (currentMillis - lastClickTimeMillis > 500) {
                lastClickTimeMillis = currentMillis
                tags.forEach { tag -> tag.isSelected = false }
                val tag = tags[position]
                tag.let {
                    it.isSelected = true
                    mainBinding.libMirrorActivityWinWillHotThemeTagFlow.adapter.notifyDataChanged()
                }
                // 跳转到热门主题商品列表
                ARouter.getInstance().build(Router.ActivityScope.mirrorWinWillProducts)
                    .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.ActivityScope.winWillHotTheme)
                    .withString(CommonConstant.BundleKey.CATEGORY_TYPE, "3")
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, tag.tagName)
                    .withString(CommonConstant.BundleKey.MIRROR_TAG_CODE, tag.tagCode)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                    .navigation()
            }
            true
        }
    }

    private fun setClickListener() {
        mainBinding.libMirrorActivityWinWillHotThemeTagTitleBarBack.setRepeatClickListener(this)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.lib_mirror_activity_win_will_hot_theme_tag_title_bar_back -> {
                finish()
            }
        }
    }

    /**
     * 获取热门主题分类数据（仅仅用于显示热门主题标题和请求热门主题商品的code）
     * 一次请求全部热门主题数据（大概50条，每次随机取10条）
     */
    private fun requestHotTheme() {
        mirrorWinWillViewModel.getMirrorWinWillHotTheme().observe(this) {
            if (it.response != null) {
                val hotThemes = it?.response?.data ?: mutableListOf()
                setTags(hotThemes)

                if (hotThemes.size == 0) {
                    onFailed(FailedView.V2_NO_DATA)
                } else {
                    onFailed(FailedView.FAILED_NORMAL)
                }

            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }


    private fun initFailed() {
        mainBinding.libMirrorActivityWinWillHotThemeTagFail.setRefreshShow(true)
        mainBinding.libMirrorActivityWinWillHotThemeTagFail.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                //无网络时，按钮刷新界面数据
                requestHotTheme()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            mainBinding.libMirrorActivityWinWillHotThemeTagFail.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (mainBinding.libMirrorActivityWinWillHotThemeTagFlow.adapter?.count == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    mainBinding.libMirrorActivityWinWillHotThemeTagFail.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    mainBinding.libMirrorActivityWinWillHotThemeTagFail.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                mainBinding.libMirrorActivityWinWillHotThemeTagFail.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }

}