package com.sisyphe.comments.adapter

import android.animation.Animator
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsItemModuleCommentBinding
import com.sisyphe.framework.utils.setDrawable
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.gaea.entity.UserEntity

class CommentModuleAdapter : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val items = mutableListOf<CommentEntity>()
    private lateinit var mContext: Context
    private var clickBlock: ((Int, Any, Int) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        mContext = parent.context
        return MyViewHolder(LibCommentsItemModuleCommentBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = items[position]
        if (holder is MyViewHolder) {
            holder.binding.libCommentsItemModuleCommentName.setTextColor(Color.parseColor("#FF7A7A7A"))
            holder.binding.libCommentsItemModuleCommentCancelLabel.root.visibility = View.GONE
            var mName = item.name
            if (item.status == "WRITE_OFF") {
                /*用户注销*/
                holder.binding.libCommentsItemModuleCommentName.setTextColor(Color.parseColor("#FF7A7A7A"))
                holder.binding.libCommentsItemModuleCommentCancelLabel.root.visibility = View.VISIBLE
                mName = ""
            }

            val userEntity = UserEntity(
                    avatarUrl = item.avatarUrl,
                    status = item.status ?: "NORMAL",
                    gender = item.gender,
                    userIdentityInfoResponses = item.userIdentityInfoResponses
            )
            holder.binding.libCommentsItemModuleCommentHead.apply {
                bindData(userEntity)
            }
            holder.binding.libCommentsItemModuleCommentName.apply {
                text = mName
            }
            holder.binding.libCommentsItemModuleCommentIcon.apply {
                bindData(userEntity)
            }
            if (position == (itemCount - 1)) {
                holder.binding.libCommentsItemModuleCommentDivider.visibility = View.GONE
            } else {
                holder.binding.libCommentsItemModuleCommentDivider.visibility = View.VISIBLE
            }
            holder.binding.libCommentsItemModuleCommentContent.text = item.content

            holder.binding.libCommentsItemModuleCommentTime.text = item.createTimeLong?.let { getTime(it) }
            holder.binding.libCommentsItemModuleCommentAddress.text = if (item.ipAddress.isNotEmpty()) {
                holder.binding.libCommentsItemModuleCommentAddress.visibility = View.VISIBLE
                String.format("来自%s", item.ipAddress)
            } else {
                holder.binding.libCommentsItemModuleCommentAddress.visibility = View.GONE
                ""
            }
            holder.binding.root.setRepeatClickListener {
                clickBlock?.invoke(AllCommentAdapterX.COMMENT_LOAD_MORE, item, position)
            }
            item.thumbsUp?.let {
                holder.binding.libCommentsItemCommentStyleOneFabulousNum.text = if (it > 0) {
                    "$it"
                } else ""
            }
            holder.binding.libCommentsItemModuleCommentFabulous.apply {
                setAnimation("json/thumbs.json")
                progress = if (item.hasThumbsUp == 0) {
                    holder.binding.libCommentsItemCommentStyleOneFabulousNum.isSelected = true
                    1.0f
                } else {
                    holder.binding.libCommentsItemCommentStyleOneFabulousNum.isSelected = false
                    0.0f
                }
                // 动画是否播放完成
                var isPlayOk = true
                setRepeatClickListener {
                    if (LoginJumpUtils.isLoginJump(mContext, true)) {
                        if (0 != item.hasThumbsUp) {
                            if (isPlayOk) {
                                isPlayOk = false
                                holder.binding.libCommentsItemCommentStyleOneFabulousNum.apply {
                                    isSelected = true
                                    text = String.format("${(item.thumbsUp ?: 0) + 1}")
                                    visibility = View.VISIBLE
                                }
                                removeAllAnimatorListeners()
                                addAnimatorListener(object : Animator.AnimatorListener {
                                    override fun onAnimationStart(animation: Animator) {}
                                    override fun onAnimationEnd(animation: Animator) {
                                        /*点赞*/
                                        if (!isPlayOk) clickBlock?.invoke(AllCommentAdapterX.COMMENT_ADD_FABULOUS, item, position)
                                        isPlayOk = true
                                    }

                                    override fun onAnimationCancel(animation: Animator) {}
                                    override fun onAnimationRepeat(animation: Animator) {}
                                })
                                playAnimation()
                            }
                        } else {
                            cancelAnimation()
                            /*取消点赞*/
                            clickBlock?.invoke(AllCommentAdapterX.COMMENT_DEL_FABULOUS, item, position)
                        }
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return items.size
    }

    fun insertData(data: MutableList<CommentEntity>?) {
        items.clear()
        if (!data.isNullOrEmpty()) {
            items.addAll(data)
        }
        notifyDataSetChanged()
    }

    private class MyViewHolder(val binding: LibCommentsItemModuleCommentBinding) : RecyclerView.ViewHolder(binding.root)

    private fun getTime(createTimeLong: Long): CharSequence {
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

    fun setClickBlock(clickBlock: ((Int, Any, Int) -> Unit)) {
        this.clickBlock = clickBlock
    }

}