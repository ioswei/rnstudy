package com.sisyphe.market.activity

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.workmanager.storage.MarketCategoryBean
import com.sisyphe.market.activity.adapter.MarketCategoryChildAdapter
import com.sisyphe.market.activity.adapter.MarketCategoryNavAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityAllCategoryListBinding
import com.sisyphe.market.viewModel.CategoryViewModel

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Route(path = Router.ActivityScope.allCategorys, name = "全部分类列表")
@AndroidEntryPoint
class MarketCategoryActivity : AppCompatActivity() {

    @Inject
    lateinit var categoryViewModel: CategoryViewModel

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_CODE)
    @JvmField
    var categoryCurrentCode: String = "0"

    @Autowired(name = CommonConstant.BundleKey.IS_CALLBACK)
    @JvmField
    var isCallback = false

    /**
     * 是否锚点
     */
    @Autowired(name = CommonConstant.BundleKey.DEAL_POINT)
    @JvmField
    var isPoint = true

    /**
     * 一级目录选中角标
     */
    private var firstCategoryPosition = 0

    /**
     * 一级目录选中名称
     */
    private var firstCategoryName = ""

    private var firstCategoryEntity: MarketCategoryBean? = null

    private var mCategoryBeans = mutableListOf<MarketCategoryBean>()

    lateinit var binding: LibMarketActivityAllCategoryListBinding

    private val allCategoryNavAdapter by lazy {
        MarketCategoryNavAdapter { position, item ->
            //查询二级分类
            allCategoryListAdapter.insertData(item.childList)
            firstCategoryPosition = position
            firstCategoryName = item.categoryName
            firstCategoryEntity = item
        }
    }

    private val allCategoryListAdapter by lazy {
        MarketCategoryChildAdapter(this) { childEntity, _, position, tagPosition, y ->
            var categoryName = childEntity?.categoryName ?: ""
            val categoryCode = childEntity?.categoryCode

            if (firstCategoryName.isNotEmpty() && categoryName != firstCategoryName) {
                categoryName = "${firstCategoryName}·${childEntity?.categoryName}"
            }
            if (categoryCode == "-1") {
                categoryCurrentCode = childEntity.parentCode
            } else if (categoryCode != null) {
                categoryCurrentCode = categoryCode
            }
            if (isCallback) {
                setResult(RESULT_OK, Intent().apply {
                    putExtras(Bundle().apply {
                        childEntity?.categoryName = categoryName
                        putString(CommonConstant.BundleKey.CATEGORY_CODE, categoryCurrentCode)
                        putString(CommonConstant.BundleKey.CATEGORY_NAME, childEntity?.categoryName)
                    })
                })
                onBackPressed()
            } else {
                ARouter.getInstance()
                    .build(Router.ActivityScope.productCategoryList)
                    .withString(CommonConstant.BundleKey.COME_FROM_INFO, Router.ActivityScope.allCategorys)
                    .withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, false)
                    .withString(CommonConstant.BundleKey.CATEGORY_CODE, categoryCurrentCode)
                    .withString(CommonConstant.BundleKey.CATEGORY_NAME, categoryName)
                    .navigation()
            }
            dealCategoryListWithTree()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityAllCategoryListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            statusBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            navigationBarColor(Color.TRANSPARENT)
        }

        ARouter.getInstance().inject(this)

        dealFailed()

        binding.libMarketActivityAllCategoryListNavBack.setOnClickListener {
            setResult(Activity.RESULT_CANCELED)

            onBackPressed()
        }

        with(binding.libMarketActivityAllCategoryListNavBar) {
            layoutManager = LinearLayoutManager(this@MarketCategoryActivity)
            adapter = allCategoryNavAdapter

            allCategoryNavAdapter.setBlockToScrollBy { y -> scrollCenter(y, true) }
        }

        with(binding.libMarketActivityAllCategoryListCategoryList) {
            layoutManager = LinearLayoutManager(this@MarketCategoryActivity)
            adapter = allCategoryListAdapter

            allCategoryListAdapter.setBlockToScrollBy { y -> scrollCenter(y, false) }
        }


    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        dealCategoryListWithTree()
    }

    private fun scrollCenter(y: Int, isParent: Boolean) {
        //在点击全部分类而非切换按钮时，这里是不能处理锚点的，从列表返回分类是锚点结果是不正确的，所以这里不做锚点处理
        if (!isPoint) {
            return
        }
        val diff = screenHeight - binding.libMarketActivityAllCategoryListNavBar.measuredHeight
        val screenHeight2Half = binding.libMarketActivityAllCategoryListNavBar.measuredHeight / 2
        val spaceTop = y - diff
        var scrollVal = 0
        if (spaceTop < screenHeight2Half) {
            scrollVal = -(screenHeight2Half - spaceTop)
        } else if (spaceTop > screenHeight2Half) {
            scrollVal = spaceTop - screenHeight2Half
        }
        if (isParent) {
            binding.libMarketActivityAllCategoryListNavBar.scrollBy(0, scrollVal)
        } else {
            binding.libMarketActivityAllCategoryListCategoryList.scrollBy(0, scrollVal)
        }
    }

    /**
     * 将父分类滚动到具体分组位置（其中500毫秒延迟用于处理adapter显示）
     */
    private fun scrollVisibleItemToParentCategoryPosition() {
        val parentCategoryBeans = allCategoryNavAdapter.getDatas()
        for ((position, parentCategoryBean) in parentCategoryBeans.withIndex()) {
            if (parentCategoryBean.isSelect) {
                binding.libMarketActivityAllCategoryListNavBar.scrollToPosition(position)
                return
            }
        }
    }

    /**
     * 将子分类滚动到具体分组位置（其中500毫秒延迟用于处理adapter显示）
     */
    private fun scrollVisibleItemToChildCategoryPosition() {
        val categoryBeans = allCategoryListAdapter.getDatas()
        for ((position, parentCategory) in categoryBeans.withIndex()) {
            parentCategory.childList.forEach { category ->
                if (category.isSelect) {
                    binding.libMarketActivityAllCategoryListCategoryList.scrollToPosition(position)
                    true
                }
            }
        }
    }

    private fun dealCategoryListWithTree() {
        categoryViewModel.queryMarketCategoryListWithLevel(level = "1")
            .observe(this) { rootCategoryBeans ->
                rootCategoryBeans.forEach { rootCategoryBean ->
                    categoryViewModel.queryMarketCategoryListWithParent(rootCategoryBean.categoryCode)
                        .observe(this) { childCategoryBeans ->
                            childCategoryBeans.forEach { childCategoryBean ->
                                categoryViewModel.queryMarketCategoryListWithParent(
                                    childCategoryBean.categoryCode
                                ).observe(this) { categoryBeans ->
                                    childCategoryBean.childList = categoryBeans

                                    //添加全部分类按钮（分类名显示是在adapter内自动更正为显示名“全部”，数据模型显示上层分类名称）
                                    childCategoryBean.childList.add(
                                        0, MarketCategoryBean(
                                            categoryCode = "-1",
                                            categoryName = childCategoryBean.categoryName,
                                            parentCode = childCategoryBean.categoryCode
                                        )
                                    )
                                }
                            }
                            rootCategoryBean.childList = childCategoryBeans

                            //处理二级分类第一个显示类目（其本质和数据为选中的一级分类）
                            rootCategoryBean.childList.add(
                                0, MarketCategoryBean(
                                    categoryCode = "-1",
                                    categoryName = rootCategoryBean.categoryName,
                                    categoryDescription = rootCategoryBean.categoryDescription,
                                    parentCode = rootCategoryBean.categoryCode
                                )
                            )
                        }
                }

                Handler().postDelayed({
                    mCategoryBeans = rootCategoryBeans
                    getAllCategoryListSuccess(rootCategoryBeans)
                }, 300)
            }

    }

    private fun getAllCategoryListSuccess(parentList: MutableList<MarketCategoryBean>) {
        val childList = dealCategoryAllSelectedData(parentList)
        allCategoryNavAdapter.insertData(parentList)
        if (parentList.isNotEmpty()) {
            if ("" == firstCategoryName && parentList.size > 0) {
                firstCategoryName = parentList[0].categoryName
            }
            val categoryBeans = if (childList == null || childList.size == 0) {
                parentList[0].childList
            } else {
                childList
            }
            allCategoryListAdapter.insertData(categoryBeans)
        }

        binding.libMarketActivityAllCategoryListLoading.cancelAnimation()
        binding.libMarketActivityAllCategoryListLoading.visibility = View.GONE

        initRequestAnchorPoint()
    }

    /**
     * 初始化请求锚点
     */
    private fun initRequestAnchorPoint() {
        //在点击全部分类而非切换按钮时，这里是不能处理锚点的，从列表返回分类是锚点结果是不正确的，所以这里不做锚点处理
        if (!isPoint) {
            return
        }
        scrollVisibleItemToParentCategoryPosition()
        scrollVisibleItemToChildCategoryPosition()
    }

    /**
     * 处理选中分类
     * */
    private fun dealCategoryAllSelectedData(categoryBeans: MutableList<MarketCategoryBean>?): MutableList<MarketCategoryBean>? {
        var selectChildBeans: MutableList<MarketCategoryBean>? = null
        val size = categoryBeans?.size ?: 0
        if (size == 0) {
            return selectChildBeans
        }
        for (i in 0..size) {
            if (i >= size) {
                continue
            }

            val categoryBean = categoryBeans?.get(i)
            val secondCategoryBeanSize = categoryBean?.childList?.size ?: 0
            categoryBean?.isSelect = false
            //第一级匹配，直接重置一级下所有三级分类
            if (categoryBean?.categoryCode == categoryCurrentCode) {
                categoryBean.isSelect = true
                firstCategoryName = categoryBean.categoryName
                selectChildBeans = categoryBean.childList

                for (index in 0..secondCategoryBeanSize) {//二级分类，不做选中处理
                    if (index >= secondCategoryBeanSize) {
                        continue
                    }

                    val secondCategoryBeans = categoryBean.childList
                    val secondCategoryBean = secondCategoryBeans.get(index)
                    val thirdCategoryBeans = secondCategoryBean.childList
                    val thirdCategoryBeanSize = thirdCategoryBeans.size
                    for (position in 0..thirdCategoryBeanSize) {
                        if (position >= thirdCategoryBeanSize) {
                            break
                        }
                        val thirdCategoryBean = thirdCategoryBeans.get(position)
                        thirdCategoryBean.isSelect = false
                        if (thirdCategoryBean.categoryCode == categoryCurrentCode) {
                            thirdCategoryBean.isSelect = true
                        }
                    }
                }
            } else {//第三级分类中寻找匹配数据，如果找到，直接将一级标记为选中
                for (index in 0..secondCategoryBeanSize) {//二级分类，不做选中处理
                    if (index >= secondCategoryBeanSize) {
                        break
                    }
                    val secondCategoryBeans = categoryBean?.childList
                    val secondCategoryBean = secondCategoryBeans?.get(index)
                    val thirdCategoryBeans = secondCategoryBean?.childList
                    val thirdCategoryBeanSize = thirdCategoryBeans?.size ?: 0

                    for (position in 0..thirdCategoryBeanSize) {
                        if (position >= thirdCategoryBeanSize) {
                            break
                        }

                        val thirdCategoryBean = thirdCategoryBeans?.get(position)
                        thirdCategoryBean?.isSelect = false
                        val thirdCategoryCode = thirdCategoryBean?.categoryCode
                        val secondCategoryCode = thirdCategoryBean?.parentCode
                        //全部分类
                        if ((thirdCategoryCode == "-1" && secondCategoryCode == categoryCurrentCode)) {
                            categoryBean.isSelect = true
                            firstCategoryName = categoryBean.categoryName
                            selectChildBeans = secondCategoryBeans
                            thirdCategoryBean.isSelect = true
                        } else if (thirdCategoryBean?.categoryCode == categoryCurrentCode) {
                            thirdCategoryBean.isSelect = true
                            selectChildBeans = secondCategoryBeans
                            categoryBean.isSelect = true
                            firstCategoryName = categoryBean.categoryName
                        }
                    }
                }
            }
        }
        if (selectChildBeans == null) {
            categoryBeans?.first()?.isSelect = true
        }
        return selectChildBeans
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {//没有网络
            binding.libMarketActivityAllCategoryListFailed.setFailedType(FailedView.FAILED_NET)
            toast("网络不可用，请稍后再试")
        } else {//有网
            binding.libMarketActivityAllCategoryListFailed.setFailedType(FailedView.FAILED_NORMAL)
            dealCategoryListWithTree()
        }
    }

    private fun dealFailed() {
        binding.libMarketActivityAllCategoryListFailed.setRefreshShow(true)

        binding.libMarketActivityAllCategoryListFailed.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestRefresh()
            }

        })
        if (!this.networkAvailable()) {
            //没有网络
            binding.libMarketActivityAllCategoryListFailed.setFailedType(FailedView.FAILED_NET)
        } else {
            binding.libMarketActivityAllCategoryListFailed.setFailedType(FailedView.FAILED_NORMAL)
        }
    }
}
