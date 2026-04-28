//
//  IntegralRecordViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/11/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QPageSize

import Foundation
import RxCocoa

class IntegralRecordViewModel: QViewModel {
    
    var recordList = [CEIntegralRecordModel]()
    
    func fetchRecordList(refresh: Bool = false, showsLoading: Bool = false) {
        let currentPage = refresh ? 0 : (self.recordList.count - 1) / QPageSize + 1
        let parameters: [String: Any] = [
            "pageNum": currentPage + 1, "pageSize": QPageSize, "showsLoading": showsLoading
        ]
        QNetworking.request(UserApi.integralExchangeRecordsPage(parameters: parameters).mapi) { response in
            if response.code == .success {
                let dictionary = response.data as? [String: Any]
                let records = dictionary?["records"] as? [Any]
                if let array = [CEIntegralRecordModel].deserialize(from: records) as? [CEIntegralRecordModel] {
                    if refresh {
                        self.recordList.removeAll()
                    }
                    self.recordList.append(contentsOf: array)
                    let total = (dictionary?["total"] as? Int) ?? 0
                    self.refreshObject.onNext(nil)
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                        if self.recordList.count >= total {
                            self.refreshStatus.accept(.noMoreData)
                        }
                    } else {
                        self.refreshStatus.accept(self.recordList.count < total ?
                            .endFooterRefresh : .noMoreData)
                    }
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                    QToast(message: "兑换记录数据解析失败")
                }
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.refreshStatus.accept(refresh ? .endHeaderRefresh : .endFooterRefresh)
                if response.code != .netLost {
                    QToast(message: response.message ?? "获取兑换记录失败")
                }
            }
        }
    }
    
    func deleteOrder(at index: Int) {
        let record = self.recordList[index]
        let parameters = ["orderCode": record.orderCode]
        QNetworking.request(QOrderApi.orderClientDelete(params: parameters).mapi) { response in
            if response.code == .success {
                self.recordList.remove(at: index)
                self.resultObject.onNext(.refresh(index))
            } else {
                QToast(message: response.message ?? "删除兑换记录失败")
            }
        }
    }
}
