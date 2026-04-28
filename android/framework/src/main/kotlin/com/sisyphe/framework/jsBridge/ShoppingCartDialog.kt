package com.sisyphe.framework.jsBridge

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.event.AddShoppingCartEvent
import com.sisyphe.framework.event.ShoppingCartOfNewAddEvent
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.Glue
import org.greenrobot.eventbus.EventBus

@Route(path = "/framework/shoppingCartDialog")
class ShoppingCartDialog : AppCompatActivity() {

    @Autowired(name = "spuCode")
    lateinit var spuCode: String

    @Autowired(name = "skuCode")
    lateinit var skuCode: String

    @Autowired(name = Glue.productDetailDialog)
    @JvmField
    var skuBottomSheetGlue: IProductDetailDialogGlue? = null

    private val productViewModel: ProductViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)

//        skuBottomSheetGlue?.glue(
//            dialogEntrance = IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//            spuCode = spuCode,
//            sourceName = "文章页",
//            fm = supportFragmentManager
//        ) {
//            setSkuCode(skuCode)
//            setProductViewModel(productViewModel)
//            setShoppingCartViewModel(shoppingCartViewModel)
//            setOnAddShoppingCartListener { aBoolean, count->
//                if (aBoolean) {
//                    EventBus.getDefault().post(AddShoppingCartEvent())
//                    EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
////                    toast(resources.getString(R.string.lib_read_add_car_success))
//                } else {
////                    toast(resources.getString(R.string.lib_read_add_car_fail))
//                }
//
//                finish()
//            }
//        }

        GaugeSelectorDialog().open(
            supportFragmentManager,
            skuCode = skuCode,
            spuCode = spuCode,
            usageChannel = "CART",
            onAddShoppingCartListener = object : OnAddShoppingCartListenerCallback {
                override fun onAddShoppingCartListener(
                    isSuccess: Boolean,
                    count: Int
                ) {
                    if (isSuccess) {
                        EventBus.getDefault().post(AddShoppingCartEvent())
                        EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
                    }
                    finish()
                }
            }
        )
    }
}