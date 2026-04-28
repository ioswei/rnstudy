//
//  OfflineAfterVModel.swift
//  SISYPHE
//
//  Created by Link on 2023/2/28.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class OfflineAfterVModel: QViewModel {
    var afterId: String?
    let afterModel = BehaviorRelay<OfflineAfterModel?>(value: nil)
    
    func afterDetail() {
        var params = [String: Any]()
        params["afterSaleOrderCode"] = afterId
        QNetworking.request(QOrderApi.offlineAfterDetail(params: params).mapi) { (model) in
            if model.code == .netLost { return }
            if model.code == .success {
                if let detail = model.transform(type: OfflineAfterModel.self) {
//                    if detail.orderStatus == .partSend || detail.orderStatus == .unrecive || (detail.orderStatus == .sucess && detail.afterSaleType == .replace) {
//                        self.shipmentNet()
//                    }
                    self.afterModel.accept(detail)
                }
            } else {
                if self.afterModel.value == nil {
                    self.afterModel.accept(nil)
                }
                self.resultObject.onNext(.toast(model.message ?? "售后详情获取失败"))
            }
        }
    }
}
