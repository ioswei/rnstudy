package com.sisyphe.culture.activity.jsBridge

import android.content.Context
import android.text.TextUtils
import android.util.Log
import android.webkit.JavascriptInterface
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.IProductDetailDialogGlue
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.event.AddShoppingCartEvent
import com.sisyphe.framework.event.ShoppingCartOfNewAddEvent
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.view.hybrid.JsBridge
import com.sisyphe.gauge.selector.GaugeSelectorDialog
import com.sisyphe.gauge.selector.GaugeSelectorDialog.OnAddShoppingCartListenerCallback
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.toolkit.urlDecode
import com.troy.Trojan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject

class JsIntegration(
    val context: Context,
    val shoppingCartViewModel: ShoppingCartViewModel,
    val productViewModel: ProductViewModel,
    val skuBottomSheetGlue: IProductDetailDialogGlue,
    val supportFragmentManager: FragmentManager
) : JsBridge, CoroutineScope by MainScope() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    @JavascriptInterface
    fun addCart(content: String?) {
        sendMessage(0, content)
    }

    @JavascriptInterface
    fun toDetail(content: String?) {
        sendMessage(1, content)
    }

    @JavascriptInterface
    fun buyAll(content: String?) {
        sendMessage(2, content)
    }

    @JavascriptInterface
    fun bookToastMessage(content: String?) {
        sendMessage(3, content)
    }

    @JavascriptInterface
    fun articleClassify(content: String?) {
    }

    @JavascriptInterface
    fun lookBooks(content: String?) {
        sendMessage(5, content)
    }

    @JavascriptInterface
    fun explodeVideoPlay(content: String?) {
        sendMessage(6, content)
    }

    @JavascriptInterface
    fun DetailPageHeight(content: String?) {
        Log.d("TAG", "DetailPageHeight: $content")
    }

    /**
     * 视频曝光事件   {type, videoCounter}
     */
    @JavascriptInterface
    fun explodeVideoData(content: String?) {
        sendMessage(7, content)
    }

    /**
     * 链接和卡片事件{type,spuCode,articleId, link}
     */
    @JavascriptInterface
    fun explodeDetailsData(content: String?) {
        sendMessage(8, content)
    }

    private fun sendMessage(want: Int, content: String?) {
        launch {
            when (want) {
                0 -> {
                    webAddCart(content)
                }

                1 -> {
                    webToDetail(content)
                }

                3 -> {
                    webBookToastMessage(content)
                }

                5 -> {
                    webLookBooks(content)
                }

                6 -> {
                    /*视频点击播放，用于友盟同i*/
                    webVideoPlay(content)
                }

                7 -> {
                    explodeVideo(content)
                }

                8 -> {
                    explodeDetails(content)
                }
            }
        }
    }

    /**
     * web点击-添加购物车
     */
    private suspend fun webAddCart(content: String?) {
        withContext(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                val jsonObject = JSONObject(content.urlDecode())
                if (TextUtils.isEmpty(Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION))) {
                    withContext(Dispatchers.Main) {
                        LoginJumpUtils.oneKeyLogin(context)
                    }
                } else {
                    try {
                        val spuCode = jsonObject.optString("spuCode")
                        withContext(Dispatchers.Main) {


                            GaugeSelectorDialog().open(
                                supportFragmentManager,
                                spuCode = spuCode,
                                usageChannel = "CART",
                                onAddShoppingCartListener = object :
                                    OnAddShoppingCartListenerCallback {
                                    override fun onAddShoppingCartListener(
                                        isSuccess: Boolean,
                                        count: Int
                                    ) {
                                        if(isSuccess){
                                            EventBus.getDefault().post(AddShoppingCartEvent())
                                            EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
                                            context.toast("已加入购物车")
                                        }else{
                                            context.toast("加入购物车失败")
                                        }
                                    }
                                }
                            )


//                            skuBottomSheetGlue.glue(
//                                IProductDetailDialogGlue.DialogEntrance.ENTRANCE_PRODUCT_LIST_ADD_SHOPPING_CART,
//                                spuCode = spuCode,
//                                fm = supportFragmentManager,
//                                sourceName = "文化活动详情页"
//                            ) {
//                                setProductViewModel(productViewModel)
//                                setShoppingCartViewModel(shoppingCartViewModel)
//                                setOnAddShoppingCartListener { aBoolean, count ->
//                                    if (aBoolean) {
//                                        EventBus.getDefault().post(AddShoppingCartEvent())
//                                        EventBus.getDefault().post(ShoppingCartOfNewAddEvent(true))
//                                        context.toast("已加入购物车")
//                                    } else {
//                                        context.toast("加入购物车失败")
//                                    }
//                                }
//                            }
                        }
                    } catch (e: Exception) {
                    }
                }
            }
        }
    }

    /**
     * web点击-进入详情
     */
    private suspend fun webToDetail(content: String?) {
        withContext(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                val jsonObject = JSONObject(content.urlDecode())
                try {
                    val style = jsonObject.optString("style") ?: ""
                    val status = jsonObject.optString("status") ?: ""
                    val articleId = jsonObject.optString("articleId") ?: ""
                    val spuCode = jsonObject.optString("spuCode") ?: ""
                    val type = jsonObject.optString("type") ?: ""
                    // 点击类型：1链接，非1都是卡片
                    val link = jsonObject.optString("link") ?: ""

                    if (style == "") {
                        jumpGoodsDetails(
                            spuCode = spuCode,
                            sourceFrom = "文化活动详情页",
                        )
                        /*详情商品点击*/
                        val index = jsonObject.optString("index") ?: ""
                        withContext(Dispatchers.Main) {
                        }
                    } else {
                        when (status) {
                            //已删除
                            "5" -> {
                                withContext(Dispatchers.Main) {
                                    context.toast("此内容已被删除")
                                }
                            }
                            //已发布
                            "4" -> {
                                withContext(Dispatchers.Main) {
                                    ARouter.getInstance()
                                        .build(Router.ActivityScope.bookListDetail)
                                        .withString(CommonConstant.Args.ARTICLE_ID, articleId)
                                        .withString(CommonConstant.BundleKey.PRODUCT_SOURCE_FROM, "文化活动详情页")
                                        .navigation()
                                }
                                val index = jsonObject.optString("index") ?: ""
                            }

                            else -> {
                                withContext(Dispatchers.Main) {
                                    context.toast("此内容已被作者撤回")
                                }
                            }
                        }
                    }
                } catch (e: Exception) {
                    trojan.exception(e)
                }
            }
        }
    }

    /**
     * web点击-toast提示
     */
    private suspend fun webBookToastMessage(content: String?) {
        withContext(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                val jsonObject = content.urlDecode()
                withContext(Dispatchers.Main) {
                    context.toast(String.format("%s", jsonObject))
                }
            }
        }
    }

    /**
     * web点击-展开看看
     */
    private suspend fun webLookBooks(content: String?) {
        withContext(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                val jsonObject = content.urlDecode()
                withContext(Dispatchers.Main) {
                }
            }
        }
    }

    /**
     * web点击-文章内视频播放
     */
    private suspend fun webVideoPlay(content: String?) {
        withContext(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                try {
                    val jsonObject = content.urlDecode()
                    val index = JSONObject(jsonObject).getString("videoCounter")
                    val activityId = JSONObject(jsonObject).getString("activityId")
                    withContext(Dispatchers.Main) {}
                } catch (e: Exception) {
                }
            }
        }
    }

    /**
     * web点击-文章内视频播放
     */
    private suspend fun explodeVideo(content: String?) {
        withContext(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                try {
                    val jsonObject = content.urlDecode()
                    // type 文章1 活动2
                    val type = JSONObject(jsonObject).getString("type")
                    val spuCode = JSONObject(jsonObject).getString("spuCode")
                    val articleId = JSONObject(jsonObject).getString("articleId")
                    //  1链接 ，非1都是卡片
                    val link = JSONObject(jsonObject).getString("link")
                    withContext(Dispatchers.Main) {}
                } catch (ignore: Exception) {
                }
            }
        }
    }

    /**
     * web点击-文章内视频播放
     */
    private suspend fun explodeDetails(content: String?) {
        withContext(Dispatchers.IO) {
            if (true == content?.isNotEmpty()) {
                try {
                    val jsonObject = content.urlDecode()
                    // type 文章1 活动2
                    val type = JSONObject(jsonObject).getString("type")
                    val index = JSONObject(jsonObject).getString("videoCounter")
                    withContext(Dispatchers.Main) {}
                } catch (ignore: Exception) {
                }
            }
        }
    }
}