package com.sisyphe.user.activity.card.dialog.view

import android.content.Context
import android.text.method.HideReturnsTransformationMethod
import android.text.method.PasswordTransformationMethod
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.addTextChangedListener
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogBottomSheetFamilyCardGiveFramePasswordBinding
import dagger.hilt.android.AndroidEntryPoint
import okhttp3.internal.notify

/**
 * 赠送亲情卡-亲情卡验证支付密码
 */
@AndroidEntryPoint
class FamilyCardGiveFramePasswordView(context: Context, val block: (String) -> Unit) : ConstraintLayout(context) {

    var binding = LibUserDialogBottomSheetFamilyCardGiveFramePasswordBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()
    }

    private fun initView() {

        binding.libUserDialogBottomSheetFamilyCardGiveFramePassword.addTextChangedListener {
            if ((it?.length ?: 0) > 0) {
                binding.libUserDialogBottomSheetFamilyCardGiveFramePasswordCheck.visibility = VISIBLE

                binding.libUserDialogBottomSheetFamilyCardGiveFramePasswordCommit.apply {
                    isEnabled = true
                    setBackgroundResource(R.drawable.lib_framework_shape_green_radius_4_commit)
                }
            } else {
                binding.libUserDialogBottomSheetFamilyCardGiveFramePasswordCheck.visibility = INVISIBLE

                binding.libUserDialogBottomSheetFamilyCardGiveFramePasswordCommit.apply {
                    isEnabled = true
                    setBackgroundResource(R.drawable.lib_framework_shape_gray_radius_4_commit)
                }
            }
        }

        binding.libUserDialogBottomSheetFamilyCardGiveFramePasswordCheck.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                binding.libUserDialogBottomSheetFamilyCardGiveFramePassword.transformationMethod = HideReturnsTransformationMethod.getInstance()
            } else {
                binding.libUserDialogBottomSheetFamilyCardGiveFramePassword.transformationMethod = PasswordTransformationMethod.getInstance()
            }
        }

        binding.libUserDialogBottomSheetFamilyCardGiveFramePasswordCommit.setRepeatClickListener {
            block.invoke(binding.libUserDialogBottomSheetFamilyCardGiveFramePassword.text.toString())
        }
    }

    fun setCommitNotify(isShow: Boolean, msg: String) {
        binding.libUserDialogBottomSheetFamilyCardGiveFramePasswordNotify.apply {
            visibility = if (isShow) {
                VISIBLE
            } else {
                GONE
            }
            text = msg
        }
    }

    /**
     * 充值输入的密码
     */
    fun resetData() {
        binding.libUserDialogBottomSheetFamilyCardGiveFramePassword.setText("")
        binding.libUserDialogBottomSheetFamilyCardGiveFramePasswordNotify.apply {
            text = ""
            visibility = GONE
        }
    }


}