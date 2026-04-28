package com.sisyphe.market.view.adapter

import android.content.Context
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.view.BookListCardView
import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.sisyphe.gaea.entity.read.ArticleRecommendCardInfo
import com.sisyphe.gaea.entity.read.ArticleShowImgInfo

/**
 * 商品详情-发现-书单适配器
 */
class ProductDiscoverBookIndexAdapter(context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val mDatas = mutableListOf<ArticleListInfo>()
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(BookListCardView(parent.context))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = mDatas[position]
        if (holder is ViewHolder) {
            holder.view.apply {
                val data = ArticleRecommendCardInfo(
                    goodsCount = 0,
                    showImgDTO = ArticleShowImgInfo(listImg = item.showImgDTO?.listImg!!),
                    description = item.description,
                    title = item.title,
                    articleId = item.articleId
                )
                build(
                    hasInteractiveData = false,
                    articleRecommendCardInfo = data,
                    cleanMargin = true,
                    viewWidth = 316,
                    coverSizeEnums = BookListCardView.CoverSizeEnums.M,
                    coverBg = BookListCardView.CoverBg.GRAY,
                    sourceFrom = "商品详情书单tab",
                    onItemClickListener = object : BookListCardView.OnItemClickListener {
                        override fun click(articleId: String) {
                        }
                    })
                start()
            }
        }
    }

    override fun getItemCount() = mDatas.size

    fun setData(datas: MutableList<ArticleListInfo>) {
        mDatas.clear()
        mDatas.addAll(datas)
        notifyDataSetChanged()
    }

    inner class ViewHolder(val view: BookListCardView) : RecyclerView.ViewHolder(view)
}