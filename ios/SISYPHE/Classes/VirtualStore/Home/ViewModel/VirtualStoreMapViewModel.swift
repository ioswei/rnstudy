//
//  VirtualStoreMapViewModel.swift.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/12/19.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import Foundation

class VirtualStoreMapViewModel: QViewModel {
    
    /// 当前门店列表的城市
    var sotoreCity = BehaviorRelay<String>(value: "")
    /// 当前门店列表的省份
    let sotoreProvince = BehaviorRelay<String>(value: "")
    
    // 获取首页门店信息列表
    let getStoreListRelay = BehaviorRelay<MapStoreList>(value: MapStoreList())
    func queryStoreList(cityAddressName: String, provinceAddressName: String, isCurrentCity: Bool, glatitude: Double = 0.0, glongitude: Double = 0.0) {
        
        var parameters: [String: Any] = ["cityAddressName": cityAddressName, "provinceAddressName": provinceAddressName,
                                         "isCurrentCity": isCurrentCity, "resultType": "CITY"]
        sotoreCity.accept(cityAddressName)
        sotoreProvince.accept(provinceAddressName)
        if glatitude != 0.0 {
            parameters.updateValue(glatitude, forKey: "glatitude")
        }
        if glongitude != 0.0 {
            parameters.updateValue(glongitude, forKey: "glongitude")
        }
        
        QNetworking.request(MapApi.getStoreList(params: parameters).mapi) { response in
            if response.code == .success {
                if let list = response.transform(type: MapStoreList.self) {
                    if let jsonString = list.toJSONString() {
                        QData.cache.set(string: jsonString, forKey: QKeys.storeList.rawValue)
                    }
                    self.getStoreListRelay.accept(list)
                    self.handlyMapPoint(storeList: list)
                }
            } else {
                QToast(message: response.message ?? "获取首页门店信息列表失败")
            }
        }
    }
    
    // 获取首页地图门店数量信息
    let getMapStoreCountRelay = BehaviorRelay<[MapStoreModel]>(value: [MapStoreModel]())
    func queryMapStoreCount() {
        
        QNetworking.request(MapApi.getMapStoreCount.mapi) { response in
            if response.code == .success {
                if let list = response.transform(type: MapStoreModel.self, data: response.data as? [Any]) {
                    self.getMapStoreCountRelay.accept(list)
                }
            } else {
                self.resultObject.onNext(.failed)
                QToast(message: response.message ?? "获取首页地图门店数量信息失败")
            }
        }
    }
    
    
    // 获取最近浏览列表
    let getRecentBrowseRelay = BehaviorRelay<[StoreInfoModel]>(value: [StoreInfoModel]())
    func queryRecentBrowseList(glatitude: Double, glongitude: Double) {
        let parameters: [String: Any] = ["glatitude": glatitude, "glongitude": glongitude]
        
        QNetworking.request(MapApi.getRecentBrowseList(params: parameters).mapi) { response in
            if response.code == .success {
                if let list = response.transform(type: StoreInfoModel.self, data: response.data as? [Any]) {
                    self.getRecentBrowseRelay.accept(list)
                    return
                }
            }
            self.getRecentBrowseRelay.accept([])
            QToast(message: response.message ?? "获取最近浏览列表失败")
        }
    }
    
    // 记录用户浏览镜像店最后一次记录
    let recordLastBrowseLogRelay = BehaviorRelay<Bool>(value: false)
    
    func recordLastBrowseLog(stationCode: String) {
        let parameters: [String: Any] = ["stationCode": stationCode]
        QNetworking.request(MapApi.saveLastBrowseRecord(params: parameters).mapi) { response in
            if response.code == .success {
                self.recordLastBrowseLogRelay.accept(true)
            } else {
                QToast(message: response.message ?? "记录用户浏览镜像店最后一次记录失败")
            }
        }
    }
    
    /// 附近无门店时，“换一换”显示其他门店
    let noStoreThenRecommendOtherStoreRelay = BehaviorRelay<RecommendOtherStoreList>(value: RecommendOtherStoreList())
    func noStoreThenRecommendOtherStoreList(page: Int, glatitude: Double, glongitude: Double) {
        let parameters: [String: Any] = ["pageNum": page, "pageSize": 10, "glatitude": glatitude, "glongitude": glongitude]
        if glatitude == 0 && glongitude == 0{
            return
        }
        QNetworking.request(MapApi.noStoreThenRecommendOtherStore(params: parameters).mapi) { response in
            if response.code == .success {
                if let list = response.transform(type: RecommendOtherStoreList.self) {
                    self.noStoreThenRecommendOtherStoreRelay.accept(list)
                }
            } else {
                QToast(message: response.message ?? "附近无门店时，“换一换”显示其他门店列表失败")
            }
        }
    }
    
    // 获取地图移动时的店铺信息
    let getMovingMapStoreListRelay = BehaviorRelay<MapStoreList>(value: MapStoreList())
    var mapStoreList: MapStoreList = MapStoreList()
    func queryMovingMapStoreList(cityAddressName: String, provinceAddressName: String, isCurrentCity: Bool, glatitude: Double = 0.0, glongitude: Double = 0.0) {
        
        var parameters: [String: Any] = ["cityAddressName": cityAddressName, "provinceAddressName": provinceAddressName,
                                         "isCurrentCity": isCurrentCity, "resultType": "CITY"]
        if glatitude != 0.0 {
            parameters.updateValue(glatitude, forKey: "glatitude")
        }
        if glongitude != 0.0 {
            parameters.updateValue(glongitude, forKey: "glongitude")
        }
        QNetworking.request(MapApi.getStoreList(params: parameters).mapi) { response in
            if response.code == .success {
                if let list = response.transform(type: MapStoreList.self) {
                    self.handlyMapPoint(storeList: list)
                }
            } else {
                QToast(message: response.message ?? "获取首页门店信息列表失败")
            }
        }
    }
    
    /// 处理获取到的门店相关数据
    /// - Parameter storeList: 门店数据
    func handlyMapPoint(storeList: MapStoreList) {
        
        mapStoreList = storeList
        self.getMovingMapStoreListRelay.accept(storeList)
        
    }
    
    ///  逛店-本地活动
    let storeActivityInfoList = BehaviorRelay<[StoreActivityInfo]>(value: [StoreActivityInfo]())
    func findStoreActivityList(cityAddressName: String, provinceAddressName: String) {
        QNetworking.request(MapApi.findStoreActivity(param: ["cityAddressName": cityAddressName, "provinceAddressName": provinceAddressName]).mapi) { response in
            if response.code == .success {
                if let list = response.transform(type: StoreActivityInfo.self, data: response.data?["storeActivityInfoList"] as? [Any]) {
                    self.storeActivityInfoList.accept(list)
                    return
                }
            } else {
                if response.code != .cancle {
                    self.storeActivityInfoList.accept([])
                    QToast(message: response.message ?? "获取本地活动失败！")
                }
            }
            
        }
    }
    
    /// 记录当前城市 本地活动列表 - 对比 得出是否有新活动
    func cacheLocalStoreActivityList(currentCity: String) -> Bool {
        if currentCity == sotoreCity.value {
            //获取当前本地上次后动ids
            let oldIds = QData.cache.string(forKey: QKeys.currentCityLocalActivityList.rawValue)
            let ids = storeActivityInfoList.value.map({ $0.id.string }).joined(separator: ",")
            QData.cache.set(string: ids, forKey: QKeys.currentCityLocalActivityList.rawValue)
            if oldIds.isEmpty {
                return true
            } else {
                if oldIds == ids {
                    return false
                } else {
                    if ids.count > oldIds.count {
                        return true
                    } else {
                        //依次比较
                        let acts = storeActivityInfoList.value.filter({ return !oldIds.contains($0.id.string) })
                        return !acts.isEmpty
                    }
                }
            }
        }
        return false
    }
    
    /// 逛店-本地活动 活动详情
    let storeActivityInfo = BehaviorRelay<StoreActivityDetailInfo>(value: StoreActivityDetailInfo())
    func findStoreActivityDetail(id: String, located: Bool = false, glatitude: Double = 0.0, glongitude: Double = 0.0) {
        var parameters: [String: Any] = ["id": id, "located": located]
        if glatitude != 0.0 {
            parameters.updateValue(true, forKey: "located")
            parameters.updateValue(glatitude, forKey: "glatitude")
        }
        if glongitude != 0.0 {
            parameters.updateValue(true, forKey: "located")
            parameters.updateValue(glongitude, forKey: "glongitude")
        }
        
        QNetworking.request(MapApi.findStoreActivityDetail(param: parameters).mapi) { response in
            if response.code == .success {
                if let info = response.transform(type: StoreActivityDetailInfo.self) {
                    self.storeActivityInfo.accept(info)
                }
            } else {
                QToast(message: response.message ?? "获取本地活动详情失败！")
            }
        }
    }
    
    
    
}
