package com.sisyphe.login.util

import android.content.Context
import android.preference.PreferenceManager
import com.geetest.sdk.GT3ConfigBean
import com.geetest.sdk.GT3ErrorBean
import com.geetest.sdk.GT3GeetestUtils
import com.geetest.sdk.GT3Listener
import com.geetest.sdk.utils.GT3ServiceNode
import com.sisyphe.authorization.SmsCode
import com.troy.Trojan
import org.json.JSONObject

class GeetestUtils {
    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    var gt3ConfigBean: GT3ConfigBean? = null
    var gt3GeetestUtils: GT3GeetestUtils? = null
    var geettestType: SmsCode? = null

    fun geetestInit(context: Context, apiListener: GeettestAPIListener) {
        // 请在 onCreate 方法里初始化以获取足够手势数据来保证第一轮验证成功率
        gt3GeetestUtils = GT3GeetestUtils(context)
        // 配置 GT3ConfigBean 文件, 也可在调用 startCustomFlow 方法前处理
        gt3ConfigBean = GT3ConfigBean()
        // 设置验证模式, 1: bind, 2: unbind
        gt3ConfigBean?.pattern = 1
        val preferences = PreferenceManager.getDefaultSharedPreferences(context)
        // 设置回退键是否 DismissDialog, 默认 Dismiss
        gt3ConfigBean?.isUnCanceledOnTouchKeyCodeBack = preferences.getBoolean("settings_switch_key_back", true)
        // 设置点击灰色区域是否 DismissDialog, 默认 Dismiss
        gt3ConfigBean?.isCanceledOnTouchOutside = preferences.getBoolean("settings_switch_background", true)
        // 设置语言, 如果为 null 则使用 Activity 默认语言
        gt3ConfigBean?.lang = preferences.getString("settings_language", null)
        // 设置加载 WebView 超时时间, 单位 ms, 默认10000, 仅且 WebView 加载静态文件超时，不包括之前的 https 请求
        gt3ConfigBean?.timeout = 1000
        // 设置 WebView 内部 H5 页面请求超时, 单位 ms, 默认 10000
        gt3ConfigBean?.webviewTimeout = 1000
        // 设置验证服务集群节点, 默认为中国节点, 使用其他节点需要相应配置, 否则无法使用验证
        gt3ConfigBean?.gt3ServiceNode = GT3ServiceNode.NODE_CHINA
        // 设置自定义 LoadingView
        //val gt3LoadImageView = GT3LoadImageView(getActivity())
        //gt3LoadImageView.iconRes = R.drawable.loading_test
        //gt3LoadImageView.loadViewWidth = 48 // 单位dp
        //gt3LoadImageView.loadViewHeight = 48 // 单位dp
        //gt3ConfigBean?.loadImageView = gt3LoadImageView
        // 设置回调监听
        gt3ConfigBean?.listener = object : GT3Listener() {
            /**
             * 验证码加载完成
             * @param duration 加载时间和版本等信息，为json格式
             */
            override fun onDialogReady(duration: String) {
                trojan.debug("GT3BaseListener-->onDialogReady-->$duration")
            }

            /**
             * 图形验证结果回调
             * @param code 1为正常 0为失败
             */
            override fun onReceiveCaptchaCode(code: Int) {
                trojan.debug("GT3BaseListener-->onReceiveCaptchaCode-->$code")
            }

            /**
             * 自定义api2回调
             * @param result，api2请求上传参数
             */
            override fun onDialogResult(result: String) {
                trojan.debug("GT3BaseListener-->onDialogResult-->$result")
                // 开启自定义api2逻辑
                try {
                    if (result.isNotEmpty()) {
                        gt3GeetestUtils?.showSuccessDialog()
                        JSONObject(result).apply {
                            val challenge = optString("geetest_challenge")
                            val seccode = optString("geetest_seccode")
                            val validate = optString("geetest_validate")

                            apiListener.getAPI2Params(challenge, seccode, validate)
                        }
                    } else {
                        gt3GeetestUtils?.showFailedDialog()
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                    gt3GeetestUtils?.showFailedDialog()
                }
            }

            /**
             * 统计信息，参考接入文档
             * @param result
             */
            override fun onStatistics(result: String) {
                trojan.debug("GT3BaseListener-->onStatistics-->$result")
            }

            /**
             * 验证码被关闭
             * @param num 1 点击验证码的关闭按钮来关闭验证码, 2 点击屏幕关闭验证码, 3 点击返回键关闭验证码
             */
            override fun onClosed(num: Int) {
                trojan.debug("GT3BaseListener-->onClosed-->$num")
            }

            /**
             * 验证成功回调
             * @param result
             */
            override fun onSuccess(result: String) {
                trojan.debug("GT3BaseListener-->onSuccess-->$result")
                apiListener.onKeyBoard()
            }

            /**
             * 验证失败回调
             * @param errorBean 版本号，错误码，错误描述等信息
             */
            override fun onFailed(errorBean: GT3ErrorBean) {
                trojan.debug("GT3BaseListener-->onFailed-->$errorBean")
            }

            /**
             * 自定义api1回调
             */
            override fun onButtonClick() {
                apiListener.getAPI1Params()
            }
        }
        gt3GeetestUtils?.init(gt3ConfigBean)
    }

    fun setDealType(type: SmsCode) {
        geettestType = type
    }

    interface GeettestAPIListener {

        fun onKeyBoard() {}

        /**
         * 第一步，参数获取
         */
        fun getAPI1Params()

        /**
         * 第二步，自己需求逻辑
         */
        fun getAPI2Params(challenge: String, seccode: String, validate: String)
    }

    /**
     * 绕过极验监听回调
     */
    interface SimpleRequest2PassGeettestListener {
        /**
         * 绕开极验，直接执行
         */
        fun requestLogic2PassGeettest()
    }

    companion object {
        /**
         * 是否开启极体验验证功能
         * */
        const val isEnableGeetest = true

        fun requestGeetestShow(geetestUtils: GeetestUtils, listener: SimpleRequest2PassGeettestListener) {
            //  开启验证
            if (isEnableGeetest) {
                geetestUtils.gt3GeetestUtils?.startCustomFlow()
            } else {
                listener.requestLogic2PassGeettest()
            }
        }
    }
}