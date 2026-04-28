package com.sisyphe.user.activity

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.alibaba.android.arouter.facade.annotation.Route
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.BitmapTools
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.event.DialogToastEvent
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.toolkit.*
import com.sisyphe.mobile.databinding.LibUserActivityPersonalMaterialDownloadBinding
import com.sisyphe.user.util.short
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
@Route(path = Router.ActivityScope.personalMaterialDownload, name = "个人信息下载")
class PersonalMaterialDownloadActivity : AppCompatActivity() {

    private lateinit var binding: LibUserActivityPersonalMaterialDownloadBinding

    @Inject
    lateinit var userViewModel: UserViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityPersonalMaterialDownloadBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            statusBarColor(Color.WHITE)
        }

        EventBus.getDefault().register(this)

        binding.libUserActivityPersonalMaterialDownloadNavBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        val nickname = Cache.userInfo?.nickName
        if (null != nickname && "null" != nickname.lowercase()) {
            binding.libUserActivityPersonalMaterialDownloadRenderViewNickName.text = String.format("%s", nickname)
        }

        binding.libUserActivityPersonalMaterialDownloadRenderViewGender.text = String.format("%s", Cache.userInfo?.gender?.alias)

        val avatar = Cache.userInfo?.avatarUrl
        if (null != avatar && "null" != avatar.lowercase()) {
            binding.libUserActivityPersonalMaterialDownloadRenderViewAvatar.text = String.format("%s", avatar)
        }

        binding.libUserActivityPersonalMaterialDownloadRenderViewDevice.text = String.format("%s", deviceBrand())
        binding.libUserActivityPersonalMaterialDownloadRenderViewOsVersion.text = String.format("%s", osVersion())
        binding.libUserActivityPersonalMaterialDownloadRenderViewAppVersion.text = String.format("%s", versionName(inBuildVersion = true))

        val checkPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
            if (it) {
                val bitmap = view2Bitmap(binding.libUserActivityPersonalMaterialDownloadRenderView)

                BitmapTools.savePhotoAlbum(this, bitmap) { isSaveSuccess ->
                    if (isSaveSuccess) {
                        EventBus.getDefault().post(DialogToastEvent(2))
                    }
                }
            }
        }

        binding.libUserActivityPersonalMaterialDownloadDownloadButton.setRepeatClickListener {
            if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
                val bitmap = view2Bitmap(binding.libUserActivityPersonalMaterialDownloadRenderView)

                BitmapTools.savePhotoAlbum(this, bitmap) {
                    if (it) {
                        EventBus.getDefault().post(DialogToastEvent(2))
                    }
                }
            } else {
                if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    val bitmap = view2Bitmap(binding.libUserActivityPersonalMaterialDownloadRenderView)

                    BitmapTools.savePhotoAlbum(this, bitmap) {
                        if (it) {
                            EventBus.getDefault().post(DialogToastEvent(2))
                        }
                    }
                } else {
                    PermissionDescriptionDialogHelper.showPermissionDescription(
                        fragmentManager = supportFragmentManager,
                        permissionType = PermissionDescriptionDialog.PHOTO_TYPE,
                    ) { type ->
                        if (type == 1) {
                            checkPermission.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
                        }
                    }
                }
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is DialogToastEvent -> {
                if (event.source == 2) {
                    toast("个人信息图片已保存至相册")
                }
            }
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        userViewModel.getExtUserInfo().observe(this) {
            binding.libUserActivityPersonalMaterialDownloadRenderViewTheme.text = String.format("%s", it.response?.data?.backgroundImg)

            val slogan = it.response?.data?.displayMessage
            if (null != slogan && "" != slogan && "null" != slogan) {
                if ("null" != slogan.lowercase()) {
                    binding.libUserActivityPersonalMaterialDownloadRenderViewSlogan.text = String.format("%s", slogan)
                } else {
                    binding.libUserActivityPersonalMaterialDownloadRenderViewSlogan.text = String.format("%s", "这个人很懒，什么都没有介绍。")
                }
            } else {
                binding.libUserActivityPersonalMaterialDownloadRenderViewSlogan.text = String.format("%s", "这个人很懒，什么都没有介绍。")
            }

            val age = Cache.userInfo?.birthDate
            if (null != age) {
                binding.libUserActivityPersonalMaterialDownloadRenderViewAge.text =
                    String.format("%s", SimpleDateFormat("yyyy-MM-dd", Locale.CHINA).format(age).short())
//                binding.libUserActivityPersonalMaterialDownloadRenderViewAgeTitle.visibility = View.VISIBLE
//                binding.libUserActivityPersonalMaterialDownloadRenderViewAge.visibility = View.VISIBLE
            } else {
                binding.libUserActivityPersonalMaterialDownloadRenderViewAge.text =
                    String.format("%s", "未知")
//                binding.libUserActivityPersonalMaterialDownloadRenderViewAgeTitle.visibility = View.GONE
//                binding.libUserActivityPersonalMaterialDownloadRenderViewAge.visibility = View.GONE
            }

            val city = Cache.userInfo?.cityName
            if (true == city?.isNotEmpty() && "null" != city.lowercase()) {
                binding.libUserActivityPersonalMaterialDownloadRenderViewCity.text = String.format("%s", city)
//                binding.libUserActivityPersonalMaterialDownloadRenderViewCityTitle.visibility = View.VISIBLE
//                binding.libUserActivityPersonalMaterialDownloadRenderViewCity.visibility = View.VISIBLE
            } else {
                binding.libUserActivityPersonalMaterialDownloadRenderViewCity.text = String.format("%s", "未知")
//                binding.libUserActivityPersonalMaterialDownloadRenderViewCityTitle.visibility = View.GONE
//                binding.libUserActivityPersonalMaterialDownloadRenderViewCity.visibility = View.GONE
            }

        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }
}