package com.sisyphe.framework.view

import android.animation.Animator
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import com.sisyphe.framework.LoginJumpUtils
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewThumpUpCommentCollectMoreBinding
import com.sisyphe.toolkit.CommonConstant
import com.poseidon.Poseidon
import com.sisyphe.toolkit.roundPx

class ThumpUpCommentCollectMoreView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibFrameworkViewThumpUpCommentCollectMoreBinding.inflate(LayoutInflater.from(context), this, true)

    private var isCollectSelect = false
    private var collectNum = -1
    private var collectNumZeroShow = true
    private var collectShowStyleType: ZeroStyleType = ZeroStyleType.NUMBER_STYLE
    private var isThumbUpSelect = false
    private var thumbUpNum = -1
    private var thumbUpNumZeroShow = true
    private var thumbUpShowStyleType: ZeroStyleType = ZeroStyleType.NUMBER_STYLE

    private var commentShowStyleType: ZeroStyleType = ZeroStyleType.NUMBER_STYLE

    private var clickBlock: ((ClickType) -> Unit)? = null

    // 动画是否播放完成
//    private var isCollectPlayOk = true
//    private var isThumpUpPlayOk = true
    private var isPlayOk = true

    private var mThemeType = AnimationThemeType.THEME_ONE

    private var selectColor = Color.parseColor("#C50000")
    private var unSelectColor = Color.parseColor("#C4C4C4")

    // 图标是否居左
    private var isDrawableLeft = true

    init {
        binding.libFrameworkViewOperateCollect.apply {
            addAnimatorListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(animator: Animator) {}
                override fun onAnimationEnd(animation: Animator) {
                    /* 收藏 */
                    if (!isPlayOk) {
                        clickBlock?.invoke(ClickType.CLICK_COLLECT_SELECT)
                    }
                    isPlayOk = true
                }

                override fun onAnimationCancel(animation: Animator) {}
                override fun onAnimationRepeat(animation: Animator) {}
            })
            setRepeatClickListener {
                if (Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION).isEmpty()) {
                    context.let { LoginJumpUtils.oneKeyLogin(it) }
                    return@setRepeatClickListener
                }
                if (!isCollectSelect) {
                    if (isPlayOk) {
                        isPlayOk = false
                        bindCollectData(collectNum + 1, true, collectNumZeroShow, collectShowStyleType)
                        playAnimation()
                    }
                } else {
                    isPlayOk = true
                    cancelAnimation()
                    bindCollectData(collectNum - 1, false, collectNumZeroShow, collectShowStyleType)
                    /*取消点赞*/
                    clickBlock?.invoke(ClickType.CLICK_COLLECT_UNSELECT)
                }
            }
        }
        binding.libFrameworkViewOperateCollectNum.setRepeatClickListener {
            binding.libFrameworkViewOperateCollect.performClick()
        }
        binding.libFrameworkViewOperateCollectCl.setRepeatClickListener {
            binding.libFrameworkViewOperateCollect.performClick()
        }

        binding.libFrameworkViewOperateThumpUp.apply {
            addAnimatorListener(object : Animator.AnimatorListener {
                override fun onAnimationStart(animator: Animator) {}
                override fun onAnimationEnd(animation: Animator) {
                    /* 点赞 */
                    if (!isPlayOk) {
                        clickBlock?.invoke(ClickType.CLICK_THUMP_UP_SELECT)
                    }
                    isPlayOk = true
                }

                override fun onAnimationCancel(animation: Animator) {}
                override fun onAnimationRepeat(animation: Animator) {}
            })
            setRepeatClickListener {
                if (Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION).isEmpty()) {
                    context.let { LoginJumpUtils.oneKeyLogin(it) }
                    return@setRepeatClickListener
                }
                if (!isThumbUpSelect) {
                    if (isPlayOk) {
                        isPlayOk = false
                        bindThumbUpData(thumbUpNum + 1, true, thumbUpNumZeroShow, thumbUpShowStyleType)
                        playAnimation()
                    }
                } else {
                    isPlayOk = true
                    cancelAnimation()
                    bindThumbUpData(thumbUpNum - 1, false, thumbUpNumZeroShow, thumbUpShowStyleType)
                    /*取消点赞*/
                    clickBlock?.invoke(ClickType.CLICK_THUMP_UP_UNSELECT)
                }
            }
        }
        binding.libFrameworkViewOperateThumpUpNum.setRepeatClickListener {
            binding.libFrameworkViewOperateThumpUp.performClick()
        }
        binding.libFrameworkViewOperateThumpUpCl.setRepeatClickListener {
            binding.libFrameworkViewOperateThumpUp.performClick()
        }

        binding.libFrameworkViewOperateCommentCl.apply {
            setRepeatClickListener {
                clickBlock?.invoke(ClickType.CLICK_COMMENT)
            }
        }

        binding.libFrameworkViewOperateMore.apply {
            setRepeatClickListener {
                clickBlock?.invoke(ClickType.CLICK_MORE)
            }
        }

        binding.libFrameworkViewOperateShareNum.apply {
            setRepeatClickListener {
                clickBlock?.invoke(ClickType.CLICK_SHARE)
            }
        }

        binding.root.setRepeatClickListener {  }

        bindAnimationTheme()
    }

    /**
     * 设置显示布局
     *
     * @param isShowShare 是否显示分享
     * @param isShowCollect 是否显示收藏
     * @param isShowComment 是否显示评论
     * @param isShowThumpUp 是否显示点赞
     * @param isShowMore 是否显示更多
     */
    fun bindDataView(
        isShowShare: Boolean = false,
        isShowCollect: Boolean = false,
        isShowComment: Boolean = false,
        isShowThumpUp: Boolean = false,
        isShowMore: Boolean = false
    ) {
        binding.libFrameworkViewOperateShareNum.apply {
            visibility = if (isShowShare) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libFrameworkViewOperateCollectCl.apply {
            visibility = if (isShowCollect) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libFrameworkViewOperateCommentCl.apply {
            visibility = if (isShowComment) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libFrameworkViewOperateThumpUpCl.apply {
            visibility = if (isShowThumpUp) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
        binding.libFrameworkViewOperateMore.apply {
            visibility = if (isShowMore) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }
    }

    /**
     * 设置收藏数据
     *
     * @param num 收藏数
     * @param isSelect 是否收藏
     * @param numZeroShow 数量为0是否显示
     */
    fun bindCollectData(
        num: Int,
        isSelect: Boolean,
        numZeroShow: Boolean = true,
        showStyleType: ZeroStyleType = ZeroStyleType.NUMBER_STYLE
    ) {
        this.collectNum = if (num < 0) 0 else num
        this.isCollectSelect = isSelect
        this.collectNumZeroShow = numZeroShow
        this.collectShowStyleType = showStyleType
        binding.libFrameworkViewOperateCollectNum.apply {
            visibility = if (binding.libFrameworkViewOperateCollect.visibility == View.VISIBLE) {
                if (numZeroShow) {
                    View.VISIBLE
                } else {
                    if (num > 0) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
            } else {
                View.GONE
            }
            setTextColor(
                if (isSelect) {
                    selectColor
                } else {
                    unSelectColor
                }
            )
            text = if (collectNum > 999) "999+" else {
                if (collectNum > 0) {
                    "$collectNum"
                } else {
                    if (showStyleType == ZeroStyleType.NUMBER_STYLE) {
                        "$collectNum"
                    } else {
                        "收藏"
                    }
                }
            }
        }
        binding.libFrameworkViewOperateCollect.apply {
            progress = if (isSelect) {
                1.0f
            } else {
                0.0f
            }
        }
    }

    /**
     * 设置评论数据
     *
     * @param num 数量
     * @param numZeroShow 数量为0是否显示
     */
    fun bindCommentNum(
        num: Int,
        numZeroShow: Boolean = true,
        showStyleType: ZeroStyleType = ZeroStyleType.NUMBER_STYLE
    ) {
        this.commentShowStyleType = showStyleType
        binding.libFrameworkViewOperateCommentNum.apply {
            text = if (numZeroShow) {
                if (num > 999) "999+" else {
                    if (num > 0) {
                        "$num"
                    } else {
                        if (showStyleType == ZeroStyleType.NUMBER_STYLE) {
                            "$num"
                        } else {
                            "评论"
                        }
                    }
                }
            } else {
                if (num <= 0) "" else (if (num > 999) "999+" else "$num")
            }
            setTextColor(unSelectColor)
        }
    }

    /**
     * 设置点赞数据
     *
     * @param num 点赞数
     * @param isSelect 是否点赞
     * @param numZeroShow 数量为0是否显示
     * @param showStyleType
     */
    fun bindThumbUpData(
        num: Int,
        isSelect: Boolean,
        numZeroShow: Boolean = true,
        showStyleType: ZeroStyleType = ZeroStyleType.NUMBER_STYLE
    ) {
        this.thumbUpNum = if (num < 0) 0 else num
        this.isThumbUpSelect = isSelect
        this.thumbUpNumZeroShow = numZeroShow
        this.thumbUpShowStyleType = showStyleType
        binding.libFrameworkViewOperateThumpUpNum.apply {
            visibility = if (binding.libFrameworkViewOperateThumpUp.visibility == View.VISIBLE) {
                if (numZeroShow) {
                    View.VISIBLE
                } else {
                    if (num > 0) {
                        View.VISIBLE
                    } else {
                        View.GONE
                    }
                }
            } else {
                View.GONE
            }
            setTextColor(
                if (isSelect) {
                    selectColor
                } else {
                    unSelectColor
                }
            )
            text = if (thumbUpNum > 999) "999+" else {
                if (thumbUpNum > 0) {
                    "$thumbUpNum"
                } else {
                    if (showStyleType == ZeroStyleType.NUMBER_STYLE) {
                        "$thumbUpNum"
                    } else {
                        "点赞"
                    }
                }
            }
        }
        binding.libFrameworkViewOperateThumpUp.apply {
            progress = if (isSelect) {
                1.0f
            } else {
                0.0f
            }
        }
    }

    /**
     * 设置点击回调
     */
    fun bindClickBlock(block: (ClickType) -> Unit) {
        clickBlock = block
    }

    /**
     * 设置动画样式
     */
    fun bindAnimationTheme(themeType: AnimationThemeType = AnimationThemeType.THEME_ONE) {
        mThemeType = themeType
        when (themeType) {
            AnimationThemeType.THEME_ONE -> {
                selectColor = Color.parseColor("#C50000")
                unSelectColor = Color.parseColor("#7A7A7A")
                binding.libFrameworkViewOperateCollect.apply {
                    setAnimation("json/comment_collect_new_two.json")
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 18f.roundPx()
                    mLayoutParams.height = 18f.roundPx()
                    layoutParams = mLayoutParams
                }
                binding.libFrameworkViewOperateCommentNum.apply {
                    setTextColor_(unSelectColor)
                }
                binding.libFrameworkViewOperateCommentIcon.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 18f.roundPx()
                    mLayoutParams.height = 18f.roundPx()
                    layoutParams = mLayoutParams
                    setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_square_comment_new, null))
                }
                binding.libFrameworkViewOperateThumpUp.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 18f.roundPx()
                    mLayoutParams.height = 18f.roundPx()
                    layoutParams = mLayoutParams
                    setAnimation("json/comment_thumb_up_new_two.json")
                }
                binding.libFrameworkViewOperateMore.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 26f.roundPx()
                    mLayoutParams.height = 18f.roundPx()
                    layoutParams = mLayoutParams
                    setPadding(12f.roundPx(), 0, 0, 0)
                    setImageDrawable(
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_comments_activity_all_comments_point,
                            null
                        )
                    )
                }
            }

            AnimationThemeType.THEME_TWO -> {
                selectColor = Color.parseColor("#C50000")
                unSelectColor = Color.parseColor("#C4C4C4")
                binding.libFrameworkViewOperateShareNum.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = LayoutParams.WRAP_CONTENT
                    mLayoutParams.height = 34f.roundPx()
                    layoutParams = mLayoutParams
                    gravity = Gravity.CENTER
                    setPadding(3f.roundPx(), 3f.roundPx(), 3f.roundPx(), 3f.roundPx())
                    val drawableResource = R.drawable.lib_framework_ic_square_share
                    if (isDrawableLeft) {
                        setLeftDrawable(drawableResource)
                    } else {
                        setRightDrawable(drawableResource)
                    }
                    setLeftDrawableWidth(24f.roundPx())
                    setLeftDrawableHeight(24f.roundPx())
                    setTextColor_(unSelectColor)
                }
                binding.libFrameworkViewOperateCollect.apply {
                    setAnimation("json/dynamic_collect.json")
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 24f.roundPx()
                    mLayoutParams.height = 34f.roundPx()
                    layoutParams = mLayoutParams
                }
                binding.libFrameworkViewOperateCommentNum.apply {
                    setTextColor_(unSelectColor)
                }
                binding.libFrameworkViewOperateCommentIcon.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 24f.roundPx()
                    mLayoutParams.height = 24f.roundPx()
                    layoutParams = mLayoutParams
                    setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_square_comment_three, null))
                }
                binding.libFrameworkViewOperateThumpUp.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 24f.roundPx()
                    mLayoutParams.height = 30f.roundPx()
                    layoutParams = mLayoutParams
                    setPadding(0, 0, 0, 1f.roundPx())
                    setAnimation("json/dynamic_thumb_up.json")
                }
                binding.libFrameworkViewOperateMore.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 32f.roundPx()
                    mLayoutParams.height = 34f.roundPx()
                    layoutParams = mLayoutParams
                    setPadding(12f.roundPx(), 0, 0, 0)
                    setImageDrawable(
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_comments_activity_all_comments_point,
                            null
                        )
                    )
                }
            }

            AnimationThemeType.THEME_THREE -> {
                selectColor = Color.parseColor("#FFDFA450")
                unSelectColor = Color.parseColor("#88DFA450")
                binding.libFrameworkViewOperateCollect.apply {
                    setAnimation("json/comment_collect.json")
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 16f.roundPx()
                    mLayoutParams.height = 16f.roundPx()
                    layoutParams = mLayoutParams
                }
                binding.libFrameworkViewOperateCommentNum.apply {
                    setTextColor_(unSelectColor)
                }
                binding.libFrameworkViewOperateCommentIcon.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 16f.roundPx()
                    mLayoutParams.height = 16f.roundPx()
                    layoutParams = mLayoutParams
                    setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_square_comment, null))
                }
                binding.libFrameworkViewOperateThumpUp.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 16f.roundPx()
                    mLayoutParams.height = 16f.roundPx()
                    layoutParams = mLayoutParams
                    setAnimation("json/thumbs_orange.json")
                }
                binding.libFrameworkViewOperateMore.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 24f.roundPx()
                    mLayoutParams.height = 16f.roundPx()
                    layoutParams = mLayoutParams
                    setPadding(12f.roundPx(), 0, 0, 0)
                    setImageDrawable(
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_comments_activity_all_comments_point_two,
                            null
                        )
                    )
                }
            }

            AnimationThemeType.THEME_FOUR -> {
                selectColor = Color.parseColor("#C50000")
                unSelectColor = Color.parseColor("#66000000")
                binding.libFrameworkViewOperateCollect.apply {
                    setAnimation("json/comment_collect_new_two.json")
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 20f.roundPx()
                    mLayoutParams.height = 20f.roundPx()
                    layoutParams = mLayoutParams
                }
                binding.libFrameworkViewOperateCommentNum.apply {
                    setTextColor_(unSelectColor)
                }
                binding.libFrameworkViewOperateCommentIcon.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 20f.roundPx()
                    mLayoutParams.height = 20f.roundPx()
                    layoutParams = mLayoutParams
                    setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_square_comment_new, null))
                }
                binding.libFrameworkViewOperateThumpUp.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 20f.roundPx()
                    mLayoutParams.height = 20f.roundPx()
                    layoutParams = mLayoutParams
                    setAnimation("json/comment_thumb_up_new_two.json")
                }
                binding.libFrameworkViewOperateMore.apply {
                    val mLayoutParams = layoutParams
                    mLayoutParams.width = 24f.roundPx()
                    mLayoutParams.height = 16f.roundPx()
                    layoutParams = mLayoutParams
                    setPadding(12f.roundPx(), 0, 0, 0)
                    setImageDrawable(
                        ResourcesCompat.getDrawable(
                            resources,
                            R.drawable.lib_comments_activity_all_comments_point,
                            null
                        )
                    )
                }
            }
        }
    }

    /**
     * 设置Item宽度展示样式
     */
    fun setItemWidthStyle(itemWidthStyle: ItemWidthStyle = ItemWidthStyle.Wrap) {
        val width = when(itemWidthStyle) {
            ItemWidthStyle.Wrap -> {
                LayoutParams.WRAP_CONTENT
            }
            ItemWidthStyle.Fill -> {
                0
            }
        }
        binding.libFrameworkViewOperateShareNum.apply { layoutParams.width = width }
        binding.libFrameworkViewOperateCollectCl.apply { layoutParams.width = width }
        binding.libFrameworkViewOperateCommentCl.apply { layoutParams.width = width }
        binding.libFrameworkViewOperateThumpUpCl.apply { layoutParams.width = width }
        binding.libFrameworkViewOperateMore.apply { layoutParams.width = width }
    }

    /**
     * Item宽度展示样式
     */
    enum class ItemWidthStyle() {
        /**包裹内容*/
        Wrap,
        /**撑满全屏*/
        Fill,
    }

    /**
     * 方向
     */
    fun setDrawableIconDirection(isDrawableLeft: Boolean) {
        this.isDrawableLeft = isDrawableLeft
        if (isDrawableLeft) {
            // 分享
            binding.libFrameworkViewOperateShareNum.setLeftDrawable(
                R.drawable.lib_framework_ic_square_comment
            )

            // 收藏
            binding.libFrameworkViewOperateCollect.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.startToStart = LayoutParams.PARENT_ID
                mLayoutParams.endToStart = binding.libFrameworkViewOperateCollectNum.id
                mLayoutParams.startToEnd = LayoutParams.UNSET
                layoutParams = mLayoutParams
            }
            binding.libFrameworkViewOperateCollectNum.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.startToStart = LayoutParams.UNSET
                mLayoutParams.startToEnd = binding.libFrameworkViewOperateCollect.id
                mLayoutParams.endToEnd = LayoutParams.PARENT_ID
                layoutParams = mLayoutParams
                setPadding(4f.roundPx(), 0, 0, 0)
            }

            // 评论
            binding.libFrameworkViewOperateCommentIcon.apply {
                setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_square_comment, null))
            }

            // 点赞
            binding.libFrameworkViewOperateThumpUp.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.startToStart = LayoutParams.PARENT_ID
                mLayoutParams.endToStart = binding.libFrameworkViewOperateThumpUpNum.id
                mLayoutParams.startToEnd = LayoutParams.UNSET
                layoutParams = mLayoutParams
            }
            binding.libFrameworkViewOperateThumpUpNum.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.startToStart = LayoutParams.UNSET
                mLayoutParams.endToEnd = LayoutParams.PARENT_ID
                mLayoutParams.startToEnd = binding.libFrameworkViewOperateThumpUp.id
                layoutParams = mLayoutParams
                setPadding(4f.roundPx(), 0, 0, 0)
            }
        } else {
            // 分享
            binding.libFrameworkViewOperateShareNum.setRightDrawable(
                R.drawable.lib_framework_ic_square_comment
            )

            // 收藏
            binding.libFrameworkViewOperateCollectNum.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.startToStart = LayoutParams.PARENT_ID
                mLayoutParams.endToStart = binding.libFrameworkViewOperateCollect.id
                mLayoutParams.startToEnd = LayoutParams.UNSET
                layoutParams = mLayoutParams
                setPadding(0, 0, 4f.roundPx(), 0)
            }
            binding.libFrameworkViewOperateCollect.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.startToStart = LayoutParams.UNSET
                mLayoutParams.endToEnd = LayoutParams.PARENT_ID
                mLayoutParams.startToEnd = binding.libFrameworkViewOperateCollectNum.id
                layoutParams = mLayoutParams
            }

            // 评论
            binding.libFrameworkViewOperateCommentIcon.apply {
                setImageDrawable(ResourcesCompat.getDrawable(resources, R.drawable.lib_framework_ic_square_comment, null))
            }

            // 点赞
            binding.libFrameworkViewOperateThumpUpNum.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.startToStart = LayoutParams.PARENT_ID
                mLayoutParams.endToStart = binding.libFrameworkViewOperateThumpUp.id
                mLayoutParams.startToEnd = LayoutParams.UNSET
                layoutParams = mLayoutParams
                setPadding(0, 0, 4f.roundPx(), 0)
            }
            binding.libFrameworkViewOperateThumpUp.apply {
                val mLayoutParams = layoutParams as LayoutParams
                mLayoutParams.startToStart = LayoutParams.UNSET
                mLayoutParams.endToEnd = LayoutParams.PARENT_ID
                mLayoutParams.startToEnd = binding.libFrameworkViewOperateThumpUpNum.id
                layoutParams = mLayoutParams
            }
        }
    }

    enum class ClickType(val describe: String) {
        CLICK_COLLECT_SELECT("收藏"),
        CLICK_COLLECT_UNSELECT("取消收藏"),
        CLICK_THUMP_UP_SELECT("点赞"),
        CLICK_THUMP_UP_UNSELECT("取消点赞"),
        CLICK_COMMENT("评论"),
        CLICK_MORE("更多"),
        CLICK_SHARE("分享"),
    }

    enum class AnimationThemeType(val describe: String) {
        THEME_ONE("样式一-我的评论样式"),
        THEME_TWO("样式二-图书详情样式"),
        THEME_THREE("样式三-全部评论黑暗模式"),
        THEME_FOUR("样式四-全部评论白色样式"),
    }

    enum class ZeroStyleType(val describe: String) {
        NUMBER_STYLE("显示数字"),
        STRING_STYLE("显示汉字"),
    }

}