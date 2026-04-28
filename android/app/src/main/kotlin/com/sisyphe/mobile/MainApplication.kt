package com.sisyphe.mobile

import BookFlippingHeaderView
import android.app.Activity
import android.app.ActivityManager
import android.app.Application
import android.content.Context
import android.net.http.HttpResponseCache
import android.os.Bundle
import android.os.Process
import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.multidex.MultiDex
import coil3.ImageLoader
import coil3.PlatformContext
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.disk.directory
import coil3.memory.MemoryCache
import coil3.request.CachePolicy
import coil3.request.allowHardware
import coil3.request.crossfade
import coil3.util.DebugLogger
import com.alibaba.android.arouter.launcher.ARouter
import com.bucket.Bucket
import com.bumptech.glide.annotation.GlideModule
import com.facebook.react.PackageList
import com.facebook.react.ReactApplication
import com.facebook.react.ReactNativeHost
import com.facebook.react.ReactPackage
import com.facebook.soloader.SoLoader
import com.gaea.viewModel.MarketViewModel
import com.poseidon.Poseidon
import com.scwang.smart.refresh.layout.SmartRefreshLayout
import com.scwang.smart.refresh.layout.api.RefreshLayout
import com.sisyphe.app.component.ReactPackageComponent
import com.sisyphe.config.SisypheConfig
import com.sisyphe.devtools.DevTools
import com.sisyphe.framework.fonts.initTypeface
import com.sisyphe.framework.view.BookFlippingFooterView
//import com.sisyphe.mobile.event.SystemTimeEvent
import com.sisyphe.mobile.push.NotificationHelper
import com.sisyphe.toolkit.CommonConstant
import com.troy.Trojan
import com.troy.Troy
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File


@HiltAndroidApp
@GlideModule
class MainApplication : Application(), ReactApplication, CoroutineScope by MainScope(), SingletonImageLoader.Factory {

    var currentActivity: Activity? = null
        private set

    val trojan by lazy { Trojan.getFactory(MainApplication::class.java) }

    private var marketViewModel: MarketViewModel =
        ViewModelProvider.AndroidViewModelFactory(this).create(MarketViewModel::class.java)

//    private var countActivity = 0

    //是否进入后台
    private var isBackground = false

    private var onAppForegroundListener: OnAppForegroundListener? = null
//
//    /**
//     * 项目中使用了反射获取该变量，变量名字不能更改
//     */
//    private val activityStack = arrayListOf<Activity>()

    companion object {

        @JvmField
        var weixinLogin = 1

        init {
            SmartRefreshLayout.setDefaultRefreshHeaderCreator { context: Context, layout: RefreshLayout? ->
                layout?.setPrimaryColorsId(R.color.line_color, android.R.color.white)
                BookFlippingHeaderView(context = context)
            }
            SmartRefreshLayout.setDefaultRefreshFooterCreator { context: Context, _: RefreshLayout? ->
                BookFlippingFooterView(context = context)
            }
        }
    }

    override fun attachBaseContext(context: Context) {
        super.attachBaseContext(context)
        MultiDex.install(this)
    }

    override fun onCreate() {
        super.onCreate()
        initSDK2Application()

//        DoKit.Builder(this)
//            .debug(true)
//            .productId("6a5636ba68cb88021bd56e6db6382082")
//            .build()

        SoLoader.init(this, /* native exopackage */ false)

        initBucket()
    }

    private fun initBucket() {
        Bucket.register(this)
    }

    private fun initSDK2Application() {
        val am = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        for (info in am.runningAppProcesses) {
            if (info.pid == Process.myPid() && packageName == info.processName) {
                launch(Dispatchers.IO) {
                    initPoseidon()

                    initConfig()

                    initTypeface(this@MainApplication)

//                    registerActivityLifecycleCallbacks(activityLifecycleCallbacks)
                    registerActivityLifecycleCallbacks()

                    NotificationHelper.registerNotificationChannel(this@MainApplication)

                    DevTools.init(this@MainApplication)

                    Troy.init(this@MainApplication)

                    if (SisypheConfig.DEBUG) {
                        Troy.level(Log.VERBOSE)
                    } else {
                        Troy.level(Log.ERROR)
                    }

                    Poseidon.putBoolean(CommonConstant.SpKey.APP_IS_FOREGROUND, true)
                    withContext(Dispatchers.Main) {
                        initNetworkDelay()
                    }

                    //SVGAPlayer 开启缓存
                    val cacheDir = File(this@MainApplication.cacheDir, "http")
                    HttpResponseCache.install(cacheDir, 1024 * 1024 * 128)
                }
                //initSensorsData()

                initARouter()
                //Tenon.init(this)
            }
        }
    }


    private fun registerActivityLifecycleCallbacks() {
        registerActivityLifecycleCallbacks(object : ActivityLifecycleCallbacks {
            override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {}
            override fun onActivityStarted(activity: Activity) {
                // 当任何Activity被启动时
                isBackground = false
                Log.d("MyApplication", "App is in foreground")
                onAppForegroundListener?.onAppForeground(false)
                appToForeground()
            }

            override fun onActivityResumed(activity: Activity) {}

            override fun onActivityPaused(activity: Activity) {}

            override fun onActivityStopped(activity: Activity) {
                // 当最后一个Activity停止时，应用进入后台
                if (isAppInBackground()) {
                    isBackground = true
                    Log.d("MyApplication", "App is in background")
                    appToBackground()
                    onAppForegroundListener?.onAppForeground(true)
                }
            }

            override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
            override fun onActivityDestroyed(activity: Activity) {}
        })
    }

    private fun isAppInBackground(): Boolean {
        // 检查应用中是否还有活动
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val runningAppProcesses = activityManager.runningAppProcesses
        return runningAppProcesses.none { it.importance == ActivityManager.RunningAppProcessInfo.IMPORTANCE_FOREGROUND }
    }


//    private val activityLifecycleCallbacks = object : ActivityLifecycleCallbacks {
//
//        private var count = 0
//        private var isStart = false
//
//        override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) {
//            this@MainApplication.currentActivity = activity
//            activityStack.add(activity)
//
//            /* 限制 Activity 堆栈上限，超出后按照 FIFO 退栈 */
//            ActivityStackFilter.fifoFilter.forEach {
//                if ((it["Count"] as Int) < (activityStack.count { activity -> it["Activity"] as String == activity.componentName.className })) {
//                    val target =
//                        activityStack.find { activity -> it["Activity"] as String == activity.componentName.className }
//                    if (null != target) {
//                        target.finishAndRemoveTask()
//                        activityStack.remove(target)
//                    }
//                }
//            }
//
//            /* 限制 Activity 堆栈上限为2，超出后保留首尾 */
//            ActivityStackFilter.lifoFilter.forEach {
//                if ((it["Count"] as Int) < activityStack.count { activity -> it["Activity"] as String == activity.componentName.className }) {
//                    val target =
//                        activityStack.findLast { activity -> it["Activity"] as String == activity.componentName.className }
//                    if (null != target) {
//                        val targetList =
//                            activityStack.filter { activity -> it["Activity"] as String == activity.componentName.className }
//                        val splitList = targetList.subList(1, targetList.size - 1)
//                        splitList.forEach { activity ->
//                            activity.finishAndRemoveTask()
//                            activityStack.remove(activity)
//                        }
//                    }
//                }
//            }
//        }
//
//        override fun onActivityStarted(activity: Activity) {
//            if (count == 0 && isStart) {
//                EventBus.getDefault().post(SystemTimeEvent(0))
//            }
//            count++
//
//            countActivity++
//            if (countActivity == 1 && isBackground) {
//                /** 应用进入前台(默认进入app不会执行) */
//                isBackground = false
//                onAppForegroundListener?.onAppForeground(false)
//                appToForeground()
//            }
//        }
//
//        override fun onActivityResumed(activity: Activity) {}
//
//        override fun onActivityPaused(activity: Activity) {}
//
//        override fun onActivityStopped(activity: Activity) {
//            count--
//            countActivity--
//            if (countActivity <= 0 && !isBackground) {
//                /** 应用进入后台 */
//                isBackground = true
//                appToBackground()
//                onAppForegroundListener?.onAppForeground(true)
//            }
//        }
//
//        override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) {}
//
//        override fun onActivityDestroyed(activity: Activity) {
//            if (activityStack.contains(activity)) {
//                activityStack.remove(activity)
//            }
//        }
//    }

    /**
     * 初始化ARouter
     */
    private fun initARouter() {
        if (SisypheConfig.DEBUG) {
            ARouter.openLog()
            ARouter.openDebug()
            ARouter.printStackTrace()
        }
        ARouter.init(this)
    }

    /**
     * 初始化MMKV
     */
    private fun initPoseidon() {
        Poseidon.init(this)
    }

    /**
     * 配置初始化trafficId
     */
    private fun initConfig() {
        SisypheConfig.init(this)
    }

    /**
     * App进入前台(默认进入app不会执行)
     */
    private fun appToForeground() {
        Poseidon.putBoolean(CommonConstant.SpKey.APP_IS_FOREGROUND, true)
        launch(Dispatchers.IO) {
            getNetworkDelay()
        }
    }

    /**
     * App进入后台
     */
    private fun appToBackground() {
        Poseidon.putBoolean(CommonConstant.SpKey.APP_IS_FOREGROUND, false)
    }

    /**
     * 初始化前端限流请求
     */
    private fun initNetworkDelay() {
        launch(Dispatchers.IO) {
            delay(1000)
            getNetworkDelay()
        }
    }

    /**
     * 请求前端限流信息
     */
    private suspend fun getNetworkDelay() {
        // 刷新网络请求延迟信息
        withContext(Dispatchers.Main) {
            com.sisyphe.framework.getNetworkDelay(marketViewModel)
        }
    }


    private val mReactNativeHost = object : ReactNativeHost(this) {
        override fun getUseDeveloperSupport(): Boolean {
            return SisypheConfig.DEBUG
        }

        override fun getPackages(): List<ReactPackage> {
            val packages = PackageList(this).packages.apply {
                add(ReactPackageComponent())
            }
            return packages
        }

    }

    /**
     * 增加rn Fragment 强制需要
     */
    override val reactNativeHost: ReactNativeHost
        get() = mReactNativeHost

    override fun newImageLoader(context: PlatformContext): ImageLoader {
        return ImageLoader(this).newBuilder()
            .memoryCachePolicy(CachePolicy.ENABLED)
            .memoryCache {
                MemoryCache.Builder()
                    .maxSizePercent(context, 0.05) // 剩余内存的 5%
                    .strongReferencesEnabled(true)
                    .build()
            }
            .diskCachePolicy(CachePolicy.ENABLED)
            .diskCache {
                DiskCache.Builder()
                    .maxSizePercent(0.2) // 剩余磁盘的 20%
                    .directory(File("${cacheDir.absolutePath}/coil"))
                    .build()
            }
            .apply {
                if (SisypheConfig.DEBUG) {
                    logger(DebugLogger())
                }
            }
            .crossfade(false)
            .allowHardware(false)
            .build()
    }


    // 设置应用从后台返回的监听器
    fun setOnAppForegroundListener(listener: OnAppForegroundListener) {
        onAppForegroundListener = listener
    }

    // 定义监听器接口
    interface OnAppForegroundListener {
        fun onAppForeground(isIntoBackground: Boolean)
    }

    // 获取栈顶 Activity 的类名
    fun getTopActivityClassName(): String? {
        val activityManager = getSystemService(Context.ACTIVITY_SERVICE) as ActivityManager
        val runningTasks = activityManager.getRunningTasks(1)
        return if (runningTasks.isNotEmpty()) {
            runningTasks[0].topActivity?.className
        } else {
            null
        }
    }

}