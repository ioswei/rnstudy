package com.sisyphe.culture.activity

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.app.ActivityCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.lego.component.LegoActionBar
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.mobile.R
import com.sisyphe.culture.activity.viewModel.LocalCultureViewModel
import com.sisyphe.framework.bean.PreviewEntity
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.centerToast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 文化活动回顾照片预览
 */
@Route(path = Router.ActivityScope.culturePreviewGalleryPreviewForCompose, name = "文化活动回顾照片预览")
@AndroidEntryPoint
class CultureGalleryPreviewActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.INDEX)
    @JvmField
    var previewPhotoIndex: Int = 0

    @Autowired(name = CommonConstant.BundleKey.IMG_LIST)
    lateinit var previewEntityList: ArrayList<PreviewEntity>

    private val cultureViewModel: LocalCultureViewModel by viewModels()

    @Inject
    lateinit var fileOperatorViewModel: FileOperatorViewModel

    private var permissionSettingDialog: PermissionSettingDialog? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        systemBarAppearance {
            statusBarIconAppearance(SystemBarIconAppearance.WHITE)
            statusBarColor(android.graphics.Color.BLACK)
            navigationBarColor(android.graphics.Color.BLACK)
        }

        val launcher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { isGranted ->
            permissionSettingDialog?.close()
            if (isGranted) {
                cultureViewModel.downloadPicture(activity = this, fileOperatorViewModel = fileOperatorViewModel) {
                    if (it) {
                        centerToast("已保存到系统相册")
                    } else {
                        centerToast("保存到系统相册失败")
                    }
                }
            } else {
                centerToast(message = "图片保存失败，请在设置->应用->权限中打开存储空间权限", duration = Toast.LENGTH_LONG)
            }
        }

        setContent {
            MaterialTheme {
                Surface {
                    Scaffold(
                        containerColor = Color.Black,
                        topBar = { TopBar(cultureViewModel = cultureViewModel, launcher = launcher) }
                    ) {
                        MainBody(
                            modifier = Modifier
                                .padding(it)
                                .fillMaxSize(),
                            cultureViewModel = cultureViewModel
                        )
                    }
                }
            }
        }

        cultureViewModel.update(previewEntityList)
        cultureViewModel.updatePreviewPhotoIndex(previewPhotoIndex)
    }

    @Composable
    private fun TopBar(cultureViewModel: LocalCultureViewModel = viewModel(), launcher: ActivityResultLauncher<String>) {
        val previewPhotoList by cultureViewModel.previewPhotoList.observeAsState(arrayListOf())
        val previewPhotoIndex by cultureViewModel.previewPhotoIndex
        LegoActionBar(
            title = "${previewPhotoIndex + 1}/${previewPhotoList.size}",
            titleColor = Color.White,
            navigationIconRes = R.drawable.lib_framework_ic_back_dark,
            navigationIconColor = Color.White,
            navigationClick = { onBackPressed() },
            backgroundColor = Color.Black
        ) {
            IconButton(
                onClick = {
                    checkPermission(launcher)
                }
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.lib_culture_ic_download),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.align(Alignment.CenterVertically),
                )
            }
        }
    }

    private fun checkPermission(launcher: ActivityResultLauncher<String>) {
        if (Build.VERSION_CODES.R > Build.VERSION.SDK_INT) {
            /* 低版本需要申请存储权限 */
            when (ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                PackageManager.PERMISSION_GRANTED -> {
                    /* 检测到有权限时直接存储 */
                    cultureViewModel.downloadPicture(activity = this, fileOperatorViewModel = fileOperatorViewModel) {
                        if (it) {
                            centerToast("已保存到系统相册")
                        } else {
                            centerToast("保存到系统相册失败")
                        }
                    }
                }

                PackageManager.PERMISSION_DENIED -> {
                    /* 判断是否向用户展示申请权限的理由 */
                    if (ActivityCompat.shouldShowRequestPermissionRationale(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                        /* 需要展示理由 */
                        if (null == permissionSettingDialog) {
                            permissionSettingDialog = PermissionSettingDialog()
                        }
                        permissionSettingDialog!!.open(supportFragmentManager)

                        launcher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    } else {
                        /*不需要展示理由，直接申请权限*/
                        launcher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                    }
                }
            }
        } else {
            /* 高版本不需要申请权限 */
            cultureViewModel.downloadPicture(activity = this, fileOperatorViewModel = fileOperatorViewModel) {
                if (it) {
                    centerToast("已保存到系统相册")
                } else {
                    centerToast("保存到系统相册失败")
                }
            }
        }
    }

    @Composable
    private fun MainBody(modifier: Modifier = Modifier, cultureViewModel: LocalCultureViewModel = viewModel()) {
        val previewPhotoList by cultureViewModel.previewPhotoList.observeAsState(arrayListOf())
        val previewPhotoIndex by cultureViewModel.previewPhotoIndex
        val previewPhotoDescriptionVisibility by cultureViewModel.previewPhotoDescriptionVisibility
        val alpha = remember { Animatable(1f) }
        val pagerState = rememberPagerState(initialPage = previewPhotoIndex) { previewPhotoList.size }

        var scale by remember { mutableFloatStateOf(1f) }
        var offset by remember { mutableStateOf(Offset.Zero) }

        Box(modifier = modifier) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            scale *= zoom
                            offset = if (1f < scale) {
                                Offset(offset.x + pan.x * zoom, offset.y + pan.y * zoom)
                            } else {
                                Offset.Zero
                            }
                        }
                    }
                    .graphicsLayer {
                        scaleX = maxOf(1f, minOf(scale, 3f))
                        scaleY = maxOf(1f, minOf(scale, 3f))
                        translationX = offset.x
                        translationY = offset.y
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        if (previewPhotoDescriptionVisibility) {
                            cultureViewModel.togglePreviewPhotoDescriptionVisibility(false)
                        } else {
                            cultureViewModel.togglePreviewPhotoDescriptionVisibility(true)
                        }
                    },
                beyondViewportPageCount = 2,
            ) { pager ->
                ImageContainer(previewEntity = previewPhotoList[pager])
            }

            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.currentPage }.collect { page ->
                    scale = 1f
                    offset = Offset.Zero
                    cultureViewModel.updatePreviewPhotoIndex(page)
                }
            }

            Text(
                text = previewPhotoList[previewPhotoIndex].tag,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
                    .align(Alignment.BottomCenter)
                    .alpha(alpha.value),
                fontSize = 14.sp,
                color = Color(0xCCFFFFFF)
            )

            LaunchedEffect(previewPhotoDescriptionVisibility) {
                snapshotFlow { previewPhotoDescriptionVisibility }
                    .collect { isVisibility ->
                        val targetAlpha = if (isVisibility) 1f else 0f
                        alpha.animateTo(targetValue = targetAlpha, animationSpec = tween(durationMillis = 800))
                    }
            }
        }
    }

    @Composable
    private fun ImageContainer(previewEntity: PreviewEntity) {
        AsyncImage(
            model = previewEntity.url,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 24.dp)
        )
    }
}