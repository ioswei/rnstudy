package com.sisyphe.user.activity.card.dialog

import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.gaea.viewModel.MoneyCardViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.framework.widget.CustomPasswordView.OnResultListener
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.gaea.pojo.request.FamilyCardGetCardRequest
import com.sisyphe.gaea.pojo.response.FamilyCardPickupGiftResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserLayoutFamilyCardSetPasswordDialogBinding
import java.util.regex.Pattern


/**
 * 设置亲情卡支付密码
 */
class FamilyCardGetCardDialog @JvmOverloads constructor(
    val block: ((Boolean, FamilyCardPickupGiftResponse.DataBean?, String) -> Unit)? = null,
) : DialogFragment() {
    private val moneyCardViewModel: MoneyCardViewModel by viewModels()
    private var cardEntity: StoredValueCardEntity? = null
    private var password1 = ""
    private var password2 = ""
    private var binding: LibUserLayoutFamilyCardSetPasswordDialogBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        dialog?.window?.apply {
            requestFeature(Window.FEATURE_NO_TITLE)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }

        return inflater.inflate(R.layout.lib_user_layout_family_card_set_password_dialog, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding = LibUserLayoutFamilyCardSetPasswordDialogBinding.bind(view)
        initView()
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        dialog?.setCanceledOnTouchOutside(true)
        super.onActivityCreated(savedInstanceState)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)
        dialog?.window?.setWindowAnimations(R.style.lib_framework_theme_dialog_scale_animation)
        dialog?.setOnKeyListener(object : DialogInterface.OnKeyListener {
            override fun onKey(dialog: DialogInterface?, keyCode: Int, event: KeyEvent?): Boolean {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    return false
                }
                return false
            }

        })
    }

    fun open(fragmentManager: FragmentManager, cardEntity: StoredValueCardEntity) {
        this.cardEntity = cardEntity
        show(fragmentManager, SisypheFragmentDialog::class.java.simpleName)
    }


    private fun initView() {
        binding?.libUserLayoutFamilyCardSetPasswordDialogCancel?.setRepeatClickListener {
            dismiss()
        }

        binding?.libUserLayoutFamilyCardSetPasswordDialogOk?.setRepeatClickListener {
            // 跳转设置支付密码
            requestGetCard(inviteId = cardEntity?.inviteId ?: "", password = password1)
        }

        /*
                binding?.libUserLayoutFamilyCardSetPasswordDialogPassword1?.setInputChangeListener(object : OnInputChangeListener {
                    override fun onFinish(text: String) {
                        password1 = text

                        requestBadPassword(text, 1)

                        binding?.libUserLayoutFamilyCardSetPasswordDialogOk.apply {
                            if (password1 != "" && password2 != "" && password1 == password2) {
                                this?.isEnabled = true
                                this?.setBackgroundResource(R.drawable.lib_framework_shape_green_right_bottom_corners_12)
                                this?.setTextColor(Color.parseColor("#FFFFFF"))
                            } else {
                                this?.isEnabled = false
                                this?.setBackgroundResource(R.drawable.lib_framework_shape_gray_right_bottom_corners_12)
                                this?.setTextColor(Color.parseColor("#999999"))
                            }
                        }
                    }

                    override fun onChange(text: String) {
                        password1 = text

                        binding?.libUserLayoutFamilyCardSetPasswordDialogOk.apply {
                            if (password1 != "" && password2 != "" && password1 == password2) {
                                this?.isEnabled = true
                                this?.setBackgroundResource(R.drawable.lib_framework_shape_green_right_bottom_corners_12)
                                this?.setTextColor(Color.parseColor("#FFFFFF"))
                            } else {
                                this?.isEnabled = false
                                this?.setBackgroundResource(R.drawable.lib_framework_shape_gray_right_bottom_corners_12)
                                this?.setTextColor(Color.parseColor("#999999"))
                            }
                        }
                    }

                })
                binding?.libUserLayoutFamilyCardSetPasswordDialogPassword2?.setInputChangeListener(object : OnInputChangeListener {
                    override fun onFinish(text: String) {
                        password2 = text

                        binding?.libUserLayoutFamilyCardSetPasswordDialogPassword2Error.apply {
                            if (password1 != "" && password2 != "" && password1 == password2) {
                                this?.visibility = View.GONE
                            } else {
                                this?.visibility = View.VISIBLE
                                this?.text = "两次密码输入不一致"
                            }
                        }

                        binding?.libUserLayoutFamilyCardSetPasswordDialogOk.apply {
                            if (password1 != "" && password2 != "" && password1 == password2) {
                                this?.isEnabled = true
                                this?.setBackgroundResource(R.drawable.lib_framework_shape_green_right_bottom_corners_12)
                                this?.setTextColor(Color.parseColor("#FFFFFF"))
                            } else {
                                this?.isEnabled = false
                                this?.setBackgroundResource(R.drawable.lib_framework_shape_gray_right_bottom_corners_12)
                                this?.setTextColor(Color.parseColor("#999999"))
                            }
                        }
                    }

                    override fun onChange(text: String) {
                        password2 = text

                        binding?.libUserLayoutFamilyCardSetPasswordDialogOk.apply {
                            if (password1 != "" && password2 != "" && password1 == password2) {
                                this?.isEnabled = true
                                this?.setBackgroundResource(R.drawable.lib_framework_shape_green_right_bottom_corners_12)
                                this?.setTextColor(Color.parseColor("#FFFFFF"))
                            } else {
                                this?.isEnabled = false
                                this?.setBackgroundResource(R.drawable.lib_framework_shape_gray_right_bottom_corners_12)
                                this?.setTextColor(Color.parseColor("#999999"))
                            }
                        }
                    }

                })
         */


        binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor1?.setOnResultListener(object : OnResultListener {
            override fun finish(result: String?) {
                password1 = result ?: ""

                requestBadPassword(result ?: "", 1)
                if (password1 != "" && password2 != "" && password1 == password2) {
                    binding?.libUserLayoutFamilyCardSetPasswordDialogPassword2Error?.visibility = View.GONE
                }

                binding?.libUserLayoutFamilyCardSetPasswordDialogOk.apply {
                    if (password1 != "" && password2 != "" && password1 == password2) {
                        this?.isEnabled = true
                        this?.setBackgroundResource(R.drawable.lib_framework_shape_green_right_bottom_corners_12)
                        this?.setTextColor(Color.parseColor("#FFFFFF"))
                    } else {
                        this?.isEnabled = false
                        this?.setBackgroundResource(R.drawable.lib_framework_shape_gray_right_bottom_corners_12)
                        this?.setTextColor(Color.parseColor("#999999"))
                    }
                }

                binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor2?.onPerformClick()
            }

            override fun typing(typing: String?) {
                password1 = typing ?: ""

                binding?.libUserLayoutFamilyCardSetPasswordDialogOk.apply {
                    if (
                        password1 != ""
                        && password2 != ""
                        && password1 == password2
                        && password1.length == 6
                        && password2.length == 6
                    ) {
                        this?.isEnabled = true
                        this?.setBackgroundResource(R.drawable.lib_framework_shape_green_right_bottom_corners_12)
                        this?.setTextColor(Color.parseColor("#FFFFFF"))
                    } else {
                        this?.isEnabled = false
                        this?.setBackgroundResource(R.drawable.lib_framework_shape_gray_right_bottom_corners_12)
                        this?.setTextColor(Color.parseColor("#999999"))
                    }
                }
            }

        })


        binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor2?.setOnResultListener(object : OnResultListener {
            override fun finish(result: String?) {
                password2 = result ?: ""
                binding?.libUserLayoutFamilyCardSetPasswordDialogPassword2Error.apply {
                    if (password1 != "" && password2 != "" && password1 == password2) {
                        this?.visibility = View.GONE
                    } else {
                        this?.visibility = View.VISIBLE
                        this?.text = "两次密码输入不一致"
                    }
                }

                binding?.libUserLayoutFamilyCardSetPasswordDialogOk.apply {
                    if (
                        password1 != ""
                        && password2 != ""
                        && password1 == password2
                        && password1.length == 6
                        && password2.length == 6
                    ) {
                        this?.isEnabled = true
                        this?.setBackgroundResource(R.drawable.lib_framework_shape_green_right_bottom_corners_12)
                        this?.setTextColor(Color.parseColor("#FFFFFF"))
                    } else {
                        this?.isEnabled = false
                        this?.setBackgroundResource(R.drawable.lib_framework_shape_gray_right_bottom_corners_12)
                        this?.setTextColor(Color.parseColor("#999999"))
                    }
                }
            }

            override fun typing(typing: String?) {
                password2 = typing ?: ""

                binding?.libUserLayoutFamilyCardSetPasswordDialogOk.apply {
                    if (password1 != "" && password2 != "" && password1 == password2) {
                        this?.isEnabled = true
                        this?.setBackgroundResource(R.drawable.lib_framework_shape_green_right_bottom_corners_12)
                        this?.setTextColor(Color.parseColor("#FFFFFF"))
                    } else {
                        this?.isEnabled = false
                        this?.setBackgroundResource(R.drawable.lib_framework_shape_gray_right_bottom_corners_12)
                        this?.setTextColor(Color.parseColor("#999999"))
                    }
                }
            }

        })
        binding?.libUserLayoutFamilyCardSetPasswordDialogPassword1Check?.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                //显示
                binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor1?.setShowPassword(false)
            } else {
                //带星
                binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor1?.setShowPassword(true)
            }
        }
        binding?.libUserLayoutFamilyCardSetPasswordDialogPassword2Check?.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                //显示
                binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor2?.setShowPassword(false)
            } else {
                //带星
                binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor2?.setShowPassword(true)
            }
        }

        binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor1?.apply {
            setShowCursor(true)

            setClickListener {
                setShowCursor(true)

                binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor2?.setShowCursor(false)
            }
        }
        binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor2?.apply {
            setClickListener {
                setShowCursor(true)

                binding?.libUserLayoutFamilyCardSetPasswordDialogPasswordEditor1?.setShowCursor(false)
            }
        }
    }

    /**
     * 领卡
     */
    private fun requestGetCard(inviteId: String, password: String) {
        moneyCardViewModel.familyCardGetCard(FamilyCardGetCardRequest(inviteId, password)).observeForever {
            if (it.response != null) {
                //领取成功
                block?.invoke(true, it.response?.data, it.response?.message ?: "")
                dismiss()
            } else if (it.errorResponse != null) {
                //领取失败
                block?.invoke(false, null, it.errorResponse?.errorMessage ?: "")
                dismiss()
            }
        }
    }

    /**
     * 弱密码校验
     */
    private fun requestBadPassword(password: String, passwordType: Int) {
        moneyCardViewModel.badPasswrodCheck(password).observe(this) {
            if (it.response != null) {
                val badPassword = it.response?.data?.badPassword
                val badPasswordReason = it.response?.data?.badPasswordReason ?: ""
                if (passwordType == 1) {
                    binding?.libUserLayoutFamilyCardSetPasswordDialogPassword1Error.apply {
                        if (badPassword == true && badPasswordReason != "") {
                            this?.visibility = View.VISIBLE
                            this?.text = badPasswordReason
                        } else {
                            this?.visibility = View.GONE
                        }
                    }
                } else if (passwordType == 2) {
                    binding?.libUserLayoutFamilyCardSetPasswordDialogPassword2Error.apply {
                        if (badPassword == true && badPasswordReason != "") {
                            this?.visibility = View.VISIBLE
                            this?.text = badPasswordReason
                        } else {
                            this?.visibility = View.GONE
                        }
                    }
                }
            } else {
                // 弱密码校验，是否执行错误提醒
            }
        }
    }

    private fun verifyPassword1(password1: String): String? {
        //数字不是连续的
        val reg1 =
            "^(?:(\\d)(?!((?<=9)8|(?<=8)7|(?<=7)6|(?<=6)5|(?<=5)4|(?<=4)3|(?<=3)2|(?<=2)1|(?<=1)0){5})(?!\\1{5})(?!((?<=0)1|(?<=1)2|(?<=2)3|(?<=3)4|(?<=4)5|(?<=5)6|(?<=6)7|(?<=7)8|(?<=8)9){5})){6}$"
        //数字不是重复的
        val reg2 = "^(?=.*\\d+)(?!.*?(\\d)\\1{5})\\d{6}$"
        return if (!Pattern.matches(reg1, password1)) {
            "请勿设置6位连续数字（如：123456）"
        } else if (!Pattern.matches(reg2, password1)) {
            "请勿设置6位相同数字（如：111111）"
        } else {
            null
        }

    }

    private fun verifyPassword2(password1: String, password2: String): String? {
        //数字不是连续的
        val reg1 =
            "^(?:(\\d)(?!((?<=9)8|(?<=8)7|(?<=7)6|(?<=6)5|(?<=5)4|(?<=4)3|(?<=3)2|(?<=2)1|(?<=1)0){5})(?!\\1{5})(?!((?<=0)1|(?<=1)2|(?<=2)3|(?<=3)4|(?<=4)5|(?<=5)6|(?<=6)7|(?<=7)8|(?<=8)9){5})){6}$"
        //数字不是重复的
        val reg2 = "^(?=.*\\d+)(?!.*?(\\d)\\1{5})\\d{6}$"
        return if (!Pattern.matches(reg1, password1)) {
            "请勿设置6位连续数字（如：123456）"
        } else if (!Pattern.matches(reg2, password1)) {
            "请勿设置6位相同数字（如：111111）"
        } else if (password1 == "" || password2 == "") {
            "密码不能为空"
        } else if (password1 != password2) {
            "两次密码输入不一致"
        } else {
            null
        }

    }

}

