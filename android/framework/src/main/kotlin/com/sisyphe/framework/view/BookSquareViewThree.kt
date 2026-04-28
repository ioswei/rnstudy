package com.sisyphe.framework.view

import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkViewBookSquareThreeBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.toolkit.roundPx

class BookSquareViewThree @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private val binding = LibFrameworkViewBookSquareThreeBinding.inflate(LayoutInflater.from(context), this, true)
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
            val drawableResource = when (bean.spuType) {
                3 -> {
                    R.mipmap.lib_framework_pld_product_corner
                }

                else -> {
                    R.mipmap.lib_framework_pld_book_corner
                }
            }

            bookCover.loadSrcImage(
                url = bean.appImgUrl,
                placeResource = drawableResource,
                errorResource = drawableResource,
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
            } else {
                delCl.visibility = View.GONE
            }
            backgroundColor?.apply {
                bookContainer.setBackgroundColor_(this)
                bookContainer.setBackgroundColor(this)
            } ?: let {
                bookContainer.setBackgroundColor_(Color.parseColor("#F0F0F0"))
                bookContainer.setBackgroundColor(Color.parseColor("#F0F0F0"))
            }
        }
    }

    fun setClickBlock(block: (GoodsEntity) -> Unit) {
        this.block = block
    }
}