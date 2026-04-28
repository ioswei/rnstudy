//
//  StoreInfoModel.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/3/17.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit
///站点等级 1新店 2开业X年 3x年老店 ,
enum StoreLabelType: Int, HandyJSONEnum {
    case newStore = 1
    case yearStore = 2
    case moreStore = 3
}

enum MirrorType: String, HandyJSONEnum  {
    ///默认
    case none = "DEFAULT"
    ///问闻书店
    case winWill = "WINWILL"
    ///旅行定制店
    case travelCustom = "TRAVEL"
}

///定制类型主题，定制
enum StoreLogoType: String, HandyJSONEnum {
    ///红标
    case red = "RED"
    ///绿标
    case green = "GREEN"
    ///黑标
    case black = "BLACK"
    ///主题
    case topic = "TOPIC"
    ///定制
    case custom = "CUSTOM"
    ///快闪
    case fast = "FAST"
}

// 首页地图门店数量信息
class MapStoreModel: HandyJSON {
    
    required init() {}
    ///中心坐标点
    var basePoint = [Double]()
    ///省编码
    var provinceCode: String = ""
    ///省名称
    var provinceName: String = ""
    ///门店数量
    var storeCount: Int = 0
    ///活动图标
    var mapIconUrl: String?
}

enum StationInfoType: String, HandyJSONEnum {
    case MATCHING // 定位匹配门店（附近门店）
    case RECOMMEND // 推荐门店
}

class MapStoreList: HandyJSON {
    
    required init() {}
    
    /// 列表
    var list = [StoreInfoModel]()
    ///  门店属从 类型
    var stationInfoType: StationInfoType = .MATCHING
}

class RecommendOtherStoreList: HandyJSON {
    
    required init() {}
    
    /// 列表
    var records = [StoreInfoModel]()
    ///  门店属从 类型
    var hasNextPage = false
}

//门店
class StoreInfoModel: HandyJSON, Equatable {
    static func == (lhs: StoreInfoModel, rhs: StoreInfoModel) -> Bool {
        return (lhs.showName == rhs.showName)
    }
    
    required init() {}
    ///详细地址
    var addressDetail: String = ""
    ///所在区编码
    var areaAddress: String = ""
    ///所在区名称
    var areaAddressName: String = ""
    ///纬度 百度坐标系 (BD-09)
    var blatitude = 0.0
    ///经度 百度坐标系 (BD-09) ,
    var blongitude = 0.0
    ///所在市编码
    var cityAddress: String = ""
    /// 所在市名称
    var cityAddressName: String = ""
    /// 闭店时间
    var closeTime: String = ""
    ///站点等级 1新店 2开业X年 3x年老店 ,
    var stationLv: StoreLabelType = .newStore
    ///站点等级文案 ,"3年老店"
    var stationLvText: String = ""
    ///店铺类型  GREEN 绿标店,RED 红标店,BLACK 黑标店,TOPIC 主题店,CUSTOM 定制店,FAST 快闪店
    var stationType: StoreLogoType = .green
    ///店铺文案 ,"绿标店"
    var stationTypeText: String = ""
    
    /// 店铺类型对应颜色：(文字颜色, 边框颜色)
    var stationTypeColor: UIColor {
        switch self.stationType {
        case .custom:
            return UIColor(hex: 0xEA6900)!
        case .red:
            return UIColor(hex: 0xC50000)!
        case .green:
            return UIColor(hex: 0x046626)!
        case .black:
            return .black
        case .topic:
            return UIColor(hex: 0x0C83D5)!
        case .fast:
            return .x046626
        }
    }
    ///是否有地图
    var mapIsRelease: Bool = false
    ///直线距离 单位公里
    var distance:CGFloat = -1
    ///站点编码 ,
    var stationCode: String = ""
    ///纬度 火星坐标系 (GCJ-02)
    var glatitude = 0.0
    ///经度 火星坐标系 (GCJ-02)
    var glongitude = 0.0
    ///是否异常站点
    var errStation: Bool = false
    ///开业时间
    var openTime: String = ""
    ///所在省编码
    var provinceAddress: String = ""
    ///所在省名称
    var provinceAddressName: String = ""
    ///显示名字
    var showName: String = ""
    ///聚合个数
    var polymerizationCount: Int = 1
    ///电话
    var showPhone: String = ""
    ///纬度 火星坐标系 (GCJ-02)
    var wlatitude = 0.0
    ///经度 火星坐标系 (GCJ-02)
    var wlongitude = 0.0
    ///分享链接
    var shareUrl: String = ""
    ///APP镜像店类型 DEFAULT标准店 WINWILL问闻书店,可用值:DEFAULT,WINWILL
    var mirrorType: MirrorType = .none
    
    var businessStart = ""
    var businessEnd = ""
    
    /// 是否是空，创建未赋值 (首页判断是否有值)
    var isNull = true
    
    var displayDistance: String {
        if self.distance < 0 {
            return ""
        } else if self.distance < 1 {
            return String(format: "%.1fm", self.distance * 1000)
        } else {
            return String(format: "%.1fkm", self.distance)
        }
    }
    
    /// 当前门店的活动 - 初音未来 地图展示
    var shopActitive: StoreActivityInfo?
    
    /// 是否有活动- 用户列表展示标签
    var isActivity: Bool = false
    
}


extension StoreInfoModel {
    func getShareModel() -> ShareModel {
        let shareModel = ShareModel()
        shareModel.stationCode = self.stationCode
        shareModel.name = self.showName
        shareModel.title = self.showName
        shareModel.urlTitle = "西西弗 | " + self.showName
        shareModel.desc = "我在西西弗发现了一家好店，快来逛逛吧！"
        shareModel.shareType = 4
        shareModel.shareUrl = self.shareUrl+"&stationType=\(stationType.rawValue)&mirrorType=\(mirrorType.rawValue)"
        shareModel.storeName = self.showName
        shareModel.storeAddress = self.cityAddressName + self.areaAddressName + self.addressDetail
        if self.mirrorType == .travelCustom {
            shareModel.thumbImage = R.image.store_travel_share_sim()!.withRoundedCorners(radius: 10)?.compressed(quality: 0.2)
        } else {
            shareModel.thumbImage = R.image.store_share_logo()!.withRoundedCorners(radius: 10)?.compressed(quality: 0.2)
        }
        shareModel.mirrorType = self.mirrorType
        shareModel.stationType = self.stationType
        return shareModel
    }
}

/// 逛店-本地活动 门店列表
class StoreActivityInfo: HandyJSON {
    
    /// 活动介绍 string
    var activityIntroduce: String = ""
    
    /// 活动标题 string
    var activityTitle: String = ""
    
    /// 主键id integer(int64)
    var id: Int = 0
    
    /// 地图图标图片 string
    var mapIconUrl: String = ""
    
    /// 门店信息列表 array
    var stationInfos = [StationInfo]()
    
    required init() {}
}

/// 逛店-本地活动 活动详情
class StoreActivityDetailInfo: HandyJSON {
    
    /// 活动结束时间
    var activityEndTime: String = ""
    
    /// 活动介绍
    var activityIntroduce: String = ""
    
    /// 活动开始时间
    var activityStartTime: String = ""
    
    /// 活动标题
    var activityTitle: String = ""
    
    /// 门店信息列表 array
    var stationInfos = [StationInfo]()
    
    /// 活动介绍是否展开
    var inner_isUnfold = false
    
    required init() {}
}

/// 本地活动 - 门店信息
class StationInfo: StoreInfoModel {
    
    /// 归属城市编码 string
    var cityCode: String = ""
    
    /// 归属城市明文 string
    var cityName: String = ""
    
    /// 纬度 string
    var latitude: String = ""
    
    /// 经度 string
    var longitude: String = ""
    
    /// 站点名称 string
    var stationName: String = ""
    
    required init() {}
}
