package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.fragment.app.FragmentManager
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.makeramen.roundedimageview.RoundedImageView
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction

import com.sisyphe.framework.view.MyRectangle
import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.gaea.pojo.market.entity.MarketHomeCommonEntity
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemKingCategoryBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城首页-金刚区控件
 */
@AndroidEntryPoint
class MarketIndexKingCategoryView(context: Context, val supportFragmentManager: FragmentManager) :
    ConstraintLayout(context), ViewModelAccessor by ViewModelInjector(context) {

    val kingEntitys = mutableListOf<MarketHomeCommonEntity?>()

    var binding: LibMarketIndexAdapterItemKingCategoryBinding? = null

    init {
        binding = LibMarketIndexAdapterItemKingCategoryBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        this.visibility = GONE
    }

    /**
     * 数据更新加载，优化高频率页面刷新（暂定5000毫秒）
     */
    fun updateKingCategory(kingCategoryEntity: MarketHomeConvertEntity) {
        val currentTimeMillis = System.currentTimeMillis()
        if ((kingCategoryEntity.kings?.size
                ?: 0) > 0 && (currentTimeMillis - lastUpdateTimeMillis) > 5000
        ) {
            lastUpdateTimeMillis = currentTimeMillis
            if (kingCategoryEntity.isDiv == true) {
                binding?.libMarketIndexAdapterItemKingCategoryDiv?.visibility = VISIBLE
            } else {
                binding?.libMarketIndexAdapterItemKingCategoryDiv?.visibility = GONE
            }
            kingEntitys.clear()
            kingEntitys.addAll(kingCategoryEntity.kings ?: mutableListOf())

            if (kingEntitys.size > 0) {
                this.visibility = VISIBLE
            } else {
                this.visibility = GONE
            }

            kingEntitys.forEachIndexed { index, bean ->
                when (index) {
                    0 -> {
                        binding?.libMarketIndexAdapterItemKingCategoryContainer1?.visibility =
                            VISIBLE
                        bindData(
                            textView = binding?.libMarketIndexAdapterItemKingCategoryTextLarge1,
                            imageView = binding?.libMarketIndexAdapterItemKingCategoryImageLarge1,
                            container = binding?.libMarketIndexAdapterItemKingCategoryContainer1,
                            entity = bean,
                            position = index
                        )
                    }

                    1 -> {
                        binding?.libMarketIndexAdapterItemKingCategoryContainer2?.visibility =
                            VISIBLE
                        bindData(
                            textView = binding?.libMarketIndexAdapterItemKingCategoryTextLarge2,
                            imageView = binding?.libMarketIndexAdapterItemKingCategoryImageLarge2,
                            container = binding?.libMarketIndexAdapterItemKingCategoryContainer2,
                            entity = bean,
                            position = index
                        )
                    }

                    2 -> {
                        binding?.libMarketIndexAdapterItemKingCategoryContainer3?.visibility =
                            VISIBLE
                        bindData(
                            textView = binding?.libMarketIndexAdapterItemKingCategoryTextLittle1,
                            imageView = binding?.libMarketIndexAdapterItemKingCategoryImageLittle1,
                            container = binding?.libMarketIndexAdapterItemKingCategoryContainer3,
                            entity = bean,
                            position = index
                        )
                    }

                    3 -> {
                        binding?.libMarketIndexAdapterItemKingCategoryContainer4?.visibility =
                            VISIBLE
                        bindData(
                            textView = binding?.libMarketIndexAdapterItemKingCategoryTextLittle2,
                            imageView = binding?.libMarketIndexAdapterItemKingCategoryImageLittle2,
                            container = binding?.libMarketIndexAdapterItemKingCategoryContainer4,
                            entity = bean,
                            position = index
                        )
                    }

                    4 -> {
                        binding?.libMarketIndexAdapterItemKingCategoryContainer5?.visibility =
                            VISIBLE
                        bindData(
                            textView = binding?.libMarketIndexAdapterItemKingCategoryTextLittle3,
                            imageView = binding?.libMarketIndexAdapterItemKingCategoryImageLittle3,
                            container = binding?.libMarketIndexAdapterItemKingCategoryContainer5,
                            entity = bean,
                            position = index
                        )
                    }

                    5 -> {
                        binding?.libMarketIndexAdapterItemKingCategoryContainer6?.visibility =
                            VISIBLE
                        bindData(
                            textView = binding?.libMarketIndexAdapterItemKingCategoryTextLittle4,
                            imageView = binding?.libMarketIndexAdapterItemKingCategoryImageLittle4,
                            container = binding?.libMarketIndexAdapterItemKingCategoryContainer6,
                            entity = bean,
                            position = index
                        )
                    }

                    6 -> {
                        binding?.libMarketIndexAdapterItemKingCategoryContainer7?.visibility =
                            VISIBLE
                        bindData(
                            textView = binding?.libMarketIndexAdapterItemKingCategoryTextLittle5,
                            imageView = binding?.libMarketIndexAdapterItemKingCategoryImageLittle5,
                            container = binding?.libMarketIndexAdapterItemKingCategoryContainer7,
                            entity = bean,
                            position = index
                        )
                    }
                }
            }

        }
    }

    private fun bindData(
        textView: TextView?,
        imageView: RoundedImageView?,
        container: MyRectangle?,
        entity: MarketHomeCommonEntity?,
        position: Int
    ) {
        textView?.text = entity?.name
        imageView?.loadSrcImage(
            url = entity?.imgUrl ?: "",
            placeResource = R.mipmap.lib_framework_pld_banner_square,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
        )

        container?.setRepeatClickListener {
            entity?.let { jumpPageCovert(position, entity) }
        }
    }

    private fun jumpPageCovert(position: Int, item: MarketHomeCommonEntity) {
        when (item.linkType) {
            "CATEGORY" -> {
                //类目
                jumpNewAction(
                    linkType = LinkEnums.APP_INNER_GOOD_CATEGORY.name,
                    skipValue = item.skipPageCode,
                    skipName = item.skipPageName,
                    sourceName = "金刚区"
                )
            }

            "FIXED_TYPE" -> {
                //固定类型:重磅新品（IMPORTANT）、新品速递（APP_BOOK_DASH）、排行详情（RANK）、全部分类（CATEGORY）
                jumpNewAction(
                    linkType = item.skipPageCode,
                    skipValue = item.skipPageCode,
                    skipName = item.skipPageName,
                    subSkipType = item.skipPageCode,
                    sourceName = "金刚区"
                )
            }

            "CHANNEL" -> {
                //频道馆：少儿馆（APP_CHILD）、文创馆（APP_CULTURAL_CREATIVITY）、通用频道馆（APP_GENERAL_PAVILION）
                jumpNewAction(
                    linkType = item.skipPageCode,
                    skipName = item.skipPageName,
                    sourceName = "金刚区"
                )
            }
        }
    }


    /**
     * 最后一次更新毫秒级
     */
    private var lastUpdateTimeMillis = 0L


}