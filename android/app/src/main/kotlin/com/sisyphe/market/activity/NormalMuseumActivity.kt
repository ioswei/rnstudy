package com.sisyphe.market.activity

import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.ChildrenHallViewModel
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.BasePagerAdapter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.CommonTabAdapter
import com.sisyphe.framework.view.initMagicIndicator
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gaea.entity.GoodsCategoryEntity
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.gaea.entity.PressEntity
import com.sisyphe.gaea.pojo.response.MoreRecommendQueryTabResponse
import com.sisyphe.mobile.databinding.LibMarketActivityNormalMuseumBinding
import com.sisyphe.market.event.CulturalMuseumRecommendBackTopEvent
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.greenrobot.eventbus.EventBus

@Route(path = Router.ActivityScope.normalMuseumActivity, name = "通用馆")
@AndroidEntryPoint
class NormalMuseumActivity : AppCompatActivity() {

    lateinit var binding: LibMarketActivityNormalMuseumBinding

    private val childrenHallViewModel: ChildrenHallViewModel by viewModels()

    private val categoryList = ArrayList<MoreRecommendQueryTabResponse.DataBean>()
    private val mFragments = mutableListOf<Fragment>()

    private val recommendAdapter by lazy { BasePagerAdapter(supportFragmentManager, mFragments) }

    /**
     * 推荐标题可见
     */
    private var recommendTitleVisible = true

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityNormalMuseumBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        ARouter.getInstance().inject(this)

        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        binding.libMarketActivityNormalMuseumTitleBarCart.refreshData()
    }

    private fun initView() {
        binding.libMarketActivityNormalMuseumTitleBarBack.setRepeatClickListener {
            finish()
        }
        binding.libMarketActivityNormalMuseumAppBar.apply {
            addOnOffsetChangedListener { _, _ ->
                binding.libMarketActivityNormalMuseumRecommendTitle.apply {
                    /* 判断更多推荐标题是否可见 */
                    lifecycleScope.launch(Dispatchers.IO) {
                        val isVisibleRect = getLocalVisibleRect(Rect(0, 0, screenWidth, screenHeight))
                        if (recommendTitleVisible != isVisibleRect) {
                            withContext(Dispatchers.Main) {
                                EventBus.getDefault().post(
                                    CulturalMuseumRecommendBackTopEvent(
                                        isNeedScrollTop = isVisibleRect
                                    )
                                )
                            }
                        }
                        recommendTitleVisible = isVisibleRect
                    }
                }
            }
        }
    }

    private fun initData() {
        getRecommendData()
        getClassifyData()
    }

    /**
     * 获取更多推介分类
     */
    private fun getRecommendData() {
        childrenHallViewModel.moreRecommendQueryTab().observe(this) {
            it.response?.let { response ->
                categoryList.apply {
                    clear()
                    addAll(response.data)
                    initRecommendIndicator()
                }
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
            }
        }
    }

    /**
     * 获取分类楼层数据
     */
    private fun getClassifyData() {
        val classifyList = mutableListOf<GoodsCategoryEntity>()
        for (i in 0..10) {
            val goodsList = mutableListOf<GoodsEntity>()
            for (j in 0..10) {
                val authorList = mutableListOf<AuthorBean>()
                for (k in 0..5) {
                    authorList.add(
                        AuthorBean(
                            nationality = "宋$k",
                            authorName = "张三$k",
                            authorType = 2
                        )
                    )
                }
                val activityList = mutableListOf<GoodsActivityEntity>()
                for (k in 0..if (i == 0) 1 else 4) {
                    activityList.add(
                        GoodsActivityEntity(
                            activityType = "CONDITION",
                            conditionActivityType = "REACH_MINUS_REACH_DISCOUNT",
                            description = "测试活动",
                            activityStatus = "VALID",
                        )
                    )
                }
                goodsList.add(
                    GoodsEntity(
                        spuName = if (j == 0) {
                            "WMS4.5-调试商品-004调试商品调试商品调试商品调试商品商品调试商品调试商品商品调试商品调试商品"
                        } else {
                            "WMS4.5-调试商品-004调试商品调试商品调"
                        },
                        appImgUrl = "https://obs-testzhzt.obs.cn-north-1.myhuaweicloud.com/2022/11/18/13402900-1f55-47ab-b292-ecb8adfbed1e.jpeg",
                        spuType = 1,
                        spuCode = "BK000000000008883",
                        salePrice = 0.01,
                        adaptedRecommend = GoodsEntity.AdaptedRecommend(
                            contentDesc = "《现实主义者》是一本值得一看的书，书中讲的内容是《现实主义者》是一本值得"
                        ),
                        pressInfo = PressEntity(
                            pressName = "新华社"
                        ),
                        authorAdapter = authorList as ArrayList<AuthorBean>,
                        goodsActivityDTOS = activityList,
                    )
                )
            }
            classifyList.add(
                GoodsCategoryEntity(
                    categoryName = "科幻小说$i",
                    goodsList = goodsList
                )
            )
        }
        binding.libMarketActivityNormalMuseumClassifyView.bindData(classifyList)
    }

    /**
     * 初始化更多推荐tab
     */
    private fun initRecommendIndicator() {
        binding.libMarketActivityNormalMuseumRecommendPager.adapter = recommendAdapter
        mFragments.clear()
        categoryList.forEach { category ->
            mFragments.add(
                ARouter.getInstance()
                    .build(Router.FragmentScope.culturalMuseumRecommendFragment)
                    .withParcelable(CommonConstant.BundleKey.CATEGORY_INFO, category)
                    .navigation() as Fragment
            )
        }
        recommendAdapter.notifyDataSetChanged()
        val titleList = mutableListOf<String>()
        categoryList.forEach {
            titleList.add(it.tabName)
        }
        initMagicIndicator(
            context = this,
            indicator = binding.libMarketActivityNormalMuseumRecommendIndicator,
            titleList = titleList,
            viewPager = binding.libMarketActivityNormalMuseumRecommendPager,
            indicatorStyle = CommonTabAdapter.INDICATOR_STYLE_NINE
        )
    }

}