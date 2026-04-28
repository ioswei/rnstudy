package com.sisyphe.user.activity.integral.dialog

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.viewModels
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.UserViewModel
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.MainSwitchTabEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.LuckyDrawResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogIntegralLuckyDrawGoingFictitiousBinding
import org.greenrobot.eventbus.EventBus
import kotlin.math.roundToInt

/**
 * 抽奖弹窗-虚拟奖品
 */
class IntegralLuckyDrawGoingFictitiousDialog(private val mDrawBean: LuckyDrawResponse.DataBean) :
    BaseDialogFragment() {
    private val userViewModel: UserViewModel by viewModels()

    private var binding: LibUserDialogIntegralLuckyDrawGoingFictitiousBinding? = null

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
        binding = LibUserDialogIntegralLuckyDrawGoingFictitiousBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateUI()
        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousTransparent?.setOnClickListener { dismiss() }
        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterContent?.viewTreeObserver?.addOnGlobalLayoutListener(
            object : ViewTreeObserver.OnGlobalLayoutListener {
                override fun onGlobalLayout() {
                    val topViewHeight =
                        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgTop?.height ?: 0
                    val contentViewHeight =
                        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterContent?.height
                            ?: 0
                    scrollViewHeight =
                        if ((topViewHeight + contentViewHeight + 88.roundPx()) > screenHeight * 0.96f) {
                            (screenHeight * 0.96f).roundToInt() - topViewHeight - 88.roundPx()
                        } else {
                            contentViewHeight
                        }

                    binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenter?.layoutParams?.height =
                        scrollViewHeight

                    binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenter?.requestLayout()

                    binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterContent?.viewTreeObserver?.removeOnGlobalLayoutListener(
                        this
                    )
                }

            })

        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterCode?.setRepeatClickListener {
            val cm = activity?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val mClipData = ClipData.newPlainText(
                "Label",
                mDrawBean.redeemCode
            )
            cm.setPrimaryClip(mClipData)
            activity?.toast("复制成功")
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    /**
     * 判断是否允许跳转储值卡
     */
    private fun requestAllowJumpValueCard() {
        userViewModel.getValueCardRecordInfo().observe(this) {
            //校验该用户是否实名认证、是否同意授权储值卡功能
            val isAllowAuthorizationCard =
                Poseidon.getBoolean(CommonConstant.SpKey.IS_VALUE_CARD_ALLOW) || it.response?.data == true

            val isRealNameAuth = Cache.userInfo?.realNameAuth
            val isAllow = isRealNameAuth == true && isAllowAuthorizationCard

            if (isAllow) {
                //都满足：直接进入我的卡包，注意该抽奖活动页面并没有被关闭
                requestJumpValueCard()
            } else {
                //不满足，点击后返回到我的tab，注意此时活动页面直接被关闭
                ARouter.getInstance().build(Router.ActivityScope.MAIN_ACTIVITY).navigation()
                EventBus.getDefault().post(MainSwitchTabEvent(3))
                dismiss()
            }
        }
    }

    /**
     * 跳转储值卡
     */
    private fun requestJumpValueCard() {
        userViewModel.getValueCardSwitch().observe(this) {
            ARouter.getInstance().build(Router.ActivityScope.cardPackages)
                .withFlags(1)
                .withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, it.response?.data == true)
                .navigation()
        }
    }

    /**
     * 更新奖品信息
     */
    private fun updatePrizeUI(
        drawableTop: Drawable,
        drawableTopDiv: Drawable,
        centerRid: Int,
        drawableBottom: Drawable,
        drawBean: LuckyDrawResponse.DataBean
    ) {
        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgTop?.setImageDrawable(drawableTop)
        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgTopTitleDiv?.setImageDrawable(
            drawableTopDiv
        )
        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenter?.setBackgroundResource(
            centerRid
        )
        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgBottom?.setImageDrawable(
            drawableBottom
        )
        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterTitle?.text =
            drawBean.name
        if ("" != drawBean.hitShow) {
            binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterDesc?.visibility =
                View.VISIBLE
            binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterDescImage?.visibility =
                View.VISIBLE
            binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterDesc?.text =
                drawBean.hitShow
        } else {
            binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterDesc?.visibility =
                View.GONE
            binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterDescImage?.visibility =
                View.GONE
        }
        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterCoverImage?.loadSrcImage(
            url = drawBean.imgUrl,
            errorResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
            placeResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld
        )

        when (drawBean.prizeType?.value) {
            "ELECTRONIC_CARD" -> {
                //电子卡
                binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterCode?.visibility =
                    View.VISIBLE
                binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterTitleDesc?.text =
                    "请复制以下兑换码，前往\"我的卡包\"进行兑换"
                binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterCodeNumber?.text =
                    dealCodeNumberDesensitization(drawBean.redeemCode)
                binding?.libUserDialogIntegralLuckyDrawGoingFictitiousCommit?.text = "前往\"我的卡包\"兑换"
            }

            "INTEGRAL", "COUPON" -> {
                //积分、优惠券
                binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgCenterTitleDesc?.text =
                    "即将发放至您的账户，或有延迟请耐心等待"
                binding?.libUserDialogIntegralLuckyDrawGoingFictitiousCommit?.text = "去查看"
            }
        }

        binding?.libUserDialogIntegralLuckyDrawGoingFictitiousCommit?.setRepeatClickListener {
            when (drawBean.prizeType?.value) {
                "INTEGRAL" -> {
                    //积分明细页面
                    ARouter.getInstance().build(Router.ActivityScope.vipIntegralList)
                        .navigation()
                }

                "COUPON" -> {
                    //我的优惠券页面
                    val userInfo = Cache.userInfo
                    ARouter.getInstance().build(Router.ActivityScope.couponListActivity)
                        .withString(CommonConstant.BundleKey.MEMBERCODE, userInfo?.userCode)
                        .navigation()
                }

                "ELECTRONIC_CARD" -> {
                    //点击后校验该用户是否实名认证、是否同意授权储值卡功能，1）都满足：直接进入我的卡包，注意该抽奖活动页面并没有被关闭，2）不满足，点击后返回到我的tab，注意此时活动页面直接被关闭
                    requestAllowJumpValueCard()
                }
            }
        }
    }

    private fun updateUI() {
        when (mDrawBean.prizeGrade?.value) {
            "ONE" -> {
                //一等奖（红色）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_user_integral_action_lucky_dialog_bg_top_red,
                    null
                )?.let { drawableTop ->
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_user_integral_action_lucky_dialog_title_bg_red,
                        null
                    )?.let { drawableTopDiv ->
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_user_integral_action_lucky_dialog_bg_bottom_red,
                            null
                        )?.let { drawableBottom ->
                            updatePrizeUI(
                                drawableTop = drawableTop,
                                drawableTopDiv = drawableTopDiv,
                                centerRid = R.drawable.lib_user_integral_action_lucky_dialog_bg_center_red,
                                drawableBottom = drawableBottom,
                                drawBean = mDrawBean
                            )
                        }
                    }
                }
                binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgTopTitle?.setTextColor(Color.parseColor("#6D0000"))
            }

            "TWO" -> {
                //二等奖（橙黄色）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_user_integral_action_lucky_dialog_bg_top_orange,
                    null
                )?.let { drawableTop ->
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_user_integral_action_lucky_dialog_title_bg_orange,
                        null
                    )?.let { drawableTopDiv ->
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_user_integral_action_lucky_dialog_bg_bottom_orange,
                            null
                        )?.let { drawableBottom ->
                            updatePrizeUI(
                                drawableTop = drawableTop,
                                drawableTopDiv = drawableTopDiv,
                                centerRid = R.drawable.lib_user_integral_action_lucky_dialog_bg_center_orange,
                                drawableBottom = drawableBottom,
                                drawBean = mDrawBean
                            )
                        }
                    }
                }
                binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgTopTitle?.setTextColor(Color.parseColor("#542F00"))
            }

            "THREE" -> {
                //三等奖（绿色）
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_user_integral_action_lucky_dialog_bg_top_green,
                    null
                )?.let { drawableTop ->
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_user_integral_action_lucky_dialog_title_bg_green,
                        null
                    )?.let { drawableTopDiv ->
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_user_integral_action_lucky_dialog_bg_bottom_green,
                            null
                        )?.let { drawableBottom ->
                            updatePrizeUI(
                                drawableTop = drawableTop,
                                drawableTopDiv = drawableTopDiv,
                                centerRid = R.drawable.lib_user_integral_action_lucky_dialog_bg_center_green,
                                drawableBottom = drawableBottom,
                                drawBean = mDrawBean
                            )
                        }
                    }
                }
                binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgTopTitle?.setTextColor(Color.parseColor("#053C25"))
            }

            else -> {
                ResourcesCompat.getDrawable(
                    resources,
                    R.drawable.lib_user_integral_action_lucky_dialog_bg_top_green,
                    null
                )?.let { drawableTop ->
                    ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_user_integral_action_lucky_dialog_title_bg_green,
                        null
                    )?.let { drawableTopDiv ->
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_user_integral_action_lucky_dialog_bg_bottom_green,
                            null
                        )?.let { drawableBottom ->
                            updatePrizeUI(
                                drawableTop = drawableTop,
                                drawableTopDiv = drawableTopDiv,
                                centerRid = R.drawable.lib_user_integral_action_lucky_dialog_bg_center_green,
                                drawableBottom = drawableBottom,
                                drawBean = mDrawBean
                            )
                        }
                    }
                }
                binding?.libUserDialogIntegralLuckyDrawGoingFictitiousBgTopTitle?.setTextColor(Color.parseColor("#053C25"))
            }
        }
    }

    /**
     * 处理卡号脱敏
     */
    private fun dealCodeNumberDesensitization(original: String): String {
        val endIndex = if (original.length <= 4) {
            0
        } else {
            original.length.minus(4)
        }
        return if (original.length <= 4) {
            original
        } else {
            "*".repeat(endIndex) + original.substring(
                startIndex = endIndex,
                endIndex = original.length
            )
        }
    }

}