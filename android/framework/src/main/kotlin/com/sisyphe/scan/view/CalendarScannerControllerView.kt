package com.sisyphe.scan.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.databinding.LibFrameworkLayoutCalendarScannerControllerBinding

class CalendarScannerControllerView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs), OnSceneToggledListener {

    private val binding = LibFrameworkLayoutCalendarScannerControllerBinding.inflate(LayoutInflater.from(context), this, true)

    private lateinit var onControllerPanelClickListener: OnControllerPanelClickListener

    private var scene = OnSceneToggledListener.Scene.TAKE_PHOTO

    init {
        binding.libFrameworkLayoutCalendarScannerControllerReshot.setOnClickListener {
            if (::onControllerPanelClickListener.isInitialized) {
                onControllerPanelClickListener.onClick(OnControllerPanelClickListener.Panel.RESHOT)
            }
        }

        binding.libFrameworkLayoutCalendarScannerControllerShot.setOnClickListener {
            if (::onControllerPanelClickListener.isInitialized) {
                when (scene) {
                    OnSceneToggledListener.Scene.TAKE_PHOTO -> {
                        onControllerPanelClickListener.onClick(OnControllerPanelClickListener.Panel.SHOT)
                    }

                    OnSceneToggledListener.Scene.CROP_PHOTO -> {
                        onControllerPanelClickListener.onClick(OnControllerPanelClickListener.Panel.RECOGNITION)
                    }

                    else -> {}
                }
            }
        }

        binding.libFrameworkLayoutCalendarScannerControllerReset.setOnClickListener {
            if (::onControllerPanelClickListener.isInitialized) {
                when (scene) {
                    OnSceneToggledListener.Scene.TAKE_PHOTO -> {
//                        onControllerPanelClickListener.onClick(OnControllerPanelClickListener.Panel.SHOT)
                    }

                    OnSceneToggledListener.Scene.CROP_PHOTO -> {
                        onControllerPanelClickListener.onClick(OnControllerPanelClickListener.Panel.RESET)
                    }

                    else -> {}
                }
            }
        }
    }

    fun getOnSceneToggledListener() = this

    override fun onToggled(scene: OnSceneToggledListener.Scene) {
        this.scene = scene
        when (scene) {
            OnSceneToggledListener.Scene.TAKE_PHOTO -> {
                binding.libFrameworkLayoutCalendarScannerControllerReshot.visibility = View.VISIBLE
                binding.libFrameworkLayoutCalendarScannerControllerShot.text = "拍摄"
                binding.libFrameworkLayoutCalendarScannerControllerShot.setBackgroundResource(R.drawable.lib_framework_ic_calendar_scanner_shot_layer)
                binding.libFrameworkLayoutCalendarScannerControllerReset.visibility = View.GONE

                binding.libFrameworkLayoutCalendarScannerControllerShot.setOnTouchListener { v, event ->
                    if (MotionEvent.ACTION_DOWN == event.action) {
                        binding.libFrameworkLayoutCalendarScannerControllerShot.scaleX = .9f
                        binding.libFrameworkLayoutCalendarScannerControllerShot.scaleY = .9f
                    } else if (MotionEvent.ACTION_UP == event.action) {
                        binding.libFrameworkLayoutCalendarScannerControllerShot.scaleX = 1f
                        binding.libFrameworkLayoutCalendarScannerControllerShot.scaleY = 1f
                    }
                    super.onTouchEvent(event)
                }
            }

            OnSceneToggledListener.Scene.CROP_PHOTO -> {
                binding.libFrameworkLayoutCalendarScannerControllerReshot.visibility = View.VISIBLE
                binding.libFrameworkLayoutCalendarScannerControllerShot.text = "识别"
                binding.libFrameworkLayoutCalendarScannerControllerShot.setBackgroundResource(R.drawable.lib_framework_ic_calendar_scanner_shot_layer)
                binding.libFrameworkLayoutCalendarScannerControllerReset.visibility = View.VISIBLE
            }

            OnSceneToggledListener.Scene.FAILURE_TIPS -> {
                binding.libFrameworkLayoutCalendarScannerControllerReshot.visibility = View.VISIBLE
                binding.libFrameworkLayoutCalendarScannerControllerShot.setBackgroundResource(R.drawable.lib_framework_ic_calendar_scanner_shot_layer_disable)
                binding.libFrameworkLayoutCalendarScannerControllerReset.visibility = View.GONE
            }

        }
    }

    fun setOnControllerPanelClickListener(onControllerPanelClickListener: OnControllerPanelClickListener) {
        this.onControllerPanelClickListener = onControllerPanelClickListener
    }

}

/**
 * 外部场景切换通知事件
 */
interface OnSceneToggledListener {

    enum class Scene {
        TAKE_PHOTO,
        CROP_PHOTO,
        FAILURE_TIPS,
    }

    fun onToggled(scene: Scene)
}

/**
 * 内部面板按钮点击回调事件
 */
interface OnControllerPanelClickListener {

    fun onClick(panel: Panel)

    enum class Panel {
        RESHOT,
        SHOT,
        RECOGNITION,
        RESET,
    }
}

/**
 * 内部面板按钮高阶函数包装
 */
inline fun CalendarScannerControllerView.setOnControllerPanelClickListener(crossinline onClick: (panel: OnControllerPanelClickListener.Panel) -> Unit) {
    setOnControllerPanelClickListener(object : OnControllerPanelClickListener {
        override fun onClick(panel: OnControllerPanelClickListener.Panel) {
            onClick(panel)
        }
    })
}