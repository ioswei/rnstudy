package com.sisyphe.user.view

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Typeface
import android.text.SpannableString
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.method.LinkMovementMethod
import android.text.style.ForegroundColorSpan
import android.text.style.StyleSpan
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.comments.view.CommentTextView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.IncludeCommentNameUtils
import com.sisyphe.framework.view.ThumpUpCommentCollectMoreView
import com.sisyphe.framework.widget.TopAlignImageSpan
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.toolkit.TimeUtil
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.databinding.LibCommentsItemBookReviewViewBinding
import com.sisyphe.user.fragment.adapter.MyCommentInAdapterX

/**
 * 评论中书摘item
 */
@SuppressLint("ViewConstructor")
class BookReviewView(context: Context, comeFrom: Int) : ConstraintLayout(context) {

    private val binding = LibCommentsItemBookReviewViewBinding.inflate(LayoutInflater.from(context), this, true)
    private var comeFrom = 0

    init {
        this.comeFrom = comeFrom
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    /**
     * 更新数据
     */
    fun updateData(
        entity: CommentEntity?,
        isShowIp: Boolean,
        blockTools: (CommentEntity, Int) -> Unit
    ) {
        entity?.let { comment ->
            var avatar = comment.avatarUrl
            var nickname = comment.name
            if (comment.status == "WRITE_OFF") {
                //账号注销
                binding.libCommentsAdapterCancelLabel.root.visibility = View.VISIBLE
                avatar = ""
                nickname = ""
            } else {
                binding.libCommentsAdapterCancelLabel.root.visibility = View.GONE
            }
            val userEntity = UserEntity(
                avatarUrl = comment.avatarUrl,
                status = comment.status ?: "NORMAL",
                gender = comment.gender,
                userIdentityInfoResponses = comment.userIdentityInfoResponses
            )
            //展示用户头像
            binding.libCommentsIvHead.apply {
                bindData(userEntity)
            }
            //展示用户昵称和认证标识
            binding.libCommentsTvUsername.apply {
                text = nickname
            }
            binding.libCommentsAdapterBookReviewIcon.apply {
                bindData(userEntity)
            }

            binding.libCommentsIvHead.setRepeatClickListener {
                blockTools.invoke(comment, MyCommentInAdapterX.OpreateType.TYPE_USER_PAGE.type)
            }
            binding.libCommentsTvUsername.setRepeatClickListener {
                blockTools.invoke(comment, MyCommentInAdapterX.OpreateType.TYPE_USER_PAGE.type)
            }
            val returnStr = SpannableString(
                "${
                    if ((comment.parentCode ?: "0") != "0") {
                        "回复："
                    } else {
                        ""
                    }
                }${
                    if (comment.showStatus == 1) {
                        comment.hideReason
                    } else {
                        comment.content
                    }
                }"
            )
            returnStr.setSpan(
                ForegroundColorSpan(
                    if (comment.showStatus == 1) {
                        Color.parseColor("#C1C1C1")
                    } else {
                        Color.parseColor("#333333")
                    }
                ),
                if ((comment.parentCode ?: "0") != "0") {
                    3
                } else {
                    0
                },
                returnStr.length,
                Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
            )

            binding.libCommentsAdapterBookReviewComment.apply {
                maxLines = 5
                setOpenSuffix("展开")
                setContentStr(returnStr)
                setOnClickSpanListener(object : CommentTextView.OnClickSpanListener {
                    override fun onClickContent() {
                        blockTools.invoke(
                            comment,
                            MyCommentInAdapterX.OpreateType.TYPE_COMMENT_DETAIL.type
                        )
                    }

                    override fun onClickUser(user: String) {
                    }

                    override fun onClickExpandAndColl(isExpand: Boolean): Boolean {
                        //跳转书评详情
                        //blockTools.invoke(comment, MyCommentInAdapterX.OpreateType.TYPE_COMMENT_DETAIL.type)
                        return true
                    }
                })
            }


            if ((comment.parentCode ?: "0") == "0") {
                binding.libCommentsClSubjectAll.visibility = View.VISIBLE
                binding.libCommentsClItemCommentBy.visibility = View.GONE
                entity.appCommentMainDTO?.let {
                    if (it.show) {
                        binding.libCommentsAdapterBookReviewBookInfo.visibility = View.VISIBLE
                        binding.libCommentsClNoSubject.visibility = View.GONE
                        entity.appCommentMainDTO?.review?.let { review ->
                            review.reviewUser?.let { user ->
                                binding.libCommentsAdapterBookReviewOwner.text =
                                    SpannableString(String.format("%s 的书摘：", user.name)).apply {
                                        setSpan(StyleSpan(Typeface.BOLD), 0, user.name.length, Spanned.SPAN_INCLUSIVE_EXCLUSIVE)
                                    }
                            }
                            review.reviewAbstract?.let { extract ->
                                binding.libCommentsAdapterBookReviewContent.apply {
                                    maxLines = 3
                                    setOpenSuffix("全部")
                                    val ssb = SpannableStringBuilder("* ${extract.reviewTitle} *")
                                    ssb.setSpan(
                                        TopAlignImageSpan(
                                            context,
                                            BitmapFactory.decodeResource(context.resources, R.mipmap.lib_read_square_publish_extract_quotes_select)
                                        ),
                                        0, 1, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                                    )
                                    ssb.setSpan(
                                        TopAlignImageSpan(
                                            context,
                                            BitmapFactory.decodeResource(context.resources, R.mipmap.lib_read_square_publish_extract_quotes)
                                        ),
                                        ssb.length - 1, ssb.length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                                    )
                                    setContentStr(ssb)
                                    setOnClickSpanListener(object :
                                        CommentTextView.OnClickSpanListener {
                                        override fun onClickContent() {
                                            blockTools.invoke(
                                                comment,
                                                MyCommentInAdapterX.OpreateType.TYPE_BOOK_DIGEST_DETAIL.type
                                            )
                                        }

                                        override fun onClickUser(user: String) {
                                        }

                                        override fun onClickExpandAndColl(isExpand: Boolean): Boolean {
                                            //跳转书评详情
                                            blockTools.invoke(
                                                comment,
                                                MyCommentInAdapterX.OpreateType.TYPE_BOOK_DIGEST_DETAIL.type
                                            )
                                            return false
                                        }
                                    })
                                }
                                extract.reviewGoodsInfo?.let { book ->
                                    binding.libCommentsSquareCommentBook.apply {
                                        setBookData(book, Color.TRANSPARENT)
                                        setBookTitleColor(Color.parseColor("#7A7A7A"))
                                        setClickBlock {
                                            blockTools.invoke(
                                                comment,
                                                MyCommentInAdapterX.OpreateType.TYPE_BOOK_DIGEST_DETAIL.type
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        binding.libCommentsAdapterBookReviewBookInfo.visibility = View.GONE
                        binding.libCommentsTvNoSubjectContent.text = it.errorMessage
                        binding.libCommentsClNoSubject.visibility = View.VISIBLE
                    }
                }
            } else {
                binding.libCommentsClSubjectAll.visibility = View.GONE
                binding.libCommentsClItemCommentBy.visibility = View.VISIBLE
                binding.libCommentsClItemCommentBy.apply {
                    setTextColor(Color.parseColor("#7A7A7A"))
                    comment.parentDTO?.let { replayEntity ->
                        IncludeCommentNameUtils.getOfficialIconBitmap(
                            context = context,
                            url = replayEntity.attestationIconUrl
                        ) { mOfficialIcon ->
                            text = IncludeCommentNameUtils.getShowStyleOneStr(
                                mContext = context,
                                entity = replayEntity,
                                writeThemeColor = Color.parseColor("#7A7A7A"),
                                textSize = 12,
                                isEnableAttestation = false,
                                endSeparator = " : ",
                                officialIcon = mOfficialIcon,
                            )
                        }
                    }
                    append(
                        if (comment.parentDTO?.showStatus == 1) {
                            "${comment.parentDTO?.hideReason}"
                        } else {
                            "${comment.parentDTO?.content}"
                        }
                    )
                    movementMethod = LinkMovementMethod.getInstance()
                    setRepeatClickListener {
                        if (comment.parentDTO?.showStatus == 1) {
                            context.toast(comment.parentDTO?.hideReason)
                        } else {
                            comment.parentDTO?.let {
                                blockTools.invoke(
                                    it,
                                    MyCommentInAdapterX.OpreateType.TYPE_COMMENT_DETAIL.type
                                )
                            }
                        }
                    }
                }
            }

            //显示时间和IP
            if (comeFrom == 1 || comeFrom == 2) {
                binding.libCommentsTvTime.text =
                    comment.thumbUpTime?.let { String.format("%s 赞过", it) }
                        ?: ""
            } else {
                binding.libCommentsTvTime.text =
                    TimeUtil.getDateFromDate(comment.createTimeLong.toString(), "yyyy-MM-dd")
            }
            if (isShowIp && entity.ipAddress.isNotEmpty()) {
                binding.libCommentsTvAddress.text = String.format("来自%s", entity.ipAddress)
            }

            binding.libCommentsAdapterBookReviewOperate.apply {
                bindClickBlock {
                    when (it) {
                        ThumpUpCommentCollectMoreView.ClickType.CLICK_THUMP_UP_SELECT,
                        ThumpUpCommentCollectMoreView.ClickType.CLICK_THUMP_UP_UNSELECT -> {
                            blockTools.invoke(
                                comment,
                                MyCommentInAdapterX.OpreateType.TYPE_COMMENT_THUMBS.type
                            )
                        }

                        ThumpUpCommentCollectMoreView.ClickType.CLICK_MORE -> {
                            blockTools.invoke(
                                comment,
                                MyCommentInAdapterX.OpreateType.TYPE_COMMENT_MORE.type
                            )
                        }

                        else -> {}
                    }
                }
                bindDataView(
                    isShowMore = (comeFrom != 2),
                    isShowThumpUp = (comeFrom != 2),
                )
                bindThumbUpData((comment.thumbsUp ?: 0), (comment.hasThumbsUp ?: 1) == 0, false)
            }

            /*if (comeFrom == 2) {
                binding.libCommentsTvThumbsUpNum.visibility = View.GONE
                binding.libCommentsTvMore.visibility = View.GONE
            } else {
                binding.libCommentsTvMore.setRepeatClickListener {
                    blockTools.invoke(
                        comment,
                        MyCommentInAdapterX.OpreateType.TYPE_COMMENT_MORE.type
                    )
                }
            }
            //点赞
            binding.libCommentsTvThumbsUpNum.apply {
                text = when(comment.thumbsUp ?: 0) {
                    0->""
                    in 1..999-> String.format("%d", comment.thumbsUp?:0)
                    else->"999+"
                }
                isSelected = (comment.hasThumbsUp ?: 1) == 0
                setRepeatClickListener {
                    LoginJumpUtils.isLoginJump(context){
                        blockTools.invoke(
                            comment,
                            MyCommentInAdapterX.OpreateType.TYPE_COMMENT_THUMBS.type
                        )
                    }
                }
            }*/


            binding.root.setOnLongClickListener {
                blockTools.invoke(comment, MyCommentInAdapterX.OpreateType.TYPE_COMMENT_MORE.type)
                return@setOnLongClickListener false
            }
            binding.libCommentsIvHead.setOnLongClickListener {
                blockTools.invoke(comment, MyCommentInAdapterX.OpreateType.TYPE_COMMENT_MORE.type)
                return@setOnLongClickListener false
            }
            binding.libCommentsTvUsername.setOnLongClickListener {
                blockTools.invoke(comment, MyCommentInAdapterX.OpreateType.TYPE_COMMENT_MORE.type)
                return@setOnLongClickListener false
            }
            binding.libCommentsAdapterBookReviewContent.setOnLongClickListener {
                blockTools.invoke(comment, MyCommentInAdapterX.OpreateType.TYPE_COMMENT_MORE.type)
                return@setOnLongClickListener false
            }
            binding.libCommentsAdapterBookReviewComment.setOnLongClickListener {
                blockTools.invoke(comment, MyCommentInAdapterX.OpreateType.TYPE_COMMENT_MORE.type)
                return@setOnLongClickListener false
            }

            binding.libCommentsItemExtractContent.setOnLongClickListener {
                blockTools.invoke(comment, MyCommentInAdapterX.OpreateType.TYPE_COMMENT_MORE.type)
                return@setOnLongClickListener false
            }
        }

    }
}