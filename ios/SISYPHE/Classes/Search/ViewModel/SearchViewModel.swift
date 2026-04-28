//
//  SearchViewModel.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/30.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import enum SiSYPHEBase.SortDirection

import UIKit

class SearchViewModel: QViewModel {
    var keyword: String?
    /// 图书活动商品搜索结果
    let dataGoodsActivityVariable = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    /// 图书商品搜索结果
    let dataGoodsVariable = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    /// 精准图书商品搜索结果
    let dataGoodsAccurateVariable = BehaviorRelay<SearchGoodsData>(value: SearchGoodsData())
    /// 商品多条件属性
    let sortGoodsType = BehaviorRelay<SortType>(value: .normal)
    /// 文章多条件属性
    let sortArticleType = BehaviorRelay<SortType>(value: .normal)
    /// 热门推荐页码
    let hotRecommendedPageNum = BehaviorRelay<Int>(value: 1)
    /// 热门搜索页码
    let hotSearchPageNum = BehaviorRelay<Int>(value: 1)
    /// 搜索文本过滤
    let searchFilterResult = BehaviorRelay<Bool>(value: true)

    private var searchFilterText: String = ""
    private var group: DispatchGroup?
    /// 矫正词是否过
    var correctwordIsFilter: Bool = false
    override init() {
        super.init()
        let page = Int(QData.cache.int32(forKey: QKeys.hotRecommendedPageNum.rawValue))
        if page > 0 {
            self.hotRecommendedPageNum.accept(page)
        }
    }

    // MARK: - 搜索模块列表数据

    func searchTextFilter(text: String = "", throughBlock: ((Bool) -> Swift.Void)?) {
        /// 综合搜索上一步骤已校验，无需重复校验, 或者重复的词
        if self.searchFilterText == text {
            throughBlock?(self.searchFilterResult.value)
            return
        }
        self.searchFilterText = text
        if self.searchFilterText.count <= 0 {
            throughBlock?(true)
            return
        }
        if self.correctwordIsFilter == true {
            throughBlock?(true)
            return
        }
        let tagetSearchFilter: QApiTarget = IndexApi.searchFilter(params: ["text": self.searchFilterText]).mapi
        QNetworking.request(tagetSearchFilter) { model in
            if model.code == .success, let through = model.data as? Bool {
                self.searchFilterResult.accept(through)
                throughBlock?(through)
            } else {
                self.searchFilterResult.accept(true)
                throughBlock?(true)
            }
        }
    }

    // MARK: - 普通搜索

    /// 搜索图书商品
    /// - Parameter showsLoading: 加载活动指示器
    /// - Parameter firstPage: 是否是第一页
    func searchBook(firstPage: Bool = true, showsLoading: Bool = false, goodsSourceCategory: GoodsSourceCategory) {
        guard let searchKeywords = self.keyword, searchKeywords.count > 0 else { return }
        self.searchTextFilter(text: self.keyword!) { [weak self] through in
            if through == true {
                guard let self = self else { return }
                let pageNum = firstPage ? 1 : self.dataGoodsVariable.value.pageNum + 1
                let pageSize = 20
                var parameters: [String: Any] = ["keywords": searchKeywords,
                                                 "pageNum": pageNum,
                                                 "pageSize": pageSize,
                                                 "showsLoading": showsLoading]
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
                    Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarPrice.rawValue)
                case .priceDesc:
                    // 价格降序
                    parameters.updateValue([SortEntity.PRICE.rawValue], forKey: "orderField")
                    parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
                    Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarPrice.rawValue)
                case .volume:
                    parameters.updateValue([SortEntity.SOLD_VOLUME.rawValue], forKey: "orderField")
                    parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
                    Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarSales.rawValue)
                default:
                    // 默认排序
                    parameters.updateValue([SortEntity.PUBLISH_TIME.rawValue], forKey: "orderField")
                    parameters.updateValue(SortDirection.DESC.rawValue, forKey: "orderDirection")
                    Tracker.track(event: SysAnalyticsSearchEventName.clickSearchResultClickGoodsListToolBarDefault.rawValue)
                }
                
                let taget: QApiTarget = IndexApi.goodsSearch(params: parameters).mapi
                QNetworking.request(taget) { model in
                    if model.code == .success {
                        if let tempModel = model.transform(type: SearchGoodsData.self) {
                            if self.sortGoodsType.value == .normal {
                                if !firstPage {
                                    let data = self.dataGoodsVariable.value
                                    if let responseList = tempModel.list, data.list != nil {
                                        if let goodsAccurateList = self.dataGoodsAccurateVariable.value.list, goodsAccurateList.count > 0 {
                                            data.list = data.list! + SearchViewModel.goodsWithoutDuplicates(pageArrays: responseList, accurateArrays: goodsAccurateList)
                                        } else {
                                            data.list = data.list! + responseList
                                        }
                                    }
                                    data.pageNum = tempModel.pageNum
                                    self.dataGoodsVariable.accept(data)
                                } else {
                                    self.dataGoodsVariable.accept(tempModel)
                                    if let goodsAccurateList = self.dataGoodsAccurateVariable.value.list, goodsAccurateList.count > 0 {
                                        let data = self.dataGoodsVariable.value
                                        if let responseList = tempModel.list {
                                            data.list = (goodsAccurateList + responseList).withoutDuplicates(keyPath: \GoodsResultModel.spuCode)
                                        } else {
                                            data.list = goodsAccurateList
                                        }
                                        self.dataGoodsVariable.accept(data)
                                    }
                                }
                            } else {
                                self.dataGoodsAccurateVariable.accept(SearchGoodsData())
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
        }
    }
    
    /// 主题找书-热门推荐
    let historysObject = PublishSubject<Any?>()
    lazy var historysData = [ThemeModel]()
    func queryHistorysNet() {
        let params: [String: Any] = [
            "pageNum": 1,
            "pageSize": 20,
        ]
        QNetworking.request(ThemeAPI.topicHistory(params: params).mapi) { response in
            if response.code == .success {
                if let modelList = response.transform(type: ThemeModel.self, data: response.data?["records"] as? [Any]) {
                    self.historysData = modelList
                    self.historysObject.onNext(nil)
                }
            }
        }
    }

    // MARK: - 搜索根目录页面数据

    /// 猜你喜欢
    let dataHotRecommendedList: BehaviorRelay = BehaviorRelay<[GoodsResultModel]>(value: [])
    func getHotRecommended(_ isSecondtake: Bool = false) {
        let spuCode = QData.cache.string(forKey: QKeys.hotRecommendedSpuCode.rawValue)
        let parameters: [String: Any] = ["pageNum": self.hotRecommendedPageNum.value,
                                         "pageSize": "3",
                                         "spuCode": spuCode]
        let taget: QApiTarget = IndexApi.guessWhat(params: parameters).mapi
        QNetworking.request(taget) { model in
            if model.code == .success {
                if let data = model.data {
                    if let list = data["records"] {
                        if let tempModel = model.transform(type: GoodsResultModel.self, data: list as? [Any]) {
                            self.dataHotRecommendedList.accept(tempModel)
                            // 没有获取到数据了，pageNum重置为1,有且重新拉取数据一次
                            if tempModel.count <= 0 {
                                self.hotRecommendedPageNum.accept(1)
                                if isSecondtake == false {
                                    self.getHotRecommended(true)
                                }
                            } else {
                                self.hotRecommendedPageNum.accept(self.hotRecommendedPageNum.value + 1)
                            }
                            QData.cache.set(
                                value: Int32(self.hotRecommendedPageNum.value),
                                forKey: QKeys.hotRecommendedPageNum.rawValue
                            )
                        }
                    }
                }
            }
        }
    }

    /// 热门搜索
    let dataHotSearchList: BehaviorRelay = BehaviorRelay<[GoodsResultModel]>(value: [])
    func getHotSearch(_ isRefresh: Bool = false) {
        if isRefresh == true {
            self.hotSearchPageNum.accept(1)
        }
        let parameters: [String: Any] = ["pageNum": self.hotSearchPageNum.value,
                                         "pageSize": "10"]
        let taget: QApiTarget = IndexApi.hotRecommended(params: parameters).mapi
        QNetworking.request(taget) { model in
            if model.code == .success {
                if let data = model.data {
                    if let list = data["records"],
                       let hasNextPage = data["hasNextPage"] as? Bool {
                        let isLastPage = !hasNextPage
                        if let tempModel = model.transform(type: GoodsResultModel.self, data: list as? [Any]) {
                            if self.hotSearchPageNum.value != 1 {
                                var data = self.dataHotSearchList.value
                                data.append(contentsOf: tempModel)
                                self.dataHotSearchList.accept(data)
                            } else {
                                self.dataHotSearchList.accept(tempModel)
                            }
                        }
                        if self.hotSearchPageNum.value == 1 {
                            self.refreshStatus.accept(.endHeaderRefresh)
                        }
                        self.refreshStatus.accept(isLastPage ? .noMoreData : .endFooterRefresh)
                        if self.dataHotSearchList.value.count >= 99 {
                            self.refreshStatus.accept(.noMoreData)
                        }
                    }
                    self.hotSearchPageNum.accept(self.hotSearchPageNum.value + 1)
                } else {
                    if self.hotSearchPageNum.value <= 1 {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    self.refreshStatus.accept(.noMoreData)
                }
                return
            }

            if isRefresh {
                self.refreshStatus.accept(.endHeaderRefresh)
            } else {
                self.refreshStatus.accept(.endFooterRefresh)
            }
        }
    }

}
