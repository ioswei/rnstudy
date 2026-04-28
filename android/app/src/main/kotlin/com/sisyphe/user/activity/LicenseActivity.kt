package com.sisyphe.user.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.pocket.doraemon.statusBarHeight
import com.gaea.viewModel.PreferenceViewModel

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.user.activity.adapter.LicenseAdapter
import com.sisyphe.mobile.databinding.LibUserActivityLicenseBinding
import dagger.hilt.android.AndroidEntryPoint


@Route(path = Router.ActivityScope.licenseAct, name = "公司证照")
@AndroidEntryPoint
class LicenseActivity : AppCompatActivity() {

    private val mAdapter by lazy { LicenseAdapter(this) }

    private val preferenceViewModel: PreferenceViewModel by viewModels()

    lateinit var binding: LibUserActivityLicenseBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityLicenseBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        with(binding.libUserNtvTitle) {
            setTitleContent(contentStr = "公司证照", fontSize = 18f)
            onClickListener = object : NormalTitleView.OnClickListener {
                override fun onClick(type: Int) {
                    onBackPressed()
                }
            }
        }

        with(binding.libUserRvContent) {
            adapter = mAdapter
            layoutManager = LinearLayoutManager(this@LicenseActivity)
        }

        requestRefresh()

        binding.libUserNtvTitle.layoutParams =
            (binding.libUserNtvTitle.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            onFailed(FailedView.FAILED_DEFAULT)
            toast("网络不可用，请稍后再试")
        } else {
            preferenceViewModel.getLicense().observe(this) {
                val response = it.response
                if (null != response) {
                    val dataList = mutableListOf<String>()
                    response.data.forEach { url ->
                        dataList.add(url.url)
                    }
                    mAdapter.addData(dataList)
                } else {
                    onFailed(FailedView.FAILED_DEFAULT)
                }
            }
        }
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            //没有网络
            binding.libUserLicenseFaile.setFailedType(FailedView.FAILED_NET)

            binding.libUserRvContent.visibility = View.GONE
            toast("网络不可用，请稍后再试")
        } else {
            //有网络
            if (mAdapter.itemCount == 0) {
                if (failType == FailedView.FAILED_FAIL) {
                    binding.libUserLicenseFaile.setFailedType(FailedView.FAILED_FAIL)
                } else {
                    binding.libUserLicenseFaile.setFailedType(FailedView.FAILED_DATA)
                }

                binding.libUserRvContent.visibility = View.GONE
            } else {
                binding.libUserLicenseFaile.setFailedType(FailedView.FAILED_NORMAL)

                binding.libUserRvContent.visibility = View.VISIBLE
            }
        }
    }
}