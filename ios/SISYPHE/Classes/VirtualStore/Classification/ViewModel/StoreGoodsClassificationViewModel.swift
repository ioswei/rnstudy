//
//  StoreGoodsClassificationViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import enum SiSYPHEBase.SortDirection

import UIKit


enum FetchStoreGoodsClassificationListType {
    case all,
         first,
         area
}

class StoreGoodsClassificationViewModel: QViewModel {
    ///商品分类数据
    let goodsClassificationList: BehaviorRelay = BehaviorRelay<[Category]>(value: [])
    ///图书商品搜索结果
    let dataGoodsListVariable = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    ///商品多条件属性
    let sortGoodsType = BehaviorRelay<SortType>(value: .normal)
    ///获取商店商品分类
    func fetchStoreGoodsClassificationList(fetchType: FetchStoreGoodsClassificationListType = .all,
                                           currentZoneDetail: String? = nil,
                                           stationCode: String? = nil,
                                           firstCategoryCode: String? = nil) {
        if stationCode == nil {
            QToast(message: "stationCode参数异常")
            return
        }
        var parameters: [String: Any] = ["stationCode": stationCode!]
        var taget: QApiTarget = VirtualStoreApi.storeAllCategoryList(params: parameters).mapi
        if fetchType == .first {
            if firstCategoryCode == nil {
                QToast(message: "firstCategoryCode参数异常")
            }
            parameters = ["stationCode": stationCode!,
                          "firstCategoryCode": firstCategoryCode!]
            taget = VirtualStoreApi.storeAllCategoryList(params: parameters).mapi
        } else if fetchType == .area {
            if currentZoneDetail == nil {
                QToast(message: "currentZoneDetail参数异常")
                return
            }
            parameters = ["stationCode": stationCode!,
                          "currentZoneDetail": currentZoneDetail!]
            taget = VirtualStoreApi.storeAllCategoryList(params: parameters).mapi
        }
        
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModelList = model.transform(type: Category.self,
                                                       data: model.data as? [Any]) {
                    self.goodsClassificationList.accept(tempModelList)
                }
            }
        }
    }
    
    /// 获取店铺的商品列表
    /// - Parameter showsLoading: 加载活动指示器
    /// - Parameter firstPage: 是否是第一页
    /// - Parameter type: 类型 1区位 2前台类目 3, 标签
    /// - Parameter tagCode:  标签code
    func fetchStoreGoodsList(firstPage: Bool = true,
                             showsLoading: Bool = false,
                             frontCategoryCode: String?,
                             stationCode: String?,
                             currentZoneDetail: String?,
                             type: Int = 0,
                             pageSize: Int = 10,
                             tagCode: String = "",
                             dataListBlock: ((SearchGoodsData) -> Swift.Void)? = nil) {
        
        if  stationCode == nil {
            QToast(message: "stationCode参数异常")
            return
        }
        
        let pageNum = firstPage ? 1 : self.dataGoodsListVariable.value.pageNum + 1
        var parameters: [String: Any] = ["pageNum": pageNum,
                                         "pageSize": pageSize,
                                         "showsLoading": showsLoading,
                                         "type": type,
                                         "stationCode": stationCode!]
        parameters.updateValue(currentZoneDetail ?? "", forKey: "currentZoneDetail")
        parameters.updateValue(frontCategoryCode ?? "", forKey: "frontCategoryCode")
        parameters.updateValue(tagCode, forKey: "tagCode")
        switch self.sortGoodsType.value {
        case .priceAsc:
            // 价格升序
            
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
            Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarPrice.rawValue)
        case .priceDesc:
            // 价格降序
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
            Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarPrice.rawValue)
        case .volume:
            
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
            
            Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarSales.rawValue)
        default:
            // 默认排序
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity](), forKey: "orderField")
            
            Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarDefault.rawValue)
        }
        
        let taget: QApiTarget =  VirtualStoreApi.storeGoodsList(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: SearchGoodsData.self) {
                    if !firstPage {
                        let data = self.dataGoodsListVariable.value
                        if let responseList = tempModel.list, data.list != nil {
                            data.list = data.list! + responseList
                        }
                        data.pageNum = tempModel.pageNum
                        self.dataGoodsListVariable.accept(data)
                    } else {
                        self.dataGoodsListVariable.accept(tempModel)
                        dataListBlock?(tempModel)
                    }
                    if firstPage {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    }
                    self.refreshStatus.accept(tempModel.isLastPage ? .noMoreData : .endFooterRefresh)
                }
            } else {
                dataListBlock?(SearchGoodsData())
                if pageNum <= 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }
    
    
    /// 获取全部商品列表
    /// - Parameter showsLoading: 加载活动指示器
    /// - Parameter firstPage: 是否是第一页
    func fetchAllGoodsList(firstPage: Bool = true,
                           showsLoading: Bool = false,
                           stationCode: String) {
        
        let pageNum = firstPage ? 1 : self.dataGoodsListVariable.value.pageNum + 1
        var parameters: [String: Any] = ["pageNum": pageNum,
                                         "pageSize": 10,
                                         "showsLoading": showsLoading,
                                         "stationCode": stationCode]
        
        //通过30天日均销量排序true=排序 false=不排序
        //        parameters.updateValue(false, forKey: "orderBySaleAmount30d")
        //        parameters.updateValue(false, forKey: "orderBySoldOut")
        
        switch self.sortGoodsType.value {
        case .priceAsc:
            // 价格升序
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
        case .priceDesc:
            // 价格降序
            
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
        case .volume:
            // 销量排序
            
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
        default:
            // 默认排序
            
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.SALE_AMOUNT_30_D.rawValue, SortEntity.SOLD_OUT.rawValue], forKey: "orderField")
        }
        
        let taget: QApiTarget =  VirtualStoreApi.getMirrorAllGoods(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                
                let tansformModel = model.transform(type: SearchGoodsData.self)
                
                if let tempModel = tansformModel {
                    if !firstPage {
                        let data = self.dataGoodsListVariable.value
                        if let responseList = tempModel.list, data.list != nil {
                            data.list = data.list! + responseList
                        }
                        data.pageNum = tempModel.pageNum
                        self.dataGoodsListVariable.accept(data)
                    } else {
                        self.dataGoodsListVariable.accept(tempModel)
                    }
                    
                }
                
                if firstPage {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept((tansformModel?.isLastPage ?? false) ? .noMoreData : .endFooterRefresh)
                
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
    
    
    //旅行店
    func fetchTravelGoodsList(stationCode: String,
                              dataListBlock: (([TravelGoodsListData]) -> Swift.Void)? = nil) {
        
        var parameters: [String: Any] = ["pageNum": 1,
                                         "pageSize": 3,
                                         "stationCode": stationCode]
        
        //通过30天日均销量排序true=排序 false=不排序
        //        parameters.updateValue(false, forKey: "orderBySoldOut")
        
        switch self.sortGoodsType.value {
        case .priceAsc:
            // 价格升序
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
        case .priceDesc:
            // 价格降序
            
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
        case .volume:
            // 销量排序
            
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
            
        default:
            // 默认排序
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.DISPLAY_VALUE.rawValue, SortEntity.SOLD_OUT.rawValue], forKey: "orderField")
            
        }
        
        let taget: QApiTarget =  VirtualStoreApi.travelGoodsList(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                
                let tansformModelArray = model.transform(type: TravelGoodsListData.self, data: model.data as? [Any])
                
                if let tempModelArray = tansformModelArray {
                    dataListBlock?(tempModelArray)
                }
            }
        }
    }
    
    
    /// 旅行分页列表
    /// - Parameter showsLoading: 加载活动指示器
    /// - Parameter firstPage: 是否是第一页
    func fetchtTavelPageGoodsList(firstPage: Bool = true,
                                  showsLoading: Bool = false,
                                  stationCode: String,
                                  topicCode: String) {
        
        let pageNum = firstPage ? 1 : self.dataGoodsListVariable.value.pageNum + 1
        var parameters: [String: Any] = ["pageNum": pageNum,
                                         "pageSize": 10,
                                         "showsLoading": showsLoading,
                                         "stationCode": stationCode,
                                         "topicCode": topicCode]
        
        //通过30天日均销量排序true=排序 false=不排序
        //        parameters.updateValue(false, forKey: "orderBySoldOut")
        
        switch self.sortGoodsType.value {
        case .priceAsc:
            // 价格升序
            
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
        case .priceDesc:
            // 价格降序
            
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            
        case .volume:
            // 销量排序
            
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
            
        default:
            // 默认排序
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.DISPLAY_VALUE.rawValue, SortEntity.SOLD_OUT.rawValue], forKey: "orderField")
        }
        
        let taget: QApiTarget =  VirtualStoreApi.travelPageGoodsList(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                
                let tansformModel = model.transform(type: SearchGoodsData.self)
                
                if let tempModel = tansformModel {
                    if !firstPage {
                        let data = self.dataGoodsListVariable.value
                        if let responseList = tempModel.list, data.list != nil {
                            data.list = data.list! + responseList
                        }
                        data.pageNum = tempModel.pageNum
                        self.dataGoodsListVariable.accept(data)
                    } else {
                        self.dataGoodsListVariable.accept(tempModel)
                    }
                    
                }
                
                if firstPage {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                self.refreshStatus.accept((tansformModel?.isLastPage ?? false) ? .noMoreData : .endFooterRefresh)
                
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
    
    
    /// 获取店铺门面商品列表
    /// - Parameter stationCode: 店铺code
    /// - Parameter type: 类型 1畅销，2新书上架
    func fetchStoreFaceGoodsList(stationCode: String?,
                                 type: Int = 2,
                                 dataListBlock: (([GoodsResultModel]) -> Swift.Void)? = nil) {
        if  stationCode == nil {
            QToast(message: "获取店铺门面商品列表 StationCode参数异常")
            return
        }
        var taget: QApiTarget =  VirtualStoreApi.queryNewGoodsPage(params: ["stationCode": stationCode!]).mapi
        if type != 2 {
            taget =  VirtualStoreApi.querySellWellPage(params: ["stationCode": stationCode!]).mapi
        }
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let goodLists = model.transform(type: GoodsResultModel.self, data: model.data as? [Any]) {
                    dataListBlock?(goodLists)
                }
            }
        }
    }
}
