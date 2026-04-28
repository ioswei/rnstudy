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
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.image.loadImage
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.view.BottomSheetSaveImage
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketFragmentShowPicImageBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

@Route(path = Router.FragmentScope.showPicImageFragment, name = "展示图片-图片")
class ShowPicImageFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    lateinit var mediaEntity: BannerMediaEntity

    /**
     * 0显示常规图片 1显示正方形图片
     */
    @Autowired(name = CommonConstant.BundleKey.PIC_DISPLAY_MODE)
    @JvmField
    var picDisplayMode: Int = 0

    /**
     * 是否图书
     */
    @Autowired(name = CommonConstant.BundleKey.IS_BOOK)
    @JvmField
    var isBook: Boolean = false

    private var binding: LibMarketFragmentShowPicImageBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketFragmentShowPicImageBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        if (picDisplayMode == 0) {
            val drawableResource = if (isBook) {
                R.mipmap.lib_framework_pld_book_corner
            } else {
                R.mipmap.lib_framework_pld_banner_square
            }
            binding?.libMarketIvContent?.loadSrcImage(
                url = mediaEntity.mediaUrl ?: "",
                placeResource = drawableResource,
                errorResource = drawableResource
            )
        } else {
            val drawable = if (isBook) {
                R.mipmap.lib_framework_pld_book_corner
            } else {
                R.mipmap.lib_framework_pld_banner_square
            }

            binding?.libMarketIvContent?.loadImage(
                url = mediaEntity.mediaUrl ?: "",
                placeResource = drawable,
                errorResource = drawable,
                isCropSquareTran = true
            )
        }

        // 图书封面长按保存
        binding?.libMarketIvContent?.setOnLongClickListener {
            if (Build.VERSION_CODES.R <= Build.VERSION.SDK_INT) {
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