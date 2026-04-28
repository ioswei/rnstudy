//
//  AIChatCommonSerivceProvider.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/11/21.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

enum CommonError: Error {
    case responseError(String)
}

class AIChatCommonSerivceProvider: CommonSerivceProvider {
    
    static let share = AIChatCommonSerivceProvider()
    
    /// 选择门店
    /// - Parameter station: 当前门店
    /// - Parameter stations: 所有可选择
    /// - Parameter intelligentSelection: 是否选择智能推荐
    /// - Returns: 新值
    func selectStationSheet(_ station: Station, _ stations: [Station], _ intelligentRecom: Bool) async throws -> (Station, Bool) {
        try await withCheckedThrowingContinuation { continuation in
            DispatchQueue.main.async {
                ChatSelectStationSheet.show(station, stations, intelligentRecom) { data  in
                    continuation.resume(returning: (data.0, data.1))
                }
            }
        }
    }
    
    /// 展示举报弹窗
    /// - Parameter content: 内容
    func displayReportSheet(_ content: String, dismissHandler: (() -> Void)?) {
        let view = ChatReportView()
        view.dismissBlock = {
            dismissHandler?()
        }
        view.show()
    }

    /// 获取用户引导信息
    func getDynamicProblem(_ sourceType: ChatSourceType, _ spuCode: String) async throws -> [[DynamicProblemModel]] {
        let api = spuCode.isEmpty ? AIChatApi.dynamicProblem(params: ["source": sourceType.rawValue]) : AIChatApi.storeVisitProductAiDynamicProblem(params: ["spuCode": spuCode])
        return try await withCheckedThrowingContinuation { continuation in
            QNetworking.request(api.mapi) {
                response in
                if response.code == .success, let jsonDic = response.data as? [Any], let responseModel = SIConversionTool<[DynamicProblemModel]>().parseArray(jsonDic) {
                    continuation.resume(returning: responseModel)
                } else {
                    continuation.resume(throwing: CommonSerivceError.responseError(response.message ?? "未知错误"))
                }
            }
        }
    }
    
    /// 查询最近门店
    /// - Parameters:
    ///   - isDefault: 是否默认选择. 传true时，只会返回默认的1个站点
    ///   - glongitude: 经度 火星坐标系 (GCJ-02)
    ///   - glatitude: 纬度 火星坐标系 (GCJ-02)
    /// - Returns: 站点
    func fetchNearByStation(glongitude: Double, glatitude: Double) async throws -> [Station] {
        try await withCheckedThrowingContinuation { continuation in
            let parameters: [String: Any] = ["glongitude": glongitude, "glatitude": glatitude]
            QNetworking.request(AIChatApi.queryStationByLocation(params: parameters).mapi) {
                response in
                if response.code == .success {
                    if let list: [Station] = response.map() {
                        continuation.resume(returning: list)
                    } else {
                        continuation.resume(throwing: SearchError.noNearStations)
                    }
                } else {
                    continuation.resume(throwing: CommonError.responseError(response.message ?? "未知错误"))
                }
            }
        }
    }
    
//    /// 查找附近门店
//    /// - Parameter book: 搜索书名
//    /// - Parameter autor: 作者
//    /// - Parameter stationCode: 站点code
//    /// - Parameter glongitude: 经纬度
//    /// - Parameter glatitude: 经纬度
//    /// - Returns: 门店列表
//    func searchNearStations(searchKeys: [[String: String]]?, stationCode: String?, location: LocationManager, intentCity: String? = nil, intentProvince: String? = nil, subject: String?) async throws -> NearInvertoryModel {
//        return try await withCheckedThrowingContinuation { continuation in
//            var parameters: [String: Any] = [:]
//            if let search = searchKeys {
//                parameters.updateValue(search, forKey: "searchKeys")
//            }
//            if let city = intentCity, !city.isEmpty {
//                parameters.updateValue(city, forKey: "cityAddressName")
//            } else if !location.currentCity.isEmpty {
//                parameters.updateValue(location.currentCity, forKey: "cityAddressName")
//            }
//            
//            if let province = intentProvince, !province.isEmpty {
//                parameters.updateValue(province, forKey: "provinceAddressName")
//                if intentCity?.count ?? 0 < 1 {
//                    parameters.removeValue(forKey: "cityAddressName")
//                }
//            } else if !location.currentProvince.isEmpty && intentCity?.count ?? 0 < 1 {
//                parameters.updateValue(location.currentProvince, forKey: "provinceAddressName")
//            }
//            
//            if let code = stationCode {
//                parameters.updateValue(code, forKey: "stationCode")
//            }
//            parameters.updateValue(location.longitude, forKey: "glongitude")
//            parameters.updateValue(location.latitude, forKey: "glatitude")
//            
//            if let sub = subject {
//                parameters.updateValue(sub, forKey: "subject")
//            }
//            
//            QNetworking.request(AIChatApi.chatSearchByKey(params: parameters).mapi) { response in
//                if response.code == .success, let jsonDic = response.data as? [String: Any], let responseModel = SIConversionTool<NearInvertoryModel>().parseDic(jsonDic) {
//                    continuation.resume(returning: responseModel)
//                } else {
//                    continuation.resume(throwing: SearchError.responseError(response.message ?? "未知错误"))
//                }
//            }
//            
//            
//        }
//    }
    
    /// 打开门店找书
    /// - Parameters:
    ///   - stationCode: 站点code
    ///   - spuCode: spu
    func navigateToLocationInStore(stationCode: String, spuCode: String) {
        let model = MapPositionDTO()
        model.stationCode = stationCode
        model.spuCode = spuCode
        // 跳转到店内找书界面，并且展示书籍信息
        FindBookViewController.gotoFindBookViewControllerWithBookInfo(posionModel: model, hideBookDetailBtn: true)
    }
    
    /// 其他更多门店
    /// - Parameters:
    ///   - statios:
    ///   - spuType: spuType
    ///   - province: 省
    ///   - city: 市
    ///   - glatitude: 纬度
    ///   - glongitude: 经度
    ///   - statios: 站点信息
    func showOtherStore(spuCode: String, spuType: Int, province: String, city: String, glatitude: Double, glongitude: Double, statios: [ChatAppSreamPayloadInfoStatioModel], dismissBlock: (() -> Void)?) {
        let view = ChatSelectStoreSheet()
        view.spuCode = spuCode
        view.spuType = spuType
        view.provinceAddressName = province
        view.cityAddressName = city
        view.glatitude = glatitude
        view.glongitude = glongitude
        view.dismissBlock = {
            dismissBlock?()
        }
        view.showWithData(statios)
    }
    
    /// 弹出导航地图选择
    /// - Parameters:
    ///   - showName: 展示名称
    func navgationToStaion(showName: String, latitude: Double, longitude: Double, blatitude: Double, blongitude: Double, wlatitude: Double, wlongitude: Double) {
        let navigationModalView = NavigationModalView()
        let model = StoreInfoModel()
        model.showName = showName
        model.glatitude = latitude
        model.glongitude = longitude
        model.blatitude = blatitude
        model.blongitude = blongitude
        model.wlatitude = wlatitude
        model.wlongitude = wlongitude
        navigationModalView.show(with: model)
    }
}
