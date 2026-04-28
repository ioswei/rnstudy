package com.sisyphe.scan.view

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.camera.view.PreviewView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.launcher.ARouter
import com.google.zxing.Result
import com.king.zxing.CameraConfig
import com.king.zxing.CameraScan
import com.king.zxing.DecodeConfig
import com.king.zxing.DefaultCameraScan
import com.king.zxing.analyze.MultiFormatAnalyzer
import com.sisyphe.config.SisypheConfig
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogIsbnScanQrViewBinding
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.scan.analysisurl.ArticleAnalysis
import com.sisyphe.scan.analysisurl.CulturalAnalysis
import com.sisyphe.scan.analysisurl.CustomAnalysis
import com.sisyphe.scan.analysisurl.DatayiAnalysis
import com.sisyphe.scan.analysisurl.GoodsDetailsAnalysis
import com.sisyphe.scan.analysisurl.InsideWebAnalysis
import com.sisyphe.scan.analysisurl.SpecifiedAnalysis
import com.sisyphe.scan.analysisurl.ThirtyYearAnalysis
import com.sisyphe.scan.analysisurl.WebFor423Analysis
import com.sisyphe.scan.enumcomm.ScanType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 扫码页（可识别二维码、条码，处理ISBN查书、室内地图（镜像店落位）和链接跳转）
 */
class ScanQRView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = -1,
    val fragment: Fragment,
    var block: (type: ScanType, result: String) -> Unit,
    var searchGoodBlock: (skuCode: String?, stateCode: String?, mirrorTyp: Int?, stationName: String?) -> Unit
) : ConstraintLayout(context, attrs, defStyleAttr), CameraScan.OnScanResultCallback {

    private val binding = LibFrameworkDialogIsbnScanQrViewBinding.inflate(LayoutInflater.from(context), this, true)

    private var isClickScreenAgainScan = false

    var mCameraScan: DefaultCameraScan? = null

    var isRequestPermission = false

    private var mLastTimeMillis = 0L

    override fun onScanResultCallback(result: Result?): Boolean {
        val gap = System.currentTimeMillis() - mLastTimeMillis
        if (gap < 1000) return true
        mLastTimeMillis = System.currentTimeMillis()
        mCameraScan?.stopCamera()
        isClickScreenAgainScan = true
        if (result?.text.isNullOrEmpty()) {
            //处理空数据
            if ((result?.barcodeFormat?.toString() ?: "") == "QR_CODE") {
                showNewUNResult()
            } else {
                showUNResult()
            }
        } else {
            if ((result?.barcodeFormat?.toString() ?: "") == "QR_CODE") {
                analysisParams(result?.text?.trim() ?: "")
            } else {
                //处理非空数据
                block.invoke(ScanType.SCAN, result?.text?.trim() ?: "")
            }
        }

        //如果需支持连扫，返回true即可
        return true
    }


    /**
     * 扫描的二维码链接后的参数
     */
    private fun analysisParams(result: String) {
        val analysisUrlParams = if (result.startsWith("${SisypheConfig.H5_URL}/h5/custom.html")) {
            //自定义界面
            CustomAnalysis()
        } else if (result.startsWith("${SisypheConfig.H5_URL}/h5/article/share.html")) {
            //书单详情
            ArticleAnalysis()
        } else if (result.startsWith("${SisypheConfig.H5_URL}/h5/book/normal/share.html")) {
            //商品详情
            GoodsDetailsAnalysis()
        } else if (result.startsWith("${SisypheConfig.H5_URL}/h5/activity/2023/423read")) {
            //4.23活动
            WebFor423Analysis()
        } else if (result.startsWith("https://datayi.cn")) {
            //v1.12.0 4月4 万人瑞 因其他部门会对423活动链接使用三方套壳 二维码识别地址会变，故该版本先兼容
            DatayiAnalysis().apply {
                setGoodBlockListener(object : DatayiAnalysis.SearchGoodBlockListener {
                    override fun callback(skuCode: String?, stateCode: String?, curType: Int?, stationName: String?) {
                        searchGoodBlock.invoke(skuCode, stateCode, curType, stationName)
                    }
                })
            }
        } else if (result.startsWith("https://t.sisyphe.top") || result.startsWith("https://t.preprod.sisyphe.tech") || result.startsWith("https://t.test.sisyphe.tech")) {
            //30周年庆短链可能会包含其他内部网页短链
            ThirtyYearAnalysis()
        } else if (result.startsWith("${SisypheConfig.H5_URL}/h5/cultural_activity/share.html")) {
            //单独适配文化活动
            CulturalAnalysis()
        } else if (result.startsWith(SisypheConfig.H5_URL)) {
            //这里添加和ios逻辑保持一致，发现是我们自己网页都跳转内部
            InsideWebAnalysis()
        } else {
            SpecifiedAnalysis()
        }
        analysisUrlParams.analysis(result)
    }


    /**
     * 设置点击监听
     */
    fun setClickListener() {
        binding.libFrameworkDialogIsbnScanQrUnScanBar.setRepeatClickListener {
            againScan()
        }
        binding.libFrameworkDialogIsbnScanQrSwitchModel.setRepeatClickListener {
            block.invoke(ScanType.SWITCH_INPUT, ScanType.SWITCH_INPUT.alias)
        }
    }

    /**
     * 初始化QRScanner配置（获取权限）
     */
    fun initQRConfig() {
        binding.libFrameworkDialogIsbnScanQrViewFinderView.visibility = View.VISIBLE
        binding.libFrameworkDialogIsbnScanQrUnScanBar.visibility = View.GONE
        binding.libFrameworkDialogIsbnScanQrSurfaceView.implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        mCameraScan = DefaultCameraScan(fragment, binding.libFrameworkDialogIsbnScanQrSurfaceView)
        //获取CameraScan，扫码相关的配置设置。CameraScan里面包含部分支持链式调用的方法，即调用返回是CameraScan本身的一些配置建议在startCamera之前调用。
        mCameraScan?.setPlayBeep(true) //设置是否播放音效，默认为false
            ?.setVibrate(false) //设置是否震动，默认为false
            ?.setCameraConfig(CameraConfig()) //设置相机配置信息，CameraConfig可覆写options方法自定义配置
            ?.setNeedAutoZoom(true) //二维码太小时可自动缩放，默认为false
            ?.setNeedTouchZoom(true) //支持多指触摸捏合缩放，默认为true
            ?.setDarkLightLux(45f) //设置光线足够暗的阈值（单位：lux），需要通过{@link #bindFlashlightView(View)}绑定手电筒才有效
            ?.setBrightLightLux(100f) //设置光线足够明亮的阈值（单位：lux），需要通过{@link #bindFlashlightView(View)}绑定手电筒才有效
            //?.bindFlashlightView(ivFlashlight) //绑定手电筒，绑定后可根据光线传感器，动态显示或隐藏手电筒按钮
            ?.setOnScanResultCallback(this) //设置扫码结果回调，需要自己处理或者需要连扫时，可设置回调，自己去处理相关逻辑
            ?.setAnalyzer(MultiFormatAnalyzer(DecodeConfig())) //设置分析器,DecodeConfig可以配置一些解码时的配置信息，如果内置的不满足您的需求，你也可以自定义实现，
            ?.setAnalyzeImage(true) //设置是否分析图片，默认为true。如果设置为false，相当于关闭了扫码识别功能
            ?.startCamera() //启动预览
        //设置闪光灯（手电筒）是否开启,需在startCamera之后调用才有效
        //mCameraScan.enableTorch(torch)
    }

    /**
     * 重新开启扫描
     */
    private fun againScan() {
        isClickScreenAgainScan = false
        binding.libFrameworkDialogIsbnScanQrUnScanBar.visibility = View.GONE
        binding.libFrameworkDialogIsbnScanQrViewFinderView.visibility = View.VISIBLE
        mCameraScan?.startCamera()
    }

    /**
     * 展示无扫描结果
     */
    fun showUNResult() {
        binding.libFrameworkDialogIsbnScanQrUnScanTitle.text = "暂未收录该图书"
        binding.libFrameworkDialogIsbnScanQrUnScanDesc.text = "点击屏幕尝试重新扫码"
        binding.libFrameworkDialogIsbnScanQrViewFinderView.visibility = View.INVISIBLE
        binding.libFrameworkDialogIsbnScanQrUnScanBar.visibility = View.VISIBLE
        binding.libFrameworkDialogIsbnScanQrUnScanFeedbackBar.visibility = View.GONE
    }


    fun showNewUNResult() {
        binding.libFrameworkDialogIsbnScanQrUnScanTitle.text = "暂无法识别"
        binding.libFrameworkDialogIsbnScanQrUnScanDesc.text = String.format("%s/%s", "请对准ISBN条码", "门店查询台二维码")
        binding.libFrameworkDialogIsbnScanQrViewFinderView.visibility = View.INVISIBLE
        binding.libFrameworkDialogIsbnScanQrUnScanBar.visibility = View.VISIBLE
        binding.libFrameworkDialogIsbnScanQrUnScanFeedbackBar.visibility = View.GONE
    }

    /**
     * 展示无扫描结果，并提示提交反馈
     */
    fun showUNResultFeedBack(isbnVal: String) {
        binding.libFrameworkDialogIsbnScanQrUnScanTitle.text = "暂未收录该图书"
        binding.libFrameworkDialogIsbnScanQrUnScanDesc.text = "点击屏幕尝试重新扫码"
        binding.libFrameworkDialogIsbnScanQrViewFinderView.visibility = View.INVISIBLE
        binding.libFrameworkDialogIsbnScanQrUnScanBar.visibility = View.VISIBLE
        binding.libFrameworkDialogIsbnScanQrUnScanFeedbackBar.visibility = View.VISIBLE
        binding.libFrameworkDialogIsbnScanQrUnScanFeedbackBarCommit.setRepeatClickListener {
            //添加补充图书资料
            ARouter.getInstance().build(Router.ActivityScope.scanAddBookInfoActivity)
                .withString(CommonConstant.BundleKey.SCAN_ISBN, isbnVal)
                .navigation()
        }
    }


    /**
     * 请求摄像头相关权限
     */
    fun requestPermission() {
        val checkSelfPermission = ActivityCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        val shouldShowRequestPermissionRationale = fragment.activity?.let {
            ActivityCompat.shouldShowRequestPermissionRationale(it, Manifest.permission.CAMERA)
        }
        if (shouldShowRequestPermissionRationale == true) {
            PermissionDescriptionDialogHelper.showPermissionDescription(
                fragmentManager = fragment.childFragmentManager,
                permissionType = PermissionDescriptionDialog.CUSTOM_TYPE,
                title = "您的相机权限未开启",
                content = "请在系统设置-隐私-相机中开启应用权限"
            ) { type ->
                if (type == 1) {
                    //权限被拒绝，跳转设置权限页
                    fragment.startActivity(Intent().apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                        data = Uri.fromParts("package", fragment.requireContext().packageName, null)
                    })
                }
            }
        } else if (PackageManager.PERMISSION_GRANTED == checkSelfPermission) {
            isRequestPermission = true
            initQRConfig()
        } else if (PackageManager.PERMISSION_DENIED == checkSelfPermission) {
            PermissionDescriptionDialogHelper.showPermissionDescription(
                fragmentManager = fragment.childFragmentManager,
                permissionType = PermissionDescriptionDialog.CAMERA_TYPE,
            ) { type ->
                if (type == 1) {
                    isRequestPermission = true
                    fragment.activity?.let {
                        ActivityCompat.requestPermissions(it, arrayOf(Manifest.permission.CAMERA), 1000)
                    }
                }
            }
        }
    }

}