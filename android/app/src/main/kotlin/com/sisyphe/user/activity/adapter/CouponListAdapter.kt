package com.sisyphe.user.activity.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.CouponView
import com.sisyphe.gaea.pojo.response.CouponResponseX
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.getCouponRuleProtocol
import com.sisyphe.mobile.databinding.LibUserAdapterCouponListBinding
import com.sisyphe.user.fragment.CouponListFragment
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class CouponListAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = mutableListOf<CouponResponseX.ListBean>()

    var couponType: CouponListFragment.CouponType = CouponListFragment.CouponType.COUPON_NORMAL

    private var block: (CouponResponseX.ListBean) -> Unit = {}

    fun setBlock(block: (CouponResponseX.ListBean) -> Unit) {
        this.block = block
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return Holder(LibUserAdapterCouponListBinding.inflate(LayoutInflater.from(context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.binding.libUserAdapterCouponListCardRulesLabel.apply {
                visibility = if (position == 0) View.VISIBLE else View.GONE
                setRepeatClickListener {
                    holder.binding.libUserAdapterCouponListCardRules.performClick()
                }
            }
            holder.binding.libUserAdapterCouponListCardRules.apply {
                visibility = if (position == 0) View.VISIBLE else View.GONE
                setRepeatClickListener {
                    ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                        .withString(CommonConstant.BundleKey.TITLE, "优惠券规则说明")
                        .withString(CommonConstant.BundleKey.TURN_URL, getCouponRuleProtocol())
                        .navigation()
                }
            }

            holder.binding.libUserAdapterCouponListCard.apply {
                setFromType(CouponView.FromType.TYPE_COUPON_LIST)
                setData(bean)
                setBlock { clickType, entity ->
                    if (clickType == CouponView.ClickType.TYPE_DETAIL && entity is CouponResponseX.ListBean) {
                        if ("1" == entity.couponStatus) {
                            block.invoke(entity)
                        }
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    /**
     * 新增
     */
    fun insertData(arrayList: MutableList<CouponResponseX.ListBean>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    /**
     * 追加
     */
    fun addData(arrayList: MutableList<CouponResponseX.ListBean>) {
        this.arrayList.apply {
            addAll(arrayList)
        }
        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibUserAdapterCouponListBinding) : RecyclerView.ViewHolder(binding.root)

}