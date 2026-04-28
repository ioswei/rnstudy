//
//  BookSerivceProvier.swift
//  AIChat
//
//  Created by LuoHuanyu on 2024/11/4.
//

import Foundation

public struct Book: Codable, Identifiable {
    public var id: String {
        spuCode
    }

    /// 推荐词
    public var recommendInfo: String = ""
    /// 书封展示导购类标签:独家,新品,人气
    public var guideTag: String = ""
    /// 滚动的决策引导文案（多个）
    public var rollingCopyList: [String] = []
    /// 排行榜
    public var rankInfo: String = ""
    /// 价格
    public var price: Double = 0.0
    public var priceFormat: String = ""
    /// spu编码
    public var spuCode: String = ""
    /// 类型
    public var spuType: Int = 0
    /// 营销类标签（多个）
    public var marketingTagList: [String] = []
    /// 标题
    public var title: String = ""
    /// 书封
    public var imgUrl: String = ""
    /// 是否预售
    public var presale = false
    /// 是否售罄 true:卖完了,false:可以加入购物车
    public var soldOut: Bool = false
    /// 图书：作者和出版社，文创：暂无
    public var goodsInfo: String = ""

    var author: String {
        goodsInfo.split(separator: "|").first.map { String($0).trimmingCharacters(in: .whitespacesAndNewlines) } ?? ""
    }

    var publisher: String {
        goodsInfo.split(separator: "|").last.map { String($0).trimmingCharacters(in: .whitespacesAndNewlines) } ?? ""
    }

    public init(recommendInfo: String, guideTag: String, rollingCopyList: [String], rankInfo: String, price: Double, priceFormat: String, spuCode: String, spuType: Int, marketingTagList: [String], title: String, imgUrl: String, presale: Bool = false, soldOut: Bool, goodsInfo: String) {
        self.recommendInfo = recommendInfo
        self.guideTag = guideTag
        self.rollingCopyList = rollingCopyList
        self.rankInfo = rankInfo
        self.price = price
        self.priceFormat = priceFormat
        self.spuCode = spuCode
        self.spuType = spuType
        self.marketingTagList = marketingTagList
        self.title = title
        self.imgUrl = imgUrl
        self.presale = presale
        self.soldOut = soldOut
        self.goodsInfo = goodsInfo
    }
    
    var recommedBooks: [Book] = []
    
    var stations: [Station] = []
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let recommendInfo = try? container.decode(String.self, forKey: CodingKeys.recommendInfo) {
            self.recommendInfo = recommendInfo
        }
        if let guideTag = try? container.decode(String.self, forKey: CodingKeys.guideTag) {
            self.guideTag = guideTag
        }
        if let rollingCopyList = try? container.decode([String].self, forKey: CodingKeys.rollingCopyList) {
            self.rollingCopyList = rollingCopyList
        }
        if let rankInfo = try? container.decode(String.self, forKey: CodingKeys.rankInfo) {
            self.rankInfo = rankInfo
        }
        if let price = try? container.decode(Double.self, forKey: CodingKeys.price) {
            self.price = price
        }
        if let priceFormat = try? container.decode(String.self, forKey: CodingKeys.priceFormat) {
            self.priceFormat = priceFormat
        }
        if let spuCode = try? container.decode(String.self, forKey: CodingKeys.spuCode) {
            self.spuCode = spuCode
        }
        if let spuType = try? container.decode(Int.self, forKey: CodingKeys.spuType) {
            self.spuType = spuType
        }
        if let marketingTagList = try? container.decode([String].self, forKey: CodingKeys.marketingTagList) {
            self.marketingTagList = marketingTagList
        }
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let imgUrl = try? container.decode(String.self, forKey: CodingKeys.imgUrl) {
            self.imgUrl = imgUrl
        }
        if let presale = try? container.decode(Bool.self, forKey: CodingKeys.presale) {
            self.presale = presale
        }
        if let soldOut = try? container.decode(Bool.self, forKey: CodingKeys.soldOut) {
            self.soldOut = soldOut
        }
        if let goodsInfo = try? container.decode(String.self, forKey: CodingKeys.goodsInfo) {
            self.goodsInfo = goodsInfo
        }
        if let recommedBooks = try? container.decode([Book].self, forKey: CodingKeys.recommedBooks) {
            self.recommedBooks = recommedBooks
        }
        if let stations = try? container.decode([Station].self, forKey: CodingKeys.stations) {
            self.stations = stations
        }
    }
}

public struct Station: Codable, Identifiable {
    public var addressDetail = ""
    public var blatitude = 0.0
    public var blongitude = 0.0
    public var distance = 0.0 //   直线距离 单位公里
    public var glatitude = 0.0
    public var glongitude = 0.0
    /// 显示名字
    public var showName = ""
    public var stock: Bool = false
    public var wlatitude = 0.0
    public var wlongitude = 0.0
    /// 站点编码
    public var stationCode = ""
    /// 是否线上商城
    public var isOnlineStation: Bool = false
    
    public var id: String {
        stationCode
    }
    
    public var distanceKM: String {
        var km = ""
        if distance < 1.0 {
            km = String(format: "%.1fm", distance * 1000)
        } else {
            km = String(format: "%.1f", distance) + "km"
        }
       return km
    }
    
    public var distanceDesc: String {
        if distance == 0.0 {
            return addressDetail
        }
       return "距您 \(distanceKM) · \(addressDetail)"
    }
    
    init() {}
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let addressDetail = try? container.decode(String.self, forKey: CodingKeys.addressDetail) {
            self.addressDetail = addressDetail
        }
        if let blatitude = try? container.decode(Double.self, forKey: CodingKeys.blatitude) {
            self.blatitude = blatitude
        }
        if let blongitude = try? container.decode(Double.self, forKey: CodingKeys.blongitude) {
            self.blongitude = blongitude
        }
        if let distance = try? container.decode(Double.self, forKey: CodingKeys.distance) {
            self.distance = distance
        }
        if let glatitude = try? container.decode(Double.self, forKey: CodingKeys.glatitude) {
            self.glatitude = glatitude
        }
        if let glongitude = try? container.decode(Double.self, forKey: CodingKeys.glongitude) {
            self.glongitude = glongitude
        }
        if let showName = try? container.decode(String.self, forKey: CodingKeys.showName) {
            self.showName = showName
        }
        if let stock = try? container.decode(Bool.self, forKey: CodingKeys.stock) {
            self.stock = stock
        }
        if let wlatitude = try? container.decode(Double.self, forKey: CodingKeys.wlatitude) {
            self.wlatitude = wlatitude
        }
        if let wlongitude = try? container.decode(Double.self, forKey: CodingKeys.wlongitude) {
            self.wlongitude = wlongitude
        }
        if let stationCode = try? container.decode(String.self, forKey: CodingKeys.stationCode) {
            self.stationCode = stationCode
        }
        if let isOnlineStation = try? container.decode(Bool.self, forKey: CodingKeys.isOnlineStation) {
            self.isOnlineStation = isOnlineStation
        }
    }
    
}

public struct DefaultQuestionModel: Codable, Equatable {
    public var icon = ""
    public var text = ""
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let icon = try? container.decode(String.self, forKey: CodingKeys.icon) {
            self.icon = icon
        }
        if let text = try? container.decode(String.self, forKey: CodingKeys.text) {
            self.text = text
        }
    }
}

public struct UserGuideModel: Codable, Equatable {
    public var welcomeGreeting = ""
    public var defaultQuestion:[DefaultQuestionModel] = []
}

public struct DynamicProblemModel: Codable {
    /// 问答大类
    public var group = ""
    /// 问题
    public var problem = ""
    /// 问题类型
    public var problemType = ""
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let group = try? container.decode(String.self, forKey: CodingKeys.group) {
            self.group = group
        }
        if let problem = try? container.decode(String.self, forKey: CodingKeys.problem) {
            self.problem = problem
        }
        if let problemType = try? container.decode(String.self, forKey: CodingKeys.problemType) {
            self.problemType = problemType
        }
    }
    
    init(group: String, problem: String, problemType: String) {
        self.group = group
        self.problem = problem
        self.problemType = problemType
    }
}

/// 历史消息列表
public struct HistoryListModel: Codable, Equatable, Identifiable {
    public static func == (lhs: HistoryListModel, rhs: HistoryListModel) -> Bool {
        return lhs.conversationId == rhs.conversationId &&
        lhs.identification == rhs.identification
    }
    
    init() {}
    
    public var id: UUID = UUID()
    /// 会话 ID
    public var conversationId = ""
    /// 调用方身份编码
    public var createTime = ""
    /// 调用方身份编码
    public var identification = ""
    /// 聊天标题
    public var title = ""
    ///  任务id 每轮聊天的id
    public var taskId = ""
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let conversationId = try? container.decode(String.self, forKey: CodingKeys.conversationId) {
            self.conversationId = conversationId
        }
        if let identification = try? container.decode(String.self, forKey: CodingKeys.identification) {
            self.identification = identification
        }
        if let createTime = try? container.decode(String.self, forKey: CodingKeys.createTime) {
            self.createTime = createTime
        }
        if let title = try? container.decode(String.self, forKey: CodingKeys.title) {
            self.title = title
        }
        if let taskId = try? container.decode(String.self, forKey: CodingKeys.taskId) {
            self.taskId = taskId
        }
    }
}

/// 历史消息详情
public struct HistoryModel: Codable, Equatable {
    public static func == (lhs: HistoryModel, rhs: HistoryModel) -> Bool {
        return lhs.identification == rhs.identification
    }
    /// 会话 ID
    public var conversationId = ""
    /// 调用方身份编码
    public var identification = ""
    /// 消息类型 AI,USER
    public var messageType = ""
    ///  任务id 每轮聊天的id
    public var taskId = ""
    
    public var orderNo = ""
    
    public var messageContentList: [HistoryInfoModel] = []
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let conversationId = try? container.decode(String.self, forKey: CodingKeys.conversationId) {
            self.conversationId = conversationId
        }
        if let identification = try? container.decode(String.self, forKey: CodingKeys.identification) {
            self.identification = identification
        }
        if let messageContentList = try? container.decode([HistoryInfoModel].self, forKey: CodingKeys.messageContentList) {
            self.messageContentList = messageContentList
        }
        if let messageType = try? container.decode(String.self, forKey: CodingKeys.messageType) {
            self.messageType = messageType
        }
        if let taskId = try? container.decode(String.self, forKey: CodingKeys.taskId) {
            self.taskId = taskId
        }
        if let orderNo = try? container.decode(String.self, forKey: CodingKeys.orderNo) {
            self.orderNo =  orderNo
        }
    }
}

/// 历史消息详情
public struct HistoryInfoModel: Codable, Equatable {
     /// 消息类型 AI,USER
    public var messageType = ""
    public var endTime = ""
    public var startTime = ""
    public var messageContent = ""
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let endTime = try? container.decode(String.self, forKey: CodingKeys.endTime) {
            self.endTime = endTime
        }
        if let startTime = try? container.decode(String.self, forKey: CodingKeys.startTime) {
            self.startTime = startTime
        }
        if let messageContent = try? container.decode(String.self, forKey: CodingKeys.messageContent) {
            self.messageContent = messageContent
        }
        if let messageType = try? container.decode(String.self, forKey: CodingKeys.messageType) {
            self.messageType = messageType
        }
    }
}

public protocol BookSerivceProvider {
    func searchSingleBook(_ keyword: String) async throws -> Book
    /// 搜索多本书
    /// - Parameter books: 书名组
    /// - Returns: 书本结果数组
    func searchManyBooks(_ books: [String]) async throws -> [Book]
    
    func navigateToBookDetail(_ sourceType: ChatSourceType,
                              _ book: Book,
                              _ subject: ChatAppCardType?,
                              _ index: Int,
                              _ taskId: String?,
                              _ conversationId: String? )
    
}
