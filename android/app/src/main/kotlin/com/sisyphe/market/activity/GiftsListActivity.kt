package com.sisyphe.market.activity

import android.graphics.Color
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.gauge.selector.viewmodel.SpecGiftsListEvent
import com.sisyphe.framework.event.GiftsListEvent
import com.sisyphe.market.fragment.GiftsListFragment
import com.sisyphe.mobile.R
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.convert
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus

@Route(path = Router.ActivityScope.giftsListActivity, name = "选规格赠品列表")
@AndroidEntryPoint
class GiftsListActivity : AppCompatActivity() {

    @Autowired(name = CommonConstant.BundleKey.GOODS_QUANTITY)
    @JvmField
    var quantity: Int = 0

    @Autowired(name = CommonConstant.BundleKey.GOODS_SKU_CODE)
    @JvmField
    var skuCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.GOODS_IS_COMBO)
    @JvmField
    var isCombo: Boolean = false

    @Autowired(name = CommonConstant.BundleKey.GOODS_ACTIVITY)
    @JvmField
    var goodsActivityEntity: GoodsActivityEntity? = null

    @Autowired(name = CommonConstant.BundleKey.GOODS_CODES)
    @JvmField
    var selectedGoodsSkuIds: ArrayList<String>? = null

    @Autowired(name = CommonConstant.BundleKey.IS_FROM_SPEC_TOP)
    @JvmField
    var isFromSpecTop: Boolean = false

    @Autowired(name = CommonConstant.BundleKey.SPEC_TOP_UNABLE_SELECT)
    @JvmField
    var specTopIsUnableChoose: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.lib_market_activity_gifts_list)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        ARouter.getInstance().inject(this)

        initView()
    }

    private fun initView() {
        val mFragment = GiftsListFragment { _, selectedGoodsSkuIds, selectedGoods ->
            selectedGoodsSkuIds?.let {
                if (isFromSpecTop) {
                    EventBus.getDefault().post(
                        SpecGiftsListEvent(
                            goodsActivityCode = goodsActivityEntity?.activityCode,
                            skuCodes = selectedGoodsSkuIds,
                            goodsList = selectedGoods
                        )
                    )
                } else {
                    EventBus.getDefault().post(
                        GiftsListEvent(
                            goodsActivityCode = goodsActivityEntity?.activityCode,
                            skuCodes = selectedGoodsSkuIds,
                            goodsList = selectedGoods ?: arrayListOf()
                        )
                    )
                }
            }
            finish()
        }


        mFragment.arguments = Bundle().apply {
            putParcelable("entity", goodsActivityEntity)
            putString("skuCode", skuCode)
            putBoolean(CommonConstant.BundleKey.GOODS_IS_COMBO, isCombo)
            putInt("quantity", quantity)
            putBoolean("onlyLook", specTopIsUnableChoose)
            putString(CommonConstant.BundleKey.SOURCE_FROM, Router.ActivityScope.giftsListActivity)
            putStringArrayList("selectedGoodsSkuIds", selectedGoodsSkuIds?.convert())
        }
        supportFragmentManager.beginTransaction()
            .add(R.id.lib_market_activity_gifts_list_content, mFragment)
            .commit()
    }

}