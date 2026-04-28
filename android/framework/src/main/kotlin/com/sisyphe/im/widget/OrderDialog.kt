package com.sisyphe.im.widget

import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout.LayoutParams
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentPagerAdapter
import androidx.viewpager.widget.ViewPager
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibImDialogOrderLayoutBinding
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.im.fragment.OrderDialogChildOfflineFragment
import com.sisyphe.im.fragment.OrderDialogChildOnlineFragment
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx

/**
 *Created by chm
 *on 2020/11/10
 */
class OrderDialog : BaseDialogFragment() {

    var mDialogCallBack: (position: Int, data: Any) -> Unit = { _, _ -> }

    private var binding: LibImDialogOrderLayoutBinding? = null

    /**
     * 默认加载页
     */
    var pageNum = 1

    fun setOnDialogCallback(mDialogCallBack: (position: Int, data: Any) -> Unit) {//OrderNewListResponseX.DataBean
        this.mDialogCallBack = mDialogCallBack
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibImDialogOrderLayoutBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun getHeight(): Int {
        return 582f.roundPx()
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        dealBindingVpFragment()
    }

    fun open(fm: FragmentManager) {
        show(fm, OrderDialog::class.simpleName)
    }

    /**
     * 处理并绑定ViewPager
     */
    private fun dealBindingVpFragment() {
        val mVpAdapter = PagerAdapter(
            fm = childFragmentManager,
            callBack = mDialogCallBack
        )

        binding?.libImDialogOrderLayoutViewpager.apply {
            this?.adapter = mVpAdapter
            this?.addOnPageChangeListener(object : ViewPager.OnPageChangeListener {
                override fun onPageScrolled(
                    position: Int, positionOffset: Float, positionOffsetPixels: Int
                ) {
                }

                override fun onPageSelected(position: Int) {
                    when (position) {
                        0 -> {
                            //线上订单
                            dealTabSwitchSelect(binding?.libImDialogOrderLayoutTabOnline?.text.toString())
                        }

                        1 -> {
                            //线下订单
                            dealTabSwitchSelect(binding?.libImDialogOrderLayoutTabOffline?.text.toString())
                        }

                        2 -> {
                            //积分订单
                            dealTabSwitchSelect(binding?.libImDialogOrderLayoutTabIntegral?.text.toString())
                        }
                    }
                }

                override fun onPageScrollStateChanged(state: Int) {
                }
            })
            this?.offscreenPageLimit = 1
        }
        binding?.libImDialogOrderLayoutViewpager?.adapter?.notifyDataSetChanged()

        binding?.libImDialogOrderLayoutTabOnline?.apply {
            setRepeatClickListener {
                dealTabSwitchSelect(this.text.toString())
                binding?.libImDialogOrderLayoutViewpager?.currentItem = 0
            }
        }
        binding?.libImDialogOrderLayoutTabOffline?.apply {
            setRepeatClickListener {
                dealTabSwitchSelect(this.text.toString())
                binding?.libImDialogOrderLayoutViewpager?.currentItem = 1
            }
        }
        binding?.libImDialogOrderLayoutTabIntegral?.apply {
            setRepeatClickListener {
                dealTabSwitchSelect(this.text.toString())
                binding?.libImDialogOrderLayoutViewpager?.currentItem = 2
            }
        }
    }

    private fun dealTabSwitchSelect(tabType: String) {
        binding?.libImDialogOrderLayoutTabOnline?.apply {
            setTextColor(Color.parseColor("#7A7A7A"))
            setTypeface(null, Typeface.NORMAL)
        }
        binding?.libImDialogOrderLayoutTabOffline?.apply {
            setTextColor(Color.parseColor("#7A7A7A"))
            setTypeface(null, Typeface.NORMAL)
        }
        binding?.libImDialogOrderLayoutTabIntegral?.apply {
            setTextColor(Color.parseColor("#7A7A7A"))
            setTypeface(null, Typeface.NORMAL)
        }
        when (tabType) {
            binding?.libImDialogOrderLayoutTabOnline?.text.toString() -> {
                //线上订单
                val layoutParams = LayoutParams(0, 2.roundPx())
                layoutParams.bottomToBottom = LayoutParams.PARENT_ID
                layoutParams.leftToLeft = R.id.lib_im_dialog_order_layout_tab_online
                layoutParams.rightToRight = R.id.lib_im_dialog_order_layout_tab_online
                binding?.libImDialogOrderLayoutTabIndicator?.layoutParams = layoutParams

                binding?.libImDialogOrderLayoutTabOnline?.setTextColor(Color.parseColor("#000000"))
            }

            binding?.libImDialogOrderLayoutTabOffline?.text.toString() -> {
                //线下订单
                val layoutParams = LayoutParams(0, 2.roundPx())
                layoutParams.bottomToBottom = LayoutParams.PARENT_ID
                layoutParams.leftToLeft = R.id.lib_im_dialog_order_layout_tab_offline
                layoutParams.rightToRight = R.id.lib_im_dialog_order_layout_tab_offline
                binding?.libImDialogOrderLayoutTabIndicator?.layoutParams = layoutParams

                binding?.libImDialogOrderLayoutTabOffline?.setTextColor(Color.parseColor("#000000"))
            }

            binding?.libImDialogOrderLayoutTabIntegral?.text.toString() -> {
                //积分订单
                val layoutParams = LayoutParams(0, 2.roundPx())
                layoutParams.bottomToBottom = LayoutParams.PARENT_ID
                layoutParams.leftToLeft = R.id.lib_im_dialog_order_layout_tab_integral
                layoutParams.rightToRight = R.id.lib_im_dialog_order_layout_tab_integral
                binding?.libImDialogOrderLayoutTabIndicator?.layoutParams = layoutParams

                binding?.libImDialogOrderLayoutTabIntegral?.apply {
                    setTextColor(Color.parseColor("#000000"))
                    setTypeface(null, Typeface.BOLD)
                }
            }
        }
    }

    /**
     * 首页ViewPage适配器
     */
    class PagerAdapter(
        fm: FragmentManager,
        val callBack: (position: Int, data: Any) -> Unit
    ) : FragmentPagerAdapter(fm, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT) {

        override fun getCount(): Int {
            return 2
        }

        override fun getItem(position: Int): Fragment {
            val fragment = when (position) {
                0 -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.imOrderOnlineDialogFragment)
                        .withString(
                            CommonConstant.BundleKey.TAB_KEY, "线上订单"
                        )
                        .navigation() as Fragment
                }

                1 -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.imOrderOfflineDialogFragment)
                        .withString(
                            CommonConstant.BundleKey.TAB_KEY, "线下订单"
                        )
                        .navigation() as Fragment
                }

                else -> {
                    ARouter.getInstance()
                        .build(Router.FragmentScope.imOrderOnlineDialogFragment)
                        .withString(
                            CommonConstant.BundleKey.TAB_KEY, "线上订单"
                        )
                        .navigation() as Fragment
                }
            }
            if (fragment is OrderDialogChildOnlineFragment) {
                fragment.setOnDialogCallback(callBack)
            } else if (fragment is OrderDialogChildOfflineFragment) {
                fragment.setOnDialogCallback(callBack)
            }
            return fragment
        }
    }

}