package com.sisyphe.comments.adapter

import android.widget.TextView
import com.airbnb.lottie.LottieAnimationView
import com.sisyphe.gaea.entity.CommentEntity

/**
 * @description
 * @author Kevin.He
 * @date 2020/9/21
 */
interface ICommentsAdapterListener {

    fun moreDialogListener(
        commentGender: String?,
        commentCode: String?,
        commentHead: String?,
        commentUsername: String?,
        commentUserCode: String?,
        commentContent: String?
    )//更多对话框

    fun thumbUpCommentListener(commentCode: String?, tag: Int?, tv: TextView?, iv: LottieAnimationView?)//点赞
    fun thumbUpCommentSuccess(tv: TextView?, iv: LottieAnimationView?)//点赞
    fun itemClickListener(commentLikes: Int?, parentCode: String?, parentName: String?)//点击回复
    fun itemViewMoreBackListener(commentCode: String?)//点击查看所有
    fun itemViewPersonalHomepageListener(entity: CommentEntity)//点击进入个人主页
}