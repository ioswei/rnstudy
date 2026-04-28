package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.NewUserAwardDialog
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibMarketLayoutNewUserAwardBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class NewUserAwardView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMarketLayoutNewUserAwardBinding.inflate(LayoutInflater.from(context), this, true)

    fun render(fm: FragmentManager, logoImage: String, activityText: String) {
        binding.libMarketLayoutNewUserAwardContent.text = String.format("%s", activityText)
        binding.root.setRepeatClickListener {
            NewUserAwardDialog(logoImage).open(fm)
        }
    }

}