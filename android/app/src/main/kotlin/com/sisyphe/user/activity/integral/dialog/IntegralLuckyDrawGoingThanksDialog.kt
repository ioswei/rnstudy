package com.sisyphe.user.activity.integral.dialog

import android.os.Bundle
import android.view.*
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.LuckyDrawResponse
import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogIntegralLuckyDrawGoingThanksBinding
import kotlin.math.roundToInt

/**
 * 抽奖弹窗-谢谢参与
 */
class IntegralLuckyDrawGoingThanksDialog(private val mDrawBean: LuckyDrawResponse.DataBean) : BaseDialogFragment(), View.OnClickListener {
    private var binding: LibUserDialogIntegralLuckyDrawGoingThanksBinding? = null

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

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibUserDialogIntegralLuckyDrawGoingThanksBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateUI()
        binding?.libUserDialogIntegralLuckyDrawGoingThanksTransparent?.setOnClickListener { dismiss() }
        binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCenterContent?.viewTreeObserver?.addOnGlobalLayoutListener(
            object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    val topViewHeight =
                        binding?.libUserDialogIntegralLuckyDrawGoingThanksBgTop?.height ?: 0
                    val contentViewHeight =
                        binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCenterContent?.height
                            ?: 0
                    scrollViewHeight =
                        if ((topViewHeight + contentViewHeight) > screenHeight * 0.8f) {
                            (screenHeight * 0.8f).roundToInt() - topViewHeight
                        } else {
                            contentViewHeight
                        }

                    binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCenter?.layoutParams?.height =
                        scrollViewHeight

                    binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCenter?.requestLayout()

                    binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCenterContent?.viewTreeObserver?.removeOnGlobalLayoutListener(
                        this
                    )
                }

            })

        binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCommit?.setRepeatClickListener(this)
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun updateUI() {
        if (mDrawBean.hitShow != "") {
            binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCenterDesc?.visibility = View.VISIBLE
            binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCenterDescImage?.visibility = View.VISIBLE
            binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCenterDesc?.text = mDrawBean.hitShow
        } else {
            binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCenterDesc?.visibility = View.GONE
            binding?.libUserDialogIntegralLuckyDrawGoingThanksBgCenterDescImage?.visibility = View.GONE
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.lib_user_dialog_integral_lucky_draw_going_thanks_bg_commit -> {
                dismiss()
            }
        }
    }

}