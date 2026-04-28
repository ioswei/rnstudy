package com.sisyphe.scan.activity

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import com.alibaba.android.arouter.facade.annotation.Autowired
import com.alibaba.android.arouter.facade.annotation.Route
import com.alibaba.android.arouter.launcher.ARouter
import com.gaea.viewModel.SearchViewModel
import com.luck.picture.lib.entity.LocalMedia
import com.pocket.doraemon.SystemBarIconAppearance
import com.pocket.doraemon.statusBarHeight
import com.pocket.doraemon.systemBarAppearance
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkScanAddBookInfoBinding
import com.sisyphe.framework.dialog.PermissionDescriptionDialog
import com.sisyphe.framework.dialog.PermissionDescriptionDialogHelper
import com.sisyphe.framework.image.loadImage
import com.sisyphe.framework.view.dialog.SelectMediaBottomSheetDialog
import com.sisyphe.framework.workmanager.viewModel.FileOperatorViewModel
import com.sisyphe.gaea.entity.BannerMediaEntity
import com.sisyphe.gaea.pojo.request.AddISBNRequest
import com.sisyphe.im.utils.camera
import com.sisyphe.im.utils.gallery
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import java.io.File
import java.io.Serializable
import javax.inject.Inject

@Route(path = Router.ActivityScope.scanAddBookInfoActivity, name = "补充图书资料")
@AndroidEntryPoint
class ScanAddBookInfoActivity : AppCompatActivity() {
    lateinit var binding: LibFrameworkScanAddBookInfoBinding

    @Autowired(name = CommonConstant.BundleKey.SCAN_ISBN)
    @JvmField
    var scanIsbn: String? = ""

    @Inject
    lateinit var fileOperationViewModel: FileOperatorViewModel

    private val searchResultViewModel: SearchViewModel by viewModels()

    private var coverImageUrl: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = LibFrameworkScanAddBookInfoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ARouter.getInstance().inject(this)

        systemBarAppearance {
            systemWindowFits(true)
            statusBarIconAppearance(SystemBarIconAppearance.BLACK)
            navigationBarColor(Color.WHITE)
        }

        //让出状态栏高度
        binding.libFrameworkScanAddBookInfoTitleBar.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }
        binding.libFrameworkScanAddBookInfoTitleMock.apply {
            layoutParams = (this.layoutParams as ConstraintLayout.LayoutParams).apply {
                setMargins(0, statusBarHeight(), 0, 0)
            }
        }

        binding.libFrameworkScanAddBookInfoCoverAdd.setRepeatClickListener {
            if (coverImageUrl?.isNotEmpty() == true) {
                // 大图预览
                val picList: MutableList<BannerMediaEntity> = mutableListOf()
                picList.add(BannerMediaEntity(coverImageUrl, 2))
                ARouter.getInstance()
                    .build(Router.ActivityScope.showPic)
                    .withBundle(
                        CommonConstant.BundleKey.SHOW_PIC_LIST,
                        Bundle().apply { putSerializable("picList", picList as Serializable) })
                    .withTransition(
                        R.anim.lib_framework_scale_enter_anim,
                        R.anim.lib_framework_scale_exit_anim
                    )
                    .navigation()
            } else {
                //选择或者唤起照相机
                showSelectPhoto()
            }
        }
        binding.libFrameworkScanAddBookInfoTitleBarBack.setRepeatClickListener {
            finish()
        }

        binding.libFrameworkScanAddBookInfoCoverDel.setRepeatClickListener {
            binding.libFrameworkScanAddBookInfoCoverAdd.setImageResource(R.mipmap.lib_framework_scan_add_book_info_add_cover)
            binding.libFrameworkScanAddBookInfoCoverDel.visibility = View.GONE
            coverImageUrl = null
        }

        binding.libFrameworkScanAddBookInfoCommit.setRepeatClickListener {
            // 提交数据
            val isbnCheck = checkVerification(
                binding.libFrameworkScanAddBookInfoIsbnInput,
                binding.libFrameworkScanAddBookInfoIsbnNotify,
                "你还未输入ISBN条码"
            )
            val bookNameCheck = checkVerification(
                binding.libFrameworkScanAddBookInfoNameInput,
                binding.libFrameworkScanAddBookInfoNameNotify,
                "你还未输入图书名称"
            )
            val authorCheck = checkVerification(
                binding.libFrameworkScanAddBookInfoAuthorInput,
                binding.libFrameworkScanAddBookInfoAuthorNotify,
                "你还未输入图书作者"
            )
            val coverCheck = checkCoverVerification(
                binding.libFrameworkScanAddBookInfoCoverAdd,
                binding.libFrameworkScanAddBookInfoCoverDel,
                binding.libFrameworkScanAddBookInfoCoverNotify
            )

            if (isbnCheck && bookNameCheck && authorCheck && coverCheck) {
                // 提交请求
                requestAddISBN(
                    isbnVal = binding.libFrameworkScanAddBookInfoIsbnInput.text.toString(),
                    bookName = binding.libFrameworkScanAddBookInfoNameInput.text.toString(),
                    authorName = binding.libFrameworkScanAddBookInfoAuthorInput.text.toString(),
                    coverImageUrl = coverImageUrl ?: ""
                )
            }
        }

        binding.libFrameworkScanAddBookInfoIsbnInput.setText(scanIsbn)
        if (scanIsbn?.isNotEmpty() == true) {
            binding.libFrameworkScanAddBookInfoIsbnEditorDel.visibility = View.VISIBLE
        }

        checkInputDel(
            editText = binding.libFrameworkScanAddBookInfoIsbnInput,
            delView = binding.libFrameworkScanAddBookInfoIsbnEditorDel
        )
        checkInputDel(
            editText = binding.libFrameworkScanAddBookInfoNameInput,
            delView = binding.libFrameworkScanAddBookInfoNameEditorDel
        )
        checkInputDel(
            editText = binding.libFrameworkScanAddBookInfoAuthorInput,
            delView = binding.libFrameworkScanAddBookInfoAuthorEditorDel
        )
    }

    private fun uploadFile(selectList: ArrayList<LocalMedia>) {
        binding.libFrameworkScanAddBookInfoCoverAddLoading.visibility = View.VISIBLE
        val picturePath = selectList[0].realPath

        fileOperationViewModel.uploadFile2UnLogin(File(picturePath)).observe(this) {
            coverImageUrl = it.response?.data?.url
            if (true == coverImageUrl?.isNotEmpty()) {
                binding.libFrameworkScanAddBookInfoCoverAdd.loadImage(
                    url = coverImageUrl ?: "",
                    errorResource = R.mipmap.lib_framework_pld_product,
                    placeResource = R.mipmap.lib_framework_pld_product,
                    radius = 4,
                )

                binding.libFrameworkScanAddBookInfoCoverDel.visibility = View.VISIBLE
                binding.libFrameworkScanAddBookInfoCoverNotify.text = ""
                binding.libFrameworkScanAddBookInfoCoverAddLoading.visibility = View.GONE
            } else {
                toast(it.errorResponse?.errorMessage)
                binding.libFrameworkScanAddBookInfoCoverAddLoading.visibility = View.GONE
            }
        }
    }

    private fun showSelectPhoto() {
        SelectMediaBottomSheetDialog(
            takePhotoBlock = {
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
            },
            choosePhotoBlock = {
                if (PackageManager.PERMISSION_GRANTED == ContextCompat.checkSelfPermission(this, Manifest.permission.WRITE_EXTERNAL_STORAGE)) {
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
        ).showNow(supportFragmentManager, "SelectMediaBottomSheetDialog")
    }

    private fun requestAddISBN(
        isbnVal: String,
        bookName: String,
        authorName: String,
        coverImageUrl: String
    ) {
        searchResultViewModel.addISBN(
            AddISBNRequest(
                isbn = isbnVal,
                author = authorName,
                goodsName = bookName,
                pic = coverImageUrl
            )
        ).observe(this) {
            if (it.response != null) {
                ARouter.getInstance().build(Router.ActivityScope.scanAddBookInfoSuccessActivity)
                    .navigation()
                finish()
            } else {
                toast(it.errorResponse?.errorMessage)
            }
        }
    }

    /**
     * 校验文案
     */
    private fun checkVerification(
        editText: EditText,
        notifyText: TextView,
        notify: String?
    ): Boolean {
        val inputVal = editText.text.toString()
        return when {
            inputVal.isNotEmpty() -> {
                editText.setBackgroundResource(R.drawable.lib_framework_shape_gray_corner_stroke)
                notifyText.visibility = View.INVISIBLE
                true
            }

            else -> {
                editText.setBackgroundResource(R.drawable.lib_framework_shape_gray_corner_red_stroke)
                notifyText.visibility = View.VISIBLE

                notifyText.text = notify
                false
            }
        }
    }

    /***
     * 校验封面
     */
    private fun checkCoverVerification(
        imageView: ImageView,
        delView: ImageView,
        notifyView: TextView
    ): Boolean {
        return when {
            coverImageUrl.isNullOrEmpty() -> {
                imageView.setImageResource(R.mipmap.lib_framework_scan_add_book_info_add_cover_red)
                notifyView.text = "你还未添加封面图"
                delView.visibility = View.GONE
                false
            }

            else -> {
                true
            }
        }
    }

    /**
     * 判断是否展示输入删除按钮
     */
    private fun checkInputDel(editText: EditText, delView: ImageView) {
        editText.addTextChangedListener(onTextChanged = { _, _, _, _ ->
            if (editText.text.toString().isNotEmpty()) {
                delView.visibility = View.VISIBLE
            } else {
                delView.visibility = View.GONE
            }
        })
        delView.setRepeatClickListener {
            editText.setText("")
        }
    }
}