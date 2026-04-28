package com.sisyphe.user.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.ActivityConfigResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.poseidon.Poseidon
import com.sisyphe.mobile.databinding.LibUserFragmentBodyMedalViewBinding

class UserHomeBodyMedalView(context: Context) : ConstraintLayout(context) {


    private val binding = LibUserFragmentBodyMedalViewBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }


    private fun initView() {
        binding.root.setRepeatClickListener {
            //进入我的勋章
            ARouter.getInstance().build(Router.ActivityScope.userMedalAct).navigation()
        }
        val activityConfig = Poseidon.getObject(CommonConstant.SpKey.ACTIVITY_CONFIG_ENTRANCE, ActivityConfigResponse.ActivityConfigEntity::class.java)
        activityConfig?.let {
            binding.libUserFragmentBodyMedalDes.text = it.operationCopywriting
        }
    }
}