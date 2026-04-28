package com.sisyphe.scan.activity

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.statusBarHeight
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkScanAddBookInfoCommitSuccessBinding
import com.sisyphe.scan.event.InputISBNClearEvent
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus

@Route(path = Router.ActivityScope.scanAddBookInfoSuccessActivity, name = "补充图书资料提交成功")
@AndroidEntryPoint
class ScanAddBookInfoCommitSuccessActivity : AppCompatActivity() {
    lateinit var binding: LibFrameworkScanAddBookInfoCommitSuccessBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibFrameworkScanAddBookInfoCommitSuccessBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            navigationBarColor(Color.WHITE)
        }

        //让出状态栏高度
        binding.libFrameworkScanAddBookInfoTitleBar.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }

        EventBus.getDefault().post(InputISBNClearEvent())

        binding.libFrameworkScanAddBookInfoTitleBarBack.setRepeatClickListener {
            finish()
        }

        binding.libFrameworkScanAddBookInfoContainerContinueSuccess.setRepeatClickListener {
            //继续补充
            ARouter.getInstance().build(Router.ActivityScope.scanAddBookInfoActivity)
                .navigation()
            finish()
        }
        binding.libFrameworkScanAddBookInfoContainerBackSuccess.setRepeatClickListener {
            //继续扫一扫
            finish()
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
    }
}