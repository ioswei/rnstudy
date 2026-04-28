package com.sisyphe.user.activity.card.dialog.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibUserDialogBottomSheetFamilyCardGiveDescBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 赠送亲情卡介绍-一张图（该页和亲情卡飘红一样，只出现一次）
 */
@AndroidEntryPoint
class FamilyCardGiveDescView(context: Context, val block: () -> Unit) : ConstraintLayout(context) {
    var binding = LibUserDialogBottomSheetFamilyCardGiveDescBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        // 亲情卡介绍图处理
        binding.libUserDialogBottomSheetFamilyCardGiveDesc.setRepeatClickListener {
            block.invoke()
        }
    }

}