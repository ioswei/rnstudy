package com.sisyphe.mirror.glue

import android.content.Context
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.mirror.dialog.SelectStoreFrameDialog
import com.sisyphe.mirror.dialog.StoreSelectBookDialog
import com.sisyphe.toolkit.Glue

/**
 * 其它模块镜像店dialog
 */
@Route(path = Glue.mirrorDialogGlue)
class MirrorDialogGlueImpl: IMirrorDialogGlue {

    private var context: Context? = null

    override fun init(context: Context?) {
        this.context = context
    }

    override fun glue(
        dialogType: IMirrorDialogGlue.DialogType,
        fm: FragmentManager,
        configBean: IMirrorDialogGlue.ConfigBean?,
        blockBean: IMirrorDialogGlue.BlockBean?,
    ) {
        when (dialogType) {
            IMirrorDialogGlue.DialogType.SELECT_STORE -> {
                showSelectStoreDialog(fm, configBean, blockBean)
            }
            IMirrorDialogGlue.DialogType.STORE_SELECT_BOOK -> {
                showStoreSelectBookDialog(fm, configBean, blockBean)
            }
        }
    }

    /**
     * 显示搜索店铺dialog
     */
    private fun showSelectStoreDialog(fm: FragmentManager, configBean: IMirrorDialogGlue.ConfigBean?, blockBean: IMirrorDialogGlue.BlockBean?) {
        SelectStoreFrameDialog(configBean, blockBean).open(fm)
    }

    /**
     * 显示门店找书dialog
     */
    private fun showStoreSelectBookDialog(fm: FragmentManager, configBean: IMirrorDialogGlue.ConfigBean?, blockBean: IMirrorDialogGlue.BlockBean?) {
        configBean?.storeInfoEntity?.let { StoreSelectBookDialog(it, configBean, blockBean).open(fm) }
    }

}