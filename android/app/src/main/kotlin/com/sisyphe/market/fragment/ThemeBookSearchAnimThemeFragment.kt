package com.sisyphe.market.fragment

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.widget.GridSpacingItemDecoration
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.market.activity.adapter.ThemeBookSearchThemeListAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityThemeBookSearchThemeBookCoverListBinding
import com.sisyphe.market.event.ThemeBookSearchThemeListEvent
import com.sisyphe.toolkit.Router
import com.troy.Trojan
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject


@Route(path = Router.FragmentScope.ThemeBookSearchAnimThemeFragment, name = "新版主题找书-主题列表页")
@AndroidEntryPoint
class ThemeBookSearchAnimThemeFragment : Fragment() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private lateinit var mBinding: LibMarketActivityThemeBookSearchThemeBookCoverListBinding

    private var mAllData: MutableList<GoodsEntity> = mutableListOf()

    @Inject
    lateinit var mainAdapter: ThemeBookSearchThemeListAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        mBinding = LibMarketActivityThemeBookSearchThemeBookCoverListBinding.inflate(inflater, container, false)
        return mBinding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        EventBus.getDefault().register(this)
        initView()
    }

    override fun onAttach(context: Context) {
        super.onAttach(context)
        ARouter.getInstance().inject(this)
    }

    private fun initView() {
        with(mBinding.libMarketActivityThemeBookSearchThemeBookCoverListRecyclerview) {
            layoutManager = GridLayoutManager(activity, 3)
            addItemDecoration(GridSpacingItemDecoration(3, 7, 7, false))
            adapter = mainAdapter
        }
    }

    /**
     * 主题页数据和主题商品数据是公用的同一个接口
     * 页面数据更新后需要对应提示对方进行修改
     */
    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            //数据同步
            is ThemeBookSearchThemeListEvent -> {
                if (event.type == 0) {
                    return
                }
                mAllData.clear()
                mAllData.addAll(event.goodsList!!)
                mainAdapter.insertData(mAllData, event.hasData)
                val isNeedScrollToTop = event.needScrollToTop
                trojan.debug("isNeedScrollToTop=$isNeedScrollToTop")
                if (isNeedScrollToTop) {
                    //滑动到顶部
                    Handler(Looper.getMainLooper()).postDelayed({
                        (mBinding.libMarketActivityThemeBookSearchThemeBookCoverListRecyclerview.layoutManager as GridLayoutManager).scrollToPositionWithOffset(
                            0,
                            0
                        )
                    }, 700)
                }
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

}