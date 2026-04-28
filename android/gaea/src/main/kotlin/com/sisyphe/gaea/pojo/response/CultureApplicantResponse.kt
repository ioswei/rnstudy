package com.sisyphe.gaea.pojo.response

import android.os.Parcelable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.gaea.ext.exec.entity.SuperResponse
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable
import kotlinx.serialization.Transient

@Serializable
data class CultureApplicantResponse(var data: List<ApplicantBean> = arrayListOf()) : SuperResponse()

@Serializable
data class ApplicantBean(
    var applicantId: String = "",
    var name: String = "",
    var credentialsNo: String = "",
    var credentialsType: CredentialsType = CredentialsType.ID_CARD,

    var isLastTimeApply: Boolean = false,

    @Transient
    var isCheck: MutableState<Boolean> = mutableStateOf(false),

    /**
     * 上次是否选中
     */
    val selected: Boolean = false,
    /**
     *二次验证信息必填
     */
    var validateTwiceRequest: ValidateTwiceRequest? = null,
    /**
     * 本地区分按钮类型 0 报名人； 1 更多
     */
    @Transient
    var type: Int = 0,
)

@Parcelize
@Serializable
data class ValidateTwiceRequest(
    /**
     * app名称必填
     */
    var app: String = "ANDROID",
    /**
     * 流水号，一次完整验证流程的唯一标识
     */
    var challenge: String,
    /**
     * 可用值:WEB,H5,APP,UNKNOWN
     */
    var clientType: String = "APP",
    /**
     * 场景名称必填
     */
    var scene: String,
    /**
     * 待校验的核心数据，geetest_validate加上|jordan组成的字符串
     */
    var seccode: String,
    /**
     * 待校验的核心数据，客户端向极验请求的http://api.geetest.com/ajax.php 接口返回得到
     */
    var validate: String,
) : Parcelable

class _ApplicantBeanInList(
    applicantId: String = "",
    name: String = "",
    credentialsNo: String = "",
    credentialsType: CredentialsType = CredentialsType.ID_CARD,
    isLastTimeApply: Boolean = false,
    isChecked: Boolean = false,
    swipeOffset: Int = 0,
) {
    var applicantId by mutableStateOf(applicantId)
    var name by mutableStateOf(name)
    var credentialsNo by mutableStateOf(credentialsNo)
    var credentialsType by mutableStateOf(credentialsType)
    var isLastTimeApply by mutableStateOf(isLastTimeApply)
    var isChecked by mutableStateOf(isChecked)
    var swipeOffset by mutableStateOf(swipeOffset)
}

class _ApplicantBeanInConfirm(
    applicantId: String = "",
    name: String = "",
    credentialsNo: String = "",
    credentialsType: CredentialsType = CredentialsType.ID_CARD,
    isLastTimeApply: Boolean = false,
    isChecked: Boolean = false,
) {
    var applicantId by mutableStateOf(applicantId)
    var name by mutableStateOf(name)
    var credentialsNo by mutableStateOf(credentialsNo)
    var credentialsType by mutableStateOf(credentialsType)
    var isLastTimeApply by mutableStateOf(isLastTimeApply)
    var isChecked by mutableStateOf(isChecked)
}

fun _ApplicantBeanInList.to(): _ApplicantBeanInConfirm {
    return _ApplicantBeanInConfirm(
        applicantId = this.applicantId,
        name = this.name,
        credentialsNo = this.credentialsNo,
        credentialsType = this.credentialsType,
        isLastTimeApply = this.isLastTimeApply,
        isChecked = this.isChecked,
    )
}

fun _ApplicantBeanInConfirm.to(): _ApplicantBeanInList {
    return _ApplicantBeanInList(
        applicantId = this.applicantId,
        name = this.name,
        credentialsNo = this.credentialsNo,
        credentialsType = this.credentialsType,
        isLastTimeApply = this.isLastTimeApply,
        isChecked = this.isChecked,
    )
}

fun _ApplicantBeanInList.convert(): ApplicantBean {
    return ApplicantBean(
        applicantId = this.applicantId,
        name = this.name,
        credentialsNo = this.credentialsNo,
        credentialsType = this.credentialsType,
        isLastTimeApply = this.isLastTimeApply,
        isCheck = mutableStateOf(this.isChecked)
    )
}

fun _ApplicantBeanInConfirm.convert(): ApplicantBean {
    return ApplicantBean(
        applicantId = this.applicantId,
        name = this.name,
        credentialsNo = this.credentialsNo,
        credentialsType = this.credentialsType,
        isLastTimeApply = this.isLastTimeApply,
        isCheck = mutableStateOf(this.isChecked)
    )
}

fun ApplicantBean.convertInList(isChecked: Boolean = false, isLastTimeApply: Boolean = false): _ApplicantBeanInList {
    return _ApplicantBeanInList(
        applicantId = this.applicantId,
        name = this.name,
        credentialsNo = this.credentialsNo,
        credentialsType = this.credentialsType,
        isLastTimeApply = isLastTimeApply,
        isChecked = isChecked
    )
}

fun ApplicantBean.convertInConfirm(isChecked: Boolean = false, isLastTimeApply: Boolean = false): _ApplicantBeanInConfirm {
    return _ApplicantBeanInConfirm(
        applicantId = this.applicantId,
        name = this.name,
        credentialsNo = this.credentialsNo,
        credentialsType = this.credentialsType,
        isLastTimeApply = isLastTimeApply,
        isChecked = isChecked
    )
}

enum class CredentialsType {
    /**
     * 身份证
     */
    ID_CARD,

    /**
     * 港澳居民来往内地通行证
     */
    MTP_HK_MACAO,

    /**
     * 台胞证
     */
    MTP_TW,

    /**
     * 护照
     */
    PASSPORT,
}