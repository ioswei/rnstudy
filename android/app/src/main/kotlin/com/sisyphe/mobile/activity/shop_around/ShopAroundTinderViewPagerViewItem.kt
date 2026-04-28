package com.sisyphe.mobile.activity.shop_around

import android.app.Application
import android.content.Context
import android.graphics.Color
import android.graphics.PorterDuff
import android.graphics.drawable.GradientDrawable
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.core.graphics.drawable.DrawableCompat
import com.alibaba.android.arouter.launcher.ARouter
import com.bumptech.glide.Glide
import com.lego.design.lego_design_spacing_xs
import com.sisyphe.framework.click.click
import com.sisyphe.framework.clickTrack
import com.sisyphe.framework.jumpShopAroundGoodsDetails
import com.sisyphe.gaea.pojo.response.ShopAroundChildrenRecommendListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.ShopAroundTinderViewItem2Binding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


/**
 * android 仿探探效果内容
 */
class ShopAroundTinderViewPagerViewItem @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0,
) : ConstraintLayout(context, attrs, defStyleAttr) {


    private var binding: ShopAroundTinderViewItem2Binding =
        ShopAroundTinderViewItem2Binding.inflate(LayoutInflater.from(context), this, true)


    fun update(
        item: ShopAroundChildrenRecommendListResponse.ShopAroundChildrenRecommendListItem.childrenRecommendListItem,
        lifecycleScope: CoroutineScope,
        stationCode: String = "",
        lastRcmndId: String = "", lastRcmndReqId: String = "",
        rcmndType: String = "",
        isDisLike: (isDisLike: Boolean, spuCode: String) -> Unit,
        isCollect: (isCollect: Boolean, spuCode: String) -> Unit,
    ) {

        Glide.with(context).load(
            item.appImageUrl
        ).error(R.mipmap.lib_framework_pld_product_article_corner)
            .placeholder(R.mipmap.lib_framework_pld_product_article_corner)
            .into(binding.shopAroundTinderViewItem2Book)

        binding.shopAroundTinderViewItem2Name.text = item.title


        //吸色
        val textureShader = TextureShader(context.applicationContext as Application) {
            val shape = binding.shopAroundTinderViewItemTopBg.background as GradientDrawable
            shape.mutate()
            shape.setColor(it.toArgb())
        }

        lifecycleScope.launch {
            textureShader.calculateThemeColor(item.appImageUrl)
        }


        if (item.productIntroType == "AI") {

            binding.shopAroundTinderViewItem2Compose.setContent {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = lego_design_spacing_xs)
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_ai_actionbar_logo),
                        "", modifier = Modifier
                            .padding(bottom = 2.dp)
                            .size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))

                    Image(
                        painter = painterResource(R.drawable.shop_around_why_recommend),
                        "", modifier = Modifier
                            .height(14.dp)
                    )
                }
            }
        }

        val drawable = ContextCompat.getDrawable(context, R.drawable.chevron_right)?.mutate()

        // 使用 DrawableCompat 包装并设置颜色
        drawable?.let {
            val wrappedDrawable = DrawableCompat.wrap(it)
            DrawableCompat.setTint(wrappedDrawable, Color.parseColor("#046626"))
            DrawableCompat.setTintMode(wrappedDrawable, PorterDuff.Mode.SRC_IN)
            binding.shopAroundTinderViewItem2ChevronRight.setImageDrawable(wrappedDrawable)
        }


        //描述
        binding.shopAroundTinderViewItem2Describe.text = item.productIntro

        //不敢兴趣
        if (item.uninterested) {
            //显示取消不敢兴趣
            binding.shopAroundTinderViewItemDislikeText.text = "取消不感兴趣"
            binding.shopAroundTinderViewItemDislikeIcon.setImageResource(R.drawable.shop_around_ai_recommend_dislike_yellow)
        } else {
            //未收藏
            binding.shopAroundTinderViewItemDislikeIcon.setImageResource(R.drawable.shop_around_ai_recommend_dislike)
            binding.shopAroundTinderViewItemDislikeText.text = "不感兴趣"
        }

        //收藏
        if (item.collected) {
            //显示取消不敢兴趣
            binding.shopAroundTinderViewItemTvCollect.text = "已收藏"
            binding.shopAroundTinderViewItemCollect.setImageResource(R.drawable.lib_read_ic_collection_sel)
        } else {
            //未收藏
            binding.shopAroundTinderViewItemCollect.setImageResource(R.drawable.shop_around_save_line_gray)
            binding.shopAroundTinderViewItemTvCollect.text = "收藏"
        }

        //是否感兴趣点击事件
        binding.shopAroundTinderViewItem2DescribeDislike.setOnClickListener {
            item.uninterested = !item.uninterested

            handler.postDelayed({
                isDisLike.invoke(item.uninterested, item.spuCode)
            }, 500)

            if (item.uninterested) {
                //显示取消不敢兴趣
                binding.shopAroundTinderViewItemDislikeText.text = "取消不感兴趣"
                binding.shopAroundTinderViewItemDislikeIcon.setImageResource(R.drawable.shop_around_ai_recommend_dislike_yellow)
            } else {
                //未收藏
                binding.shopAroundTinderViewItemDislikeIcon.setImageResource(R.drawable.shop_around_ai_recommend_dislike)
                binding.shopAroundTinderViewItemDislikeText.text = "不感兴趣"
            }
        }


        //收藏点击事件
        binding.shopAroundTinderViewItem2DescribeCollect.setOnClickListener {
            isCollect.invoke(!item.collected, item.spuCode)
            item.collected = !item.collected
            //收藏
            if (item.collected) {
                //显示取消不敢兴趣
                binding.shopAroundTinderViewItemTvCollect.text = "已收藏"
                binding.shopAroundTinderViewItemCollect.setImageResource(R.drawable.save_filled)
                binding.shopAroundTinderViewItemCollect.setColorFilter(Color.parseColor("#C50000"))
                Toast.makeText(context, "收藏成功", Toast.LENGTH_SHORT).show()
            } else {
                //未收藏
                binding.shopAroundTinderViewItemCollect.setImageResource(R.drawable.shop_around_save_line_gray)
                binding.shopAroundTinderViewItemTvCollect.text = "收藏"
                binding.shopAroundTinderViewItemCollect.setColorFilter(Color.parseColor("#00000099"))
                Toast.makeText(context, "取消收藏成功", Toast.LENGTH_SHORT).show()
            }
        }

        if (item.storeLocation.isNotBlank()) {
            binding.ivShopAroundTinderViewItem2LocationTop.visibility = View.VISIBLE
            binding.ivShopAroundTinderViewItem2LocationBottom.visibility = View.VISIBLE
            binding.shopAroundTinderViewItem2Location.visibility = View.VISIBLE
            binding.shopAroundTinderViewItem2Content.text = "店内位置：" + item.storeLocation
            //定位点击事件
            binding.shopAroundTinderViewItem2Location.setOnClickListener {

                ARouter
                    .getInstance()
                    .build(Router.ActivityScope.indoorMapShowActivity)
                    .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                    .withString(CommonConstant.BundleKey.SPU_CODE, item.spuCode)
                    .withBoolean(CommonConstant.BundleKey.COME_FROM_INFO, true)
                    .navigation()
            }
        } else {
            binding.ivShopAroundTinderViewItem2LocationTop.visibility = View.GONE
            binding.ivShopAroundTinderViewItem2LocationBottom.visibility = View.GONE
            binding.shopAroundTinderViewItem2Location.visibility = View.GONE
        }

        //显示作者
        if (item.author.isNotBlank()) {
            binding.shopAroundTinderViewItem2Author.text = item.author
            binding.shopAroundTinderViewItem2Author.visibility = View.VISIBLE
        } else {
            binding.shopAroundTinderViewItem2Author.visibility = View.GONE
        }


        val labelType = item.label.labelType
        if (labelType == "RANK") {
            binding.shopAroundTinderViewItem2Produce.setTextColor(Color.parseColor("#D7A462"))
        } else {
            binding.shopAroundTinderViewItem2Produce.setTextColor(Color.parseColor("#E6000000"))
        }

        //排行榜逻辑 和 文字介绍都是这个字段
        if (item.label.label.isNotBlank()) {
            binding.shopAroundTinderViewItem2Produce.visibility = View.VISIBLE
            binding.shopAroundTinderViewItem2Produce.text = item.label.label
        } else {
            binding.shopAroundTinderViewItem2Produce.visibility = View.GONE
        }

        val sourceComponent = if (rcmndType == "CURATED") {
            "AI荐书—精选推荐"
        } else {
            "AI荐书—少儿推荐"
        }
        //跳转商品详情
        binding.shopAroundTinderViewItemParent.click {
            if (stationCode.isNotBlank() && item.spuCode.isNotBlank()) {
                clickTrack {
                    buildJsonObject {
                        put("Page", "逛店模式主页")
                        put("Component", "AI荐书主页—点击商品卡片")
                        put("spuCode", item.spuCode)
                        put("rcmndId", lastRcmndId)
                        put("rcmndReqId", lastRcmndReqId)
                    }
                }
                jumpShopAroundGoodsDetails(
                    spuCode = item.spuCode,
                    stationCode = stationCode,
                    from = "AI荐书",
                    sourceComponent = sourceComponent
                )
            }
        }
    }
}