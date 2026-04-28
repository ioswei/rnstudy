package com.sisyphe.user

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Divider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.lego.component.LegoActionBar
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.gaea.pojo.request.UserAutographRequest
import com.sisyphe.gaea.pojo.response.UserExtInfoResponse
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.user.viewModel.LocalUserViewModel
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.modifyPersonalIntroduceForCompose, name = "修改个人简介For Compose")
@AndroidEntryPoint
class ModifyPersonalIntroduceActivity : ComponentActivity() {

    private val userViewModel: LocalUserViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.USER_EXT_INFO)
    @JvmField
    var userExtInfo: UserExtInfoResponse? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(android.graphics.Color.WHITE)
            navigationBarColor(android.graphics.Color.parseColor("#F0F0F0"))
        }

        ARouter.getInstance().inject(this)

        setContent {
            MaterialTheme {
                val userAutographRequestLiveData = userViewModel.userAutographRequestLiveData.observeAsState(UserAutographRequest())
                Surface(contentColor = Color(0xFFF0F0F0)) {
                    Scaffold(
                        topBar = {
                            LegoActionBar(
                                navigationIconRes = R.drawable.lib_framework_ic_back_dark,
                                title = "修改个人简介",
                                backgroundColor = Color.White,
                                navigationClick = { onBackPressed() }
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(44.dp)
                                        .fillMaxHeight()
                                        .clickable(
                                            enabled = userAutographRequestLiveData.value.displayMessage
                                                .trim()
                                                .isNotEmpty()
                                        ) {
                                            userViewModel
                                                .userAutograph(userAutographRequestLiveData.value)
                                                .observe(this@ModifyPersonalIntroduceActivity) {
                                                    when (it) {
                                                        is RemoteWrapResponse.Success -> {
                                                            toast("提交成功")
                                                            onBackPressed()
                                                        }

                                                        is RemoteWrapResponse.Error -> {
                                                            toast(it.errorResponse?.errorMessage)
                                                        }
                                                    }
                                                }
                                        },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "提交",
                                        modifier = Modifier,
                                        fontSize = 14.sp,
                                        color = if (userAutographRequestLiveData.value.displayMessage.trim().isNotEmpty()) {
                                            Color.Black
                                        } else {
                                            Color(0xFF999999)
                                        }
                                    )
                                }
                            }
                        }
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(it)
                        ) {
                            Divider(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp),
                                color = Color(0xFFF0F0F0)
                            )
                            MainBody()
                        }
                    }
                }
            }
        }

        val message = userExtInfo?.data?.displayMessage
        if (true == message?.isNotEmpty()) {
            userViewModel.updateText(message)
        }
    }

    @Composable
    private fun MainBody(modifier: Modifier = Modifier, userViewModel: LocalUserViewModel = viewModel()) {
        val userAutographRequest = userViewModel.userAutographRequestLiveData.observeAsState(UserAutographRequest())
        Column(
            modifier = modifier
                .fillMaxWidth()
                .background(color = Color.White)
                .padding(top = 16.dp, bottom = 12.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                OutlinedTextField(
                    value = userAutographRequest.value.displayMessage,
                    onValueChange = {
                        if (30 >= it.length) {
                            userViewModel.updateText(it)
                        }
                    },
                    placeholder = {
                        Text(
                            text = "有趣的个人简介能吸引更多粉丝哦...",
                            color = Color(0xFFC1C1C1),
                            fontSize = 14.sp,
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            width = 1.dp,
                            color = Color(0xFFCCCCCC),
                            shape = RoundedCornerShape(4.dp)
                        ),
                    maxLines = 5,
                    minLines = 5,
                    colors = OutlinedTextFieldDefaults.colors(
                        cursorColor = Color(0xFF1B8649),
                        focusedBorderColor = Color(0xFF1B8649),
                        unfocusedBorderColor = Color(0xFFCCCCCC),
                    )
                )
            }

            Row(
                horizontalArrangement = Arrangement.End, modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, end = 16.dp)
            ) {
                Text(text = "${userAutographRequest.value.displayMessage.length}/30", fontSize = 12.sp, color = Color(0XFF7A7A7A))
            }
        }
    }

    @Preview
    @Composable
    fun Preview() {

    }

}