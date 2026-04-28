package com.sisyphe.mirror.fragment

import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.MirrorDetailViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.MirrorStoreType
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dial
import com.sisyphe.framework.fragment.BaseLazyFragment
import com.sisyphe.framework.utils.MapUtils
import com.sisyphe.framework.view.SearchTitleXView
import com.sisyphe.framework.viewModel.MirrorPropertiesViewModel
import com.sisyphe.framework.viewModel.TopActivityViewModel
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.entity.StoreShowLayoutModelEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorHastuneAdRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.gaea.provider.FocusCardViewProvider
import com.sisyphe.mobile.R
import com.sisyphe.mirror.view.StoreBestSellingView
import com.sisyphe.mirror.view.StoreTravelView
import com.sisyphe.mirror.view.TravelBannerView
import com.sisyphe.mirror.view.TravelHeavyView
import com.sisyphe.mirror.view.TravelMoreCategoryView
import com.sisyphe.mirror.view.TravelNewArriveView
import com.sisyphe.mirror.view.TravelSpecialAreaView
import com.sisyphe.mobile.databinding.LibMirrorFragmentTravelIndexBinding
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.internal.managers.ViewComponentManager
import java.util.Locale
import javax.inject.Inject

@Route(path = Router.FragmentScope.TradeIndexFragment, name = "旅行店铺页")
@AndroidEntryPoint
class TravelIndexFragment : BaseLazyFragment() {

    @Inject
    lateinit var mirrorPropertiesViewModel: MirrorPropertiesViewModel

    private var binding: LibMirrorFragmentTravelIndexBinding? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    lateinit var storeCurrentCode: String

    @Inject
    lateinit var topActivityViewModel: TopActivityViewModel

    @Autowired(name = CommonConstant.BundleKey.JUMP_MIRROR_FROM)
    @JvmField
    var jumpMirrorFrom: StoreInfoEntity.MirrorFrom = StoreInfoEntity.MirrorFrom.NORMAL

    private val mirrorDetailViewModel: MirrorDetailViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private var storeInfoEntity: StoreInfoEntity? = null

    private val storeUrl = "https://imageapp.sisyphe.cn/travel-store/ic_travel_store.png"

    override fun initPrepare() {
        ARouter.getInstance().inject(this)
    }

    override fun onInvisible() {}

    override fun onVisible() {}

    override fun loadView(view: View, savedInstanceState: Bundle?) {}

    override fun initView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibMirrorFragmentTravelIndexBinding.inflate(inflater, container, false)

        binding?.libMirrorFragmentTravelStoreTitle?.apply {
            setStateBarVisible(View.VISIBLE)
            setThemeStyle(styleType = SearchTitleXView.IconColor.White1)
            isOnlyShow(true)
            setHintStr("搜索店内商品")
            setRightIcon(true)
            setClickBlock { clickType, _ ->
                when (clickType) {
                    SearchTitleXView.CLICK_BACK -> {
                        activity?.finish()
                    }

                    SearchTitleXView.CLICK_CONTENT -> {
                        ARouter.getInstance()
                            .build(Router.ActivityScope.mirrorSearchGoods)
                            .withString(
                                CommonConstant.BundleKey.STORE_CURRENT_CODE,
                                storeCurrentCode
                            )
                            .navigation()
                    }

                    SearchTitleXView.CLICK_RIGHT -> {
                        ARouter.getInstance().build(Router.ActivityScope.shoppingCart)
                            .navigation()
                    }
                }
            }
        }
        binding?.libMirrorFragmentShanghaiIndexStoreFindBook?.setRepeatClickListener {
            if (true == storeInfoEntity?.stationCode?.isNotEmpty()) {
                ARouter.getInstance().build(Router.ActivityScope.indoorMapSearchActivity)
                    .withString(CommonConstant.BundleKey.STATION_CODE, storeInfoEntity?.stationCode)
                    .withString(CommonConstant.BundleKey.STATION_NAME, storeInfoEntity?.showName)
                    .navigation()
            }
        }
        return binding?.root
    }

    override fun onResume() {
        super.onResume()
        getCartNum()
    }

    private fun getCartNum(isShowAnimal: Boolean? = false) {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        // 判断是否登录
        if (token.isNotEmpty()) {
            shoppingCartViewModel.getShoppingCartNumber().observe(this) {
                it?.response?.let { response ->
                    binding?.libMirrorFragmentTravelStoreTitle?.setRightNum(
                        response.data,
                        isShowAnimal
                    )
                } ?: it.errorResponse?.let {
                    binding?.libMirrorFragmentTravelStoreTitle?.setRightNum(0)
                }
            }
        }
    }

    override fun initData() {
        /* 获取门店信息 */
        if (storeCurrentCode.isNotEmpty()) {
            mirrorDetailViewModel.getStoreInfo(storeCurrentCode).observe(viewLifecycleOwner) {
                val response = it.response
                if (null != response) {
                    val data = response.data
                    storeInfoEntity = data
                    //镜像店参数属性设置（包含：店铺名称）
                    mirrorPropertiesViewModel.setMirrorStoreProperty(
                        mirrorStoreType = MirrorStoreType.Travel,
                        mirrorName = storeInfoEntity?.showName ?: ""
                    )
                    setHeader()
                } else {
                    val errorResponse = it.errorResponse
                    if (null != errorResponse) {
                        context?.toast(errorResponse.errorMessage)
                    }
                }
            }
        }

        /* 获取门店布局 */
        mirrorDetailViewModel.getStoreShowLayout(storeCurrentCode).observe(viewLifecycleOwner) {
            val response = it.response
            if (null != response) {
                val locationItems = response.data.locationItems
                bestSellingRequest(locationItems)
                travelRequest()
                heavyRequest(locationItems)
                newArriveRequest(locationItems)
                specialAreaRequest(locationItems)

                val categoryItems = response.data.categoryItems
                moreCategoryRequest(categoryItems)
                bannerRequest()
            } else {
                val errorResponse = it.errorResponse
                if (null != errorResponse) {
                    context?.toast(errorResponse.errorMessage)
                }
            }
        }

        binding?.libMirrorFragmentIndexLocation?.setRepeatClickListener {
            val showName = storeInfoEntity?.showName ?: ""
            val blatitude = storeInfoEntity?.blatitude.toString()
            val blongitude = storeInfoEntity?.blongitude.toString()
            val latitude = storeInfoEntity?.glatitude.toString()
            val longitude = storeInfoEntity?.glongitude.toString()
            context?.let {
                MapUtils.showMaps2Jump(
                    it,
                    showName,
                    latitude,
                    longitude,
                    blatitude,
                    blongitude
                )
            }
        }
        binding?.libMirrorFragmentIndexShare?.setRepeatClickListener {
            shareShow()
        }
        requestHatsuneAd()
    }

    /**
     * 请求初音未来广告位
     */
    private fun requestHatsuneAd() {
        mirrorDetailViewModel.findStoreBannerList(
            MirrorHastuneAdRequest(
                stationCode = storeCurrentCode
            )
        ).observe(viewLifecycleOwner) {
            val response = it.response
            if (null != response) {
                val dataList = response.data
                if (dataList.isNotEmpty()) {
                    binding?.libMirrorFragmentStoreDetailHatsuneAdFrameLayout?.visibility = View.VISIBLE
                    binding?.libMirrorFragmentStoreDetailHatsuneAdFrameLayout?.apply {
                        setData(dataList)
                        if (jumpMirrorFrom != StoreInfoEntity.MirrorFrom.MIRRORAD) {
                            return@observe
                        }

                        Handler(Looper.getMainLooper()).postDelayed({ scrollToPosition() }, 500)
                    }
                } else {
                    binding?.libMirrorFragmentStoreDetailHatsuneAdFrameLayout?.visibility = View.GONE
                }
            }
        }
    }

    /**
     * 滑动到广告页
     * 66px是搜索栏的固定高度
     */
    private fun scrollToPosition() {
        binding?.libMirrorFragmentStoreDetailHatsuneAdFrameLayout?.let {
            val height = it.height
            if (height <= 0) {
                return
            }
            // 获取目标 View 在 NestedScrollView 中的位置
            val location = IntArray(2)
            it.getLocationInWindow(location)
            val metrics = resources.displayMetrics
            val halfScreenHeight = metrics.heightPixels / 2 - 66.roundPx()
            val viewToScreenTopSpace = location[1]
            val value = if (halfScreenHeight > viewToScreenTopSpace) {
                0
            } else {
                viewToScreenTopSpace - halfScreenHeight
            }
            val offset = value - 66.roundPx() + height / 2
            binding?.libMirrorFragmentTravelIndexScrollView?.smoothScrollTo(0, offset)
        }
    }

    private fun setHeader() {
        val telephone = storeInfoEntity?.showPhone
        if (true == telephone?.isNotEmpty()) {
            binding?.libMirrorFragmentIndexTelephone?.visibility = View.VISIBLE
        } else {
            binding?.libMirrorFragmentIndexTelephone?.visibility = View.GONE
        }

        binding?.libMirrorFragmentIndexTelephone?.setRepeatClickListener {
            if (true == telephone?.isNotEmpty()) {
                val mContext = context
                if (mContext is ViewComponentManager.FragmentContextWrapper) {
                    (mContext.baseContext as AppCompatActivity).dial(
                        phoneNumber = telephone,
                        isApplyPermission = true
                    )
                } else {
                    (context as AppCompatActivity).dial(
                        phoneNumber = telephone,
                        isApplyPermission = true
                    )
                }
            }
        }

        binding?.libMirrorFragmentShanghaiIndexStoreName?.apply {
            val storeName = storeInfoEntity?.showName
            text = String.format(Locale.CHINA, "%s", storeName)
            setTextSize(TypedValue.COMPLEX_UNIT_DIP, 18f)
        }

        val age = storeInfoEntity?.stationLvText
        if ("" == age) {
            binding?.libMirrorFragmentShanghaiIndexStoreAge?.visibility = View.GONE
        } else {
            binding?.libMirrorFragmentShanghaiIndexStoreAge?.apply {
                visibility = View.VISIBLE
                text = String.format(Locale.CHINA, "%s", age)
            }
        }

        val type = storeInfoEntity?.stationTypeText
        if ("" == type) {
            binding?.libMirrorFragmentShanghaiIndexStoreGender?.visibility = View.GONE
        } else {
            binding?.libMirrorFragmentShanghaiIndexStoreGender?.apply {
                visibility = View.VISIBLE
                text = String.format(Locale.CHINA, "%s", storeInfoEntity?.stationTypeText)
            }
        }

        binding?.libMirrorFragmentShanghaiIndexStoreAddress?.setGravityX(0)
        binding?.libMirrorFragmentShanghaiIndexStoreAddress?.text = String.format(
            Locale.CHINA,
            "%s%s%s",
            storeInfoEntity?.cityAddressName,
            storeInfoEntity?.areaAddressName,
            storeInfoEntity?.addressDetail
        )
    }

    /**
     * 获取更多分类
     */
    private fun moreCategoryRequest(locationItems: List<StoreShowLayoutModelEntity>) {
        val mContext = context
        if (null != mContext) {
            val travelMoreCategoryView = TravelMoreCategoryView(mContext).apply {
                renderSkeleton(locationItems)
            }
            binding?.libMirrorFragmentShanghaiIndexCategoryMoreContainer?.apply {
                removeAllViews()
                addView(travelMoreCategoryView)
            }

            if (storeCurrentCode.isNotEmpty()) {
                locationItems.forEach { storeShowLayoutModelEntity ->
                    val refCode = storeShowLayoutModelEntity.refCode
                    mirrorDetailViewModel.postStoreProducts(
                        MirrorProductRequest(
                            stationCode = storeCurrentCode,
                            type = 2,
                            frontCategoryCode = refCode,
                            pageSize = 2
                        )
                    )
                        .observe(viewLifecycleOwner) {
                            val response = it.response
                            if (null != response) {
                                travelMoreCategoryView.setData(refCode, response.data.records)
                            } else {
                                val errorResponse = it.errorResponse
                                if (null != errorResponse) {
                                    context?.toast(errorResponse.errorMessage)
                                }
                            }
                        }
                }
            }
        }
    }

    /**
     * 特色专区
     */
    private fun specialAreaRequest(locationItems: List<StoreShowLayoutModelEntity>) {
        val mContext = context
        var isEmpty = true
        if (null != mContext) {
            val specialAreaView = TravelSpecialAreaView(mContext).apply {
                renderSkeleton(locationItems, Router.ActivityScope.travelStoreHome)
            }
            binding?.libMirrorFragmentShanghaiIndexSpecialAreaContainer?.apply {
                removeAllViews()
                addView(specialAreaView)
                visibility = View.GONE
            }

            val childStoreShowLayoutModelEntity = locationItems.find { "A1" == it.refCode }
            if (null != childStoreShowLayoutModelEntity && storeCurrentCode.isNotEmpty()) {
                mirrorDetailViewModel.postStoreProducts(
                    MirrorProductRequest(
                        stationCode = storeCurrentCode,
                        type = childStoreShowLayoutModelEntity.type,
                        frontCategoryCode = childStoreShowLayoutModelEntity.refCode,
                        pageSize = 3
                    )
                ).observe(viewLifecycleOwner) {
                    val response = it.response
                    if (null != response) {
                        val goodsList = response.data.records
                        specialAreaView.setChildData(storeCurrentCode, goodsList)
                        if (goodsList.isNotEmpty()) {
                            isEmpty = false
                            binding?.libMirrorFragmentShanghaiIndexSpecialAreaContainer?.visibility =
                                View.VISIBLE
                        } else {
                            if (isEmpty) {
                                binding?.libMirrorFragmentShanghaiIndexSpecialAreaContainer?.visibility =
                                    View.GONE
                            } else {
                                binding?.libMirrorFragmentShanghaiIndexSpecialAreaContainer?.visibility =
                                    View.VISIBLE
                            }
                        }
                    } else {
                        val errorResponse = it.errorResponse
                        if (null != errorResponse) {
                            context?.toast(errorResponse.errorMessage)
                        }
                    }
                }
            }

            val storeShowLayoutModelEntity = locationItems.find { "BR" == it.refCode }
            if (null != storeShowLayoutModelEntity && storeCurrentCode.isNotEmpty()) {
                mirrorDetailViewModel.postStoreProducts(
                    MirrorProductRequest(
                        stationCode = storeCurrentCode,
                        type = storeShowLayoutModelEntity.type,
                        frontCategoryCode = storeShowLayoutModelEntity.refCode,
                        pageSize = 3
                    )
                ).observe(viewLifecycleOwner) {
                    val response = it.response
                    if (null != response) {
                        val goodsList = response.data.records
                        specialAreaView.setStationeryData(storeCurrentCode, goodsList)
                        if (goodsList.isNotEmpty()) {
                            isEmpty = false
                            binding?.libMirrorFragmentShanghaiIndexSpecialAreaContainer?.visibility =
                                View.VISIBLE
                        } else {
                            if (isEmpty) {
                                binding?.libMirrorFragmentShanghaiIndexSpecialAreaContainer?.visibility =
                                    View.GONE
                            } else {
                                binding?.libMirrorFragmentShanghaiIndexSpecialAreaContainer?.visibility =
                                    View.VISIBLE
                            }
                        }
                    } else {
                        val errorResponse = it.errorResponse
                        if (null != errorResponse) {
                            context?.toast(errorResponse.errorMessage)
                        }
                    }
                }
            }
        }
    }

    /**
     * 获取新书上架
     */
    private fun newArriveRequest(locationItems: List<StoreShowLayoutModelEntity>) {
        val storeShowLayoutModeEntity = locationItems.find { "A" == it.refCode }
        if (null != storeShowLayoutModeEntity) {
            mirrorDetailViewModel.getNewArriveList(storeCurrentCode).observe(viewLifecycleOwner) {
                val response = it.response
                if (null != response) {
                    val goodsList = response.data
                    if (goodsList.isNotEmpty()) {
                        binding?.libMirrorFragmentShanghaiIndexNewArriveContainer?.apply {
                            removeAllViews()
                            addView(TravelNewArriveView(context).apply {
                                setData(storeCurrentCode, goodsList, storeShowLayoutModeEntity)
                                sourceName = "镜像店旅行店店铺页"
                            })
                        }
                    }
                } else {
                    val errorResponse = it.errorResponse
                    if (null != errorResponse) {
                        context?.toast(errorResponse.errorMessage)
                    }
                }
            }
        }
    }

    /**
     * banner
     */
    private fun bannerRequest() {
        topActivityViewModel.getBannerList(FocusCardViewProvider.BannerType.MIRROR_NORMAL_CONCEPT)
            .observe(viewLifecycleOwner) {
                val response = it.response
                if (null != it.response) {
                    val arrayList = response?.data
                    if (null != arrayList && arrayList.isNotEmpty()) {
                        binding?.libMirrorFragmentShanghaiIndexBannerContainer?.apply {
                            removeAllViews()
                            addView(TravelBannerView(context).apply {
                                setData(arrayList)
                            })

                            visibility = View.VISIBLE
                        }
                    } else {
                        binding?.libMirrorFragmentShanghaiIndexBannerContainer?.visibility =
                            View.GONE
                    }
                } else {
                    val error = it.errorResponse
                    if (null != error) {
                        context?.toast(error.errorMessage)
                    }

                    binding?.libMirrorFragmentShanghaiIndexBannerContainer?.visibility = View.GONE
                }
            }
    }

    /**
     * 获取旅行专题
     */
    private fun travelRequest() {
        val requestEntity = MirrorProductRequest(
            orderField = arrayListOf(SortEntity.DISPLAY_VALUE.desc, SortEntity.SOLD_OUT.desc),
            orderDirection = SortDirection.ASC.desc,
            pageNum = 1,
            pageSize = 3,
            stationCode = storeCurrentCode,
        )
        mirrorDetailViewModel.getTravelList(requestEntity).observe(viewLifecycleOwner) {
            val response = it.response
            if (response != null) {
                val travelList = response.data
                if (travelList.isNotEmpty()) {
                    binding?.libMirrorFragmentShanghaiIndexTravelHolder?.apply {
                        removeAllViews()
                        addView(StoreTravelView(context).apply {
                            setData(storeCurrentCode, travelList)
                        })
                    }
                } else {
                    val errorResponse = it.errorResponse
                    if (null != errorResponse) {
                        context?.toast(errorResponse.errorMessage)
                    }
                }
            }
        }
    }

    /**
     * 获取重磅单品
     */
    private fun heavyRequest(locationItems: List<StoreShowLayoutModelEntity>) {
        val storeShowLayoutModelEntity = locationItems.find { "X1" == it.refCode }
        if (null != storeShowLayoutModelEntity && storeCurrentCode.isNotEmpty()) {
            mirrorDetailViewModel.postStoreProducts(
                MirrorProductRequest(
                    stationCode = storeCurrentCode,
                    type = 1,
                    currentZoneDetail = "X1"
                )
            ).observe(viewLifecycleOwner) {
                val response = it.response
                if (null != response) {
                    val goodsList = response.data.records
                    if (goodsList.isNotEmpty()) {
                        binding?.libMirrorFragmentShanghaiIndexHeavyContainer?.apply {
                            removeAllViews()
                            addView(TravelHeavyView(context).apply {
                                setData(storeCurrentCode, goodsList)
                                sourceName = "镜像店旅行店店铺页"
                            })
                        }
                    }
                } else {
                    val errorResponse = it.errorResponse
                    if (null != errorResponse) {
                        context?.toast(errorResponse.errorMessage)
                    }
                }
            }
        }
    }

    /**
     * 获取本店畅销
     */
    private fun bestSellingRequest(locationItems: List<StoreShowLayoutModelEntity>) {
        val storeShowLayoutModelEntity = locationItems.find { "B" == it.refCode }
        if (null != storeShowLayoutModelEntity) {
            mirrorDetailViewModel.getBestSellingList(storeCurrentCode).observe(viewLifecycleOwner) {
                val response = it.response
                if (null != response) {
                    val goodsList = response.data
                    if (goodsList.isNotEmpty()) {
                        binding?.libMirrorFragmentShanghaiIndexBestSellingHolder?.apply {
                            removeAllViews()
                            addView(StoreBestSellingView(context).apply {
                                setData(
                                    storeCurrentCode,
                                    goodsList,
                                    Router.ActivityScope.travelStoreHome,
                                    storeShowLayoutModelEntity
                                )
                                sourceName = "镜像店旅行店店铺页"
                            })
                        }
                    }
                } else {
                    val errorResponse = it.errorResponse
                    if (null != errorResponse) {
                        context?.toast(errorResponse.errorMessage)
                    }
                }
            }
        }
    }

    private fun shareShow() {
        val mContext = context
        if (null != mContext) {
            val activity = if (mContext is ViewComponentManager.FragmentContextWrapper) {
                mContext.baseContext as AppCompatActivity
            } else {
                mContext as AppCompatActivity
            }
            ShareNaviBarDialog(shareDataConverter(), true, activity) {
            }.open()
        }
    }

    /**
     * 分享数据转换器
     */
    private fun shareDataConverter(): ShareObject {
        val coverBitMap =
            BitmapFactory.decodeResource(resources, R.drawable.lib_share_travel_mirror_thumb_icon)
        //处理分享链接
        val linkUrl = storeInfoEntity?.shareUrl
        val linkObject = ShareObject.LinkObject(
            "西西弗 | " + storeInfoEntity?.showName,
            "西西弗 | " + storeInfoEntity?.showName,
            "分享" + storeInfoEntity?.showName,
            "我在西西弗发现一家好店，快来逛逛吧！",
            linkUrl,
            storeUrl,
            coverBitMap,
        )
        //分享海报
        val mirror: ShareEnum.PosterType = ShareEnum.PosterType.TRAVEL
        val normalObject = ShareObject.NormalObject(
            storeInfoEntity?.showName,
            storeInfoEntity?.cityAddressName + storeInfoEntity?.areaAddressName + storeInfoEntity?.addressDetail,
            null,
            null,
            null,
            null,
            mirror
        )

        val mirrorObject = ShareObject.MirrorObject(
            stationCode = storeInfoEntity?.stationCode ?: "",
            showName = storeInfoEntity?.showName ?: "",
            mirrorType = ShareObject.MirrorType.TravelMirror.type,
        )

        val personalLetterObject = ShareObject.PersonalLetterObject(
            type = ShareObject.MessageType.NormalMirror,
            mirrorObject = mirrorObject
        )

        return ShareObject(
            stype = ShareEnum.SourceType.MIRROR,
            qrUrl = storeInfoEntity?.shareUrl,
            null,
            normalObject = normalObject,
            null,
            null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject
        )
    }

}