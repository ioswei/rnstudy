//
//  MyActivityModal.swift
//  SISYPHE
//
//  Created by Link on 2021/9/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit


/// 活动状态
enum ActivityStartStatus: Int, HandyJSONEnum {
    case notStart = 1 // 活动未开始
    case start = 2 // 活动报名开始
    case end = 3 // 活动已结束
}

class MyActivityLocationModel: HandyJSON {
    /// 纬度
    var latitude: Double = 0
    /// 经度
    var longitude: Double = 0
    required init() {}
}

class MyActivityAddressLocationModel: HandyJSON {
    /// 高德地图经纬度信息
    var gaoDeAddress:MyActivityLocationModel = MyActivityLocationModel()
    /// 百度地图经纬度信息
    var baiDuAddress:MyActivityLocationModel = MyActivityLocationModel()
    /// 苹果地图经纬度信息
    var appleAddress:MyActivityLocationModel = MyActivityLocationModel()
    /// 距离
    var distance: Double = 0
    required init() {}
}

class MyActivityModel: HandyJSON, Equatable {
    static func == (lhs: MyActivityModel, rhs: MyActivityModel) -> Bool {
        return lhs.activityId == rhs.activityId
    }
    /// 头图
    var headImg = ""
//    /// 纬度（百度坐标系）
//    var latitude: Double = 0
//    /// 经度（百度坐标系）
//    var longitude: Double = 0
    /// 活动开始时间是周几
    var dayOfWeek = ""
    ///  站点名称
    var stationName = ""
    /// 活动地址经纬度信息
    var addressLocation: MyActivityAddressLocationModel = MyActivityAddressLocationModel()
    /// 活动结束时间(yyyy-MM-dd HH:mm:ss)
    var activityEndTime = ""
    /// 活动编号
    var activityId = ""
    /// 活动标题
    var activityName = ""
    /// 活动开始时间(yyyy-MM-dd HH:mm:ss)
    var activityStartTime = ""
    /// 活动具体地址
    var addressDetail = ""
    /// 海报图s
    var placardImg = ""
    /// 城市名称
    var areaCity = ""
    /// 当前活动状态
    var activityStatus: ActivityStatus = .end
    /// 当前活动上架状态
    var publishStatus: ActivityPublishStatus = .notRelease
    
    var isCollection = true
    var isApplied = true
    
    /// 活动举办时间段
    func getActivityTimeStirng() -> String {
        // 活动时间
        if let startTime = activityStartTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "yyyy.MM.dd HH:mm")
            , let endTime = activityEndTime.dateTimeIOS15_4?.si.stringIOS15_4(withFormat: "HH:mm") {
            return startTime + " - " + endTime
        }
        return ""
    }
    required init() {}
}
