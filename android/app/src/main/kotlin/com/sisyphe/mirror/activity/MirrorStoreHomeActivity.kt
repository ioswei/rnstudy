package com.sisyphe.mirror.activity

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentTransaction
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MirrorViewModel
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mobile.R
import com.sisyphe.mirror.event.MirrorDetailEntranceEvent
import com.sisyphe.mirror.fragment.StoreDetailFragment
import com.sisyphe.mirror.view.MirrorTabNaviView
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.databinding.LibMirrorActivityMirrorStoreHomeBinding
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject


@Route(path = Router.ActivityScope.mirrorStoreHome, name = "标准门店首页")
@AndroidEntryPoint
class MirrorStoreHomeActivity : AppCompatActivity() {

    @Inject
    lateinit var viewModel: MirrorDetailViewModel

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String = ""

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_TYPE)
    @JvmField
    var stationType: StoreInfoEntity.StationType = StoreInfoEntity.StationType.GREEN

    @Autowired(name = CommonConstant.BundleKey.JUMP_MIRROR_FROM)
    @JvmField
    var jumpMirrorFrom: StoreInfoEntity.MirrorFrom = StoreInfoEntity.MirrorFrom.NORMAL

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private val fragments = mutableListOf<Fragment>()

    private var currentFragment: Fragment = Fragment()

    private lateinit var mainBinding: LibMirrorActivityMirrorStoreHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibMirrorActivityMirrorStoreHomeBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        enableEdgeToEdge(statusBarStyle = SystemBarStyle.auto(darkScrim = Color.TRANSPARENT, lightScrim = Color.TRANSPARENT, detectDarkMode = { true }))
        ARouter.getInstance().inject(this)

        initFragments()
        setTabNaviListener()

        if (LoginJumpUtils.isLoginJump(this, false)) {
            mirrorViewModel.recordMirrorStoreVisit(stationCode).observe(this) {
                it.response?.let {
                    EventBus.getDefault().post(MirrorDetailEntranceEvent())
                }
            }
        }
    }

    /**
     * 初始化Fragment对象
     */
    private fun initFragments() {
        for (i in 0 until 4) {
            val fragment = when (i) {
                MirrorEnum.Tab2MirrorEnum.MIRROR_STORE.index -> {
                    ARouter.getInstance().build(Router.FragmentScope.storeDetailFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withSerializable(CommonConstant.BundleKey.STORE_CURRENT_TYPE, stationType)
                        .withSerializable(CommonConstant.BundleKey.JUMP_MIRROR_FROM, jumpMirrorFrom)
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, Router.ActivityScope.mirrorStoreHome)
                        .navigation() as Fragment
                }

                MirrorEnum.Tab2MirrorEnum.MIRROR_PRODUCT.index -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.storeAllProductFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .navigation() as Fragment
                }

                MirrorEnum.Tab2MirrorEnum.MIRROR_CATEGORY.index -> {
                    ARouter.getInstance().build(Router.FragmentScope.storeCategoryFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_TYPE, ShareObject.MirrorType.NormalMirror.type)
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, Router.ActivityScope.mirrorStoreHome)
                        .navigation() as Fragment
                }

                MirrorEnum.Tab2MirrorEnum.MIRROR_DYNAMIC.index -> {
                    ARouter.getInstance().build(Router.FragmentScope.storeDynamicFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .navigation() as Fragment
                }

                else -> {
                    ARouter.getInstance().build(Router.FragmentScope.storeDetailFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withSerializable(CommonConstant.BundleKey.STORE_CURRENT_TYPE, stationType)
                        .navigation() as Fragment
                }
            }
            fragments.add(fragment)
        }
    }

    /**
     * TAB导航栏事务跳转Fragment
     */
    private fun switchFragment(targetFragment: Fragment) {
        val transaction: FragmentTransaction = supportFragmentManager
            .beginTransaction()
        if (!targetFragment.isAdded) {
            currentFragment.let { fragment -> transaction.hide(fragment) }
            transaction.add(R.id.lib_mirror_activity_mirror_store_home_container, targetFragment, targetFragment.javaClass.name)
        } else {
            transaction
                .hide(currentFragment)
                .show(targetFragment)
        }
        currentFragment = targetFragment
        transaction.commit()

        /**
         * 根据不同的Fragment改变不同的状态栏字体颜色
         */
        if (targetFragment is StoreDetailFragment) {
            statusBarDarkModeFullScreen()
        } else {
            statusBarLightModeFullScreen()
        }
    }

    /**
     * 设置底部tab导航切换监听
     */
    private fun setTabNaviListener() {
        val tabBar = mainBinding.libMirrorActivityMirrorStoreHomeTabBar
        tabBar.setTabBar(MirrorEnum.StoreTypeEnum.MIRROR, object : MirrorTabNaviView.TabNaviListener {
            override fun onTabNaviSelected(position: Int) {
                switchFragment(fragments[position])
            }
        })
    }
}