package com.sisyphe.mirror.fragment

import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.MirrorStoreType
import com.sisyphe.framework.StoreTypeEnum
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dial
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
import com.sisyphe.mirror.fragment.sealed.StoreType
import com.sisyphe.mirror.view.StoreActionButtonView
import com.sisyphe.mirror.view.StoreBannerView
import com.sisyphe.mirror.view.StoreBestSellingView
import com.sisyphe.mirror.view.StoreHeavyView
import com.sisyphe.mirror.view.StoreMoreCategoryView
import com.sisyphe.mirror.view.StoreNewArriveView
import com.sisyphe.mirror.view.StoreSpecialAreaView
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.databinding.LibMirrorFragmentStoreDetailBinding
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.internal.managers.ViewComponentManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Route(path = Router.FragmentScope.storeDetailFragment, name = "镜像店店铺页")
@AndroidEntryPoint
class StoreDetailFragment : Fragment() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    @Inject
    lateinit var mirrorPropertiesViewModel: MirrorPropertiesViewModel

    private var binding: LibMirrorFragmentStoreDetailBinding? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    lateinit var storeCurrentCode: String

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_TYPE)
    lateinit var storeType: StoreInfoEntity.StationType

    @Inject
    lateinit var topActivityViewModel: TopActivityViewModel

    @Inject
    lateinit var mirrorDetailViewModel: MirrorDetailViewModel

    private var storeInfoEntity: StoreInfoEntity? = null

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var sourceFrom: String? = null

    @Autowired(name = CommonConstant.BundleKey.JUMP_MIRROR_FROM)
    @JvmField
    var jumpMirrorFrom: StoreInfoEntity.MirrorFrom = StoreInfoEntity.MirrorFrom.NORMAL

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private val storeUrl = "https://imageapp.sisyphe.cn/2021/04/02/ic_share_mirror.png"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibMirrorFragmentStoreDetailBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        ARouter.getInstance().inject(this)

        val storeType = when (storeType) {
            StoreInfoEntity.StationType.RED -> StoreType.RedLabel
            StoreInfoEntity.StationType.BLACK -> StoreType.BlackLabel
            else -> StoreType.GreenLabel
        }

        binding?.libMirrorFragmentStoreDetailStoreHeader?.setStoreType(storeType)

        if (storeCurrentCode.isNotEmpty()) {
            /* 获取门店信息 */
            mirrorDetailViewModel.getStoreInfo(storeCurrentCode).observe(viewLifecycleOwner) {
                val response = it.response
                if (null != response) {
                    binding?.libMirrorFragmentStoreDetailStoreHeader?.apply {
                        val data = response.data
                        storeInfoEntity = data
                        setData(data)
                        //镜像店参数属性设置（包含：店铺名称）
                        mirrorPropertiesViewModel.setMirrorStoreProperty(
                            mirrorStoreType = MirrorStoreType.Standard,
                            mirrorName = storeInfoEntity?.showName ?: ""
                        )
                        visibility = View.VISIBLE
                    }
                    binding?.libMirrorFragmentStoreDetailFindBook?.apply {
                        visibility = if (storeInfoEntity?.mapIsRelease == true) {
                            View.VISIBLE
                        } else {
                            View.GONE
                        }
                    }
                    binding?.libMirrorFragmentStoreDetailActionButton?.apply {
                        setStoreType(storeType, response.data)
                        setOnActionListener(object : StoreActionButtonView.OnActionListener {
                            override fun onTelephoneListener() {
                                val telephone = storeInfoEntity?.showPhone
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

                            override fun onLocationListener() {
                                val showName = storeInfoEntity?.showName ?: ""
                                val blatitude = storeInfoEntity?.blatitude.toString()
                                val blongitude = storeInfoEntity?.blongitude.toString()
                                val latitude = storeInfoEntity?.glatitude.toString()
                                val longitude = storeInfoEntity?.glongitude.toString()
                                MapUtils.showMaps2Jump(
                                    context,
                                    showName,
                                    latitude,
                                    longitude,
                                    blatitude,
                                    blongitude
                                )
                            }

                            override fun onShareListener() {
                                //分享
                                shareShow()
                            }
                        })
                    }
                } else {
                    binding?.libMirrorFragmentStoreDetailActionButton?.visibility = View.GONE
                    val errorResponse = it.errorResponse
                    if (null != errorResponse) {
                        context?.toast(errorResponse.errorMessage)
                    }
                }
            }
        } else {
            trojan.warn("request stationCode is empty!")
            binding?.libMirrorFragmentStoreDetailActionButton?.visibility = View.GONE
        }

        bannerRequest()

        /* 获取门店布局 */
        mirrorDetailViewModel.getStoreShowLayout(storeCurrentCode).observe(viewLifecycleOwner) {
            val response = it.response
            if (null != response) {
                val locationItems = response.data.locationItems
                bestSellingRequest(locationItems)
                heavyRequest(locationItems)
                newArriveRequest(locationItems)
                specialAreaRequest(locationItems)

                val categoryItems = response.data.categoryItems
                moreCategoryRequest(categoryItems)
            } else {
                val errorResponse = it.errorResponse
                if (null != errorResponse) {
                    context?.toast(errorResponse.errorMessage)
                }
            }
        }

        binding?.libMirrorFragmentStoreDetailActionBar?.apply {
            setStateBarVisible(View.VISIBLE)
            isOnlyShow(true)
            setHintStr("搜索店内商品")
            setRightIcon(true)
            setThemeStyle(SearchTitleXView.IconColor.White)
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
            when (storeType) {
                StoreType.RedLabel -> {
                    setBackgroundColor(Color.parseColor("#710C00"))
                }

                StoreType.GreenLabel -> {
                    setBackgroundColor(Color.parseColor("#055621"))
                }

                StoreType.BlackLabel -> {
                    setBackgroundColor(Color.parseColor("#1E1E1E"))
                }
            }
        }

        binding?.libMirrorFragmentStoreDetailFindBook?.setRepeatClickListener {
            if (true == storeInfoEntity?.stationCode?.isNotEmpty()) {
                ARouter.getInstance().build(Router.ActivityScope.indoorMapSearchActivity)
                    .withString(CommonConstant.BundleKey.STATION_CODE, storeInfoEntity?.stationCode)
                    .withString(CommonConstant.BundleKey.STATION_NAME, storeInfoEntity?.showName)
                    .withBoolean(CommonConstant.BundleKey.CAN_SWITCH_STORE, true)
                    .navigation()
            }
        }
        requestHatsuneAd()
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
            BitmapFactory.decodeResource(resources, R.drawable.lib_share_mirror_thumb_icon)
        //处理分享链接
        var linkUrl = storeInfoEntity?.shareUrl
        val code = storeInfoEntity?.stationType
        if (code != null) {
            linkUrl = "$linkUrl&stationType=$code"
        }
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
        val mirror: ShareEnum.PosterType = ShareEnum.PosterType.MIRROR

        val mirrorType = when (storeType) {
            StoreInfoEntity.StationType.RED -> StoreTypeEnum.SourceType.Red
            StoreInfoEntity.StationType.BLACK -> StoreTypeEnum.SourceType.Black
            else -> StoreTypeEnum.SourceType.Green
        }
        val normalObject = ShareObject.NormalObject(
            storeInfoEntity?.showName,
            storeInfoEntity?.cityAddressName + storeInfoEntity?.areaAddressName + storeInfoEntity?.addressDetail,
            null,
            null,
            null,
            null,
            mirror,
            mirrorType = mirrorType
        )

        val mirrorObject = ShareObject.MirrorObject(
            stationType = storeType,
            stationCode = storeInfoEntity?.stationCode ?: "",
            showName = storeInfoEntity?.showName ?: "",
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

    /**
     * 获取更多分类
     */
    private fun moreCategoryRequest(locationItems: List<StoreShowLayoutModelEntity>) {
        val mContext = context
        if (null != mContext) {
            val storeMoreCategoryView = StoreMoreCategoryView(mContext).apply {
                renderSkeleton(locationItems)
            }
            binding?.libMirrorFragmentStoreDetailCategoryMoreContainer?.apply {
                removeAllViews()
                addView(storeMoreCategoryView)
            }
            if (storeCurrentCode.isNotEmpty()) {
                locationItems.forEach { storeShowLayoutModelEntity ->
                    val refCode = storeShowLayoutModelEntity.refCode
                    mirrorDetailViewModel.doStoreProducts(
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
                                storeMoreCategoryView.setData(refCode, response.data.records)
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
            val specialAreaView = StoreSpecialAreaView(mContext).apply {
                renderSkeleton(locationItems)
            }
            binding?.libMirrorFragmentStoreDetailSpecialAreaContainer?.apply {
                removeAllViews()
                addView(specialAreaView)
                visibility = View.GONE
            }

            val childStoreShowLayoutModelEntity = locationItems.find { "A1" == it.refCode }
            if (null != childStoreShowLayoutModelEntity && storeCurrentCode.isNotEmpty()) {
                mirrorDetailViewModel.doStoreProducts(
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
                            binding?.libMirrorFragmentStoreDetailSpecialAreaContainer?.visibility =
                                View.VISIBLE
                        } else {
                            if (isEmpty) {
                                binding?.libMirrorFragmentStoreDetailSpecialAreaContainer?.visibility =
                                    View.GONE
                            } else {
                                binding?.libMirrorFragmentStoreDetailSpecialAreaContainer?.visibility =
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
                mirrorDetailViewModel.doStoreProducts(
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
                            binding?.libMirrorFragmentStoreDetailSpecialAreaContainer?.visibility =
                                View.VISIBLE
                        } else {
                            if (isEmpty) {
                                binding?.libMirrorFragmentStoreDetailSpecialAreaContainer?.visibility =
                                    View.GONE
                            } else {
                                binding?.libMirrorFragmentStoreDetailSpecialAreaContainer?.visibility =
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
                        binding?.libMirrorFragmentStoreDetailNewArriveContainer?.apply {
                            removeAllViews()
                            addView(StoreNewArriveView(context).apply {
                                setData(storeCurrentCode, goodsList, storeShowLayoutModeEntity)
                                sourceName = "镜像店常规店店铺页"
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
                        binding?.libMirrorFragmentStoreDetailBannerContainer?.apply {
                            removeAllViews()
                            addView(StoreBannerView(context).apply {
                                setData(arrayList)
                            })

                            visibility = View.VISIBLE
                        }
                    } else {
                        binding?.libMirrorFragmentStoreDetailBannerContainer?.visibility = View.GONE
                    }
                } else {
                    val error = it.errorResponse
                    if (null != error) {
                        context?.toast(error.errorMessage)
                    }

                    binding?.libMirrorFragmentStoreDetailBannerContainer?.visibility = View.GONE
                }
            }
    }


    /**
     * 请求初音未来广告位
     */
    private fun requestHatsuneAd() {
        mirrorDetailViewModel.getHatsuneBannerList(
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

                        lifecycleScope.launch {
                            //此处加延迟的原因是担心页面没渲染完全，影响滚动，可取消
                            delay(300)
                            withContext(Dispatchers.Main) {
                                scrollToPosition()
                            }
                        }
                    }
                } else {
                    binding?.libMirrorFragmentStoreDetailHatsuneAdFrameLayout?.visibility = View.GONE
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
            mirrorDetailViewModel.doStoreProducts(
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
                        binding?.libMirrorFragmentStoreDetailHeavyContainer?.apply {
                            removeAllViews()
                            addView(StoreHeavyView(context).apply {
                                setData(storeCurrentCode, goodsList)
                                sourceName = "镜像店常规店店铺页"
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
                        binding?.libMirrorFragmentStoreDetailBestSellingHolder?.apply {
                            removeAllViews()
                            addView(StoreBestSellingView(context).apply {
                                setData(
                                    storeCurrentCode,
                                    goodsList,
                                    Router.ActivityScope.mirrorStoreHome,
                                    storeShowLayoutModelEntity
                                )
                                sourceName = "镜像店常规店店铺页"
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
     * 获取购物车数量
     *
     * @param isShowAnimal 是否开始数量变化动画
     */
    private fun getCartNum(isShowAnimal: Boolean? = false) {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        // 判断是否登录
        if (token.isNotEmpty()) {
            shoppingCartViewModel.getShoppingCartNumber().observe(this.viewLifecycleOwner) {
                it?.response?.let { response ->
                    binding?.libMirrorFragmentStoreDetailActionBar?.setRightNum(
                        response.data,
                        isShowAnimal
                    )
                } ?: it.errorResponse?.let {
                    binding?.libMirrorFragmentStoreDetailActionBar?.setRightNum(0)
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
            binding?.libMirrorFragmentStoreDetailNestedScrollView?.smoothScrollTo(0, offset)
        }
    }


    override fun onResume() {
        super.onResume()
        if (sourceFrom == Router.ActivityScope.mirrorStoreHome) {
            getCartNum()
        }
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

}