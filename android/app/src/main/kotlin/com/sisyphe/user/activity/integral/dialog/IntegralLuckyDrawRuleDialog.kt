package com.sisyphe.user.activity.integral.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.LuckyDrawDetailResponse
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.urlDecode
import com.sisyphe.mobile.databinding.LibUserDialogIntegralLuckyDrawRuleBinding

/**
 * 活动规则
 */
class IntegralLuckyDrawRuleDialog(private val mBaseBean: LuckyDrawDetailResponse.BaseBean) : BaseDialogFragment() {

    private val mimeType = "text/html"

    private val encoding = "UTF-8"

    private var binding: LibUserDialogIntegralLuckyDrawRuleBinding? = null

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getWidth(): Int {
        return screenWidth - (38 * 2).roundPx()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserDialogIntegralLuckyDrawRuleBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libUserDialogIntegralLuckyDrawRuleWeb?.setBackgroundColor(0)
        binding?.libUserDialogIntegralLuckyDrawRuleWeb?.background?.alpha = 0
        binding?.libUserDialogIntegralLuckyDrawRuleCommit?.setRepeatClickListener { dismiss() }

        loadWeb(mBaseBean.ruleContent)
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

    private fun loadWeb(webContent: String) {
        if (webContent.isNotEmpty()) {
            binding?.libUserDialogIntegralLuckyDrawRuleWeb?.apply {
                loadDataWithBaseURL(null, webContent.urlDecode(), mimeType, encoding, null)
            }
        }
    }

}