//
//  NewSearchViewModel.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/8/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject

import Foundation
import RxCocoa

class NewSearchViewModel: QViewModel {
    static let shareInteface = NewSearchViewModel()
    
    // 搜索最佳匹配
    let bestMatchRelay = BehaviorRelay<BestMatchModel>(value: BestMatchModel())
    // 运营推广书籍
    var interventionBook: GoodsResultModel?
    var bestMatchKey = ""
    var authorCode = ""
    var isAuthorLastPage = false
    
    /// 矫正词，传给 搜索接口
    var correctKey = ""
    
    // -------
    // 是否 使用老词搜索（不使用纠正词）
    var isUseOldKey = false
    /// 仅看有货
    var onlyHasStock: Bool = true
    var keyword: String = ""
    var searchType: String = ""
    var orderDirection: String?
    var orderField: [String]?
    /// 文章多条件属性
    let sortArticleType = BehaviorRelay<SortType>(value: .normal)
    /// 商品多条件属性
    let sortGoodsType = BehaviorRelay<SortType>(value: .normal)
    /// 搜索频道 1-APP,2-少儿馆,3-门店找书,4-UGC,5-文创馆,6-主题,7-动漫馆,8-小程序
    var searchPageDetailChannel: Int = 1
    /*
     ///根据 "出版/上架时间" 排序
     case PUBLISH_TIME
     ///根据 "销量" 排序
     case SOLD_VOLUME
     ///根据 "30天日均销量排序" 排序
     case SALE_AMOUNT_30_D
     ///根据 "售罄" 排序
     case SOLD_OUT
     ///根据 "陈列价值" 排序
     case DISPLAY_VALUE
     ///根据 "价格" 排序
     case PRICE
     
     ///倒序
     case DESC
     ///正序
     case ASC
     
     orderField排序字段: PUBLISH_TIME, SOLD_VOLUME, SALE_AMOUNT_30_D, SOLD_OUT, DISPLAY_VALUE, PRICE, HEAT, LAST_RELEASE_TIME
     orderDirection: ASC,DESC
     searchType: 1-综合,2-商品,3-文章,4-用户,5-文创,6-图书与文创
     searchKey: 搜索关键字
     */
    var goodsData = [GoodsResultModel]()
    var articleData = [ArticleListModel]()
    var userData = [FollowUserModel]()
    var goodsDataList = SearchResult()
    
    let getSearchResultRelay = BehaviorRelay<SearchResult>(value: SearchResult())
    
    // MARK: - 2.7.0
    
    /// 2.7.0 搜索结果商品列表 - 通用搜索
    var rsultGoodsData = [NewSResultModel]()
    /// 2.7.0 运营推广书籍
    var newInterventBook: NewSResultModel?
    /// 2.7.0 搜索最佳匹配
    let newBestMatchRelay = BehaviorRelay<NewBestMatchModel>(value: NewBestMatchModel())
    
    // 门店找书热词
    func getFindBookAssociateWord() {
        let parameters = ["searchShadingChannel": "4"] as [String: Any]
        QNetworking.request(NewSearchApi.getAssociateWord(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let dataList = response.transform(type: AssociateWordModel.self) {
                    self.associateWordRelay.accept(dataList)
                }
            }
        }
    }
    
    // 底纹词
    let shadingWordRelay = BehaviorRelay<[ShadingWordModel]>(value: [ShadingWordModel]())
    func getShadingWord(searchShadingChannel: String) {
        let parameters = ["searchShadingChannel": searchShadingChannel]
        QNetworking.request(NewSearchApi.getShadingWord(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let dataList = response.transform(type: ShadingWordModel.self, data: response.data as? [Any]) {
                    self.shadingWordRelay.accept(dataList)
                }
            }
        }
    }
    
    // 联想词  searchType可用值:1-综合,2-商品,3-文章,4-用户,6-图书文创
    let associateWordRelay = BehaviorRelay<AssociateWordModel>(value: AssociateWordModel())
    func getAssociateWord(searchKey: String, searchType: String = "6") {
        let parameters = ["searchKey": searchKey, "searchType": searchType, "searchPageDetailChannel": searchPageDetailChannel] as [String: Any]
        QNetworking.request(NewSearchApi.getAssociateWord(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let dataList = response.transform(type: AssociateWordModel.self) {
                    self.associateWordRelay.accept(dataList)
                }
            }
        }
    }
    
    // 搜索页基本信息 ----- 搜索历史和搜索发现
    let getSearchPageBaseInfoRelay = BehaviorRelay<SearchBaseInfoModel>(value: SearchBaseInfoModel())
    func getSearchPageBaseInfo(searchPageDetailChannel: String) {
        let parameters = ["searchPageDetailChannel": searchPageDetailChannel]
        QNetworking.request(NewSearchApi.getSearchPageBaseInfo(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let dataList = response.transform(type: SearchBaseInfoModel.self) {
                    self.getSearchPageBaseInfoRelay.accept(dataList)
                }
            }
        }
    }
    
    // ---  初步调用
    func getSearchResult(firstPage: Bool, showsLoading: Bool = false) {
        if isUseOldKey {
            getSearchResult(firstPage: firstPage, searchKey: keyword, correctKey: "", searchType: searchType, orderDirection: orderDirection, orderField: orderField, searchPageDetailChannel: searchPageDetailChannel, showsLoading: showsLoading)
        } else {
            getSearchResult(firstPage: firstPage, searchKey: keyword, correctKey: correctKey, searchType: searchType, orderDirection: orderDirection, orderField: orderField, searchPageDetailChannel: searchPageDetailChannel, showsLoading: showsLoading)
        }
    }
    
    // 搜索结果
    func getSearchResult(firstPage: Bool, searchKey: String, correctKey: String, searchType: String, orderDirection: String?, orderField: [String]?, searchPageDetailChannel: Int, showsLoading: Bool = false) {
        // 首页综合搜索
        if searchPageDetailChannel == 1 && searchType == "1" {
            searchBestMatch(searchKey: keyword, searchType: searchType.int ?? 1, group: nil) { [weak self] _ in
                guard let self = self else { return }
                self.transferSearchResult(firstPage: firstPage, searchKey: searchKey, correctKey: correctKey, searchType: searchType, orderDirection: orderDirection, orderField: orderField, searchPageDetailChannel: searchPageDetailChannel, showsLoading: showsLoading)
            }
            return
        } else {
            transferSearchResult(firstPage: firstPage, searchKey: searchKey, correctKey: correctKey, searchType: searchType, orderDirection: orderDirection, orderField: orderField, searchPageDetailChannel: searchPageDetailChannel, showsLoading: showsLoading)
        }
    }
    
    // searchType 1-综合,2-商品,3-文章,4-用户,5-文创,6-图书与文创,7-作者,8-出版社,9-品牌,10-出版社与品牌,可用值:1,2,3,4,5,6,7,8,9,10
    func transferSearchResult(firstPage: Bool, searchKey: String, correctKey: String, searchType: String, orderDirection: String?, orderField: [String]?, searchPageDetailChannel: Int, showsLoading: Bool = false) {
        if firstPage {
            isAuthorLastPage = false
        }
        
        var pageNum = 1
        switch searchType {
        case "2", "5", "6":
            pageNum = firstPage ? 1 : getSearchResultRelay.value.good.goodsPage.pageNum + 1
        default:
            pageNum = 1
        }
        
        /** v1.13.0 4月18 王莹莹确定逻辑修改，确认中台支持搜索作者相关逻辑  searchByKey移除neAuthorCode 即可
         // 根据作者搜索相关
         if searchPageDetailChannel == 1 && (searchType == "2" || searchType == "5" || searchType == "6") {
         if bestMatchKey == keyword {
         //搜索作者相关文创
         //v1.13.0 杨珂奇 BUG： APP-4185 作者筛选文创 需要调用searchByKey接口
         if !self.authorCode.isEmpty && !self.isAuthorLastPage && searchType != "5" {
         self.fetchGoodsListByAuthor(firstPage: firstPage, searchKey: self.authorCode, orderDirection: orderDirection, orderField: orderField) { [weak self] in
         guard let self = self else { return }
         // 没数据的时候拼接第二个接口数据
         self.getSearchResult(firstPage: false, searchKey: searchKey, correctKey: correctKey, searchType: searchType, orderDirection: orderDirection, orderField: orderField, searchPageDetailChannel: searchPageDetailChannel)
         }
         return
         }
         }else{
         self.searchBestMatch(searchKey: keyword, searchType: searchType.int ?? 2) {[weak self] flag in
         guard let self = self else { return }
         if flag {
         if !self.authorCode.isEmpty && !self.isAuthorLastPage {
         self.fetchGoodsListByAuthor(firstPage: firstPage, searchKey: self.authorCode, orderDirection: orderDirection, orderField: orderField) { [weak self] in
         guard let self = self else { return }
         // 没数据的时候拼接第二个接口数据
         self.getSearchResult(firstPage: false, searchKey: searchKey, correctKey: correctKey, searchType: searchType, orderDirection: orderDirection, orderField: orderField, searchPageDetailChannel: searchPageDetailChannel)
         }
         return
         }
         }
         self.getSearchResult(firstPage: firstPage, searchKey: searchKey, correctKey: correctKey, searchType: searchType, orderDirection: orderDirection, orderField: orderField, searchPageDetailChannel: searchPageDetailChannel)
         }
         return
         }
         }
         */
        
        var parameters: [String: Any] = ["pageNum": pageNum,
                                         "pageSize": 10,
                                         "correctKey": correctKey,
                                         "searchKey": searchKey,
                                         "searchType": searchType,
                                         "searchPageDetailChannel": self.searchPageDetailChannel]
        
        if let orderDirection = orderDirection {
            parameters.updateValue(orderDirection, forKey: "orderDirection")
        } else {
            parameters.removeValue(forKey: "orderDirection")
        }
        if let orderField = orderField {
            parameters.updateValue(orderField, forKey: "orderField")
        } else {
            parameters.removeValue(forKey: "orderField")
        }
        
        parameters.updateValue(showsLoading, forKey: "showsLoading")
        
        /** v1.13.0 4月18 王莹莹确定逻辑修改，确认中台支持搜索作者相关逻辑 searchByKey移除neAuthorCode 即可
         //首页综合搜索
         if searchPageDetailChannel == 1 && (searchType == "1" || searchType == "2" || searchType == "5" || searchType == "6") {
         parameters.updateValue(self.authorCode, forKey:"neAuthorCode")
         }
         **/
        
        if let book = interventionBook {
            if searchPageDetailChannel == 1 && (searchType == "1" || searchType == "2" || searchType == "5" || searchType == "6") {
                parameters.updateValue([book.spuCode], forKey: "spuCodeNotIn")
            }
        }
        
        QNetworking.request(NewSearchApi.getSearchResult(parameters: parameters).mapi) { response in
            
            if response.code == .success {
                if let dataList = response.transform(type: SearchResult.self) {
                    var isLastPage = false
                    switch searchType {
                    case "1": break
                    case "2", "5", "6":
                        isLastPage = dataList.good.goodsPage.isLastPage
                        
                        if var tempList = dataList.good.goodsPage.list {
                            if pageNum != 1 || self.isAuthorLastPage {
                                self.goodsData = self.goodsData + tempList
                            } else {
                                /// 获取运营推广书籍
                                if let book = self.interventionBook {
                                    tempList.insert(book, at: 0)
                                }
                                self.goodsData = tempList
                            }
                        }
                        dataList.good.goodsPage.list = self.goodsData
                        self.getSearchResultRelay.accept(dataList)
                    case "3":
                        break
                    default:
                        break
                    }
                    
                    if firstPage {
                        self.refreshStatus.accept(.endHeaderRefresh)
                        self.refreshStatus.accept(isLastPage ? .noMoreData : .none)
                    } else {
                        self.refreshStatus.accept(isLastPage ? .noMoreData : .endFooterRefresh)
                    }
                }
            } else {
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }
    
    // 商品根据作者查询
    func fetchGoodsListByAuthor(firstPage: Bool, searchKey: String, orderDirection: String?, orderField: [String]?, responseBlock: (() -> Void)? = nil) {
        var pageNum = 1
        pageNum = firstPage ? 1 : getSearchResultRelay.value.good.goodsPage.pageNum + 1
        
        var parameters: [String: Any] = ["pageNum": pageNum,
                                         "pageSize": 10,
                                         "searchKey": searchKey]
        
        if let orderDirection = orderDirection {
            parameters.updateValue(orderDirection, forKey: "orderDirection")
        }
        if let orderField = orderField {
            parameters.updateValue(orderField, forKey: "orderField")
        }
        if let book = interventionBook {
            parameters.updateValue([book.spuCode], forKey: "spuCodeNotIn")
        }
        
        QNetworking.request(NewSearchApi.searchByAuthorCode(parameters: parameters).mapi) { response in
            
            if response.code == .success {
                if let dataList = response.transform(type: SearchResult.self) {
                    self.isAuthorLastPage = dataList.good.goodsPage.isLastPage
                    if self.isAuthorLastPage {
                        dataList.good.goodsPage.pageNum = 0
                    }
                    /// 获取违禁词
                    dataList.restricted = self.bestMatchRelay.value.restricted
                    if var tempList = dataList.good.goodsPage.list {
                        if pageNum != 1 {
                            self.goodsData = self.goodsData + tempList
                        } else {
                            /// 获取运营推广书籍
                            if let book = self.interventionBook {
                                tempList.insert(book, at: 0)
                            }
                            self.goodsData = tempList
                        }
                    }
                    dataList.good.goodsPage.list = self.goodsData
                    self.getSearchResultRelay.accept(dataList)
                    
                    if firstPage {
                        self.refreshStatus.accept(.endHeaderRefresh)
                        self.refreshStatus.accept(.none)
                    } else {
                        if self.isAuthorLastPage {
                            self.refreshStatus.accept(.noMoreData)
                        } else {
                            self.refreshStatus.accept(.endFooterRefresh)
                        }
                    }
                    
                    if self.isAuthorLastPage {
                        // 如果最后一页，加载下一页回调
                        responseBlock?()
                    }
                }
            } else {
                self.refreshStatus.accept(.noMoreData)
            }
        }
    }
    
    // 用户登录后上传本地搜索记录
    let uploadLocalSearchRecordRelay = BehaviorRelay<Bool>(value: false)
    func uploadLocalSearchRecord(searchHistory: [[String: Any]]) {
        if searchHistory.count == 0 {
            return
        }
        let parameters = ["searchHistory": searchHistory] as [String: Any]
        QNetworking.request(NewSearchApi.uploadLocalSearchRecord(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.uploadLocalSearchRecordRelay.accept(true)
            } else {
                QToast(message: response.message ?? "上传本地搜索记录失败")
            }
        }
    }
    
    // 删除搜索记录
    let deleteLocalSearchHistoryRelay = BehaviorRelay<Bool>(value: false)
    func deleteLocalSearchHistory(searchPageDetailChannel: Int = 1) {
        let parameters = ["searchPageDetailChannel": searchPageDetailChannel] as [String: Any]
        QNetworking.request(NewSearchApi.deleteLocalSearchHistory(parameters: parameters).mapi) { response in
            if response.code == .success {
                self.deleteLocalSearchHistoryRelay.accept(true)
            } else {
                QToast(message: response.message ?? "删除搜索记录失败")
            }
        }
    }
    
    // MARK: - 通用搜索
    
    func fetchCommonSearch(searchKey: String, finishBlock: (() -> Void)? = nil) {
        let group = DispatchGroup()
        
        searchBestMatch(searchKey: searchKey, searchType: 6, group: group) { _ in
        }
        
        fetchSearhGoodsList(firstPage: true, searchKey: searchKey, group: group) {}
        
        group.notify(queue: .main) {
            if let book = self.newInterventBook {
                /// 去重
                self.rsultGoodsData = self.rsultGoodsData.filter { $0.spuCode != book.spuCode }
                self.rsultGoodsData.insert(book, at: 0)
            }
            self.goodsDataList.results = self.rsultGoodsData
            self.getSearchResultRelay.accept(self.goodsDataList)
            
            self.refreshStatus.accept(.endHeaderRefresh)
            finishBlock?()
        }
    }
    
    /// 新 通用搜索 商品列表
    /// - Parameters:
    ///   - firstPage: 是否请求第一页
    ///   - searchKey: 搜索关键词
    func fetchSearhGoodsList(firstPage: Bool = false, searchKey: String, group: DispatchGroup? = nil, responseBlock: (() -> Void)? = nil) {
        group?.enter()
        let pageNum = firstPage ? 1 : getSearchResultRelay.value.pageNum + 1
        var parameters: [String: Any] = ["pageNum": pageNum,
                                         "pageSize": 10,
                                         "searchKey": searchKey,
                                         "searchType": searchType.isEmpty ? "6" : searchType,
                                         "onlyHasStock": onlyHasStock,
                                         "searchPageDetailChannel": "1"]
        if let orderDirection = orderDirection {
            parameters.updateValue(orderDirection, forKey: "orderDirection")
        } else {
            parameters.removeValue(forKey: "orderDirection")
        }
        if let orderField = orderField {
            parameters.updateValue(orderField, forKey: "orderField")
        } else {
            parameters.removeValue(forKey: "orderField")
        }
        QNetworking.request(NewSearchApi.getNewSearchGoodsResult(parameters: parameters).mapi) { response in
            if response.code == .success {
                if let result = response.transform(type: SearchResult.self) {
                    self.goodsDataList = result
                    
                    var tempList = result.results
                    if let book = self.newInterventBook {
                        tempList = tempList.filter { $0.spuCode != book.spuCode }
                    }
                    if !tempList.isEmpty {
                        if pageNum != 1 || self.isAuthorLastPage {
                            self.rsultGoodsData = self.rsultGoodsData + tempList
                        } else {
                            /// 获取运营推广书籍
                            if let book = self.newInterventBook, responseBlock == nil {
                                tempList.insert(book, at: 0)
                            }
                            self.rsultGoodsData = tempList
                        }
                    } else {
                        if pageNum == 1 {
                            self.rsultGoodsData = []
                        }
                    }
                    if responseBlock == nil {
                        /// 非单独请求
                        result.results = self.rsultGoodsData
                        self.getSearchResultRelay.accept(result)
                    }
                    
                    if !firstPage {
                        self.refreshStatus.accept(!result.hasNext ? .noMoreData : .endFooterRefresh)
                    }
                }
            } else {
                self.refreshStatus.accept(.noMoreData)
            }
            if firstPage {
                responseBlock?()
            }
            group?.leave()
        }
    }
    
    /// 搜索最佳匹配
    /// - Parameters:
    ///   - searchKey: 搜索词
    ///   - searchType: 类型
    ///   - responseBlock: 完成回调
    func searchBestMatch(searchKey: String, searchType: Int, group: DispatchGroup?, responseBlock: ((Bool) -> Void)? = nil) {
        group?.enter()
        let parameters: [String: Any] = ["searchKey": searchKey,
                                         "searchPageDetailChannel": 1,
                                         "searchType": searchType]
        bestMatchKey = searchKey
        QNetworking.request(NewSearchApi.getNewBestMatch(parameters: parameters).mapi) { response in
            self.interventionBook = nil
            self.authorCode = ""
            if let model = response.transform(type: NewBestMatchModel.self) {
                if let author = model.author {
                    self.authorCode = author.authorCode
                }
                
                // 获取推广书籍
                if let good = model.bestMatchFofGoods {
                    if model.intervention {
                        self.newInterventBook = good
                    }
                }
                
                self.newBestMatchRelay.accept(model)
                responseBlock?(true)
            } else {
                self.isAuthorLastPage = false
                responseBlock?(false)
            }
            group?.leave()
        }
    }
}

import SiSYPHEBase
import SiSYPHEUrlRoutes

enum SearchError: Error {
    case responseError(String)
    case noBestMatch
    case noNearStations
    case noUserLocation
}

extension NewSearchViewModel: @preconcurrency BookSerivceProvider {
    
    /// 多书名查书
    /// - Parameter books: 书名组
    /// - Returns: 书组
    func searchManyBooks(_ books: [String]) async throws -> [Book] {
        try await withCheckedThrowingContinuation { continuation in
            continuation.resume(throwing: SearchError.noBestMatch)
        }
    }
    
    func searchSingleBook(_ keyword: String) async throws -> Book {
        try await withCheckedThrowingContinuation { continuation in
            let parameters: [String: Any] = ["searchKey": keyword,
                                             "searchPageDetailChannel": 1,
                                             "searchType": 6]
            QNetworking.request(NewSearchApi.getNewBestMatch(parameters: parameters).mapi) { response in
                if let model = response.transform(type: NewBestMatchModel.self),
                   let bestMatchFofGoods = model.bestMatchFofGoods
                {
                    let book = bestMatchFofGoods.toBook()
                    continuation.resume(returning: book)
                } else {
                    continuation.resume(throwing: SearchError.noBestMatch)
                }
            }
        }
    }

    @MainActor func navigateToBookDetail(_ sourceType: ChatSourceType,
                                         _ book: Book,
                                         _ subject: ChatAppCardType?,
                                         _ index: Int,
                                         _ taskId: String?,
                                         _ conversationId: String? ) {
        print("Navigating to book detail: \(book.title)")
        var sourceComponent = subject?.rawValue ?? ""
        var trackerSourceType = "AI助手"
        if sourceType == .STORE_VISIT {
            sourceComponent = "逛店模式主页—AI输入框—商品卡片（含大/小)"
            trackerSourceType = "逛店模式主页"
        } else if sourceType == .STORE_VISIT_GOODSINFO {
            sourceComponent = "逛店商品详情页—向小西问更多—商品卡片（含大/小)"
            trackerSourceType = "逛店商品详情页"
        }

        Tracker.track(properties: ["EventType": "Click",
                                   "Page": trackerSourceType,
                                   "Component": sourceComponent,
                                   "SortNo": "\(index + 1)",
                                   "EntityType": "商品SPU",
                                   "EntityName": book.title,
                                   "EntityCode": book.spuCode,
                                   "JumpType": "商品SPU",
                                   "JumpName": book.title,
                                   "JumpCode": book.spuCode,
                                   "taskId": taskId ?? "",
                                   "lastSessionId": conversationId ?? ""])
        let model = GoodsLinkModel(spuType: book.spuType, spuCode: book.spuCode, sourcePage: "AI助手", sourceComponent: sourceComponent)
        routeToURL(SiSYPHEURLPathMap.routeNewGoodsDetail.rawValue, model.toJSON(), true, context: sourceType.rawValue)
    }
}

extension NewSResultModel {
    func toBook() -> Book {
        Book(
            recommendInfo: recommendInfo,
            guideTag: guideTag,
            rollingCopyList: rollingCopyList,
            rankInfo: rankInfo,
            price: price,
            priceFormat: priceFormat,
            spuCode: spuCode,
            spuType: spuType,
            marketingTagList: marketingTagList,
            title: title,
            imgUrl: imgUrl,
            presale: presale,
            soldOut: soldOut,
            goodsInfo: goodsInfo
        )
    }
}

extension SModel {
    func map<T: Codable>() -> T? {
        guard let data = data else { return nil }
        do {
            return try JSONDecoder().decode(T.self, from: JSONSerialization.data(withJSONObject: data, options: .prettyPrinted))
        } catch {
            print("Error mapping model: \(error)")
        }
        return nil
    }
}

