package com.sisyphe.mirror.fragment.view

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import android.view.animation.AlphaAnimation
import androidx.constraintlayout.widget.ConstraintLayout
import com.poseidon.Poseidon
import com.sisyphe.gaea.pojo.mirror.response.CampaignMirrorStoreListResponse
import com.sisyphe.mobile.databinding.LibMirrorLayoutStickItemBinding
import com.sisyphe.toolkit.CommonConstant

class StickItemView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val binding: LibMirrorLayoutStickItemBinding = LibMirrorLayoutStickItemBinding.inflate(LayoutInflater.from(context), this, true)


    fun update(title: String) {
        visibility = View.VISIBLE
        if (title.isNotEmpty()) {
            binding.libMirrorAdapterMirrorStoreListTitleView.text = title
        }
    }


    /**
     * 顶部栏新增广告等逻辑
     */
    fun update(title: String, data: CampaignMirrorStoreListResponse.DataEntity) {
        visibility = View.VISIBLE
        if (title.isNotEmpty()) {
            binding.libMirrorAdapterMirrorStoreListTitleView.text = title
        }

        if (title == "本地活动") {
            val isIdentical = isIdenticalData(data)
            if (!isIdentical) {
                Poseidon.putBoolean(CommonConstant.SpKey.HAS_SHOW_O2O_LOCAL_STORE_ALERT, true)
                binding.libMirrorAdapterMirrorStoreListTitleAlert.visibility = View.VISIBLE
                val alphaAnimation = AlphaAnimation(1f, 0f)
                alphaAnimation.duration = 5000
                binding.libMirrorAdapterMirrorStoreListTitleAlert.startAnimation(alphaAnimation)
                Handler(Looper.getMainLooper()).postDelayed({ binding.libMirrorAdapterMirrorStoreListTitleAlert.visibility = View.GONE }, 5000)
            }
        }
        Poseidon.putObject(CommonConstant.SpKey.HAS_SHOW_O2O_LOCAL_STORE_ALERT, data)
    }


    /**
     * 比对数据
     * 是否是新增数据
     */
    private fun isIdenticalData(data: CampaignMirrorStoreListResponse.DataEntity): Boolean {
        val saveData = Poseidon.getObject(CommonConstant.SpKey.HAS_SHOW_O2O_LOCAL_STORE_ALERT, CampaignMirrorStoreListResponse.DataEntity::class.java)
        if (data == saveData) {
            return true
        }

        //如果数据为空，那说明保存数据不为空，没新增
        if (data.storeActivityInfoList.isEmpty()) {
            Poseidon.putObject(CommonConstant.SpKey.HAS_SHOW_O2O_LOCAL_STORE_ALERT, data)
            return true
        }

        //当新增数据有，但是没保存数据，说明有新增
        if (saveData == null) {
            Poseidon.putObject(CommonConstant.SpKey.HAS_SHOW_O2O_LOCAL_STORE_ALERT, data)
            return false
        }

        //当新增数据有，但是没保存数据，说明有新增
        if (saveData.storeActivityInfoList.isEmpty()) {
            Poseidon.putObject(CommonConstant.SpKey.HAS_SHOW_O2O_LOCAL_STORE_ALERT, data)
            return false
        }


        if (!saveData.storeActivityInfoList.containsAll(data.storeActivityInfoList)) {
            Poseidon.putObject(CommonConstant.SpKey.HAS_SHOW_O2O_LOCAL_STORE_ALERT, data)
            return false
        }

        Poseidon.putObject(CommonConstant.SpKey.HAS_SHOW_O2O_LOCAL_STORE_ALERT, data)
        return true
    }


}