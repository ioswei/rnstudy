package com.sisyphe.im.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.text.buildSpannedString
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibMessageItemCommentLayoutBinding
import com.sisyphe.framework.databinding.LibMessageItemPraiseLayoutBinding
import com.sisyphe.framework.view.CommentDynamicBookListView
import com.sisyphe.framework.view.CommentDynamicReadView
import com.sisyphe.framework.view.CommentVideoView
import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.gaea.pojo.response.NewCommentResponse
import com.sisyphe.im.fragment.CommentFragment
import com.sisyphe.toolkit.TimeUtil

/**
 *Created by chm
 *on 2020/12/25
 */
class CommentAdapter(private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var datas = mutableListOf<NewCommentResponse.BaseCommentBean>()
    var commentType = 1
    var listener: OnDeleteClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (viewType == CommentFragment.COMMENT) {
            CommentViewHolder(LibMessageItemCommentLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        } else {
            PraiseViewHolder(LibMessageItemPraiseLayoutBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = datas[position]
        if (holder is CommentViewHolder) {
            var mName = bean.appComment?.name ?: ""
            holder.binding.libMessageCommentAdapterCancelLabel.root.visibility = View.GONE
            if (bean.appComment?.status == "WRITE_OFF") {
                /*用户注销*/
                holder.binding.libMessageCommentUserNameTv.setTextColor(Color.parseColor("#FF7A7A7A"))
                holder.binding.libMessageCommentAdapterCancelLabel.root.visibility = View.VISIBLE
                mName = ""
            }

            val userEntity = UserEntity(
                avatarUrl = bean.appComment?.avatarUrl,
                status = bean.appComment?.status ?: "NORMAL",
                gender = bean.appComment?.gender,
                userIdentityInfoResponses = bean.appComment?.userIdentityInfoResponses
            )
            holder.binding.libMessageCommentHeadImg.apply {
                bindData(userEntity)
            }

            holder.binding.libMessageCommentUserIcon.apply {
                bindData(userEntity)
            }

            holder.binding.libMessageCommentUserNameTv.apply {
                text = mName
            }
            val time = bean.createTime
            if (!TextUtils.isEmpty(time)) {
                holder.binding.libMessageCommentTimeTv.text =
                    TimeUtil.convertDateToString(TimeUtil.convertStringToDate(time, TimeUtil.MYYYYM_MDDHHMMSS_FORMAT), TimeUtil.MYYYY_MM_DD_FORMAT)
            }

            if (bean.status == 0) {
                holder.binding.libMessageCommentRedCircleTv.visibility = View.VISIBLE
            } else {
                holder.binding.libMessageCommentRedCircleTv.visibility = View.GONE
            }

            /* 隐藏 评论主体、书摘、书评、视频、阅读动态、阅读瞬间 */
            holder.binding.libMessageCommentContentTv.visibility = View.GONE
            holder.binding.libMessageCommentExtract.visibility = View.GONE
            holder.binding.libMessageCommentVideo.visibility = View.GONE
            holder.binding.libMessageCommentDynamicBookList.visibility = View.GONE
            holder.binding.libMessageCommentDynamicRead.visibility = View.GONE

            if (bean.appComment?.parentDTO != null) {
                val contentString = when (bean.appComment?.parentDTO?.showStatus) {
                    1 -> {
                        bean.appComment?.parentDTO?.hideReason ?: ""
                    }

                    else -> bean.appComment?.parentDTO?.content ?: ""
                }
                holder.binding.libMessageCommentContentTv.apply {
                    visibility = View.VISIBLE
                    text = "我的评论：$contentString"
                }
            } else if (bean.review != null) {
                if (bean.show) {
                    bean.review?.let {
                        when (it.reviewType) {
                            3 -> {
                                /* 视频 */
                                holder.binding.libMessageCommentVideo.apply {
                                    visibility = View.VISIBLE
                                    bindData(it, CommentVideoView.ShowType.TYPE_ONE, CommentVideoView.ComeFromType.TYPE_COMMENT_PRAISE) {
                                        listener?.onActionJump(bean, 2, 1)
                                    }
                                }
                            }

                            4 -> {
                                /* 动态书单 */
                                holder.binding.libMessageCommentDynamicBookList.apply {
                                    visibility = View.VISIBLE
                                    bindData(it, CommentDynamicBookListView.ShowType.TYPE_ONE, CommentDynamicBookListView.ComeFromType.TYPE_COMMENT_PRAISE) {
                                        listener?.onActionJump(bean, 2, 1)
                                    }
                                }
                            }

                            5 -> {
                                /* 阅读瞬间 */
                                holder.binding.libMessageCommentDynamicRead.apply {
                                    visibility = View.VISIBLE
                                    bindData(it, CommentDynamicReadView.ShowType.TYPE_ONE, CommentDynamicReadView.ComeFromType.TYPE_COMMENT_PRAISE) {
                                        listener?.onActionJump(bean, 2, 1)
                                    }
                                }
                            }

                            else -> {
                                /* 书评、书摘 */
                                holder.binding.libMessageCommentExtract.apply {
                                    visibility = View.VISIBLE
                                    bindData(it) {
                                        listener?.onActionJump(bean, 2, 1)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    holder.binding.libMessageCommentContentTv.apply {
                        visibility = View.VISIBLE
                        text = "我的${bean.review?.getReviewTypeStr()}：${bean.errorMessage}"
                    }
                }
            } else {
                val contentString = when (bean.appComment?.parentDTO?.showStatus) {
                    1 -> {
                        bean.appComment?.parentDTO?.hideReason ?: ""
                    }

                    else -> bean.appComment?.parentDTO?.content ?: ""
                }
                holder.binding.libMessageCommentContentTv.apply {
                    visibility = View.VISIBLE
                    text = "我的评论：$contentString"
                }
            }
            when (bean.appComment?.showStatus) {
                1 -> {
                    holder.binding.libMessageCommentAnswerStatusTv.text = bean.appComment?.hideReason ?: ""
                }

                else -> {
                    holder.binding.libMessageCommentAnswerStatusTv.apply {
                        text = buildSpannedString {
                            if (
                                bean.appComment?.refType == 8
                                || bean.appComment?.refType == 9
                                || bean.appComment?.refType == 7
                                || bean.appComment?.refType == 10
                                || bean.appComment?.refType == 11
                            ) {
                                append("评论我：", ForegroundColorSpan(Color.parseColor("#999999")), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            } else {
                                append("回复我：", ForegroundColorSpan(Color.parseColor("#999999")), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                            }
                            append(bean.appComment?.content ?: "")
                        }
                    }
                }
            }

            holder.binding.libMessageCommentUserNameTv.setRepeatClickListener {
                listener?.onActionJump(bean, 1, 1)
            }
            holder.binding.libMessageCommentHeadImg.setRepeatClickListener {
                listener?.onActionJump(bean, 1, 1)
            }

            holder.binding.libMessageCommentContentTv.setRepeatClickListener {
                listener?.onActionJump(bean, 3, 1)
            }

            holder.binding.libMessageCommentItemLayout.setRepeatClickListener {
                listener?.onActionJump(bean, 3, 1)
            }

            holder.binding.libMessageItemCommentLayoutDelBtn.libMessageIncludeDeleteBtn.setRepeatClickListener {
                listener?.onDelete(bean)
            }

        } else if (holder is PraiseViewHolder) {
            var mName = bean.commentThumbup?.name ?: ""
            holder.binding.libMessageItemPraiseCancelLabel.root.visibility = View.GONE
            if (bean.commentThumbup?.status == "WRITE_OFF") {
                /*用户注销*/
                holder.binding.libMessagePraiseUserNameTv.setTextColor(Color.parseColor("#FF7A7A7A"))
                holder.binding.libMessageItemPraiseCancelLabel.root.visibility = View.VISIBLE
                mName = ""
            }

            val userEntity = UserEntity(
                avatarUrl = bean.commentThumbup?.avatarUrl,
                status = bean.commentThumbup?.status ?: "NORMAL",
                gender = bean.commentThumbup?.gender,
                userIdentityInfoResponses = bean.commentThumbup?.userIdentityInfoResponses
            )
            holder.binding.libMessagePraiseHeadImg.apply {
                bindData(userEntity)
            }

            holder.binding.libMessagePraiseUserIcon.apply {
                bindData(userEntity)
            }

            holder.binding.libMessagePraiseUserNameTv.apply {
                text = mName
            }
            val time = bean.createTime
            if (!TextUtils.isEmpty(time)) {
                holder.binding.libMessagePraiseTimeTv.text =
                    TimeUtil.convertDateToString(TimeUtil.convertStringToDate(time, TimeUtil.MYYYYM_MDDHHMMSS_FORMAT), TimeUtil.MYYYY_MM_DD_FORMAT)
            }

            holder.binding.libMessagePraiseContentFabulousHint.apply {
                text = if (bean.linkType == LinkEnums.COMMENT.name) {
                    "赞了我的评论"
                } else {
                    val type = bean.review?.getReviewTypeStr()
                    if (true == type?.isNotEmpty()) {
                        "赞了我的${type}"
                    } else {
                        "赞了我的评论"
                    }
                }
            }

            if (bean.appComment != null) {
                holder.binding.libMessagePraiseExtract.visibility = View.GONE
                holder.binding.libMessagePraiseVideo.visibility = View.GONE
                holder.binding.libMessagePraiseDynamicRead.visibility = View.GONE
                holder.binding.libMessagePraiseDynamicBookList.visibility = View.GONE
                val contentString = when (bean.appComment?.showStatus) {
                    1 -> bean.appComment?.hideReason ?: ""
                    else -> bean.appComment?.content ?: ""
                }
                holder.binding.libMessagePraiseContentTv.apply {
                    visibility = View.VISIBLE
                    text = "我的评论：$contentString"
                }
            } else if (bean.review != null) {
                /* 书摘、书评、视频 */
                holder.binding.libMessagePraiseContentTv.visibility = View.GONE
                holder.binding.libMessagePraiseExtract.visibility = View.GONE
                holder.binding.libMessagePraiseVideo.visibility = View.GONE
                holder.binding.libMessagePraiseDynamicRead.visibility = View.GONE
                holder.binding.libMessagePraiseDynamicBookList.visibility = View.GONE
                if (bean.show) {
                    bean.review?.let {
                        when (it.reviewType) {
                            3 -> {
                                /* 视频 */
                                holder.binding.libMessagePraiseVideo.apply {
                                    visibility = View.VISIBLE
                                    bindData(it, CommentVideoView.ShowType.TYPE_ONE, CommentVideoView.ComeFromType.TYPE_COMMENT_PRAISE) {
                                        holder.binding.libMessagePraiseItemLayout.performClick()
                                    }
                                }
                            }

                            4 -> {
                                /* 动态书单 */
                                holder.binding.libMessagePraiseDynamicBookList.apply {
                                    visibility = View.VISIBLE
                                    bindData(it, CommentDynamicBookListView.ShowType.TYPE_ONE, CommentDynamicBookListView.ComeFromType.TYPE_COMMENT_PRAISE) {
                                        holder.binding.libMessagePraiseItemLayout.performClick()
                                    }
                                }
                            }

                            5 -> {
                                /* 阅读瞬间 */
                                holder.binding.libMessagePraiseDynamicRead.apply {
                                    visibility = View.VISIBLE
                                    bindData(it, CommentDynamicReadView.ShowType.TYPE_ONE, CommentDynamicReadView.ComeFromType.TYPE_COMMENT_PRAISE) {
                                        holder.binding.libMessagePraiseItemLayout.performClick()
                                    }
                                }
                            }

                            else -> {
                                /* 书评、书摘 */
                                holder.binding.libMessagePraiseExtract.apply {
                                    visibility = View.VISIBLE
                                    bindData(it) {
                                        holder.binding.libMessagePraiseItemLayout.performClick()
                                    }
                                }
                            }
                        }
                    }
                } else {
                    holder.binding.libMessagePraiseContentTv.apply {
                        visibility = View.VISIBLE
                        text = "我的${bean.review?.getReviewTypeStr()}：${bean.errorMessage}"
                    }
                }
            } else {
                holder.binding.libMessagePraiseExtract.visibility = View.GONE
                holder.binding.libMessagePraiseVideo.visibility = View.GONE
                holder.binding.libMessagePraiseDynamicBookList.visibility = View.GONE
                holder.binding.libMessagePraiseDynamicRead.visibility = View.GONE
                val contentString = when (bean.appComment?.showStatus) {
                    1 -> bean.appComment?.hideReason ?: ""
                    else -> bean.appComment?.content ?: ""
                }
                holder.binding.libMessagePraiseContentTv.apply {
                    visibility = View.VISIBLE
                    text = "我的评论：$contentString"
                }
            }
            if (bean.status == 0) {
                holder.binding.libMessagePraiseRedCircleTv.visibility = View.VISIBLE
            } else {
                holder.binding.libMessagePraiseRedCircleTv.visibility = View.GONE
            }

            holder.binding.libMessagePraiseUserNameTv.setRepeatClickListener {
                listener?.onActionJump(bean, 1, 2)
            }
            holder.binding.libMessagePraiseHeadImg.setRepeatClickListener {
                listener?.onActionJump(bean, 1, 2)
            }

            holder.binding.libMessagePraiseItemLayout.setRepeatClickListener {
                listener?.onActionJump(bean, 2, 2)
            }
            holder.binding.libMessageItemPraiseDeleteBtn.libMessageIncludeDeleteBtn.setRepeatClickListener {
                listener?.onDelete(bean)
            }
        }
    }

    override fun getItemCount(): Int {
        return datas.size
    }

    override fun getItemViewType(position: Int): Int {
        return when (commentType) {
            1 -> CommentFragment.COMMENT
            2 -> CommentFragment.PRAISE
            else -> CommentFragment.COMMENT
        }
    }

    fun setData(list: MutableList<NewCommentResponse.BaseCommentBean>?) {
        if (list != null) {
            list.removeIf {
                it.linkType == "REVIEW_RESOURCES"
            }
            datas = list
            notifyDataSetChanged()
        }
    }

    fun addData(list: MutableList<NewCommentResponse.BaseCommentBean>?) {
        if (list != null) {
            list.removeIf {
                it.linkType == "REVIEW_RESOURCES"
            }
            datas.addAll(list)
            notifyDataSetChanged()
        }
    }

    fun setType(type: Int) {
        commentType = type
    }

    fun changeItemReadStatus() {
        if (datas != null && datas.size > 0) {
            val list = datas
            for (index in 0 until list.size) {
                list[index].status = 1
            }
            datas = list
            notifyDataSetChanged()
        }
    }

    fun checkMessageStatus(): Boolean {
        if (datas == null || datas.size < 1) {
            return true
        }
        for (index in 0 until datas.size) {
            if (datas[index].status == 0) {
                return false
            }
        }
        return true
    }

    fun deleteItem(bean: NewCommentResponse.BaseCommentBean?) {
        if (bean != null) {
            datas.remove(bean)
            notifyDataSetChanged()
        }
    }

    class CommentViewHolder(val binding: LibMessageItemCommentLayoutBinding) : RecyclerView.ViewHolder(binding.root)

    class PraiseViewHolder(val binding: LibMessageItemPraiseLayoutBinding) : RecyclerView.ViewHolder(binding.root)

    interface OnDeleteClickListener {
        fun onDelete(bean: NewCommentResponse.BaseCommentBean)
        fun onActionJump(bean: NewCommentResponse.BaseCommentBean, actionType: Int, tabType: Int)
    }

    /**
     * 改变颜色
     */
    private fun changeText(text: String): SpannableStringBuilder {
        var start = "回复我：".length
        val builder = SpannableStringBuilder(text)
        builder.setSpan(ForegroundColorSpan(Color.BLACK), start, text.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return builder
    }

}