package com.sisyphe.user.activity

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.lego.basic.LegoText
import com.lego.component.LegoActionBar
import com.lego.design.lego_design_color_text_icon_black_4
import com.lego.design.lego_design_label_05_500
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.authorization.retrofit.request.ModifyUserInfoRequest
import com.sisyphe.login.util.LoginInvalidInterceptor
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.viewModel.LocalAuthorizationViewModel
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.updateNickNameAct, name = "compose更新昵称")
@AndroidEntryPoint
class ModifyNickNameActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.NICK_NAME_KEY)
    @JvmField
    var nickName = ""

    @Autowired(name = CommonConstant.BundleKey.NICK_NAME_SOURCE_KEY)
    @JvmField
    var sourcePage: String? = ""

    private val mAuthorizationViewModel: LocalAuthorizationViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)

        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(android.graphics.Color.WHITE)
            navigationBarColor(android.graphics.Color.parseColor("#f0f0f0"))
        }

        setContent {
            //默认主题
            MaterialTheme {
                SimpleTopBar()
            }
        }

        mAuthorizationViewModel.updateTextState(nickName)
    }

    @Preview
    @Composable
    fun Preview() {
        SimpleTopBar()
    }


    @Composable
    fun SimpleTopBar() {
        val modifyUserInfoRequest = mAuthorizationViewModel.feedBackRequestLiveData.observeAsState(ModifyUserInfoRequest())
        val modifyUserInfoState = mAuthorizationViewModel.modifyUserInfoOfLiveData.observeAsState()

        when (val response = modifyUserInfoState.value) {
            is RemoteWrapResponse.Success -> {
                toast("保存成功")
                onBackPressed()
            }

            is RemoteWrapResponse.Error -> {
                toast(response.errorResponse?.errorMessage)
                val errorResponse = response.errorResponse
                when (val errorType = errorResponse?.errorType) {
                    401, 403 -> {
                        // 401，403需要登录
                        LoginInvalidInterceptor.invalidLoginInterceptorDeal(String.format("%d", errorType))
                    }

                    7007 -> {
                        toast(errorResponse.errorMessage)
                        onBackPressed()
                    }

                    else -> {
                        toast(errorResponse?.errorMessage)
                    }
                }
            }

            else -> {

            }
        }

        //脚手架
        Scaffold(
            //默认顶部
            topBar = {
                //compose 控件
                LegoActionBar(
                    title = "昵称",
                    navigationIconRes = R.drawable.lib_framework_ic_back_dark,
                    navigationClick = {
                        this.finish()
                    },
                    actions = {
                        Box(
                            modifier = Modifier
                                .fillMaxHeight()
                                .padding(end = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                fontSize = 14.sp,
                                text = "保存",
                                color = if (modifyUserInfoRequest.value.nickName.isNotEmpty()) {
                                    Color(0xff000000)
                                } else {
                                    Color.Gray
                                },
                                modifier = Modifier.clickable(enabled = modifyUserInfoRequest.value.nickName.isNotEmpty()) {
                                    if (sourcePage == "1") {
                                        val intent = Intent()
                                        intent.putExtra(CommonConstant.BundleKey.NICK_NAME_KEY, nickName.trim())
                                        setResult(RESULT_OK, intent)
                                        finish()
                                    } else {
                                        if (modifyUserInfoRequest.value.nickName.trim().length in 1..15) {
                                            mAuthorizationViewModel.modifyUserInfoForCompose(modifyUserInfoRequest.value)
                                        } else {
                                            toast("昵称长度受限")
                                        }
                                    }
                                }
                            )
                        }
                    }
                )
            },
        ) {
            Column(
                modifier = Modifier.padding(top = 8.dp),
                horizontalAlignment = Alignment.End
            ) {
                Row(
                    modifier = Modifier
                        .padding(it)
                        .fillMaxWidth()
                        .height(55.dp)
                        .background(Color.Red)
                ) {
                    TextField(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                color = Color.White,
                                shape = RoundedCornerShape(0.dp)
                            ),
                        value = modifyUserInfoRequest.value.nickName,
                        placeholder = {
                            Text(text = "请输入昵称", color = Color.Gray)
                        },
                        shape = RoundedCornerShape(0.dp),
                        onValueChange = { nickname ->
                            //原版逻辑有2个需求，1当nickname为空的时候，删除按钮隐藏
                            // 2 保存按钮不能点击且置灰
                            mAuthorizationViewModel.updateTextState(nickname)
                        },
                        colors = TextFieldDefaults.colors(
                            focusedContainerColor = Color.White,
                            unfocusedContainerColor = Color.White,
                            unfocusedIndicatorColor = Color.Transparent,
                            focusedIndicatorColor = Color.Transparent,
                        ),
                        //尾部内容
                        suffix = {
                            if (modifyUserInfoRequest.value.nickName.isNotEmpty()) {
                                Box(
                                    modifier = Modifier.width(55.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(painter = painterResource(id = R.drawable.lib_user_ic_close_gray),
                                        contentDescription = "",
                                        modifier = Modifier.clickable {
                                            mAuthorizationViewModel.updateTextState("")
                                        })
                                }
                            }
                        },
                        textStyle = TextStyle(
                            color = Color.Black,
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp,
                        )
                    )
                }

                LegoText(
                    "限制1-15个字符",
                    color = lego_design_color_text_icon_black_4,
                    attribute = lego_design_label_05_500,
                    modifier = Modifier.padding(end = 5.dp, top = 5.dp),
                )

            }
        }
    }
}