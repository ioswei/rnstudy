package com.sisyphe.framework.view

import android.content.Context
import android.graphics.BitmapFactory
import android.graphics.Color
import android.text.Spannable
import android.text.SpannableString
import android.text.style.ImageSpan
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.graphics.drawable.toBitmap
import androidx.core.text.buildSpannedString
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewBookSquareFourBinding
import com.sisyphe.framework.image.loadImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity

class BookSquareViewFour @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private val binding = LibFrameworkViewBookSquareFourBinding.inflate(LayoutInflater.from(context), this, true)
    private var bean: GoodsEntity? = null

    // 点击回调,如果为空 点击跳转商品详情
    private var block: ((GoodsEntity) -> Unit)? = null

    init {
        binding.bookContainer.setRepeatClickListener {
            bean?.let { b ->
                block?.apply {
                    invoke(b)
                } ?: jumpGoodsDetails(spuCode = b.spuCode)
            }
        }
    }

    fun setBookData(bean: GoodsEntity, backgroundColor: Int? = null) {
        this.bean = bean
        binding.apply {
            val defaultDrawable = when (bean.spuType) {
                3 -> {
                    R.mipmap.lib_framework_pld_product_corner
                }

                else -> {
                    R.mipmap.lib_framework_pld_book_corner
                }
            }
            bookCover.setImageResource(defaultDrawable)

            bookCover.loadImage(
                url = bean.appImgUrl,
                placeResource = defaultDrawable,
                errorResource = defaultDrawable,
                block = { isSuccess, drawable ->
                    val bitmap = drawable?.toBitmap()
                    if (isSuccess) {
                        val width = bitmap?.width ?: 0
                        val height = bitmap?.height ?: 0
                        if (width >= height) {
                            bookCover.scaleType = ImageView.ScaleType.FIT_CENTER
                        } else {
                            bookCover.scaleType = ImageView.ScaleType.CENTER_CROP
                        }
                    } else {
                        bookCover.scaleType = ImageView.ScaleType.FIT_XY
                    }
                }
            )

            bookTitle.text = bean.appShowName
            bookAuthor.apply {
                text = buildSpannedString {
                    val authorName = if ((bean.authorName?.length ?: 0) > 12) {
                        "${bean.authorName?.substring(0, 12)}..."
                    } else {
                        bean.authorName
                    }
                    append(authorName)
                    val imageSpan = SpannableString("分割线").apply {
                        setSpan(
                            ImageSpan(context, BitmapFactory.decodeResource(resources, R.drawable.lib_framework_ic_divide_gray_ugc, BitmapFactory.Options())),
                            0,
                            length,
                            Spannable.SPAN_INCLUSIVE_EXCLUSIVE
                        )
                    }
                    append(imageSpan)
                    append(bean.pressName)
                }
            }
            if (bean.spuPublishStatus == 0) {
                delCl.visibility = View.VISIBLE
            } else {
                delCl.visibility = View.GONE
            }
            backgroundColor?.apply {
                bookContainer.setBackgroundColor_(this)
            } ?: let {
                bookContainer.setBackgroundColor_(Color.parseColor("#F0F0F0"))
            }
        }
    }

    fun setBookTitleColor(color: Int) {
        binding.bookTitle.setTextColor(color)
    }

    fun setClickBlock(block: ((GoodsEntity) -> Unit)? = null) {
        this.block = block
    }
}