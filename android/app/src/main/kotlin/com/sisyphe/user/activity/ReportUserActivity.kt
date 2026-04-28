package com.sisyphe.user.activity

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.AfterSaleViewModel
import com.gaea.viewModel.UserViewModel
import com.luck.picture.lib.entity.LocalMedia

import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.dismissLoading
import com.sisyphe.framework.setStatusBarColor
import com.sisyphe.framework.showLoading
import com.sisyphe.framework.statusBarLightMode
import com.sisyphe.framework.view.FailedView
import com.sisyphe.framework.view.NormalTitleView
import com.sisyphe.framework.view.adapter.PicGridViewAdapter
import com.sisyphe.framework.view.dialog.SelectMediaBottomSheetDialog
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.gaea.entity.PicEntity
import com.sisyphe.gaea.pojo.request.ReportUserRequest
import com.sisyphe.gaea.pojo.response.RefundReasonListResponseX
import com.sisyphe.im.utils.camera
import com.sisyphe.im.utils.gallery

import com.sisyphe.framework.networkAvailable
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import com.sisyphe.mobile.R
import com.sisyphe.user.activity.adapter.ReportUserReasonAdapter
import com.sisyphe.mobile.databinding.LibUserActivityReportUserBinding
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import javax.inject.Inject

@Route(path = Router.ActivityScope.reportUser, name = "举报用户")
@AndroidEntryPoint
class ReportUserActivity : AppCompatActivity() {

    private val userViewModel: UserViewModel by viewModels()

    private val afterSaleViewModel: AfterSaleViewModel by viewModels()

    @Inject
    lateinit var fileOperatorViewModel: FileOperatorViewModel

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_CODE)
    @JvmField
    var userCode: String? = null

    @Autowired(name = CommonConstant.BundleKey.PERSONAL_HOMEPAGE_USER_NAME)
    @JvmField
    var userName: String? = null

    private lateinit var binding: LibUserActivityReportUserBinding

    private val reasonAdapter by lazy {
        ReportUserReasonAdapter { _, entity ->
            reportUserReason = entity
            setTitleCommit()
        }
    }

    private val picGridViewAdapter by lazy {
        PicGridViewAdapter(this) {
            SelectMediaBottomSheetDialog(
                takePhotoBlock = {
                    if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
                        camera(activity = this) {
                            uploadFile(it)
                        }
                    } else {
                        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.CAMERA)) {
                            camera(activity = this) {
                                uploadFile(it)
                            }
                        } else {
                            PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = supportFragmentManager, permissionType = PermissionDescriptionDialog.CAMERA_TYPE) { type ->
                                if (type == 1) {
                                    camera(activity = this) {
                                        uploadFile(it)
                                    }
                                }
                            }

                        }
                    }
                },
                choosePhotoBlock = {
                    if (Build.VERSION_CODES.TIRAMISU <= Build.VERSION.SDK_INT) {
                        gallery(activity = this, maxSelectNum = 1u) {
                            uploadFile(it)
                        }
                    } else {
                        if (PackageManager.PERMISSION_GRANTED == ActivityCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
                            gallery(activity = this, maxSelectNum = 1u) {
                                uploadFile(it)
                            }
                        } else {
                            PermissionDescriptionDialogHelper.showPermissionDescription(fragmentManager = supportFragmentManager, permissionType = PermissionDescriptionDialog.PHOTO_TYPE) { type ->
                                if (type == 1) {
                                    gallery(activity = this, maxSelectNum = 1u) {
                                        uploadFile(it)
                                    }
                                }
                            }
                        }
                    }
                }
            ).showNow(supportFragmentManager, "SelectMediaBottomSheetDialog")
        }
    }

    private var reportUserReason: RefundReasonListResponseX.DataBean? = null
    private var reportUserReasonDescribe: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        statusBarLightMode()
        setStatusBarColor(R.color.lib_user_white)

        binding = LibUserActivityReportUserBinding.inflate(LayoutInflater.from(this))
        setContentView(binding.root)
        ARouter.getInstance().inject(this)

        initView()
        initDada()
    }

    private fun uploadFile(selectList: ArrayList<LocalMedia>) {
        val picturePath = selectList[0].realPath
        picGridViewAdapter.insertData(PicEntity(picturePath, false))
    }

    private fun initView() {
        initFailed()
        binding.libUserActivityReportUserTitle.apply {
            setTitleContent(contentStr = "用户举报", fontSize = 18f)
            setTitleRightStr(content = "提交", textColor = Color.parseColor("#7A7A7A"), isEnable = false)
            onClickListener = object : NormalTitleView.OnClickListener {
                override fun onClick(type: Int) {
                    when (type) {
                        NormalTitleView.CLICK_LEFT -> {
                            onBackPressed()
                        }

                        NormalTitleView.CLICK_RIGHT -> {
                            commitData()
                        }
                    }
                }
            }
        }
        binding.libUserActivityReportUserReasonTitle.text = "请选择举报“${userName}”原因"
        binding.libUserActivityReportUserDescribe.addTextChangedListener {
            reportUserReasonDescribe = ""
            it?.let { reportUserReasonDescribe = it.toString() }
            val count = it?.length ?: 0
            binding.libUserActivityReportUserDescribeNum.text = String.format("%d/100", count)
            setTitleCommit()
        }
        binding.libUserActivityReportUserReason.apply {
            layoutManager = GridLayoutManager(this@ReportUserActivity, 2, RecyclerView.VERTICAL, false)
            adapter = reasonAdapter
        }
        binding.libUserActivityReportUserPic.apply {
            layoutManager = GridLayoutManager(this@ReportUserActivity, 3, RecyclerView.VERTICAL, false)
            adapter = picGridViewAdapter
        }
    }

    private fun initDada() {
        afterSaleViewModel.getRefundReasonList("5").observe(this) {
            it.response?.let { it1 ->
                reasonAdapter.insertData(it1.data)
            } ?: it.errorResponse?.let { it1 ->
                toast(it1.errorMessage)
                onFailed(FailedView.V2_FAILED_FAIL)
            }
        }
        picGridViewAdapter.insertData(PicEntity(""))
    }

    private fun setTitleCommit() {
        if (isWriteOk()) {
            binding.libUserActivityReportUserTitle.setTitleRightStr(
                content = "提交",
                textColor = Color.parseColor("#000000"),
                isEnable = true
            )
        } else {
            binding.libUserActivityReportUserTitle.setTitleRightStr(
                content = "提交",
                textColor = Color.parseColor("#7A7A7A"),
                isEnable = false
            )
        }
    }

    private fun commitData() {
        showLoading()
        // 先上传图片，之后再提交数据
        if (commitPics.size == 0 && picGridViewAdapter.itemCount > 1) {
            uploadPic(0)
        } else {
            val params = ReportUserRequest(
                userCode ?: "",
                commitPics,
                reportUserReason?.id ?: "7",
                reportUserReasonDescribe ?: ""
            )
            userViewModel.reportUser(params).observe(this) {
                dismissLoading()
                it.response?.let {
                    toast("举报成功")
                    onBackPressed()
                } ?: it.errorResponse?.let { it1 ->
                    toast(it1.errorMessage)
                }
            }
        }

    }

    /**
     * 当前上传的第几张图片
     */
    private var nowUploadPosition: Int = 0

    /**
     * 上传华为云后的图片地址集合
     */
    private var commitPics = mutableListOf<String>()

    /**
     * 上传图片到华为云
     *
     * @param position 上传的是第几张
     */
    private fun uploadPic(position: Int) {
        nowUploadPosition = position
        if (position == 0) {
            commitPics.clear()
        }
        if (position < picGridViewAdapter.arrayList.size) {
            if (picGridViewAdapter.arrayList[position].picUrl.isNotEmpty()) {
                fileOperatorViewModel.uploadFile(File(picGridViewAdapter.arrayList[position].picUrl)).observe(this) {
                    dismissLoading()
                    val response = it.response
                    if (null != response) {
                        response.data?.url?.apply {
                            commitPics.add(this)
                            uploadPic(nowUploadPosition + 1)
                        }
                    } else {
                        toast(it.errorResponse?.errorMessage)
                    }
                }
            } else {
                uploadPic(nowUploadPosition + 1)
            }
        } else {
            commitData()
        }
    }

    private fun isWriteOk(): Boolean {
        if (reportUserReason == null) {
            return false
        }
        if (reportUserReasonDescribe.isNullOrEmpty()) {
            return false
        }
        return true
    }

    private fun initFailed() {
        onFailed(FailedView.FAILED_NORMAL)
    }

    private fun onFailed(failType: Int) {
        if (!this.networkAvailable()) {
            /*没有网络*/
            binding.libUserActivityReportUserFailed.setFailedType(FailedView.V2_NET_FAIL)
        } else {
            /*有网络*/
            if (binding.libUserActivityReportUserReason.adapter?.itemCount == 0) {
                if (failType == FailedView.V2_FAILED_FAIL) {
                    binding.libUserActivityReportUserFailed.setFailedType(FailedView.V2_FAILED_FAIL)
                } else {
                    binding.libUserActivityReportUserFailed.setFailedType(FailedView.V2_NO_DATA)
                }
            } else {
                binding.libUserActivityReportUserFailed.setFailedType(FailedView.FAILED_NORMAL)
            }
        }
    }
}