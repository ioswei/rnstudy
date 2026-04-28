package com.sisyphe.im.acticitys

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.text.TextUtils
import android.view.View
import android.view.animation.AnimationUtils
import android.view.animation.LinearInterpolator
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.WorkManagerViewModel
import com.github.promeg.pinyinhelper.Pinyin
import com.github.promeg.pinyinhelper.PinyinMapDict
import com.github.promeg.tinypinyin.lexicons.android.cncity.CnCityDict
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibImActivityCityListBinding
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.event.LocationPermissionEvent
import com.sisyphe.framework.event.SelectCityEvent
import com.sisyphe.framework.event.UnSelectCityEvent
import com.sisyphe.framework.location
import com.sisyphe.framework.utils.PinYinUtils
import com.sisyphe.framework.view.FailedView
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.im.adapter.CityListAdapter
import com.sisyphe.im.widget.SlideBar

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus
import javax.inject.Inject

/**
 *Created by chm
 *on 2020/11/13
 */
@Route(path = Router.ActivityScope.citySearch, name = "选择城市")
@AndroidEntryPoint
class CityListActivity : AppCompatActivity() {

    private val workerManagerViewModel: WorkManagerViewModel by viewModels()

    @Autowired(name = CommonConstant.BundleKey.IS_INCLUDE_COUNTRY)
    @JvmField
    var isIncludeCountry: Boolean? = false

    @Autowired(name = CommonConstant.BundleKey.COME_FROM_INFO)
    @JvmField
    var comeFromInfo: String? = ""

    @Inject
    lateinit var adapter: CityListAdapter

    private var cityData = mutableListOf<CityListResponse.CityBean>()

    private var locationSuccess = false

    private var mLatitude = 0.0

    private var mLongitude = 0.0

    private var mProvinceName = ""

    private var mCityName = ""

    private val RESULTCODE = 10

    private lateinit var binding: LibImActivityCityListBinding

    private var isInvokeByUser = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibImActivityCityListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        systemBarAppearance {
            systemWindowFits(false)
            statusBarColor(Color.WHITE)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
        }

        ARouter.getInstance().inject(this)

        initPinyin()
        initFailed()
        initRecyclerView()
        initListener()
    }

    override fun onPostCreate(savedInstanceState: Bundle?) {
        super.onPostCreate(savedInstanceState)
        initData()
        getLocation()
    }

    private fun initPinyin() {
        Pinyin.init(Pinyin.newConfig().with(CnCityDict.getInstance(this)))

        // 添加自定义词典
        Pinyin.init(
            Pinyin.newConfig()
                .with(object : PinyinMapDict() {
                    override fun mapping(): Map<String, Array<String>> {
                        val map = HashMap<String, Array<String>>()
                        map["重"] = arrayOf("CHONG")
                        map["长"] = arrayOf("CHANG")
                        map["厦"] = arrayOf("XIA")
                        return map
                    }
                })
        )
    }

    private fun initListener() {
        binding.libImLocationBtn.setOnClickListener {
            binding.libImRefreshImg.startAnimation(AnimationUtils.loadAnimation(this, R.anim.lib_im_rotaterepeat).apply {
                interpolator = LinearInterpolator()
            })
            isInvokeByUser = true
            getLocation(isInvokeByUser)
        }
        binding.libImCurrentCityLayout.setOnClickListener {
            val locationCityName = (it as TextView).text.toString().trim()
            if ("定位失败" != locationCityName && !locationCityName.isNullOrEmpty()) {
                callBack(getCityInfo(locationCityName), 1, locationSuccess)
            }
        }
        binding.libImCityBackBtn.setOnClickListener {
            EventBus.getDefault().post(UnSelectCityEvent())
            finish()
        }
    }

    /**
     * 使用定位到的城市匹配出城市列表中的数据
     */
    private fun getCityInfo(mCityName: String): CityListResponse.CityBean {
        val cityBean = cityData.find { it.cityAddressName == mCityName }
        return cityBean?.apply {
            latitude = mLatitude
            longitude = mLongitude
        } ?: CityListResponse.CityBean().apply {
            cityAddressName = mCityName
            latitude = mLatitude
            longitude = mLongitude
        }
    }

    private fun initRecyclerView() {
        with(binding.libImCurrentCityListView) {
            val manager = LinearLayoutManager(this@CityListActivity)
            layoutManager = manager
            adapter = this@CityListActivity.adapter
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {

                }

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    val firstVisibleItem = manager.findFirstVisibleItemPosition()
                    if (!TextUtils.isEmpty(cityData[firstVisibleItem].cityAddressName)) {
                        if (canScrollVertically(1)) {
                            val letter = PinYinUtils.tinyPinyin(cityData[firstVisibleItem].cityAddressName).substring(0, 1)
                            binding.libImSlideBar.onListViewScroll(letter)
                        }
                    }
                }
            })
        }


        with(binding.libImSlideBar) {
            this.listener = object : SlideBar.OnSlideTouchListener {
                override fun onTouchListener(letter: String) {
                    if (cityData.size > 0) {
                        for (position in 0 until cityData.size) {
                            if (!TextUtils.isEmpty(cityData[position].cityAddressName)) {
                                if (PinYinUtils.tinyPinyin(cityData[position].cityAddressName).substring(0, 1) == letter) {
                                    binding.libImCurrentCityListView.scrollToPosition(position)
                                    (binding.libImCurrentCityListView.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(position, 0)
                                    break
                                }
                            }
                        }
                    }
                }
            }
        }

        with(adapter) {
            this.listener = object : CityListAdapter.OnCityItemClickListener {
                override fun onClick(cityBean: CityListResponse.CityBean) {
                    callBack(getCityInfo(cityBean), 2, locationSuccess)
                }
            }
        }
    }

    /**
     * 使用选择的城市匹配定位到的信息
     */
    private fun getCityInfo(cityBean: CityListResponse.CityBean): CityListResponse.CityBean {
        return if (cityBean.cityAddressName == mCityName) {
            cityBean.apply {
                latitude = mLatitude
                longitude = mLongitude
            }
        } else {
            cityBean
        }
    }

    private fun initData() {
        if (this.networkAvailable()) {
            workerManagerViewModel.getCityListAddress().observe(this) {
                val response = it.response
                if (null != response) {
                    getCityListSuccess(response)
                }
            }
        } else {
            onFailed(FailedView.FAILED_NET)
        }
    }

    private fun getCityListSuccess(response: CityListResponse) {
        cityData.clear()
        if (isIncludeCountry == true) {
            cityData.add(
                CityListResponse.CityBean(
                    cityAddressName = "#全国"
                )
            )
        }
        cityData.addAll(response.data)
        val iterator = cityData.iterator()
        while (iterator.hasNext()) {
            if (TextUtils.isEmpty(iterator.next().cityAddressName)) {
                iterator.remove()
            }
        }
        cityData.sortWith { o1, o2 ->
            PinYinUtils.tinyPinyin(o1.cityAddressName).compareTo(PinYinUtils.tinyPinyin(o2.cityAddressName))
        }

        // 城市首字母
        val pinYinList = linkedSetOf<String>()

        for (index in 0 until cityData.size) {
            val pinyin = PinYinUtils.tinyPinyin(cityData[index].cityAddressName)
            if (pinyin.isNotEmpty()) {
                val string = pinyin.substring(0, 1)
                pinYinList.add(string)
            }
        }

        //设置slider
        binding.libImSlideBar.setLetters(pinYinList)

        adapter.loadData(cityData)
        onFailed(FailedView.FAILED_DEFAULT)
    }

    private fun initFailed() {
        binding.libImCityListEmptyLayout.setRefreshShow(true)

        binding.libImCityListEmptyLayout.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                if (this@CityListActivity.networkAvailable()) {
                    workerManagerViewModel.getCityListAddress().observe(this@CityListActivity) {
                        val response = it.response
                        if (null != response) {
                            getCityListSuccess(response)
                        }
                    }
                } else {
                    toast("网络不可用，请稍后再试")
                }
            }
        })
    }

    private fun onFailed(failType: Int) {
        if (this.networkAvailable()) {
            if (adapter.itemCount == 0) {
                if (failType == FailedView.FAILED_FAIL) {
                    binding.libImCityListEmptyLayout.setFailedType(FailedView.FAILED_FAIL)
                } else {
                    binding.libImCityListEmptyLayout.setFailedType(FailedView.FAILED_DATA)
                }
            } else {
                binding.libImCityListEmptyLayout.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            if (adapter.itemCount == 0) {
                binding.libImCityListEmptyLayout.setFailedType(FailedView.FAILED_NET)
                binding.libImCityListEmptyLayout.visibility = View.VISIBLE
            }
            toast("网络不可用，请稍后再试")
        }
    }

    private fun getLocation(isInvokeByUser: Boolean = false) {
        if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
            requestLocation()
        } else {
            if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
                requestLocation()
            } else {
                PermissionDescriptionDialogHelper.showPermissionDescription(
                    fragmentManager = supportFragmentManager,
                    permissionType = PermissionDescriptionDialog.LOCATION_TYPE,
                ) { type ->
                    if (type == 1) {
                        ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), 1000)
                    } else {
                        onRequestPermissionsResult(
                            1000,
                            arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                            IntArray(1).apply {
                                set(0, -1)
                            },
                        )
                    }
                }
            }
        }
    }

    private fun requestLocation() {
        location {
            locationSuccess = true
            binding.libImRefreshImg.clearAnimation()

            binding.libImCurrentCityListLocationView.visibility = View.GONE

            binding.libImCurrentCityLayout.text = String.format("%s", it.city)

            mProvinceName = it.province
            mCityName = it.city
            mLatitude = it.latitude
            mLongitude = it.longitude
        }
    }

    /**
     * 定位失败
     */
    private fun locationFailure() {
        locationSuccess = false
        binding.libImRefreshImg.clearAnimation()

        binding.libImCurrentCityListLocationView.visibility = View.VISIBLE
        binding.libImCurrentCityLayout.text = String.format("%s", "定位失败")
    }

    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == 1000) {
            if (grantResults.isNotEmpty() && PackageManager.PERMISSION_GRANTED == grantResults[0]
                && permissions.isNotEmpty() && Manifest.permission.ACCESS_FINE_LOCATION == permissions[0]
            ) {
                requestLocation()
                EventBus.getDefault().postSticky(LocationPermissionEvent(true))
            } else {
                locationFailure()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    if (isInvokeByUser) {
                        startActivity(Intent().apply {
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                            action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                            data = Uri.fromParts("package", packageName, null)
                        })
                    }
                } else {
                    EventBus.getDefault().postSticky(LocationPermissionEvent(false))
                }
            }
        }
    }

    /**
     * 1.表示定位数据
     * 2.表示列表数据
     * isSuccess 表示定位成功
     */
    private fun callBack(cityBean: CityListResponse.CityBean, type: Int, isSuccess: Boolean) {
        mCityName = cityBean.cityAddressName.replace("#", "")
        mProvinceName = cityBean.provinceAddressName

        val intent = Intent()
        intent.putExtra("cityName", mCityName)
        intent.putExtra("type", type)
        intent.putExtra("success", isSuccess)
        setResult(RESULTCODE, intent)

        setResult(RESULTCODE, intent)

        EventBus.getDefault().post(SelectCityEvent(mCityName, mProvinceName, mLatitude, mLongitude, comeFromInfo))
        finish()
    }

    override fun onBackPressed() {
        EventBus.getDefault().post(UnSelectCityEvent())
        super.onBackPressed()
    }
}