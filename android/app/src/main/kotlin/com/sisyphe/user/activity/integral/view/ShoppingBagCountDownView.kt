package com.sisyphe.user.activity.integral.view

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.utils.SoftKeyBoardListener
import com.sisyphe.mobile.databinding.LibUserShoppingBagCountDownViewBinding

/**
 * 兑换袋计数器
 */
class ShoppingBagCountDownView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr), TextWatcher {

    private var onSub: (Int) -> Unit = {}

    private var onAdd: (Int) -> Unit = {}

    private var onActiveEdit: (Int) -> Unit = { _ -> }

    /**
     * 默认为1，最大值和最小值组合使用时，都为0表示无库存
     */
    private var minCount: Int = 1

    /**
     * 默认为-1，表示无限制。当最大值和最小值组合使用时，都为0表示无库存
     */
    private var maxCount: Int = -1


    /**
     * 当前输入方式是否为编辑（1:true为编辑，2:false为加减，默认为回显模式）
     */
    private var currentInputMethod = 0


    private val mHandler by lazy { Handler(Looper.getMainLooper()) }


    /**
     * 超过最大值是否关闭“+”按钮
     */
    private var isMaxAddEnable = true


    private val delayRun = Runnable {

    }

    private val binding: LibUserShoppingBagCountDownViewBinding = LibUserShoppingBagCountDownViewBinding.inflate(LayoutInflater.from(context), this, true)

    init {
        //初始化
        setOnClick()
    }

    fun setOnCounterListener(onSub: (Int) -> Unit = {}, onAdd: (Int) -> Unit = {}, onActiveEdit: (Int) -> Unit = { _ -> }) {
        this.onSub = onSub
        this.onAdd = onAdd
        this.onActiveEdit = onActiveEdit
    }

    /**
     * 无库存
     */
    private fun unStock() {
        binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_new_sub_disable)
        binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_new_add_disable)
    }

    @SuppressLint("ClickableViewAccessibility")
    private fun setOnClick() {
        if (minCount == 0 && maxCount == 0) {
            //无库存
            unStock()
            binding.libFrameworkCountEt.setText("0")
            return
        }

        //点击减号
        binding.libFrameworkSub.setRepeatClickListener {
            var count = getViewVal()
            val actualCount = if (count < minCount) {
                minCount
            } else if (maxCount != -1 && count > maxCount) {
                //加一的目的是为了减一后刚好到标准位置
                maxCount + 1
            } else {
                count
            }
            count = actualCount

            currentInputMethod = 2
            binding.libFrameworkCountEt.isCursorVisible = false

            if (minCount >= count) {
                binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_new_sub_disable)
                Toast.makeText(context, "数量不能再少啦", Toast.LENGTH_SHORT).show()
                setViewVal(count)
                onSub(count)
                return@setRepeatClickListener
            }
            if (count > 1) {
                count--
            }

            if (count <= 1) {
                binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_new_sub_disable)
            }
            setViewVal(count)
            onSub(count)
        }
        binding.libFrameworkAdd.setRepeatClickListener {

            currentInputMethod = 2
            binding.libFrameworkCountEt.isCursorVisible = false
            var count = getViewVal()
            if (maxCount != -1 && maxCount <= count) {
                if (isMaxAddEnable) {
                    binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_new_add_disable)
                } else {
                    binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_new_add_enable)
                }
                Toast.makeText(context, "已达到兑换次数上限", Toast.LENGTH_SHORT).show()
                return@setRepeatClickListener
            }

            count++
            if (binding.libFrameworkCountEt.text == null || "" == binding.libFrameworkCountEt.text.toString()) {
                //这里需要赋值最小值
                count = minCount
            }

            if (count > 1) {
                binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_new_sub_enable)
            }
            setViewVal(count)
            onAdd(count)
        }


        binding.libFrameworkCountEt.setOnTouchListener { v, event ->
            if (event?.action == MotionEvent.ACTION_UP) {
                currentInputMethod = 1
                v.performClick()
            }
            false
        }

        binding.libFrameworkCountEt.setOnClickListener {
            binding.libFrameworkCountEt.isCursorVisible = true
        }
    }


    fun text(count: Int, cannotExceedMaximum: Boolean = false) {
        if (cannotExceedMaximum) {
            if (count > maxCount) {
                setViewVal(maxCount)
            }
        } else {
            setViewVal(count)
        }

        if (count <= 1) {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_new_sub_disable)
        } else {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_new_sub_enable)
        }

        if (count >= maxCount) {
            binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_new_add_disable)
        }

        binding.libFrameworkCountEt.addTextChangedListener(this)
    }


    fun removeAllTextChangedListener() {
        binding.libFrameworkCountEt.removeTextChangedListener(this)
    }


    private fun setViewVal(count: Int) {
        val countVal = if (count < 0) {
            0
        } else {
            count
        }
        binding.libFrameworkCountEt.setText(countVal.toString())
    }

    private fun getViewVal(): Int {
        if (binding.libFrameworkCountEt.text.toString().trim().isEmpty()) {
            return minCount
        }
        return binding.libFrameworkCountEt.text.toString().toInt()
    }

    fun setMax(max: Int) {
        if (max == 0) {
            minCount = 0
            binding.libFrameworkAdd.isEnabled = false
            binding.libFrameworkSub.isEnabled = false
            binding.libFrameworkCountEt.isEnabled = false
        }

        maxCount = max
        formatEtCount()
        if (maxCount == 0 && minCount == 0) {
            binding.libFrameworkAdd.isEnabled = false
            binding.libFrameworkSub.isEnabled = false

            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_new_sub_disable)
            binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_new_add_disable)
        } else {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_new_sub_enable)
            binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_new_add_enable)
            binding.libFrameworkAdd.isEnabled = true
            binding.libFrameworkSub.isEnabled = true
        }
    }


    /**
     * 格式化输入数量，根据最大值和最小值和当前值进行判断并修改
     */
    private fun formatEtCount() {
        val nowCount = if (binding.libFrameworkCountEt.text.toString().isNotEmpty()) {
            binding.libFrameworkCountEt.text.toString().toInt()
        } else {
            0
        }
        if (maxCount > minCount) {
            if (nowCount > maxCount) {
                binding.libFrameworkCountEt.setText(maxCount.toString())
            } else if (nowCount < minCount) {
                binding.libFrameworkCountEt.setText(minCount.toString())
            }
        } else if (maxCount == minCount) {
            if (maxCount != 0) {
                if (nowCount > maxCount || nowCount < minCount) {
                    binding.libFrameworkCountEt.setText(maxCount.toString())
                }
            } else {
                if (binding.libFrameworkCountEt.text.toString() != "0") {
                    binding.libFrameworkCountEt.setText("0")
                }
            }
        }
    }


    private fun isShowKey(): Boolean {
        if (context is Activity) {
            return SoftKeyBoardListener.isSHowKeyboard(context as Activity)
        }
        return false
    }


    override fun afterTextChanged(s: Editable?) {
        if (mHandler.hasCallbacks(delayRun)) {
            //每次editText有变化的时候，则移除上次发出的延迟线程
            mHandler.removeCallbacks(delayRun)
        }
        //延迟800ms，如果不再输入字符，则执行该线程的run方法
        mHandler.postDelayed(delayRun, 800)
    }

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {

    }

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        if (s == null || "" == s.toString()) {
            onActiveEdit(1)
            return
        }
        if (maxCount > 0 && s.toString().toInt() > maxCount) {
            binding.libFrameworkCountEt.setText(maxCount.toString())
            binding.libFrameworkCountEt.setSelection(binding.libFrameworkCountEt.text.toString().length)
        }
        if (s.toString().toInt() > minCount) {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_new_sub_enable)
        } else {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_new_sub_disable)
        }
        if (maxCount != -1 && s.toString().toInt() < maxCount) {
            binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_new_add_enable)
        } else if (maxCount != -1) {
            if (isMaxAddEnable) {
                binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_new_add_disable)
            } else {
                binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_new_add_enable)
            }
        }
        if (maxCount != -1 && maxCount > 0 && s.toString().toInt() > maxCount) {
            onActiveEdit(maxCount)
        } else if (s.toString().toInt() < 1) {
            onActiveEdit(1)
        } else if (context is Activity) {
            //如果是activity则判断是否键盘编辑，否则不用判断
            if (isShowKey()) {
                onActiveEdit(s.toString().toInt())
            }
        } else {
            onActiveEdit(s.toString().toInt())
        }
    }
}