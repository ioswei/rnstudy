package com.sisyphe.framework.view

import android.content.Context
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.databinding.LibFrameworkWaitDialogViewBinding

class WaitDialogView(context: Context) : ConstraintLayout(context) {

    private var mBinding: LibFrameworkWaitDialogViewBinding? = null

    init {
        mBinding = LibFrameworkWaitDialogViewBinding.inflate(LayoutInflater.from(context), this, true)
    }
}