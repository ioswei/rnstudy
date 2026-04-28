//
//  CardDetailModel.swift
//  SISYPHE
//
//  Created by AWL on 2022/4/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import HandyJSON
import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import let SiSYPHEBase.QWidthScreen
import UIKit

enum CheckCardType: String, HandyJSONEnum {
    case PRIMARY_QUERY_PRIMARY
    case PRIMARY_QUERY_SUB
    case SUB_QUERY_SUB
}

class CardDetailModel: HandyJSON {
    required init() {}
    var cardDetailDTOList: [CardDetailModel] = [CardDetailModel]()
    /// 亲情卡列表
    var subValueCardDetailDTOList: [CardDetailModel] = [CardDetailModel]()
    /// 亲情卡待领取列表
    var awaitGetValueCardDetailDTOList: [CardDetailModel] = [CardDetailModel]()
    /// 是否待领取
    var isWaitRecive = false
    ///账户编码
    var accountCode = ""
    ///账户状态
    var accountStatus = CardAccountStatusType.OPEN
    ///账户类型
    var accountType = CardAccountType.ACCOUNT_PREPAID_CARD
    ///激活时间
    var activationTime = ""
    ///账户余额
    var balance = 0.0
    ///序列号,例如000001
    var batchSerialCode = ""
    ///卡类型
    var cardType = CardType.PREPAID_CARD
    ///凭证批次编码
    var certificateBatchCode = ""
    ///凭证编码=印刷卡号
    var certificateCode = ""
    ///凭证状态：待激活、正常、已作废
    var certificateStatus = CardCertificateStatusType.NORMAL
    ///管控状态: 暂停激活 锁定 冻结 挂失
    var controlDetails = [CardControlDetailsType]()
    ///面额
    var denomination = 0.0
    ///批次序列编码=完整印刷序列号（批次编码+序列号） 例如 ABCD000001
    var fullBatchSerialCode = ""
    ///老卡是否未使用
    var oldUnused = false
    ///密码状态(未设密码，已设密码)
    var signHadPwd = false
    ///是否老卡
    var signOldCard = false
    ///总计充值金额
    var totalRecharge = 0.0
    ///用户编码
    var userCode = ""
    ///卡片正面图片
    var frontImgAddr: String = ""
    ///卡片反面图片
    var backImgAddr: String = ""
    /// 详情查询视角. 主卡查主卡：PRIMARY_QUERY_PRIMARY. 主卡查副卡：PRIMARY_QUERY_SUB. 副卡查副卡：SUB_QUERY_SUB,可用值:PRIMARY_QUERY_PRIMARY,PRIMARY_QUERY_SUB,SUB_QUERY_SUB
    var detailQueryMode:CheckCardType = .PRIMARY_QUERY_PRIMARY
    ///卡片类型
    var certificateType: CertificateType = .ENTITY_CARD
    
    var content = ""
    
    var cell_height:CGFloat = 0.0
    
    /// 账户等级. 主卡：PRIMARY_ACCOUNT. 副卡：SUB_ACCOUNT,可用值:PRIMARY_ACCOUNT,SUB_ACCOUNT
    var accountLevel:StoreCardSubType = .mainCard
    /// 限额周期. accountLeve=SUB_ACCOUNT时使用,可用值:DAY
    var limitPeriod = ""
    /// 限额. accountLeve=SUB_ACCOUNT时使用
    var subAccountLimit: Double = 0
    /// 剩余额度. accountLeve=SUB_ACCOUNT时使用
    var remainderBalance: Double = 0
    /// 持卡人实名
    var subAccountRealName = ""
    /// 赠卡人实名
    var primaryAccountRealName = ""
    var isDispalyCard = false
    
    /// 是否可以赠送亲情卡. true：可以赠送. false：不可以赠送. 当detailQueryMode=PRIMARY_QUERY_PRIMARY时有值
    var canGiftingFamilyCard = true
    
    /// 是否开启亲情卡
    var isFamilyOpen = true
    /// 赠卡人凭证编码=印刷卡号. 当detailQueryMode=PRIMARY_QUERY_SUB时有值
    var primaryCertificateCode = ""
    
    func didFinishMapping() {
        //        content = "本卡可在西西弗各连锁店使用，可购买西西弗店内商品，与会员卡同时使用可进行积分累计，可参与店内符合活动规则的优惠活动，可用地区范围以及店内优惠以门店信息为准。本卡可在西西弗各连锁店使用，可购买西西弗店内商品，与会员卡同时使用可进行积分累计，可参与店内符合活动规则的优惠活动。"
        //        content = ""
        if content.count > 0 {
            let p = NSMutableParagraphStyle.init()
            p.lineSpacing = (20 - UIFont.xRegular(12).lineHeight)
            p.alignment = .left
            
            let size = CGSize(width:QWidthScreen - 56, height: .greatestFiniteMagnitude)
            let style = NSMutableParagraphStyle.init()
            let attr = NSMutableAttributedString.init(string: content,
                                                      attributes: [.paragraphStyle: style, .font: UIFont.xRegular(12)])
            attr.addAttribute(NSAttributedString.Key.paragraphStyle, value: p, range: NSMakeRange(0, content.count))
            cell_height = attr.boundingRect(with: size, options: .usesLineFragmentOrigin, context: nil).size.height + 6 + 12
        }
        self.cardDetailDTOList.removeAll()
        self.cardDetailDTOList.append(contentsOf: self.subValueCardDetailDTOList)
        for item in self.awaitGetValueCardDetailDTOList {
            item.isWaitRecive = true
            item.subAccountRealName = "待领取"
        }
        self.cardDetailDTOList.append(contentsOf: self.awaitGetValueCardDetailDTOList)
    }
    
    func convertToListView() -> CardListModel {
        let item = CardListModel()
        item.certificateCode = certificateCode
        item.accountCode = accountCode
        item.accountStatus = accountStatus
        item.accountType = accountType
        item.balance = balance
        item.totalRecharge = totalRecharge
        item.userCode = userCode
        item.frontImgAddr = frontImgAddr
        item.backImgAddr = backImgAddr
        item.signOldCard = signOldCard
        item.signHadPwd = signHadPwd
        item.isECard = certificateType == .ELECTRONIC_CARD
        item.availableFamilyQuantity = 3-cardDetailDTOList.count
        return item
    }
}

///阅读卡余额
class CardBalanceModel: HandyJSON {
    required init() {}
    ///礼品卡总余额
    var giftCardTotalAmount: Double = 0
    ///阅读卡总余额
    var prepaidCardTotalAmount: Double = 0
    ///总余额
    var totalAmount: Double = 0
    /// 亲情卡数量
    var familyTotalQuantity:Int = 0
    /// 阅读卡数量
    var prepaidTotalQuantity:Int = 0
    /// 礼品卡数量
    var giftTotalQuantity:Int = 0
    
    func mapping(mapper: HelpingMapper) {
        mapper <<<
            giftCardTotalAmount <-- "giftTotalBalance"
        mapper <<<
            prepaidCardTotalAmount <-- "prepaidTotalBalance"
        mapper <<<
            totalAmount <-- "totalBalance"
    }
}

enum StoreCardSubType: String, HandyJSONEnum {
    case mainCard = "PRIMARY_ACCOUNT"
    case familyCard = "SUB_ACCOUNT"
}

///阅读卡列表
class CardListModel: NSObject,HandyJSON {
    required override init() {}
    ///账户编码
    var accountCode: String = ""
    ///账户状态
    var accountStatus: CardAccountStatusType = .OPEN
    ///卡片类型
    var accountType: CardAccountType = .ACCOUNT_PREPAID_CARD
    ///余额
    var balance: Double = 0
    ///凭证编码=印刷卡号
    var certificateCode: String = ""
    ///管控状态
    var certificateControlStatusEnum: CardControlDetailsType?
    ///累计充值金额
    var totalRecharge: Double = 0
    ///用户编码
    var userCode: String = ""
    ///卡片正面图片
    var frontImgAddr: String = ""
    ///卡片反面图片
    var backImgAddr: String = ""
    /// 是否老卡
    var signOldCard = false
    /// 密码状态(未设密码，已设密码)
    var signHadPwd = true
    /// 购卡时间
    var buyCardDate: String = ""
    /// 是否是电子卡
    var isECard: Bool = false
    /// 电子卡状态
    var eCardStatus: ECardStatus = .UN_BOUND
    /// 好友
    var chum: FollowUserModel =  FollowUserModel()
    ///卡片类型
    var certificateTypeEnum: CertificateType = .ENTITY_CARD
    
    /// 可绑定亲情卡数量
    var availableFamilyQuantity: Int = 3
    
    /// 当前绑定亲情卡数量
    var familyQuantity: Int = 0
    /// 账户等级. 主卡：PRIMARY_ACCOUNT. 副卡：SUB_ACCOUNT,可用值:PRIMARY_ACCOUNT,SUB_ACCOUNT
    var accountLevel:StoreCardSubType = .mainCard
    /// 限额周期. accountLeve=SUB_ACCOUNT时使用,可用值:DAY
    var limitPeriod = ""
    /// 剩余额度. accountLeve=SUB_ACCOUNT时使用
    var remainderBalance: Double = 0
    /// 限额. accountLeve=SUB_ACCOUNT时使用
    var subAccountLimit: Double = 0
    func mapping(mapper: HelpingMapper) {
        mapper <<<  eCardStatus <-- "cardBinDingEnum"
        mapper <<<  chum <-- "userInfoVo"
    }
    
    func didFinishMapping() {
        self.isECard = self.certificateTypeEnum == .ELECTRONIC_CARD
    }
}


///电子卡
class ElectronicCardModel: NSObject,HandyJSON {
    required override init() {}
    ///余额
    var balance: Double = 0
    ///凭证编码=印刷卡号
    var certificateCode: String = ""
    ///电子卡内容
    var certificateDetailResVo: CardListModel = CardListModel()
    ///充值金额
    var topUpAmount: Double = 0
    /// 时间
    var promiseTime: String = ""
    ///卡片类型
    var certificateTypeEnum: CertificateType = .ENTITY_CARD
}

enum CardAccountStatusType: String, HandyJSONEnum {
    ///
    case OPEN
    ///
    case CLOSE
}

enum CardAccountType: String, HandyJSONEnum {
    ///
    case ACCOUNT_PREPAID_CARD
    ///
    case ACCOUNT_GIFT_CARD
    var description: String {
        switch self {
        case .ACCOUNT_PREPAID_CARD:
            return "阅读卡"
        case .ACCOUNT_GIFT_CARD:
            return "礼品卡"
        }
    }
}

enum CardType: String, HandyJSONEnum {
    ///
    case PREPAID_CARD
    ///
    case GIFT_CARD
    var description: String {
        switch self {
        case .PREPAID_CARD:
            return "阅读卡"
        case .GIFT_CARD:
            return "礼品卡"
        }
    }
}

enum ECardStatus: String, HandyJSONEnum {
    ///
    case UN_BOUND
    ///
    case BIND_YOUR_SELF
    ///
    case PRESENTED
    var description: String {
        switch self {
        case .UN_BOUND:
            return "正常"
        case .BIND_YOUR_SELF:
            return "已绑定"
        case .PRESENTED:
            return "已赠送"
        }
    }
}


enum CertificateType: String, HandyJSONEnum {
    case ENTITY_CARD // 实体卡
    case ELECTRONIC_CARD //电子卡
}


enum CardCertificateStatusType: String, HandyJSONEnum {
    /// 待激活
    case WAIT_ACTIVE
    /// 正常
    case NORMAL
    /// 已作废
    case INVALID
}

enum CardControlDetailsType: String, HandyJSONEnum {
    /// 暂停激活
    case PAUSE_ACTIVE
    /// 锁定
    case LOCK
    /// 冻结
    case BLOCK
    /// 挂失
    case LOSS
}
