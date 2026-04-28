package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.response.LuckyDrawRecordResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityIntegralLuckyDrawJackpotRoolItemBinding

/**
 * 积分活动中奖记录滚动显示
 */
class IntegralLuckDrawJackpotRollAdapter(private val mRecordCarouselBeans: MutableList<LuckyDrawRecordResponse.DataBean>) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var context: Context? = null


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        val itemBinding = LibUserActivityIntegralLuckyDrawJackpotRoolItemBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(itemBinding)
    }

    @SuppressLint("Range")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (mRecordCarouselBeans.size <= 0) return
        val index = position % mRecordCarouselBeans.size

        if (holder is ViewHolder && index < mRecordCarouselBeans.size) {
            val recordCarouselBeans = mRecordCarouselBeans[index]
            val imageUrl = recordCarouselBeans.userImgUrl
            var name = recordCarouselBeans.userNickname
            val prizeName = recordCarouselBeans.prizeName
            val userDisabled = recordCarouselBeans.userDisabled

            //holder.binding.libUserActivityIntegralLuckyDrawJackpotRoolItemAvatar.load(imageUrl)
            holder.binding.libUserActivityIntegralLuckyDrawJackpotRoolItemNameName.setBackgroundResource(
                Color.parseColor("#00000000")
            )
            holder.binding.libUserActivityIntegralLuckyDrawJackpotRoolItemNameName.setTextColor(
                Color.parseColor("#000000")
            )
            if (userDisabled) {
                name = "用户已注销"
                holder.binding.libUserActivityIntegralLuckyDrawJackpotRoolItemAvatar.setImageResource(
                    R.drawable.lib_framework_ic_cancel_head_two
                )
                holder.binding.libUserActivityIntegralLuckyDrawJackpotRoolItemNameName.setBackgroundResource(
                    R.drawable.lib_user_shape_gray_radius_logoff
                )
                holder.binding.libUserActivityIntegralLuckyDrawJackpotRoolItemNameName.setTextColor(
                    Color.parseColor("#999999")
                )
            } else {
                holder.binding.libUserActivityIntegralLuckyDrawJackpotRoolItemAvatar.loadSrcImage(
                    url = imageUrl ?: "",
                    placeResource = R.drawable.lib_framework_man,
                    errorResource = R.drawable.lib_framework_man,
                )
            }
            holder.binding.libUserActivityIntegralLuckyDrawJackpotRoolItemNameName.text = name
            holder.binding.libUserActivityIntegralLuckyDrawJackpotRoolItemNameValue.text = "\"$prizeName\""
        }
    }

    override fun getItemCount(): Int {
        return Int.MAX_VALUE
    }

    inner class ViewHolder(var binding: LibUserActivityIntegralLuckyDrawJackpotRoolItemBinding) :
        RecyclerView.ViewHolder(binding.root)

}