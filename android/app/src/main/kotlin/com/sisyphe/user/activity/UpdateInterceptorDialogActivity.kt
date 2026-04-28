package com.sisyphe.user.activity

import android.app.Activity
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.PreferenceViewModel
import com.sisyphe.gaea.pojo.request.CheckUpdateForFunctionRequest
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.framework.IPreferenceInterface
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Route(path = Router.ActivityScope.updateInterceptorDialogActivity, name = "更新拦截弹窗页面")
@AndroidEntryPoint
class UpdateInterceptorDialogActivity : AppCompatActivity() {

    private val preferenceViewModel: PreferenceViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_ID)
    lateinit var sceneId: String

    @Inject
    lateinit var preferenceInterface: IPreferenceInterface

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        checkUpdateForFunction()
    }

    /**
     * 获取更新信息
     */
    private fun checkUpdateForFunction() {
        preferenceViewModel.checkUpdateForFunction(CheckUpdateForFunctionRequest(id = sceneId)).observe(this) { response ->
            response.response?.let {
                preferenceInterface.extractVersionUpdateForFunction(this, it) {
                    closeCurrentActivityStackTop()
                }
            } ?: response.errorResponse?.let {
                onBackPressedDispatcher.onBackPressed()
            }
        }
    }

    /**
     * 获取本地 Activity Stack 并退栈
     */
    private fun closeCurrentActivityStackTop() {
        val clazz = application::class.java
        val activityStack = clazz.getDeclaredField("activityStack")
        activityStack.isAccessible = true
        val field = activityStack.get(application)
        if (field is ArrayList<*>?) {
            /* 将闪屏页和更新页移除后判断逻辑 */
            field?.removeIf { (it is Activity) && ("SplashActivity" == it.componentName.className
//                    || "UpdateInterceptorDialogActivity" == it.componentName.className
                    )
            }
            if (3 <= (field?.size ?: 0)) {
                field.reversed().apply {
                    val firstActivityInstance = this[0]
                    if (firstActivityInstance is Activity?) {
                        firstActivityInstance?.finish()
                    }
                    val secondActivityInstance = this[1]
                    if (secondActivityInstance is Activity?) {
                        secondActivityInstance?.finish()
                    }
                }
            } else if (2 <= (field?.size ?: 0)) {
                field.reversed().apply {
                    val firstActivityInstance = this[0]
                    if (firstActivityInstance is Activity?) {
                        firstActivityInstance?.finish()
                    }
                }
            }
        }
    }
}