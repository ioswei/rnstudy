//
//  GoodsSpecialViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/29.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QPageSize
import enum SiSYPHEBase.SortDirection

import UIKit


enum GoodsSpecialType: Int {
    /// 推荐好物
    case recommended = 1
    /// 角落好书
    case goodBook = 6
    /// 新品上架
    case latest = 3
    /// 限时特惠
    case timeLimit = 4
    /// 独家定制
    case sole = 7
    /// 精品畅销
    case sales = 5
    
    var displayText: String {
        switch self {
        case .recommended:
            return "推荐好物"
        case .goodBook:
            return "角落好书"
        case .latest:
            return "新书速递"
        case .timeLimit:
            return "限时特惠"
        case .sole:
            return "独家定制"
        case .sales:
            return "精品畅销"
        }
    }
    
}

class GoodsSpecialViewModel: QViewModel {
    let dataGoodsVariable = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    let sortGoodsType = BehaviorRelay<SortType>(value: .normal)
    let goodsCategroys = BehaviorRelay<[GoodsTitleCategroy]>(value: [GoodsTitleCategroy]())
    /// 获取推荐好物1、角落好书2、最新上架3、限时特惠4"
    /// - Parameters:
    ///   - firstPage: firstPage
    ///   - type: 类型 推荐好物1、角落好书2、最新上架3、限时特惠4"
    func searchGoodsList(firstPage: Bool = true, type: GoodsSpecialType = .recommended, queryType: GoodsSpecialQueryAppType,cateTypeCode: String = "" ) {
        let pageNum = firstPage ? 1 : self.dataGoodsVariable.value.pageNum + 1
        let pageSize = QPageSize
        var parameters: [String: Any] = ["type": type.rawValue,
                                         "pageNum": pageNum,
                                         "pageSize": pageSize]
        switch self.sortGoodsType.value {
        case .priceAsc:
            // 价格升序
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
            switch type {
                case .goodBook:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfcornergood_price.rawValue)
                case .latest:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfnewgood_price.rawValue)
                case .timeLimit:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfsale_price.rawValue)
            default:
                break
            }
        case .priceDesc:
            // 价格降序
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
            switch type {
                case .goodBook:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfcornergood_price.rawValue)
                case .latest:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfnewgood_price.rawValue)
                case .timeLimit:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfsale_price.rawValue)
            default:
                break
            }

        case .volume:
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            switch type {
                case .goodBook:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfcornergood_sales_volume.rawValue)
                case .latest:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfnewgood_sales_volume.rawValue)
                case .timeLimit:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfsale_sales_volume.rawValue)
            default:
                break
            }
        default:
            // 默认排序
            parameters.updateValue([], forKey: "orderField")
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            
            switch type {
                case .goodBook:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfcornergood_default.rawValue)
                case .latest:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfnewgood_default.rawValue)
                case .timeLimit:
                Tracker.track(event: SysAnalyticsWinWillEventName.xxfsale_default.rawValue)
            default:
                break
            }
        }
        if cateTypeCode.count > 0 {
            if queryType == .sub{
                parameters.updateValue(cateTypeCode, forKey: "frontCategoryCode")
            }else{
                parameters.updateValue([cateTypeCode], forKey: "tagList")
            }
        }
        let taget: QApiTarget =  MallAPI.goodsLabelList(parameters: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: SearchGoodsData.self) {
                    if !firstPage {
                        let data = self.dataGoodsVariable.value
                        if let responseList = tempModel.list, data.list != nil {
                            data.list = data.list! + responseList
                        }
                        data.pageNum = tempModel.pageNum
                        self.dataGoodsVariable.accept(data)
                    } else {
                        self.dataGoodsVariable.accept(tempModel)
                    }
                    if firstPage {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    }
                    self.refreshStatus.accept(tempModel.isLastPage ? .noMoreData : .endFooterRefresh)
                }
            } else {
                if pageNum <= 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }
    
    /// 获取商品分类
    func getGoodsCategroys(type: GoodsSpecialType){
        /// 标签类型 0独家定制、1新品上架、5精品畅销、4角落好书NEW
        var typeString = ""
        switch type {
        case .sole:
            typeString = "0"
        case .latest:
            typeString = "1"
        case .sales:
            typeString = "5"
        case .goodBook:
            typeString = "4"
        default:
            typeString = ""
        }
        QNetworking.request(MallAPI.goodsSpecialCategroy(parameters: ["type":typeString]).mapi) { response in
            if response.code == .success {
                if let tempModel = response.transform(type: GoodsTitleCategroy.self, data: response.data as? [Any]){
                    self.goodsCategroys.accept(tempModel)
                }
            } else {
                self.goodsCategroys.accept([GoodsTitleCategroy]())
            }
        }
    }
    
//    func jugeGoodsList(type: GoodsSpecialType = .recommended, cateTypeCode: String = "" ) {
//        let pageNum = 1
//        let pageSize = 1
//        var parameters: [String: Any] = ["type": "7",
//                                         "pageNum": "1",
//                                         "pageSize": "1",
//                                         "orderDesc":false]
//        parameters.updateValue([cateTypeCode], forKey: "tagList")
//
//        let taget: QApiTarget =  MallAPI.goodsLabelList(parameters: parameters).mapi
//        QNetworking.request(taget) { (model) in
//            if model.code == .success {
//
//            } else {
//
//            }
//        }
//    }
}
