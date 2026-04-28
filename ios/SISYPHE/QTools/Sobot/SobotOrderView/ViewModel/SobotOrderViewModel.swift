//
//  SobotOrderViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/12.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QPageSize

import UIKit


class SobotOrderViewModel: QViewModel {

    var orderList = [OrderListModel]()
    var offlineOrderList = [MyOrderOfflineModel]()

    func loadOrderList() {
        let pageSize = QPageSize
        let currentPage = self.orderList.count > 0 ? (self.orderList.count - 1) / 10 + 1 : 0
        let parameters = ["pageNum": currentPage + 1, "pageSize": pageSize]
        QNetworking.request(QOrderApi.orderList(params: parameters, verification: "SobotOrder").mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let responseList = response.transform(type: OrderListModel.self, data: response.data?["records"] as? [Any]) {
                    if currentPage == 0 {
                        self.orderList.removeAll()
                    }
                    self.orderList.append(contentsOf: responseList)
                    self.refreshObject.onNext(nil)

                    if responseList.count == pageSize {
                        self.refreshStatus.accept(.endFooterRefresh)
                    } else {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
            } else {
                if response.code != .cancle {
                    QToast(message: response.message ?? "获取订单信息失败")
                }
                self.refreshStatus.accept(.endFooterRefresh)
            }
        }
    }
    
    func loadofflineOrderList() {
        let pageSize = QPageSize
        let currentPage = self.offlineOrderList.count > 0 ? (self.offlineOrderList.count - 1) / 10 + 1 : 0
        let parameters = ["pageNum": currentPage + 1, "pageSize": pageSize]
        QNetworking.request(QOrderApi.orderOfflineList(params: parameters).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let responseList = response.transform(type: MyOrderOfflineModel.self, data: response.data?["records"] as? [Any]) {
                    if currentPage == 0 {
                        self.offlineOrderList.removeAll()
                    }
                    self.offlineOrderList.append(contentsOf: responseList)
                    self.refreshObject.onNext(nil)
                    
                    if responseList.count == pageSize {
                        self.refreshStatus.accept(.endFooterRefresh)
                    } else {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
            } else {
                if response.code != .cancle {
                    QToast(message: response.message ?? "获取订单信息失败")
                }
                self.refreshStatus.accept(.endFooterRefresh)
            }
        }
    }
}
