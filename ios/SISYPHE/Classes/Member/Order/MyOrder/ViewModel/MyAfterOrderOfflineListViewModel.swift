//
//  MyAfterOrderOfflineListViewModel.swift
//  SISYPHE
//
//  Created by blank on 2023/3/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import Differentiator


import UIKit

enum MyAfterOrderOfflineListCellType:String {
    case number = "订单"
    case goods = "商品"
    case additionaHeader = "附属商品header"
    case additiona = "附属商品"
    case gifsHeader = "赠品header"
    case gifs = "赠品"
    case price = "价格"
    case mark = "退款原因"
    case askCard = "卡"
}

class MyAfterOrderOfflineListViewModel: NSObject {
        
    private var index: Int = 1
    private var pageSize = 10
    
    var orderCode = ""
    
    ///接口返回后页面对应操作
    let resultObject = PublishSubject<QResultAction>()
    ///分页刷新状态
    let refreshStatus = BehaviorRelay<QZHRefreshStatus>(value: .none)
    
    var dataList = BehaviorRelay(value: [SectionModel<MyAfterOrderOfflineModel, Any>]())
    
    func loadAfterOrderOfflineList(_ isLoadMore: Bool = false) {
        if !isLoadMore {
            index = 1
        }
        var params = [String: Any]()
        params["pageNum"] = index
        params["pageSize"] = pageSize
        if !orderCode.isEmpty {
            params["orderCode"] = orderCode
        }
        QNetworking.request(QOrderApi.orderOfflineAfterList(params: params).mapi) { [weak self] (responseModel) in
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
                }
                
                if let array = responseModel.transform(type: MyAfterOrderOfflineModel.self, data: responseModel.data?["records"] as? [Any]) {
                    array.forEach { orderModel in
                        var sectiontItems = [SectionModel<MyAfterOrderOfflineListCellType, Any>]()
                        sectiontItems.append(SectionModel(model: MyAfterOrderOfflineListCellType.number, items: [orderModel]))
                        
                        orderModel.goodsList.forEach { goodModel in
                            sectiontItems.append(SectionModel(model: MyAfterOrderOfflineListCellType.goods, items: [goodModel]))
                        }
                        
                        orderModel.askCardList.forEach { goodModel in
                            sectiontItems.append(SectionModel(model: MyAfterOrderOfflineListCellType.askCard, items: [goodModel]))
                        }
                        
                        if orderModel.additionalList.count > 0 {
                            sectiontItems.append(SectionModel(model: MyAfterOrderOfflineListCellType.additionaHeader, items: [""]))
                            orderModel.additionalList.forEach { goodModel in
                                sectiontItems.append(SectionModel(model: MyAfterOrderOfflineListCellType.additiona, items: [goodModel]))
                            }
                        }
                        
                        if orderModel.giftList.count > 0 {
                            sectiontItems.append(SectionModel(model: MyAfterOrderOfflineListCellType.gifsHeader, items: [""]))
                            orderModel.giftList.forEach { goodModel in
                                sectiontItems.append(SectionModel(model: MyAfterOrderOfflineListCellType.gifs, items: [goodModel]))
                            }
                        }
                        
                        sectiontItems.append(SectionModel(model: MyAfterOrderOfflineListCellType.price, items: [orderModel]))
                        sectiontItems.append(SectionModel(model: MyAfterOrderOfflineListCellType.mark, items: [orderModel]))
                        items.append(SectionModel(model: orderModel, items: sectiontItems))
                    }
                }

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
