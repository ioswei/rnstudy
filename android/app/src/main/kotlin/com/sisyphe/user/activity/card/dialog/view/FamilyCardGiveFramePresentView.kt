package com.sisyphe.user.activity.card.dialog.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogBottomSheetFamilyCardGiveFramePresentBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 赠送亲情卡-亲情卡选卡
 */
@AndroidEntryPoint
class FamilyCardGiveFramePresentView(context: Context, val block: () -> Unit) : ConstraintLayout(context) {
    private var isEnable: Boolean = false

    var binding = LibUserDialogBottomSheetFamilyCardGiveFramePresentBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        initView()
    }

    private fun initView() {
        /*
        if (isEnable) {
            binding.libUserDialogBottomSheetFamilyCardGiveFramePresent.isEnabled = true
            binding.libUserDialogBottomSheetFamilyCardGiveFramePresent.setBackgroundResource(R.drawable.lib_framework_shape_green_radius_4_commit)
        } else {
            binding.libUserDialogBottomSheetFamilyCardGiveFramePresent.isEnabled = false
            binding.libUserDialogBottomSheetFamilyCardGiveFramePresent.setBackgroundResource(R.drawable.lib_framework_shape_gray_radius_4_commit)
        }
         */

        binding.libUserDialogBottomSheetFamilyCardGiveFramePresent.setRepeatClickListener {
            block.invoke()
        }
    }

    fun setEnable(isEnable: Boolean) {
        this.isEnable = isEnable

        if (isEnable) {
            binding.libUserDialogBottomSheetFamilyCardGiveFramePresent.isEnabled = true
            binding.libUserDialogBottomSheetFamilyCardGiveFramePresent.setBackgroundResource(R.drawable.lib_framework_shape_green_radius_4_commit)
        } else {
            binding.libUserDialogBottomSheetFamilyCardGiveFramePresent.isEnabled = false
            binding.libUserDialogBottomSheetFamilyCardGiveFramePresent.setBackgroundResource(R.drawable.lib_framework_shape_gray_radius_4_commit)
        }
    }


}