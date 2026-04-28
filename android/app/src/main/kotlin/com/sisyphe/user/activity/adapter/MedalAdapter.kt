package com.sisyphe.user.activity.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.user.response.UserMedalResponse
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserAdapterUserMedalItemBinding

class MedalAdapter(private val block: ((UserMedalResponse.UserMedalBean.UserMedalEntity) -> Unit)?) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = ArrayList<Any>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(LibUserAdapterUserMedalItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int = arrayList.size

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is ViewHolder) {
            if (getItemViewType(position) == ItemType.TYPE_MEDAL.type) {
                val item = arrayList[position] as UserMedalResponse.UserMedalBean.UserMedalEntity
                holder.binding.apply {
                    libUserAdapterMedalLogo.apply {
                        loadSrcImage(if (item.light) item.badgeImage else item.closeBadgeImage)
                        setRepeatClickListener {
                            block?.invoke(item)
                        }
                    }
                    libUserAdapterMedalName.text = item.badgeName
                }
            } else {
                holder.binding.apply {
                    libUserAdapterMedalLogo.setImageResource(R.drawable.lib_user_medal_default_image)
                    libUserAdapterMedalLogo.setRepeatClickListener { }
                    libUserAdapterMedalName.text = "敬请期待"
                }
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        val item = arrayList[position]
        return if (item is UserMedalResponse.UserMedalBean.UserMedalEntity) {
            ItemType.TYPE_MEDAL.type
        } else {
            ItemType.TYPE_MORE_MEDAL.type
        }
    }

    inner class ViewHolder(val binding: LibUserAdapterUserMedalItemBinding) : RecyclerView.ViewHolder(binding.root)

    /**
     * 设置数据
     */
    fun setData(data: ArrayList<Any>) {
        arrayList.clear()
        arrayList.addAll(data)
        notifyDataSetChanged()
    }

    enum class ItemType(val type: Int, val value: String) {
        TYPE_MEDAL(1, "勋章"),
        TYPE_MORE_MEDAL(2, "活动结束，更多勋章即将上线")
    }
}