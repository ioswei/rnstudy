package com.sisyphe.user.fragment

import android.os.Bundle
import android.text.TextUtils
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import com.alibaba.android.arouter.launcher.ARouter
import com.pocket.doraemon.screenHeight
import com.pocket.doraemon.screenWidth
import com.sisyphe.framework.event.DownloadSuccessEvent
import com.sisyphe.framework.utils.InstallUtils
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.toolkit.roundPx
import com.sisyphe.mobile.databinding.LibUserDialogUpdateBinding
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe
import org.greenrobot.eventbus.ThreadMode

/**
 * 更新弹窗
 */
open class UpdateDialogFragment(
    private val version: String = "",
    private val title: String = "",
    private val description: String = "",
    private val updateType: Int = 1
) : BaseDialogFragment() {

    protected var onDialogListener: OnDialogListener? = null

    protected var binding: LibUserDialogUpdateBinding? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        EventBus.getDefault().register(this)
        ARouter.getInstance().inject(this)
    }

    @Subscribe(threadMode = ThreadMode.MAIN)
    fun onEvent(downloadSuccessEvent: DownloadSuccessEvent?) {
        if (null != downloadSuccessEvent && !TextUtils.isEmpty(downloadSuccessEvent.path)) {
            binding?.libUserFragmentDialogUpdateTitle?.text = title.ifEmpty { "发现新版本" }
            binding?.libUserFragmentDialogUpdateProgressBar?.visibility = View.GONE
            binding?.libUserFragmentDialogUpdateInstallButton?.apply {
                visibility = View.VISIBLE
                setOnClickListener {
                    InstallUtils.installAPK(activity, downloadSuccessEvent.path, "sisyphe.apk")
                }
            }
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibUserDialogUpdateBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libUserFragmentDialogUpdateVersion?.text = String.format("V%s", version)
        binding?.libUserFragmentDialogUpdateDescription?.text = description
        if (3 == updateType) {
            // 强更,点击升级不关闭当前弹窗
            binding?.libUserFragmentDialogUpdateInstallButton?.visibility = View.GONE
            binding?.libUserFragmentDialogUpdateCloseButton?.visibility = View.GONE
            binding?.libUserFragmentDialogUpdateSureButton?.setOnClickListener {
                when (onDialogListener?.onSure(false)) {
                    OnDialogListener.OpenType.EXTERNAL -> {

                    }

                    OnDialogListener.OpenType.INTERNAL -> {
                        binding?.libUserFragmentDialogUpdateProgressBar?.visibility = View.VISIBLE
                        it.visibility = View.GONE
                    }

                    else -> {}
                }
            }
        } else {
            binding?.libUserFragmentDialogUpdateCloseButton?.setOnClickListener {
                dismiss()
                onDialogListener?.cancel()
            }
            binding?.libUserFragmentDialogUpdateSureButton?.setOnClickListener {
                dismiss()
                onDialogListener?.onSure(true)
            }
        }
    }

    override fun onDestroy() {
        EventBus.getDefault().unregister(this)
        super.onDestroy()
    }

    override fun getWidth(): Int {
        return screenWidth - 76f.roundPx()
    }

    override fun getHeight(): Int {
        return (screenHeight * 0.6158f).toInt()
    }

    override fun getGravity(): Int {
        return Gravity.CENTER
    }

    override fun getCanceledOnTouchOutside(): Boolean {
        return false
    }

    override fun getCancelable(): Boolean {
        return false
    }

    fun open(fragmentManager: FragmentManager, onDialogListener: OnDialogListener?) {
        this.onDialogListener = onDialogListener
        show(fragmentManager, UpdateDialogFragment::class.simpleName)
    }

    interface OnDialogListener {

        fun onSure(isDismiss: Boolean): OpenType

        fun cancel()

        enum class OpenType {
            INTERNAL,
            EXTERNAL
        }
    }
}