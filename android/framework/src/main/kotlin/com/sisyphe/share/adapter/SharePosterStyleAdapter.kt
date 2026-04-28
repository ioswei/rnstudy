package com.sisyphe.share.adapter

import android.content.Context
import android.graphics.Bitmap
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PagePosterType
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.view.BaseSharePosterView
import com.sisyphe.share.view.BookParkPublishView
import com.sisyphe.share.view.ShareActivityBooksView
import com.sisyphe.share.view.ShareActivityCulturalView
import com.sisyphe.share.view.ShareActivityDynamicH5View
import com.sisyphe.share.view.ShareActivityReadDynamicView
import com.sisyphe.share.view.ShareActivityView
import com.sisyphe.share.view.ShareAnniversaryMaterialMedalView
import com.sisyphe.share.view.ShareAnniversaryMedalView
import com.sisyphe.share.view.ShareBookCommentDetailView
import com.sisyphe.share.view.ShareBookCommentSingleView
import com.sisyphe.share.view.ShareBookDigestSingleView
import com.sisyphe.share.view.ShareBookExtractDetailView
import com.sisyphe.share.view.ShareBookExtractListView
import com.sisyphe.share.view.ShareBooksView
import com.sisyphe.share.view.ShareCalendarOneView
import com.sisyphe.share.view.ShareCalendarThreeView
import com.sisyphe.share.view.ShareCalendarTwoView
import com.sisyphe.share.view.ShareCommentAllView
import com.sisyphe.share.view.ShareCommentSingleView
import com.sisyphe.share.view.ShareGoodOneView
import com.sisyphe.share.view.ShareGoodTwoView
import com.sisyphe.share.view.ShareHeavyView
import com.sisyphe.share.view.ShareNoBottomView
import com.sisyphe.share.view.ShareStationeryOneView
import com.sisyphe.share.view.ShareStationeryTwoView
import com.sisyphe.share.view.ShareUserMedalView
import com.sisyphe.share.view.ShareUserView
import com.sisyphe.share.view.ShareVideoView


/**
 *分享海报样式-adapter
 * @param styleCount 海报样式  默认为3种
 */
class SharePosterStyleAdapter(
    val mContext: Context?,
    val posterType: PagePosterType,
    var styleCount: Int = 3,
    var data: ShareObject? = null,
    var qrcodeBitmap: Bitmap? = null,
    private val block: (posterBitmap: PosterBitmapEntity) -> Unit
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var todayImageUrl: String? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            0 -> when (posterType) {
                PagePosterType.PAGE_TYPE_POSTER_CALENDAR -> {
                    //惜福阅历样式1
                    ShareCommonViewHolder(ShareCalendarOneView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_GOOD -> {
                    //书籍
                    ShareCommonViewHolder(ShareGoodOneView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_NO_BOTTOM -> {
                    //单海报样式
                    ShareCommonViewHolder(ShareNoBottomView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_STATIONERY -> {
                    //文创
                    ShareCommonViewHolder(ShareStationeryOneView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_BOOKS -> {
                    //书单-主图样式
                    ShareCommonViewHolder(ShareBooksView(context = parent.context, posterType = ShareBooksView.PosterType.HOME_BOOK, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_MULTI_BOOKS -> {
                    //书单-多书样式
                    ShareCommonViewHolder(ShareBooksView(context = parent.context, posterType = ShareBooksView.PosterType.MULTI_BOOKS, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_BOOKS_HEAVY -> {
                    //书单-重磅
                    ShareCommonViewHolder(ShareHeavyView(context = parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_BOOK_COMMENT_SINGLE -> {
                    //单条书评
                    ShareCommonViewHolder(ShareBookCommentSingleView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_VIDEO -> {
                    //视频
                    ShareCommonViewHolder(ShareVideoView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_ACTIVITY -> {
                    //文化活动
                    ShareCommonViewHolder(ShareActivityView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_BOOK_DIGEST_SINGLE -> {
                    //单条书摘
                    ShareCommonViewHolder(ShareBookDigestSingleView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_BOOK_COMMENT_DETAIL -> {
                    //书评详情
                    ShareCommonViewHolder(ShareBookCommentDetailView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_COMMENT_SINGLE -> {
                    //单条评论
                    ShareCommonViewHolder(ShareCommentSingleView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_COMMENT_ALL -> {
                    //单条评论
                    ShareCommonViewHolder(ShareCommentAllView(context = parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_BOOK_EXTRACT_DETAIL -> {
                    //书摘详情
                    ShareCommonViewHolder(ShareBookExtractDetailView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_BOOK_EXTRACT_LIST -> {
                    //书摘列表
                    ShareCommonViewHolder(ShareBookExtractListView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_USER -> {
                    //个人主页
                    ShareCommonViewHolder(ShareUserView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_MEDAL -> {
                    //勋章
                    ShareCommonViewHolder(ShareUserMedalView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MEDAL -> {
                    // 30周年虚拟勋章
                    ShareCommonViewHolder(ShareAnniversaryMedalView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_MATERIAL_MEDAL -> {
                    // 30周年实物勋章
                    ShareCommonViewHolder(ShareAnniversaryMaterialMedalView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_BOOKS -> {
                    //4.23活动书单分享
                    ShareCommonViewHolder(ShareActivityBooksView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_READ_DYNAMIC -> {
                    //4.23活动阅读动态
                    ShareCommonViewHolder(ShareActivityReadDynamicView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_ACTIVITY_DYNAMIC_H5 -> {
                    //4.23活动 H5
                    ShareCommonViewHolder(ShareActivityDynamicH5View(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_BOOKS_ACTIVITY_TYPE -> {
                    //书单活动类型
                    ShareCommonViewHolder(ShareActivityCulturalView(context = parent.context, posterType = ShareActivityCulturalView.PosterType.HOME_BOOK, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_ANNIVERSARY_BOOK_PARK_PUBLISH -> {
                    //好书公园出版社
                    ShareCommonViewHolder(BookParkPublishView(context = parent.context, block = block))
                }
            }

            1 -> when (posterType) {
                PagePosterType.PAGE_TYPE_POSTER_CALENDAR -> {
                    //惜福阅历样式2
                    ShareCommonViewHolder(ShareCalendarTwoView(parent.context, block = block))
                }

                PagePosterType.PAGE_TYPE_POSTER_GOOD -> {
                    //书籍
                    ShareCommonViewHolder(ShareGoodTwoView(parent.context, block = block))
                }

                else -> {
                    ShareCommonViewHolder(ShareStationeryTwoView(parent.context, block = block))
                }
            }

            2 -> when (posterType) {
                PagePosterType.PAGE_TYPE_POSTER_CALENDAR -> {
                    //惜福阅历样式3
                    ShareCommonViewHolder(ShareCalendarThreeView(parent.context, block = block))
                }

                else -> {
                    ShareCommonViewHolder(ShareCalendarThreeView(parent.context, block = block))
                }
            }

            else -> {
                ShareCommonViewHolder(ShareCalendarThreeView(parent.context, block = block))
            }
        }
    }

    override fun getItemCount() = styleCount

    fun setTodayImageUrl(todayImageUrl: String? = null) {
        this.todayImageUrl = todayImageUrl
        notifyDataSetChanged()
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is ShareCommonViewHolder<*> -> {
                when (holder.mItemView) {
                    is ShareCalendarTwoView -> holder.mItemView.setData(data = data, qrcodeBitmap, todayImageUrl)
                    else -> holder.mItemView.setData(data = data, qrcodeBitmap)
                }
            }
        }
    }

    inner class ShareCommonViewHolder<T : BaseSharePosterView>(val mItemView: T) : RecyclerView.ViewHolder(mItemView)

}