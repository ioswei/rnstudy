package com.sisyphe.user.activity.integral.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.pocket.doraemon.statusBarHeight
import com.poseidon.Poseidon
import com.sisyphe.framework.Cache
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkCommonBlankLayoutBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.framework.manager.YearJudgmentManage
import com.sisyphe.framework.utils.NumericalCovertUtil
import com.sisyphe.framework.view.CenterLayoutManager
import com.sisyphe.gaea.pojo.response.IntegralCategoryResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralItemEmptyBinding
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralItemProductBinding
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralItemTitleBinding
import com.sisyphe.mobile.databinding.LibUserAdapterPersonalIntegralItemValBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.user.activity.integral.bean.IntegralActionBean
import com.sisyphe.user.activity.integral.bean.IntegralEmptyBean
import com.sisyphe.user.activity.integral.bean.IntegralProductBean
import com.sisyphe.user.activity.integral.bean.IntegralTitleBean
import com.sisyphe.user.activity.integral.bean.IntegralValBean
import com.sisyphe.user.activity.integral.view.IntegralActionBannerView
import com.sisyphe.user.activity.integral.view.ShoppingBagDialogFragment
import com.sisyphe.user.activity.integral.view.ShoppingBagDialogFragment.OnHideListener
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

/**
 * 我的积分（1、积分概要；2、积分抽奖-预留；3、积分兑换-grid）
 */
class PersonalIntegralAdapter @Inject constructor() :
    RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var pageTitleStatusHeight = 0

    /**
     * 空页面（积分兑换列表未空）高度计算
     */
    private var valViewHeight = 0

    //列表对象
    private var arrayList: MutableList<Any> = mutableListOf()

    //用户积分
    private var valBean: IntegralValBean? = null

    //活动对象列表
    private var actions = mutableListOf<IntegralActionBean>()

    //兑换商品列表
    private var products = mutableListOf<IntegralProductBean>()
    private var context: Context? = null

    //有效积分
    private var myIntegralNumVal = 0.0

    //当前赛选筛选
    private var currentScreenSortEnum: ScreenSort? = ScreenSort.Normal

    //筛选监听器
    private var mOnClickListener: ScreenSortClickListener? = null

    private var mCategoryAdapter = PersonalIntegralCategoryAdapter()

    private var shoppingBagCount = 0

    private var onHideListener: OnIntegralChangeHideListener? = null

    private var onSignInClickListener: () -> Unit = {}

    fun setOnSignInClick(onSignInCLick: () -> Unit) {
        this.onSignInClickListener = onSignInCLick
    }

    fun setPageTitleStatusHeight(height: Int) {
        pageTitleStatusHeight = height
    }

    /**
     * 设置筛选监听
     */
    fun setScreenSortClickListener(listener: ScreenSortClickListener) {
        mOnClickListener = listener
    }

    fun getCurrentScreenSort(): ScreenSort? {
        return currentScreenSortEnum
    }

    //用于StaggeredGridLayoutManager部分item填充满全屏
    override fun onViewAttachedToWindow(holder: RecyclerView.ViewHolder) {
        super.onViewAttachedToWindow(holder)
        val itemType = getItemViewType(holder.layoutPosition)
        if (itemType != TYPE_INTEGRAL_PRODUCT) {
            val lp = holder.itemView.layoutParams
            if (lp != null && lp is StaggeredGridLayoutManager.LayoutParams) {
                lp.isFullSpan = true
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        context = parent.context
        when (viewType) {
            //空数据
            TYPE_INTEGRAL_EMPTY -> {
                val itemEmptyBinding = LibUserAdapterPersonalIntegralItemEmptyBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                return IntegralEmptyViewHolder(itemEmptyBinding)
            }

            //积分顶部
            TYPE_INTEGRAL_VAL -> {
                val itemValBinding = LibUserAdapterPersonalIntegralItemValBinding.inflate(
                    LayoutInflater.from(parent.context),
                    parent,
                    false
                )
                return IntegralValViewHolder(itemValBinding)
            }
            //积分兑换和积分抽奖
            TYPE_INTEGRAL_TITLE -> {
                val itemTitleBinding = LibUserAdapterPersonalIntegralItemTitleBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                return IntegralTitleViewHolder(itemTitleBinding)
            }

            //用户banner
            TYPE_INTEGRAL_ACTION -> {
                return IntegralActionViewHolder(IntegralActionBannerView(parent.context))
            }
            //grid 数据流
            TYPE_INTEGRAL_PRODUCT -> {
                val itemProductBinding = LibUserAdapterPersonalIntegralItemProductBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                return ViewHolder(itemProductBinding)
            }

            else -> {
                val itemBlankBinding = LibFrameworkCommonBlankLayoutBinding.inflate(
                    LayoutInflater.from(parent.context), parent, false
                )
                return BlankViewHolder(itemBlankBinding)
            }
        }
    }

    @SuppressLint("Range")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        when (holder) {
            is IntegralEmptyViewHolder -> {
                //积分兑换列表为空（占位）
                val heightVal = screenHeight - valViewHeight - statusBarHeight() - valViewHeight / 2
                val layoutParams =
                    ConstraintLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, heightVal)
                holder.itemView.layoutParams = layoutParams
            }

            //顶部数据
            is IntegralValViewHolder -> {
                if (pageTitleStatusHeight > 0) {
                    holder.binding.libUserAdapterPersonalIntegralItemValRoot.setPadding(
                        0,
                        pageTitleStatusHeight,
                        0,
                        0
                    )
                }

                if (YearJudgmentManage.isNewYear) {
                    holder.binding.libUserPersonalIntegralDetailListPunchIn.visibility = View.VISIBLE
                } else {
                    holder.binding.libUserPersonalIntegralDetailListPunchIn.visibility = View.GONE
                }


                //积分值
                val valBean = bean as IntegralValBean
                val ineffectiveIntegralNum = valBean.ineffectiveIntegralNum
                val expireIntegralDate = valBean.expireIntegralDate?.let { dateConvert(it) }
                val expireIntegralNum = valBean.expireIntegralNum
                val isShowNotify2Expire =
                    Poseidon.getBoolean(CommonConstant.SpKey.INTEGRAL_EXPIRE_NOTIFY_SHOW, true)

                if (expireIntegralNum != 0.0 && isShowNotify2Expire) {
                    holder.binding.libUserPersonalIntegralNotifyTxt.text = String.format(
                        Locale.CHINA,
                        "%.2f积分%s将过期，请注意使用哦～",
                        expireIntegralNum,
                        expireIntegralDate
                    )
                    holder.binding.libUserPersonalIntegralNotifyView.visibility = View.VISIBLE
                } else {
                    holder.binding.libUserPersonalIntegralNotifyView.visibility = View.GONE
                }

                holder.binding.libUserAdapterPersonalIntegralItemVal.text =
                    String.format(Locale.CHINA, "%.2f", valBean.integralNum)
                if (0.0 == ineffectiveIntegralNum) {
                    holder.binding.libUserAdapterPersonalIntegralItemIneffective.visibility =
                        View.GONE
                } else {
                    holder.binding.libUserAdapterPersonalIntegralItemIneffective.visibility =
                        View.VISIBLE
                    holder.binding.libUserAdapterPersonalIntegralItemIneffective.text =
                        String.format(Locale.CHINA, "含待生效%.2f积分", ineffectiveIntegralNum)
                }

                val wrapContent = ViewGroup.LayoutParams.WRAP_CONTENT
                val w = View.MeasureSpec.makeMeasureSpec(screenWidth, View.MeasureSpec.EXACTLY)
                val h = View.MeasureSpec.makeMeasureSpec(wrapContent, View.MeasureSpec.AT_MOST)
                holder.itemView.measure(w, h)
                valViewHeight = holder.itemView.measuredHeight

                holder.binding.libUserPersonalIntegralNotifyView.setRepeatClickListener {
                    holder.binding.libUserPersonalIntegralNotifyView.visibility = View.GONE
                    val currentMillis = System.currentTimeMillis()
                    val millisUid = currentMillis.toString() + "," + Cache.userInfo?.userCode
                    Poseidon.putString(CommonConstant.SpKey.INTEGRAL_EXPIRE_TIME, millisUid)
                }
                holder.binding.libUserAdapterPersonalIntegralItemValView.setRepeatClickListener {
                    // 跳转积分明细(UI验收要求)
                    ARouter.getInstance().build(Router.ActivityScope.vipIntegralList)
                        .navigation()
                }
                holder.binding.libUserPersonalIntegralDetailList.setRepeatClickListener {
                    // 跳转积分明细
                    ARouter.getInstance().build(Router.ActivityScope.vipIntegralList)
                        .navigation()
                }
                holder.binding.libUserPersonalIntegralDetailListPunchIn.setRepeatClickListener {
                    onSignInClickListener()
                }
                holder.binding.libUserPersonalIntegralRecordConversion.setRepeatClickListener {
                    // 跳转兑换记录
                    ARouter.getInstance().build(Router.ActivityScope.vipIntegralRecordConversion)
                        .withDouble(CommonConstant.BundleKey.INTEGRAL_MY_VAL, myIntegralNumVal)
                        .navigation()
                }
            }

            is IntegralTitleViewHolder -> {
                //标题
                val titleBean = bean as IntegralTitleBean
                val titleName = titleBean.titleName
                val showNotify = titleBean.showNotify
                holder.binding.libUserAdapterPersonalIntegralItemTitle.text = titleName
                holder.binding.libUserAdapterPersonalIntegralItemTitleShoppingCart.setCount(
                    shoppingBagCount
                )
                if (showNotify) {
                    holder.binding.libUserAdapterPersonalIntegralItemTitleTopView.visibility =
                        View.VISIBLE
                    holder.binding.libUserAdapterPersonalIntegralItemTitleNotify.visibility =
                        View.VISIBLE
                    holder.binding.libUserAdapterPersonalIntegralItemTitleScreen.visibility =
                        View.VISIBLE
                    holder.binding.libUserAdapterPersonalIntegralItemTitleScreenSort.text =
                        currentScreenSortEnum?.itemVal
                    holder.binding.libUserAdapterPersonalIntegralItemTitleCategoryRecyclerView.visibility =
                        View.VISIBLE
                    holder.binding.libUserAdapterPersonalIntegralItemTitleCategoryDivLine.visibility =
                        View.VISIBLE
                    holder.binding.libUserAdapterPersonalIntegralItemTitleShoppingBagParent.visibility =
                        View.VISIBLE
                } else {
                    holder.binding.libUserAdapterPersonalIntegralItemTitleTopView.visibility =
                        View.GONE
                    holder.binding.libUserAdapterPersonalIntegralItemTitleShoppingBagParent.visibility =
                        View.GONE
                    holder.binding.libUserAdapterPersonalIntegralItemTitleNotify.visibility =
                        View.GONE
                    holder.binding.libUserAdapterPersonalIntegralItemTitleScreen.visibility =
                        View.GONE
                    holder.binding.libUserAdapterPersonalIntegralItemTitleCategoryRecyclerView.visibility =
                        View.GONE
                    holder.binding.libUserAdapterPersonalIntegralItemTitleCategoryDivLine.visibility =
                        View.GONE
                }

                //购物袋点击
                holder.binding.libUserAdapterPersonalIntegralItemTitleShoppingBagParent.setRepeatClickListener {
                    ShoppingBagDialogFragment().open(
                        (context as AppCompatActivity).supportFragmentManager,
                        object : OnHideListener {
                            override fun onHide() {
                                onHideListener?.onHide()
                            }
                        })
                }

                holder.binding.libUserAdapterPersonalIntegralItemTitleJustStock.apply {
                    setRepeatClickListener {
                        isSelected = !isSelected
                        mOnClickListener?.onJustStock(isSelected)
                    }
                }
                holder.binding.libUserAdapterPersonalIntegralItemTitleScreenSort.setRepeatClickListener {
                    mOnClickListener?.onScreenSort(
                        view = holder.binding.libUserAdapterPersonalIntegralItemTitleScreenSort,
                        position = position
                    )
                }
                if (holder.binding.libUserAdapterPersonalIntegralItemTitleCategoryRecyclerView.adapter == null) {
                    holder.binding.libUserAdapterPersonalIntegralItemTitleCategoryRecyclerView.apply {
                        layoutManager = CenterLayoutManager(context, RecyclerView.HORIZONTAL, false)
                        adapter = mCategoryAdapter
                    }
                }
                mCategoryAdapter.clickBlock = { entity, position ->
                    mOnClickListener?.onCategorySwitch(entity, position)
                    (holder.binding.libUserAdapterPersonalIntegralItemTitleCategoryRecyclerView.layoutManager as CenterLayoutManager)
                        .smoothScrollToPosition(
                            holder.binding.libUserAdapterPersonalIntegralItemTitleCategoryRecyclerView,
                            RecyclerView.State(),
                            position
                        )
                }
            }

            is IntegralActionViewHolder -> {
                //活动
                val bannerActionBean = bean as IntegralActionBean
                holder.bannerView.updateBanner(bannerActionBean)
            }

            is ViewHolder -> {
                //兑换商品(暂未开发-待产品产出)
                /*
                //处理间距
                val otherSize = arrayList.size - products.size
                val currentPosition = position - otherSize
                if (currentPosition % 2 != 0) {
                    holder.itemView.setPadding(3.roundPx(), 8.roundPx(), 11.roundPx(), 0)
                } else {
                    holder.itemView.setPadding(11.roundPx(), 8.roundPx(), 3.roundPx(), 0)
                }
                 */
                //处理内容
                val productBean = bean as IntegralProductBean
                val imageUrl = productBean.coverImageUrl
                val integralNum = NumericalCovertUtil.dealDecimalAndIntegerString2Double(
                    double = productBean.integralVal?.toDouble() ?: 0.0,
                    decimalNum = 2,
                    isZeroRetainDecimal = false
                )
                val titleName = productBean.titleName
                val isFinish = productBean.isFinish

                holder.binding.libUserAdapterPersonalIntegralItemProductIntegralVal.text =
                    String.format("%s积分", integralNum)

                holder.binding.libUserAdapterPersonalIntegralItemProductName.text = titleName

                holder.binding.libUserAdapterPersonalIntegralItemProductName.setTextColor(
                    Color.parseColor(
                        "#000000"
                    )
                )
                holder.binding.libUserAdapterPersonalIntegralItemProductIntegralVal.setTextColor(
                    Color.parseColor(
                        "#D7A462"
                    )
                )

                holder.binding.libUserAdapterPersonalIntegralItemProductFinishIco.visibility =
                    View.GONE

                holder.binding.libUserAdapterPersonalIntegralItemProductImage.loadSrcImage(
                    url = imageUrl ?: "",
                    placeResource = R.mipmap.lib_framework_pld_banner_square,
                    errorResource = R.mipmap.lib_framework_pld_banner_square,
                )

                if (isFinish == true) {
                    holder.binding.libUserAdapterPersonalIntegralItemProductName.setTextColor(
                        Color.parseColor(
                            "#4D000000"
                        )
                    )
                    holder.binding.libUserAdapterPersonalIntegralItemProductIntegralVal.setTextColor(
                        Color.parseColor("#4DD7A462")
                    )

                    holder.binding.libUserAdapterPersonalIntegralItemProductFinishIco.visibility =
                        View.VISIBLE
                }
                holder.itemView.setRepeatClickListener {
                    val code = productBean.productCode
                    val type = productBean.productType
                    val ruleId = productBean.ruleId
                    ARouter.getInstance().build(Router.ActivityScope.vipIntegralCouponDetail)
                        .withString(CommonConstant.BundleKey.INTEGRAL_PRODUCT_CODE, code)
                        .withString(CommonConstant.BundleKey.INTEGRAL_PRODUCT_NAME, titleName)
                        .withString(CommonConstant.BundleKey.INTEGRAL_PRODUCT_TYPE, type)
                        .withString(CommonConstant.BundleKey.INTEGRAL_PRODUCT_RULEID, ruleId)
                        .withDouble(CommonConstant.BundleKey.INTEGRAL_MY_VAL, myIntegralNumVal)
                        .navigation()
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun getItemViewType(position: Int): Int {
        val beanType: Any? = when {
            position < 0 -> {
                null
            }

            arrayList.size > position -> {
                arrayList[position]
            }

            else -> {
                IntegralProductBean()
            }
        }

        val type = when (beanType) {
            is IntegralEmptyBean -> {
                TYPE_INTEGRAL_EMPTY
            }

            is IntegralValBean -> {
                TYPE_INTEGRAL_VAL
            }

            is IntegralTitleBean -> {
                TYPE_INTEGRAL_TITLE
            }

            is IntegralActionBean -> {
                TYPE_INTEGRAL_ACTION
            }

            is IntegralProductBean -> {
                TYPE_INTEGRAL_PRODUCT
            }

            else -> {
                TYPE_UNRECOGNIZED
            }
        }
        return type
    }

    fun clear() {
        this.arrayList.clear()
        this.products.clear()
        this.actions.clear()
    }

    /**
     * 置换方式添加更新
     */
    fun updateIntegralItem(integralVal: IntegralValBean?, isIngegralUpdate: Boolean = false) {
        if (this.arrayList.size == 0 && integralVal != null) {
            this.valBean = integralVal
            this.arrayList.add(integralVal)

            //this.notifyDataSetChanged()
        } else if (integralVal != null) {
            this.valBean = integralVal
            if (this.arrayList[0] is IntegralValBean) {
                this.arrayList.removeAt(0)
            }
            this.arrayList.add(0, integralVal)

            //this.notifyItemChanged(0)
        }
        if (isIngegralUpdate) {
            this.notifyItemChanged(0)
        } else {
            this.notifyDataSetChanged()
        }
    }

    /**
     * 插入购物袋
     */
    fun insertShoppingBagCount(count: Int) {
        shoppingBagCount = count
        this.notifyDataSetChanged()
    }

    /**
     * 更新分类数据
     */
    fun updateIntegralCategorySwitch(datas: MutableList<IntegralCategoryResponse.DataBean>?) {
        mCategoryAdapter.addAllData(datas ?: mutableListOf())
    }

    /**
     * 积分统计
     */
    private fun initIntegral(integralVal: IntegralValBean) {
        this.valBean = integralVal
        this.arrayList.add(integralVal)
    }

    /***
     * 积分抽奖
     */
    private fun initActions(actionBean: IntegralActionBean) {
        actions.clear()
        actions.add(actionBean)

        val integralTitle2ActionBean = IntegralTitleBean("积分抽奖", false)
        this.arrayList.add(integralTitle2ActionBean)
        this.arrayList.add(actionBean)
    }

    /**
     * 添加所有商品（第一次加载或刷新）
     */
    private fun initProducts(productList: MutableList<IntegralProductBean>?) {
        this.products.clear()
        if (productList != null) {
            this.products.addAll(productList)
        }
        //商品数据为空，添加空页面
        if (this.products.size == 0 && this.arrayList.size != 0) {
            val index = this.arrayList.size - 1
            val bean = this.arrayList[index]
            if (bean is IntegralEmptyBean) {
                this.arrayList.removeAt(index)
            }
        }

        this.arrayList.addAll(this.products)

        val totalCount = this.arrayList.size
        val productCount = this.products.size
        val index = totalCount - productCount

        val integralTitle2ProductBean = IntegralTitleBean("积分兑换", true)
        if (this.products.size > 0) {
            if (this.arrayList.size == 0) {
                this.arrayList.add(integralTitle2ProductBean)
            } else {
                this.arrayList.add(index, integralTitle2ProductBean)
            }
        } else {
            this.arrayList.add(integralTitle2ProductBean)
            val emptyBean = IntegralEmptyBean()
            this.arrayList.add(emptyBean)
        }
    }

    /**
     * 同步页面数据（初始化/更新）
     */
    fun syncData(
        integralVal: IntegralValBean?,
        actionBean: IntegralActionBean?,
        productList: MutableList<IntegralProductBean>?
    ) {
        this.arrayList.clear()

        integralVal?.let { initIntegral(it) }
        actionBean?.let { initActions(it) }
        initProducts(productList)

        this.notifyDataSetChanged()
    }

    /**
     * 追加商品
     */
    fun addItemProduct(productList: MutableList<IntegralProductBean>?) {
        if (productList != null) {
            val startIndex = this.arrayList.size
            val itemCount = productList.size

            this.products.addAll(productList)
            this.arrayList.addAll(productList)

            //解决StaggeredGridLayoutManager瀑布流加载分页后第一条留白问题
            notifyItemRangeChanged(startIndex, itemCount)
        }
    }

    /**
     * 切换筛选排序，更新兑换商品数据
     */
    fun update2SwitchSort(productList: MutableList<IntegralProductBean>?) {
        this.products.clear()
        this.arrayList.clear()

        valBean?.let { this.arrayList.add(it) }
        this.arrayList.add(IntegralTitleBean("积分活动", false))
        this.arrayList.addAll(actions)
        val productTitleCount =
            this.arrayList.filter { (it is IntegralTitleBean) && it.titleName == "积分兑换" }.size
        if (productTitleCount == 0) {
            this.arrayList.add(IntegralTitleBean("积分兑换", true))
        }

        productList?.let {
            this.products.addAll(it)
            this.arrayList.addAll(it)
        }
        notifyDataSetChanged()
    }

    /**
     * 更新筛选排序
     */
    fun updateScreenBar(screenSortEnum: ScreenSort) {
        this.currentScreenSortEnum = screenSortEnum
        notifyItemChanged(screenSortEnum.position)
    }

    fun setMyIntegralNum(integralVal: Double) {
        this.myIntegralNumVal = integralVal
    }

    fun getProducts(): MutableList<IntegralProductBean> {
        return this.products
    }

    /**
     * 时间格式转换
     */
    private fun dateConvert(dateStr: String): String {
        val simpleDateFormat = SimpleDateFormat("yyyy-MM-dd")//yyyy-MM-dd HH:mm:ss
        val date: Date = simpleDateFormat.parse(dateStr)
        val formatter = SimpleDateFormat("MM月dd日")
        return formatter.format(date)
    }

    /*
    fun isFullRow(position: Int): Int {
        val type = getItemViewType(position)
        return if (type == TYPE_INTEGRAL_PRODUCT) {
            1
        } else {
            2
        }
    }
    private fun dealEmpty() {
        if (products.size == 0 && actions.size == 0) {
            this.arrayList.clear()

            valBean?.let { this.arrayList.add(it) }

            val emptyBean = IntegralEmptyBean()
            this.arrayList.add(emptyBean)
        }
    }
     */

    //空白页
    inner class BlankViewHolder(var binding: LibFrameworkCommonBlankLayoutBinding) :
        RecyclerView.ViewHolder(binding.root)

    //空页面
    inner class IntegralEmptyViewHolder(var binding: LibUserAdapterPersonalIntegralItemEmptyBinding) :
        RecyclerView.ViewHolder(binding.root)

    //头部
    inner class IntegralValViewHolder(var binding: LibUserAdapterPersonalIntegralItemValBinding) :
        RecyclerView.ViewHolder(binding.root)

    //标题
    inner class IntegralTitleViewHolder(var binding: LibUserAdapterPersonalIntegralItemTitleBinding) :
        RecyclerView.ViewHolder(binding.root)

    //活动
    inner class IntegralActionViewHolder(var bannerView: IntegralActionBannerView) :
        RecyclerView.ViewHolder(bannerView)

    //券包
    inner class ViewHolder(var binding: LibUserAdapterPersonalIntegralItemProductBinding) :
        RecyclerView.ViewHolder(binding.root)

    interface ScreenSortClickListener {
        fun onCategorySwitch(entity: IntegralCategoryResponse.DataBean, position: Int)

        fun onScreenSort(view: View, position: Int)

        fun onJustStock(isJustStock: Boolean)
    }

    /**
     * 积分通用常量
     */
    companion object {
        /**
         * 无法识别
         */
        const val TYPE_UNRECOGNIZED = -2

        /**
         * 页面空（列表部分）
         */
        const val TYPE_INTEGRAL_EMPTY = -1

        /**
         * 顶部用户积分信息
         */
        const val TYPE_INTEGRAL_VAL = 0

        /**
         * 标题(活动、兑换商品)
         */
        const val TYPE_INTEGRAL_TITLE = 1

        /**
         * 活动
         */
        const val TYPE_INTEGRAL_ACTION = 2

        /**
         * 兑换商品
         */
        const val TYPE_INTEGRAL_PRODUCT = 3
    }

    /**
     * 筛选排序枚举
     */
    enum class ScreenSort(val id: Int, val itemVal: String, val params: String, var position: Int) {
        Normal(id = 0, itemVal = "默认排序", params = "INTEGRAL_BACKEND_CONFIG", position = 0),
        FromLowToHigh(
            id = 1,
            itemVal = "所需积分从低到高",
            params = "INTEGRAL_NUM_ASC",
            position = 0
        ),
        FromHighToLow(
            id = 2,
            itemVal = "所需积分从高到低",
            params = "INTEGRAL_NUM_DESC",
            position = 0
        ),
        InStockFirst(id = 3, itemVal = "有货优先", params = "STOCK_PRIORITY", position = 0)
    }

    fun setOnHideListener(onHideListener: OnIntegralChangeHideListener) {
        this.onHideListener = onHideListener
    }


    interface OnIntegralChangeHideListener {
        fun onHide()
    }

}