package com.sisyphe.culture.activity.view

import android.app.Application
import android.content.Context
import android.util.AttributeSet
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.lifecycle.ViewModelProvider
import com.sisyphe.culture.component.CultureApplicantManagerViewModel
import com.sisyphe.culture.component.CultureInfoApplyComponent
import com.sisyphe.culture.component.CultureInfoApplyViewModel
import com.sisyphe.gaea.pojo.response.ApplicantBean
import com.sisyphe.gaea.pojo.response.CultureDetailResponse

class CultureInfoApplyViewForCompose @JvmOverloads constructor(
    context: Context, attrs: AttributeSet? = null
) : ConstraintLayout(context, attrs) {

    private val cultureInfoApplyViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(CultureInfoApplyViewModel::class.java)

    private val cultureApplicantManagerViewModel = ViewModelProvider.AndroidViewModelFactory(context.applicationContext as Application).create(CultureApplicantManagerViewModel::class.java)

    private var addApplicantClick: () -> Unit = {}

    fun setAddApplicantClick(addApplicantClick: () -> Unit) {
        this.addApplicantClick = addApplicantClick
    }

    private var onLimitBlock: (Int) -> Unit = {}

    fun setOnLimitBlock(onLimitBlock: (Int) -> Unit) {
        this.onLimitBlock = onLimitBlock
    }

    private var onMaxLimitBlock: () -> Unit = {}

    fun setOnMaxLimitBlock(onMaxLimitBlock: () -> Unit) {
        this.onMaxLimitBlock = onMaxLimitBlock
    }

    init {
        addView(ComposeView(context).apply {
            setContent {
                CultureInfoApplyComponent(
                    modifier = Modifier.fillMaxSize(),
                    cultureInfoApplyViewModel = cultureInfoApplyViewModel,
                    cultureApplicantManagerViewModel = cultureApplicantManagerViewModel,
                    addApplicantClick = {
                        addApplicantClick()
                    },
                    onLimitBlock = {
                        onLimitBlock(it)
                    },
                    onMaxLimitBlock = {
                        onMaxLimitBlock()
                    }
                )
            }
            layoutParams = LayoutParams(LayoutParams.MATCH_PARENT, LayoutParams.WRAP_CONTENT)
        })
    }

    fun insert(cultureBaseInfo: CultureDetailResponse.CultureInfoBean.BaseInfo, distanceContent: String) {
        cultureInfoApplyViewModel.updateCultureBaseInfo(cultureBaseInfo)
        cultureInfoApplyViewModel.updateDistanceContent(distanceContent)
    }

    /**
     * @param isRealName 是否是实名
     * @param maxApplicantCount 单次最多报名人数
     */
    fun insert(isRealName: Boolean, maxApplicantCount: Int, applicantNumber: Int, applicantList: List<ApplicantBean>) {
        cultureApplicantManagerViewModel.updateIsRealName(isRealName)
        cultureApplicantManagerViewModel.updateMaxApplicantCount(maxApplicantCount)
        cultureApplicantManagerViewModel.updateApplicantList(applicantList)

        if (applicantList.isNotEmpty()) {
            cultureApplicantManagerViewModel.updateApplicantName(applicantList[0].name)
        }

        if (0 == applicantNumber) {
            cultureApplicantManagerViewModel.updateApplicantCount(1)
        } else {
            cultureApplicantManagerViewModel.updateApplicantCount(applicantNumber)
        }
    }

    fun updateApplicantList(applicantList: List<ApplicantBean>) {
        cultureApplicantManagerViewModel.updateApplicantList(applicantList)
    }

    /**
     * 获取选中的报名人（实名报名时使用）
     */
    fun getSelectedApplicantList(): List<ApplicantBean> {
        return cultureApplicantManagerViewModel.applicantList.filter { it.isCheck.value }
    }

    /**
     * 检查是否选择了报名人
     */
    fun checkIfTheApplicantHasBeenSelected(): Boolean {
        return getSelectedApplicantList().isNotEmpty()
    }

    /**
     * 获取填写的报名人姓名（非实名报名时使用）
     */
    fun getFilledApplicantName(): String {
        return cultureApplicantManagerViewModel.applicantName.value
    }

    /**
     * 获取填写的报名人数量（非实名报名时使用）
     */
    fun getFilledApplicantCount(): Int {
        return cultureApplicantManagerViewModel.applicantCount.intValue
    }

    /**
     * 检查是否选择了报名人
     */
    fun checkIfTheApplicantHasBeenFilled(): Boolean {
        return getFilledApplicantName().isNotEmpty()
    }

}