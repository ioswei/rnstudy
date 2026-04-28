//
//  SIKeyNewBookListViewModel.swift
//  SISYPHE
//
//  Created by blank on 2024/5/9.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import enum SiSYPHEBase.SEmptyState

import UIKit

class SIKeyNewBookListViewModel: QViewModel {
    /// 类型
    var type: SIKeyNewBookListType = .exquisite
    var editIndex: Int = 0
    var category: SIHomeCategoryLabelModel?
    private var pageNum = 1
    /// 编辑推荐
    var editDataArray = [SIHomeSelectedBooksInfoModel]()
    /// 小卡片
    var smallCardDataArray = [SISmallCardGoodsModel]()
    /// 独家专享编辑推荐 大卡片
    var exclusiveEditData = [SIHomeImageLinkModel]()
    /// 独家专享顶部大卡片
    var exclusiveTopDataRelay = BehaviorRelay<[SIHomeImageLinkModel]>(value: [SIHomeImageLinkModel]())
    var categoryLabelListRelay = BehaviorRelay<[SIHomeCategoryLabelModel]>(value: [SIHomeCategoryLabelModel]())
    var tabRefreshSubject = PublishSubject<SEmptyState>()
    /// 骨架屏
    let skeletonViewSubject = PublishSubject<Any?>()
    
    var hasNextPage:Bool = true
    
    /// 获取顶部菜单分类
    /// - Parameter isEdit: 是否选中编辑
    func getTabData(_ isSelectEdit: Bool) {
        var api: SIHomeApi?
        switch type {
        case .exquisite:
            api = SIHomeApi.exquisiteCategoryList
        case .soonUp:
            api = SIHomeApi.soonUpCategoryList
        case .hightPopularity:
            break
        case .exclusive:
            api = SIHomeApi.exclusiveSmallCardCategoryList
        }
        guard let api = api else { return }
        QNetworking.request(api.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                var array = [SIHomeCategoryLabelModel]()
                if let responseList = SIConversionTool<SIHomeCategoryLabelModel>().parseArray(response.data as? [Any]) {
                    array.append(contentsOf: responseList)
                }
                
                let allModel = SIHomeCategoryLabelModel()
                allModel.categoryName = self.type == .exclusive ? "全部" : "全部精选"
                let editModel = SIHomeCategoryLabelModel()
                editModel.categoryName = "编辑推荐"
                if self.type == .exclusive {
                    self.editIndex = 1
                    array.insert(editModel, at: 0)
                    array.insert(allModel, at: 0)
                } else {
                    self.editIndex = 0
                    array.insert(allModel, at: 0)
                    array.insert(editModel, at: 0)
                }
                if isSelectEdit {
                    category = editModel
                } else {
                    self.category = array.first
                }
                self.categoryLabelListRelay.accept(array)
                self.getData(true)
            } else {
                self.skeletonViewSubject.onNext(nil)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
                self.tabRefreshSubject.onNext(response.code == .netLost ? .lost : .faild)
            }
        }
    }
    
    /// 获取数据
    /// - Parameter isReset: 是否重置
    func getData(_ isReset: Bool = false) {
        if category?.categoryName == "编辑推荐" {
            if type == .exclusive {
                exclusiveGetEditData(isReset)
            } else {
                self.getEditData(isReset)
            }
        } else {
            self.getCategoryData(isReset)
        }
        if isReset {
            if let category = category, category.categoryName == "全部", type == .exclusive {
                exclusiveGetTopData()
            } else {
                self.exclusiveTopDataRelay.accept([])
            }
        }
    }
    
    /// 精选/即将上架/超高人气/独家专享 小卡片列表数据
    /// - Parameter isReset: 是否重置
    private func getCategoryData(_ isReset: Bool = false) {
        var requestParams: [String: Any] = [:]
        requestParams["pageSize"] = 10
        if isReset {
            pageNum = 1
        }
        requestParams["pageNum"] = pageNum
        // 超高人气不需要分类
        if let category = category, !category.categoryCode.isEmpty, type != .hightPopularity {
            requestParams["categoryFullCode"] = category.categoryCode
            if let filterSecondCategory = category.filterSecondCategory {
                requestParams["categoryFullCode"] = "\(category.categoryCode)/\(filterSecondCategory.categoryCode)"
                if let filterThreeCategory = category.filterThreeCategory {
                    requestParams["categoryFullCode"] = "\(category.categoryCode)/\(filterSecondCategory.categoryCode)/\(filterThreeCategory.categoryCode)"
                }
            }
        }
        var api: SIHomeApi
        switch type {
        case .exquisite:
            api = SIHomeApi.exquisiteSmallCard(params: requestParams)
        case .soonUp:
            api = SIHomeApi.soonUpSmallCard(params: requestParams)
        case .hightPopularity:
            api = SIHomeApi.highPopularitySmallCardPage(params: requestParams)
        case .exclusive:
            api = SIHomeApi.exclusiveSmallCardPage(params: requestParams)
        }
        QNetworking.request(api.mapi) { response in
            self.skeletonViewSubject.onNext(nil)
            if response.code == .success {
                if isReset {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                if let responseList = SIConversionTool<SIResponseList<SISmallCardGoodsModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
                    if isReset {
                        self.smallCardDataArray = list
                    } else {
                        self.smallCardDataArray.append(contentsOf: list)
                    }
                    self.pageNum = self.pageNum + 1
                    self.hasNextPage = responseList.hasNextPage
                    self.refreshStatus.accept(responseList.hasNextPage ? .endFooterRefresh : .noMoreData)
                }
                self.resultObject.onNext(.next(isReset))
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.refreshStatus.accept(isReset ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
    
    /// 编辑推荐
    /// - Parameter isReset: 是否重置
    private func getEditData(_ isReset: Bool = false) {
        var requestParams: [String: Any] = [:]
        requestParams["pageSize"] = 10
        if isReset {
            pageNum = 1
        }
        requestParams["pageNum"] = pageNum
        let api = type == .exquisite ? SIHomeApi.exquisiteBigCard(params: requestParams) : SIHomeApi.soonUpBigCard(params: requestParams)
        QNetworking.request(api.mapi) { response in
            self.skeletonViewSubject.onNext(nil)
            if response.code == .success {
                if isReset {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                if let responseList = SIConversionTool<SIResponseList<SIHomeSelectedBooksInfoModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
                    if isReset {
                        self.editDataArray = list
                    } else {
                        self.editDataArray.append(contentsOf: list)
                    }
                    self.pageNum = self.pageNum + 1
                    self.hasNextPage = responseList.hasNextPage
                    self.refreshStatus.accept(responseList.hasNextPage ? .endFooterRefresh : .noMoreData)
                }
                self.resultObject.onNext(.next(isReset))
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.refreshStatus.accept(isReset ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
    
    /// 独家专享编辑推荐
    /// - Parameter isReset: 是否重置
    private func exclusiveGetEditData(_ isReset: Bool = false) {
        var requestParams: [String: Any] = [:]
        requestParams["pageSize"] = 10
        if isReset {
            pageNum = 1
        }
        requestParams["pageNum"] = pageNum
        QNetworking.request(SIHomeApi.exclusiveBigCardPage(params: requestParams).mapi) { response in
            self.skeletonViewSubject.onNext(nil)
            if response.code == .success {
                if isReset {
                    self.refreshStatus.accept(.endHeaderRefresh)
                }
                if let responseList = SIConversionTool<SIResponseList<SIHomeImageLinkModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
                    if isReset {
                        self.exclusiveEditData = list
                    } else {
                        self.exclusiveEditData.append(contentsOf: list)
                    }
                    self.pageNum = self.pageNum + 1
                    self.hasNextPage = responseList.hasNextPage
                    self.refreshStatus.accept(responseList.hasNextPage ? .endFooterRefresh : .noMoreData)
                }
                self.resultObject.onNext(.next(isReset))
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
                self.refreshStatus.accept(isReset ? .endHeaderRefresh : .endFooterRefresh)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
    
    /// 独家专享顶部数据
    private func exclusiveGetTopData() {
        var requestParams: [String: Any] = [:]
        requestParams["pageSize"] = 10
        requestParams["pageNum"] = 1
        QNetworking.request(SIHomeApi.exclusiveBigCardPage(params: requestParams).mapi) { response in
            self.skeletonViewSubject.onNext(nil)
            if response.code == .success {
                if let responseList = SIConversionTool<SIResponseList<SIHomeImageLinkModel>>().parseDic(response.data as? [String: Any]), let list = responseList.list {
                    self.exclusiveTopDataRelay.accept(list)
                }
            } else {
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
    
}
