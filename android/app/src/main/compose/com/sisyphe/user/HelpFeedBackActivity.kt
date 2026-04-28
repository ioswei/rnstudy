package com.sisyphe.user

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.component.LegoActionBar
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getAskQuestion
import com.sisyphe.user.event.CloseHelperRouteActivityEvent
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 帮助与反馈
 */
@Route(path = Router.ActivityScope.helperRouteCompose, name = "帮助与反馈Compose")
@AndroidEntryPoint
class HelpFeedBackActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(android.graphics.Color.WHITE)
            navigationBarColor(android.graphics.Color.parseColor("#FAFAFA"))
        }

        setContent {
            MaterialTheme {
                Scaffold(
                    topBar = {
                        LegoActionBar(
                            navigationIconRes = R.drawable.lib_framework_ic_back_dark,
                            navigationClick = { onBackPressedDispatcher.onBackPressed() },
                            title = "帮助与反馈"
                        )
                    },
                    containerColor = Color(0xFFFAFAFA),
                ) {
                    MainBody(it)
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: CloseHelperRouteActivityEvent) {
        onBackPressedDispatcher.onBackPressed()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    @Composable
    private fun MainBody(padding: PaddingValues) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(padding)
        ) {
            Spacer(modifier = Modifier.height(8.dp))
            ItemContent(title = "常见问题") {
                ARouter.getInstance()
                    .build(Router.ActivityScope.websiteAct)
                    .withString(CommonConstant.BundleKey.TITLE, "常见问题")
                    .withString(CommonConstant.BundleKey.TURN_URL, getAskQuestion())
                    .navigation()
            }
            ItemDivide()
            ItemContent(title = "反馈意见") {
                val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION, "")
                if (token.isNotEmpty()) {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.feedBackForCompose)
                        .navigation()
                } else {
                    LoginJumpUtils.oneKeyLogin(this@HelpFeedBackActivity)
                }
            }
            ItemDivide()
            ItemContent(title = "联系客服", describe = "023-63256028") {
                val phoneNumber = "023-63256028"
                startActivity(Intent(Intent.ACTION_DIAL).apply {
                    data = Uri.parse("tel:$phoneNumber")
                })
            }
        }
    }

    @Composable
    private fun ItemContent(title: String, describe: String? = null, clickBlock: () -> Unit) {
        Row(
            modifier = Modifier
                .clickable {
                    clickBlock.invoke()
                }
                .background(color = Color(0xffffffff))
                .height(62.dp)
                .fillMaxWidth()
                .padding(16.dp, 0.dp, 16.dp, 0.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                color = Color(0xff000000),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                textAlign = TextAlign.Start,
                fontSize = 14.sp,
            )
            describe?.let {
                Text(
                    text = it,
                    color = Color(0xff000000),
                    fontSize = 14.sp,
                )
            }
            Image(
                imageVector = ImageVector.vectorResource(id = R.drawable.lib_framework_ic_svg_arrow_right_999999),
                contentDescription = null,
                colorFilter = ColorFilter.tint(color = Color(0xff999999)),
                modifier = Modifier
                    .size(24.dp)
                    .padding(2.dp),
            )
        }
    }

    @Composable
    private fun ItemDivide() {
        Spacer(
            modifier = Modifier
                .fillMaxWidth()
                .height(0.5.dp)
                .background(color = Color.White)
                .padding(16.dp, 0.dp, 16.dp, 0.dp)
                .border(0.5.dp, color = Color(0xFFF0F0F0))
        )
    }
}