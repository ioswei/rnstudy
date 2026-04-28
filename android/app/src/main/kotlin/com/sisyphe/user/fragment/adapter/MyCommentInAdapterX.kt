package com.sisyphe.user.fragment.adapter

import android.content.Context
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.comments.view.CommentTextView
import com.sisyphe.framework.BaseAdapter
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.IncludeCommentNameUtils
import com.sisyphe.framework.view.CommentVideoView
import com.sisyphe.framework.view.ThumpUpCommentCollectMoreView
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.TimeUtil
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.ui.util.getHeavyDetail
import com.sisyphe.mobile.databinding.LibCommentsItemMyCommentInXBinding
import com.sisyphe.user.view.BookCommentView
import com.sisyphe.user.view.BookReviewView

/**
 * 评论-碎片
 */
class MyCommentInAdapterX(
    mData: MutableList<CommentEntity>?,
    var context: Context,
    val isShowIp: Boolean,
    private val blockTools: (CommentEntity, Int, Int) -> Unit
) : BaseAdapter<CommentEntity, RecyclerView.ViewHolder>(mData, context) {

    var showNum: Int? = 0

    var backgroundColor = Color.parseColor("#FFFFFFFF")

    // 从哪个界面进入 0：其它 1：点赞 2：个人主页点赞
    var comeFrom = 0

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            8 -> BookCommentViewHolder(BookCommentView(parent.context, comeFrom))  //书评item
            9 -> BookReviewViewHolder(BookReviewView(parent.context, comeFrom))  //书摘item
            else -> MyViewHolder(
                LibCommentsItemMyCommentInXBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
            )
        }
    }

    override fun getItemCount(): Int {
        return when {
            mData == null -> {
                0
            }

            (showNum ?: 0) > 0 && (mData?.size ?: 0) > (showNum ?: 0) -> {
                showNum ?: 0
            }

            else -> {
                mData?.size ?: 0
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return mData?.get(position)?.refType ?: 0
    }

    fun clear() {
        mData?.clear()
        notifyDataSetChanged()
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (holder) {
            is MyViewHolder -> {
                val item = mData?.get(position)
                holder.binding.libCommentsAdapterCancelLabel.root.visibility = View.GONE
                var mHeadUrl = item?.avatarUrl
                var mName = item?.name

                if (item?.status == "WRITE_OFF") {
                    /*用户注销*/
                    holder.binding.libCommentsAdapterCancelLabel.root.visibility = View.VISIBLE
                    mHeadUrl = ""
                    mName = ""
                }

                val userEntity = UserEntity(
                    avatarUrl = item?.avatarUrl,
                    status = item?.status ?: "NORMAL",
                    gender = item?.gender,
                    userIdentityInfoResponses = item?.userIdentityInfoResponses
                )
                holder.binding.libCommentsIvHead.apply {
                    bindData(userEntity)
                }
                holder.binding.libCommentsIcon.apply {
                    bindData(userEntity)
                }

                holder.binding.libCommentsTvUsername.apply {
                    text = mName
                }

                val returnStr = SpannableString(
                    "${
                        if ((item?.parentCode ?: "0") != "0") {
                            "回复："
                        } else {
                            ""
                        }
                    }${
                        if (item?.showStatus == 1) {
                            item.hideReason
                        } else {
                            item?.content
                        }
                    }"
                )
                returnStr.setSpan(
                    ForegroundColorSpan(
                        if (item?.showStatus == 1) {
                            Color.parseColor("#C1C1C1")
                        } else {
                            Color.parseColor("#333333")
                        }
                    ),
                    if ((item?.parentCode ?: "0") != "0") {
                        3
                    } else {
                        0
                    },
                    returnStr.length,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                holder.binding.libCommentsTvContent.setContentStr(returnStr)
                holder.binding.libCommentsTvContent.setOnClickSpanListener(object :
                    CommentTextView.OnClickSpanListener {
                    override fun onClickContent() {
                        holder.binding.libCommentsClItemContent.performClick()
                    }

                    override fun onClickUser(user: String) {
                    }

                    override fun onClickExpandAndColl(isExpand: Boolean): Boolean {
                        return true
                    }
                })
                holder.binding.libCommentsClSubject.apply {
                    visibility = View.VISIBLE
                    setRepeatClickListener {
                        holder.binding.libCommentsClItemContent.performClick()
                    }
                }
                holder.binding.libCommentsClSubjectVideo.visibility = View.GONE
                holder.binding.libCommentsClNoSubject.visibility = View.GONE
                holder.binding.libCommentsClNoSubject2.visibility = View.GONE
                holder.binding.tvCommentsTvSubjectTime.visibility = View.GONE
                if ((item?.parentCode ?: "0") == "0") {
                    holder.binding.libCommentsClItemCommentBy.visibility = View.GONE
                    holder.binding.libCommentsClSubjectAll.visibility = View.VISIBLE
                    if (item?.appCommentMainDTO != null && item.appCommentMainDTO?.show == true) {

                        holder.binding.libCommentsIvSubjectCover.apply {
                            val mLayoutParams = layoutParams as ConstraintLayout.LayoutParams
                            mLayoutParams.width = 28f.roundPx()
                            layoutParams = mLayoutParams
                        }
                        holder.binding.libCommentsIvSubjectCoverShadow.visibility = View.VISIBLE
                        holder.binding.libCommentsTvSubjectContent.maxLines = 1
                        holder.binding.libCommentsTvSubjectType.visibility = View.VISIBLE

                        when (item.appCommentMainDTO?.refType) {
                            1 -> {
                                // 文章
                                var url = ""
                                item.appCommentMainDTO?.articleShowImgDTO?.listImg?.let { img ->
                                    val imgList = img.split(",")
                                    if (imgList.isNotEmpty()) {
                                        url = imgList[0]
                                    }
                                }
                                holder.binding.libCommentsIvSubjectCover.apply {
                                    scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                                    loadSrcImage(
                                        url = url,
                                        placeResource = R.mipmap.lib_framework_ic_default_two,
                                        errorResource = R.mipmap.lib_framework_ic_default_two,
                                    )
                                }

                                holder.binding.libCommentsTvSubjectContent.text = item.appCommentMainDTO?.title
                                with(holder.binding.libCommentsTvSubjectType) {
                                    text = "文章"
                                    setTextColor(Color.parseColor("#FFD7A462"))
                                    background =
                                        ResourcesCompat.getDrawable(
                                            mContext.resources,
                                            R.drawable.lib_share_shape_comment_subject_type_two,
                                            null
                                        )
                                }
                            }

                            2 -> {
                                // 阅历
                                holder.binding.libCommentsIvSubjectCover.apply {
                                    scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                                    loadSrcImage(
                                        url = item.appCommentMainDTO?.goodsImg ?: "",
                                        placeResource = R.drawable.lib_comments_ic_subject_cover_calendar,
                                        errorResource = R.drawable.lib_comments_ic_subject_cover_calendar,
                                    )
                                }

                                holder.binding.tvCommentsTvSubjectTime.visibility = View.VISIBLE
                                holder.binding.tvCommentsTvSubjectTime.text = TimeUtil.getYMD(
                                    item.appCommentMainDTO?.calendarDate.toString().toLong(), 3
                                )
                                holder.binding.libCommentsTvSubjectContent.text =
                                    item.appCommentMainDTO?.title
                                with(holder.binding.libCommentsTvSubjectType) {
                                    text = "阅历"
                                    setTextColor(Color.parseColor("#046626"))
                                    background = ResourcesCompat.getDrawable(
                                        mContext.resources,
                                        R.drawable.lib_share_shape_comment_subject_type_one,
                                        null
                                    )
                                }
                            }

                            3 -> {
                                // 商品
                                holder.binding.libCommentsIvSubjectCover.apply {
                                    loadSrcImage(
                                        url = item.appCommentMainDTO?.goodsImg ?: "",
                                        placeResource = R.mipmap.lib_framework_ic_default_two,
                                        errorResource = R.mipmap.lib_framework_ic_default_two,
                                    )
                                    scaleType = android.widget.ImageView.ScaleType.FIT_CENTER
                                }

                                holder.binding.libCommentsTvSubjectContent.text =
                                    item.appCommentMainDTO?.title
                                with(holder.binding.libCommentsTvSubjectType) {
                                    text = "商品"
                                    setTextColor(Color.parseColor("#FFC50000"))
                                    background = ResourcesCompat.getDrawable(
                                        mContext.resources,
                                        R.drawable.lib_share_shape_comment_subject_type_three,
                                        null
                                    )
                                }
                            }

                            4 -> {
                                // 天地千问
                                holder.binding.libCommentsIvSubjectCover.apply {
                                    scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                                    loadSrcImage(R.drawable.lib_share_ic_subject_cover_listen_ask)
                                }

                                holder.binding.libCommentsTvSubjectContent.text =
                                    item.appCommentMainDTO?.title
                                with(holder.binding.libCommentsTvSubjectType) {
                                    background = ResourcesCompat.getDrawable(
                                        mContext.resources,
                                        R.drawable.lib_comments_shape_object_tag_bg_orenge,
                                        null
                                    )
                                    setTextColor(Color.parseColor("#FFDFA450"))
                                    text = "天地千问"
                                }
                            }

                            5 -> {
                                // 文化活动
                                holder.binding.libCommentsIvSubjectCover.apply {
                                    scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                                    loadSrcImage(
                                        url = item.appCommentMainDTO?.goodsImg ?: "",
                                        errorResource = R.mipmap.lib_framework_ic_default_two,
                                        placeResource = R.mipmap.lib_framework_ic_default_two,
                                    )
                                }

                                holder.binding.libCommentsTvSubjectContent.text =
                                    item.appCommentMainDTO?.title

                                with(holder.binding.libCommentsTvSubjectType) {
                                    text = "文化活动"
                                    setTextColor(Color.parseColor("#FFE1A953"))
                                    background =
                                        ResourcesCompat.getDrawable(
                                            mContext.resources,
                                            R.drawable.lib_share_shape_comment_subject_type_two,
                                            null
                                        )
                                }
                            }

                            6 -> {
                                // 作家详情
                                holder.binding.libCommentsIvSubjectCover.apply {
                                    scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                                    loadSrcImage(
                                        url = item.appCommentMainDTO?.goodsImg ?: "",
                                        errorResource = R.mipmap.lib_framework_ic_default_two,
                                        placeResource = R.mipmap.lib_framework_ic_default_two
                                    )
                                }
                                holder.binding.libCommentsIvSubjectCoverShadow.visibility =
                                    View.INVISIBLE
                                holder.binding.libCommentsTvSubjectContent.text =
                                    item.appCommentMainDTO?.title
                                with(holder.binding.libCommentsTvSubjectType) {
                                    text = "作者"
                                    setTextColor(Color.parseColor("#FFE1A953"))
                                    background =
                                        ResourcesCompat.getDrawable(
                                            mContext.resources,
                                            R.drawable.lib_share_shape_comment_subject_type_two,
                                            null
                                        )
                                }
                            }

                            7 -> {
                                /*视频卡片*/
                                holder.binding.libCommentsClSubjectVideo.apply {
                                    visibility = View.VISIBLE
                                    item.appCommentMainDTO?.review?.let { review ->
                                        bindData(review, CommentVideoView.ShowType.TYPE_ONE) {
                                            blockTools.invoke(item, OpreateType.TYPE_VIDEO_DETAIL.type, position)
                                        }
                                    }
                                }
                                holder.binding.libCommentsClSubject.visibility = View.GONE
                            }

                            15 -> {
                                /* 重磅 */
                                holder.binding.libCommentsIvSubjectCover.apply {
                                    val mLayoutParams = layoutParams as ConstraintLayout.LayoutParams
                                    mLayoutParams.width = 42f.roundPx()
                                    layoutParams = mLayoutParams
                                    scaleType = android.widget.ImageView.ScaleType.CENTER_CROP
                                    loadSrcImage(
                                        url = item.appCommentMainDTO?.resourceUrl ?: "",
                                        placeResource = R.mipmap.lib_framework_ic_default_two,
                                        errorResource = R.mipmap.lib_framework_ic_default_two
                                    )
                                }
                                holder.binding.libCommentsClSubject.setRepeatClickListener {
                                    ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                                        .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                                        .withString(CommonConstant.BundleKey.HYBRID_URL, getHeavyDetail(item.refId?.toInt() ?: 0))
                                        .navigation()
                                }
                                holder.binding.libCommentsIvSubjectCoverShadow.visibility = View.INVISIBLE
                                holder.binding.libCommentsTvSubjectContent.apply {
                                    text = item.appCommentMainDTO?.title
                                    maxLines = 2
                                }
                                holder.binding.libCommentsTvSubjectType.visibility = View.GONE
                            }
                        }
                    } else {
                        holder.binding.libCommentsClSubject.visibility = View.GONE
                        holder.binding.libCommentsClSubjectVideo.visibility = View.GONE
                        val hintStr = when (item?.refType) {
                            3 -> {
                                holder.binding.libCommentsClNoSubject.visibility = View.VISIBLE
                                "该商品已失效"
                            }

                            7 -> {
                                holder.binding.libCommentsClNoSubject2.visibility = View.VISIBLE
                                "该视频已被删除"
                            }

                            else -> {
                                holder.binding.libCommentsClNoSubject.visibility = View.VISIBLE
                                "该内容已被删除"
                            }
                        }
                        holder.binding.libCommentsTvNoSubjectContent.apply {
                            text = String.format("— ${if (item?.hideReason.isNullOrEmpty()) hintStr else item?.hideReason} —")
                        }
                        holder.binding.libCommentsTvNoSubjectContent2.apply {
                            text = String.format("— ${if (item?.hideReason.isNullOrEmpty()) hintStr else item?.hideReason} —")
                        }
                    }
                } else {
                    holder.binding.libCommentsClItemCommentBy.visibility = View.VISIBLE
                    holder.binding.libCommentsClSubjectAll.visibility = View.GONE
                    holder.binding.libCommentsClSubject.visibility = View.GONE
                    holder.binding.libCommentsClItemCommentBy.apply {
                        setTextColor(Color.parseColor("#7A7A7A"))
                        item?.parentDTO?.let { replayEntity ->
                            IncludeCommentNameUtils.getOfficialIconBitmap(
                                context = context,
                                url = replayEntity.attestationIconUrl
                            ) { mOfficialIcon ->
                                val replayUserName = IncludeCommentNameUtils.getShowStyleOneStr(
                                    mContext = context,
                                    entity = replayEntity,
                                    writeThemeColor = Color.parseColor("#7A7A7A"),
                                    textSize = 12,
                                    isEnableAttestation = false,
                                    endSeparator = " : ",
                                    officialIcon = mOfficialIcon,
                                )
                                text = replayUserName
                            }
                        }
                        append(
                            if (item?.parentDTO?.showStatus == 1) {
                                "${item.parentDTO?.hideReason}"
                            } else {
                                "${item?.parentDTO?.content}"
                            }
                        )
                        movementMethod = LinkMovementMethod.getInstance()
                        setRepeatClickListener {
                            if (item?.parentDTO?.showStatus == 1) {
                                context.toast(item.parentDTO?.hideReason)
                            } else {
                                holder.binding.libCommentsClItemContent.performClick()
                            }
                        }
                    }
                }
                if (position == itemCount - 1) {
                    holder.binding.libCommentsVDivide.visibility = View.INVISIBLE
                } else {
                    holder.binding.libCommentsVDivide.visibility = View.VISIBLE
                }

                if (comeFrom == 1 || comeFrom == 2) {
                    holder.binding.libCommentsTvTime.text =
                        item?.thumbUpTime?.let { String.format("%s 赞过", it) }
                            ?: ""
                } else {
                    holder.binding.libCommentsTvTime.text =
                        TimeUtil.getDateFromDate(item?.createTimeLong.toString(), "yyyy-MM-dd")
                }
                holder.binding.libCommentsTvAddress.apply {
                    text = String.format("来自%s", item?.ipAddress)
                    visibility = if (isShowIp && text != "来自") View.VISIBLE else View.GONE
                }
                holder.binding.libCommentsClItemContent.setBackgroundColor(backgroundColor)

                holder.binding.libCommentsClItemCommentOperate.apply {
                    bindClickBlock {
                        when (it) {
                            ThumpUpCommentCollectMoreView.ClickType.CLICK_THUMP_UP_SELECT,
                            ThumpUpCommentCollectMoreView.ClickType.CLICK_THUMP_UP_UNSELECT -> {
                                item?.let { it1 ->
                                    blockTools.invoke(
                                        it1,
                                        OpreateType.TYPE_COMMENT_THUMBS.type,
                                        position
                                    )
                                }
                            }

                            ThumpUpCommentCollectMoreView.ClickType.CLICK_MORE -> {
                                item?.let { it1 ->
                                    blockTools.invoke(
                                        it1,
                                        OpreateType.TYPE_COMMENT_MORE.type,
                                        position
                                    )
                                }
                            }

                            else -> {}
                        }
                    }
                    bindDataView(
                        isShowMore = (comeFrom != 2),
                        isShowThumpUp = (comeFrom != 2),
                    )
                    bindThumbUpData((item?.thumbsUp ?: 0), (item?.hasThumbsUp ?: 1) == 0, false)
                }
                holder.binding.libCommentsClItemContent.setRepeatClickListener {
                    if (item != null) {
                        if (item.refType == CommentRefType.REF_HEAVY.type) {
                            /* 重磅 */
                            ARouter.getInstance().build(Router.ActivityScope.activityWebActivity)
                                .withSerializable(CommonConstant.BundleKey.COME_FROM_INFO, CommonConstant.Scene.ACTIVITY_LINK)
                                .withString(CommonConstant.BundleKey.HYBRID_URL, getHeavyDetail(item.refId?.toInt() ?: 0, item.commentCode))
                                .navigation()
                        } else {
                            mViewClickListener?.onClick(
                                position,
                                item,
                                holder.binding.libCommentsClItemContent
                            )
                        }
                    }
                }
                holder.binding.libCommentsTvUsername.setRepeatClickListener {
                    if (item != null) {
                        mViewClickListener?.onClick(
                            position,
                            item,
                            holder.binding.libCommentsTvUsername
                        )
                    }
                }
                holder.binding.libCommentsIvHead.setRepeatClickListener {
                    if (item != null) {
                        mViewClickListener?.onClick(
                            position,
                            item,
                            holder.binding.libCommentsTvUsername
                        )
                    }
                }
                holder.itemView.setOnLongClickListener {
                    if (item != null) {
                        blockTools.invoke(
                            item,
                            OpreateType.TYPE_COMMENT_MORE.type,
                            position
                        )
                    }
                    false
                }
            }

            is BookReviewViewHolder -> (holder.itemView as BookReviewView).updateData(
                mData?.get(position),
                isShowIp
            ) { entity, type ->
                blockTools.invoke(entity, type, position)
            }

            is BookCommentViewHolder -> (holder.itemView as BookCommentView).updateData(
                mData?.get(position),
                isShowIp
            ) { entity, type ->
                blockTools.invoke(entity, type, position)
            }

        }
    }

    inner class MyViewHolder(val binding: LibCommentsItemMyCommentInXBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 版本1.9.0新增书摘 viewholder
     */
    inner class BookReviewViewHolder(itemView: BookReviewView) : RecyclerView.ViewHolder(itemView)

    /**
     * 版本1.9.0新增书评 viewholder
     */
    inner class BookCommentViewHolder(itemView: BookCommentView) : RecyclerView.ViewHolder(itemView)

    enum class OpreateType(val type: Int, val value: String) {
        TYPE_COMMENT_THUMBS(1, "点赞"),
        TYPE_COMMENT_MORE(2, "更多"),
        TYPE_COMMENT_DETAIL(3, "评论详情"),
        TYPE_BOOK_DIGEST_DETAIL(4, "书摘详情"),
        TYPE_BOOK_COMMENT_DETAIL(5, "书评详情"),
        TYPE_USER_PAGE(6, "用户个人主页"),
        TYPE_VIDEO_DETAIL(7, "视频详情")
    }
}