package com.sisyphe.read.activities.dialog

import android.content.Context
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.IBufferingInvoke
import com.sisyphe.toolkit.Glue

@Route(path = Glue.bufferingDialogGlue)
class BufferingInvokeImpl : IBufferingInvoke {

    override fun init(context: Context?) {

    }

    override fun open(fragmentManager: FragmentManager) {
        BufferingDialog.open(fragmentManager)
    }

    override fun close() {
        BufferingDialog.close()
    }

}