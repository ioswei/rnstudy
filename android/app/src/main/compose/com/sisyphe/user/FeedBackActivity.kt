package com.sisyphe.user

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusTarget
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.lego.component.LegoActionBar
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.gaea.pojo.request.FeedbackRequest
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.user.viewModel.LocalPreferenceViewModel
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.feedBackForCompose, name = "反馈意见Compose")
@AndroidEntryPoint
class FeedBackActivity : AppCompatActivity() {

    private val preferenceViewModel: LocalPreferenceViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(android.graphics.Color.WHITE)
            navigationBarColor(android.graphics.Color.parseColor("#F0F0F0"))
        }
        setContent {
            MaterialTheme {
                val feedBackRequest = preferenceViewModel.feedBackRequestLiveData.observeAsState(FeedbackRequest())
                Scaffold(
                    topBar = {
                        LegoActionBar(
                            navigationIconRes = R.drawable.lib_framework_ic_back_dark,
                            navigationClick = { onBackPressed() },
                            title = "反馈意见",
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .fillMaxHeight()
                                    .clickable(
                                        enabled = feedBackRequest.value.description
                                            .trim()
                                            .isNotEmpty()
                                    ) {
                                        if (10 <= feedBackRequest.value.description.trim().length) {
                                            preferenceViewModel
                                                .feedBack(feedBackRequest.value)
                                                .observe(this@FeedBackActivity) {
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
                                        } else {
                                            toast("反馈内容不能少于10个字")
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "提交",
                                    modifier = Modifier,
                                    fontSize = 14.sp,
                                    color = if (10 <= feedBackRequest.value.description.trim().length) {
                                        Color.Black
                                    } else {
                                        Color(0xFF999999)
                                    }
                                )
                            }
                        }
                    },
                    containerColor = Color(0xFFF0F0F0),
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
                        MainBody(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(color = Color.White),
                            preferenceViewModel = preferenceViewModel
                        )
                    }
                }
            }
        }
    }

    @Composable
    private fun MainBody(modifier: Modifier = Modifier, preferenceViewModel: LocalPreferenceViewModel = viewModel()) {
        val feedBackRequest = preferenceViewModel.feedBackRequestLiveData.observeAsState(initial = FeedbackRequest())
        var isFocused by remember { mutableStateOf(false) }
        Column(modifier = modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
            Row(modifier = Modifier) {
                Spacer(
                    modifier = Modifier
                        .width(3.dp)
                        .height(22.dp)
                        .background(color = Color(0xFF1B8649))
                )
                Text(text = "请填写您的反馈意见", fontSize = 16.sp, color = Color.Black, modifier = Modifier.padding(start = 10.dp))
            }
            OutlinedTextField(
                modifier = Modifier
                    .padding(top = 20.dp)
                    .fillMaxWidth()
                    .border(
                        width = 1.dp,
                        color = if (isFocused) {
                            Color(0xFF1B8649)
                        } else {
                            Color(0xFF333333)
                        },
                        shape = RoundedCornerShape(4.dp)
                    )
                    .focusTarget()
                    .onFocusChanged {
                        isFocused = it.isFocused
                    },
                value = feedBackRequest.value?.description ?: "",
                placeholder = { Text(text = "请写下您宝贵的意见", fontSize = 14.sp, color = Color(0xFFC1C1C1)) },
                onValueChange = {
                    if (200 >= it.length) {
                        if (it.trim().isNotEmpty()) {
                            preferenceViewModel.updateTextState(it)
                        }
                    }
                },
                minLines = 10,
                maxLines = 10,
                colors = OutlinedTextFieldDefaults.colors(cursorColor = Color(0xFF1B8649))
            )
            Row(
                horizontalArrangement = Arrangement.End, modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
            ) {
                Text(text = "${feedBackRequest.value.description.trim().length}/200", fontSize = 12.sp, color = Color(0xFF333333), modifier = Modifier)
            }
        }
    }

    @Preview
    @Composable
    fun Preview() {

    }
}