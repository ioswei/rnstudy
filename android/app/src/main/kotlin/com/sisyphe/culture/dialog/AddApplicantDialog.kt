package com.sisyphe.culture.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.CultureViewModel
import com.sisyphe.authorization.SmsCode
import com.sisyphe.authorization.api.IGeettestApi
import com.sisyphe.authorization.impl.GeettestApiImpl
import com.sisyphe.mobile.databinding.LibCultureDialogAddApplicantBinding
import com.sisyphe.culture.event.AddApplicantEvent
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.ApplicantBean
import com.sisyphe.gaea.pojo.response.CredentialsType
import com.sisyphe.gaea.pojo.response.ValidateTwiceRequest
import com.sisyphe.login.util.GeetestUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.greenrobot.eventbus.EventBus
import org.json.JSONObject
import java.util.regex.Matcher
import java.util.regex.Pattern

@AndroidEntryPoint
class AddApplicantDialog : BaseDialogFragment(),
    GeetestUtils.GeettestAPIListener,
    GeetestUtils.SimpleRequest2PassGeettestListener,
    IGeettestApi by GeettestApiImpl() {

    private var binding: LibCultureDialogAddApplicantBinding? = null

    companion object {
        private val TAG = AddApplicantDialog::class.simpleName
    }

    private val array = arrayOf("身份证", "港澳居民来往内地通行证", "台胞证", "护照")

    private val cultureViewModel: CultureViewModel by viewModels()

    private val applicantBean = ApplicantBean()

    private var geetestUtils: GeetestUtils? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibCultureDialogAddApplicantBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

//        inputFilterNumLetter()

        binding?.libCultureDialogAddApplicantCardType?.apply {
            text = array[0]
            applicantBean.credentialsType = CredentialsType.ID_CARD
            setOnClickListener {
                if (true == binding?.libCultureDialogAddApplicantCardTypeList?.isShown) {
                    binding?.libCultureDialogAddApplicantCardTypeList?.visibility = View.GONE
                } else {
                    binding?.libCultureDialogAddApplicantCardTypeList?.visibility = View.VISIBLE
                }
            }
        }

        binding?.libCultureDialogAddApplicantCardTypeListIdCard?.setOnClickListener {
            binding?.libCultureDialogAddApplicantCardType?.text = array[0]
            applicantBean.credentialsType = CredentialsType.ID_CARD
            binding?.libCultureDialogAddApplicantCardTypeList?.visibility = View.GONE
        }

        binding?.libCultureDialogAddApplicantCardTypeListHkMacao?.setOnClickListener {
            binding?.libCultureDialogAddApplicantCardType?.text = array[1]
            applicantBean.credentialsType = CredentialsType.MTP_HK_MACAO
            binding?.libCultureDialogAddApplicantCardTypeList?.visibility = View.GONE
        }

        binding?.libCultureDialogAddApplicantCardTypeListTaiwan?.setOnClickListener {
            binding?.libCultureDialogAddApplicantCardType?.text = array[2]
            applicantBean.credentialsType = CredentialsType.MTP_TW
            binding?.libCultureDialogAddApplicantCardTypeList?.visibility = View.GONE
        }

        binding?.libCultureDialogAddApplicantCardTypeListPassport?.setOnClickListener {
            binding?.libCultureDialogAddApplicantCardType?.text = array[3]
            applicantBean.credentialsType = CredentialsType.PASSPORT
            binding?.libCultureDialogAddApplicantCardTypeList?.visibility = View.GONE
        }

        binding?.libCultureDialogAddApplicantRuleView?.setOnClickListener {
            ARouter.getInstance().build(Router.ActivityScope.cultureRealNameRule).navigation()
        }

        binding?.libCultureDialogAddApplicantCancelButton?.setOnClickListener {
            dismiss()
        }
        binding?.libCultureDialogAddApplicantSureButton?.setOnClickListener {
            appendForm {
                checkForm {
                    showGeettest()
                }
            }
        }
    }

    private fun appendForm(block: () -> Unit) {
        applicantBean.name = binding?.libCultureDialogAddApplicantName?.text?.toString()?.trim() ?: ""
        applicantBean.credentialsNo = binding?.libCultureDialogAddApplicantCardNumber?.text?.toString()?.trim() ?: ""
        block()
    }

    private fun checkForm(block: () -> Unit) {
        if (applicantBean.name == "") {
            context?.toast("输入姓名")
            return
        }
        if (!checkID()) {
            context?.toast("请输入正确位数的证件号")
            return
        }
        if (false == binding?.libCultureDialogAddApplicantCheckBox?.isChecked) {
            context?.toast("请先阅读并同意《实名须知》")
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
        return if (applicantBean.credentialsNo == "") {
            false
        } else if (applicantBean.credentialsType == CredentialsType.ID_CARD && applicantBean.credentialsNo.length == 18) {
            true
        } else if (applicantBean.credentialsType == CredentialsType.MTP_HK_MACAO && applicantBean.credentialsNo.length == 11) {
            true
        } else if ((applicantBean.credentialsType == CredentialsType.MTP_TW) && (applicantBean.credentialsNo.length == 10)) {
            true
        } else applicantBean.credentialsType == CredentialsType.PASSPORT && applicantBean.credentialsNo.length == 9
    }

    /**
     * 限制输入内容仅为数字和字母X
     */
    private fun filterValidNumLetter(str: String): String {
        // 只允许字母、数字
        val regEx = "[^xX0-9]"
        val p: Pattern = Pattern.compile(regEx)
        val m: Matcher = p.matcher(str)
        return m.replaceAll("").trim()
    }

    /**
     * 限制除字母数字以外的字符输入
     * */
    private fun inputFilterNumLetter() {
        val editText = binding?.libCultureDialogAddApplicantCardNumber
        editText?.addTextChangedListener(onTextChanged = { _, _, _, _ ->
            val editable = editText.text.toString()
            val str = filterValidNumLetter(editable)
            if (editable != str) {
                editText.setText(str)
                //设置新的光标所在位置
                editText.setSelection(str.length)
            }
        })
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    fun open(fm: FragmentManager) {
        show(fm, TAG)
    }

    /**
     * 显示处理极验
     */
    private fun showGeettest() {
        //调取极验
        geettestUtilsInit()
        //场景类型
        geetestUtils?.setDealType(SmsCode.REAL_NAME_AUTHORIZATION_CREATE)
        //显示极验证
        geetestUtils?.let { GeetestUtils.requestGeetestShow(it, this) }
    }

    /**
     * 实名并添加
     */
    private fun doRealNameAuthorization(challenge: String, seccode: String, validate: String) {
        applicantBean.validateTwiceRequest = ValidateTwiceRequest(
            challenge = challenge,
            scene = SmsCode.REAL_NAME_AUTHORIZATION_CREATE.code,
            seccode = seccode,
            validate = validate
        )
        cultureViewModel.addApplicant(applicantBean).observe(viewLifecycleOwner) {
            if (null != it.response) {
                if (it.response?.code == "200" || it.response?.code == "000") {
                    context?.toast("添加成功")
                    EventBus.getDefault().post(AddApplicantEvent())
                    dismiss()
                } else if (!it.response?.message.isNullOrEmpty()) {
                    context?.toast(it.response?.message)
                }
            } else {
                context?.toast(it.errorResponse?.errorMessage ?: "添加报名人失败")
            }
        }
    }

    //请求极验参数
    private fun doRequestGeettestParams(scene: String) {
        geettestParams(
            CommonConstant.GeettestValue.DEVICE_TYPE,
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
        doRealNameAuthorization(challenge = challenge, seccode = seccode, validate = validate)
    }

    /**
     * 绕开极验，直接请求
     */
    override fun requestLogic2PassGeettest() {
        doRealNameAuthorization(challenge = "", seccode = "", validate = "")
    }

}