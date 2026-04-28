package com.sisyphe.user.activity.integral.dialog

import android.os.Bundle
import android.view.*
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogIntegralLuckyDrawGoingOnceAgainBinding
import kotlin.math.roundToInt

/**
 * 抽奖弹窗-再抽一次
 */
class IntegralLuckyDrawGoingOnceAgainDialog(val againToken: String, val block: (String, Int) -> Unit) : BaseDialogFragment(), View.OnClickListener {
    private var binding: LibUserDialogIntegralLuckyDrawGoingOnceAgainBinding? = null

    private var scrollViewHeight = 0

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getWidth(): Int {
        return screenWidth - (38 * 2).roundPx()
    }

    override fun getAnimationRes(): Int {
        return 0
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibUserDialogIntegralLuckyDrawGoingOnceAgainBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libUserDialogIntegralLuckyDrawGoingOnceAgainBgCenterContent?.viewTreeObserver?.addOnGlobalLayoutListener(
            object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    val topViewHeight =
                        binding?.libUserDialogIntegralLuckyDrawGoingOnceAgainBgTop?.height ?: 0
                    val contentViewHeight =
                        binding?.libUserDialogIntegralLuckyDrawGoingOnceAgainBgCenterContent?.height
                            ?: 0
                    scrollViewHeight =
                        if ((topViewHeight + contentViewHeight) > screenHeight * 0.8f) {
                            (screenHeight * 0.8f).roundToInt() - topViewHeight
                        } else {
                            contentViewHeight
                        }

                    binding?.libUserDialogIntegralLuckyDrawGoingOnceAgainBgCenter?.layoutParams?.height =
                        scrollViewHeight

                    binding?.libUserDialogIntegralLuckyDrawGoingOnceAgainBgCenter?.requestLayout()

                    binding?.libUserDialogIntegralLuckyDrawGoingOnceAgainBgCenterContent?.viewTreeObserver?.removeOnGlobalLayoutListener(
                        this
                    )
                }

            })

        binding?.libUserDialogIntegralLuckyDrawGoingOnceAgainCommit?.setRepeatClickListener(this)
        binding?.libUserDialogIntegralLuckyDrawGoingOnceAgainGiveUp?.setRepeatClickListener(this)
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.lib_user_dialog_integral_lucky_draw_going_once_again_give_up -> {
                //放弃机会
                block.invoke(againToken, 0)
                dismiss()
            }

            R.id.lib_user_dialog_integral_lucky_draw_going_once_again_commit -> {
                // 再抽一次，积分抽奖-弹窗
                block.invoke(againToken, 1)
                dismiss()
            }
        }
    }

}