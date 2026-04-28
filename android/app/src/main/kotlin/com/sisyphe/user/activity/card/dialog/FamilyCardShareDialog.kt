package com.sisyphe.user.activity.card.dialog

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
import android.view.WindowManager
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.DialogFragment
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.TransparentData
import com.sisyphe.mobile.databinding.LibUserDialogBottomSheetFamilyCardShareBinding
import com.totoro.Totoro
import com.totoro.tracker.LinkShareTracker
import com.totoro.tracker.setLinkShareEntityWrapper
import com.totoro.tracker.wechat.impl.WechatWebPageShareEntityImpl


/**
 * 亲情卡赠送弹窗
 */
class FamilyCardShareDialog(
    private val bean: TransparentData? = null,
    private val block: (Boolean, FamilyCardShareDialog) -> Unit = { _, _ -> },
) : DialogFragment() {

    private lateinit var binding: LibUserDialogBottomSheetFamilyCardShareBinding

    private var countDownTimer: CountDownTimer? = null

    override fun onDestroy() {
        countDownTimer?.cancel()
        countDownTimer = null
        super.onDestroy()
    }

    override fun onStart() {
        super.onStart()

        //禁用点空白处关闭
        dialog?.setCancelable(true)
        dialog?.setCanceledOnTouchOutside(false)
        dialog?.window?.setBackgroundDrawableResource(android.R.color.transparent)
        // 设置动画
        dialog?.window?.setWindowAnimations(R.style.lib_user_dialog_anim_200)

        val params: WindowManager.LayoutParams? = dialog?.window?.attributes
        params?.gravity = Gravity.BOTTOM
        params?.width = resources.displayMetrics.widthPixels
        dialog?.window?.attributes = params
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = LibUserDialogBottomSheetFamilyCardShareBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.libUserDialogBottomSheetFamilyCardShareTitleBarTitle.text = "赠送亲情卡"

        binding.libUserDialogBottomSheetFamilyCardShareCardCover.loadSrcImage(
            url = bean?.cardCoverUrl ?: "",
            placeResource = R.drawable.lib_framework_card_pld,
            errorResource = R.drawable.lib_framework_card_pld
        )

        dealCountTime(binding.libUserDialogBottomSheetFamilyCardShareCardTime, bean?.expirationTimeStamp ?: 0L)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        binding.libUserDialogBottomSheetFamilyCardShareTitleBarBack.setRepeatClickListener {
            //返回
            dismiss()
        }
        binding.libUserDialogBottomSheetFamilyCardShareTitleBarClose.setRepeatClickListener {
            //关闭弹窗
            block.invoke(true, this)
        }

        binding.libUserDialogBottomSheetFamilyCardShareCardCopy.setRepeatClickListener {
            copyClipboard(bean?.shareUrl ?: "")
        }

        binding.libUserDialogBottomSheetFamilyCardShareCardWechat.setRepeatClickListener {
            // 亲情卡开卡后分享到微信
            Totoro.openLink<LinkShareTracker>(context = requireContext()) {
                setLinkShareEntityWrapper(
                    wechatWrapper = {
                        WechatWebPageShareEntityImpl(
                            webPageUrl = bean?.shareUrl ?: "",
                            webPageThumbRes = R.drawable.lib_user_family_share_icon,
                            //{用户昵称（用户脱敏实名）}赠送了你一张西西弗亲情卡
                            webPageTitle = "${bean?.nickName}(${bean?.name})赠送了你一张西西弗亲情卡",
                            webPageDescription = "快来领取吧！~ ",
                        )
                    },
                )
            }
        }

    }

    /**
     * 复制到剪切板
     */
    @SuppressLint("UseGetLayoutInflater")
    private fun copyClipboard(codeNumber: String) {
        val cm = context?.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        val mClipData = ClipData.newPlainText(
            "Label", codeNumber
        )
        //复制到剪切板成功提示
        cm.setPrimaryClip(mClipData)

        val toastView: View = LayoutInflater.from(context).inflate(R.layout.lib_user_toast_center_notify, null)
        val toast = Toast(context)
        toast.duration = Toast.LENGTH_SHORT
        toast.setGravity(Gravity.CENTER, 0, 0)
        toast.view = toastView
        toast.show()
    }

    /**
     * 倒计时处理
     */
    private fun dealCountTime(countDownTextView: TextView, diffStamp: Long) {
        //将前一个缓存清除
        countDownTimer?.cancel()
        if (diffStamp > 0) { //判断倒计时是否结束
            countDownTimer = object : CountDownTimer(diffStamp, 1000) {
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
}