package com.sisyphe.ui

import android.content.Context
import android.content.Intent
import android.widget.Toast
import com.geetest.onelogin.OneLoginHelper
import com.geetest.onelogin.listener.AbstractOneLoginListener
import com.poseidon.Poseidon
import com.sisyphe.authorization.Authorization
import com.sisyphe.authorization.api.ILoginApi
import com.sisyphe.authorization.impl.LoginApiImpl
import com.sisyphe.login.event.LoginInfoEvent
import com.sisyphe.ui.broadcast.CloseOneKeyReceiver
import com.troy.Trojan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import org.json.JSONObject

object OneKeyLoginUtils : CoroutineScope by MainScope(), ILoginApi by LoginApiImpl() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    @JvmOverloads
    fun init(context: Context, debug: Boolean = false) {
        OneLoginHelper.with()
            .setLogEnable(debug)
            .setRequestTimeout(8000, 8000)
            .init(context, Authorization.GEETEST_APPID)
            .register("")

        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(thirdPartEvent: ThirdPartEvent) {
        if ("404" == thirdPartEvent.code) {
            thirdPartBlock?.invoke(thirdPartEvent.message)
        } else if ("200" == thirdPartEvent.code) {
            block?.invoke(true)
        }
        OneLoginHelper.with().dismissAuthActivity()
    }

    /**
     * 判断是否预取号成功
     */
    fun isPreGetTokenResult(block: (Boolean) -> Unit) {
        if (Authorization.geetestEnable) {
            launch(Dispatchers.IO) {
                if (OneLoginHelper.with().isInitSuccess) {
                    val isSuccess = OneLoginHelper.with().isPreGetTokenResultValidate
                    withContext(Dispatchers.Main) {
                        block.invoke(isSuccess)
                    }
                } else {
                    withContext(Dispatchers.Main) {
                        trojan.debug("请先调用OneKeyLoginUtils.init初始化！")
                        block.invoke(false)
                    }
                }
            }
        } else {
            block.invoke(false)
        }
    }

    private var block: ((Boolean) -> Boolean)? = null
    private var thirdPartBlock: ((String) -> Boolean)? = null

    /**
     * 请求获取预取号对应的令牌
     * @param oneKeyThemeConfig 场景页面
     * @param block 登录操作回调
     * @param cancelBlock 返回操作回调
     * @param switchBlock 切换登录方式操作回调
     * @param thirdPartBlock 三方登录操作回调
     */
    fun requestToken(
        context: Context,
        oneKeyThemeConfig: OneKeyThemeConfig = OneKeyLoginThemeConfig,
        block: (Boolean) -> Boolean,
        cancelBlock: () -> Boolean,
        switchBlock: () -> Boolean,
        thirdPartBlock: (String) -> Boolean
    ) {
        OneLoginHelper.with().requestToken(oneKeyThemeConfig.config(context) {
            this.block = block
            this.thirdPartBlock = thirdPartBlock
            ThirdPartUtils.thirdPartLogin()
        }, object : AbstractOneLoginListener() {

            override fun onResult(p0: JSONObject?) {
                val code = p0?.optInt("status")
                if (200 == code) {
                    p0.convert {
                        val authCode = it?.authCode
                        val processId = it?.processId
                        val token = it?.token
                        if (null != authCode && null != processId && null != token) {
                            oneKeySignIn(authCode, processId, token,
                                success = {
                                    Poseidon.putString("AUTHORIZATION", Poseidon.getString(Authorization._TOKEN))
                                    OneLoginHelper.with().register(Authorization.GEETEST_APPID)
                                    // 第一次登录，跳转用户信息编辑页
                                    loginInfoCheck(
                                        success = { userLoginInfoResponse ->
                                            val isFirstLogin = userLoginInfoResponse.data.isFirstLogin
                                            if (isFirstLogin) {
                                                EventBus.getDefault().postSticky(LoginInfoEvent(0))
                                            } else {

                                            }
                                            if (block.invoke(true)) {
                                                OneLoginHelper.with().dismissAuthActivity()
                                            }
                                        },
                                        failure = { _, _ ->
                                            if (block.invoke(true)) {
                                                OneLoginHelper.with().dismissAuthActivity()
                                            }
                                        })
                                },
                                failure = { code, msg ->
                                    if ("401" == code) {
                                        OneLoginHelper.with().stopLoading()
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    } else {
                                        if (block.invoke(false)) {
                                            OneLoginHelper.with().dismissAuthActivity()
                                        }
                                    }
                                })
                        } else {
                            if (block.invoke(false)) {
                                OneLoginHelper.with().dismissAuthActivity()
                            }
                        }
                    }
                }
            }

            override fun onSwitchButtonClick() {
                if (switchBlock.invoke()) {
                    super.onSwitchButtonClick()
                }
            }

            override fun onBackButtonClick() {
                if (cancelBlock.invoke()) {
                    super.onBackButtonClick()
                }
            }
        })
    }

    fun closeOneKeyDialog(context: Context) {
        context.sendBroadcast(Intent(context, CloseOneKeyReceiver::class.java).apply {
            action = "com.sisyphe.ui.Intent_ACTION_CLOSE_ONE_KEY"
        })
    }

    fun destroy() {
        EventBus.getDefault().unregister(this)
    }
}