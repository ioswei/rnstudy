package com.sisyphe.user.glue

import android.content.Context
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.framework.IMarketDialogGlue
import com.sisyphe.gaea.pojo.user.response.UserMedalResponse
import com.sisyphe.toolkit.Glue
import com.sisyphe.user.dialog.MedalDetailDialog

@Route(path = Glue.medalDetailDialogGlue)
class MarketDialogGlue : IMarketDialogGlue {

    private var context: Context? = null

    override fun init(context: Context?) {
        this.context = context
    }

    override fun glue(
        medalEntity: UserMedalResponse.UserMedalBean.UserMedalEntity,
        fm: FragmentManager,
        block: (() -> Unit)?
    ) {
        MedalDetailDialog(medalEntity) {
            block?.invoke()
        }.show(fm, "MedalDetailDialog")
    }
}