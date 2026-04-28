package com.sisyphe.user.activity

import android.content.Intent
import android.os.Bundle
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AddressViewModel
import com.poseidon.Poseidon

import com.sisyphe.framework.click.OnClickProxy
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.AddressSelectedEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.showBaseDialog
import com.sisyphe.framework.widget.SwipeItemLayout
import com.sisyphe.gaea.pojo.request.DeleteUserAddressRequest
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.adapter.AddressMangeAdapterX
import com.sisyphe.mobile.databinding.LibUserActivityAddressManageBinding
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

@Route(path = Router.ActivityScope.addressManagerAct, name = "地址管理")
@AndroidEntryPoint
class AddressManageActivity : AppCompatActivity(), View.OnClickListener, AddressMangeAdapterX.OnClickListener {

    @Autowired(name = CommonConstant.BundleKey.IS_LUCKY_DRAW)
    @JvmField
    var isLuckyDraw: Boolean = false

    @Autowired(name = CommonConstant.BundleKey.IS_INTEGRAL_EXCHANGE)
    @JvmField
    var isIntegralExchange: Boolean = false

    private lateinit var mainBinding: LibUserActivityAddressManageBinding

    @Inject
    lateinit var mAddressMangeAdapter: AddressMangeAdapterX

    /**
     * 透传参数
     */
    private var addressId = ""

    private val addressIdNew = "-1"

    private var isClick = false

    private var isSimpleSelect = false

    private var isAuthorRequest = true

    private var addressResponseLists = mutableListOf<UserAddressListResponseX.DataBean>()

    private val addressViewModel: AddressViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarLightMode()
        setStatusBarColor(android.R.color.white)

        ARouter.getInstance().inject(this)

        mainBinding = LibUserActivityAddressManageBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)
        getExtrasByBundle()

        init()

        initFailed()
    }

    override fun onResume() {
        super.onResume()
        onFailed(FailedView.FAILED_DEFAULT)
        val token = Poseidon.getString(CommonConstant.SpKey.AUTHORIZATION)
        if (token.isNotEmpty()) {
            // 请求地址列表
            requestAddresses()
        } else if (isAuthorRequest) {
            isAuthorRequest = false
            // 请求地址列表
            requestAddresses()
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_DOWN) {
            dealBackActivity()
            return true
        }
        return super.onKeyDown(keyCode, event)
    }

    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.lib_user_activity_address_manage_title_back -> {
                dealBackActivity()
            }

            R.id.lib_user_activity_address_manager_commit -> {
                // 新增地址
                if (isSimpleSelect) {
                    ARouter.getInstance().build(Router.ActivityScope.addressNewAct)
                        .withInt(CommonConstant.BundleKey.NEWAADDRESS, 0)
                        .withBoolean(CommonConstant.BundleKey.HAVE_ADDRESS, mAddressMangeAdapter.itemCount > 0)
                        .navigation(
                            this@AddressManageActivity,
                            CommonConstant.BundleKey.ADDRESS_REQUEST_CODE
                        )
                } else {
                    ARouter.getInstance().build(Router.ActivityScope.addressNewAct)
                        .withInt(CommonConstant.BundleKey.NEWAADDRESS, 0)
                        .withBoolean(CommonConstant.BundleKey.HAVE_ADDRESS, mAddressMangeAdapter.itemCount > 0)
                        .navigation()
                }
            }

            else -> {
            }
        }
    }

    override fun onClickByView(view: View?, position: Int) {
        val addressList = if (position < addressResponseLists.size) {
            addressResponseLists[position]
        } else {
            null
        }
        when (view?.id) {
            R.id.lib_user_adapter_address_mange_item_more_ic -> {
                // 编辑地址
                if (isSimpleSelect) {
                    ARouter.getInstance().build(Router.ActivityScope.addressNewAct)
                        .withParcelable(CommonConstant.BundleKey.ADDRESS_MODEL, addressList)
                        .withInt(CommonConstant.BundleKey.NEWAADDRESS, 1)
                        .navigation(this@AddressManageActivity, CommonConstant.BundleKey.ADDRESS_REQUEST_CODE)
                } else {
                    ARouter.getInstance().build(Router.ActivityScope.addressNewAct)
                        .withParcelable(CommonConstant.BundleKey.ADDRESS_MODEL, addressList)
                        .withInt(CommonConstant.BundleKey.NEWAADDRESS, 1)
                        .navigation()
                }
            }

            R.id.delete -> {
                // 删除选中地址
                addressList?.addressId?.let { delAddress(it, position) }
            }

            R.id.img_check, R.id.lib_user_adapter_address_mange_item_layout -> {
                if (isLuckyDraw || isIntegralExchange) {
                    EventBus.getDefault().post(addressList?.let {
                        AddressSelectedEvent(it, mAddressMangeAdapter.getAddress().toMutableList(), true)
                    })
                    finish()
                } else if (isSimpleSelect) {
                    dealSimpleSelect(position)
                    mAddressMangeAdapter.notifyDataSetChanged()
                    val intent = Intent()
                    intent.putExtra(CommonConstant.BundleKey.ADDRESSMODEL, addressList)
                    setResult(CommonConstant.BundleKey.ADDRESS_BACK_NORMAL, intent)
                    finish()
                }
                if (!isClick) {
                    val intent = Intent()
                    intent.putExtra(CommonConstant.BundleKey.ADDRESSMODEL, addressList)
                    setResult(CommonConstant.BundleKey.ADDRESS_BACK_NORMAL, intent)
                    finish()
                }
            }

            else -> {
            }
        }
    }

    private fun dealBackActivity() {
        dealLuckyDrawFinishActivity()
        val selectAddress = mAddressMangeAdapter.getSelectAddress()
        when {
            addressResponseLists.size == 0 -> {
                setResult(CommonConstant.BundleKey.ADDRESS_BACK_EMPTY, null)
            }

            selectAddress != null -> {
                val intent = Intent()
                val selectedAddressBean: UserAddressListResponseX.DataBean = selectAddress
                intent.putExtra(CommonConstant.BundleKey.ADDRESSMODEL, selectedAddressBean)
                setResult(CommonConstant.BundleKey.ADDRESS_BACK_NORMAL, intent)
            }

            mAddressMangeAdapter.getAddress().isNotEmpty() -> {
                val intent = Intent()
                if (mAddressMangeAdapter.getAddress().isNotEmpty()) {
                    val firstAddressBean: UserAddressListResponseX.DataBean =
                        mAddressMangeAdapter.getAddress()[0]
                    intent.putExtra(CommonConstant.BundleKey.ADDRESSMODEL, firstAddressBean)
                }
                setResult(CommonConstant.BundleKey.ADDRESS_BACK_NORMAL, intent)
            }

            else -> {
                setResult(CommonConstant.BundleKey.ADDRESS_BACK_NORMAL, null)
            }
        }
        if (!isLuckyDraw) {
            onBackPressed()
        }
    }

    private fun dealLuckyDrawFinishActivity() {
        if ((isLuckyDraw) && mAddressMangeAdapter.getAddress().isEmpty()) {
            //积分抽奖地址更新二次弹出
            showBaseDialog(
                titleStr = "确定放弃提交奖品收货地址?",
                confirmStr = "取消",
                cancelStr = "确定放弃",
                contentStr = "奖品收货地址需在活动结束前填写完毕，若过期该奖品将被视为作废",
                contentGravity = Gravity.CENTER,
                mFragmentManager = supportFragmentManager,
            ) {
                if (!it) {
                    val addressBeans = mAddressMangeAdapter.getAddress().toMutableList()
                    EventBus.getDefault().post(AddressSelectedEvent(null, addressBeans, false))
                    finish()
                }
            }
        } else if (isLuckyDraw) {
            val addressBeans = mAddressMangeAdapter.getAddress().toMutableList()
            EventBus.getDefault().post(AddressSelectedEvent(null, addressBeans, false))
            finish()
        }
    }

    /**
     * 获取addressId
     */
    private fun getExtrasByBundle() {
        val bundle = intent.extras
        if (bundle != null) {
            addressId = bundle.getString(CommonConstant.BundleKey.ADDRESSID, "-1")
            isClick = bundle.getBoolean(CommonConstant.BundleKey.SOURCE_FROM, false)
            isSimpleSelect = bundle.getBoolean(CommonConstant.BundleKey.SIMPLE_SELECT, false)
        } else {
            addressId = "-1"
        }
    }

    private fun init() {
        val titleName = if (isLuckyDraw) {
            "选择收货地址"
        } else {
            "地址管理"
        }
        mainBinding.libUserActivityAddressManageTitleName.text = titleName

        mainBinding.libUserActivityAddressManageTitleBack.setOnClickListener(this)
        mainBinding.libUserActivityAddressManagerCommit.setOnClickListener(OnClickProxy(this))

        addressResponseLists = ArrayList()
        //显示编辑图标
        mAddressMangeAdapter.setAddressManager(isLuckyDraw)
        mAddressMangeAdapter.setDatas(addressResponseLists)
        mAddressMangeAdapter.setSimpleSelect(isSimpleSelect)
        mAddressMangeAdapter.setOnClickListener(this)
        mainBinding.libUserActivityAddressManageRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@AddressManageActivity)
            adapter = mAddressMangeAdapter
            addOnItemTouchListener(SwipeItemLayout.OnSwipeItemTouchListener(this@AddressManageActivity))
        }
        mainBinding.libUserActivityAddressManagerCommit.setRepeatClickListener(this)
        mainBinding.libUserActivityAddressManageTitleBack.setRepeatClickListener(this)
    }

    private fun requestRefresh() {
        if (!this.networkAvailable()) {
            onFailed(FailedView.FAILED_DEFAULT)
            toast("网络不可用，请稍后再试")
        } else {
            // 请求地址列表
            requestAddresses()
        }
    }

    /**
     * 请求地址列表
     */
    private fun requestAddresses() {
        addressViewModel.userAddressList().observe(this) {
            val response: UserAddressListResponseX? = it.response
            if (null != response) {
                updateAddressList(response)
            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    /**
     * 删除指定地址
     */
    private fun delAddress(addressId: String, position: Int) {
        addressViewModel.deleteAddressList(DeleteUserAddressRequest(addressId = addressId)).observe(this) {
            val response = it.response
            if (null != response) {
                toast("地址删除成功!")
                if (position < addressResponseLists.size) {
                    addressResponseLists.removeAt(position)
                    mAddressMangeAdapter.setDatas(addressResponseLists)
                    mAddressMangeAdapter.notifyDataSetChanged()
                }
                onFailed(FailedView.FAILED_NORMAL)
            } else {
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    /**
     * 更新地址列表
     */
    private fun updateAddressList(response: UserAddressListResponseX) {
        addressResponseLists.clear()
        val addressList = response.data
        if (addressList != null && addressList.size > 0) {
            for (dataBean in addressList) {
                if (addressIdNew == dataBean.addressId && addressList.size == 1) {
                    val intent = Intent()
                    intent.putExtra(CommonConstant.BundleKey.ADDRESSMODEL, dataBean)
                    setResult(CommonConstant.BundleKey.ADDRESS_BACK_NORMAL, intent)
                    finish()
                }
                dataBean.isSelected = addressId == dataBean.addressId
                addressResponseLists.add(dataBean)
            }
            if (addressResponseLists.size == 1) {
                addressResponseLists[0].isSelected = true
            }

            mAddressMangeAdapter.setDatas(addressResponseLists)

            mAddressMangeAdapter.notifyDataSetChanged()
        }
        onFailed(FailedView.FAILED_DEFAULT)
    }

    private fun dealSimpleSelect(position: Int) {
        for (address in addressResponseLists) {
            address.isSelected = false
        }
        if (position < addressResponseLists.size) {
            addressResponseLists[position].isSelected = true
        }
    }

    private fun initFailed() {
        mainBinding.libUserActivityAddressManagerFaile.setFailedDataTips("暂无地址，先添加您的地址吧")
        mainBinding.libUserActivityAddressManagerFaile.setRefreshShow(true)
        mainBinding.libUserActivityAddressManagerFaile.setOnRefreshClickListener(object :
            FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                requestRefresh()
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            //没有网络
            mainBinding.libUserActivityAddressManagerFaile.setFailedType(FailedView.V2_NET_FAIL)
            mainBinding.libUserActivityAddressManageRecyclerView.visibility = View.GONE
            mainBinding.libUserActivityAddressManagerCommit.visibility = View.GONE
            toast("网络不可用，请稍后再试")
        } else {
            //有网络
            if (mAddressMangeAdapter.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    mainBinding.libUserActivityAddressManagerFaile.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    mainBinding.libUserActivityAddressManagerFaile.setFailedType(FailedView.V2_NO_ADDRESS)
                }
                mainBinding.libUserActivityAddressManageRecyclerView.visibility = View.GONE
            } else {
                mainBinding.libUserActivityAddressManagerFaile.setFailedType(FailedView.FAILED_NORMAL)
                mainBinding.libUserActivityAddressManageRecyclerView.visibility = View.VISIBLE
            }
            mainBinding.libUserActivityAddressManagerCommit.visibility = View.VISIBLE
        }
    }
}