package com.sisyphe.user.activity

import android.annotation.SuppressLint
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextUtils
import android.text.TextWatcher
import android.view.View
import android.widget.*
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AddressViewModel

import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.event.AddressModifyEvent
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.trimPhoneNum
import com.sisyphe.framework.view.CitySlidDialogFragment
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.pojo.request.UserAddressRequest
import com.sisyphe.gaea.pojo.response.AddEditAddressResponseX
import com.sisyphe.gaea.pojo.response.UserAddressListResponseX
import com.sisyphe.login.adapter.LoginAreaCodeAdapter
import com.sisyphe.login.widget.AreaCodeSlidDialogFragment
import com.sisyphe.mobile.tool.PhoneNumUtils
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibUserActivityAddressNewBinding
import com.vdurmont.emoji.EmojiManager
import dagger.hilt.android.AndroidEntryPoint
import org.greenrobot.eventbus.EventBus


@Route(path = Router.ActivityScope.addressNewAct, name = "新增地址")
@AndroidEntryPoint
class AddressNewActivity : AppCompatActivity(), View.OnClickListener {

    private lateinit var mainBinding: LibUserActivityAddressNewBinding
    private var mBackView: ImageView? = null
    private var mTitle: TextView? = null
    private var mCommitView: TextView? = null

    private var mUserAreaCodeView: TextView? = null
    private var mDefalutAddressCheckBox: CheckBox? = null
    private var mUserNameView: EditText? = null
    private var mUserPhoneView: EditText? = null
    private var mUserCityAddressLayout: RelativeLayout? = null
    private var mUserCityAddressView: TextView? = null
    private var mUserDetailAddressView: EditText? = null

    //当前是否是默认地址
    private var isDefault = false

    private val addressViewModel: AddressViewModel by viewModels()

    /**
     * 0:新增  地址管理页面进入
     * 1:编辑  地址管理页面进入
     * 2:新增  页面进入
     */
    @Autowired(name = CommonConstant.BundleKey.NEWAADDRESS)
    @JvmField
    var isNew = 0

    @Autowired(name = CommonConstant.BundleKey.ADDRESS_MODEL)
    @JvmField
    var mAddressBean: UserAddressListResponseX.DataBean? = null

    @Autowired(name = CommonConstant.BundleKey.HAVE_ADDRESS)
    @JvmField
    var haveAddress: Boolean? = true

    private var provinceId: String = ""
    private var cityId: String = ""
    private var areaId: String = ""

    private var isHandSelect = false

    private var mUserAddressRequest = UserAddressRequest()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        mainBinding = LibUserActivityAddressNewBinding.inflate(layoutInflater)
        setContentView(mainBinding.root)

        setStatusBarColor(R.color.lib_user_white)
        statusBarLightMode()
        ARouter.getInstance().inject(this)

        initView()
        bandView()
        initRequestAddressParams()
        clickListener()
        inputVerificationListener()
    }

    private fun initView() {
        mBackView = mainBinding.libUserActivityAddressNewTitleBack
        mTitle = mainBinding.libUserActivityAddressNewTitleName
        mCommitView = mainBinding.libUserActivityAddressNewEditorCommit

        //收货人名称
        mUserNameView = mainBinding.libUserActivityAddressNewEtName
        //收货人电话
        mUserPhoneView = mainBinding.libUserActivityAddressNewEtPhone
        //收货人区号（选择）
        mUserAreaCodeView = mainBinding.libUserActivityAddressNewAreaCode
        //收货人所在地区（选择）
        mUserCityAddressLayout = mainBinding.libUserActivityAddressNewSelectCityLayout
        mUserCityAddressView = mainBinding.libUserActivityAddressNewSelectCity
        //收货人详细地址
        mUserDetailAddressView = mainBinding.libUserActivityAddressNewEtDetailAddress
        //默认地址
        mDefalutAddressCheckBox = mainBinding.libUserActivityAddressNewDefaultButton
    }

    @SuppressLint("SetTextI18n")
    private fun bandView() {
        if (1 == isNew) {
            mTitle?.text = "编辑地址"
        } else {
            mTitle?.text = "新增地址"
        }
        if (mAddressBean != null) {
            mUserNameView?.setText(mAddressBean?.addressee)
            //输入是第4，第9位，这时需要插入空格
            mUserPhoneView?.setText(formatPhoneNum())
            mUserAreaCodeView?.text = PhoneNumUtils.switchAreaCode(mAddressBean?.areaCode)
            mUserCityAddressView?.text = mAddressBean?.provinceName + mAddressBean?.cityName + mAddressBean?.areaName
            mUserCityAddressView?.tag = mAddressBean?.areaId.toString()
            mUserCityAddressView?.setTextColor(Color.parseColor("#333333"))
            mUserDetailAddressView?.setText(mAddressBean?.address)
            if (0 == mAddressBean?.isDefault) {
                mDefalutAddressCheckBox?.isChecked = false
                isDefault = false
            } else if (1 == mAddressBean?.isDefault) {
                mDefalutAddressCheckBox?.isChecked = true
                isDefault = true
            }
        } else if (isNew == 0 && haveAddress == false) {
            mDefalutAddressCheckBox?.isChecked = true
            isDefault = true
        }
    }

    /**
     * 格式化电话号码
     */
    private fun formatPhoneNum(): String {
        //输入是第4，第9位，这时需要插入空格
        val phoneLength = mAddressBean?.telephone?.length ?: 0
        val phoneNum = StringBuffer(mAddressBean?.telephone ?: "".trim().replace(" ", ""))
        if (phoneLength > 9) {
            phoneNum.insert(3, " ")
            phoneNum.insert(8, " ")
        } else if (phoneLength > 4) {
            phoneNum.insert(3, " ")
        }
        return phoneNum.toString()
    }

    /**
     * 初始化地址更新参数
     */
    private fun initRequestAddressParams() {
        provinceId = mAddressBean?.provinceId?.toString() + ""
        cityId = mAddressBean?.cityId?.toString() + ""
        areaId = mAddressBean?.areaId?.toString() + ""
        mUserAddressRequest.addressId = mAddressBean?.addressId?.toInt()
        mUserAddressRequest.telephone = mAddressBean?.telephone
        mUserAddressRequest.provinceId = mAddressBean?.provinceId
        mUserAddressRequest.isDefault = mAddressBean?.isDefault
        mUserAddressRequest.cityId = mAddressBean?.cityId
        mUserAddressRequest.areaId = mAddressBean?.areaId
    }

    private fun clickListener() {
        //返回上一页
        mBackView?.setRepeatClickListener(this)
        //选择区号
        mUserAreaCodeView?.setRepeatClickListener(this)
        //选择城市
        mUserCityAddressLayout?.setRepeatClickListener(this)
        //当前是否是默认地址（默认则为选中状态）
        mDefalutAddressCheckBox?.setOnCheckedChangeListener { view, isChecked ->
            isDefault = isChecked

            inputVerification()
        }

        //提交数据
        mCommitView?.setRepeatClickListener(this)
    }

    private fun inputVerificationListener() {
        //监听用户名称输入
        var lastName = mAddressBean?.addressee
        mUserNameView?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!EmojiManager.containsEmoji(mUserNameView?.text.toString())) {
                    lastName = s.toString()
                } else {
                    mUserNameView?.setText(lastName)
                }
            }

            override fun afterTextChanged(s: Editable?) {
                inputVerification()
            }

        })
        //监听用户手机号输入
        mUserPhoneView?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence, start: Int, count: Int, after: Int) {
            }

            override fun onTextChanged(
                charSequence: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                try {
                    if (charSequence.isNullOrEmpty()) return
                    val sb = StringBuilder()
                    for (i in charSequence.indices) {
                        if (i >= charSequence.length) {
                            continue
                        }
                        if (i != 3 && i != 8 && charSequence[i] == ' ') {
                            continue
                        } else {
                            sb.append(charSequence[i])
                            if ((sb.length == 4 || sb.length == 9) && sb[sb.length - 1] != ' ') {
                                sb.insert(sb.length - 1, ' ')
                            }
                        }
                    }
                    if (sb.toString() != charSequence.toString()) {
                        var index = start + 1
                        if (sb[start] == ' ') {
                            if (before == 0) {
                                index++
                            } else {
                                index--
                            }
                        } else {
                            if (before == 1) {
                                index--
                            }
                        }
                        mUserPhoneView?.setText(sb.toString())
                        mUserPhoneView?.setSelection(index)
                    }
                } catch (e: StringIndexOutOfBoundsException) {
                    e.printStackTrace()
                }
            }

            override fun afterTextChanged(s: Editable?) {
                inputVerification()
            }

        })
        //监听城市选择输入
        mUserCityAddressView?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}

            override fun afterTextChanged(s: Editable?) {
                inputVerification()
            }
        })
        //监听详细地址输入
        var lastAddress = mAddressBean?.address
        mUserDetailAddressView?.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (!EmojiManager.containsEmoji(mUserDetailAddressView?.text.toString())) {
                    lastAddress = s.toString()
                } else {
                    mUserDetailAddressView?.setText(lastAddress)
                }
            }

            override fun afterTextChanged(s: Editable?) {
                inputVerification()
            }
        })
    }

    override fun onClick(view: View?) {
        when (view?.id) {
            R.id.lib_user_activity_address_new_title_back -> {
                if (mCommitView?.isEnabled != true) {
                    finish()
                    return
                }
                notifyDialog()
            }

            R.id.lib_user_activity_address_new_area_code -> {
                selectAreaCode()
            }

            R.id.lib_user_activity_address_new_editor_commit -> {
                if (commitVerification()) {
                    updateAddressCommit()
                }
            }

            R.id.lib_user_activity_address_new_select_city_layout -> {
                selectCity()
            }
        }
    }

    /**
     * 校验所有数据是否一致
     */
    private fun checkDiff(): Boolean {
        val consigneeName = mAddressBean?.addressee
        val areaCode = mAddressBean?.areaCode
        val phoneNum = mAddressBean?.telephone
        val areaId = mAddressBean?.areaId.toString()
        val address = mAddressBean?.address

        //检查用户名是否一致
        val consigneeNameToInput = mUserNameView?.text.toString().trim()
        val checkConsigneeName = consigneeName == consigneeNameToInput

        //检查电话是否一致(区号与号码)
        val areaCodeToInput = mUserAreaCodeView?.text.toString().trim()
        val phoneToInput = mUserPhoneView?.text.toString().trim().replace(" ", "")

        val checkPhoneAreaCode = areaCodeToInput == PhoneNumUtils.switchAreaCode(areaCode)
        val checkPhone = phoneNum == phoneToInput

        //检查所在地是否一致
        val areaIdToInput = mUserCityAddressView?.tag ?: ""
        val checkAreaLoacl = areaId == areaIdToInput
        //检查详细地址是否一致
        val addressToInput = mUserDetailAddressView?.text.toString().trim()
        val checkAddress = address == addressToInput
        //检查默认是否一致
        val isDefault = if (mDefalutAddressCheckBox?.isChecked == true) {
            1
        } else {
            0
        }
        val checkDefault = mAddressBean?.isDefault == isDefault

        return !(checkConsigneeName && checkPhoneAreaCode && checkPhone && checkAreaLoacl && checkAddress && checkDefault)
    }

    /**
     * 检查是否存在空数据
     */
    private fun checkNotEmpty(): Boolean {
        val consigneeNameToInput: String = mUserNameView?.text.toString().trim()
        val phoneToInput: String = mUserPhoneView?.text.toString().trim()
        val areaIdToInput: String = mUserCityAddressView?.text.toString().trim()
        val addressToInput: String = mUserDetailAddressView?.text.toString().trim()

        return consigneeNameToInput.isNotEmpty() && phoneToInput.isNotEmpty() && areaIdToInput.isNotEmpty() && addressToInput.isNotEmpty()
    }

    /**
     * 检验用户名，手机号，区域地址和详细地址
     */
    private fun inputVerification() {
        if (!checkNotEmpty()) {
            switchCommitStatus(false)
        } else if (mAddressBean == null || (mAddressBean != null && checkDiff())) {
            switchCommitStatus(true)
        } else {
            switchCommitStatus(false)
        }
    }

    /**
     * 是否启用提交按钮
     */
    private fun switchCommitStatus(isEnable: Boolean) {
        mCommitView?.isEnabled = isEnable
        if (isEnable) {
            mCommitView?.setTextColor(Color.parseColor("#000000"))
        } else {
            mCommitView?.setTextColor(Color.parseColor("#999999"))
        }
    }

    /**
     * 校验提交数据
     */
    private fun commitVerification(): Boolean {
        //校验收件人
        if (TextUtils.isEmpty(mUserNameView?.text.toString())) {
            toast("请输入收件人")
            return false
        }
        //校验手机号
        if (TextUtils.isEmpty(mUserPhoneView?.text.toString())) {
            toast("请输入手机号")
            return false
        }
        //校验选择地区
        if (mUserCityAddressView?.text.toString() == "选择地区") {
            toast("请选择地址")
            return false
        }
        //校验收货地址详情
        if (TextUtils.isEmpty(mUserDetailAddressView?.text.toString())) {
            toast("请输入详细地址")
            return false
        } else if (mUserDetailAddressView?.text.toString().trim().length > 50) {
            toast("详细地址字数不超过50字")
            return false
        }

        return true
    }

    /**
     * 提交地址更新到服务器
     */
    private fun updateAddressCommit() {
        if (isNew == 0 || isNew == 2) {
            mUserAddressRequest = UserAddressRequest()
            changeRequestParams()
            addressViewModel.addSaveUserAddress(mUserAddressRequest).observe(this) {
                val response = it.response
                if (null != response) {
                    response.data?.addressId = mUserAddressRequest.addressId.toString()
                    updateAddressSuccess(response)
                } else {
                    val errorResponse = it.errorResponse
                    if (null != errorResponse) {
                        this.toast(errorResponse.errorMessage)
                    }
                }
            }
        } else if (1 == isNew) {
            changeRequestParams()
            addressViewModel.addEditUserAddress(mUserAddressRequest).observe(this) {
                val response = it.response
                if (null != response) {
                    response.data?.addressId = mUserAddressRequest.addressId.toString()
                    updateAddressSuccess(response)
                } else {
                    val errorResponse = it.errorResponse
                    if (null != errorResponse) {
                        this.toast(errorResponse.errorMessage)
                    }
                }
            }
        }
    }

    /**
     * 选择城市区域
     */
    private fun selectCity() {
        CitySlidDialogFragment(
            if (isHandSelect) provinceId else "",
            if (isHandSelect) cityId else "",
            if (isHandSelect) areaId else "",
            object : CitySlidDialogFragment.IDialogResultListener<String> {
                override fun onDataResult(result: String) {
                    isHandSelect = true
                    val strAddress = result.split("&".toRegex()).toTypedArray()
                    provinceId = strAddress[1]
                    cityId = strAddress[3]
                    areaId = strAddress[5]
                    val address = strAddress[0] + strAddress[2] + strAddress[4]
                    mUserCityAddressView?.text = address
                    mUserCityAddressView?.setTextColor(Color.parseColor("#D9000000"))
                    mUserCityAddressView?.tag = areaId.trim()

                    inputVerification()
                }

            }).show(supportFragmentManager, null)
    }

    private fun selectAreaCode() {
        // 选择区号（新增港、澳、台）由客户端本地处理
        AreaCodeSlidDialogFragment(mUserAreaCodeView?.text.toString(), object : AreaCodeSlidDialogFragment.OnClickListener {
            override fun onCancel() {}

            override fun onConfirm(areaCode: LoginAreaCodeAdapter.AreaCode?) {
                val areaCodeVal = areaCode?.areaVal
                mUserAreaCodeView?.text = areaCodeVal

                inputVerification()
            }

        }).show(supportFragmentManager, null)
    }

    /**
     * 修改用户地址
     */
    private fun changeRequestParams() {
//        mUserAddressRequest.telephone = PhoneNumUtils.trimPhoneNum(mUserPhoneView?.text.toString())
        mUserAddressRequest.telephone = mUserPhoneView?.text.toString().trimPhoneNum()
        mUserAddressRequest.provinceId = provinceId.toInt()
        if (isDefault) {
            mUserAddressRequest.isDefault = 1
        } else {
            mUserAddressRequest.isDefault = 0
        }
        mUserAddressRequest.cityId = cityId.toInt()
        mUserAddressRequest.areaId = areaId.toInt()
        mUserAddressRequest.address = mUserDetailAddressView?.text.toString()
        mUserAddressRequest.addressee = mUserNameView?.text.toString()
        mUserAddressRequest.areaType = PhoneNumUtils.areaCode2Type(mUserAreaCodeView?.text.toString()) // 密码登录需要添加区号
    }

    @Deprecated("Deprecated in Java")
    override fun onBackPressed() {
        if (mCommitView?.isEnabled == true) {
            notifyDialog()
            return
        }
        super.onBackPressed()
    }

    /**
     * 更改未保存提示
     */
    private fun notifyDialog() {
        showNormalDialog(contentStr = "是否保存此次修改的信息？", cancelStr = "不保存", confirmStr = "保存", mFragmentManager = supportFragmentManager) {
            if (it) {
                if (commitVerification()) {
                    updateAddressCommit()
                }
            } else {
                finish()
            }
        }
    }

    /**
     * 收货地址更新成功
     */
    private fun updateAddressSuccess(noneDataResponse: AddEditAddressResponseX) {
        if (noneDataResponse.data != null) {
            val addressBean = noneDataResponse.data
            EventBus.getDefault().post(AddressModifyEvent(addressBean))
            val intent = Intent()
            intent.putExtra(CommonConstant.BundleKey.ADDRESSMODEL, addressBean)
            setResult(CommonConstant.BundleKey.ADDRESS_REQUEST_CODE, intent)
            finish()
        }
    }
}