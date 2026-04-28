package com.sisyphe.mirror.fragment.dialog

import android.content.Context
import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.ethanhua.skeleton.ViewSkeletonScreen
import com.gaea.viewModel.MirrorViewModel
import com.pocket.doraemon.screenHeight
import com.sisyphe.framework.location.LocationUtils
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.mirror.request.CampaignMirrorStoreDetailRequest
import com.sisyphe.gaea.pojo.mirror.response.CampaignMirrorStoreDetailResponse
import com.sisyphe.gaea.pojo.mirror.response.CampaignMirrorStoreListResponse
import com.sisyphe.mobile.R
import com.sisyphe.mirror.fragment.adapter.CampaignMirrorStoreSingleListAdapter
import com.sisyphe.mirror.fragment.view.MirrorCampaignStoreView
import com.sisyphe.mobile.databinding.LibMirrorDialogCampaignMirrorStoreListBinding
import com.sisyphe.skeleton.SkeletonUtil
import com.sisyphe.toolkit.roundPx
import com.troy.Trojan
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.MainScope


/**
 * 初音未来活动-镜像店首页-本地活动列表详情
 * dialog
 */
class CampaignMirrorStoreListDialog(private val campaignMirrorStoreEntity: CampaignMirrorStoreListResponse.CampaignMirrorStoreEntity) : BaseDialogFragment(), CoroutineScope by MainScope() {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    private var mBinding: LibMirrorDialogCampaignMirrorStoreListBinding? = null
    private val mCampaignMirrorStoreSingleListAdapter by lazy { CampaignMirrorStoreSingleListAdapter() }
    private val mMirrorViewModel: MirrorViewModel by viewModels()
    private var mSkeleton: ViewSkeletonScreen? = null
    private var mMirrorCampaignStoreViewHeight = 0

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        mBinding = LibMirrorDialogCampaignMirrorStoreListBinding.inflate(inflater, container, false)
        mSkeleton = mBinding?.let {
            SkeletonUtil.show(
                it.libMirrorDialogCampaignMirrorStoreListSkeleton,
                R.layout.lib_mirror_dialog_skeleton_campaign_mirror_store_list
            )
        }
        initView()
        return mBinding?.root
    }


    override fun getHeight(): Int {
        return screenHeight - 200.roundPx()
    }

    override fun getGravity(): Int {
        return Gravity.BOTTOM
    }

    /**
     * 取消白色的底部背景
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStyle(STYLE_NORMAL, R.style.lib_mirror_customBottomSheetDialogTheme)
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignName?.text = "初音未来活动"
    }


    fun open(context: Context) {
        if (context is AppCompatActivity) {
            show(context.supportFragmentManager, CampaignMirrorStoreListDialog::class.simpleName)
        }
    }


    /**
     * 请求门店详情数据
     *
     */
    private fun requestCampaignMirrorStore() {
        var hasLocation = false
        var longitude = ""
        var latitude = ""
        val locationData = LocationUtils.getInstance().mLocationCity
        if (locationData != null) {
            hasLocation = true
            longitude = locationData.longitude.toString()
            latitude = locationData.latitude.toString()
        }
        mMirrorViewModel.getCampaignMirrorStoreDetailList(
            CampaignMirrorStoreDetailRequest(
                latitude,
                longitude,
                campaignMirrorStoreEntity.id,
                hasLocation,
            )
        ).observe(viewLifecycleOwner) { response ->
            response.response?.let {
                mSkeleton?.hide()
                showUi(it.data)
            }
        }
    }


    private fun showUi(campaignMirrorStoreDetailResponse: CampaignMirrorStoreDetailResponse.DataEntity) {
        mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignName?.text = campaignMirrorStoreDetailResponse.activityTitle
        mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignDate?.text =
            String.format("活动时间：%s - %s", campaignMirrorStoreDetailResponse.activityStartTime, campaignMirrorStoreDetailResponse.activityEndTime)
        mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignActivityIntroductionContent?.setContent(campaignMirrorStoreDetailResponse.activityIntroduce)

        mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignActivityIntroductionContent?.setSpreadListener(object : MirrorCampaignStoreView.SetSpreadCallback {
            override fun isOpen(isOpen: Boolean) {
                mMirrorCampaignStoreViewHeight = mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignActivityIntroductionContent?.height!! + 32.roundPx()
            }
        })

        mCampaignMirrorStoreSingleListAdapter.insert(campaignMirrorStoreDetailResponse.stationInfos)
        mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignStore?.text = "活动门店"
        mBinding?.libMirrorDialogCampaignMirrorStoreListScrollView?.setOnScrollChangeListener { _, _, scrollY, _, _ ->
            trojan.debug("scrollY=" + scrollY + "mMirrorCampaignStoreViewHeight=" + mMirrorCampaignStoreViewHeight)
            if (mMirrorCampaignStoreViewHeight < scrollY) {
                mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignActivityIntroduction?.text = "活动门店"
            } else {
                mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignActivityIntroduction?.text = "活动介绍"
            }
        }
        mMirrorCampaignStoreViewHeight = mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignActivityIntroductionContent?.height!! + 32.roundPx()
    }


    private fun initView() {
        mBinding?.libMirrorDialogCampaignMirrorStoreListCampaignRecyclerView?.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = mCampaignMirrorStoreSingleListAdapter
        }
        mBinding?.libMirrorDialogCampaignMirrorStoreListClose?.setOnClickListener {
            dismiss()
        }
        requestCampaignMirrorStore()
    }


    override fun onDestroy() {
        super.onDestroy()
        mBinding = null
    }


}