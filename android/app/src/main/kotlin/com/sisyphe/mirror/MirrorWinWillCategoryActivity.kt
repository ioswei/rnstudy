package com.sisyphe.mirror

import android.app.Activity
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.MirrorViewModel
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarDarkModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.gaea.entity.MirrorCategoryListRequest
import com.sisyphe.gaea.pojo.mirror.response.MirrorAllCategoryResponse
import com.sisyphe.mirror.adapter.AllCategoryFirstLevelAdapter
import com.sisyphe.mirror.adapter.AllCategorySecondLevelAdapter
import com.sisyphe.mirror.event.SynCategoryEvent
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorActivityWinWillCategoryBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 镜像店(概念店专用)-全部分类
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.mirrorWinWillCategory, name = "镜像店-全部分类")
class MirrorWinWillCategoryActivity : AppCompatActivity() {

    private val mirrorViewModel: MirrorViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    @JvmField
    var storeCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE)
    @JvmField
    var storeAreaCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_CODE)
    @JvmField
    var categoryCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.IS_CALLBACK)
    @JvmField
    var isCallback = false

    lateinit var binding: LibMirrorActivityWinWillCategoryBinding

    private val firstLevelAdapter by lazy { AllCategoryFirstLevelAdapter(sourceFrom = Router.ActivityScope.winWillStoreHome) }//WinWillCategoryToFirstAdapter
    private val secondLevelAdapter by lazy { AllCategorySecondLevelAdapter(sourceFrom = Router.ActivityScope.winWillStoreHome) }//WinWillCategoryToSecondAdapter

    // 一级目录选中名称
    private var firstCategoryName = ""
    private var firstCategoryPosition = 0
    private var firstCategoryEntity: GoodsClassifyEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        setStatusBarColor(android.R.color.transparent)
        statusBarDarkModeFullScreen()
        binding = LibMirrorActivityWinWillCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setTitle()
        initView()
        initData()
    }

    override fun onDestroy() {
        super.onDestroy()
        EventBus.getDefault().unregister(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            //同步不同分类页或者不同选中页面数据切换
            is SynCategoryEvent -> {
                categoryCurrentCode = event.categoryCode
                synCategory()
            }
        }
    }

    private fun scrollCenter(y: Int, isParentCategory: Boolean) {
        val screenHeight2Half = screenHeight / 2
        var scrollVal = 0
        if (y < screenHeight2Half) {
            scrollVal = -(screenHeight2Half - y)

        } else if (y > screenHeight2Half) {
            scrollVal = y - screenHeight2Half
        }
        if (isParentCategory) {
            binding.libMirrorActivityWinWillCategoryParentRecyclerView.scrollBy(0, scrollVal)
        } else {
            binding.libMirrorActivityWinWillCategoryChildRecyclerView.scrollBy(0, scrollVal)
        }
    }

    private fun initView() {
        initFailedView()
        //锚点，精细化滚动修正
        firstLevelAdapter.setBlockToScrollBy { y -> scrollCenter(y, isParentCategory = true) }
        secondLevelAdapter.setBlockToScrollBy { y -> scrollCenter(y, isParentCategory = false) }

        firstLevelAdapter.setClickBlock { goodsClassifyEntity, position ->
            firstLevelAdapter.entities.forEach {
                it.isSelected = goodsClassifyEntity.categoryCode == it.categoryCode
            }
            firstLevelAdapter.notifyDataSetChanged()

            refreshSecondData(firstLevelAdapter.entities[position].childList)
        }
        firstLevelAdapter.setSelectBlock { goodsClassifyEntity, position ->
            firstCategoryPosition = position
            firstCategoryName = goodsClassifyEntity.categoryName ?: ""
            firstCategoryEntity = goodsClassifyEntity

            refreshSecondData(firstLevelAdapter.entities[position].childList)
        }
        binding.libMirrorActivityWinWillCategoryParentRecyclerView.apply {
            adapter = firstLevelAdapter
            layoutManager =
                LinearLayoutManager(
                    this@MirrorWinWillCategoryActivity,
                    RecyclerView.VERTICAL,
                    false
                )
        }

        secondLevelAdapter.setClickBlock { goodsClassifyEntity, _, _ ->
            val categoryCode = goodsClassifyEntity.categoryCode
            categoryCurrentCode = if (categoryCode == null || categoryCode.trim() == "") {
                ""
            } else if (categoryCode == "-1") {
                goodsClassifyEntity.parentCategoryCode
            } else {
                goodsClassifyEntity.categoryCode
            }
            if (isCallback) {
                setResult(Activity.RESULT_OK, Intent().apply {
                    putExtras(Bundle().apply {
                        putString(
                            CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_CODE,
                            firstCategoryEntity?.categoryCode
                        )
                        putString(
                            CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_NAME,
                            firstCategoryEntity?.categoryName
                        )
                        putParcelable(
                            CommonConstant.BundleKey.PARCELABLE_OBJECT,
                            goodsClassifyEntity
                        )
                    })
                })
                onBackPressed()
            } else {
                ARouter.getInstance()
                    .build(Router.ActivityScope.mirrorWinWillProducts)
                    .withString(
                        CommonConstant.BundleKey.COME_FROM_INFO,
                        Router.ActivityScope.mirrorWinWillProducts
                    )
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, categoryCurrentCode)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, storeCurrentCode)
                    .withString(
                        CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE,
                        storeAreaCurrentCode
                    )
                    .withString(
                        CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_CODE,
                        firstCategoryEntity?.categoryCode
                    )
                    .withString(
                        CommonConstant.BundleKey.FIRST_CATEGORY_CURRENT_NAME,
                        firstCategoryEntity?.categoryName
                    )
                    .withString(
                        CommonConstant.BundleKey.CATEGORY_CURRENT_NAME,
                        goodsClassifyEntity.categoryName
                    )
                    .navigation()
            }
            lifecycleScope.launch(Dispatchers.IO) {
                initCurrentCategory(firstLevelAdapter.entities)
            }
        }
        binding.libMirrorActivityWinWillCategoryChildRecyclerView.apply {
            adapter = secondLevelAdapter
            layoutManager =
                LinearLayoutManager(
                    this@MirrorWinWillCategoryActivity,
                    RecyclerView.VERTICAL,
                    false
                )
        }
    }

    private fun setTitle() {
        binding.libMirrorActivityWinWillCategoryTitle.setTitleContent(
            contentStr = "全部分类",
            contentColor = Color.parseColor("#FFF8DD"),
            fontSize = 18f
        )
        binding.libMirrorActivityWinWillCategoryTitle.onClickListener =
            object : NormalTitleView.OnClickListener {
                override fun onClick(type: Int) {
                    if (type == NormalTitleView.CLICK_LEFT) {
                        onBackPressed()
                    }
                }
            }
        binding.libMirrorActivityWinWillCategoryTitle.setTitleLeft(R.drawable.lib_framework_ic_back_yellow_white)
        binding.libMirrorActivityWinWillCategoryTitle.setBgColor(Color.parseColor("#000000"))
    }

    /**
     * 初始化请求锚点
     */
    private fun initRequestAnchorPoint() {
        scrollVisibleItemToParentCategoryPosition()
        scrollVisibleItemToChildCategoryPosition()
    }

    private fun scrollVisibleItemToParentCategoryPosition() {
        val parentCategoryBeans = firstLevelAdapter.getDatas()
        for ((position, parentCategoryBean) in parentCategoryBeans.withIndex()) {
            if (parentCategoryBean.isSelected) {
                binding.libMirrorActivityWinWillCategoryParentRecyclerView.scrollToPosition(
                    position
                )
            }
        }
    }

    private fun scrollVisibleItemToChildCategoryPosition() {
        val categoryBeans = secondLevelAdapter.getDatas()
        val recyclerView = binding.libMirrorActivityWinWillCategoryChildRecyclerView
        for ((i, parentCategory) in categoryBeans.withIndex()) {
            parentCategory.childList.forEach { category ->
                if (category.isSelected) {
                    val layoutManager = recyclerView.layoutManager as LinearLayoutManager
                    val lastVisiblePosition = layoutManager.findLastVisibleItemPosition()
                    if (i > lastVisiblePosition) {
                        recyclerView.scrollToPosition(i)
                    }
                }
            }
        }
    }

    /**
     * 1、添加一级分类到二级节点
     * 2、添加二级全部
     */
    private fun dealCategoryData(firstCategoryBean: GoodsClassifyEntity?): MutableList<GoodsClassifyEntity> {
        val secondCategoryBeans = mutableListOf<GoodsClassifyEntity>()

        val categoryName = firstCategoryBean?.categoryName
        val categoryCode = "-1"
        val categoryParentCode = firstCategoryBean?.categoryCode
        val level = firstCategoryBean?.level
        val categoryDesc = firstCategoryBean?.categoryDescription
        val childCategoryBeans = firstCategoryBean?.childList
        val descBean = GoodsClassifyEntity(
            categoryName = categoryName,
            categoryCode = categoryCode,
            parentCategoryCode = categoryParentCode,
            level = level,
            categoryDescription = categoryDesc
        )

        childCategoryBeans?.let { secondCategoryBeans.addAll(it) }

        secondCategoryBeans.forEach { secondCategory ->
            val thirdCategoryBeans = secondCategory.childList
            if (thirdCategoryBeans.size == 0 ||
                thirdCategoryBeans[0].categoryCode != "-1"
            ) {
                val allBeanName = secondCategory.categoryName
                val allBeanCode = "-1"
                val allBeanParentCode = secondCategory.categoryCode
                val callBeanLevel = secondCategory.level
                val allBean = GoodsClassifyEntity(
                    categoryName = allBeanName,
                    categoryCode = allBeanCode,
                    parentCategoryCode = allBeanParentCode,
                    level = callBeanLevel
                )
                thirdCategoryBeans.add(0, allBean)
            }
        }

        secondCategoryBeans.add(0, descBean)
        return secondCategoryBeans
    }

    private fun refreshSecondData(secondCategory: MutableList<GoodsClassifyEntity>) {
        lifecycleScope.launch(Dispatchers.IO) {
            secondLevelAdapter.entities.clear()
            secondLevelAdapter.entities.addAll(secondCategory)
            withContext(Dispatchers.Main) {
                secondLevelAdapter.notifyDataSetChanged()

                scrollVisibleItemToChildCategoryPosition()
            }
        }
    }

    private fun initData() {
        if (!storeAreaCurrentCode.isNullOrEmpty()) {
            mirrorViewModel.queryMirrorCategoryList(MirrorCategoryListRequest(stationCode = storeCurrentCode, zoneCode = storeAreaCurrentCode)).observe(this) {
                setData(it)
            }
        } else {
            mirrorViewModel.queryMirrorCategoryList(MirrorCategoryListRequest(stationCode = storeCurrentCode)).observe(this) {
                setData(it)
            }
        }
    }

    private fun setData(data: RemoteWrapResponse<MirrorAllCategoryResponse>) {
        if (data.response != null) {
            val categoryBeans = data.response?.data
            categoryBeans?.forEach { categoryBean ->
                categoryBean.childList = dealCategoryData(categoryBean)
            }

            firstLevelAdapter.entities.apply {
                clear()
                categoryBeans?.let { addAll(it) }
            }
            synCategory()
            onFailed(FailedView.FAILED_NORMAL)
        } else if (data.errorResponse != null) {
            onFailed(FailedView.V2_FAILED_FAIL)
        }
        binding.libMirrorActivityWinWillCategoryProgress.cancelAnimation()
        binding.libMirrorActivityWinWillCategoryProgress.visibility = View.GONE
    }

    /**
     * 同步选中分类
     */
    private fun synCategory() {
        lifecycleScope.launch(Dispatchers.IO) {
            initCurrentCategory(firstLevelAdapter.entities)
            withContext(Dispatchers.Main) {
                firstLevelAdapter.notifyDataSetChanged()

                initRequestAnchorPoint()
            }
        }
    }

    /**
     * 初始化当前选中分类
     */
    private fun initCurrentCategory(
        categoryList: MutableList<GoodsClassifyEntity>
    ) {
        restCategoryToSelected(categoryList)
        val isSelected = screenCategoryToCode(categoryList)
        if (!isSelected && categoryList.size > 0) {
            categoryList[0].isSelected = true
        }
    }

    /**
     * 重置所有选中分类
     */
    private fun restCategoryToSelected(categoryList: MutableList<GoodsClassifyEntity>) {
        categoryList.forEach { firstCategory ->
            firstCategory.isSelected = false
            val secondCategoryBeans = firstCategory.childList
            secondCategoryBeans.forEach { secondCategory ->
                val thirdCategoryBeans = secondCategory.childList
                thirdCategoryBeans.forEach { thirdCategory ->
                    thirdCategory.isSelected = false
                }
            }
        }
    }

    /**
     * 通过代码筛选分类选中
     */
    private fun screenCategoryToCode(categoryList: MutableList<GoodsClassifyEntity>): Boolean {
        var isSelected = false
        if (categoryCurrentCode.isNullOrEmpty()) {
            if (categoryList.size > 0) {
                categoryList[0].isSelected = true
                isSelected = true
            }
            return isSelected
        }
        run loop@{
            categoryList.forEach { firstCategory ->
                if (firstCategory.categoryCode == categoryCurrentCode) {
                    firstCategory.isSelected = true
                    isSelected = true
                    return@loop
                }
                val secondCategoryBeans = firstCategory.childList
                secondCategoryBeans.forEach { secondCategory ->
                    val thirdCategoryBeans = secondCategory.childList
                    thirdCategoryBeans.forEach { thirdCategory ->
                        val thirdCategoryCode = thirdCategory.categoryCode
                        val secondCategoryCode = secondCategory.categoryCode
                        if ((thirdCategoryCode == "-1" && secondCategoryCode == categoryCurrentCode) ||
                            thirdCategoryCode == categoryCurrentCode
                        ) {
                            thirdCategory.isSelected = true
                            firstCategory.isSelected = true
                            isSelected = true
                            return@loop
                        }
                    }
                }
            }
        }
        return isSelected
    }

    private fun initFailedView() {
        binding.libMirrorActivityWinWillCategoryFail.setRefreshShow(true)
        binding.libMirrorActivityWinWillCategoryFail.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                initData()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            binding.libMirrorActivityWinWillCategoryFail.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (binding.libMirrorActivityWinWillCategoryParentRecyclerView.adapter?.itemCount == 0 &&
                binding.libMirrorActivityWinWillCategoryChildRecyclerView.adapter?.itemCount == 0
            ) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libMirrorActivityWinWillCategoryFail.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libMirrorActivityWinWillCategoryFail.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libMirrorActivityWinWillCategoryFail.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }

}