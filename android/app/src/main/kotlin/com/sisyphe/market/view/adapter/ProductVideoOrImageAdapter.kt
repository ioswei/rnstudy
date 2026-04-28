package com.sisyphe.market.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketAdapterItemVideoOrImageBinding

/**
 * 商品详情-视频和图片适配器
 */
class ProductVideoOrImageAdapter(
    context: Context,
    private val blockJump: (BannerMediaEntity, Int) -> Unit
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val mDatas = arrayListOf<BannerMediaEntity>()

    var appShowUrl: String = ""  //商品封面图


    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketAdapterItemVideoOrImageBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = mDatas[position]
        if (holder is ViewHolder) {
            item.run {
                if (mediaType == 2) {
                    holder.binding.libMarketAdapterProductDetailCover.loadSrcImage(
                        url = mediaUrl ?: "",
                        errorResource = R.mipmap.lib_framework_pld_banner_square,
                        placeResource = R.mipmap.lib_framework_pld_banner_square
                    )
                    holder.binding.libMarketAdapterProductDetailPlayer.visibility = View.GONE
                } else {
                    val picEntity = mDatas.firstOrNull { 2 == it.mediaType }

                    holder.binding.libMarketAdapterProductDetailCover.loadSrcImage(
                        url = if (true == picEntity?.mediaUrl?.isNotEmpty()) picEntity.mediaUrl ?: "" else appShowUrl,
                        errorResource = R.drawable.lib_market_product_video_default_bg,
                        placeResource = R.drawable.lib_market_product_video_default_bg
                    )
                    holder.binding.libMarketAdapterProductDetailPlayer.visibility = View.VISIBLE
                }
            }
            holder.binding.root.setRepeatClickListener {
                blockJump.invoke(item, position)
            }
        }
    }

    override fun getItemCount(): Int = mDatas.size

    fun setData(datas: ArrayList<BannerMediaEntity>) {
        mDatas.clear()
        mDatas.addAll(datas)
        notifyDataSetChanged()
    }


    inner class ViewHolder(val binding: LibMarketAdapterItemVideoOrImageBinding) :
        RecyclerView.ViewHolder(binding.root)
}