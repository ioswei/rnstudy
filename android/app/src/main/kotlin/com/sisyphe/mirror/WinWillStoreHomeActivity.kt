package com.sisyphe.mirror

import android.graphics.Color
import android.os.Bundle
import android.view.View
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
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mirror.event.MirrorDetailEntranceEvent
import com.sisyphe.mirror.event.WinWillGuideEvent
import com.sisyphe.mirror.event.WinWillShoppingCartEvent
import com.sisyphe.mirror.view.MirrorTabNaviView
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillStoreHomeBinding
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.winWillStoreHome, name = "概念店首页")
@AndroidEntryPoint
class WinWillStoreHomeActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String = ""

    @Autowired(name = CommonConstant.BundleKey.QUESTION_CODE)
    @JvmField
    var questionCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.JUMP_MIRROR_FROM)
    @JvmField
    var jumpMirrorFrom: StoreInfoEntity.MirrorFrom = StoreInfoEntity.MirrorFrom.NORMAL

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private val fragments = mutableListOf<Fragment>()

    private var currentFragment: Fragment = Fragment()

    private lateinit var mainBinding: LibMirrorActivityWinWillStoreHomeBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibMirrorActivityWinWillStoreHomeBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        enableEdgeToEdge(statusBarStyle = SystemBarStyle.auto(darkScrim = Color.TRANSPARENT, lightScrim = Color.TRANSPARENT, detectDarkMode = { true }))

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        initFragments()
        setTabNaviListener()
        initGuide()

        if (LoginJumpUtils.isLoginJump(this, false)) {
            mirrorViewModel.recordMirrorStoreVisit(stationCode).observe(this) {
                it.response?.let {
                    EventBus.getDefault().post(MirrorDetailEntranceEvent())
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    fun onEventObserve(event: Any) {
        when (event) {
            is WinWillShoppingCartEvent -> {
            }

            is WinWillGuideEvent -> {
                mainBinding.maskBottom.visibility = View.GONE
                Poseidon.putBoolean(CommonConstant.SpKey.WIN_WILL_GUIDE_SHOW, false)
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
                        .build(Router.FragmentScope.winWillIndexFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withSerializable(CommonConstant.BundleKey.JUMP_MIRROR_FROM, jumpMirrorFrom)
                        .navigation() as Fragment
                }

                MirrorEnum.Tab2WinEnum.WIN_PRODUCT.index -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.winWillStoreAllProductFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withInt(CommonConstant.BundleKey.STORE_CURRENT_TYPE, MirrorEnum.StoreTypeEnum.WINWILL.type)
                        .navigation() as Fragment
                }

                MirrorEnum.Tab2WinEnum.WIN_CATEGORY.index -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.winWillstoreCategoryFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_TYPE, ShareObject.MirrorType.SuperMirror.type)
                        .withString(CommonConstant.BundleKey.SOURCE_FROM, Router.ActivityScope.winWillStoreHome)
                        .navigation() as Fragment
                }

                MirrorEnum.Tab2WinEnum.WIN_DYNAMIC.index -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.winWillStoreDynamicFragment)
                        .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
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
            transaction.add(R.id.lib_mirror_activity_win_store_home_container, targetFragment, targetFragment.javaClass.name)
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
        val tabBar = mainBinding.libMirrorActivityWinStoreHomeTabBar
        tabBar.setTabBar(MirrorEnum.StoreTypeEnum.WINWILL, object : MirrorTabNaviView.TabNaviListener {
            override fun onTabNaviSelected(position: Int) {
                switchFragment(fragments[position])
            }
        })
    }

    /**
     * 初始化引导
     */
    private fun initGuide() {
        if (questionCode != null && questionCode != "") {
            Poseidon.putString(CommonConstant.SpKey.MIRROR_QUESTION_CODE, questionCode)
        }
        // 新版本问闻书店已废弃引导图
        if (Poseidon.getBoolean(CommonConstant.SpKey.WIN_WILL_GUIDE_SHOW, false)) {
            mainBinding.maskBottom.visibility = View.VISIBLE
        } else {
            mainBinding.maskBottom.visibility = View.GONE
        }
    }
}