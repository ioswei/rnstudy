package com.sisyphe.comments.adapter

import android.animation.Animator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.RelativeLayout
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.airbnb.lottie.LottieAnimationView
import com.makeramen.roundedimageview.RoundedImageView
import com.poseidon.Poseidon
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.CommentEntity
import com.sisyphe.toolkit.CommonConstant

/**
 * @description
 * @author Kevin.He
 * @date 2020/9/17
 */
class AllCommentsListView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : LinearLayout(context, attrs, defStyleAttr) {

    var arrayList: MutableList<CommentEntity> = mutableListOf()

    private var mIAllCommentsAdapterListener: ICommentsAdapterListener? = null

    fun setOnClickListener(mIAllCommentsAdapterListener: ICommentsAdapterListener) {
        this.mIAllCommentsAdapterListener = mIAllCommentsAdapterListener
    }

    private fun notifyDataSetChanged() {
        removeAllViews()
        for (index in arrayList.indices) {
            val holder = onCreateViewHolder(this@AllCommentsListView)
            onBindViewHolder(holder, index)
        }
    }

    @SuppressLint("InflateParams")
    private fun onCreateViewHolder(parent: ViewGroup): RecyclerView.ViewHolder {
        val child = LayoutInflater.from(parent.context).inflate(R.layout.lib_comments_activity_all_comments_list_item, null, false)
        addView(child)
        return Holder(child)
    }

    /*fun getItemCount(): Int = arrayList.size

    fun getArraylist(): MutableList<CommentEntity> {
        return arrayList
    }*/

    fun tryDeteleItem(commentCode: String) {
        val index = getPosition(commentCode)
        if (index >= 0) {
            arrayList.removeAt(index)
            notifyDataSetChanged()
        }
    }

    fun getPosition(commentCode: String): Int {
        for ((index, item) in arrayList.withIndex()) {
            if (item.commentCode == commentCode) {
                return index
            }
        }
        return -1
    }

    private fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = arrayList[position]
        if (holder is Holder) {
            var iconHeadDefault = ContextCompat.getDrawable(context, R.drawable.lib_framework_man)
            if (item.gender != null) {// 性别 UNKNOWN 未知| MALE 男| FEMALE女",
                if ("UNKNOWN" == item.gender || "MALE" == item.gender) {
                    iconHeadDefault = ContextCompat.getDrawable(context, R.drawable.lib_framework_man)
                } else if ("FEMALE" == item.gender) {
                    iconHeadDefault = ContextCompat.getDrawable(context, R.drawable.lib_framework_woman)
                }
            }
            if (item.avatarUrl != null) {
                iconHeadDefault?.let {
                    holder.imgHead?.loadSrcImage(
                        url = item.avatarUrl ?: "",
                        placeDrawable = it,
                        errorDrawable = it
                    )
                }
            } else {
                iconHeadDefault?.let {
                    holder.imgHead?.loadSrcImage(
                        url = "",
                        placeDrawable = it,
                        errorDrawable = it
                    )
                }
            }

            if (item.name != null) {
                holder.itemName?.text = item.name
            }
            val responseShowStatus = item.showStatus
            if (responseShowStatus != null) {
                if (responseShowStatus > 1) {//显示
                    holder.itemContent?.text = item.content
                } else if (responseShowStatus == 1) {//不显示，显示不显示原因
                    holder.itemContent?.text = item.hideReason
                }
            } else if (item.content != null) {
                holder.itemContent?.text = item.content
            }
            val responseParentDTO = item.parentDTO
            if (responseParentDTO != null) {//父
                holder.itemBackToLayout?.visibility = View.VISIBLE
                val responseShowStatus1 = responseParentDTO.showStatus
                if (responseShowStatus1 != null) {
                    if (responseShowStatus1 > 1) {//显示
                        val name = if (null != responseParentDTO.name) {
                            responseParentDTO.name
                        } else {
                            "name"
                        }
                        holder.itemBackToContent?.text = formatStr((name?.length ?: 0) + 3, "@" + name + "  " + responseParentDTO.content)
                        holder.itemBackToContent?.setTextColor(Color.parseColor("#999999"))
                        holder.itemBackToLayout?.setRepeatClickListener {
                            mIAllCommentsAdapterListener?.itemClickListener(item.thumbsUp, item.commentCode, item.name)
                        }
                        holder.itemBackToLayout?.setOnLongClickListener {
                            mIAllCommentsAdapterListener?.moreDialogListener(
                                item.gender,
                                item.commentCode,
                                item.avatarUrl,
                                item.name,
                                item.userCode,
                                item.content
                            )
                            false
                        }
                    } else if (responseParentDTO.showStatus == 1) {//不显示，显示不显示原因
                        holder.itemBackToContent?.text = responseParentDTO.hideReason
                        holder.itemBackToContent?.setTextColor(Color.parseColor("#999999"))
                    }
                }
            } else {
                holder.itemBackToLayout?.visibility = View.GONE
            }

            val responseAllReply = item.allReply
            if (responseAllReply != null) {//显示回复数
                if (responseAllReply > 0) {
                    holder.itemBackNumLayout?.visibility = View.VISIBLE
                    holder.itemBackNum?.text = String.format("共%d条回复", responseAllReply)
                    holder.itemBackNumLayout?.setRepeatClickListener {
                        mIAllCommentsAdapterListener?.itemViewMoreBackListener(item.commentCode)
                    }
                } else {
                    holder.itemBackNumLayout?.visibility = View.GONE
                }
            } else {
                holder.itemBackNumLayout?.visibility = View.GONE
            }

            if (item.hasThumbsUp != null && item.thumbsUp != null) {//显示点赞
                holder.itemTvZan?.text = item.thumbsUp.toString()
                if (holder.itemTvZan?.text.toString().toInt() <= 0) {
                    holder.itemTvZan?.visibility = View.INVISIBLE
                } else {
                    holder.itemTvZan?.visibility = View.VISIBLE
                }

                if (0 == item.hasThumbsUp) {//点赞
                    holder.itemAllSvga?.progress = 1.0f
//                    holder.itemIvZan?.setImageResource(R.drawable.lib_comments_activity_all_comments_zan)
                    holder.itemTvZan?.setTextColor(Color.parseColor("#C20000"))
                } else {//不是点赞
                    holder.itemAllSvga?.progress = 0.0f
//                    holder.itemIvZan?.setImageResource(R.drawable.lib_comments_activity_all_comments_zan_false)
                    holder.itemTvZan?.setTextColor(Color.parseColor("#999999"))
                }
                holder.itemAllSvga?.tag = item.hasThumbsUp
                holder.itemTvZan?.tag = item.commentCode
                var isPlayOk = true
                holder.itemAllSvga?.setRepeatClickListener {
                    if (Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION).isEmpty()) {
                        LoginJumpUtils.oneKeyLogin(context)
                        return@setRepeatClickListener
                    }
                    if (0 != item.hasThumbsUp) {
                        if (isPlayOk) {
                            isPlayOk = false
                            holder.itemAllSvga.let {
                                mIAllCommentsAdapterListener?.thumbUpCommentSuccess(holder.itemTvZan, holder.itemAllSvga)
                                it.removeAllAnimatorListeners()
                                it.addAnimatorListener(object : Animator.AnimatorListener {
                                    override fun onAnimationStart(animation: Animator) {
                                    }

                                    override fun onAnimationEnd(animation: Animator) {
                                        if (!isPlayOk) mIAllCommentsAdapterListener?.thumbUpCommentListener(
                                            item.commentCode,
                                            holder.itemAllSvga.tag as Int,
                                            holder.itemTvZan,
                                            holder.itemAllSvga
                                        )
                                        isPlayOk = true
                                    }

                                    override fun onAnimationCancel(animation: Animator) {
                                    }

                                    override fun onAnimationRepeat(animation: Animator) {
                                    }

                                })
                                it.playAnimation()

                                //                            loadFabulousSVGA(context, it, holder.itemIvZan) {
                                //                                holder.itemIvZan?.setImageResource(R.drawable.lib_comments_activity_all_comments_zan)
                                //                                holder.itemTvZan?.setTextColor(Color.parseColor("#C20000"))
                                //                                mIAllCommentsAdapterListener?.thumbUpCommentListener(item.commentCode, holder.itemIvZan.tag as Int, holder.itemTvZan, holder.itemIvZan)
                                //                            }
                            }
                        }
                    } else {
                        holder.itemAllSvga.cancelAnimation()
                        mIAllCommentsAdapterListener?.thumbUpCommentListener(
                            item.commentCode,
                            holder.itemAllSvga.tag as Int,
                            holder.itemTvZan,
                            holder.itemAllSvga
                        )
                    }
                }
            }

            holder.itemTvTime?.text = item.createTimeLong?.let { getTime(it) }

            holder.itemView.setOnLongClickListener {
                mIAllCommentsAdapterListener?.moreDialogListener(item.gender, item.commentCode, item.avatarUrl, item.name, item.userCode, item.content)
                false
            }

            holder.itemIvMore?.setRepeatClickListener {
                mIAllCommentsAdapterListener?.moreDialogListener(item.gender, item.commentCode, item.avatarUrl, item.name, item.userCode, item.content)
            }

            holder.clRoot?.setRepeatClickListener {
                mIAllCommentsAdapterListener?.itemClickListener(item.thumbsUp, item.commentCode, item.name)
            }
            holder.itemContent?.setRepeatClickListener {
                mIAllCommentsAdapterListener?.itemClickListener(item.thumbsUp, item.commentCode, item.name)
            }
            holder.itemContent?.setOnLongClickListener {
                mIAllCommentsAdapterListener?.moreDialogListener(item.gender, item.commentCode, item.avatarUrl, item.name, item.userCode, item.content)
                false
            }
            holder.itemName?.setRepeatClickListener {
                mIAllCommentsAdapterListener?.itemViewPersonalHomepageListener(item)
            }
//            holder.itemName?.setOnLongClickListener {
//                mIAllCommentsAdapterListener?.moreDialogListener(item.gender, item.commentCode, item.avatarUrl, item.name, item.userCode, item.content)
//                false
//            }
            holder.imgHead?.setRepeatClickListener {
                mIAllCommentsAdapterListener?.itemViewPersonalHomepageListener(item)
            }
//            holder.imgHead?.setOnLongClickListener {
//                mIAllCommentsAdapterListener?.moreDialogListener(item.gender, item.commentCode, item.avatarUrl, item.name, item.userCode, item.content)
//                false
//            }
        }
    }

    private fun getTime(createTimeLong: Long): CharSequence? {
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

    fun insertData(arrayList: MutableList<CommentEntity>?) {
        this.arrayList.clear()
        if (arrayList != null) {
            this.arrayList.addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    fun insertDataMore(arrayList: MutableList<CommentEntity>) {
        this.arrayList.addAll(arrayList)
        notifyDataSetChanged()
    }

    private fun formatStr(length: Int, messageStr: String): SpannableString? {
        val returnStr = SpannableString(messageStr)
        returnStr.setSpan(ForegroundColorSpan(Color.parseColor("#DFA450")), 0, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
        return returnStr
    }

    inner class Holder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val clRoot: ConstraintLayout? = itemView.findViewById(R.id.lib_comments_all_comments_root)
        val imgHead: RoundedImageView? = itemView.findViewById(R.id.img_head)
        val itemName: TextView? = itemView.findViewById(R.id.item_name)
        val itemContent: TextView? = itemView.findViewById(R.id.item_content)

        val itemBackToLayout: LinearLayout? = itemView.findViewById(R.id.item_back_to_layout)
        val itemBackToContent: TextView? = itemView.findViewById(R.id.item_back_to_content)

        val itemTvTime: TextView? = itemView.findViewById(R.id.item_tv_time)
        val itemIvMore: ImageView? = itemView.findViewById(R.id.item_iv_more)

        //        val itemIvZan: ImageView? = itemView.findViewById(R.id.item_iv_zan)
        val itemTvZan: TextView? = itemView.findViewById(R.id.item_tv_zan)
        val itemAllSvga: LottieAnimationView? = itemView.findViewById(R.id.lib_comments_all_svga)

        val itemBackNumLayout: RelativeLayout? = itemView.findViewById(R.id.item_back_num_layout)
        val itemBackNum: TextView? = itemView.findViewById(R.id.item_back_num)
    }
}