package com.sisyphe.framework.dialog

import androidx.fragment.app.FragmentManager

/**
 * 获取权限前的提示
 */
object PermissionDescriptionDialogHelper {

    private var permissionDescriptionDialog: PermissionDescriptionDialog? = null

    /*使用示例页面MainActivity.kt、ChatFunctionAdapter.kt、PhotoManager.java、GalleryPreviewActivity.kt、SobotBaseFragment.java*/

    /**
     * 获取权限提示用户
     *
     * @param fragmentManager
     * @param clickBlock
     */
    fun showPermissionDescription(
        fragmentManager: FragmentManager?,
        permissionType: Int? = null,
        title: String = "",
        content: String = "",
        clickBlock: (type: Int) -> Unit = {}
    ) {
        permissionDescriptionDialog = PermissionDescriptionDialog(
            permissionType = permissionType,
            title = title,
            content = content,
            clickBlock = clickBlock
        )
        fragmentManager?.let { permissionDescriptionDialog?.show(it, "PermissionDescriptionDialog") }
    }
}