package com.sisyphe.market.dialog

import android.graphics.Rect
import android.os.Bundle
import android.view.*
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.utils.MapUtils
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.NearByShopResponse
import com.sisyphe.mobile.databinding.LibMarketDialogNearbyStoresBinding
import com.sisyphe.market.dialog.adapter.NearbyStoreAdapter
import com.sisyphe.toolkit.roundPx

/**
 * 附近门店弹窗
 */
class NearbyStoresDialog(private val blockJump:(NearByShopResponse.NearByShopInfo)->Unit): BaseDialogFragment(){

    private lateinit var binding :LibMarketDialogNearbyStoresBinding

    private val mAdapter by lazy {
        NearbyStoreAdapter(requireContext()){entity,type->
            dismiss()
            if(type==1) {
                val showName = entity.showName
                val blatitude = entity.blatitude.toString()
                val blongitude = entity.blongitude.toString()
                val latitude = entity.glatitude.toString()
                val longitude = entity.glongitude.toString()
                MapUtils.showMaps2Jump(
                    requireContext(),
                    showName,
                    latitude,
                    longitude,
                    blatitude,
                    blongitude
                )
            }else if(type==2){
                // 跳转室内地图（stationCode + skuCode 查询商品落位信息）
                blockJump.invoke(entity)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        dialog?.window?.apply {
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
            val windowParams = attributes
            windowParams.gravity = Gravity.BOTTOM
            windowParams.width = WindowManager.LayoutParams.MATCH_PARENT
            windowParams.height = WindowManager.LayoutParams.WRAP_CONTENT
            attributes = windowParams
        }
        dialog?.setCanceledOnTouchOutside(true)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = LibMarketDialogNearbyStoresBinding.inflate(inflater, container, false)
        initView()
        return binding.root
    }


    private fun initView(){
        binding.libMarketDialogNearbyStoreRv.apply {
            layoutManager = LinearLayoutManager(context)
            adapter =mAdapter
            addItemDecoration(object :RecyclerView.ItemDecoration(){
                override fun getItemOffsets(
                    outRect: Rect,
                    view: View,
                    parent: RecyclerView,
                    state: RecyclerView.State
                ) {
                    if (parent.getChildLayoutPosition(view) != mAdapter.itemCount-1){
                        outRect.bottom = 12f.roundPx()
                    }
                }
            })
        }
        arguments?.let {
            val datas = it.getSerializable("nearByStores") as ArrayList<NearByShopResponse.NearByShopInfo>
            mAdapter.setData(datas)
        }
    }
}
