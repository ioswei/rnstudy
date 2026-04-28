package com.sisyphe.order

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.material3.MaterialTheme
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
//@Route(path = Router.ActivityScope.shoppingCart, name = "新版购物车")
class NewShoppingCartActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        statusBarLightMode()
        setStatusBarColor(android.R.color.white)
        setContent {
            MaterialTheme {
                ShoppingCartLayoutScaffold(
                    topBar = {
                        ShoppingCartTopComponent()
                    },
                    bottomBar = {
                        ShoppingCartBottomComponent()
                    }
                ) {
                    ShoppingCardContentComponent()
                }
            }
        }
    }
}