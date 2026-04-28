package com.sisyphe.market.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemNewBookProductBinding
import com.sisyphe.toolkit.px
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

/**
 * 分类找书商品适配器
 */
class MarketCategoryBookItemAdapter @Inject constructor(
    @ActivityContext private val context: Context,
    coverType: CoverType? = CoverType.RECTANGLE
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "商城页"
    var mCoverType = coverType

    private val mItems = mutableListOf<GoodsEntity>()

    var code: String? = ""  //分类编码
    var name: String? = ""  //分类名称

    fun setCoverType(type: CoverType) {
        mCoverType = type
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {

        return ViewHolder(
            LibMarketIndexAdapterItemNewBookProductBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int {
        return mItems.size
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (position >= mItems.size) {
            return
        }

        if (holder is ViewHolder) {
            //1.11.0本次依然走老流程，不做文创方形封面处理
            holder.binding.libMarketFragmentMainPickProductCover.apply {
                when (mCoverType) {
                    CoverType.SQUARE -> {
                        setWeight(120.px(), 120.px())
                    }

                    CoverType.CHILD -> {
                        setWeight(100.px(), 118.px())
                    }

                    else -> {
                        setWeight(94.px(), 144.px())
                    }
                }
            }


            val ivProductCover = holder.binding.libMarketFragmentMainPickProductCover
            val tvProductLabelModel = holder.binding.libMarketFragmentMainPickProductLabelModel
            val tvProductLabel = holder.binding.libMarketFragmentMainPickProductLabel

            val item = mItems[position]
            holder.binding.libMarketFragmentMainPickProductContentSmall.apply {
                update(item) { _, _ ->
                    //立即购买，需要时添加逻辑
                }
            }

            val imageUrl = item.appImgUrl
            val spuType = item.spuType //0书1非书
            val advName = item.operatorAdvertise //运营广告

            val tag = if (ivProductCover.tag == null) null else (ivProductCover.tag as String)
            if (tag != imageUrl) {
                ivProductCover.tag = imageUrl
                //设置图片
                ivProductCover.setImageUrl(
                    url = imageUrl,
                    local = null,
                    from = when (mCoverType) {
                        CoverType.CHILD -> {
                            1
                        }

                        CoverType.SQUARE -> {
                            3
                        }

                        else -> {
                            0
                        }
                    },
                    spuType = spuType
                )
            }
            //商城-文创及分类楼层，运营标签：人气、新品（标签已处理）
            item.spuSubjectTag?.let {
                ivProductCover.setShowOperateTag(
                    isShow = true,
                    tagBean = it
                )
            }
            //ivProductCover.setShowPresale(preSale != 0)

            // 商城首页-筛选分类-显示商品标签
            if (advName == null || "" == advName) {
                tvProductLabelModel.visibility = View.GONE
            } else {
                tvProductLabelModel.visibility = View.VISIBLE
                tvProductLabel.text = advName
            }
            jumpPage(holder = holder, item = item, position)
        }
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    private fun jumpPage(holder: ViewHolder, item: GoodsEntity, pos: Int) {
        val spuType = item.spuType //0书1非书
        val spuCode = item.spuCode
        holder.itemView.setRepeatClickListener {
            jumpGoodsDetails(
                spuCode = spuCode,
                sourceFrom = sourceName,
                isGift = 1 == item.openSearch
            )
        }
    }

    /**
     * 初始数据（会清楚列表数据，重新加入新的数据）
     */
    fun setData(items: MutableList<GoodsEntity>) {
        mItems.clear()
        mItems.addAll(items)
        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: LibMarketIndexAdapterItemNewBookProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    enum class CoverType(code: Int, alias: String) {
        RECTANGLE(1, "长方形"),
        SQUARE(2, "正方形"),
        CHILD(3, "少儿")
    }
}