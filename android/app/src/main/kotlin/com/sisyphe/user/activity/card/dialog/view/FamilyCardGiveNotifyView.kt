package com.sisyphe.user.activity.card.dialog.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.pocket.doraemon.screenWidth
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibUserDialogBottomSheetFamilyCardGiveNotifyBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 赠送亲情卡无卡-点击返回卡包页
 */
@AndroidEntryPoint
class FamilyCardGiveNotifyView(context: Context) : ConstraintLayout(context) {
    private lateinit var mBlock: () -> Unit

    var binding = LibUserDialogBottomSheetFamilyCardGiveNotifyBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        binding.libUserDialogBottomSheetFamilyCardGiveNotifyCardBindContainer.setRepeatClickListener {
            //去绑定阅读卡
            mBlock.invoke()
        }
    }

    fun setBlock(block: () -> Unit) {
        mBlock = block
    }

}