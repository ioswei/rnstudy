package com.sisyphe.mirror.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.statusBarHeight

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillStoreCategoryBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint

/**
 * 概念店全部分类页面
 */
@Route(path = Router.ActivityScope.winWillStoreCategoryActivity, name = "概念店全部分类页面")
@AndroidEntryPoint
class WinWillStoreCategoryActivity : AppCompatActivity() {

    private lateinit var binding: LibMirrorActivityWinWillStoreCategoryBinding

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    lateinit var categoryCode: String

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_NAME)
    lateinit var categoryName: String

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    lateinit var stationCode: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMirrorActivityWinWillStoreCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.black)
        statusBarDarkModeFullScreen()

        ARouter.getInstance().inject(this)

        binding.libMirrorActivityWinWillStoreCategoryNavBack.setOnClickListener { onBackPressed() }
        binding.libMirrorActivityWinWillStoreCategoryActionBar.layoutParams = ConstraintLayout.LayoutParams(0, 44.roundPx()).apply {
            leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
            rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
            topToTop = ConstraintLayout.LayoutParams.PARENT_ID
            setMargins(0, statusBarHeight(), 0, 0)
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        initFragment(savedInstanceState)
    }

    private fun initFragment(savedInstanceState: Bundle?) {
        if (null == savedInstanceState) {
            supportFragmentManager.beginTransaction()
                .add(
                    R.id.lib_mirror_activity_win_will_store_category_root,
                    ARouter.getInstance()
                        .build(Router.FragmentScope.winWillstoreCategoryFragment)
                        .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, categoryCode)
                        .withString(CommonConstant.BundleKey.CATEGORY_NAME, categoryName)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withString(CommonConstant.BundleKey.SHOW_SEARCH_BAR, "")
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, Router.ActivityScope.winWillStoreHome)
                        .navigation() as Fragment
                )
                .commit()
        }
    }
}