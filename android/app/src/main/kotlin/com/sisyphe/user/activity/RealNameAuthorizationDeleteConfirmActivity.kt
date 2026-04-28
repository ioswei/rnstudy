package com.sisyphe.user.activity

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.gaea.viewModel.UserViewModel
import com.sisyphe.framework.Cache

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.RealNameAuthorizationEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.gaea.pojo.user.request.RealNameAuthorizationSuperRequest
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityRealNameAuthorizationDeleteConfirmBinding
import org.greenrobot.eventbus.EventBus


@Route(path = Router.ActivityScope.realNameAuthorizationDeleteConfirmActivity, name = "实名认证删除确认类")
class RealNameAuthorizationDeleteConfirmActivity : AppCompatActivity() {

    private val userViewModel: UserViewModel by viewModels()

    private lateinit var binding: LibUserActivityRealNameAuthorizationDeleteConfirmBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityRealNameAuthorizationDeleteConfirmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(R.color.lib_user_FFEBF4F0)
        statusBarLightMode()

        binding.libUserActivityRealNameAuthorizationDeleteConfirmNavBack.setRepeatClickListener { onBackPressed() }
        binding.libUserActivityRealNameAuthorizationDeleteConfirmCancelButton.setRepeatClickListener { onBackPressed() }
        binding.libUserActivityRealNameAuthorizationDeleteConfirmSureButton.setRepeatClickListener {
            userViewModel.deleteRealNameAuthorization(RealNameAuthorizationSuperRequest()).observe(this) {
                if ("ok" == it.response?.message) {
                    Cache.userInfo?.realNameAuth = false
                    EventBus.getDefault().post(RealNameAuthorizationEvent(RealNameAuthorizationEvent.RealNameAuthorizationEventType.DELETE))
                    onBackPressed()
                } else {
                    toast(it.errorResponse?.errorMessage)
                }
            }
        }
    }
}