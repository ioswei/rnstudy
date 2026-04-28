package com.sisyphe.user.activity

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.databinding.LibUserActivityPersonalInfoCheckBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@Route(path = Router.ActivityScope.personalInfoCheck, name = "个人信息查询")
class PersonalInfoCheckActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityPersonalInfoCheckBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityPersonalInfoCheckBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(Color.WHITE)
        }

        binding.libUserActivityPersonalInfoCheckNavBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.libUserActivityPersonalInfoCheckPersonalInfo.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.personalMaterial).navigation()
        }
        binding.libUserActivityPersonalInfoCheckDeviceInfo.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.deviceInfo).navigation()
        }
        binding.libUserActivityPersonalInfoCheckPersonalInfoDownload.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.personalMaterialDownload).navigation()
        }
    }

}