package com.sisyphe.comments.holder

import android.content.Context
import android.graphics.Color
import android.text.Html
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.comments.adapter.AllCommentAdapterX
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibCommentsItemCommentObjectBinding
import com.sisyphe.framework.event.FinishIntoCommentActivityEvent
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.toCalendar
import com.sisyphe.gaea.entity.CommentObjEntity
import com.sisyphe.gaea.entity.CommentRefType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.TimeUtil
import com.sisyphe.toolkit.roundPx
import org.greenrobot.eventbus.EventBus

/**
 * 评论对象
 * @param styleType 在哪里使用 0全部评论 1评论详情
 * @param themeType 主题样式 0白色主题 1黑色主题
 */
class CommentObjectViewHolder(
    val mContext: Context,
    var styleType: AllCommentAdapterX.ShowStyle = AllCommentAdapterX.ShowStyle.ALL_COMMENT,
    var themeType: AllCommentAdapterX.ShowTheme = AllCommentAdapterX.ShowTheme.THEME_WHITE,
    var objectType: CommentRefType = CommentRefType.REF_EMPTY,
    var sourceName: String = "",
    var binding: LibCommentsItemCommentObjectBinding
) : RecyclerView.ViewHolder(binding.root) {

    /**
     * 绑定数据
     *
     * @param commentObjectType 关联类型 1文章2阅历3商品4天地千问5文化活动6作家详情7视频详情
     */
    fun bindingData(
        entity: CommentObjEntity? = null,
        commentObjectType: CommentRefType? = null
    ) {
        themeType = if (commentObjectType == CommentRefType.REF_ASKED) {
            AllCommentAdapterX.ShowTheme.THEME_BLACK
        } else {
            AllCommentAdapterX.ShowTheme.THEME_WHITE
        }
        if (themeType == AllCommentAdapterX.ShowTheme.THEME_WHITE) {
            binding.libCommentsItemCommentObjectDel.setBackgroundResource(R.drawable.lib_comments_bg_object_layout_two)
            binding.libCommentsItemCommentObjectDelContent.setTextColor(Color.parseColor("#FFDFD3C3"))
            binding.libCommentsItemCommentObjectDelCover.setBackgroundResource(R.drawable.lib_comments_bg_object_cover_layout)
            binding.libCommentsItemCommentObjectDelCover.setImageResource(R.drawable.lib_framework_ic_empty_two)
        }
        if (entity == null) {
            binding.libCommentsItemCommentObjectDel.visibility = View.VISIBLE
            binding.libCommentsItemCommentObjectBookExtractDel.visibility = View.GONE

            if (objectType == CommentRefType.REF_VIDEO) {
                binding.libCommentsItemCommentObjectDelDivide.visibility = View.GONE
                binding.libCommentsItemCommentObjectDelCover.visibility = View.GONE
                binding.libCommentsItemCommentObjectVideoDelCover.visibility = View.VISIBLE
                binding.libCommentsItemCommentObjectDel.setBackgroundResource(R.drawable.lib_comments_bg_object_video_layout)
            } else {
                binding.libCommentsItemCommentObjectDelCover.visibility = View.VISIBLE
                binding.libCommentsItemCommentObjectVideoDelCover.visibility = View.GONE
                binding.libCommentsItemCommentObjectDelDivide.visibility = View.VISIBLE
            }

            val hintStr = if (commentObjectType == CommentRefType.REF_COMMODITY) {
                "该商品已失效"
            } else {
                "该内容已被删除"
            }
            binding.libCommentsItemCommentObjectDelContent.text = String.format("— $hintStr —")
            binding.libCommentsItemCommentObjectNormal.visibility = View.GONE
            binding.libCommentsItemCommentObjectBookExtract.visibility = View.GONE
            binding.libCommentsItemCommentObjectDynamicBookList.visibility = View.GONE
            binding.libCommentsItemCommentObjectDynamicRead.visibility = View.GONE
        } else {
            binding.libCommentsItemCommentObjectDel.visibility = View.GONE
            binding.libCommentsItemCommentObjectBookExtractDel.visibility = View.GONE

            binding.libCommentsItemCommentObjectBookExtract.visibility = View.GONE
            binding.libCommentsItemCommentObjectDynamicBookList.visibility = View.GONE
            binding.libCommentsItemCommentObjectDynamicRead.visibility = View.GONE
            binding.libCommentsItemCommentObjectNormal.visibility = View.GONE

            if (entity.refType == 8 || entity.refType == 9 || entity.refType == 10 || entity.refType == 11) {
                if (!entity.show) {
                    binding.libCommentsItemCommentObjectBookExtractDel.apply {
                        visibility = View.VISIBLE
                        bindData("— ${entity.errorMessage} —")
                        setCoverWH(60, 90)
                    }
                } else {
                    binding.libCommentsItemCommentObjectNormal.visibility = View.GONE
                    when (entity.refType) {
                        8, 9 -> {
                            binding.libCommentsItemCommentObjectBookExtract.apply {
                                visibility = View.VISIBLE
                                bindData(entity)
                                setRepeatClickListener {
                                    ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                                        .withString(CommonConstant.BundleKey.CATEGORY_ID, entity.review?.getId())
                                        .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, entity.refType ?: 9)
                                        .navigation()
                                }
                            }
                        }

                        10 -> {
                            binding.libCommentsItemCommentObjectDynamicBookList.apply {
                                visibility = View.VISIBLE
                                bindData(entity)
                                setRepeatClickListener {
                                    ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                                        .withString(CommonConstant.BundleKey.CATEGORY_ID, entity.review?.getId())
                                        .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, entity.refType ?: 10)
                                        .navigation()
                                }
                            }
                        }

                        11 -> {
                            binding.libCommentsItemCommentObjectDynamicRead.apply {
                                visibility = View.VISIBLE
                                bindData(entity)
                                setRepeatClickListener {
                                    ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                                        .withString(CommonConstant.BundleKey.CATEGORY_ID, entity.review?.getId())
                                        .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, entity.refType ?: 11)
                                        .navigation()
                                }
                            }
                        }
                    }
                }
            } else {
                binding.libCommentsItemCommentObjectNormal.visibility = View.VISIBLE
                setNormalObjectData(entity, themeType)
            }
        }
    }

    /**
     * 处理普通类型
     */
    private fun setNormalObjectData(
        entity: CommentObjEntity,
        themeType: AllCommentAdapterX.ShowTheme
    ) {
        if (themeType == AllCommentAdapterX.ShowTheme.THEME_BLACK) {
            binding.libCommentsItemCommentObjectContent.setBackgroundColor(Color.parseColor("#FF000000"))
            binding.libCommentsItemCommentObjectNormal.setBackgroundResource(R.drawable.lib_comments_bg_object_layout_two)
            binding.libCommentsItemCommentObjectCoverShadow.setImageResource(R.drawable.lib_framework_ic_book_shadow_two)
            binding.libCommentsItemCommentObjectTitle.setTextColor(Color.parseColor("#FFDFD3C3"))
        }

        binding.libCommentsItemCommentObjectTitle.text = entity.title

        var imageDrawable = R.mipmap.lib_framework_ic_default_one
        var url = ""
        entity.articleShowImgDTO?.listImg?.let { img ->
            val imgList = img.split(",")
            if (imgList.isNotEmpty()) {
                url = imgList[0]
            }
        }
        var imageUrl = url

        binding.libCommentsItemCommentObjectCoverVideo.visibility = View.GONE
        binding.libCommentsItemCommentObjectDate.visibility = View.GONE
        binding.libCommentsItemCommentObjectCoverShadow.visibility = View.VISIBLE
        when (entity.refType) {
            1 -> {
                binding.libCommentsItemCommentObjectTag.apply {
                    background = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_comments_shape_object_tag_bg_yellow,
                        null
                    )
                    setTextColor(Color.parseColor("#FFD7A462"))
                    text = "文章"
                }
            }

            2 -> {
                imageDrawable = R.drawable.lib_share_ic_subject_cover_calendar
                binding.libCommentsItemCommentObjectTag.apply {
                    background = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_comments_shape_object_tag_bg_green,
                        null
                    )
                    setTextColor(Color.parseColor("#046626"))
                    text = "阅历"
                }
                binding.libCommentsItemCommentObjectDate.visibility = View.VISIBLE
                val month = entity.calendarDate?.let { TimeUtil.getShareDateTwo(it, 2) }
                val week = entity.calendarDate?.let { TimeUtil.getWeekEnglish(it) }
                val day = entity.calendarDate?.let { TimeUtil.getShareDateTwo(it, 3) }
                val monthWeek: String
                if (entity.calendarDate?.let { TimeUtil.isWeekend(it) } == true) {
                    monthWeek =
                        String.format("<font color=\"#FFFFFFFF\">$month/ </font><font color=\"#FFFFFFFF\">$week</font>")
                    binding.libCommentsItemCommentObjectDay.setTextColor(
                        Color.parseColor(
                            "#FFFFFFFF"
                        )
                    )
                } else {
                    monthWeek =
                        String.format("<font color=\"#FFFFFFFF\">$month/ </font><font color=\"#FFFFFFFF\">$week</font>")
                    binding.libCommentsItemCommentObjectDay.setTextColor(
                        Color.parseColor(
                            "#FFFFFFFF"
                        )
                    )
                }
                binding.libCommentsItemCommentObjectMonthWeek.text = Html.fromHtml(monthWeek)
                binding.libCommentsItemCommentObjectDay.text = day
                imageUrl = entity.goodsImg ?: imageUrl
            }

            3 -> {
                binding.libCommentsItemCommentObjectCoverShadow.visibility = View.VISIBLE
                binding.libCommentsItemCommentObjectTag.apply {
                    background = ResourcesCompat.getDrawable(resources, R.drawable.lib_comments_shape_object_tag_bg_red, null)
                    setTextColor(Color.parseColor("#FFC50000"))
                    text = "商品"
                }
                imageUrl = entity.goodsImg ?: imageUrl
            }

            4 -> {
                imageDrawable = R.drawable.lib_share_ic_subject_cover_listen_ask
                binding.libCommentsItemCommentObjectTag.apply {
                    background = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_comments_shape_object_tag_bg_orenge,
                        null
                    )
                    setTextColor(Color.parseColor("#FFDFA450"))
                    text = "天地千问"
                }
                imageUrl = ""
            }

            5 -> {
                binding.libCommentsItemCommentObjectTag.apply {
                    background = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_comments_shape_object_tag_bg_yellow,
                        null
                    )
                    setTextColor(Color.parseColor("#FFE1A953"))
                    text = "文化活动"
                }
                imageUrl = entity.goodsImg ?: imageUrl
            }

            6 -> {
                binding.libCommentsItemCommentObjectCoverShadow.visibility = View.GONE
                binding.libCommentsItemCommentObjectTag.apply {
                    background = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_comments_shape_object_tag_bg_yellow,
                        null
                    )
                    setTextColor(Color.parseColor("#FFE1A953"))
                    text = "作者"
                }
                imageUrl = entity.goodsImg ?: imageUrl
            }

            7 -> {
                binding.libCommentsItemCommentObjectCoverVideo.visibility = View.VISIBLE
                binding.libCommentsItemCommentObjectCoverShadow.visibility = View.GONE
                binding.libCommentsItemCommentObjectTag.apply {
                    background = ResourcesCompat.getDrawable(
                        resources,
                        R.drawable.lib_comments_shape_object_tag_bg_green,
                        null
                    )
                    setTextColor(Color.parseColor("#046626"))
                    text = "视频"
                }
                binding.libCommentsItemCommentObjectCover.apply {
                    layoutParams.height = 68.roundPx()
                    layoutParams.width = 121.roundPx()
                    (layoutParams as ConstraintLayout.LayoutParams).leftMargin = 10.roundPx()
                    (layoutParams as ConstraintLayout.LayoutParams).topMargin = 8.roundPx()
                    (layoutParams as ConstraintLayout.LayoutParams).bottomMargin = 8.roundPx()
                }

                imageUrl = entity.articleShowImgDTO?.homeImg ?: ""
                imageDrawable = R.drawable.lib_comments_video_comment_pld
            }
        }

        binding.libCommentsItemCommentObjectCover.loadSrcImage(
            url = imageUrl,
            placeResource = imageDrawable,
            errorResource = imageDrawable
        )

        binding.root.setRepeatClickListener {
            /*进入文章或阅历详情*/
            when (entity.refType) { // 关联类型 1文章 2阅历 3商品
                1 -> {
                    EventBus.getDefault()
                        .post(FinishIntoCommentActivityEvent(FinishIntoCommentActivityEvent.FINISH_ARTICLE))
                    ARouter.getInstance()
                        .build(Router.ActivityScope.bookListDetail)
                        .withString(CommonConstant.Args.ARTICLE_ID, entity.refId)
                        .withString(
                            CommonConstant.BundleKey.PRODUCT_SOURCE_FROM, if (styleType == AllCommentAdapterX.ShowStyle.ALL_COMMENT) {
                                "评论列表页"
                            } else {
                                "评论详情页"
                            }
                        )
                        .navigation()
                }

                2 -> {
                    /*2阅历 切换正式环境地址*/
                    EventBus.getDefault()
                        .post(FinishIntoCommentActivityEvent(FinishIntoCommentActivityEvent.FINISH_CALENDAR))
                    if ((entity.calendarDate ?: 0) > 99) {
                        TimeUtil.getDateFromDate((entity.calendarDate ?: 0).toString(), "yyyy-MM-dd").toCalendar()
                    }
                }

                3 -> {
                    jumpGoodsDetails(
                        spuCode = entity.refId,
                        sourceFrom = sourceName,
                    )
                }

                4 -> {
                    /*跳转天地千问*/
                    ARouter.getInstance().build(Router.ActivityScope.winWillQuestion)
                        .withString(CommonConstant.BundleKey.QUESTION_ID, entity.refId)
                        .navigation()
                }

                5 -> {
                    /*文化活动*/
                    ARouter.getInstance().build(Router.ActivityScope.cultureDetail)
                        .withString(CommonConstant.BundleKey.ACTIVITY_ID, entity.refId)
                        .navigation()
                }

                6 -> {
                    /*作家详情*/
                    ARouter.getInstance().build(Router.ActivityScope.authorDetail)
                        .withString(CommonConstant.BundleKey.AUTHOR_CODE, entity.refId)
                        .navigation()
                }

                7 -> {
                    /*视频详情*/
                    ARouter.getInstance().build(Router.ActivityScope.videoDetail)
                        .withString(CommonConstant.BundleKey.VIDEO_ID, entity.refId)
                        .navigation()
                }
            }
        }
    }
}