package com.sisyphe.framework.dialog

import android.os.Bundle
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogPermissionDescriptionBinding
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.toolkit.computeTextLen

/**
 * 授权说明提示
 *
 * @param title 提示标题
 * @param content 提示内容
 * @param clickBlock 点击回调 0取消 1确认
 */
class PermissionDescriptionDialog(
    private val permissionType: Int? = null,
    private val title: String,
    private val content: String,
    private val clickBlock: (type: Int) -> Unit = {}
) : BaseDialogFragment() {

    private var binding: LibFrameworkDialogPermissionDescriptionBinding? = null

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibFrameworkDialogPermissionDescriptionBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        initData()
    }

    private fun initData() {
        binding?.libFrameworkDialogPermissionDescriptionTitle?.text = getTitle()
        binding?.libFrameworkDialogPermissionDescriptionContent?.apply {
            text = getContent()
            val contentWidth = computeTextLen(getContent())
            gravity = if (contentWidth > measuredWidth) {
                Gravity.LEFT
            } else {
                Gravity.CENTER
            }
        }
        binding?.libFrameworkDialogPermissionDescriptionCancel?.setRepeatClickListener {
            clickBlock.invoke(0)
            this.dismiss()
        }
        binding?.libFrameworkDialogPermissionDescriptionAllow?.setRepeatClickListener {
            clickBlock.invoke(1)
            this.dismiss()
        }
    }

    private fun getTitle(): String {
        return when (permissionType) {
            CUSTOM_TYPE -> title
            NOTICE_TYPE -> "“西西弗”想给您发送通知"
            LOCATION_TYPE -> "“西西弗”想访问您的位置信息"
            CAMERA_TYPE -> "“西西弗”想访问您的相机"
            PHOTO_TYPE -> "“西西弗”想访问您的系统存储权"
            MIKE_TYPE -> "“西西弗”想访问您的麦克风"
            PHONE_TYPE -> "“西西弗”想访问您的电话"
            CALENDAR_TYPE -> "“西西弗”想访问您的日历"
            else -> title
        }
    }

    private fun getContent(): String {
        return when (permissionType) {
            CUSTOM_TYPE -> content
            NOTICE_TYPE -> "开启通知，可第一时间获取订单消息、优质内容等重要通知"
            LOCATION_TYPE -> "获取周边门店及文化活动需要访问您的位置"
            CAMERA_TYPE -> "扫码查书、OCR识别、拍照、客服反馈等需要访问相机"
            PHOTO_TYPE -> "修改头像、保存图片、客服反馈需要访问系统存储权限"
            MIKE_TYPE -> "拍摄视频需要访问麦克风来录音"
            PHONE_TYPE -> "用于快捷拨打西西弗门店、客服电话"
            CALENDAR_TYPE -> "允许后西西弗将在商品预约等功能中使用您的日历权限，用于预约开始提醒"
            else -> content
        }
    }

    companion object {
        // 自定义类型
        const val CUSTOM_TYPE = -1

        // 通知类型
        const val NOTICE_TYPE = 0

        // 位置
        const val LOCATION_TYPE = 1

        // 相机
        const val CAMERA_TYPE = 2

        // 照片
        const val PHOTO_TYPE = 3

        // 麦克风
        const val MIKE_TYPE = 4

        // 电话
        const val PHONE_TYPE = 5

        // 日历
        const val CALENDAR_TYPE = 6
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }
}