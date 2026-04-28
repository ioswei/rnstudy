//
//  WinWillDetailViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/6/3.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class SiSYPHEBase.BaseListResponseModel
import enum SiSYPHEBase.SortDirection


import Foundation
import RxCocoa

/// 特色专区类型
enum WinWillFeatureType: Int {
    /// 重点畅销
    case sale = 2
    /// 重磅单品
    case single = 1
    /// 主题推荐
    case recommend = 3
    
    var description: String {
        switch self {
        case .sale:
            return "重点畅销"
        case .single:
            return "重磅单品"
        case .recommend:
            return "主题推荐"
        }
    }
    
    var order: Int {
        switch self {
        case .sale:
            return 1
        case .single:
            return 2
        case .recommend:
            return 3
        }
    }
    
}

class WinWillDetailViewModel: QViewModel {
    
    var stationCode = ""
    var questionCode = ""
    
    lazy var storeInfo = BehaviorRelay<StoreInfoModel>(value: StoreInfoModel())
    lazy var layout = BehaviorRelay<WinWillLayoutModel>(value: WinWillLayoutModel())
    lazy var banners = BehaviorRelay<[Banner]>(value: [Banner]())
    /// 店铺-活动Banner
    lazy var storeActivityBanners = BehaviorRelay<[Banner]>(value: [Banner]())
    
    /// 十大主题
    lazy var categoryList = [Category]()
    
    /*特色专区*/
    /// 重点畅销
    lazy var saleList = [GoodsResultModel]()
    /// 重磅单品
    lazy var singleList = [GoodsResultModel]()
    /// 主题推荐
    lazy var recommendList = [GoodsResultModel]()
    
    var featureIsEmpty: Bool {
        return (self.saleList + self.singleList + self.recommendList).isEmpty
    }
    
    func loadWinWillInfo() {
        if self.stationCode.isEmpty {
            QToast(message: "站点信息异常")
            return
        }
        QNetworking.request(VirtualStoreApi.storeInfo(params: ["stationCode": self.stationCode]).mapi) {
            response in
            if response.code == .success {
                if let info = response.transform(type: StoreInfoModel.self) {
                    self.storeInfo.accept(info)
                } else {
                    QToast(message: "问闻书店信息解析失败")
                }
            } else {
                QToast(message: response.message ?? "获取问闻书店信息失败")
            }
        }
    }
    
    func loadLyout() {
        let parameters = ["stationCode": self.stationCode]
        QNetworking.request(VirtualStoreApi.storeDetailHomeLayout(params: parameters).mapi) {
            response in
            if response.code == .success {
                if let layout = response.transform(type: WinWillLayoutModel.self) {
                    self.layout.accept(layout)
                } else {
                    QToast(message: "问闻书店布局解析失败")
                }
            } else {
                QToast(message: response.message ?? "获取问闻书店布局失败")
            }
        }
    }
    
    func loadBannerList() {
        QNetworking.request(MallAPI.banner(parameters: ["page": "MIRROR_CONCEPT"]).mapi) { response in
            if response.code == .success {
                let responseList = response.transform(type: Banner.self, data: response.data as? [Any])
                self.banners.accept(responseList ?? [Banner]())
            } else {
                QToast(message: response.message ?? "获取Banner失败")
            }
        }
    }
    
    /// 店铺-活动Banner
    func loadStoreActivityBannerList() {
        let parameters: [String: Any] = ["stationCode": self.stationCode]
        QNetworking.request(MallAPI.findStoreBannerList(params: parameters).mapi) { response in
            if response.code == .success {
                let responseList = response.transform(type: Banner.self, data: response.data as? [Any])
                self.storeActivityBanners.accept(responseList ?? [Banner]())
            }
        }
    }
    
    func loadCategories() {
        QNetworking.request(
            VirtualStoreApi.storeAllCategoryList(params: ["stationCode": self.stationCode]).mapi
        ) { response in
            if response.code == .success {
                if let responseList = response.transform(type: Category.self, data: response.data as? [Any])
                {
                    self.categoryList.removeAll()
                    self.categoryList.append(contentsOf: responseList)
                } else {
                    QToast(message: "分类信息解析失败")
                }
            } else {
                QToast(message: response.message ?? "获取分类信息失败")
            }
        }
    }
    
    func loadFeatureInfo() {
        let dispatchGroup = DispatchGroup()
        self.loadFeatureGoodsList(by: .sale, in: dispatchGroup)
        self.loadFeatureGoodsList(by: .single, in: dispatchGroup)
        self.loadFeatureGoodsList(by: .recommend, in: dispatchGroup)
        dispatchGroup.notify(queue: DispatchQueue.main) {
            self.resultObject.onNext(.refresh(nil))
        }
    }
    
    func loadFeatureGoodsList(by type: WinWillFeatureType, in group: DispatchGroup) {
        group.enter()
        
        let parameters: [String: Any] = [
            "stationCode": self.stationCode, "refCode": type.rawValue, "pageNum": 1, "pageSize": 3,
            "orderDirection": SortDirection.ASC.rawValue, "orderField":[SortEntity.SOLD_OUT.rawValue,SortEntity.SALE_AMOUNT_30_D.rawValue],
        ]
        QNetworking.request(VirtualStoreApi.featureGoodsList(params: parameters).mapi) { response in
            if response.code == .success {
                let listResponse = response.transform(type: BaseListResponseModel.self)
                let responseArray =
                [GoodsResultModel].deserialize(from: listResponse?.list) as? [GoodsResultModel]
                ?? [GoodsResultModel]()
                switch type {
                case .sale:
                    self.saleList.removeAll()
                    self.saleList.append(contentsOf: responseArray)
                case .single:
                    self.singleList.removeAll()
                    self.singleList.append(contentsOf: responseArray)
                case .recommend:
                    self.recommendList.removeAll()
                    self.recommendList.append(contentsOf: responseArray)
                }
            } else {
                QToast(message: response.message ?? "获取\(type.description)失败")
            }
            group.leave()
        }
    }
}
