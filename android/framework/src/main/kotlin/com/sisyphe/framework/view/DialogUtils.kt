package com.sisyphe.framework.view

import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.TextUtils
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowManager
import androidx.annotation.StyleRes
import androidx.appcompat.widget.AppCompatTextView
import androidx.fragment.app.FragmentManager
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogActivityInsufficientBinding
import com.sisyphe.framework.databinding.LibFrameworkDialogPhotoCameraBinding
import com.sisyphe.framework.databinding.LibFrameworkDialogWheelTimeBinding
import com.sisyphe.framework.databinding.LibFrameworkLayoutSisypheFragmentDialogBinding
import com.sisyphe.framework.view.datepicker.PickerView
import com.sisyphe.toolkit.roundPx
import java.util.Calendar

/**
 *        ********************************
 *        *           titleStr           *
 *        ********************************
 *        *                              *
 *        *          contentStr          *
 *        *                              *
 *        ********************************
 *        *   cancelStr  *   confirmStr  *
 *        ********************************
 */
fun showNormalDialog(
    /**
     * 标题-可隐藏
     */
    titleStr: String? = null,
    /**
     * 内容-必传
     */
    contentStr: String? = null,
    /**
     * 取消文案-可隐藏
     */
    cancelStr: String? = null,
    /**
     * 确认文案-默认为"确认"
     */
    confirmStr: String? = "确认",
    cancelAble: Boolean? = true,
    @StyleRes animStyle: Int? = R.style.lib_framework_theme_dialog_scale_animation,
    mFragmentManager: FragmentManager,

    /**
     * 内容
     */
    contentSpannableStr: SpannableStringBuilder? = null,
    block: ((Boolean) -> Unit)? = null,
) {
    showBaseDialog(
        titleStr = titleStr,
        contentStr = contentStr,
        contentSpannableStr = contentSpannableStr,
        cancelStr = cancelStr,
        confirmStr = confirmStr,
        cancelAble = cancelAble,
        animStyle = animStyle,
        mFragmentManager = mFragmentManager,
        block = block
    )
}

fun showBaseDialog(
    /**
     * 标题-可隐藏
     */
    titleStr: String? = null,
    /**
     * 内容
     */
    contentStr: String? = null,
    /**
     * 内容
     */
    contentSpannableStr: SpannableStringBuilder? = null,
    /**
     * 内容是否居中显示
     */
    contentGravity: Int? = null,
    /**
     * 取消文案-可隐藏
     */
    cancelStr: String? = null,
    /**
     * 确认文案-默认为"确认"
     */
    confirmStr: String? = "确认",
    cancelAble: Boolean? = true,
    @StyleRes animStyle: Int? = R.style.lib_framework_theme_dialog_scale_animation,
    mFragmentManager: FragmentManager,
    block: ((Boolean) -> Unit)? = null,
) {
    var isBackBlock = false
    SisypheFragmentDialog(
        null, isCanceledOnTouchOutside = cancelAble == true
    ) { _, mView, mDialog ->
        val dBinding = LibFrameworkLayoutSisypheFragmentDialogBinding.bind(mView)
        if (contentGravity != null) {
            dBinding.libFrameworkLayoutSisypheFragmentDialogTitleContainer.visibility = View.VISIBLE
            dBinding.libFrameworkLayoutSisypheFragmentDialogTitle.text = titleStr
            dBinding.libFrameworkLayoutSisypheFragmentDialogSubTitle.apply {
                setPadding(16f.roundPx(), 16f.roundPx(), 16f.roundPx(), 16f.roundPx())
                textSize = 14f
                setTextColor(Color.parseColor("#7A7A7A"))
                gravity = contentGravity
            }
        } else if (titleStr.isNullOrEmpty()) {
            dBinding.libFrameworkLayoutSisypheFragmentDialogTitleContainer.visibility = View.GONE
            dBinding.libFrameworkLayoutSisypheFragmentDialogSubTitle.apply {
                setPadding(16f.roundPx(), 32f.roundPx(), 16f.roundPx(), 32f.roundPx())
                textSize = 16f
                setTextColor(Color.parseColor("#333333"))
                gravity = Gravity.CENTER
            }
        } else {
            dBinding.libFrameworkLayoutSisypheFragmentDialogTitleContainer.visibility = View.VISIBLE
            dBinding.libFrameworkLayoutSisypheFragmentDialogTitle.text = titleStr
            dBinding.libFrameworkLayoutSisypheFragmentDialogSubTitle.apply {
                setPadding(16f.roundPx(), 16f.roundPx(), 16f.roundPx(), 16f.roundPx())
                textSize = 14f
                setTextColor(Color.parseColor("#7A7A7A"))
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
            }
        }

        dBinding.libFrameworkLayoutSisypheFragmentDialogCancelButtonContainer.visibility =
            if (cancelStr.isNullOrEmpty()) {
                View.GONE
            } else {
                View.VISIBLE
            }
        contentStr?.let { str ->
            dBinding.libFrameworkLayoutSisypheFragmentDialogSubTitle.text = str
        } ?: contentSpannableStr?.let { spannableStr ->
            dBinding.libFrameworkLayoutSisypheFragmentDialogSubTitle.apply {
                text = spannableStr
            }
        }

        dBinding.libFrameworkLayoutSisypheFragmentDialogCancelButton.apply {
            text = cancelStr
            setRepeatClickListener {
                isBackBlock = true
                block?.invoke(false)
                mDialog.dismiss()
            }
        }
        dBinding.libFrameworkLayoutSisypheFragmentDialogSureButton.apply {
            text = confirmStr
            setRepeatClickListener {
                isBackBlock = true
                block?.invoke(true)
                mDialog.dismiss()
            }
        }

        val window: Window? = mDialog.dialog?.window
        animStyle?.let { window?.setWindowAnimations(it) }
    }.apply {
        setOnDismissBlock {
            if (!isBackBlock) {
                block?.invoke(false)
            }
        }
    }.open(mFragmentManager)
}

/**
 * 显示活动参数次数不足弹窗
 */
fun showActivityInsufficient(
    hintList: MutableList<String>,
    mFragmentManager: FragmentManager,
    @StyleRes animStyle: Int? = R.style.lib_framework_theme_dialog_scale_animation,
    block: ((Boolean) -> Unit)? = null,
) {
    SisypheFragmentDialog(
        null,
        layoutRes = R.layout.lib_framework_dialog_activity_insufficient,
        isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibFrameworkDialogActivityInsufficientBinding.bind(mView)

        val mAdapter = object : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

            override fun onCreateViewHolder(
                parent: ViewGroup, viewType: Int
            ): RecyclerView.ViewHolder {
                val contentView = AppCompatTextView(parent.context)
                contentView.apply {
                    setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                    setTextColor(Color.parseColor("#7A7A7A"))
                }
                return MyViewHolder(contentView)
            }

            override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
                val item = hintList[position]
                if (holder is MyViewHolder) {
                    holder.contentView.apply {
                        text = item
                        setPadding(
                            12f.roundPx(), if (position == 0) {
                                16f.roundPx()
                            } else {
                                0
                            }, 12f.roundPx(), if (position == (itemCount - 1)) {
                                16f.roundPx()
                            } else {
                                12f.roundPx()
                            }
                        )
                    }
                }
            }

            override fun getItemCount(): Int {
                return hintList.size
            }

            inner class MyViewHolder(val contentView: AppCompatTextView) :
                RecyclerView.ViewHolder(contentView)

        }

        binding.libFrameworkDialogActivityInsufficientContent.apply {
            layoutManager = LinearLayoutManager(context, RecyclerView.VERTICAL, false)
            adapter = mAdapter
            isScrollbarFadingEnabled = true
            scrollBarFadeDuration = 0
        }
        binding.libFrameworkDialogActivityInsufficientCancelButton.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(false)
            }
        }
        binding.libFrameworkDialogActivityInsufficientSureButton.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(true)
            }
        }
        val window: Window? = mDialog.dialog?.window
        animStyle?.let { window?.setWindowAnimations(it) }
    }.open(mFragmentManager)
}

/**
 * 显示选择照片
 */
fun showPhotoCameraDialog(
    mFragmentManager: FragmentManager,
    block: ((ClickType) -> Unit)? = null,
) {
    SisypheFragmentDialog(
        null,
        layoutRes = R.layout.lib_framework_dialog_photo_camera,
        isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibFrameworkDialogPhotoCameraBinding.bind(mView)

        binding.libFrameworkDialogPhotoCameraOne.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(ClickType.TYPE_CAMERA)
            }
        }
        binding.libFrameworkDialogPhotoCameraTwo.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(ClickType.TYPE_PHOTO)
            }
        }
        binding.libFrameworkDialogPhotoCameraThree.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(ClickType.TYPE_CANCEL)
            }
        }
        mDialog.dialog?.window?.apply {
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
            val windowParams = attributes
            windowParams.gravity = Gravity.BOTTOM
            windowParams.width = WindowManager.LayoutParams.MATCH_PARENT
            windowParams.height = WindowManager.LayoutParams.WRAP_CONTENT
            attributes = windowParams
            setWindowAnimations(R.style.lib_framework_theme_dialog_up_animation)
        }
    }.open(mFragmentManager)
}

enum class ClickType(val describe: String) {
    TYPE_CAMERA("拍照"), TYPE_PHOTO("相册"), TYPE_CANCEL("取消"), TYPE_CONFIRM("确定"),
}


/**
 * 显示选择时间（年）
 */
fun showWheelTimeDialog(
    mFragmentManager: FragmentManager,
    selectYear: String?,
    block: ((ClickType, String?) -> Unit)? = null,
) {
    SisypheFragmentDialog(
        null, layoutRes = R.layout.lib_framework_dialog_wheel_time, isCanceledOnTouchOutside = true
    ) { _, mView, mDialog ->
        val binding = LibFrameworkDialogWheelTimeBinding.bind(mView)

        val mYearUnits: MutableList<String> = ArrayList()
        val calendar = Calendar.getInstance()
        val mSelectedTime: Calendar = calendar
        for (i in 2021..calendar.weekYear) {
            mYearUnits.add(i.toString())
        }

        binding.libFrameworkDialogWheelTimeCancel.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(ClickType.TYPE_CANCEL, null)
            }
        }
        binding.libFrameworkDialogWheelTimeConfirm.apply {
            setRepeatClickListener {
                mDialog.dismiss()
                block?.invoke(ClickType.TYPE_CONFIRM, mSelectedTime.weekYear.toString())
            }
        }
        binding.libFrameworkDialogWheelTimePickerYear.apply {
            val selectedYearPosition = mYearUnits.indexOf(selectYear ?: mSelectedTime[Calendar.YEAR].toString())
            setDataList(mYearUnits)
            setDataLabel("年")
            setSelected(selectedYearPosition)

            setOnSelectListener(object : PickerView.OnSelectListener {
                override fun onSelect(view: View?, selected: String?) {
                    if (view == null || TextUtils.isEmpty(selected)) return
                    val timeUnit: Int = try {
                        selected?.toInt() ?: 0
                    } catch (ignored: Throwable) {
                        return
                    }
                    mSelectedTime[Calendar.YEAR] = timeUnit
                }
            })
        }
        mDialog.dialog?.window?.apply {
            setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_HIDDEN)
            val windowParams = attributes
            windowParams.gravity = Gravity.BOTTOM
            windowParams.width = WindowManager.LayoutParams.MATCH_PARENT
            windowParams.height = WindowManager.LayoutParams.WRAP_CONTENT
            attributes = windowParams
            setWindowAnimations(R.style.lib_framework_theme_dialog_up_animation)
        }
    }.open(mFragmentManager)

}