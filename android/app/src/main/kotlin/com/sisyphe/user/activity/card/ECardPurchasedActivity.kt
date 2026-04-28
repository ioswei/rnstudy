package com.sisyphe.user.activity.card

import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.viewModel.MoneyCardViewModel

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightModeFullScreen
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.gaea.pojo.CommonRequest

import com.sisyphe.framework.networkAvailable
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.adapter.ECardPurchasedAdapter
import com.sisyphe.user.activity.card.dialog.CardDetailEditDialog
import com.sisyphe.user.activity.card.dialog.CardDetailHintDialog
import com.sisyphe.mobile.databinding.LibUserActivityECardPurchasedBinding
import com.sisyphe.user.event.CardPackagesUpdateEvent
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus

@Route(path = Router.ActivityScope.eCardPurchased, name = "已购电子卡")
@AndroidEntryPoint
class ECardPurchasedActivity : AppCompatActivity() {

    lateinit var binding: LibUserActivityECardPurchasedBinding

    private val moneyCardViewModel: MoneyCardViewModel by viewModels()

    private val mAdapter by lazy {
        ECardPurchasedAdapter(this) { type, entity ->
            when (type) {
                ECardPurchasedAdapter.ClickType.BINDING -> {
                    /*绑定*/
                    entity.certificateDetailResVo?.let { bindingCard(it) }
                }

                ECardPurchasedAdapter.ClickType.PRESENT -> {
                    /*赠送*/
                    entity.certificateDetailResVo?.let { presentCard(it) }
                }
            }
        }
    }
    private var pageIndex: Int = 0
    private var pageSize: Int = 15

    private var bindHintDialog: CardDetailHintDialog? = null
    private var bindDialog: CardDetailEditDialog? = null

    private var skeleton: ViewSkeletonScreen? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityECardPurchasedBinding.inflate(layoutInflater)
        setContentView(binding.root)

        statusBarLightModeFullScreen()
        setStatusBarColor(android.R.color.transparent)

        ARouter.getInstance().inject(this)

        initView()
        initData()
    }

    private fun initView() {
        skeleton =
            SkeletonUtil.show(binding.libUserActivityECardPurchasedSkeleton, com.sisyphe.framework.R.layout.lib_skeleton_activity_ecard_purchased)
        binding.libUserActivityECardPurchasedTitle.apply {
            setTitleContent("已购电子卡")
            setStateBarVisible(View.VISIBLE)
            setBgColor(Color.parseColor("#FAFAFA"))
            setClickBlock {
                finish()
            }
        }
        initFailed()
        binding.libUserCardDetailRefresh.apply {
            setOnRefreshListener { getData(true) }
            setOnLoadMoreListener { getData() }
        }
    }

    private fun initData() {
        binding.libUserActivityECardPurchasedRecycler.apply {
            adapter = mAdapter
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            addItemDecoration(object : RecyclerView.ItemDecoration() {
                override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                    super.getItemOffsets(outRect, view, parent, state)
                    outRect.bottom = 16f.roundPx()
                }
            })
        }
        getData(true)
    }

    private fun hideSkeleton() {
        if (skeleton != null) {
            skeleton?.hide()
            skeleton = null
            binding.libUserActivityECardPurchasedSkeleton.visibility = View.GONE
        }
    }

    private fun getData(isFirstPage: Boolean = false) {
        if (isFirstPage) {
            pageIndex = 1
        } else {
            pageIndex += 1
        }
        moneyCardViewModel.queryUserElectronicsCardList(
            CommonRequest(
                pageNum = pageIndex,
                pageSize = pageSize
            )
        ).observe(this) {
            it.response?.let { response ->
                if (pageIndex == 1) {
                    mAdapter.setData(response.data?.records)
                } else {
                    mAdapter.addData(response.data?.records)
                }
                onFailed(FailedView.FAILED_NORMAL)
                if (response.data?.hasNextPage == true) {
                    binding.libUserCardDetailRefresh.setEnableLoadMore(true)
                } else {
                    binding.libUserCardDetailRefresh.setEnableLoadMore(false)
                }
            } ?: it.errorResponse?.let {
                onFailed(FailedView.V2_NET_FAIL)
            }
            hideSkeleton()
            binding.libUserCardDetailRefresh.apply {
                finishLoadMore()
                finishRefresh()
            }
        }
    }

    /**
     * 绑定卡片(显示绑定提示)
     */
    private fun bindingCard(entity: StoredValueCardEntity) {
        bindHintDialog = CardDetailHintDialog { clickType ->
            if (clickType > 0) {
                showBindDialog(entity)
            }
            bindHintDialog?.dismiss()
        }
        bindHintDialog?.apply {
            setContentStr("绑定后无法解绑，也无法再赠送给他人，确认立即绑定到当前账户？")
            setCancelStr("取消")
            setConfirmStr("确认绑定")
        }
        bindHintDialog?.show(supportFragmentManager, "unbindHintDialog")
    }

    /**
     * 绑定卡片(显示绑定弹框)
     */
    private fun showBindDialog(entity: StoredValueCardEntity) {
        bindDialog = CardDetailEditDialog(
            showType = CardDetailEditDialog.ShowType.BIND_E_CARD,
            verificationCode = entity.certificateCode ?: ""
        ) {
            bindDialog?.dismiss()
            binding.libUserCardDetailRefresh.autoRefresh()
            EventBus.getDefault().post(CardPackagesUpdateEvent())
        }
        bindDialog?.show(supportFragmentManager, "bindDialog")
    }

    /**
     * 赠送卡片
     */
    private fun presentCard(entity: StoredValueCardEntity) {
        moneyCardViewModel.queryExchangeCode(entity.certificateCode ?: "").observe(this) {
            it.response?.let { response ->
                if (response.data?.get("isSuccess") == "true") {
                    val copyStr = response.data?.get("content")
                    try {
                        //获取剪贴板管理器
                        val cm = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
                        // 创建普通字符型ClipData
                        val mClipData = ClipData.newPlainText("Label", copyStr)
                        // 将ClipData内容放到系统剪贴板里。
                        cm.setPrimaryClip(mClipData)
                        toast("兑换码已成功复制，可分享给好友进行兑换")
                    } catch (e: Exception) {

                    }
                } else {
                    response.data?.get("content")?.let { content -> toast(content) }
                }
            } ?: it.errorResponse?.let {
                toast("网络不可用，请稍后再试")
            }
        }
    }

    private fun initFailed() {
        binding.libUserActivityECardPurchasedFailed.apply {
            setViewBackGround(Color.parseColor("#FAFAFA"))
            val drawable = ResourcesCompat.getDrawable(resources, R.drawable.lib_user_fragment_card_packages_card_fail_ico, null)
//            setFailedNetIco(drawable)
//            setFailedNetTips("网络不可用，请稍后再试")
            setFailedDataIco(drawable)
            setFailedDataTips("暂无卡片~")
            setRefreshShow(false)
            setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
                override fun onRefresh() {
                }
            })
        }
    }

    private fun onFailed(failType: Int) {
        binding.libUserActivityECardPurchasedTitle.apply {
            setBgColor(Color.parseColor("#FFFFFF"))
        }
        if (!this.networkAvailable()) {
            //没有网络
            binding.libUserActivityECardPurchasedFailed.setFailedType(FailedView.FAILED_NET)
            toast("网络不可用，请稍后再试")
        } else {
            //有网络
            when (failType) {
                FailedView.V2_NET_FAIL -> {
                    //没有网络
                    binding.libUserActivityECardPurchasedFailed.setFailedType(FailedView.V2_NET_FAIL)
                }

                FailedView.V2_NO_DATA -> {
                    binding.libUserActivityECardPurchasedFailed.setFailedType(FailedView.V2_NO_DATA)
                    binding.libUserActivityECardPurchasedFailed.setFailedDataTips("暂无卡片~")
                }

                FailedView.FAILED_NORMAL -> {
                    if (mAdapter.itemCount > 0) {
                        binding.libUserActivityECardPurchasedTitle.apply {
                            setBgColor(Color.parseColor("#00FFFFFF"))
                        }
                        binding.libUserActivityECardPurchasedFailed.setFailedType(FailedView.FAILED_NORMAL)
                    } else {
                        binding.libUserActivityECardPurchasedFailed.setFailedType(FailedView.V2_NO_DATA)
                        binding.libUserActivityECardPurchasedFailed.setFailedDataTips("暂无卡片~")
                    }
                }
            }
        }
    }

}