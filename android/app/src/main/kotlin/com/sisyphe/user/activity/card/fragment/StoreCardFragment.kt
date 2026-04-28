package com.sisyphe.user.activity.card.fragment

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.res.ResourcesCompat
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.LinearTopSmoothScroller
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.SmoothScrollTopLayoutManager
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.px
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.CardOnItemClickListener
import com.sisyphe.user.activity.card.CardPackagesActivity
import com.sisyphe.user.activity.card.adapter.CardAdapter
import com.sisyphe.mobile.databinding.LibUserFragmentCardPackagesStoreCardBinding
import com.sisyphe.user.event.CardPackagesDataTransmitEvent
import com.sisyphe.user.event.CardPackagesItemDataTransmitEvent
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 我的卡包-储值卡
 */
@Route(path = Router.FragmentScope.storeCardFragment, name = "储值卡")
@AndroidEntryPoint
class StoreCardFragment : Fragment() {

    private var mainBinding: LibUserFragmentCardPackagesStoreCardBinding? = null

    private val mAdapter: CardAdapter by lazy { CardAdapter(childFragmentManager, CardAdapter.VALUE_CARD) }

    private val linearScroller by lazy {
        LinearTopSmoothScroller(context)
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        mainBinding = LibUserFragmentCardPackagesStoreCardBinding.inflate(inflater, container, false)
        return mainBinding?.root
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        super.onActivityCreated(savedInstanceState)
        ARouter.getInstance().inject(this)
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this)
        }
        initView()

        initFailedStatus()
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(event: Any?) {
        when (event) {
            is CardPackagesDataTransmitEvent -> {
                val anchorPointCertificateCode = event.certificateCode
                val keyValueCardEntity = event.cardBeansKeyValue
                val valueCardsEntitys = keyValueCardEntity[CardPackagesActivity.CARD_TYPE_VALUE]
                val cardList = valueCardsEntitys?.filter { it.isValueOrGiftTotalAmountEntity == false }
                if (valueCardsEntitys != null && valueCardsEntitys.size > 0 && (cardList?.size ?: 0) > 0) {
                    mAdapter.setData(valueCardsEntitys)
                    onFailed(FailedView.FAILED_NORMAL)

                    val position = anchorPointCertificateCode?.let { certificateCode -> mAdapter.getDiffPosition(certificateCode) }
                    if (position != null) {
                        (mainBinding?.libUserFragmentCardPackagesStoreCardRecyclerView?.layoutManager as SmoothScrollTopLayoutManager).startSmoothScroll(linearScroller.apply {
                            targetPosition = position
                        })
                    }
                } else {
                    onFailed(FailedView.V2_NO_DATA)
                }
            }
        }
    }


    private fun initView() {
        mainBinding?.libUserFragmentCardPackagesStoreCardRecyclerView.apply {
            this?.layoutManager = SmoothScrollTopLayoutManager(context, RecyclerView.VERTICAL, false)
            this?.adapter = mAdapter
            this?.itemAnimator = null

            mAdapter.setOnItemClickListener(object : CardOnItemClickListener {
                override fun onItemClick(cardEntity: StoredValueCardEntity) {
                    EventBus.getDefault().post(CardPackagesItemDataTransmitEvent(cardEntity))
                }
            })
        }
    }

    private fun initFailedStatus() {
        mainBinding?.libUserFragmentCardPackagesStoreCardFail?.setViewBackGround(Color.parseColor("#FFFFFF"))
        val drawable =
            ResourcesCompat.getDrawable(resources, R.drawable.lib_user_fragment_card_packages_card_fail_ico, null)
        mainBinding?.libUserFragmentCardPackagesStoreCardFail?.setFailedNetIco(drawable)
        mainBinding?.libUserFragmentCardPackagesStoreCardFail?.setFailedNetTips("网络不可用，请稍后再试")
        mainBinding?.libUserFragmentCardPackagesStoreCardFail?.setFailedDataIco(drawable)
        mainBinding?.libUserFragmentCardPackagesStoreCardFail?.setFailedDataTips("暂无卡片，去绑定一张吧")
        mainBinding?.libUserFragmentCardPackagesStoreCardFail?.setRefreshShow(true)
    }

    /**
     * 处理数据异常界面显示
     */
    fun onFailed(hintType: Int) {
        when (hintType) {
            FailedView.V2_NET_FAIL -> {
                //没有网络
                mainBinding?.libUserFragmentCardPackagesStoreCardFail?.setFailedType(FailedView.V2_NET_FAIL)
            }

            FailedView.V2_NO_DATA -> {
                mainBinding?.libUserFragmentCardPackagesStoreCardFail?.setFailedType(FailedView.V2_NO_DATA)
                mainBinding?.libUserFragmentCardPackagesStoreCardFail?.setFailedDataTips("暂无卡片，去绑定一张吧")
            }

            FailedView.FAILED_NORMAL -> {
                mainBinding?.libUserFragmentCardPackagesStoreCardFail?.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }

    override fun onDestroyView() {
        mainBinding = null
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        mAdapter.cancelAllTimers()
        super.onDestroyView()
    }
}