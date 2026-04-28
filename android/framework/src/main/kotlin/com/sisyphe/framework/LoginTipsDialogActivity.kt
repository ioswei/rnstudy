package com.sisyphe.framework

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.toolkit.Router

@Route(path = Router.ActivityScope.loginTips, name = "登录提示")
class LoginTipsDialogActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        this.window.setTitle("")
        setContentView(R.layout.lib_framework_layout_sisyphe_logintips_dialog)

        findViewById<Button>(R.id.lib_framework_layout_sisyphe_fragment_dialog_sure_button).setRepeatClickListener {
            LoginJumpUtils.oneKeyLogin(this)
            Handler(Looper.getMainLooper()).postDelayed({
                this.finish()
            }, 300)//防止重复调起接口返回401/403授权
        }
    }
}