package com.sisyphe.order.activity.shopping

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.login.event.LoginResultEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderActivityShoppingCartBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

@AndroidEntryPoint
@Route(path = Router.ActivityScope.shoppingCart, name = "新版购物车")
class ShoppingCartActivity : AppCompatActivity() {

    private lateinit var mainBinding: LibOrderActivityShoppingCartBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setStatusBarColor(android.R.color.white)
        statusBarLightModeFullScreen()

        EventBus.getDefault().register(this)

        mainBinding = LibOrderActivityShoppingCartBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        initFragment(savedInstanceState)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: LoginResultEvent) {
        if (event.resultCode != 0) {
            finish()
        }
    }


    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    private fun initFragment(savedInstanceState: Bundle?) {
        if (null == savedInstanceState) {
            supportFragmentManager.beginTransaction()
                .add(
                    R.id.lib_order_activity_shopping_cart_container,
                    ARouter.getInstance()
                        .build(Router.FragmentScope.shoppingCartFragment)
                        .withBoolean(CommonConstant.FragmentKey.IS_IN_ACTIVITY, true)
                        .navigation() as Fragment
                )
                .commit()
        }
    }
}