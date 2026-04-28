package com.sisyphe.mirror

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibMirrorActivityStoreDetailErrorBinding
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.mirrorStoreDetailError, name = "门店详情错误处理页")
@AndroidEntryPoint
class StoreDetailErrorActivity : AppCompatActivity() {
    private var mainBinding: LibMirrorActivityStoreDetailErrorBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibMirrorActivityStoreDetailErrorBinding.inflate(layoutInflater)
        setContentView(mainBinding?.root)

        enableEdgeToEdge(statusBarStyle = SystemBarStyle.auto(darkScrim = Color.TRANSPARENT, lightScrim = Color.TRANSPARENT, detectDarkMode = { true }))

        setClickListener()
    }

    private fun setClickListener() {
        mainBinding?.libMirrorActivityStoreErrorNaviBarBack?.setRepeatClickListener { finish() }
    }
}