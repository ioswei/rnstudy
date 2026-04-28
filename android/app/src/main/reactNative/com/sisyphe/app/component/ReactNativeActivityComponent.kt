package com.sisyphe.app.component

import android.os.Bundle
import android.view.KeyEvent
import android.window.OnBackInvokedDispatcher
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.launcher.ARouter
import com.facebook.react.PackageList
import com.facebook.react.ReactInstanceManager
import com.facebook.react.ReactPackage
import com.facebook.react.ReactRootView
import com.facebook.react.common.LifecycleState
import com.facebook.react.modules.core.DefaultHardwareBackBtnHandler
import com.facebook.soloader.SoLoader
import com.sisyphe.framework.IPreferenceInterface
import com.sisyphe.toolkit.CommonConstant
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
abstract class ReactNativeActivityComponent : AppCompatActivity(), DefaultHardwareBackBtnHandler {

    @Inject
    lateinit var preferenceInterface: IPreferenceInterface

    private lateinit var reactRootView: ReactRootView

    private var reactInstanceManager: ReactInstanceManager? = null

    private val packages: List<ReactPackage> by lazy {
        PackageList(application).packages.apply {
            add(ReactPackageComponent(preferenceInterface))
        }
    }

    @Autowired(name = CommonConstant.BundleKey.MODULE_NAME)
    lateinit var moduleNameForRN: String


    @Autowired(name = CommonConstant.BundleKey.INITIAL_PROPERTIES)
    @JvmField
    var initialProperties: Bundle? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)

        SoLoader.init(this, false)

        reactRootView = ReactRootView(this)

        reactInstanceManager = ReactInstanceManager.builder()
            .setApplication(application)
            .setCurrentActivity(this)
            .setBundleAssetName("index.android.bundle")
            .setJSMainModulePath("index")
            .addPackages(packages)
            .setUseDeveloperSupport(true)
            .setInitialLifecycleState(LifecycleState.RESUMED)
            .build()

        reactRootView.startReactApplication(reactInstanceManager, moduleNameForRN, initialProperties)

        setContentView(reactRootView)
    }

    open fun getParamsBundle(): Bundle? {
        return initialProperties?.apply {
            this.putAll(reactRootView.appProperties)
        } ?: reactRootView.appProperties
    }

    override fun invokeDefaultOnBackPressed() {
        reactInstanceManager?.onBackPressed()
    }

    override fun onPause() {
        super.onPause()
        reactInstanceManager?.onHostPause(this)
    }

    override fun onResume() {
        super.onResume()
        reactInstanceManager?.onHostResume(this, this)
    }

    override fun onDestroy() {
        super.onDestroy()
        reactInstanceManager?.onHostDestroy(this)

        reactRootView.unmountReactApplication()
    }

    override fun getOnBackInvokedDispatcher(): OnBackInvokedDispatcher {
        reactInstanceManager?.onBackPressed()
        return super.getOnBackInvokedDispatcher()
    }

    override fun onKeyUp(keyCode: Int, event: KeyEvent?): Boolean {
        if (KeyEvent.KEYCODE_MENU == keyCode) {
            reactInstanceManager?.showDevOptionsDialog()
            return true
        }
        return super.onKeyUp(keyCode, event)
    }
}