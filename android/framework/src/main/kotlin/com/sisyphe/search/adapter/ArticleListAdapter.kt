package com.sisyphe.search.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibSearchAdapterArticleListBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.sisyphe.search.SearchSession
import com.sisyphe.framework.trackLambda
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.qualifiers.ActivityContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class ArticleListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList: MutableList<ArticleListInfo> by lazy { mutableListOf() }


    private var searchStr: String? = ""  //搜索关键词

    private var sourceFrom: String? = ""  //搜索来源

    private var abTestValue: String? = ""

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibSearchAdapterArticleListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    /**
     * 设置搜索关键词，用于埋点
     */
    fun setSearchStr(searchStr: String?) {
        this.searchStr = searchStr
    }

    /**
     * 设置搜索来源，用于埋点
     */
    fun setSourceFrom(sourceFrom: String?) {
        this.sourceFrom = sourceFrom
    }

    fun setAbTestValue(abTestValue: String?) {
        this.abTestValue = abTestValue ?: ""
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            var url = ""
            bean.showImgDTO?.listImg?.let { img ->
                val imgList = img.split(",")
                if (imgList.isNotEmpty()) {
                    url = imgList[0]
                }
            }

            holder.binding.libSearchAdapterArticleListCover.loadSrcImage(
                url = url,
                onResourceReady = { view, bitmap ->
                    val width = bitmap.width
                    val height = bitmap.height
                    if (width >= height) {
                        view.scaleType = ImageView.ScaleType.FIT_CENTER
                    } else {
                        view.scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                    view.setImageBitmap(bitmap)
                },
                onLoadCleared = { view ->
                    view.setImageResource(R.mipmap.lib_framework_pld_book_corner)
                    view.scaleType = ImageView.ScaleType.FIT_XY
                }
            )

            holder.binding.libSearchAdapterArticleListTitle.text = String.format("%s", bean.title)
            holder.binding.libSearchAdapterArticleListDescription.text = String.format("%s", bean.description)

            if ((bean.goodsCount ?: 0) > 0) {
                holder.binding.libSearchAdapterArticleListBookCount.text = String.format("%d本", bean.goodsCount)
                holder.binding.libSearchAdapterArticleListBookCount.visibility = View.VISIBLE
            } else {
                holder.binding.libSearchAdapterArticleListBookCount.visibility = View.GONE
            }

            holder.itemView.setRepeatClickListener {
                ARouter.getInstance().build(Router.ActivityScope.bookListDetail)
                    .withString(CommonConstant.Args.ARTICLE_ID, bean.articleId)
                    .withString(CommonConstant.BundleKey.PRODUCT_SOURCE_FROM, "搜索结果页")
                    .navigation()

                trackLambda("SearchResultPageSearchResultCardClick") {
                    buildJsonObject {
                        put("SearchWord", searchStr)
                        put("CurrentTab", "文章")
                        put("IsExistBestMatch", "否")
                        put("IsBestMatch", "否")
                        put("SearchResultType", "文章")
                        put("SearchResultCode", bean.articleId)
                        put("SearchResultName", bean.title)
                        put("DisplaySortNo", position + 1)
                        put("SearchSession", SearchSession.getSessionId(SearchSession.SearchClassType.NORM))
                        put("SearchRoutine", abTestValue)
                    }
                }
            }

            trackLambda("SearchResultPageSearchResultCardView") {
                buildJsonObject {
                    put("SearchWord", searchStr)
                    put("CurrentTab", "文章")
                    put("IsExistBestMatch", "否")
                    put("IsBestMatch", "否")
                    put("SearchResultType", "文章")
                    put("SearchResultCode", bean.articleId)
                    put("SearchResultName", bean.title)
                    put("DisplaySortNo", position + 1)
                    put("SearchSession", SearchSession.getSessionId(SearchSession.SearchClassType.NORM))
                    put("SearchRoutine", abTestValue)
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insertData(arrayList: MutableList<ArticleListInfo>) {
        this.arrayList.clear()
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    fun addData(arrayList: MutableList<ArticleListInfo>) {
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    inner class Holder(var binding: LibSearchAdapterArticleListBinding) : RecyclerView.ViewHolder(binding.root)

}