package com.sisyphe.market.glue

import android.content.Context
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.IOneKeyAddCartDialogGlue
import com.sisyphe.market.dialog.OneKeyAddCartDialog
import com.sisyphe.toolkit.Glue

@Route(path = Glue.oneKeyAddCartDialog)
class OneKeyAddCartDialogGlueImpl : IOneKeyAddCartDialogGlue {

    private var context: Context? = null

    override fun init(context: Context?) {
        this.context = context
    }

    override fun open(fm: FragmentManager, productSpuCodeList: ArrayList<String>, comeFromType: IOneKeyAddCartDialogGlue.ComeFromType) {
        OneKeyAddCartDialog(productSpuCodeList = productSpuCodeList, comeFromType).open(fm)
    }

}