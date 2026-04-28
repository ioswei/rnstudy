package com.sisyphe.culture.dialog

import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Rect
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.recyclerview.widget.RecyclerView.ItemDecoration
import com.gaea.ext.exec.entity.RemoteWrapResponse
import com.gaea.viewModel.CultureViewModel
import com.pocket.doraemon.screenHeight
import com.sisyphe.culture.adapter.QAAdapter
import com.sisyphe.mobile.databinding.LibCultureDialogQuestionBottomSheetBinding
import com.sisyphe.framework.click.setRepeatClickListener
import com.sisyphe.framework.widget.BaseDialogFragment
import com.sisyphe.gaea.pojo.response.CultureAnswerListRequest
import com.sisyphe.gaea.pojo.response.CulturePreFilledRequest
import com.sisyphe.gaea.pojo.response.CultureQuestionInfo
import com.sisyphe.gaea.pojo.response.QuestionType
import com.sisyphe.toolkit.roundPx
import com.sisyphe.toolkit.toast
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import javax.inject.Inject
import kotlin.math.roundToInt

@AndroidEntryPoint
class QuestionBottomSheetDialog(private val questionList: List<CultureQuestionInfo>, private val activityId: String, private val success: () -> Unit) : BaseDialogFragment() {

    @Inject
    lateinit var qaAdapter: QAAdapter

    private var binding: LibCultureDialogQuestionBottomSheetBinding? = null

    private val cultureViewModel: CultureViewModel by viewModels()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        binding = LibCultureDialogQuestionBottomSheetBinding.inflate(inflater, container, false)
        return binding?.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding?.libCultureDialogQuestionBottomSheetCloseButton?.setOnClickListener { dismiss() }
        binding?.libCultureDialogQuestionBottomSheetRecyclerView?.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = qaAdapter.apply {
                setOnCheckClickListener {
                    /* 根据每一次的答题实时判断问题是否已答完 */
                    if (checkIfTheRequestHasBeenAnswered()) {
                        binding?.libCultureDialogQuestionBottomSheetSureButton?.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FF046626"))
                        binding?.libCultureDialogQuestionBottomSheetSureButton?.setTextColor(Color.WHITE)
                        binding?.libCultureDialogQuestionBottomSheetSureButton?.isEnabled = true
                    } else {
                        binding?.libCultureDialogQuestionBottomSheetSureButton?.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFF0F0F0"))
                        binding?.libCultureDialogQuestionBottomSheetSureButton?.setTextColor(Color.parseColor("#33000000"))
                        binding?.libCultureDialogQuestionBottomSheetSureButton?.isEnabled = false
                    }
                }

                addItemDecoration(object : ItemDecoration() {
                    override fun getItemOffsets(outRect: Rect, view: View, parent: RecyclerView, state: RecyclerView.State) {
                        super.getItemOffsets(outRect, view, parent, state)
                        when (parent.getChildAdapterPosition(view)) {
                            0 -> {
                                outRect.top = 0.roundPx()
                                outRect.bottom = 12.roundPx()
                            }

                            qaAdapter.itemCount - 1 -> {
                                outRect.top = 12.roundPx()
                                outRect.bottom = 0.roundPx()
                            }

                            else -> {
                                outRect.top = 12.roundPx()
                                outRect.bottom = 12.roundPx()
                            }
                        }
                    }
                })
            }
        }
        binding?.libCultureDialogQuestionBottomSheetSureButton?.setRepeatClickListener {
            binding?.libCultureDialogQuestionBottomSheetSureButton?.isEnabled = false

            if (!checkIfTheRequestHasBeenAnswered()) {
                return@setRepeatClickListener
            }

            submitAnswer()

            Handler(Looper.getMainLooper()).postDelayed({
                binding?.libCultureDialogQuestionBottomSheetSureButton?.isEnabled = true
            }, 4000)
        }

        qaAdapter.loadData(questionList)
    }

    override fun onDestroy() {
        binding = null
        handler.removeCallbacks(timerRunnable)
        super.onDestroy()
    }

    fun open(fm: FragmentManager) {
        show(fm, QuestionBottomSheetDialog::class.simpleName)
    }

    override fun getHeight(): Int {
        return (.8f * screenHeight.toFloat()).roundToInt()
    }

    /**
     * 从问卷中获取填写的答案
     */
    private fun getAnswerFromComponent(): List<CulturePreFilledRequest.QuestionAnswer> {
        val cultureQuestionInfoList = qaAdapter.getArrayList()

        val answerList = arrayListOf<CulturePreFilledRequest.QuestionAnswer>()
        cultureQuestionInfoList.forEach {
            val questionContentList = it.questionContentList
            if (it.required) {
                if (!questionContentList.any { questionContent -> questionContent.isCheck || it.questionType == QuestionType.SUBJECTIVE }) {
                    return arrayListOf()
                }
            }

            val resultList = arrayListOf<String>()
            questionContentList.filter { questionContent -> questionContent.isCheck || it.questionType == QuestionType.SUBJECTIVE }.forEach { questionContent ->
                resultList.add(questionContent.contentItemId)
            }

            if (resultList.isNotEmpty()) {
                answerList.add(
                    CulturePreFilledRequest.QuestionAnswer(
                        questionId = it.questionId,
                        questionAnswer = resultList
                    )
                )
            }
        }
        return answerList
    }

    /**
     * 检查是否已答问卷
     */
    private fun checkIfTheRequestHasBeenAnswered(): Boolean {
        return checkForMandatoryQuestion()
    }

    /**
     * 检测是否存在必填的问题
     */
    private fun checkForMandatoryQuestion(): Boolean {
        val cultureQuestionInfoList = qaAdapter.getArrayList()

        cultureQuestionInfoList.forEach {
            if (it.required) {
                val questionContentList = it.questionContentList
                if (!questionContentList.any { answerItem -> answerItem.isCheck }) {
                    return false
                }
            }
        }
        return true
    }

    private fun submitAnswer() {
        cultureViewModel.submitAnswerList(CultureAnswerListRequest(activityId = activityId, answerList = getAnswerFromComponent())).observe(viewLifecycleOwner) { response ->
            when (response) {
                is RemoteWrapResponse.Error -> {
                    if (400104 == response.errorResponse?.errorType) {
                        requireContext().toast(response.errorResponse?.errorMessage)
                        changeButtonStatus()
                    }
                    requireContext().toast(response.errorResponse?.errorMessage)
                }

                is RemoteWrapResponse.Success -> {
                    dismiss()
                    success()
                }
            }
        }
    }

    private val handler = Handler(Looper.getMainLooper())

    private var secondsElapsed = 3

    private val timerRunnable = object : Runnable {
        override fun run() {
            if (secondsElapsed > 0) {
                // 每秒回调一次的代码
                binding?.libCultureDialogQuestionBottomSheetSureButton?.text = String.format(Locale.CHINA, "请等待%d秒后重新提交", secondsElapsed)
                secondsElapsed--
                handler.postDelayed(this, 1000)
            } else {
                // 3秒后停止
                handler.removeCallbacks(this)
                secondsElapsed = 3

                binding?.libCultureDialogQuestionBottomSheetSureButton?.text = String.format(Locale.CHINA, "%s", "确定")

                binding?.libCultureDialogQuestionBottomSheetSureButton?.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FF046626"))
                binding?.libCultureDialogQuestionBottomSheetSureButton?.setTextColor(Color.WHITE)
                binding?.libCultureDialogQuestionBottomSheetSureButton?.isEnabled = true
            }
        }
    }

    /**
     * 改变按钮的状态
     */
    private fun changeButtonStatus() {
        binding?.libCultureDialogQuestionBottomSheetSureButton?.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFF0F0F0"))
        binding?.libCultureDialogQuestionBottomSheetSureButton?.setTextColor(Color.parseColor("#33000000"))
        binding?.libCultureDialogQuestionBottomSheetSureButton?.isEnabled = false

        handler.post(timerRunnable)
    }
}