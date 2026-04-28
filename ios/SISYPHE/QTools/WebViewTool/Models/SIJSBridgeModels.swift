//
//  SIJSBridgeModels.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/6/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// JSBridge相关模型

import Foundation

// 基础
public class SIJSBridgeBaseModel: Codable {
    public var version: String?

    public required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let version = try? container.decode(String.self, forKey: .version) {
            self.version = version
        }
    }

    init() {}
}

// MARK: - 页面跳转

public class SIJSBridgePageModel: SIJSBridgeBaseModel {
    public var url: String?
    @SIJSON public var params: Any?
    public var modal: Bool?

    // 解码初始化方法
    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let url = try? container.decode(String.self, forKey: .url) {
            self.url = url
        }

        if let params = try? container.decode(SIJSON.self, forKey: .params) {
            self.params = params.wrappedValue
        }

        if let modal = try? container.decode(Bool.self, forKey: .modal) {
            self.modal = modal
        }
    }

    enum CodingKeys: String, CodingKey {
        case url
        case params
        case modal
    }
}

// MARK: - 打开地图选择面板

public class SIJSBridgeMapNavModel: SIJSBridgeBaseModel {
    public var showName: String?
    public var latitude: Double?
    public var longitude: Double?
    public var blatitude: Double?
    public var blongitude: Double?

    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let showName = try? container.decode(String.self, forKey: .showName) {
            self.showName = showName
        }

        if let latitude = try? container.decode(Double.self, forKey: .latitude) {
            self.latitude = latitude
        }

        if let longitude = try? container.decode(Double.self, forKey: .longitude) {
            self.longitude = longitude
        }

        if let blatitude = try? container.decode(Double.self, forKey: .blatitude) {
            self.blatitude = blatitude
        }

        if let blongitude = try? container.decode(Double.self, forKey: .blongitude) {
            self.blongitude = blongitude
        }
    }

    enum CodingKeys: String, CodingKey {
        case showName
        case latitude
        case longitude
        case blatitude
        case blongitude
    }
}

// MARK: - 显示状态栏 导航栏 - 控制web约束

public class SIJSBridgeShowNavModel: SIJSBridgeBaseModel {
    public enum SIJBSNavModelEnum: String, Decodable {
        case top
        case status
        case nav
        case custom
    }

    public var topCase: SIJBSNavModelEnum = .status
    public var value: CGFloat = 0.0
    public var show: Bool = false
    public var title: String = ""
    
    init(topCase: SIJBSNavModelEnum = .status, value: CGFloat = 0.0, show: Bool = false, title: String = "") {
        self.topCase = topCase
        self.value = value
        self.show = show
        self.title = title
        super.init()
    }

    override init() {
        super.init()
    }

    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let topCase = try? container.decode(SIJBSNavModelEnum.self, forKey: .topCase) {
            self.topCase = topCase
        }

        if let value = try? container.decode(CGFloat.self, forKey: .value) {
            self.value = value
        }

        if let show = try? container.decode(Bool.self, forKey: .show) {
            self.show = show
        }

        if let title = try? container.decode(String.self, forKey: .title) {
            self.title = title
        }
    }

    enum CodingKeys: String, CodingKey {
        case topCase
        case value
        case show
        case title
    }
}

// MARK: - h5 信息签名

public class SIJSBridgeAppSignModel: SIJSBridgeBaseModel {
    /// 请求参数 queryParams或者requestBody
    var params = ""
    /// 请求方法：REQUEST_BODY, URL_QUERY
    var bodyType = ""

    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let params = try? container.decode(String.self, forKey: .params) {
            self.params = params
        }

        if let bodyType = try? container.decode(String.self, forKey: .bodyType) {
            self.bodyType = bodyType
        }
    }

    enum CodingKeys: String, CodingKey {
        case params
        case bodyType
    }
}

// MARK: - 日历事件

public class SIJSBridgePhoneCalendarModel: SIJSBridgeBaseModel {
    public enum SIJBSPhoneCalendarEnum: String, Decodable {
        case add
        case cancel
    }

    /// 事件类型
    var type: SIJBSPhoneCalendarEnum = .add
    /// 活动
    var id = ""
    /// 日历事件标题
    var title = ""
    /// 开始时间的 unix 时间戳
    var startTime = 0
    /// 是否全天事件，默认 false
    var allDay = false
    /// 事件说明
    var description = ""
    /// 结束时间的 unix 时间戳，默认与开始时间相同
    var endTime = 0
    /// 是否提醒，默认 true
    var alarm = true
    /// 提醒提前量，单位秒，默认 0 表示开始时提醒
    var alarmOffset = 0

    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let type = try? container.decode(SIJBSPhoneCalendarEnum.self, forKey: .type) {
            self.type = type
        }

        if let id = try? container.decode(String.self, forKey: .id) {
            self.id = id
        }

        if let title = try? container.decode(String.self, forKey: .title) {
            self.title = title
        }

        if let startTime = try? container.decode(Int.self, forKey: .startTime) {
            self.startTime = startTime
        }

        if let allDay = try? container.decode(Bool.self, forKey: .allDay) {
            self.allDay = allDay
        }

        if let description = try? container.decode(String.self, forKey: .description) {
            self.description = description
        }

        if let endTime = try? container.decode(Int.self, forKey: .endTime) {
            self.endTime = endTime
        }

        if let alarm = try? container.decode(Bool.self, forKey: .alarm) {
            self.alarm = alarm
        }

        if let alarmOffset = try? container.decode(Int.self, forKey: .alarmOffset) {
            self.alarmOffset = alarmOffset
        }
    }

    enum CodingKeys: String, CodingKey {
        case type
        case id
        case title
        case startTime
        case allDay
        case description
        case endTime
        case alarm
        case alarmOffset
    }
}

// MARK: - h5 吐司

public class SIJSBridgeToastModel: SIJSBridgeBaseModel {
    /// 弹出消息
    var message = ""
    /// 吐司类型
    var type = ""
    /// 吐司时间 ms
    var ms: Int = 0

    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let message = try? container.decode(String.self, forKey: .message) {
            self.message = message
        }

        if let type = try? container.decode(String.self, forKey: .type) {
            self.type = type
        }

        if let ms = try? container.decode(Int.self, forKey: .ms) {
            self.ms = ms
        }
    }

    enum CodingKeys: String, CodingKey {
        case message
        case type
        case ms
    }
}

// MARK: - 加入购物车

public class SIJSBridgeAddCartModel: SIJSBridgeBaseModel {
    var spuCode = ""
    var channel = ""
    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let channel = try? container.decode(String.self, forKey: .channel) {
            self.channel = channel
        }

        if let spuCode = try? container.decode(String.self, forKey: .spuCode) {
            self.spuCode = spuCode
        }
    }

    enum CodingKeys: String, CodingKey {
        case spuCode
        case channel
    }
}

// MARK: - 立即购买

public class SIJSBridgeBuyNowModel: SIJSBridgeBaseModel {
    var spuCode = ""
    var sourcePage = ""
    var bigDataParams: SIJSBridgeBuyNowInfoModel?
    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let sourcePage = try? container.decode(String.self, forKey: .sourcePage) {
            self.sourcePage = sourcePage
        }

        if let spuCode = try? container.decode(String.self, forKey: .spuCode) {
            self.spuCode = spuCode
        }
        if let bigDataParams = try? container.decode(SIJSBridgeBuyNowInfoModel.self, forKey: .bigDataParams) {
            self.bigDataParams = bigDataParams
        }
    }

    enum CodingKeys: String, CodingKey {
        case spuCode
        case sourcePage
        case bigDataParams
    }
}

public class SIJSBridgeBuyNowInfoModel: Codable {
    var id = ""
    public required init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let id = try? container.decode(String.self, forKey: .id) {
            self.id = id
        }
    }
}

// MARK: - 想要

public class SIJSBridgeOnSaleCalendarWantedModel: SIJSBridgeBaseModel {
    var id: Int = 0
    var wantedNum: Int = 0
    var wanted: Bool = false

    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let id = try? container.decode(Int.self, forKey: .id) {
            self.id = id
        }

        if let wantedNum = try? container.decode(Int.self, forKey: .wantedNum) {
            self.wantedNum = wantedNum
        }
        if let wanted = try? container.decode(Bool.self, forKey: .wanted) {
            self.wanted = wanted
        }
    }

    enum CodingKeys: String, CodingKey {
        case id
        case wantedNum
        case wanted
    }
}

// MARK: -  选择门店

public class SIJSBridgeOpenSelectStoreModel: SIJSBridgeBaseModel {
    var preSaleId: String = ""
    var preSaleSkuCode: String = ""
    var located: Bool = false

    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let preSaleId = try? container.decode(String.self, forKey: .preSaleId) {
            self.preSaleId = preSaleId
        }

        if let preSaleSkuCode = try? container.decode(String.self, forKey: .preSaleSkuCode) {
            self.preSaleSkuCode = preSaleSkuCode
        }
        if let located = try? container.decode(Bool.self, forKey: .located) {
            self.located = located
        }
    }

    enum CodingKeys: String, CodingKey {
        case preSaleId
        case preSaleSkuCode
        case located
    }
}

// MARK: -  选择城市

public class SIJSBridgeOpenSelectCityModel: SIJSBridgeBaseModel {
    var preSaleId: String = ""
    var preSaleSkuCode: String = ""

    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let preSaleId = try? container.decode(String.self, forKey: .preSaleId) {
            self.preSaleId = preSaleId
        }

        if let preSaleSkuCode = try? container.decode(String.self, forKey: .preSaleSkuCode) {
            self.preSaleSkuCode = preSaleSkuCode
        }
    }

    enum CodingKeys: String, CodingKey {
        case preSaleId
        case preSaleSkuCode
    }
}

// MARK: 打开相册/相机 上传图片

public class SIJSBridgeUploadPictureModel: SIJSBridgeBaseModel {
    var maxCount: Int = 0
    public required init(from decoder: any Decoder) throws {
        try super.init(from: decoder)
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let maxCount = try? container.decode(Int.self, forKey: .maxCount) {
            self.maxCount = maxCount
        }
    }

    enum CodingKeys: String, CodingKey {
        case maxCount
    }
}
