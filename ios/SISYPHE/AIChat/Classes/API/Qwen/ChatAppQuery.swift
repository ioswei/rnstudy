//
//  ChatAppQuery.swift
//  AIChat
//
//  Created by LuoHuanyu on 2024/11/5.
//

import Foundation

/// 调用百炼平台上的应用。格式和OpenAI差别较大。这里尽量做一个适配
//public struct ChatAppQuery: Equatable, Codable, Streamable {
//    
//    public enum ChatType: String, Codable {
//        case chat = "chat" ///聊天
//        case intent = "intent" ///意图识别
//        case question = "question" /// 问题
//        case summarize = "summarize" ///内容归纳和标题
//    }
//    
//    public struct Input: Codable, Equatable {
//        public let prompt: String
//        
//        public let sessionID: String?
//        
//        enum CodingKeys: String, CodingKey {
//            case prompt
//            case sessionID = "session_id"
//        }
//        
//        init(prompt: String, sessionID: String? = nil) {
//            self.prompt = prompt
//            self.sessionID = sessionID
//        }
//    }
//    
//    public let input: Input
//
//    public var stream: Bool
//    
//    public var type: ChatAppQuery.ChatType
//    
//    public struct Parameters: Codable, Equatable {
//        let incrementalOutput: Bool
//        
//        enum CodingKeys: String, CodingKey {
//            case incrementalOutput = "incremental_output"
//        }
//    }
//    
//    public let parameters: Parameters
//
//    init(input: Input, type: ChatType, stream: Bool = true, parameters: Parameters = Parameters(incrementalOutput: true)) {
//        self.input = input
//        self.type = type
//        self.stream = stream
//        self.parameters = parameters
//    }
//}

public struct ChatAppQuery: Equatable, Codable {
    
    public static func == (lhs: ChatAppQuery, rhs: ChatAppQuery) -> Bool {
        return lhs.conversation_id == rhs.conversation_id &&
        lhs.query == rhs.query &&
        lhs.inputs == rhs.inputs
    }
    
    public let conversation_id: String
        
    public let query: String
    
    public let inputs: ChatAppQueryInput
    
    @SIJSON public var appParams: Any?

    init(conversationid: String,
         cityAddressName: String,
         glatitude: Double?,
         glongitude: Double?,
         siteCode: String,
         siteName: String?,
         text: String,
         appParams: Any?) {
        self.conversation_id = conversationid
        self.inputs = ChatAppQueryInput(cityAddressName: cityAddressName,
                                        glatitude: glatitude,
                                        glongitude: glongitude,
                                        siteCode: siteCode,
                                        siteName: siteName,
                                        appParams: appParams)
        self.query = text
    }
    
}

public struct ChatAppQueryInput: Equatable, Codable {
    
    public static func == (lhs: ChatAppQueryInput, rhs: ChatAppQueryInput) -> Bool {
        return lhs.cityAddressName == rhs.cityAddressName &&
        lhs.glatitude == rhs.glatitude &&
        lhs.glongitude == rhs.glongitude &&
        lhs.siteCode == rhs.siteCode &&
        lhs.siteName == rhs.siteName
    }
    
    public let cityAddressName: String
    
    public var glatitude: Double?
    
    public var glongitude: Double?
    
    public let siteCode: String
    
    public let siteName: String?

    @SIJSON public var appParams: Any?

    init(cityAddressName: String, glatitude: Double?, glongitude: Double?, siteCode: String, siteName: String?, appParams: Any?) {
        self.cityAddressName = cityAddressName
        if let glat = glatitude, let glong = glongitude {
            self.glatitude = glat
            self.glongitude = glong
        }
        self.siteName = siteName
        self.siteCode = siteCode
        if let appParams = appParams {
            self.appParams = appParams
        }
    }
    
}
