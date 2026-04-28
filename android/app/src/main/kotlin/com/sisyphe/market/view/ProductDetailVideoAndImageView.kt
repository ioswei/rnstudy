package com.sisyphe.market.view

import android.content.Context
import android.graphics.Rect
import android.os.Bundle
import android.util.AttributeSet
import android.view.View
import android.widget.ImageView
import androidx.constraintlayout.utils.widget.ImageFilterView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.market.view.adapter.ProductVideoOrImageAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import java.io.Serializable

/**
 * 商品详情-视频和图片区域
 */
class ProductDetailVideoAndImageView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val container: ConstraintLayout

    private val recyclerView: RecyclerView

    private val leftArrow: ImageFilterView

    private val rightArrow: ImageFilterView

    private var goodsEntity: GoodsEntity? = null

    private var divLine: View? = null

    private val mAdapter by lazy {
        ProductVideoOrImageAdapter(context) { _, pos ->
            goodsEntity?.let {
                val showPicList = mutableListOf<BannerMediaEntity>()
                showPicList.add(BannerMediaEntity(it.appImgUrl, 2))
                it.videos?.forEach { item ->
                    showPicList.add(BannerMediaEntity(item.mediaUrl, 1))
                }
                it.detailImages?.forEach { item ->
                    showPicList.add(BannerMediaEntity(item.mediaUrl, 2))
                }
                val picEntity = it.detailImages?.firstOrNull()
                val data = Bundle().apply {
                    putSerializable("picList", showPicList as Serializable)
                    putBoolean("isDetail", true)
                    putString("appImgUrl", picEntity?.mediaUrl ?: it.appImgUrl)
                }
                ARouter.getInstance()
                    .build(Router.ActivityScope.showPic)
                    .withBundle(CommonConstant.BundleKey.SHOW_PIC_LIST, data)
                    .withInt(CommonConstant.BundleKey.MEDIA_INDEX, pos + 1)
                    .withInt(CommonConstant.BundleKey.PIC_INDICATOR_SHOW, 1)
                    .withBoolean(CommonConstant.BundleKey.IS_COMMOM_GOOD_DETAIL, true)
                    .withTransition(R.anim.lib_framework_slid_left_in, R.anim.lib_framework_slid_right_out)
                    .navigation()
            }
        }
    }

    init {
        container = ConstraintLayout(context).apply {
            id = R.id.lib_market_activity_product_detail_video_container
            recyclerView = RecyclerView(context).apply {
                id = R.id.lib_market_activity_product_detail_video_rv
                layoutManager = LinearLayoutManager(context).apply {
                    orientation = LinearLayoutManager.HORIZONTAL
                }
                adapter = mAdapter
                addItemDecoration(object : RecyclerView.ItemDecoration() {
                    override fun getItemOffsets(
                        outRect: Rect,
                        view: View,
                        parent: RecyclerView,
                        state: RecyclerView.State
                    ) {
                        outRect.right = 4f.roundPx()
                        outRect.left = 4f.roundPx()
                    }
                })
            }
            addView(
                recyclerView,
                0,
                LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
                    startToStart = LayoutParams.PARENT_ID
                    endToEnd = LayoutParams.PARENT_ID
                    topToTop = LayoutParams.PARENT_ID
                    bottomToBottom = LayoutParams.PARENT_ID
                    constrainedWidth = true
                })
        }
        addView(container, 0, LayoutParams(240f.roundPx(), 58f.roundPx()).apply {
            startToStart = LayoutParams.PARENT_ID
            endToEnd = LayoutParams.PARENT_ID
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
        })

        leftArrow = ImageFilterView(context).apply {
            id = R.id.lib_market_activity_product_detail_video_left_arrow
            setImageResource(R.drawable.lib_market_product_video_left_arrow)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
        }
        addView(leftArrow, 1, LayoutParams(16f.roundPx(), 16f.roundPx()).apply {
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            endToStart = R.id.lib_market_activity_product_detail_video_container
            setMargins(0, 0, 17f.roundPx(), 0)
        })

        rightArrow = ImageFilterView(context).apply {
            id = R.id.lib_market_activity_product_detail_video_right_arrow
            setImageResource(R.drawable.lib_market_product_video_right_arrow)
            scaleType = ImageView.ScaleType.CENTER_INSIDE
        }
        addView(rightArrow, 2, LayoutParams(16f.roundPx(), 16f.roundPx()).apply {
            topToTop = LayoutParams.PARENT_ID
            bottomToBottom = LayoutParams.PARENT_ID
            startToEnd = R.id.lib_market_activity_product_detail_video_container
            setMargins(17f.roundPx(), 0, 0, 0)
        })

        leftArrow.setRepeatClickListener {
            val mananger = recyclerView.layoutManager as LinearLayoutManager
            val pos = mananger.findFirstVisibleItemPosition()
            mananger.scrollToPositionWithOffset(pos - 1, 0)
        }

        rightArrow.setRepeatClickListener {
            val mananger = recyclerView.layoutManager as LinearLayoutManager
            val pos = mananger.findFirstVisibleItemPosition()
            mananger.scrollToPositionWithOffset(pos + 1, 0)
        }
    }

    fun setData(entity: GoodsEntity, divLine: View?) {
        this.goodsEntity = entity
        this.divLine = divLine
        mAdapter.appShowUrl = entity.appImgUrl
        val datas = arrayListOf<BannerMediaEntity>()
        entity.videos?.forEach {
            datas.add(BannerMediaEntity(it.mediaUrl, 1))
        }
        entity.detailImages?.forEach {
            datas.add(BannerMediaEntity(it.mediaUrl, 2))
        }
        if (datas.isNotEmpty()) {
            if (datas.size <= 5) {
                leftArrow.visibility = View.INVISIBLE
                rightArrow.visibility = View.INVISIBLE
            } else {
                leftArrow.visibility = View.VISIBLE
                rightArrow.visibility = View.VISIBLE
            }
            mAdapter.setData(datas)
            showSelf()
        } else {
            hideSelf()
        }
    }


    private fun showSelf() {
        divLine?.visibility = View.GONE
        visibility = View.VISIBLE
    }

    private fun hideSelf() {
        divLine?.visibility = View.VISIBLE
        visibility = View.GONE
    }
}