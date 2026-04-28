package com.sisyphe.user.dialog

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.fragment.app.DialogFragment
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.user.response.UserMedalResponse
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogMedalDetailBinding
import java.text.SimpleDateFormat
import java.util.Locale


/**
 * 勋章详情
 * 30周年纪念勋章统一改版
 */
class MedalDetailDialog(
    private val medalData: UserMedalResponse.UserMedalBean.UserMedalEntity,
    private val block: (() -> Unit)?
) : DialogFragment() {

    private var mBinding: LibUserDialogMedalDetailBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, android.R.style.Theme_Translucent_NoTitleBar_Fullscreen)
//        //兼容底部沉侵式样式
        requireActivity().systemBarAppearance {
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.WHITE)
            navigationBarColor(Color.parseColor("#17120F"))
        }
    }

    @Deprecated("Deprecated in Java")
    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        val window = dialog?.window
        specialAdaptHuaWeiStatusBar(window)
        window?.setWindowAnimations(com.sisyphe.framework.R.style.lib_medal_animation)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mBinding = LibUserDialogMedalDetailBinding.inflate(inflater, container, false)
        return mBinding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initAction()
        changeTheme()
    }

    private fun initView() {
        mBinding?.libUserDialogMedalDetailName?.text = medalData.badgeName
        mBinding?.libUserDialogMedalDetailDescription?.text = medalData.badgeRemark

        //点亮状态
        if (medalData.light) {
            showNormalLightUi()
            return
        }

        //未获得
        showNotLightUi()
    }

    /**
     * 正常点亮样式
     */
    private fun showNormalLightUi() {
        mBinding?.libUserDialogMedalDetailLogo?.loadSrcImage(
            url = medalData.badgeImage,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
            placeResource = R.mipmap.lib_framework_pld_banner_square
        )

        val time = SimpleDateFormat("yyyy.MM.dd", Locale.CHINA).format(medalData.getTime)
        mBinding?.libUserDialogMedalDetailGetTime?.text = String.format("%s 获得", time)
        mBinding?.libUserDialogMedalDetailShareBtn?.text = String.format("%s", "分享勋章")

        if (medalData.isFirst) {
            mBinding?.libUserDialogMedalDetailPosition?.visibility = View.VISIBLE
            mBinding?.libUserDialogMedalDetailCongratulation?.visibility = View.VISIBLE
        }

        if (medalData.ranking == 0) {
            mBinding?.libUserDialogMedalDetailRank?.visibility = View.GONE
            return
        }

        if (medalData.type.isEmpty()) {
            mBinding?.libUserDialogMedalDetailRank?.visibility = View.GONE
            return
        }

        if (medalData.isFirst) {
            mBinding?.libUserDialogMedalDetailRank?.text = String.format(Locale.CHINA, "你是全国第%d位获得该勋章的西西弗书友", medalData.ranking)
        } else {
            mBinding?.libUserDialogMedalDetailRank?.text = String.format(Locale.CHINA, "全国第%d位\n获得该勋章的西西弗书友", medalData.ranking)
        }
    }

    /**
     * 未点亮的样式
     */
    private fun showNotLightUi() {
        mBinding?.libUserDialogMedalDetailLogo?.loadSrcImage(
            url = medalData.closeBadgeImage,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
            placeResource = R.mipmap.lib_framework_pld_banner_square
        )

        val writeColor = Color.parseColor("#99FFFFFF")
        mBinding?.libUserDialogMedalDetailRank?.visibility = View.GONE
        mBinding?.libUserDialogMedalDetailGetTime?.setTextColor(writeColor)
        mBinding?.libUserDialogMedalDetailGetTime?.text = String.format("%s", "暂未获得")
        mBinding?.libUserDialogMedalDetailShareBtn?.text = String.format("%s", "去领取")
        if (medalData.badgeCopywriting.isNotEmpty()) {
            mBinding?.libUserDialogMedalDetailGetAway?.text = medalData.badgeCopywriting
        } else {
            mBinding?.libUserDialogMedalDetailGetAway?.text = String.format("%s", "")
        }
        mBinding?.libUserDialogMedalDetailShareBtn?.setTextColor(writeColor)
        mBinding?.libUserDialogMedalDetailShareBtn?.background = ContextCompat.getDrawable(requireActivity(), R.drawable.lib_share_medal_write_bg)
        val leftParams = mBinding?.libUserDialogMedalDetailLeftLine?.layoutParams as ConstraintLayout.LayoutParams
        leftParams.rightMargin = 13f.roundPx()

        val rightParams = mBinding?.libUserDialogMedalDetailRightLine?.layoutParams as ConstraintLayout.LayoutParams?
        rightParams?.leftMargin = 13f.roundPx()
    }

    private fun initAction() {
        mBinding?.libUserDialogMedalDetailClose?.setRepeatClickListener {
            dismiss()
        }

        mBinding?.libUserDialogMedalDetailShareBtn?.setOnClickListener {
            dismiss()
            block?.invoke()
        }
    }

    /**
     * 华为、Vivo等手机覆盖状态栏适配方案
     */
    private fun specialAdaptHuaWeiStatusBar(window: Window?) {
        window?.decorView?.systemUiVisibility = View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
        window?.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS)
        //设置页面全屏显示
        val lp = window?.attributes
        lp?.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        //设置页面延伸到刘海区显示
        window?.attributes = lp

        window?.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
        window?.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_NAVIGATION);
        window?.navigationBarColor = Color.TRANSPARENT;
    }

    override fun onDestroy() {
        mBinding = null
        super.onDestroy()
        requireActivity().systemBarAppearance {
            navigationBarColor(Color.TRANSPARENT)
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.WHITE)
        }
    }

    /**
     * 修改主题
     */
    private fun changeTheme() {
        when (medalData.badgeCode) {
            "BG0000000010", "BG0000000011" -> {
                /* 蓝色禁区勋章 */
                mBinding?.libUserDialogMedalDetailBackground?.setImageResource(R.mipmap.lib_user_medal_detail_blue_lock_bg)

                mBinding?.libUserDialogMedalDetailBackground?.apply {
                    layoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, 0).apply {
                        startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                        endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                        topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                        bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                    }
                }

                mBinding?.libUserDialogMedalDetailCongratulation?.setTextColor(Color.parseColor("#FFCFF2FB"))
                mBinding?.libUserDialogMedalDetailRank?.setTextColor(Color.parseColor("#CCCFF2FB"))
                mBinding?.libUserDialogMedalDetailName?.setTextColor(Color.parseColor("#FFCFF2FB"))
                mBinding?.libUserDialogMedalDetailDescription?.setTextColor(Color.parseColor("#FFCFF2FB"))
                mBinding?.libUserDialogMedalDetailGetTime?.setTextColor(Color.parseColor("#FFCFF2FB"))
                mBinding?.libUserDialogMedalDetailGetAway?.setTextColor(Color.parseColor("#99CFF2FB"))
                mBinding?.libUserDialogMedalDetailShareBtn?.setTextColor(Color.parseColor("#0A3494"))
                mBinding?.libUserDialogMedalDetailLeftLine?.setImageResource(R.mipmap.lib_share_left_line)
                mBinding?.libUserDialogMedalDetailRightLine?.setImageResource(R.mipmap.lib_share_right_line)
                mBinding?.libUserDialogMedalDetailShareBtn?.setBackgroundResource(R.mipmap.lib_user_ic_share_medal_blue_lock_bg)
                mBinding?.libUserDialogMedalDetailPosition?.setTextColor(Color.parseColor("#73CFF2FB"))

                if (medalData.light) {
                    mBinding?.libUserDialogMedalDetailShareBtn?.text = String.format("%s", "分享勋章")
                } else {
                    mBinding?.libUserDialogMedalDetailShareBtn?.text = String.format("%s", "去参加活动")
                }
            }

            else -> {
                mBinding?.libUserDialogMedalDetailBackground?.setImageResource(R.mipmap.lib_user_medal_detail_bg)

                mBinding?.libUserDialogMedalDetailBackground?.apply {
                    layoutParams = ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.WRAP_CONTENT).apply {
                        startToStart = ConstraintLayout.LayoutParams.PARENT_ID
                        endToEnd = ConstraintLayout.LayoutParams.PARENT_ID
                        topToTop = ConstraintLayout.LayoutParams.PARENT_ID
                    }
                }

                mBinding?.libUserDialogMedalDetailCongratulation?.setTextColor(Color.parseColor("#FEE2BE"))
                mBinding?.libUserDialogMedalDetailRank?.setTextColor(Color.parseColor("#CCFEE2BE"))
                mBinding?.libUserDialogMedalDetailName?.setTextColor(Color.parseColor("#FEE2BE"))
                mBinding?.libUserDialogMedalDetailDescription?.setTextColor(Color.parseColor("#FEE2BE"))
                mBinding?.libUserDialogMedalDetailGetTime?.setTextColor(Color.parseColor("#FEE2BE"))
                mBinding?.libUserDialogMedalDetailGetAway?.setTextColor(Color.parseColor("#99FFFFFF"))
                mBinding?.libUserDialogMedalDetailShareBtn?.setTextColor(Color.parseColor("#000000"))
                mBinding?.libUserDialogMedalDetailLeftLine?.setImageResource(R.mipmap.lib_framework_medal_left_divide_line)
                mBinding?.libUserDialogMedalDetailRightLine?.setImageResource(R.mipmap.lib_framework_medal_right_divide_line)
                mBinding?.libUserDialogMedalDetailShareBtn?.setBackgroundResource(R.mipmap.lib_user_ic_share_medal_bg)
                mBinding?.libUserDialogMedalDetailPosition?.setTextColor(Color.parseColor("#73E1E1E1"))

                if (medalData.light) {
                    mBinding?.libUserDialogMedalDetailShareBtn?.text = String.format("%s", "分享勋章")
                } else {
                    mBinding?.libUserDialogMedalDetailShareBtn?.text = String.format("%s", "去领取")
                }
            }
        }
    }
}