package com.sisyphe.culture.activity

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.CultureViewModel
import com.sisyphe.culture.adapter.MyApplicantListAdapter
import com.sisyphe.mobile.databinding.LibCultureActivityMyApplicantListBinding
import com.sisyphe.culture.dialog.AddApplicantDialog
import com.sisyphe.culture.event.AddApplicantEvent
import com.sisyphe.culture.event.DeleteApplicantEvent

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.widget.SwipeItemLayout
import com.sisyphe.gaea.pojo.response.ApplicantBean
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode
import javax.inject.Inject

@AndroidEntryPoint
//@Route(path = Router.ActivityScope.myApplicantList, name = "我的报名人管理列表")
class MyApplicantListActivity : AppCompatActivity() {

    lateinit var binding: LibCultureActivityMyApplicantListBinding

    private val cultureViewModel: CultureViewModel by viewModels()

    @Inject
    lateinit var myApplicantListAdapter: MyApplicantListAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibCultureActivityMyApplicantListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setStatusBarColor(android.R.color.white)
        statusBarLightMode()

        ARouter.getInstance().inject(this)
        EventBus.getDefault().register(this)

        binding.libCultureActivityMyApplicantListNavBack.setRepeatClickListener {
            onBackPressed()
        }

        binding.libCultureActivityMyApplicantListAddButton.setRepeatClickListener {
            if (10 > myApplicantListAdapter.itemCount) {
                AddApplicantDialog().open(supportFragmentManager)
            } else {
                toast("最多支持10位报名人")
            }
        }

        initRecyclerView()
    }

    private fun initRecyclerView() {
        with(binding.libCultureActivityMyApplicantListRecyclerView) {
            layoutManager = LinearLayoutManager(this@MyApplicantListActivity)
            adapter = myApplicantListAdapter

            addOnItemTouchListener(SwipeItemLayout.OnSwipeItemTouchListener(this@MyApplicantListActivity))
        }
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        requestApplicantList()
    }

    private fun requestApplicantList() {
        cultureViewModel.applicantList().observe(this) {
            val response = it.response
            if (null != response) {
                loadData(response.data)
            } else {
                val errorResponse = it.errorResponse
                toast(errorResponse?.errorMessage)
            }
        }
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(any: Any) {
        when (any) {
            is AddApplicantEvent -> requestApplicantList()
            is DeleteApplicantEvent -> {
                val applicantId = any.applicantId
                cultureViewModel.removeApplicant(applicantId).observe(this) {
                    val response = it.response
                    if (null != response) {
                        requestApplicantList()
                    } else {
                        toast(it.errorResponse?.errorMessage)
                    }
                }
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    private fun loadData(arrayList: List<ApplicantBean>) {
        if (arrayList.isNotEmpty()) {
            myApplicantListAdapter.insertData(arrayList = arrayList)
            binding.libCultureActivityMyApplicantListRecyclerView.visibility = View.VISIBLE
            binding.libCultureActivityMyApplicantListEmptyView.visibility = View.GONE
        } else {
            binding.libCultureActivityMyApplicantListRecyclerView.visibility = View.GONE
            binding.libCultureActivityMyApplicantListEmptyView.visibility = View.VISIBLE
        }
    }

}