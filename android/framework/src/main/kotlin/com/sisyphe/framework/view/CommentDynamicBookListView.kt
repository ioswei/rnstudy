package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableStringBuilder
import android.text.style.StyleSpan
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.comments.view.CommentTextView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewCommentDynamicBookListBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.BookExtractCommentEntity
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx

/**
 * 阅读动态内容通用控件
 */
class CommentDynamicBookListView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibFrameworkViewCommentDynamicBookListBinding.inflate(LayoutInflater.from(context), this, true)

    private var currentShowType = ShowType.TYPE_TWO
    private var mDynamicEntity: BookExtractCommentEntity? = null

    /**
     * 绑定数据
     * @param dynamicEntity 视频
     * @param showType 展示样式
     * @param comeFromType 来源页面
     * @param clickBlock 点击回调
     */
    fun bindData(
        dynamicEntity: BookExtractCommentEntity,
        showType: ShowType = ShowType.TYPE_TWO,
        comeFromType: ComeFromType = ComeFromType.TYPE_OTHER,
        clickBlock: (() -> Unit)? = null
    ) {
        currentShowType = showType
        mDynamicEntity = dynamicEntity
        initViewShowType()

        binding.libFrameworkViewCommentDynamicBookListBg.apply {
            setRepeatClickListener {
                clickBlock?.invoke() ?: run {
                    binding.root.setRepeatClickListener {
                        ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                            .withString(CommonConstant.BundleKey.CATEGORY_ID, dynamicEntity.getId() ?: "")
                            .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 10)
                            .navigation()
                    }
                }
            }
        }
        binding.libFrameworkViewCommentDynamicBookListUser.apply {
            text = buildSpannedString {
                append(
                    if (comeFromType == ComeFromType.TYPE_COMMENT_PRAISE) {
                        "我"
                    } else {
                        "${dynamicEntity.reviewUser?.name} "
                    }, StyleSpan(Typeface.BOLD), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE
                )
                append("的${dynamicEntity.getReviewTypeStr()}：")
            }
        }
        binding.libFrameworkViewCommentDynamicBookListTitle.apply {
            setOpenSuffix(" 全部")
            maxLines = 3
            setContentStr(SpannableStringBuilder(dynamicEntity.readBookInfo?.remarks))
            setOnClickSpanListener(object : CommentTextView.OnClickSpanListener {
                override fun onClickContent() {
                    binding.libFrameworkViewCommentDynamicBookListBg.performClick()
                }

                override fun onClickUser(user: String) {
                    binding.libFrameworkViewCommentDynamicBookListBg.performClick()
                }

                override fun onClickExpandAndColl(isExpand: Boolean): Boolean {
                    binding.libFrameworkViewCommentDynamicBookListBg.performClick()
                    return false
                }
            })
        }
        binding.libFrameworkViewCommentDynamicBookListCover.apply {
            loadSrcImage(
                url = dynamicEntity.readBookInfo?.bookListImage ?: "",
                placeResource = R.drawable.lib_comments_video_comment_pld,
                errorResource = R.drawable.lib_comments_video_comment_pld
            )
        }
    }

    private fun initViewShowType() {
        when (currentShowType) {
            ShowType.TYPE_ONE -> {
                binding.libFrameworkViewCommentDynamicBookListBg.apply {
                    setBackgroundResource(R.drawable.lib_framework_shape_gray_corners_2_two)
                    setPadding(12f.roundPx(), 12f.roundPx(), 12f.roundPx(), 12f.roundPx())
                }
                binding.libFrameworkViewCommentDynamicBookListUser.apply {
                    visibility = View.VISIBLE
                    setTextColor(Color.parseColor("#7A7A7A"))
                }
                binding.libFrameworkViewCommentDynamicBookListTitle.apply {
                    setTextColor(Color.parseColor("#7A7A7A"))
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
                    typeface = Typeface.defaultFromStyle(Typeface.BOLD)
                }
            }

            ShowType.TYPE_TWO -> {
                binding.libFrameworkViewCommentDynamicBookListBg.apply {
                    setBackgroundColor(Color.parseColor("#00FFFFFF"))
                    setPadding(0f.roundPx(), 0f.roundPx(), 0f.roundPx(), 0f.roundPx())
                }
                binding.libFrameworkViewCommentDynamicBookListUser.apply {
                    visibility = View.GONE
                }
                binding.libFrameworkViewCommentDynamicBookListTitle.apply {
                    setTextColor(Color.parseColor("#000000"))
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                    typeface = Typeface.defaultFromStyle(Typeface.NORMAL)
                }
            }
        }
    }

    enum class ShowType(val describe: String) {
        TYPE_ONE("带灰色背景，带用户名样式"),
        TYPE_TWO("无背景样式")
    }

    enum class ComeFromType(val describe: String) {
        TYPE_COMMENT_PRAISE("评论与赞页面使用"),
        TYPE_OTHER("其它页面使用")
    }

}