package com.sisyphe.framework

import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.facade.template.IProvider
import com.sisyphe.gaea.pojo.user.response.UserMedalResponse

interface IMarketDialogGlue : IProvider {

    fun glue(medalEntity: UserMedalResponse.UserMedalBean.UserMedalEntity, fm: FragmentManager, block: (() -> Unit)?)
}