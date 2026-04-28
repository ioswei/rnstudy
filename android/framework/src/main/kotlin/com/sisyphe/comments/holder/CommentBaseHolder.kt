package com.sisyphe.comments.holder

import android.content.Context
import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.method.LinkMovementMethod
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.comments.adapter.AllCommentAdapterX.Companion.COMMENT_ADD_FABULOUS
import com.sisyphe.comments.adapter.AllCommentAdapterX.Companion.COMMENT_DEL_FABULOUS
import com.sisyphe.comments.adapter.AllCommentAdapterX.Companion.COMMENT_LOAD_MORE
import com.sisyphe.comments.adapter.AllCommentAdapterX.Companion.COMMENT_REPLY
import com.sisyphe.comments.adapter.AllCommentAdapterX.Companion.COMMENT_SHOW_MORE
import com.sisyphe.comments.view.CommentTextView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.IncludeCommentNameUtils
import com.sisyphe.framework.utils.jumpPersonal
import com.sisyphe.framework.utils.setDrawable
import com.sisyphe.framework.view.ThumpUpCommentCollectMoreView
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.gaea.entity.UserEntity
import com.sisyphe.toolkit.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/**
 * 评论基础holder
 *
 * @param styleType 在哪里使用 0全部评论 1评论详情
 * @param themeType 主题样式 0白色主题 1黑色主题
 */
open class CommentBaseHolder(
    val mContext: Context,
    var styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    var themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    val objectType: CommentRefType = CommentRefType.REF_EMPTY,
    val view: View,
) : RecyclerView.ViewHolder(view), CoroutineScope by MainScope() {

    protected var mClickBlock: ((Int, Any, Int) -> Unit)? = null

    fun bindCommentViewHolder(holder: RecyclerView.ViewHolder, entity: CommentEntity, position: Int, commentObjectType: CommentRefType?) {
        val libCommentsItemCommentHead = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneHead
            is CommentStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoHead
            else -> null
        }
        val libCommentsItemCommentName = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneName
//            is CommentsStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoName
            else -> null
        }
        // 小编觉得很赞
        val libCommentsItemCommentLabelEditorPraise = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsLabelEditorPraise
//            is CommentsStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoName
            else -> null
        }
        // 置顶
        val libCommentsItemCommentLabelTop = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsLabelTop
//            is CommentsStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoName
            else -> null
        }
        val libCommentsItemCommentContent = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneContent
            is CommentStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoContent
            else -> null
        }
        val libCommentsItemCommentTime = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneTime
            is CommentStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoTime
            else -> null
        }
        val libCommentsItemCommentAddress = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneAddress
            is CommentStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoAddress
            else -> null
        }
        val libCommentsItemCommentOperate = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneOperate
            is CommentStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoOperate
            else -> null
        }
        /*val libCommentsItemCommentFabulous = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneFabulous
            is CommentStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoFabulous
            else -> null
        }
        val libCommentsItemCommentFabulousNum = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneFabulousNum
            is CommentStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoFabulousNum
            else -> null
        }
        val libCommentsItemCommentMore = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneMore
            is CommentStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoMore
            else -> null
        }*/
        val libCommentsItemReplyNum = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneReplyNum
            is CommentStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoReplyNum
            else -> null
        }
        val libCommentsItemGroup = when (holder) {
            is CommentStyleOneViewHolder -> holder.oneBinding.libCommentsItemCommentStyleOneGroup
            is CommentStyleTwoViewHolder -> holder.binding.libCommentsItemCommentStyleTwoGroup
            else -> null
        }

        val userEntity = UserEntity(
            avatarUrl = entity.avatarUrl,
            status = entity.status ?: "NORMAL",
            gender = entity.gender,
            userIdentityInfoResponses = entity.userIdentityInfoResponses
        )
        libCommentsItemCommentHead?.apply {
            bindData(userEntity = userEntity)
            setRepeatClickListener {
                /*进入个人主页*/
                entity.userCode?.let { userCode ->
                    jumpPersonal(userCode, mContext)
                }
            }
        }
        launch(Dispatchers.IO) {
            mContext.let {
                IncludeCommentNameUtils.getOfficialIconBitmap(
                    context = it,
                    url = entity.attestationIconUrl
                ) { mOfficialIcon ->
                    val textStr = IncludeCommentNameUtils.getShowStyleOneStr(
                        mContext = it,
                        entity = entity,
                        themeType = themeType,
                        writeThemeColor = Color.parseColor("#333333"),
                        blackThemeColor = Color.parseColor("#FFF8DD"),
                        officialIcon = mOfficialIcon,
                    ) { jumpEntity ->
                        if (jumpEntity?.status != "WRITE_OFF") {
                            jumpEntity?.userCode?.let { userCode ->
                                jumpPersonal(
                                    userCode,
                                    mContext
                                )
                            }
                        }
                    }
                    launch(Dispatchers.Main) {
                        libCommentsItemCommentName?.apply {
                            text = textStr
                            movementMethod = LinkMovementMethod.getInstance()
                        }
                    }
                }
            }
        }
        libCommentsItemCommentLabelEditorPraise?.apply {
            visibility = if (entity.adds == 1) {
                View.VISIBLE
            } else {
                View.GONE
            }
            if (visibility == View.VISIBLE) {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.setMargins(0, 0, if (entity.top == 1) 8f.roundPx() else 0, 0)
                layoutParams = mLayoutParams
            }
        }
        libCommentsItemCommentLabelTop?.apply {
            visibility = if (entity.top == 1) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        libCommentsItemCommentOperate?.apply {
            bindClickBlock {
                when(it) {
                    ThumpUpCommentCollectMoreView.ClickType.CLICK_THUMP_UP_SELECT -> {
                        /* 点赞 */
                        mClickBlock?.invoke(COMMENT_ADD_FABULOUS, entity, position)
                    }
                    ThumpUpCommentCollectMoreView.ClickType.CLICK_THUMP_UP_UNSELECT -> {
                        /* 取消点赞 */
                        mClickBlock?.invoke(COMMENT_DEL_FABULOUS, entity, position)
                    }
                    ThumpUpCommentCollectMoreView.ClickType.CLICK_MORE -> {
                        /* 显示更多弹框 */
                        mClickBlock?.invoke(COMMENT_SHOW_MORE, entity, position)
                    }
                    else -> {}
                }
            }
            bindDataView(isShowMore = true, isShowThumpUp = true)
            if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
                bindAnimationTheme(ThumpUpCommentCollectMoreView.AnimationThemeType.THEME_THREE)
            } else {
                bindAnimationTheme(ThumpUpCommentCollectMoreView.AnimationThemeType.THEME_FOUR)
            }
            bindThumbUpData((entity.thumbsUp ?: 0), (entity.hasThumbsUp == 0), false)
        }
        /*libCommentsItemCommentFabulousNum?.apply {
            if (themeType == 1) {
                setTextColor(Color.parseColor("#88DFA450"))
            } else {
                setTextColor(Color.parseColor("#999999"))
            }
        }*/

        /*点赞按钮及点赞数*/
        /*val colorOne = if (themeType == 1) {
            Color.parseColor("#FFDFA450")
        } else {
            Color.parseColor("#C20000")
        }
        libCommentsItemCommentFabulous?.apply {
            if (themeType == 1) {
                setAnimation("json/thumbs_orange.json")
            } else {
                setAnimation("json/thumbs.json")
            }
            progress = if (entity.hasThumbsUp == 0) {
                libCommentsItemCommentFabulousNum?.setTextColor(colorOne)
                1.0f
            } else {
                0.0f
            }
        }
        entity.thumbsUp?.let {
            libCommentsItemCommentFabulousNum?.text = if (it > 0) {
                "$it"
            } else ""
        }

        // 动画是否播放完成
        var isPlayOk = true
        libCommentsItemCommentFabulous?.apply {
            setRepeatClickListener {
                if (Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION).isEmpty()) {
                    mContext.let { LoginJumpUtils.oneKeyLogin(it) }
                    return@setRepeatClickListener
                }
                if (0 != entity.hasThumbsUp) {
                    if (isPlayOk) {
                        isPlayOk = false
                        libCommentsItemCommentFabulousNum?.apply {
                            setTextColor(colorOne)
                            text = String.format("${(entity.thumbsUp ?: 0) + 1}")
                            visibility = View.VISIBLE
                        }
                        removeAllAnimatorListeners()
                        addAnimatorListener(object : Animator.AnimatorListener {
                            override fun onAnimationStart(animator: Animator) {}
                            override fun onAnimationEnd(animation: Animator) {
                                *//*点赞*//*
                                if (!isPlayOk) mClickBlock?.invoke(COMMENT_ADD_FABULOUS, entity, position)
                                isPlayOk = true
                            }

                            override fun onAnimationCancel(animation: Animator) {}
                            override fun onAnimationRepeat(animation: Animator) {}
                        })
                        playAnimation()
                    }
                } else {
                    cancelAnimation()
                    *//*取消点赞*//*
                    mClickBlock?.invoke(COMMENT_DEL_FABULOUS, entity, position)
                }
            }
        }*/

        launch(Dispatchers.IO) {
            val textStr = if (styleType == AllCommentAdapterX.ShowStyle.ALL_COMMENT) {
                entity.createTimeLong?.let { getTime(it) }
            } else {
                entity.createTimeLong?.let { TimeUtil.getDateFromDate("$it", "yyyy-MM-dd") }
            }
            val textColor = if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
                Color.parseColor("#77FFF8DD")
            } else {
                Color.parseColor("#999999")
            }
            launch(Dispatchers.Main) {
                libCommentsItemCommentTime?.apply {
                    text = textStr
                    setTextColor(textColor)
                }
            }
        }
        libCommentsItemCommentAddress?.apply {
            visibility = if (entity.ipAddress.isNotEmpty()) View.VISIBLE else View.GONE
            text = String.format("来自%s", entity.ipAddress)
            if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
                setTextColor(Color.parseColor("#77FFF8DD"))
            } else {
                setTextColor(Color.parseColor("#999999"))
            }
        }

        holder.itemView.apply {
            setOnLongClickListener {
                /*显示跟多弹框*/
                if (entity.showStatus != 1) {
                    mClickBlock?.invoke(COMMENT_SHOW_MORE, entity, position)
                }
                false
            }
            setRepeatClickListener {
                /*回复*/
                if (entity.showStatus != 1) {
                    mClickBlock?.invoke(COMMENT_REPLY, entity, position)
                }
            }
        }
        /*libCommentsItemCommentMore?.apply {
            setImageDrawable(
                    if (themeType == 1) {
                        ResourcesCompat.getDrawable(
                                resources,
                                R.drawable.lib_comments_activity_all_comments_point_two,
                                null
                        )
                    } else {
                        ResourcesCompat.getDrawable(
                                resources,
                                R.drawable.lib_comments_activity_all_comments_point,
                                null
                        )
                    }
            )
            setRepeatClickListener {
                *//*显示更多弹框*//*
                mClickBlock?.invoke(COMMENT_SHOW_MORE, entity, position)
            }
        }*/

        launch(Dispatchers.IO) {
            val commentContentStrColor = Color.parseColor(
                if (themeType == AllCommentAdapterX.ShowTheme.THEME_WHITE) {
                    if (holder is CommentStyleOneViewHolder) "#000000" else "#666666"
                } else {
                    if (holder is CommentStyleOneViewHolder) "#FFDFD3C3" else "#FFDFD3C3"
                }
            )

            val commentContentStr = when (entity.showStatus) {
                1 -> {
                    libCommentsItemGroup?.visibility = View.GONE
                    entity.hideReason ?: ""
                }
                else -> {
                    libCommentsItemGroup?.visibility = View.VISIBLE
                    entity.content ?: ""
                }
            }

            var isClickName = false
            /*val commentUsernameStr: SpannableStringBuilder = SpannableStringBuilder("")*/
            when {
                holder is CommentStyleOneViewHolder && (styleType == AllCommentAdapterX.ShowStyle.COMMENT_DETAILS && entity.parentDTO?.commentLevel == "2") -> {
                    // 如果是评论详情，且父级评论是二级评论
                    /*评论详情*/
                    entity.parentDTO?.let { parentDTO ->
                        IncludeCommentNameUtils.getOfficialIconBitmap(
                            context = mContext,
                            url = entity.attestationIconUrl
                        ) { mOfficialIcon ->
                            val commentUsernameStr: SpannableStringBuilder = IncludeCommentNameUtils.getShowStyleThreeStr(
                                mContext = mContext,
                                entity = parentDTO,
                                themeType = themeType,
                                writeThemeColor = Color.parseColor("#048726"),
                                blackThemeColor = Color.parseColor("#D7A462"),
                                endSeparator = " : ",
                                officialIcon = mOfficialIcon,
                            ) { jumpEntity ->
                                isClickName = true
                                if (jumpEntity?.status != "WRITE_OFF") {
                                    jumpEntity?.userCode?.let { userCode ->
                                        jumpPersonal(
                                            userCode,
                                            mContext
                                        )
                                    }
                                }
                            }
                            launch(Dispatchers.Main) {
                                setContentStr(
                                    libCommentsItemCommentContent = libCommentsItemCommentContent,
                                    commentContentStrColor = commentContentStrColor,
                                    entity = entity,
                                    commentUsernameStr = commentUsernameStr,
                                    commentContentStr = commentContentStr,
                                    isClickName = isClickName,
                                ) { clickName ->
                                    isClickName = clickName
                                }
                            }
                        }
                    }
                }
                holder is CommentStyleTwoViewHolder -> {
                    // 如果父级评论是二级评论
                    if (entity.parentDTO?.commentLevel == "2") {
                        IncludeCommentNameUtils.getOfficialIconBitmap(
                            context = mContext,
                            url = entity.attestationIconUrl
                        ) { mOfficialIcon ->
                            val commentUsernameStr: SpannableStringBuilder = IncludeCommentNameUtils.getShowStyleTwoStr(
                                mContext = mContext,
                                entity = entity,
                                themeType = themeType,
                                writeThemeColor = Color.parseColor("#048726"),
                                blackThemeColor = Color.parseColor("#D7A462"),
                                isEnableAttestation = false,
                                endSeparator = " : ",
                                officialIcon = mOfficialIcon,
                            ) { jumpEntity ->
                                isClickName = true
                                if (jumpEntity?.status != "WRITE_OFF") {
                                    jumpEntity?.userCode?.let { userCode ->
                                        jumpPersonal(
                                            userCode,
                                            mContext
                                        )
                                    }
                                }
                            }
                            launch(Dispatchers.Main) {
                                setContentStr(
                                    libCommentsItemCommentContent = libCommentsItemCommentContent,
                                    commentContentStrColor = commentContentStrColor,
                                    entity = entity,
                                    commentUsernameStr = commentUsernameStr,
                                    commentContentStr = commentContentStr,
                                    isClickName = isClickName,
                                ) { clickName ->
                                    isClickName = clickName
                                }
                            }
                        }
                    } else {
                        mContext.let {
                            IncludeCommentNameUtils.getOfficialIconBitmap(
                                context = it,
                                url = entity.attestationIconUrl
                            ) { mOfficialIcon ->
                                val commentUsernameStr: SpannableStringBuilder = IncludeCommentNameUtils.getShowStyleOneStr(
                                    mContext = it,
                                    entity = entity,
                                    themeType = themeType,
                                    writeThemeColor = Color.parseColor("#048726"),
                                    blackThemeColor = Color.parseColor("#D7A462"),
                                    endSeparator = " : ",
                                    isEnableAttestation = false,
                                    officialIcon = mOfficialIcon,
                                ) { jumpEntity ->
                                    isClickName = true
                                    if (jumpEntity?.status != "WRITE_OFF") {
                                        jumpEntity?.userCode?.let { userCode ->
                                            jumpPersonal(
                                                userCode,
                                                mContext
                                            )
                                        }
                                    }
                                }
                                launch(Dispatchers.Main) {
                                    setContentStr(
                                        libCommentsItemCommentContent = libCommentsItemCommentContent,
                                        commentContentStrColor = commentContentStrColor,
                                        entity = entity,
                                        commentUsernameStr = commentUsernameStr,
                                        commentContentStr = commentContentStr,
                                        isClickName = isClickName,
                                    ) { clickName ->
                                        isClickName = clickName
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    val commentUsernameStr = SpannableStringBuilder("")
                    launch(Dispatchers.Main) {
                        setContentStr(
                            libCommentsItemCommentContent = libCommentsItemCommentContent,
                            commentContentStrColor = commentContentStrColor,
                            entity = entity,
                            commentUsernameStr = commentUsernameStr,
                            commentContentStr = commentContentStr,
                            isClickName = isClickName,
                        ) { clickName ->
                            isClickName = clickName
                        }
                    }
                }
            }
        }

        if (entity.isShowMore == true) {
            libCommentsItemReplyNum?.apply {
                visibility = View.VISIBLE
                val oneComment = if ((entity.commentLevel ?: "1") == "1") {
                    entity
                } else {
                    entity.oneLevelDTO
                }
                text = String.format("%s", "共${oneComment?.allReply ?: 0}条回复")
                setTextColor(Color.parseColor(if (themeType == AllCommentAdapterX.ShowTheme.THEME_WHITE) "#048726" else "#D7A462"))
                setDrawable(
                        rightDrawable = if (themeType == AllCommentAdapterX.ShowTheme.THEME_WHITE) ResourcesCompat.getDrawable(
                                context.resources,
                                R.drawable.lib_comments_activity_all_comments_hot_icon_more_right,
                                null
                        ) else ResourcesCompat.getDrawable(
                                context.resources,
                                R.drawable.lib_comments_activity_all_comments_hot_icon_more_right_yellow,
                                null
                        )
                )
                setRepeatClickListener {
                    oneComment?.let { mClickBlock?.invoke(COMMENT_LOAD_MORE, it, position) }
                            ?: run {
                                mContext.toast("${getShowCommentStr(commentObjectType)}数据异常")
                            }
                }
            }
        } else {
            libCommentsItemReplyNum?.visibility = View.GONE
        }
    }

    private fun setContentStr(
            libCommentsItemCommentContent: CommentTextView?,
            commentContentStrColor: Int,
            entity: CommentEntity,
            commentUsernameStr: SpannableStringBuilder,
            commentContentStr: String?,
            isClickName: Boolean,
            clickBlock: ((Boolean) -> Unit)?
    ) {
        libCommentsItemCommentContent?.apply {
            setTextColor(commentContentStrColor)
//            text = commentUsernameStr
//            movementMethod = LinkMovementMethod.getInstance()
            setOnLongClickListener {
                if (entity.showStatus != 1) {
                    mClickBlock?.invoke(COMMENT_SHOW_MORE, entity, position)
                }
                true
            }
            commentUsernameStr.append(commentContentStr)
            setContentStr(commentUsernameStr)
            setOnClickSpanListener(object : CommentTextView.OnClickSpanListener {
                override fun onClickContent() {
                    if (!isClickName && entity.showStatus != 1) {
                        mClickBlock?.invoke(COMMENT_REPLY, entity, position)
                    }
                    clickBlock?.invoke(false)
                }

                override fun onClickUser(user: String) {
                }

                override fun onClickExpandAndColl(isExpand: Boolean): Boolean {
                    return true
                }

            })
            // 回复内容
//            append(commentContentStr)
//            setRepeatClickListener {
//                if (!isClickName && entity.showStatus != 1) {
//                    clickBlock?.invoke(COMMENT_REPLY, entity, position)
//                }
//                isClickName = false
//            }
        }
    }

    fun setClickBlock(clickBlock: ((Int, Any, Int) -> Unit)?) {
        this.mClickBlock = clickBlock
    }

    protected fun getTime(createTimeLong: Long): CharSequence {
        val nowTime = System.currentTimeMillis()
        val returnTime = (nowTime - createTimeLong) / 1000
        return when {
            returnTime < 60 -> {
                "刚刚"
            }
            returnTime in 60..3599 -> {
                (returnTime / 60).toString() + "分钟前"
            }
            returnTime in 3600..86399 -> {
                (returnTime / 3600).toString() + "小时前"
            }
            returnTime in 86400..2591999 -> {
                (returnTime / 86400).toString() + "天前"
            }
            returnTime in 2592000..31103999 -> {
                (returnTime / 2592000).toString() + "个月前"
            }
            else -> {
                (returnTime / 31104000).toString() + "年前"
            }
        }
    }

    /**
     * 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情7视频详情
     */
    fun getShowCommentStr(commentObjectType: CommentRefType?): String {
        return if (commentObjectType == CommentRefType.REF_WRITER) {
            "留言"
        } else {
            "评论"
        }
    }

}