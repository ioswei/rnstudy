//
//  ChatAppService.swift
//  AIChat
//
//  Created by LuoHuanyu on 2024/11/5.
//

import SwiftUI

/// 调用阿里云百炼平台的应用API，和OpenAI接口差别比较大。对调用方法和响应解析方法做了一定的适配。
class ChatAppService: @unchecked Sendable {
    static let shared = ChatAppService()

    var currentStation: Station?
    
    /// 是否为智能推荐的坐标
    var intelligentRecom: Bool = true

    var locationManager: LocationManager?
    
    var appParams: [String: Any]?
    
    func reset() {
        conversationid = ""
//        sessionIDForClassification = nil
    }

    /// 仅供测试使用，生产环境下不要讲任何key或者或token放在前端代码中（注释也不行）。
    let openAI = OpenAI(
        configuration: OpenAI.Configuration(token: "", host: QHostConfig.getAiEnviment, path: "/chat/stream")
    )

//    let openAI = OpenAI(
//        configuration: OpenAI.Configuration(token: "", host: "chat.dev.sisyphe.tech", path: "/chat/stream")
//    )
    
//    let openAI = OpenAI(
//        configuration: OpenAI.Configuration(
//            token: "sk-ff7e474b1d48413ab4aa60fb73866418",
//            organizationIdentifier: "llm-w5nd7fpdcjmle4w2",
//            host: "dashscope.aliyuncs.com",
//            path: "/api/v1/apps/265cf3ceb0af41c9b16af0ae42be9662/completion"
//        )
//    )

    private(set) var conversationid: String? {
        didSet {
//            logger.log("[AI Chat] - conversation sessionID:\(self.sessionID ?? "nil")")
        }
    }

    func chat(_ text: String) -> AsyncThrowingStream<ChatAppStreamResult, Error> {
        /// qwen的应用不用保存会话信息，只要带上返回的session id，可以自动记录一定长度的会话信息。
//        let query = ChatAppQuery(input: .init(prompt: text, sessionID: sessionID), type: .chat)
        
        let query = ChatAppQuery(conversationid: conversationid ?? "",
                                 cityAddressName: locationManager?.currentCity ?? "",
                                 glatitude: locationManager?.latitude,
                                 glongitude: locationManager?.longitude,
                                 siteCode: currentStation?.id ?? "",
                                 siteName: currentStation?.showName,
                                 text: text,
                                 appParams: appParams)
//        showName
        return AsyncThrowingStream<ChatAppStreamResult, Error> { continuation in
            Task(priority: .userInitiated) { [weak self] in
                guard let self else { return }
                do {
                    for try await line in openAI.chatsAppStream(query: query) {
                        continuation.yield(line)
                        conversationid = line.conversationId
                    }
                    continuation.finish()
                } catch {
                    continuation.finish(throwing: error)
                }
            }
        }
    }

//    let classification = OpenAI(
//        configuration: OpenAI.Configuration(
//            token: "sk-ff7e474b1d48413ab4aa60fb73866418",
//            organizationIdentifier: "llm-w5nd7fpdcjmle4w2",
//            host: "dashscope.aliyuncs.com",
//            path: "/api/v1/apps/48f7cc29fc244b6f8f9741c78eb9d592/completion",
//            sseEnable: false
//        )
//    )

//    let classification = OpenAI(
//        configuration: OpenAI.Configuration(token: "", host: QHostConfig.getAiEnviment, path: "/ai/call", sseEnable: false)
//    )
//    
//    private(set) var sessionIDForClassification: String? {
//        didSet {
//            logger.log("[AI Chat] - intent sessionID:\(self.sessionIDForClassification ?? "nil")")
//        }
//    }
    
//    func classifyUserIntent(_ text: String) async throws -> UserIntent {
//        let query = ChatAppQuery(input: .init(prompt: text, sessionID: sessionIDForClassification), type: .intent, stream: false, parameters: .init(incrementalOutput: false))
//
//        let result = try await classification.chatsApp(query: query)
//        ///Decode to UserIntent
//        if let data = result.output.text.data(using: .utf8) {
//            let userIntent = try JSONDecoder().decode(UserIntent.self, from: data)
//            sessionIDForClassification = result.output.sessionID
//            return userIntent
//        } else {
//            throw OpenAIError.emptyData
//        }
//    }
    
    /// 获取历史记录
    func historyPage(_ input: ChatHistoryPageInput) async throws -> [HistoryListModel] {
        do {
            let result = try await createdPath("/history/page").postData(query: input)
            if let responseList = SIConversionTool<SIResponseList<HistoryListModel>>().parseDic(result.data.value as? [String: Any]), let data = responseList.list {
                return data
            }
            throw OpenAIError.emptyData
        } catch {
            throw OpenAIError.emptyData
        }
    }
    
    /// 删除历史记录
    func historyDelete(_ input: ChatHistoryDeleteInput) async throws -> ChatAppStreamResult {
        do {
            let result = try await createdPath("/history/delete").postData(query: input)
            return result
        } catch {
            throw OpenAIError.emptyData
        }
    }
    
    /// 历史记录详情
    func historyInfo(_ input: ChatHistoryInfoInput) async throws -> [HistoryModel] {
        do {
            let result = try await createdPath("/history/detail").postData(query: input)
            if let data = result.data.value as? [Any], let responseModel = SIConversionTool<HistoryModel>().parseArray(data) {
                return responseModel
            }
            throw OpenAIError.emptyData
        } catch {
            throw OpenAIError.emptyData
        }
    }
    
    /// 创建OpenAI
    /// - Parameter path: 需要拼接的地址
    /// - Returns: 返回
    private func createdPath(_ path: String) -> OpenAI {
        let openAI = OpenAI(
            configuration: OpenAI.Configuration(token: "", host: QHostConfig.getAiEnviment, path: path)
        )
        return openAI
    }
//    func classifyQuestion(_ text: String) async throws -> [String] {
//        let query = ChatAppQuery(input: .init(prompt: text), type: .question, stream: false, parameters: .init(incrementalOutput: false))
//
//        let result = try await classification.chatsApp(query: query)
//        ///Decode to UserIntent
//        if let data = result.output.text.data(using: .utf8) {
//            let model = try JSONDecoder().decode(SuggestionsModel.self, from: data)
//            return model.suggestions
//        } else {
//            throw OpenAIError.emptyData
//        }
//    }
//    
//    let summary = OpenAI(
//        configuration: OpenAI.Configuration(token: "", host: QHostConfig.getAiEnviment, path: "/ai/call", sseEnable: false)
//    )
    
//    func summarize(_ conversation: Conversation) async throws -> Conversation.Summary {
//        let text = conversation.messages.prefix(4).reduce(into: "") { partialResult, message in
//            switch message.sender {
//            case .assistant:
//                partialResult += "[Assistant]: \(message.content)\n"
//            case .user:
//                partialResult += "[User]: \(message.content)\n"
//            }
//        }
//        let query = ChatAppQuery(input: .init(prompt: text), type: .summarize, stream: false, parameters: .init(incrementalOutput: false))
//
//        let result = try await summary.chatsApp(query: query)
//        ///Decode to UserIntent
//        if let data = result.output.text.data(using: .utf8) {
//            let model = try JSONDecoder().decode(Conversation.Summary.self, from: data)
//            return model
//        } else {
//            throw OpenAIError.emptyData
//        }
//    }
}
