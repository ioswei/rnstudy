package com.sisyphe.market.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlurEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.mixin.ViewModelAccessor
import com.gaea.mixin.ViewModelInjector
import com.lego.basic.LegoImage
import com.lego.basic.LegoText
import com.lego.design.Lego
import com.lego.design.lego_design_color_line_white
import com.lego.design.lego_design_color_text_icon_white_1
import com.lego.design.lego_design_label_01_400
import com.lego.design.lego_design_label_04_400
import com.lego.design.lego_design_spacing_l
import com.lego.design.lego_design_spacing_m
import com.lego.design.lego_design_spacing_xxs
import com.lego.design.lego_design_spacing_xxxs
import com.sisyphe.gaea.pojo.request.BrandDetailFilterType
import com.sisyphe.gaea.pojo.request.BrandHomeCommonCategoryListRequest
import com.sisyphe.gaea.pojo.response.BrandHomeCommonCategoryConfigResponse.BrandHomeCommonCategoryConfigEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketViewBrandHomeCategoryBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

/**
 * 榜单（列表）首页-分类畅销榜
 *
 * 分类畅销榜顺序由后台配置
 */
@AndroidEntryPoint
class BrandHomeCategoryView @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : ConstraintLayout(context, attrs), ViewModelAccessor by ViewModelInjector(context) {

    private val binding = LibMarketViewBrandHomeCategoryBinding.inflate(LayoutInflater.from(context), this, true)

    /**
     * 请求分类畅销榜配置（分类）
     */
    fun requestConfig(brandHomeCategoryViewModel: BrandHomeCategoryViewModel) {
        marketViewmodel.getBrandHomeCategoryConfig().observe(activity) {
            val configBeans = it.response?.data ?: arrayListOf()
            if (configBeans.isNotEmpty()) {
                initCategoryView(brandHomeCategoryViewModel, configBeans)

                configBeans.forEach { categoryEntity ->
                    requestCategoryList(brandHomeCategoryViewModel, categoryEntity)
                }
            } else {
                this.visibility = View.GONE
            }
        }
    }

    private fun initCategoryView(brandHomeCategoryViewModel: BrandHomeCategoryViewModel, categoryList: List<BrandHomeCommonCategoryConfigEntity>) {
        binding.brandHomeCategoryComposeView.apply {
            setContent {
                val categoryEntityList = remember { brandHomeCategoryViewModel.categoryList }

                if (categoryEntityList.isNotEmpty()) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(color = Color.White)
                            .padding(vertical = lego_design_spacing_l)
                    ) {
                        val categoryGroupList = categoryEntityList.chunked(2)
                        categoryGroupList.forEachIndexed { index, categoryGroupEntityList ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_m),
                                modifier = Modifier
                                    .padding(horizontal = lego_design_spacing_m)
                            ) {
                                categoryGroupEntityList.forEach { categoryEntity ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(166f / 154f)
                                            .clickable {
                                                if (categoryEntity.isBr) {
                                                    ARouter
                                                        .getInstance()
                                                        .build(Router.ActivityScope.culturalMuseumBrandDetailActivity)
                                                        .withSerializable(CommonConstant.BundleKey.CATEGORY_CURRENT_FILTER, BrandDetailFilterType.DAY)
                                                        .navigation()
                                                } else {
                                                    ARouter
                                                        .getInstance()
                                                        .build(Router.ActivityScope.categoryBrandDetailActivity)
                                                        .withString(CommonConstant.BundleKey.CATEGORY_CODE, categoryEntity.categoryCode)
                                                        .navigation()
                                                }
                                            }
                                    ) {
                                        if (categoryEntity.goodsEntityList.isNotEmpty()) {
                                            LegoImage(
                                                model = categoryEntity.goodsEntityList[0].appImgUrl,
                                                error = painterResource(R.mipmap.lib_framework_pld_book_corner),
                                                placeholder = painterResource(R.mipmap.lib_framework_pld_book_corner),
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .matchParentSize()
                                                    .graphicsLayer {
                                                        renderEffect = BlurEffect(
                                                            radiusX = 15f,
                                                            radiusY = 15f,
                                                            edgeTreatment = TileMode.Decal
                                                        )
                                                    }
                                            )
                                        }

                                        Column(
                                            verticalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(color = Color.Black.copy(alpha = .45f), shape = RoundedCornerShape(2.dp))
                                                .padding(horizontal = lego_design_spacing_m, vertical = lego_design_spacing_l)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                            ) {
                                                LegoText(
                                                    text = categoryEntity.categoryName,
                                                    attribute = lego_design_label_01_400,
                                                    color = lego_design_color_line_white,
                                                    maxLines = 1
                                                )

                                                Icon(
                                                    imageVector = Lego.Default.ArrowRight(),
                                                    contentDescription = null,
                                                    tint = lego_design_color_line_white
                                                )
                                            }

                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(lego_design_spacing_xxxs),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                            ) {
                                                categoryEntity.goodsEntityList.take(3).forEachIndexed { index, goodsEntity ->
                                                    Row(
                                                        horizontalArrangement = Arrangement.spacedBy(lego_design_spacing_xxs),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        modifier = Modifier.fillMaxWidth()
                                                    ) {
                                                        Image(
                                                            painter = painterResource(
                                                                id = when (index) {
                                                                    0 -> {
                                                                        R.drawable.lib_market_view_brand_home_category_item_ico1
                                                                    }

                                                                    1 -> {
                                                                        R.drawable.lib_market_view_brand_home_category_item_ico2
                                                                    }

                                                                    else -> {
                                                                        R.drawable.lib_market_view_brand_home_category_item_ico3
                                                                    }
                                                                }
                                                            ),
                                                            contentDescription = null
                                                        )
                                                        LegoText(
                                                            text = goodsEntity.appShowName,
                                                            attribute = lego_design_label_04_400,
                                                            color = lego_design_color_text_icon_white_1,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                if (index == categoryGroupList.lastIndex) {
                                    if (1 == categoryGroupEntityList.size) {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(166f / 154f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                LaunchedEffect(Unit) {
                    brandHomeCategoryViewModel.insertCategoryList(categoryList)
                }
            }
        }
    }

    /**
     * 请求分类畅销榜列表数据
     */
    private fun requestCategoryList(brandHomeCategoryViewModel: BrandHomeCategoryViewModel, categoryEntity: BrandHomeCommonCategoryConfigEntity) {
        marketViewmodel.doBrandHomeCategoryList(BrandHomeCommonCategoryListRequest(categoryEntity.categoryCode)).observe(activity) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {}
                is RemoteWrapResponse.Success -> {
                    response.response?.data?.apply {
                        if (this.isNotEmpty()) {
                            brandHomeCategoryViewModel.appendGoodsEntityList(categoryEntity.categoryCode, this)
                        } else {
                            brandHomeCategoryViewModel.removeCategoryFromList(categoryEntity.categoryCode)
                        }
                    }
                }
            }
        }
    }

}