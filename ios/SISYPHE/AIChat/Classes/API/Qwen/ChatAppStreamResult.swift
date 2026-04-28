//
//  ChatAppStreamResult.swift
//  AIChat
//
//  Created by LuoHuanyu on 2024/11/5.
//

import Foundation


public struct ChatAppStreamResult: Codable {
    
    public enum EventType: String, Codable {
        /// 思考
        case agent_thought_message = "agent_thought_message"
        /// 消息
        case message = "message"
        /// 本地功能（APP功能）
        case struct_message = "struct_message"
        /// 消息停止
        case message_end = "message_end"
        case error = "error"
    }
    
    public enum StructType: String, Codable {
        ///功能
        case APP_FUNCTION = "APP_FUNCTION"
        ///卡片
        case CARD = "CARD"
    }
    
    public var event: EventType?
    
    public var conversationId: String?
    public var taskId: String?
    public var messageId: String?
    public var createdAt: String?
    public var thought: String?
    
    public var payload: ChatAppSreamPayloadModel?

    public var answer: String?
    
    public var id: String?
    
    public var type: StructType?
    public var showTime: String?
    
    public var status: String?
    public var code: String?
    public var message: String?
    
    @SIJSON public var data: Any?
    
    public var appFunction: UserIntent.AppFunction?
    
    public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let event = try? container.decode(EventType.self, forKey: CodingKeys.event) {
            self.event = event
        }
        if let taskId = try? container.decode(String.self, forKey: CodingKeys.taskId) {
            self.taskId = taskId
        }
        
        if let conversationId = try? container.decode(String.self, forKey: CodingKeys.conversationId) {
            self.conversationId = conversationId
        }
        
        if let messageId = try? container.decode(String.self, forKey: CodingKeys.messageId) {
            self.messageId = messageId
        }
        
        if let createdAt = try? container.decode(String.self, forKey: CodingKeys.createdAt) {
            self.createdAt = createdAt
        }
        
        if let thought = try? container.decode(String.self, forKey: CodingKeys.thought) {
            self.thought = thought
        }
        
        if let answer = try? container.decode(String.self, forKey: CodingKeys.answer) {
            self.answer = answer
        }
        
        if let id = try? container.decode(String.self, forKey: CodingKeys.id) {
            self.id = id
        }
        
        if let type = try? container.decode(StructType.self, forKey: CodingKeys.type) {
            self.type = type
        }
        
        if let showTime = try? container.decode(String.self, forKey: CodingKeys.showTime) {
            self.showTime = showTime
        }
        
        if let status = try? container.decode(String.self, forKey: CodingKeys.status) {
            self.status = status
        }
        
        if let code = try? container.decode(String.self, forKey: CodingKeys.code) {
            self.code = code
        }
        
        if let message = try? container.decode(String.self, forKey: CodingKeys.message) {
            self.message = message
        }
        
        if let payload = try? container.decode(ChatAppSreamPayloadModel.self, forKey: CodingKeys.payload) {
            self.payload = payload
            if let name = payload.name, event == .struct_message && type == .APP_FUNCTION {
                appFunction = UserIntent.AppFunction(rawValue: name)
            }
        }
        if let data = try? container.decode(SIJSON.self, forKey: CodingKeys.data) {
            self.data = data.wrappedValue
        }
    }
    
    init() {
        
    }
    
    enum CodingKeys: String, CodingKey {
        case event
        case conversationId = "conversation_id"
        case taskId = "task_id"
        case messageId = "message_id"
        case createdAt = "created_at"
        case thought
        case payload
        case answer
        case id
        case type
        case showTime = "show_time"
        case status
        case code
        case message
        case data
    }
    
}

//case searchBook = "搜索图书"
//case searchAuthor = "搜索作者"
//case bookRecommendation = "图书推荐"
//case appFunction = "App功能"
//case searchStore = "门店找书"
//case storeInventory = "门店库存"
//case customerService = "售后相关"
//case other = "其他"

public enum ChatAppCardType: String, Codable {
    /// 当前站点
    case currentStation = "50001"
    /// 
    case otherStation = "50002"
    case online = "50003"
    case saleOut = "50004"
    case bookRecommendation = "50005"
    case recommendCurrent = "5000550001"
    case recommendOther = "5000550002"
    case recommendOnline = "5000550003"
    case recommendSaleOut = "5000550004"
}

public class ChatAppSreamPayloadModel: Codable {
    
    public var name: String?
    public var desc: String?
    
    public var cardID: ChatAppCardType?
    public var info: ChatAppSreamPayloadInfoModel?
    
    public var lastThought: Bool?
    
    init() {
        
    }
    
    required public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let name = try? container.decode(String.self, forKey: CodingKeys.name) {
            self.name = name
        }
        
        if let desc = try? container.decode(String.self, forKey: CodingKeys.desc) {
            self.desc = desc
        }
        
        if let cardID = try? container.decode(ChatAppCardType.self, forKey: CodingKeys.cardID) {
            self.cardID = cardID
        }
        
        if let info = try? container.decode(ChatAppSreamPayloadInfoModel.self, forKey: CodingKeys.info) {
            self.info = info
        }
         
        if let lastThought = try? container.decode(Bool.self, forKey: CodingKeys.lastThought) {
            self.lastThought = lastThought
        }
        
    }
    
}

public class ChatAppSreamPayloadInfoModel: Codable {
    
    public var currentStation: ChatAppSreamPayloadInfoStatioModel?
    public var goodsInfo: Book?
    public var otherStation: [ChatAppSreamPayloadInfoStatioModel]?
    
    
    public var message: String?
    public var cardList: [ChatAppSreamPayloadModel]?
    
    required public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let currentStation = try? container.decode(ChatAppSreamPayloadInfoStatioModel.self, forKey: CodingKeys.currentStation) {
            self.currentStation = currentStation
        }
        
        if let goodsInfo = try? container.decode(Book.self, forKey: CodingKeys.goodsInfo) {
            self.goodsInfo = goodsInfo
        }
        
        if let otherStation = try? container.decode([ChatAppSreamPayloadInfoStatioModel].self, forKey: CodingKeys.otherStation) {
            self.otherStation = otherStation
        }
        
        if let message = try? container.decode(String.self, forKey: CodingKeys.message) {
            self.message = message
        }
        
        if let cardList = try? container.decode([ChatAppSreamPayloadModel].self, forKey: CodingKeys.cardList) {
            self.cardList = cardList
        }
         
    }
    
}

public class ChatAppSreamPayloadInfoStatioModel: Codable, Identifiable {
    public var goodsStationLocation: NearInvertoryProductStationInfoLocation?
    public var stationInfo: Station?
    
    public var id: UUID  = UUID()
    
    required public init(from decoder: any Decoder) throws {
        let container = try decoder.container(keyedBy: CodingKeys.self)
        if let goodsStationLocation = try? container.decode(NearInvertoryProductStationInfoLocation.self, forKey: CodingKeys.goodsStationLocation) {
            self.goodsStationLocation = goodsStationLocation
        }
        
        if let stationInfo = try? container.decode(Station.self, forKey: CodingKeys.stationInfo) {
            self.stationInfo = stationInfo
        }
         
    }
    
}

