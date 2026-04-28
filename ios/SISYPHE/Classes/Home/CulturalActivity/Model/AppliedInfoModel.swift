//
//  AppliedInfoModal.swift
//  SISYPHE
//
//  Created by Link on 2021/9/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSONEnum
import protocol HandyJSON.HandyJSON
import UIKit

/// 座位类型枚举
enum SeatType: String, HandyJSONEnum {
    case normal = "NORMAL" // 没有座位
    case seat = "SEAT" // 有座位
}

/// 核销状态枚举
enum VerifyStatus: String, HandyJSONEnum {
    case notVerify = "UN_VERIFY" // 未核销
    case canceled = "CANCELED" // 已经取消
    case verify = "OVER" // 已经核销
    case outdate = "OUTDATE" // 活动结束
    
    //==============本地加的2种状态 对应 ActivityPublishStatus
    //    case cancelRelease = "CANCEL_RELEASE" // 已经取消
    //    case delete = "DELETED" // 已删除
    case unrelese = "UNRELEASE" // 活动下架
    case delete = "DELETE" // 活动删除
}

class AppliedInfoModel: HandyJSON {
    /// 活动结束时间(yyyy-MM-dd HH:mm:ss)
    var activityEndTime = ""
    /// 活动标题
    var activityName = ""
    /// 活动开始时间(yyyy-MM-dd HH:mm:ss)
    var activityStartTime = ""
    /// 活动状态,可用值:NOT_START,IN_PROGRESS,OVER
    var activityStatus: ActivityStatus = .start
    /// 活动具体地址
    var addressDetail = ""
    /// 二维码串
    var code = ""
    /// 座位类型,可用值:NORMAL,SEAT
    var seatType: SeatType = .normal
    /// 核销状态,可用值:UN_VERIFY,CANCELED,OVER
    var verifyStatus: VerifyStatus = .notVerify
    /// 上架状态,可用值:NOT_RELEASE,RELEASED,CANCEL_RELEASE,DELETED
    var publishStatus: ActivityPublishStatus = .release
    /// 入场须知
    var entryInstructions = ""
    /// 是否可以取消报名  enableCancelApply=true 可以取消,按钮显示 enableCancelApply=false 不能取消,按钮隐藏
    var enableCancelApply = false
    
    required init() {}
}
