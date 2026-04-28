package com.sisyphe.user.activity.integral.dialog

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mobile.databinding.LibUserDialogIntegralLuckyDrawBinding

class IntegralLuckyDrawDialog : BaseDialogFragment() {

    private var binding: LibUserDialogIntegralLuckyDrawBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserDialogIntegralLuckyDrawBinding.inflate(inflater)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
    }

    override fun onDestroy() {
        binding = null
        super.onDestroy()
    }

}