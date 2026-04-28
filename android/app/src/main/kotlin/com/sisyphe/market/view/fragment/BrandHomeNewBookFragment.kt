package com.sisyphe.market.view.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.MarketViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.pojo.request.BrandHomeCommonCategoryListRequest
import com.sisyphe.market.util.ColorUtils
import com.sisyphe.mobile.databinding.LibMarketViewBrandHomeNewBookFragmentBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * 榜单（列表）首页-新书畅销榜
 */
@Route(path = Router.FragmentScope.brandNewBookFragment, name = "新书畅销榜")
@AndroidEntryPoint
class BrandHomeNewBookFragment : Fragment() {

    private val marketViewModel: MarketViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CODE)
    @JvmField
    var categoryCode: String = ""

    private var binding: LibMarketViewBrandHomeNewBookFragmentBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMarketViewBrandHomeNewBookFragmentBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        ARouter.getInstance().inject(this)

        binding?.root?.setRepeatClickListener {
            jumpBrandDetail(categoryCode)
        }

        requestNewBookList(categoryCode)
    }

    private fun dealBindData(productBeans: List<GoodsEntity>) {
        productBeans.forEachIndexed { index, goodsEntity ->
            when (index) {
                0 -> {
                    dealBackground(goodsEntity.appImgUrl)

                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowCenterImage?.loadSrcImage(
                        url = goodsEntity.appImgUrl,
                        onResourceReady = { view, bitmap ->
                            val width = bitmap.width
                            val height = bitmap.height
                            if (width >= height) {
                                view.scaleType = ImageView.ScaleType.FIT_CENTER
                            } else {
                                view.scaleType = ImageView.ScaleType.CENTER_CROP
                            }
                            view.setImageBitmap(bitmap)
                        },
                        onLoadCleared = { view ->
                            view.setImageResource(com.sisyphe.mobile.R.mipmap.lib_framework_pld_book_corner)
                            view.scaleType = ImageView.ScaleType.FIT_XY
                        }
                    )

                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowCenter?.visibility = View.VISIBLE
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowCenterMark?.visibility = View.VISIBLE
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowCenterTitle?.visibility = View.VISIBLE
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowCenterTitle?.text = goodsEntity.appShowName
                }

                1 -> {
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowLeftImage?.loadSrcImage(
                        url = goodsEntity.appImgUrl,
                        onResourceReady = { view, bitmap ->
                            val width = bitmap.width
                            val height = bitmap.height
                            if (width >= height) {
                                view.scaleType = ImageView.ScaleType.FIT_CENTER
                            } else {
                                view.scaleType = ImageView.ScaleType.CENTER_CROP
                            }
                            view.setImageBitmap(bitmap)
                        },
                        onLoadCleared = { view ->
                            view.setImageResource(com.sisyphe.mobile.R.mipmap.lib_framework_pld_book_corner)
                            view.scaleType = ImageView.ScaleType.FIT_XY
                        }
                    )

                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowLeft?.visibility = View.VISIBLE
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowLeftMark?.visibility = View.VISIBLE
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowLeftTitle?.visibility = View.VISIBLE
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowLeftTitle?.text = goodsEntity.appShowName
                }

                2 -> {
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowRightImage?.loadSrcImage(
                        url = goodsEntity.appImgUrl,
                        onResourceReady = { view, bitmap ->
                            val width = bitmap.width
                            val height = bitmap.height
                            if (width >= height) {
                                view.scaleType = ImageView.ScaleType.FIT_CENTER
                            } else {
                                view.scaleType = ImageView.ScaleType.CENTER_CROP
                            }
                            view.setImageBitmap(bitmap)
                        },
                        onLoadCleared = { view ->
                            view.setImageResource(com.sisyphe.mobile.R.mipmap.lib_framework_pld_book_corner)
                            view.scaleType = ImageView.ScaleType.FIT_XY
                        }
                    )

                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowRight?.visibility = View.VISIBLE
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowRightMark?.visibility = View.VISIBLE
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowRightTitle?.visibility = View.VISIBLE
                    binding?.libMarketViewBrandHomeNewBookFragmentCoverShadowRightTitle?.text = goodsEntity.appShowName
                }
            }
        }
    }

    private fun requestNewBookList(categoryCode: String?) {
        marketViewModel.doBrandHomeNewBookCategoryList(
            BrandHomeCommonCategoryListRequest(
                if (categoryCode == "") {
                    null
                } else {
                    categoryCode
                }
            )
        ).observe(viewLifecycleOwner) {
            // 请求新书畅销榜数据
            dealBindData(it.response?.data ?: arrayListOf())
        }
    }

    private fun jumpBrandDetail(categoryCode: String) {
        ARouter.getInstance()
            .build(Router.ActivityScope.newBookBrandDetailActivity)
            .withString(CommonConstant.BundleKey.CATEGORY_CODE, categoryCode.ifEmpty { "NEW" })
            .navigation()
    }

    private fun dealBackground(coverUrl: String) {
        lifecycleScope.launch(Dispatchers.IO) {
            //通过封面吸取主题色（用于内容背景和背景框）
            val drawableRid =
                ColorUtils.getNewBookCoverImageColor(url = coverUrl)
            withContext(Dispatchers.Main) {
                binding?.libMarketViewBrandHomeNewBookFragmentRectangle?.apply {
                    setBackgroundResource(drawableRid)
                }
            }
        }
    }

    override fun onDestroyView() {
        binding = null
        super.onDestroyView()
    }
}