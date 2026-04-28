package com.sisyphe.user.activity.integral.dialog

import android.os.Bundle
import android.os.Handler
import android.view.*
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.GridLayoutManager.SpanSizeLookup
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.LuckyDrawResponse
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.integral.adapter.IntegralLuckyDrawGoingMoreAdapter
import com.sisyphe.mobile.databinding.LibUserDialogIntegralLuckyDrawGoingMoreBinding

/**
 * 抽奖弹窗-谢谢参与
 */
class IntegralLuckyDrawGoingMoreDialog(private val mDrawBean: MutableList<LuckyDrawResponse.DataBean>) : BaseDialogFragment(), View.OnClickListener {
    private var binding: LibUserDialogIntegralLuckyDrawGoingMoreBinding? = null

    private var mAdapter: IntegralLuckyDrawGoingMoreAdapter? = null

    override fun getGravity(): Int {
        return Gravity.TOP
    }

    override fun getWidth(): Int {
        return 300f.roundPx()
    }

    override fun getAnimationRes(): Int {
        return 0
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LibUserDialogIntegralLuckyDrawGoingMoreBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        initView()
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun initView() {
        val isAward = mDrawBean.any { entity -> entity.hasHit }
        binding?.libUserDialogIntegralLuckyDrawGoingMoreBgTopTitle?.apply {
            text = if (isAward) {
                "恭喜中奖"
            } else {
                "很遗憾，您没有中奖"
            }
        }
        binding?.libUserDialogIntegralLuckyDrawGoingMoreBgTopTitleBg?.apply {
            setImageResource(
                if (isAward) {
                    R.drawable.lib_user_ic_integral_lucky_more_title_one
                } else {
                    R.drawable.lib_user_ic_integral_lucky_more_title_two
                }
            )
        }
        binding?.libUserDialogIntegralLuckyDrawGoingMoreBgCommit?.apply {
            text = if (isAward) {
                "去查看"
            } else {
                "我知道了"
            }
            setRepeatClickListener {
                if (text.toString() == "我知道了") {
                    dismiss()
                } else {
                    ARouter.getInstance().build(Router.ActivityScope.luckyDrawRecordsActivity)
                        .navigation()
                }
            }
        }
        binding?.libUserDialogIntegralLuckyDrawGoingMoreBgTopSubTitle?.apply {
            visibility = if (isAward) {
                View.VISIBLE
            } else {
                View.GONE
            }
        }

        mAdapter = binding?.libUserDialogIntegralLuckyDrawGoingMoreBgCenterContent?.let {
            IntegralLuckyDrawGoingMoreAdapter(it)
        }
        binding?.libUserDialogIntegralLuckyDrawGoingMoreBgCenterContent?.apply {
            layoutManager = GridLayoutManager(context, 2, GridLayoutManager.VERTICAL, false).apply {
                spanSizeLookup = object : SpanSizeLookup() {
                    override fun getSpanSize(position: Int): Int {
                        return if (
                            (mAdapter?.itemCount ?: 0) % 2 > 0
                            && position == ((mAdapter?.itemCount ?: 0) - 1)
                        ) {
                            2
                        } else {
                            1
                        }
                    }
                }
            }
            adapter = mAdapter
        }
        mAdapter?.setData(mDrawBean)
        setAdapterData(0)
    }

    private fun setAdapterData(index: Int) {
        if (index < mDrawBean.size) {
            mAdapter?.setShowData(index)
            Handler().postDelayed({
                setAdapterData(index + 1)
            }, 300)
        }
    }

    override fun onClick(v: View?) {
        when (v?.id) {
            R.id.lib_user_dialog_integral_lucky_draw_going_thanks_bg_commit -> {
                dismiss()
            }
        }
    }

}