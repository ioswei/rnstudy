package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.response.LuckyDrawDetailResponse
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.integral.dialog.IntegralLuckyDrawExplainDialog
import com.sisyphe.mobile.databinding.LibUserActivityIntegralLuckyDrawJackpotItemBinding

/**
 * 积分活动奖池商品列表
 */
class IntegralLuckDrawJackpotAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var fragmentManager: FragmentManager? = null

    private var mPrizeBeans: MutableList<LuckyDrawDetailResponse.PrizeBean> = mutableListOf()
    private var context: Context? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        val itemBinding = LibUserActivityIntegralLuckyDrawJackpotItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(itemBinding)
    }

    @SuppressLint("Range")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (mPrizeBeans.size <= 0) return
        val index = position % mPrizeBeans.size

        if (holder is ViewHolder && index < mPrizeBeans.size) {
            val prizeBean = mPrizeBeans[index]
            val imageUrl = prizeBean.imgUrl
            val limitCount = prizeBean.prizeTotalLimitAmount
            val prizeName = prizeBean.name
            if (prizeBean.isEmpty) {
                holder.binding.root.visibility = View.INVISIBLE
            }

            holder.binding.libUserIntegralLuckyDrawJackpotItemCoverImage.loadSrcImage(
                url = imageUrl ?: "",
                placeResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
                errorResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
            )

            holder.binding.libUserActivityIntegralLuckyDrawJackpotItemValueDesc.text = "共${limitCount}份"
            holder.binding.libUserActivityIntegralLuckyDrawJackpotItemName.text = prizeName
            holder.binding.root.setRepeatClickListener {
                jumpPrizeExplain(
                    prizeBean
                )
            }

            holder.binding.libUserIntegralLuckyDrawJackpotItemLevel.apply {
                text = when (prizeBean.prizeGrade?.value) {
                    "ONE" -> "一等奖"
                    "TWO" -> "二等奖"
                    "THREE" -> "三等奖"
                    "FOUR" -> "四等奖"
                    else -> "五等奖"
                }
                setTextColor(
                    when (prizeBean.prizeGrade?.value) {
                        "ONE" -> Color.parseColor("#C50000")
                        "TWO" -> Color.parseColor("#C37510")
                        "THREE" -> Color.parseColor("#046626")
                        "FOUR" -> Color.parseColor("#165F82")
                        else -> Color.parseColor("#333333")
                    }
                )
                setBackgroundResource(
                    when (prizeBean.prizeGrade?.value) {
                        "ONE" -> R.mipmap.lib_user_ic_integral_award_one_bg
                        "TWO" -> R.mipmap.lib_user_ic_integral_award_two_bg
                        "THREE" -> R.mipmap.lib_user_ic_integral_award_three_bg
                        "FOUR" -> R.mipmap.lib_user_ic_integral_award_four_bg
                        else -> R.mipmap.lib_user_ic_integral_award_five_bg
                    }
                )
                visibility = if (prizeBean.prizeGrade != null) {
                    View.VISIBLE
                } else {
                    View.GONE
                }

            }
        }
    }

    override fun getItemCount(): Int {
        return if (mPrizeBeans.size > 0) Int.MAX_VALUE
        else 0
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun getCount(): Int {
        return mPrizeBeans.size
    }

    fun updateDate(
        prizeBeans: MutableList<LuckyDrawDetailResponse.PrizeBean>,
        supportFragmentManager: FragmentManager
    ) {
        if (prizeBeans.size % 2 != 0) {
            prizeBeans.add(LuckyDrawDetailResponse.PrizeBean(isEmpty = true))
        }
        fragmentManager = supportFragmentManager
        mPrizeBeans.clear()
        mPrizeBeans.addAll(prizeBeans)
        notifyDataSetChanged()
    }

    private fun jumpPrizeExplain(prizeBean: LuckyDrawDetailResponse.PrizeBean) {
        fragmentManager?.let {
            IntegralLuckyDrawExplainDialog(mPrizeBean = prizeBean).show(it, null)
        }
    }

    inner class ViewHolder(var binding: LibUserActivityIntegralLuckyDrawJackpotItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}