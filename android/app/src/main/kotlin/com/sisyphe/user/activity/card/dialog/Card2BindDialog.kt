package com.sisyphe.user.activity.card.dialog

import android.annotation.SuppressLint
import android.content.Context
import android.content.DialogInterface
import android.graphics.Color
import android.os.Bundle
import android.os.CountDownTimer
import android.text.Editable
import android.text.InputType
import android.text.TextUtils
import android.text.TextWatcher
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.inputmethod.InputMethod
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.core.view.isVisible
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseCenterDialogFragment
import com.sisyphe.framework.widget.VerifySetPasswordView
import com.poseidon.Poseidon
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogCardActionBinding
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode

/**
 * 我的卡包-卡片绑定/激活
 */
class Card2BindDialog(
    private val backBlock: ((Int, MutableMap<String, Any>) -> Unit)? = null
) : BaseCenterDialogFragment() {
    private var showType = SHOW_BIND_CARD_CHECK_NO_MODEL
    private var mainBinding: LibUserDialogCardActionBinding? = null
    private var countDownTimer: CountDownTimer? = null
    private var cardNum = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        dialog?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
    }

    override fun onStart() {
        super.onStart()
        dialog?.setCanceledOnTouchOutside(false)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        mainBinding = LibUserDialogCardActionBinding.inflate(inflater, container, false)
        return mainBinding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
    }

    private fun initView() {
        initTypeShow(cardNum)

        mainBinding?.libUserDialogCardActionCommitCancel?.setRepeatClickListener { dismiss() }
    }

    /**
     * 切换View模块
     */
    fun switchViewTypeModel(modelType: Int, cardNo: String) {
        hideKeyBrod()
        showType = modelType
        cardNum = cardNo
        initTypeShow(cardNo)
    }
    /*******************************卡号校验***********************************/
    /**
     * 储值卡绑定校验
     */
    private fun validBindCardNumber() {
        mainBinding?.libUserDialogCardActionCommitConfirm?.setRepeatClickListener {
            mainBinding?.libUserDialogCardActionNumberVerification?.visibility = View.INVISIBLE
            val numberLength = (mainBinding?.libUserDialogCardActionNumberEditor?.text?.length ?: 0)
            if (numberLength < 2 || numberLength > 18) {
                mainBinding?.libUserDialogCardActionNumberVerification?.text = "请输入正确位数卡号"
                mainBinding?.libUserDialogCardActionNumberVerification?.visibility = View.VISIBLE
            } else {
                val cardNo = mainBinding?.libUserDialogCardActionNumberEditor?.text.toString()
                // 请求提交新卡号绑定
                val params = mutableMapOf<String, Any>()
                params[PARAMS_KEY_CARD_NO] = cardNo
                backBlock?.let { it(SHOW_BIND_CARD_CHECK_NO_MODEL, params) }
            }
        }

        mainBinding?.libUserDialogCardActionNumberEditor?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val str = s.toString()
                val inputStr: String = clearNumLimitStr(str)
                mainBinding?.libUserDialogCardActionNumberEditor?.removeTextChangedListener(this)
                s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                mainBinding?.libUserDialogCardActionNumberEditor?.addTextChangedListener(this)

                if (mainBinding?.libUserDialogCardActionNumberEditor?.text?.length ?: 0 > 0) {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#046626"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundColor(Color.TRANSPARENT)
                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                } else {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#999999"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                }

                if (mainBinding?.libUserDialogCardActionNumberVerification?.isVisible == true) {
                    mainBinding?.libUserDialogCardActionNumberVerification?.visibility = View.INVISIBLE
                }
            }

        })
    }

    /**
     * 储值卡绑定，更新编辑框提示信息
     */
    fun updateBindCardCheckNoNotify(notifyMsg: String?) {
        if (notifyMsg == null || "" == notifyMsg) {
            mainBinding?.libUserDialogCardActionNumberVerification?.visibility = View.INVISIBLE
        } else {
            //处理提示
            mainBinding?.libUserDialogCardActionNumberVerification?.text = notifyMsg
            mainBinding?.libUserDialogCardActionNumberVerification?.visibility = View.VISIBLE

            //处理提交按钮
            /*
            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                Color.parseColor(
                    "#999999"
                )
            )
            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
             */
        }
    }

    /*******************************已激活卡绑定***********************************/
    /**
     * 输入密码（已激活卡绑定）
     */
    private fun validActionedBindCard() {
        mainBinding?.libUserDialogCardActionBack?.setRepeatClickListener {
            // 返回输入卡号页面
            restInitStatusView()
            switchViewTypeModel(SHOW_BIND_CARD_CHECK_NO_MODEL, "")
        }
        mainBinding?.libUserDialogCardActionCommitConfirm?.setRepeatClickListener {
            mainBinding?.libUserDialogCardActionPasswordVerification?.visibility = View.INVISIBLE
            if (mainBinding?.libUserDialogCardActionPasswordEditor?.text?.length ?: 0 < 6) {
                mainBinding?.libUserDialogCardActionPasswordVerification?.text = "请输入正确位数密码"
                mainBinding?.libUserDialogCardActionPasswordVerification?.visibility = View.VISIBLE
            } else {
                val cardNo = mainBinding?.libUserDialogCardActionValidNum?.text.toString()
                val pwd = mainBinding?.libUserDialogCardActionPasswordEditor?.text.toString()
                // 请求提交已激活卡密码绑定
                val params = mutableMapOf<String, Any>()
                params[PARAMS_KEY_CARD_NO] = cardNo
                params[PARAMS_KEY_CARD_PWD] = pwd
                backBlock?.let { it(SHOW_BIND_CARD_ACTIONED_PASSWORD_MODEL, params) }
            }
        }
        mainBinding?.libUserDialogCardActionPasswordEditorShow?.setRepeatClickListener {
            // 显示隐藏密码
            hideShowPassword(passwordEditor = mainBinding?.libUserDialogCardActionPasswordEditor, passwordEditorShow = mainBinding?.libUserDialogCardActionPasswordEditorShow)
        }


        mainBinding?.libUserDialogCardActionPasswordEditor?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val str = s.toString()
                val inputStr: String = clearNumLimitStr(str)
                mainBinding?.libUserDialogCardActionPasswordEditor?.removeTextChangedListener(this)
                s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                mainBinding?.libUserDialogCardActionPasswordEditor?.addTextChangedListener(this)

                if (mainBinding?.libUserDialogCardActionPasswordEditor?.text?.length ?: 0 > 0) {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#FFFFFF"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                } else {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#999999"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                }

                if (mainBinding?.libUserDialogCardActionPasswordVerification?.isVisible == true) {
                    mainBinding?.libUserDialogCardActionPasswordVerification?.visibility = View.INVISIBLE
                }
            }

        })
    }

    /**
     * 储值卡绑定，更新编辑框提示信息
     */
    fun updateBindCardNotify(notifyMsg: String?) {
        if (notifyMsg == null || "" == notifyMsg) {
            mainBinding?.libUserDialogCardActionNumberVerification?.visibility = View.INVISIBLE
        } else {
            //处理提示
            mainBinding?.libUserDialogCardActionPasswordVerification?.text = notifyMsg
            mainBinding?.libUserDialogCardActionPasswordVerification?.visibility = View.VISIBLE

            //处理提交按钮
            /*
            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                Color.parseColor(
                    "#999999"
                )
            )
            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
             */
        }
    }

    /*******************************未激活卡绑定***********************************/
    /**
     * 激活并绑定卡-数据提交校验
     */
    private fun validActionBindNewCard() {
        //激活码输入处理
        mainBinding?.libUserDialogCardActionValidNumValEditor?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val str = s.toString()
                val inputStr: String = clearEnNumLimitStr(str)
                mainBinding?.libUserDialogCardActionValidNumValEditor?.removeTextChangedListener(
                    this
                )
                s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                mainBinding?.libUserDialogCardActionValidNumValEditor?.addTextChangedListener(this)

                if (mainBinding?.libUserDialogCardActionValidNumValEditor?.text?.length ?: 0 > 0) {
                    mainBinding?.libUserDialogCardActionValidNumValNotify?.text = "*请见实体卡卡面上的激活码信息"
                    mainBinding?.libUserDialogCardActionValidNumValNotify?.setTextColor(
                        Color.parseColor(
                            "#999999"
                        )
                    )

                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#FFFFFF"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                } else {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#999999"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                }
            }

        })
        //点击事件处理
        mainBinding?.libUserDialogCardActionBack?.setRepeatClickListener {
            // 返回输入卡号页面
            val typeStep = (mainBinding?.libUserDialogCardActionValidLayout?.tag ?: "1") as String
            if (typeStep == "1") {
                restInitStatusView()
                switchViewTypeModel(SHOW_BIND_CARD_CHECK_NO_MODEL, "")
            } else {
                mainBinding?.libUserDialogCardActionValidLayout?.tag = "1"
                switchViewTypeModel(SHOW_BIND_CARD_ACTION_PROCESS_MODEL, cardNum)
                mainBinding?.libUserDialogCardActionValidNumValEditor?.setText("")
            }
        }
        mainBinding?.libUserDialogCardActionCommitConfirm?.setRepeatClickListener {
            val cardNo = mainBinding?.libUserDialogCardActionValidNum?.text.toString()
            val typeStep = (mainBinding?.libUserDialogCardActionValidLayout?.tag ?: "1") as String
            val params = mutableMapOf<String, Any>()
            var actionCode = mainBinding?.libUserDialogCardActionValidNumValUneditor?.text.toString()
            if (typeStep == "1") {
                //请求提交激活码
                actionCode = mainBinding?.libUserDialogCardActionValidNumValEditor?.text.toString()
            } else if (!checkActionBindNewCardPasswordDiff()) {
                // 请求提交激活码、密码绑定
                //val password =
                //    mainBinding?.libUserDialogCardActionValidPasswordNewEditor?.text.toString()
                val password = mainBinding?.libUserDialogCardActionValidPasswordNew?.getPassword()?.get("password1")
                params[PARAMS_KEY_CARD_PWD] = password ?: ""
            } else {
                return@setRepeatClickListener
            }
            params[PARAMS_KEY_CARD_NO] = cardNo
            params[PARAMS_KEY_CARD_ACTION_CODE] = actionCode
            params[PARAMS_KEY_CARD_ACTION_STEP] = typeStep
            backBlock?.let { it(SHOW_BIND_CARD_ACTION_PROCESS_MODEL, params) }
        }/*
                mainBinding?.libUserDialogCardActionValidPasswordNewEditorShow?.setRepeatClickListener {
                    // 显示隐藏密码
                    hideShowPassword(passwordEditor = mainBinding?.libUserDialogCardActionValidPasswordNewEditor, passwordEditorShow = mainBinding?.libUserDialogCardActionValidPasswordNewEditorShow)
                }

                mainBinding?.libUserDialogCardActionValidPasswordCheckEditorShow?.setRepeatClickListener {
                    // 显示隐藏密码
                    hideShowPassword(passwordEditor = mainBinding?.libUserDialogCardActionValidPasswordCheckEditor, passwordEditorShow = mainBinding?.libUserDialogCardActionValidPasswordCheckEditorShow)
                }




                //密码输入处理
                mainBinding?.libUserDialogCardActionValidPasswordNewEditor?.addTextChangedListener(object :
                    TextWatcher {
                    var inputLength = 0
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    }

                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    }

                    override fun afterTextChanged(s: Editable?) {
                        val editorLength = mainBinding?.libUserDialogCardActionValidPasswordNewEditor?.text?.length ?: 0
                        val str = s.toString()
                        val inputStr: String = clearNumLimitStr(str)
                        mainBinding?.libUserDialogCardActionValidPasswordNewEditor?.removeTextChangedListener(
                            this
                        )
                        s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                        mainBinding?.libUserDialogCardActionValidPasswordNewEditor?.addTextChangedListener(
                            this
                        )

                        if (mainBinding?.libUserDialogCardActionValidPasswordNewEditor?.text?.length ?: 0 > 0 && mainBinding?.libUserDialogCardActionValidPasswordCheckEditor?.text?.length ?: 0 > 0) {
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                                Color.parseColor(
                                    "#FFFFFF"
                                )
                            )
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
                            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                        } else {
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                                Color.parseColor(
                                    "#999999"
                                )
                            )
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                        }

                        if (inputLength != editorLength) {
                            mainBinding?.libUserDialogCardActionValidPasswordNewNotify?.visibility =
                                View.GONE
                            mainBinding?.libUserDialogCardActionValidPasswordCheckNotify?.visibility =
                                View.GONE
                            inputLength = editorLength
                        }
                    }
                })

                mainBinding?.libUserDialogCardActionValidPasswordCheckEditor?.addTextChangedListener(object :
                    TextWatcher {
                    var inputLength = 0
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    }

                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    }

                    override fun afterTextChanged(s: Editable?) {
                        val editorLength = mainBinding?.libUserDialogCardActionValidPasswordCheckEditor?.text?.length ?: 0
                        val str = s.toString()
                        val inputStr: String = clearNumLimitStr(str)
                        mainBinding?.libUserDialogCardActionValidPasswordCheckEditor?.removeTextChangedListener(
                            this
                        )
                        s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                        mainBinding?.libUserDialogCardActionValidPasswordCheckEditor?.addTextChangedListener(
                            this
                        )

                        if (mainBinding?.libUserDialogCardActionValidPasswordNewEditor?.text?.length ?: 0 > 0 && mainBinding?.libUserDialogCardActionValidPasswordCheckEditor?.text?.length ?: 0 > 0) {
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                                Color.parseColor(
                                    "#FFFFFF"
                                )
                            )
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
                            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                        } else {
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                                Color.parseColor(
                                    "#999999"
                                )
                            )
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                        }

                        if (inputLength != editorLength) {
                            mainBinding?.libUserDialogCardActionValidPasswordCheckNotify?.visibility =
                                View.GONE
                            inputLength = editorLength
                        }
                    }
                })
                mainBinding?.libUserDialogCardActionValidPasswordCheckEditor?.setOnFocusChangeListener { v, hasFocus ->
                    if (hasFocus) {
                        passwordFocusChangeDeal(
                            passwordView = mainBinding?.libUserDialogCardActionValidPasswordNewEditor,
                            notifyView = mainBinding?.libUserDialogCardActionValidPasswordNewNotify
                        )
                    }
                }
        */


        mainBinding?.libUserDialogCardActionValidPasswordNew.apply {
            this?.setBlockListener { blockType, password1, password2 ->
                when (blockType) {
                    VerifySetPasswordView.BlockType.Password1InputTyping -> {
                        checkPasswordCommitEnable(password1, password2, false)
                    }

                    VerifySetPasswordView.BlockType.Password2InputTyping -> {
                        checkPasswordCommitEnable(password1, password2, false)
                    }

                    VerifySetPasswordView.BlockType.Password1InputFinish -> {
                        checkPasswordCommitEnable(password1, password2, true)
                    }

                    VerifySetPasswordView.BlockType.Password2InputFinish -> {
                        checkPasswordCommitEnable(password1, password2, true)
                    }
                }
            }
        }
    }

    /**
     * 校验密码是否一致
     */
    private fun checkPasswordCommitEnable(password1: String, password2: String, isFinish: Boolean) {
        if (password1.length == 6 && password2.length == 6 && isFinish && password1 == password2) {
            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                Color.parseColor(
                    "#FFFFFF"
                )
            )
            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
        } else {
            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                Color.parseColor(
                    "#999999"
                )
            )
            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
        }
        mainBinding?.libUserDialogCardActionValidPasswordNew?.setPassword1ErrorNotify("")
    }

    /**
     * 激活并绑定卡-流程界面切换
     */
    fun switchActionBindNewCardView(isInit: Boolean) {
        hideKeyBrod()
        var typeStep = (mainBinding?.libUserDialogCardActionValidLayout?.tag ?: "1") as String
        if (!isInit) {
            if (typeStep == "1") {
                mainBinding?.libUserDialogCardActionValidLayout?.tag = "2"
                typeStep = "2"
                //设置密码
                mainBinding?.libUserDialogCardActionCommitConfirm?.text = "确认绑定并激活"

                mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(Color.parseColor("#999999"))
                mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)
                mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
            }
            checkActionBindNewCardPasswordDiff()
        }
        if (typeStep == "1") {
            //输入激活码
            mainBinding?.libUserDialogCardActionBack?.visibility = View.VISIBLE
            mainBinding?.libUserDialogCardActionValidNumValEditor?.visibility = View.VISIBLE
            mainBinding?.libUserDialogCardActionValidNumValNotify?.visibility = View.VISIBLE
            mainBinding?.libUserDialogCardActionValidNumValUneditor?.visibility = View.GONE
            mainBinding?.libUserDialogCardActionValidPasswordNewLayout?.visibility = View.GONE
            //mainBinding?.libUserDialogCardActionValidPasswordCheckLayout?.visibility = View.GONE

            mainBinding?.libUserDialogCardActionValidNumValEditor?.postDelayed({
                openSoftKeyboard(mainBinding?.libUserDialogCardActionValidNumValEditor)
            }, 200)
        } else {
            //设置密码
            mainBinding?.libUserDialogCardActionValidNotifyLayout?.visibility = View.GONE
            mainBinding?.libUserDialogCardActionBack?.visibility = View.GONE
            mainBinding?.libUserDialogCardActionValidNumValLayout?.visibility = View.GONE
            mainBinding?.libUserDialogCardActionValidNumValUneditor?.visibility = View.VISIBLE
            mainBinding?.libUserDialogCardActionValidPasswordNewLayout?.visibility = View.VISIBLE
            //mainBinding?.libUserDialogCardActionValidPasswordCheckLayout?.visibility = View.VISIBLE

            mainBinding?.libUserDialogCardActionValidNumValUneditor?.text = mainBinding?.libUserDialogCardActionValidNumValEditor?.text.toString()

            mainBinding?.libUserDialogCardActionValidPasswordNew?.postDelayed({
                mainBinding?.libUserDialogCardActionValidPasswordNew?.openSoftKeyboard(1)
            }, 200)
        }
    }

    /**
     * 激活并绑定卡-检查激活绑定密码一致性
     */
    private fun checkActionBindNewCardPasswordDiff(): Boolean {
        val password = mainBinding?.libUserDialogCardActionValidPasswordNew?.getPassword()
        val password1 = password?.get("password1")
        val password2 = password?.get("password2")
        return password1 != password2/*
                val passwordNewVal =
                    mainBinding?.libUserDialogCardActionValidPasswordNewEditor?.text.toString()
                val passwordCheckVal =
                    mainBinding?.libUserDialogCardActionValidPasswordCheckEditor?.text.toString()

                return if (passwordNewVal.isNotEmpty() && passwordCheckVal.isNotEmpty() && passwordNewVal == passwordCheckVal) {
                    //密码一致性校验通过
                    false
                } else if (passwordNewVal.isNotEmpty() &&
                    passwordCheckVal.isNotEmpty() &&
                    passwordNewVal != passwordCheckVal &&
                    mainBinding?.libUserDialogCardActionValidPasswordNewNotify?.isVisible != true
                ) {
                    mainBinding?.libUserDialogCardActionValidPasswordCheckNotify?.text = "两次密码输入不一致"
                    mainBinding?.libUserDialogCardActionValidPasswordCheckNotify?.visibility = View.VISIBLE
                    true
                } else {
                    true
                }

        */
    }

    /**
     * 激活并绑定卡-校验激活码，更新编辑框提示信息
     */
    fun updateBindCardCheckActionCodeNotify(notifyMsg: String?) {
        if (notifyMsg == null || "" == notifyMsg) {
            mainBinding?.libUserDialogCardActionValidNumValNotify?.text = "*请见实体卡卡面上的激活码信息"
            mainBinding?.libUserDialogCardActionValidNumValNotify?.setTextColor(Color.parseColor("#999999"))
        } else {
            //处理提示
            mainBinding?.libUserDialogCardActionValidNumValNotify?.text = notifyMsg
            mainBinding?.libUserDialogCardActionValidNumValNotify?.setTextColor(Color.parseColor("#E91231"))

            //处理提交按钮
            /*
            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                Color.parseColor(
                    "#999999"
                )
            )
            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
             */
        }
    }

    /**
     * 激活并绑定卡-校验密码，更新编辑框提示信息
     */
    fun updateBindCardCheckPasswordNotify(notifyMsg: String?) {
        if (notifyMsg == null || "" == notifyMsg) {
            mainBinding?.libUserDialogCardActionValidPasswordNew?.setPassword1ErrorNotify("")
        } else {
            mainBinding?.libUserDialogCardActionValidPasswordNew?.setPassword1ErrorNotify(notifyMsg)
        }
        /*
        if (notifyMsg == null || "" == notifyMsg) {
            mainBinding?.libUserDialogCardActionValidPasswordNewNotify?.visibility = View.GONE
        } else {
            mainBinding?.libUserDialogCardActionValidPasswordNewNotify?.text = notifyMsg
            mainBinding?.libUserDialogCardActionValidPasswordNewNotify?.visibility = View.VISIBLE
        }
         */
    }
    /***********************************老卡（无密码）首次进入详情*******************************/
    /**
     * 设置密码-无密码（老卡）-设置密码
     */
    private fun validUpdatePassword() {
        //验证码监听
        mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeEditor?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val str = s.toString()
                val inputStr: String = clearNumLimitStr(str)
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeEditor?.removeTextChangedListener(
                    this
                )
                s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeEditor?.addTextChangedListener(
                    this
                )

                if (mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeEditor?.text?.length ?: 0 > 0) {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#FFFFFF"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                } else {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#999999"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                }
            }

        })

        //点击事件监听
        mainBinding?.libUserDialogCardActionBack?.setRepeatClickListener {
            val forgetTag = mainBinding?.libUserDialogCardActionSafePasswordForget?.tag ?: "1"
            if (forgetTag == "2") {
                val cardNo = cardNum
                restInitStatusView()
                switchViewTypeModel(SHOW_SAFE_MODEL, cardNo)
            }
        }
        mainBinding?.libUserDialogCardActionCommitConfirm?.setRepeatClickListener {
            val params = mutableMapOf<String, Any>()
            val typeStep = (mainBinding?.libUserDialogCardActionUpdatePasswordLayout?.tag ?: "1") as String
            if (typeStep == "1") {
                //  储值卡验证短信验证码
                val phone = Cache.userInfo?.phone ?: ""
                val phoneAreaCode = Cache.userInfo?.phoneAreaCode?.alias ?: ""
                if (!("" != phone || "" != phoneAreaCode)) {
                    return@setRepeatClickListener
                }
                val msgCode = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeEditor?.text.toString()
                //发送验证码
                params[PARAMS_KEY_CARD_ACTION_STEP] = typeStep
                params[PARAMS_KEY_SEND_MSG_TYPE] = "MODIFY_PASSWORD"
                params[PARAMS_KEY_SEND_MSG_PHONE] = phone
                params[PARAMS_KEY_SEND_MSG_PHONE_AREA] = phoneAreaCode
                params[PARAMS_KEY_SEND_MSG_CODE] = msgCode

                backBlock?.let { it(SHOW_UPDATE_PASSWORD_MODEL, params) }
            } else if (!checkUpdatePasswordDiff()) {
                //提交密码
                val cardNo = mainBinding?.libUserDialogCardActionValidNum?.text.toString()
                //val password = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor?.text.toString()
                val password = mainBinding?.libUserDialogCardActionUpdatePasswordNew?.getPassword()?.get("password1")
                params[PARAMS_KEY_CARD_NO] = cardNo
                params[PARAMS_KEY_CARD_PWD] = password ?: ""
                params[PARAMS_KEY_CARD_ACTION_STEP] = typeStep
                backBlock?.let { it(SHOW_UPDATE_PASSWORD_MODEL, params) }
            }
        }

        mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeRequest?.setRepeatClickListener {
            val phone = Cache.userInfo?.phone ?: ""
            val phoneAreaCode = Cache.userInfo?.phoneAreaCode?.alias ?: ""
            if (!("" != phone || "" != phoneAreaCode)) {
                return@setRepeatClickListener
            }
            //发送验证码
            val params = mutableMapOf<String, Any>()
            params[PARAMS_KEY_SEND_MSG_TYPE] = "MODIFY_PASSWORD"
            params[PARAMS_KEY_SEND_MSG_PHONE] = phone
            params[PARAMS_KEY_SEND_MSG_PHONE_AREA] = phoneAreaCode
            params[PARAMS_KEY_SEND_MSG_PHONE_AREA] = phoneAreaCode

            backBlock?.let { it(BUTTON_ACTION_SEND_MESSAGE, params) }
        }
        /*
        mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditorShow?.setRepeatClickListener {
            // 显示隐藏密码
            hideShowPassword(
                passwordEditor = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor,
                passwordEditorShow = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditorShow
            )
        }

        mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditorShow?.setRepeatClickListener {
            // 显示隐藏密码
            hideShowPassword(
                passwordEditor = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditor,
                passwordEditorShow = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditorShow
            )
        }
        //密码输入处理
        mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor?.addTextChangedListener(object : TextWatcher {
            var inputLength = 0
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val editorLength = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor?.text?.length ?: 0
                val str = s.toString()
                val inputStr: String = clearNumLimitStr(str)
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor?.removeTextChangedListener(
                    this
                )
                s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor?.addTextChangedListener(
                    this
                )

                if (mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor?.text?.length ?: 0 > 0 && mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditor?.text?.length ?: 0 > 0) {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#FFFFFF"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                } else {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#999999"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                }

                if (inputLength != editorLength) {
                    mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordNotify?.visibility = View.GONE
                    mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckNotify?.visibility = View.GONE
                    inputLength = editorLength
                }
            }
        })

        mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditor?.addTextChangedListener(object : TextWatcher {
            var inputLength = 0
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val editorLength = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditor?.text?.length ?: 0
                val str = s.toString()
                val inputStr: String = clearNumLimitStr(str)
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditor?.removeTextChangedListener(
                    this
                )
                s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditor?.addTextChangedListener(
                    this
                )

                if (mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor?.text?.length ?: 0 > 0 && mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditor?.text?.length ?: 0 > 0) {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#FFFFFF"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                } else {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#999999"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                }

                if (inputLength != editorLength) {
                    mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckNotify?.visibility = View.GONE
                    inputLength = editorLength
                }
            }
        })
        mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditor?.setOnFocusChangeListener { v, hasFocus ->
            if (hasFocus) {
                passwordFocusChangeDeal(
                    passwordView = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor, notifyView = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordNotify
                )
            }
        }
        */

        mainBinding?.libUserDialogCardActionUpdatePasswordNew.apply {
            this?.setBlockListener { blockType, password1, password2 ->
                when (blockType) {
                    VerifySetPasswordView.BlockType.Password1InputTyping -> {
                        checkPasswordCommitEnable(password1, password2, false)
                    }

                    VerifySetPasswordView.BlockType.Password2InputTyping -> {
                        checkPasswordCommitEnable(password1, password2, false)
                    }

                    VerifySetPasswordView.BlockType.Password1InputFinish -> {
                        checkPasswordCommitEnable(password1, password2, true)
                    }

                    VerifySetPasswordView.BlockType.Password2InputFinish -> {
                        checkPasswordCommitEnable(password1, password2, true)
                    }
                }
            }
        }
    }

    /**
     * 设置密码-无密码（老卡）-流程界面切换
     */
    fun switchUpdatePasswordView(isInit: Boolean) {
        hideKeyBrod()
        val forgetStep = (mainBinding?.libUserDialogCardActionSafePasswordForget?.tag ?: "1") as String
        var typeStep = (mainBinding?.libUserDialogCardActionUpdatePasswordLayout?.tag ?: "1") as String
        if (!isInit) {
            if (typeStep == "1") {
                mainBinding?.libUserDialogCardActionUpdatePasswordLayout?.tag = "2"
                typeStep = "2"
                //设置密码
                mainBinding?.libUserDialogCardActionCommitConfirm?.text = "确认设置密码"

                mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(Color.parseColor("#999999"))
                mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)
                mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false

                if (forgetStep == "2") {
                    mainBinding?.libUserDialogCardActionBack?.visibility = View.GONE
                }
            }
            checkUpdatePasswordDiff()
        }
        if (typeStep == "1") {
            //验证码
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeCl?.visibility = View.VISIBLE
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeRequestLayout?.visibility = View.VISIBLE

            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeUneditor?.visibility = View.GONE
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordLayout?.visibility = View.GONE

            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeEditor?.postDelayed({
                openSoftKeyboard(mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeEditor)
            }, 1000)
        } else {
            //设置密码
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeCl?.visibility = View.GONE
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeRequestLayout?.visibility = View.GONE

            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeUneditor?.visibility = View.VISIBLE
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordLayout?.visibility = View.VISIBLE

            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeUneditor?.text = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeEditor?.text.toString()

            mainBinding?.libUserDialogCardActionUpdatePasswordNew?.postDelayed({
                mainBinding?.libUserDialogCardActionUpdatePasswordNew?.openSoftKeyboard(1)
            }, 500)
        }
    }

    /**
     * 设置密码-无密码（老卡）-检查密码一致性
     */
    private fun checkUpdatePasswordDiff(): Boolean {
        val password = mainBinding?.libUserDialogCardActionUpdatePasswordNew?.getPassword()
        val password1 = password?.get("password1")
        val password2 = password?.get("password2")
        return password1 != password2
        /*
        val passwordNewVal = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor?.text.toString()
        val passwordCheckVal = mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditor?.text.toString()
        return if (passwordNewVal.isNotEmpty() && passwordCheckVal.isNotEmpty() && passwordNewVal == passwordCheckVal) {
            //密码一致性校验通过  请求允许提交已绑定（老卡）卡设置密码
            false
        } else if (passwordNewVal.isNotEmpty() && passwordCheckVal.isNotEmpty() && passwordNewVal != passwordCheckVal && mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordNotify?.isVisible != true) {
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckNotify?.text = "两次密码输入不一致"
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckNotify?.visibility = View.VISIBLE
            true
        } else {
            true
        }
        */
    }

    /**
     * 更新短信验证码计时器View
     */
    fun updateSmsCodeTimerView(millisInFuture: Long) {
        if (millisInFuture == 60 * 1000L) {
            val userVal = Cache.userInfo?.id + Cache.userInfo?.userCode
            val currentTimeMillis = System.currentTimeMillis() / 1000L * 1000L
            Poseidon.putString("value_card_millis", "$userVal,$currentTimeMillis")
        }
        countDownTimer = object : CountDownTimer(millisInFuture, 1000) {
            override fun onFinish() {
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeRequest?.apply {
                    isEnabled = true
                    text = "发送验证码"
                    setBackgroundResource(R.drawable.lib_user_shape_transparent_frame_green_right_radius_4)
                    setTextColor(Color.parseColor("#046626"))
                }
            }

            @SuppressLint("SetTextI18n")
            override fun onTick(millisUntilFinished: Long) {
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeRequest?.apply {
                    isEnabled = false
                    text = "${millisUntilFinished / 1000}s后重发"
                    setBackgroundResource(R.drawable.lib_user_shape_transparent_frame_gray_right_radius_4)
                    setTextColor(Color.parseColor("#C1C1C1"))
                }
            }
        }.start()
    }

    /**
     * 设置密码-无密码（老卡）-修改密码，更新编辑框提示信息
     */
    fun updateCheckPasswordNotify(notifyMsg: String?) {
        if (notifyMsg == null || "" == notifyMsg) {
            mainBinding?.libUserDialogCardActionValidPasswordNew?.setPassword1ErrorNotify("")
        } else {
            mainBinding?.libUserDialogCardActionValidPasswordNew?.setPassword1ErrorNotify(notifyMsg)
        }
        /*
        if (notifyMsg == null || "" == notifyMsg) {
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordNotify?.visibility = View.GONE
        } else {
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordNotify?.text = notifyMsg
            mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordNotify?.visibility = View.VISIBLE
        }
        */
    }

    /***********************************老卡（有密码）首次进入详情*******************************/
    /**
     * 安全校验-有密码（老卡）
     */
    private fun validSafePassword() {
        mainBinding?.libUserDialogCardActionCommitConfirm?.setRepeatClickListener {
            // 请求允许提交已绑定（老卡）卡接口校验密码（有密码-老卡），通过则跳转卡片详情
            val cardNo = mainBinding?.libUserDialogCardActionValidNum?.text.toString()
            val password = mainBinding?.libUserDialogCardActionSafePasswordEditor?.text.toString()

            val params = mutableMapOf<String, Any>()
            params[PARAMS_KEY_CARD_NO] = cardNo
            params[PARAMS_KEY_CARD_PWD] = password

            backBlock?.let { it(SHOW_SAFE_MODEL, params) }
        }
        mainBinding?.libUserDialogCardActionSafePasswordForget?.setRepeatClickListener {
            mainBinding?.libUserDialogCardActionSafePasswordForget?.tag = "2"
            val cardNo = mainBinding?.libUserDialogCardActionValidNum?.text.toString()
            // 忘记密码(更新密码流程)
            switchViewTypeModel(modelType = SHOW_UPDATE_PASSWORD_MODEL, cardNo = cardNo)
        }

        mainBinding?.libUserDialogCardActionSafePasswordEditorShow?.setRepeatClickListener {
            // 显示隐藏密码
            hideShowPassword(passwordEditor = mainBinding?.libUserDialogCardActionSafePasswordEditor, passwordEditorShow = mainBinding?.libUserDialogCardActionSafePasswordEditorShow)
        }

        //密码监听
        mainBinding?.libUserDialogCardActionSafePasswordEditor?.addTextChangedListener(object : TextWatcher {
            var inputLength = 0
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {
            }

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
            }

            override fun afterTextChanged(s: Editable?) {
                val editorLength = mainBinding?.libUserDialogCardActionSafePasswordEditor?.text?.length ?: 0
                val str = s.toString()
                val inputStr: String = clearNumLimitStr(str)
                mainBinding?.libUserDialogCardActionSafePasswordEditor?.removeTextChangedListener(
                    this
                )
                s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                mainBinding?.libUserDialogCardActionSafePasswordEditor?.addTextChangedListener(
                    this
                )

                if (mainBinding?.libUserDialogCardActionSafePasswordEditor?.text?.length ?: 0 > 0) {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#FFFFFF"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                } else {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                        Color.parseColor(
                            "#999999"
                        )
                    )
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                    mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                }

                if (inputLength != editorLength) {
                    mainBinding?.libUserDialogCardActionSafePasswordNotify?.visibility = View.GONE
                    mainBinding?.libUserDialogCardActionSafePasswordForget?.visibility = View.VISIBLE
                    inputLength = editorLength
                }
            }

        })
    }

    /**
     * 重新设置密码-有密码（老卡）
     */
    private fun validResetPassword() {
        mainBinding?.libUserDialogCardActionCommitConfirm?.setRepeatClickListener {
            if (!checkResetPasswordDiff()) {
                // 请求重置密码(更新密码)
                val cardNo = mainBinding?.libUserDialogCardActionValidNum?.text.toString()
                val password = mainBinding?.libUserDialogCardActionResetPasswordBad?.getPassword()?.get("password1") ?: ""
                val oldPassword = mainBinding?.libUserDialogCardActionResetPasswordBad?.tag ?: ""
//                val password = mainBinding?.libUserDialogCardActionResetPasswordEditor?.text.toString()
//                val oldPassword = (mainBinding?.libUserDialogCardActionResetPasswordEditor?.tag ?: "") as String
                val params = mutableMapOf<String, Any>()
                params[PARAMS_KEY_CARD_NO] = cardNo
                params[PARAMS_KEY_CARD_PWD] = password
                params[PARAMS_KEY_CARD_OLD_PWD] = oldPassword
                backBlock?.let { it(SHOW_RESET_MODEL, params) }
            }
        }
        /*
                mainBinding?.libUserDialogCardActionResetPasswordEditorShow?.setRepeatClickListener {
                    // 显示隐藏密码
                    hideShowPassword(passwordEditor = mainBinding?.libUserDialogCardActionResetPasswordEditor, passwordEditorShow = mainBinding?.libUserDialogCardActionResetPasswordEditorShow)
                }
                mainBinding?.libUserDialogCardActionResetPasswordCheckEditorShow?.setRepeatClickListener {
                    // 显示隐藏密码
                    hideShowPassword(passwordEditor = mainBinding?.libUserDialogCardActionResetPasswordCheckEditor, passwordEditorShow = mainBinding?.libUserDialogCardActionResetPasswordCheckEditorShow)
                }

                //密码输入处理
                mainBinding?.libUserDialogCardActionResetPasswordEditor?.addTextChangedListener(object : TextWatcher {
                    var inputLength = 0
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    }

                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    }

                    override fun afterTextChanged(s: Editable?) {
                        val editorLength = mainBinding?.libUserDialogCardActionResetPasswordEditor?.text?.length ?: 0
                        val str = s.toString()
                        val inputStr: String = clearNumLimitStr(str)
                        mainBinding?.libUserDialogCardActionResetPasswordEditor?.removeTextChangedListener(
                            this
                        )
                        s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                        mainBinding?.libUserDialogCardActionResetPasswordEditor?.addTextChangedListener(this)

                        if (mainBinding?.libUserDialogCardActionResetPasswordEditor?.text?.length ?: 0 > 0 && mainBinding?.libUserDialogCardActionResetPasswordCheckEditor?.text?.length ?: 0 > 0) {
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                                Color.parseColor(
                                    "#FFFFFF"
                                )
                            )
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
                            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                        } else {
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                                Color.parseColor(
                                    "#999999"
                                )
                            )
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                        }

                        if (inputLength != editorLength) {
                            mainBinding?.libUserDialogCardActionResetPasswordNotify?.visibility = View.GONE
                            mainBinding?.libUserDialogCardActionResetPasswordCheckNotify?.visibility = View.GONE
                            inputLength = editorLength
                        }
                    }
                })

                mainBinding?.libUserDialogCardActionResetPasswordCheckEditor?.addTextChangedListener(object : TextWatcher {
                    var inputLength = 0
                    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
                    }

                    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                    }

                    override fun afterTextChanged(s: Editable?) {
                        val editorLength = mainBinding?.libUserDialogCardActionResetPasswordCheckEditor?.text?.length ?: 0
                        val str = s.toString()
                        val inputStr: String = clearNumLimitStr(str)
                        mainBinding?.libUserDialogCardActionResetPasswordCheckEditor?.removeTextChangedListener(
                            this
                        )
                        s?.replace(0, s.length, inputStr.trim { it <= ' ' })
                        mainBinding?.libUserDialogCardActionResetPasswordCheckEditor?.addTextChangedListener(
                            this
                        )

                        if (mainBinding?.libUserDialogCardActionResetPasswordEditor?.text?.length ?: 0 > 0 && mainBinding?.libUserDialogCardActionResetPasswordCheckEditor?.text?.length ?: 0 > 0) {
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                                Color.parseColor(
                                    "#FFFFFF"
                                )
                            )
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_green)
                            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = true
                        } else {
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(
                                Color.parseColor(
                                    "#999999"
                                )
                            )
                            mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)

                            mainBinding?.libUserDialogCardActionCommitConfirm?.isEnabled = false
                        }

                        if (inputLength != editorLength) {
                            mainBinding?.libUserDialogCardActionResetPasswordCheckNotify?.visibility = View.GONE
                            inputLength = editorLength
                        }
                    }
                })
                mainBinding?.libUserDialogCardActionResetPasswordCheckEditor?.setOnFocusChangeListener { v, hasFocus ->
                    if (hasFocus) {
                        passwordFocusChangeDeal(
                            passwordView = mainBinding?.libUserDialogCardActionResetPasswordEditor, notifyView = mainBinding?.libUserDialogCardActionResetPasswordNotify
                        )
                    }
                }
         */

        mainBinding?.libUserDialogCardActionResetPasswordBad.apply {
            this?.setBlockListener { blockType, password1, password2 ->
                when (blockType) {
                    VerifySetPasswordView.BlockType.Password1InputTyping -> {
                        checkPasswordCommitEnable(password1, password2, false)
                    }

                    VerifySetPasswordView.BlockType.Password2InputTyping -> {
                        checkPasswordCommitEnable(password1, password2, false)
                    }

                    VerifySetPasswordView.BlockType.Password1InputFinish -> {
                        checkPasswordCommitEnable(password1, password2, true)
                    }

                    VerifySetPasswordView.BlockType.Password2InputFinish -> {
                        checkPasswordCommitEnable(password1, password2, true)
                    }
                }
            }
        }
    }

    /**
     * 老密码是弱密码修改，需要提供弱密码（老密码）
     */
    fun badPassword2TagVal(oldPassword: String) {
        mainBinding?.libUserDialogCardActionResetPasswordBad?.tag = oldPassword
//        mainBinding?.libUserDialogCardActionResetPasswordEditor?.tag = oldPassword
    }

    /**
     * 安全校验，错误提示
     */
    fun updateSafePasswordNotify(notifyMsg: String?) {
        mainBinding?.libUserDialogCardActionSafePasswordNotify?.text = notifyMsg
        mainBinding?.libUserDialogCardActionSafePasswordNotify?.visibility = View.VISIBLE
    }

    /**
     *  重置密码，错误提示
     */
    fun updateResetPasswordNotify(notifyMsg: String?) {
        if (notifyMsg == null || "" == notifyMsg) {
            mainBinding?.libUserDialogCardActionResetPasswordBad?.setPassword1ErrorNotify("")
        } else {
            mainBinding?.libUserDialogCardActionResetPasswordBad?.setPassword1ErrorNotify(notifyMsg)
        }
//        mainBinding?.libUserDialogCardActionResetPasswordNotify?.text = notifyMsg
//        mainBinding?.libUserDialogCardActionResetPasswordNotify?.visibility = View.VISIBLE
    }

    /**
     * 重新设置密码-有密码（老卡）-检查密码一致性
     */
    private fun checkResetPasswordDiff(): Boolean {
        val password = mainBinding?.libUserDialogCardActionResetPasswordBad?.getPassword()
        val password1 = password?.get("password1")
        val password2 = password?.get("password2")
        return password1 != password2
        /*
                val passwordNewVal = mainBinding?.libUserDialogCardActionResetPasswordEditor?.text.toString()
                val passwordCheckVal = mainBinding?.libUserDialogCardActionResetPasswordCheckEditor?.text.toString()
                return if (passwordNewVal.isNotEmpty() && passwordCheckVal.isNotEmpty() && passwordNewVal == passwordCheckVal) {
                    //密码一致性校验通过, 请求接口，允许重置密码（有密码-老卡）
                    false
                } else if (passwordNewVal.isNotEmpty() && passwordCheckVal.isNotEmpty() && passwordNewVal != passwordCheckVal && mainBinding?.libUserDialogCardActionResetPasswordNotify?.isVisible != true) {
                    mainBinding?.libUserDialogCardActionResetPasswordCheckNotify?.text = "两次密码输入不一致"
                    mainBinding?.libUserDialogCardActionResetPasswordCheckNotify?.visibility = View.VISIBLE
                    true
                } else {
                    true
                }
         */
    }

    /***********************************************************************************************/

    //处理手机号隐私（星号代替中间4位数）
    private fun dealPhone2AddStar(phone: String): String {
        val phoneNum = StringBuilder(phone)
        if (TextUtils.isEmpty(phoneNum)) {
            return ""
        }
        val len = phoneNum.length
        if (len > 4) {
            val bigDecimal = BigDecimal(len)
            val divisor = BigDecimal(4)
            // 使用四舍五入模式，保留两位小数，注意模式HALF_UP
            val mc = MathContext(0, RoundingMode.HALF_UP)
            val startIndex = bigDecimal.divide(divisor, mc).toDouble().toInt() + 1
            val endIndex = startIndex + 4
            phoneNum.replace(startIndex, endIndex, "****")
        }
        return phoneNum.toString()
    }

    /**
     * 限制（清除）非数字字符
     */
    private fun clearNumLimitStr(str: String): String {
        val regex = "[^0-9]"
        return str.replace(regex.toRegex(), "")
    }

    /**
     * 限制（清除）非数字字符
     */
    private fun clearEnNumLimitStr(str: String): String {
        val regex = "[^a-zA-Z0-9]"
        return str.replace(regex.toRegex(), "")
    }

    /**
     * 设置密码失去焦点校验处理
     */
    private fun passwordFocusChangeDeal(passwordView: EditText?, notifyView: TextView?) {
        when {
            passwordView?.text?.length ?: 0 == 0 -> {
                notifyView?.text = "请先设置密码"
                notifyView?.visibility = View.VISIBLE
            }

            passwordView?.text?.length ?: 0 < 6 -> {
                notifyView?.text = "密码仅支持6-24位数字"
                notifyView?.visibility = View.VISIBLE
            }

            else -> {
                // 请求校验弱密码
                val password = passwordView?.text.toString()
                //发送验证码
                val params = mutableMapOf<String, Any>()
                params[PARAMS_KEY_CARD_PWD] = password
                params[PARAMS_KEY_CURRENT_MODEL] = showType
                backBlock?.let { it(BUTTON_ACTION_BAD_PASSWORD, params) }
            }
        }
    }

    /**
     * 更新处理弱密码提示
     */
    fun updateBadPasswordNotify(modelType: Int, badPassword: Boolean, reason: String?) {
        if (modelType == SHOW_BIND_CARD_ACTION_PROCESS_MODEL) {
            //绑定并激活设置密码模块
            if (badPassword && reason != "") {
                mainBinding?.libUserDialogCardActionValidPasswordNew?.setPassword2ErrorNotify(reason ?: "")
            } else {
                mainBinding?.libUserDialogCardActionValidPasswordNew?.apply {
                    val message = if (badPassword) {
                        reason ?: ""
                    } else {
                        ""
                    }
                    setPassword2ErrorNotify(message)
                }
            }
            /*
            if (badPassword && reason != "") {
                mainBinding?.libUserDialogCardActionValidPasswordNewNotify?.text = reason
                mainBinding?.libUserDialogCardActionValidPasswordNewNotify?.visibility =
                    View.VISIBLE
            } else {
                mainBinding?.libUserDialogCardActionValidPasswordNewNotify?.visibility = View.GONE
            }
             */
        } else if (modelType == SHOW_UPDATE_PASSWORD_MODEL) {
            //老卡无密码-设置密码
            if (badPassword && reason != "") {
                mainBinding?.libUserDialogCardActionUpdatePasswordNew?.setPassword2ErrorNotify(reason ?: "")
            } else {
                mainBinding?.libUserDialogCardActionUpdatePasswordNew?.apply {
                    val message = if (badPassword) {
                        reason ?: ""
                    } else {
                        ""
                    }
                    setPassword2ErrorNotify(message)
                }
            }
            /*
            if (badPassword && reason != "") {
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordNotify?.text = reason
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordNotify?.visibility = View.VISIBLE
            } else {
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordNotify?.visibility = View.GONE
            }
            */
        } else if (modelType == SHOW_RESET_MODEL) {
            //老卡已有密码-重置密码
            if (badPassword && reason != "") {
                mainBinding?.libUserDialogCardActionResetPasswordBad?.setPassword2ErrorNotify(reason ?: "")
            } else {
                mainBinding?.libUserDialogCardActionResetPasswordBad?.apply {
                    val message = if (badPassword) {
                        reason ?: ""
                    } else {
                        ""
                    }
                    setPassword2ErrorNotify(message)
                }
            }
            /*
                        if (badPassword && reason != "") {
                            mainBinding?.libUserDialogCardActionResetPasswordNotify?.text = reason
                            mainBinding?.libUserDialogCardActionResetPasswordNotify?.visibility = View.VISIBLE
                        } else {
                            mainBinding?.libUserDialogCardActionResetPasswordNotify?.visibility = View.GONE
                        }
             */
        }
    }

    /**
     * 页面根据类型初始化展示
     * */
    @SuppressLint("SetTextI18n")
    private fun initTypeShow(cardNo: String) {
        mainBinding?.libUserDialogCardActionValidNum?.text = cardNo
        mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundResource(R.drawable.lib_user_shape_dialog_right_bottom_radius_12_gray)
        mainBinding?.libUserDialogCardActionCommitConfirm?.setTextColor(Color.parseColor("#999999"))

        //卡号与卡号提示模块
        mainBinding?.libUserDialogCardActionValidNumLayout?.visibility = View.VISIBLE
        mainBinding?.libUserDialogCardActionValidNotifyLayout?.visibility = View.VISIBLE
        mainBinding?.libUserDialogCardActionBack?.visibility = View.INVISIBLE

        //卡号绑定模块（仅输入卡号和验证提示）
        mainBinding?.libUserDialogCardActionNumberLayout?.visibility = View.GONE
        //输入（新）密码（已激活卡，但未设置密码，仅输入密码和验证提示）
        mainBinding?.libUserDialogCardActionPasswordLayout?.visibility = View.GONE
        //激活绑定（包含设置密码流程、验证提示和激活提示）
        mainBinding?.libUserDialogCardActionValidLayout?.visibility = View.GONE
        //更新（设置）密码（包含短信验证和更新密码）
        mainBinding?.libUserDialogCardActionUpdatePasswordLayout?.visibility = View.GONE
        //安全校验（仅输入密码并可进入忘记密码）
        mainBinding?.libUserDialogCardActionSafeLayout?.visibility = View.GONE
        //密码过期，重置密码
        mainBinding?.libUserDialogCardActionResetPasswordLayout?.visibility = View.GONE
        when (showType) {
            SHOW_BIND_CARD_CHECK_NO_MODEL -> {
                mainBinding?.libUserDialogCardActionValidNumLayout?.visibility = View.GONE
                mainBinding?.libUserDialogCardActionNumberLayout?.visibility = View.VISIBLE

                mainBinding?.libUserDialogCardActionTitle?.text = "卡号绑定"
                mainBinding?.libUserDialogCardActionCommitConfirm?.text = "下一步"

                if (mainBinding?.libUserDialogCardActionNumberEditor?.text?.trim()?.length ?: 0 > 0) {
                    mainBinding?.libUserDialogCardActionCommitConfirm?.setBackgroundColor(Color.TRANSPARENT)
                }

                validBindCardNumber()

                mainBinding?.libUserDialogCardActionNumberEditor?.postDelayed({
                    mainBinding?.libUserDialogCardActionNumberEditor.apply {
                        openSoftKeyboard(this)
                    }
                }, 1000)
            }

            SHOW_BIND_CARD_ACTIONED_PASSWORD_MODEL -> {
                mainBinding?.libUserDialogCardActionPasswordLayout?.visibility = View.VISIBLE
                mainBinding?.libUserDialogCardActionValidNotifyLayout?.visibility = View.GONE
                mainBinding?.libUserDialogCardActionBack?.visibility = View.VISIBLE

                mainBinding?.libUserDialogCardActionTitle?.text = "输入密码"
                mainBinding?.libUserDialogCardActionCommitConfirm?.text = "确认绑定"

                validActionedBindCard()

                mainBinding?.libUserDialogCardActionPasswordEditor?.postDelayed({
                    openSoftKeyboard(mainBinding?.libUserDialogCardActionPasswordEditor)
                }, 200)
            }

            SHOW_BIND_CARD_ACTION_PROCESS_MODEL -> {
                mainBinding?.libUserDialogCardActionValidLayout?.visibility = View.VISIBLE
                mainBinding?.libUserDialogCardActionBack?.visibility = View.VISIBLE
                mainBinding?.libUserDialogCardActionValidNotify?.text = "此卡尚未激活，请先激活。"

                mainBinding?.libUserDialogCardActionTitle?.text = "激活绑定"
                mainBinding?.libUserDialogCardActionCommitConfirm?.text = "下一步"

                mainBinding?.libUserDialogCardActionValidNumValNotify?.text = "*请见实体卡卡面上的激活码信息"
                mainBinding?.libUserDialogCardActionValidNumValNotify?.setTextColor(Color.parseColor("#999999"))
                //mainBinding?.libUserDialogCardActionValidPasswordNewNotify?.visibility = View.GONE
                //mainBinding?.libUserDialogCardActionValidPasswordCheckNotify?.visibility = View.GONE
                mainBinding?.libUserDialogCardActionValidPasswordNew?.setPassword1ErrorNotify("")
                mainBinding?.libUserDialogCardActionValidPasswordNew?.setPassword2ErrorNotify("")

                switchActionBindNewCardView(true)
                validActionBindNewCard()
            }

            SHOW_UPDATE_PASSWORD_MODEL -> {
                mainBinding?.libUserDialogCardActionUpdatePasswordLayout?.visibility = View.VISIBLE
                val forgetTag = mainBinding?.libUserDialogCardActionSafePasswordForget?.tag ?: "1"
                if (forgetTag == "2") {
                    mainBinding?.libUserDialogCardActionValidNumLayout?.visibility = View.GONE
                    mainBinding?.libUserDialogCardActionBack?.visibility = View.VISIBLE
                } else {
                    mainBinding?.libUserDialogCardActionValidNumLayout?.visibility = View.VISIBLE
                }
                mainBinding?.libUserDialogCardActionValidNotify?.text = "系统发现该卡尚未设置密码，请先设置密码。"
                val mPhone = Cache.userInfo?.phone ?: ""
                val phone = dealPhone2AddStar(mPhone)
                val phoneAreaCode = Cache.userInfo?.phoneAreaCode?.alias
                mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePhoneNum?.text = "$phoneAreaCode  $phone"
                mainBinding?.libUserDialogCardActionTitle?.text = "请设置密码"
                mainBinding?.libUserDialogCardActionCommitConfirm?.text = "下一步"

                val valueCardMillis = Poseidon.getString("value_card_millis")
                val tempVal = valueCardMillis.split(",")
                if (tempVal.size == 2) {
                    val userVal1 = Cache.userInfo?.id + Cache.userInfo?.userCode
                    val userVal2 = tempVal[0]
                    val oldtimeMillis = tempVal[1].toLong()
                    val diffTimeMillis = 60 * 1000L - ((System.currentTimeMillis() / 1000L * 1000L) - oldtimeMillis)
                    if (userVal1 == userVal2 && diffTimeMillis > 0 && diffTimeMillis < (60 * 1000L)) {
                        updateSmsCodeTimerView(diffTimeMillis)
                    }
                }

                switchUpdatePasswordView(true)
                validUpdatePassword()

                mainBinding?.libUserDialogCardActionUpdatePasswordNew?.postDelayed({
                    mainBinding?.libUserDialogCardActionUpdatePasswordNew?.openSoftKeyboard(1)
                }, 200)
            }

            SHOW_SAFE_MODEL -> {
                mainBinding?.libUserDialogCardActionSafeLayout?.visibility = View.VISIBLE
                mainBinding?.libUserDialogCardActionValidNotify?.text = "为确保您的财物安全，本次需要输入密码验证身份。"

                mainBinding?.libUserDialogCardActionTitle?.text = "安全校验"
                mainBinding?.libUserDialogCardActionCommitConfirm?.text = "确认"

                validSafePassword()

                mainBinding?.libUserDialogCardActionSafePasswordEditor?.postDelayed({
                    openSoftKeyboard(mainBinding?.libUserDialogCardActionSafePasswordEditor)
                }, 1000)
            }

            SHOW_RESET_MODEL -> {
                mainBinding?.libUserDialogCardActionResetPasswordLayout?.visibility = View.VISIBLE
                mainBinding?.libUserDialogCardActionValidNotify?.text = "您的密码强度较弱，为了您的财物安全，请重新设置密码。密码只能是6到24位的 数字，且数字不能连续6位相同或者连续。"

                mainBinding?.libUserDialogCardActionTitle?.text = "重新设置密码"
                mainBinding?.libUserDialogCardActionCommitConfirm?.text = "确认"

                validResetPassword()

                mainBinding?.libUserDialogCardActionResetPasswordBad?.postDelayed({
                    mainBinding?.libUserDialogCardActionResetPasswordBad?.openSoftKeyboard(1)
                }, 200)
            }
        }

    }

    /**
     * 显示或者隐藏密码
     */
    private fun hideShowPassword(passwordEditor: EditText?, passwordEditorShow: ImageView?) {
        val isPwdShow: String = (passwordEditorShow?.tag ?: "0") as String
        if ("0" == isPwdShow) {
            passwordEditorShow?.tag = "1"
            passwordEditor?.transformationMethod = HideReturnsTransformationMethod.getInstance()
            passwordEditor?.text?.length?.let {
                passwordEditor.setSelection(
                    it
                )
            }
            passwordEditorShow?.setImageResource(R.drawable.lib_framework_pwd_show)
        } else {
            passwordEditorShow?.tag = "0"
            passwordEditor?.transformationMethod = PasswordTransformationMethod.getInstance()
            passwordEditor?.text?.length?.let {
                passwordEditor.setSelection(
                    it
                )
            }
            passwordEditorShow?.setImageResource(R.drawable.lib_framework_pwd_un_show)
        }
    }

    /**
     * 初始化处理
     */
    private fun restInitStatusView() {
        switchViewTypeModel(SHOW_BIND_CARD_CHECK_NO_MODEL, "")

        mainBinding?.libUserDialogCardActionNumberEditor?.setText("")
        mainBinding?.libUserDialogCardActionPasswordEditor?.setText("")
        mainBinding?.libUserDialogCardActionValidNumValEditor?.setText("")
        //mainBinding?.libUserDialogCardActionValidPasswordNewEditor?.setText("")
        //mainBinding?.libUserDialogCardActionValidPasswordCheckEditor?.setText("")
        mainBinding?.libUserDialogCardActionValidPasswordNew?.reset()
        mainBinding?.libUserDialogCardActionUpdatePasswordValidCodeEditor?.setText("")
        //mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordEditor?.setText("")
        //mainBinding?.libUserDialogCardActionUpdatePasswordValidCodePasswordCheckEditor?.setText("")
        mainBinding?.libUserDialogCardActionUpdatePasswordNew?.reset()
        mainBinding?.libUserDialogCardActionSafePasswordEditor?.setText("")
//        mainBinding?.libUserDialogCardActionResetPasswordEditor?.setText("")
//        mainBinding?.libUserDialogCardActionResetPasswordCheckEditor?.setText("")
        mainBinding?.libUserDialogCardActionResetPasswordBad?.reset()

        mainBinding?.libUserDialogCardActionSafePasswordForget?.tag = "1"
    }


    private fun openSoftKeyboard(view: View?) {
        if (null != view) {
            view.isFocusable = true
            view.isFocusableInTouchMode = true
            view.requestFocus()

            if (context?.getSystemService(Context.INPUT_METHOD_SERVICE) != null) {
                val imm: InputMethodManager = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
                imm.showSoftInput(view, 0)
            }
        }
    }

    private fun hideKeyBrod() {
        if (context?.getSystemService(Context.INPUT_METHOD_SERVICE) != null) {
            val imm: InputMethodManager = context?.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(dialog?.window?.decorView?.windowToken, 0)
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        if (countDownTimer != null) {
            countDownTimer?.cancel()
            countDownTimer = null
        }

        restInitStatusView()
        super.onDismiss(dialog)
    }

    companion object {
        /**********************************************Commit-Type*********************************************/
        /**
         * 绑定储值卡-检查卡号模块
         */
        val SHOW_BIND_CARD_CHECK_NO_MODEL = 1

        /**
         * 已激活卡设置密码模块
         */
        val SHOW_BIND_CARD_ACTIONED_PASSWORD_MODEL = 2

        /**
         * 未激活卡激活流程模块
         */
        val SHOW_BIND_CARD_ACTION_PROCESS_MODEL = 3

        /**
         * 更新密码模块(老卡无密码)
         */
        val SHOW_UPDATE_PASSWORD_MODEL = 4

        /**
         * 安全模块（老卡有密码）
         */
        val SHOW_SAFE_MODEL = 5

        /**
         * 密码过期重置模块（老卡有密码）
         */
        val SHOW_RESET_MODEL = 6

        /**********************************************Other-Commit*********************************************/
        /**
         * 发送验证码
         */
        val BUTTON_ACTION_SEND_MESSAGE = 10

        /**
         * 确认密码获取焦点，校验弱密码
         */
        val BUTTON_ACTION_BAD_PASSWORD = 11

        /**
         * 销毁dialog对象
         */
        val BUTTON_ACTION_DESTROY = 21

        /**********************************************Map-Key**********************************************/
        /**
         * 卡片号码
         */
        val PARAMS_KEY_CARD_NO = "card_number"

        /**
         * 卡片密码
         */
        val PARAMS_KEY_CARD_PWD = "card_pwd"

        /**
         * 卡片老密码
         */
        val PARAMS_KEY_CARD_OLD_PWD = "card_old_pwd"

        /**
         * 激活码
         */
        val PARAMS_KEY_CARD_ACTION_CODE = "card_action_code"

        /**
         * 激活流程步骤
         */
        val PARAMS_KEY_CARD_ACTION_STEP = "card_action_step"

        /**
         * 发送验证码业务类型
         */
        val PARAMS_KEY_SEND_MSG_TYPE = "action_send_message_type"

        /**
         * 发送验证码业务区号
         */
        val PARAMS_KEY_SEND_MSG_PHONE_AREA = "action_send_message_phone_area"

        /**
         * 发送验证码业务电话号码
         */
        val PARAMS_KEY_SEND_MSG_PHONE = "action_send_message_phone"

        /**
         * 发送验证码
         */
        val PARAMS_KEY_SEND_MSG_CODE = "action_send_message_code"

        /**
         * 当前Dialog类型MODEL
         */
        val PARAMS_KEY_CURRENT_MODEL = "action_current_model"

    }

}