package com.sisyphe.user.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.authorization.retrofit.AuthorizationViewModel
import com.sisyphe.authorization.retrofit.request.ModifyUserInfoRequest

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityPersonalNickBinding
import dagger.hilt.android.AndroidEntryPoint

//@Route(path = Router.ActivityScope.updateNickNameAct, name = "更新昵称")
@AndroidEntryPoint
class PersonalNickActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var mainBinding: LibUserActivityPersonalNickBinding

    private val authorizationViewModel: AuthorizationViewModel by viewModels()

    private val PAGE_SOURCE_REGISTER_PERSONAL = "1"

    @Autowired(name = CommonConstant.BundleKey.NICK_NAME_KEY)
    @JvmField
    var nickName = ""

    @Autowired(name = CommonConstant.BundleKey.NICK_NAME_SOURCE_KEY)
    @JvmField
    var sourcePage: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityPersonalNickBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        statusBarLightMode()
        setStatusBarColor(R.color.lib_user_white)

        ARouter.getInstance().inject(this)

        getIntentDataEco()

        setOnClickListener()

        onEditTextChangeListener()

//        mainBinding.libUserPersonalNickTitle.layoutParams =
//            (mainBinding.libUserPersonalNickTitle.layoutParams as ConstraintLayout.LayoutParams).apply {
//                setMargins(0, statusBarHeight(), 0, 0)
//            }
    }

    private fun getIntentDataEco() {
        mainBinding.libUserPersonalEtNickName.setText(nickName)
        if (nickName.isNotEmpty()) {
            mainBinding.libUserPersonalNickDel.visibility = View.VISIBLE
        } else {
            mainBinding.libUserPersonalNickDel.visibility = View.GONE
        }
    }

    private fun setOnClickListener() {
        mainBinding.libUserPersonalNickTitleBack.setRepeatClickListener(this)
        mainBinding.libUserPersonalNickTitleCommit.setRepeatClickListener(this)
        mainBinding.libUserPersonalNickDel.setRepeatClickListener(this)
    }

    private fun onEditTextChangeListener() {
        mainBinding.libUserPersonalEtNickName.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence, start: Int, before: Int, count: Int) {}

            @SuppressLint("UseCompatLoadingForDrawables")
            override fun afterTextChanged(s: Editable) {
                if (TextUtils.isEmpty(mainBinding.libUserPersonalEtNickName.text.toString())) {
                    mainBinding.libUserPersonalNickDel.visibility = View.GONE
                } else {
                    mainBinding.libUserPersonalNickDel.visibility = View.VISIBLE
                }
                /**
                 * 1、为空置灰
                 * 2、只在昵称后加了空格，保存按钮置灰
                 */
                if (TextUtils.isEmpty(mainBinding.libUserPersonalEtNickName.text.toString().trim()) || mainBinding.libUserPersonalEtNickName.text.toString()
                        .trimEnd() == nickName.trim()
                ) {
                    mainBinding.libUserPersonalNickTitleCommit.setTextColor(ResourcesCompat.getColor(resources, R.color.lib_framework_gray_999999, null))
                    mainBinding.libUserPersonalNickTitleCommit.isEnabled = false
                } else {
                    mainBinding.libUserPersonalNickTitleCommit.setTextColor(ResourcesCompat.getColor(resources, R.color.lib_framework_black, null))
                    mainBinding.libUserPersonalNickTitleCommit.isEnabled = true
                }
            }
        })
    }

    override fun onClick(view: View) {
        when (view.id) {
            R.id.lib_user_personal_nick_title_back -> finish()
            R.id.lib_user_personal_nick_title_commit -> {
                if (TextUtils.isEmpty(mainBinding.libUserPersonalEtNickName.text.toString().trim())) {
                    toast("请输入昵称")
                } else if (mainBinding.libUserPersonalEtNickName.text.toString().trimStart().length < mainBinding.libUserPersonalEtNickName.text.toString().length) {
                    /* 1.只在昵称前/前后加了空格，点击保存按钮，toast提示“昵称不能以空格开头，请修改后提交” */
                    toast("昵称不能以空格开头，请修改后提交")
                } else {
                    if (sourcePage == PAGE_SOURCE_REGISTER_PERSONAL) {
                        val intent = Intent()
                        intent.putExtra(CommonConstant.BundleKey.NICK_NAME_KEY, mainBinding.libUserPersonalEtNickName.text.toString().trim())
                        setResult(RESULT_OK, intent)
                        finish()
                    } else {
                        requestNick(mainBinding.libUserPersonalEtNickName.text.toString().trim())
                    }
                }
            }

            R.id.lib_user_personal_nick_del -> {
                mainBinding.libUserPersonalEtNickName.setText("")
            }

            else -> {
            }
        }
    }

    /**
     * 修改用户昵称
     */
    private fun requestNick(nickName: String) {
        authorizationViewModel.modifyUserInfo(ModifyUserInfoRequest(nickName = nickName)).observe(this) { response ->
            response.response?.let {
                setResult(RESULT_OK, Intent().apply {
                    putExtra(CommonConstant.BundleKey.NICK_NAME_KEY, mainBinding.libUserPersonalEtNickName.text.toString().trim())
                })
                finish()
            } ?: response.errorResponse?.let {
                when (val code = it.errorType) {
                    401, 403 -> {
                        // 401，403需要登录
                        LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", code))
                    }

                    7007 -> {
                        toast(it.errorMessage)
                        finish()
                    }

                    else -> {
                        toast(it.errorMessage)
                    }
                }
            }
        }
//        modifyUserInfo(
//            nickname = nickName,
//            success = {
//                val intent = Intent()
//                intent.putExtra(CommonConstant.BundleKey.NICK_NAME_KEY, mainBinding.libUserPersonalEtNickName.text.toString().trim())
//                setResult(RESULT_OK, intent)
//                finish()
//            },
//            failure = { code, msg ->
//                when (code) {
//                    "401", "403" -> {
//                        // 401，403需要登录
//                        LoginInvalidInterceptor.invalidLoginInterceptorDeal(code)
//                    }
//                    "7007" -> {
//                        // 7007:待审核
//                        toast(msg)
//                        finish()
//                    }
//                    else -> {
//                        toast(msg)
//                    }
//                }
//            }
//        )
    }
}