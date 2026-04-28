package com.sisyphe.share.view

import android.content.Context
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ViewHolder
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.Cache
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkAdapterAnniversaryMaterialMedalBinding
import com.sisyphe.framework.databinding.LibFrameworkSharePosterAnniversaryMaterialMedalStyleBinding
import com.sisyphe.framework.image.loadSrcImage
import com.sisyphe.share.bean.ShareObject
import com.sisyphe.share.utils.PosterBitmapEntity
import com.sisyphe.share.utils.PosterStyleWay
import com.sisyphe.toolkit.roundPx

/**
 * 分享30周年实物勋章
 */
class ShareAnniversaryMaterialMedalView(context: Context, block: (posterBitmap: PosterBitmapEntity) -> Unit) : BaseSharePosterView(context, block) {

    private var posterBinding: LibFrameworkSharePosterAnniversaryMaterialMedalStyleBinding? = null

    init {
        layoutParams = LayoutParams(screenWidth - 48f.roundPx(), ViewGroup.LayoutParams.MATCH_PARENT).apply {
            marginStart = 8f.roundPx()
        }
    }

    override fun bindPosterData(data: ShareObject?, qrcodeBitmap: Bitmap?) {
        posterBinding = LibFrameworkSharePosterAnniversaryMaterialMedalStyleBinding.inflate(LayoutInflater.from(context), null, false)

        posterBinding?.apply {
            data?.let {
                libSharePosterUserMedalStyleAvatar.loadSrcImage(
                    url = Cache.userInfo?.avatarUrl ?: "",
                    errorResource = R.drawable.lib_framework_man,
                    placeResource = R.drawable.lib_framework_man
                )

                libSharePosterUserMedalStyleUserName.text = String.format("%s", Cache.userInfo?.nickName)
                libFrameworkLibSharePosterUserMedalStyleStationName.text = String.format("在\u0020%s", data.normalObject?.title)
                libFrameworkLibSharePosterUserMedalStyleMedalView.loadSrcImage(
                    url = data.normalObject?.currentMedalEntity?.medalUrl ?: "",
                    errorResource = R.mipmap.lib_framework_pld_banner_square,
                    placeResource = R.mipmap.lib_framework_pld_banner_square
                )

                data.normalObject?.materialMedalList?.let {
                    libFrameworkLibSharePosterUserMedalStyleMedalList.apply {
                        layoutManager = LinearLayoutManager(context, LinearLayoutManager.HORIZONTAL, false)
                        adapter = object : RecyclerView.Adapter<ViewHolder>() {

                            override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
                                return Holder(LibFrameworkAdapterAnniversaryMaterialMedalBinding.inflate(LayoutInflater.from(parent.context), parent, false))
                            }

                            override fun getItemCount(): Int {
                                return it.size
                            }

                            override fun onBindViewHolder(holder: ViewHolder, position: Int) {
                                val bean = it[position]
                                if (holder is Holder) {
                                    holder.binding.libFrameworkAdapterAnniversaryMaterialMedalImageView.loadSrcImage(
                                        url = bean.medalUrl,
                                        placeResource = R.drawable.lib_search_activity_search_input_cursor_drawable,
                                        errorResource = R.drawable.lib_search_activity_search_input_cursor_drawable,
                                    )
                                }
                            }

                            inner class Holder(val binding: LibFrameworkAdapterAnniversaryMaterialMedalBinding) : ViewHolder(binding.root)
                        }
                    }
                }

                qrcodeBitmap?.let { bitmap ->
                    libSharePosterUserMedalStyleBottomView.setRqcode(bitmap)
                }
                setRationAndPostDelayed(this.root)
            }
        }
    }

    override fun getPosterStyleWay() = PosterStyleWay.STYLE_ONE

}