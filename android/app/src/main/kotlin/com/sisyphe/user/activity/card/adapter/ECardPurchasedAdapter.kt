package com.sisyphe.user.activity.card.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.gaea.entity.ECardListEntity
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterECardPurchasedBinding

/**
 * 已购电子卡
 */
class ECardPurchasedAdapter(private var mContext: Context? = null, private val clickBlock: ((ClickType, ECardListEntity) -> Unit?)) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<ECardListEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibUserAdapterECardPurchasedBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is MyViewHolder) {
            val item = items[position]
            holder.binding.libUserAdapterECardPurchasedCenterBinding.visibility = View.GONE
            holder.binding.libUserAdapterECardPurchasedCenterFriend.visibility = View.GONE
            holder.binding.libUserAdapterECardPurchasedCenterPresented.visibility = View.GONE
            holder.binding.libUserAdapterECardPurchasedCenterBound.visibility = View.GONE
            holder.binding.libUserAdapterECardPurchasedCenterPic.setCornerRadius(
                8f.roundPx().toFloat(), 8f.roundPx().toFloat(), 8f.roundPx().toFloat(), 8f.roundPx().toFloat()
            )
            holder.binding.libUserAdapterECardPurchasedCenterShadow.setBackgroundResource(R.drawable.lib_user_shape_gradient_transparent_gray)
            holder.binding.libUserAdapterECardPurchasedBottom.visibility = View.GONE
            holder.binding.libUserAdapterECardPurchasedCenterType.text = if (item.certificateDetailResVo?.cardType == "GIFT_CARD") {
                "西西弗礼品卡"
            } else {
                "西西弗阅读卡"
            }
            val cardBalance = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                item.topUpAmount?.toDouble() ?: 0.0, 2
            )
            holder.binding.libUserAdapterECardPurchasedTopTime.text = "购卡时间：${item.promiseTime}"
            holder.binding.libUserAdapterECardPurchasedTopMoney.text = "充值金额：${cardBalance}元"
            if (!item.certificateCode.isNullOrEmpty()) {
                with(holder.binding.libUserAdapterECardPurchasedCenterCardNum) {
                    text = String.format("%s", item.certificateCode?.desensitization())
                    visibility = View.VISIBLE
                }
            } else {
                holder.binding.libUserAdapterECardPurchasedCenterCardNum.visibility = View.GONE
            }
            when (item.certificateDetailResVo?.cardBinDingEnum) {
                "BIND_YOUR_SELF" -> {
                    /*已绑定*/
                    holder.binding.libUserAdapterECardPurchasedCenterBound.visibility = View.VISIBLE
                }

                "PRESENTED" -> {
                    /*已赠送*/
                    holder.binding.libUserAdapterECardPurchasedCenterPresented.visibility = View.VISIBLE
                    holder.binding.libUserAdapterECardPurchasedCenterPic.setCornerRadius(
                        8f.roundPx().toFloat(), 8f.roundPx().toFloat(), 0f, 0f
                    )
                    holder.binding.libUserAdapterECardPurchasedBottom.visibility = View.VISIBLE
                    var mHead = mContext?.resources?.let { ResourcesCompat.getDrawable(it, R.drawable.lib_framework_man, null) }
                    var mHeadUrl = item.certificateDetailResVo?.userInfoVo?.avatarUrl
                    var mName = item.certificateDetailResVo?.userInfoVo?.nickName
                    if ("WRITE_OFF" == item.certificateDetailResVo?.userInfoVo?.status) {
                        /*用户注销*/
                        mHead = mContext?.resources?.let { ResourcesCompat.getDrawable(it, R.drawable.lib_framework_ic_cancel_head, null) }
                        holder.binding.libUserAdapterECardPurchasedBottomName.visibility = View.INVISIBLE
                        holder.binding.libUserAdapterECardPurchasedCancelLabelCl.visibility = View.VISIBLE
                        mHeadUrl = ""
                        mName = ""
                    } else {
                        holder.binding.libUserAdapterECardPurchasedBottomName.visibility = View.VISIBLE
                        holder.binding.libUserAdapterECardPurchasedCancelLabelCl.visibility = View.GONE
                        if (item.certificateDetailResVo?.userInfoVo?.gender == "FEMALE") {
                            mHead = mContext?.resources?.let { ResourcesCompat.getDrawable(it, R.drawable.lib_framework_woman, null) }
                        }
                    }

                    mHead?.let {
                        holder.binding.libUserAdapterECardPurchasedBottomHead.loadSrcImage(
                            url = mHeadUrl ?: "",
                            placeDrawable = it,
                            errorDrawable = it
                        )
                    }

                    holder.binding.libUserAdapterECardPurchasedBottomName.let {
                        it.viewTreeObserver.addOnPreDrawListener(object :
                            ViewTreeObserver.OnPreDrawListener {
                            override fun onPreDraw(): Boolean {
                                it.viewTreeObserver.removeOnPreDrawListener(this)
                                holder.binding.libUserAdapterECardPurchasedBottomHead.apply {
                                    layoutParams = if (it.lineCount > 1) {
                                        val mLayoutParams: ConstraintLayout.LayoutParams = layoutParams as ConstraintLayout.LayoutParams
                                        mLayoutParams.setMargins(16f.roundPx(), 9f.roundPx(), 0, 9f.roundPx())
                                        mLayoutParams
                                    } else {
                                        val mLayoutParams: ConstraintLayout.LayoutParams = layoutParams as ConstraintLayout.LayoutParams
                                        mLayoutParams.setMargins(16f.roundPx(), 6f.roundPx(), 0, 6f.roundPx())
                                        mLayoutParams
                                    }
                                }
                                return false
                            }
                        })
                    }
                    holder.binding.libUserAdapterECardPurchasedBottomName.text = "好友 $mName 已收到你赠送的电子卡"
                    holder.binding.libUserAdapterECardPurchasedCenterShadow.setBackgroundResource(R.drawable.lib_user_shape_gradient_transparent_gray_two)
                }

                else -> {
                    holder.binding.libUserAdapterECardPurchasedCenterBinding.visibility = View.VISIBLE
                    holder.binding.libUserAdapterECardPurchasedCenterFriend.visibility = View.VISIBLE
                }
            }

            holder.binding.libUserAdapterECardPurchasedCenterPic.loadSrcImage(
                url = item.certificateDetailResVo?.frontImgAddr ?: "",
                placeResource = R.mipmap.lib_framework_card_pld,
                errorResource = R.mipmap.lib_framework_card_pld,
            )

            holder.binding.libUserAdapterECardPurchasedCenterBinding.setRepeatClickListener {
                clickBlock.invoke(ClickType.BINDING, item)
            }

            holder.binding.libUserAdapterECardPurchasedCenterFriend.setRepeatClickListener {
                clickBlock.invoke(ClickType.PRESENT, item)
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    class MyViewHolder(val binding: LibUserAdapterECardPurchasedBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 设置数据
     */
    @SuppressLint("NotifyDataSetChanged")
    fun setData(mData: MutableList<ECardListEntity>?) {
        items.apply {
            clear()
            mData?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    /**
     * 新增数据
     */
    @SuppressLint("NotifyDataSetChanged")
    fun addData(mData: MutableList<ECardListEntity>?) {
        items.apply {
            mData?.let { addAll(it) }
        }
        notifyDataSetChanged()
    }

    /**
     * 储值卡脱敏
     */
    private fun String.desensitization(): String {
        return if (2 == this.trim().length) {
            "*${substring(1, 2)}"
        } else if (this.trim().length in 3..6) {
            "${"*".repeat(this.trim().length - 2)}${substring(this.trim().length - 2, this.trim().length)}"
        } else if (this.trim().length > 6) {
            "${"*".repeat(this.trim().length - 4)}${substring(this.trim().length - 4, this.trim().length)}"
        } else {
            this
        }
    }

    enum class ClickType(val key: Int, val value: String) {
        BINDING(0, "绑定"),
        PRESENT(1, "赠送")
    }

}