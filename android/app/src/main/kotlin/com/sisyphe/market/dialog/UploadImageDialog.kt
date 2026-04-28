package com.sisyphe.market.dialog


import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentManager
import com.google.gson.Gson
import com.luck.picture.lib.entity.LocalMedia
import com.sisyphe.framework.dialog.BasisLoadingDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.im.utils.camera
import com.sisyphe.im.utils.gallery
import com.sisyphe.mobile.databinding.LibMarketDialogUpdateImageBinding
import com.sisyphe.toolkit.CommonConstant
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.FileNotFoundException
import javax.inject.Inject

/**
 * 针对h5实现的上传图片且回调
 */
@AndroidEntryPoint
class UploadImageDialog(
    private val backBlock: ((String) -> Unit)? = null,
    private var maxInt: Int = 1,
) : BaseDialogFragment() {

    private var mBinding: LibMarketDialogUpdateImageBinding? = null

    @Inject
    lateinit var fileOperatorViewModel: FileOperatorViewModel

    companion object {
        private val TAG = UploadImageDialog::class.simpleName
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        mBinding = LibMarketDialogUpdateImageBinding.inflate(inflater, container, false)
        initView()
        return mBinding?.root!!
    }

    private fun initView() {
        //相册
        mBinding?.rlAlbum?.setOnClickListener {
            openAlbum()
        }

        //相机
        mBinding?.rlPicture?.setOnClickListener {
            requestPermission()
        }

        mBinding?.rlCancel?.setOnClickListener {
            mUploadList.clear()
            updateFileDone(401)
            dismiss()
        }
    }

    /**
     * 打开相册功能
     */
    private fun openAlbum() {
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_MEDIA_IMAGES)) {
                gallery(activity = requireActivity(), maxSelectNum = maxInt.toUInt()) {
                    uploadFile(it)
                }
            } else {
                PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = fragmentManager, permissionType = PermissionDescriptionDialog.PHOTO_TYPE) { type ->
                    if (type == 1) {
                        ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.READ_MEDIA_IMAGES), 1000)
                        dismiss()
                    } else {
                        denyPermission()
                    }
                }
            }
        } else {
            if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)) {
                gallery(activity = requireActivity(), maxSelectNum = maxInt.toUInt()) {
                    uploadFile(it)
                }
            } else {
                PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = fragmentManager, permissionType = PermissionDescriptionDialog.PHOTO_TYPE) { type ->
                    if (type == 1) {
                        ActivityCompat.requestPermissions(requireActivity(), arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE), 2000)
                        dismiss()
                    } else {
                        denyPermission()
                    }
                }
            }
        }
    }

    /**
     * 请求读取相机、存储权限
     */
    private fun requestPermission() {
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            openCamera()
        } else {
            //有权限的时候
            if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.CAMERA)
                && PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)
            ) {
                openCamera()
            } else {
                //缺少权限
                getCameraPermission()
            }
        }
    }


    /**
     * 同时申请相机权限以及存储权限
     */
    private fun getCameraPermission() {
        PermissionDescriptionDialogHelper.showPermissionDescription(
            fragmentManager = fragmentManager,
            permissionType = if (PackageManager.PERMISSION_GRANTED != ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.CAMERA)
                && PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)
            ) {
                /*没有相机权限*/
                PermissionDescriptionDialog.CAMERA_TYPE
            } else if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.CAMERA)
                && PackageManager.PERMISSION_GRANTED != ActivityCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)
            ) {
                /*没有存储权限*/
                PermissionDescriptionDialog.PHOTO_TYPE
            } else {
                /*没有相机和存储权限*/
                PermissionDescriptionDialog.CUSTOM_TYPE
            },
            title = "“西西弗”想访问您的相机和系统存储权限",
            content = "扫码查书、OCR识别、拍照、客服反馈等需要访问相机"
        ) { type ->
            if (type == 1) {
                requestPermissions(
                    arrayOf(Manifest.permission.CAMERA),
                    CommonConstant.Permission.PERMISSION_REQUEST_CODE_CAMERA
                )
            } else {
                onRequestPermissionsResult(
                    CommonConstant.Permission.PERMISSION_REQUEST_CODE_CAMERA,
                    arrayOf(Manifest.permission.CAMERA),
                    IntArray(1).apply {
                        set(0, -1)
                    },
                )
            }
        }

    }


    /**
     * 打开相机
     */
    private fun openCamera() {
        camera(activity = requireActivity()) {
            uploadFile(it)
        }
    }

    /**
     * 上传文件
     */
    private fun uploadFile(selectList: ArrayList<LocalMedia>) {
        BasisLoadingDialog.show(requireContext())
        mUploadList.clear()
        if (selectList.size > 0) {
            try {
                updateFile(0, selectList)
            } catch (e: FileNotFoundException) {
                e.printStackTrace()
            }
        }
    }


    private var mUploadList = mutableListOf<String>()

    /**
     * 单个文件上传
     */
    private fun updateFile(count: Int, selectList: ArrayList<LocalMedia>) {
        val path = selectList[count].realPath
        if (path.isNotEmpty()) {
            val file = File(path)
            fileOperatorViewModel.uploadFile(file).observe(this) {
                val response = it.response
                val uploadPath = response?.data?.url ?: ""
                if (uploadPath.isEmpty()) {
                    Toast.makeText(requireContext(), it.errorResponse?.errorMessage, Toast.LENGTH_SHORT).show()
                }
                mUploadList.add(uploadPath)
                uploadNextFile(count, selectList)
            }
        } else {
            mUploadList.add("")
            uploadNextFile(count, selectList)
        }

    }


    private fun uploadNextFile(count: Int, selectList: ArrayList<LocalMedia>) {
        val nextCount = count + 1
        if (nextCount < selectList.size) {
            //上传下一个
            updateFile(nextCount, selectList)
        } else {
            //上传完成
            updateFileDone(200)
        }
    }


    /**
     * 全部数据上传完成，装载数据
     * 格式为 {data: ['img1.png', 'img2.png'],code: 200}
     * 主要用于和h5交互
     */
    private fun updateFileDone(code: Int) {
        BasisLoadingDialog.dismiss()
        val upLoadData = UpLoadData(code, mUploadList)
        val gson = Gson()
        val json = gson.toJson(upLoadData)
        val data = json.toString()
        backBlock?.invoke(data)
        dismiss()
    }


    fun open(fm: FragmentManager) {
        show(fm, TAG)
    }


    override fun getGravity(): Int {
        return Gravity.BOTTOM
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun getCancelable(): Boolean {
        return false
    }


    @Deprecated("Deprecated in Java")
    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            CommonConstant.Permission.PERMISSION_REQUEST_CODE_CAMERA -> {
                if (PackageManager.PERMISSION_GRANTED == grantResults[0] && Manifest.permission.CAMERA == permissions[0]) {
                    getPermissionsToCamera()
                } else {
                    denyPermission()
                }
            }

            CommonConstant.Permission.PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE -> {
                if ((grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED)) {
                    // 权限请求被用户批准，执行操作
                    openCamera()
                } else {
                    // 权限请求被用户拒绝，展示适当的反馈
                    denyPermission()
                }

            }

            1000, 2000 -> {
                if (PackageManager.PERMISSION_GRANTED == grantResults[0]) {
                    gallery(activity = requireActivity(), maxSelectNum = maxInt.toUInt()) {
                        uploadFile(it)
                    }
                } else {
                    denyPermission()
                }
            }
        }
    }


    /**
     * 拒绝权限操作
     */
    private fun denyPermission() {
        mUploadList.clear()
        updateFileDone(401)
        dismiss()
    }


    /**
     * 相机之后权限判断
     */
    private fun getPermissionsToCamera() {
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            openCamera()
        } else {
            if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_EXTERNAL_STORAGE)) {
                openCamera()
            } else {
                PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = fragmentManager, permissionType = PermissionDescriptionDialog.PHOTO_TYPE) { type ->
                    if (type == 1) {
                        //同意后去申请存储权限
                        getStorePermissions()
                    } else {
                        denyPermission()
                    }
                }
            }
        }
    }


    private fun getStorePermissions() {
        requestPermissions(
            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE),
            CommonConstant.Permission.PERMISSIONS_REQUEST_READ_EXTERNAL_STORAGE
        )
    }


    /**
     * js端约定的实体
     */
    data class UpLoadData(var code: Int = 200, var data: List<String>)


    override fun onDestroy() {
        super.onDestroy()
        mBinding = null
    }

}