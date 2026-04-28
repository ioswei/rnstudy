package com.sisyphe.mirror.fragment.util.overlay

import android.os.Handler
import android.os.Looper
import com.gaea.viewModel.MirrorViewModel
import com.sisyphe.gaea.pojo.mirror.request.CampaignMirrorStoreListRequest
import com.sisyphe.gaea.pojo.mirror.response.CampaignMirrorStoreListResponse


/**
 * 图层数据
 */
class OverlayDataUtil {

    private var mCampaignMirrorStoreListResponse: CampaignMirrorStoreListResponse? = null

    @Volatile
    var mHasGetData = false

    /**
     * 获取初音未来门店数据
     */
    fun requestCampaignMirrorStore(mirrorViewModel: MirrorViewModel, provinceAddressName: String, cityAddressName: String, callback: CampaignMirrorStoreDataListener) {
        mHasGetData = false
        mirrorViewModel.getCampaignMirrorStoreList(
            CampaignMirrorStoreListRequest(
                provinceAddressName = provinceAddressName,
                cityAddressName = cityAddressName,
            )
        ).observeForever { response ->
            mHasGetData = true
            response?.response?.let {
                callback.getStoreDataCallback(it)
                mCampaignMirrorStoreListResponse = it
            }
        }
    }

    /**
     * 获取本地活动门店列表数据
     */
    private fun getCampaignMirrorStoreData(callback: CampaignMirrorStoreDataListener? = null) {
        if (!mHasGetData) {
            Handler(Looper.getMainLooper()).postDelayed({
                getCampaignMirrorStoreData(callback)
            }, 300)
        } else {
            callback?.getStoreDataCallback(mCampaignMirrorStoreListResponse)
        }
    }


    /**
     * 组装数据，主要用于组装门店数据以及o2o活动数据
     * 正常应该后端通过一个接口返回
     */
    fun assembleData(regions: ArrayList<RegionItem>, assembleDataDataListener: AssembleDataDataListener) {
        getCampaignMirrorStoreData(object : CampaignMirrorStoreDataListener {
            override fun getStoreDataCallback(mCampaignMirrorStoreListResponse: CampaignMirrorStoreListResponse?) {
                if (mCampaignMirrorStoreListResponse == null) {
                    assembleDataDataListener.getStoreDataCallback(regions)
                    return
                }
                val items = arrayListOf<RegionItem>()
                items.addAll(regions)
                mCampaignMirrorStoreListResponse.data.storeActivityInfoList.let {
                    it.forEach { storeIt ->
                        storeIt.stationInfos.forEach { storeInfoIt ->
                            items.forEach { regionsIt ->
                                if (regionsIt.getStoreInfoEntity().stationCode == storeInfoIt.stationCode && !regionsIt.getStoreInfoEntity().hasGuideAd) {
                                    regionsIt.getStoreInfoEntity().hasGuideAd = true
                                    regionsIt.getStoreInfoEntity().guideAdImagePath = storeIt.mapIconUrl
                                }
                            }
                        }
                    }
                }
                assembleDataDataListener.getStoreDataCallback(items)
            }
        })
    }

    fun clearAllData() {
        mHasGetData = false
        mCampaignMirrorStoreListResponse = null
    }


    interface CampaignMirrorStoreDataListener {
        fun getStoreDataCallback(mCampaignMirrorStoreListResponse: CampaignMirrorStoreListResponse?)
    }


    interface AssembleDataDataListener {
        fun getStoreDataCallback(regions: ArrayList<RegionItem>)
    }


}