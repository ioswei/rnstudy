//
//  CardsApi.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import Moya
import SwiftUI
import UIKit

enum CardsApi: SNetworkingProtocol {
    ///阅读卡协议同意上报
    case cardAgreementAgreeReport(parameters: [String: Any])
    ///获取用户阅读卡协议同意记录
    case cardAgreementAgreeRecord(parameters: [String: Any])
    ///获取阅读卡列表
    case queryUserValueCardList(parameters: [String: Any])
    ///App查看完整阅读卡号，验证短信
    case cardVerificationCode(parameters: [String: Any])
    /// 校验密码
    case verifyPassword(parameters: [String: Any])
    /// 查询存值卡操作日志
    case queryValueCardOperationLog(parameters: [String: Any])
    /// 查询亲情卡操作日志
    case queryFamilyCardOperationLog(parameters: [String: Any])
    ///获取阅读卡详情
    case getValueCardDetailByCertificateCode(parameters: [String: Any])
    ///阅读卡查询交易记录
    case queryTradeRecordPageable(parameters: [String: Any])
    ///App查看完整阅读卡卡号发送短信
    case getFullCardNumberSendSMS(parameters: [String: Any])
    ///App查看完整阅读卡，验证短信
    case appValueCardVerificationCode(parameters: [String: Any])
    ///阅读卡、礼品卡验证
    case valueCardVerify(parameters: [String: Any])
    ///阅读卡激活码验证
    case certificateActivationCodeCheck(parameters: [String: Any])
    ///阅读卡激活且绑定
    case valueCardActivateAndBind(parameters: [String: Any])
    ///阅读卡解除绑定
    case valueCardUnbindCertificate(parameters: [String: Any])
    /// 弱密码校验
    case badPasswordVerify(parameters: [String: Any])
    ///阅读卡发送短信
    case valueCardSendSMS(parameters: [String: Any])
    /// 储值卡绑定
    case valueCardBinding(parameters: [String: Any])
    /// 解除锁定
    case cancelLockCertificate(parameters: [String: Any])
    /// 储值卡验证短信
    case valueCardVerifyVerificationCode(parameters: [String: Any])
    /// 挂失
    case lossCertificate(parameters: [String: Any])
    /// 取消挂失
    case cancelLossCertificate(parameters: [String: Any])
    /// 储值卡修改密码、忘记密码
    case modifyPassword(parameters: [String: Any])
    /// 查询旧储值卡是否首次查询详情
    case getOldValueCardFirstEntry(parameters: [String: Any])
    /// 旧储值卡首次进入查询详情上报
    case oldValueCardFirstReport(parameters: [String: Any])
    /// 查询用户储值卡总余额
    case queryUserTotalBalance
    /// 查询电子卡列表
    case queryElectronicsCardList(parameters: [String: Any])
    /// 查询电子卡兑换码
    case queryElectronicsExchangeCode(parameters: [String: Any])
    /// 电子卡绑定
    case electronicsCardBind(parameters: [String: Any])
    /// 查询电子卡的兑换码是否有效
    case validityElectronicsCardCode(parameters: [String: Any])
    /// 查询电子卡入口状态
    case queryElectronicsCardStatus(parameters: [String: Any])
    /// 用户选卡列表
    case familyChoseCard(parameters: [String: Any])
    /// 赠卡校验
    case preGiftCardVerification(parameters: [String: Any])
    /// 赠送亲情卡
    case cardGifting(parameters: [String: Any])
    ///  查询赠送记录
    case getGiftRecord(parameters: [String: Any])
    ///  取消赠送
    case cancelGift(parameters: [String: Any])
    ///  删除赠送记录
    case deleteGiftCardRecord(parameters: [String: Any])
    /// 领取亲情卡
    case fetchFamilyCard(parameters: [String: Any])
    /// 修改亲情卡限额
    case changeLimitCard(parameters: [String: Any])
    /// 注销亲情卡
    case cancelFamilyCard(parameters: [String: Any])
    
    /// 查询情亲卡开关
    case familyCardSwitch(parameters: [String: Any])
    
    /// 注销亲情卡检测
    case familyCardCancleCheck(parameters: [String: Any])
    
    var method: Moya.Method {
        switch self {
        case .cardAgreementAgreeReport,
                .cardAgreementAgreeRecord,
                .queryUserValueCardList,
                .getValueCardDetailByCertificateCode,
                .valueCardVerify,
                .badPasswordVerify,
                .valueCardUnbindCertificate,
                .cancelLockCertificate,
                .lossCertificate,
                .cancelLossCertificate,
                .getOldValueCardFirstEntry,
                .oldValueCardFirstReport,
                .queryUserTotalBalance,
                .queryElectronicsExchangeCode,
                .validityElectronicsCardCode,
                .queryElectronicsCardStatus,
                .familyChoseCard,
                .getGiftRecord,
                .familyCardSwitch,
                .queryFamilyCardOperationLog:
            return .get
        default:
            return .post
        }
    }
    
    var path: String {
        switch self {
        case .cardAgreementAgreeReport:
            return "app-application-common-api-v2/mine/valuecard/value-card-agreement-agree-report"
        case .verifyPassword:
            return "app-application-common-api-v2/mine/valuecard/verify-password"
        case .cardAgreementAgreeRecord:
            return "app-application-common-api-v2/mine/valuecard/get-value-card-agreement-agree-record"
        case .queryTradeRecordPageable:
            return "app-application-common-api-v2/mine/valuecard/v2/query-trade-record-pageable"
        case .cardVerificationCode:
            return "app-application-common-api-v2/mine/valuecard/app-value-card-verification-code"
        case .queryUserValueCardList:
            return "app-application-common-api-v2/mine/valuecard/v2/query-user-value-card-list"
        case .queryValueCardOperationLog:
            return "app-application-common-api-v2/mine/valuecard/query-value-card-operation-log"
        case .getValueCardDetailByCertificateCode:
            return "app-application-common-api-v2/mine/valuecard/v2/get-value-card-detail-by-certificate-code"
        case .getFullCardNumberSendSMS:
            return "app-application-common-api-v2/mine/valuecard/get-full-card-number-send-SMS"
        case .appValueCardVerificationCode:
            return "app-application-common-api-v2/mine/valuecard/app-value-card-verification-code"
        case .valueCardVerify:
            return "app-application-common-api-v2/mine/valuecard/value-card-verify"
        case .certificateActivationCodeCheck:
            return "app-application-common-api-v2/mine/valuecard/certificate-activation-code-check"
        case .valueCardActivateAndBind:
            return "app-application-common-api-v2/mine/valuecard/value-card-activate-bind"
        case .badPasswordVerify:
            return "app-application-common-api-v2/mine/valuecard/bad-password-verify"
        case .valueCardSendSMS:
            return "app-application-common-api-v2/mine/valuecard/value-card-send-SMS"
        case .valueCardUnbindCertificate:
            return "app-application-common-api-v2/mine/valuecard/value-card-unbind-certificate"
        case .valueCardBinding:
            return "app-application-common-api-v2/mine/valuecard/value-card-binding"
        case .cancelLockCertificate:
            return "app-application-common-api-v2/mine/valuecard/cancel-lock-certificate"
        case .valueCardVerifyVerificationCode:
            return "app-application-common-api-v2/mine/valuecard/value-card-verify-verification-code"
        case .lossCertificate:
            return "app-application-common-api-v2/mine/valuecard/loss-certificate"
        case .cancelLossCertificate:
            return "app-application-common-api-v2/mine/valuecard/cancel-loss-certificate"
        case .modifyPassword:
            return "app-application-common-api-v2/mine/valuecard/modify-password"
        case .getOldValueCardFirstEntry:
            return "app-application-common-api-v2/mine/valuecard/get-old-value-card-first-entry"
        case .oldValueCardFirstReport:
            return "app-application-common-api-v2/mine/valuecard/old-value-card-first-report"
        case .queryUserTotalBalance:
            return "app-application-common-api-v2/mine/valuecard/query-user-total-balance"
        case .queryElectronicsCardList:
            return "app-application-common-api-v2/mine/electronicsCard/query-user-electronics-cardList"
        case .queryElectronicsExchangeCode:
            return "app-application-common-api-v2/mine/electronicsCard/query-exchange-code"
        case .electronicsCardBind:
            return "app-application-common-api-v2/mine/electronicsCard/electronic-card-bind"
        case .validityElectronicsCardCode:
            return "app-application-common-api-v2/mine/electronicsCard/check-exchange-code"
        case .queryElectronicsCardStatus:
            return "app-application-common-api-v2/mine/electronicsCard/query-electronics-card-off"
        case .familyChoseCard:
            return "app-application-common-api-v2/mine/valuecard/v2/select-card-list"
        case .preGiftCardVerification:
            return "app-application-common-api-v2/familyCard/preGiftCardVerification"
        case .cardGifting:
            return "app-application-common-api-v2/familyCard/cardGifting"
        case .getGiftRecord:
            return "app-application-common-api-v2/familyCard/queryGiftRecords"
        case .cancelGift:
            return "app-application-common-api-v2/familyCard/cancelGift"
        case .deleteGiftCardRecord:
            return "app-application-common-api-v2/familyCard/deleteGiftCardRecord"
        case .fetchFamilyCard:
            return "app-application-common-api-v2/familyCard/pickupGiftCard"
        case .changeLimitCard:
            return "app-application-common-api-v2/familyCard/update-limit"
        case .cancelFamilyCard:
            return "app-application-common-api-v2/familyCard/cancel"
        case .familyCardSwitch:
            return "app-application-common-api-v2/anonymous/familyCard/open"
        case .queryFamilyCardOperationLog:
            return "app-application-common-api-v2/familyCard/query-limit-operation-log"
        case .familyCardCancleCheck:
            return "app-application-common-api-v2/familyCard/cancel-check"
        }
    }
    
    var task: Task {
        switch self {
        case .verifyPassword(let parameters),
                .queryValueCardOperationLog(let parameters),
                .queryTradeRecordPageable(let parameters),
                .getFullCardNumberSendSMS(let parameters),
                .appValueCardVerificationCode(let parameters),
                .cardVerificationCode(let parameters),
                .valueCardActivateAndBind(let parameters),
                .valueCardSendSMS(let parameters),
                .valueCardBinding(let parameters),
                .certificateActivationCodeCheck(parameters:let parameters),
                .valueCardVerifyVerificationCode(let parameters),
                .modifyPassword(let parameters),
                .queryElectronicsCardList(let parameters),
                .electronicsCardBind(let parameters),
                .preGiftCardVerification(let parameters),
                .cardGifting(let parameters),
                .deleteGiftCardRecord(let parameters),
                .cancelGift(let parameters),
                .changeLimitCard(let parameters),
                .cancelFamilyCard(let parameters),
                .fetchFamilyCard(let parameters),
                .familyCardCancleCheck(let parameters):
            return .requestData(parameters.jsonData()!)
        case    .getValueCardDetailByCertificateCode(let parameters),
                .queryUserValueCardList(parameters: let parameters),
                .valueCardVerify(parameters: let parameters),
                .badPasswordVerify(parameters: let parameters),
                .valueCardUnbindCertificate(parameters: let parameters),
                .cancelLockCertificate(parameters: let parameters),
                .lossCertificate(parameters: let parameters),
                .cancelLossCertificate(parameters: let parameters),
                .getOldValueCardFirstEntry(parameters: let parameters),
                .oldValueCardFirstReport(parameters: let parameters),
                .queryElectronicsExchangeCode(parameters: let parameters),
                .validityElectronicsCardCode(parameters: let parameters),
                .familyChoseCard(let parameters),
                .getGiftRecord(let parameters),
                .familyCardSwitch(let parameters),
                .queryFamilyCardOperationLog(let parameters):
            return .requestParameters(parameters: parameters, encoding: self.parameterEncoding)
        default:
            return .requestPlain
        }
    }
    
    // 请求参数类型
    public var parameterEncoding: ParameterEncoding {
        if method == .get {
            return URLEncoding(destination: .queryString, arrayEncoding: .brackets, boolEncoding: .numeric)
        }
        return JSONEncoding.default
    }
    
    /// 显示loading
    var showLoading: Bool {
        switch self {
        case .cardAgreementAgreeRecord(let parameters),
                .queryElectronicsCardStatus(let parameters),
                .cardAgreementAgreeReport(let parameters):
            return parameters["showLoading"] as? Bool ?? true
        case .getValueCardDetailByCertificateCode,
                .valueCardVerify,
                .certificateActivationCodeCheck,
                .valueCardActivateAndBind,
                .badPasswordVerify,
                .valueCardSendSMS,
                .valueCardBinding,
                .queryTradeRecordPageable,
                .appValueCardVerificationCode,
                .modifyPassword,
                .oldValueCardFirstReport,
                .queryValueCardOperationLog,
                .queryElectronicsCardList:
            return false
        default:
            return true
        }
    }
}
