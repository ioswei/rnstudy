package com.sisyphe.framework

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.WindowManager
import android.view.animation.Animation
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.databinding.LibFrameworkLayoutFourthLoadingBinding
import com.sisyphe.framework.widget.BaseDialogFragment


class LoadingProgressFourthDialog : BaseDialogFragment() {

    private var binding: LibFrameworkLayoutFourthLoadingBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibFrameworkLayoutFourthLoadingBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding?.libFrameworkLayoutFourthLoadingRoot?.layoutParams = LayoutParams(
            LayoutParams.MATCH_PARENT,
            LayoutParams.MATCH_PARENT
        ).apply {
            leftToLeft = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
        }

        binding?.rlDialogOne?.visibility = View.VISIBLE
        binding?.dialogOne?.setAnimation("book_flipping_white.json")
        binding?.dialogOne?.setRepeatCount(Animation.INFINITE)
        binding?.dialogOne?.playAnimation()
    }

    override fun getCancelable(): Boolean {
        return false
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun getHeight(): Int {
        return WindowManager.LayoutParams.MATCH_PARENT
    }

    override fun getDimAmount(): Float {
        return 0f
    }

    override fun getAnimationRes(): Int {
        return -1
    }

    fun show(fm: FragmentManager) {
        try {
            super.show(fm, "LoadingProgressFourthDialog")
        } catch (ignore: Exception) {
            val ft = fm.beginTransaction()
            ft.add(this, "LoadingProgressFourthDialog")
            ft.commitAllowingStateLoss()
        }
    }

    override fun onPause() {
        super.onPause()
        dismiss()
    }
}
