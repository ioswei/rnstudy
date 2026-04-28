//
//  CardOperationRecordsViewModel.swift
//  SISYPHE
//
//  Created by xue on 2022/4/25.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import Foundation
import RxCocoa

class CardOperationRecordsViewModel: QViewModel {
    
    var pageNum: Int = 1
    var certificateCode = ""
    var operationRecordsRelay = BehaviorRelay(value: [CardOperationRecordsModel]())
    
    func fetchOperationRecords(firstPage: Bool = true) {
        if firstPage {
            self.pageNum = 1
        }
        let parameters = ["certificateCode": self.certificateCode, "pageNum": self.pageNum, "pageSize": 15] as [String: Any]
        QNetworking.request(CardsApi.queryValueCardOperationLog(parameters: parameters).mapi) { model in
            if model.code == .success {
                if let responseList = model.transform(type: CardOperationRecordsModel.self, data: model.data?["records"] as? [Any]) {
                    if self.pageNum == 1 {
                        self.operationRecordsRelay.accept(responseList)
                    } else {
                        var list = self.operationRecordsRelay.value
                        list.append(contentsOf: responseList)
                        self.operationRecordsRelay.accept(list)
                    }
                }
                if self.pageNum == model.pages || model.pages == 0 {
                    self.refreshStatus.accept(.noMoreData)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                    self.pageNum += 1
                }
            } else {
                self.refreshStatus.accept(.endFooterRefresh)
                QToast(message: model.message ?? "获取数据失败")
            }
        }
    }
    
    func fetchFamilyCardOperationRecords() {
        let parameters = ["certificateCode": self.certificateCode] as [String: Any]
        QNetworking.request(CardsApi.queryFamilyCardOperationLog(parameters: parameters).mapi) { model in
            if model.code == .success {
                if let responseList = model.transform(type: CardOperationRecordsModel.self, data: model.data as? [Any]) {
                    self.operationRecordsRelay.accept(responseList)
                }
            } else {
                QToast(message: model.message ?? "获取数据失败")
            }
        }
    }
}
