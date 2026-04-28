package com.sisyphe.mirror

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
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mirror.event.MirrorDetailEntranceEvent
import com.sisyphe.mirror.view.MirrorTabNaviView
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityStoreTravelBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

/**
 * 上海世茂广场店
 */
@Route(path = Router.ActivityScope.travelStoreHome, name = "上海世茂店")
@AndroidEntryPoint
class TravelStoreActivity : AppCompatActivity() {

    @Inject
    lateinit var viewModel: MirrorDetailViewModel

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String = ""

    @Autowired(name = CommonConstant.BundleKey.JUMP_MIRROR_FROM)
    @JvmField
    var jumpMirrorFrom: StoreInfoEntity.MirrorFrom = StoreInfoEntity.MirrorFrom.NORMAL

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private val fragments = mutableListOf<Fragment>()

    private var currentFragment: Fragment = Fragment()

    private lateinit var mainBinding: LibMirrorActivityStoreTravelBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibMirrorActivityStoreTravelBinding.inflate(layoutInflater)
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
                MirrorEnum.Tab2WinEnum.WIN_STORE.index -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.TradeIndexFragment)
                        .withSerializable(CommonConstant.BundleKey.JUMP_MIRROR_FROM, jumpMirrorFrom)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .navigation() as Fragment
                }

                MirrorEnum.Tab2WinEnum.WIN_PRODUCT.index -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.winWillStoreAllProductFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withInt(CommonConstant.BundleKey.STORE_CURRENT_TYPE, MirrorEnum.StoreTypeEnum.TRAVEL.type)
                        .navigation() as Fragment
                }

                MirrorEnum.Tab2WinEnum.WIN_CATEGORY.index -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.winWillstoreCategoryFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, Router.ActivityScope.travelStoreHome)
                        .navigation() as Fragment
                }

                MirrorEnum.Tab2WinEnum.WIN_DYNAMIC.index -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.winWillStoreDynamicFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_TYPE, Router.ActivityScope.travelStoreHome)
                        .navigation() as Fragment
                }

                else -> {
                    Fragment()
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
            transaction.add(R.id.lib_mirror_activity_shanghai_trade_container, targetFragment, targetFragment.javaClass.name)
        } else {
            transaction
                .hide(currentFragment)
                .show(targetFragment)
        }
        currentFragment = targetFragment
        transaction.commit()
    }

    /**
     * 设置底部tab导航切换监听
     */
    private fun setTabNaviListener() {
        val tabBar = mainBinding.libMirrorActivityShanghaiTradeTabBar
        tabBar.setTabBar(MirrorEnum.StoreTypeEnum.TRAVEL, object : MirrorTabNaviView.TabNaviListener {
            override fun onTabNaviSelected(position: Int) {
                switchFragment(fragments[position])
            }
        })
    }
}