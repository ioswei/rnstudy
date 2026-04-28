package com.sisyphe.user.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon

import com.sisyphe.framework.bean.AutoVideoConfig
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.datepicker.DateFormatUtils
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityGeneralSettingBinding
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale


@Route(path = Router.ActivityScope.settingGeneralAct, name = "通用设置")
@AndroidEntryPoint
class GeneralSettingActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityGeneralSettingBinding


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)

        binding = LibUserActivityGeneralSettingBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(R.color.lib_user_white)
        statusBarLightMode()

        binding.libUserActivityGeneralTitle.apply {
            setTitleContent(contentStr = "通用设置", fontSize = 18f)
            setClickBlock {
                finish()
            }
        }

        binding.libUserActivityVideoNetworkContainer.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.settingGeneralVideoNetworkAct).navigation()
        }

        binding.libUserActivityVideoMute.setOnCheckedChangeListener { _, isChecked ->
            dealCheckData(isChecked)
        }

        val isAutoIntoCheckBox = Poseidon.getBoolean(CommonConstant.SpKey.IS_AUTO_INTO_SHOP_AROUND_DETAIL, true)
        binding.libUserActivityShopAroundIsAutoIntoCheckBox.isChecked = isAutoIntoCheckBox
        binding.libUserActivityShopAroundIsAutoIntoCheckBox.setOnCheckedChangeListener { _, isChecked ->
            dealIsAutoIntoShopAroundCheckData(isChecked)
        }


    }

    override fun onResume() {
        super.onResume()
        showDealCheckUI()
    }

    /**
     * 处理回显数据
     */
    private fun showDealCheckUI() {
        val time = DateFormatUtils.getCurrentTimeSecond()
        val configInfo = Poseidon.getObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, AutoVideoConfig::class.java)
        val videoConfig =
            configInfo ?: AutoVideoConfig(videoAutoPlayType = VideoNetworkConfig.ALL.name, isMute = true, time = time)

        binding.libUserActivityVideoMute.isChecked = videoConfig.isMute

        when (videoConfig.videoAutoPlayType) {
            VideoNetworkConfig.ALL.name -> {
                binding.libUserActivityVideoNetwork.text = String.format(Locale.CHINA, "%s", "移动网络和Wi-Fi下都自动播放")
            }

            VideoNetworkConfig.WIFI.name -> {
                binding.libUserActivityVideoNetwork.text = String.format(Locale.CHINA, "%s", "仅Wi-Fi下自动播放")
            }

            VideoNetworkConfig.CLOSE.name -> {
                binding.libUserActivityVideoNetwork.text = String.format(Locale.CHINA, "%s", "关闭")
            }

            else -> {
                binding.libUserActivityVideoNetwork.text = String.format(Locale.CHINA, "%s", "移动网络和Wi-Fi下都自动播放")
            }
        }
    }

    /**
     * 处理选中数据持久化
     */
    private fun dealCheckData(isCheck: Boolean) {
        val time = DateFormatUtils.getCurrentTimeSecond()
        val configInfo = Poseidon.getObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, AutoVideoConfig::class.java)
        val videoConfig =
            configInfo ?: AutoVideoConfig(videoAutoPlayType = VideoNetworkConfig.ALL.name, isMute = true, time = time)
        videoConfig.isMute = isCheck
        videoConfig.time = time
        Poseidon.putObject(CommonConstant.GeneralConfig.CONFIG_VIDEO, videoConfig)
    }

    /**
     * 是否可以自动进入逛店
     */
    private fun dealIsAutoIntoShopAroundCheckData(isCheck: Boolean) {
        Poseidon.putBoolean(CommonConstant.SpKey.IS_AUTO_INTO_SHOP_AROUND_DETAIL, isCheck)
    }

}

enum class VideoNetworkConfig {
    ALL,
    WIFI,
    CLOSE
}