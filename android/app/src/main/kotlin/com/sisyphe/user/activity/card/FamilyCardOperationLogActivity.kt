package com.sisyphe.user.activity.card

import android.graphics.Color
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.ResourcesCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gyf.immersionbar.ImmersionBar
import com.gaea.viewModel.UserViewModel
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.view.FailedView

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.card.adapter.FamilyCardOperationLogAdapter
import com.sisyphe.mobile.databinding.LibUserActivityCardOperationLogBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 亲情卡操作记录
 */
@Route(path = Router.ActivityScope.familyCardOperationLog, name = "亲情卡操作记录查询")
@AndroidEntryPoint
class FamilyCardOperationLogActivity : AppCompatActivity() {
    @Autowired(name = CommonConstant.BundleKey.STORED_VALUE_CARD_ID)
    @JvmField
    var cardId: String = ""

    private val userViewModel: UserViewModel by viewModels()

    private lateinit var binding: LibUserActivityCardOperationLogBinding
    private var mAdapter: FamilyCardOperationLogAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibUserActivityCardOperationLogBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ImmersionBar.with(this)
            .statusBarView(binding.statusBar)
            .statusBarDarkFont(true)
            .init()
        ARouter.getInstance().inject(this)

        initView()
    }

    private fun initView() {
        binding.libUserActivityCardOperationLogBack.setRepeatClickListener {
            finish()
        }

        binding.libUserActivityCardOperationLogRefresh.apply {
            setEnableRefresh(false)
            setEnableLoadMore(false)
            setOnLoadMoreListener {
                getData()
            }
        }

        mAdapter = FamilyCardOperationLogAdapter()
        binding.libUserActivityCardOperationLogRecycler.apply {
            adapter = mAdapter
            layoutManager = LinearLayoutManager(this@FamilyCardOperationLogActivity)
        }


        initFailed()
        onFailed(FailedView.FAILED_NORMAL)
        requestRefresh()
    }

    private fun getData() {
        userViewModel.getFamilyCardOperationLog(cardId).observe(this) {
            it.response?.let { response ->
                mAdapter?.addData(response.data)
                if (response.data.size > 0) {
                    onFailed(FailedView.FAILED_NORMAL)
                } else {
                    onFailed(FailedView.V2_NO_DATA)
                }
            } ?: it.errorResponse?.let { errorResponse ->
                toast(errorResponse.errorMessage)
                onFailed(FailedView.V2_NET_FAIL)
            }
        }
    }

    /**
     * 刷新数据请求
     */
    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            onFailed(FailedView.FAILED_DEFAULT)
            toast("网络不可用，请稍后再试")
        } else {
            // 请求记录列表
            getData()
        }
    }


    private fun initFailed() {
        binding.libUserActivityCardOperationLogFail.setRefreshShow(true)
        binding.libUserActivityCardOperationLogFail.setViewBackGround(Color.parseColor("#FFFFFF"))
        val drawable =
            ResourcesCompat.getDrawable(resources, R.drawable.lib_user_fragment_card_packages_card_fail_ico, null)
        binding.libUserActivityCardOperationLogFail.setFailedDataIco(drawable)
        binding.libUserActivityCardOperationLogFail.setFailedDataTips("暂无操作记录")
        binding.libUserActivityCardOperationLogFail.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            //没有网络
            binding.libUserActivityCardOperationLogFail.setFailedType(FailedView.FAILED_NET)
            toast("网络不可用，请稍后再试")
        } else {
            //有网络
            when (failType) {
                FailedView.V2_NET_FAIL -> {
                    //没有网络
                    binding.libUserActivityCardOperationLogFail.setFailedType(FailedView.V2_NET_FAIL)
                }

                FailedView.FAILED_NORMAL -> {
                    binding.libUserActivityCardOperationLogFail.setFailedType(FailedView.FAILED_NORMAL)
                }

                else -> {
                    binding.libUserActivityCardOperationLogFail.setFailedType(
                        FailedView.V2_NO_DATA
                    )
                }
            }
        }
    }
}