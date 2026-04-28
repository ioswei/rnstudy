package com.sisyphe.user.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.im.SisypheRobotUtil
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.databinding.LibUserFragmentBodyServiceTabViewBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 用户中心-联系客服、收货地址管理按钮控件
 */
@AndroidEntryPoint
class UserHomeBodyServiceTabView(context: Context) : ConstraintLayout(context) {

    private var binding: LibUserFragmentBodyServiceTabViewBinding? = null

    init {
        binding = LibUserFragmentBodyServiceTabViewBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        binding?.libUserFragmentBodyCustomer?.setRepeatClickListener {
            if (authorization()) {
                jumpCustomer()
            }
        }
        binding?.libUserFragmentBodyAddress?.setRepeatClickListener {
            if (authorization()) {
                jumpAddressManager()
            }
        }
    }

    /**
     * 检查授权
     */
    fun authorization(): Boolean {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        return if (token.isEmpty()) {
            context?.let { LoginJumpUtils.oneKeyLogin(it) }
            false
        } else {
            true
        }
    }

    /**
     * 跳转我的客服
     * */
    private fun jumpCustomer() {
        context?.let {
            SisypheRobotUtil().initSisypheRobot(it, SisypheRobotUtil.ENTER_PERSONAL, "")
        }
    }

    /**
     * 收货地址
     */
    private fun jumpAddressManager() {
        ARouter.getInstance().build(Router.ActivityScope.addressManagerAct)
            .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, true)
            .navigation()
    }

}