package com.sisyphe.mirror.dialog

import android.content.DialogInterface
import android.os.Bundle
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.Animation
import android.view.animation.TranslateAnimation
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import com.gaea.viewModel.MirrorViewModel
import com.gaea.viewModel.WorkManagerViewModel
import com.sisyphe.framework.IMirrorDialogGlue
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.mirror.view.SelectCityView
import com.sisyphe.mirror.view.SelectStoreView
import com.sisyphe.mobile.databinding.LibMirrorDialogSelectStoreFrameBinding
import dagger.hilt.android.AndroidEntryPoint

/**
 * 选择门店框架
 */
@AndroidEntryPoint
class SelectStoreFrameDialog(
    private val configBean: IMirrorDialogGlue.ConfigBean?,
    private val blockBean: IMirrorDialogGlue.BlockBean?,
    private val clickBlock: (IMirrorDialogGlue.ConfigBean) -> Unit = {}
) : BaseDialogFragment() {

    private var binding: LibMirrorDialogSelectStoreFrameBinding? = null

    private val mirrorViewModel: MirrorViewModel by viewModels()

    private val workerManagerViewModel: WorkManagerViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibMirrorDialogSelectStoreFrameBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        initView()

        dialog?.setOnKeyListener { dialog, keyCode, event ->
            if (keyCode == KeyEvent.KEYCODE_BACK && event.action == KeyEvent.ACTION_UP) {
                if (configBean?.comeFromInfo == 5) {
                    dialog.dismiss()
                } else {
                    if (binding?.libMirrorDialogSelectStoreFrameCity?.visibility == View.VISIBLE) {
                        hideCityView {
                            binding?.libMirrorDialogSelectStoreFrameStore?.onResume()
                        }
                    } else {
                        dialog.dismiss()
                    }
                }
            }
            keyCode == KeyEvent.KEYCODE_BACK
        }

    }

    override fun onResume() {
        super.onResume()
        binding?.libMirrorDialogSelectStoreFrameStore?.onResume()
        binding?.libMirrorDialogSelectStoreFrameCity?.onResume()
    }

    private fun initView() {
        if (configBean?.comeFromInfo == 5) {
            binding?.libMirrorDialogSelectStoreFrameStore?.visibility = View.VISIBLE
            binding?.libMirrorDialogSelectStoreFrameCity?.visibility = View.VISIBLE
        } else {
            binding?.libMirrorDialogSelectStoreFrameStore?.visibility = View.VISIBLE
            binding?.libMirrorDialogSelectStoreFrameCity?.visibility = View.GONE
        }
        binding?.libMirrorDialogSelectStoreFrameStore?.apply {
            setOnStoreItemClickListener { blockType, configBean ->
                when (blockType) {
                    SelectStoreView.BlockType.TYPE_BACK -> {
                        dismiss()
                    }

                    SelectStoreView.BlockType.TYPE_RESULT -> {
                        if (configBean != null) {
                            clickBlock.invoke(configBean)
                            blockBean?.cityCallback?.invoke(configBean)
                        }
                        dismiss()
                    }

                    SelectStoreView.BlockType.TYPE_SELECT_CITY -> {
                        binding?.libMirrorDialogSelectStoreFrameCity?.apply {
                            showCityView()
                        }
                    }
                }
            }
            bindData(configBean = configBean, mirrorViewModel = mirrorViewModel, blockBean = blockBean)
        }

        binding?.libMirrorDialogSelectStoreFrameCity?.apply {
            bindData(workerManagerViewModel, configBean)
            setOnCityItemClickListener { blockType, cityBean ->
                when (blockType) {
                    SelectCityView.BlockType.TYPE_BACK -> {
                        if (configBean?.comeFromInfo == 5) {
                            dismiss()
                        } else {
                            hideCityView {
                                binding?.libMirrorDialogSelectStoreFrameStore?.onResume()
                            }
                        }
                    }

                    SelectCityView.BlockType.TYPE_RESULT -> {
                        if (cityBean != null) {
                            if (configBean != null && configBean.comeFromInfo == 5) {
                                configBean.cityBean = cityBean
                                blockBean?.cityCallback?.invoke(configBean)

                                dismiss()
                            } else {
                                hideCityView {
                                    binding?.libMirrorDialogSelectStoreFrameStore?.setSelectCity(cityBean)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    fun open(fm: FragmentManager) {
        show(fm, "${SelectStoreFrameDialog::class.simpleName}_${System.currentTimeMillis()}")
    }

    /**
     * 显示城市布局
     */
    private fun showCityView() {
        binding?.libMirrorDialogSelectStoreFrameCity?.apply {
            if (!isShown) {
                visibility = View.VISIBLE
                val fromXDelta = com.pocket.doraemon.screenWidth.toFloat()
                startAnimation(TranslateAnimation(fromXDelta, 0f, 0f, 0f).apply {
                    duration = 260L
                    setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationStart(animation: Animation?) {
                            visibility = View.VISIBLE
                            setTopVisibility(View.INVISIBLE)
                        }

                        override fun onAnimationEnd(animation: Animation?) {
                            setTopVisibility(View.VISIBLE)
                        }

                        override fun onAnimationRepeat(animation: Animation?) {
                        }
                    })
                })
            }
        }
    }

    /**
     * 隐藏城市布局
     */
    private fun hideCityView(endBack: () -> Unit) {
        binding?.libMirrorDialogSelectStoreFrameCity?.apply {
            if (isShown) {
                val fromXDelta = com.pocket.doraemon.screenWidth.toFloat()
                startAnimation(TranslateAnimation(0f, fromXDelta, 0f, 0f).apply {
                    duration = 300L
                    setAnimationListener(object : Animation.AnimationListener {
                        override fun onAnimationStart(animation: Animation?) {
                            setTopVisibility(View.INVISIBLE)
                        }

                        override fun onAnimationEnd(animation: Animation?) {
                            binding?.libMirrorDialogSelectStoreFrameCity?.visibility = View.GONE
                            endBack.invoke()
                        }

                        override fun onAnimationRepeat(animation: Animation?) {
                        }
                    })
                })
            }
        }
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        blockBean?.storeCallback?.invoke(IMirrorDialogGlue.BackBean(isDismiss = true))
    }
}