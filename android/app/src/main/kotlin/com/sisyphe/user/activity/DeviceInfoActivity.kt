package com.sisyphe.user.activity

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.deviceBrand
import com.sisyphe.toolkit.osVersion
import com.sisyphe.toolkit.versionName
import com.sisyphe.mobile.databinding.LibUserActivityDeviceInfoBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@Route(path = Router.ActivityScope.deviceInfo, name = "当前设备信息")
class DeviceInfoActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityDeviceInfoBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityDeviceInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(Color.WHITE)
        }

        binding.libUserActivityDeviceInfoNavBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.libUserActivityDeviceInfoBrandView.text = deviceBrand()
        binding.libUserActivityDeviceInfoOsVersionView.text = osVersion()
        binding.libUserActivityDeviceInfoAppVersionView.text = versionName(inBuildVersion = true)
    }

}