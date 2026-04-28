package com.sisyphe.gaea.entity

import android.os.Parcelable
import kotlinx.parcelize.Parcelize
import kotlinx.serialization.Serializable

/**
 * 储值卡实体
 */
@Serializable
@Parcelize
data class StoredValueCardEntity(
    /***************************** 外层储值卡新增 *****************************/
    /**
     * 亲情卡数量(外层)
     */
    var familyTotalQuantity: Int = 0,
    /**
     *礼品卡数量
     */
    var giftTotalQuantity: Int = 0,
    /**
     *阅读卡数量
     */
    var prepaidTotalQuantity: Int = 0,
    /***************************** 老数据字段 *****************************/
    /**
     * 礼品卡总余额
     */
    var giftTotalBalance: String? = "0",

    /**
     * 储值卡总余额
     */
    var prepaidTotalBalance: String? = "0",

    /**
     * 总余额
     */
    var totalBalance: String? = "0",
    /**
     *待领取亲情卡列表. 查询条件为礼品卡时此字段未NULL
     */
    var familyCertificateAwaitGetRecordDTOList: MutableList<StoredValueCardEntity>? = null,

    /**
     * 查询用户储值卡列表
     */
    var valueCardListDTOList: MutableList<StoredValueCardEntity>? = null,


    /***************************** 内层数据字段----valueCardListDTOList---*****************************/
    /******************************start 以上未亲情卡字段 ******************************/
    /**
     *头像
     */
    var avatarUrl: String = "",
    /**
     *邀请ID. 领卡要用
     */
    var inviteId: String = "",
    /**
     *昵称
     */
    var nickName: String = "",
    /**
     *用户真实姓名脱敏
     */
    var realName: String = "",
    /**
     * 领取过期倒计时
     */
    var expireTimeCountdown:Long = 0L,
    /******************************end 以上未亲情卡字段 ******************************/

    /**
     *账户等级. 主卡：PRIMARY_ACCOUNT. 副卡：SUB_ACCOUNT,可用值:PRIMARY_ACCOUNT,SUB_ACCOUNT
     */
    var accountLevel: String = "",
    /**
     *绑定时间
     */
    var bindTime: String = "",
    /**
     *当前绑定亲情卡数量
     */
    var familyQuantity: Int = 0,
    /**
     *限额周期. accountLeve=SUB_ACCOUNT时使用,可用值:DAY
     */
    var limitPeriod: String = "",
    /**
     *剩余额度. accountLeve=SUB_ACCOUNT时使用
     */
    var remainderBalance: Double = 0.00,
    /**
     *限额. accountLeve=SUB_ACCOUNT时使用
     */
    var subAccountLimit: Double = 0.00,

    /**
     *
     */
    var canGiftingFamilyCard:Boolean = false,

    /************************老字段***********************/
    /**
     * 账户编码
     */
    var accountCode: String? = "",
    /**
     * 账户状态：OPEN=开通、CLOSE=关闭,可用值:OPEN,CLOSE
     */
    var accountStatus: String? = "",
    /**
     * 账户类型：ACCOUNT_PREPAID_CARD=储值卡账户、ACCOUNT_GIFT_CARD=礼品卡账户,可用值:ACCOUNT_PREPAID_CARD,ACCOUNT_GIFT_CARD
     */
    var accountType: String? = "",
    /**
     * 卡片反面图片
     */
    var backImgAddr: String? = "",
    /**
     * 账户余额
     */
    var balance: String? = "0",
    /**
     * 凭证编码=印刷卡号
     */
    var certificateCode: String? = "",
    /**
     * 管控状态：PAUSE_ACTIVE=暂停激活、LOCK=锁定、LOCK=冻结、OSS=挂失,可用值:PAUSE_ACTIVE,LOCK,BLOCK,LOSS
     */
    var certificateControlStatusEnum: String? = "",
    /**
     * 凭证类型：ENTITY_CARD=实体卡、ELECTRONIC_CARD=电子卡,可用值:ENTITY_CARD,ELECTRONIC_CARD
     */
    var certificateTypeEnum: String? = "",
    /**
     * 卡片正面图片
     */
    var frontImgAddr: String? = "",
    /**
     * 密码状态(未设密码，已设密码)
     */
    var signHadPwd: Boolean? = false,
    /**
     * 是否老卡
     */
    var signOldCard: Boolean? = false,
    /**
     * 累计充值金额
     */
    var totalRecharge: String? = "0",
    /**
     * 用户编码
     */
    var userCode: String? = "",


    /*************************************** 储值卡新接口，未提供字段**************************************/
    /**
     * 卡类型,可用值:PREPAID_CARD,GIFT_CARD
     */
    var cardType: String? = "",

    /**
     * 凭证状态：待激活、正常、已作废,可用值:WAIT_ACTIVE,NORMAL,INVALID
     */
    var certificateStatus: String? = "",

    /**
     * 管控状态 PAUSE_ACTIVE("暂停激活"),\n LOCK("锁定"),\n BLOCK("冻结"),\n LOSS("挂失");,可用值:PAUSE_ACTIVE,LOCK,BLOCK,LOSS
     */
    var controlDetails: MutableList<String>? = null,


    /**
     * 赠送好友信息
     */
    var userInfoVo: UserEntity? = null,

    /**
     * 凭证类型：ENTITY_CARD-实体卡,ELECTRONIC_CARD-电子卡,可用值:ENTITY_CARD,ELECTRONIC_CARD
     */
    var certificateType: String? = "",

    /**
     * 未绑定:UN_BOUND,绑定自己:BIND_YOUR_SELF,已赠送:PRESENTED,可用值:UN_BOUND,BIND_YOUR_SELF,PRESENTED
     */
    var cardBinDingEnum: String? = "",

    /**
     * 使用规则
     */
    var content: String? = "",

    /******************************** 储值卡详情（亲情卡新增） *********************************/
    /**
     *激活时间
     */
    var activationTime:String = "",
    /**
     *待领取亲情卡列表
     */
    var awaitGetValueCardDetailDTOList:MutableList<StoredValueCardEntity>? = null,
    /**
     *序列号,例如000001
     */
    var batchSerialCode:String = "",
    /**
     *凭证批次编码
     */
    var certificateBatchCode:String = "",
    /**
     *面额
     */
    var denomination:String = "",
    /**
     *	详情查询视角. 主卡查主卡：PRIMARY_QUERY_PRIMARY. 主卡查副卡：PRIMARY_QUERY_SUB. 副卡查副卡：SUB_QUERY_SUB,可用值:PRIMARY_QUERY_PRIMARY,PRIMARY_QUERY_SUB,SUB_QUERY_SUB
     */
    var detailQueryMode:String = "",
    /**
     *批次序列编码=完整印刷序列号（批次编码+序列号） 例如 ABCD000001
     */
    var fullBatchSerialCode:String = "",
    /**
     *老卡是否未使用
     */
    var oldUnused:Boolean = false,
    /**
     *赠卡人实名
     */
    var primaryAccountRealName:String = "",
    /**
     *赠卡人凭证编码=印刷卡号. 当detailQueryMode=PRIMARY_QUERY_SUB时有值
     */
    var primaryCertificateCode:String = "",
    /**
     *持卡人实名
     */
    var subAccountRealName:String = "",

    /**
     * 亲情卡列表
     */
    var subValueCardDetailDTOList:MutableList<StoredValueCardEntity> = mutableListOf(),

    /**
     * 亲情卡剩余数量
     */
    var availableFamilyQuantity: Int = 0,

    /*************************** 非接口字段 *********************************/
    /**
     * 是否亲情卡
     */
    var isFamilyCard:Boolean = false,
    /**
     * 是否储值卡或者礼品卡总金额实体,非接口字段
     */
    var isValueOrGiftTotalAmountEntity: Boolean? = false,

    /**
     *
     */
    var isCheck:Boolean = false,

    /**
     *占位
     */
    var isAll:Boolean = false,
    /**
     * 是否领取的亲情卡
     */
    var isGetFamilyCard: Boolean = false

    ) : Parcelable