package com.sisyphe.market.activity.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager.widget.ViewPager.OnPageChangeListener
import com.makeramen.roundedimageview.RoundedImageView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.jumpGoodsDetails
import com.sisyphe.framework.utils.ProductActivityUtil
import com.sisyphe.framework.view.FlowLayout
import com.sisyphe.framework.view.player.PlayerView
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.response.CulturalMuseumProductPvResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketActivityCulturalMuseumImportantItemBinding
import com.sisyphe.toolkit.roundPx
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import dagger.hilt.android.qualifiers.ActivityContext
import xyz.doikki.videoplayer.player.VideoView
import java.util.Locale
import javax.inject.Inject

class CulturalMuseumImportantProductAdapter @Inject constructor(
    @ActivityContext private val context: Context,
    /**
     * buy:0非购买，1加入购物车，2立即购买
     */
    val block: (position: Int, entity: GoodsEntity, isBuy: Int) -> Unit
) :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = arrayListOf<GoodsEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(
            LibMarketActivityCulturalMuseumImportantItemBinding.inflate(
                LayoutInflater.from(
                    parent.context
                ), parent, false
            )
        )
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder) {
            val item = arrayList[position]
            val videoCoverList = dealBannerCovert(entity = item)

            //处理Banner
            dealBannerShow(
                dataList = videoCoverList,
                goodsEntity = item,
                holder = holder,
                position = position
            )

            dealOtherShow(holder = holder, bean = item, position = position)

            if (videoCoverList.size == 0) {
                holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemCover.visibility =
                    View.VISIBLE
            } else {
                holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemCover.visibility =
                    View.GONE
            }
        }
    }

    /**
     * 处理banner显示逻辑
     */
    private fun dealBannerShow(
        dataList: MutableList<BannerItem>,
        goodsEntity: GoodsEntity,
        holder: ViewHolder,
        position: Int
    ) {
        with(holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemBanner) {
            setBannerData(
                R.layout.lib_market_activity_cultural_museum_important_banner_item,
                dataList
            )
            loadImage { _, model, view, _ ->
                val bannerInfo = model as BannerItem
                val mediaEntity = bannerInfo.bannerEntity
                val imageView =
                    view.findViewById<RoundedImageView>(R.id.lib_market_activity_cultural_museum_important_banner_item)
                val playerView =
                    view.findViewById<PlayerView>(R.id.lib_market_activity_cultural_museum_important_banner_item_video_player)
                imageView.visibility = View.GONE
                playerView.visibility = View.GONE

                //1:video 2:image
                if (mediaEntity.mediaType == 1) {
                    //视频
                    playerView.visibility = View.VISIBLE
                    playerView.tag = mediaEntity
                    mediaEntity.mediaUrl?.let { url ->
                        dealVideoShow(
                            goodsEntity = goodsEntity,
                            videoUrl = url,
                            player = playerView
                        )
                    }
                } else {
                    //图片
                    imageView.visibility = View.VISIBLE

                    imageView.loadSrcImage(
                        url = mediaEntity.mediaUrl ?: "",
                        placeDrawable = imageView.drawable,
                        errorDrawable = imageView.drawable,
                        radius = 8
                    )
                }
                view.setRepeatClickListener {
                    block.invoke(position, goodsEntity, 0)
                }
            }

            setOnPageChangeListener(object : OnPageChangeListener {
                override fun onPageScrolled(
                    position: Int,
                    positionOffset: Float,
                    positionOffsetPixels: Int
                ) {
                }

                override fun onPageSelected(position: Int) {
                    for (index in 0 until childCount) {
                        if (getChildAt(index) != null) {
                            val itemView = getChildAt(index) as View
                            val playerView =
                                itemView.findViewById<PlayerView>(R.id.lib_market_activity_cultural_museum_important_banner_item_video_player)
                            if (playerView != null && playerView.getCurrentPlayState() != VideoView.STATE_PAUSED) {
                                playerView.pause()
                            }
                        }
                    }
                }

                override fun onPageScrollStateChanged(state: Int) {
                }

            })
        }
    }

    /**
     * 处理banner以外的数据展示
     */
    private fun dealOtherShow(holder: ViewHolder, bean: GoodsEntity, position: Int) {
        //处理预售,预售态0非预售1部分预售2全部预售
        if (bean.spuAdvanceSale != 0) {
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemMarkPre.visibility =
                View.VISIBLE
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemBuy.text =
                "预售购买"
        } else {
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemMarkPre.visibility =
                View.GONE
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemBuy.text =
                "立即购买"
        }
        /* 活动标签 */
        ProductActivityUtil.setProductActivities(
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemActivity,
            bean.goodsActivityDTOS
        )
        //售价
        val minSalePrice = bean.minSalePrice
        val maxSalePrice = bean.maxSalePrice
        holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemPrice.apply {
            text = if (minSalePrice >= maxSalePrice) {
                String.format(Locale.CHINA, "%.2f", bean.minSalePrice)
            } else {
                String.format(Locale.CHINA, "%.2f-%.2f", bean.minSalePrice, bean.maxSalePrice)
            }
        }
        //商品名称
        holder.binding.libMarketActivityCulturalMuseumModelMarketingItemProductName.text = bean.appShowName
        //感兴趣人数
        if (bean.pv > 0) {
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemHeartIco.visibility = View.VISIBLE
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemHeartCount.visibility = View.VISIBLE
        } else {
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemHeartIco.visibility =
                View.GONE
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemHeartCount.visibility =
                View.GONE
        }
        holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemHeartCount.text =
            String.format("%s人感兴趣", bean.pv)//"${goodsEntity.pv}人感兴趣"
        //商品买点（亮点）
        if ((bean.lightSpots?.size ?: 0) > 0) {
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemTag.apply {
                visibility = View.VISIBLE
                setMaxLinesCount(2)
                setHorizontalSpacing(6f.roundPx())
                setVerticalSpacing(6f.roundPx())
                setAdapter(bean.lightSpots ?: mutableListOf(),
                    R.layout.lib_market_activity_cultural_museum_important_item_tag_item,
                    object : FlowLayout.ItemView<String?>() {
                        override fun getCover(
                            item: String?,
                            holder: FlowLayout.ViewHolder?,
                            inflate: View?,
                            position: Int
                        ) {
                            holder?.setText(
                                R.id.lib_market_activity_cultural_museum_important_item_tag_item,
                                item
                            )
                            holder?.getView<TextView>(R.id.lib_market_activity_cultural_museum_important_item_tag_item)
                                .apply {
                                    when (position) {
                                        0 -> {
                                            this?.setTextColor(Color.parseColor("#A66C21"))
                                            this?.setBackgroundResource(R.drawable.lib_market_shape_bg_radius_100_yellow)
                                        }

                                        1 -> {
                                            this?.setTextColor(Color.parseColor("#046626"))
                                            this?.setBackgroundResource(R.drawable.lib_market_shape_bg_radius_100_green)
                                        }

                                        2 -> {
                                            this?.setTextColor(Color.parseColor("#B01616"))
                                            this?.setBackgroundResource(R.drawable.lib_market_shape_bg_radius_100_red)
                                        }

                                        3 -> {
                                            this?.setTextColor(Color.parseColor("#155993"))
                                            this?.setBackgroundResource(R.drawable.lib_market_shape_bg_radius_100_blue)
                                        }

                                        4 -> {
                                            this?.setTextColor(Color.parseColor("#7B55B3"))
                                            this?.setBackgroundResource(R.drawable.lib_market_shape_bg_radius_100_purple)
                                        }
                                    }
                                }

                        }
                    })
            }
        } else {
            holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemTag.visibility =
                View.VISIBLE
        }

        //立即购买
        holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemAddCart.setRepeatClickListener {
            block.invoke(position, bean, 1)
        }
        holder.binding.libMarketActivityCulturalMuseumModelImportantBannerItemBuy.setRepeatClickListener {
            block.invoke(position, bean, 2)
        }

        holder.itemView.setRepeatClickListener {
            block.invoke(position, bean, 0)
        }
    }


    /**
     * 处理视频展示
     */
    private fun dealVideoShow(
        goodsEntity: GoodsEntity,
        videoUrl: String,
        player: PlayerView,
    ) {
        //这里处理视频播放

        //解析视频图片（视频封面：取banner图第一张）
        val videoCoverUrl = if ((goodsEntity.bannerImage?.size ?: 0) > 0) {
            goodsEntity.bannerImage?.get(0)?.mediaUrl ?: ""
        } else {
            ""
        }
        //获取到组装完整的视频banner对象
        val mediaEntity = PlayerView.MediaEntity(
            mediaUrl = videoUrl,
            mediaType = 1,
            coverImageUrl = videoCoverUrl
        )
        player.setVideoView(
            entity = mediaEntity,
            isTopMargin = false,
            isAutoPlay = false,
            isMute = true,
            isAllowFullScreen2ClickVideo = false,
            customController = null,
            block = {
                jumpGoodsDetails(
                    spuCode = goodsEntity.spuCode,
                    sourceFrom = "重点推荐",
                    isGift = 1 == goodsEntity.openSearch
                )
            }
        )
        player.playStateBlock = {
            //播放状态回调 0未开始 1播放 2暂停 3播放完成
            if (it == 3) {
                player.setVideoCover(videoCoverUrl)
            }
        }
    }

    /**
     * 视频、图片，banner转换处理
     */
    private fun dealBannerCovert(entity: GoodsEntity): MutableList<BannerItem> {
        val datas = arrayListOf<BannerItem>()
        entity.videos?.forEach {
            datas.add(BannerItem(BannerMediaEntity(it.mediaUrl, 1)))
        }
        entity.bannerImage?.forEach {
            datas.add(BannerItem(BannerMediaEntity(it.mediaUrl, 2)))
        }

        return datas
    }

    /**
     * 更新指定Item的PV值
     */
    fun updatePv(bean: CulturalMuseumProductPvResponse.CulturalMuseumProductPv) {
        this.arrayList.forEachIndexed { index, goodsEntity ->
            if (bean.spuCode == goodsEntity.spuCode) {
                goodsEntity.pv = bean.pv
                notifyItemChanged(index)
                return@forEachIndexed
            }
        }
    }

    fun insert(arrayList: List<GoodsEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    fun append(arrayList: List<GoodsEntity>) {
        this.arrayList.addAll(arrayList)

        notifyDataSetChanged()
    }

    inner class ViewHolder(val binding: LibMarketActivityCulturalMuseumImportantItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    /**
     * xbanner相关数据模型
     */
    data class BannerItem(
        /**
         * Banner视频图片列表
         */
        var bannerEntity: BannerMediaEntity,
    ) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return ""
        }
    }
}