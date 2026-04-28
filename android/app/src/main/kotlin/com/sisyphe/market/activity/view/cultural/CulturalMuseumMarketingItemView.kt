package com.sisyphe.market.activity.view.cultural

import android.annotation.SuppressLint
import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.ImageView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.gaea.pojo.response.CulturalMuseumMarketingResponse

import com.sisyphe.login.util.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.view.adapter.CulturalMuseumMarketingItemAdapter
import com.sisyphe.market.activity.view.adapter.CulturalMuseumMarketingProductAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumModelMarketingItemBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 文创馆营销楼层控件
 */
@SuppressLint("ViewConstructor")
@AndroidEntryPoint
class CulturalMuseumMarketingItemView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null,
    val marketingBean: CulturalMuseumMarketingResponse.MarketingEntity
) : ConstraintLayout(context, attrs) {

    private val binding = LibMarketActivityCulturalMuseumModelMarketingItemBinding.inflate(
        LayoutInflater.from(context),
        this,
        true
    )

    init {
        dealShow()

        this.setRepeatClickListener {
            jumpNewAction(
                linkType = marketingBean.linkType,
                skipValue = marketingBean.skipValue,
                subSkipType = marketingBean.subSkipType,
                subSkipValue = marketingBean.subSkipValue,
                skipName = marketingBean.skipName,
                sourceName = "文创馆营销楼层,底图"
            )
        }
    }

    private fun dealShow() {
        //封面容器
        binding.libMarketActivityCulturalMuseumModelMarketingCoverContainer.visibility =
            View.GONE
        //商品容器
        binding.libMarketActivityCulturalMuseumModelMarketingProductContainer.visibility =
            View.GONE
        //低于4个时，布局容器
        binding.libMarketActivityCulturalMuseumModelMarketingCoverLowContainer.visibility =
            View.GONE
        //高于4个时，布局容器
        binding.libMarketActivityCulturalMuseumModelMarketingCoverRecyclerView.visibility =
            View.GONE

        if (marketingBean.floorType == "STANDARD" && marketingBean.linkType == "APP_INNER_GOOD_GROUP") {
            // 营销楼层商品实现（商品组数据）
            binding.libMarketActivityCulturalMuseumModelMarketingProductContainer.visibility =
                View.VISIBLE
            binding.libMarketActivityCulturalMuseumModelMarketingProductTitle.text =
                marketingBean.title
            binding.libMarketActivityCulturalMuseumModelMarketingProductRecyclerView.apply {
                val mProductAdapter = CulturalMuseumMarketingProductAdapter(context)
                layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
                adapter = mProductAdapter
                mProductAdapter.setData(marketingBean.goodsList)
            }
            binding.libMarketActivityCulturalMuseumModelMarketingProductAll.setRepeatClickListener {
                // 营销楼层跳转全部满减专区
                jumpNewAction(
                    linkType = marketingBean.linkType,
                    skipValue = marketingBean.skipValue,
                    subSkipType = marketingBean.subSkipType,
                    subSkipValue = marketingBean.subSkipValue,
                    skipName = marketingBean.skipName,
                    sourceName = "文创馆营销楼层,全部"
                )
            }
        } else {
            //自定义图片数据
            binding.libMarketActivityCulturalMuseumModelMarketingCoverContainer.visibility =
                View.VISIBLE

            binding.libMarketActivityCulturalMuseumModelMarketingBg.loadSrcImage(
                url = marketingBean.bgImgUrl,
                placeResource = R.mipmap.lib_framework_card_pld,
                errorResource = R.mipmap.lib_framework_card_pld
            )

            if ((marketingBean.recommendList.size) < 4) {
                binding.libMarketActivityCulturalMuseumModelMarketingCoverLowContainer.visibility =
                    View.VISIBLE
                //等分
                marketingBean.recommendList.forEachIndexed { index, item ->
                    when (index) {
                        0 -> {
                            loadCoverImage(
                                item,
                                binding.libMarketActivityCulturalMuseumModelMarketingCoverImage1,
                                binding.libMarketActivityCulturalMuseumModelMarketingCover1
                            )
                        }

                        1 -> {
                            loadCoverImage(
                                item,
                                binding.libMarketActivityCulturalMuseumModelMarketingCoverImage2,
                                binding.libMarketActivityCulturalMuseumModelMarketingCover2
                            )
                        }

                        2 -> {
                            loadCoverImage(
                                item,
                                binding.libMarketActivityCulturalMuseumModelMarketingCoverImage3,
                                binding.libMarketActivityCulturalMuseumModelMarketingCover3
                            )
                        }
                    }
                }
            } else {
                //列表
                binding.libMarketActivityCulturalMuseumModelMarketingCoverRecyclerView.visibility =
                    View.VISIBLE
                binding.libMarketActivityCulturalMuseumModelMarketingCoverRecyclerView.apply {
                    layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
                    adapter =
                        CulturalMuseumMarketingItemAdapter(arrayList = marketingBean.recommendList)
                }
            }
        }
    }

    /**
     * 封面加载
     */
    private fun loadCoverImage(
        itemBean: CulturalMuseumMarketingResponse.MarketingItemEntity,
        imageView: ImageView,
        containerView: View
    ) {
        containerView.visibility =
            View.VISIBLE

        imageView.loadSrcImage(
            url = itemBean.imgUrl,
            placeResource = R.mipmap.lib_framework_card_pld,
            errorResource = R.mipmap.lib_framework_card_pld
        )

        imageView.setRepeatClickListener {
            jumpNewAction(
                linkType = itemBean.linkType,
                skipValue = itemBean.skipValue,
                subSkipType = itemBean.subSkipType,
                subSkipValue = itemBean.subSkipValue,
                skipName = itemBean.skipName,
                sourceName = "文创馆营销楼层,推荐位图",
            )
        }
    }

}