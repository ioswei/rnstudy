package com.sisyphe.comments.holder

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.comments.dialog.DynamicBookListAdapter
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsItemCommentDynamicBookListBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.timeStampToFormat
import java.io.Serializable

class CommentDynamicBookListViewHolder(
    val mContext: Context,
    var binding: LibCommentsItemCommentDynamicBookListBinding
) : RecyclerView.ViewHolder(binding.root) {

    private var mAdapter = DynamicBookListAdapter()

    private var bookExtractCommentEntity: BookExtractCommentEntity? = null

    /**
     * 绑定对象
     */
    @SuppressLint("SetTextI18n")
    fun bindData(entity: BookExtractCommentEntity, clickBlock: ((CommentBookExtractViewHolder.ClickType, BookExtractCommentEntity) -> Unit)) {
        entity.reviewUser?.let {
            binding.libCommentsItemCommentDynamicBookListUser.apply {
                setDescribeParams(
                    describeShowType = 2,
                    describeContent = "发布了${entity.getReviewTypeStr()}"
                )
                bindData(it) { type, _ ->
                    when (type) {
                        0 -> {
                            /* 关注按钮 */
                            clickBlock.invoke(CommentBookExtractViewHolder.ClickType.TYPE_FALLOW, entity)
                        }
                    }
                }
            }
        }

        bookExtractCommentEntity = entity
        val dynamicBookListEntity = entity.readBookInfo
        binding.libCommentsItemCommentDynamicBookListLabel.apply {
            text = "# " + dynamicBookListEntity?.activityTitle
            visibility = if (dynamicBookListEntity?.activityTitle.isNullOrEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
        binding.libCommentsItemCommentDynamicBookListContent.apply {
            visibility = if (dynamicBookListEntity?.remarks?.isNotEmpty() == true) {
                text = dynamicBookListEntity.remarks
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libCommentsItemCommentDynamicBookListCover.apply {
            dynamicBookListEntity?.bookListImage?.let {
                getPicWH(it) { wh ->
                    val mWidth = if ((dynamicBookListEntity.goodsInfos?.size ?: 0) < 2) {
                        112f.roundPx()
                    } else {
                        com.pocket.doraemon.screenWidth - 32f.roundPx()
                    }
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = mWidth
                    mLayoutParams.height = if (wh.size > 1) {
                        (wh[1].toFloat() / wh[0].toFloat() * mWidth).toInt()
                    } else {
                        mWidth
                    }
                    layoutParams = mLayoutParams

                    this.loadSrcImage(
                        url = dynamicBookListEntity.bookListImage,
                        placeResource = R.drawable.lib_comments_video_comment_pld,
                        errorResource = R.drawable.lib_comments_video_comment_pld
                    )
                }
            }

            setRepeatClickListener {
                val picUrlList = mutableListOf<String>()
                picUrlList.add(dynamicBookListEntity?.bookListImage ?: "")
                dynamicBookListEntity?.goodsInfos?.forEach { goodsEntity ->
                    picUrlList.add(goodsEntity.appImgUrl)
                }
                showPic(picUrlList, dynamicBookListEntity?.goodsInfos as ArrayList<GoodsEntity>)
            }
        }
        binding.libCommentsItemCommentDynamicBookListTitle.apply {
            text = "书单列表 (${dynamicBookListEntity?.goodsInfos?.size ?: 0})"
        }
        if (binding.libCommentsItemCommentDynamicBookListRecycler.adapter == null) {
            binding.libCommentsItemCommentDynamicBookListRecycler.apply {
                layoutManager = LinearLayoutManager(mContext)
                adapter = mAdapter
            }
        }
        dynamicBookListEntity?.goodsInfos?.let { mAdapter.setData(it) }
        binding.libCommentsItemCommentDynamicBookListTime.apply {
            text = timeStampToFormat(dynamicBookListEntity?.createTime ?: 0, "yyyy-MM-dd HH:mm:ss")
        }
        binding.libCommentsItemCommentDynamicBookListIp.apply {
            text = "来自  ${dynamicBookListEntity?.ipRegion ?: ""}"
            visibility = if (!dynamicBookListEntity?.ipRegion.isNullOrEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    /**
     * 显示大图
     */
    private fun showPic(picUrlList: MutableList<String>, productList: ArrayList<GoodsEntity>?) {
        val showPicList = mutableListOf<BannerMediaEntity>()
        picUrlList.forEach { item ->
            showPicList.add(BannerMediaEntity(item, 2))
        }
        val data = Bundle()
        data.putSerializable("picList", showPicList as Serializable)
        ARouter.getInstance()
            .build(Router.ActivityScope.showPic)
            .withBundle(CommonConstant.BundleKey.SHOW_PIC_LIST, data)
            .withInt(CommonConstant.BundleKey.PIC_INDICATOR_SHOW, 1)
            .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.ActivityScope.bookExtractActivity)
            .withParcelableArrayList(CommonConstant.BundleKey.PRODUCT_LIST, productList ?: arrayListOf())
            .navigation()
    }

    private fun getPicWH(picUrl: String, block: (MutableList<Int>) -> Unit) {
        val whList = mutableListOf<Int>()
        mContext.loadSrcImage(
            url = picUrl,
            onResourceReady = { bitmap ->
                whList.add(bitmap.width)
                whList.add(bitmap.height)
                block.invoke(whList)
            }
        )
    }

}