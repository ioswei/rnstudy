package com.sisyphe.framework

import android.content.DialogInterface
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
import com.poseidon.Poseidon
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogNewUserAwardBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.login.event.NoticeNewUserAwardDialogDismissEvent
import com.sisyphe.toolkit.CommonConstant
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe

/**
 * 新人奖励弹窗
 */
@AndroidEntryPoint
class NewUserAwardDialog(private val logoImage: String? = "") : BaseDialogFragment() {

    private var binding: LibFrameworkDialogNewUserAwardBinding? = null

    private var onDismissListener: () -> Unit = {}

    fun setOnDismissListener(onDismissListener: () -> Unit) {
        this.onDismissListener = onDismissListener
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.getDefault().register(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibFrameworkDialogNewUserAwardBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libFrameworkDialogNewUserAwardCloseButton?.setRepeatClickListener {
            dismiss()
            onDismissListener()
        }

        binding?.libFrameworkDialogNewUserAwardMainImage?.apply {
            setRepeatClickListener {
                Poseidon.putBoolean(CommonConstant.SpKey.NEW_USER_AWARD_SHOW_RECEIVE_SUCCESS, true)
                LoginJumpUtils.oneKeyLogin(requireContext())
            }
            logoImage?.let {
                loadSrcImage(url = logoImage)
            }

        }

        scaleContainer {

        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    @Subscribe
    fun onEvent(event: Any) {
        if (event is NoticeNewUserAwardDialogDismissEvent) {
            dismiss()
        }
    }

    fun open(fm: FragmentManager) {
        show(fm, NewUserAwardDialog::class.simpleName)
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return true
    }

    override fun onDismiss(dialog: DialogInterface) {
        Poseidon.putBoolean(CommonConstant.SpKey.NEW_USER_AWARD_SHOW_RECEIVE_SUCCESS, false)
        super.onDismiss(dialog)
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