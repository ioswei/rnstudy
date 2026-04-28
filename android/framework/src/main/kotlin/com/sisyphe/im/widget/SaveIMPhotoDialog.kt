package com.sisyphe.im.widget

import android.content.DialogInterface
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.fragment.app.FragmentManager
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.SimpleTarget
import com.bumptech.glide.request.transition.Transition
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogSaveImageBinding
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.event.PermissionsResultEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.manager.PhotoManager
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.toolkit.toast
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.text.SimpleDateFormat
import java.util.Locale

/**
 *Created by chm
 *on 2021/4/1
 */
class SaveIMPhotoDialog(private val imageUrl: String) : BottomSheetDialogFragment() {

    private lateinit var saveViewBinding: LibFrameworkDialogSaveImageBinding

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        saveViewBinding = LibFrameworkDialogSaveImageBinding.inflate(inflater, container, false)
        return saveViewBinding.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        EventBus.getDefault().register(this)
        initListener()
    }

    private fun initListener() {
        saveViewBinding.libFrameworkDialogImageSaveCommit.setRepeatClickListener {
            requestStorePermission()
        }

        saveViewBinding.libFrameworkDialogImageSaveCancel.setRepeatClickListener {
            dismiss()
        }
    }

    private fun requestStorePermission() {
        //检测是否有写的权限
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            saveImage()
        } else {
            val permission = context?.let {
                ActivityCompat.checkSelfPermission(it, "android.permission.WRITE_EXTERNAL_STORAGE")
            }
            if (permission != PackageManager.PERMISSION_GRANTED) {
                // 没有写的权限，去申请写的权限，会弹出对话框
                val permissions = arrayOf("android.permission.WRITE_EXTERNAL_STORAGE")
                context?.let {
                    PermissionDescriptionDialogHelper.showPermissionDescription(
                        fragmentManager = this.childFragmentManager,
                        permissionType = PermissionDescriptionDialog.PHOTO_TYPE,
                    ) { type ->
                        if (type == 1) {
                            ActivityCompat.requestPermissions(it as AppCompatActivity, permissions, PermissionsResultEvent.WRITE_EXTERNAL_STORAGE)
                        }
                    }
                }
            } else {
                saveImage()
            }
        }
    }


    /**
     * 保存图片
     */
    private fun saveImage() {
        if (imageUrl.isEmpty()) {
            context?.toast("图片不存在,无法保存")
            dismiss()
        }
        val sdf = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.CHINA)
        requireContext().loadSrcImage(
            url = imageUrl,
            onResourceReady = { bitmap ->
                PhotoManager.saveBmp2Gallery(context, bitmap, "Sisyphe_" + sdf.format(System.currentTimeMillis()))
                dismiss()
            }
        )
    }


    fun open(fragmentManager: FragmentManager) {
        show(fragmentManager, SisypheFragmentDialog::class.java.simpleName)
    }

    override fun getTheme(): Int {
        return R.style.lib_framework_custom_dialog_new
    }

    override fun onDismiss(dialog: DialogInterface) {
        EventBus.getDefault().unregister(this)
        super.onDismiss(dialog)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: PermissionsResultEvent) {
        if (event.requestCode != PermissionsResultEvent.WRITE_EXTERNAL_STORAGE) {
            return
        }
        if (event.grantResults.isNotEmpty() && event.grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            saveImage()
        } else {
            Toast.makeText(context?.applicationContext, "权限不足，请打开存储权限", Toast.LENGTH_SHORT).show()
        }
    }


}