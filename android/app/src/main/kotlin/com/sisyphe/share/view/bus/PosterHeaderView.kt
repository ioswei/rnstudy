package com.sisyphe.share.view.bus

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibShareLayoutPosterHeaderBinding

/**
 * 海报页眉
 */
class PosterHeaderView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibShareLayoutPosterHeaderBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        binding.root.setBackgroundResource(R.drawable.lib_share_ic_top_corner_white)

        setTitle()
    }

    fun setTitle(title: String = "") {
        binding.libShareLayoutPosterHeaderTitleView.text = String.format("%s", title)
    }

    fun setTheme(theme: Theme = Theme.WHITE) {
        when (theme) {
            Theme.WHITE -> {
                binding.root.setBackgroundResource(R.drawable.lib_share_ic_top_corner_white)
            }

            Theme.BLACK -> {
                binding.root.setBackgroundResource(R.drawable.lib_share_ic_top_corner_black)
            }
        }
    }

    enum class Theme {
        WHITE,
        BLACK
    }

}