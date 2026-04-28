package com.sisyphe.user.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.appcompat.app.AppCompatActivity
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.sisyphe.framework.IPreferenceInterface
import com.sisyphe.framework.utils.DownloadUtils
import com.sisyphe.framework.view.showNormalDialog
import com.sisyphe.gaea.pojo.response.CheckUpdateResponseX
import com.sisyphe.gaea.pojo.response.ProtocolUpdateResponseX
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.poseidon.Poseidon
import com.sisyphe.toolkit.getUserPrivacy
import com.sisyphe.toolkit.getUserProtocol
import com.sisyphe.toolkit.versionCode
import com.sisyphe.mobile.R
import com.sisyphe.user.fragment.ProtocolDialogFragment
import com.sisyphe.user.fragment.UpdateDialogFragment
import com.sisyphe.user.fragment.UpdateForFunctionDialogFragment
import javax.inject.Inject

@Route(path = Glue.loginIntercept)
class PreferenceInterfaceImpl @Inject constructor() : IPreferenceInterface {

    override fun extractVersionUpdate(
        activity: AppCompatActivity,
        response: RemoteWrapResponse<CheckUpdateResponseX>,
        versionUpdateType: IPreferenceInterface.VersionUpdateType,
        block: (isNew: Boolean) -> Unit
    ) {
        Poseidon.putBoolean(CommonConstant.EXTRA_HAVE_UPDATE, false)
        val dataBean = response.response?.data
        if (null != dataBean) {
            val remoteVersion = dataBean.versionNo
            val remoteVersionCode = dataBean.innerVersionNo
            val title = dataBean.title
            val description = dataBean.versionExplain
            val updateType = dataBean.updateStrategy
            val downloadUrl = dataBean.downloadUrl
            val localVersion: Int = activity.versionCode()
            val platform = dataBean.platform
            if (1 != platform) {
                if (remoteVersionCode > localVersion) {
                    /* 线上版本大于本地版本 */
                    Poseidon.putBoolean(CommonConstant.EXTRA_HAVE_UPDATE, true)
                    if (
                        updateType == 3
                        || (updateType == 1 && (Poseidon.getInt(CommonConstant.SpKey.RECORDS_VERSION_NO) != remoteVersionCode))
                        || versionUpdateType == IPreferenceInterface.VersionUpdateType.MANUAL_UPDATE
                    ) {
                        /* 强制更新||（提示更新&&首次新版本通知）||手动点击更新 */
                        Poseidon.putInt(CommonConstant.SpKey.RECORDS_VERSION_NO, remoteVersionCode)
                        UpdateDialogFragment(version = remoteVersion, title = title, description = description, updateType = updateType).open(
                            activity.supportFragmentManager,
                            object : UpdateDialogFragment.OnDialogListener {

                                override fun onSure(isDismiss: Boolean): UpdateDialogFragment.OnDialogListener.OpenType {
                                    val openType = try {
                                        val systemType = Build.BRAND
                                        if (systemType.contains("HONOR")) {
                                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${activity.packageName}"))
                                            intent.`package` = "com.huawei.appmarket"
                                            activity.startActivity(intent)
                                        } else {
                                            activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${activity.packageName}")))
                                        }
                                        UpdateDialogFragment.OnDialogListener.OpenType.EXTERNAL
                                    } catch (e: Exception) {
                                        DownloadUtils(activity, downloadUrl, "sisyphe.apk")
                                        UpdateDialogFragment.OnDialogListener.OpenType.INTERNAL
                                    }
                                    if (isDismiss) block.invoke(false)
                                    return openType
                                }

                                override fun cancel() {
                                    block.invoke(false)
                                }

                            })
                    } else {
                        block.invoke(true)
                    }
                } else {
                    block.invoke(true)
                }
            } else {
                block.invoke(true)
            }
        } else {
            block.invoke(true)
        }
    }

    override fun extractVersionUpdateForFunction(activity: AppCompatActivity, response: CheckUpdateResponseX, block: (isNew: Boolean) -> Unit) {
        val dataBean = response.data
        val remoteVersion = dataBean.versionNo
        val description = dataBean.versionExplain
        val downloadUrl = dataBean.downloadUrl

        UpdateForFunctionDialogFragment(downloadUrl = downloadUrl, version = remoteVersion, title = "", description = description, updateType = 0).open(
            activity.supportFragmentManager,
            object : UpdateDialogFragment.OnDialogListener {

                override fun onSure(isDismiss: Boolean): UpdateDialogFragment.OnDialogListener.OpenType {
                    val openType = try {
                        activity.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=${activity.packageName}")))
                        UpdateDialogFragment.OnDialogListener.OpenType.EXTERNAL
                    } catch (e: Exception) {
                        DownloadUtils(activity, downloadUrl, "sisyphe.apk")
                        UpdateDialogFragment.OnDialogListener.OpenType.INTERNAL
                    }
                    if (isDismiss) block.invoke(false)

                    return openType
                }

                override fun cancel() {
                    block.invoke(false)
                }

            })
    }

    override fun extractProtocolUpdate(activity: AppCompatActivity, isFirstOpen: Boolean, response: RemoteWrapResponse<ProtocolUpdateResponseX>, block: (isAgree: Boolean) -> Unit) {
        val localProtocolVersion = Poseidon.getInt(CommonConstant.EXTRA_PROTOCOL_VERSION, -1)
        response.response?.data?.let { dataBean ->
            val remoteProtocolVersion = dataBean.protocolVersion
            if (-1 == localProtocolVersion) {
                /* 首次启动 */
                openDialogForUserToGrant(activity, response, remoteProtocolVersion, isFirstOpen, block)
            } else {
                if (localProtocolVersion < remoteProtocolVersion && 1 == dataBean.popupConfirm) {
                    /* 需要弹窗让用户授权 */
                    openDialogForUserToGrant(activity, response, remoteProtocolVersion, isFirstOpen, block)
                } else {
                    block(true)
                }
            }
        } ?: response.errorResponse?.let {
            if (-1 == localProtocolVersion) {
                openDialogForUserToGrant(activity, response, 0, isFirstOpen, block)
            } else {
                block(true)
            }
        }
    }

    override fun init(context: Context?) {

    }

    private fun openDialogForUserToGrant(
        activity: AppCompatActivity,
        response: RemoteWrapResponse<ProtocolUpdateResponseX>,
        remoteVersion: Int,
        isFirstOpen: Boolean,
        block: (isAgree: Boolean) -> Unit
    ) {
        val dialog = ProtocolDialogFragment.instance()
        dialog.show(activity.supportFragmentManager, object : ProtocolDialogFragment.OnDialogListener {
            override fun onCancel() {
                // 这里逻辑修改 即使用户点击退出app,依然可以进入app，但是登录前需要重新确认协议
                if (isFirstOpen) {
                    Poseidon.putBoolean(CommonConstant.SpKey.IS_AGREEMENT_PROTOCOL, false)
                    block.invoke(false)
                } else {
                    //需求修改，退出后不在反复提示
//                    showCancelDialog(activity, response, remoteVersion, block)
                    block.invoke(false)
                }
                dialog.dismiss()
            }

            override fun onSure() {
                Poseidon.putBoolean(CommonConstant.SpKey.IS_AGREEMENT_PROTOCOL, true)
                Poseidon.putInt(CommonConstant.EXTRA_PROTOCOL_VERSION, remoteVersion)
                block.invoke(true)
            }

            override fun onUserAgreement() {
                ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                    .withString(CommonConstant.BundleKey.TITLE, activity.resources.getString(R.string.lib_user_text_title_xieyi))
                    .withString(CommonConstant.BundleKey.TURN_URL, getUserProtocol())
                    .navigation()
            }

            override fun onPrivacyAgreement() {
                ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                    .withString(CommonConstant.BundleKey.TITLE, activity.resources.getString(R.string.lib_user_text_title_zhengce))
                    .withString(CommonConstant.BundleKey.TURN_URL, getUserPrivacy())
                    .navigation()
            }
        })
    }

    private fun showCancelDialog(
        activity: AppCompatActivity,
        response: RemoteWrapResponse<ProtocolUpdateResponseX>,
        remoteVersion: Int,
        block: (isAgree: Boolean) -> Unit = {}
    ) {
        showNormalDialog(
            titleStr = "您需要同意《用户协议》及《隐私政策》才能继续使用西西弗APP",
            contentStr = "如果您不同意，很遗憾我们将无法为您提供服务", cancelStr = "退出", confirmStr = "查看协议",
            cancelAble = false,
            mFragmentManager = activity.supportFragmentManager
        ) {
            if (it) {
                val dialog1 = ProtocolDialogFragment.instance()
                dialog1.show(activity.supportFragmentManager, object : ProtocolDialogFragment.OnDialogListener {
                    override fun onCancel() {
                        showCancelDialog(activity, response, remoteVersion, block)
                        dialog1.dismiss()
                    }

                    override fun onSure() {
                        Poseidon.putBoolean(CommonConstant.SpKey.IS_AGREEMENT_PROTOCOL, true)
                        Poseidon.putInt(CommonConstant.EXTRA_PROTOCOL_VERSION, remoteVersion)
                        block.invoke(true)
                    }

                    override fun onUserAgreement() {
                        ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                            .withString(
                                CommonConstant.BundleKey.TITLE,
                                activity.resources.getString(R.string.lib_user_text_title_xieyi)
                            )
                            .withString(CommonConstant.BundleKey.TURN_URL, getUserProtocol())
                            .navigation()
                    }

                    override fun onPrivacyAgreement() {
                        ARouter.getInstance().build(Router.ActivityScope.websiteAct)
                            .withString(
                                CommonConstant.BundleKey.TITLE,
                                activity.resources.getString(R.string.lib_user_text_title_zhengce)
                            )
                            .withString(CommonConstant.BundleKey.TURN_URL, getUserPrivacy())
                            .navigation()
                    }
                })
            } else {
                Poseidon.putBoolean(CommonConstant.SpKey.IS_AGREEMENT_PROTOCOL, false)
                block.invoke(false)
//                activity.finish()
//                exitProcess(0)
            }
        }
    }
}