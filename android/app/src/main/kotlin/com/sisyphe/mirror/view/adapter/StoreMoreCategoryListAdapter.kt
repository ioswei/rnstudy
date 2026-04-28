package com.sisyphe.mirror.view.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.core.graphics.drawable.toBitmap
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.image.loadImage
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.entity.GoodsEntity
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibMirrorAdapterStoreDetailMoreCategoryItemBinding
import com.sisyphe.mobile.databinding.LibMirrorAdapterTravelMoreCategoryItemBinding
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import java.util.Locale

class StoreMoreCategoryListAdapter(private val context: Context, private val type: String) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = mutableListOf<MoreCategoryEntity>()

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return if (type == Router.ActivityScope.mirrorStoreHome)
            Holder(LibMirrorAdapterStoreDetailMoreCategoryItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
        else
            TravelHolder(LibMirrorAdapterTravelMoreCategoryItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        if (holder is Holder) {
            holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemTitle.text = String.format(Locale.CHINA, "%s", bean.title)
            holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemDescription.text = String.format(Locale.CHINA, "%s", bean.subTitle)

            when (bean.goodsList.size) {
                0 -> {
                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftBook.loadSrcImage(R.mipmap.lib_framework_new_book_pld)

                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftTitle.text = String.format(Locale.CHINA, "%s", "")

                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightBook.loadSrcImage(R.mipmap.lib_framework_new_book_pld)
                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightTitle.text = String.format(Locale.CHINA, "%s", "")
                }

                1 -> {

                    loadImage(
                        url = bean.goodsList[0].appImgUrl,
                        imageView = holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftBook
                    )

                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftTitle.text = String.format(Locale.CHINA, "%s", bean.goodsList[0].appShowName)

                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightBook.loadSrcImage(R.mipmap.lib_framework_new_book_pld)

                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightTitle.text = String.format(Locale.CHINA, "%s", "")
                }

                2 -> {
                    loadImage(
                        url = bean.goodsList[0].appImgUrl,
                        imageView = holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftBook
                    )
                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftTitle.text = String.format(Locale.CHINA, "%s", bean.goodsList[0].appShowName)
                    loadImage(
                        url = bean.goodsList[1].appImgUrl,
                        imageView = holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightBook
                    )

                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightTitle.text = String.format(Locale.CHINA, "%s", bean.goodsList[1].appShowName)
                }
            }

            holder.binding.root.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.mirrorGoodsList)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, bean.storeCode)
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, bean.refCode)
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, bean.title)
                    .navigation()
            }
        } else if (holder is TravelHolder) {
            holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemTitle.text = String.format(Locale.CHINA, "%s", bean.title)
            holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemDescription.text = String.format(Locale.CHINA, "%s", bean.subTitle)

            when (bean.goodsList.size) {
                0 -> {
                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftBook.loadSrcImage(R.mipmap.lib_framework_new_book_pld)
                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftTitle.text = String.format(Locale.CHINA, "%s", "")

                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightBook.loadSrcImage(R.mipmap.lib_framework_new_book_pld)
                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightTitle.text = String.format(Locale.CHINA, "%s", "")
                }

                1 -> {
                    loadImage(
                        url = bean.goodsList[0].appImgUrl,
                        imageView = holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftBook
                    )

                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftTitle.text = String.format(Locale.CHINA, "%s", bean.goodsList[0].appShowName)
                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightBook.loadSrcImage(R.mipmap.lib_framework_new_book_pld)
                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightTitle.text = String.format(Locale.CHINA, "%s", "")
                }

                2 -> {
                    loadImage(
                        url = bean.goodsList[0].appImgUrl,
                        imageView = holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftBook
                    )
                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemLeftTitle.text = String.format(Locale.CHINA, "%s", bean.goodsList[0].appShowName)

                    loadImage(
                        url = bean.goodsList[1].appImgUrl,
                        imageView = holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightBook
                    )
                    holder.binding.libMirrorAdapterStoreDetailMoreCategoryItemRightTitle.text = String.format(Locale.CHINA, "%s", bean.goodsList[1].appShowName)
                }
            }

            holder.binding.root.setRepeatClickListener {
                ARouter.getInstance()
                    .build(Router.ActivityScope.mirrorGoodsList)
                    .withString(CommonConstant.BundleKey.STORE_CURRENT_CODE, bean.storeCode)
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_CODE, bean.refCode)
                    .withString(CommonConstant.BundleKey.CATEGORY_CURRENT_NAME, bean.title)
                    .navigation()
            }

        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    private fun loadImage(url: String, imageView: ImageView) {
        imageView.loadImage(
            url = url,
            placeResource = R.mipmap.lib_framework_new_book_pld,
            errorResource = R.mipmap.lib_framework_new_book_pld,
            block = { isSuccess, drawable ->
                if (isSuccess) {
                    val width = drawable?.toBitmap()?.width ?: 0
                    val height = drawable?.toBitmap()?.height ?: 0
                    if (width >= height) {
                        imageView.scaleType = ImageView.ScaleType.FIT_CENTER
                    } else {
                        imageView.scaleType = ImageView.ScaleType.CENTER_CROP
                    }
                } else {
                    imageView.scaleType = ImageView.ScaleType.FIT_XY
                }
            }
        )
    }

    fun setData(arrayList: List<MoreCategoryEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemRangeChanged(0, arrayList.size)
    }

    fun updateData(refCode: String, arrayList: List<GoodsEntity>) {
        val position = this.arrayList.indexOfFirst { it.refCode == refCode }
        this.arrayList.find { refCode == it.refCode }?.goodsList?.apply {
            clear()
            addAll(arrayList)
        }

        notifyItemChanged(position)
    }

    inner class Holder(val binding: LibMirrorAdapterStoreDetailMoreCategoryItemBinding) : RecyclerView.ViewHolder(binding.root)
    inner class TravelHolder(val binding: LibMirrorAdapterTravelMoreCategoryItemBinding) : RecyclerView.ViewHolder(binding.root)

    class MoreCategoryEntity(val storeCode: String, val refCode: String, val title: String, val subTitle: String, var goodsList: MutableList<GoodsEntity> = mutableListOf())
}