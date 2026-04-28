package com.sisyphe.framework.dialog

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.text.Editable
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.TextWatcher
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.widget.FrameLayout
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.gaea.viewModel.UserViewModel
import com.sisyphe.authorization.SmsCode
import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.impl.GeettestApiImpl
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogRealNameAuthorizationBinding
import com.sisyphe.framework.event.RealNameAuthorizationEvent
import com.sisyphe.gaea.pojo.user.request.RealNameAuthorizationRequest
import com.sisyphe.gaea.pojo.user.request.RealNameAuthorizationType
import com.sisyphe.gaea.pojo.user.request.ValidateTwiceRequest
import com.sisyphe.gaea.pojo.user.response.RealNameAuthorizationResponse
import com.sisyphe.login.util.GeetestUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getRealNameAuthorizationProtocol
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject
import java.util.regex.Matcher
import java.util.regex.Pattern

@AndroidEntryPoint
class RealNameAuthorizationDialog(
    private val realNameAuthorizationShowType: RealNameAuthorizationShowType,
    private val block: ((realNameAuthorizationEventType: RealNameAuthorizationEvent.RealNameAuthorizationEventType) -> Unit) = { _ -> },
    private val dissmissBlock: () -> Unit = {}
) : DialogFragment(),
    GeetestUtils.GeettestAPIListener,
    GeetestUtils.SimpleRequest2PassGeettestListener,
    IGeettestApi by GeettestApiImpl() {

    enum class RealNameAuthorizationShowType {
        CREATE,
        UPDATE
    }

    private var binding: LibFrameworkDialogRealNameAuthorizationBinding? = null

    private val TAG = RealNameAuthorizationDialog::class.simpleName

    private val array = arrayOf("身份证", "港澳居民来往内地通行证", "台胞证", "护照")

    private val realNameAuthorizationEntity by lazy { RealNameAuthorizationResponse.RealNameAuthorizationEntity() }

    private val userViewModel: UserViewModel by viewModels()

    private var geetestUtils: GeetestUtils? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        dialog?.window?.apply {
            requestFeature(Window.FEATURE_NO_TITLE)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        binding = LibFrameworkDialogRealNameAuthorizationBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isCancelable = false
        inputFilterNumLetter()

        binding?.libFrameworkDialogRealNameAuthorizationCardType?.apply {
            text = array[0]
            realNameAuthorizationEntity.method = RealNameAuthorizationType.IDENTITY_CARD
            setOnClickListener {
                if (true == binding?.libFrameworkDialogRealNameAuthorizationCardTypeList?.isShown) {
                    binding?.libFrameworkDialogRealNameAuthorizationCardTypeList?.visibility = View.GONE
                } else {
                    binding?.libFrameworkDialogRealNameAuthorizationCardTypeList?.visibility = View.VISIBLE
                }
            }
        }
        binding?.libFrameworkDialogRealNameAuthorizationCardTypeListIdCard?.setOnClickListener {
            binding?.libFrameworkDialogRealNameAuthorizationCardType?.text = array[0]
            realNameAuthorizationEntity.method = RealNameAuthorizationType.IDENTITY_CARD
            binding?.libFrameworkDialogRealNameAuthorizationCardTypeList?.visibility = View.GONE
        }

        binding?.libFrameworkDialogRealNameAuthorizationCardTypeListHkMacao?.setOnClickListener {
            binding?.libFrameworkDialogRealNameAuthorizationCardType?.text = array[1]
            realNameAuthorizationEntity.method = RealNameAuthorizationType.INLAND_PASS_CARD
            binding?.libFrameworkDialogRealNameAuthorizationCardTypeList?.visibility = View.GONE
        }

        binding?.libFrameworkDialogRealNameAuthorizationCardTypeListTaiwan?.setOnClickListener {
            binding?.libFrameworkDialogRealNameAuthorizationCardType?.text = array[2]
            realNameAuthorizationEntity.method = RealNameAuthorizationType.TAIWAN_CARD
            binding?.libFrameworkDialogRealNameAuthorizationCardTypeList?.visibility = View.GONE
        }

        binding?.libFrameworkDialogRealNameAuthorizationCardTypeListPassport?.setOnClickListener {
            binding?.libFrameworkDialogRealNameAuthorizationCardType?.text = array[3]
            realNameAuthorizationEntity.method = RealNameAuthorizationType.PASSPORT
            binding?.libFrameworkDialogRealNameAuthorizationCardTypeList?.visibility = View.GONE
        }

        binding?.libFrameworkDialogRealNameAuthorizationCheckBox?.setOnCheckedChangeListener { _, isChecked ->
            binding?.libFrameworkDialogRealNameAuthorizationSureButton?.isEnabled = isChecked
        }

        binding?.libFrameworkDialogRealNameAuthorizationProtocol?.apply {
            val ss = SpannableStringBuilder("勾选表示已阅读并同意《西西弗APP实名须知》")
            ss.setSpan(ForegroundColorSpan(Color.parseColor("#D7A462")), 10, ss.length, Spannable.SPAN_EXCLUSIVE_INCLUSIVE)
            text = ss

            setRepeatClickListener {
                ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                    .withString(CommonConstant.BundleKey.TITLE, "西西弗APP实名须知")
                    .withString(CommonConstant.BundleKey.TURN_URL, getRealNameAuthorizationProtocol())
                    .navigation()
            }
        }

        binding?.libFrameworkDialogRealNameAuthorizationCancelButton?.setOnClickListener {
            dissmissBlock.invoke()
            dismiss()
        }
        binding?.libFrameworkDialogRealNameAuthorizationSureButton?.setOnClickListener {
            appendForm {
                checkForm {
                    when (realNameAuthorizationShowType) {
                        RealNameAuthorizationShowType.CREATE -> {
                            //调取极验
                            showGeettest(SmsCode.REAL_NAME_AUTHORIZATION_CREATE)

                            /*
                            userViewModel.realNameAuthorization(
                                RealNameAuthorizationRequest(
                                    authCode = realNameAuthorizationEntity.authCode,
                                    method = realNameAuthorizationEntity.method,
                                    realName = realNameAuthorizationEntity.realName
                                )
                            ).observe(viewLifecycleOwner) {
                                if ("ok" == it.response?.message) {
                                    /* 更新本地实名认证状态为已认证 */
                                    Cache.userInfo?.realNameAuth = true
                                    EventBus.getDefault().post(RealNameAuthorizationEvent(RealNameAuthorizationEvent.RealNameAuthorizationEventType.CREATE))
                                    block.invoke(RealNameAuthorizationEvent.RealNameAuthorizationEventType.CREATE)
                                    dismiss()
                                } else {
                                    context?.toast(it.errorResponse?.errorMessage)
                                }
                            }
                             */
                        }

                        RealNameAuthorizationShowType.UPDATE -> {
                            showGeettest(SmsCode.REAL_NAME_AUTHORIZATION_UPDATE)
                            /*
                            userViewModel.updateRealNameAuthorization(
                                RealNameAuthorizationRequest(
                                    authCode = realNameAuthorizationEntity.authCode,
                                    method = realNameAuthorizationEntity.method,
                                    realName = realNameAuthorizationEntity.realName
                                )
                            ).observe(viewLifecycleOwner) {
                                if ("ok" == it.response?.message) {
                                    /* 更新本地实名认证状态为已认证 */
                                    Cache.userInfo?.realNameAuth = true
                                    EventBus.getDefault().post(RealNameAuthorizationEvent(RealNameAuthorizationEvent.RealNameAuthorizationEventType.UPDATE))
                                    block.invoke(RealNameAuthorizationEvent.RealNameAuthorizationEventType.UPDATE)
                                    dismiss()
                                } else {
                                    context?.toast(it.errorResponse?.errorMessage)
                                }
                            }
                             */
                        }
                    }
                }
            }
        }
    }

    private fun appendForm(block: () -> Unit) {
        realNameAuthorizationEntity.realName = binding?.libFrameworkDialogRealNameAuthorizationName?.text?.toString()?.trim() ?: ""
        realNameAuthorizationEntity.authCode = binding?.libFrameworkDialogRealNameAuthorizationCardNumber?.text?.toString()?.trim() ?: ""
        block()
    }

    private fun checkForm(block: () -> Unit) {
        if (realNameAuthorizationEntity.realName == "") {
            context?.toast("输入姓名")
            return
        }
        if (!checkID()) {
            context?.toast("请输入正确位数的证件号")
            return
        }
        if (false == binding?.libFrameworkDialogRealNameAuthorizationCheckBox?.isChecked) {
            context?.toast("请先阅读并同意《西西弗APP实名须知》")
            return
        }
        block()
    }

    /**
     * 检查以下部分：
     * 身份证：18位数校验
     * 港澳居民往来内地通行证：11位数校验
     * 台胞证：10位数校验
     * 护照：9位数校验
     * 结果：
     * 未通过提示，请输入正确位数的证件号
     */
    private fun checkID(): Boolean {
        return if (realNameAuthorizationEntity.authCode == "") {
            false
        } else if (realNameAuthorizationEntity.method == RealNameAuthorizationType.IDENTITY_CARD && realNameAuthorizationEntity.authCode.length == 18) {
            true
        } else if (realNameAuthorizationEntity.method == RealNameAuthorizationType.INLAND_PASS_CARD && realNameAuthorizationEntity.authCode.length == 11) {
            true
        } else if ((realNameAuthorizationEntity.method == RealNameAuthorizationType.TAIWAN_CARD) && (realNameAuthorizationEntity.authCode.length == 10)) {
            true
        } else realNameAuthorizationEntity.method == RealNameAuthorizationType.PASSPORT && realNameAuthorizationEntity.authCode.length == 9
    }

    /**
     * 过滤字母和数字以外的输入字段
     */
    private fun filterValidNumLetter(str: String): String {
        // 只允许字母、数字
        val regEx = "[^a-zA-Z0-9]"
        val p: Pattern = Pattern.compile(regEx)
        val m: Matcher = p.matcher(str)
        return m.replaceAll("").trim()
    }

    /**
     * 限制除字母数字以外的字符输入
     */
    private fun inputFilterNumLetter() {
        val editText = binding?.libFrameworkDialogRealNameAuthorizationCardNumber
        editText?.addTextChangedListener(object :
            TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {

                val editable: String = editText.text.toString()
                val str: String = filterValidNumLetter(editable)
                if (editable != str) {
                    editText.setText(str)
                    //设置新的光标所在位置
                    editText.setSelection(str.length)
                }
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
    }

    override fun onStart() {
        super.onStart()
        val dialogWidth = screenWidth - 105F.roundPx()
        binding?.libFrameworkDialogRealNameAuthorizationContainer?.layoutParams = FrameLayout.LayoutParams(dialogWidth, FrameLayout.LayoutParams.WRAP_CONTENT)
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    fun open(fm: FragmentManager) {
        show(fm, TAG)
    }

    /**
     * 实名认证请求
     */
    private fun doRealNameAuthorization(challenge: String, seccode: String, validate: String) {
        userViewModel.realNameAuthorization(
            RealNameAuthorizationRequest(
                authCode = realNameAuthorizationEntity.authCode,
                method = realNameAuthorizationEntity.method,
                realName = realNameAuthorizationEntity.realName,
                validateTwiceRequest = ValidateTwiceRequest(
                    challenge = challenge,
                    scene = SmsCode.REAL_NAME_AUTHORIZATION_CREATE.code,
                    seccode = seccode,
                    validate = validate
                )
            )
        ).observe(viewLifecycleOwner) {
            if ("ok" == it.response?.message) {
                /* 更新本地实名认证状态为已认证 */
                Cache.userInfo?.realNameAuth = true
                EventBus.getDefault().post(RealNameAuthorizationEvent(RealNameAuthorizationEvent.RealNameAuthorizationEventType.CREATE))
                block.invoke(RealNameAuthorizationEvent.RealNameAuthorizationEventType.CREATE)
                dismiss()
            } else {
                context?.toast(it.errorResponse?.errorMessage)
            }
        }
    }

    private fun updateRealNameAuthorization(challenge: String, seccode: String, validate: String) {
        userViewModel.updateRealNameAuthorization(
            RealNameAuthorizationRequest(
                authCode = realNameAuthorizationEntity.authCode,
                method = realNameAuthorizationEntity.method,
                realName = realNameAuthorizationEntity.realName,
                validateTwiceRequest = ValidateTwiceRequest(
                    challenge = challenge,
                    scene = SmsCode.REAL_NAME_AUTHORIZATION_UPDATE.code,
                    seccode = seccode,
                    validate = validate
                )
            )
        ).observe(viewLifecycleOwner) {
            if ("ok" == it.response?.message) {
                /* 更新本地实名认证状态为已认证 */
                Cache.userInfo?.realNameAuth = true
                EventBus.getDefault().post(RealNameAuthorizationEvent(RealNameAuthorizationEvent.RealNameAuthorizationEventType.UPDATE))
                block.invoke(RealNameAuthorizationEvent.RealNameAuthorizationEventType.UPDATE)
                dismiss()
            } else {
                context?.toast(it.errorResponse?.errorMessage)
            }
        }
    }

    /**
     * 显示处理极验
     */
    private fun showGeettest(gettestType: SmsCode) {
        //调取极验
        geettestUtilsInit()
        //场景类型
        geetestUtils?.setDealType(gettestType)
        //显示极验证
        geetestUtils?.let { GeetestUtils.requestGeetestShow(it, this) }
    }

    //请求极验参数
    private fun doRequestGeettestParams(scene: String) {
        geettestParams(CommonConstant.GeettestValue.DEVICE_TYPE,
            CommonConstant.GeettestValue.REQUEST_TYPE,
            scene,
            success = {
                val jsonStr: String = Json.encodeToString(it)
                JSONObject(jsonStr).apply {
                    geetestUtils?.gt3ConfigBean?.api1Json = this
                    geetestUtils?.gt3GeetestUtils?.getGeetest()
                }

            },
            failure = { _, msg ->
                if (context?.applicationContext != null) {
                    Toast.makeText(context?.applicationContext, msg, Toast.LENGTH_SHORT).show()
                }
                geetestUtils?.gt3GeetestUtils?.showFailedDialog()
            })

    }

    /**
     * 初始化极体验（在每次请求时初始化，防止业务类型混乱）
     */
    private fun geettestUtilsInit() {
        geetestUtils = GeetestUtils()
//        context?.let { mContext -> geettestUtils?.geetestInit(mContext, this) }
        geetestUtils?.geetestInit(requireActivity(), this)
    }

    override fun getAPI1Params() {
        val scene = geetestUtils?.geettestType?.code
        if (scene != null) {
            doRequestGeettestParams(scene)
        }
    }

    override fun getAPI2Params(challenge: String, seccode: String, validate: String) {
        //极验处理完成，请求自定义操作
        if (geetestUtils?.geettestType?.code == SmsCode.REAL_NAME_AUTHORIZATION_CREATE.code) {
            doRealNameAuthorization(challenge = challenge, seccode = seccode, validate = validate)
        } else if (geetestUtils?.geettestType?.code == SmsCode.REAL_NAME_AUTHORIZATION_UPDATE.code) {
            updateRealNameAuthorization(challenge = challenge, seccode = seccode, validate = validate)
        }
    }

    /**
     * 绕开极验，直接请求
     */
    override fun requestLogic2PassGeettest() {
        if (geetestUtils?.geettestType?.code == SmsCode.REAL_NAME_AUTHORIZATION_CREATE.code) {
            doRealNameAuthorization(challenge = "", seccode = "", validate = "")
        } else if (geetestUtils?.geettestType?.code == SmsCode.REAL_NAME_AUTHORIZATION_UPDATE.code) {
            updateRealNameAuthorization(challenge = "", seccode = "", validate = "")
        }
    }
}