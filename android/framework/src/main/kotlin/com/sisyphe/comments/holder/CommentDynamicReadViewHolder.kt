package com.sisyphe.comments.holder

import android.annotation.SuppressLint
import android.content.Context
import android.os.Bundle
import android.view.View
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsItemCommentDynamicReadBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.timeStampToFormat
import java.io.Serializable


class CommentDynamicReadViewHolder(
    val mContext: Context,
    var binding: LibCommentsItemCommentDynamicReadBinding
) : RecyclerView.ViewHolder(binding.root) {

    private var bookExtractCommentEntity: BookExtractCommentEntity? = null

    /**
     * 绑定对象
     */
    @SuppressLint("SetTextI18n")
    fun bindData(entity: BookExtractCommentEntity, clickBlock: ((CommentBookExtractViewHolder.ClickType, BookExtractCommentEntity) -> Unit)) {
        entity.reviewUser?.let {
            binding.libCommentsItemCommentDynamicReadUser.apply {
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
        val dynamicReadEntity = entity.readTrendsInfo
        binding.libCommentsItemCommentDynamicReadContent.apply {
            visibility = if (dynamicReadEntity?.activityTitle?.isNotEmpty() == true) {
                text = dynamicReadEntity.remarks
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libCommentsItemCommentDynamicReadPoint.apply {
            text = "在 ${dynamicReadEntity?.seat} 读书"
            visibility = if (dynamicReadEntity?.seat.isNullOrEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
        binding.libCommentsItemCommentDynamicReadLabel.apply {
            text = ("# " + dynamicReadEntity?.activityTitle)
            visibility = if (dynamicReadEntity?.activityTitle.isNullOrEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }
        }
        binding.libCommentsItemCommentDynamicReadCover.apply {
            val mLayoutParams = layoutParams
            getPicWH(dynamicReadEntity?.trendsImage ?: "") { whList ->
                if (whList.size > 1) {
                    if (whList[0] > whList[1]) {
                        mLayoutParams.width = screenWidth - 32f.roundPx()
                        mLayoutParams.height = (whList[1].toFloat() / whList[0].toFloat() * (screenWidth - 32f.roundPx())).toInt()
                    } else if (whList[0] < whList[1]) {
                        mLayoutParams.width = (whList[0].toFloat() / whList[1].toFloat() * 200f.roundPx()).toInt()
                        mLayoutParams.height = 200f.roundPx()
                    } else {
                        mLayoutParams.width = 200f.roundPx()
                        mLayoutParams.height = 200f.roundPx()
                    }
                } else {
                    mLayoutParams.width = 200f.roundPx()
                    mLayoutParams.height = 200f.roundPx()
                }
                layoutParams = mLayoutParams
                this.loadSrcImage(
                    url = dynamicReadEntity?.trendsImage ?: "",
                    errorResource = R.drawable.lib_comments_video_comment_pld,
                    placeResource = R.drawable.lib_comments_video_comment_pld
                )
            }
            setRepeatClickListener {
                showPic(mutableListOf(dynamicReadEntity?.trendsImage ?: ""))
            }
        }
        binding.libCommentsItemCommentDynamicReadBook.apply {
            visibility = if (dynamicReadEntity?.goodsInfo == null) {
                View.GONE
            } else {
                View.VISIBLE
            }
            dynamicReadEntity?.goodsInfo?.let { setBookData(it) }
            setClickBlock { goodsEntity ->
                jumpGoodsDetails(spuCode = goodsEntity.spuCode)
            }
        }
        binding.libCommentsItemCommentDynamicReadTime.apply {
            text = timeStampToFormat(dynamicReadEntity?.createTime ?: 0, "yyyy-MM-dd HH:mm:ss")
        }
        binding.libCommentsItemCommentDynamicReadIp.apply {
            text = "来自  ${dynamicReadEntity?.ipRegion ?: ""}"
            visibility = if (!dynamicReadEntity?.ipRegion.isNullOrEmpty()) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    /**
     * 显示大图
     */
    private fun showPic(picUrlList: MutableList<String>) {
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