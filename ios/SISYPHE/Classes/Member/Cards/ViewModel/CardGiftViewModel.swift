//
//  CardGiftViewModel.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/4.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SwifterSwift

class CardGiftViewModel: QViewModel {
    var certificateCode = ""
    var phone = ""
    var phoneAreaCode = ""
    var dailyLimitAmount: String?
    var password = ""

    /// 赠卡校验
    func preGiftCardVerification(certificateCode:String, dailyLimitAmount:String?, phone:String, phoneAreaCode: String, resultBlock:(() -> Void)? = nil) {
        self.certificateCode = certificateCode
        self.phone = phone
        self.phoneAreaCode = phoneAreaCode
        self.dailyLimitAmount = dailyLimitAmount
        var parameters = ["certificateCode": certificateCode,"phone":phone,"phoneAreaCode":phoneAreaCode]
        if let dailyLimitAmount = dailyLimitAmount {
            parameters["dailyLimitAmount"] = dailyLimitAmount
        }
        QNetworking.request(CardsApi.preGiftCardVerification(parameters: parameters).mapi) { (response) in
            if response.code == .success {
                resultBlock?()
            } else {
                QToast(message: response.message ?? "赠卡校验失败")
            }
        }
    }
    
    /// 赠卡
    func cardGifting(password: String, resultBlock:((CardGiftModel, String) -> Void)? = nil) {
        self.password = password
        var parameters = ["certificateCode": certificateCode,"phone":phone,"phoneAreaCode":phoneAreaCode,"password":password]
        if let dailyLimitAmount = dailyLimitAmount {
            parameters["dailyLimitAmount"] = dailyLimitAmount
        }
        QNetworking.request(CardsApi.cardGifting(parameters: parameters).mapi) { (response) in
            if response.code == .success {
                if let item = response.transform(type: CardGiftModel.self) {
                    resultBlock?(item,"")
                }
            } else {
                resultBlock?(CardGiftModel(),response.message ?? "赠卡失败")
            }
        }
    }

    /// 赠卡记录
    /// - Parameter refreshBlock: 刷新回调
    func fetchGiftRecordCardsList(certificateCode: String, resultBlock:(([CardGiftRecordModel]) -> Void)? = nil) {
        QNetworking.request(CardsApi.getGiftRecord(parameters: ["certificateCode":certificateCode]).mapi) { (response) in
            if response.code == .success {
                if let listModel = response.transform(type: CardGiftRecordModel.self, data: response.data as? [Any]) {
                    resultBlock?(listModel)
                }
            } else {
                QToast(message: response.message ?? "获取赠卡记录失败")
            }
        }
    }
    
    func deleteGiftRecord(inviteId: String, resultBlock:(() -> Void)? = nil) {
        QNetworking.request(CardsApi.deleteGiftCardRecord(parameters: ["inviteId":inviteId]).mapi) { (response) in
            if response.code == .success {
                resultBlock?()
            } else {
                QToast(message: response.message ?? "删除记录失败")
            }
        }
    }
    
    func cancleSendGiftRecord(inviteId: String, resultBlock:(() -> Void)? = nil) {
        QNetworking.request(CardsApi.cancelGift(parameters: ["inviteId":inviteId]).mapi) { (response) in
            if response.code == .success {
                resultBlock?()
            } else {
                QToast(message: response.message ?? "取消赠送失败")
            }
        }
    }
    
    func receiveFamilyCard(inviteId:Int, password:String,  resultBlock:((CardDetailModel) -> Void)? = nil) {
        QNetworking.request(CardsApi.fetchFamilyCard(parameters: ["inviteId":"\(inviteId)","password":password]).mapi) { (response) in
            if response.code == .success {
                if let item = response.transform(type: CardDetailModel.self) {
                    resultBlock?(item)
                } else {
                    resultBlock?(CardDetailModel())
                }
            } else {
//                resultBlock?(response.message ?? "领取亲情卡失败")
            }
        }
    }
    
    func changeLimitFamilyCard(certificateCode:String, cleanLimit:Bool, subAccountLimit:String, resultBlock:((String) -> Void)? = nil) {
        QNetworking.request(CardsApi.changeLimitCard(parameters: ["certificateCode":certificateCode,"cleanLimit":cleanLimit,"subAccountLimit":subAccountLimit]).mapi) { (response) in
            if response.code == .success {
                resultBlock?("")
            } else {
                QToast(message: response.message ?? "修改限额失败")
            }
        }
    }
    
    class func shareToFamily(shareUrl: String, userName: String, resultBlock:((Bool) -> Void)? = nil) {
        QWeixin.share.exp_shareUrl(title: "\(userName)赠送了你一张西西弗亲情卡",
                                   content: "快来领取吧！~",
                                   url: shareUrl,
                                   thumImage: UIImage.init(named: "card_share_icon"),
                                   isTimeline: false) { (flag, _) in
                    resultBlock?(flag)
        }
    }
}
