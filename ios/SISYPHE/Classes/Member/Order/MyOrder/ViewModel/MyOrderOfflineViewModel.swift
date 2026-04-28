//
//  MyOrderOfflineViewModel.swift
//  SISYPHE
//
//  Created by blank on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import Differentiator


import UIKit
import Kingfisher

class MyOrderOfflineViewModel: NSObject {
    
    private var index: Int = 1
    private var pageSize = 10
    
    ///接口返回后页面对应操作
    let resultObject = PublishSubject<QResultAction>()
    ///分页刷新状态
    let refreshStatus = BehaviorRelay<QZHRefreshStatus>(value: .none)
    var dataList = BehaviorRelay(value: [SectionModel<String, MyOrderOfflineModel>]())
    let unPayListObject = PublishSubject<Any?>()
    
    // 待支付的数组数据，使用安全数组，避免数据更改读取中的异常
    var unPayList  = QSafeArray<MyOrderOfflineModel>()

    ///关键字(搜索时使用)
    var keyword = ""
    
    func loadOrderList(_ isLoadMore: Bool = false) {
        if !isLoadMore {
            index = 1
        }
        var params = [String: Any]()
        params["pageNum"] = index
        params["pageSize"] = pageSize
        if !keyword.isEmpty {
            params["keyword"] = keyword
        }
        QNetworking.request(QOrderApi.orderOfflineList(params: params).mapi) { [weak self] (responseModel) in
            guard let self = self else { return }
            if responseModel.code == .netLost {
                self.refreshStatus.accept(.endHeaderRefresh)
                self.refreshStatus.accept(.endFooterRefresh)
                self.resultObject.onNext(.lost)
                return
            }
            if responseModel.code == .success {
                
                var items = self.dataList.value
                if self.index == 1 {
                    items.removeAll()
                    self.unPayList.removeAll()
                }
                if let array = responseModel.transform(type: MyOrderOfflineModel.self, data: responseModel.data?["records"] as? [Any]) {
                    let models = array.map { (responseModel) -> SectionModel<String, MyOrderOfflineModel> in
//                        responseModel.orderStatus = OrderStatus.WAIT_PAY
//                        unPayList.append(responseModel)
//                        return SectionModel(model: "pickedUp", items: [responseModel])
//
                        if responseModel.orderType == MyOrderOfflineOrderType.PRE_SALE_SELF_PICKUP {
                            if responseModel.orderStatus == OrderStatus.WAIT_PAY {
                                self.unPayList.append(responseModel)
//                                unPayList.append(responseModel)
                            }
                            return SectionModel(model: "pickedUp", items: [responseModel])
                        }
                        return SectionModel(model: "normal", items: [responseModel])
                    }
                    items.append(contentsOf: models)
                }
                self.unPayListObject.onNext(nil)
                self.dataList.accept(items)
                
                self.refreshStatus.accept(responseModel.hasNextPage ? .none : .noMoreData)
                
                if self.index == responseModel.pages || responseModel.pages == 0 {
                    self.resultObject.onNext(.refresh(true))
                } else {
                    self.resultObject.onNext(.refresh(false))
                    self.index += 1
                }

                if (items.count > self.pageSize) && self.index == 1 && responseModel.hasNextPage {//当下拉刷新且大于10条 且还有下一页
                    self.resultObject.onNext(.next(nil))
                }
            } else {
                self.resultObject.onNext(.failed)
                self.resultObject.onNext(.refresh(false))
                self.resultObject.onNext(.toast(responseModel.message ?? "订单获取失败"))
            }
        }
    }
}
