package com.sisyphe.user.fragment.adapter

import android.annotation.SuppressLint
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.pojo.response.UserCouponNumResponse
import com.sisyphe.gaea.pojo.response.UserIntegralInfoResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserFragmentHomeUserInfoFunctionListItemBinding

/**
 * 用户中心首页-功能按钮
 * */
class FunctionButtonsAdapter(context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private var mButtonBeans = mutableListOf<FunctionButton>()
    private val mContext = context
    private var mItemClickListener: ItemClickListener? = null

    fun setOnItemClickListener(itemClickListener: ItemClickListener) {
        mItemClickListener = itemClickListener
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.lib_user_fragment_home_user_info_function_list_item_ico)
        val title: TextView = itemView.findViewById(R.id.lib_user_fragment_home_user_info_function_list_item_txt)
        val count: TextView = itemView.findViewById(R.id.lib_user_fragment_home_user_info_function_list_item_count)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibUserFragmentHomeUserInfoFunctionListItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding.root)
    }

    override fun getItemCount(): Int {
        return mButtonBeans.size
    }

    @SuppressLint("UseCompatLoadingForDrawables")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val mHolder: ViewHolder = holder as ViewHolder
        //下标越界直接跳出
        if (mButtonBeans.size <= position) {
            return
        }
        val button = mButtonBeans[position]
        val title = button.title
        val icon = button.icon
        val countBean = button.bean

        mHolder.title.text = title
        var count = 0
        if (countBean is UserCouponNumResponse.DataBean) {
            count = countBean.unusedDiscountedPrice ?: 0
        }
        mHolder.count.visibility = View.VISIBLE
        when {
            count <= 0 -> {
                mHolder.count.visibility = View.GONE
            }

            count > 99 -> {
                mHolder.count.text = "   99+   "
            }

            count < 10 -> {
                mHolder.count.text = "$count"
            }

            else -> {
                mHolder.count.text = "  $count  "
            }
        }

        if (icon > 0) {
            mHolder.icon.setImageResource(icon)
        } else {
            mHolder.icon.setImageResource(R.drawable.lib_user_home_ic_function_normal)
        }

        mHolder.itemView.setRepeatClickListener {
            mItemClickListener?.onItemClick(button, position)
        }
    }

    /**
     * 一次性添加（用于初始化或者刷新列表）
     * */
    fun addAllData(titles: Array<String>, icons: Array<Int>, counts: Array<Int>) {
        mButtonBeans = syncTitleIcon(titles, icons, counts)

        notifyDataSetChanged()
    }

    private fun syncTitleIcon(titles: Array<String>, icons: Array<Int>, counts: Array<Int>): MutableList<FunctionButton> {
        val buttons = mutableListOf<FunctionButton>()
        if (titles.size < icons.size) {
            for (i in icons.indices) {
                var title = ""
                var count = 0
                if (i < titles.size) {
                    title = titles[i]
                }
                if (i < counts.size) {
                    count = counts[i]
                }
                val button = FunctionButton(title, icons[i], count)
                buttons.add(button)
            }
        } else {
            for (i in titles.indices) {
                var icon = -1
                var count = 0
                if (i < icons.size) {
                    icon = icons[i]
                }
                if (i < counts.size) {
                    count = counts[i]
                }
                val button = FunctionButton(titles[i], icon, count)
                buttons.add(button)
            }
        }
        return buttons
    }

    /**
     * 设置用户优惠券数量
     * */
    fun setCouponNum(key: String, couponNumBean: UserCouponNumResponse.DataBean?) {
        if (mButtonBeans[4].title == key) {
            if (couponNumBean != null) {
                mButtonBeans[4].bean = couponNumBean
            }
        }

        notifyDataSetChanged()
    }

    /**
     * 设置用户积分
     * */
    fun setUserIntegralInfo(key: String, integralInfoBean: UserIntegralInfoResponse.DataBean?) {
        if (mButtonBeans[3].title == key) {
            if (integralInfoBean != null) {
                mButtonBeans[3].bean = integralInfoBean
            }
        }
    }

    data class FunctionButton(var title: String, var icon: Int, var bean: Any)

    interface ItemClickListener {
        fun onItemClick(button: FunctionButton, position: Int)
    }
}

