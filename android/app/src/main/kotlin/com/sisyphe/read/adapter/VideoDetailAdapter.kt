package com.sisyphe.read.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.appendAuthorName
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.gaea.pojo.read.entity.VideoArticleBean
import com.sisyphe.gaea.pojo.read.entity.VideoBaseBean
import com.sisyphe.gaea.pojo.read.entity.VideoBrowseEntity
import com.sisyphe.gaea.pojo.read.entity.VideoPersonBean
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibReadVideoDetailAuthorInfoBinding
import com.sisyphe.mobile.databinding.LibReadVideoDetailBottomItemBinding
import com.sisyphe.mobile.databinding.LibReadVideoDetailCommentItemBinding
import com.sisyphe.mobile.databinding.LibReadVideoDetailMoreArticleItemBinding
import com.sisyphe.mobile.databinding.LibReadVideoDetailMoreVideoItemBinding
import com.sisyphe.mobile.databinding.LibReadVideoDetailPersonageItemBinding
import com.sisyphe.mobile.databinding.LibReadVideoDetailProductItemBinding
import com.sisyphe.mobile.databinding.LibReadVideoDetailVideoItemBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.covertStandPlayTime
import com.sisyphe.toolkit.toast
import java.util.Locale


class VideoDetailAdapter(val block: ((VideoJump, GoodsEntity?) -> Unit)? = null) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var sourceName: String = "视频详情页"

    private var context: Context? = null
    val mBeans = mutableListOf<Any>()
    var commentNum: Int = 0
    private var authorClickBlock: ((UserEntity) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        return when (viewType) {
            0 -> {
                VideoHolder(
                    LibReadVideoDetailVideoItemBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            1 -> {
                PersonageHolder(
                    LibReadVideoDetailPersonageItemBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            2 -> {
                ProductHolder(
                    LibReadVideoDetailProductItemBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            3 -> {
                CommentHolder(
                    LibReadVideoDetailCommentItemBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            4 -> {
                MoreVideoHolder(
                    LibReadVideoDetailMoreVideoItemBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            5 -> {
                MoreArticleHolder(
                    LibReadVideoDetailMoreArticleItemBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            6 -> {
                AuthorInfoHolder(
                    LibReadVideoDetailAuthorInfoBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            -1 -> {
                BottomHolder(
                    LibReadVideoDetailBottomItemBinding.inflate(
                        LayoutInflater.from(parent.context),
                        parent,
                        false
                    )
                )
            }

            else -> {
                EmptyViewHolder(View(parent.context))
            }
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (mBeans.size == 0) {
            return
        }
        val entity = mBeans[position]

        //是否显示标题
        val isShowTitle = if (position != 0) {
            val previousEntity = mBeans[position - 1]
            entity::class != previousEntity::class
        } else {
            false
        }
        //是否显示分割线
        val isLastCurrentItem = if (position + 1 < mBeans.size) {
            val nextEntity = mBeans[position + 1]
            entity::class != nextEntity::class
        } else {
            false
        }

        when (holder) {
            is VideoHolder -> {
                entity as VideoBaseBean
                if (position < (mBeans.size - 1)) {
                    if (mBeans[position + 1] is UserEntity || mBeans[position + 1] is CommentBean) {
                        holder.binding.libReadVideoDetailVideoItemDivide.visibility = View.GONE
                    } else {
                        holder.binding.libReadVideoDetailVideoItemDivide.visibility = View.VISIBLE
                    }
                } else {
                    holder.binding.libReadVideoDetailVideoItemDivide.visibility = View.GONE
                }

                videoUI2Top(holder, entity)
            }

            is PersonageHolder -> {
                entity as VideoPersonBean

                if (isShowTitle) {
                    holder.binding.libReadVideoDetailPersonageItemBar.visibility = View.VISIBLE
                } else {
                    holder.binding.libReadVideoDetailPersonageItemBar.visibility = View.GONE
                }

                if (isLastCurrentItem) {
                    holder.binding.libReadVideoDetailPersonageItemDiv.visibility = View.VISIBLE
                } else {
                    holder.binding.libReadVideoDetailPersonageItemDiv.visibility = View.GONE
                }

                personageUI(holder, entity)
            }

            is ProductHolder -> {
                entity as GoodsEntity

                if (isShowTitle) {
                    holder.binding.libReadVideoDetailProductItemBar.visibility = View.VISIBLE
                } else {
                    holder.binding.libReadVideoDetailProductItemBar.visibility = View.GONE
                }

                productUI(holder = holder, entity = entity)
                holder.binding.libReadVideoDetailProductItemDivide.apply {
                    visibility = if (mBeans.size > (position + 1) && mBeans[position + 1] is GoodsEntity) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                }
            }

            is CommentHolder -> {
                entity as CommentBean

                holder.binding.libReadVideoDetailCommentItemView.apply {
                    setData(
                        commentNum = commentNum,
                        comments = entity.commentEntities
                    )
                    setClickBlock {
                        block?.invoke(VideoJump.TYPE_ALL_COMMENT, null)
                    }
                }
                holder.binding.libReadVideoDetailCommentItemView.setData(
                    commentNum = commentNum,
                    comments = entity.commentEntities
                )
//                holder.binding.libReadVideoDetailCommentItemDiv.apply {
//                    visibility = if (entity.commentEntities.size > 0) {
//                        View.VISIBLE
//                    } else {
//                        View.GONE
//                    }
//                }

            }

            is MoreVideoHolder -> {
                entity as VideoBaseBean

                if (isShowTitle) {
                    holder.binding.libReadVideoDetailMoreVideoItemBar.visibility = View.VISIBLE
                } else {
                    holder.binding.libReadVideoDetailMoreVideoItemBar.visibility = View.GONE
                }

                holder.binding.libReadVideoDetailMoreVideoItemBarDiv.apply {
                    visibility = if (mBeans.size > (position + 1) && mBeans[position + 1] is VideoArticleBean) {
                        View.VISIBLE
                    } else {
                        View.INVISIBLE
                    }
                }
                moreVideoUI(holder = holder, entity = entity)
            }

            is AuthorInfoHolder -> {
//                if (position < (mBeans.size - 1)) {
//                    if (mBeans[position + 1] is CommentBean) {
//                        holder.binding.libReadVideoDetailAuthorInfoDivide.visibility = View.GONE
//                    } else {
//                        holder.binding.libReadVideoDetailAuthorInfoDivide.visibility = View.VISIBLE
//                    }
//                } else {
//                    holder.binding.libReadVideoDetailAuthorInfoDivide.visibility = View.GONE
//                }
                holder.binding.libReadVideoDetailAuthorInfoDivide.visibility = View.VISIBLE
                holder.binding.libReadVideoDetailAuthorInfoUser.apply {
                    setTitleParams(
                        nameTypeface = Typeface.BOLD
                    )
                    setDescribeParams(
                        describeTextColor = Color.parseColor("#7A7A7A"),
                        describeShowType = 1
                    )
                    bindData(
                        entity as UserEntity
                    ) { type, entity ->
                        if (type == 0) {
                            authorClickBlock?.invoke(entity)
                        }
                    }
                }
            }

            is MoreArticleHolder -> {
                entity as VideoArticleBean

                if (isShowTitle) {
                    var isVideos = false
                    mBeans.forEach {
                        if (it is VideoBaseBean && it.isRecommend) {
                            isVideos = true
                        }
                    }
                    if (isVideos) {
                        holder.binding.libReadVideoDetailMoreArticleItemTopBar.visibility = View.GONE
                        holder.binding.libReadVideoDetailMoreArticleItemBar.visibility =
                            View.VISIBLE
                    } else {
                        holder.binding.libReadVideoDetailMoreArticleItemTopBar.visibility = View.VISIBLE
                        holder.binding.libReadVideoDetailMoreArticleItemBar.visibility =
                            View.GONE
                    }

                } else {
                    holder.binding.libReadVideoDetailMoreArticleItemBar.visibility = View.GONE
                }

                holder.binding.libReadVideoDetailMoreArticleItemBarDiv.apply {
                    visibility = if (mBeans.size > (position + 1) && mBeans[position + 1] is VideoArticleBean) {
                        View.GONE
                    } else {
                        View.VISIBLE
                    }
                }

                moreArticleUI(holder, entity)
            }

            is BottomHolder -> {

            }
        }

    }

    override fun getItemCount(): Int {
        return mBeans.size
    }

    override fun getItemViewType(position: Int): Int {
        val entity = mBeans[position]

        return if (entity is VideoPersonBean) {
            //人物
            1
        } else if (entity is GoodsEntity) {
            //相关好物
            2
        } else if (entity is CommentBean) {
            //评论
            3
        } else if (entity is VideoBaseBean) {
            if (!entity.isRecommend) {
                //基础视频信息
                0
            } else {
                //推荐视频
                4
            }
        } else if (entity is VideoArticleBean) {
            //推荐文章
            5
        } else if (entity is UserEntity) {
            //作者信息
            6
        } else {
            //空布局
            -1
        }
    }

    //顶部视频信息UI
    @SuppressLint("SetTextI18n")
    private fun videoUI2Top(holder: VideoHolder, entity: VideoBaseBean) {
        holder.binding.libReadVideoDetailVideoItemTitle.text = entity.videoTitle
        holder.binding.libReadVideoDetailVideoItemDesc.text = entity.videoDescribe
        holder.binding.libReadVideoDetailVideoItemDate.text = entity.firstReleaseTime
        val count = if (entity.playCount > 9999) {
            entity.playCount.toFloat() / 10000f
        } else {
            entity.playCount.toFloat()
        }
        val lessVal = count.toString().substringAfter(".").toInt()
        val countUnit = if (entity.playCount > 9999) {
            "w次播放"
        } else {
            "次播放"
        }
        if (lessVal > 0) {
            holder.binding.libReadVideoDetailVideoItemCount.text =
                String.format(Locale.CHINA, "%.1f", count) + countUnit
        } else {
            holder.binding.libReadVideoDetailVideoItemCount.text = "${count.toInt()}$countUnit"
        }
    }

    //人物作者信息UI
    private fun personageUI(holder: PersonageHolder, entity: VideoPersonBean) {
        holder.binding.libReadVideoDetailPersonageItemContentTitle.text = entity.personageName
        holder.binding.libReadVideoDetailPersonageItemContentDesc.text = entity.describe
        if (entity.personageType == "1") {
            holder.binding.libReadVideoDetailPersonageItemContentMore.visibility = View.VISIBLE
        } else {
            holder.binding.libReadVideoDetailPersonageItemContentMore.visibility = View.INVISIBLE
        }

        val drawable = ResourcesCompat.getDrawable(
            holder.binding.libReadVideoDetailPersonageItemContentMoreAvatar.resources,
            R.drawable.lib_framework_man,
            null
        )

        drawable?.let {
            holder.binding.libReadVideoDetailPersonageItemContentMoreAvatar.loadSrcImage(
                url = entity.personageImgUrl,
                errorDrawable = it,
                placeDrawable = it,
                isCircleCrop = true
            )
        }

        holder.binding.libReadVideoDetailPersonageItemContentMore.setRepeatClickListener {
            // 跳转作者详情页
            ARouter.getInstance().build(Router.ActivityScope.authorDetail)
                .withString(CommonConstant.BundleKey.AUTHOR_CODE, entity.personageId)
                .navigation()
        }
    }

    //相关好物商品
    @SuppressLint("SetTextI18n")
    private fun productUI(holder: ProductHolder, entity: GoodsEntity) {
        val spuType = entity.spuType

        //作者、出版社、sku
        holder.binding.libReadVideoDetailProductItemProAuthor.visibility = View.GONE
        holder.binding.libReadVideoDetailProductItemProPublisher.visibility = View.GONE
        holder.binding.libReadVideoDetailProductItemProSelectCategory.visibility = View.GONE

        //购物车、预售购买、缺货
        holder.binding.libReadVideoDetailProductItemProBtnOut.visibility = View.GONE
        holder.binding.libReadVideoDetailProductItemProBtnPresale.visibility = View.GONE
        holder.binding.libReadVideoDetailProductItemProBtnShoppingCart.visibility = View.GONE

        holder.binding.libReadVideoDetailProductItemProCoverImage.apply {
            setImageUrl(
                url = entity.appImgUrl,
                localDrawableRes = null,
                spuType = spuType
            )
            setShowStyleTwo(spuType)
        }
        holder.binding.libReadVideoDetailProductItemProCoverImage.setShowPresale(entity.spuAdvanceSale > 0)
        holder.binding.libReadVideoDetailProductItemProTitle.apply {
            text = entity.appShowName
            maxLines = if (spuType == 3) 1 else 2
        }
        if (spuType == 1 || spuType == 4) {
            //书
            holder.binding.libReadVideoDetailProductItemProAuthor.visibility = View.VISIBLE
            holder.binding.libReadVideoDetailProductItemProPublisher.visibility = View.VISIBLE

            holder.binding.libReadVideoDetailProductItemProAuthor.text =
                entity.authorAdapter.appendAuthorName()
            holder.binding.libReadVideoDetailProductItemProPublisher.text = entity.pressName
        } else if (spuType == 3) {
            //文创
            holder.binding.libReadVideoDetailProductItemProSelectCategory.visibility =
                View.GONE
        }
        if (spuType == 1 || spuType == 4) {
            holder.binding.libReadVideoDetailProductItemProPrice.text = String.format(Locale.CHINA, "%.2f", entity.salePrice)
        } else if (spuType == 3) {
            val minSalePrice = String.format(Locale.CHINA, "%.2f", entity.minSalePrice)
            val maxSalePrice = String.format(Locale.CHINA, "%.2f", entity.maxSalePrice)
            holder.binding.libReadVideoDetailProductItemProPrice.text = if (minSalePrice == maxSalePrice) {
                minSalePrice
            } else {
                "$minSalePrice - $maxSalePrice"
            }
        }
        // 活动标签
        ProductActivityUtil.setProductActivities(
            holder.binding.libReadVideoDetailProductItemFlowTag,
            entity.goodsActivityDTOS
        )

        if (entity.ifSoldOut == true) {
            //缺货（按钮）
            holder.binding.libReadVideoDetailProductItemProBtnOut.visibility = View.VISIBLE
        }
//        else if (entity.spuAdvanceSale > 0) {
//            //预售
//            holder.binding.libReadVideoDetailProductItemProBtnPresale.visibility = View.VISIBLE
//            holder.binding.libReadVideoDetailProductItemProBtnPresaleName.text = "预售购买"
//            holder.binding.libReadVideoDetailProductItemProBtnPresaleName.setTextColor(android.graphics.Color.parseColor("#046626"))
//            holder.binding.libReadVideoDetailProductItemProBtnPresaleArrow.setImageResource(R.drawable.lib_read_ic_arrow_right_blue)
//        }
//        else if (entity.onSaleStatus == 0) {
//            //即将开售
//            holder.binding.libReadVideoDetailProductItemProBtnPresale.visibility = View.VISIBLE
//            holder.binding.libReadVideoDetailProductItemProBtnPresaleName.text = "即将开售"
//            holder.binding.libReadVideoDetailProductItemProBtnPresaleName.setTextColor(android.graphics.Color.parseColor("#D7A462"))
//            holder.binding.libReadVideoDetailProductItemProBtnPresaleArrow.setImageResource(R.drawable.lib_read_ic_arrow_right_orange)
//        }
        else {
            //正常
            holder.binding.libReadVideoDetailProductItemProBtnShoppingCart.visibility = View.VISIBLE
        }

        holder.binding.libReadVideoDetailProductItemProBtnShoppingCart.setRepeatClickListener {
            //加入购物车，调起sku选择框
            val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
            if (token.isEmpty()) {
                context?.let { LoginJumpUtils.oneKeyLogin(it) }
            } else if (entity.ifExpired == true) {
                context?.toast("商品已下架")
            } else {
                // 加入购物车
                block?.invoke(VideoJump.TYPE_ADD_SHOPPING, entity)
            }
        }

        holder.binding.libReadVideoDetailProductItemProBtnPresale.setRepeatClickListener {
            // 商品详情
            jumpGoodsDetails(spuCode = entity.spuCode, sourceFrom = sourceName)
        }

        holder.binding.libReadVideoDetailProductItemBarOneKey.setRepeatClickListener {
            // 一键加购
            block?.invoke(VideoJump.TYPE_ONEKEY_SHOPPING, null)
        }

        holder.itemView.setRepeatClickListener {
            jumpGoodsDetails(spuCode = entity.spuCode, sourceFrom = sourceName)
        }
    }

    //更多推荐视频
    @SuppressLint("SetTextI18n")
    private fun moreVideoUI(holder: MoreVideoHolder, entity: VideoBaseBean) {
        val playTime = covertStandPlayTime(entity.videoDuration)

        val count = if (entity.playCount > 9999) {
            entity.playCount.toFloat() / 10000f
        } else {
            entity.playCount.toFloat()
        }
        val lessVal = count.toString().substringAfter(".").toInt()
        val countUnit = if (entity.playCount > 9999) {
            "w次播放"
        } else {
            "次播放"
        }

        holder.binding.libReadVideoDetailMoreVideoItemCoverImage.loadSrcImage(
            url = entity.videoImgUrl,
            errorResource = R.drawable.lib_comments_video_comment_pld,
            placeResource = R.drawable.lib_comments_video_comment_pld,
            radius = 4,
        )
        holder.binding.libReadVideoDetailMoreVideoItemTime.text = playTime
        holder.binding.libReadVideoDetailMoreVideoItemTitle.text = entity.videoTitle
        holder.binding.libReadVideoDetailMoreVideoItemDate.text = entity.firstReleaseTime
        if (lessVal > 0) {
            holder.binding.libReadVideoDetailMoreVideoItemCount.text = String.format(Locale.CHINA, "%.1f", count) + countUnit
        } else {
            holder.binding.libReadVideoDetailMoreVideoItemCount.text = "${count.toInt()}$countUnit"
        }

        holder.binding.libReadVideoDetailMoreVideoItemBar.setOnClickListener {/*什么都不做*/ }
        holder.itemView.setRepeatClickListener {
            ARouter.getInstance().build(Router.ActivityScope.videoDetail)
                .withString(CommonConstant.BundleKey.VIDEO_ID, entity.videoId)
                .navigation()
        }
    }

    //更多推荐文章
    @SuppressLint("SetTextI18n")
    private fun moreArticleUI(holder: MoreArticleHolder, entity: VideoArticleBean) {
        holder.binding.libReadVideoDetailMoreArticleItemTitle.text = entity.title
        holder.binding.libReadVideoDetailMoreArticleItemDesc.text = entity.description
        holder.binding.libReadVideoDetailMoreArticleItemCount.text = "${entity.goodsCount}本"

        holder.binding.libReadVideoDetailMoreArticleItemCoverImage.loadSrcImage(
            url = entity.img,
            errorResource = R.mipmap.lib_framework_pld_book_corner,
            placeResource = R.mipmap.lib_framework_pld_book_corner,
            radius = 4
        )

        holder.itemView.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.bookListDetail)
                .withString(CommonConstant.BundleKey.PRODUCT_SOURCE_FROM, "视频详情页")
                .withString(CommonConstant.Args.ARTICLE_ID, entity.articleId)
                .navigation()
        }
    }

    /**
     * 设置适配器数据
     */
    fun setData(beanInfos: MutableList<Any>, commentNum: Int) {
        this.commentNum = commentNum
        //添加到底文案
        beanInfos.add(BottomBean())
        mBeans.addAll(beanInfos)
        notifyItemRangeChanged(0, mBeans.size)
    }

    /**
     * 更新视频浏览数
     */
    fun updateVideoBrowse(videoBrowseBeans: MutableList<VideoBrowseEntity>) {
        var count = 0
        var updateIndex = 0
        mBeans.forEachIndexed { index, any ->
            //排除第一个顶部当前视频对象（仅更新更多视频列表的浏览次数）
            if (index != 0) {
                if (any is VideoBaseBean) {
                    if (count == 0) {
                        updateIndex = index
                    }
                    ++count
                    videoBrowseBeans.forEach {
                        if (any.videoId == it.videoId && it.videoId != "") {
                            any.playCount = it.viewNum
                        }
                    }
                }
            }
        }
        if (updateIndex > 0) {
            notifyItemRangeChanged(updateIndex, count)
        }
    }

    fun setAuthorClickBlock(authorClickBlock: ((UserEntity) -> Unit)) {
        this.authorClickBlock = authorClickBlock
    }

    /**
     * 跟新视频作者信息
     */
    fun updateAuthorInfo(authorInfo: UserEntity) {
        var authorIndex = -1
        mBeans.forEachIndexed { index, any ->
            if (any is UserEntity) {
                authorIndex = index
            }
        }
        if (authorIndex >= 0) {
            mBeans[authorIndex] = authorInfo
            notifyItemChanged(authorIndex)
        }
    }

    inner class VideoHolder(val binding: LibReadVideoDetailVideoItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class PersonageHolder(val binding: LibReadVideoDetailPersonageItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class ProductHolder(val binding: LibReadVideoDetailProductItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class CommentHolder(val binding: LibReadVideoDetailCommentItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class MoreVideoHolder(val binding: LibReadVideoDetailMoreVideoItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class MoreArticleHolder(val binding: LibReadVideoDetailMoreArticleItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class AuthorInfoHolder(val binding: LibReadVideoDetailAuthorInfoBinding) :
        RecyclerView.ViewHolder(binding.root)

    inner class BottomHolder(val binding: LibReadVideoDetailBottomItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    //空卡片
    inner class EmptyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView)

    //评论数据由于自定义模块组件，单独封装类
    data class CommentBean(val commentEntities: MutableList<CommentEntity>)

    data class BottomBean(val showName: String = "- 到底了 -")

    enum class VideoJump {
        /**
         * 一键加购
         */
        TYPE_ONEKEY_SHOPPING,

        /**
         * 购物车
         */
        TYPE_ADD_SHOPPING,

        /**
         * 全部评论
         */
        TYPE_ALL_COMMENT,
    }
}