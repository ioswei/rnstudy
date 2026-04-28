package com.sisyphe.framework.view

import android.content.Context
import android.util.AttributeSet
import android.view.View
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import com.makeramen.roundedimageview.RoundedImageView
import com.sisyphe.framework.R
import com.sisyphe.framework.image.loadImage
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.toolkit.limit
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx

/**
 * 图书堆叠效果控件
 */
class BookStackView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : FrameLayout(context, attrs) {

    private var space: UInt = 6u

    private var limit = 3u

    private var round = 4u

    private var showShadow = true

    private lateinit var bookStackType: BookStackType

    private lateinit var bookStackSize: BookStackSize

    /**
     * 渲染入口方法
     * @param bookList 图书封面地址列表
     * @param bookStackType 渲染样式 [BookStackType.BOTTOM_BASE_PERSPECTIVE] [BookStackType.PYRAMID]
     * @param bookStackSize 控件尺寸 [BookStackSize.DEFAULT] [BookStackSize.LARGE] [BookStackSize.CUSTOM]
     * @param size 自定义尺寸（当 bookStackSize == BookStackSize.CUSTOM 有效）
     */
    fun render(bookList: MutableList<String?>, bookStackType: BookStackType = BookStackType.BOTTOM_BASE_PERSPECTIVE, bookStackSize: BookStackSize = BookStackSize.DEFAULT, size: Size = Size()) {
        this.bookStackType = bookStackType
        this.bookStackSize = bookStackSize
        when (bookStackType) {
            BookStackType.BOTTOM_BASE_PERSPECTIVE -> {
                this.limit = 3u
                when (bookStackSize) {
                    BookStackSize.DEFAULT -> {
                        render1(bookList)
                    }

                    BookStackSize.LARGE -> {
                        render1(bookList, 81F, 122F)
                    }

                    BookStackSize.CUSTOM -> {
                        require(0F != size.width && 0F != size.height) {
                            "自定义尺寸不能为0"
                        }
                        render1(bookList, size.width, size.height)
                    }
                }
            }

            BookStackType.PYRAMID -> {
                this.limit = 5u
                render2(bookList)
            }
        }
    }

    /**
     * 自定义尺寸（单位 dp）
     */
    data class Size(val width: Float = 0F, val height: Float = 0F)

    /**
     * 设置图书堆叠的间距（该属性只有当[BookStackType.BOTTOM_BASE_PERSPECTIVE]时生效）
     * @param space 间距（单位 dp）
     */
    fun setSpacing(space: UInt = 6u) {
        this.space = space
    }

    /**
     * 设置图书圆角(在render之前设置有效)
     * @param round 圆角大小（单位 dp）
     */
    fun setRoundCorner(round: UInt) {
        this.round = round
    }

    /**
     * 设置是否显示阴影
     * @param showShadow 是否显示
     */
    fun setShowShadow(showShadow: Boolean) {
        this.showShadow = showShadow
    }

    /**
     * 渲染底部对齐透视
     */
    private fun render1(bookList: MutableList<String?>, maxCoverWidth: Float = 62F, maxCoverHeight: Float = 94F) {
        removeAllViews()
        val containerView = View.inflate(context, R.layout.lib_framework_layout_book_stack_bottom_base_perspective, this)

        val urlList = arrayListOf<String>()
        bookList.limit(limit = limit, append = true, appendData = "").forEach {
            urlList.add(it ?: "")
        }

        containerView.findViewById<RoundedImageView>(R.id.lib_framework_layout_book_stack_bottom_base_perspective_max_book).apply {
            layoutParams = ConstraintLayout.LayoutParams(maxCoverWidth.roundPx(), maxCoverHeight.roundPx()).apply {
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = R.id.lib_framework_layout_book_stack_bottom_base_perspective_medium_book

                setMargins(0, 0, space.toInt().roundPx(), 0)
            }
            scaleType = ImageView.ScaleType.CENTER_CROP

            this.loadSrcImage(
                url = urlList[0],
                placeResource = R.mipmap.lib_framework_pld_product,
                errorResource = R.mipmap.lib_framework_pld_product
            )
            cornerRadius = round.toInt().px()
        }

        val mediumCoverHeight = maxCoverHeight - 9f
        val mediumCoverWidth = mediumCoverHeight * maxCoverWidth / maxCoverHeight
        containerView.findViewById<RoundedImageView>(R.id.lib_framework_layout_book_stack_bottom_base_perspective_medium_book).apply {
            layoutParams = ConstraintLayout.LayoutParams(mediumCoverWidth.roundPx(), mediumCoverHeight.roundPx()).apply {
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = R.id.lib_framework_layout_book_stack_bottom_base_perspective_min_book

                setMargins(0, 0, space.toInt().roundPx(), 0)
            }
            scaleType = ImageView.ScaleType.CENTER_CROP

            this.loadSrcImage(
                url = urlList[1],
                errorResource = R.mipmap.lib_framework_pld_product,
                placeResource = R.mipmap.lib_framework_pld_product
            )
            cornerRadius = round.toInt().px()
        }

        val minCoverHeight = mediumCoverHeight - 8f
        val minCoverWidth = minCoverHeight * maxCoverWidth / maxCoverHeight
        containerView.findViewById<RoundedImageView>(R.id.lib_framework_layout_book_stack_bottom_base_perspective_min_book).apply {
            layoutParams = ConstraintLayout.LayoutParams(minCoverWidth.roundPx(), minCoverHeight.roundPx()).apply {
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
            }
            scaleType = ImageView.ScaleType.CENTER_CROP

            this.loadSrcImage(
                url = urlList[2],
                errorResource = R.mipmap.lib_framework_pld_product,
                placeResource = R.mipmap.lib_framework_pld_product
            )
            cornerRadius = round.toInt().px()
        }
        containerView.findViewById<View>(R.id.lib_framework_layout_book_stack_bottom_base_perspective_max_shadow).visibility =
            if (showShadow) View.VISIBLE else View.GONE
        containerView.findViewById<View>(R.id.lib_framework_layout_book_stack_bottom_base_perspective_medium_shadow).visibility =
            if (showShadow) View.VISIBLE else View.GONE
        containerView.findViewById<View>(R.id.lib_framework_layout_book_stack_bottom_base_perspective_min_shadow).visibility =
            if (showShadow) View.VISIBLE else View.GONE
    }

    /**
     * 渲染金字塔形透视
     */
    private fun render2(bookList: MutableList<String?>) {
        removeAllViews()
        val containerView = View.inflate(context, R.layout.lib_framework_layout_book_stack_pyramid, this)

        val urlList = arrayListOf<String>()
        bookList.limit(limit = limit, append = true, appendData = "").forEach {
            urlList.add(it ?: "")
        }

        val maxCoverWidth = 86f
        val maxCoverHeight = 132f
        containerView.findViewById<ImageView>(R.id.lib_framework_layout_book_stack_pyramid_center).apply {
            layoutParams = ConstraintLayout.LayoutParams(maxCoverWidth.roundPx(), maxCoverHeight.roundPx()).apply {
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                leftToLeft = ConstraintLayout.LayoutParams.PARENT_ID
                rightToRight = ConstraintLayout.LayoutParams.PARENT_ID
            }
            this.loadSrcImage(
                url = urlList[0],
                errorResource = R.mipmap.lib_framework_pld_product,
                placeResource = R.mipmap.lib_framework_pld_product
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
        }

        val mediumCoverHeight = maxCoverHeight - 22f
        val mediumCoverWidth = mediumCoverHeight * maxCoverWidth / maxCoverHeight
        containerView.findViewById<ImageView>(R.id.lib_framework_layout_book_stack_pyramid_medium_left).apply {
            layoutParams = ConstraintLayout.LayoutParams(mediumCoverWidth.roundPx(), mediumCoverHeight.roundPx()).apply {
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                rightToLeft = R.id.lib_framework_layout_book_stack_pyramid_center

                setMargins(0, 0, (-16).roundPx(), 0)
            }
            this.loadSrcImage(
                url = urlList[1],
                errorResource = R.mipmap.lib_framework_pld_product,
                placeResource = R.mipmap.lib_framework_pld_product
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        containerView.findViewById<ImageView>(R.id.lib_framework_layout_book_stack_pyramid_medium_right).apply {
            layoutParams = ConstraintLayout.LayoutParams(mediumCoverWidth.roundPx(), mediumCoverHeight.roundPx()).apply {
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                leftToRight = R.id.lib_framework_layout_book_stack_pyramid_center

                setMargins((-16).roundPx(), 0, 0, 0)
            }
            this.loadSrcImage(
                url = urlList[2],
                errorResource = R.mipmap.lib_framework_pld_product,
                placeResource = R.mipmap.lib_framework_pld_product
            )

            scaleType = ImageView.ScaleType.CENTER_CROP
        }

        val minCoverHeight = mediumCoverHeight - 22f
        val minCoverWidth = minCoverHeight * maxCoverWidth / maxCoverHeight
        containerView.findViewById<ImageView>(R.id.lib_framework_layout_book_stack_pyramid_min_left).apply {
            layoutParams = ConstraintLayout.LayoutParams(minCoverWidth.roundPx(), minCoverHeight.roundPx()).apply {
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                rightToLeft = R.id.lib_framework_layout_book_stack_pyramid_medium_left

                setMargins(0, 0, (-16).roundPx(), 0)
            }
            this.loadSrcImage(
                url = urlList[3],
                errorResource = R.mipmap.lib_framework_pld_product,
                placeResource = R.mipmap.lib_framework_pld_product
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
        containerView.findViewById<ImageView>(R.id.lib_framework_layout_book_stack_pyramid_min_right).apply {
            layoutParams = ConstraintLayout.LayoutParams(minCoverWidth.roundPx(), minCoverHeight.roundPx()).apply {
                bottomToBottom = ConstraintLayout.LayoutParams.PARENT_ID
                leftToRight = R.id.lib_framework_layout_book_stack_pyramid_medium_right

                setMargins((-16).roundPx(), 0, 0, 0)
            }
            this.loadImage(
                url = urlList[4],
                errorResource = R.mipmap.lib_framework_pld_product,
                placeResource = R.mipmap.lib_framework_pld_product,
                radius = round.toInt()
            )
            scaleType = ImageView.ScaleType.CENTER_CROP
        }
    }

    enum class BookStackType {
        /**
         * 底部对齐透视
         */
        BOTTOM_BASE_PERSPECTIVE,

        /**
         * 金字塔形透视
         */
        PYRAMID
    }

    enum class BookStackSize {
        /**
         * 常规
         */
        DEFAULT,

        /**
         * 大号
         */
        LARGE,

        /**
         * 自定义
         */
        CUSTOM
    }

}