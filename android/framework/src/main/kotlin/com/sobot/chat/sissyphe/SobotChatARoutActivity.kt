package com.sobot.chat.sissyphe

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.UserViewModel

import com.sisyphe.framework.databinding.SobotAroutActivityBinding
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.im.SisypheRobotUtil
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@Route(path = Router.ActivityScope.sobotChatActivity, name = "专供rn实现打开客服")
class SobotChatARoutActivity : AppCompatActivity() {
    private val userViewModel: UserViewModel by viewModels()
    lateinit var binding: SobotAroutActivityBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()
        binding = SobotAroutActivityBinding.inflate(layoutInflater)
        setContentView(binding.root)
        SisypheRobotUtil().initSisypheRobot(this, SisypheRobotUtil.ENTER_PERSONAL, "")
        finish()
    }
}