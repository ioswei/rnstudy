package com.sisyphe.market.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.AuthorBean
import com.sisyphe.mobile.databinding.LibMarketAdapterProductDiscoverAutherBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 商品详情-发现-作者
 */
class ProductDiscoverAutherAdapter(context: Context, datas: ArrayList<AuthorBean>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private lateinit var mContext: Context

    private var datas = arrayListOf<AuthorBean>()

    init {
        mContext = context
        this.datas = datas
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return ViewHolder(LibMarketAdapterProductDiscoverAutherBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val item = datas[position]
        if (holder is ViewHolder) {
            item.run {
                holder.binding.libMarketAdapterProductDiscoverAutherLogo.text = if (authorName.isNotEmpty()) authorName.substring(0, 1) else ""
                holder.binding.libMarketAdapterProductDiscoverAutherName.text = authorName

                if (masterpiece.isNotEmpty()) {
                    holder.binding.libMarketAdapterProductDiscoverAutherBook.text = if (masterpiece.contains("《")) "主要作品 ${masterpiece}" else "主要作品 《${masterpiece}》"

                    holder.binding.libMarketAdapterProductDiscoverAutherBook.visibility = View.VISIBLE
                } else {
                    holder.binding.libMarketAdapterProductDiscoverAutherBook.visibility = View.GONE
                }
            }


            holder.binding.root.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.authorDetail)
                    .withString(CommonConstant.BundleKey.AUTHOR_CODE, item.authorCode)
                    .navigation()
            }

        }
    }

    override fun getItemCount() = datas.size

    inner class ViewHolder(val binding: LibMarketAdapterProductDiscoverAutherBinding) :
        RecyclerView.ViewHolder(binding.root)
}