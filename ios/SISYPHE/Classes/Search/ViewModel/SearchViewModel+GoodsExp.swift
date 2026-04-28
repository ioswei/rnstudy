//
//  SearchViewModel+GoodsExp.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/4/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QNotification
import enum SiSYPHEBase.SortDirection

import Foundation

extension SearchViewModel {
    /// 新搜索商品
    /// - Parameter showsLoading: 加载活动指示器
    /// - Parameter firstPage: 是否是第一页
    func searchNewBook(firstPage: Bool = true, showsLoading: Bool = false, goodsSourceCategory: GoodsSourceCategory) {
        guard self.keyword != nil else { return }
        if self.sortGoodsType.value == .normal {
            if firstPage {
                self.searchAccurateBook(goodsSourceCategory: goodsSourceCategory)
            } else {
                self.searchBook(firstPage: false, showsLoading: false, goodsSourceCategory: goodsSourceCategory)
            }
        } else {
            self.searchBook(firstPage: firstPage, showsLoading: showsLoading, goodsSourceCategory: goodsSourceCategory)
        }
    }

    /// 精准搜索图书商品
    /// - Parameter showsLoading: 加载活动指示器
    /// - Parameter firstPage: 是否是第一页
    func searchAccurateBook(goodsSourceCategory: GoodsSourceCategory) {
        guard let searchKeywords = self.keyword, searchKeywords.count > 0 else { return }
        self.searchTextFilter(text: self.keyword!) { [weak self] through in
            if through == true {
                guard let self = self else { return }
                let pageSize = 50
                var parameters: [String: Any] = ["keywords": searchKeywords,
                                                 "pageNum": 1,
                                                 "pageSize": pageSize]
                switch goodsSourceCategory {
                case .book:
                    parameters.updateValue("1", forKey: "spuType")
                case .culturalCreation:
                    parameters.updateValue("3", forKey: "spuType")
                default:
                    break
                }
                let taget: QApiTarget = IndexApi.goodsAccurateSearch(params: parameters).mapi
                QNetworking.request(taget) { model in
                    if model.code == .success {
                        if let tempModel = model.transform(type: SearchGoodsData.self) {
                            self.dataGoodsAccurateVariable.accept(tempModel)
                        }
                    }
                    self.searchBook(goodsSourceCategory: goodsSourceCategory)
                }
            }
        }
    }

    /// 数据去重
    /// - Parameters:
    ///   - pageArrays: 普通查询
    ///   - accurateArrays: 精准查询
    class func goodsWithoutDuplicates(pageArrays: [GoodsResultModel], accurateArrays: [GoodsResultModel]) -> [GoodsResultModel] {
        var result = [GoodsResultModel]()
        for value in pageArrays {
            if accurateArrays.first(where: { value.spuCode == $0.spuCode }) == nil {
                result.append(value)
            }
        }
        return result
    }

    /// 搜索活动商品
    /// - Parameter type: 类型 1文章 2商品
    /// - Parameter activityCode: 活动code
    /// - Parameter firstPage: 是否是第一页
    func searchActivityGoods(firstPage: Bool = true,
                             type: Int = 2,
                             activityCode: String = "",
                             couponCode: String? = nil,
                             goodsSourceCategory: GoodsSourceCategory) {
        let pageNum = firstPage ? 1 : self.dataGoodsActivityVariable.value.pageNum + 1
        let pageSize = 10
        var parameters: [String: Any] = ["keyWord": self.keyword ?? "",
                                         "pageNum": pageNum,
                                         "pageSize": pageSize,
                                         "type": type,
                                         "activityCode": activityCode]
        switch goodsSourceCategory {
        case .book:
            parameters.updateValue("1", forKey: "spuType")
        case .culturalCreation:
            parameters.updateValue("3", forKey: "spuType")
        default:
            break
        }
        switch self.sortGoodsType.value {
        case .priceAsc:
            // 价格升序
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            parameters.updateValue(SortDirection.ASC.rawValue, forKey: "orderDirection")
        case .priceDesc:
            // 价格降序
            parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
        case .volume:
            parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
            parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
        default:
            // 默认排序
            if self.keyword?.count ?? 0 <= 0 {
                parameters.updateValue([SortEntity.PUBLISH_TIME.rawValue, SortEntity.SOLD_OUT.rawValue], forKey: "orderField")
                parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            } else {
                parameters.updateValue([SortEntity.SOLD_OUT.rawValue], forKey: "orderField")
                parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
            }
        }

        /// 查询活动是否已失效(这种方式前段来兜底，真的很....)
        QNetworking.request(BookDetailApi.goodsActivityInfo(params: ["activityCode": activityCode, "couponCode": couponCode ?? ""])
            .mapi) { model in
                if model.code == .success {
                    if let activityInfoModel = model.transform(type: ProductActivityModel.self) {
                        if activityInfoModel.activityStatus != .VALID {
                            QNotification.post(name: QNotificationKey.activityExpired.name, object: nil)
                            if pageNum <= 1 {
                                self.refreshStatus.accept(.endHeaderRefresh)
                            } else {
                                self.refreshStatus.accept(.endFooterRefresh)
                            }
                        } else {
                            let taget = BookDetailApi.goodsActivitySearch(params: parameters).mapi
                            QNetworking.request(taget) { model in
                                if let tempModel = model.transform(type: SearchGoodsData.self) {
                                    if !firstPage {
                                        let data = self.dataGoodsActivityVariable.value
                                        if let responseList = tempModel.list, data.list != nil {
                                            data.list = data.list! + responseList
                                        }
                                        data.pageNum = tempModel.pageNum
                                        self.dataGoodsActivityVariable.accept(data)
                                    } else {
                                        self.dataGoodsActivityVariable.accept(tempModel)
                                    }
                                    if firstPage {
                                        self.refreshStatus.accept(.endHeaderRefresh)
                                    }
                                    self.refreshStatus.accept(!tempModel.hasNextPage ? .noMoreData : .endFooterRefresh)
                                } else {
                                    if pageNum <= 1 {
                                        self.refreshStatus.accept(.endHeaderRefresh)
                                    } else {
                                        self.refreshStatus.accept(.endFooterRefresh)
                                    }
                                    self.refreshStatus.accept(.noMoreData)
                                }
                            }
                            return
                        }
                    }
                } else {
                    QToast(message: model.message ?? "拉取活动状态失败")
                }
            }
    }
}
