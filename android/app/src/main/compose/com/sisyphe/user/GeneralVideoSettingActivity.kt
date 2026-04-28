package com.sisyphe.user

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alibaba.android.arouter.facade.annotation.Route
import com.lego.component.LegoActionBar
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.poseidon.Poseidon
import com.sisyphe.framework.bean.AutoVideoConfig
import com.sisyphe.framework.view.datepicker.DateFormatUtils
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.user.activity.VideoNetworkConfig

/**
 * 视频自动播放设置
 */
@Route(path = Router.ActivityScope.settingGeneralVideoNetworkAct, name = "视频自动播放设置")
class GeneralVideoSettingActivity : AppCompatActivity() {

    private val messageList = arrayListOf("移动网络和Wi-Fi下都自动播放", "仅Wi-Fi下自动播放", "关闭")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(android.graphics.Color.WHITE)
            navigationBarColor(android.graphics.Color.parseColor("#FAFAFA"))
        }

        setContent {
            ShowAllView(showDealCheckUI())
        }
    }

    /**
     * 处理回显数据
     */
    private fun showDealCheckUI(): Int {
        val time = DateFormatUtils.getCurrentTimeSecond()
        val configInfo = Poseidon.getObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, AutoVideoConfig::class.java)
        val videoConfig = configInfo ?: AutoVideoConfig(videoAutoPlayType = VideoNetworkConfig.ALL.name, isMute = true, time = time)
        val value = when (videoConfig.videoAutoPlayType) {
            VideoNetworkConfig.ALL.name -> {
                0
            }

            VideoNetworkConfig.WIFI.name -> {
                1
            }

            else -> {
                2
            }
        }
        return value
    }


    @Composable
    fun ShowAllView(value: Int) {
        //要么使用ViewModel要么使用remember才能获得持续观察能力
        var chooseIndex by remember { mutableIntStateOf(value) }
        MaterialTheme {

            Scaffold(modifier = Modifier.background(Color(0xffFAFAFA)),
                topBar = {
                    LegoActionBar(navigationIconRes = R.drawable.lib_framework_ic_back_dark, title = "视频自动播放设置", navigationClick = {
                        this.finish()
                    })
                }
            ) {

                Column(
                    modifier = Modifier
                        .padding(top = it.calculateTopPadding() + 8.dp)
                        .background(Color.White)
                        .fillMaxWidth()
                ) {
                    messageList.forEachIndexed { index, title ->
                        Column {
                            Row(
                                modifier = Modifier
                                    .height(62.dp)
                                    .padding(start = 16.dp, end = 16.dp)
                                    .clickable(
                                        // 去除点击效果
                                        indication = null,
                                        interactionSource = remember {
                                            MutableInteractionSource()
                                        }) {
                                        chooseIndex = index
                                        val config = when (index) {
                                            0 -> {
                                                VideoNetworkConfig.ALL
                                            }

                                            1 -> {
                                                VideoNetworkConfig.WIFI
                                            }

                                            else -> {
                                                VideoNetworkConfig.CLOSE
                                            }
                                        }
                                        dealCheckData(config = config)
                                    }
                            ) {

                                //显示文案
                                Text(
                                    text = title,
                                    color = Color.Black,
                                    fontSize = 14.sp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .align(Alignment.CenterVertically)
                                )

                                //控制显示
                                if (index == chooseIndex) {
                                    Image(
                                        painter = painterResource(
                                            id = R.drawable.lib_user_setting_general_tick
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier.align(Alignment.CenterVertically)
                                    )
                                }
                            }

                            //定义下划线
                            if (index <= 1) {
                                Text(
                                    text = "",
                                    modifier = Modifier
                                        .height(0.5.dp)
                                        .fillMaxWidth()
                                        .padding(start = 16.dp, end = 16.dp)
                                        .background(
                                            Color(0xFFF0F0F0)
                                        )
                                )
                            }
                        }
                    }
                }
            }
        }
    }


    @Preview
    @Composable
    fun ToPreview() {
        ShowAllView(1)
    }

    /**
     * 处理选中数据持久化
     */
    private fun dealCheckData(config: VideoNetworkConfig) {
        val time = DateFormatUtils.getCurrentTimeSecond()
        val configInfo = Poseidon.getObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, AutoVideoConfig::class.java)
        val videoConfig = configInfo ?: AutoVideoConfig(videoAutoPlayType = VideoNetworkConfig.ALL.name, isMute = true, time = time)
        when (config) {
            VideoNetworkConfig.ALL -> {
                videoConfig.videoAutoPlayType = VideoNetworkConfig.ALL.name
            }

            VideoNetworkConfig.WIFI -> {
                videoConfig.videoAutoPlayType = VideoNetworkConfig.WIFI.name
            }

            else -> {
                videoConfig.videoAutoPlayType = VideoNetworkConfig.CLOSE.name
            }
        }
        Poseidon.putObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, videoConfig)
    }
}