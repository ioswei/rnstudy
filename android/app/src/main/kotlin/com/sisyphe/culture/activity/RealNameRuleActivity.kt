package com.sisyphe.culture.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.mobile.databinding.LibCultureActivityRealNameRuleBinding

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getCultureRealNameProtocol
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@Route(path = Router.ActivityScope.cultureRealNameRule, name = "文化活动实名须知")
class RealNameRuleActivity : AppCompatActivity() {

    lateinit var binding: LibCultureActivityRealNameRuleBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibCultureActivityRealNameRuleBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        binding.libCultureActivityRealNameRuleNavBack.setOnClickListener { onBackPressed() }
        binding.libCultureActivityRealNameRuleSureButton.setOnClickListener { onBackPressed() }

        with(binding.libCultureActivityRealNameRuleWebView) {
            loadUrl(getCultureRealNameProtocol())
        }
    }
}