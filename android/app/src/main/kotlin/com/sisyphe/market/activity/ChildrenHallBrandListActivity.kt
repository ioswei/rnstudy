package com.sisyphe.market.activity

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.statusBarHeight
import com.pocket.doraemon.systemBarAppearance
import com.gaea.viewModel.ChildrenHallViewModel
import com.sisyphe.framework.BitmapUtil
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.R
import com.sisyphe.market.activity.adapter.ChildrenHallBrandListAdapter
import com.sisyphe.mobile.databinding.LibMarketActivityChildrenHallBrandListBinding
import com.sisyphe.share.ShareNaviBarDialog
import com.sisyphe.share.bean.ShareEnum
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getChildrenHallBrandListProtocol
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@Route(path = Router.ActivityScope.childrenHallBrandListActivity, name = "少儿馆榜单列表")
@AndroidEntryPoint
class ChildrenHallBrandListActivity : AppCompatActivity() {

    private lateinit var binding: LibMarketActivityChildrenHallBrandListBinding

    private val childrenHallViewModel: ChildrenHallViewModel by viewModels()

    @Inject
    lateinit var childrenHallBrandListAdapter: ChildrenHallBrandListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibMarketActivityChildrenHallBrandListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        binding.libMarketActivityChildrenHallListHeaderView.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setPadding(0, statusBarHeight() + 32.roundPx(), 0, 0)
            }
        }

        binding.libMarketActivityChildrenHallListNavBack.setOnClickListener { onBackPressedDispatcher.onBackPressed() }

        binding.libMarketActivityChildrenHallListShare.setRepeatClickListener {
            ShareNaviBarDialog(shareDataConverter(), true, this@ChildrenHallBrandListActivity) {}.apply {
                isPosterShow = false
                open()
            }
        }

        with(binding.libMarketActivityChildrenHallListRefreshView) {
            setEnableLoadMore(false)
            setOnRefreshListener {
                requestChildrenHallBrandList()
            }
        }

        with(binding.libMarketActivityChildrenHallListRecyclerView) {
            layoutManager = LinearLayoutManager(this@ChildrenHallBrandListActivity)
            adapter = childrenHallBrandListAdapter
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestChildrenHallBrandList()
    }

    /**
     * 请求少儿馆榜单列表
     */
    private fun requestChildrenHallBrandList() {
        childrenHallViewModel.getChildrenHallBrandList().observe(this) { response ->
            binding.libMarketActivityChildrenHallListRefreshView.finishRefresh()
            response.response?.let {
                childrenHallBrandListAdapter.insert(it.data)
            } ?: response.errorResponse?.let {
                toast(it.errorMessage)
            }
        }
    }

    private fun shareDataConverter(): ShareObject {
        val mCoverBitmap = BitmapUtil.drawable2Bitmap(this, R.mipmap.lib_share_ic_children_hall_brand_list_share_cover)
        //处理分享链接
        val linkObject = ShareObject.LinkObject(
            "西西弗少儿馆热门排行榜",
            "西西弗少儿馆热门排行榜",
            "西西弗少儿馆热门排行榜",
            "每日更新，西西弗书友的心选好书",
            getChildrenHallBrandListProtocol(),
            null,
            mCoverBitmap
        )

        val specialObject = ShareObject.SpecialObject(
            type = ShareObject.SpecialType.ChildrenHallBrandList.type,
            activityId = "",
            title = "西西弗少儿馆热门排行榜",
            description = "每日更新，西西弗书友的心选好书"
        )

        val personalLetterObj = ShareObject.PersonalLetterObject(type = ShareObject.MessageType.SpecialGuard, specialObject = specialObject)

        return ShareObject(
            stype = ShareEnum.SourceType.MARKET_EXAMPLE_LIST,
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            linkObject = linkObject,
            personalLetterObject = personalLetterObj,
        )
    }

}