package com.sisyphe.app.view

import android.os.Bundle
import android.text.TextUtils
import com.alibaba.android.arouter.facade.annotation.Route
import com.sisyphe.app.component.ReactNativeActivityComponent

import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.CitySlidDialogFragment
import com.sisyphe.login.adapter.LoginAreaCodeAdapter
import com.sisyphe.login.widget.AreaCodeSlidDialogFragment
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ReactNativeScope.ADD_ADDRESS, name = "新增地址容器")
@AndroidEntryPoint
class AddAddressActivityForRN : ReactNativeActivityComponent() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setStatusBarColor(android.R.color.white)
        statusBarLightMode()
    }

    /**
     * 打开选择地区码
     */
    fun openAreaPhoneDialog(area: String, block: (code: String) -> Unit = {}) {
        // 选择区号（新增港、澳、台）由客户端本地处理
        AreaCodeSlidDialogFragment("", object : AreaCodeSlidDialogFragment.OnClickListener {
            override fun onCancel() {}

            override fun onConfirm(areaCode: LoginAreaCodeAdapter.AreaCode?) {
                block.invoke(areaCode?.areaVal.toString())
            }
        }).show(supportFragmentManager, null)
    }


    fun openAreaDialog(block: (result: String) -> Unit = {}) {
        CitySlidDialogFragment(
            "",
            "",
            "",
            object : CitySlidDialogFragment.IDialogResultListener<String> {
                override fun onDataResult(result: String) {
                    block.invoke(result)
                }
            }).show(supportFragmentManager, null)
    }


    /**
     * rn 调用原生页面，保存新增地址
     */
    fun addAddressSave(name: String, phoneNum: String, area: String, detailArea: String, isChoose: Boolean) {
        if (commitVerification(name, phoneNum, area, detailArea)) {
            updateAddressCommit()
        }
    }


    /**
     * 校验提交数据
     */
    private fun commitVerification(name: String, phoneNum: String, area: String, detailArea: String): Boolean {
        //校验收件人
        if (TextUtils.isEmpty(name)) {
            toast("请输入收件人")
            return false
        }
        //校验手机号
        if (TextUtils.isEmpty(phoneNum)) {
            toast("请输入手机号")
            return false
        }
        //校验选择地区
        if (area == "选择地区") {
            toast("请选择地址")
            return false
        }
        //校验收货地址详情
        if (TextUtils.isEmpty(detailArea)) {
            toast("请输入详细地址")
            return false
        } else if (detailArea.trim().length > 50) {
            toast("详细地址字数不超过50字")
            return false
        }

        return true
    }


    /**
     * 提交地址更新到服务器
     */
    private fun updateAddressCommit() {
        toast("提交成功")
        this.finish()
    }


}