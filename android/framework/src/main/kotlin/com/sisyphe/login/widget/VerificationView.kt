package com.sisyphe.login.widget

import android.annotation.SuppressLint
import android.content.ClipboardManager
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.drawable.ColorDrawable
import android.text.Editable
import android.text.InputFilter
import android.text.InputType
import android.text.TextWatcher
import android.util.AttributeSet
import android.util.TypedValue
import android.view.Gravity
import android.view.KeyEvent
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import android.widget.PopupWindow
import android.widget.TextView
import com.sisyphe.framework.R
import com.troy.Trojan
import java.util.regex.Matcher
import java.util.regex.Pattern


/**
 * 自定义View - 手机验证码输入框
 */
@SuppressLint("SoonBlockedPrivateApi")
internal class VerificationView @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null, defStyleAttr: Int = 0
) : ViewGroup(context, attrs, defStyleAttr), TextWatcher, View.OnKeyListener {

    private val trojan by lazy { Trojan.getFactory(this::class.java) }

    override fun onKey(v: View?, keyCode: Int, event: KeyEvent?): Boolean {
        if (keyCode == KeyEvent.KEYCODE_DEL && event?.action == KeyEvent.ACTION_UP) {
            if (v?.tag == (etTextCount - 1)) {
                if (lastEtisEmpty) {
                    backFocus()
                }
                lastEtisEmpty = true
            } else {
                backFocus()
            }
        }
        return false
    }

    override fun afterTextChanged(s: Editable?) {
        synchronized(this) {
            focus()
        }
    }

    private var lastEtisEmpty = true
    override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {
        val lastETC = getChildAt(etTextCount - 1) as EditText
        lastEtisEmpty = lastETC.text.isEmpty()
    }

    override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
    }


    override fun onLayout(changed: Boolean, l: Int, t: Int, r: Int, b: Int) {
        if (wtWidthPercent != 1f) etWidth = wtWidthPercent * sizeW / 4
        val w = if (etWidth != 0f) etWidth.toInt() else sizeH
        val middle = (sizeW - w * etTextCount) / (etTextCount - 1)
        for (i in 0 until etTextCount) {
            val et = getChildAt(i) as EditText
            val lp = getChildAt(0).layoutParams
            lp.width = w
            lp.height = sizeH
            getChildAt(i).layoutParams = lp

            val left = (middle + w) * i
            et.layout(left, 0, left + w, sizeH)
        }
        getChildAt(etTextCount).layout(0, 0, sizeW, sizeH)

    }

    private val density = resources.displayMetrics.density
    private var etTextSize = 18 * density
    private var etTextCount = 6
    private var etBackGround = 0
    private var etBackGroundColor = Color.BLACK
    private var etTextColor = Color.BLACK
    private var etCursorDrawable = 0
    private var etAutoShow = false

    private var etWidth: Float

    private var etLineColor: Int

    private var etLineHeight: Float

    private var wtWidthPercent: Float

    init {
        val array = context.obtainStyledAttributes(attrs, R.styleable.VerificationView)
        etTextSize = array.getDimension(R.styleable.VerificationView_vTextSize, 18 * density)
        etTextCount = array.getInteger(R.styleable.VerificationView_vTextCount, 6)
        etBackGround = array.getResourceId(R.styleable.VerificationView_vBackgroundResource, 0)
        etBackGroundColor = array.getColor(
            R.styleable.VerificationView_vBackgroundColor,
            Color.BLACK
        )
        etTextColor = array.getColor(R.styleable.VerificationView_vTextColor, Color.BLACK)
        etCursorDrawable = array.getResourceId(R.styleable.VerificationView_vCursorDrawable, 0)
        etAutoShow = array.getBoolean(R.styleable.VerificationView_vAutoShowInputBoard, false)
        etWidth = array.getDimension(R.styleable.VerificationView_vWidth, 0f)
        wtWidthPercent = array.getFloat(R.styleable.VerificationView_vWidthPercent, 1f)
        etLineColor = array.getColor(R.styleable.VerificationView_vLineColor, Color.BLACK)
        etLineHeight = array.getDimension(R.styleable.VerificationView_vLineHeight, 1f)
        array.recycle()
    }

    private fun backFocus() {
        for (i in etTextCount - 1 downTo 0) {
            val editText = getChildAt(i) as EditText
            if (editText.text.length == 1) {
                editText.setText("")
                return
            }
        }
    }

    /**
     * 展示输入键盘
     */
    private fun showInputPad(editText: EditText) {
        editText.isFocusable = true
        editText.isFocusableInTouchMode = true
        editText.requestFocus()
        (context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).showSoftInput(
            editText,
            0
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (etAutoShow) {
            postDelayed({
                focus()
            }, 200)
        }
    }

    private val paint = Paint()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (etWidth == 0f) return
        paint.isAntiAlias = true
        paint.color = etLineColor
        paint.strokeWidth = etLineHeight
        val w = if (etWidth != 0f) etWidth.toInt() else sizeH
        val middle = (sizeW - w * etTextCount) / (etTextCount - 1)
        for (i in 0 until etTextCount) {
            val left = (middle + w) * i
            canvas.drawLine(
                left.toFloat(),
                sizeH - etLineHeight,
                (left + w).toFloat(),
                sizeH - etLineHeight,
                paint
            )
        }
    }


    private fun focus() {

        val text = StringBuffer()
        for (i in 0 until etTextCount) {
            text.append((getChildAt(i) as EditText).text.toString())
        }
        listener?.invoke(text.toString(), text.length == etTextCount)

        for (i in 0 until etTextCount) {
            val editText = getChildAt(i) as EditText
            (getChildAt(i) as EditText).isEnabled = true
            if (editText.text.isEmpty()) {
                showInputPad(editText)
                editText.isCursorVisible = true
                return
            }
        }
        //最后一条保持键盘和光标显示状态，如果要隐藏和清除关闭去掉以下注解即可
        /*
       val et = getChildAt(etTextCount - 1) as EditText
       if (et.text.isNotEmpty()) {
           for (i in 0 until etTextCount) {
               (getChildAt(i) as EditText).isEnabled = false
           }
           (context.getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager).hideSoftInputFromWindow(
               et.windowToken,
               0
           )
           et.isCursorVisible = false
           et.clearFocus()
       }
       */
    }

    /**
     * 最后一个完成回调
     */
    @Deprecated("replace by listener")
    var finish: ((String) -> Unit)? = null

    var listener: ((String, Boolean) -> Unit)? = null

    init {
        setWillNotDraw(false)
        for (i in 0 until etTextCount) {
            val et = SmsEditText(context)
            et.gravity = Gravity.CENTER
            et.includeFontPadding = false
            if (etBackGroundColor != Color.BLACK)
                et.background = ColorDrawable(etBackGroundColor)
            et.includeFontPadding = false
            if (etBackGround != 0)
                et.setBackgroundResource(etBackGround)
            et.setEms(1)
            if (etCursorDrawable != 0)
                try {
                    val f = TextView::class.java.getDeclaredField("mCursorDrawableRes")
                    f.isAccessible = true
                    f.set(et, etCursorDrawable)
                } catch (e: Throwable) {
                }
            et.inputType = InputType.TYPE_CLASS_NUMBER
            et.setTextColor(etTextColor)
            et.setTextSize(TypedValue.COMPLEX_UNIT_PX, etTextSize)
            et.addTextChangedListener(this)
            et.setOnKeyListener(this)
            et.tag = i
            et.filters = arrayOf<InputFilter>(InputFilter.LengthFilter(1))
            addView(et)

            //处理国产手机重写软键盘后导致复制后键盘出现在输入栏上时用户点粘贴后的问题
            if (i == 0) {
                et.setInputContentListener(object : SmsEditText.InputContentListener {
                    override fun onInputContent(content: String?, count: Int) {
//                        if (count != 6) {
//                            return
//                        }
                        for (j in 0 until etTextCount) {
                            if (j == 0) {
                                continue
                            }
                            val mEt: EditText = getChildAt(j) as EditText
                            if (content?.length ?: 0 <= j) {
                                continue
                            }
                            val inputVal = content?.substring(j, j + 1)
                            mEt.setText(inputVal)
                            requestEditeFocus()
                            mEt.setSelection(mEt.text.length)
                        }
                    }

                })
            }
        }
        val view = View(context)
        view.setOnClickListener {
            requestEditeFocus()
        }
        addView(view)

        view.setOnLongClickListener {
            val copySmsVal = getCopyContent()
            if (isVerifyCopy(copySmsVal)) {
                showPasteView()
            }
            false
        }
    }

    private var sizeH = 0
    private var sizeW = 0
    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        sizeW = MeasureSpec.getSize(widthMeasureSpec)
        sizeH = MeasureSpec.getSize(heightMeasureSpec)
        measureChildren(widthMeasureSpec, heightMeasureSpec)
    }

    fun clear() {
        for (j in 0 until etTextCount) {
            val et = (getChildAt(j) as EditText)
            et.removeTextChangedListener(this)
            et.setText("")
            et.addTextChangedListener(this)
        }
        focus()
    }


    fun setEditorBackground(drawable: Int) {
        for (j in 0 until etTextCount) {
            val et = (getChildAt(j) as EditText)
            et.setBackgroundResource(drawable)
        }
    }

    /**
     * 初始化设置popup和粘贴按钮监听并赋值给短信对话框
     * */
    private var mPastePopup: PopupWindow? = null
    fun setPasteBox(pastePopup: PopupWindow, pasteView: View) {
        mPastePopup = pastePopup
        pasteView.setOnClickListener {
            mPastePopup?.dismiss()
            //执行验证码输入
            val contentVal = getCopyContent()
            for (i in 0 until etTextCount) {
                val et: EditText = getChildAt(i) as EditText
                val inputVal = contentVal.substring(i, i + 1)
                et.setText(inputVal)
                et.setSelection(et.text.length)
            }
        }
    }

    /**
     * 显示复制粘贴按钮
     * */
    private fun showPasteView() {
        val fristEtc = getChildAt(0) as EditText

        if (mPastePopup?.isShowing == true) {
            mPastePopup?.dismiss()
        } else {
            mPastePopup?.showAsDropDown(fristEtc, 0, -180)
        }
    }

    /**
     * 获取剪切板上复制的内容
     * */
    private fun getCopyContent(): String {
        val manager = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
        if (!manager.hasPrimaryClip() || manager.primaryClip == null || manager.primaryClip?.itemCount ?: 0 <= 0) {
            return ""
        }
        val addedText: CharSequence? = manager.primaryClip?.getItemAt(0)?.text
        return addedText.toString()
    }

    /**
     * 校验复制内容
     * */
    private fun isVerifyCopy(copySmsVal: String?): Boolean {
        //为空校验
        if ("" == copySmsVal || "null" == copySmsVal || copySmsVal?.isEmpty() == true) {
            trojan.debug("复制内容为空：$copySmsVal")
            return false
        }
        //数字与位数校验
        if (copySmsVal?.length != 6) {
            trojan.debug("复制内容位数不对：$copySmsVal")
            return false
        }
        val pattern = Pattern.compile("^-?[0-9]+")
        val isNum: Matcher = pattern.matcher(copySmsVal)
        if (!isNum.matches()) {
            trojan.debug("复制内容非数字：$copySmsVal")
            return false
        }

        return true
    }

    fun requestEditeFocus() {
        val lastETC = getChildAt(etTextCount - 1) as EditText
        if (lastETC.text.isNotEmpty()) {
            lastETC.isEnabled = true
            showInputPad(lastETC)
            lastETC.isCursorVisible = true
        } else
            focus()
    }

    fun showInputKeyboard() {
        postDelayed({
            focus()
        }, 200)
    }

    companion object {
        /**
         * 清除剪切板上复制的内容
         * */
        fun clearClipboard(verificationView: VerificationView) {
            val manager = verificationView.context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            try {
                manager.primaryClip?.let { manager.setPrimaryClip(it) }
                manager.text = ""
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

}