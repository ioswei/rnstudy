package com.sisyphe.market.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadImage
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMarketFragmentProductDetailBannerImageBinding
import com.sisyphe.market.event.ShowPicEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.PaletteEnum
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getThemeColorTemplate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.greenrobot.eventbus.EventBus

@Route(path = Router.FragmentScope.productDetailBannerImageFragment, name = "商品详情Banner图片")
class ProductDetailBannerImageFragment : Fragment() {

    @Autowired(name = CommonConstant.BundleKey.MEDIA_URL)
    lateinit var mediaEntity: BannerMediaEntity

    @Autowired(name = CommonConstant.BundleKey.KEY_FRAME)
    lateinit var mediaUrl: String

    @Autowired(name = CommonConstant.BundleKey.MEDIA_INDEX)
    @JvmField
    var mediaIndex: Int = -1

    /**
     * 是否拾取背景色
     */
    @Autowired(name = CommonConstant.BundleKey.IS_GET_BACKGROUD_COLOR)
    @JvmField
    var isBackground: Boolean = false

    private var binding: LibMarketFragmentProductDetailBannerImageBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding =
            LibMarketFragmentProductDetailBannerImageBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        binding?.libMarketFragmentProductDetailBannerImageImageView?.setRepeatClickListener {
            EventBus.getDefault().post(ShowPicEvent(mediaIndex, mediaEntity))
        }

        binding?.libMarketFragmentProductDetailBannerImageImageView?.loadImage(
            url = mediaUrl,
            placeResource = R.mipmap.lib_framework_pld_banner_square,
            errorResource = R.mipmap.lib_framework_pld_banner_square,
            isCropSquareTran = true
        )

        if (isBackground) {
            binding?.libMarketFragmentProductDetailBannerImageImageView?.let {
                setCoverBackground(
                    imageView = it,
                    mediaUrl
                )
            }
        }
    }

    private fun setCoverBackground(imageView: ImageView, coverImageUrl: String) {
        coverImageUrl.getThemeColorTemplate {
            lifecycleScope.launch(Dispatchers.Main) {
                when (it) {
                    PaletteEnum.RED -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFF0E4E1")
                        )
                    }

                    PaletteEnum.YELLOW -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFF0EBE1")
                        )
                    }

                    PaletteEnum.BLUE -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFE1EBF0")
                        )
                    }

                    PaletteEnum.GREEN -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFE9F0E1")
                        )
                    }

                    PaletteEnum.PURPLE -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFE1E1F0")
                        )
                    }

                    else -> {
                        imageView.setBackgroundColor(
                            Color.parseColor("#FFF0F0F0")
                        )
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

}