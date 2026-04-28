package com.sisyphe.mobile.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.trackLambda
import com.sisyphe.gaea.entity.GoodsSimilarityEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LayoutSimilarityItemBinding
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class SimilarityAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val dataList = mutableListOf<GoodsSimilarityEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LayoutSimilarityItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int {
        return dataList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder && dataList.size > position) {
            val data = dataList[position]
            holder.mViewBinding.activitySimilarityItemCover.loadSrcImage(
                url = data.appImgUrl,
                placeResource = R.mipmap.lib_framework_ic_book_right_angle_default,
                errorResource = R.mipmap.lib_framework_ic_book_right_angle_default
            )
            holder.mViewBinding.activitySimilarityItemTitle.text = data.appShowName
            holder.mViewBinding.activitySimilarityItemDiff.text = data.recommendedReasonDesc

            holder.mViewBinding.root.setRepeatClickListener {
                similarityItemClickTrack(spuCode = data.spuCode, showName = data.appShowName, position = position + 1)
                jumpGoodsDetails(
                    spuCode = data.spuCode,
                    sourceFrom = "找相似",
                )
            }
        }
    }

    fun setData(list: MutableList<GoodsSimilarityEntity>) {
        dataList.addAll(list)
        notifyDataSetChanged()
    }

    inner class ViewHolder(val mViewBinding: LayoutSimilarityItemBinding) :
        RecyclerView.ViewHolder(mViewBinding.root)


    /**
     * 埋点上报
     * 商品找相似弹窗商品卡片点击
     * 用户点击商品找相似弹窗内任一卡片时上报
     */
    private fun similarityItemClickTrack(spuCode: String, showName: String, position: Int) {
        trackLambda("GoodsSimilarityRequest") {
            buildJsonObject {
                put("GoodsSpuCode", spuCode)
                put("GoodsSpuName", showName)
                put("DisplaySortNo", position)
            }
        }
    }
}