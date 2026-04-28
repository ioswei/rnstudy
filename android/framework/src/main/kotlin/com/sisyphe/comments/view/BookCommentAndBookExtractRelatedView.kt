package com.sisyphe.comments.view

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.text.Spannable
import android.text.SpannableString
import android.text.style.StyleSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.LinearLayout
import androidx.constraintlayout.widget.ConstraintLayout
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.sisyphe.framework.databinding.LibFrameworkLayoutBookCommentAndBookExtractRelatedBinding
import com.sisyphe.gaea.pojo.request.BookCommentAndBookExtractRelatedResponse
import com.sisyphe.toolkit.roundPx

/**
 * 书评、书摘详情页相关书评、书摘内容
 */
class BookCommentAndBookExtractRelatedView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibFrameworkLayoutBookCommentAndBookExtractRelatedBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        visibility = View.GONE
    }

    fun setReviewEntity(bookCommentAndBookExtractRelatedResponse: BookCommentAndBookExtractRelatedResponse.DataEntity?) {
        visibility = if (true == bookCommentAndBookExtractRelatedResponse?.show) {
            //和后端确认了，"的更多内容"写死在了后端，不会再次修改，如果修改需要通知到前端
            val title = bookCommentAndBookExtractRelatedResponse.title
            if (title.contains("的更多内容") && title != "这本书的更多内容") {
                val firstAppearPosition = title.indexOf("的更多内容")
                val spanString = SpannableString(title)
                val span = StyleSpan(Typeface.BOLD)
                spanString.setSpan(span, 0, firstAppearPosition, Spannable.SPAN_INCLUSIVE_EXCLUSIVE)
                binding.libFrameworkLayoutBookCommentAndBookExtractRelatedTitle.text = spanString
            } else {
                binding.libFrameworkLayoutBookCommentAndBookExtractRelatedTitle.text = title
            }

            val arrayList = bookCommentAndBookExtractRelatedResponse.recommendResponse
            if (arrayList.isNotEmpty()) {
                binding.libFrameworkLayoutBookCommentAndBookExtractRelatedContainer.removeAllViews()
                arrayList.forEachIndexed { index, bookCommentAndBookExtractRelatedEntity ->
                    binding.libFrameworkLayoutBookCommentAndBookExtractRelatedContainer.addView(
                        RelatedBookExtractAndBookCommentView(context).apply {
                            setData(bookCommentAndBookExtractRelatedEntity = bookCommentAndBookExtractRelatedEntity)
                        },
                        LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                            setMargins(0, 8.5.roundPx(), 0, 0)
                        }
                    )

                    if (arrayList.size - 1 != index) {
                        binding.libFrameworkLayoutBookCommentAndBookExtractRelatedContainer.addView(
                            View(context).apply {
                                setBackgroundColor(Color.parseColor("#D4D4D4"))
                            },
                            LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, .5.roundPx()).apply {
                                setMargins(0, 8.5.roundPx(), 0, 0)
                            }
                        )
                    }
                }
            }
            View.VISIBLE
        } else {
            View.GONE
        }
    }

}