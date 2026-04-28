package com.sisyphe.mirror.adapter

import android.content.Context
import android.graphics.drawable.Drawable
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.bumptech.glide.Glide
import com.bumptech.glide.request.target.CustomTarget
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.mobile.databinding.LibMirrorAdapterWinWillIntroductionItemBinding
import com.sisyphe.toolkit.Router
import dagger.hilt.android.qualifiers.ActivityContext
import javax.inject.Inject

class WinWillIntroductionAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {
    private val arrayList: MutableList<String> = mutableListOf()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = LibMirrorAdapterWinWillIntroductionItemBinding.inflate(LayoutInflater.from(context), parent, false)
        return Holder(binding)
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            context.let {
                Glide.with(it).asDrawable()
                    .load(bean)
                    .into(object : CustomTarget<Drawable>() {
                        override fun onResourceReady(resource: Drawable, transition: com.bumptech.glide.request.transition.Transition<in Drawable>?) {
                            var height = resource.intrinsicHeight
                            var width = resource.intrinsicWidth
                            var screenW = screenWidth
                            var viewHeight = screenW * height / width
                            holder.binding.libMirrorAdapterIntroductionImageView.apply {
                                // 进行设置
                                layoutParams.width = screenW
                                layoutParams.height = viewHeight
                                requestLayout()
                            }
                            holder.binding.libMirrorAdapterIntroductionImageView.setImageDrawable(resource)
                        }

                        override fun onLoadCleared(placeholder: Drawable?) {
                        }
                    })
            }

            holder.binding.libMirrorAdapterIntroductionImageView.setRepeatClickListener {
                if (position == 6) {
                    ARouter.getInstance().build(Router.ActivityScope.winWillTalk)
                        .navigation()
                }
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun insertData(list: MutableList<String>?) {
        arrayList.clear()
        if (!list.isNullOrEmpty()) {
            arrayList.addAll(list)
        }
        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibMirrorAdapterWinWillIntroductionItemBinding) : RecyclerView.ViewHolder(binding.root)
}