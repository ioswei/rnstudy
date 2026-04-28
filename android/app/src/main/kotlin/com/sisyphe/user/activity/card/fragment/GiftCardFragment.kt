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
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.entity.StoredValueCardEntity
import com.sisyphe.toolkit.Router
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.CardOnItemClickListener
import com.sisyphe.user.activity.card.CardPackagesActivity
import com.sisyphe.user.activity.card.adapter.CardAdapter
import com.sisyphe.mobile.databinding.LibUserFragmentCardPackagesGiftCardBinding
import com.sisyphe.user.event.CardPackagesDataTransmitEvent
import com.sisyphe.user.event.CardPackagesItemDataTransmitEvent
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 我的卡包-礼品卡
 */
@Route(path = Router.FragmentScope.giftCardFragment, name = "礼品卡")
@AndroidEntryPoint
class GiftCardFragment : Fragment() {

    private var mainBinding: LibUserFragmentCardPackagesGiftCardBinding? = null

    private val mAdapter: CardAdapter by lazy { CardAdapter(childFragmentManager, CardAdapter.GIFT_CARD) }
    private val mLayoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        mainBinding = LibUserFragmentCardPackagesGiftCardBinding.inflate(inflater, container, false)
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
                val keyValueCardEntity = event.cardBeansKeyValue
                val giftCardsEntitys = keyValueCardEntity[CardPackagesActivity.CARD_TYPE_GIFT]
                if (giftCardsEntitys != null && giftCardsEntitys.size > 0) {
                    mAdapter.setData(giftCardsEntitys)
                    onFailed(FailedView.FAILED_NORMAL)
                } else {
                    onFailed(FailedView.V2_NO_DATA)
                }
            }
        }
    }

    private fun initView() {
        mainBinding?.libUserFragmentCardPackagesGiftCardRecyclerView.apply {
            this?.layoutManager = mLayoutManager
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
        mainBinding?.libUserFragmentCardPackagesGiftCardFail?.setViewBackGround(Color.parseColor("#FFFFFF"))
        val drawable =
            ResourcesCompat.getDrawable(resources, R.drawable.lib_user_fragment_card_packages_card_fail_ico, null)
        mainBinding?.libUserFragmentCardPackagesGiftCardFail?.setFailedNetIco(drawable)
        mainBinding?.libUserFragmentCardPackagesGiftCardFail?.setFailedNetTips("网络不可用，请稍后再试")
        mainBinding?.libUserFragmentCardPackagesGiftCardFail?.setFailedDataIco(drawable)
        mainBinding?.libUserFragmentCardPackagesGiftCardFail?.setFailedDataTips("暂无卡片，去绑定一张吧")
        mainBinding?.libUserFragmentCardPackagesGiftCardFail?.setRefreshShow(true)
    }

    /**
     * 处理数据异常界面显示
     */
    fun onFailed(hintType: Int) {
        when (hintType) {
            FailedView.V2_NET_FAIL -> {
                //没有网络
                mainBinding?.libUserFragmentCardPackagesGiftCardFail?.setFailedType(FailedView.V2_NET_FAIL)
            }

            FailedView.V2_NO_DATA -> {
                mainBinding?.libUserFragmentCardPackagesGiftCardFail?.setFailedType(FailedView.V2_NO_DATA)
                mainBinding?.libUserFragmentCardPackagesGiftCardFail?.setFailedDataTips("暂无卡片，去绑定一张吧")
            }

            FailedView.FAILED_NORMAL -> {
                mainBinding?.libUserFragmentCardPackagesGiftCardFail?.setFailedType(FailedView.FAILED_NORMAL)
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