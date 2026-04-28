package com.sisyphe.comments.view

import android.content.Context
import android.graphics.Color
import android.text.Spannable
import android.text.style.ForegroundColorSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.text.buildSpannedString
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkLayoutRelatedBookExtractAndBookCommentBinding
import com.sisyphe.gaea.pojo.request.BookCommentAndBookExtractRelatedResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx

class RelatedBookExtractAndBookCommentView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibFrameworkLayoutRelatedBookExtractAndBookCommentBinding.inflate(LayoutInflater.from(context), this, true)

    private var titleInflateFinish: Boolean = false

    private var contentInflateFinish: Boolean = false

    fun setData(bookCommentAndBookExtractRelatedEntity: BookCommentAndBookExtractRelatedResponse.BookCommentAndBookExtractRelatedEntity) {
        titleInflateFinish = false
        contentInflateFinish = false

        when (bookCommentAndBookExtractRelatedEntity.reviewType) {
            1 -> {
                binding.libFrameworkLayoutRelatedBookExtractAndBookCommentLeftSymbol.visibility = View.GONE
                binding.libFrameworkLayoutRelatedBookExtractAndBookCommentRightSymbol.visibility = View.GONE
                /* 书评 */
                binding.libFrameworkLayoutRelatedBookExtractAndBookCommentContent.text = buildSpannedString {
                    val bookCommentTitle = bookCommentAndBookExtractRelatedEntity.reviewComment.reviewTitle
                    append(bookCommentTitle, ForegroundColorSpan(Color.BLACK), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                    if (bookCommentTitle.isNotEmpty()) {
                        append("\t\t")
                    }
                    append(bookCommentAndBookExtractRelatedEntity.reviewComment.reviewContext, ForegroundColorSpan(Color.parseColor("#666666")), Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                }

                /* 此处逻辑为产品特需，专门定制。如果数据包含书名号，则不够显示时右书名号要保留不能省略(What The Fuck!) */
                val bookExtractContent = bookCommentAndBookExtractRelatedEntity.subTitle
                if (bookExtractContent.endsWith("》")) {
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentTitle.text = String.format("%s", bookExtractContent.trimEnd('》'))
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentSuffix.text = String.format("%s\t%s", "》", "的书评")
                } else {
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentTitle.text = String.format("%s", bookExtractContent)
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentSuffix.text = String.format("\t%s", "的书评")
                }

                val thumbsCount = bookCommentAndBookExtractRelatedEntity.reviewToolDTO.thumbsCount
                val collectCount = bookCommentAndBookExtractRelatedEntity.reviewToolDTO.collectCount
                val commentCount = bookCommentAndBookExtractRelatedEntity.reviewToolDTO.commentCount

                if (0 != thumbsCount || 0 != collectCount || 0 != commentCount) {
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentIntervalPoint.visibility = View.VISIBLE
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentInteraction.visibility = View.VISIBLE
                } else {
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentIntervalPoint.visibility = View.GONE
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentInteraction.visibility = View.GONE
                }
                binding.libFrameworkLayoutRelatedBookExtractAndBookCommentInteraction.text = buildString {
                    if (0 != collectCount) {
                        if (999 < collectCount) {
                            append(String.format("%s收藏  ", "999+"))
                        } else {
                            append(String.format("%d收藏  ", collectCount))
                        }
                    }

                    if (0 != commentCount) {
                        if (999 < commentCount) {
                            append(String.format("%s评论  ", "999+"))
                        } else {
                            append(String.format("%d评论  ", commentCount))
                        }
                    }

                    if (0 != thumbsCount) {
                        if (999 < thumbsCount) {
                            append(String.format("%s点赞  ", "999+"))
                        } else {
                            append(String.format("%d点赞  ", thumbsCount))
                        }
                    }
                }.trimEnd(' ')

                binding.root.setRepeatClickListener {
                    ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                        .withString(CommonConstant.BundleKey.CATEGORY_ID, bookCommentAndBookExtractRelatedEntity.reviewComment.reviewId)
                        .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 8)
                        .navigation()
                }
            }

            2 -> {
                /* 书摘 */
                binding.libFrameworkLayoutRelatedBookExtractAndBookCommentLeftSymbol.visibility = View.VISIBLE
                binding.libFrameworkLayoutRelatedBookExtractAndBookCommentRightSymbol.visibility = View.VISIBLE

                val bookExtractTitle = bookCommentAndBookExtractRelatedEntity.reviewAbstract.reviewTitle
                binding.libFrameworkLayoutRelatedBookExtractAndBookCommentContent.text = String.format("%s", bookExtractTitle)

                /* 此处逻辑为产品特需，专门定制。如果数据包含书名号，则不够显示时右书名号要保留不能省略(What The Fuck!) */
                val bookExtractContent = bookCommentAndBookExtractRelatedEntity.subTitle
                if (bookExtractContent.endsWith("》")) {
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentTitle.text = String.format("%s", bookExtractContent.trimEnd('》'))
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentSuffix.text = String.format("%s\t%s", "》", "的书摘")
                } else {
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentTitle.text = String.format("%s", bookExtractContent)
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentSuffix.text = String.format("\t%s", "的书摘")
                }

                val thumbsCount = bookCommentAndBookExtractRelatedEntity.reviewToolDTO.thumbsCount
                val collectCount = bookCommentAndBookExtractRelatedEntity.reviewToolDTO.collectCount
                val commentCount = bookCommentAndBookExtractRelatedEntity.reviewToolDTO.commentCount

                if (0 != thumbsCount || 0 != collectCount || 0 != commentCount) {
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentIntervalPoint.visibility = View.VISIBLE
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentInteraction.visibility = View.VISIBLE
                } else {
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentIntervalPoint.visibility = View.GONE
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentInteraction.visibility = View.GONE
                }
                binding.libFrameworkLayoutRelatedBookExtractAndBookCommentInteraction.text = buildString {
                    if (0 != collectCount) {
                        if (999 < collectCount) {
                            append(String.format("%s收藏  ", "999+"))
                        } else {
                            append(String.format("%d收藏  ", collectCount))
                        }
                    }

                    if (0 != commentCount) {
                        if (999 < commentCount) {
                            append(String.format("%s评论  ", "999+"))
                        } else {
                            append(String.format("%d评论  ", commentCount))
                        }
                    }

                    if (0 != thumbsCount) {
                        if (999 < thumbsCount) {
                            append(String.format("%s点赞  ", "999+"))
                        } else {
                            append(String.format("%d点赞  ", thumbsCount))
                        }
                    }
                }.trimEnd(' ')

                binding.libFrameworkLayoutRelatedBookExtractAndBookCommentContent.viewTreeObserver.addOnGlobalLayoutListener {
                    if (!titleInflateFinish) {
                        titleInflateFinish = true

                        val leftSymbolWidth = binding.libFrameworkLayoutRelatedBookExtractAndBookCommentLeftSymbol.width
                        val rightSymbolWidth = binding.libFrameworkLayoutRelatedBookExtractAndBookCommentRightSymbol.width
                        val contentWidth = binding.libFrameworkLayoutRelatedBookExtractAndBookCommentContent.width
                        if (leftSymbolWidth + contentWidth + rightSymbolWidth > screenWidth - 32.roundPx()) {
                            /* 书摘标题超长 */
                            binding.libFrameworkLayoutRelatedBookExtractAndBookCommentContent.apply {
                                layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT).apply {
                                    leftToRight = R.id.lib_framework_layout_related_book_extract_and_book_comment_left_symbol
                                    rightToLeft = R.id.lib_framework_layout_related_book_extract_and_book_comment_right_symbol
                                }
                            }
                            binding.libFrameworkLayoutRelatedBookExtractAndBookCommentRightSymbol.apply {
                                layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                                    rightToRight = LayoutParams.PARENT_ID
                                }
                            }
                        } else {
                            binding.libFrameworkLayoutRelatedBookExtractAndBookCommentContent.apply {
                                layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                                    leftToRight = R.id.lib_framework_layout_related_book_extract_and_book_comment_left_symbol
                                }
                            }
                            binding.libFrameworkLayoutRelatedBookExtractAndBookCommentRightSymbol.apply {
                                layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                                    leftToRight = R.id.lib_framework_layout_related_book_extract_and_book_comment_content
                                }
                            }
                        }
                    }
                }

                binding.root.setRepeatClickListener {
                    ARouter.getInstance().build(Router.ActivityScope.bookExtractActivity)
                        .withString(CommonConstant.BundleKey.CATEGORY_ID, bookCommentAndBookExtractRelatedEntity.reviewAbstract.reviewId)
                        .withInt(CommonConstant.BundleKey.COMMENT_REFTYPE, 9)
                        .navigation()
                }
            }
        }

        binding.libFrameworkLayoutRelatedBookExtractAndBookCommentTitle.viewTreeObserver.addOnGlobalLayoutListener {
            if (!contentInflateFinish) {
                contentInflateFinish = true

                val titleWidth = binding.libFrameworkLayoutRelatedBookExtractAndBookCommentTitle.width
                val titleSuffixWidth = binding.libFrameworkLayoutRelatedBookExtractAndBookCommentSuffix.width
                val intervalPointWidth = binding.libFrameworkLayoutRelatedBookExtractAndBookCommentIntervalPoint.width
                val interactionWidth = binding.libFrameworkLayoutRelatedBookExtractAndBookCommentInteraction.width
                if (titleWidth + titleSuffixWidth + intervalPointWidth + interactionWidth > screenWidth - 44.roundPx()) {
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentTitle.apply {
                        layoutParams = LayoutParams(0, LayoutParams.WRAP_CONTENT).apply {
                            leftToLeft = LayoutParams.PARENT_ID
                            rightToLeft = R.id.lib_framework_layout_related_book_extract_and_book_comment_suffix
                            topToBottom = R.id.lib_framework_layout_related_book_extract_and_book_comment_content
                            setMargins(0, 4.roundPx(), 0, 0)
                        }
                    }
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentSuffix.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            rightToLeft = R.id.lib_framework_layout_related_book_extract_and_book_comment_interval_point
                            topToBottom = R.id.lib_framework_layout_related_book_extract_and_book_comment_content
                            setMargins(0, 4.roundPx(), 6.roundPx(), 0)
                        }
                    }
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentIntervalPoint.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            topToTop = R.id.lib_framework_layout_related_book_extract_and_book_comment_interaction
                            bottomToBottom = R.id.lib_framework_layout_related_book_extract_and_book_comment_interaction
                            rightToLeft = R.id.lib_framework_layout_related_book_extract_and_book_comment_interaction
                            setMargins(0, 4.roundPx(), 6.roundPx(), 1.5.roundPx())
                        }
                    }
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentInteraction.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            topToBottom = R.id.lib_framework_layout_related_book_extract_and_book_comment_content
                            rightToRight = LayoutParams.PARENT_ID
                            setMargins(0, 4.roundPx(), 0, 0)
                        }
                    }
                } else {
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentTitle.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            leftToLeft = LayoutParams.PARENT_ID
                            topToBottom = R.id.lib_framework_layout_related_book_extract_and_book_comment_content
                            setMargins(0, 4.roundPx(), 0, 0)
                        }
                    }
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentSuffix.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            leftToRight = R.id.lib_framework_layout_related_book_extract_and_book_comment_title
                            topToBottom = R.id.lib_framework_layout_related_book_extract_and_book_comment_content
                            setMargins(0, 4.roundPx(), 0, 0)
                        }
                    }
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentIntervalPoint.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            topToTop = R.id.lib_framework_layout_related_book_extract_and_book_comment_interaction
                            bottomToBottom = R.id.lib_framework_layout_related_book_extract_and_book_comment_interaction
                            leftToRight = R.id.lib_framework_layout_related_book_extract_and_book_comment_suffix
                            setMargins(6.roundPx(), 4.roundPx(), 0, 1.5.roundPx())
                        }
                    }
                    binding.libFrameworkLayoutRelatedBookExtractAndBookCommentInteraction.apply {
                        layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                            leftToRight = R.id.lib_framework_layout_related_book_extract_and_book_comment_interval_point
                            topToBottom = R.id.lib_framework_layout_related_book_extract_and_book_comment_content
                            setMargins(6.roundPx(), 4.roundPx(), 0, 0)
                        }
                    }
                }
            }
        }
    }
}