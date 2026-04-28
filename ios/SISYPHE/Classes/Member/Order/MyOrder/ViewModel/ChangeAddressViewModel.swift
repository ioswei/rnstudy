//
//  ChangeAddressViewModel.swift
//  SISYPHE
//
//  Created by Link on 2023/5/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class ChangeAddressViewModel: QViewModel {
    var changeAddressRelay = BehaviorRelay(value: ChangeAddressModel())
    var changeCheckRelay = BehaviorRelay(value: ChangeCheckModel())
    var changeResultRelay = BehaviorRelay(value: ChangeAddressResultModel())
    
    var choseAddress: QAddressModel = QAddressModel()
    var orderCode = ""
    
    /// 获取修改的地址信息
    func fetchChangeAddress() {
        var params = [String: Any]()
        params["orderCode"] = orderCode
        QNetworking.request(QOrderApi.orderChangeAddress(parameters: params).mapi) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: ChangeAddressModel.self) {
                    self.changeAddressRelay.accept(tempModel)
                }
            } else {
                QToast(message: model.message ?? "网络异常")
            }
        }
    }
    
    /// 预先检查运费是否上浮
    func checkPostagePrice() {
        let requsetAddress = OrderChangeAdressModel.createFrom(addressModel: self.choseAddress)
        requsetAddress.orderCode = self.orderCode
        guard let params = requsetAddress.toJSON() else { return }
        QNetworking.request(QOrderApi.precheckUpdateAddress(parameters: params).mapi) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: ChangeCheckModel.self) {
                    self.changeCheckRelay.accept(tempModel)
                }
            } else {
                QToast(message: model.message ?? "网络异常")
            }
        }
    }
    
    /// 修改地址
    func changeOrderAddress() {
        let requsetAddress = OrderChangeAdressModel.createFrom(addressModel: self.choseAddress)
        requsetAddress.orderCode = self.orderCode
        guard let params = requsetAddress.toJSON() else { return }
        QNetworking.request(QOrderApi.changeOrderAddress(parameters: params).mapi) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: ChangeAddressResultModel.self) {
                    self.changeResultRelay.accept(tempModel)
                }
            } else {
                QToast(message: model.message ?? "网络异常")
            }
        }
    }
}
