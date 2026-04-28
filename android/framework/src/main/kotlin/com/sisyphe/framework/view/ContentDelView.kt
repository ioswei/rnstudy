package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.databinding.LibFrameworkViewContentDelBinding
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx

/**
 * 内容被删除样式
 */
class ContentDelView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibFrameworkViewContentDelBinding.inflate(LayoutInflater.from(context), this, true)

    fun bindData(content: String) {
        binding.libFrameworkViewContentDelContent.text = content
    }

    /**
     * 设置封面图宽高
     */
    fun setCoverWH(width: Int, height: Int) {
        binding.libFrameworkViewContentDelCover.apply {
            val mLayoutParams = layoutParams
            mLayoutParams.width = width.roundPx()
            mLayoutParams.height = height.roundPx()
            layoutParams = mLayoutParams
        }
    }

}