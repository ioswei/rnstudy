package com.sisyphe.market.view

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.market.entity.MarketHomeConvertEntity
import com.sisyphe.gaea.pojo.market.entity.RankingEntity
import com.sisyphe.mobile.databinding.LibMarketIndexAdapterItemRankingBinding
import com.sisyphe.market.fragment.adapter.MarketRankingAdapter
import com.sisyphe.toolkit.Router
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 商城首页-西西弗榜单控件
 */
@AndroidEntryPoint
class MarketIndexRankingView(context: Context) : ConstraintLayout(context) {

    val rankingBookEntitys = mutableListOf<RankingEntity>()

    @Inject
    lateinit var mAdapter: MarketRankingAdapter

    var binding: LibMarketIndexAdapterItemRankingBinding? = null

    init {
        binding = LibMarketIndexAdapterItemRankingBinding.inflate(LayoutInflater.from(context), this, true)
        layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)

        initView()
    }

    private fun initView() {
        with(binding?.libMarketIndexAdapterItemRankingRecyclerView) {
            layoutParams = ViewGroup.LayoutParams(screenWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
            val layoutManager = LinearLayoutManager(context)
            layoutManager.orientation = LinearLayoutManager.HORIZONTAL
            this?.layoutManager = layoutManager
            this?.adapter = mAdapter
        }
        jumpPage()
    }

    private fun jumpPage() {
        binding?.libMarketIndexAdapterItemRankingAll?.setRepeatClickListener {
            // 西西弗榜单页面跳转
            ARouter.getInstance().build(Router.ActivityScope.brandHomeActivity).navigation()
        }
    }

    fun updateRanking(rankingBookEntity: MarketHomeConvertEntity) {
        if (rankingBookEntity.isDiv == true) {
            binding?.libMarketIndexAdapterItemRankingDiv?.visibility = VISIBLE
        } else {
            binding?.libMarketIndexAdapterItemRankingDiv?.visibility = GONE
        }
        binding?.libMarketIndexAdapterItemRankingRecyclerView?.scrollToPosition(0)
        rankingBookEntitys.clear()
        rankingBookEntitys.addAll(rankingBookEntity.rankings ?: mutableListOf())
        mAdapter.setDatas(rankingBookEntitys)
    }
}