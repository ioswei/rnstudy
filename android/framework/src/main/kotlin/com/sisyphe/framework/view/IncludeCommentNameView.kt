package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.text.SpannableString
import android.text.Spanned
import android.text.TextPaint
import android.text.method.LinkMovementMethod
import android.text.style.ClickableSpan
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkIncludeCommentNameBinding
import com.sisyphe.gaea.entity.CommentEntity

/**
 * 评论组件名称
 */
class IncludeCommentNameView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private var binding: LibFrameworkIncludeCommentNameBinding? = null

    // 评论对象
    private var mCommentEntity: CommentEntity? = null

    // 在哪里使用 0全部评论 1评论详情
    private var styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT

    // 主题样式 0白色主题 1黑色主题
    private var themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_BLACK

    init {
        binding = LibFrameworkIncludeCommentNameBinding.inflate(LayoutInflater.from(context), this, true)
    }

    /**
     * 设置数据内容
     *
     * @param entity
     * @param clickBlock 点击回调
     */
    fun setData(entity: CommentEntity, clickBlock: ((CommentEntity?) -> Unit)? = null) {
        this.mCommentEntity = entity
        val colorOne = if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            /*黑色主题*/
            Color.parseColor("#B3FFEDDC")
        } else {
            /*白色主题*/
            Color.parseColor("#FF7A7A7A")
        }
        binding?.libFrameworkIncludeCommentNameName?.setTextColor(colorOne)
        binding?.libFrameworkIncludeCommentNameNameBy?.setTextColor(colorOne)
        val colorTwo = if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            Color.parseColor("#FFDFD3C3")
        } else {
            Color.parseColor("#FF000000")
        }
        val mName = entity.name ?: ""

        if (entity.parentDTO?.commentLevel == "2" && (entity.status == "WRITE_OFF" || entity.parentDTO?.status == "WRITE_OFF")) {
            /*如果父级评论是二级评论并且当前评论或者父级评论有一个是注销的用户*/

            // “回复”文字标签
            binding?.libFrameworkIncludeCommentNameNameReplay?.apply {
                setTextColor(colorTwo)
                visibility = View.VISIBLE
            }
            if (entity.status == "WRITE_OFF" && entity.parentDTO?.status != "WRITE_OFF") {
                /*当前评论用户注销*/
                binding?.libFrameworkIncludeCommentNameName?.visibility = View.GONE
                binding?.libFrameworkIncludeCommentNameNameCancelLabel?.root?.visibility = View.VISIBLE
                binding?.libFrameworkIncludeCommentNameNameBy?.apply {
                    visibility = View.VISIBLE
                    text = entity.parentDTO?.name ?: ""
                }
                binding?.libFrameworkIncludeCommentNameNameCancelLabelBy?.root?.visibility = View.GONE
            } else if (entity.status != "WRITE_OFF" && entity.parentDTO?.status == "WRITE_OFF") {
                /*父级评论用户注销*/
                binding?.libFrameworkIncludeCommentNameName?.apply {
                    visibility = View.VISIBLE
                    text = entity.name ?: ""
                }
                binding?.libFrameworkIncludeCommentNameNameCancelLabel?.root?.visibility = View.GONE
                binding?.libFrameworkIncludeCommentNameNameBy?.visibility = View.GONE
                binding?.libFrameworkIncludeCommentNameNameCancelLabelBy?.root?.visibility = View.VISIBLE
            } else {
                /*当前和父级评论的用户都注销*/
                binding?.libFrameworkIncludeCommentNameName?.visibility = View.GONE
                binding?.libFrameworkIncludeCommentNameNameCancelLabel?.root?.visibility = View.VISIBLE
                binding?.libFrameworkIncludeCommentNameNameBy?.visibility = View.GONE
                binding?.libFrameworkIncludeCommentNameNameCancelLabelBy?.root?.visibility = View.VISIBLE
            }
            binding?.libFrameworkIncludeCommentNameName?.setRepeatClickListener {
                clickBlock?.invoke(entity)
            }
            binding?.libFrameworkIncludeCommentNameNameCancelLabel?.root?.setRepeatClickListener {
                clickBlock?.invoke(entity)
            }
            binding?.libFrameworkIncludeCommentNameNameBy?.setRepeatClickListener {
                clickBlock?.invoke(entity.parentDTO)
            }
            binding?.libFrameworkIncludeCommentNameNameCancelLabelBy?.root?.setRepeatClickListener {
                clickBlock?.invoke(entity.parentDTO)
            }
        } else {
            /*当前和父级评论的用户都没注销*/
            binding?.libFrameworkIncludeCommentNameName?.visibility = View.VISIBLE
            binding?.libFrameworkIncludeCommentNameNameCancelLabel?.root?.visibility = View.GONE
            binding?.libFrameworkIncludeCommentNameNameReplay?.visibility = View.GONE
            binding?.libFrameworkIncludeCommentNameNameBy?.visibility = View.GONE
            binding?.libFrameworkIncludeCommentNameNameCancelLabelBy?.root?.visibility = View.GONE
            if (entity.status == "WRITE_OFF") {
                binding?.libFrameworkIncludeCommentNameName?.visibility = View.GONE
                binding?.libFrameworkIncludeCommentNameNameCancelLabel?.root?.visibility = View.VISIBLE
                binding?.libFrameworkIncludeCommentNameNameCancelLabel?.root?.setRepeatClickListener {
                    clickBlock?.invoke(entity)
                }
            } else {
                binding?.libFrameworkIncludeCommentNameName?.apply {
                    // 如果是全部评论页并且父级评论是一级评论，或者是评论详情页并且父级评论是二级评论
                    if (entity.parentDTO?.commentLevel == "2") {
                        var parentName = entity.parentDTO?.name ?: ""
                        if (entity.parentDTO?.status == "WRITE_OFF") {
                            parentName = entity.parentDTO?.userCode ?: ""
                        }
                        val returnStr = SpannableString("$mName  回复  $parentName")
                        // 设置点击不同位置名字跳转，回复不用点击
                        for (i in 0..2) {
                            if (i != 1) {
                                returnStr.setSpan(
                                    object : ClickableSpan() {
                                        val clickComment = if (i == 0) entity else entity.parentDTO
                                        override fun updateDrawState(ds: TextPaint) {
                                            super.updateDrawState(ds)
                                            // 设置文本的颜色
                                            ds.color = colorOne
                                            // 超链接形式的下划线，false 表示不显示下划线，true表示显示下划线
                                            ds.isUnderlineText = false
                                        }

                                        override fun onClick(p0: View) {
                                            clickBlock?.invoke(clickComment)
                                        }
                                    },
                                    if (i == 0) 0 else (mName.length + 4),
                                    if (i == 0) mName.length + 2 else (mName.length + 4 + parentName.length + 2),
                                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                                )
                            } else {
                                returnStr.setSpan(
                                    ForegroundColorSpan(colorTwo),
                                    mName.length + 2,
                                    mName.length + 4,
                                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE
                                )
                            }
                        }
                        movementMethod = LinkMovementMethod.getInstance()
                        text = returnStr
                    } else {
                        text = mName
                        setRepeatClickListener {
                            /*进入个人主页*/
                            clickBlock?.invoke(entity)
                        }
                    }
                }
            }
        }
    }

    /**
     * 设置主题样式
     */
    fun setThemeType(
        fromType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
        themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_BLACK
    ) {
        this.styleType = fromType
        this.themeType = themeType
    }

    /**
     * 设置内容文字大小
     */
    fun setContentTextSize(textSizeDp: Float) {
        binding?.libFrameworkIncludeCommentNameName?.textSize = textSizeDp
        binding?.libFrameworkIncludeCommentNameNameBy?.textSize = textSizeDp
        binding?.libFrameworkIncludeCommentNameNameReplay?.textSize = textSizeDp
    }
}