//
//  ChildrenViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/11/8.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//
import class RxRelay.BehaviorRelay
import let SiSYPHEBase.QPageSize
import enum SiSYPHEBase.SortDirection
import UIKit

class ChildrenViewModel: QViewModel {
    var firstCategory: ChildrenCategoryModel?
    var childTopicTagCode = ""
    var ageTagCode = ""
    var rankTypeEnum = ""
    let sortType = BehaviorRelay<SortType>(value: .normal)
    let goodsListVariable = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    // 排行榜列表
    let childrenRankListRelay = BehaviorRelay<[ChildrenRankListModel]>(value: [ChildrenRankListModel]())
    // 排行榜详情
    let childrenSubRankDetailRelay = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    
    func queryChildrenRankList(refresh: Bool = false) {
        
        QNetworking.request(ChildrenApi.childRankList.mapi) { response in
            if response.code == .success {
                if let list = response.transform(type: ChildrenRankListModel.self, data: response.data as? [Any]) {
                    self.childrenRankListRelay.accept(list)
                }
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
            } else {
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                QToast(message: response.message ?? "获取排行榜列表失败")
            }
        }
    }
    
    func queryChildrenSubRankDetail(rankTypeEnum: String = "TOP_100", refresh: Bool = false) {
        let pageNum = refresh ? 1 : childrenSubRankDetailRelay.value.pageNum + 1
        let pageSize = QPageSize
        let parameters: [String: Any] = ["rankTypeEnum": self.rankTypeEnum,
                                         "pageNum": pageNum,
                                         "pageSize": pageSize]
        
        let taget: QApiTarget = ChildrenApi.childRankDetail(parameters: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                
                if let tempModel = model.transform(type: SearchGoodsData.self) {
                    if !refresh {
                        let data = self.childrenSubRankDetailRelay.value
                        let responseArray = tempModel.list ?? [GoodsResultModel]()
                        data.list = (data.list ?? [GoodsResultModel]()) + responseArray
                        data.pageNum = tempModel.pageNum
                        self.childrenSubRankDetailRelay.accept(data)
                    } else {
                        self.childrenSubRankDetailRelay.accept(tempModel)
                    }
                    
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    // 大于100，不再显示 - 前端控制
                    let totlsCount = self.childrenSubRankDetailRelay.value.list?.count ?? 0
                    if tempModel.isLastPage || totlsCount >= 100 {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
            } else {
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            }
        }
    }
    
    /// 查询年龄标签
    /// - Parameter resultBlock: resultBlock
    func queryAgeTagList(resultBlock: (([ChildrenAgeCategroyModel]) -> Void)?) {
        QNetworking.request(ChildrenApi.ageTag.mapi) { response in
            if response.code == .success {
                if let list = response.transform(type: ChildrenAgeCategroyModel.self, data: response.data as? [Any]) {
                    resultBlock?(list)
                }
            } else {
                QToast(message: response.message ?? "获取年龄标签失败")
                resultBlock?([])
            }
        }
    }
    
    /// 少儿主题标签查询（根据一级分类和年龄标签）
    /// - Parameters:
    ///   - ageTagCode: ageTagCode
    ///   - childTopicCategoryCode: childTopicCategoryCode
    ///   - resultBlock: resultBlock
    func queryChildrenTopicTag(ageTagCode: String,
                               childTopicCategoryCode: String,
                               resultBlock: (([ChildrenCategoryModel]) -> Void)?) {
        let parameters = ["ageTagCode": ageTagCode, "childTopicCategoryCode": childTopicCategoryCode]
        QNetworking.request(ChildrenApi.childrenTopicTag(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let list = response.transform(type: ChildrenCategoryModel.self, data: response.data as? [Any]) {
                    resultBlock?(list)
                }
            } else {
                QToast(message: response.message ?? "获取分类标签失败")
                resultBlock?([])
            }
        }
    }
    
    ///分类商品查询（根据少儿主题标签和年龄标签
    func loadGoodsList(refresh: Bool = false) {
        let pageNum = refresh ? 1 : goodsListVariable.value.pageNum + 1
        let pageSize = QPageSize
        var parameters: [String: Any] = ["childTopicTagCode": self.childTopicTagCode,
                                         "pageNum": pageNum,
                                         "pageSize": pageSize,
                                         "ageTagCode": self.ageTagCode]
        switch self.sortType.value {
        case .priceAsc:
            // 价格升序
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
        case .priceDesc:
            // 价格降序
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
        case .volume:
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
        default:
            // 默认排序
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            parameters.updateValue([SortEntity.PUBLISH_TIME.rawValue], forKey: "orderField")
        }
        
        let taget: QApiTarget = ChildrenApi.childrenTopicGoodList(parameters: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let tempModel = model.transform(type: SearchGoodsData.self) {
                    if !refresh {
                        let data = self.goodsListVariable.value
                        let responseArray = tempModel.list ?? [GoodsResultModel]()
                        data.list = (data.list ?? [GoodsResultModel]()) + responseArray
                        data.pageNum = tempModel.pageNum
                        self.goodsListVariable.accept(data)
                    } else {
                        self.goodsListVariable.accept(tempModel)
                    }
                    if refresh {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    if tempModel.isLastPage {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
            } else {
                if refresh {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            }
        }
    }
    
    /// 获取一级分类
    /// - Parameter resultBlock: resultBlock
    func queryChildrenCategory(resultBlock: (([ChildrenCategoryModel]) -> Void)?) {
        QNetworking.request(ChildrenApi.childrenCategory.mapi) { response in
            if response.code == .success {
                if let list = response.transform(type: ChildrenCategoryModel.self, data: response.data as? [Any]) {
                    resultBlock?(list)
                } else {
                    resultBlock?([])
                }
            } else {
                QToast(message: response.message ?? "获取一级分类失败")
                resultBlock?([])
            }
        }
    }
}
