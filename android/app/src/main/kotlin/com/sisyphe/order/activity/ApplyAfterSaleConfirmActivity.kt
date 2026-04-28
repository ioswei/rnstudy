package com.sisyphe.order.activity

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter

import com.sisyphe.framework.dial
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.mobile.databinding.LibOrderActivityApplyAfterSaleConfirmBinding
import com.sisyphe.order.event.ClassCloseForAfterSale
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.onFilterShakeClick
import org.greenrobot.eventbus.EventBus

@Route(path = Router.ActivityScope.applyAfterSaleConfirm, name = "申请售后确认页")
class ApplyAfterSaleConfirmActivity : AppCompatActivity() {

    /**
     * 1 售后申请， 2 商品寄回
     */
    @Autowired(name = CommonConstant.BundleKey.SOURCE_FROM)
    @JvmField
    var sourceFrom = 1

    lateinit var binding: LibOrderActivityApplyAfterSaleConfirmBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibOrderActivityApplyAfterSaleConfirmBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
        ARouter.getInstance().inject(this)

        binding.libOrderActivityApplyAfterSaleConfirmNavBack.setOnClickListener {
            EventBus.getDefault().post(ClassCloseForAfterSale())
            onBackPressed()
        }

        when (sourceFrom) {
            1 -> {
                binding.libOrderActivityApplyAfterSaleConfirmTitle.text = "售后申请"
                binding.libOrderActivityApplyAfterSaleConfirmStatus.text = "售后申请已提交"
                binding.libOrderActivityApplyAfterSaleConfirmDescription.text = "您的售后申请已提交，请耐心等待客服审核处理。很抱歉给您带来不便，如有疑问请咨询客服。谢谢。"
            }

            2 -> {
                binding.libOrderActivityApplyAfterSaleConfirmTitle.text = "商品寄回"
                binding.libOrderActivityApplyAfterSaleConfirmStatus.text = "已提交"
                binding.libOrderActivityApplyAfterSaleConfirmDescription.text = "您的商品寄回信息已提交，请耐心等待客服处理，很抱歉给您带来不便，如有疑问请咨询客服。谢谢。"
            }
        }

        binding.libOrderActivityApplyAfterSaleConfirmBackToOrderButton.onFilterShakeClick {
            EventBus.getDefault().post(ClassCloseForAfterSale())
            onBackPressed()
        }

        binding.libOrderActivityApplyAfterSaleConfirmLinkMm.setOnClickListener {
            dial(CommonConstant.CALL_PHONE)
        }
    }
}