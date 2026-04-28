package com.sisyphe.market.activity

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.PopupWindow
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ChildrenHallViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.childrens.ThemeAgeTag2ChildrenCategoryResponse
import com.sisyphe.gaea.entity.childrens.ThemeCategory2ChildrenCategoryEntity
import com.sisyphe.gaea.pojo.market.request.ChildrenCategoryThemeTagRequest
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.adapter.MarketChildrenCategoryRightAdapter
import com.sisyphe.market.activity.adapter.MarketChildrenCategoryThemeLeftAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityChildrenCategoryBinding

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.zhy.view.flowlayout.FlowLayout
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Route(path = Router.ActivityScope.childrenCategoryActivity, name = "少儿(馆)分类")
@AndroidEntryPoint
class ChildrenCategoryActivity : AppCompatActivity() {
    private lateinit var mainBinding: LibMarketActivityChildrenCategoryBinding

    private var topCategoryPopupWindow: PopupWindow? = null

    private val childrenHallViewModel: ChildrenHallViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_CODE)
    @JvmField
    var categoryCurrentCode: String = "0"

    //当前选中年龄标签
    private var currentTag2Age: ThemeAgeTag2ChildrenCategoryResponse.AgeTagEntity? = null

    //当前选中主题分类
    private var currentTheme2Category: ThemeCategory2ChildrenCategoryEntity? = null

    //当前选中主题（一级）分类
    private var currentSelectedThemeCategoryIndex = -1

    //当前选中主题子（二级）分类
    private var currentSelectedThemeSubCategoryIndex = -1

    //当前选中主题子分类标签（三级分类）
    private var currentSelectedThemeSubCategoryTagIndex = -1

    //左侧类目（少儿主题（获取一级分类））Adapter
    private val leftThemeAdapter by lazy {
        MarketChildrenCategoryThemeLeftAdapter { position, item ->
            //查询二级分类
            currentTheme2Category = item

            requestThemeSubCategory(
                themeCategoryPosition = position,
                themeCategory = currentTheme2Category,
                ageTagCode = currentTag2Age?.ageTagCode ?: "",
                themeCategoryCode = currentTheme2Category?.categoryCode ?: ""
            )
        }
    }

    //右侧类目Adapter
    private val rightAdapter by lazy {
        MarketChildrenCategoryRightAdapter(this) { subCategoryBean, subCategoryTagBean, _, index, position, tagPosition, y ->
            currentSelectedThemeCategoryIndex = index
            currentSelectedThemeSubCategoryIndex = position
            currentSelectedThemeSubCategoryTagIndex = tagPosition

            ARouter.getInstance()
                .build(Router.ActivityScope.childrenCategoryProductListActivity)
                .withString(
                    CommonConstant.BundleKey.CHILDREN_CATEGORY_AGE_CODE,
                    currentTag2Age?.ageTagCode
                )
                .withString(
                    CommonConstant.BundleKey.CHILDREN_CATEGORY_THEME_CODE,
                    currentTheme2Category?.categoryCode
                )
                .withString(
                    CommonConstant.BundleKey.CHILDREN_CATEGORY_THEME_SUB_CODE,
                    subCategoryBean?.categoryCode
                )
                .withString(
                    CommonConstant.BundleKey.CHILDREN_CATEGORY_THEME_SUB_TAG_CODE,
                    subCategoryTagBean?.tagCode
                )
                .navigation()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibMarketActivityChildrenCategoryBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)
        ARouter.getInstance().inject(this)

        systemBarAppearance {
            statusBarColor(Color.WHITE)
            navigationBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }
        initView()
        dealFailed()
    }

    private fun initView() {
        mainBinding.libMarketActivityChildrenCategoryNavBack.setRepeatClickListener { finish() }
        with(mainBinding.libMarketActivityChildrenCategoryLeft) {
            layoutManager = LinearLayoutManager(this@ChildrenCategoryActivity)
            adapter = leftThemeAdapter
        }
        with(mainBinding.libMarketActivityChildrenCategoryCategoryRight) {
            layoutManager = LinearLayoutManager(this@ChildrenCategoryActivity)
            adapter = rightAdapter
        }
    }

    /**
     * 顶部分类处理展示逻辑
     */
    private fun logicAgeTag2ChildrenCategory(tagEntityList: MutableList<ThemeAgeTag2ChildrenCategoryResponse.AgeTagEntity>) {
        val ageTagEntityList = tagEntityList.apply {
            add(
                0,
                ThemeAgeTag2ChildrenCategoryResponse.AgeTagEntity(
                    ageTagCode = "",
                    ageTagName = "全部",
                    isSelect = true
                )
            )
        }
        mainBinding.libMarketActivityChildrenCategoryTopRadioGroup.removeAllViews()

        ageTagEntityList.forEachIndexed { index, tagEntity ->
            mainBinding.libMarketActivityChildrenCategoryTopRadioGroup.addView(
                RadioButton(this).apply {
                    /* 每个RadioButton必须设置一个唯一的ID 否则会出现RadioButton间无法互斥取消选中 */
                    id = tagEntity.hashCode()
                    layoutParams =
                        RadioGroup.LayoutParams(RadioGroup.LayoutParams.WRAP_CONTENT, 30f.roundPx())
                            .apply {
                                if (index == ageTagEntityList.size - 1) {
                                    setMargins(6f.roundPx(), 0, 85f.roundPx(), 0)
                                } else {
                                    setMargins(6f.roundPx(), 0, 6f.roundPx(), 0)
                                }
                            }
                    text = tagEntity.ageTagName
                    isChecked = if (tagEntity.isSelect) {
                        setTextColor(Color.parseColor("#9A5913"))
                        true
                    } else {
                        setTextColor(Color.parseColor("#7A7A7A"))
                        false
                    }
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                    setBackgroundResource(R.drawable.lib_market_product_category_bg_orange)
                    buttonDrawable = ColorDrawable(Color.TRANSPARENT)
                    setPadding(12f.roundPx(), 0, 12f.roundPx(), 0)
                    setOnCheckedChangeListener { buttonView, isChecked ->
                        buttonView.isChecked = isChecked
                        if (isChecked) {
                            //年龄标签选中处理
                            ageTagEntityList.filter { it.isSelect }
                                .forEach { it.isSelect = false }
                            tagEntity.isSelect = true
                            calculateView2TopCategory(view = buttonView)
                            buttonView.setTextColor(Color.parseColor("#9A5913"))
                            currentTag2Age = tagEntity
                            updateCategory2AgeTag()
                        } else {
                            buttonView.setTextColor(Color.parseColor("#7A7A7A"))
                        }
                    }
                }
            )
        }

        mainBinding.libMarketActivityChildrenCategoryTopFoldButtom.setRepeatClickListener {
            val tagTimeMillis = (mainBinding.libMarketActivityChildrenCategoryTopFoldButtom.tag ?: 0L) as Long

            if ((System.currentTimeMillis() - tagTimeMillis >= 100) && topCategoryPopupWindow == null) {
                topCategoryPopupWindow =
                    PopupWindow(
                        FlowLayout(this@ChildrenCategoryActivity).apply {
                            setBackgroundResource(R.drawable.lib_market_ic_product_category_popup_window_bg)
                            layoutParams = FrameLayout.LayoutParams(
                                FrameLayout.LayoutParams.MATCH_PARENT,
                                FrameLayout.LayoutParams.WRAP_CONTENT
                            ).apply {
                                setPadding(
                                    10f.roundPx(),
                                    8f.roundPx(),
                                    10f.roundPx(),
                                    16f.roundPx()
                                )
                            }
                            removeAllViews()
                            ageTagEntityList.forEachIndexed { index, tagEntity ->
                                addView(TextView(this@ChildrenCategoryActivity).apply {
                                    id = tagEntity.hashCode()
                                    layoutParams = RadioGroup.LayoutParams(
                                        RadioGroup.LayoutParams.WRAP_CONTENT,
                                        24f.roundPx()
                                    ).apply {
                                        setMargins(
                                            6f.roundPx(),
                                            8f.roundPx(),
                                            6f.roundPx(),
                                            8f.roundPx()
                                        )
                                    }
                                    text = tagEntity.ageTagName
                                    gravity = Gravity.CENTER
                                    if (tagEntity.isSelect) {
                                        setTextColor(Color.parseColor("#9A5913"))
                                        setBackgroundResource(R.drawable.lib_market_product_category_bg_orange_checked)
                                    } else {
                                        setTextColor(Color.parseColor("#7A7A7A"))
                                        setBackgroundResource(R.drawable.lib_market_product_category_bg_unchecked)
                                    }
                                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)

                                    setPadding(12f.roundPx(), 0, 12f.roundPx(), 0)

                                    setRepeatClickListener {
                                        ageTagEntityList.filter { it.isSelect }
                                            .forEach { it.isSelect = false }
                                        tagEntity.isSelect = true
                                        topCategoryPopupWindow?.dismiss()

                                        findRadioButton2TopCategory(index)
                                    }
                                })
                            }
                        }, screenWidth, (screenHeight * .4f).roundToInt()
                    ).apply {
                        isOutsideTouchable = true

                        mainBinding.libMarketActivityChildrenCategoryTopRadioGroupContainer.visibility =
                            View.INVISIBLE
                        mainBinding.libMarketActivityChildrenCategoryTopFoldButtomText.text =
                            "收起"
                        mainBinding.libMarketActivityChildrenCategoryTopFoldIndicator.setImageResource(
                            R.drawable.lib_framework_more_close_orange
                        )
                        showAsDropDown(mainBinding.libMarketActivityChildrenCategoryTopFoldButtomText)

                        setOnDismissListener {
                            topCategoryPopupWindow = null
                            mainBinding.libMarketActivityChildrenCategoryTopRadioGroupContainer.visibility =
                                View.VISIBLE
                            mainBinding.libMarketActivityChildrenCategoryTopFoldButtomText.text =
                                "展开"
                            mainBinding.libMarketActivityChildrenCategoryTopFoldIndicator.setImageResource(
                                R.drawable.lib_framework_more_open_orange
                            )

                            mainBinding.libMarketActivityChildrenCategoryTopFoldButtom.tag = System.currentTimeMillis()
                        }
                    }
            } else {
                topCategoryPopupWindow?.dismiss()
            }
        }
    }

    /**
     * 顶部分类控件处理
     */
    /**
     * 顶部分类控件处理
     */
    private fun findRadioButton2TopCategory(index: Int) {
        val view =
            mainBinding.libMarketActivityChildrenCategoryTopRadioGroup.getChildAt(index) as RadioButton
        view.isChecked = true
        calculateView2TopCategory(view)
    }

    /**
     * 计算顶部分类控件位置
     */
    /**
     * 计算顶部分类控件位置
     */
    private fun calculateView2TopCategory(view: View) {
        lifecycleScope.launch {
            val positionArr = intArrayOf(0, 0)
            view.getLocationInWindow(positionArr)

            val offset = (screenWidth - view.width) / 2 - positionArr[0]
            mainBinding.libMarketActivityChildrenCategoryTopRadioGroupContainer.smoothScrollBy(
                -offset,
                0
            )
        }
    }

    /**
     * 根据年龄重置更新分类数据
     */
    private fun updateCategory2AgeTag() {
//        currentSelectedThemeCategoryIndex = 0
        currentSelectedThemeSubCategoryIndex = 0
        currentSelectedThemeSubCategoryTagIndex = 0
        requestThemeSubCategory(
            themeCategoryPosition = 0,
            themeCategory = currentTheme2Category,
            ageTagCode = currentTag2Age?.ageTagCode ?: "",
            themeCategoryCode = currentTheme2Category?.categoryCode ?: ""
        )
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {//没有网络
            mainBinding.libMarketActivityChildrenCategoryFailed.setFailedType(FailedView.FAILED_NET)
            toast("网络不可用，请稍后再试")
        } else {//有网
            mainBinding.libMarketActivityChildrenCategoryFailed.setFailedType(FailedView.FAILED_NORMAL)
            syncRequest()
        }
    }

    private fun dealFailed() {
        mainBinding.libMarketActivityChildrenCategoryFailed.setRefreshShow(true)
        mainBinding.libMarketActivityChildrenCategoryFailed.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestRefresh()
            }

        })
        requestRefresh()
    }

    /**
     * 同步所有数据，解决分开请求频繁刷新导致页面跳动问题
     */
    private fun syncRequest() {
        /**
         * 请求年龄标签
         */
        val ageTag = lifecycleScope.async {
            with(childrenHallViewModel.getChildrenCategoryAgeTagWithoutSchedule()) {
                when (response) {
                    null -> {
                        null
                    }

                    else -> {
                        logicAgeTag2ChildrenCategory(response?.data ?: mutableListOf())
                        response?.data
                    }
                }
            }
        }

        /**
         * 请求少儿主题（获取一级分类）
         */
        val themeCategory = lifecycleScope.async {
            with(childrenHallViewModel.getChildrenCategoryThemeWithoutSchedule()) {
                when (response) {
                    null -> {
                        null
                    }

                    else -> {
                        leftThemeAdapter.insertData(response?.data ?: mutableListOf())
                        response?.data
                    }
                }
            }
        }

        lifecycleScope.launch {
            val ageTags = ageTag.await()
            val themeCategoryBeans = themeCategory.await()
            withContext(Dispatchers.Main) {
                val ageTagCode = if ((ageTags?.size ?: 0) > 0) {
                    ageTags?.get(0)?.ageTagCode ?: ""
                } else {
                    ""
                }
                val themeCategoryCode = if ((themeCategoryBeans?.size ?: 0) > 0) {
                    currentTheme2Category = themeCategoryBeans?.get(0)
                    themeCategoryBeans?.get(0)?.categoryCode ?: ""
                } else {
                    ""
                }
                requestThemeSubCategory(
                    themeCategoryPosition = 0,
                    themeCategory = currentTheme2Category,
                    ageTagCode = ageTagCode,
                    themeCategoryCode = themeCategoryCode
                )
            }
        }
    }

    /**
     * 请求少儿主题标签查询（根据一级分类和年龄标签）
     */
    private fun requestThemeSubCategory(
        themeCategoryPosition: Int,
        themeCategory: ThemeCategory2ChildrenCategoryEntity?,
        ageTagCode: String,
        themeCategoryCode: String
    ) {
        childrenHallViewModel.getChildrenCategoryThemeTag(
            ChildrenCategoryThemeTagRequest(
                ageTagCode = ageTagCode,
                childTopicCategoryCode = themeCategoryCode
            )
        ).observe(this) {
            if (it.response != null) {
                //顺利请求接口
                val themeSubCategoryBeans = it.response?.data ?: mutableListOf()
                if (themeSubCategoryBeans.size > 0) {
                    themeCategory?.let { themeBean ->
                        rightAdapter.insertData(
                            index = themeCategoryPosition,
                            echoThemeCategoryIndex = currentSelectedThemeCategoryIndex,
                            echoThemeSubCategoryIndex = currentSelectedThemeSubCategoryIndex,
                            echoThemeSubCategoryTagIndex = currentSelectedThemeSubCategoryTagIndex,
                            themeCategory = themeBean,
                            mList = themeSubCategoryBeans
                        )
                    }
                } else {
                    rightAdapter.insertData(
                        index = themeCategoryPosition,
                        echoThemeCategoryIndex = currentSelectedThemeCategoryIndex,
                        echoThemeSubCategoryIndex = currentSelectedThemeSubCategoryIndex,
                        echoThemeSubCategoryTagIndex = currentSelectedThemeSubCategoryTagIndex,
                        themeCategory = null,
                        mList = themeSubCategoryBeans
                    )
                }
            } else {
                toast(it.errorResponse?.errorMessage)
            }
        }
    }
}