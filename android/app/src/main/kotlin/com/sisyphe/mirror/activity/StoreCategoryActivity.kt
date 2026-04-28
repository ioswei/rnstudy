package com.sisyphe.mirror.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityStoreCategoryBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

/**
 * 普通门店（除概念店）全部分类页面
 */
@Route(path = Router.ActivityScope.storeCategoryActivity, name = "普通门店（除概念店）全部分类页面")
@AndroidEntryPoint
class StoreCategoryActivity : AppCompatActivity() {

    private lateinit var binding: LibMirrorActivityStoreCategoryBinding

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    lateinit var categoryCode: String

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_NAME)
    lateinit var categoryName: String

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    lateinit var stationCode: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMirrorActivityStoreCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        binding.libMirrorActivityStoreCategoryNavBack.setOnClickListener { onBackPressed() }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        initFragment(savedInstanceState)
    }

    private fun initFragment(savedInstanceState: Bundle?) {
        if (null == savedInstanceState) {
            supportFragmentManager.beginTransaction()
                .add(
                    R.id.lib_mirror_activity_store_category_root,
                    ARouter.getInstance()
                        .build(Router.FragmentScope.storeCategoryFragment)
                        .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, categoryCode)
                        .withString(CommonConstant.BundleKey.CATEGORY_NAME, categoryName)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, Router.ActivityScope.mirrorStoreHome)
                        .withString(CommonConstant.BundleKey.SHOW_SEARCH_BAR, "")
                        .navigation() as Fragment
                )
                .commit()
        }
    }
}