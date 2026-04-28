//
//  StoreInfoViewModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit
import SiSYPHEUIKit

class StoreInfoViewModel: QViewModel {
    private let goodsListViewModel: StoreGoodsClassificationViewModel = StoreGoodsClassificationViewModel()
    ///商店信息
    let dataStoreInfo: BehaviorRelay = BehaviorRelay<StoreInfoModel>(value: StoreInfoModel())
    ///商店页面布局
    let dataStoreInfoLayout: BehaviorRelay =  BehaviorRelay<StoreInfoLayoutModel>(value: StoreInfoLayoutModel())
    ///banner
    let banners = BehaviorRelay<[Banner]>(value: [Banner]())
    /// 店铺-活动Banner
    let storeActivityBanners = BehaviorRelay<[Banner]>(value: [Banner]())
    ///重磅单品
    let blockbusterGoodsList = BehaviorRelay<[GoodsResultModel]>(value: [GoodsResultModel]())
    ///banner拉取数据结束
    private var isBannerPullComplete: Bool = false
    ///重磅单品拉取数据结束
    private var isBlockbusterListPullComplete: Bool = false
    ///获取商店简要信息
    func fetchStoreInfo(stationCode: String?) {
        if stationCode == nil {
            SIToast.makeToast("stationCode参数异常", .warning)
            return
        }
        let parameters: [String: Any] = ["stationCode": stationCode!]
        let taget: QApiTarget = VirtualStoreApi.storeInfo(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let storeModel = model.transform(type: StoreInfoModel.self) {
                    self.dataStoreInfo.accept(storeModel)
                } else {
                    SIToast.makeToast("暂无店铺信息", .failure)
                }
            } else {
                SIToast.makeToast("获取店铺信息失败", .failure)
            }
        }
        self.fetchStoreInfoLayout(stationCode: stationCode)
        self.loadBannerList()
        self.fetchBlockbusterGoodLists(stationCode: stationCode)
    }
    
    /// 获取店铺详情布局
    /// - Parameters:
    ///   - stationCode: 站点编码
    fileprivate func fetchStoreInfoLayout(stationCode: String?) {
        if  stationCode == nil {
            SIToast.makeToast("参数异常，请检查参数", .warning)
            return
        }
        let parameters: [String: Any] = ["stationCode": stationCode!]
        let taget: QApiTarget =  VirtualStoreApi.storeDetailHomeLayout(params: parameters).mapi
        QNetworking.request(taget) { (model) in
            if model.code == .success {
                if let storeModel = model.transform(type: StoreInfoLayoutModel.self) {
                    self.dataStoreInfoLayout.accept(storeModel)
                    if !self.isBannerPullComplete {
                        self.needsLayout(layoutType: .banner)
                    } else {
                        self.needsLayout(layoutType: .banner, isRemove: self.banners.value.count == 0)
                    }
                    if !self.isBlockbusterListPullComplete {
                        self.needsLayout(layoutType: .blockbuster)
                    } else {
                        self.needsLayout(layoutType: .blockbuster, isRemove: self.blockbusterGoodsList.value.count == 0)
                    }
                    self.loadStoreActivityBannerList(stationCode: stationCode)
                } else {
                    SIToast.makeToast("暂无店铺布局信息", .failure)
                }
            } else {
                SIToast.makeToast("获取店铺信息失败", .failure)
            }
        }
    }
    
    /// 获取banner列表
    fileprivate func loadBannerList() {
        QNetworking.request(MallAPI.banner(parameters: ["page": "MIRROR_NORMAL_CONCEPT"]).mapi) { response in
            if response.code == .success {
                let responseList = response.transform(type: Banner.self, data: response.data as? [Any])
                self.banners.accept(responseList ?? [Banner]())
                self.needsLayout(layoutType: .banner, isRemove: self.banners.value.count == 0)
            } else {
                SIToast.makeToast(response.message ?? "获取Banner失败", .failure)
            }
            self.isBannerPullComplete = true
        }
    }
    
    /// 店铺-活动Banner
    func loadStoreActivityBannerList(stationCode: String?) {
        let parameters: [String: Any] = ["stationCode": stationCode ?? ""]
        QNetworking.request(MallAPI.findStoreBannerList(params: parameters).mapi) { response in
            if response.code == .success {
                let responseList = response.transform(type: Banner.self, data: response.data as? [Any])
                self.storeActivityBanners.accept(responseList ?? [Banner]())
                self.needsLayout(layoutType: .storeActivityBanner, isRemove: self.storeActivityBanners.value.count == 0)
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
            self.isBlockbusterListPullComplete = true
            self.needsLayout(layoutType: .blockbuster ,isRemove: self.blockbusterGoodsList.value.count == 0)
        })
    }
    
    /// 重新布局
    /// - Parameter layoutType: StoreDetailHomeLayout
    fileprivate func needsLayout(layoutType: StoreDetailHomeLayout, isRemove: Bool = false) {
        let storeModel =  self.dataStoreInfoLayout.value
        if isRemove {
            storeModel.showUILayouts.removeFirst(where: {$0.layoutType == layoutType})
        }
        if layoutType == .blockbuster {
            if self.blockbusterGoodsList.value.count > 0 {
                if let blockbusterViewModelIndex = storeModel.showUILayouts.firstIndex(where: {$0.layoutType == layoutType}) {
                    let blockbusterViewModel = storeModel.showUILayouts[blockbusterViewModelIndex]
                    if let itemModel = blockbusterViewModel.model as? StoreInfoLayoutItemModel {
                        itemModel.goodsList = self.blockbusterGoodsList.value
                        blockbusterViewModel.model = itemModel
                        storeModel.showUILayouts[blockbusterViewModelIndex] = blockbusterViewModel
                    }
                }
            }
        } else if layoutType == .banner {
            if self.banners.value.count > 0 {
                if let bannerViewModelIndex = storeModel.showUILayouts.firstIndex(where: {$0.layoutType == layoutType}) {
                    let bannerViewModel = storeModel.showUILayouts[bannerViewModelIndex]
                    bannerViewModel.model = self.banners.value as AnyObject
                    storeModel.showUILayouts[bannerViewModelIndex] = bannerViewModel
                }
            }
        } else if layoutType == .storeActivityBanner {
            if self.storeActivityBanners.value.count > 0 {
                if let bannerViewModelIndex = storeModel.showUILayouts.firstIndex(where: {$0.layoutType == layoutType}) {
                    let bannerViewModel = storeModel.showUILayouts[bannerViewModelIndex]
                    bannerViewModel.model = self.storeActivityBanners.value as AnyObject
                    storeModel.showUILayouts[bannerViewModelIndex] = bannerViewModel
                }
            }
        }
        self.dataStoreInfoLayout.accept(storeModel)
    }
}

