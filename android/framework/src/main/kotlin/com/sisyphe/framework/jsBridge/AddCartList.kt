package com.sisyphe.framework.jsBridge

import android.view.View
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.js.register.annotation.JsRegister
import com.sisyphe.framework.IOneKeyAddCartDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.webview.api.JsApi
import com.sisyphe.webview.api.base.BaseSISWeb
import com.sisyphe.webview.api.param.JsCallParam
import org.json.JSONObject

@JsRegister
class AddCartList : JsApi() {

    init {
        ARouter.getInstance().inject(this)
    }

    @Autowired(name = Glue.oneKeyAddCartDialog)
    lateinit var oneClickAddCartDialogGlue: IOneKeyAddCartDialogGlue

    override fun <T : View, S> handle(webView: BaseSISWeb<T, S>, jsCallParam: JsCallParam) {
        val params = jsCallParam.paramStr
        if (params.isNotEmpty()) {
            val productSpuCodeList = ArrayList<String>()
            val jsonObject = JSONObject(params.urlDecode())
            val jsonArr = jsonObject.optJSONArray("spuCodeList")
            for (i in 0 until (jsonArr?.length() ?: 0)) {
                val spuCode = jsonArr?.optString(i)
                spuCode?.let { productSpuCodeList.add(it) }
            }
            if (productSpuCodeList.size > 0 && webView.context is AppCompatActivity) {
                oneKeyPurchase(productSpuCodeList, webView.context as AppCompatActivity)
            }
        }
    }

    override fun method(): String {
        return this::class.java.simpleName.replaceFirstChar { it.lowercase() }
    }

    /**
     * 一键加购弹窗处理
     */
    private fun oneKeyPurchase(productSpuCodeList: ArrayList<String>, activity: AppCompatActivity) {
        LoginJumpUtils.isLoginJump(activity) {
            oneClickAddCartDialogGlue.open(
                fm = activity.supportFragmentManager, productSpuCodeList = productSpuCodeList, comeFromType = IOneKeyAddCartDialogGlue.ComeFromType.CUSTOM_PAGE
            )
        }
    }
}