package com.sisyphe.mirror.fragment

import android.annotation.SuppressLint
import android.graphics.BitmapFactory
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.NestedScrollView
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.MirrorStoreType
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.dial
import com.sisyphe.framework.fragment.BaseLazyFragment
import com.sisyphe.framework.image.loadOSSWinWillImage
import com.sisyphe.framework.utils.MapUtils
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.framework.view.SearchTitleXView
import com.sisyphe.framework.viewModel.MirrorPropertiesViewModel
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.QuestionEntity
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.entity.StoreShowLayoutEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorHastuneAdRequest
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.mobile.R
import com.sisyphe.mirror.adapter.WinWillFeatureAdapter
import com.sisyphe.mirror.event.RefreshQuestion
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.databinding.LibMirrorFragmentWinWillIndexBinding
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.internal.managers.ViewComponentManager
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.math.BigDecimal
import javax.inject.Inject

@Route(path = Router.FragmentScope.winWillIndexFragment, name = "问闻书店-首页new")
@AndroidEntryPoint
class WinWillIndexFragment : BaseLazyFragment(), View.OnClickListener {

    @Inject
    lateinit var mirrorPropertiesViewModel: MirrorPropertiesViewModel

    private var binding: LibMirrorFragmentWinWillIndexBinding? = null

    @Inject
    lateinit var viewModel: MirrorDetailViewModel

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    lateinit var stationCode: String

    @Autowired(name = CommonConstant.BundleKey.QUESTION_CODE)
    @JvmField
    var questionCode: String? = null

    private var mStoreInfo: StoreInfoEntity? = null

    @Inject
    lateinit var mAdapter: WinWillFeatureAdapter

    @Autowired(name = CommonConstant.BundleKey.JUMP_MIRROR_FROM)
    @JvmField
    var jumpMirrorFrom: StoreInfoEntity.MirrorFrom = StoreInfoEntity.MirrorFrom.NORMAL

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    private var layoutInfo: StoreShowLayoutEntity? = null

    private var question: QuestionEntity? = null

    private var requestCount = 0

    private var isLoad = false

    override fun onInvisible() {}

    override fun onVisible() {}

    override fun loadView(view: View, savedInstanceState: Bundle?) {}

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    override fun initPrepare() {
        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)
    }

    override fun initView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMirrorFragmentWinWillIndexBinding.inflate(inflater, container, false)

        binding?.topView?.loadOSSWinWillImage("winwill-top-building.png")
        binding?.libMirrorFragmentIndexBottom?.loadOSSWinWillImage("winwill-about.png")

        if (Poseidon.getBoolean(CommonConstant.SpKey.WIN_WILL_FIND_BOOK)) {
            binding?.libMirrorFindBookHintCl?.visibility = View.GONE
        }
        Poseidon.putBoolean(CommonConstant.SpKey.WIN_WILL_FIND_BOOK, true)

        binding?.libMirrorFragmentWinWillStoreTitle?.apply {
            setStateBarVisible(View.VISIBLE)
            setThemeStyle(styleType = SearchTitleXView.IconColor.WinWill)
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
                            .withInt(CommonConstant.BundleKey.SOURCE_FROM, MirrorEnum.StoreTypeEnum.WINWILL.type)
                            .withString(
                                CommonConstant.BundleKey.STORE_CURRENT_CODE,
                                stationCode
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
        binding?.libMirrorWinWillScrollView?.setOnScrollChangeListener(NestedScrollView.OnScrollChangeListener { v, scrollX, scrollY, oldScrollX, oldScrollY ->
            if (scrollY >= 200f.px()) {
                binding?.libMirrorFragmentWinWillStoreTitleBg?.alpha = 1f
            } else {
                val offset = BigDecimalUtils.div(scrollY.toString(), 200f.px().toString(), BigDecimal.ROUND_HALF_DOWN).toDouble()
                binding?.libMirrorFragmentWinWillStoreTitleBg?.alpha = offset.toFloat()
            }
        })
        return binding?.root
    }

    override fun initData() {
        if (stationCode.isNotEmpty()) {
            viewModel.getStoreInfo(stationCode).observe(this.viewLifecycleOwner) {
                // 站点门店信息
                if (it?.response?.data == null) {
                    return@observe
                }
                mStoreInfo = it.response?.data
                //镜像店参数属性设置（包含：店铺名称）
                mirrorPropertiesViewModel.setMirrorStoreProperty(
                    mirrorStoreType = MirrorStoreType.WinWill,
                    mirrorName = mStoreInfo?.showName ?: ""
                )
                bindingStoreInfo()
                setClickListener()
                val code = Poseidon.getString(CommonConstant.SpKey.MIRROR_QUESTION_CODE)
                if (code.isEmpty()) {
                    getQuestionList()
                } else {
                    getQuestionByCode(code)
                }
                requestShowLayout()
                requestHatsuneAd()
            }
        }
    }


    /**
     * 请求初音未来广告位
     */
    private fun requestHatsuneAd() {
        viewModel.getHatsuneBannerList(
            MirrorHastuneAdRequest(
                stationCode = stationCode
            )
        ).observe(viewLifecycleOwner) {
            val response = it.response
            if (null != response) {
                val dataList = response.data
                if (dataList.isNotEmpty()) {
                    binding?.libMirrorFragmentWinWillIndexHatsuneAdFrameLayout?.visibility = View.VISIBLE

                    binding?.libMirrorFragmentWinWillIndexHatsuneAdFrameLayout?.apply {
                        setData(dataList)

                        if (jumpMirrorFrom != StoreInfoEntity.MirrorFrom.MIRRORAD) {
                            return@observe
                        }

                        Handler(Looper.getMainLooper()).postDelayed({ scrollToPosition() }, 500)
                    }
                } else {
                    binding?.libMirrorFragmentWinWillIndexHatsuneAdFrameLayout?.visibility = View.GONE
                }
            }
        }
    }

    /**
     * 滑动到广告页
     * 66px是搜索栏的固定高度
     */
    private fun scrollToPosition() {
        binding?.libMirrorFragmentWinWillIndexHatsuneAdFrameLayout?.let {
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
            binding?.libMirrorWinWillScrollView?.smoothScrollTo(0, offset)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    fun onEventObserve(event: Any) {
        when (event) {
            is RefreshQuestion -> {
                setQuestion(event.question)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        question?.let {
            getCommentCount(it.id)
        }
        getCartNum()
    }

    private fun getCartNum(isShowAnimal: Boolean? = false) {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        // 判断是否登录
        if (token.isNotEmpty()) {
            shoppingCartViewModel.getShoppingCartNumber().observe(this) {
                it?.response?.let { response ->
                    binding?.libMirrorFragmentWinWillStoreTitle?.setRightNum(response.data, isShowAnimal)
                } ?: it.errorResponse?.let {
                    binding?.libMirrorFragmentWinWillStoreTitle?.setRightNum(0)
                }
            }
        }
    }

    private fun setClickListener() {
        binding?.libMirrorFragmentIndexBottom?.setRepeatClickListener(this)
        binding?.libMirrorFragmentIndexBottom1?.setRepeatClickListener(this)
        binding?.libMirrorFragmentIndexBottom2?.setRepeatClickListener(this)
        binding?.libMirrorFragmentIndexBottom3?.setRepeatClickListener(this)
        binding?.libMirrorFragmentIndexBottom4?.setRepeatClickListener(this)
        binding?.libMirrorFragmentIndexBottom5?.setRepeatClickListener(this)
        binding?.libMirrorWinWillQuestionLayer?.setRepeatClickListener(this)
        binding?.libMirrorWinWillPhoneButton?.setRepeatClickListener(this)
        binding?.libMirrorWinWillLocationButton?.setRepeatClickListener(this)
        binding?.libMirrorWinWillShareButton?.setRepeatClickListener(this)
        binding?.libMirrorHotThemeLayout?.setRepeatClickListener(this)
        binding?.libMirrorBookArtLayout?.setRepeatClickListener(this)
        binding?.libMirrorFindBookHintTry?.setRepeatClickListener(this)
        binding?.libMirrorFindBookLayout?.setRepeatClickListener(this)
        binding?.libMirrorFindBookHintClose?.setRepeatClickListener(this)
        val phoneNum = mStoreInfo?.showPhone
        if (phoneNum == null || phoneNum == "") {
            binding?.libMirrorWinWillPhoneButton?.visibility = View.GONE
            return
        }
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.lib_mirror_fragment_index_bottom -> {
                ARouter.getInstance().build(Router.ActivityScope.winWillIntroduction)
                    .withParcelable(CommonConstant.BundleKey.PARCELABLE_OBJECT, mStoreInfo)
                    .withInt(CommonConstant.BundleKey.MEDIA_INDEX, 0)
                    .navigation()
            }

            R.id.lib_mirror_fragment_index_bottom1 -> {
                ARouter.getInstance().build(Router.ActivityScope.winWillIntroduction)
                    .withParcelable(CommonConstant.BundleKey.PARCELABLE_OBJECT, mStoreInfo)
                    .withInt(CommonConstant.BundleKey.MEDIA_INDEX, 0)
                    .navigation()
            }

            R.id.lib_mirror_fragment_index_bottom2 -> {
                ARouter.getInstance().build(Router.ActivityScope.winWillIntroduction)
                    .withParcelable(CommonConstant.BundleKey.PARCELABLE_OBJECT, mStoreInfo)
                    .withInt(CommonConstant.BundleKey.MEDIA_INDEX, 1)
                    .navigation()
            }

            R.id.lib_mirror_fragment_index_bottom3 -> {
                ARouter.getInstance().build(Router.ActivityScope.winWillIntroduction)
                    .withParcelable(CommonConstant.BundleKey.PARCELABLE_OBJECT, mStoreInfo)
                    .withInt(CommonConstant.BundleKey.MEDIA_INDEX, 2)
                    .navigation()
            }

            R.id.lib_mirror_fragment_index_bottom4 -> {
                ARouter.getInstance().build(Router.ActivityScope.winWillIntroduction)
                    .withParcelable(CommonConstant.BundleKey.PARCELABLE_OBJECT, mStoreInfo)
                    .withInt(CommonConstant.BundleKey.MEDIA_INDEX, 3)
                    .navigation()
            }

            R.id.lib_mirror_fragment_index_bottom5 -> {
                ARouter.getInstance().build(Router.ActivityScope.winWillIntroduction)
                    .withParcelable(CommonConstant.BundleKey.PARCELABLE_OBJECT, mStoreInfo)
                    .withInt(CommonConstant.BundleKey.MEDIA_INDEX, 6)
                    .navigation()
            }

            R.id.lib_mirror_hot_theme_layout -> {
                dealKingJump(1)
            }

            R.id.lib_mirror_new_book_layout -> {
                dealKingJump(2)
            }

            R.id.lib_mirror_book_art_layout -> {
                dealKingJump(3)
            }

            R.id.lib_mirror_win_will_question_layer -> {
                activity?.let {
                    if (mStoreInfo == null) return@let
                    ARouter.getInstance().build(Router.ActivityScope.winWillQuestion)
                        .withString(CommonConstant.BundleKey.STATION_CODE, mStoreInfo?.stationCode)
                        .navigation()
                }
            }

            R.id.lib_mirror_win_will_phone_button -> {
                //拨打电话
                activity?.let {
                    val phoneNum = mStoreInfo?.showPhone
                    if (phoneNum == null || phoneNum == "") {
                        requireContext().toast("电话号码不存在，无法联系到门店")
                        return@let
                    }
                    val mContext = context
                    if (mContext is ViewComponentManager.FragmentContextWrapper) {
                        (mContext.baseContext as AppCompatActivity).dial(phoneNumber = phoneNum, isApplyPermission = true)
                    } else {
                        (context as AppCompatActivity).dial(phoneNumber = phoneNum, isApplyPermission = true)
                    }
                }
            }

            R.id.lib_mirror_win_will_location_button -> {
                //地图
                activity?.let {
                    val showName = mStoreInfo?.showName ?: ""
                    val blatitude = mStoreInfo?.blatitude.toString()
                    val blongitude = mStoreInfo?.blongitude.toString()
                    val latitude = mStoreInfo?.glatitude.toString()
                    val longitude = mStoreInfo?.glongitude.toString()
                    MapUtils.showMaps2Jump(it, showName, latitude, longitude, blatitude, blongitude)
                }
            }

            R.id.lib_mirror_win_will_share_button -> {
                shareShow()
            }

            R.id.lib_mirror_find_book_layout,
            R.id.lib_mirror_find_book_hint_try -> {
                /* 地图找书 */
                binding?.libMirrorFindBookHintCl?.visibility = View.GONE
                if (true == mStoreInfo?.stationCode?.isNotEmpty()) {
                    ARouter.getInstance().build(Router.ActivityScope.indoorMapSearchActivity)
                        .withString(CommonConstant.BundleKey.STATION_CODE, mStoreInfo?.stationCode)
                        .withString(CommonConstant.BundleKey.STATION_NAME, mStoreInfo?.showName)
                        .navigation()
                }
            }

            R.id.lib_mirror_find_book_hint_close -> {
                /* 关闭地图找书 */
                binding?.libMirrorFindBookHintCl?.visibility = View.GONE
            }
        }
    }

    /**
     * 获取门店页显示布局信息（GET）
     */
    private fun requestShowLayout() {
        viewModel.getStoreShowLayout(stationCode).observe(viewLifecycleOwner) {
            // 站点门店信息
            if (it?.response?.data == null) {
                return@observe
            }
            layoutInfo = it.response?.data
            bindingLayoutInfo()
        }
    }

    private fun getQuestionList() {
        viewModel.getQuestionList().observe(viewLifecycleOwner) {
            it.response?.data?.let { it1 ->
                if (it1.isNotEmpty()) {
                    setQuestion(it1[0])
                }
            }
        }
    }

    private fun getQuestionByCode(code: String) {
        viewModel.getQuestionByCode(code).observe(viewLifecycleOwner) {
            it.response?.data?.let { it1 ->
                setQuestion(it1)
            }
        }
    }

    private fun setQuestion(question: QuestionEntity) {
        this.question = question
        Poseidon.putString(CommonConstant.SpKey.MIRROR_QUESTION_CODE, question.code)
        binding?.libMirrorWinWillQuestionNumber?.setNumber(question.code.toInt())
        binding?.libMirrorCardWinWillQuestionName?.text = question.content
        getCommentCount(question.id)
    }

    @SuppressLint("SetTextI18n")
    private fun getCommentCount(refId: String) {
        viewModel.getAppMainCommentCount(4, refId).observe(viewLifecycleOwner) {
            it.response?.data?.let { it1 ->
                if (it1 > 999) {
                    binding?.libMirrorCardWinWillQuestionComment?.text = "999+"
                } else {
                    binding?.libMirrorCardWinWillQuestionComment?.text = it1.toString()
                }
            }
        }
    }

    private fun dealKingJump(index: Int) {
        layoutInfo?.kingKongItems?.get(index)?.apply {
            activity?.let {
                when (type) {
                    1 -> {
                        // 新书上架
                        ARouter.getInstance().build(Router.ActivityScope.mirrorWinWillProducts)
                            .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.ActivityScope.winWillNewBook)
                            .withString(CommonConstant.BundleKey.CATEGORY_TYPE, type.toString())
                            .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, title)
                            .withString(CommonConstant.BundleKey.MIRROR_TAG_CODE, "")
                            .withString(CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE, refCode)
                            .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                            .navigation()
                    }

                    2 -> {
                        // 不二生活
                        ARouter.getInstance().build(Router.ActivityScope.mirrorWinWillProducts)
                            .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.ActivityScope.winWillBookArt)
                            .withString(CommonConstant.BundleKey.CATEGORY_TYPE, type.toString())
                            .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, title)
                            .withString(CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_CODE, refCode)
                            .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, refCode)
                            .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, stationCode)
                            .navigation()
                    }

                    3 -> {
                        // 热门主题(请更改获取的stationCode)
                        ARouter.getInstance().build(Router.ActivityScope.winWillHotTheme)
                            .withString(CommonConstant.BundleKey.STATION_CODE, stationCode)
                            .navigation()
                    }
                }
            }
        }
    }

    private fun bindingLayoutInfo() {
        binding?.libMirrorFragmentWinWillThemeView?.setData(layoutInfo?.categoryItems, stationCode)
        layoutInfo?.kingKongItems?.apply {
            if (this.size < 3) return@apply
            binding?.libMirrorFindBookLayout?.text = this[0].title
            binding?.libMirrorHotThemeLayout?.text = this[1].title
            binding?.libMirrorNewBookLayout?.text = this[2].title
            binding?.libMirrorBookArtLayout?.text = this[3].title
            binding?.libMirrorFindBookLayout?.setRepeatClickListener(this@WinWillIndexFragment)
            binding?.libMirrorHotThemeLayout?.setRepeatClickListener(this@WinWillIndexFragment)
            binding?.libMirrorNewBookLayout?.setRepeatClickListener(this@WinWillIndexFragment)
            binding?.libMirrorBookArtLayout?.setRepeatClickListener(this@WinWillIndexFragment)
        }
    }

    @SuppressLint("SetTextI18n")
    private fun bindingStoreInfo() {
        val storePhone = mStoreInfo?.showPhone
        val storeCity = mStoreInfo?.cityAddressName
        val storeArea = mStoreInfo?.areaAddressName
        val storeAddress = mStoreInfo?.addressDetail

        if (storePhone == null || storePhone.isEmpty()) {
            binding?.libMirrorWinWillPhoneButton?.visibility = View.GONE
        }
        //门店地址
        binding?.libMirrorWinWillLocationSmall?.text = String.format("地址：%s%s%s", storeCity, storeArea, storeAddress)
        //门店店龄（店龄）
//        binding?.libMirrorActivityStroeInfoAge?.text = storeLevelVal
        binding?.libMirrorWinWillFeature?.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = mAdapter.apply {
                stationCode = this@WinWillIndexFragment.stationCode
                sourceName = "镜像店概念店店铺页"
            }
        }
        getFeature()
    }

    /**
     * 特色专区
     */
    private fun getFeature() {
        if (isLoad) return
        binding?.libMirrorFragmentWinWillBannerLayout?.requestBanner(stationCode)
        requestCount = 0
        isLoad = true
        val requestEntity1 = MirrorProductRequest(
            pageNum = 1,
            pageSize = 3,
            refCode = "2",
            stationCode = stationCode,
            type = 0,
            orderField = arrayListOf(SortEntity.DISPLAY_VALUE.desc, SortEntity.SOLD_OUT.desc, SortEntity.SALE_AMOUNT_30_D.desc),
            orderDirection = SortDirection.ASC.desc
        )
        val requestEntity2 = MirrorProductRequest(
            pageNum = 1,
            pageSize = 3,
            refCode = "1",
            stationCode = stationCode,
            type = 0,
            orderField = arrayListOf(SortEntity.DISPLAY_VALUE.desc, SortEntity.SOLD_OUT.desc, SortEntity.SALE_AMOUNT_30_D.desc),
            orderDirection = SortDirection.ASC.desc
        )
        val requestEntity3 = MirrorProductRequest(
            pageNum = 1,
            pageSize = 3,
            refCode = "3",
            stationCode = stationCode,
            type = 0,
            orderField = arrayListOf(SortEntity.DISPLAY_VALUE.desc, SortEntity.SOLD_OUT.desc, SortEntity.SALE_AMOUNT_30_D.desc),
            orderDirection = SortDirection.ASC.desc
        )
        val allDataList = mutableListOf<FeatureDataBean>()
        var featureDataBean1: FeatureDataBean? = null
        var featureDataBean2: FeatureDataBean? = null
        var featureDataBean3: FeatureDataBean? = null
        viewModel.getCharacteristicZone(requestEntity1).observe(viewLifecycleOwner) {
            requestCount++
            if (it.response != null) {
                featureDataBean1 = FeatureDataBean(list = it.response?.data?.records, title = "重点畅销", refCode = requestEntity1.refCode)
            }
            if (requestCount >= 3 && allDataList.size == 0) {
                featureDataBean1?.let { it1 -> if ((it1.list?.size ?: 0) > 0) allDataList.add(it1) }
                featureDataBean2?.let { it1 -> if ((it1.list?.size ?: 0) > 0) allDataList.add(it1) }
                featureDataBean3?.let { it1 -> if ((it1.list?.size ?: 0) > 0) allDataList.add(it1) }
                getFeatureSuccess(allDataList)
            }
        }
        viewModel.getCharacteristicZone(requestEntity2).observe(viewLifecycleOwner) {
            requestCount++
            if (it.response != null) {
                featureDataBean2 = FeatureDataBean(list = it.response?.data?.records, title = "重磅单品", refCode = requestEntity2.refCode)
            }
            if (requestCount >= 3 && allDataList.size == 0) {
                featureDataBean1?.let { it1 -> if ((it1.list?.size ?: 0) > 0) allDataList.add(it1) }
                featureDataBean2?.let { it1 -> if ((it1.list?.size ?: 0) > 0) allDataList.add(it1) }
                featureDataBean3?.let { it1 -> if ((it1.list?.size ?: 0) > 0) allDataList.add(it1) }
                getFeatureSuccess(allDataList)
            }
        }
        viewModel.getCharacteristicZone(requestEntity3).observe(viewLifecycleOwner) {
            requestCount++
            if (it.response != null) {
                featureDataBean3 = FeatureDataBean(list = it.response?.data?.records, title = "主题推荐", refCode = requestEntity3.refCode)
            }
            if (requestCount >= 3 && allDataList.size == 0) {
                featureDataBean1?.let { it1 -> if ((it1.list?.size ?: 0) > 0) allDataList.add(it1) }
                featureDataBean2?.let { it1 -> if ((it1.list?.size ?: 0) > 0) allDataList.add(it1) }
                featureDataBean3?.let { it1 -> if ((it1.list?.size ?: 0) > 0) allDataList.add(it1) }
                getFeatureSuccess(allDataList)
            }
        }
    }

    private fun getFeatureSuccess(list: MutableList<FeatureDataBean>) {
        if (list.size > 0) {
            mAdapter.insertData(list)
            binding?.libMirrorWinWillFeature?.visibility = View.VISIBLE
            binding?.feature?.visibility = View.VISIBLE
        } else {
            binding?.libMirrorWinWillFeature?.visibility = View.GONE
            binding?.feature?.visibility = View.GONE
        }
    }

    private fun shareShow() {
        activity?.let { context ->
            ShareNaviBarDialog(shareDataConverter(), true, context as AppCompatActivity) {

            }.open()
        }
    }

    /**
     * 分享数据转换器
     */
    private fun shareDataConverter(): ShareObject {
        val code = Poseidon.getString(CommonConstant.SpKey.MIRROR_QUESTION_CODE)
        val coverBitMap = BitmapFactory.decodeResource(resources, R.mipmap.lib_share_super_mirror_thumb_icon)
        //处理分享链接
        var linkUrl = mStoreInfo?.shareUrl
        if (code.isNotEmpty()) {
            linkUrl = "$linkUrl&questionCode=$code"
        }
        val linkObject = ShareObject.LinkObject(
            "西西弗 | " + mStoreInfo?.showName,
            "西西弗 | " + mStoreInfo?.showName,
            "分享西西弗" + mStoreInfo?.showName,
            "我在西西弗发现一家好店，快来逛逛吧！",
            linkUrl,
            "https://obs-sisyapp.obs.cn-north-1.myhuaweicloud.com/2021/06/17/yher82-kbqm-1key-ltiz-dmwz-mx92l8dwh.jpg",
            coverBitMap,
        )
        //分享海报
        val mirror = ShareEnum.PosterType.WINWILL
        val normalObject = ShareObject.NormalObject(
            mStoreInfo?.showName,
            mStoreInfo?.cityAddressName + mStoreInfo?.areaAddressName + mStoreInfo?.addressDetail,
            null,
            null,
            null,
            null,
            mirror
        )

        val mirrorObject = ShareObject.MirrorObject(
            stationCode = mStoreInfo?.stationCode ?: "",
            showName = mStoreInfo?.showName ?: "",
            questionCode = code,
            mirrorType = ShareObject.MirrorType.SuperMirror.type
        )

        val personalLetterObject = ShareObject.PersonalLetterObject(type = ShareObject.MessageType.NormalMirror, mirrorObject = mirrorObject)

        return ShareObject(
            stype = ShareEnum.SourceType.MIRROR,
            qrUrl = linkUrl,
            linkUrl = linkUrl,
            normalObject = normalObject,
            null,
            null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObject
        )
    }

    data class FeatureDataBean(var list: MutableList<GoodsEntity>? = null, var title: String? = "", var refCode: String? = null)
}