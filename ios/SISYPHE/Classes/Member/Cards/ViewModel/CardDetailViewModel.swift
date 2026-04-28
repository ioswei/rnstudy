//
//  CardDetailViewModel.swift
//  SISYPHE
//
//  Created by AWL_Wang on 2022/4/24.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QPageSize


import UIKit

class CardDetailViewModel: QViewModel {
    
    var pageNum: Int = 1
    var certificateCode = ""
    var accountType: CardAccountType = .ACCOUNT_PREPAID_CARD
    var orderDetailHeaderRelay = BehaviorRelay(value: CardDetailModel())
    var orderDetailListRelay = BehaviorRelay(value: [CardDetailListModel]())
    
    var selIndex: Int = 0
    
    override init() {
        super.init()
        
    }
    
    func loadListNet(firstPage: Bool = true) {
        
        if firstPage {
            pageNum = 1
        }
        var parameters = ["isQueryAll": selIndex == 0, "pageNum": self.pageNum, "pageSize": QPageSize] as [String: Any]
        if selIndex == 0 || selIndex == 1 {// 查询自己
            parameters["certificateCode"] = self.certificateCode
        } else {
            parameters["certificateCode"] = self.orderDetailHeaderRelay.value.subValueCardDetailDTOList[selIndex-2].certificateCode
        }
        
        QNetworking.request(CardsApi.queryTradeRecordPageable(parameters: parameters).mapi) { model in
            
            if model.code == .success {
                
                if let responseList = model.transform(type: CardDetailListModel.self, data: model.data?["records"] as? [Any]) {
                    if self.pageNum == 1 {
                        self.orderDetailListRelay.accept(responseList)
                    } else {
                        var list = self.orderDetailListRelay.value
                        list.append(contentsOf: responseList)
                        self.orderDetailListRelay.accept(list)
                    }
                } else {
                    if self.pageNum == 1 {
                        self.orderDetailListRelay.accept([CardDetailListModel]())
                    }
                }
                
                if self.pageNum == model.pages || model.pages == 0 {
                    self.refreshStatus.accept(.noMoreData)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.pageNum += 1
            } else {
                self.refreshStatus.accept(.endFooterRefresh)
                self.refreshStatus.accept(.noMoreData)
                QToast(message: model.message ?? "获取数据失败")
            }
        }
    }
    
    func loadHeaderNet() {
        let parameters: [String: Any] = ["certificateCode": certificateCode]
        
        QNetworking.request(CardsApi.getValueCardDetailByCertificateCode(parameters: parameters).mapi) { (model) in
            if model.code == .success {
                if let model = model.transform(type: CardDetailModel.self) {
                    self.orderDetailHeaderRelay.accept(model)
                }
            }
        }
    }
    
    /// 获取情亲卡开关
    func fetchFamilyCardSwitch(resultBlock: ((Bool) -> Void)? = nil) {
        QNetworking.request(CardsApi.familyCardSwitch(parameters: [:]).mapi) { (response) in
            if response.code == .success {
                let flag: Bool = response.data as? Bool ?? false
                resultBlock?(flag)
            }else{
                resultBlock?(true)
            }
        }
    }
    
    /// 亲情卡注销检验
    func fetchFamilyCancleCheck(primaryCertificateCode:String, resultBlock: (() -> Void)? = nil) {
        let parameters: [String: Any] = ["certificateCode": primaryCertificateCode]
        QNetworking.request(CardsApi.familyCardCancleCheck(parameters: parameters).mapi) { (response) in
            if response.code == .success {
                resultBlock?()
            }else{
                QToast(message: response.message ?? "服务器异常")
            }
        }
    }
}
