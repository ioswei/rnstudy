package com.sisyphe.read.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.LinearSmoothScroller
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.FocusViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.LinearTopSmoothScroller
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.read.ArticleBooksCategoryInfo
import com.sisyphe.gaea.pojo.read.response.CategoryByArticleResponse

import com.sisyphe.framework.networkAvailable
import com.sisyphe.read.adapter.ArticleCategoryNormalAdapter
import com.sisyphe.read.adapter.ArticleCategoryTabAdapter
import com.sisyphe.mobile.databinding.LibReadFragmentAtricleCategoryBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject


/**
 * 文章分类（书单-分类）
 */
@Route(path = Router.FragmentScope.categoryToArticleFragment)
@AndroidEntryPoint
class CategoryToArticleFragment : Fragment() {

    private var mainBinding: LibReadFragmentAtricleCategoryBinding? = null

    /**
     * 当前选中的分类ID
     */
    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_CODE)
    @JvmField
    var categoryCurrentCode: String = ""

    private val focusViewModel: FocusViewModel by viewModels()

    @Inject
    lateinit var mParentCategoryAdapter: ArticleCategoryTabAdapter

    @Inject
    lateinit var mChildCategoryAdapter: ArticleCategoryNormalAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mainBinding = LibReadFragmentAtricleCategoryBinding.inflate(inflater, container, false)
        return mainBinding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initFailed()
        onFailed(FailedView.V2_NO_DATA)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        requestArticleCategory()
    }

    override fun onDestroy() {
        mainBinding = null
        super.onDestroy()
    }

    /**
     * 将父级分类滚动到顶部可见
     */
    private fun scrollVisibleItemToParentCategoryPosition() {
        val parentCategoryBeans = mParentCategoryAdapter.arrayList
        for ((position, parentCategoryBean) in parentCategoryBeans.withIndex()) {
            if (parentCategoryBean.isSelected) {
                mainBinding?.libReadActivityArticleCategoryParentRecyclerView?.scrollToPosition(position)
            }
        }
    }

    /**
     * 将子级分类滚动到顶部可见
     */
    private fun scrollVisibleItemToChildCategoryPosition() {
        val categoryBeans = mChildCategoryAdapter.arrayList
        for ((position, parentCategory) in categoryBeans.withIndex()) {
            parentCategory.childNodes.forEach { category ->
                if (category.isSelected) {
                    val smoothScroller: LinearSmoothScroller = LinearTopSmoothScroller(context)
                    smoothScroller.targetPosition = position
                    val linearLayoutManager = mainBinding?.libReadActivityArticleCategoryChildRecyclerView?.layoutManager
                    linearLayoutManager?.startSmoothScroll(smoothScroller)
                    return
                }
            }
        }
    }

    fun initView() {
        mParentCategoryAdapter.setOnItemClickListener { _, categoryBean ->
            //切换一级分类选中数据
            Poseidon.putLong(
                String.format("%s-%d", CommonConstant.SpKey.PHONE, categoryBean.categoryId),
                categoryBean.rootArticleBookTotal
            )
            categoryBean.updateQuantity = 0
            synSwitchParentCategory(categoryBean.categoryId.toString())
        }

        //初始化tab栏列表
        with(mainBinding?.libReadActivityArticleCategoryParentRecyclerView) {
            this?.layoutManager = LinearLayoutManager(context)
            this?.adapter = mParentCategoryAdapter
        }

        mChildCategoryAdapter.setOnItemClickListener { _, categoryCode, parentPosition, tagPosition ->
            synSwitchChildCategory(categoryCode, parentPosition, tagPosition)
        }

        //初始化子分类列表
        with(mainBinding?.libReadActivityArticleCategoryChildRecyclerView) {
            this?.layoutManager = LinearLayoutManager(context)
            this?.adapter = mChildCategoryAdapter

            mChildCategoryAdapter.setBlockToScrollBy { y ->
                scrollCenter(y)
            }
        }
    }

    private fun scrollCenter(y: Int, isParent: Boolean = false) {
        val screenHeight2Half = (mainBinding?.libReadActivityArticleCategoryParentRecyclerView?.measuredHeight
            ?: 0) / 2
        val diff = y - screenHeight2Half
        if (isParent) {
            mainBinding?.libReadActivityArticleCategoryParentRecyclerView?.scrollBy(0, diff)
        } else {
            mainBinding?.libReadActivityArticleCategoryChildRecyclerView?.scrollBy(0, diff)
        }
    }

    /**
     * 同步切换选中一级分类，并切换二级分类数据
     */
    private fun synSwitchParentCategory(categoryCode: String) {
        mParentCategoryAdapter.updateCategorySelected(categoryCode)
        val parentCategoryBeans = mParentCategoryAdapter.arrayList
        parentCategoryBeans.forEach { categoryBean ->
            if (categoryBean.categoryId.toString() == categoryCode) {
                val categoryBeans = categoryBean.childNodes
                mChildCategoryAdapter.addAllData(categoryBeans)
                return
            }
        }
    }

    /**
     * 同步切换选中子分类
     */
    private fun synSwitchChildCategory(categoryCode: String, parentPosition: Int, tagPosition: Int) {
        mChildCategoryAdapter.setSelectedPosition(parentPosition, tagPosition)
        //切换二三级页面选中数据
        categoryCurrentCode = categoryCode
        mParentCategoryAdapter.restSelectToChildCategory()
        mChildCategoryAdapter.updateCategorySelected(categoryCode)
    }

    /**
     * 请求书单分类
     */
    private fun requestArticleCategory() {
        focusViewModel.queryOriginalBookCategories().observe(viewLifecycleOwner) { response ->
            response.cacheResponse?.let {
                requestArticleCategorySuccess(it)
            } ?: response.errorResponse?.let {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
            mainBinding?.libReadActivityArticleCategoryProgress?.visibility = View.GONE
        }
    }

    /**
     * 处理书单分类
     */
    private fun requestArticleCategorySuccess(response: CategoryByArticleResponse) {
        val categoryBeans = dealAllTag(response)
        if (categoryBeans.isNotEmpty()) {
            dealCategorySelectedToEcho(response)

            //一级分类
            mParentCategoryAdapter.addAllDatas(categoryBeans)
            //二、三、四级分类
            var childCategoryBeans = categoryBeans[0].childNodes
            categoryBeans.forEach {
                if (it.isSelected) {
                    childCategoryBeans = it.childNodes
                }
                val key = String.format("%s-%d", CommonConstant.SpKey.PHONE, it.categoryId)
                val record = Poseidon.getLong(key, 0L)
                if (record == 0L) {
                    it.updateQuantity = 0
                    Poseidon.putLong(
                        String.format("%s-%d", CommonConstant.SpKey.PHONE, it.categoryId),
                        it.rootArticleBookTotal
                    )
                } else {
                    if (it.rootArticleBookTotal > record) it.updateQuantity = it.rootArticleBookTotal - record
                    else it.updateQuantity = 0
                }
            }
            mChildCategoryAdapter.addAllData(childCategoryBeans)

            initRequestAnchorPoint()
            onFailed(FailedView.FAILED_DEFAULT)
        } else {
            onFailed(FailedView.V2_NO_DATA)
        }
    }

    /**
     * 处理书单分类显示全部标签
     */
    private fun dealAllTag(response: CategoryByArticleResponse): MutableList<ArticleBooksCategoryInfo> {
        val beans = response.data

        beans.forEach { firstCategory ->
            firstCategory.childNodes.add(
                0, ArticleBooksCategoryInfo(
                    categoryId = -1,
                    categoryName = firstCategory.categoryName,
                    categoryPath = firstCategory.categoryPath,
                    description = firstCategory.description,
                    parentCategoryId = firstCategory.categoryId,
                    isParent = true
                )
            )
            firstCategory.childNodes.forEach { childFirstCategory ->
                childFirstCategory.childNodes.add(
                    0,
                    ArticleBooksCategoryInfo(
                        categoryId = -1,
                        categoryName = childFirstCategory.categoryName,
                        categoryPath = childFirstCategory.categoryPath,
                        parentCategoryId = childFirstCategory.categoryId,
                        isParent = true
                    )
                )
            }
        }

        return beans
    }

    /**
     * 处理回显分类ID
     */
    private fun dealCategorySelectedToEcho(response: CategoryByArticleResponse) {
        val beans = response.data
        var isFound = false
        beans.forEach { firstCategory ->
            //迭代一级分类
            if (firstCategory.categoryId.toString() == categoryCurrentCode) {
                firstCategory.isSelected = true
                isFound = true
                return
            }
            val secondBeans = firstCategory.childNodes
            secondBeans.forEach { secondCategory ->
                if (secondCategory.categoryId.toString() == categoryCurrentCode) {
                    secondCategory.isSelected = true
                    firstCategory.isSelected = true
                    isFound = true
                    if (secondCategory.childNodes.size > 0 && secondCategory.childNodes[0].categoryId.toString() == "-1") {
                        secondCategory.childNodes[0].isSelected = true
                    }
                    return
                }
                val thirdBeans = secondCategory.childNodes
                thirdBeans.forEach { thirdCategory ->
                    if (thirdCategory.categoryId.toString() == categoryCurrentCode) {
                        thirdCategory.isSelected = true
                        secondCategory.isSelected = true
                        firstCategory.isSelected = true
                        isFound = true
                        return
                    }
                }
                if (isFound) {
                    return
                }
            }
            if (isFound) {
                return
            }
        }
        if (!isFound && beans.size > 0) {
            beans[0].isSelected = true
        }
    }


    /**
     * 初始化请求锚点
     */
    private fun initRequestAnchorPoint() {
        scrollVisibleItemToParentCategoryPosition()
        scrollVisibleItemToChildCategoryPosition()
    }

    private fun initFailed() {
        mainBinding?.libReadActivityArticleCategoryFail?.setRefreshShow(true)
        mainBinding?.libReadActivityArticleCategoryFail?.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestArticleCategory()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            if (mainBinding?.libReadActivityArticleCategoryParentRecyclerView?.adapter?.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    mainBinding?.libReadActivityArticleCategoryFail?.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    mainBinding?.libReadActivityArticleCategoryFail?.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                mainBinding?.libReadActivityArticleCategoryFail?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (mainBinding?.libReadActivityArticleCategoryParentRecyclerView?.adapter?.itemCount == 0) {
                mainBinding?.libReadActivityArticleCategoryFail?.setFailedType(FailedView.V2_NET_FAIL)
            }
        }
    }
}