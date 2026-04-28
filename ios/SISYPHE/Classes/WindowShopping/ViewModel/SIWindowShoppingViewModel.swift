//
//  SIWindowShoppingViewModel.swift
//  SISYPHE
//
//  Created by yh on 2025/4/10.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import class RxRelay.BehaviorRelay
import class RxSwift.Observable

import Foundation

class SIWindowShoppingViewModel: QViewModel {
    
    var homeRelay = BehaviorRelay<SIWindowShoppingModel?>(value: nil)
    
    /// 骨架屏
    var skeletonRelay = BehaviorRelay<QResp>(value: .none)
    
    /// 可选择门店
    var stationRelay = BehaviorRelay<[Station]>(value: [])
    
    /// 选择门店
    var selectStation: Station?
    
    var userInfoRelay = BehaviorRelay<AIChatUserInfoModel?>(value: nil)
    
    /// 用户是否已选择AI荐书标签
    var aiRecommendBookTagIsSelected: Bool = false
    
    func getAllData() {
        fetchStation().subscribe(onNext: { [weak self]
            resp in
            guard let self = self else { return }
            if resp.code == .success {
                self.fetchHome().subscribe(onNext: { [weak self]
                    resp in
                    guard let self = self else { return }
                    self.skeletonRelay.accept(resp.code)
                }).disposed(by: rx.disposeBag)
            } else {
                self.skeletonRelay.accept(resp.code)
            }
        }).disposed(by: rx.disposeBag)
    }
    
    /// 获取数据
    /// - Parameter isReset: 是否重置
    /// 数据
    @discardableResult
    func fetchHome() -> Observable<QModel> {
        let locationManager = SIWindowShoppingManager.instance.locationManager
//        let coordinate2D = locationManager.gps84_To_Gcj02(lat: locationManager.latitude,
//                                                          lon: locationManager.longitude)
//        let latitude = coordinate2D.latitude
//        let longitude = coordinate2D.longitude
        let latitude = locationManager.latitude
        let longitude = locationManager.longitude
        let api = SIWSApi.home(parameters: ["glatitude": latitude,
                                            "glongitude": longitude,
                                            "stationCode": self.selectStation?.stationCode ?? ""])
        return QNetworking.requestObserable(api.mapi) { response in
            self.skeletonRelay.accept(response.code)
            if response.code == .success {
                if let responseModel = SIConversionTool<SIWindowShoppingModel>().parseDic(response.data as? [String: Any]) {
                    self.homeRelay.accept(responseModel)
                }
            }
        }
    }
    
    /// 获取附近门店
    @discardableResult
    func fetchStation() -> Observable<QModel>  {
        let locationManager = SIWindowShoppingManager.instance.locationManager
//        let coordinate2D = locationManager.gps84_To_Gcj02(lat: locationManager.latitude,
//                                                          lon: locationManager.longitude)
//        let latitude = coordinate2D.latitude
//        let longitude = coordinate2D.longitude
        let latitude = locationManager.latitude
        let longitude = locationManager.longitude
        return QNetworking.requestObserable(SIWSApi.nearbyStationList(parameters: ["glatitude": latitude,
                                                                                   "glongitude": longitude]).mapi) { response in
            if let responseModel = SIConversionTool<Station>().parseArray(response.data as? [Any]) {
                self.selectStation = responseModel.first
                SIWindowShoppingManager.instance.station = self.selectStation
                self.stationRelay.accept(responseModel)
            } else {
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
    
    /// 查询用户数据
    /// - Returns: 回调
    func fetchUserInfo() {
        QNetworking.request(AIChatApi.getUserInfo.mapi) {
            response in
            if response.code == .success, let jsonDic = response.data as? [String: Any], let responseModel = SIConversionTool<AIChatUserInfoModel>().parseDic(jsonDic) {
                self.userInfoRelay.accept(responseModel)
            } else {
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
    
    /// 查询用户是否已选择AI荐书标签
    @discardableResult
    func fetchAiRecommendBookTagIsSelected() -> Observable<QModel>  {
        return QNetworking.requestObserable(SIWSApi.aiRecommendBookTagIsSelected.mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                self.aiRecommendBookTagIsSelected = response.data as? Bool ?? false
            } else {
                self.aiRecommendBookTagIsSelected = false
            }
        }
    }
    
}
