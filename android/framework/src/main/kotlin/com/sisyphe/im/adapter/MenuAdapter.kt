package com.sisyphe.im.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibMessageMenuHeadItemBinding
import com.sisyphe.im.bean.MessageMenuBean
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.roundPx
import javax.inject.Inject

class MenuAdapter @Inject constructor() : RecyclerView.Adapter<MenuAdapter.ViewHolder>() {

    var datas = mutableListOf<MessageMenuBean>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return ViewHolder(LibMessageMenuHeadItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (position in 0..datas.lastIndex) {
            val bean = datas[position]
            holder.binding.libMessageMenuItemImg.setImageResource(bean.imgResource)
            holder.binding.libMessageMenuItemTitle.text = bean.title
            holder.binding.libMessageMenuItemNum.apply {
                if (bean.count > 9) {
                    (layoutParams as ConstraintLayout.LayoutParams).rightMargin = 8f.roundPx()
                } else {
                    (layoutParams as ConstraintLayout.LayoutParams).rightMargin = 12f.roundPx()
                }
                setBadgeText(bean.count)
            }

            holder.itemView.setRepeatClickListener {
                when (position) {
                    0 -> {
                        ARouter.getInstance().build(Router.ActivityScope.noticeActivity)
                            .withInt(CommonConstant.BundleKey.STYLE, 1)
                            .navigation()
                    }

                    1 -> {
                        ARouter.getInstance().build(Router.ActivityScope.noticeActivity)
                            .withInt(CommonConstant.BundleKey.STYLE, 2)
                            .navigation()
                    }

                    2 -> {
                        ARouter.getInstance().build(Router.ActivityScope.commentAndPraiseActivity).navigation()
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return datas.size
    }

    override fun getItemViewType(position: Int): Int {
        return position
    }

    fun setData(list: MutableList<MessageMenuBean>?) {
        if (list != null) {
            datas = list
            notifyDataSetChanged()
        }
    }

    class ViewHolder(val binding: LibMessageMenuHeadItemBinding) : RecyclerView.ViewHolder(binding.root)
}