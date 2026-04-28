package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.databinding.LibFrameworkRequestPermissionViewBinding

/**
 * 定位权限弹窗，为了华为审核
 */
class PermissionDialog @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {


    private var mBinding: LibFrameworkRequestPermissionViewBinding? = null

    init {
        mBinding = LibFrameworkRequestPermissionViewBinding.inflate(LayoutInflater.from(context), this, true)
    }


    fun setText(title: String, content: String) {
        mBinding?.libFrameworkRequestPermissionViewLocationTitle?.text = title
        mBinding?.libFrameworkRequestPermissionViewLocationContent?.text = content
    }

}
