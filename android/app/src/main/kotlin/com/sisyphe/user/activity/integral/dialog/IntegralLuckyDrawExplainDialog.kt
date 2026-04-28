package com.sisyphe.user.activity.integral.dialog

import android.graphics.Color
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.LuckyDrawDetailResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserDialogIntegralLuckyDrawExplainBinding
import com.sisyphe.toolkit.roundPx

/**
 * 奖品说明
 */
class IntegralLuckyDrawExplainDialog(private val mPrizeBean: LuckyDrawDetailResponse.PrizeBean) :
    BaseDialogFragment() {
    private val mimeType = "text/html"
    private val encoding = "utf-8"

    private var binding: LibUserDialogIntegralLuckyDrawExplainBinding? = null


    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getWidth(): Int {
        return screenWidth - (38 * 2).roundPx()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibUserDialogIntegralLuckyDrawExplainBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libUserDialogIntegralLuckyDrawExplainWeb?.setBackgroundColor(0)
        binding?.libUserDialogIntegralLuckyDrawExplainWeb?.background?.alpha = 0
        binding?.libUserDialogIntegralLuckyDrawExplainCommit?.setRepeatClickListener { dismiss() }

        updateUI()
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun updateUI() {
        val title = mPrizeBean.name
        val prizeBeanDetailDesc = mPrizeBean.prizeDetailDesc
        //奖品类型,可用值:CUSTOM,ELECTRONIC_CARD,INTEGRAL,REAL,COUPON
        val type = mPrizeBean.prizeType?.value
        val available = mPrizeBean.available
        val productType = mPrizeBean.contentType
        val spuCode = mPrizeBean.spuCode

        binding?.libUserDialogIntegralLuckyDrawExplainGrade?.apply {
            setTextColor(
                when (mPrizeBean.prizeGrade?.value) {
                    "ONE" -> Color.parseColor("#C50000")
                    "TWO" -> Color.parseColor("#C37510")
                    "THREE" -> Color.parseColor("#046626")
                    "FOUR" -> Color.parseColor("#165F82")
                    else -> Color.parseColor("#333333")
                }
            )
            text = when (mPrizeBean.prizeGrade?.value) {
                "ONE" -> "一等奖"
                "TWO" -> "二等奖"
                "THREE" -> "三等奖"
                "FOUR" -> "四等奖"
                else -> "五等奖"
            }
            setBackgroundResource(
                when (mPrizeBean.prizeGrade?.value) {
                    "ONE" -> R.mipmap.lib_user_ic_integral_award_one_bg
                    "TWO" -> R.mipmap.lib_user_ic_integral_award_two_bg
                    "THREE" -> R.mipmap.lib_user_ic_integral_award_three_bg
                    "FOUR" -> R.mipmap.lib_user_ic_integral_award_four_bg
                    else -> R.mipmap.lib_user_ic_integral_award_five_bg
                }
            )
            visibility = if (mPrizeBean.prizeGrade != null) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding?.libUserDialogIntegralLuckyDrawExplainTitle?.text = title
        //入口文案：该奖品商城在售，点击进入详情 >类型为实物商品,该商品为上架状态,该商品有库存
        if (type == "REAL" && available == true) {
            binding?.libUserDialogIntegralLuckyDrawExplainJump?.visibility = View.VISIBLE
        } else {
            binding?.libUserDialogIntegralLuckyDrawExplainJump?.visibility = View.GONE
        }
        binding?.libUserDialogIntegralLuckyDrawExplainJump?.setRepeatClickListener {
            jumpGoodsDetails(spuCode = spuCode ?: "")
        }

        prizeBeanDetailDesc?.let { loadWeb(it) }
    }

    private fun loadWeb(webContent: String) {
        binding?.libUserDialogIntegralLuckyDrawExplainWeb?.loadData(webContent, mimeType, encoding)
    }
}