//
//  NewTotalRankDetailViewModel.swift
//  SISYPHE
//
//  Created by blank on 2023/3/15.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject

import UIKit

class NewTotalRankDetailViewModel: QViewModel {
    
    private var index: Int = 1
    private var pageSize = 10
    
    var code = ""
    var fatherCode = ""
    
    var timeType:RankDetailTimeType = RankDetailTimeType.day
    
    var selectCategoryModel:NewTotalRankDetailRankCategoryModel = NewTotalRankDetailRankCategoryModel() {
        didSet {
            code = selectCategoryModel.code
        }
    }
    
    var type = NewTotalRankDetailType.category
    
    var dataListRelay = BehaviorRelay(value: [GoodsResultModel]())

    var topModelRelay = BehaviorRelay(value: NewTotalRankDetailTopModel())
    
    /// 顶部数据获取状态
    var topResultObject = PublishSubject<QResultAction>()

    func loadChangeCategroyData() {
        self.getCategoryDetailTop(isRequsetGoods: false)
        self.getCategoryDetail()
    }
    
    /// 请求头部
    /// responseBlock有值的情况用于刷新头部信息
    func getCategoryDetailTop(isRequsetGoods: Bool = true) {
        
        var params = [String: Any]()
        
        var api:MallAPI?
        switch type {
        case .subject:
            params["id"] = code
            api = MallAPI.querySubjectDetailTop(parameters: params)
            break
        case .category:
            params["categoryCode"] = fatherCode
            api = MallAPI.queryCategoryDetailTop(parameters: params)
            break
        case .newBook:
            params["categoryCode"] = fatherCode
            api = MallAPI.queryNewBookDetailTop(parameters: params)
            break
        case .nowRank,.weekRank:
            params["rankType"] = code
            api = MallAPI.queryHotFocusDetailTop(parameters: params)
            break
        case .year:
            params["rankYearId"] = fatherCode
            api = MallAPI.queryYearDetailTop(parameters: params)
            break
        case .none:
            return
        }
        
        if isRequsetGoods {
            requsetTopAndGoods(api: api)
        } else{
            requsetTopInfo(api: api)
        }
    }
    
    func requsetTopAndGoods(api: MallAPI?) {
        guard let api = api else { return }
        QNetworking.request(api.mapi) { [weak self] (response) in
            guard let self = self else { return }
            if response.code == .success {
                if let model = response.transform(type: NewTotalRankDetailTopModel.self) {
                    if self.type == .subject { // 主题
                        self.getCategoryDetail()
                    }else{
                        if model.categorys.count > 0 {
                            switch self.type {
                            case .category:
                                let allItem = NewTotalRankDetailRankCategoryModel()
                                allItem.code = self.fatherCode
                                allItem.name = "总榜"
                                model.categorys.insert(allItem, at: 0)
                                if self.code.isEmpty {
                                    self.selectCategoryModel = allItem
                                }else{
                                    self.selectCategoryModel = model.categorys.first(where: { $0.code == self.code}) ?? model.categorys[0]
                                }
                                break
                            case .newBook:
                                let allItem = NewTotalRankDetailRankCategoryModel()
                                allItem.code = self.fatherCode
                                allItem.name = "全部"
                                model.categorys.insert(allItem, at: 0)
                                if self.code.isEmpty {
                                    self.selectCategoryModel = allItem
                                }else{
                                    self.selectCategoryModel = model.categorys.first(where: { $0.code == self.code}) ?? model.categorys[0]
                                }
                                break
                            default:
                                self.selectCategoryModel = model.categorys.first(where: { $0.code == self.code}) ?? model.categorys[0]
                                break
                            }
                        }
                        self.getCategoryDetail()
                    }
                    self.topModelRelay.accept(model)
                }
                self.topResultObject.onNext(.refresh(nil))
            } else {
                self.topResultObject.onNext(response.code == .netLost ? .lost : .failed)
            }
        }
    }
    
    func requsetTopInfo(api: MallAPI?) {
        guard let api = api else { return }
        QNetworking.request(api.mapi) { [weak self] (response) in
            guard let self = self else { return }
            if response.code == .success {
                if let model = response.transform(type: NewTotalRankDetailTopModel.self) {
                    if model.categorys.count > 0 {
                        switch self.type {
                        case .category:
                            let allItem = NewTotalRankDetailRankCategoryModel()
                            allItem.code = self.fatherCode
                            allItem.name = "总榜"
                            model.categorys.insert(allItem, at: 0)
                            break
                        case .newBook:
                            let allItem = NewTotalRankDetailRankCategoryModel()
                            allItem.code = self.fatherCode
                            allItem.name = "全部"
                            model.categorys.insert(allItem, at: 0)
                            break
                        default:
                            break
                        }
                    }
                    self.topModelRelay.accept(model)
                }
            }
        }
    }
    
    /// 加载商品列表
    /// - Parameter isLoadMore:是否加载更多
    func getCategoryDetail(_ isLoadMore: Bool = false) {
//        categoryCode    分类code        false
//        pageNum    [分页]当前页码 ,示例值(1)        false
//        pageSize    [分页]每页记录数 ,示例值(10)        false
//        rankTimeType    时间筛选类型,可用值:DAY,WEEK,MONTH
        
        if !isLoadMore {
            index = 1
        }
        var params = [String: Any]()
        params["pageNum"] = index
        params["pageSize"] = pageSize
        
        var api:MallAPI?
        
        switch type {
        case .subject:
            params["rankTimeType"] = timeType.rawValue
            params["id"] = self.code
            api = MallAPI.querySubjectDetailGoods(parameters: params)
            break
        case .category:
            params["categoryCode"] = self.fatherCode
            params["childCategoryCode"] = selectCategoryModel.code
            params["rankTimeType"] = timeType.rawValue
            api = MallAPI.queryCategoryDetailGoods(parameters: params)
            break
        case .newBook:
            params["categoryCode"] = selectCategoryModel.code
            params["rankTimeType"] = timeType.rawValue
            api = MallAPI.queryNewBookDetailGoods(parameters: params)
            break
        case .nowRank,.weekRank:
            params["rankType"] = selectCategoryModel.code
            api = MallAPI.queryHotFocuskDetailGoods(parameters: params)
            break
        case .year:
            params["rankYearSubId"] = selectCategoryModel.code
            api = MallAPI.queryYearDetailGoods(parameters: params)
            break
        case .none:
            return
        }
        
        guard let api = api else { return }
        QNetworking.request(api.mapi) { [weak self] (responseModel) in
            guard let self = self else { return }
            if responseModel.code == .netLost {
                self.refreshStatus.accept(.endHeaderRefresh)
                self.refreshStatus.accept(.endFooterRefresh)
                return
            }
            if responseModel.code == .success {
                var items = self.dataListRelay.value
                if self.index == 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                    items.removeAll()
                }
                
                if let array = responseModel.transform(type: GoodsResultModel.self, data: responseModel.data?["records"] as? [Any]) {
                    items.append(contentsOf:array)
                }

                self.dataListRelay.accept(items)
                /// 分页数量限制
                if responseModel.hasNextPage {
                    let size = self.topModelRelay.value.top.int ?? 50
                    if size > 10 && self.index*self.pageSize >= size {
                        self.refreshStatus.accept(.noMoreData)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                }else{
                    self.refreshStatus.accept(.noMoreData)
                }
                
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
                self.resultObject.onNext(responseModel.code == .netLost ? .lost : .failed)
                self.refreshStatus.accept(.noMoreData)
                self.refreshStatus.accept(.endFooterRefresh)
                self.resultObject.onNext(.toast(responseModel.message ?? "商品列表获取失败"))
            }
        }
    }
}
