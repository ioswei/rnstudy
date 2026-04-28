package com.sisyphe.market.activity.view

import android.app.Activity
import android.content.Context
import android.graphics.Color
import android.util.AttributeSet
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.WindowManager
import android.widget.PopupWindow
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.pocket.doraemon.realScreenHeight
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.CenterLayoutManager
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.gaea.entity.FilterCodeEntity
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.view.adapter.ProductCommonFilterBarCategoryAdapter
import com.sisyphe.market.activity.view.adapter.ProductCommonFilterBarSortAdapter
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonFilterBarBinding
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonFilterBarCategoryPopwindowBinding
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonFilterBarMorePopwindowBinding
import com.sisyphe.mobile.databinding.LibMarketLayoutProductCommonFilterBarSortPopwindowBinding
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.AndroidEntryPoint


/**
 * 商品列表筛选过滤工具栏
 */
@AndroidEntryPoint
class ProductCommonFilterBarView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {
    private var parentActivity: Activity? = null
    private lateinit var commitBlock: (ProductCommonFilterBarSort, MutableList<String?>, MutableList<FilterCodeEntity>, MarketCategoryBean?) -> Unit

    /**
     * 分类
     */
    private var mCategoryBeans: MutableList<MarketCategoryBean> = mutableListOf()

    /**
     * 排序
     */
    private var sortBeans: MutableList<ProductCommonFilterBarSort> = mutableListOf()

    /**
     * 固定筛选（标签）
     */
    var fixedFilterBeans: MutableList<FilterCodeEntity> = mutableListOf()

    private var currentProductType = ProductType.CATEGORY

    /**
     * 当前选中排序值
     */
    private var currentSort: ProductCommonFilterBarSort = ProductCommonFilterBarSort.SORT_DEFAULT

    /**
     * 当前选中分类
     */
    private var currentCategory: MarketCategoryBean? = null

    /**
     * 区间价格
     */
    private var currentPrice = mutableListOf<String?>()

    /**
     * 筛选固定标签
     */
    private var currentFilterCode = mutableListOf<FilterCodeEntity>()

    private var mPopupWindow2Category: PopupWindow? = null
    private var mPopupWindow2Sort: PopupWindow? = null
    private var mPopupWindow2More: PopupWindow? = null

    private var mWindowSortBinding: LibMarketLayoutProductCommonFilterBarSortPopwindowBinding? =
        null
    private var mWindowMoreBinding: LibMarketLayoutProductCommonFilterBarMorePopwindowBinding? =
        null

    private val mSortAdapter by lazy {
        ProductCommonFilterBarSortAdapter(
            block = {
                mPopupWindow2Sort?.dismiss()
                currentSort = it
                binding.libMarketLayoutProductCommonFilterBarSortName.text = it.alias

                // 排序请求
                commitBlock.invoke(currentSort, currentPrice, currentFilterCode, currentCategory)
            }
        )
    }

    private val mCategoryAdapter by lazy {
        ProductCommonFilterBarCategoryAdapter(
            block = {
                mPopupWindow2Category?.dismiss()
                currentCategory = it
                binding.libMarketLayoutProductCommonFilterBarCategoryName.text = it.categoryName

                // 排序请求
                commitBlock.invoke(currentSort, currentPrice, currentFilterCode, currentCategory)
            }
        )
    }

    private val binding: LibMarketLayoutProductCommonFilterBarBinding =
        LibMarketLayoutProductCommonFilterBarBinding.inflate(
            LayoutInflater.from(context),
            this,
            true
        )

    init {
        initSortBeans()
    }

    fun updateCategory(beans: MutableList<MarketCategoryBean>, isReset: Boolean) {
        mCategoryBeans = beans
        mCategoryAdapter.setAllData(mCategoryBeans)
        if (currentProductType == ProductType.CATEGORY && mCategoryBeans.size == 0) {
            binding.libMarketLayoutProductCommonFilterBarCategory.visibility = GONE
            currentCategory = null
        } else if (currentProductType == ProductType.CATEGORY && mCategoryBeans.size > 0) {
            binding.libMarketLayoutProductCommonFilterBarCategory.visibility = VISIBLE
        } else {
            binding.libMarketLayoutProductCommonFilterBarCategory.visibility = GONE
            currentCategory = null
        }

        binding.libMarketLayoutProductCommonFilterBarCategoryName.text =
            if (mCategoryBeans.size > 0) {
                mCategoryBeans[0].categoryName
            } else {
                "全部分类"
            }

        if (isReset) {
            reset()
        }

        requestLayout()
    }

    fun initBar(
        activity: Activity,
        categoryBeans: MutableList<MarketCategoryBean>,
        productType: ProductType,
        block: (ProductCommonFilterBarSort, MutableList<String?>, MutableList<FilterCodeEntity>, MarketCategoryBean?) -> Unit
    ) {
        this.currentProductType = productType
        this.parentActivity = activity
        this.mCategoryBeans = categoryBeans
        this.commitBlock = block

        binding.libMarketLayoutProductCommonFilterBarCategoryName.apply {
            //解决第一次没有选中时默认选中全部
            var isHasSelect = false
            categoryBeans.forEach {
                if (it.isSelect) {
                    isHasSelect = true
                    text = it.categoryName
                }
            }
            if (!isHasSelect && categoryBeans.size > 0) {
                val selectStatus=categoryBeans[0].categoryCode == "-1"
                categoryBeans[0].isSelect = selectStatus
                //如果设置选中了第一个item，那么对应文案也需要修改
                if(selectStatus){
                    text=categoryBeans[0].categoryName
                }
            }
        }

        if (productType == ProductType.GROUP) {
            binding.libMarketLayoutProductCommonFilterBarCategory.visibility = GONE
        } else if (productType == ProductType.CATEGORY && categoryBeans.size == 0) {
            binding.libMarketLayoutProductCommonFilterBarCategory.visibility = GONE
        } else {
            binding.libMarketLayoutProductCommonFilterBarCategory.visibility = VISIBLE
        }

        categoryBeans.forEach {
            if (it.isSelect) {
                currentCategory = it
            }
        }

        // 商品列表通用筛选器
        binding.libMarketLayoutProductCommonFilterBarCategory.setRepeatClickListener {
            //分类按钮下侧弹窗popwindow
            showCategoryPopWindow(binding.libMarketLayoutProductCommonFilterBarCategory)
        }
        binding.libMarketLayoutProductCommonFilterBarSort.setRepeatClickListener {
            //排序按钮下侧弹窗popwindow
            showSortPopWindow(
                binding.libMarketLayoutProductCommonFilterBarSort,
                productType,
                categoryBeans
            )
        }
        binding.libMarketLayoutProductCommonFilterBarMore.setRepeatClickListener {
            //更多-右侧抽屉滑出
            showMorePopWindow(this)
        }
    }

    /**
     * 分类筛选菜单
     */
    private fun showCategoryPopWindow(view: View) {
        var mWindowBinding: LibMarketLayoutProductCommonFilterBarCategoryPopwindowBinding? = null
        if (mPopupWindow2Category == null) {
            mWindowBinding =
                LibMarketLayoutProductCommonFilterBarCategoryPopwindowBinding.inflate(
                    LayoutInflater.from(parentActivity),
                    null,
                    false
                )

            val showCount = if (mCategoryBeans.size > 5) {
                5
            } else {
                mCategoryBeans.size
            }

            //上下padding值12dp、顶部三角12dp,40：item高度,showCount：item数量
            val height = (30 * showCount + 24).roundPx()
            //132:设计宽度， 16：左侧padding值
            val width = (132 + 16).roundPx()
            mPopupWindow2Category = PopupWindow(
                width,
                height
            )

            mPopupWindow2Category?.apply {
                setBackgroundDrawable(
                    ResourcesCompat.getDrawable(
                        resources,
                        android.R.color.transparent,
                        null
                    )
                )
                setOnDismissListener { setBackgroundAlpha(1f) }
                contentView = mWindowBinding.root
                isOutsideTouchable = true
                isFocusable = true

                val w = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                val h = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                mWindowBinding.root.measure(w, h)

                mWindowBinding.libMarketLayoutProductCommonFilterBarCategoryPopwindowRecyclerView.apply {
                    //layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
                    layoutManager = CenterLayoutManager(context, RecyclerView.VERTICAL, false)
                    adapter = mCategoryAdapter
                }
            }
        }

        val showCount = if (mCategoryBeans.size > 5) {
            5
        } else {
            mCategoryBeans.size
        }
        //上下padding值12dp、顶部三角12dp,40：item高度,showCount：item数量
        val height = (30 * showCount + 24).roundPx()
        //132:设计宽度， 16：左侧padding值
        val width = (132 + 16).roundPx()
        mPopupWindow2Category.apply {
            this?.width = width
            this?.height = height
        }

        mCategoryAdapter.setAllData(mCategoryBeans)
        mCategoryAdapter.setCurrentSelect(currentCategory)
        mWindowBinding?.libMarketLayoutProductCommonFilterBarCategoryPopwindowRecyclerView?.scrollToPosition(
            mCategoryBeans.indexOfLast { it.isSelect })

        mPopupWindow2Category?.showAsDropDown(view, 0, (-8).roundPx())
        setBackgroundAlpha(0.6f)
    }

    /**
     * 排序筛选菜单
     */
    private fun showSortPopWindow(
        view: View,
        productType: ProductType,
        categoryBeans: MutableList<MarketCategoryBean>
    ) {
        if (mPopupWindow2Sort == null) {
            if (mWindowSortBinding == null) {
                mWindowSortBinding =
                    LibMarketLayoutProductCommonFilterBarSortPopwindowBinding.inflate(
                        LayoutInflater.from(parentActivity),
                        null,
                        false
                    )
            }

            //上下padding值12dp、顶部三角12dp,30：item高度,4：item数量
            val height = (30 * 4 + 24).roundPx()
            mPopupWindow2Sort = PopupWindow(
                132.roundPx(),
                height
            )

            mPopupWindow2Sort?.apply {
                setBackgroundDrawable(
                    ResourcesCompat.getDrawable(
                        resources,
                        android.R.color.transparent,
                        null
                    )
                )
                setOnDismissListener { setBackgroundAlpha(1f) }
                contentView = mWindowSortBinding?.root
                isOutsideTouchable = true
                isFocusable = true

                val w = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                val h = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                mWindowSortBinding?.root?.measure(w, h)
            }

            mWindowSortBinding?.libMarketLayoutProductCommonFilterBarSortPopwindowRecyclerView?.apply {
                layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
                adapter = mSortAdapter
            }
        }
        mSortAdapter.initSortBeans()
        mSortAdapter.setCurrentSelect(currentSort)

        val offsetX =
            if (binding.libMarketLayoutProductCommonFilterBarCategory.visibility == View.GONE) {
                screenWidth / 12
            } else {
                0
            }

        mPopupWindow2Sort?.showAsDropDown(view, offsetX, (-8).roundPx())
        setBackgroundAlpha(0.6f)
    }

    private fun reset() {
        /**
         * 当前选中排序值
         */
        currentSort = ProductCommonFilterBarSort.SORT_DEFAULT

        /**
         * 区间价格
         */
        currentPrice = mutableListOf()

        /**
         * 筛选固定标签
         */
        currentFilterCode = mutableListOf()

        //重置排序
        mSortAdapter.setCurrentSelect(ProductCommonFilterBarSort.SORT_DEFAULT)
        binding.libMarketLayoutProductCommonFilterBarSortName.text =
            ProductCommonFilterBarSort.SORT_DEFAULT.alias
        //重置更多筛选
        mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed?.reset()
        binding.libMarketLayoutProductCommonFilterBarMoreName.setTextColor(Color.parseColor("#7A7A7A"))
    }


    /**
     * 更多筛选菜单
     */
    private fun showMorePopWindow(view: View) {
        if (mPopupWindow2More == null) {
            if (mWindowMoreBinding == null) {
                mWindowMoreBinding =
                    LibMarketLayoutProductCommonFilterBarMorePopwindowBinding.inflate(
                        LayoutInflater.from(parentActivity),
                        null,
                        false
                    )
            }

            mPopupWindow2More = PopupWindow(
                screenWidth,
                context.realScreenHeight()
            )

            mPopupWindow2More?.apply {
                animationStyle = R.style.lib_market_AnimationLeftFade
                isClippingEnabled = false
                isFocusable = true
                setBackgroundDrawable(
                    ResourcesCompat.getDrawable(
                        resources,
                        android.R.color.transparent,
                        null
                    )
                )
                setOnDismissListener { setBackgroundAlpha(1f) }
                contentView = mWindowMoreBinding?.root
                isOutsideTouchable = true

                val w = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                val h = MeasureSpec.makeMeasureSpec(0, MeasureSpec.UNSPECIFIED)
                mWindowMoreBinding?.root?.measure(w, h)
                mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowContainerReset?.setRepeatClickListener {
                    //重置
                    mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed?.reset()
                }
                mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowContainerCommit?.setRepeatClickListener {
                    //提交筛选
                    dealFixedShowData(mWindowMoreBinding!!)
                }

                mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowLeftEmpty?.setRepeatClickListener {
                    //相当于确认事件
                    dealFixedShowData(mWindowMoreBinding!!)
                }
            }
            mWindowMoreBinding?.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed?.setFixedFilterData(
                fixedFilterBeans
            )
        }

        mPopupWindow2More?.showAtLocation(view, Gravity.TOP, 0, 0)
        setBackgroundAlpha(0.4f)
    }

    private fun dealFixedShowData(mWindowBinding: LibMarketLayoutProductCommonFilterBarMorePopwindowBinding) {
        //提交筛选
        val price =
            mWindowBinding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed.getPrice()
        val filterCodeBeans =
            mWindowBinding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed.getFilter()

        if ((price.filterNotNull().isNotEmpty()) || filterCodeBeans.size > 0) {
            binding.libMarketLayoutProductCommonFilterBarMoreName.setTextColor(Color.parseColor("#D7A462"))
        } else {
            binding.libMarketLayoutProductCommonFilterBarMoreName.setTextColor(Color.parseColor("#7A7A7A"))
        }

        //校正金额显示
        mWindowBinding.libMarketLayoutProductCommonFilterBarMorePopwindowContainerFixed.checkPriceShow()

        currentPrice = price
        currentFilterCode = filterCodeBeans

        // 价格和筛选请求
        commitBlock.invoke(
            currentSort,
            currentPrice,
            currentFilterCode,
            currentCategory
        )
        mPopupWindow2More?.dismiss()
    }


    /**
     * 设置页面的透明度
     * @param bgAlpha 1表示不透明
     */
    private fun setBackgroundAlpha(bgAlpha: Float) {
        val lp = parentActivity?.window?.attributes
        lp?.alpha = bgAlpha
        if (bgAlpha == 1f) {
            //不移除该Flag的话,在有视频的页面上的视频会出现黑屏
            parentActivity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        } else {
            //主要解决在华为手机上半透明效果无效
            parentActivity?.window?.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
        parentActivity?.window?.attributes = lp
    }

    fun setFixedFilterCode(fixedFilterBeans: MutableList<FilterCodeEntity>) {
        this.fixedFilterBeans = fixedFilterBeans
    }

    /**
     * 初始化排序
     */
    private fun initSortBeans() {
        sortBeans.clear()

        sortBeans.add(ProductCommonFilterBarSort.SORT_DEFAULT)
        sortBeans.add(ProductCommonFilterBarSort.SORT_ORDER_ASC)
        sortBeans.add(ProductCommonFilterBarSort.SORT_ORDER_REVERSE)
        sortBeans.add(ProductCommonFilterBarSort.SORT_SALE_REVERSE)
    }


    /**
     * 排序筛选
     */
    enum class ProductCommonFilterBarSort(
        val index: Int,
        val code: String,
        val alias: String,
        var isSelect: Boolean
    ) {
        SORT_DEFAULT(index = 0, code = "", alias = "默认排序", isSelect = true),
        SORT_ORDER_ASC(index = 1, code = "", alias = "价格由低到高", isSelect = false),
        SORT_ORDER_REVERSE(index = 2, code = "", alias = "价格由高到低", isSelect = false),
        SORT_SALE_REVERSE(index = 3, code = "", alias = "销量由高到低", isSelect = false),
    }

    enum class ProductType(
        /**
         * 序号
         */
        val index: Int,
        /**
         * 类型：0：图书，1：文创
         */
        val type: Int,
        /**
         * 名称
         */
        val alias: String,
    ) {
        GROUP(index = 0, type = 0, alias = "商品组"),
        CATEGORY(index = 1, type = 1, alias = "分类"),
    }
}