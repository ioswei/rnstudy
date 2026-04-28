package com.sisyphe.mirror

import android.app.Activity
import android.content.Intent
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
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.gaea.entity.MirrorCategoryListRequest
import com.sisyphe.gaea.pojo.mirror.response.MirrorAllCategoryResponse
import com.sisyphe.mirror.adapter.AllCategoryFirstLevelAdapter
import com.sisyphe.mirror.adapter.AllCategorySecondLevelAdapter
import com.sisyphe.mirror.event.SynCategoryEvent
import com.sisyphe.mobile.databinding.LibMirrorActivityAllCategoryBinding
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
 * 镜像店（标准店专用）-全部分类
 */
@AndroidEntryPoint
@Route(path = Router.ActivityScope.mirrorAllCategory, name = "镜像店-全部分类")
class AllCategoryActivity : AppCompatActivity() {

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

    lateinit var binding: LibMirrorActivityAllCategoryBinding

    private val firstLevelAdapter by lazy { AllCategoryFirstLevelAdapter("") }
    private val secondLevelAdapter by lazy { AllCategorySecondLevelAdapter() }

    // 一级目录选中名称
    private var firstCategoryName = ""
    private var firstCategoryPosition = 0
    private var firstCategoryEntity: GoodsClassifyEntity? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        binding = LibMirrorActivityAllCategoryBinding.inflate(layoutInflater)
        setContentView(binding.root)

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
        if (y < screenHeight2Half) {
            val scrollVal = -(screenHeight2Half - y)
            if (isParentCategory) {
                binding.libMirrorActivityAllCategoryFirstLevel.scrollBy(0, scrollVal)
            } else {
                binding.libMirrorActivityAllCategorySecondLevel.scrollBy(0, scrollVal)
            }
        } else if (y > screenHeight2Half) {
            val scrollVal = y - screenHeight2Half
            if (isParentCategory) {
                binding.libMirrorActivityAllCategoryFirstLevel.scrollBy(0, scrollVal)
            } else {
                binding.libMirrorActivityAllCategorySecondLevel.scrollBy(0, scrollVal)
            }
        }
    }

    private fun initView() {
        initFailedView()
        //锚点，精细化滚动修正
        firstLevelAdapter.setBlockToScrollBy { y -> scrollCenter(y, isParentCategory = true) }
        secondLevelAdapter.setBlockToScrollBy { y -> scrollCenter(y, isParentCategory = false) }

        binding.libMirrorActivityAllCategoryTitle.setTitleContent(contentStr = "全部分类", fontSize = 18f)
        binding.libMirrorActivityAllCategoryTitle.onClickListener =
            object : NormalTitleView.OnClickListener {
                override fun onClick(type: Int) {
                    if (type == NormalTitleView.CLICK_LEFT) {
                        onBackPressed()
                    }
                }
            }

        firstLevelAdapter.setClickBlock { goodsClassifyEntity, position ->
            firstLevelAdapter.entities.forEach {
                it.isSelected = goodsClassifyEntity.categoryCode == it.categoryCode
            }
            firstLevelAdapter.notifyDataSetChanged()

            firstLevelAdapter.entities[position].childList.let {
                secondLevelAdapter.entities.addAll(
                    it
                )
            }
        }
        firstLevelAdapter.setSelectBlock { goodsClassifyEntity, position ->
            firstCategoryPosition = position
            firstCategoryName = goodsClassifyEntity.categoryName ?: ""
            firstCategoryEntity = goodsClassifyEntity
            refreshSecondData(firstLevelAdapter.entities[position].childList)
        }
        binding.libMirrorActivityAllCategoryFirstLevel.apply {
            adapter = firstLevelAdapter
            layoutManager =
                LinearLayoutManager(this@AllCategoryActivity, RecyclerView.VERTICAL, false)
        }

        secondLevelAdapter.setClickBlock { goodsClassifyEntity, _, position ->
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
                        )//parentArrayList[position]
                    })
                })
                onBackPressed()
            } else {
                val firstCategoryCode = firstCategoryEntity?.categoryCode
                val parentCategoryCode = goodsClassifyEntity.parentCategoryCode
                var currentCategoryName = goodsClassifyEntity.categoryName
                if (firstCategoryCode == parentCategoryCode) {//|| categoryCode == "-1"
                    currentCategoryName = null
                }
                ARouter.getInstance()
                    .build(Router.ActivityScope.mirrorGoodsList)
                    .withString(
                        CommonConstant.BundleKey.COME_FROM_INFO,
                        Router.ActivityScope.mirrorAllCategory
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
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, currentCategoryName)
                    .withBoolean(CommonConstant.BundleKey.SWITCH_SHOW, false)
                    .navigation()
            }
            lifecycleScope.launch(Dispatchers.IO) {
                initCurrentCategory(firstLevelAdapter.entities)
            }
        }
        binding.libMirrorActivityAllCategorySecondLevel.apply {
            adapter = secondLevelAdapter
            layoutManager =
                LinearLayoutManager(this@AllCategoryActivity, RecyclerView.VERTICAL, false)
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
                data.response?.data?.let { it1 -> addAll(it1) }
            }
            synCategory()
            onFailed(FailedView.FAILED_NORMAL)
        } else if (data.errorResponse != null) {
            onFailed(FailedView.V2_FAILED_FAIL)
        }
        binding.libMirrorActivityAllCategoryProgress.cancelAnimation()
        binding.libMirrorActivityAllCategoryProgress.visibility = View.GONE
    }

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
     * 初始化请求锚点
     */
    private fun initRequestAnchorPoint() {
        val parentCategoryBeans = firstLevelAdapter.getDatas()
        for ((position, parentCategoryBean) in parentCategoryBeans.withIndex()) {
            if (parentCategoryBean.isSelected) {
                binding.libMirrorActivityAllCategoryFirstLevel.scrollToPosition(position)
            }
        }
        scrollVisibleItemToChildCategoryPosition()
    }

    private fun scrollVisibleItemToChildCategoryPosition() {
        val categoryBeans = secondLevelAdapter.getDatas()
        val recyclerView = binding.libMirrorActivityAllCategorySecondLevel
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
     * 通过分类code筛选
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
        binding.libMirrorActivityAllCategoryFailed.setRefreshShow(true)
        binding.libMirrorActivityAllCategoryFailed.setOnRefreshClickListener(object :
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
            binding.libMirrorActivityAllCategoryFailed.setFailedType(FailedView.V2_NET_FAIL)
            toast("网络不可用，请稍后再试")
        } else {
            /*有网络*/
            if (binding.libMirrorActivityAllCategoryFirstLevel.adapter?.itemCount == 0 &&
                binding.libMirrorActivityAllCategorySecondLevel.adapter?.itemCount == 0
            ) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libMirrorActivityAllCategoryFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libMirrorActivityAllCategoryFailed.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libMirrorActivityAllCategoryFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }

}