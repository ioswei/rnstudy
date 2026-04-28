//
//  MallViewModel.swift
//  SISYPHE
//
//  Created by blank on 2023/11/9.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class RxSwift.Observable
import class RxSwift.PublishSubject
import protocol RxSwift.Disposable
import protocol RxSwift.ReactiveCompatible
import struct RxSwift.Disposables

import UIKit

enum MallSectionType: Int {
    case mallDiamond = 0 // section 0  row 0 瓦片区域
    case mallActivityFloor = 1 // 配置楼层-活动楼层
    case mallMarketingFloor = 2 // 营销活动楼层
    case mallNewPeople = 3 // 新人专区
    case mallBestsellerList = 4 // 畅销榜单
    case mallEverybodyLook = 5 // 大家都在看
    case mallPlan = 6 // 热门策划
    case mallClassificationHeader = 7 // 热门分类头
    case mallClassificationSegement = 8 // 热门分类Segement
    case mallClassification = 9 // 热门分类
    case mallTheme = 10 // 主题
}

/// 分类楼层刷新状态
enum MallCategoryFloorReloadType: Int {
    case reloadAll = 0 // 刷新整体数据
    case reloadTab = 1 // 刷新tab显示数据
    case add = 2 // 有的新的商品数据加入
}

class MallViewModel: QViewModel {
    var searchString = ""
    
    /// 广告
    lazy var bannersRelay = BehaviorRelay<[MallFocusImage]>(value: [MallFocusImage]())
    /// 金刚区配置是：1、否有营销楼层数据 2、是否有新人专区数据
    lazy var configRelay = BehaviorRelay<MallConfigModel>(value: MallConfigModel())
    /// 金刚区
    lazy var diamondsRelay = BehaviorRelay<[MallDiamond]>(value: [MallDiamond]())
    lazy var diamondsHeight = CGFloat.leastNonzeroMagnitude
    /// 活动楼层
    lazy var activityFloorsRelay = BehaviorRelay<[MallActivityFloorModel]>(value: [MallActivityFloorModel]())
    /// 营销楼层
    lazy var promotionFloorRelay = BehaviorRelay<[MallPromotionFloorModel]>(value: [MallPromotionFloorModel]())
    /// 榜单
    lazy var rankListRelay = BehaviorRelay<[MallList]>(value: [MallList]())
    var rankListHeight: CGFloat = MallBestsellerListCell.getCellHeight()
    /// 热搜词
    lazy var hotSearchRelay = BehaviorRelay<[MallHotSearchModel]>(value: [MallHotSearchModel]())
    lazy var hotSearchHeight = MallEverybodyLookCell.getCellHeight()
    /// 新人用户
    lazy var newUserRelay = BehaviorRelay<MallNewUserModel>(value: MallNewUserModel())
    /// 热销策划
    lazy var hotPlanRelay = BehaviorRelay<[MallHotPlanModel]>(value: [MallHotPlanModel]())
    lazy var hotPlantHeight = MallPlanCell.getCellHeight()
    /// 分类楼层
    lazy var categoryFloorModelArray = [MallCategoryFloorModel]()
    lazy var categoryFloorModelRelay = BehaviorRelay<[MallCategoryFloorModel]>(value: [MallCategoryFloorModel]())
    /// 刷新某一层的楼层
    lazy var categoryFloorReloadRelay = BehaviorRelay<(Int, MallCategoryFloorReloadType)>(value: (0, .reloadAll))
    lazy var categoryFloorHeaderHeight = MallClassificationHeaderCell.getCellHeight()
    /// 收起高度
    lazy var categoryFloorSegementFoldHeight = CGFloat.leastNonzeroMagnitude
    /// 展开高度
    lazy var categoryFloorSegementOpenHeight = CGFloat.leastNonzeroMagnitude
    /// 主题找书
    lazy var themesHeight = MallThemeCell.getCellHeight()
    /// 全部接口成功调用完成
    let reloadAllSuccRelay = BehaviorRelay<Bool>(value: false)
    /// 骨架屏移除
    let reloadSkeletonScreenObject = PublishSubject<Any?>()
    
    func loadAllData() {
        // banner 金刚区 活动楼层 营销楼层 新人专区
        let skeletonScreenZipOb = Observable.zip(queryBanner(),
                                                 useDataChanges(),
                                                 queryActivityFloor()).share(replay: 1)
        
        //        //营销楼层 新人专区 榜单  热搜词 热门策划 分类楼层
        //        let configZipOb = Observable.zip(queryPromotionFloor(),
        //                                   queryNewUser()).share(replay: 1)
        
        // 榜单  热搜词 热门策划 分类楼层
        let zipOb = Observable.zip(skeletonScreenZipOb,
                                   queryRank(),
                                   queryHotSearch(),
                                   queryHotPlan(),
                                   queryCategoryFloorList()).share(replay: 1)
        
        skeletonScreenZipOb.subscribe(onNext: { [weak self]
            _, _, _ in
            self?.reloadSkeletonScreenObject.onNext(nil)
        }).disposed(by: rx.disposeBag)
        
        zipOb.subscribe(onNext: { [weak self]
            element in
            if element.0.0.code == .netLost && element.0.1.code == .netLost && element.0.2.code == .netLost && element.1.code == .netLost && element.2.code == .netLost && element.3.code == .netLost && element.4.code == .netLost {
                // self?.reloadAllSuccRelay 一旦为true就不再赋值
                if self?.reloadAllSuccRelay.value != true {
                    self?.reloadAllSuccRelay.accept(false)
                }
                self?.resultObject.onNext(.lost)
            } else if element.0.0.code != .success && element.0.1.code != .success && element.0.2.code != .success && element.1.code != .success && element.2.code != .success && element.3.code != .success && element.4.code != .success {
                if self?.reloadAllSuccRelay.value != true {
                    self?.reloadAllSuccRelay.accept(false)
                }
                self?.resultObject.onNext(.failed)
            } else {
                self?.reloadAllSuccRelay.accept(true)
                self?.resultObject.onNext(.refresh(nil))
            }
        }).disposed(by: rx.disposeBag)
    }
    
    @discardableResult
    func useDataChanges() -> Observable<QModel> {
        return Observable.create { observer in
            self.queryDiamonds().subscribe(onNext: { [weak self]
                response in
                guard let self = self else { return }
                debugPrint("接收到了金刚区")
                if !self.configRelay.value.newUserData && !self.configRelay.value.marketingFloor {
                    observer.on(.next(response))
                    observer.onCompleted()
                }
                if !self.configRelay.value.newUserData && self.configRelay.value.marketingFloor {
                    self.queryPromotionFloor().subscribe(onNext: {_ in 
                        debugPrint("接收到了营销楼层")
                        observer.on(.next(response))
                        observer.onCompleted()
                    }).disposed(by: self.rx.disposeBag)
                }
                if self.configRelay.value.newUserData && !self.configRelay.value.marketingFloor {
                    self.queryNewUser().subscribe(onNext: {_ in 
                        debugPrint("接收到了新用户")
                        observer.on(.next(response))
                        observer.onCompleted()
                    }).disposed(by: self.rx.disposeBag)
                }
                if self.configRelay.value.newUserData && self.configRelay.value.marketingFloor {
                    Observable.zip(queryPromotionFloor(),
                                   queryNewUser()).share(replay: 1).subscribe(onNext: {
                        _, _ in
                        debugPrint("接收到了新用户")
                        debugPrint("接收到了营销楼层")
                        observer.on(.next(response))
                        observer.onCompleted()
                    }).disposed(by: self.rx.disposeBag)
                }
            }).disposed(by: self.rx.disposeBag)
            
            return Disposables.create {
            }
        }
    }
    
    @discardableResult
    /// banner
    /// - Returns: response
    func queryBanner() -> Observable<QModel> {
        return QNetworking.requestObserable(MallAPI.focusImages.mapi) { response in
            if response.code == .success {
                if let banners = response.transform(type: MallFocusImage.self, data: response.data as? [Any]) {
                    self.bannersRelay.accept(banners)
                }
            } else {
                QToast(message: response.message ?? "获取Banner失败")
            }
        }
    }
    
    @discardableResult
    /// 获取金刚区
    /// - Returns: response
    func queryDiamonds() -> Observable<QModel> {
        return QNetworking.requestObserable(NewMallApi.findKingkong.mapi) { response in
            if response.code == .success {
                if let configModel = response.transform(type: MallConfigModel.self) {
                    self.configRelay.accept(configModel)
                    if !configModel.newUserData {
                        // 如说没有新人专区数据 重置
                        self.newUserRelay.accept(MallNewUserModel())
                    }
                    if !configModel.marketingFloor {
                        // 如说没有营销数据 重置
                        self.promotionFloorRelay.accept([MallPromotionFloorModel]())
                    }
                    if self.diamondsRelay.value != configModel.config {
                        self.diamondsRelay.accept(configModel.config)
                        self.diamondsHeight = MallDiamondsCell.getCellHeight(count: self.diamondsRelay.value.count)
                    }
                }
            } else {
                QToast(message: response.message ?? "获取金刚区失败")
            }
        }
    }
    
    @discardableResult
    /// 活动楼层
    /// - Returns: response
    func queryActivityFloor() -> Observable<QModel> {
        return QNetworking.requestObserable(NewMallApi.activityFloor.mapi) { response in
            if response.code == .success {
                if let floors = response.transform(type: MallActivityFloorModel.self, data: response.data as? [Any]) {
                    floors.forEach { model in
                        model.styleList = model.styleList.sorted(by: { $0.bannerType < $1.bannerType })
                    }
                    self.activityFloorsRelay.accept(floors)
                }
            } else {
                QToast(message: response.message ?? "获取活动楼层失败")
            }
        }
    }
    
    @discardableResult
    /// 获取营销楼层数据
    /// - Returns: response
    func queryPromotionFloor() -> Observable<QModel> {
        return QNetworking.requestObserable(NewMallApi.findPromotionFloorAll.mapi) { response in
            if response.code == .success {
                if let floors = response.transform(type: MallPromotionFloorModel.self, data: response.data as? [Any]) {
                    self.promotionFloorRelay.accept(floors)
                }
            } else {
                QToast(message: response.message ?? "获取营销楼层失败")
            }
        }
    }
    
    @discardableResult
    /// 获取热搜词
    /// - Returns: response
    func queryHotSearch() -> Observable<QModel> {
        return QNetworking.requestObserable(NewMallApi.findHotSearchWords.mapi) { response in
            if response.code == .success {
                if let floors = response.transform(type: MallHotSearchModel.self, data: response.data as? [Any]) {
                    self.hotSearchRelay.accept(floors)
                }
            } else {
                QToast(message: response.message ?? "获取热搜词失败")
            }
        }
    }
    
    @discardableResult
    /// 获取热销策划
    /// - Returns: response
    func queryHotPlan() -> Observable<QModel> {
        return QNetworking.requestObserable(NewMallApi.hotPlan.mapi) { response in
            if response.code == .success {
                if let hots = response.transform(type: MallHotPlanModel.self, data: response.data as? [Any]) {
                    self.hotPlanRelay.accept(hots)
                }
            } else {
                QToast(message: response.message ?? "获取热销策划失败")
            }
        }
    }
    
    @discardableResult
    /// 获取新人用户
    /// - Returns: response
    func queryNewUser() -> Observable<QModel> {
        return QNetworking.requestObserable(NewMallApi.newUser.mapi) { response in
            if response.code == .success {
                if let newUse = response.transform(type: MallNewUserModel.self) {
                    self.newUserRelay.accept(newUse)
                }
            } else {
                QToast(message: response.message ?? "获取新人用户失败")
            }
        }
    }
    
    @discardableResult
    /// 分类楼层
    /// - Returns: response
    func queryCategoryFloorList() -> Observable<QModel> {
        return QNetworking.requestObserable(NewMallApi.floorList.mapi) { response in
            if response.code == .success {
                if let floors = response.transform(type: MallCategoryFloorModel.self, data: response.data as? [Any]) {
                    self.categoryFloorSegementFoldHeight = MallClassificationSegementCell.getHeight(isOpen: false, dataArray: floors)
                    self.categoryFloorSegementOpenHeight = MallClassificationSegementCell.getHeight(isOpen: true, dataArray: floors)
                    self.categoryFloorModelArray = floors
                    self.categoryFloorModelRelay.accept(floors)
                }
            } else {
                QToast(message: response.message ?? "获取分类楼层")
            }
        }
    }
    
    /// 列表滑到指定位置，获取分类楼层详情数据 tab+商品
    func queryCategoryFloorList(floorModel: MallCategoryFloorModel) {
        let queryIndex: Int? = categoryFloorModelArray.firstIndex(of: floorModel)
        floorModel.hasQuery = true
        
        // 样式二 获取tab
        if floorModel.showTabs == nil && floorModel.type == .STYLE_TWO {
            var params: [String: Any] = [:]
            params["id"] = floorModel.id
            QNetworking.request(NewMallApi.categoryFloorTabShow(params: params).mapi) { response in
                if response.code == .success {
                    if let showTabsModel = response.transform(type: MallCategoryFloorTabModel.self), let queryIndex = queryIndex {
                        floorModel.showTabs = showTabsModel.showTabs
                        self.categoryFloorReloadRelay.accept((queryIndex, .reloadTab))
                    }
                }
            }
        }
        
        // 获取商品信息
        queryCategoryFloorAllList(floorModel: floorModel)
    }
    
    /// 分类楼层请求商品数据 样式一 样式三 样式四（文创）样式二（全部）
    /// - Parameter floorModel: 楼层数据
    func queryCategoryFloorAllList(floorModel: MallCategoryFloorModel) {
        let queryIndex: Int? = categoryFloorModelArray.firstIndex(of: floorModel)
        var params: [String: Any] = [:]
        params["id"] = floorModel.id
        QNetworking.request(NewMallApi.floorInfo(params: params).mapi) { response in
            if response.code == .success {
                if let responseData = response.transform(type: MallCategoryFloorModel.self), let queryIndex = queryIndex {
                    responseData.hasQuery = true
                    floorModel.categoryFloorStyleConfig.categoryFloorContentList = responseData.categoryFloorStyleConfig.categoryFloorContentList
                    self.categoryFloorReloadRelay.accept((queryIndex, .reloadAll))
                } else {
                    if let queryIndex = queryIndex {
                        self.categoryFloorModelArray[queryIndex].hasQuery = false
                    }
                    QToast(message: response.message ?? "获取楼层商品失败")
                }
            } else {
                if let queryIndex = queryIndex {
                    self.categoryFloorModelArray[queryIndex].hasQuery = false
                }
                QToast(message: response.message ?? "获取楼层商品失败")
            }
        }
    }
    
    /// 分类楼层请求商品数据 样式二（Tab 畅销 精选 新品 ）
    /// - Parameter floorModel: 楼层数据
    func queryCategoryFloorTabList(floorModel: MallCategoryFloorModel) {
        let queryIndex: Int? = categoryFloorModelArray.firstIndex(of: floorModel)
        var params: [String: Any] = [:]
        params["id"] = floorModel.id
        params["type"] = floorModel.selectTab.rawValue
        //        params["pageNum"] = floorModel.selectTabPage
        //        params["pageSize"] = 10
        params["cursorStart"] = floorModel.cursorStart
        params["cursorEnd"] = floorModel.cursorEnd
        
        QNetworking.request(NewMallApi.floorTabInfo(params: params).mapi) { response in
            if response.code == .success {
                if let products = response.transform(type: ProductInfoListModel.self, data: response.data?["records"] as? [Any]), let queryIndex = queryIndex {
                    var listModel: CategoryFloorContentListModel?
                    if floorModel.selectTabPage != 1 {
                        listModel = floorModel.categoryFloorStyleConfig.categoryFloorContentList[0]
                        listModel?.contentCategory.productInfoList.append(contentsOf: products)
                    } else {
                        listModel = CategoryFloorContentListModel()
                        listModel?.contentCategory.productInfoList = products
                        listModel?.contentCategory.title = "\(floorModel.categoryFloorStyleConfig.name)\(floorModel.selectTab.showName)"
                        listModel?.contentCategory.color = floorModel.categoryFloorStyleConfig.titleColor
                    }
                    floorModel.hasNextPage = response.hasNextPage
                    // 最多只有有99条数据
                    if listModel?.contentCategory.productInfoList.count ?? 0 >= 99 {
                        floorModel.hasNextPage = false
                    }
                    if let listModel = listModel {
                        floorModel.categoryFloorStyleConfig.categoryFloorContentList = [listModel]
                    }
                    if floorModel.selectTabPage == 1 {
                        self.categoryFloorReloadRelay.accept((queryIndex, .reloadAll))
                    } else {
                        self.categoryFloorReloadRelay.accept((queryIndex, .add))
                    }
                    floorModel.selectTabPage += 1
                } else {
                    QToast(message: response.message ?? "获取楼层商品失败")
                }
            }
        }
    }
    
    @discardableResult
    /// 获取榜单
    /// - Returns: response
    func queryRank() -> Observable<QModel> {
        return Observable.create { observer in
            QNetworking.request(MallAPI.queryRankConfig.mapi) { response in
                if response.code == .success {
                    let responseList = response.transform(type: MallList.self, data: response.data as? [Any])
                    ?? [MallList]()
                    if responseList.count == 0 {
                        observer.on(.next(response))
                        observer.onCompleted()
                    } else {
                        let listGroup = DispatchGroup()
                        responseList.forEach { list in
                            self.queryListGoods(for: list, in: listGroup)
                        }
                        listGroup.notify(queue: .main) {
                            let validLists = responseList.filter({ !$0.goodsList.isEmpty })
                            self.rankListRelay.accept(validLists)
                            observer.on(.next(response))
                            observer.onCompleted()
                        }
                    }
                } else {
                    observer.on(.next(response))
                    observer.onCompleted()
                    QToast(message: response.message ?? "获取榜单失败")
                }
            }
            return Disposables.create {
            }
        }
    }
    
    func queryListGoods(for list: MallList, in group: DispatchGroup) {
        group.enter()
        var params: [String: Any] = [:]
        var api: MallAPI?
        
        switch list.rankType {
        case .subject:
            params["subjectCode"] = list.rankCode
            api = MallAPI.querySubjectGoods(parameters: params)
            break
        case .category:
            params["categoryCode"] = list.rankCode
            api = MallAPI.queryCategoryGoods(parameters: params)
            break
        case .newBook:
            api = MallAPI.queryNewbookGoods(parameters: params)
            break
        case .nowRank, .weekRank:
            params["rankTypeEnum"] = list.rankCode
            api = MallAPI.queryHotFocusGoods(parameters: params)
            break
        case .year:
            api = MallAPI.queryYearDetailGoods(parameters: params)
            break
        case .none:
            return
        }
        
        guard let api = api else { return }
        QNetworking.request(api.mapi) { response in
            if response.code == .success {
                let responseData = response.data as? [Any]
                if let goods = response.transform(type: GoodsResultModel.self, data: responseData) {
                    list.goodsList = goods
                }
            } else {
                QToast(message: response.message ?? "获取榜单商品失败")
            }
            group.leave()
        }
    }
}
