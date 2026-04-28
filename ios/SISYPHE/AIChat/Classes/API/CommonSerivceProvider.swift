//
//  CommonSerivceProvider.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/11/21.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

public enum CommonSerivceError: Error {
    case responseError(String)
}

protocol CommonSerivceProvider {

    /// 选择门店
    /// - Parameter station: 当前选中
    /// - Returns: 新值
    func selectStationSheet(_ station: Station, _ stations: [Station], _ intelligentRecom: Bool) async throws -> (Station, Bool)

    /// 显示举报弹窗
    func displayReportSheet(_ content: String, dismissHandler: (() -> Void)?)
    
    /// 获取动态问题
    /// - Returns: 回调
    func getDynamicProblem(_ sourceType: ChatSourceType, _ spuCode: String) async throws -> [[DynamicProblemModel]]
    
    /// 查询最近门店
    /// - Parameters:
    ///   - isDefault: 是否默认选择. 传true时，只会返回默认的1个站点
    ///   - glongitude: 经度 火星坐标系 (GCJ-02)
    ///   - glatitude: 纬度 火星坐标系 (GCJ-02)
    /// - Returns: 站点
    func fetchNearByStation(glongitude: Double, glatitude: Double) async throws -> [Station]
    
//    /// 查找附近门店
//    /// - Parameter stationCode: 站点code
//    /// - Parameter searchKeys: 搜索书名
//    /// - Parameter location: weizhi
//    /// - Returns: 门店列表
//    func searchNearStations(searchKeys: [[String: String]]?, stationCode: String?, location: LocationManager, intentCity: String?, intentProvince: String?, subject: String?) async throws -> NearInvertoryModel
    
    /// 打开门店找书
    /// - Parameters:
    ///   - stationCode: 站点code
    ///   - spuCode: spu
    func navigateToLocationInStore(stationCode: String, spuCode: String)
    
    /// 其他更多门店
    /// - Parameters:
    ///   - spuCode: spuCode
    ///   - spuType: spuType
    ///   - province: 省
    ///   - city: 市
    ///   - glatitude: 纬度
    ///   - glongitude: 经度
    ///   - statios: 站点信息
    func showOtherStore(spuCode: String, spuType: Int, province: String, city: String, glatitude: Double, glongitude: Double, statios: [ChatAppSreamPayloadInfoStatioModel], dismissBlock: (() -> Void)?)
    
    /// 弹出导航地图选择
    /// - Parameters:
    ///   - showName: 展示名称
    func navgationToStaion(showName: String, latitude: Double, longitude: Double, blatitude: Double, blongitude: Double, wlatitude: Double, wlongitude: Double)
}
