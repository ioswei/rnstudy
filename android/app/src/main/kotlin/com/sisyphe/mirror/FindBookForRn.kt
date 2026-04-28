package com.sisyphe.mirror

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.mobile.databinding.LibMirrorActivityChooseBookRnBinding
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@Route(path = Router.ActivityScope.chooseBookForRn)
class FindBookForRn : AppCompatActivity() {

    @Autowired(name = Glue.mirrorDialogGlue)
    lateinit var mirrorDialogGlue: IMirrorDialogGlue

    lateinit var binding: LibMirrorActivityChooseBookRnBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        setStatusBarColor(android.R.color.transparent)
        statusBarLightModeFullScreen()
        binding = LibMirrorActivityChooseBookRnBinding.inflate(layoutInflater)
        setContentView(binding.root)
        showMirrorDialog()
    }

    private fun showMirrorDialog() {
        Handler(Looper.getMainLooper()).postDelayed({
            //切换到门店找书Fragment
            mirrorDialogGlue.glue(
                dialogType = IMirrorDialogGlue.DialogType.SELECT_STORE,
                fm = supportFragmentManager,
                configBean = IMirrorDialogGlue.ConfigBean(comeFromInfo = 3),
                blockBean = IMirrorDialogGlue.BlockBean(
                    storeCallback = {
                        finish()
                    }
                )
            )
        }, 100)
    }

    override fun finish() {
        super.finish()
        overridePendingTransition(0, 0)
    }

}