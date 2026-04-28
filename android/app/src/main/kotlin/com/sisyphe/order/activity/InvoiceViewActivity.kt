package com.sisyphe.order.activity

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.pdf.PdfRenderer
import android.os.Build
import android.os.Bundle
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.OrderViewModel
import com.lego.basic.LegoText
import com.lego.design.lego_design_body_02_400
import com.lego.design.lego_design_color_text_icon_black_2

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibOrderActivityInvoiceViewBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.FileType
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.copy
import com.sisyphe.toolkit.createFile
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject


@Route(path = Router.ActivityScope.invoicePreview, name = "发票查看")
@AndroidEntryPoint
class InvoiceViewActivity : AppCompatActivity() {

    @Inject
    lateinit var mFileOperatorViewModel: FileOperatorViewModel

    private lateinit var binding: LibOrderActivityInvoiceViewBinding

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    lateinit var invoiceUrl: String

    //发送到邮箱时使用
    @Autowired(name = CommonConstant.BundleKey.ORDERNO)
    lateinit var orderCode: String
    private val orderViewModel: OrderViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityInvoiceViewBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)

        val launch = this.registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            if (it) {
                downloadData(invoiceUrl)
            } else {
                toast("保存失败，无存储权限")
            }
        }

        binding.libOrderActivityInvoiceViewNavBack.setRepeatClickListener { onBackPressed() }

        binding.libOrderActivityInvoiceViewSaveButton.setRepeatClickListener {
            if (Build.VERSION_CODES.Q <= Build.VERSION.SDK_INT) {
                downloadData(invoiceUrl)
            } else {
                if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    downloadData(invoiceUrl)
                } else {
                    launch.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                }
            }
        }

        binding.libOrderActivityInvoiceViewSendButton.setRepeatClickListener {
            sendEmail()
        }

        //这里可以加载数据，发票pdf文件
        showPDF()
    }

    override fun onStart() {
        super.onStart()
        //提示栏处理
        startPlayMarquee()
    }

    /**
     * 跑马灯提示
     */
    private fun startPlayMarquee() {
        lifecycleScope.launch(Dispatchers.IO) {
            delay(1500)
            withContext(Dispatchers.Main) {
                binding.libOrderActivityInvoiceViewTips.requestFocus()
                binding.libOrderActivityInvoiceViewTipsContent.requestFocus()
            }
        }
    }

    /**
     * 发生到邮箱
     */
    private fun sendEmail() {
        orderViewModel.sendToEmail(var0 = orderCode).observe(this) {
            if (null != it.response) {
                SisypheFragmentDialog<Unit> { _, view, dialog ->
                    with(view.findViewById<TextView>(R.id.lib_framework_layout_sisyphe_fragment_dialog_sure_button)) {
                        text = "确定"
                        setOnClickListener { dialog.dismiss() }
                    }
                    view.findViewById<LinearLayout>(R.id.lib_framework_layout_sisyphe_fragment_dialog_cancel_button_container).visibility = View.GONE
                    view.findViewById<LinearLayout>(R.id.lib_framework_layout_sisyphe_fragment_dialog_title_container).visibility = View.GONE
                    with(view.findViewById<TextView>(R.id.lib_framework_layout_sisyphe_fragment_dialog_sub_title)) {
                        text = "已重新发送至邮箱，请注意查收"
                        layoutParams = (layoutParams as ConstraintLayout.LayoutParams).apply {
                            setMargins(0, 20f.roundPx(), 0, 20f.roundPx())
                        }
                    }
                }.open(supportFragmentManager)
            } else if (it.errorResponse != null && it.errorResponse?.errorMessage?.isNotEmpty() == true) {
                toast(it.errorResponse?.errorMessage)
            }
        }
    }

    /**
     * PDF文件显示
     */
    @SuppressLint("SetJavaScriptEnabled")
    private fun showPDF() {
        binding.libOrderActivityInvoiceViewContent.setContent {
            var invoiceBitmap by remember { mutableStateOf<Bitmap?>(null) }
            /* 0 加载中； 1 加载成功； 2 加载失败 */
            var loadStatus by remember { mutableIntStateOf(0) }

            when (loadStatus) {
                0 -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText(
                            text = "正在加载发票内容",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_2,
                        )
                    }
                }

                1 -> {
                    invoiceBitmap.apply {
                        if (null != this) {
                            var scale by remember { mutableFloatStateOf(1f) }
                            var offsetX by remember { mutableFloatStateOf(0f) }
                            var offsetY by remember { mutableFloatStateOf(0f) }

                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .pointerInput(Unit) {
                                        detectTransformGestures { _, pan, zoom, _ ->
                                            scale *= zoom
                                            offsetX += pan.x
                                            offsetY += pan.y
                                        }
                                    }
                            ) {
                                Image(
                                    bitmap = this@apply.asImageBitmap(),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .graphicsLayer(
                                            scaleX = kotlin.math.max(scale, .5f),
                                            scaleY = kotlin.math.max(scale, .5f),
                                            translationX = offsetX,
                                            translationY = offsetY
                                        )
                                        .fillMaxSize()
                                )
                            }
                        }
                    }
                }

                2 -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        LegoText(
                            text = "加载发票失败",
                            attribute = lego_design_body_02_400,
                            color = lego_design_color_text_icon_black_2
                        )
                    }
                }
            }

            LaunchedEffect(key1 = Unit) {
                delay(3000)
                downloadTemp(invoiceUrl) {
                    if (null != it) {
                        val fileDescriptor = ParcelFileDescriptor.open(it, ParcelFileDescriptor.MODE_READ_ONLY)
                        val pdfRender = PdfRenderer(fileDescriptor)
                        val currentPage = pdfRender.openPage(0)
                        val bitmap = Bitmap.createBitmap(currentPage.width * 5, currentPage.height * 5, Bitmap.Config.ARGB_8888)
                        currentPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)

                        invoiceBitmap = bitmap

                        loadStatus = 1
                    } else {
                        loadStatus = 2
                    }
                }
            }
        }
    }

    /**
     * 下载到临时文件夹
     */
    private fun downloadTemp(invoiceUrl: String, block: (File?) -> Unit) {
        mFileOperatorViewModel.downloadFile(invoiceUrl, "pdf").observe(this) { targetFile ->
            try {
                val path = "${cacheDir}/Download/Sisyphe/${orderCode}_sisyphe.pdf"
                val file = File(path)
                createFile(file, FileType.FILE)
                copy(targetFile, file)

                block(file)
            } catch (e: Exception) {
                block(null)
            }
        }
    }

    /**
     * 加载并缓存到本地
     */
    private fun downloadData(invoiceUrl: String) {
        mFileOperatorViewModel.downloadFile(invoiceUrl, "pdf").observe(this) { targetFile ->
            try {
                val path = "${Environment.getExternalStorageDirectory()}/Download/Sisyphe/${orderCode}_sisyphe.pdf"
                val file = File(path)
                createFile(file, FileType.FILE)
                copy(targetFile, file)
                Toast.makeText(baseContext.applicationContext, "保存成功。文件保存目录/Download/Sisyphe", Toast.LENGTH_LONG).show()
            } catch (e: Exception) {
                toast("保存失败")
                e.printStackTrace()
            }
        }
    }
}