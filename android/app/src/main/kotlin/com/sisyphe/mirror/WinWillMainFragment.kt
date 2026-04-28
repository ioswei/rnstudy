package com.sisyphe.mirror

import android.annotation.SuppressLint
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.request.SortDirection
import com.gaea.ext.request.SortEntity
import com.poseidon.Poseidon
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.MapUtils
import com.sisyphe.framework.view.CallPhoneDialog
import com.sisyphe.gaea.entity.QuestionEntity
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.gaea.entity.StoreShowLayoutEntity
import com.sisyphe.gaea.pojo.mirror.request.MirrorProductRequest
import com.sisyphe.mirror.adapter.WinWillFeatureAdapter
import com.sisyphe.mirror.event.RefreshQuestion
import com.sisyphe.mirror.event.StoreInfoEvent
import com.sisyphe.mirror.event.WinWillShareEvent
import com.sisyphe.mirror.fragment.WinWillIndexFragment
import com.sisyphe.mirror.viewModel.MirrorDetailViewModel
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorFragmentWinWillMainBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@Route(path = Router.FragmentScope.winWillMainFragment, name = "问闻书店-首页")
@AndroidEntryPoint
class WinWillMainFragment : Fragment(), View.OnClickListener {

    @Inject
    lateinit var viewModel: MirrorDetailViewModel

    @Autowired(name = CommonConstant.BundleKey.STATION_CODE)
    @JvmField
    var stationCode: String = ""

    @Autowired(name = CommonConstant.BundleKey.PARCELABLE_OBJECT)
    @JvmField
    var mStoreInfo: StoreInfoEntity? = null

    @Inject
    lateinit var mAdapter: WinWillFeatureAdapter

    private var layoutInfo: StoreShowLayoutEntity? = null

    private var question: QuestionEntity? = null

    private var binding: LibMirrorFragmentWinWillMainBinding? = null

    private var requestCount = 0

    private var isLoad = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMirrorFragmentWinWillMainBinding.inflate(inflater)

        val code = Poseidon.getString(CommonConstant.SpKey.MIRROR_QUESTION_CODE)
        if (code.isEmpty()) {
            getQuestionList()
        } else {
            getQuestionByCode(code)
        }
        EventBus.getDefault().register(this)
        requestShowLayout()

        return binding?.root
    }

    override fun onResume() {
        super.onResume()
        question?.let {
            getCommentCount(it.id)
        }
    }

    override fun onDestroy() {
        binding = null
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setClickListener()
    }

    @Subscribe(threadMode = ThreadMode.MAIN, sticky = true)
    fun onEventObserve(event: Any) {
        when (event) {
            is RefreshQuestion -> {
                setQuestion(event.question)
            }

            is StoreInfoEvent -> {
                mStoreInfo = event.storeInfo
                bindingStoreInfo()
            }
        }
    }

    private fun setClickListener() {
        binding?.libMirrorWinWillQuestionLayer?.setRepeatClickListener(this)
        binding?.libMirrorWinWillPhoneButton?.setRepeatClickListener(this)
        binding?.libMirrorWinWillLocationButton?.setRepeatClickListener(this)
        binding?.libMirrorWinWillShareButton?.setRepeatClickListener(this)
        binding?.libMirrorHotThemeLayout?.setRepeatClickListener(this)
        binding?.libMirrorBookArtLayout?.setRepeatClickListener(this)
    }

    override fun onClick(v: View) {
        when (v.id) {
            R.id.lib_mirror_hot_theme_layout -> {
                dealKingJump(0)
            }

            R.id.lib_mirror_new_book_layout -> {
                dealKingJump(1)
            }

            R.id.lib_mirror_book_art_layout -> {
                dealKingJump(2)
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
                    CallPhoneDialog(phoneNum, "联系门店").show(childFragmentManager, null)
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
                EventBus.getDefault().post(WinWillShareEvent(0))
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
                setQuestion(it1[0])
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
            binding?.libMirrorHotThemeLayout?.text = this[0].title
            binding?.libMirrorNewBookLayout?.text = this[1].title
            binding?.libMirrorBookArtLayout?.text = this[2].title
            binding?.libMirrorHotThemeLayout?.setRepeatClickListener(this@WinWillMainFragment)
            binding?.libMirrorNewBookLayout?.setRepeatClickListener(this@WinWillMainFragment)
            binding?.libMirrorBookArtLayout?.setRepeatClickListener(this@WinWillMainFragment)
        }
    }

    @SuppressLint("SetTextI18n")
    private fun bindingStoreInfo() {
        val storePhone = mStoreInfo?.showPhone
        val storeCity = mStoreInfo?.cityAddressName
        val storeArea = mStoreInfo?.areaAddressName
        val storeAddress = mStoreInfo?.addressDetail
        val storeLevelVal = mStoreInfo?.stationLvText
        val storeType = mStoreInfo?.stationType
        val storeTypeVal = mStoreInfo?.stationTypeText

        if (storePhone == null || "" == storePhone) {
            binding?.libMirrorWinWillPhoneSmall?.visibility = View.GONE
            binding?.libMirrorWinWillPhoneButton?.visibility = View.GONE
        }
        binding?.libMirrorWinWillPhoneSmall?.text = "电话：$storePhone"
        //门店地址
        binding?.libMirrorWinWillLocationSmall?.text = String.format("地址：%s%s%s", storeCity, storeArea, storeAddress)
        //门店店龄（店龄）
        binding?.libMirrorActivityStroeInfoAge?.text = storeLevelVal
        //店铺类型
        binding?.libMirrorActivityStroeInfoType?.text = storeTypeVal

        val normalShape = GradientDrawable()
        normalShape.setColor(Color.parseColor("#19EA6900"))
        normalShape.cornerRadius = 28f.px()
        var colorVal = Color.parseColor("#FFFFFF")
        context?.let {
            when (storeType) {
                StoreInfoEntity.StationType.RED -> {
                    colorVal = ContextCompat.getColor(it, R.color.lib_mirror_store_red)
                    binding?.libMirrorActivityStroeInfoType?.visibility = View.VISIBLE
                }

                StoreInfoEntity.StationType.GREEN -> {
                    colorVal = ContextCompat.getColor(it, R.color.lib_mirror_store_green)
                    binding?.libMirrorActivityStroeInfoType?.visibility = View.VISIBLE
                }

                StoreInfoEntity.StationType.BLACK -> {
                    colorVal = ContextCompat.getColor(it, R.color.lib_mirror_store_black)
                    binding?.libMirrorActivityStroeInfoType?.visibility = View.VISIBLE
                }

                StoreInfoEntity.StationType.CUSTOM -> {
                    colorVal = ContextCompat.getColor(it, R.color.lib_mirror_store_custom)
                    binding?.libMirrorActivityStroeInfoType?.visibility = View.VISIBLE
                }

                StoreInfoEntity.StationType.TOPIC -> {
                    colorVal = ContextCompat.getColor(it, R.color.lib_mirror_store_topic)
                    binding?.libMirrorActivityStroeInfoType?.visibility = View.VISIBLE
                }

                StoreInfoEntity.StationType.FAST -> {
                    colorVal = ContextCompat.getColor(it, R.color.lib_mirror_store_fast)
                    binding?.libMirrorActivityStroeInfoType?.visibility = View.VISIBLE
                }

                else -> {
                    colorVal = ContextCompat.getColor(it, R.color.lib_mirror_store_green)
                    binding?.libMirrorActivityStroeInfoType?.visibility = View.VISIBLE
                }
            }
        }

        normalShape.setStroke(1f.roundPx(), colorVal)
        binding?.libMirrorActivityStroeInfoType?.setTextColor(colorVal)
        binding?.libMirrorActivityStroeInfoType?.background = normalShape
        binding?.libMirrorWinWillFeature?.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.HORIZONTAL, false)
            adapter = mAdapter.apply {
                stationCode = this@WinWillMainFragment.stationCode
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
        val allDataList = mutableListOf<WinWillIndexFragment.FeatureDataBean>()
        var featureDataBean1: WinWillIndexFragment.FeatureDataBean? = null
        var featureDataBean2: WinWillIndexFragment.FeatureDataBean? = null
        var featureDataBean3: WinWillIndexFragment.FeatureDataBean? = null
        viewModel.getCharacteristicZone(requestEntity1).observe(viewLifecycleOwner) {
            requestCount++
            if (it.response != null) {
                featureDataBean1 = WinWillIndexFragment.FeatureDataBean(list = it.response?.data?.records, title = "重点畅销", refCode = requestEntity1.refCode)
            }
            if (requestCount >= 3 && allDataList.size == 0) {
                featureDataBean1?.let { it1 -> allDataList.add(it1) }
                featureDataBean2?.let { it1 -> allDataList.add(it1) }
                featureDataBean3?.let { it1 -> allDataList.add(it1) }
                getFeatureSuccess(allDataList)
            }
        }
        viewModel.getCharacteristicZone(requestEntity2).observe(viewLifecycleOwner) {
            requestCount++
            if (it.response != null) {
                featureDataBean2 = WinWillIndexFragment.FeatureDataBean(list = it.response?.data?.records, title = "重磅单品", refCode = requestEntity2.refCode)
            }
            if (requestCount >= 3 && allDataList.size == 0) {
                featureDataBean1?.let { it1 -> allDataList.add(it1) }
                featureDataBean2?.let { it1 -> allDataList.add(it1) }
                featureDataBean3?.let { it1 -> allDataList.add(it1) }
                getFeatureSuccess(allDataList)
            }
        }
        viewModel.getCharacteristicZone(requestEntity3).observe(viewLifecycleOwner) {
            requestCount++
            if (it.response != null) {
                featureDataBean3 = WinWillIndexFragment.FeatureDataBean(list = it.response?.data?.records, title = "主题推荐", refCode = requestEntity3.refCode)
            }
            if (requestCount >= 3 && allDataList.size == 0) {
                featureDataBean1?.let { it1 -> allDataList.add(it1) }
                featureDataBean2?.let { it1 -> allDataList.add(it1) }
                featureDataBean3?.let { it1 -> allDataList.add(it1) }
                getFeatureSuccess(allDataList)
            }
        }
    }

    private fun getFeatureSuccess(list: MutableList<WinWillIndexFragment.FeatureDataBean>) {
        if (list.size > 0) {
            mAdapter.insertData(list)
            binding?.libMirrorWinWillFeature?.visibility = View.VISIBLE
            binding?.feature?.visibility = View.VISIBLE
        } else {
            binding?.libMirrorWinWillFeature?.visibility = View.GONE
            binding?.feature?.visibility = View.GONE
        }
    }
}