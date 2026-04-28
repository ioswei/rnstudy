package com.sisyphe.culture.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.constraintlayout.widget.ConstraintSet
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibCultureAdapterPhotoPreviewBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.gaea.pojo.response.CultureDetailResponse
import dagger.hilt.android.qualifiers.ActivityContext
import java.util.Locale
import javax.inject.Inject

class CulturePhotoReviewAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<ViewHolder>() {

    private var arrayList = arrayListOf<CultureDetailResponse.CultureInfoBean.CultureReviewEntity.PhotoReviewEntity>()

    private var onItemClickListener: (Int) -> Unit = {}

    fun setOnItemClickListener(onItemClickListener: (Int) -> Unit) {
        this.onItemClickListener = onItemClickListener
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        return Holder(LibCultureAdapterPhotoPreviewBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        if (holder is Holder) {
            val bean = arrayList[position]
            holder.binding.libCultureAdapterPhotoPreviewImageView.loadSrcImage(
                url = bean.imgUrl,
                placeResource = R.mipmap.lib_framework_pld_banner_square,
                errorResource = R.mipmap.lib_framework_pld_banner_square
            )

            if (1 == itemCount) {
                ConstraintSet().apply {
                    clone(holder.binding.root)
                    setDimensionRatio(R.id.lib_culture_adapter_photo_preview_image_view, "h,343:228")
                }.applyTo(holder.binding.root)
            } else if (1 < itemCount) {
                ConstraintSet().apply {
                    clone(holder.binding.root)
                    setDimensionRatio(R.id.lib_culture_adapter_photo_preview_image_view, "h,1:1")
                }.applyTo(holder.binding.root)
            }

            if (0 == bean.remainingCount) {
                holder.binding.libCultureAdapterPhotoPreviewRemainingCount.visibility = View.GONE
                holder.binding.root.setOnClickListener {
                    onItemClickListener(position)
                }
            } else {
                holder.binding.libCultureAdapterPhotoPreviewRemainingCount.visibility = View.VISIBLE
                holder.binding.libCultureAdapterPhotoPreviewRemainingCount.text = String.format(Locale.CHINA, "+%d", bean.remainingCount)
                holder.binding.root.setOnClickListener {
                    onItemClickListener(position)
                }
            }
        }
    }

    fun insert(arrayList: List<CultureDetailResponse.CultureInfoBean.CultureReviewEntity.PhotoReviewEntity>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        notifyDataSetChanged()
    }

    inner class Holder(val binding: LibCultureAdapterPhotoPreviewBinding) : ViewHolder(binding.root)
}