package com.sisyphe.framework.view

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.util.AttributeSet
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.widget.Toast
import androidx.constraintlayout.widget.ConstraintLayout
import com.sisyphe.framework.R
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.databinding.LibFrameworkCounterViewBinding
import com.sisyphe.framework.utils.SoftKeyBoardListener

/**
 * 购物车计数器
 */
class CounterView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ConstraintLayout(context, attrs, defStyleAttr), TextWatcher {

    private var onSub: (Int) -> Unit = {}

    private var onAdd: (Int) -> Unit = {}

    private var onEdit: (Int) -> Unit = {}
    private var onActiveEdit: (Int, Boolean) -> Unit = { _, _ -> }

    private var doEdit: (Int) -> Unit = {}

    /**
     * 是否主动修改
     */
    private var isActiveEdit: Boolean = true

    /**
     * 默认为1，最大值和最小值组合使用时，都为0表示无库存
     */
    private var minCount: Int = 1

    /**
     * 默认为-1，表示无限制。当最大值和最小值组合使用时，都为0表示无库存
     */
    private var maxCount: Int = -1

    /**
     * 是否允许编辑
     */
    private var isEnableEditor = false

    /**
     * 是否提示(默认不在提示)
     */
    private var isNotify = false

    /**
     * 当前输入方式是否为编辑（1:true为编辑，2:false为加减，默认为回显模式）
     */
    private var currentInputMethod = 0

    /**
     * SKU模式，true为SKU模式下为选择规格，需要提示“请选择商品规格”，并将数量置为1
     */
    private var skuModel = false

    private val mHandler by lazy { Handler(Looper.getMainLooper()) }

    private var toastTime: Long = 0

    /**
     * 超过最大值提示内容
     */
    private var maxToastStr = "数量超出范围"

    /**
     * 超过最大值是否关闭“+”按钮
     */
    private var isMaxAddEnable = true

    /**
     * 是否允许超过最大值
     */
    private var isAllowExceedMax = false

    private val delayRun = Runnable {
        //延迟输入回调
        var notifyMsg = ""
        if (currentInputMethod == 1) {
            //编辑模式
            if (skuModel) {
                binding.libFrameworkCountEt.setText("1")
                binding.libFrameworkCountEt.setSelection(1)
            } else
                if ("0" == binding.libFrameworkCountEt.text.toString()) {
                    binding.libFrameworkCountEt.setText("1")
                    notifyMsg = "商品数量不能为0"
                    binding.libFrameworkCountEt.setSelection(1)
                }
        } else if (currentInputMethod == 2) {
            //加减模式
            if ("0" == binding.libFrameworkCountEt.text.toString() && maxCount > 0 && minCount >= 0) {
                binding.libFrameworkCountEt.setText(minCount.toString())
                notifyMsg = "您输入的值必须大于等于$minCount"
                binding.libFrameworkCountEt.setSelection(binding.libFrameworkCountEt.text.toString().length)
            }
        }
        if (isNotify && notifyMsg.isNotEmpty()) {
            toast(notifyMsg)
        }
    }

    private val binding: LibFrameworkCounterViewBinding = LibFrameworkCounterViewBinding.inflate(LayoutInflater.from(context), this)

    init {
        //初始化
        if (isEnableEditor) {
            binding.libFrameworkCount.visibility = View.GONE
            binding.libFrameworkCountEt.visibility = View.VISIBLE
        } else {
            binding.libFrameworkCount.visibility = View.VISIBLE
            binding.libFrameworkCountEt.visibility = View.GONE
        }

        setOnClick()
    }

    fun setOnCounterListener(onSub: (Int) -> Unit = {}, onAdd: (Int) -> Unit = {}, onEdit: (Int) -> Unit = {}, doEdit: (Int) -> Unit = {}, onActiveEdit: (Int, Boolean) -> Unit = { _, _ -> }) {
        this.onSub = onSub
        this.onAdd = onAdd
        this.onEdit = onEdit
        this.doEdit = doEdit
        this.onActiveEdit = onActiveEdit
    }

    /**
     * 无库存
     */
    private fun unStock() {
        binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_disable)
        binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_add_disable)
        binding.libFrameworkSub.isEnabled = false
        binding.libFrameworkAdd.isEnabled = false
        binding.libFrameworkCountEt.isEnabled = false
    }

    private fun setOnClick() {
        if (minCount == 0 && maxCount == 0) {
            //无库存
            unStock()
            binding.libFrameworkCountEt.setText("0")
            return
        }
        binding.libFrameworkSub.setRepeatClickListener {
            if (skuModel && isNotify) {
                toast("请先选择商品规格")
                return@setRepeatClickListener
            }
            currentInputMethod = 2
            binding.libFrameworkCountEt.isCursorVisible = false
            var count = getViewVal()
            if (minCount >= count) {
                binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_disable)
                if (isNotify) {
                    toast("数量不能再少啦")
                }
                setViewVal(count)
                onSub(count)
                return@setRepeatClickListener
            }
            if (count > 1) {
                count--
            }

            if (count <= 1) {
                binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_disable)
            }
            setViewVal(count)
            onSub(count)
        }
        binding.libFrameworkAdd.setRepeatClickListener {
            if (skuModel && isNotify) {
                toast("请先选择商品规格")
                return@setRepeatClickListener
            }
            currentInputMethod = 2
            binding.libFrameworkCountEt.isCursorVisible = false
            var count = getViewVal()
            if (maxCount != -1 && maxCount <= count) {
                if (isMaxAddEnable) {
                    binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_add_disable)
                } else {
                    binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_add_enable)
                }
                if (isNotify) {
                    toast(maxToastStr)
                }
                return@setRepeatClickListener
            }

            count++
            if (binding.libFrameworkCountEt.text == null || "" == binding.libFrameworkCountEt.text.toString()) {
                //这里需要赋值最小值
                count = minCount
            }

            if (count > 1) {
                binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_enable)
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

        binding.libFrameworkCountEt.addTextChangedListener(this)
        binding.libFrameworkCount.addTextChangedListener(this)

        binding.libFrameworkCountEt.setOnClickListener {
            binding.libFrameworkCountEt.isCursorVisible = true
        }

        binding.libFrameworkCount.setRepeatClickListener {
            doEdit(binding.libFrameworkCount.text.toString().toInt())
        }
    }

    fun enableEditor(enable: Boolean) {
        isEnableEditor = enable
        if (enable) {
            binding.libFrameworkCountEt.visibility = View.VISIBLE
            binding.libFrameworkCount.visibility = View.GONE
        } else {
            binding.libFrameworkCountEt.visibility = View.GONE
            binding.libFrameworkCount.visibility = View.VISIBLE
        }
    }

    fun text(count: Int) {
        val actualCount = if (count < minCount) {
            minCount
        } else if (maxCount != -1 && count > maxCount && !isAllowExceedMax) {
            maxCount
        } else {
            count
        }

        setViewVal(actualCount)

        if (actualCount <= 1) {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_disable)
        } else {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_enable)
        }
    }

    fun text(count: String) {
        var actualCount = 1
        if ("null" == count || "" == count) {
            setViewVal(actualCount)
            return
        }
        val countVal = count.toInt()
        actualCount = if (countVal < minCount) {
            minCount
        } else if (maxCount != -1 && countVal > maxCount && !isAllowExceedMax) {
            maxCount
        } else {
            countVal
        }
        setViewVal(actualCount)

        if (actualCount <= 1) {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_disable)
        } else {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_enable)
        }
    }

    private fun setViewVal(count: Int) {
        val countVal = if (count < 0) {
            0
        } else {
            count
        }
        if (isEnableEditor) {
            isActiveEdit = false
            binding.libFrameworkCountEt.setText(countVal.toString())
        } else {
            binding.libFrameworkCount.text = countVal.toString()
        }
    }

    fun getViewVal(): Int {
        if (isEnableEditor) {
            if (binding.libFrameworkCountEt.text.toString().trim().isEmpty()) {
                return minCount
            }
            return binding.libFrameworkCountEt.text.toString().toInt()
        } else {
            return binding.libFrameworkCount.text.toString().toInt()
        }
    }

    fun setMax(max: Int) {
        maxCount = max
        formatEtCount()
        if (maxCount == 0 && minCount == 0) {
            binding.libFrameworkAdd.isEnabled = false
            binding.libFrameworkSub.isEnabled = false

            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_disable)
            binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_add_disable)
        } else {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_enable)
            binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_add_enable)
            binding.libFrameworkAdd.isEnabled = true
            binding.libFrameworkSub.isEnabled = true
        }
    }

    fun setMin(min: Int) {
        minCount = min
        formatEtCount()
        if (maxCount == 0 && minCount == 0) {
            binding.libFrameworkAdd.isEnabled = false
            binding.libFrameworkSub.isEnabled = false

            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_disable)
            binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_add_disable)
        } else {

            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_enable)
            binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_add_enable)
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
                binding.libFrameworkCount.text = maxCount.toString()
            } else if (nowCount < minCount) {
                binding.libFrameworkCountEt.setText(minCount.toString())
                binding.libFrameworkCount.text = minCount.toString()
            }
        } else if (maxCount == minCount) {
            if (maxCount != 0) {
                if (nowCount > maxCount || nowCount < minCount) {
                    binding.libFrameworkCountEt.setText(maxCount.toString())
                    binding.libFrameworkCount.text = maxCount.toString()
                }
            } else {
                if (binding.libFrameworkCountEt.text.toString() != "0") {
                    binding.libFrameworkCountEt.setText("0")
                    binding.libFrameworkCount.text = "0"
                }
            }
        }
    }

    fun setSkuModel(isSku: Boolean) {
        skuModel = isSku
    }

    fun setNotify(notify: Boolean) {
        isNotify = notify
    }

    fun toast(msg: String) {
        val curTime = System.currentTimeMillis()
        if (toastTime == 0.toLong() || curTime - toastTime > 800) {
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
        toastTime = System.currentTimeMillis()
    }

    private fun isShowKey(): Boolean {
        if (context is Activity) {
            return SoftKeyBoardListener.isSHowKeyboard(context as Activity)
        }
        return false
    }

    /**
     * 设置超过最大范围提示内容
     */
    fun setMaxToastStr(maxToastStr: String) {
        this.maxToastStr = maxToastStr
    }

    /**
     * 超过最大值是否关闭“+”按钮
     */
    fun setMaxAddEnable(isMaxAddEnable: Boolean) {
        this.isMaxAddEnable = isMaxAddEnable
    }

    /**
     * 是否允许显示超过最大值
     */
    fun setAllowExceedMax(isAllow: Boolean) {
        isAllowExceedMax = isAllow
    }

    override fun afterTextChanged(s: Editable?) {
        if (mHandler.hasCallbacks(delayRun)) {
            //每次editText有变化的时候，则移除上次发出的延迟线程
            mHandler.removeCallbacks(delayRun)
        }
        //延迟800ms，如果不再输入字符，则执行该线程的run方法
        mHandler.postDelayed(delayRun, 800)
    }

    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
        if (s == null || "" == s.toString()) {
            onEdit(1)
            onActiveEdit(1, isActiveEdit)
            isActiveEdit = true
            return
        }
        if (maxCount > 0 && s.toString().toInt() > maxCount) {
            binding.libFrameworkCountEt.setText(maxCount.toString())
            binding.libFrameworkCountEt.setSelection(binding.libFrameworkCountEt.text.toString().length)
        }
        if (s.toString().toInt() > minCount) {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_enable)
        } else {
            binding.libFrameworkSub.setImageResource(R.drawable.lib_framework_ic_sub_disable)
        }
        if (maxCount != -1 && s.toString().toInt() < maxCount) {
            binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_add_enable)
        } else if (maxCount != -1) {
            if (isMaxAddEnable) {
                binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_add_disable)
            } else {
                binding.libFrameworkAdd.setImageResource(R.drawable.lib_framework_ic_add_enable)
            }
        }
        if (maxCount != -1 && maxCount > 0 && s.toString().toInt() > maxCount) {
            onEdit(maxCount)

            onActiveEdit(maxCount, isActiveEdit)
            isActiveEdit = true
        } else if (s.toString().toInt() < 1) {
            onEdit(1)

            onActiveEdit(1, isActiveEdit)
            isActiveEdit = true
        } else if (context is Activity) {
            //如果是activity则判断是否键盘编辑，否则不用判断
            if (isShowKey()) {
                onEdit(s.toString().toInt())

                onActiveEdit(s.toString().toInt(), isActiveEdit)
                isActiveEdit = true
            }
        } else {
            onEdit(s.toString().toInt())

            onActiveEdit(s.toString().toInt(), isActiveEdit)
            isActiveEdit = true
        }
    }
}