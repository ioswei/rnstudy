package com.sisyphe.culture.adapter

import android.content.Context
import android.graphics.Color
import android.util.TypedValue
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.LinearLayout
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.RecyclerView
import com.sisyphe.mobile.R
import com.sisyphe.mobile.databinding.LibCultureAdapterQaDefaultBinding
import com.sisyphe.mobile.databinding.LibCultureAdapterQaMultipleChoiceBinding
import com.sisyphe.mobile.databinding.LibCultureAdapterQaSingleChoiceBinding
import com.sisyphe.mobile.databinding.LibCultureAdapterQaSubjectiveQuestionsBinding
import com.sisyphe.gaea.pojo.response.CultureQuestionInfo
import com.sisyphe.gaea.pojo.response.QuestionType
import com.sisyphe.toolkit.roundPx
import dagger.hilt.android.qualifiers.ActivityContext
import java.util.Locale
import javax.inject.Inject

class QAAdapter @Inject constructor(@ActivityContext private val context: Context) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    private val arrayList = mutableListOf<CultureQuestionInfo>()

    private companion object {
        private const val ITEM_SINGLE_CHOICE = 1
        private const val ITEM_MULTIPLE_CHOICE = 2
        private const val ITEM_SUBJECTIVE_QUESTION = 3
    }

    fun getArrayList() = arrayList

    private var block: () -> Unit = {}

    private var onFocusChangeListener: () -> Unit = {}

    fun setOnFocusChangeListener(onFocusChangeListener: () -> Unit) {
        this.onFocusChangeListener = onFocusChangeListener
    }

    fun setOnCheckClickListener(block: () -> Unit) {
        this.block = block
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        return when (viewType) {
            ITEM_SINGLE_CHOICE -> {
                SingleChoiceHolder(LibCultureAdapterQaSingleChoiceBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_MULTIPLE_CHOICE -> {
                MultipleChoiceHolder(LibCultureAdapterQaMultipleChoiceBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            ITEM_SUBJECTIVE_QUESTION -> {
                SubjectiveQuestionHolder(LibCultureAdapterQaSubjectiveQuestionsBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }

            else -> {
                DefaultHolder(LibCultureAdapterQaDefaultBinding.inflate(LayoutInflater.from(parent.context), parent, false))
            }
        }
    }

    override fun getItemViewType(position: Int): Int {
        return when (arrayList[position].questionType) {
            QuestionType.SINGLE -> {
                ITEM_SINGLE_CHOICE
            }

            QuestionType.MULTIPLE -> {
                ITEM_MULTIPLE_CHOICE
            }

            QuestionType.SUBJECTIVE -> {
                ITEM_SUBJECTIVE_QUESTION
            }
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        val bean = arrayList[position]
        when (holder) {
            is SingleChoiceHolder -> {
                if (bean.required) {
                    holder.binding.libCultureAdapterQaSingleChoiceMustAnswer.visibility = View.VISIBLE
                } else {
                    holder.binding.libCultureAdapterQaSingleChoiceMustAnswer.visibility = View.GONE
                }

                holder.binding.libCultureAdapterQaSingleChoiceIndexNumber.text = String.format(Locale.CHINA, "%d.", position + 1)

                holder.binding.libCultureAdapterQaSingleChoiceAskTitle.text = bean.questionTitle

                holder.binding.libCultureAdapterQaSingleChoiceAnswerGroup.removeAllViews()
                bean.questionContentList.forEach {
                    holder.binding.libCultureAdapterQaSingleChoiceAnswerGroup.addView(CheckBox(context).apply {
                        isChecked = it.isCheck
                        text = it.contentItemValue
                        setTextColor(Color.parseColor("#E6000000"))
                        setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                        setButtonDrawable(R.drawable.lib_culture_ic_add_applicant_protocol)
                        setPaddingRelative(8f.roundPx(), 0, 0, 0)
                        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                            setMargins(8f.roundPx(), 12f.roundPx(), 0, 0)
                        }
                        setOnCheckedChangeListener { _, isChecked ->
                            bean.questionContentList.filter { it.isCheck }.forEach { it.isCheck = false }
                            it.isCheck = isChecked
                            notifyItemChanged(position)

                            block.invoke()
                        }
                    })
                }
            }

            is MultipleChoiceHolder -> {
                if (bean.required) {
                    holder.binding.libCultureAdapterQaMultipleChoiceMustAnswer.visibility = View.VISIBLE
                } else {
                    holder.binding.libCultureAdapterQaMultipleChoiceMustAnswer.visibility = View.GONE
                }

                holder.binding.libCultureAdapterQaMultipleChoiceIndexNumber.text = String.format(Locale.CHINA, "%d.", position + 1)

                holder.binding.libCultureAdapterQaMultipleChoiceAskTitle.text = bean.questionTitle

                holder.binding.libCultureAdapterQaMultipleChoiceAnswerGroup.removeAllViews()
                bean.questionContentList.forEach {
                    holder.binding.libCultureAdapterQaMultipleChoiceAnswerGroup.addView(CheckBox(context).apply {
                        isChecked = it.isCheck
                        text = it.contentItemValue
                        setTextColor(Color.parseColor("#E6000000"))
                        setTextSize(TypedValue.COMPLEX_UNIT_DIP, 14f)
                        setButtonDrawable(R.drawable.lib_culture_ic_add_applicant_protocol)
                        setPaddingRelative(8f.roundPx(), 0, 0, 0)
                        layoutParams = LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                            setMargins(8f.roundPx(), 12f.roundPx(), 0, 0)
                        }
                        setOnCheckedChangeListener { _, isChecked ->
                            it.isCheck = isChecked
                            notifyItemChanged(position)

                            block.invoke()
                        }
                    })
                }
            }

            is SubjectiveQuestionHolder -> {
                if (bean.required) {
                    holder.binding.libCultureAdapterQaSubjectiveChoiceMustAnswer.visibility = View.VISIBLE
                } else {
                    holder.binding.libCultureAdapterQaSubjectiveChoiceMustAnswer.visibility = View.GONE
                }

                holder.binding.libCultureAdapterQaSubjectiveIndexNumber.text = String.format(Locale.CHINA, "%d.", position + 1)

                holder.binding.libCultureAdapterQaSubjectiveAskTitle.text = bean.questionTitle

                if (bean.questionAnswer.isNotEmpty()) {
                    holder.binding.libCultureAdapterQaSubjectiveAnswer.setText(bean.questionAnswer[0])
                    bean.questionContentList = arrayListOf(CultureQuestionInfo.QuestionContent(contentItemId = bean.questionAnswer[0]))
                }

                with(holder.binding.libCultureAdapterQaSubjectiveAnswer) {
                    addTextChangedListener(
                        afterTextChanged = {
                            val content = it?.toString()?.trim() ?: ""
                            bean.questionContentList = mutableListOf(CultureQuestionInfo.QuestionContent(contentItemId = content))
                            holder.binding.libCultureAdapterQaSubjectiveCounter.text = String.format(Locale.CHINA, "%d/%d", content.length, 250)

                            block.invoke()
                        }
                    )
                    setOnTouchListener { v, event ->
                        v.performClick()
                        if (MotionEvent.ACTION_DOWN == event.action) {
                            v.parent.requestDisallowInterceptTouchEvent(true)
                        } else if (MotionEvent.ACTION_UP == event.action) {
                            v.parent.requestDisallowInterceptTouchEvent(false)
                        }
                        false
                    }

                    setOnFocusChangeListener { _, hasFocus ->
                        if (hasFocus) {
                            onFocusChangeListener()
                        }
                    }
                }

                val length = holder.binding.libCultureAdapterQaSubjectiveAnswer.text.toString().length
                holder.binding.libCultureAdapterQaSubjectiveCounter.text = String.format(Locale.CHINA, "%d/%d", length, 250)
            }
        }
    }

    override fun getItemCount(): Int {
        return arrayList.size
    }

    fun loadData(arrayList: List<CultureQuestionInfo>) {
        this.arrayList.apply {
            clear()
            addAll(arrayList)
        }

        this.arrayList.forEach {
            if (it.questionType != QuestionType.SUBJECTIVE) {
                it.questionContentList.forEach { questionItem ->
                    it.questionAnswer.forEach { answerId ->
                        if (questionItem.contentItemId == answerId) {
                            questionItem.isCheck = true
                        }
                    }
                }
            }
        }

        notifyDataSetChanged()
    }

    inner class SingleChoiceHolder(var binding: LibCultureAdapterQaSingleChoiceBinding) : RecyclerView.ViewHolder(binding.root)
    inner class MultipleChoiceHolder(var binding: LibCultureAdapterQaMultipleChoiceBinding) : RecyclerView.ViewHolder(binding.root)
    inner class SubjectiveQuestionHolder(var binding: LibCultureAdapterQaSubjectiveQuestionsBinding) : RecyclerView.ViewHolder(binding.root)
    inner class DefaultHolder(var binding: LibCultureAdapterQaDefaultBinding) : RecyclerView.ViewHolder(binding.root)
}