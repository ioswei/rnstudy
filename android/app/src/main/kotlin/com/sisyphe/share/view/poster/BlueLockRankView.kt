package com.sisyphe.share.view.poster

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.mobile.databinding.LibShareItemBlueLockRankBinding
import com.sisyphe.mobile.databinding.LibShareLayoutBlueLockRankBinding
import com.sisyphe.share.entity.poster.PosterBlueLockRankShareData
import com.sisyphe.share.entity.remote.RankData
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class BlueLockRankView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibShareLayoutBlueLockRankBinding.inflate(LayoutInflater.from(context), this, true)

    private var rankDataList: List<RankData>? = null
    private var posterShareTracker: PosterBlueLockRankShareData? = null

    private val mAdapter = RankAdapter()

    init {
        layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)

        binding.libShareLayoutBlueLockRankContent.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mAdapter
        }
    }

    fun getOverlayViewDeclaration(): View {
        return binding.libShareLayoutBlueLockRankGaussianBg
    }

    fun render(posterShareTracker: PosterBlueLockRankShareData) {
        this.posterShareTracker = posterShareTracker
        rankDataList = posterShareTracker.data
        bindData()
    }

    private fun bindData() {
        rankDataList?.let { mAdapter.bindData(it.toMutableList()) }

        binding.libShareLayoutBlueLockRankBottomView.apply {
            setRqcode(qrUrl = posterShareTracker?.shareUrl ?: "", descrip = "参与主题活动")
        }
    }

}

class RankAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<RankData>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return MyViewHolder(LibShareItemBlueLockRankBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
//        val item = items[position]
//        if (holder is MyViewHolder) {
//            holder.binding.libShareItemBlueLockRankIndex.apply {
//                setTextSize(TypedValue.COMPLEX_UNIT_DIP, if (position < 9) {
//                    26f
//                } else {
//                    22f
//                })
//                text = "${position + 1}"
//            }
//            holder.binding.libShareItemBlueLockRankTicket.apply {
//                val mLayoutParams = this.layoutParams as ConstraintLayout.LayoutParams
//                mLayoutParams.horizontalWeight = (item.percentage.toFloat() / 100f)
//                this.layoutParams = mLayoutParams
//                text = formatNumberWithoutCurrency(item.num.toLong())
//            }
//            holder.binding.libShareItemBlueLockRankTicketEmpty.apply {
//                val mLayoutParams = this.layoutParams as ConstraintLayout.LayoutParams
//                mLayoutParams.horizontalWeight = 1f - (item.percentage.toFloat() / 100f)
//                this.layoutParams = mLayoutParams
//            }
//            holder.binding.libShareItemBlueLockRankName.apply {
//                var name = ""
//                item.roleInfo.forEach { role ->
//                    name = name + role.name + " &"
//                }
//                text = if (name.length > 2) name.substring(0, name.length - 2) else name
//            }
//            holder.binding.libShareItemBlueLockRankPartnerLeft.apply {
//                item.roleInfo.getOrNull(0)?.let {
//                    loadSrcImage(it.img)
//                } ?: run {
////                    loadSrcImage(R.mipmap.lib_share_ic_blue_lock_rank_left)
//                }
//            }
//            holder.binding.libShareItemBlueLockRankPartnerRight.apply {
//                item.roleInfo.getOrNull(1)?.let {
//                    loadSrcImage(it.img)
//                } ?: run {
////                    loadSrcImage(R.mipmap.lib_share_ic_blue_lock_rank_right)
//                }
//            }
//        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    private class MyViewHolder(val binding: LibShareItemBlueLockRankBinding) : RecyclerView.ViewHolder(binding.root)

    @SuppressLint("NotifyDataSetChanged")
    fun bindData(data: MutableList<RankData>) {
        items.apply {
            clear()
            addAll(data)
        }
        notifyDataSetChanged()
    }

    private fun formatNumberWithoutCurrency(amount: Long): String {
        val symbols = DecimalFormatSymbols(Locale.getDefault()).apply {
            groupingSeparator = ','
        }
        val formatter = DecimalFormat("#,###", symbols)
        return formatter.format(amount)
    }

}