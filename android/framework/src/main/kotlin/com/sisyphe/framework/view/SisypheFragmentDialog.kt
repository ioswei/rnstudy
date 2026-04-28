package com.sisyphe.framework.view

import android.content.Context
import android.content.DialogInterface
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import androidx.annotation.LayoutRes
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.sisyphe.framework.R

/**
 * 通用 BottomSheetDialog
 */
class SisypheFragmentDialog<T> @JvmOverloads constructor(
    private val t: T? = null,
    @LayoutRes private val layoutRes: Int? = null,
    private val isCanceledOnTouchOutside: Boolean = true,
    private val onViewCreated: (T?, View, DialogFragment) -> Unit,
) : DialogFragment() {

    private var onResumeBlock: ((Context) -> Unit)? = null

    private var onPauseBlock: ((Context) -> Unit)? = null

    private var onDismissBlock: ((Context) -> Unit)? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        dialog?.window?.requestFeature(Window.FEATURE_NO_TITLE)
        super.onCreate(savedInstanceState)
    }

    override fun onResume() {
        super.onResume()
        context?.let { onResumeBlock?.invoke(it) }
    }

    override fun onPause() {
        super.onPause()
        context?.let { onPauseBlock?.invoke(it) }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        dialog?.window?.apply {
            requestFeature(Window.FEATURE_NO_TITLE)
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
        return if (null != layoutRes) {
            inflater.inflate(layoutRes, container, false)
        } else {
            inflater.inflate(R.layout.lib_framework_layout_sisyphe_fragment_dialog, container, false)
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        onViewCreated.invoke(t, view, this)
    }

    override fun onActivityCreated(savedInstanceState: Bundle?) {
        dialog?.setCanceledOnTouchOutside(isCanceledOnTouchOutside)
        super.onActivityCreated(savedInstanceState)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setLayout(WindowManager.LayoutParams.MATCH_PARENT, WindowManager.LayoutParams.WRAP_CONTENT)
        dialog?.setOnKeyListener(object : DialogInterface.OnKeyListener {
            override fun onKey(dialog: DialogInterface?, keyCode: Int, event: KeyEvent?): Boolean {
                if (keyCode == KeyEvent.KEYCODE_BACK) {
                    return !isCanceledOnTouchOutside
                }
                return false
            }

        })
    }

    override fun onDismiss(dialog: DialogInterface) {
        super.onDismiss(dialog)
        context?.let { onDismissBlock?.invoke(it) }
    }

    fun open(fragmentManager: FragmentManager) {
        show(fragmentManager, SisypheFragmentDialog::class.java.simpleName)
    }

    fun setOnResumeBlock(onResumeBlock: ((Context) -> Unit)? = null) {
        this.onResumeBlock = onResumeBlock
    }

    fun setOnPauseBlock(onPauseBlock: ((Context) -> Unit)? = null) {
        this.onPauseBlock = onPauseBlock
    }

    fun setOnDismissBlock(onDismissBlock: ((Context) -> Unit)? = null) {
        this.onDismissBlock = onDismissBlock
    }

}