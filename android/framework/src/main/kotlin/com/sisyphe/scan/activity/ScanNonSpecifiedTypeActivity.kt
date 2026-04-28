package com.sisyphe.scan.activity

import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.facade.annotation.Route
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.statusBarHeight
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkScanNonSpecifiedTypeBinding
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint


@Route(path = Router.ActivityScope.scanNonSpecifiedTypeActivity, name = "扫码结果-非指定类型")
@AndroidEntryPoint
class ScanNonSpecifiedTypeActivity : AppCompatActivity() {

    lateinit var binding: LibFrameworkScanNonSpecifiedTypeBinding
    private lateinit var mPath: String


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibFrameworkScanNonSpecifiedTypeBinding.inflate(layoutInflater)
        setContentView(binding.root)
        systemBarAppearance {
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            navigationBarColor(Color.WHITE)
        }
        binding.libFrameworkScanNonSpecifiedConstraintLayout.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }
        mPath = intent.getStringExtra("path").toString()
        binding.libFrameworkScanNonSpecifiedAddress.text = mPath
        binding.libFrameworkScanNonSpecifiedContinueTitleBarBack.setOnClickListener { finish() }
        binding.libFrameworkScanNonSpecifiedContinueVisit.setRepeatClickListener {
            openWebsite()
        }
    }

    /**
     * 打开网页
     */
    private fun openWebsite() {
        val uri: Uri = Uri.parse(mPath)
        val intent = Intent(Intent.ACTION_VIEW, uri)
        startActivity(intent)
    }

}