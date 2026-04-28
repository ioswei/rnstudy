//
//  StoreListViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/11/23.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.PublishSubject
import class SiSYPHEBase.BaseListResponseModel
import UIKit

enum PageType {
    //找书
    case findBook
    //自提
    case pickedUp
    case other
}

class StoreListViewModel: QViewModel {

    var pageType: PageType = .other
    
    var currentProvince = ""
    
    /// 当前选择门店 的距离
    var nowStoreDistance = PublishSubject<String>()
    
    /// 距离最近的门店
    var neayByStore = StoreInfoModel()
    
    var currentCity = "" {
        didSet {
            if (self.currentCity != oldValue && self.currentCity.count > 0) ||
                (self.currentCity == LocationManager.instance.currentCity && LocationManager.instance.status == .located) {
                self.loadStoreList()
            }
        }
    }

    var preSaleId = ""
    var preSaleSkuCode = ""
    var located:Bool = false
    var storeList = [StoreInfoModel]()

    var resultList = [StoreInfoModel]()
    
    /// 获取单个门店 和 当前位置的距离
    func getStoreDistance(stationCode: String) {
        var parameters = [String: Any]()
        parameters.updateValue(stationCode, forKey: "stationCode")
        let locationManager = LocationManager.instance
        if locationManager.status == .located {
            let coor = locationManager.gps84_To_Gcj02(lat: locationManager.latitude, lon: locationManager.longitude)
            parameters.updateValue(coor.latitude, forKey: "glatitude")
            parameters.updateValue(coor.longitude, forKey: "glongitude")
        } else {
            return
        }
        QNetworking.request(VirtualStoreApi.queryStoreDistance(params: parameters).mapi) { (model) in
            if model.code == .success {
                var distanceStr = ""
                let dis: Float = model.data?.floatValue ?? 0
                if dis < 1 {
                    distanceStr = String(format: "%.1fm", dis * 1000)
                } else {
                    distanceStr = String(format: "%.1fkm", dis)
                }
                self.nowStoreDistance.onNext(distanceStr)
            }
        }
    }
    
    func loadStoreList() {
        var parameters = [String: Any]()
        if self.currentCity.count > 0 {
            parameters.updateValue(self.currentCity, forKey: "cityAddressName")
        }

        let locationManager = LocationManager.instance
        if self.pageType == .other {
            if locationManager.status == .located {
                parameters.updateValue(locationManager.latitude, forKey: "wlatitude")
                parameters.updateValue(locationManager.longitude, forKey: "wlongitude")
            }
            QNetworking.request(VirtualStoreApi.queryStationListNew(params: parameters).mapi) {[weak self] (model) in
                guard let self = self else { return }
                self.dealGetDataComplete(model: model)
            }
        } else if self.pageType == .findBook {
            if locationManager.status == .located {
                let coor = locationManager.gps84_To_Gcj02(lat: locationManager.latitude, lon: locationManager.longitude)
                parameters.updateValue(coor.latitude, forKey: "glatitude")
                parameters.updateValue(coor.longitude, forKey: "glongitude")
            }
            parameters.updateValue(true, forKey: "glongitude")
            parameters.updateValue("CITY", forKey: "resultType")
            parameters.updateValue(self.currentProvince, forKey: "provinceAddressName")
            /// 1.10.0 更改需求所有门店都要显示距离
            parameters.updateValue(true, forKey: "isCurrentCity")
            QNetworking.request(VirtualStoreApi.queryHomeStationListNew(params: parameters).mapi) {[weak self] (model) in
                guard let self = self else { return }
                self.dealGetDataComplete(model: model)
            }
        } else {
            if locationManager.status == .located {
                let coor = locationManager.gps84_To_Gcj02(lat: locationManager.latitude, lon: locationManager.longitude)
                parameters.updateValue(coor.latitude, forKey: "glatitude")
                parameters.updateValue(coor.longitude, forKey: "glongitude")
            }
            parameters.updateValue(self.located, forKey: "located")
            parameters.updateValue(true, forKey: "filterStock")
            //预售活动Id
            parameters.updateValue(self.preSaleId, forKey: "preSaleId")
            //预售活动skuCode
            parameters.updateValue(self.preSaleSkuCode, forKey: "preSaleSkuCode")
            QNetworking.request(VirtualStoreApi.queryPickedUpStationList(params: parameters).mapi) {[weak self] (model) in
                guard let self = self else { return }
                self.dealGetDataComplete(model: model)
            }
        }
    }

    private func dealGetDataComplete(model: QModel) {
        if model.code == .success {
            var responseList:[StoreInfoModel]?
            if self.pageType == .findBook {
                responseList = model.transform(type: StoreInfoModel.self, data: model.data?["list"] as? [Any])
            } else {
                responseList = model.transform(type: StoreInfoModel.self, data: model.data as? [Any])
            }
            self.storeList.removeAll()
            self.storeList.append(contentsOf: responseList ?? [StoreInfoModel]())
            self.resultObject.onNext(.next(nil))
            if self.pageType == .findBook {
                self.refreshStatus.accept(.noMoreData)
            }
            self.refreshStatus.accept(.noMoreData)
        } else if model.code != .netLost {
            self.resultObject.onNext(.toast(model.message ?? "获取门店信息失败"))
        }
    }
    
    func searchStore(_ keywords: String, refresh: Bool = true, _ isFilter: Bool = false) {
        if keywords.count == 0 {
            return
        }
        if self.pageType == .pickedUp {
            self.resultList = self.storeList.filter {
                if $0.showName.contains(keywords) {
                    return true
                } else {
                    return false
                }
            }
            self.refreshObject.onNext(refresh)
            self.refreshStatus.accept(.noMoreData)
            return
        }
        let pageSize = 20
        var parameters: [String: Any] = ["showName": keywords, "pageSize": pageSize]
        if self.currentCity.count > 0 {
            parameters.updateValue(self.currentCity, forKey: "cityAddressName")
        }
        let locationManager = LocationManager.instance
        if isFilter == true {
            //门店找书（张兴成） 添加字段
            parameters.updateValue(true, forKey: "isFilter")
            if locationManager.status == .located {
                let coor = locationManager.gps84_To_Gcj02(lat: locationManager.latitude, lon: locationManager.longitude)
                parameters.updateValue(coor.latitude, forKey: "glatitude")
                parameters.updateValue(coor.longitude, forKey: "glongitude")
            }
        }else{
            if locationManager.status == .located {
                parameters.updateValue(locationManager.latitude, forKey: "wlatitude")
                parameters.updateValue(locationManager.longitude, forKey: "wlongitude")
            }
        }
        let currentPage = refresh ? 0 : (self.resultList.count - 1) / pageSize + 1
        parameters.updateValue(currentPage + 1, forKey: "pageNum")
        QNetworking.request(VirtualStoreApi.searchStoreList(params: parameters).mapi) { (response) in
            if response.code == .success {
                let listResponseModel = response.transform(type: BaseListResponseModel.self)
                let responseList = [StoreInfoModel].deserialize(from: listResponseModel?.list) as? [StoreInfoModel] ?? [StoreInfoModel]()
                if refresh {
                    self.resultList.removeAll()
                }
                self.resultList.append(contentsOf: responseList)
                self.refreshObject.onNext(refresh)
                self.refreshStatus.accept(responseList.count < pageSize ? .noMoreData : .endFooterRefresh)
            } else if response.code != .netLost {
                self.refreshStatus.accept(.noMoreData)
                self.resultObject.onNext(.toast(response.message ?? "搜索门店信息失败"))
            }
        }

    }
    
    ///获取当前最近门店
    func getNearByStore() {
        var parameters = [String: Any]()
        let locationManager = LocationManager.instance
        if locationManager.status == .located {
            let coor = locationManager.gps84_To_Gcj02(lat: locationManager.latitude, lon: locationManager.longitude)
            parameters.updateValue(coor.latitude, forKey: "glatitude")
            parameters.updateValue(coor.longitude, forKey: "glongitude")
        } else {
            self.resultObject.onNext(.toast("获取定位失败"))
            return
        }
        QNetworking.request(VirtualStoreApi.queryNearByStoreNew(params: parameters).mapi) { (model) in
            if model.code == .success {
                let responseList = model.transform(type: StoreInfoModel.self, data: model.data?["list"] as? [Any])
                self.storeList.removeAll()
                self.storeList.append(contentsOf: responseList ?? [StoreInfoModel]())
                self.neayByStore = self.storeList.first ?? StoreInfoModel()
                self.resultObject.onNext(.next(nil))
            } else if model.code != .netLost {
                self.resultObject.onNext(.toast(model.message ?? "获取门店信息失败"))
            }
        }
    }
    

}
