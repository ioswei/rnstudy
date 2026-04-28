package com.sisyphe.framework.widget

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkSetPasswordBinding
import com.sisyphe.framework.widget.VerifySetPasswordView.BlockType


/**
 * 验证设置密码控件
 */
class VerifySetPasswordView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private var binding: LibFrameworkSetPasswordBinding
    private var mSoftKeyboardAutoShow = true //是否自动打开软键盘
    private var mSoftKeyboardAutoClose = true //是否自动关闭软键盘（输入内容长度==最大长度）


    /**
     * @param BlockType 回调类型
     * @param String password1:回调内容
     * @param String password2:回调内容
     */
    private var mBlock: ((BlockType, String, String) -> Unit)? = null

    private var password1 = ""
    private var password2 = ""

    init {
        binding = LibFrameworkSetPasswordBinding.inflate(LayoutInflater.from(context), this, true)
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        val typedArray = context.obtainStyledAttributes(attrs, R.styleable.VerifySetPasswordView)
        //自动弹出键盘
        mSoftKeyboardAutoShow = typedArray.getBoolean(R.styleable.VerifySetPasswordView_password_softKeyboardAutoShow, true)
        //自动隐藏键盘
        mSoftKeyboardAutoClose = typedArray.getBoolean(R.styleable.VerifySetPasswordView_password_softKeyboardAutoClose, true)
        //回收
        typedArray.recycle()

        initView()
    }

    private fun initView() {
        binding.libFrameworkSetPasswordEditor1.apply {
            setOnResultListener(object : CustomPasswordView.OnResultListener {
                override fun finish(result: String?) {
                    //输入完成，跳转下一密码输入框
                    password1 = result ?: ""
                    if (password1 != "" && password2 != "" && password1 == password2) {
                        binding.libFrameworkSetPassword2Error.visibility = View.INVISIBLE
                    } else if (password1.length == 6 && password2.length == 6) {
                        binding.libFrameworkSetPassword2Error.apply {
                            this.visibility = View.VISIBLE
                            this.text = "两次密码输入不一致"
                        }
                    }

                    binding.libFrameworkSetPasswordEditor2.onPerformClick()
                    // 回调到控件外层
                    mBlock?.invoke(BlockType.Password1InputFinish, password1, password2)
                }

                override fun typing(typing: String?) {
                    //每次输入调用
                    password1 = typing ?: ""

                    // 回调到控件外层
                    mBlock?.invoke(BlockType.Password1InputTyping, password1, password2)
                }

            })

            setEnableSoftKeyboardAutoShow(mSoftKeyboardAutoShow)
            setEnableSoftKeyboardAutoClose(mSoftKeyboardAutoClose)

            //处理点击后输入框焦点问题
            setShowCursor(true)
            setClickListener {
                setShowCursor(true)
                binding.libFrameworkSetPasswordEditor2.setShowCursor(false)
            }
        }
        binding.libFrameworkSetPasswordEditor2.apply {
            setOnResultListener(object : CustomPasswordView.OnResultListener {
                override fun finish(result: String?) {
                    //输入完成，跳转下一密码输入框
                    password2 = result ?: ""
                    binding.libFrameworkSetPassword2Error.apply {
                        if (password1 != "" && password2 != "" && password1 == password2) {
                            this.visibility = View.INVISIBLE
                        } else if (password1.length == 6 && password2.length == 6) {
                            this.visibility = View.VISIBLE
                            this.text = "两次密码输入不一致"
                        }
                    }
                    // 回调到控件外层
                    mBlock?.invoke(BlockType.Password2InputFinish, password1, password2)
                }

                override fun typing(typing: String?) {
                    //每次输入调用
                    password2 = typing ?: ""

                    // 回调到控件外层
                    mBlock?.invoke(BlockType.Password2InputTyping, password1, password2)
                }

            })

            setEnableSoftKeyboardAutoShow(mSoftKeyboardAutoShow)
            setEnableSoftKeyboardAutoClose(mSoftKeyboardAutoClose)

            //处理点击后输入框焦点问题
            setClickListener {
                setShowCursor(true)
                binding.libFrameworkSetPasswordEditor1.setShowCursor(false)
            }
        }

        //显示/隐藏密码框1
        binding.libFrameworkSetPassword1Check.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                //显示
                binding.libFrameworkSetPasswordEditor1.setShowPassword(false)
            } else {
                //带星
                binding.libFrameworkSetPasswordEditor1.setShowPassword(true)
            }
        }
        //显示/隐藏密码框2
        binding.libFrameworkSetPassword2Check.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                //显示
                binding.libFrameworkSetPasswordEditor2.setShowPassword(false)
            } else {
                //带星
                binding.libFrameworkSetPasswordEditor2.setShowPassword(true)
            }
        }
    }

    fun setComputerPasswordBoxSize(boxSize:Int) {
//        viewTreeObserver.addOnGlobalLayoutListener(object : OnGlobalLayoutListener {
//            override fun onGlobalLayout() {
//                viewTreeObserver.removeGlobalOnLayoutListener(this)
//                val sizeVal = (width - (16 * 2 + 10 * 5).roundPx()) / 6
//                binding.libFrameworkSetPasswordEditor1.setBoxSize(sizeVal)
//                binding.libFrameworkSetPasswordEditor2.setBoxSize(sizeVal)
//            }
//        })
//        return (screenWidth - (52 * 2 + 16 * 2 + 10 * 5).roundPx()) / 6
//        return (width - (16 * 2 + 10 * 5).roundPx()) / 6

        binding.libFrameworkSetPasswordEditor1.setBoxSize(boxSize)
        binding.libFrameworkSetPasswordEditor2.setBoxSize(boxSize)
    }

    /**
     * @param BlockType 回调类型
     * @param String 1:回调内容
     */
    fun setBlockListener(block: (BlockType, String, String) -> Unit) {
        mBlock = block
    }

    /**
     * 设置密码1的错误提示
     */
    fun setPassword1ErrorNotify(errorMessage: String) {
        binding.libFrameworkSetPassword1Error.apply {
            if (errorMessage != "") {
                this.visibility = View.VISIBLE
                this.text = errorMessage
            } else {
                this.visibility = View.INVISIBLE
            }
        }
    }

    /**
     * 设置密码2的错误提示
     */
    fun setPassword2ErrorNotify(errorMessage: String) {
        binding.libFrameworkSetPassword2Error.apply {
            if (errorMessage != "") {
                this.visibility = View.VISIBLE
                this.text = errorMessage
            } else {
                this.visibility = View.INVISIBLE
            }
        }
    }

    /**
     * 获取密码
     */
    fun getPassword(): Map<String, String> {
        val passwordMap: MutableMap<String, String> = mutableMapOf()
        passwordMap["password1"] = password1
        passwordMap["password2"] = password2
        return passwordMap
    }

    /**
     * 手动显示键盘
     * @param editorIndex->1:editor1, 2:editor2
     */
    fun openSoftKeyboard(editorIndex: Int) {
        if (editorIndex == 1) {
            binding.libFrameworkSetPasswordEditor1.onPerformClick()
        } else if (editorIndex == 2) {
            binding.libFrameworkSetPasswordEditor2.onPerformClick()
        }
    }

    fun reset() {
        binding.libFrameworkSetPasswordEditor1.setEditText("")
        binding.libFrameworkSetPasswordEditor2.setEditText("")
    }

    enum class BlockType(type: String, alias: String) {
        Password1InputFinish("PASSWORD1_INPUT_FINISH", "密码1输入完成"),
        Password2InputFinish("PASSWORD2_INPUT_FINISH", "密码2输入完成"),

        Password1InputTyping("PASSWORD1_INPUT_TYPING", "密码1输入中"),
        Password2InputTyping("PASSWORD2_INPUT_TYPING", "密码2输入中"),
    }
}