package com.sisyphe.mirror.dialog

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.app.ActivityCompat
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.gaea.viewModel.WorkManagerViewModel
import com.github.promeg.pinyinhelper.Pinyin
import com.github.promeg.pinyinhelper.PinyinMapDict
import com.github.promeg.tinypinyin.lexicons.android.cncity.CnCityDict
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.location
import com.sisyphe.framework.networkAvailable
import com.sisyphe.framework.utils.PinYinUtils
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.CityListResponse
import com.sisyphe.im.widget.SlideBar
import com.sisyphe.mirror.adapter.SelectCityAdapter
import com.sisyphe.mobile.databinding.LibMirrorDialogSelectCityBinding
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * 选择城市
 */
@AndroidEntryPoint
class SelectCityDialog(private val selectBlock: ((CityListResponse.CityBean) -> Unit)? = null) : BaseDialogFragment() {

    private var binding: LibMirrorDialogSelectCityBinding? = null

    private val workerManagerViewModel: WorkManagerViewModel by viewModels()

    private var isRequestPermission = false

    @Inject
    lateinit var mAdapter: SelectCityAdapter

    private var userCity: CityListResponse.CityBean? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMirrorDialogSelectCityBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()
        initData()
    }

    override fun onResume() {
        super.onResume()
        if (isRequestPermission
            && PackageManager.PERMISSION_GRANTED == context?.let { ActivityCompat.checkSelfPermission(it, Manifest.permission.ACCESS_FINE_LOCATION) }
        ) {
            requestLocation()
        }
    }

    private fun initView() {

        initPinyin()

        binding?.libMirrorDialogSelectCityListLocationView?.apply {
            setRepeatClickListener {
                isRequestPermission = true
                startActivity(Intent().apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                    data = Uri.fromParts("package", requireContext().packageName, null)
                })
            }
        }

        binding?.libMirrorDialogSelectCityListView?.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter.apply {
                setClickBlock {
                    selectBlock?.invoke(it)
                    dismiss()
                }
            }
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {}

                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    val mLayoutManager = binding?.libMirrorDialogSelectCityListView?.layoutManager as LinearLayoutManager
                    val firstVisibleItem = mLayoutManager.findFirstVisibleItemPosition()
                    if (!TextUtils.isEmpty(mAdapter.getPositionItem(firstVisibleItem).cityAddressName)) {
                        if (canScrollVertically(1)) {
                            val letter = mAdapter.getPositionItem(firstVisibleItem).cityAddressName.let { PinYinUtils.tinyPinyin(it).substring(0, 1) }
                            binding?.libMirrorDialogSelectCitySlideBar?.onListViewScroll(letter)
                        }
                    }
                }
            })
        }

        binding?.libMirrorDialogSelectCitySlideBar?.apply {
            listener = object : SlideBar.OnSlideTouchListener {
                override fun onTouchListener(letter: String) {
                    if (mAdapter.itemCount > 0) {
                        for (position in 0 until mAdapter.itemCount) {
                            if (!TextUtils.isEmpty(mAdapter.getPositionItem(position).cityAddressName)) {
                                if (mAdapter.getPositionItem(position).cityAddressName.let { PinYinUtils.tinyPinyin(it).substring(0, 1) } == letter) {
                                    binding?.libMirrorDialogSelectCityListView?.scrollToPosition(position)
                                    (binding?.libMirrorDialogSelectCityListView?.layoutManager as LinearLayoutManager).scrollToPositionWithOffset(position, 0)
                                    break
                                }
                            }
                        }
                    }
                }
            }
        }

        binding?.libMirrorDialogSelectCityLayout?.apply {
            setRepeatClickListener {
                if (text.toString().isNotEmpty()) {
                    userCity?.let {
                        selectBlock?.invoke(it)
                        dismiss()
                    }
                }
            }
        }

        binding?.libMirrorDialogSelectCityRoot?.setRepeatClickListener { }
        binding?.libMirrorDialogSelectCityRootView?.setRepeatClickListener {
            dismiss()
        }
        binding?.libMirrorDialogSelectCityBack?.setRepeatClickListener {
            dismiss()
        }

        initFailedView()
    }

    private fun initData() {
        getLocation()
        getCityList()
    }

    private fun initPinyin() {
        Pinyin.init(Pinyin.newConfig().with(CnCityDict.getInstance(context)))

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

    private fun getLocation() {
        if (PackageManager.PERMISSION_GRANTED == context?.let { ActivityCompat.checkSelfPermission(it, Manifest.permission.ACCESS_FINE_LOCATION) }) {
            requestLocation()
        } else {
            binding?.libMirrorDialogSelectCityListLocationView?.visibility = View.VISIBLE
            onFailed(FailedView.V2_NO_LOCATION)
        }
    }

    private fun requestLocation() {
        binding?.libMirrorDialogSelectCityListLocationView?.visibility = View.GONE
        onFailed(FailedView.FAILED_NORMAL)
        context?.location {
            userCity = CityListResponse.CityBean(
                cityAddress = it.address,
                cityAddressName = it.city,
                provinceAddressName = it.province,
                latitude = it.latitude,
                longitude = it.longitude
            )
            binding?.libMirrorDialogSelectCityLayout?.text = it.city
        }
    }

    private fun getCityList() {
        workerManagerViewModel.getCityListAddressV2().observe(viewLifecycleOwner) {
            it.response?.let { response ->
                getCityListSuccess(response)
            } ?: it.errorResponse?.let { errorResponse ->
                context?.toast(errorResponse.errorMessage)
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
    }

    private fun getCityListSuccess(response: CityListResponse) {
        val cityData = mutableListOf<CityListResponse.CityBean>()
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
        binding?.libMirrorDialogSelectCitySlideBar?.setLetters(pinYinList)

        mAdapter.setData(cityData)
        onFailed(FailedView.FAILED_NORMAL)
    }

    fun open(fm: FragmentManager) {
        show(fm, "${SelectCityDialog::class.simpleName}_${System.currentTimeMillis()}")
    }

    private fun initFailedView() {
        binding?.libMirrorDialogSelectCityFailed?.setRefreshShow(true)
        binding?.libMirrorDialogSelectCityFailed?.setOnRefreshClickListener(object : FailedView.OnRefreshClickListener {
            override fun onRefresh() {
                getCityList()
            }
        })
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (context.networkAvailable()) {
            /*有网络*/
            if ((binding?.libMirrorDialogSelectCityListView?.adapter?.itemCount ?: 0) == 0) {
                when (failType) {
                    FailedView.V2_FAILED_FAIL -> {
                        binding?.libMirrorDialogSelectCityFailed?.setFailedType(FailedView.V2_FAILED_FAIL)
                    }

                    FailedView.V2_NO_LOCATION -> {
                        binding?.libMirrorDialogSelectCityFailed?.setFailedDataTips("请开启定位再试")
                        binding?.libMirrorDialogSelectCityFailed?.setFailedType(FailedView.V2_NO_LOCATION)
                    }

                    else -> {
                        binding?.libMirrorDialogSelectCityFailed?.setFailedDataTips("暂无内容，先看看别的吧")
                        binding?.libMirrorDialogSelectCityFailed?.setFailedType(FailedView.V2_NO_DATA)
                    }
                }
            } else {
                binding?.libMirrorDialogSelectCityFailed?.setFailedType(FailedView.FAILED_NORMAL)
            }
        } else {
            /*没有网络*/
            if (binding?.libMirrorDialogSelectCityListView?.adapter?.itemCount == 0) {
                binding?.libMirrorDialogSelectCityFailed?.setFailedType(FailedView.V2_NET_FAIL)
            }
            context?.toast("网络不可用，请稍后再试")
        }
    }
}