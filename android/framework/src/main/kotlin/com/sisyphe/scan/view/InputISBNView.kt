package com.sisyphe.scan.view

import android.content.Context
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.View
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import com.alibaba.android.arouter.launcher.ARouter
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkDialogIsbnInputViewBinding
import com.sisyphe.scan.enumcomm.ScanType
import com.sisyphe.toolkit.CommonConstant
import com.sisyphe.toolkit.Router

/**
 * 手动输入ISBN
 */
class InputISBNView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = -1,
    val fragment: Fragment,
    var block: (type: ScanType, result: String) -> Unit
) : ConstraintLayout(context, attrs, defStyleAttr) {

    private val binding =
        LibFrameworkDialogIsbnInputViewBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        //切换成扫描
        binding.libFrameworkDialogIsbnInputSwitchModelScan.setRepeatClickListener {
            block.invoke(ScanType.SWITCH_SCAN, "")
        }

        binding.libFrameworkDialogIsbnInputNotifyClose.setRepeatClickListener {
            binding.libFrameworkDialogIsbnInputNotifyBar.visibility = View.GONE
        }



        binding.libFrameworkDialogIsbnInputNotifyAdd.setRepeatClickListener {
            val isbnVal = binding.libFrameworkDialogIsbnInputEditor.text.toString()
            ARouter.getInstance().build(Router.ActivityScope.scanAddBookInfoActivity)
                .withString(CommonConstant.BundleKey.SCAN_ISBN, isbnVal)
                .navigation()
        }

        binding.libFrameworkDialogIsbnInputEditor.addTextChangedListener(onTextChanged = { _, _, _, _ ->
            binding.libFrameworkDialogIsbnInputEditorBar.setBackgroundResource(R.drawable.lib_framework_scan_shape_gray_corner_stroke)
        })


        binding.libFrameworkDialogIsbnInputCommit.setRepeatClickListener {
            val isbnVal = binding.libFrameworkDialogIsbnInputEditor.text.toString()
            if (isbnVal.isEmpty()) {
                binding.libFrameworkDialogIsbnInputNotifyAddBar.visibility = View.GONE
                binding.libFrameworkDialogIsbnInputNotifyBar.visibility = View.VISIBLE
                binding.libFrameworkDialogIsbnInputNotifyDesc.text = "你还未输入ISBN条码"
                binding.libFrameworkDialogIsbnInputEditorBar.setBackgroundResource(R.drawable.lib_framework_scan_shape_red_corner_stroke)
            } else {
                block.invoke(ScanType.SEARCH, isbnVal)
            }
        }
    }


    fun showNotifyAddBar() {
        binding.libFrameworkDialogIsbnInputNotifyAddBar.visibility = View.VISIBLE
        binding.libFrameworkDialogIsbnInputNotifyBar.visibility = View.VISIBLE
        binding.libFrameworkDialogIsbnInputNotifyDesc.text = "暂未收录该图书，可尝试输入其它条码"
    }


    /**
     * 收到添加书籍成功的通知操作
     */
    fun addBookSuccessEvent() {
        binding.libFrameworkDialogIsbnInputEditor.setText("")
        binding.libFrameworkDialogIsbnInputNotifyBar.visibility = View.GONE
    }


    fun getBinding(): LibFrameworkDialogIsbnInputViewBinding {
        return binding
    }
}