//
//  MyAfterReordViewModel.swift
//  SISYPHE
//
//  Created by 我心永恒 on 2020/9/2.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import Differentiator

import UIKit

class MyAfterReordViewModel: QViewModel {

    var dataList = BehaviorRelay(value: [SectionModel<String, OrderListDetailModel>]())
    var afterList = BehaviorRelay(value: [OrderListDetailModel]())
    var index: Int = 1
    var pageSize = 10
    var sourceOrderCode = ""
    override init() {
        super.init()
    }

}
extension MyAfterReordViewModel {
    func afterRecordList(isLoadMore: Bool = false) {
        if !isLoadMore {
            index = 1
        }
        var params = [String: Any]()
        params["pageNum"] = index
        params["pageSize"] = pageSize
        params["sourceOrderCode"] = sourceOrderCode
        QNetworking.request(QOrderApi.afterList(params: params).mapi) { (model) in
            if model.code == .success {
                var isScrollTop = false
                var items = self.afterList.value
                if (items.count > self.pageSize) && self.index == 1 {//当下拉刷新且大于10条
                    isScrollTop = true
                }
                if self.index == 1 {
                    items.removeAll()
                }
                if let array = model.transform(type: OrderListDetailModel.self, data: model.data?["records"] as? [Any]) {
                    items.append(contentsOf: array)
                }
                self.afterList.accept(items)

                if self.index == model.pages || model.pages == 0 {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                    self.index += 1
                }

                if isScrollTop {
                    self.resultObject.onNext(.next(nil))
                }
            } else {
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
                self.resultObject.onNext(.refresh(false))
                self.resultObject.onNext(.toast(model.message ?? "订单获取失败"))
            }
        }
    }

    func afterList(_ isLoadMore: Bool = false, type: QAfterOrderState) {
        if !isLoadMore {
            index = 1
        }
        var params = [String: Any]()
        params["pageNum"] = index
        params["pageSize"] = pageSize
        params["afterOderStatus"] = type.rawValue
        QNetworking.request(QOrderApi.afterList(params: params).mapi) { (model) in
            if model.code == .netLost {
                self.resultObject.onNext(.lost)
                return
            }
            if model.code == .success {
                var isScrollTop = false
                var items = self.afterList.value
                if (items.count > self.pageSize) && self.index == 1 {//当下拉刷新且大于10条
                    isScrollTop = true
                }
                if self.index == 1 {
                    items.removeAll()
                }
                if let array = model.transform(type: OrderListDetailModel.self, data: model.data?["records"] as? [Any]) {
                    items.append(contentsOf: array)
                }
                self.afterList.accept(items)

                if self.index == model.pages || model.pages == 0 {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                    self.index += 1
                }

                if isScrollTop {
                    self.resultObject.onNext(.next(nil))
                }
            } else {
                self.resultObject.onNext(.lost)
                self.resultObject.onNext(.refresh(false))
                self.resultObject.onNext(.toast(model.message ?? "订单获取失败"))
            }
        }
    }

}
