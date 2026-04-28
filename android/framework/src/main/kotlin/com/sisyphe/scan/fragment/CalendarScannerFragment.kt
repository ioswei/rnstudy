package com.sisyphe.scan.fragment

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Rect
import android.net.Uri
import android.os.Bundle
import android.view.LayoutInflater
import android.view.Surface
import android.view.View
import android.view.ViewGroup
import androidx.camera.core.AspectRatio
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCapture.OutputFileOptions
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.exifinterface.media.ExifInterface
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ReadViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.databinding.LibFrameworkFragmentCalendarScannerBinding
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.scan.view.OnControllerPanelClickListener
import com.sisyphe.scan.view.OnSceneToggledListener
import com.sisyphe.scan.view.OnStateChangedListener
import com.sisyphe.scan.view.PicCutView
import com.sisyphe.scan.view.setOnControllerPanelClickListener
import com.sisyphe.framework.trackLambda
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.SimpleDateFormat
import java.util.Locale
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.FragmentScope.calendarScannerFragment, name = "惜福阅历扫描器")
class CalendarScannerFragment : Fragment() {

    private var binding: LibFrameworkFragmentCalendarScannerBinding? = null

    private var isRequestPermission = false

    @Inject
    lateinit var fileOperationViewModel: FileOperatorViewModel

    private val readViewModel: ReadViewModel by viewModels()

    private val imageCapture by lazy {
        ImageCapture.Builder()
            .setTargetAspectRatio(AspectRatio.RATIO_4_3)
            .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
            .setTargetRotation(Surface.ROTATION_0)
            .setFlashMode(ImageCapture.FLASH_MODE_AUTO)
            .setJpegQuality(60)
            .build()
    }

    private val folderStr by lazy { "${requireContext().filesDir}/app_calendar" }

    private val fileStr by lazy { "$folderStr/scanner.jpg" }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibFrameworkFragmentCalendarScannerBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        requestPermission()

        binding?.libFrameworkFragmentCalendarScannerController?.apply {
            getOnSceneToggledListener().onToggled(OnSceneToggledListener.Scene.TAKE_PHOTO)
            setOnControllerPanelClickListener { panel ->
                when (panel) {
                    OnControllerPanelClickListener.Panel.RESHOT -> {
                        if (OnStateChangedListener.State.UPLOADING != binding?.libFrameworkFragmentCalendarScannerTipsView?.state) {
                            resetCamera()
                        }
                    }

                    OnControllerPanelClickListener.Panel.SHOT -> {
                        when (binding?.libFrameworkFragmentCalendarScannerTipsView?.state) {
                            OnStateChangedListener.State.FAILURE -> {
                                resetCamera()
                            }

                            OnStateChangedListener.State.HIDDEN, OnStateChangedListener.State.SUCCESS -> {
                                if (!inShot) {
                                    takePhoto()
                                }
                            }

                            OnStateChangedListener.State.UPLOADING -> {}
                            else -> {}
                        }
                    }

                    OnControllerPanelClickListener.Panel.RECOGNITION -> {
                        if (OnStateChangedListener.State.UPLOADING != binding?.libFrameworkFragmentCalendarScannerTipsView?.state &&
                            OnStateChangedListener.State.FAILURE != binding?.libFrameworkFragmentCalendarScannerTipsView?.state
                        ) {
                            cropPhoto()
                        } else {
                            resetCamera()
                        }
                    }

                    OnControllerPanelClickListener.Panel.RESET -> {
                        resetCrop()
                    }
                }
            }
        }
    }

    private var inShot = false

    private fun resetCamera() {
        binding?.libFrameworkFragmentCalendarScannerTipsView?.apply {
            getOnStateChangedListener().onChanged(OnStateChangedListener.State.HIDDEN)
        }
        binding?.libFrameworkFragmentCalendarScannerController?.apply {
            getOnSceneToggledListener().onToggled(OnSceneToggledListener.Scene.TAKE_PHOTO)
        }
        binding?.libFrameworkFragmentCalendarScannerCropContainer?.apply {
            if (isShown) {
                visibility = View.INVISIBLE
            }
        }
    }

    private fun resetCrop() {
        binding?.libFrameworkFragmentCalendarScannerCropContainer?.apply {
            visibility = View.VISIBLE

            val widgetWidth = binding?.libFrameworkFragmentCalendarScannerCropView?.measuredWidth ?: 0
            val widgetHeight = binding?.libFrameworkFragmentCalendarScannerCropView?.measuredHeight ?: 0

            val srcBitmap = BitmapFactory.decodeFile(fileStr, BitmapFactory.Options())
            val degree = readPictureDegree(fileStr)
            val dstBitmap = revolveImageView(degree, srcBitmap)

            val croppedBitmap = dstBitmap.cropBitmap(targetWidth = widgetWidth, targetHeight = widgetHeight)
//                    croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, FileOutputStream("$folderStr/cropped_scanner.jpg"))

            val resizedBitmap = croppedBitmap.resize()
//                    resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, FileOutputStream("$folderStr/resized_scanner.jpg"))

            binding?.libFrameworkFragmentCalendarScannerCropView?.apply {
                setInitPicScalePX(8f.px())
                setCanMoveAndScale(false)
                setCutFrameRect(0, 0, widgetWidth, widgetHeight)
                setPic(resizedBitmap, PicCutView.RectType.TYPE_CUSTOM)
            }?.visibility = View.VISIBLE
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun requestPermission() {
        val checkSelfPermission = ActivityCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
        val shouldShowRequestPermissionRationale = ActivityCompat.shouldShowRequestPermissionRationale(requireActivity(), Manifest.permission.CAMERA)

        if (shouldShowRequestPermissionRationale) {
            PermissionDescriptionDialogHelper.showPermissionDescription(
                fragmentManager = childFragmentManager,
                permissionType = PermissionDescriptionDialog.CUSTOM_TYPE,
                title = "您的相机权限未开启",
                content = "请在系统设置-隐私-相机中开启应用权限"
            ) { type ->
                if (type == 1) {
                    //权限被拒绝，跳转设置权限页
                    requireContext().startActivity(Intent().apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                        action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                        data = Uri.fromParts("package", requireContext().packageName, null)
                    })
                }
            }
        } else if (PackageManager.PERMISSION_GRANTED == checkSelfPermission) {
            isRequestPermission = true
            initCamera()
        } else if (PackageManager.PERMISSION_DENIED == checkSelfPermission) {
            PermissionDescriptionDialogHelper.showPermissionDescription(
                fragmentManager = childFragmentManager,
                permissionType = PermissionDescriptionDialog.CAMERA_TYPE,
            ) { type ->
                if (type == 1) {
                    isRequestPermission = true
                    ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.CAMERA), 1000)
                }
            }
        }
    }

    private fun initCamera() {
        val preview = Preview.Builder()
            .setTargetAspectRatio(AspectRatio.RATIO_4_3)
            .setTargetRotation(Surface.ROTATION_0)
            .build()

        preview.setSurfaceProvider(binding?.libFrameworkFragmentCalendarScannerCameraView?.surfaceProvider)

        setupCamera(preview)
    }

    private fun setupCamera(preview: Preview) {
        val imageAnalysis = ImageAnalysis.Builder()
            .setTargetAspectRatio(AspectRatio.RATIO_4_3)
            .setTargetRotation(Surface.ROTATION_90)
            .build()

        ProcessCameraProvider.getInstance(requireContext()).apply {
            addListener({
                val cameraProvider = this.get()
                cameraProvider.apply {
                    unbindAll()
                    bindToLifecycle(viewLifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, imageCapture, imageAnalysis, preview)
                }
            }, ContextCompat.getMainExecutor(requireContext()))
        }
    }

    /**
     * 拍照
     */
    private fun takePhoto() {
        inShot = true
        val folderFile = File(folderStr)
        if (!folderFile.exists()) {
            folderFile.mkdirs()
        }

        val file = File(fileStr)
        if (!file.exists() && file.isFile) {
            file.createNewFile()
        }

        val fos = FileOutputStream(file)
        val outputFileOptions = OutputFileOptions.Builder(fos)
            .setMetadata(ImageCapture.Metadata())
            .build()

        imageCapture.takePicture(outputFileOptions, ContextCompat.getMainExecutor(requireContext()), object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                binding?.libFrameworkFragmentCalendarScannerController?.getOnSceneToggledListener()?.onToggled(OnSceneToggledListener.Scene.CROP_PHOTO)

                binding?.libFrameworkFragmentCalendarScannerCropContainer?.apply {
                    visibility = View.VISIBLE

                    val widgetWidth = binding?.libFrameworkFragmentCalendarScannerCropView?.measuredWidth ?: 0
                    val widgetHeight = binding?.libFrameworkFragmentCalendarScannerCropView?.measuredHeight ?: 0

                    val srcBitmap = BitmapFactory.decodeFile(fileStr, BitmapFactory.Options())
                    val degree = readPictureDegree(fileStr)
                    val dstBitmap = revolveImageView(degree, srcBitmap)

                    val croppedBitmap = dstBitmap.cropBitmap(targetWidth = widgetWidth, targetHeight = widgetHeight)
//                    croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, FileOutputStream("$folderStr/cropped_scanner.jpg"))

                    val resizedBitmap = croppedBitmap.resize()
//                    resizedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, FileOutputStream("$folderStr/resized_scanner.jpg"))

//                    croppedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, FileOutputStream(File("$folderStr/scanner${System.currentTimeMillis()}.jpg")))

                    binding?.libFrameworkFragmentCalendarScannerCropView?.apply {
                        setInitPicScalePX(8f.px())
                        setCanMoveAndScale(false)
                        setCutFrameRect(0, 0, widgetWidth, widgetHeight)
                        setPic(resizedBitmap, PicCutView.RectType.TYPE_CUSTOM)
                    }?.visibility = View.VISIBLE
                }

                inShot = false
            }

            override fun onError(exception: ImageCaptureException) {
                binding?.libFrameworkFragmentCalendarScannerController?.getOnSceneToggledListener()?.onToggled(OnSceneToggledListener.Scene.TAKE_PHOTO)
                binding?.libFrameworkFragmentCalendarScannerCropContainer?.visibility = View.INVISIBLE

                file.delete()
            }

        })
    }

    /**
     * 裁剪图片
     * @param targetWidth 目标宽度
     * @param targetHeight 目标高度
     */
    private fun Bitmap.cropBitmap(targetWidth: Int, targetHeight: Int): Bitmap {
        val rotate = BigDecimal(targetWidth).divide(BigDecimal(targetHeight), 2, RoundingMode.HALF_EVEN).toDouble()

        val dstSize = if (this.width > this.height) {
            intArrayOf(this.width, BigDecimal(this.width).multiply(BigDecimal(rotate)).toInt())
        } else if (this.width < this.height) {
            intArrayOf(BigDecimal(this.height).multiply(BigDecimal(rotate)).toInt(), this.height)
        } else {
            intArrayOf(this.width, this.height)
        }

        val dstWidth = dstSize[0]
        val dstHeight = dstSize[1]
        val dstBitmap = Bitmap.createBitmap(dstWidth, dstHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(dstBitmap)
        val srcRect = Rect(0, 0, this.width, this.height)
        val dstRect = Rect(0, 0, dstWidth, dstHeight)
        canvas.drawBitmap(this, srcRect, dstRect, null)
        this.recycle()
        return dstBitmap
    }

    /**
     * 等比例缩放图片
     * @param cropThreshold 缩放阈值
     */
    private fun Bitmap.resize(cropThreshold: Int = 1200): Bitmap {
        val srcWidth = this.width
        val srcHeight = this.height

        if (srcWidth > srcHeight) {
            return if (cropThreshold < srcWidth) {
                val compressScale = BigDecimal(srcWidth).divide(BigDecimal(cropThreshold), 2, RoundingMode.HALF_EVEN).toDouble()
                val dstHeight = BigDecimal(srcHeight).divide(BigDecimal(compressScale), 2, RoundingMode.HALF_EVEN).toInt()
                val dstBitmap = Bitmap.createBitmap(cropThreshold, dstHeight, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(dstBitmap)
                val srcRect = Rect(0, 0, srcWidth, srcHeight)
                val dstRect = Rect(0, 0, cropThreshold, dstHeight)
                canvas.drawBitmap(this, srcRect, dstRect, null)
                this.recycle()
                dstBitmap
            } else {
                this
            }
        } else if (srcWidth < srcHeight) {
            return if (cropThreshold < srcHeight) {
                val compressScale = BigDecimal(srcHeight).divide(BigDecimal(cropThreshold), 2, RoundingMode.HALF_EVEN).toDouble()
                val dstWidth = BigDecimal(srcWidth).divide(BigDecimal(compressScale), 2, RoundingMode.HALF_EVEN).toInt()
                val dstBitmap = Bitmap.createBitmap(dstWidth, cropThreshold, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(dstBitmap)
                val srcRect = Rect(0, 0, srcWidth, srcHeight)
                val dstRect = Rect(0, 0, dstWidth, cropThreshold)
                canvas.drawBitmap(this, srcRect, dstRect, null)
                this.recycle()
                dstBitmap
            } else {
                this
            }
        } else {
            return if (cropThreshold < srcWidth) {
                val dstBitmap = Bitmap.createBitmap(cropThreshold, cropThreshold, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(dstBitmap)
                val srcRect = Rect(0, 0, srcWidth, srcHeight)
                val dstRect = Rect(0, 0, cropThreshold, cropThreshold)
                canvas.drawBitmap(this, srcRect, dstRect, null)
                this.recycle()
                dstBitmap
            } else {
                this
            }
        }
    }

    /**
     * 判断扫码获取的日期是不是今天
     */
    private fun isToday(calendarDate: String): Boolean {
        val localTimestamp = Poseidon.getLong(CommonConstant.SpKey.CALENDAR_CONFIG_TIMESTAMP, 0L)
        val standTimestamp = System.currentTimeMillis() - Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
        if (0L == localTimestamp) {
            return SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(standTimestamp) == calendarDate
        } else {
            return SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(localTimestamp) == calendarDate
        }
    }

    /**
     * 判断扫码获取的日期是不是今年
     */
    private fun isThisYear(calendarDate: String): Boolean {
        val localTimestamp = Poseidon.getLong(CommonConstant.SpKey.CALENDAR_CONFIG_TIMESTAMP, 0L)
        val standTimestamp = System.currentTimeMillis() - Poseidon.getLong(CommonConstant.SpKey.SYSTEM_TIME_DURING_LOCAL_TIME, 0L)
        if (0L == localTimestamp) {
            return try {
                return SimpleDateFormat("yyyy", Locale.CHINA).format(standTimestamp) == calendarDate.split("-")[0]
            } catch (e: Exception) {
                true
            }
        } else {
            return try {
                return SimpleDateFormat("yyyy", Locale.CHINA).format(localTimestamp) == calendarDate.split("-")[0]
            } catch (e: Exception) {
                true
            }
        }
    }

    /**
     * 裁剪
     */
    private fun cropPhoto() {
        binding?.libFrameworkFragmentCalendarScannerCropView?.cutPic()?.let { bitmap ->
            binding?.libFrameworkFragmentCalendarScannerTipsView?.getOnStateChangedListener()?.onChanged(OnStateChangedListener.State.UPLOADING)

//            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, FileOutputStream("$folderStr/dragged_scanner.jpg"))

            val dstFile = File(fileStr)
            val fos = FileOutputStream(dstFile)

            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos)
            fos.flush()
            fos.close()

            fileOperationViewModel.getCalendarScan(dstFile).observe(viewLifecycleOwner) { response ->
                response?.response?.let {
                    val calendarEntity = it.data
                    if (null != calendarEntity) {
                        val calendarDate = calendarEntity.calendarDate
                        val calendarType = calendarEntity.calendarType
                        val recognizeType = calendarEntity.recognizeType

                        trackLambda("ScanQueryPopupScanCalendarTabRecognizeButtonClick") {
                            buildJsonObject {
                                put("CalendarDate", calendarDate)
                                put("CalendarType", calendarType)
                                put("RecognizeType", recognizeType)
                            }
                        }

                        if (calendarDate.isNotEmpty() && 0 != calendarType) {
                            if (isToday(calendarDate)) {
                                checkHasEasterEgg { hasEasterEgg ->
                                    ARouter.getInstance().build(Router.ActivityScope.calendarActivity)
                                        .withString(CommonConstant.BundleKey.CALENDAR_DATE, calendarDate)
                                        .withInt(CommonConstant.BundleKey.CALENDAR_TYPE, calendarType)
                                        .withBoolean(CommonConstant.BundleKey.CALENDAR_IS_FROM_SCANNER, true)
                                        .withBoolean(CommonConstant.BundleKey.IS_TODAY, true)
                                        .withBoolean(CommonConstant.BundleKey.IS_THIS_YEAR, true)
                                        .withBoolean(CommonConstant.BundleKey.HAS_EASTER_EGG, hasEasterEgg)
                                        .navigation()
                                }
                            } else if (isThisYear(calendarDate)) {
                                checkHasEasterEgg { hasEasterEgg ->
                                    ARouter.getInstance().build(Router.ActivityScope.calendarActivity)
                                        .withString(CommonConstant.BundleKey.CALENDAR_DATE, calendarDate)
                                        .withInt(CommonConstant.BundleKey.CALENDAR_TYPE, calendarType)
                                        .withBoolean(CommonConstant.BundleKey.CALENDAR_IS_FROM_SCANNER, true)
                                        .withBoolean(CommonConstant.BundleKey.IS_TODAY, false)
                                        .withBoolean(CommonConstant.BundleKey.IS_THIS_YEAR, true)
                                        .withBoolean(CommonConstant.BundleKey.HAS_EASTER_EGG, hasEasterEgg)
                                        .navigation()
                                }
                            } else {
                                ARouter.getInstance().build(Router.ActivityScope.calendarActivity)
                                    .withString(CommonConstant.BundleKey.CALENDAR_DATE, calendarDate)
                                    .withInt(CommonConstant.BundleKey.CALENDAR_TYPE, calendarType)
                                    .withBoolean(CommonConstant.BundleKey.IS_TODAY, false)
                                    .withBoolean(CommonConstant.BundleKey.IS_THIS_YEAR, false)
                                    .withBoolean(CommonConstant.BundleKey.CALENDAR_IS_FROM_SCANNER, true)
                                    .navigation()
                            }

                            binding?.libFrameworkFragmentCalendarScannerTipsView?.visibility = View.GONE

                            lifecycleScope.launch(Dispatchers.IO) {
                                delay(2000)
                                withContext(Dispatchers.Main) {
                                    binding?.libFrameworkFragmentCalendarScannerTipsView?.getOnStateChangedListener()?.onChanged(OnStateChangedListener.State.SUCCESS)
                                    binding?.libFrameworkFragmentCalendarScannerController?.getOnSceneToggledListener()?.onToggled(OnSceneToggledListener.Scene.TAKE_PHOTO)
                                    binding?.libFrameworkFragmentCalendarScannerCropContainer?.visibility = View.INVISIBLE
                                }
                            }
                        } else {
                            ARouter.getInstance().build(Router.ActivityScope.calendarActivity)
                                .withString(CommonConstant.BundleKey.CALENDAR_DATE, calendarDate)
                                .withInt(CommonConstant.BundleKey.CALENDAR_TYPE, calendarType)
                                .withBoolean(CommonConstant.BundleKey.CALENDAR_IS_FROM_SCANNER, false)
                                .withBoolean(CommonConstant.BundleKey.IS_TODAY, true)
                                .withBoolean(CommonConstant.BundleKey.IS_THIS_YEAR, true)
                                .withBoolean(CommonConstant.BundleKey.HAS_EASTER_EGG, false)
                                .navigation()

                            binding?.libFrameworkFragmentCalendarScannerTipsView?.visibility = View.GONE

                            lifecycleScope.launch(Dispatchers.IO) {
                                delay(2000)
                                withContext(Dispatchers.Main) {
                                    binding?.libFrameworkFragmentCalendarScannerTipsView?.getOnStateChangedListener()?.onChanged(OnStateChangedListener.State.SUCCESS)
                                    binding?.libFrameworkFragmentCalendarScannerController?.getOnSceneToggledListener()?.onToggled(OnSceneToggledListener.Scene.TAKE_PHOTO)
                                    binding?.libFrameworkFragmentCalendarScannerCropContainer?.visibility = View.INVISIBLE
                                }
                            }
                        }
                    } else {
                        binding?.libFrameworkFragmentCalendarScannerTipsView?.getOnStateChangedListener()?.onChanged(OnStateChangedListener.State.FAILURE)
                        binding?.libFrameworkFragmentCalendarScannerController?.getOnSceneToggledListener()?.onToggled(OnSceneToggledListener.Scene.FAILURE_TIPS)
                    }
                } ?: response?.errorResponse?.let {
                    binding?.libFrameworkFragmentCalendarScannerTipsView?.getOnStateChangedListener()?.onChanged(OnStateChangedListener.State.FAILURE)
                    binding?.libFrameworkFragmentCalendarScannerController?.getOnSceneToggledListener()?.onToggled(OnSceneToggledListener.Scene.FAILURE_TIPS)
//                    resetCamera()
//                    requireContext().toast(it.errorMessage)
                }
            }
        }
    }

    /**
     * 判断目标日期是否有彩蛋
     */
    private fun checkHasEasterEgg(block: (Boolean) -> Unit) {
        readViewModel.requestActivityConfig().observe(viewLifecycleOwner) { response ->
            response?.response?.let {
                block(it.data.canApply)
            } ?: response?.errorResponse?.let {
                block(false)
            }
        }
    }

    private fun readPictureDegree(path: String): Int {
        var degree = 0
        try {
            val exifInterface = ExifInterface(path)
            when (exifInterface.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> degree = 90
                ExifInterface.ORIENTATION_ROTATE_180 -> degree = 180
                ExifInterface.ORIENTATION_ROTATE_270 -> degree = 270
            }
        } catch (e: IOException) {
            e.printStackTrace()
        }
        return degree
    }

    private fun revolveImageView(angle: Int, bitmap: Bitmap): Bitmap {
        //旋转图片 动作
        val matrix = Matrix()
        matrix.postRotate(angle.toFloat())
        // 创建新的图片
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }

}