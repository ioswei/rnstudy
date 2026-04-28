package com.sisyphe.market.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.entity.GoodsActivityEntity
import com.sisyphe.mobile.databinding.LibMarketDialogGoodsPreferentialDetailExplainBinding

/**
 * 活动详情-活动说明
 */
class GoodsPreferentialDetailExplainDialog : BaseDialogFragment() {

    private lateinit var binding: LibMarketDialogGoodsPreferentialDetailExplainBinding

    private var goodsActivityEntity: GoodsActivityEntity? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        binding = LibMarketDialogGoodsPreferentialDetailExplainBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        initView()
    }

    private fun initView() {
        goodsActivityEntity = arguments?.getParcelable("entity")
        goodsActivityEntity?.let {
            binding.libMarketDialogGoodsPreferentialDetailExplainName.text = it.visibleName
            val time = "${it.startDate?.replace("-", ".")}~${it.endDate?.replace("-", ".")}"
            binding.libMarketDialogGoodsPreferentialDetailExplainTime.text = time
            val explainStr = it.visibleDescription
            binding.libMarketDialogGoodsPreferentialDetailExplainContent.text = explainStr
        }
    }

}