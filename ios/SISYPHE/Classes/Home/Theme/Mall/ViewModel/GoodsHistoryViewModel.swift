//
//  GoodsHistoryViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/5/16.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class GoodsHistoryViewModel: QViewModel {
    let goodsListRelay: BehaviorRelay = BehaviorRelay(value: [GoodsCalendarGroupModel]())/// 足迹列表
    let timeListRelay: BehaviorRelay = BehaviorRelay(value: GoodsHistroyModel())/// 足迹列表
    var pageNum = 1
    var pageSize = 15
    
    var groupGoodsArray:[GoodsCalendarGroupModel] = []
    
    func historyQuery(createTime: String?, showsLoading: Bool = false ,isFirst: Bool = false) {
        if isFirst {
            self.pageNum = 1
        }
        var parameters:[String: Any] = ["pageNum": pageNum, "pageSize": pageSize, "showsLoading": showsLoading]
        if let createTime = createTime {
            parameters["createTime"] = createTime
        }
        QNetworking.request(MallAPI.historyQuery(parameters: parameters).mapi) { response in
            self.refreshStatus.accept(.endFooterRefresh)
            self.refreshStatus.accept(.endHeaderRefresh)
            if response.code == .success {
                if let array = response.transform(type: GoodsResultModel.self, data: response.data?["records"] as? [Any]) {
                    if self.pageNum == 1 {
                        self.groupGoodsArray.removeAll()
                        self.handlyGoodsCalendarData(array: array)
                    }else{
                        self.handlyGoodsCalendarData(array: array)
                    }
                    self.goodsListRelay.accept(self.groupGoodsArray)
                    self.pageNum += 1
                    
                    if array.count < self.pageSize {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                QToast(message: response.message ?? "未获取到数据，请稍后再试")
            }
        }
    }

    func queryMyFootprintTime() {
        QNetworking.request(MallAPI.queryMyFootprintTime.mapi) { response in
            if response.code == .success {
                if let model = response.transform(type: GoodsHistroyModel.self) {
                    self.timeListRelay.accept(model)
                }
            } else {
                QToast(message: response.message ?? "足迹获取失败，请稍后再试")
            }
        }
    }
    
    /// 将服务器数据获取后，进行分组，以单日为一个组
    func handlyGoodsCalendarData(array: [GoodsResultModel]) {
        if array.count == 0 {
            return
        }
        
        var groupModel = GoodsCalendarGroupModel()
        if groupGoodsArray.count != 0 { // 获取最后一个的日期来判断是否有同一日期的商品
            let groupLast = groupGoodsArray.last
            if let group = groupLast {
                groupModel = group
                groupGoodsArray.removeLast()
            }
        }
        
        for (index, goods) in array.enumerated() {
            if groupModel.createDay.count == 0 { // 创建的组，需要创建一个日期
                groupModel.createDay = goods.createDay
                groupModel.goods.append(goods)
                if index == array.count-1 {
                    GoodsResultModel.checkGoodsGroupIsActivity(groupModel.goods)
                    groupGoodsArray.append(groupModel)
                }
            }else{
                if groupModel.createDay == goods.createDay { // 同一天
                    groupModel.goods.append(goods)
                    if index == array.count-1 {
                        GoodsResultModel.checkGoodsGroupIsActivity(groupModel.goods)
                        groupGoodsArray.append(groupModel)
                    }
                }else{
                    // 加入上一个组重新创建另外一个租
                    GoodsResultModel.checkGoodsGroupIsActivity(groupModel.goods)
                    groupGoodsArray.append(groupModel)
                    // 非同一天，重新创建一个组
                    groupModel = GoodsCalendarGroupModel()
                    groupModel.createDay = goods.createDay
                    groupModel.goods.append(goods)
                    if index == array.count-1 {
                        GoodsResultModel.checkGoodsGroupIsActivity(groupModel.goods)
                        groupGoodsArray.append(groupModel)
                    }
                }
            }
        }
    }
}

