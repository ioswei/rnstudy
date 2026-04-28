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
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserFragmentHomeUserCenterButtonItemBinding

/**
 * 用户中心首页-按钮
 * */
class UserCenterButtonsAdapter(context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private var mButtonBeans = mutableListOf<ButtonBean>()
    private val mContext = context
    private var mItemClickListener: ItemClickListener? = null

    fun setOnItemClickListener(itemClickListener: ItemClickListener) {
        mItemClickListener = itemClickListener
    }

    inner class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.lib_user_fragment_home_user_center_button_item_ico)
        val title: TextView = itemView.findViewById(R.id.lib_user_fragment_home_user_center_button_item_txt)
        val count: TextView = itemView.findViewById(R.id.lib_user_fragment_home_user_center_button_item_count)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibUserFragmentHomeUserCenterButtonItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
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
        val count = button.count

        mHolder.title.text = title
        if (icon > 0) {
            mHolder.icon.setImageResource(icon)
        } else {
            mHolder.icon.setImageResource(R.drawable.lib_user_home_ic_order_normal)
        }
        if (count > 0) {
            val countVal = if (count > 99) {
                " 99+ "
            } else {
                " $count "
            }
            mHolder.count.text = countVal
            mHolder.count.visibility = View.VISIBLE
        } else {
            mHolder.count.visibility = View.GONE
        }

        mHolder.itemView.setRepeatClickListener {
            if (mItemClickListener != null) {
                mItemClickListener?.onItemClick(button, position)
            }
        }
    }

    /**
     * 一次性添加（用于初始化或者刷新列表）
     * */
    fun addAllData(titles: Array<String>, icons: Array<Int>, counts: Array<Int>) {
        mButtonBeans = syncTitleIcon(titles, icons, counts)

        notifyDataSetChanged()
    }

    fun setNumData(key: String, count: Int) {
        for (i in 0 until mButtonBeans.size) {
            val title = mButtonBeans[i].title
            if (key == title) {
                mButtonBeans[i].count = count
            }
        }

        notifyDataSetChanged()
    }

    private fun syncTitleIcon(titles: Array<String>, icons: Array<Int>, counts: Array<Int>): MutableList<ButtonBean> {
        val buttons = mutableListOf<ButtonBean>()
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
                val button = ButtonBean(title, icons[i], count, null)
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
                val button = ButtonBean(titles[i], icon, count, null)
                buttons.add(button)
            }
        }
        return buttons
    }


    /**
     * 设置Bean数据
     * */
    @Deprecated("")
    fun setBean(key: String, bean: Any?) {
        for (i in 0 until mButtonBeans.size) {
            val title = mButtonBeans[i].title
            if (key == title) {
                mButtonBeans[i].bean = bean
            }
        }
    }

    data class ButtonBean(var title: String, var icon: Int, var count: Int, var bean: Any?)

    interface ItemClickListener {
        fun onItemClick(button: ButtonBean, position: Int)
    }
}

