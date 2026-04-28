package com.sisyphe.mirror.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.ShoppingCartViewModel
import com.poseidon.Poseidon
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.utils.MirrorEnum
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.SearchTitleXView
import com.sisyphe.gaea.entity.GoodsClassifyEntity
import com.sisyphe.gaea.entity.MirrorCategoryListRequest
import com.sisyphe.gaea.pojo.mirror.response.MirrorAllCategoryResponse
import com.sisyphe.mirror.adapter.WinWillAllCategoryFirstLevelAdapter
import com.sisyphe.mirror.adapter.WinWillAllCategorySecondLevelAdapter
import com.sisyphe.mirror.event.SynCategoryEvent
import com.sisyphe.mobile.databinding.LibMirrorFragmentWinWillStoreCategoryBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Runnable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 概念店
 */
@Route(path = Router.FragmentScope.winWillstoreCategoryFragment, name = "镜像店-分类")
@AndroidEntryPoint
class WinWillStoreCategoryFragment : Fragment() {

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private val shoppingCartViewModel: ShoppingCartViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.STORE_CURRENT_CODE)
    @JvmField
    var storeCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.STORE_AREA_CURRENT_CODE)
    @JvmField
    var storeAreaCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.CATEGORY_CURRENT_CODE)
    @JvmField
    var categoryCurrentCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var sourceFrom: String? = null

    @Autowired(name = CommonConstant.BundleKey.SHOW_SEARCH_BAR)
    @JvmField
    var isShowSearchBar: String? = null

    private val naviTabAdapter by lazy { WinWillAllCategoryFirstLevelAdapter(sourceFrom) }

    private val itemAdapter by lazy { WinWillAllCategorySecondLevelAdapter() }

    // 一级目录选中名称
    private var firstCategoryName = ""
    private var firstCategoryPosition = 0
    private var firstCategoryEntity: GoodsClassifyEntity? = null

    private var binding: LibMirrorFragmentWinWillStoreCategoryBinding? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)
        binding = LibMirrorFragmentWinWillStoreCategoryBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        getCartNum()
    }

    override fun onDestroy() {
        binding = null
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    /**
     * 初始化布局控件
     */
    private fun initView() {
        initFailedView()
        when (sourceFrom) {
            Router.ActivityScope.mirrorStoreHome -> {
                binding?.libMirrorFragmentWinWillStoreCategoryActionBar?.setThemeStyle(SearchTitleXView.IconColor.Black)
            }

            Router.ActivityScope.travelStoreHome -> {
                binding?.libMirrorFragmentWinWillStoreCategoryActionBar?.setThemeStyle(SearchTitleXView.IconColor.White1)
            }

            else -> {
                binding?.libMirrorFragmentWinWillStoreCategoryActionBar?.setThemeStyle(SearchTitleXView.IconColor.WinWill)
            }
        }

        binding?.libMirrorFragmentWinWillStoreCategoryActionBar?.apply {
            visibility = if (null != isShowSearchBar) {
                View.GONE
            } else {
                View.VISIBLE
            }
            setStateBarVisible(View.VISIBLE)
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
                            .withInt(
                                CommonConstant.BundleKey.SOURCE_FROM, when (sourceFrom) {
                                    Router.ActivityScope.mirrorStoreHome -> {
                                        MirrorEnum.StoreTypeEnum.MIRROR.type
                                    }

                                    Router.ActivityScope.travelStoreHome -> {
                                        MirrorEnum.StoreTypeEnum.TRAVEL.type
                                    }

                                    else -> {
                                        MirrorEnum.StoreTypeEnum.WINWILL.type
                                    }
                                }
                            )//2023-01-11解决旅行店跳转bug MirrorEnum.StoreTypeEnum.WINWILL.type
                            .withString(
                                CommonConstant.BundleKey.STORE_CURRENT_CODE,
                                storeCurrentCode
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

        naviTabAdapter.setClickBlock { goodsClassifyEntity, position ->
            naviTabAdapter.entities.forEach {
                it.isSelected = goodsClassifyEntity.categoryCode == it.categoryCode
            }
            naviTabAdapter.notifyDataSetChanged()

            naviTabAdapter.entities[position].childList.let {
                itemAdapter.entities.addAll(
                    it
                )
            }
        }
        naviTabAdapter.setSelectBlock { goodsClassifyEntity, position ->
            firstCategoryPosition = position
            firstCategoryName = goodsClassifyEntity.categoryName ?: ""
            firstCategoryEntity = goodsClassifyEntity
            refreshSecondData(naviTabAdapter.entities[position].childList)
        }

        binding?.libMirrorFragmentWinWillStoreCategoryTabNaviRecyclerView.apply {
            this?.adapter = naviTabAdapter
            this?.layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
        }
        binding?.libMirrorFragmentWinWillStoreCategoryContentRecyclerView.apply {
            this?.adapter = itemAdapter
            this?.layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
        }

        itemAdapter.setClickBlock { goodsClassifyEntity, _, childPosition ->
            val categoryCode = goodsClassifyEntity.categoryCode
            categoryCurrentCode = if (categoryCode == null || categoryCode.trim() == "") {
                ""
            } else if (categoryCode == "-1") {
                goodsClassifyEntity.parentCategoryCode
            } else {
                goodsClassifyEntity.categoryCode
            }
            val firstCategoryCode = firstCategoryEntity?.categoryCode
            val parentCategoryCode = goodsClassifyEntity.parentCategoryCode
            var currentCategoryName = goodsClassifyEntity.categoryName
            if (firstCategoryCode == parentCategoryCode) {//|| categoryCode == "-1"
                currentCategoryName = null
            }
            val jumpRouter =
                when (sourceFrom) {
                    Router.ActivityScope.mirrorStoreHome -> {
                        Router.ActivityScope.mirrorGoodsList
                    }

                    Router.ActivityScope.travelStoreHome -> {
                        Router.ActivityScope.mirrorGoodsList
                    }

                    Router.ActivityScope.winWillStoreHome -> {
                        Router.ActivityScope.mirrorWinWillProducts
                    }

                    else -> {
                        ""
                    }
                }
            val comeFromInfoRouter =
                when (sourceFrom) {
                    Router.ActivityScope.mirrorStoreHome -> {
                        Router.ActivityScope.mirrorAllCategory
                    }

                    else -> {
                        Router.ActivityScope.mirrorWinWillProducts
                    }
                }

            if (jumpRouter == "") {
                Toast.makeText(
                    context?.applicationContext,
                    "$jumpRouter 未知路由来源，无法完成页面跳转...",
                    Toast.LENGTH_SHORT
                ).show()
                return@setClickBlock
            }

            ARouter.getInstance()
                .build(jumpRouter)
                .withString(
                    CommonConstant.BundleKey.COME_FROM_INFO,
                    comeFromInfoRouter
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
            lifecycleScope.launch(Dispatchers.IO) {
                initCurrentCategory(naviTabAdapter.entities)
            }
        }
    }

    private fun initData() {
        if (!storeAreaCurrentCode.isNullOrEmpty()) {
            mirrorViewModel.queryMirrorCategoryList(MirrorCategoryListRequest(stationCode = storeCurrentCode, zoneCode = storeAreaCurrentCode)).observe(viewLifecycleOwner) {
                setData(it)
            }
        } else {
            mirrorViewModel.queryMirrorCategoryList(MirrorCategoryListRequest(stationCode = storeCurrentCode)).observe(viewLifecycleOwner) {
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

            naviTabAdapter.entities.apply {
                clear()
                categoryBeans?.let { categoryBean -> addAll(categoryBean) }
            }
            synCategory()
            onFailed(FailedView.FAILED_NORMAL)
        } else if (data.errorResponse != null) {
            onFailed(FailedView.V2_FAILED_FAIL)
        }
        binding?.libMirrorFragmentWinWillStoreCategoryProgress?.cancelAnimation()
        binding?.libMirrorFragmentWinWillStoreCategoryProgress?.visibility = View.GONE
    }

    private fun refreshSecondData(secondCategory: MutableList<GoodsClassifyEntity>) {
        lifecycleScope.launch(Dispatchers.IO) {
            itemAdapter.entities.clear()
            itemAdapter.entities.addAll(secondCategory)
            withContext(Dispatchers.Main) {
                val recyclerView = binding?.libMirrorFragmentWinWillStoreCategoryContentRecyclerView
                if (recyclerView?.isComputingLayout == true) {
                    recyclerView.post(Runnable {
                        itemAdapter.notifyDataSetChanged()
                    })
                } else {
                    itemAdapter.notifyDataSetChanged()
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

    /**
     * 同步选中分类
     */
    private fun synCategory() {
        lifecycleScope.launch(Dispatchers.IO) {
            initCurrentCategory(naviTabAdapter.entities)
            withContext(Dispatchers.Main) {
                naviTabAdapter.notifyDataSetChanged()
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


    /**
     * 获取购物车数量
     *
     * @param isShowAnimal 是否开始数量变化动画
     */
    private fun getCartNum(isShowAnimal: Boolean? = false) {
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        // 判断是否登录
        if (token.isNotEmpty()) {
            shoppingCartViewModel.getShoppingCartNumber().observe(viewLifecycleOwner) {
                it?.response?.let { response ->
                    binding?.libMirrorFragmentWinWillStoreCategoryActionBar?.setRightNum(
                        response.data,
                        isShowAnimal
                    )
                } ?: it.errorResponse?.let {
                    binding?.libMirrorFragmentWinWillStoreCategoryActionBar?.setRightNum(0)
                }
            }
        }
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


    /**
     * 初始化失败页面
     */
    private fun initFailedView() {
        binding?.libMirrorFragmentWinWillStoreCategoryFailed?.setRefreshShow(true)
        binding?.libMirrorFragmentWinWillStoreCategoryFailed?.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                initData()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    /**
     * 处理空或者失败页面
     */
    private fun onFailed(failType: Int) {
        if (!context.networkAvailable()) {
            /*没有网络*/
            binding?.libMirrorFragmentWinWillStoreCategoryFailed?.setFailedType(FailedView.V2_NET_FAIL)
            Toast.makeText(context?.applicationContext, "网络不可用，请稍后再试", Toast.LENGTH_SHORT).show()
        } else {
            /*有网络*/
            if (binding?.libMirrorFragmentWinWillStoreCategoryTabNaviRecyclerView?.adapter?.itemCount == 0 &&
                binding?.libMirrorFragmentWinWillStoreCategoryContentRecyclerView?.adapter?.itemCount == 0
            ) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding?.libMirrorFragmentWinWillStoreCategoryFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding?.libMirrorFragmentWinWillStoreCategoryFailed?.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding?.libMirrorFragmentWinWillStoreCategoryFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }
}