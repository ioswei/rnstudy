package com.sisyphe.share.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.BaseAdapter
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibShareItemCommentStyleOneBinding
import com.sisyphe.framework.databinding.LibShareItemCommentStyleTwoBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.IncludeCommentNameUtils
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.toolkit.TimeUtil
import com.sisyphe.toolkit.roundPx

/**
 * 分享-全部评论
 */
class ShareCommentAllAdapter(mData: MutableList<CommentEntity>, context: Context) : BaseAdapter<CommentEntity, RecyclerView.ViewHolder>(mData, context) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == ITEM_TYPE_STYLE_TWO) {
            StyleTwoViewHolder(LibShareItemCommentStyleTwoBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else {
            StyleOneViewHolder(LibShareItemCommentStyleOneBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }

    override fun getItemCount(): Int {
        return mData?.size ?: 0
    }

    override fun getItemViewType(position: Int): Int {
        return if (mData?.get(position)?.commentLevel == "2") {
            ITEM_TYPE_STYLE_TWO
        } else {
            ITEM_TYPE_STYLE_ONE
        }
    }

    // 主页 0其他 4天地千问
    var themeType = 0

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val libShareItemCommentHead = when (holder) {
            is StyleOneViewHolder -> holder.binding.libShareItemCommentStyleOneHead
            is StyleTwoViewHolder -> holder.binding.libShareItemCommentStyleTwoHead
            else -> null
        }
        val libShareItemCommentName = when (holder) {
            is StyleOneViewHolder -> holder.binding.libShareItemCommentStyleOneName
//            is StyleTwoViewHolder -> holder.binding.libShareItemCommentStyleTwoName
            else -> null
        }
        // 小编觉得很赞
        val libCommentsItemCommentLabelEditorPraise = when (holder) {
            is StyleOneViewHolder -> holder.binding.libCommentsLabelEditorPraise
//            is StyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoName
            else -> null
        }
        // 置顶
        val libCommentsItemCommentLabelTop = when (holder) {
            is StyleOneViewHolder -> holder.binding.libCommentsLabelTop
//            is StyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoName
            else -> null
        }
        val libShareItemCommentContent = when (holder) {
            is StyleOneViewHolder -> holder.binding.libShareItemCommentStyleOneContent
            is StyleTwoViewHolder -> holder.binding.libShareItemCommentStyleTwoContent
            else -> null
        }
        val libShareItemCommentTime = when (holder) {
            is StyleOneViewHolder -> holder.binding.libShareItemCommentStyleOneTime
            is StyleTwoViewHolder -> holder.binding.libShareItemCommentStyleTwoTime
            else -> null
        }
        val libShareItemCommentAddress = when (holder) {
            is StyleOneViewHolder -> holder.binding.libShareItemCommentStyleOneAddress
            is StyleTwoViewHolder -> holder.binding.libShareItemCommentStyleTwoAddress
            else -> null
        }
        val libShareItemCommentFabulous = when (holder) {
            is StyleOneViewHolder -> holder.binding.libShareItemCommentStyleOneFabulous
            is StyleTwoViewHolder -> holder.binding.libShareItemCommentStyleTwoFabulous
            else -> null
        }
        val libShareItemCommentFabulousNum = when (holder) {
            is StyleOneViewHolder -> holder.binding.libShareItemCommentStyleOneFabulousNum
            is StyleTwoViewHolder -> holder.binding.libShareItemCommentStyleTwoFabulousNum
            else -> null
        }
        val libShareItemReplyNum = when (holder) {
            is StyleOneViewHolder -> holder.binding.libShareItemCommentStyleOneReplyNum
            is StyleTwoViewHolder -> holder.binding.libShareItemCommentStyleTwoReplyNum
            else -> null
        }

        val item = mData?.get(position)
        var defaultHead = mContext.resources.getDrawable(R.drawable.lib_framework_man, null)
        var mHeadUrl = item?.avatarUrl
        if (item?.status == "WRITE_OFF") {
            /*用户注销*/
            defaultHead = ResourcesCompat.getDrawable(mContext.resources, R.drawable.lib_framework_ic_cancel_head, null)
            mHeadUrl = ""
        } else if (TextUtils.equals("FEMALE", item?.gender)) {
            defaultHead = mContext.resources.getDrawable(R.drawable.lib_framework_woman, null)
        }

        libShareItemCommentHead?.loadSrcImage(
            url = mHeadUrl ?: "",
            placeDrawable = defaultHead,
            errorDrawable = defaultHead,
        )

        libShareItemCommentName?.apply {
            item?.let { it1 ->
                IncludeCommentNameUtils.getOfficialIconBitmap(
                    context = context,
                    url = it1.attestationIconUrl
                ) { mOfficialIcon ->
                    text = IncludeCommentNameUtils.getShowStyleOneStr(
                        mContext = mContext,
                        entity = it1,
                        themeType = AllCommentAdapterX.ShowTheme.THEME_WHITE,
                        writeThemeColor = Color.parseColor("#333333"),
                        textSize = 11,
                        officialIcon = mOfficialIcon,
                    )
                }
            } ?: run { text = "" }
        }
        libCommentsItemCommentLabelEditorPraise?.apply {
            visibility = if (item?.adds == 1) {
                View.VISIBLE
            } else {
                View.GONE
            }
            val mLayoutParams = layoutParams as ConstraintLayout.LayoutParams
            mLayoutParams.setMargins(0, 0, if (item?.top == 1) 8f.roundPx() else 0, 0)
            layoutParams = mLayoutParams

        }
        libCommentsItemCommentLabelTop?.apply {
            visibility = if (item?.top == 1) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        val commentContentStrColor = Color.parseColor("#000000")
        val commentContentStr = when (item?.showStatus) {
            1 -> {
                item.hideReason
            }

            else -> {
                item?.content
            }
        }
        libShareItemCommentContent?.apply {
            setTextColor(commentContentStrColor)
            if (holder is StyleTwoViewHolder) {
                if (item?.parentDTO?.commentLevel == "2") {
                    IncludeCommentNameUtils.getOfficialIconBitmap(
                        context = mContext,
                        url = item.attestationIconUrl
                    ) { mOfficialIcon ->
                        text = IncludeCommentNameUtils.getShowStyleTwoStr(
                            mContext = mContext,
                            entity = item,
                            themeType = AllCommentAdapterX.ShowTheme.THEME_WHITE,
                            writeThemeColor = Color.parseColor("#333333"),
                            isEnableAttestation = false,
                            endSeparator = " : ",
                            officialIcon = mOfficialIcon
                        )
                    }
                } else {
                    item?.let {
                        IncludeCommentNameUtils.getOfficialIconBitmap(
                            context = mContext,
                            url = item.attestationIconUrl
                        ) { mOfficialIcon ->
                            text = IncludeCommentNameUtils.getShowStyleOneStr(
                                mContext = mContext,
                                entity = it,
                                themeType = AllCommentAdapterX.ShowTheme.THEME_WHITE,
                                writeThemeColor = Color.parseColor("#333333"),
                                isEnableAttestation = false,
                                endSeparator = " : ",
                                officialIcon = mOfficialIcon
                            )
                        }
                    }
                }
            }
            append(commentContentStr)
        }
        if (holder is StyleTwoViewHolder) {
            val preEntity = if (mData?.get(position - 1) is CommentEntity) mData?.get(position - 1) as CommentEntity else null
            val nextEntity = if (position < (mData?.size
                    ?: 0) - 1 && (mData?.get(position + 1) is CommentEntity)
            ) mData?.get(position + 1) as CommentEntity else null
            if ((preEntity?.commentLevel ?: "1") == "1" && (nextEntity?.commentLevel ?: "1") == "1") {
                holder.binding.libShareItemCommentStyleTwoContent.setBackgroundResource(R.drawable.lib_share_shape_gray_radius_2)
                holder.binding.libShareItemCommentStyleTwoClContent.setPadding(12f.roundPx(), 12f.roundPx(), 12f.roundPx(), 12f.roundPx())
                holder.binding.root.setPadding(64f.roundPx(), 4f.roundPx(), 16f.roundPx(), 14f.roundPx())
            } else if ((preEntity?.commentLevel ?: "1") == "1" && (nextEntity?.commentLevel ?: "1") != "1") {
                holder.binding.libShareItemCommentStyleTwoContent.setBackgroundResource(R.drawable.lib_share_shape_gray_radius_top_2)
                holder.binding.libShareItemCommentStyleTwoClContent.setPadding(12f.roundPx(), 12f.roundPx(), 12f.roundPx(), 4f.roundPx())
                holder.binding.root.setPadding(64f.roundPx(), 4f.roundPx(), 16f.roundPx(), 0)
            } else if ((preEntity?.commentLevel ?: "1") != "1" && (nextEntity?.commentLevel ?: "1") == "1") {
                holder.binding.libShareItemCommentStyleTwoContent.setBackgroundResource(R.drawable.lib_share_shape_gray_radius_bottom_2)
                holder.binding.libShareItemCommentStyleTwoClContent.setPadding(12f.roundPx(), 4f.roundPx(), 12f.roundPx(), 12f.roundPx())
                holder.binding.root.setPadding(64f.roundPx(), 0, 16f.roundPx(), 14f.roundPx())
            } else {
                holder.binding.libShareItemCommentStyleTwoContent.setBackgroundColor(Color.parseColor("#F0F0F0"))
                holder.binding.libShareItemCommentStyleTwoClContent.setPadding(12f.roundPx(), 4f.roundPx(), 12f.roundPx(), 4f.roundPx())
                holder.binding.root.setPadding(64f.roundPx(), 0, 16f.roundPx(), 0)
            }
        }
        // 时间
        libShareItemCommentTime?.text = TimeUtil.getDateFromDate(item?.createTimeLong.toString(), "yyyy-MM-dd")
        // IP地址
        libShareItemCommentAddress?.apply {
            visibility = if (item?.ipAddress?.isNotEmpty() == true) View.VISIBLE else View.GONE
            text = String.format("来自%s", item?.ipAddress)
        }
        val colorOne = if (themeType == 4) {
            Color.parseColor("#FFDFA450")
        } else {
            Color.parseColor("#C20000")
        }
        libShareItemCommentFabulousNum?.apply {
            text = if (item?.thumbsUp == 0) "" else item?.thumbsUp.toString()
            setTextColor(if (item?.hasThumbsUp == 0) colorOne else Color.parseColor("#999999"))
        }
        libShareItemCommentFabulous?.apply {
            if (themeType == 4) {
                setAnimation("json/thumbs_orange_two.json")
            } else {
                setAnimation("json/thumbs.json")
            }
            // 是否点赞
            progress = if (item?.hasThumbsUp == 0) {
                1.0f
            } else {
                0.0f
            }
        }
        // 总评论数
        if (item?.isShowMore == true) {
            libShareItemReplyNum?.apply {
                visibility = View.VISIBLE
                val oneComment = if ((item.commentLevel ?: "1") == "1") {
                    item
                } else {
                    item.oneLevelDTO
                }
                val allLegallyReply = oneComment?.childComments?.count { 2 == it.auditStatus }
                visibility = if (0 == allLegallyReply) {
                    View.GONE
                } else {
                    View.VISIBLE
                }
                text = String.format("%s", "共${allLegallyReply}条回复")
            }
        } else {
            libShareItemReplyNum?.visibility = View.GONE
        }
    }

    inner class StyleOneViewHolder(val binding: LibShareItemCommentStyleOneBinding) : RecyclerView.ViewHolder(binding.root)

    inner class StyleTwoViewHolder(val binding: LibShareItemCommentStyleTwoBinding) : RecyclerView.ViewHolder(binding.root)

    companion object {
        // 样式一
        const val ITEM_TYPE_STYLE_ONE = 0

        // 样式二
        const val ITEM_TYPE_STYLE_TWO = 1
    }

    /**
     * 全部评论整理评论数据
     */
    fun organizeCommentData(allComments: MutableList<CommentEntity>, oneLevelNum: Int = 0) {
        mData?.clear()
        // 计算需要展示的二级评论的数量
        val showTwoLevelNum = if (oneLevelNum <= 5) {
            var num = allComments.size
            allComments.forEach { oneComment ->
                num += oneComment.childComments?.size ?: 0
            }
            if (num > 10) {
                5
            } else {
                10
            }
        } else if (oneLevelNum <= 10) {
            2
        } else {
            0
        }
        allComments.forEach { oneComment ->
            // 当前一级评论下展示二级评论的数量
            var nowShowTwoLevelNum = showTwoLevelNum
            oneComment.isShowMore = false
            mData?.add(oneComment)
            if (true == oneComment.childComments?.isNotEmpty()) {
                // 计算当前一级评论下二级评论展示数量
                nowShowTwoLevelNum = if ((oneComment.childComments?.size ?: 0) > nowShowTwoLevelNum) {
                    // 计算本地新增评论数
                    nowShowTwoLevelNum + (oneComment.childComments?.filter { childComment -> childComment.isNewAdd == true }?.size ?: 0)
                } else {
                    oneComment.childComments?.size ?: 0
                }
                if (nowShowTwoLevelNum > 0) {
                    val mIterator = oneComment.childComments?.iterator()
                    var index = 0
                    while (mIterator?.hasNext() == true) {
                        val twoComment = mIterator.next()
                        // 如果评论数量大于展示数量，就将多余的数据清除。否则加入展示列表
                        if (index >= nowShowTwoLevelNum) {
                            // 删除不需要展示的多余的二级评论
                            mIterator.remove()
                        } else {
                            twoComment.oneLevelDTO = oneComment
                            twoComment.isShowMore = (index == (nowShowTwoLevelNum - 1) && nowShowTwoLevelNum < (oneComment.allReply ?: 0))
                            mData?.add(twoComment)
                        }
                        index++
                    }
                } else {
                    // 如果不需要显示二级评论，且二级评论数大于0，则展示“查看更多按钮”
                    oneComment.isShowMore = (oneComment.allReply ?: 0) > 0
                }
            } else {
                // 如果不需要显示二级评论，且二级评论数大于0，则展示“查看更多按钮”
                oneComment.isShowMore = (oneComment.allReply ?: 0) > 0
            }
        }
    }
}