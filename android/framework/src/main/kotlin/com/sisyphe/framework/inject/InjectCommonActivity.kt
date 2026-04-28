package com.sisyphe.framework.inject

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.os.Handler
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Glue
import com.sisyphe.toolkit.Router
import com.poseidon.Poseidon
import dagger.hilt.android.AndroidEntryPoint

@Route(path = Router.ActivityScope.injectCommon, name = "空白跳转中间界面")
@AndroidEntryPoint
class InjectCommonActivity : AppCompatActivity() {

    @Autowired(name = Glue.mirrorDialogGlue)
    lateinit var mirrorDialogGlue: IMirrorDialogGlue

    @Autowired(name = CommonConstant.BundleKey.INJECT_TYPE)
    @JvmField
    var injectType: String? = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ARouter.getInstance().inject(this)
        when (injectType) {
            InjectType.STORE_SELECT_BOOK.name -> {
                storeFindBook()
            }
        }
    }

    private var locationBlock: ((Boolean) -> Unit)? = null

    private val registerForActivityResult = registerForActivityResult(ActivityResultContracts.RequestPermission()) {
        if (it) {
            locationBlock?.invoke(it)
        } else {
            startActivity(Intent().apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                action = "android.settings.APPLICATION_DETAILS_SETTINGS"
                data = Uri.fromParts("package", this@InjectCommonActivity.packageName, null)
            })
        }
        locationBlock = null
    }

    /**
     * 获取定位
     */
    private fun getLocation(block: ((Boolean) -> Unit)? = null) {
        locationBlock = block
        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        ) {
            block?.invoke(true)
        } else {
            PermissionDescriptionDialogHelper.showPermissionDescription(
                fragmentManager = supportFragmentManager,
                permissionType = PermissionDescriptionDialog.LOCATION_TYPE,
            ) { type ->
                if (type == 1) {
                    registerForActivityResult.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                } else {
                    block?.invoke(false)
                }
            }
        }
    }

    /**
     * 进入门店找书
     */
    private fun storeFindBook() {
        val saveBean = Poseidon.getObject(CommonConstant.SpKey.SELECT_STORE_INFO, IMirrorDialogGlue.SaveBean::class.java)
        if (saveBean != null && PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)) {
            saveBean.apply {
//                val configBean = IMirrorDialogGlue.ConfigBean(
//                    storeInfoEntity = storeInfoEntity,
//                    comeFromInfo = 3,
//                )
//                ARouter.getInstance().build(Router.ActivityScope.storeSelectBookActivity)
//                    .withParcelable(CommonConstant.BundleKey.STORE_INFO_ENTITY, storeInfoEntity)
//                    .withParcelable(CommonConstant.BundleKey.I_MIRROR_DIALOG_GLUE_CONFIG_BEAN, configBean)
//                    .navigation()

//                if (true == storeInfoEntity?.stationCode?.isNotEmpty()) {
//                    ARouter.getInstance().build(Router.ActivityScope.indoorMap)
//                        .withString(CommonConstant.BundleKey.STATION_CODE, storeInfoEntity?.stationCode)
//                        .navigation()
//                }

                finishActivity()
            }
        } else {
            mirrorDialogGlue.glue(
                dialogType = IMirrorDialogGlue.DialogType.SELECT_STORE,
                fm = supportFragmentManager,
                configBean = IMirrorDialogGlue.ConfigBean(comeFromInfo = 3),
                blockBean = IMirrorDialogGlue.BlockBean(
                    storeCallback = {
                        if (it.isDismiss == true) {
                            finishActivity()
                        }
                    }
                )
            )
        }
    }

    private fun finishActivity() {
        Handler().postDelayed({
            finish()
        }, 500)
    }

    enum class InjectType(val type: Int, val describe: String) {
        STORE_SELECT_BOOK(0, "门店找书")
    }
}