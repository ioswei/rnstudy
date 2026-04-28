//
//  NearInvertoryModel.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/11/22.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Foundation

/// 有库存的站点类型,可用值:CURRENT_STATION,NON_CURRENT_STATION,ONLINE_STATION
enum NearInvertoryStockType: String, Codable {
    case CURRENT_STATION = "CURRENT_STATION"
    case NON_CURRENT_STATION = "NON_CURRENT_STATION"
    case ONLINE_STATION = "ONLINE_STATION"
}

public struct NearInvertoryModel: Codable {
    /// 搜索结果列表
    var searchResult: [NearInvertoryStationInfo]?
    /// 推荐结果列表
    var recommendResult: [NearInvertoryStationInfo]?
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let searchResult = try? container.decode([NearInvertoryStationInfo].self, forKey: CodingKeys.searchResult) {
            self.searchResult = searchResult
        }
        if let recommendResult = try? container.decode([NearInvertoryStationInfo].self, forKey: CodingKeys.recommendResult) {
            self.recommendResult = recommendResult
        }
    }
}

public struct NearInvertoryStationInfo: Codable {
    var productStationStockInfo: NearInvertoryStationStockInfo?
    var productInfo: Book?
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let productStationStockInfo = try? container.decode(NearInvertoryStationStockInfo.self, forKey: CodingKeys.productStationStockInfo) {
            self.productStationStockInfo = productStationStockInfo
        }
        if let productInfo = try? container.decode(Book.self, forKey: CodingKeys.productInfo) {
            self.productInfo = productInfo
        }
    }
}

public struct NearInvertoryStationStockInfo: Codable {
    var inStockStationQuantity: Int = 0
    var stationInfoList: [NearInvertoryProductStationInfo]?
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let inStockStationQuantity = try? container.decode(Int.self, forKey: CodingKeys.inStockStationQuantity) {
            self.inStockStationQuantity = inStockStationQuantity
        }
        if let stationInfoList = try? container.decode([NearInvertoryProductStationInfo].self, forKey: CodingKeys.stationInfoList) {
            self.stationInfoList = stationInfoList
        }
    }
}

public struct NearInvertoryProductStationInfo: Codable, Identifiable {
    var stationInfo: Station = Station()
    var stockType: NearInvertoryStockType = .CURRENT_STATION
    var productStationLocation: NearInvertoryProductStationInfoLocation?
    
    public var id: String {
        stationInfo.stationCode
    }
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let stationInfo = try? container.decode(Station.self, forKey: CodingKeys.stationInfo) {
            self.stationInfo = stationInfo
        }
        if let stockType = try? container.decode(NearInvertoryStockType.self, forKey: CodingKeys.stockType) {
            self.stockType = stockType
        }
        if let productStationLocation = try? container.decode(NearInvertoryProductStationInfoLocation.self, forKey: CodingKeys.productStationLocation) {
            self.productStationLocation = productStationLocation
        }
    }
}

public struct NearInvertoryProductStationInfoLocation: Codable {
    var currentZoneDetail: String?
    var zoneName: String?
    var displayProps: [String]?
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let currentZoneDetail = try? container.decode(String.self, forKey: CodingKeys.currentZoneDetail) {
            self.currentZoneDetail = currentZoneDetail
        }
        if let zoneName = try? container.decode(String.self, forKey: CodingKeys.zoneName) {
            self.zoneName = zoneName
        }
        if let displayProps = try? container.decode([String].self, forKey: CodingKeys.displayProps) {
            self.displayProps = displayProps
        }
    }
}
