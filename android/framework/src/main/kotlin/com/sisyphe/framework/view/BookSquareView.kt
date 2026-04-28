package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.text.TextUtils
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.widget.SongTypefaceTextView
import com.sisyphe.framework.widget.SuperImageView
import com.sisyphe.framework.widget.fonts.enumetation.ConstantEnum
import com.sisyphe.framework.widget.supertext.SuperTextView
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx

/**
 * UGC书评、书摘中图书样式
 */
class BookSquareView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private val bookCover: SuperImageView
    private val bookTitle: SongTypefaceTextView
    private val bookAuthor: SongTypefaceTextView
    private val bookPublisher: SongTypefaceTextView
    private var bean: GoodsEntity? = null
    private val delCl: ConstraintLayout
    private val delImage: SuperImageView
    private val delDivide: View
    private val delContent: TextView

    // 点击回调,如果为空 点击跳转商品详情
    private var block: ((GoodsEntity) -> Unit)? = null

    init {
        val textView = SuperTextView(context).apply {
            setBackgroundColor(Color.parseColor("#F0F0F0"))
            setBackgroundColor_(Color.parseColor("#F0F0F0"))
            setBackgroundPressedColor(Color.parseColor("#F4F4F4"))
            setRadius(4.px())
        }
        textView.setRepeatClickListener {
            bean?.let { b ->
                block?.apply {
                    invoke(b)
                } ?: jumpGoodsDetails(spuCode = b.spuCode)
            }
        }
        addView(textView, 0, LayoutParams(0, 0).apply {
            leftToLeft = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
        })

        bookCover = SuperImageView(context).apply {
            id = R.id.lib_framework_view_book_square_cover
            setRadius(4.px())
            setmRatio(1.5f)
            setStrokeWidth(0.5f.roundPx().toFloat())
            setStrokeColor(Color.parseColor("#F0F0F0"))
            setBackgroundColor(Color.parseColor("#FFFFFF"))
            scaleType = ImageView.ScaleType.FIT_CENTER
            setImageResource(R.mipmap.lib_framework_new_book_pld)
        }
        addView(
            bookCover,
            1,
            LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT).apply {
                leftToLeft = LayoutParams.PARENT_ID
                topToTop = LayoutParams.PARENT_ID
            })

        bookTitle = SongTypefaceTextView(context).apply {
            text = "XXXXXXX"
            setTypeFace(ConstantEnum.TextTypeFaceEnum.BOLD)
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
            setTextColor(Color.BLACK)
            minHeight = 22f.roundPx()
            gravity = Gravity.CENTER_VERTICAL
            maxLines = 2
            ellipsize = TextUtils.TruncateAt.END
            id = R.id.lib_framework_view_book_square_title
        }
        addView(bookTitle, 2, LayoutParams(0, LayoutParams.WRAP_CONTENT).apply {
            leftToRight = R.id.lib_framework_view_book_square_cover
            topToTop = R.id.lib_framework_view_book_square_cover
            bottomToTop = R.id.lib_framework_view_book_square_author
            verticalChainStyle = LayoutParams.CHAIN_PACKED
            rightToRight = LayoutParams.PARENT_ID
            verticalChainStyle = LayoutParams.CHAIN_PACKED
            setMargins(10f.roundPx(), 0, 16f.roundPx(), 0)
        })

        bookAuthor = SongTypefaceTextView(context).apply {
            text = "[X]*** ,[X]***"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f)
            setTextColor(Color.parseColor("#7A7A7A"))
            maxLines = 1
            gravity = Gravity.CENTER_VERTICAL
            ellipsize = TextUtils.TruncateAt.END
            id = R.id.lib_framework_view_book_square_author
        }
        addView(bookAuthor, 3, LayoutParams(0, 18f.roundPx()).apply {
            leftToLeft = R.id.lib_framework_view_book_square_title
            rightToRight = R.id.lib_framework_view_book_square_title
            topToBottom = R.id.lib_framework_view_book_square_title
            bottomToTop = R.id.lib_framework_view_book_square_publisher
            setMargins(0, 2f.roundPx(), 0, 0)
        })

        bookPublisher = SongTypefaceTextView(context).apply {
            text = "xxx出版社"
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 11f)
            setTextColor(Color.parseColor("#7A7A7A"))
            maxLines = 1
            gravity = Gravity.CENTER_VERTICAL
            ellipsize = TextUtils.TruncateAt.END
            id = R.id.lib_framework_view_book_square_publisher
        }
        addView(bookPublisher, 4, LayoutParams(0, 18f.roundPx()).apply {
            topToBottom = R.id.lib_framework_view_book_square_author
            leftToLeft = R.id.lib_framework_view_book_square_author
            rightToRight = R.id.lib_framework_view_book_square_author
            bottomToBottom = R.id.lib_framework_view_book_square_cover
        })
        delCl = ConstraintLayout(context).apply {
            setBackgroundResource(R.drawable.lib_comments_shape_comment_subject)
            id = R.id.lib_framework_view_book_square_del_cl
            visibility = View.GONE
        }
        addView(delCl, 5, LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.MATCH_PARENT).apply {
            leftToLeft = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
            topToBottom = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
        })
        delImage = SuperImageView(context).apply {
            id = R.id.lib_framework_view_book_square_del_cover
            setRadius(2.px())
            setmRatio(1.5714f)
            setRadius(4.px())
            setBackgroundColor(Color.parseColor("#00000000"))
            setPadding(4f.roundPx(), 1f.roundPx(), 1f.roundPx(), 1f.roundPx())
            scaleType = ImageView.ScaleType.CENTER_CROP
            setImageResource(R.mipmap.lib_framework_new_book_pld)
        }
        delCl.addView(delImage, 0, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.MATCH_PARENT).apply {
            leftToLeft = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
        })
        delDivide = View(context).apply {
            setBackgroundColor(Color.parseColor("#CBCBCB"))
        }
        delCl.addView(delDivide, 1, LayoutParams(0.5f.roundPx(), 0).apply {
            leftToRight = R.id.lib_framework_view_book_square_del_cover
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
        })
        delContent = TextView(context).apply {
            setTextColor(Color.parseColor("#CBCBCB"))
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
            maxLines = 1
            gravity = Gravity.CENTER
        }
        delCl.addView(delContent, 2, LayoutParams(0, LayoutParams.WRAP_CONTENT).apply {
            leftToRight = R.id.lib_framework_view_book_square_del_cover
            topToTop = LayoutParams.PARENT_ID
            rightToRight = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            setMargins(8f.roundPx(), 0, 0, 0)
        })

    }

    fun setBookData(bean: GoodsEntity) {
        this.bean = bean

        bookCover.setImageBitmap(null)

        bookCover.loadSrcImage(
            url = bean.appImgUrl,
            onResourceReady = { view, bitmap ->
                val width = bitmap.width
                val height = bitmap.height
                if (width >= height) {
                    view.scaleType = ImageView.ScaleType.FIT_CENTER
                } else {
                    view.scaleType = ImageView.ScaleType.CENTER_CROP
                }
                view.setImageBitmap(bitmap)
            },
            onLoadCleared = { view ->
                view.setImageResource(R.mipmap.lib_framework_pld_book_corner)
                view.scaleType = ImageView.ScaleType.FIT_XY
            }
        )

        if ((bean.appShowName?.length ?: 0) > 16) {
            (bookAuthor.layoutParams as LayoutParams).setMargins(0, 0, 0, 0)
            bookTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 12f)
        } else {
            (bookAuthor.layoutParams as LayoutParams).setMargins(0, 2f.roundPx(), 0, 0)
            bookTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
        }
        bookTitle.text = bean.appShowName
        bookAuthor.text = bean.authorName
        bookPublisher.text = bean.pressName
        if (bean.spuPublishStatus == 0) {
            delCl.visibility = View.VISIBLE
            val hintStr = "该商品已失效"
            delContent.text = String.format("— $hintStr —")
        } else {
            delCl.visibility = View.GONE
        }
    }

    fun setClickBlock(block: (GoodsEntity) -> Unit) {
        this.block = block
    }


    /**
     * 设置标题字体的大小
     */
    fun setTitleSize(size: Float) {
        bookTitle.setTextSize(TypedValue.COMPLEX_UNIT_DIP, size)
    }
}