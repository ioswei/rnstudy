package com.sisyphe.market.fragment

import android.os.Bundle
import androidx.recyclerview.widget.StaggeredGridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.BaseBindingFragment
import com.sisyphe.gaea.pojo.market.entity.MarketHomeHotWordEntity
import com.sisyphe.mobile.databinding.LibMarketFragmentMarketHomeHotWordsBinding
import com.sisyphe.market.fragment.adapter.MarketHomeHotWordsAdapter
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint

/**
 * 商城首页-大家都在看（热词搜索）
 */
@Route(path = Router.FragmentScope.hotWordsFragment, name = "商城首页-大家都在看")
@AndroidEntryPoint
class MarketHomeHotWordsFragment :
    BaseBindingFragment<LibMarketFragmentMarketHomeHotWordsBinding>() {

    @Autowired(name = CommonConstant.BundleKey.HOT_WORD_INFO)
    @JvmField
    var categoryInfo: MarketHomeHotWordEntity? = null

    private val mAdapter by lazy {
        MarketHomeHotWordsAdapter()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
    }

    override fun initView() {
        mViewBinding.libMarketFragmentMarketHomeHotWordsRecyclerView.apply {
            layoutManager = StaggeredGridLayoutManager(3, StaggeredGridLayoutManager.VERTICAL)
            adapter = mAdapter
        }
    }

    override fun onVisibleChange(isVisible: Boolean) {
        if (isVisible) {
            mViewBinding.libMarketFragmentMarketHomeHotWordsRecyclerView.apply {
                if ((adapter?.itemCount ?: 0) > 0) {
                    scrollToPosition(0)
                }
            }
        }
    }

    override fun loadDataLazy() {
        val hotWordList = categoryInfo?.hotSearchWordsList ?: mutableListOf()

        mAdapter.setData(hotWordList, categoryInfo?.hotSearchWordsCategoryName ?: "")
    }


}