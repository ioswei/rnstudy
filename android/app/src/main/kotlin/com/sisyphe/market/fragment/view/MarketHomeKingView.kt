package com.sisyphe.market.fragment.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.ext.exec.entity.CacheWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.pocket.doraemon.screenWidth

import com.sisyphe.gaea.entity.LinkEnums
import com.sisyphe.gaea.pojo.market.entity.Config
import com.sisyphe.gaea.pojo.market.entity.MarketHomeKingEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketHomeKingBinding
import com.sisyphe.market.fragment.view.adapter.MarketHomeKingBannerAdapter
import com.sisyphe.framework.trackLambda
import com.sisyphe.framework.utils.jumpNewAction
import com.sisyphe.toolkit.slice
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import com.stx.xhb.androidx.transformers.Transformer
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

/**
 * 商城首页-金刚区控件
 */
@AndroidEntryPoint
class MarketHomeKingView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs),
    ViewModelAccessor by ViewModelInjector(context) {
    //优惠区：1:营销楼层，2：新人专区,0:不展示
    private var clickBlock: ((Int, JumpType, Config) -> Unit)? = null

    var binding = LibMarketHomeKingBinding.inflate(LayoutInflater.from(context), this, true)


    init {
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    /**
     * 设置前3个固定为锚点点击回调
     */
    fun setBlock(block: ((Int, JumpType, Config) -> Unit)? = null) {
        clickBlock = block
    }

    /**
     * 更新数据
     */
    fun upData(block: (() -> Unit)? = null) {
        getData(block)
    }

    /**
     * 请求banner数据
     */
    private fun getData(block: (() -> Unit)? = null) {
        marketHomeViewmodel.marketHomeKing().observe(activity) { response ->
            when (response) {
                is CacheWrapResponse.Cache -> {
                    val kingEntity = response.cacheResponse?.data

                    if (kingEntity != null && kingEntity.config.size > 0) {
                        visibility = VISIBLE

                        dealFixedPosition(kingEntity)
                        bindData(dealCovertData(kingEntity.config))
                    } else {
                        visibility = GONE
                    }
                    block?.invoke()
                }

                is CacheWrapResponse.Error -> {
                    visibility = GONE
                    block?.invoke()
                }
            }
        }
    }

    private fun dealFixedPosition(entity: MarketHomeKingEntity) {
        try {
            if (entity.marketingFloor) {
                //营销楼层
                entity.config.getOrNull(0)?.prefJumpType = 1
                entity.config.getOrNull(1)?.prefJumpType = 3
                entity.config.getOrNull(2)?.prefJumpType = 4
            } else if (!entity.marketingFloor && entity.newUserData) {
                //新用户
                entity.config.getOrNull(0)?.prefJumpType = 2
                entity.config.getOrNull(1)?.prefJumpType = 3
                entity.config.getOrNull(2)?.prefJumpType = 4
            } else {
                //即没有新用户页没有营销楼层
                entity.config.getOrNull(0)?.prefJumpType = 3
                entity.config.getOrNull(1)?.prefJumpType = 4
            }
        }catch (e:IndexOutOfBoundsException){
            e.printStackTrace()
        }
    }

    /**
     * 页面数据绑定
     */
    private fun bindData(dataList: MutableList<BannerItem>) {
        with(binding.libMarketHomeKingBanner) {
            setBannerData(
                R.layout.lib_market_home_king_recycler_view,
                dataList
            )
            loadImage { _, model, view, _ ->
                val bannerItem = model as BannerItem

                val recyclerView =
                    view.findViewById<RecyclerView>(R.id.lib_market_home_king_recycler_view)

                val mAdapter = MarketHomeKingBannerAdapter(block = { position, item ->
                    //埋点处理
                    if ("FIXED_TYPE" == item.linkType) {
                        trackLambda("OnlineStorePageShardAreaCardClick") {
                            buildJsonObject {
                                put("CardName", item.name)
                                put("JumpType", item.skipPageCode)
                                put("JumpCode", item.skipPageCode)
                                put("JumpName", item.skipPageName)
                                put("DisplaySortNo", "${item.displaySortNo}")
                            }
                        }
                    } else {
                        trackLambda("OnlineStorePageShardAreaCardClick") {
                            buildJsonObject {
                                put("CardName", item.name)
                                put("JumpType", item.skipPageCode)
                                put("JumpCode", item.linkType)
                                put("JumpName", item.skipPageName)
                                put("DisplaySortNo", "${item.displaySortNo}")
                            }
                        }
                    }
                    //展示优惠区，处理锚点
                    when (item.prefJumpType) {
                        1 -> {
                            //营销楼层
                            clickBlock?.invoke(position, JumpType.Sell, item)
                        }

                        2 -> {
                            //新人专区
                            clickBlock?.invoke(position, JumpType.NewPersonal, item)
                        }

                        3 -> {
                            //热门区
                            clickBlock?.invoke(position, JumpType.Charts, item)
                        }

                        4 -> {
                            //分类区
                            clickBlock?.invoke(position, JumpType.FloorCategory, item)
                        }

                        else -> {
                            //按后端配置处理跳转
                            jumpPageCovert(position = position, item = item)
                        }
                    }
                })
                recyclerView.apply {
                    adapter = mAdapter
                    layoutManager = GridLayoutManager(context, 5)
                }

                mAdapter.setData(bannerItem.kingBeans)
            }
            setPageTransformer(Transformer.Default)
        }
    }

    /**
     * 数据转换和处理
     */
    private fun dealCovertData(kingBeans: MutableList<Config>): MutableList<BannerItem> {
        kingBeans.forEachIndexed { index, config ->
            //埋点处理
            config.displaySortNo = index + 1
        }

        val items = mutableListOf<BannerItem>()
        val arrayList = kingBeans.slice(size = 5)
        arrayList.forEach { bean ->
            items.add(BannerItem(bean))
        }
        return items
    }

    /**
     * xbanner相关数据模型
     */
    data class BannerItem(
        val kingBeans: MutableList<Config>,
    ) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return ""
        }
    }


    private fun jumpPageCovert(position: Int, item: Config) {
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

    enum class JumpType(val index: Int, val type: String) {
        Default(0, "空跳转-无"), Sell(1, "优惠区-优惠专区"), NewPersonal(2, "优惠区-新人专区"), Charts(3, "热门区-榜单"), FloorCategory(4, "分类区"),
    }


}