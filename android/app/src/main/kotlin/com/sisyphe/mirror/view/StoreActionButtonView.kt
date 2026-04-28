package com.sisyphe.mirror.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.gaea.entity.StoreInfoEntity
import com.sisyphe.mobile.R
import com.sisyphe.mirror.fragment.sealed.StoreType
import com.sisyphe.mobile.databinding.LibMirrorLayoutStoreActionButtonBinding

class StoreActionButtonView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding = LibMirrorLayoutStoreActionButtonBinding.inflate(LayoutInflater.from(context), this)

    /**
     * 设置标头样式
     */
    fun setStoreType(storeType: StoreType, storeInfoEntity: StoreInfoEntity) {
        val telephone = storeInfoEntity.showPhone
        if (telephone.isEmpty()) {
            binding.libMirrorFragmentStoreDetailActionButtonTelephone.visibility = View.GONE
        }
        when (storeType) {
            StoreType.RedLabel -> {
                binding.libMirrorFragmentStoreDetailActionButtonTelephone.setImageResource(R.mipmap.lib_mirror_ic_store_telephone_red)
                binding.libMirrorFragmentStoreDetailActionButtonLocation.setImageResource(R.mipmap.lib_mirror_ic_store_location_red)
                binding.libMirrorFragmentStoreDetailActionButtonShare.setImageResource(R.mipmap.lib_mirror_ic_store_share_red)
            }

            StoreType.GreenLabel -> {
                binding.libMirrorFragmentStoreDetailActionButtonTelephone.setImageResource(R.mipmap.lib_mirror_ic_store_telephone_green)
                binding.libMirrorFragmentStoreDetailActionButtonLocation.setImageResource(R.mipmap.lib_mirror_ic_store_location_green)
                binding.libMirrorFragmentStoreDetailActionButtonShare.setImageResource(R.mipmap.lib_mirror_ic_store_share_green)
            }

            StoreType.BlackLabel -> {
                binding.libMirrorFragmentStoreDetailActionButtonTelephone.setImageResource(R.mipmap.lib_mirror_ic_travel_telephone)
                binding.libMirrorFragmentStoreDetailActionButtonLocation.setImageResource(R.mipmap.lib_mirror_ic_store_location_black)
                binding.libMirrorFragmentStoreDetailActionButtonShare.setImageResource(R.mipmap.lib_mirror_ic_store_share_black)
            }
        }
    }

    fun setOnActionListener(onActionListener: OnActionListener) {
        binding.libMirrorFragmentStoreDetailActionButtonTelephone.setRepeatClickListener { onActionListener.onTelephoneListener() }
        binding.libMirrorFragmentStoreDetailActionButtonLocation.setRepeatClickListener { onActionListener.onLocationListener() }
        binding.libMirrorFragmentStoreDetailActionButtonShare.setRepeatClickListener { onActionListener.onShareListener() }
    }

    interface OnActionListener {
        fun onTelephoneListener()
        fun onLocationListener()
        fun onShareListener()
    }

}