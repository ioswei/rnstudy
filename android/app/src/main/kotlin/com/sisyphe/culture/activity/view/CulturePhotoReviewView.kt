package com.sisyphe.culture.activity.view

import android.content.Context
import android.graphics.Rect
import android.text.StaticLayout
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.mobile.R
import com.sisyphe.culture.adapter.CulturePhotoReviewAdapter
import com.sisyphe.mobile.databinding.LibCultureLayoutPhotoReviewBinding
import com.sisyphe.framework.bean.PreviewEntity
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.limit
import com.sisyphe.toolkit.pick
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 文化活动详情活动回顾
 */
@AndroidEntryPoint
class CulturePhotoReviewView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibCultureLayoutPhotoReviewBinding.inflate(LayoutInflater.from(context), this, true)

    @Inject
    lateinit var culturePhotoReviewAdapter: CulturePhotoReviewAdapter

    private var isCollapsed = true

    private var hasInit = false

    fun insert(reviewEntity: CultureDetailResponse.CultureInfoBean.CultureReviewEntity) {
        val textReviewEntity = reviewEntity.textReviewInfo
        if (null != textReviewEntity) {
            binding.libCultureLayoutCulturePhotoReviewTextContainer.visibility = View.VISIBLE
            binding.libCultureLayoutCulturePhotoReviewText.text = String.format("%s", textReviewEntity.text)
        } else {
            binding.libCultureLayoutCulturePhotoReviewTextContainer.visibility = View.GONE
        }

        binding.libCultureLayoutCulturePhotoReviewText.calculator(screenWidth - 32.roundPx(), binding.libCultureLayoutCulturePhotoReviewTextExpandButton, isCollapsed)

        binding.libCultureLayoutCulturePhotoReviewTextExpandButton.setOnClickListener {
            if (isCollapsed) {
                binding.libCultureLayoutCulturePhotoReviewTextExpandButton.text = "收起"
                isCollapsed = false
                binding.libCultureLayoutCulturePhotoReviewText.maxLines = Int.MAX_VALUE
            } else {
                binding.libCultureLayoutCulturePhotoReviewTextExpandButton.text = "展开"
                isCollapsed = true
                binding.libCultureLayoutCulturePhotoReviewText.maxLines = 5
            }
        }

        val photoReviewEntity = reviewEntity.photoReviewInfos
        if (photoReviewEntity.isNotEmpty()) {
            dynamicLayout(reviewEntity.photoReviewInfos)

            val count = photoReviewEntity.size
            binding.libCultureLayoutCulturePhotoReviewGallery.visibility = View.VISIBLE

            if (count in 0..9) {
                culturePhotoReviewAdapter.insert(photoReviewEntity)
            } else {
                photoReviewEntity[8].remainingCount = count - 9
                culturePhotoReviewAdapter.insert(photoReviewEntity.limit(limit = 9u))
            }
        } else {
            binding.libCultureLayoutCulturePhotoReviewGallery.visibility = View.GONE
        }

        if (null == textReviewEntity && photoReviewEntity.isEmpty()) {
            binding.libCultureLayoutCulturePhotoReviewTitle.visibility = View.GONE
        } else {
            binding.libCultureLayoutCulturePhotoReviewTitle.visibility = View.VISIBLE
        }
    }

    private fun TextView.calculator(widgetWidth: Int, collapsedButton: TextView, isCollapsed: Boolean) {
        StaticLayout.Builder.obtain(text, 0, text.length, paint, widgetWidth).build().apply {
            when {
                lineCount in 0..5 -> {
                    /* 不足五行隐藏展开按钮 */
                    collapsedButton.visibility = View.GONE
                }

                5 < lineCount -> {
                    collapsedButton.visibility = View.VISIBLE

                    if (isCollapsed) {
                        val shrinkLineWidth = this.getLineWidth(4) + 44.roundPx()
                        if (shrinkLineWidth > widgetWidth) {
                            /* 第五行不够显示展开按钮，展开按钮换行显示 */
                            collapsedButton.layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                                rightToRight = LayoutParams.PARENT_ID
                                topToBottom = R.id.lib_culture_layout_culture_photo_review_text
                            }
                        } else {
                            collapsedButton.layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                                rightToRight = LayoutParams.PARENT_ID
                                bottomToBottom = LayoutParams.PARENT_ID
                            }
                        }
                    } else {
                        val lastLineWidth = this.getLineWidth(lineCount - 1) + 44.roundPx()
                        if (lastLineWidth > widgetWidth) {
                            /* 最后一行不够显示展开按钮，展开按钮换行显示 */
                            collapsedButton.layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                                rightToRight = LayoutParams.PARENT_ID
                                topToBottom = R.id.lib_culture_layout_culture_photo_review_text
                            }
                        } else {
                            collapsedButton.layoutParams = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                                rightToRight = LayoutParams.PARENT_ID
                                bottomToBottom = LayoutParams.PARENT_ID
                            }
                        }
                    }
                }
            }
        }
    }

    private fun dynamicLayout(photoReviewEntityList: List<CultureDetailResponse.CultureInfoBean.CultureReviewEntity.PhotoReviewEntity>) {
        if (!hasInit) {
            hasInit = true

            val size = photoReviewEntityList.size
            with(binding.libCultureLayoutCulturePhotoReviewGallery) {
                layoutManager = GridLayoutManager(context, if (3 <= size) 3 else size)
                adapter = culturePhotoReviewAdapter.apply {
                    setOnItemClickListener { position ->
                        ARouter.getInstance().build(Router.ActivityScope.culturePreviewGalleryPreviewForCompose)
                            .withInt(CommonConstant.BundleKey.INDEX, position)
                            .withParcelableArrayList(CommonConstant.BundleKey.IMG_LIST, photoReviewEntityList.pick { PreviewEntity(url = it.imgUrl, tag = it.description) })
                            .navigation()
                    }

//                setOnMoreClickListener {
//                    ARouter.getInstance().build(Router.ActivityScope.culturePreviewGalleryPreviewForCompose)
//                        .withInt(CommonConstant.BundleKey.INDEX, position)
//                        .withParcelableArrayList(CommonConstant.BundleKey.IMG_LIST, photoReviewEntityList.pick { PreviewEntity(url = it.imgUrl, tag = it.description) })
//                        .navigation()
//                }
                }
                addItemDecoration(object : ItemDecoration() {
                    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                        super.getItemOffsets(outRect, view, parent, state)
                        outRect.top = 4.roundPx()
                        outRect.bottom = 4.roundPx()
                        when {
                            1 == size -> {
                                outRect.left = 4.roundPx()
                                outRect.right = 4.roundPx()
                            }

                            2 == size -> {
                                when (parent.getChildAdapterPosition(view) % 2) {
                                    0 -> {
                                        outRect.left = 4.roundPx()
                                        outRect.right = 3.roundPx()
                                    }

                                    1 -> {
                                        outRect.left = 3.roundPx()
                                        outRect.right = 4.roundPx()
                                    }
                                }
                            }

                            3 <= size -> {
                                when (parent.getChildAdapterPosition(view) % 3) {
                                    0 -> {
                                        outRect.left = 4.roundPx()
                                        outRect.right = 4.roundPx()
                                    }

                                    1 -> {
                                        outRect.left = 4.roundPx()
                                        outRect.right = 4.roundPx()
                                    }

                                    2 -> {
                                        outRect.left = 4.roundPx()
                                        outRect.right = 4.roundPx()
                                    }
                                }
                            }
                        }
                    }
                })
            }
        }
    }

}