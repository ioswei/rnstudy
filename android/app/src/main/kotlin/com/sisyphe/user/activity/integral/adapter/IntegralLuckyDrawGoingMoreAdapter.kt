package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.ScaleAnimation
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.response.LuckyDrawResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterIntegralLuckyDrawGoingMoreBinding

class IntegralLuckyDrawGoingMoreAdapter(val recyclerView: RecyclerView) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var items = mutableListOf<LuckyDrawResponse.DataBean>()
    private var showItems = mutableListOf<Boolean>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibUserAdapterIntegralLuckyDrawGoingMoreBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return items.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            if (itemCount % 2 > 0 && position == (itemCount - 1)) {
                holder.binding.libUserAdapterIntegralLuckyDrawGoingMoreCl.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = recyclerView.measuredWidth / 2
                    layoutParams = mLayoutParams
                }
            } else {
                holder.binding.libUserAdapterIntegralLuckyDrawGoingMoreCl.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = ViewGroup.LayoutParams.MATCH_PARENT
                    layoutParams = mLayoutParams
                }
            }
            holder.binding.libUserAdapterIntegralLuckyDrawGoingMoreGrade.apply {
                setTextColor(
                    when (item.prizeGrade?.value) {
                        "ONE" -> Color.parseColor("#C50000")
                        "TWO" -> Color.parseColor("#C37510")
                        "THREE" -> Color.parseColor("#046626")
                        "FOUR" -> Color.parseColor("#165F82")
                        else -> Color.parseColor("#333333")
                    }
                )
                text = when (item.prizeGrade?.value) {
                    "ONE" -> "一等奖"
                    "TWO" -> "二等奖"
                    "THREE" -> "三等奖"
                    "FOUR" -> "四等奖"
                    else -> "五等奖"
                }
                setBackgroundResource(
                    when (item.prizeGrade?.value) {
                        "ONE" -> R.mipmap.lib_user_ic_integral_award_one_bg
                        "TWO" -> R.mipmap.lib_user_ic_integral_award_two_bg
                        "THREE" -> R.mipmap.lib_user_ic_integral_award_three_bg
                        "FOUR" -> R.mipmap.lib_user_ic_integral_award_four_bg
                        else -> R.mipmap.lib_user_ic_integral_award_five_bg
                    }
                )
                visibility = if (item.prizeGrade != null) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
            holder.binding.libUserAdapterIntegralLuckyDrawGoingMoreBg.apply {
                setBackgroundResource(
                    if (item.prizeGrade != null) {
                        when (item.prizeGrade?.value) {
                            "ONE" -> R.drawable.lib_user_ic_integral_award_one_card_bg
                            "TWO" -> R.drawable.lib_user_ic_integral_award_two_card_bg
                            "THREE" -> R.drawable.lib_user_ic_integral_award_three_card_bg
                            "FOUR" -> R.drawable.lib_user_ic_integral_award_four_card_bg
                            else -> R.drawable.lib_user_ic_integral_award_five_card_bg
                        }
                    } else {
                        R.drawable.lib_user_ic_integral_award_other_card_bg
                    }
                )
            }
            holder.binding.libUserAdapterIntegralLuckyDrawGoingMoreAward.apply {
                if (item.prizeType != null) {
                    loadSrcImage(
                        url = item.imgUrl,
                        errorResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld,
                        placeResource = R.drawable.lib_user_integral_action_lucky_jackpot_pld
                    )
                } else {
                    loadSrcImage(R.drawable.lib_user_integral_action_lucky_cover_thanks)
                }
            }
            holder.binding.libUserAdapterIntegralLuckyDrawGoingMoreDescribe.apply {
                text = item.name
            }
            if (showItems[position]) {
                holder.binding.root.visibility = View.VISIBLE
                showViewAnimation(holder.binding.root)
            } else {
                holder.binding.root.visibility = View.INVISIBLE
            }
        }
    }

    inner class MyViewHolder(val binding: LibUserAdapterIntegralLuckyDrawGoingMoreBinding) : RecyclerView.ViewHolder(binding.root)

    private fun showViewAnimation(byView: View) {
        val scaleAnimation = ScaleAnimation(
            1.2f, 1f, 1.2f, 1f,
            Animation.RELATIVE_TO_SELF, 0.5f,
            Animation.RELATIVE_TO_SELF, 0.5f
        )
        scaleAnimation.duration = 300
        byView.startAnimation(scaleAnimation)
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<LuckyDrawResponse.DataBean>) {
        items.apply {
            clear()
            addAll(data)
        }
        showItems.apply {
            clear()
            repeat(items.size) {
                add(false)
            }
        }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setShowData(data: Int) {
        showItems[data] = true
        notifyItemChanged(data)
    }
}