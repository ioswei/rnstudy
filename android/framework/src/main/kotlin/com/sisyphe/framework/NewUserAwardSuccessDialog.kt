package com.sisyphe.framework

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AccelerateInterpolator
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import androidx.fragment.app.FragmentManager
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogNewUserAwardSuccessBinding
import com.sisyphe.framework.widget.BaseDialogFragment
import dagger.hilt.android.AndroidEntryPoint

/**
 * 新人奖励领取成功弹窗
 */
@AndroidEntryPoint
class NewUserAwardSuccessDialog(private val canToUserCenter: Boolean = true) : BaseDialogFragment() {

    private var binding: LibFrameworkDialogNewUserAwardSuccessBinding? = null

    private var onSureClickListener: () -> Unit = {}

    fun setOnSureClickListener(onSureClickListener: () -> Unit) {
        this.onSureClickListener = onSureClickListener
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibFrameworkDialogNewUserAwardSuccessBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libFrameworkDialogNewUserAwardSuccessSureButton?.apply {
            setRepeatClickListener {
                onSureClickListener()
                dismiss()
            }
            text = if (canToUserCenter) {
                String.format("%s", "立即查看")
            } else {
                String.format("%s", "知道了")
            }
        }

        binding?.libFrameworkDialogNewUserAwardSuccessCloseButton?.setRepeatClickListener {
            dismiss()
        }

        scaleContainer {

        }
    }

    fun open(fm: FragmentManager) {
        /* 只有从新用户登录礼包弹窗登录成功的才能显示领取成功弹窗 */
        show(fm, NewUserAwardSuccessDialog::class.simpleName)
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return true
    }

    private fun scaleContainer(animationDuration: Long = 300, onEnd: () -> Unit) {
        ScaleAnimation(.5F, 1F, .5F, 1F, screenWidth / 2F, screenHeight / 2F).apply {
            duration = animationDuration
            interpolator = AccelerateInterpolator()
            setAnimationListener(object : Animation.AnimationListener {
                override fun onAnimationStart(animation: Animation?) = Unit

                override fun onAnimationEnd(animation: Animation?) {
                    onEnd.invoke()
                }

                override fun onAnimationRepeat(animation: Animation?) = Unit
            })
            binding?.root?.startAnimation(this)
        }
    }
}