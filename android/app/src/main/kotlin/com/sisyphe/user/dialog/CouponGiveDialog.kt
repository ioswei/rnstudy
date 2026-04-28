package com.sisyphe.user.dialog

import android.annotation.SuppressLint
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import android.os.CountDownTimer
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.GenerateShareLinkResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogCouponGiveBinding
import com.totoro.Totoro
import com.totoro.tracker.LinkShareTracker
import com.totoro.tracker.setLinkShareEntityWrapper
import com.totoro.tracker.wechat.impl.WechatWebPageShareEntityImpl

class CouponGiveDialog : BaseDialogFragment() {

    private var binding: LibUserDialogCouponGiveBinding? = null

    private var shareLinkBean: GenerateShareLinkResponse.DataBean? = null

    private var countDownTimer: CountDownTimer? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserDialogCouponGiveBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding?.libUserDialogCouponGiveRoot?.layoutParams = ConstraintLayout.LayoutParams(
            ConstraintLayout.LayoutParams.MATCH_PARENT,
            screenHeight / 8 * 6
        ).apply {
            leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
            rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
            bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
        }

        shareLinkBean = arguments?.getParcelable("shareLinkBean")
        initView()
    }

    private fun initView() {
        binding?.libUserDialogCouponGiveCopy?.setRepeatClickListener {
            context?.let { copyContentToClipboard(it, shareLinkBean?.shareLink ?: "") }
        }
        binding?.libUserDialogCouponGiveShare?.setRepeatClickListener {
            shareCouponGive()
        }
        binding?.libUserDialogCouponGiveClose?.setRepeatClickListener {
            dismiss()
        }
        binding?.libUserDialogCouponGiveDate?.let { dealCountTime(it, shareLinkBean?.expirationTimeStamp ?: 0) }

    }

    /**
     * 复制内容到剪贴板
     */
    private fun copyContentToClipboard(context: Context, content: String) {
        //获取剪贴板管理器：
        val cm: ClipboardManager =
            context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        // 创建普通字符型ClipData
        val mClipData = ClipData.newPlainText("Label", content)
        // 将ClipData内容放到系统剪贴板里。
        cm.setPrimaryClip(mClipData)
        showCenterToast(context = context)
    }

    private fun showCenterToast(context: Context): Toast? {
        val toast = Toast.makeText(context, "", Toast.LENGTH_SHORT)
        val toastView = LayoutInflater.from(context).inflate(R.layout.lib_user_toast_coupon_give, null)
        toast.setGravity(Gravity.CENTER, 0, 0)
        toast.view = toastView
        toast.show()
        return toast
    }

    private fun shareCouponGive() {
        context?.let {
            Totoro.openLink<LinkShareTracker>(context = it) {
                setLinkShareEntityWrapper(
                    wechatWrapper = {
                        WechatWebPageShareEntityImpl(
                            webPageUrl = shareLinkBean?.shareLink ?: "",
                            //{用户昵称}赠送了你西西弗优惠券
                            webPageTitle = "${shareLinkBean?.sendUserName ?: ""}赠送了你西西弗优惠券",
                            webPageDescription = "快来领取吧！~",
                            webPageThumbRes = R.drawable.lib_user_gift_share_icon,
                        )
                    }
                )
                setShareTitle("将优惠券赠送链接发送给好友")
            }
        }
    }

    /**
     * 倒计时处理
     */
    private fun dealCountTime(countDownTextView: TextView, diffStamp: Long) {
        //将前一个缓存清除
        countDownTimer?.cancel()
        if (diffStamp > 0) { //判断倒计时是否结束
            countDownTimer = object : CountDownTimer(diffStamp, 1000) {
                @SuppressLint("SetTextI18n")
                override fun onTick(millisUntilFinished: Long) {
                    countDownTextView.text = "领取有效期：${getDayHourMinuteSecond(millisUntilFinished)}"

                }

                override fun onFinish() {
                    //倒计时结束
                    countDownTextView.text = "分享已过期"
                }
            }.start()
        } else {
            //分享过期
            countDownTextView.text = "分享已过期"
        }
    }

    /**
     * 将毫秒数换算成 1天 00：00:00 形式
     */
    fun getDayHourMinuteSecond(time: Long): String {
        val ss = 1000
        val mi = ss * 60
        val hh = mi * 60
        val dd = hh * 24
        val day = time / dd
        val hour = (time - day * dd) / hh
        val minute = (time - day * dd - hour * hh) / mi
        val second = (time - day * dd - hour * hh - minute * mi) / ss

        val strHour = if (hour < 10) "0$hour" else "" + hour
        val strMinute = if (minute < 10) "0$minute" else "" + minute
        val strSecond = if (second < 10) "0$second" else "" + second

        return if (day == 0L) {
            "$strHour:$strMinute:$strSecond"
        } else {
            "${day}天 $strHour:$strMinute:$strSecond"
        }
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        countDownTimer = null
        super.onDestroy()
    }
}