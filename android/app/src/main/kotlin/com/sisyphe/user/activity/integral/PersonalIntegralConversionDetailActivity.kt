package com.sisyphe.user.activity.integral

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.animation.Animation
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.OnScrollListener
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.viewModel.AddressViewModel
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.XBannerConverter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.AddressSelectedEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.framework.utils.getDefaultAddressFilterFirst
import com.sisyphe.framework.view.SisypheFragmentDialog
import com.sisyphe.framework.viewModel.UserViewModel
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderRequest
import com.sisyphe.gaea.pojo.order.request.CreateIntegralOrderRequest.IntegralInfo
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.gaea.pojo.user.bean.IntegralProductInfoEntity
import com.sisyphe.gaea.pojo.user.request.UserAddIntegralProductRequest
import com.sisyphe.gaea.pojo.user.request.UserIntegralProductConversionRequest.OrderConsigneeInfo
import com.sisyphe.gaea.pojo.user.request.UserIntegralProductDetailRequest
import com.sisyphe.mobile.tool.PhoneNumUtils
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.BigDecimalUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.integral.adapter.PersonalIntegralDetailAdapter
import com.sisyphe.user.activity.integral.view.ShoppingBagDialogFragment.OnHideListener
import com.sisyphe.mobile.databinding.LibUserActivityPersonalIntegralDetailBinding
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import java.math.BigDecimal
import javax.inject.Inject
import com.sisyphe.user.activity.integral.view.ShoppingBagDialogFragment as ShoppingBagDialogFragment1

/**
 * 积分兑换-商品详情
 * 1. 实物商品去掉“xx积分 兑换”按钮，统一改为：左边为兑换袋图标及数量，右边为“加入兑换袋”按钮（文案展示逻辑如右图）；虚拟商品为“立即兑换”按钮
 * 2.实物和虚拟商品名上方增加积分值显示
 * 3.加入兑换袋交互：点击以后，如果为新的种类加入，左边图标则数量+1，如果为老的种类，数量不变
 */
@Route(path = Router.ActivityScope.vipIntegralCouponDetail, name = "兑换券包/实物详情")
@AndroidEntryPoint
class
PersonalIntegralConversionDetailActivity : AppCompatActivity() {

    lateinit var mainBinding: LibUserActivityPersonalIntegralDetailBinding

    private val mAdapter by lazy { PersonalIntegralDetailAdapter() }

    @Autowired(name = CommonConstant.BundleKey.INTEGRAL_PRODUCT_CODE)
    @JvmField
    var productCode: String? = ""

    @Autowired(name = CommonConstant.BundleKey.INTEGRAL_PRODUCT_NAME)
    @JvmField
    var productName: String? = ""

    @Autowired(name = CommonConstant.BundleKey.INTEGRAL_PRODUCT_TYPE)
    @JvmField
    var productType: String? = ""

    @Autowired(name = CommonConstant.BundleKey.INTEGRAL_PRODUCT_RULEID)
    @JvmField
    var ruleId: String? = ""

    @Autowired(name = CommonConstant.BundleKey.INTEGRAL_MY_VAL)
    @JvmField
    var validAmount = 0.0

    @Inject
    lateinit var userViewModel: UserViewModel

    private val addressViewModel: AddressViewModel by viewModels()

    /**
     * 统一选中默认收货地址
     */
    private var defaultAddressBean: UserAddressListResponseX.DataBean? = null

    private var dialogAddress: SisypheFragmentDialog<Nothing>? = null

    private var skeleton: ViewSkeletonScreen? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityPersonalIntegralDetailBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)

        ARouter.getInstance().inject(this)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }

        skeleton = SkeletonUtil.show(
            mainBinding.libUserPersonalIntegralDetailRoot,
            R.layout.lib_skeleton_activity_personal_integral_conversion_detail
        )

        initTitle()
        initRecyclerView()
    }

    override fun onResume() {
        super.onResume()
        //每次重回页面均刷新地址，请勿挪动
        requestAddresses()
        //查询兑换袋总数量显示
        requestShoppingBagCount()
//        //刷新整个展示数据
        mAdapter.clear()
        requestIntegralProducts()
    }

    override fun onDestroy() {
        super.onDestroy()
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is AddressSelectedEvent -> {
                //判断当前地址数据是否正常，不正常则展示默认或者第一条数据
                defaultAddressBean = event.addressBean
                updateDialogUI()
            }
        }
    }

    private fun initTitle() {
        mainBinding.libUserPersonalIntegralDetailTitleNormalArrow.setRepeatClickListener { finish() }
        mainBinding.libUserPersonalIntegralDetailTitleBlackArrow.setRepeatClickListener { finish() }
        mainBinding.libUserActivityPersonalIntegralDetailShoppingBag.setOnClickListener {
            ShoppingBagDialogFragment1().open(supportFragmentManager, object : OnHideListener {
                override fun onHide() {
                    requestShoppingBagCount()
                }
            })
        }
        mainBinding.libUserPersonalIntegralDetailRecyclerView.addOnScrollListener(object :
            OnScrollListener() {
            override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                super.onScrolled(recyclerView, dx, dy)
                val offsetY = recyclerView.computeVerticalScrollOffset()

                val maxHeight = screenWidth / 2f
                offsetY / maxHeight
                val offset = BigDecimalUtils.div(
                    offsetY.toString(),
                    maxHeight.toString(),
                    BigDecimal.ROUND_HALF_DOWN
                ).toFloat()
                val reOffset = 1f - offset

                if (offset == 0f) {
                    mainBinding.libUserPersonalIntegralDetailTitleBlackArrowView.alpha = 0f
                    mainBinding.libUserPersonalIntegralDetailTitleNormalArrow.alpha = 1f
                } else if (offset > 1f) {
                    mainBinding.libUserPersonalIntegralDetailTitleBlackArrowView.alpha = 1f
                } else if (offset < 0.5f) {
                    mainBinding.libUserPersonalIntegralDetailTitleNormalArrow.alpha =
                        reOffset - 0.1f
                    mainBinding.libUserPersonalIntegralDetailTitleBlackArrowView.alpha =
                        offset * 2
                } else {
                    mainBinding.libUserPersonalIntegralDetailTitleNormalArrow.alpha = 0f
                }
            }
        })
    }

    private fun initRecyclerView() {
        mainBinding.libUserPersonalIntegralDetailRecyclerView.apply {
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.VERTICAL
            this.layoutManager = layoutManager
            adapter = mAdapter
        }
    }

    /**
     * 请求兑换袋总数量
     */
    private fun requestShoppingBagCount() {
        userViewModel.findAllIntegralIntegralProduct().observe(this) {
            val response = it.response
            if (null != response) {
                val count = response.data
                mainBinding.libUserActivityPersonalIntegralDetailShoppingBag.setCount(count)
            }
        }
    }

    /**
     * 请求地址列表
     */
    private fun requestAddresses() {
        addressViewModel.userAddressList().observe(this) {
            if (it.response?.data == null || it.response?.data?.size == 0) {
                defaultAddressBean = null
                updateDialogUI()
                return@observe
            }

            val addressBeans: MutableList<UserAddressListResponseX.DataBean> =
                it.response?.data ?: mutableListOf()

            defaultAddressBean = getDefaultAddressFilterFirst(
                addressBeans,
                defaultAddressBean
            )
            updateDialogUI()
        }
    }

    /**
     * 积分兑换商品详情
     */
    private fun requestIntegralProducts() {
        userViewModel.queryIntegralProductDetail(
            UserIntegralProductDetailRequest(
                productCode = productCode ?: "",
                productName = productName ?: "",
                productType = productType ?: "",
                ruleId = ruleId ?: ""
            )
        ).observe(this) {
            val response = it.response
            if (null != response) {
                val productInfoEntity = response.data
                productInfoEntity?.let { productDetailBean -> dealShowUI(productDetailInfo = productDetailBean) }
            } else {
                // 加载失败
            }
            skeleton?.hide()
            skeleton = null
        }
    }

    /**
     * 兑换商品
     */
    private fun requestConversionProduct2Integral(
        productCode: String,
        productType: String,
        ruleId: String,
        orderConsigneeInfo: OrderConsigneeInfo? = null
    ) {
        val integralInfo = IntegralInfo(
            productCode = productCode,
            productType = productType,
            ruleId = ruleId.toLong(),
            number = 1
        )
        userViewModel.createConversionProduct2Integral(
            CreateIntegralOrderRequest(integralInfoList = arrayListOf(integralInfo))
        ).observe(this) {
            val response = it.response
            loading(false)
            if (null != response) {
                val orderNo = response.data?.orderCode
                finish()
                ARouter.getInstance().build(Router.ActivityScope.integralOrderResultActivity)
                    .withString(CommonConstant.BundleKey.ORDERNO, orderNo)
                    .navigation()

            } else {
                //加载失败
                val errMessage = it.errorResponse?.errorMessage ?: "兑换失败"
                toast(errMessage)
            }
        }
    }

    private fun dealShowUI(productDetailInfo: IntegralProductInfoEntity) {
        //banner
        val imageUrls = productDetailInfo.productImgList ?: mutableListOf()
        //名称
        val productName = productDetailInfo.productName ?: ""
        //礼物介绍列表
        //val productInfos = productDetailInfo.detailDTOs
        //按钮状态
        val stateInfo = productDetailInfo.stateInfoDTO
        //所需金额
        val showNeedValue = productDetailInfo.stateInfoDTO?.needValue ?: 0.0


        /**************************************组装页面内容显示数据************************************************/
        val packageEntityInfos = mutableListOf<Any>()
        //头部banner+商品券包名
        val bannerInfos = XBannerConverter.Companion.convertInternalData(imageUrls)
        val integralProductBannerEntity = PersonalIntegralDetailAdapter.IntegralProductBannerEntity(
            banners = bannerInfos,
            productName = productName,
            intergral = showNeedValue
        )
        //礼品简介，描述
        val introduceImages = productDetailInfo.productDetailImages
        val introduceText = productDetailInfo.desc

        //添加封装数据
        //banner与商品名称
        packageEntityInfos.add(integralProductBannerEntity)
        //礼品介绍，文案
        val integralProductTextEntity = if (introduceText != null && introduceText != "") {
            PersonalIntegralDetailAdapter.IntegralProductTextEntity(introduceText)
        } else {
            null
        }
        if (integralProductTextEntity != null) {
            packageEntityInfos.add(integralProductTextEntity)
        }
        //礼品介绍，图片
        introduceImages?.forEach {
            packageEntityInfos.add(PersonalIntegralDetailAdapter.IntegralProductImageEntity(it))
        }

        //加载页面数据
        mAdapter.addAllData(packageEntityInfos)

        //处理按钮状态
        //上架，下架状态 UP：上架, DOWN:下架,可用值:NO_UP,UP,DOWN,CANCEL
        val shelfStatus = stateInfo?.shelfStatus
        //是否抢光
        val isSellOut = stateInfo?.isSellOut
        val isLimit = stateInfo?.isLimit
        val userLeftAmount = stateInfo?.userLeftAmount
        val userTotal = stateInfo?.userTotal
        val needValue = stateInfo?.needValue
//        val needVal = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
//            double = needValue ?: 0.0, decimalNum = 2, isZeroRetainDecimal = false
//        )//String.format("%.2f", needValue)
//        val ruleId = stateInfo?.ruleId

        val limitDateType = stateInfo?.limitDateType
        val limitDateValue = stateInfo?.limitDateValue
//        val useCount = (userTotal ?: 0) - (userLeftAmount ?: 0)
        val useCount = stateInfo?.userUseAmount
        var limitValShow = ""
        var limitValToast = ""
        when (limitDateType) {
            "LIMIT_DAY" -> {
                limitValShow =
                    "${limitDateValue}日可兑换${userTotal}次，已兑换${useCount}次"//"（该商品${limitDateValue}日内最多兑换${userTotal}次）"
                limitValToast = "${limitDateValue}日内兑换机会已用完"
            }

            "LIMIT_WEEK" -> {
                limitValShow = "${limitDateValue}周可兑换${userTotal}次，已兑换${useCount}次"
                limitValToast = "${limitDateValue}周内兑换机会已用完"
            }

            "LIMIT_MONTH" -> {
                limitValShow = "${limitDateValue}个月可兑换${userTotal}次，已兑换${useCount}次"
                limitValToast = "${limitDateValue}个月内兑换机会已用完"
            }

            "LIMIT_YEAR" -> {
                limitValShow = "${limitDateValue}年可兑换${userTotal}次，已兑换${useCount}次"
                limitValToast = "${limitDateValue}年内兑换机会已用完"
            }
        }

        mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.isEnabled = true

        mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBagAlert.text = limitValShow
        if (productDetailInfo.isCouponProduct) {
            //当前是券 虚拟商品，显示立即兑换
            mainBinding.libUserActivityPersonalIntegralDetailShoppingBagParent.visibility = View.GONE
            mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.text = String.format("%s", "立即兑换")

        } else {
            //显示购物袋，加入购物袋
            mainBinding.libUserActivityPersonalIntegralDetailShoppingBagParent.visibility = View.VISIBLE
            mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.text = String.format("%s", "加入兑换袋")
        }


        //上架，下架状态 UP：上架, DOWN:下架,可用值:NO_UP,UP,DOWN,CANCEL
        if (shelfStatus == "DOWN") {
            //显示已下架
            mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.text = String.format("%s", "该商品已下架")
            mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.setTextColor(Color.parseColor("#33000000"))
            mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.setBackgroundResource(R.drawable.lib_user_shape_sold_out_button)
            mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.isEnabled = false
            return
        } else {
            if (isSellOut == true) {
                //已抢光
                mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.text = String.format("%s", "已抢光")
                mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.setTextColor(Color.parseColor("#33000000"))
                mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.setBackgroundResource(R.drawable.lib_user_shape_sold_out_button)
                mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.isEnabled = false
                return
            } else {
                if (isLimit == true) {
                    if ((userLeftAmount ?: 0) <= 0) {
                        //已兑换
                        mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.text = String.format("%s", "已兑换")
                        mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.setTextColor(Color.parseColor("#33000000"))
                        mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.setBackgroundResource(R.drawable.lib_user_shape_sold_out_button)
                        mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.isEnabled = false
                        return
                    }
                }
            }

            mainBinding.libUserActivityPersonalIntegralDetailAddShoppingBag.setRepeatClickListener {
                if (isSellOut == true) {
                    toast("暂无库存")
                } else if (isSellOut != true && isLimit == true && (userLeftAmount ?: 0) == 0) {
                    toast(limitValToast)//"该商品最多只能兑换 $userTotal 次"
                } else if ((needValue ?: 0.0) > validAmount) {
                    toast("您的可用积分不足")
                } else {
                    dealExchangeCommit(productDetailInfo)
                }
            }


//        mainBinding.libUserPersonalIntegralDetailCommitSimpleTxt.visibility = View.GONE
//        mainBinding.libUserPersonalIntegralDetailCommitMultTxt1.visibility = View.GONE
//        mainBinding.libUserPersonalIntegralDetailCommitMultTxt2.visibility = View.GONE
//        //上架，下架状态 UP：上架, DOWN:下架,可用值:NO_UP,UP,DOWN,CANCEL
//        if (shelfStatus == "DOWN") {
//            //显示已下架
//            mainBinding.libUserPersonalIntegralDetailCommitSimpleTxt.text = "该商品已下架"
//            mainBinding.libUserPersonalIntegralDetailCommitSimpleTxt.visibility = View.VISIBLE
//            mainBinding.libUserPersonalIntegralDetailCommit.setBackgroundResource(R.drawable.lib_user_shape_blue_light_coner_button)
//        } else {
//            if (isSellOut == true) {
//                //已抢光
//                mainBinding.libUserPersonalIntegralDetailCommitSimpleTxt.text = "已抢光"
//                mainBinding.libUserPersonalIntegralDetailCommitSimpleTxt.visibility = View.VISIBLE
//                mainBinding.libUserPersonalIntegralDetailCommit.setBackgroundResource(R.drawable.lib_user_shape_blue_light_coner_button)
//            } else {
//                if (isLimit != true) {
//                    //显示xxx积分可兑换 （xxx积分=neeValue）
//                    mainBinding.libUserPersonalIntegralDetailCommitSimpleTxt.text =
//                        "$needVal" + "积分  兑换"
//                    mainBinding.libUserPersonalIntegralDetailCommitSimpleTxt.visibility =
//                        View.VISIBLE
//                } else {
//                    if ((userLeftAmount ?: 0) > 0) {
//                        //显示 xxx积分可兑换 （xxx积分取 = needValue）
//                        //显示最多可兑换次数  （最多可兑换次数 = userTotal)
//                        mainBinding.libUserPersonalIntegralDetailCommitMultTxt1.text =
//                            "$needVal" + "积分  兑换"
//                        mainBinding.libUserPersonalIntegralDetailCommitMultTxt2.text = limitValShow
//                        if (limitValShow == "") {
//                            mainBinding.libUserPersonalIntegralDetailCommitSimpleTxt.text =
//                                "$needVal" + "积分  兑换"
//                            mainBinding.libUserPersonalIntegralDetailCommitSimpleTxt.visibility =
//                                View.VISIBLE
//                        } else {
//                            mainBinding.libUserPersonalIntegralDetailCommitMultTxt1.visibility =
//                                View.VISIBLE
//                            mainBinding.libUserPersonalIntegralDetailCommitMultTxt2.visibility =
//                                View.VISIBLE
//                        }
//                    } else {
//                        //已兑换
//                        //显示最多可兑换次数  (最多可兑换次数 = userTotal)
//                        //显示最多可兑换次数  （最多可兑换次数 = userTotal)
//                        mainBinding.libUserPersonalIntegralDetailCommitMultTxt1.text = "已兑换"
//                        mainBinding.libUserPersonalIntegralDetailCommitMultTxt2.text = limitValShow
//                        mainBinding.libUserPersonalIntegralDetailCommitMultTxt1.visibility =
//                            View.VISIBLE
//                        mainBinding.libUserPersonalIntegralDetailCommitMultTxt2.visibility =
//                            View.VISIBLE
//                        mainBinding.libUserPersonalIntegralDetailCommit.setBackgroundResource(R.drawable.lib_user_shape_blue_light_coner_button)
//                    }
//                }
//            }
//        }
//
//        mainBinding.libUserPersonalIntegralDetailCommit.setRepeatClickListener {
//            var statisticsType = -1
//            if (shelfStatus != "DOWN" && isSellOut == true) {
//                toast("暂无库存")
//                statisticsType = 2
//            } else if (shelfStatus != "DOWN" && isSellOut != true && isLimit == true && (userLeftAmount
//                    ?: 0) == 0
//            ) {
//                toast(limitValToast)//"该商品最多只能兑换 $userTotal 次"
//                statisticsType = 3
//            } else if ((needValue ?: 0.0) > validAmount) {
//                toast("您的可用积分不足")
//            } else if (shelfStatus != "DOWN") {
//                statisticsType = 1
//                dealExchangeCommit(productDetailInfo)
//            }
//        }
        }
    }

    /**
     * 处理兑换商品时，提示确认弹窗
     */
    private fun dealExchangeCommit(productInfoEntity: IntegralProductInfoEntity) {
        //是否为券商品 true：是卷商品 false：不是卷商品
        if (productInfoEntity.isCouponProduct) {
            // 执行兑换操作(弹出积分消耗弹窗)
            dialogConfirm2Notify(productInfoEntity)
        } else {
            //如果是实物商品，走加入购物袋逻辑
            addShoppingBag(productInfoEntity)
        }
    }


    /**
     * 加入购物袋
     */
    private fun addShoppingBag(productInfoEntity: IntegralProductInfoEntity) {
        userViewModel.addIntegralProduct(
            UserAddIntegralProductRequest(
                productCode = productInfoEntity.productCode ?: "",
                productName = productInfoEntity.productName ?: "",
                productType = productInfoEntity.productType ?: "",
                ruleId = productInfoEntity.stateInfoDTO?.ruleId?.toLong() ?: 0L
            )
        ).observe(this) {
            val response = it.response
            if (null != response) {
                toast("加入成功")
                //查询兑换袋总数量显示
                requestShoppingBagCount()
            } else if (it.errorResponse != null) {
                toast(it.errorResponse?.errorMessage)
            } else {
                toast("加入失败")
            }
        }
    }


    /**
     * 兑换 提示
     */
    private fun dialogConfirm2Notify(productInfoEntity: IntegralProductInfoEntity) {
        val productType = productInfoEntity.productType
        val productCode = productInfoEntity.productCode
        val needValue = productInfoEntity.stateInfoDTO?.needValue ?: 0.0

        SisypheFragmentDialog(
            null,
            layoutRes = R.layout.lib_user_dialog_integral_conversion_notify,
            isCanceledOnTouchOutside = true
        ) { _, view, _this ->
            val needVal = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                needValue, 0, false
            )//String.format("%.2f", needValue)
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_notify).text = String.format("是否消耗%s积分兑换此商品", needVal)
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_cancel)
                .setRepeatClickListener {
                    _this.dismiss()
                }
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_commit)
                .setRepeatClickListener {
                    loading(true)
                    // 执行兑换操作(请求网络)，跳转兑换成功页
                    requestConversionProduct2Integral(
                        productCode = productCode ?: "",
                        productType = productType ?: "",
                        ruleId = ruleId ?: ""
                    )
                    _this.dismiss()
                }
        }.apply {
            setOnResumeBlock { mContext ->
            }
            setOnPauseBlock { mContext ->
            }
            open(supportFragmentManager)
        }
    }

    /**
     * 兑换 实物商品地址提交 提示
     */
    private fun dialogAddressConfirm2Notify() {
        SisypheFragmentDialog(
            null,
            R.layout.lib_user_dialog_integral_conversion_address_notify,
            isCanceledOnTouchOutside = true
        ) { _, view, _this ->
            //界面渲染，数据绑定
            updateDialogUI()

            //按钮点击事件处理
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_update)
                .setRepeatClickListener {
                    // 去修改地址,地址管理页面
                    ARouter.getInstance().build(Router.ActivityScope.addressManagerAct)
                        .withBoolean(CommonConstant.BundleKey.SOURCE_FROM, true)
                        .withBoolean(CommonConstant.BundleKey.SIMPLE_SELECT, false)
                        .withBoolean(CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE, true)
                        .withString(
                            CommonConstant.BundleKey.ADDRESSID,
                            defaultAddressBean?.addressId
                        )
                        .navigation()
                }
            view.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_commit)
                .setRepeatClickListener {
                    // 提交并兑换
                    loading(true)
                    // 执行兑换操作(请求网络)，跳转兑换成功页
                    requestConversionProduct2Integral(
                        productCode = productCode ?: "",
                        productType = productType ?: "",
                        ruleId = ruleId ?: "",
                        orderConsigneeInfo = assembleConsigneeAddress()
                    )
                    _this.dismiss()
                }
        }.apply {
            dialogAddress = this
            open(supportFragmentManager)
        }
    }

    /**
     * 组装收货地址信息
     */
    private fun assembleConsigneeAddress(): OrderConsigneeInfo? {
        var detailReceipt: OrderConsigneeInfo? = null
        if (defaultAddressBean != null) {
            detailReceipt = OrderConsigneeInfo()
            //省
            detailReceipt.provinceName = defaultAddressBean?.provinceName
            detailReceipt.provinceCode = defaultAddressBean?.provinceId.toString()
            //市
            detailReceipt.cityName = defaultAddressBean?.cityName
            detailReceipt.cityCode = defaultAddressBean?.cityId.toString()
            //区
            detailReceipt.districtName = defaultAddressBean?.areaName
            detailReceipt.districtCode = defaultAddressBean?.areaId.toString()
            //详细地址
            detailReceipt.addressDetail = defaultAddressBean?.address
            //收货人姓名
            detailReceipt.consignee = defaultAddressBean?.addressee
            //收货人联系电话
            detailReceipt.consigneePhone = defaultAddressBean?.telephone
            //区号
            detailReceipt.consigneePhoneAreaCode = defaultAddressBean?.areaCode
            detailReceipt.lng = defaultAddressBean?.lng ?: 0.toDouble()
            detailReceipt.lat = defaultAddressBean?.lat ?: 0.toDouble()
        }
        return detailReceipt
    }

    private fun updateDialogUI() {
        dialogAddress.apply {
            val dialogView = this?.view
            //界面渲染，数据绑定
            if (defaultAddressBean == null) {

                //显示无默认地址空控件
                dialogView?.findViewById<View>(R.id.lib_user_dialog_integral_conversion_address_notify_content)?.visibility =
                    View.INVISIBLE
                dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_address_notify_empty)?.visibility =
                    View.VISIBLE
                //按钮着色
                dialogView?.findViewById<View>(R.id.lib_user_dialog_integral_conversion_notify_btn_commit_disable)?.visibility =
                    View.VISIBLE
                dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_update)
                    ?.setTextColor(
                        Color.parseColor(
                            "#1B8649"
                        )
                    )
                dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_commit)
                    .apply {
                        this?.setTextColor(Color.parseColor("#999990"))
                        this?.isEnabled = false
                    }

                dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_update)?.text =
                    "新增地址"
            } else {
                //显示收货信息控件
                dialogView?.findViewById<View>(R.id.lib_user_dialog_integral_conversion_address_notify_content)?.visibility =
                    View.VISIBLE
                dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_address_notify_empty)?.visibility =
                    View.INVISIBLE
                //按钮着色
                dialogView?.findViewById<View>(R.id.lib_user_dialog_integral_conversion_notify_btn_commit_disable)?.visibility =
                    View.GONE
                dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_update)
                    ?.setTextColor(
                        Color.parseColor(
                            "#66000000"
                        )
                    )
                dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_commit)
                    .apply {
                        this?.setTextColor(Color.parseColor("#1B8649"))
                        this?.isEnabled = true
                    }
                dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_notify_btn_update)?.text =
                    "修改地址"
                //控件数据绑定
                dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_address_notify_content_addressee)?.text =
                    defaultAddressBean?.addressee
                val length: Int = defaultAddressBean?.telephone?.length ?: 0
                if ((defaultAddressBean?.telephone?.length ?: 0) > 10) {
                    // 地址管理列表区号
                    val areaCodeVal = PhoneNumUtils.switchAreaCode(defaultAddressBean?.areaCode)
                    dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_address_notify_content_phone)?.text =
                        "$areaCodeVal " + defaultAddressBean?.telephone?.substring(
                            0,
                            3
                        ) + "****" + defaultAddressBean?.telephone?.substring(7, length)
                }
                val defaultAddress =
                    defaultAddressBean?.provinceName + defaultAddressBean?.cityName + defaultAddressBean?.areaName + defaultAddressBean?.address
                dialogView?.findViewById<TextView>(R.id.lib_user_dialog_integral_conversion_address_notify_content_address)?.text =
                    defaultAddress
            }
            dialogView?.requestLayout()
        }
    }

    /**
     * @param isLoading：true 加载动画，false：取消动画
     */
    private fun loading(isLoading: Boolean) {
        if (isLoading) {
            mainBinding.libUserPersonalIntegralDetailCommitLoading.visibility = View.VISIBLE
            mainBinding.libUserPersonalIntegralDetailCommitLoading.setAnimation("book_flipping_green.json")
            mainBinding.libUserPersonalIntegralDetailCommitLoading.repeatCount = Animation.INFINITE
            mainBinding.libUserPersonalIntegralDetailCommitLoading.playAnimation()
        } else {
            mainBinding.libUserPersonalIntegralDetailCommitLoading.pauseAnimation()
            mainBinding.libUserPersonalIntegralDetailCommitLoading.visibility = View.GONE
        }
    }
}