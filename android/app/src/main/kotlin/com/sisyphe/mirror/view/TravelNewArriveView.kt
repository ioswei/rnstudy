package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorTravelNewArriveBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.jsonInit
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.slice
import com.stx.xhb.androidx.entity.SimpleBannerInfo
import com.stx.xhb.androidx.transformers.ScalePageTransformer
import kotlinx.serialization.encodeToString
import kotlin.math.abs

class TravelNewArriveView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    /**
     * 用于埋点统计来源页面
     */
    var sourceName: String = ""

    private val json by lazy { jsonInit() }

    private val binding = LibMirrorTravelNewArriveBinding.inflate(LayoutInflater.from(context), this)

    fun setData(storeCode: String, arrayList: MutableList<GoodsEntity>, layoutEntity: StoreShowLayoutModelEntity) {
        binding.libMirrorFragmentStoreDetailNewArriveTitle.text = layoutEntity.title
        binding.libMirrorFragmentStoreDetailNewArriveDescription.text = layoutEntity.subTitle

        val array = arrayList.slice(6)

        val parcelList = mutableListOf<StoreBookItem>()

        array.forEach {
            parcelList.add(StoreBookItem(json.encodeToString(it)))
        }

        with(binding.libMirrorFragmentStoreDetailNewArrive) {
            setBannerData(R.layout.lib_mirror_layout_travel_new_arrive_item, parcelList)
            loadImage { _, model, view, position ->
                val parcelString = (model as StoreBookItem).parcelString
                val goodList = json.decodeFromString<MutableList<GoodsEntity>>(parcelString)

                if (position == (parcelList.size - 1)) {
                    when (goodList.size) {
                        1 -> {
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_alpha).apply {
                                setData(goodList[0], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_beta).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                this.visibility = INVISIBLE
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_gamma).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                this.visibility = INVISIBLE
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_delta).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                this.visibility = INVISIBLE
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_epsilon).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                this.visibility = INVISIBLE
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_zeta).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                this.visibility = INVISIBLE
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                        }

                        2 -> {
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_alpha).apply {
                                setData(goodList[0], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_beta).apply {
                                setData(goodList[1], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_gamma).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                                this.visibility = INVISIBLE
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_delta).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                                this.visibility = INVISIBLE
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_epsilon).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                                this.visibility = INVISIBLE
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_zeta).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                                this.visibility = INVISIBLE
                            }
                        }

                        3 -> {
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_alpha).apply {
                                setData(goodList[0], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_beta).apply {
                                setData(goodList[1], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_gamma).apply {
                                setData(goodList[2], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_delta).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                                this.visibility = INVISIBLE
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_epsilon).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                                this.visibility = INVISIBLE
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_zeta).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                                this.visibility = INVISIBLE
                            }
                        }

                        4 -> {
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_alpha).apply {
                                setData(goodList[0], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_beta).apply {
                                setData(goodList[1], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_gamma).apply {
                                setData(goodList[2], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_delta).apply {
                                setData(goodList[3], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_epsilon).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                                this.visibility = INVISIBLE
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_zeta).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                                this.visibility = INVISIBLE
                            }
                        }

                        5 -> {
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_alpha).apply {
                                setData(goodList[0], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_beta).apply {
                                setData(goodList[1], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_gamma).apply {
                                setData(goodList[2], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_delta).apply {
                                setData(goodList[3], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_epsilon).apply {
                                setData(goodList[4], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_zeta).apply {
                                setData(storeCurrentCode = storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                                this.visibility = INVISIBLE
                            }
                        }

                        6 -> {
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_alpha).apply {
                                setData(goodList[0], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_beta).apply {
                                setData(goodList[1], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_gamma).apply {
                                setData(goodList[2], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_delta).apply {
                                setData(goodList[3], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_epsilon).apply {
                                setData(goodList[4], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                            view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_zeta).apply {
                                setData(goodList[5], storeCode, type = Router.ActivityScope.travelStoreHome)
                                sourceName = this@TravelNewArriveView.sourceName
                            }
                        }
                    }
                } else {
                    view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_alpha).apply {
                        setData(goodList[0], storeCode, type = Router.ActivityScope.travelStoreHome)
                        sourceName = this@TravelNewArriveView.sourceName
                    }
                    view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_beta).apply {
                        setData(goodList[1], storeCode, type = Router.ActivityScope.travelStoreHome)
                        sourceName = this@TravelNewArriveView.sourceName
                    }
                    view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_gamma).apply {
                        setData(goodList[2], storeCode, type = Router.ActivityScope.travelStoreHome)
                        sourceName = this@TravelNewArriveView.sourceName
                    }
                    view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_delta).apply {
                        setData(goodList[3], storeCode, type = Router.ActivityScope.travelStoreHome)
                        sourceName = this@TravelNewArriveView.sourceName
                    }
                    view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_epsilon).apply {
                        setData(goodList[4], storeCode, type = Router.ActivityScope.travelStoreHome)
                        sourceName = this@TravelNewArriveView.sourceName
                    }
                    view.findViewById<StoreDetailBookView>(R.id.lib_mirror_layout_store_detail_new_arrive_item_book_zeta).apply {
                        setData(goodList[5], storeCode, type = Router.ActivityScope.travelStoreHome)
                        sourceName = this@TravelNewArriveView.sourceName
                    }
                }
            }

            setCustomPageTransformer(MiniScalePageTransformer())
            setViewPagerMargin((-2f).roundPx())
        }

        binding.libMirrorFragmentStoreDetailNewArriveMore.setRepeatClickListener {
            ARouter.getInstance()
                .build(Router.ActivityScope.areaMirrorGoodsList)
                .withString(CommonConstant.BundleKey.STORE_DETAILS_AREA_NAME, layoutEntity.title)
                .withString(CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE, "A")
                .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCode)
                .navigation()
        }
    }

    class MiniScalePageTransformer : ScalePageTransformer() {

        private val MIN_SCALE = 0.95f

        override fun handleInvisiblePage(view: View?, position: Float) {
            view?.scaleX = MIN_SCALE
            view?.scaleY = MIN_SCALE
        }

        override fun handleLeftPage(view: View?, position: Float) {
            val scale = MIN_SCALE.coerceAtLeast(1 - abs(position))
            view?.scaleX = scale
            view?.scaleY = scale
        }

        override fun handleRightPage(view: View?, position: Float) {
            val scale = MIN_SCALE.coerceAtLeast(1 - abs(position))
            view?.scaleX = scale
            view?.scaleY = scale
        }
    }

    data class StoreBookItem(var parcelString: String) : SimpleBannerInfo() {
        override fun getXBannerUrl(): Any {
            return ""
        }
    }
}