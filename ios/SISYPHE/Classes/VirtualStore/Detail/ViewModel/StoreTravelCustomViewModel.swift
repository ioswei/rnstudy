//
//  StoreTravelCustomViewModel.swift
//  SISYPHE
//
//  Created by AWL on 2021/11/1.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class StoreTravelCustomViewModel: QViewModel {
    private let goodsListViewModel: StoreGoodsClassificationViewModel = StoreGoodsClassificationViewModel()
    ///商店信息
    let dataStoreInfo: BehaviorRelay =   BehaviorRelay<StoreInfoModel>(value: StoreInfoModel())
    ///商店页面布局
    let dataStoreInfoLayout: BehaviorRelay =   BehaviorRelay<TravelCustomLayoutModel>(value: TravelCustomLayoutModel())
    ///banner
    let banners = BehaviorRelay<[Banner]>(value: [Banner]())
    /// 店铺-活动Banner
    let storeActivityBanners = BehaviorRelay<[Banner]>(value: [Banner]())
    ///重磅单品
    let blockbusterGoodsList = BehaviorRelay<[GoodsResultModel]>(value: [GoodsResultModel]())
    ///旅行专题
    let travelCustomGoodsList = BehaviorRelay<[TravelGoodsListData]>(value: [TravelGoodsListData]())
    ///banner拉取数据结束
    
    ///获取商店简要信息
    func fetchStoreInfo(stationCode: String?) {
        if stationCode == nil {
            QToast(message: "stationCode参数异常")
            return
        }
        let parameters: [String: Any] = ["stationCode": stationCode!]
        let taget: QApiTarget = VirtualStoreApi.storeInfo(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let storeModel = model.transform(type: StoreInfoModel.self) {
                    self.dataStoreInfo.accept(storeModel)
                } else {
                    QToast(message: "暂无店铺信息")
                }
            } else {
                QToast(message: "获取店铺信息失败")
            }
        }
        self.fetchStoreInfoLayout(stationCode: stationCode)
        
    }
    
    /// 获取店铺详情布局
    /// - Parameters:
    ///   - stationCode: 站点编码
    fileprivate func fetchStoreInfoLayout(stationCode: String?) {
        if  stationCode == nil {
            QToast(message: "参数异常，请检查参数")
            return
        }
        let parameters: [String: Any] = ["stationCode": stationCode!]
        let taget: QApiTarget =  VirtualStoreApi.storeDetailHomeLayout(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let storeModel = model.transform(type: TravelCustomLayoutModel.self) {
                    self.dataStoreInfoLayout.accept(storeModel)
                    self.fetchTravelCustomGoodLists(stationCode: stationCode)
                    self.fetchBlockbusterGoodLists(stationCode: stationCode)
                    self.loadBannerList()
                    self.loadStoreActivityBannerList(stationCode: stationCode)
                } else {
                    QToast(message: "暂无店铺布局信息")
                }
            } else {
                QToast(message: "获取店铺信息失败")
            }
        }
    }
    
    /// 获取banner列表
    fileprivate func loadBannerList() {
        QNetworking.request(MallAPI.banner(parameters: ["page": "MIRROR_NORMAL_CONCEPT"]).mapi) { response in
            if response.code == .success {
                let responseList = response.transform(type: Banner.self, data: response.data as? [Any])
                self.banners.accept(responseList ?? [Banner]())
                self.needsLayout(layoutType: .banner)
            } else {
                QToast(message: response.message ?? "获取Banner失败")
            }
        }
    }
    
    /// 店铺-活动Banner
    func loadStoreActivityBannerList(stationCode: String?) {
        let parameters: [String: Any] = ["stationCode": stationCode ?? ""]
        QNetworking.request(MallAPI.findStoreBannerList(params: parameters).mapi) { response in
            if response.code == .success {
                let responseList = response.transform(type: Banner.self, data: response.data as? [Any])
                self.storeActivityBanners.accept(responseList ?? [Banner]())
                self.needsLayout(layoutType: .storeActivityBanner)
            }
        }
    }
    
    /// 获取重磅单品信息
    /// - Parameter stationCode: 站点编码
    fileprivate func fetchBlockbusterGoodLists(stationCode: String?) {
        self.goodsListViewModel.fetchStoreGoodsList(firstPage: true,
                                                    showsLoading: false,
                                                    frontCategoryCode: nil,
                                                    stationCode: stationCode,
                                                    currentZoneDetail: "X1",
                                                    type: 1,
                                                    pageSize: 10,
                                                    dataListBlock: { [weak self] (goodsListData) in
            guard let self = self else { return }
            if let goodsList = goodsListData.list {
                self.blockbusterGoodsList.accept(goodsList)
            }
            self.needsLayout(layoutType: .blockbuster)
        })
    }
    
    /// 获取旅行专题
    /// - Parameter stationCode: 站点编码
    fileprivate func fetchTravelCustomGoodLists(stationCode: String?) {
        //        self.needsLayout(layoutType: .travelCustom)
        self.goodsListViewModel.fetchTravelGoodsList(stationCode: stationCode ?? "",
                                                     dataListBlock: { [weak self] (goodsListData) in
            guard let self = self else { return }
            if goodsListData.count > 0 {
                self.travelCustomGoodsList.accept(goodsListData)
                self.needsLayout(layoutType: .travelCustom)
            }
            
        })
    }
    
    /// 重新布局
    /// - Parameter layoutType: StoreDetailHomeLayout
    fileprivate func needsLayout(layoutType: StoreDetailHomeLayout) {
        let storeModel =  self.dataStoreInfoLayout.value
        if layoutType == .blockbuster {
            if self.blockbusterGoodsList.value.count > 0 {
                if let blockbusterViewModelIndex = storeModel.showUILayouts.firstIndex(where: {$0.layoutType == layoutType}) {
                    let blockbusterViewModel = storeModel.showUILayouts[blockbusterViewModelIndex]
                    if let itemModel = blockbusterViewModel.model as? StoreInfoLayoutItemModel {
                        itemModel.goodsList = self.blockbusterGoodsList.value
                        blockbusterViewModel.model = itemModel
                        storeModel.showUILayouts[blockbusterViewModelIndex] = blockbusterViewModel
                        storeModel.selectSection = .blockbuster
                    }
                }
            }
        } else if layoutType == .banner {
            if self.banners.value.count > 0 {
                if let bannerViewModelIndex = storeModel.showUILayouts.firstIndex(where: {$0.layoutType == layoutType}) {
                    let bannerViewModel = storeModel.showUILayouts[bannerViewModelIndex]
                    bannerViewModel.model = self.banners.value as AnyObject
                    storeModel.showUILayouts[bannerViewModelIndex] = bannerViewModel
                    storeModel.selectSection = .banner
                }
            }
        } else if layoutType == .storeActivityBanner {
            if self.storeActivityBanners.value.count > 0 {
                if let bannerViewModelIndex = storeModel.showUILayouts.firstIndex(where: {$0.layoutType == layoutType}) {
                    let bannerViewModel = storeModel.showUILayouts[bannerViewModelIndex]
                    bannerViewModel.model = self.storeActivityBanners.value as AnyObject
                    storeModel.showUILayouts[bannerViewModelIndex] = bannerViewModel
                    storeModel.selectSection = .storeActivityBanner
                }
            }
        } else if layoutType == .travelCustom {
            if self.travelCustomGoodsList.value.count > 0 {
                if let travelViewModelIndex = storeModel.showUILayouts.firstIndex(where: {$0.layoutType == layoutType}) {
                    let travelViewModel = storeModel.showUILayouts[travelViewModelIndex]
                    travelViewModel.model = self.travelCustomGoodsList.value as AnyObject
                    storeModel.showUILayouts[travelViewModelIndex] = travelViewModel
                    storeModel.selectSection = .travelCustom
                }
            }
        }
        self.dataStoreInfoLayout.accept(storeModel)
    }
    
}
