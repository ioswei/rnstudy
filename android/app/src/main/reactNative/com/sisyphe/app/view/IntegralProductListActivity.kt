package com.sisyphe.app.view

import android.os.Bundle
import androidx.compose.ui.graphics.Color
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.app.component.ReactNativeActivityComponent

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.gaea.pojo.user.response.UserIntegralShoppingBagListResponse
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.pick

@Route(path = Router.ReactNativeScope.INTEGRAL_PRODUCT_LIST, name = "积分商品列表")
class IntegralProductListActivity : ReactNativeActivityComponent() {

    @Autowired(name = CommonConstant.BundleKey.MODULE_PARAMS)
    lateinit var moduleParamsForRN: ArrayList<UserIntegralShoppingBagListResponse.ShoppingBagListInfo>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarLightMode()
        setStatusBarColor(android.R.color.white)
    }

    override fun getParamsBundle(): Bundle {
        val arrayList = moduleParamsForRN.pick {
            Bundle().apply {
                putDouble("needValue", it.stateInfoDTO?.needValue ?: 0.0)
                putInt("number", it.number)
                putString("productCode", it.productCode)
                putString("productImg", it.productImgList.firstOrNull() ?: "")
                putString("productType", it.productType)
                putString("productName", it.productName)
                putString("ruleId", it.stateInfoDTO?.ruleId?.toString())
            }
        }
        return Bundle().apply {
            putParcelableArrayList("list", arrayList)
        }
    }
}