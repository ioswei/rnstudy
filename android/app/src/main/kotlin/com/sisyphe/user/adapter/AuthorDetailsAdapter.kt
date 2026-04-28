package com.sisyphe.user.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.ViewTreeObserver
import android.view.animation.Animation
import android.view.animation.Transformation
import android.widget.TextView
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ProductViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkAdapterNoDataBinding
import com.sisyphe.framework.databinding.LibFrameworkAdapterNoMoreDataBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.read.ArticleListInfo
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibAccountAdapterAuthorDetailArticleBinding
import com.sisyphe.mobile.databinding.LibAccountAdapterAuthorDetailGoodsListBinding
import com.sisyphe.mobile.databinding.LibAccountAdapterAuthorDetailPrizeBinding
import com.sisyphe.mobile.databinding.LibAccountAdapterAuthorDetailTagBinding
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class AuthorDetailsAdapter @Inject constructor(
    @ActivityContext private val context: Context,
    private val fragmentManager: FragmentManager,
    var productViewModel: ProductViewModel,
    var shoppingCartViewModel: ShoppingCartViewModel,
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<Any>()

    var authorInfo: AuthorBean? = null

    var isNoMoreData: Boolean = false

    private var mParent: RecyclerView? = null

    override fun getItemViewType(position: Int): Int {
        return if (items.size == 0) {
            ITEM_NO_DATA
        } else if (items.size != 0 && items.size == position) {
            ITEM_NO_MORE_DATA
        } else {
            when {
                items[position] is AuthorDetailsTagEntity -> {
                    ITEM_TYPE_TAG
                }

                items[position] is MutableList<*> -> {
                    when {
                        (items[position] as MutableList<*>).size > 0 && (items[position] as MutableList<*>)[0] is GoodsEntity -> ITEM_TYPE_GOODS_LIST
                        else -> -1
                    }
                }

                items[position] is ArticleListInfo -> {
                    ITEM_TYPE_ARTICLE
                }

                items[position] is AuthorPrizeEntity -> {
                    ITEM_TYPE_PRIZE
                }

                else -> -1
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mParent = parent as RecyclerView
        return when (viewType) {
            ITEM_TYPE_GOODS_LIST -> GoodsListViewHolder(
                LibAccountAdapterAuthorDetailGoodsListBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            ITEM_TYPE_ARTICLE -> ArticleViewHolder(
                LibAccountAdapterAuthorDetailArticleBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            ITEM_TYPE_PRIZE -> PrizeViewHolder(
                LibAccountAdapterAuthorDetailPrizeBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            ITEM_TYPE_TAG -> TagViewHolder(
                LibAccountAdapterAuthorDetailTagBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )

            ITEM_NO_DATA -> NoDataViewHolder(
                LibFrameworkAdapterNoDataBinding.inflate(
                    LayoutInflater.from(
                        parent.context
                    ), parent, false
                )
            )

            else -> NoMoreDataViewHolder(
                LibFrameworkAdapterNoMoreDataBinding.inflate(
                    LayoutInflater.from(
                        parent.context
                    ), parent, false
                )
            )
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (getItemViewType(position)) {
            ITEM_TYPE_TAG -> (holder as TagViewHolder).setData(items[position] as AuthorDetailsTagEntity)
            ITEM_TYPE_PRIZE -> (holder as PrizeViewHolder).setData(items[position] as AuthorPrizeEntity)
            ITEM_TYPE_GOODS_LIST -> (holder as GoodsListViewHolder).setData(items[position] as MutableList<GoodsEntity>)
            ITEM_TYPE_ARTICLE -> (holder as ArticleViewHolder).setData(items[position] as ArticleListInfo)
        }
    }

    override fun getItemCount(): Int {
        return if (items.size > 0) {
            if (isNoMoreData) {
                items.size + 1
            } else {
                items.size
            }
        } else {
            items.size + 1
        }
    }

    private inner class TagViewHolder(val binding: LibAccountAdapterAuthorDetailTagBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(item: AuthorDetailsTagEntity) {
            binding.libAccountAdapterAuthorDetailTagContent.text = item.title
            if (item.describe.isNullOrEmpty()) {
                binding.libAccountAdapterAuthorDetailTagDescribe.visibility = View.GONE
            } else {
                binding.libAccountAdapterAuthorDetailTagDescribe.apply {
                    visibility = View.VISIBLE
                    text = item.describe
                }
            }
            binding.libAccountAdapterAuthorDetailTagDescribe.setRepeatClickListener {
                if (item.title == "图书") {
                    ARouter.getInstance()
                        .build(Router.ActivityScope.authorGoods)
                        .withParcelable(CommonConstant.BundleKey.AUTHOR_INFO, authorInfo)
                        .navigation()
                }
            }
        }
    }

    private inner class PrizeViewHolder(val binding: LibAccountAdapterAuthorDetailPrizeBinding) :
        RecyclerView.ViewHolder(binding.root) {

        private var mLineHeight: Int = 0

        fun setData(item: AuthorPrizeEntity) {
            binding.libAccountAdapterAuthorDetailPrizeContent.let {
                it.viewTreeObserver.addOnPreDrawListener(object :
                    ViewTreeObserver.OnPreDrawListener {
                    override fun onPreDraw(): Boolean {
                        it.viewTreeObserver.removeOnPreDrawListener(this)
                        if (item.isFold == null) {
                            mLineHeight = it.height / it.maxLines
                            binding.libAccountAdapterAuthorDetailPrizeFold.visibility =
                                if (it.lineCount > 3) {
                                    View.VISIBLE
                                } else {
                                    View.GONE
                                }
                            item.isFold = true
                        }
                        return false
                    }
                })
            }
            binding.libAccountAdapterAuthorDetailPrizeFold.apply {
                if (item.isFold == false) {
                    binding.libAccountAdapterAuthorDetailPrizeContent.maxLines = 1000
                    isSelected = true
                    text = "收起"
                } else {
                    binding.libAccountAdapterAuthorDetailPrizeContent.maxLines = 3
                    isSelected = false
                    text = "展开"
                }
                setOnClickListener {
                    if (isSelected) {
                        item.isFold = true
                        isSelected = false
                        text = "展开"
                    } else {
                        item.isFold = false
                        isSelected = true
                        text = "收起"
                    }
                    setTextViewFold(
                        binding.libAccountAdapterAuthorDetailPrizeContent,
                        mLineHeight,
                        3,
                        item.isFold ?: false
                    )
                }
            }
            binding.libAccountAdapterAuthorDetailPrizeContent.text = item.content
        }

        private fun setTextViewFold(
            mView: TextView,
            mLineHeight: Int,
            foldLine: Int,
            isFold: Boolean
        ) {
            val isFoldHeight = foldLine * mLineHeight
            val noFoldHeight = mView.lineCount * mLineHeight
            mView.clearAnimation();  //清除动画
            val tempHeight = if (isFold) {
                isFoldHeight - noFoldHeight
            } else {
                noFoldHeight - isFoldHeight
            }
            val startHeight = if (isFold) {
                noFoldHeight
            } else {
                isFoldHeight
            }
            val animation: Animation = object : Animation() {
                /**
                 * nterpolatedTime 为当前动画帧对应的相对时间，值总在0-1之间
                 */
                override fun applyTransformation(interpolatedTime: Float, t: Transformation?) {
                    // 原始长度+高度差*（从0到1的渐变）即表现为动画效果
                    mView.height = (startHeight + (tempHeight * interpolatedTime)).toInt()
                }
            }
            animation.duration = 200
            mView.startAnimation(animation)
        }
    }

    private inner class GoodsListViewHolder(val binding: LibAccountAdapterAuthorDetailGoodsListBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(item: MutableList<GoodsEntity>) {
            val mAdapter = AuthorDetailsGoodsAdapter(context, fragmentManager, productViewModel, shoppingCartViewModel)
            binding.libAccountAdapterAuthorDetailGoodsListContent.apply {
                if (adapter == null) {
                    layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
                    adapter = mAdapter
                    isNestedScrollingEnabled = false
                    setPadding(8f.roundPx(), 0, 0, 0)
                }
            }
            mAdapter.authorInfo = authorInfo
            mAdapter.setData(item)
        }
    }

    private inner class ArticleViewHolder(val binding: LibAccountAdapterAuthorDetailArticleBinding) :
        RecyclerView.ViewHolder(binding.root) {
        fun setData(item: ArticleListInfo) {
            val coverImages: List<String>? =
                item.articleShowImgDTOS?.filter { it.showChannel == "LIST" }?.let {
                    if (it.isNotEmpty()) {
                        it[0].image.split(",")
                    } else {
                        null
                    }
                }
            var coverImageUrl = ""
            if (!coverImages.isNullOrEmpty()) {
                coverImageUrl = coverImages[0]
            }
            ResourcesCompat.getDrawable(context.resources, R.mipmap.lib_framework_pld_product, null)?.let {
                binding.libAccountAdapterAuthorDetailArticleCoverImage.loadSrcImage(
                    url = coverImageUrl,
                    placeDrawable = it,
                    errorDrawable = it,
                    radius = 4
                )
            }

            binding.libAccountAdapterAuthorDetailArticleTitle.text = item.title
            binding.libAccountAdapterAuthorDetailArticleDescription.text = item.description
            binding.libAccountAdapterAuthorDetailArticleProductCount.apply {
                text = String.format("%s本", item.goodsTotal ?: 0)
                visibility = if ((item.goodsTotal ?: 0) > 0) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }

            binding.root.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.bookListDetail)
                    .withString(CommonConstant.Args.ARTICLE_ID, item.articleId)
                    .withString(CommonConstant.BundleKey.PRODUCT_SOURCE_FROM, "作者页")
                    .navigation()
            }
        }
    }

    private inner class NoMoreDataViewHolder(binding: LibFrameworkAdapterNoMoreDataBinding) :
        RecyclerView.ViewHolder(binding.root)

    private inner class NoDataViewHolder(binding: LibFrameworkAdapterNoDataBinding) :
        RecyclerView.ViewHolder(binding.root) {
        init {
            val mParams = binding.libFrameworkAdapterNoDataFailed.layoutParams
            mParams.height = mParent?.measuredHeight?.let {
                it - 64f.roundPx()
            } ?: ViewGroup.LayoutParams.WRAP_CONTENT
            binding.libFrameworkAdapterNoDataFailed.layoutParams = mParams
        }
    }

    @SuppressLint("NotifyDataSetChanged")
    fun setData(data: MutableList<Any>? = null) {
        items.clear()
        data?.let { items.addAll(it) }
        notifyDataSetChanged()
    }

    @SuppressLint("NotifyDataSetChanged")
    fun addData(data: MutableList<Any>? = null) {
        data?.let {
            items.addAll(it)
            notifyDataSetChanged()
        }
    }

    /**
     * 标签分类
     */
    data class AuthorDetailsTagEntity(
        val title: String? = null,
        val describe: String? = null,
    )

    /**
     * 获奖记录
     */
    data class AuthorPrizeEntity(
        var content: String? = null,
        /**
         * 是否折叠
         */
        var isFold: Boolean? = null,
    )

    companion object {
        const val ITEM_TYPE_TAG = 0
        const val ITEM_TYPE_PRIZE = 1
        const val ITEM_TYPE_GOODS_LIST = 2
        const val ITEM_TYPE_ARTICLE = 3
        const val ITEM_NO_MORE_DATA = 4
        const val ITEM_NO_DATA = 5
    }
}