//
//  CardViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import typealias SiSYPHEBase.Function

import UIKit
import RxCocoa

class CardViewModel: QViewModel {
    private static let userDefaults = UserDefaults(suiteName: "SiSYPHEUserCards")
    private var group: DispatchGroup = DispatchGroup()
    /// 余额
    var balanceModel: CardBalanceModel = CardBalanceModel()
    /// 礼品卡
    var giftListModel: [CardListModel] = [CardListModel]()
    /// 阅读卡
    var prepaidListModel: [CardListModel] = [CardListModel]()
    /// 亲情卡
    var familyListModel: [FamilyWaitReceiveModel] = [FamilyWaitReceiveModel]()
    
    /// 亲情卡开关
    var familySwitch = true
    
    /// 网络请求状态
    var networkingRquestCode: QResp = .none
    
    var choseCardList: [CardListModel] = [CardListModel]()
    
    /// 上报卡包协议状态
    open class var reportCardsAgreementStatus: Bool {
        get {
            return self.userDefaults?.bool(forKey: "reportCardsAgreementStatus") ?? false
        }
        set {
            self.userDefaults?.setValue(newValue, forKey: "reportCardsAgreementStatus")
        }
    }
    /// 获取电子卡入口开关协议
    /// - Parameter statusBlock: true 关闭， false 打开
    func queryElectronicsCardStatus(_ showLoading: Bool = true, statusBlock: ((Bool) -> Void)? = nil) {
        QNetworking.request(CardsApi.queryElectronicsCardStatus(parameters: ["showLoading": showLoading]).mapi) { (response) in
            if response.code == .success {
                if let status = response.data as? Bool {
                    statusBlock?(status)
                    return
                }
            }
            statusBlock?(true)
        }
    }
    /// 获取用户阅读卡协议同意记录
    /// - Parameter statusBlock: true 已同意过， false为同意过
    func queryCardAlertProtocolsRecord(_ showLoading: Bool = true, statusBlock: ((Bool) -> Void)? = nil) {
        QNetworking.request(CardsApi.cardAgreementAgreeRecord(parameters: ["showLoading": showLoading]).mapi) { (response) in
            if response.code == .success {
                if let status = response.data as? Bool {
                    statusBlock?(status)
                    return
                }
            }
            statusBlock?(CardViewModel.reportCardsAgreementStatus)
        }
    }
    
    ///阅读卡协议同意上报
    /// - Parameter statusBlock: true 上报成功 上报失败
    func reportCardAlertProtocolsRecord(_ showLoading: Bool = true, statusBlock: ((Bool) -> Void)? = nil) {
        QNetworking.request(CardsApi.cardAgreementAgreeReport(parameters: ["showLoading": showLoading]).mapi) { (response) in
            if response.code == .success {
                CardViewModel.reportCardsAgreementStatus = true
            }
            statusBlock?(true)
        }
    }
    
    /// 获取卡片列表和卡片余额
    /// - Parameter refreshBlock: 刷新回调
    func fetchCardsList(refreshBlock: Function?) {
        self.fetchCardsList(type: .PREPAID_CARD)
        self.fetchCardsList(type: .GIFT_CARD)
        self.fetchFamilyCardSwitch()
        self.group.notify(queue: DispatchQueue.main) {
            self.balanceModel.totalAmount = self.balanceModel.giftCardTotalAmount + self.balanceModel.prepaidCardTotalAmount
            refreshBlock?()
        }
    }
    
    /// 获取情亲卡开关
    func fetchFamilyCardSwitch() {
        self.group.enter()
        QNetworking.request(CardsApi.familyCardSwitch(parameters: [:]).mapi) { (response) in
            if response.code == .success {
                let flag: Bool = response.data as? Bool ?? false
                self.familySwitch = flag
            }
            self.group.leave()
        }
    }
    
    func queryUserTotalBalance(refreshBlock: ((CardAmountModel) -> Void)?) {
        QNetworking.request(CardsApi.queryUserTotalBalance.mapi) { (response) in
            if response.code == .success {
                if let amountModel = response.transform(type: CardAmountModel.self) {
                    refreshBlock?(amountModel)
                }
            }else{
                if let msg = response.message {
                    QToast(message: msg)
                }
            }
        }
    }
    
    /// 获取阅读卡列表
    /// - Parameter type: 卡片类型
    private func fetchCardsList(type: CardType = .GIFT_CARD) {
        self.group.enter()
        let params: [String: Any] = ["cardTypeEnum": type.rawValue]
        QNetworking.request(CardsApi.queryUserValueCardList(parameters: params).mapi) { (response) in
            self.networkingRquestCode = response.code
            if response.code == .success {
                //卡片余额
                if let balance = response.transform(type: CardBalanceModel.self) {
                    if type == .GIFT_CARD {
                        self.balanceModel.giftTotalQuantity = balance.giftTotalQuantity
                        self.balanceModel.giftCardTotalAmount = balance.giftCardTotalAmount
                    } else {
                        self.balanceModel.prepaidTotalQuantity = balance.prepaidTotalQuantity
                        self.balanceModel.prepaidCardTotalAmount = balance.prepaidCardTotalAmount
                        self.balanceModel.familyTotalQuantity = balance.familyTotalQuantity
                    }
                }
                //卡片列表
                if let cardsList = response.data?["valueCardListDTOList"] as? [Any] {
                    if let listModel = response.transform(type: CardListModel.self, data: cardsList) {
                        if type == .GIFT_CARD {
                            self.giftListModel = listModel
                        } else {
                            self.prepaidListModel = listModel
                        }
                    }
                } else {
                    if type == .GIFT_CARD {
                        self.giftListModel = [CardListModel]()
                    } else {
                        self.prepaidListModel = [CardListModel]()
                    }
                }
                
                //亲情卡列表
                if type == .PREPAID_CARD {
                    if let cardsList = response.data?["familyCertificateAwaitGetRecordDTOList"] as? [Any] {
                        if let listModel = response.transform(type: FamilyWaitReceiveModel.self, data: cardsList) {
                            self.familyListModel = listModel
                        }
                    } else {
                        self.familyListModel = [FamilyWaitReceiveModel]()
                    }
                }
            }
            self.group.leave()
        }
    }
    
    /// 查询旧储值卡是否首次查询详情
    func getOldValueCardFirstEntry(certificateCode: String, resultBlock:((Bool) -> Void)? = nil) {
        QNetworking.request(CardsApi.getOldValueCardFirstEntry(parameters: ["certificateCode":certificateCode]).mapi) { (response) in
            if response.code == .success {
                let flag: Bool = response.data as? Bool ?? false
                resultBlock?(flag)
            }else{
                QToast(message: response.message ?? "")
            }
        }
    }
    
    /// 旧储值卡首次进入查询详情上报
    func oldValueCardFirstReport(certificateCode: String) {
        let parameters = ["certificateCode": certificateCode]
        QNetworking.request(CardsApi.oldValueCardFirstReport(parameters: parameters).mapi) { response in
            if response.code == .success {
            } else {
                QToast(message: response.message ?? "")
            }
        }
    }
    
    /// 获取卡片列表和卡片余额
    /// - Parameter refreshBlock: 刷新回调
    func fetchOpenFamilyCardsList(resultBlock:(([CardListModel]) -> Void)? = nil) {
        QNetworking.request(CardsApi.familyChoseCard(parameters: [:]).mapi) { (response) in
            if response.code == .success {
                if let listModel = response.transform(type: CardListModel.self, data: response.data as? [Any]) {
                    self.choseCardList = listModel
                    resultBlock?(listModel)
                } else {
                    self.choseCardList = []
                    resultBlock?([])
                }
            } else {
                QToast(message: response.message ?? "获取卡列表失败")
            }
        }
    }
    
    
}
