package com.sisyphe.market.activity

import android.annotation.SuppressLint
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.widget.GeneralSearchBarView
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityFragmentHomeCulturalBinding
import com.sisyphe.market.event.AppbarOffsetEvent
import com.sisyphe.framework.trackLambda
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@Route(path = Router.ActivityScope.culturalMuseumActivity, name = "文创馆")
@AndroidEntryPoint
class CulturalActivity : AppCompatActivity() {

    private lateinit var binding: LibMarketActivityFragmentHomeCulturalBinding

    private val culturalFragment by lazy {
        ARouter.getInstance().build(Router.FragmentScope.marketCulturalFragment)
            .navigation() as Fragment
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityFragmentHomeCulturalBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ARouter.getInstance().inject(this)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        systemBarAppearance {
            statusBarColor(Color.WHITE)
            navigationBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        initView()


    }

    override fun onResume() {
        super.onResume()
        trackLambda("CCStorePageView")
    }

    @SuppressLint("CommitTransaction")
    private fun initView() {
        try {
            if (supportFragmentManager.beginTransaction().isEmpty) {
                supportFragmentManager.beginTransaction()
                    .add(R.id.lib_market_activity_fragment_home_cultural_container, culturalFragment)
                    .commit()
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        binding.libMarketActivityFragmentHomeCulturalTitleBar.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                topMargin = com.pocket.doraemon.statusBarHeight()
            }
        }
        binding.libMarketActivityFragmentHomeCulturalSearch.apply {
            setSearchBar(
                pageType = GeneralSearchBarView.PageType.Culture,
                activity = activity,
                isPreClick = true
            )
            setSearchAlpha(0f)
            setShopCartVisibility(View.VISIBLE)
        }
        binding.libMarketActivityFragmentHomeCulturalBack.setRepeatClickListener { finish() }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any) {
        if (event is AppbarOffsetEvent) {
            val verticalOffset = kotlin.math.abs(event.verticalOffset)
            val searchBarHeight = binding.libMarketActivityFragmentHomeCulturalSearch.getSearchHeight() * 2
            val percentage = if (searchBarHeight == 0) {
                0f
            } else if (verticalOffset > searchBarHeight) {
                1f
            } else {
                verticalOffset.toFloat() / searchBarHeight.toFloat()
            }
            binding.libMarketActivityFragmentHomeCulturalSearch.setSearchAlpha(percentage)
            binding.libMarketActivityFragmentHomeCulturalTitle.alpha = 1f - percentage * 5f
        }
    }

    override fun onDestroy() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onDestroy()
    }
}