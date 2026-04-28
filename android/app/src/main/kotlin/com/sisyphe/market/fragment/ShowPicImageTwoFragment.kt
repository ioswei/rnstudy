package com.sisyphe.market.fragment

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.image.loadImage
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.view.BottomSheetSaveImage
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketFragmentShowPicImageTwoBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.FragmentScope.showPicImageTwoFragment, name = "展示图片-图片")
@AndroidEntryPoint
class ShowPicImageTwoFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    lateinit var mediaEntity: BannerMediaEntity

    /**
     * 0显示常规图片 1显示正方形图片
     */
    @Autowired(name = CommonConstant.BundleKey.PIC_DISPLAY_MODE)
    @JvmField
    var picDisplayMode: Int = 0

    private var binding: LibMarketFragmentShowPicImageTwoBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketFragmentShowPicImageTwoBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        binding?.libMarketTvBack?.setRepeatClickListener { activity?.onBackPressed() }
        binding?.libMarketIvContent?.setRepeatClickListener { activity?.onBackPressed() }
        if (picDisplayMode == 0) {
            binding?.libMarketIvContent?.loadSrcImage(
                url = mediaEntity.mediaUrl ?: "",
                placeResource = R.mipmap.lib_framework_pld_banner_square,
                errorResource = R.mipmap.lib_framework_pld_banner_square,
            )
        } else {
            binding?.libMarketIvContent?.loadImage(
                url = mediaEntity.mediaUrl ?: "",
                placeResource = R.mipmap.lib_framework_pld_banner_square,
                errorResource = R.mipmap.lib_framework_pld_banner_square,
                isCropSquareTran = true
            )
        }
        // 文创封面长按保存
        binding?.libMarketIvContent?.setOnLongClickListener {
            if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
                saveFile()
            } else {
                if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                    requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1000)
                } else {
                    PermissionDescriptionDialogHelper.showPermissionDescription(
                        fragmentManager = this.childFragmentManager,
                        permissionType = PermissionDescriptionDialog.PHOTO_TYPE,
                    ) { type ->
                        if (type == 1) {
                            requestPermissions(arrayOf(Manifest.permission.WRITE_EXTERNAL_STORAGE), 1000)
                        } else {
                            onRequestPermissionsResult(
                                1000,
                                arrayOf(""),
                                IntArray(1).apply {
                                    set(0, -1)
                                },
                            )
                        }
                    }
                }
            }
            true
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (Manifest.permission.WRITE_EXTERNAL_STORAGE == permissions[0] && PackageManager.PERMISSION_GRANTED == grantResults[0]) {
            if (1000 == requestCode) {
                saveFile()
            }
        }
    }

    private fun saveFile() {
        mediaEntity.mediaUrl?.let { url -> BottomSheetSaveImage.saveImageShow(requireContext(), url, this.parentFragmentManager) }
    }
}