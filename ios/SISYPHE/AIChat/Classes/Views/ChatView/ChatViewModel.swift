//
//  ChatViewModel.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/22.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI

@MainActor
public class ChatViewModel: ObservableObject {
    enum ChatState {
        case idle
        case loading
        case responding
        case failed
        
        var isResponding: Bool {
            self == .loading || self == .responding
        }
        
        var isIdle: Bool {
            self == .idle
        }
        
        var isFailed: Bool {
            self == .failed
        }
    }
    
    static let shared = ChatViewModel()
    
    public init() {}
    
//    var conversation: Conversation = .init()
    
    @Published var dynamicProblemArray: [[DynamicProblemModel]]?
    
    @Published var messages: [Message] = []
    
    @Published var state: ChatState = .idle
    
    @Published var text: String = ""
    
    @Published var response: String = ""
    
    /// 是否需要刷新
    @Published var isRefreshNeeded: Bool = true
    
    /// 是否可以滚动到底部
    @Published var shouldScrollToBottom = false
    
    @Published var shouldScrollToBottomOnContentSizeChanged = false

    /// 是否显示动态问题
    @Published var showDynamicProblem: Bool = true
    
    /// 是否已经显示定位提示
    @Published var hasShowLocationTips: Bool = false
    
    /// 获取动态问题（用于底部动态问题显示）
    func getDynamicProblem(_ sourceType: ChatSourceType, _ spuCode: String) {
        Task {
            print("get Dynamic Problem")
            do {
                let dynamicProblemArray = try await commonService.getDynamicProblem(sourceType, spuCode)
                withAnimation {
                    self.dynamicProblemArray = dynamicProblemArray
                }
            } catch {
                print(error)
            }
        }
    }
    
    private func notLoggedIn() {
        if messages.last?.intent?.functions?.first == .logOn {
            NotificationCenter.default.post(name: .promptToLogInAgain, object: nil)
            return
        }
        withAnimation(.easeInOut(duration: 0.2)) {
            showDynamicProblem = false
        }
        let message = Message(sender: .assistant, content: "", time: Date())
        message.intent = .init(subject: .appFunction, thought: "未登录", functions: [.logOn])
        message.animationEnd = true
        message.answerCompleted = true
        var line = ChatAppStreamResult()
        line.event = .struct_message
        line.type = .APP_FUNCTION
        
        let payload = ChatAppSreamPayloadModel()
        payload.name = "LOGIN"
        payload.desc = "登录"
        
        line.payload = payload
        line.appFunction = .logOn
        message.line = line
        messages.append(message)
        withAnimation {
            state = .idle
            response = ""
        }
    }
    
//    func sendShortcuts(shortcuts: UserIntent.AppFunction) {
//        if !userService.isSignIn() {
//            notLoggedIn()
//            return12
//        }
//
//        let intent = UserIntent(subject: .appFunction, thought: "快捷方式", functions: [shortcuts])
//        let userMessage = Message(sender: .user, content: shortcuts.rawValue, time: Date())
//        userMessage.intent = intent
//        let message = Message(sender: .assistant, content: shortcuts.rawValue, time: Date())
//        message.intent = intent
//        withAnimation {
//            messages += [userMessage, message]
//            state = .idle
//            response = ""
//        }
//        saveConversation()
//    }
    
    func send(text: String, newMessage: Bool = true) {
        if !userService.isSignIn() {
            notLoggedIn()
            return
        }
        guard !text.isEmpty else { return }
        stopResponding()
        if isCanceling {
            pendingMessage = text
            return
        }
        sysErrorRemove()
        withAnimation {
            state = .loading
            internalSend(text, newMessage: newMessage)
        }
    }
    
    func resend() {
        guard !messages.isEmpty else { return }
        if let last = messages.last {
            if last.sender == .user {
                send(text: last.content, newMessage: false)
            } else {
                messages.removeLast()
                if let text = messages.last?.content {
                    send(text: text, newMessage: false)
                }
            }
        }
    }
    
    func sysErrorRemove() {
        guard !messages.isEmpty else { return }
        if let lastAss = messages.last, lastAss.sender == .assistant, state == .failed {
            if let message = lastAss.contents.first, message == "已停止回答" {
                return
            }
            messages.removeLast()
        }
    }
    
    private(set)var pendingMessage: String?
    
    private func internalSend(_ text: String, newMessage: Bool = true) {
        DispatchQueue.main.async {
            withAnimation(.easeInOut(duration: 0.2)) {
                self.showDynamicProblem = false
            }
        }
        if newMessage {
            let message = Message.init(sender: .user, content: text, time: Date())
            message.animationEnd = true
            message.answerCompleted = true
            messages.append(.init(sender: .user, content: text, time: Date()))
        }
        messages.append(.init(sender: .assistant, content: "", time: Date()))
        shouldScrollToBottom = true
        Task {
            do {
                try await chatStream(text)
                withAnimation {
                    mediumFeedbackImpactor.impactOccurred()
                    state = .idle
                    response = ""
                    shouldScrollToBottom = false
                }
            } catch {
                print(error)
                if let error = error as? ChatStreamError {
                    switch error {
                    case .forceFailure:
                        state = .failed
                        response = ""
                    case .userCacncelled:
                        print("user cancelled")
                        isCanceling = false
                        if response.isEmpty { /// 消息流未返回，置为failed
                            if !messages.isEmpty {
                                messages[messages.endIndex - 1].contents = ["已停止回答"]
                            }
                            state = .failed
                        } else {
                            state = .idle
                            response = ""
                        }
                        if let pending = pendingMessage {
                            pendingMessage = nil
                            send(text: pending, newMessage: true)
                        }
                    }
                } else {
                    let nsError = error as NSError
                    if nsError.domain == NSURLErrorDomain && nsError.code == NSURLErrorCancelled {
                        print("request cancelled")
                        isCanceling = false
                        if response.isEmpty { /// 消息流未返回，置为failed
                            if !messages.isEmpty {
                                messages[messages.endIndex - 1].contents = ["已停止回答"]
                            }
                            state = .failed
                        } else {
                            state = .idle
                            response = ""
                        }
                        if let pending = pendingMessage {
                            pendingMessage = nil
                            send(text: pending, newMessage: true)
                        }
                    } else {
                        state = .failed
                        response = ""
                    }
                }
                shouldScrollToBottom = false
            }
//            saveConversation()
        }
    }
    
    func removeMessage(by id: UUID) {
        messages.removeFirst(where: { $0.id == id })
//        saveConversation()
    }
    
//    func saveConversation() {
//        conversation.messages = messages
//        conversation.updatedAt = Date()
//        if conversation.messages.count > 0 && conversation.summary.summary.isEmpty {
////            Task {
////                do {
////                    let summary = try await ChatAppService.shared.summarize(conversation)
//                    var summary: Conversation.Summary?
//                    
//                    let text = messages.prefix(4).reduce(into: "") { partialResult, messagerow in
//                        switch messagerow.sender {
//                        case .user:
//                            summary = Conversation.Summary.init(title: messagerow.content, summary: messagerow.content)
//                        case .assistant:
//                            break
//                        }
//                    }
//                    conversation.summary = summary ?? Conversation.Summary(title: "新建对话", summary: "新建对话")
////                } catch {
////                    print(error)
////                }
//                ConversationManager.shared.updateConversation(conversation, insertOnFailure: true)
////            }
//        } else {
//            ConversationManager.shared.updateConversation(conversation, insertOnFailure: true)
//        }
//        if messages.isEmpty {
//            withAnimation {
//                showDynamicProblem = true
//                isRefreshNeeded = true
//            }
//        }
//    }
    
    enum ChatStreamError: LocalizedError {
        case userCacncelled
        case forceFailure
    }
    
    func chatStream(_ text: String) async throws {
        if isCanceling {
            throw ChatStreamError.userCacncelled
        }
        var feedbackSent = false
        for try await line in ChatAppService.shared.chat(text) {
            if isCanceling {
                throw ChatStreamError.userCacncelled
            } else if state == .failed {
                throw ChatStreamError.forceFailure
            }
            guard let event = line.event else {
                if let message = line.message, line.code == "501" {
                    if !messages.isEmpty {
                        messages[messages.endIndex - 1].content = message
                    }
                }
                state = .failed
                throw ChatStreamError.forceFailure
            }
            withAnimation {
                if event == .agent_thought_message {
                    state = .loading
                    if !messages.isEmpty {
                        messages[messages.endIndex - 1].line = line
                    }
                } else if event == .message {
                    state = .responding
                    if !messages.isEmpty {
                        messages[messages.endIndex - 1].line = line
                        messages[messages.endIndex - 1].content += line.answer ?? ""
                    }
                    if !feedbackSent {
                        mediumFeedbackImpactor.impactOccurred()
                        feedbackSent = true
                    }
                    response += line.answer ?? ""
                } else if event == .struct_message {
                    state = .responding
                    if !messages.isEmpty {
                        messages[messages.endIndex - 1].line = line
                        messages[messages.endIndex - 1].content += line.answer ?? ""
                    }
                    if !feedbackSent {
                        mediumFeedbackImpactor.impactOccurred()
                        feedbackSent = true
                    }
                } else if event == .message_end {
                    state = .idle
                    shouldScrollToBottomOnContentSizeChanged = true
                } else {
                    state = .failed
                }
            }
        }
    }
    
    private var isCanceling = false
    
    func stopResponding() {
        switch state {
        case .loading:
            isCanceling = true
//            ChatAppService.shared.classification.cancelSession()
        case .responding:
            isCanceling = true
            ChatAppService.shared.openAI.cancelAllStreamingSessions()
        default:
            break
        }
    }
    
    enum LoadingState {
        case reloading
        case transitioning
        case loaded
        
        var isReloading: Bool {
            switch self {
            case .reloading, .transitioning: return true
            case .loaded: return false
            }
        }
    }
    
    @Published var loadingState = LoadingState.loaded
    
    /// 新建对话
    /// - Parameter conversation: 需要回显的历史对话
    func startNewConversation(_ conversation: HistoryListModel? = nil) {
        if loadingState.isReloading { return }
        guard let conversation else {
            withAnimation {
                self.showDynamicProblem = true
            }
            /// 不需要回显 处理动画
            DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
                self.reset()
                self.messages = []
                self.loadingState = .transitioning
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
                    withAnimation {
                        self.isRefreshNeeded = true
                        self.loadingState = .loaded
                    }
                }
            }
            return
        }
        if messages.filter({ $0.line?.conversationId != nil}).first?.line?.conversationId == conversation.conversationId {
            isRefreshNeeded = false
            return
        }
        /// 需要回显 处理数据
        loadingState = .reloading
        self.reset()
        self.showDynamicProblem = false
        Task {
            debugPrint("searched history detail")
            do {
                let dataArray = try await ChatAppService.shared.historyInfo(ChatHistoryInfoInput(conversationId: conversation.conversationId))
                var messageArray:[Message] = []
                dataArray.forEach { model in
                    let messageModel = Message(sender: model.messageType == "USER" ? .user : .assistant, content: "", time: Date())
                    model.messageContentList.forEach { jsonString in
                        // 将 JSON 字符串转换为 Data 类型
                        if let jsonData =  jsonString.messageContent.data(using: .utf8) {
                            // 使用 JSONDecoder 解码 JSON 数据
                            let decoder = JSONDecoder()
                            do {
                                // 解码为模型 ChatAppStreamResult
                                let resultModel = try decoder.decode(ChatAppStreamResult.self, from: jsonData)
                                messageModel.line = resultModel
                                messageModel.content += resultModel.answer ?? ""
                                messageModel.line?.conversationId = model.conversationId
                                messageModel.line?.taskId = model.taskId
                                debugPrint("answer: \(String(describing: resultModel.answer))")
                            } catch {
                                debugPrint("Error decoding JSON: \(error.localizedDescription)")
                            }
                        }
                    }
                    messageModel.animationEnd = true
                    messageModel.answerCompleted = true
                    messageArray.append(messageModel)
                }
                messages = messageArray
                self.loadingState = .transitioning
                debugPrint("searched history detail succ")
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
                    withAnimation {
                        self.loadingState = .loaded
                    }
                }
            } catch {
                debugPrint("searched history detail fail")
                self.loadingState = .transitioning
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
                    withAnimation {
                        self.loadingState = .loaded
                    }
                }
            }
        }
//        
//        DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
//            self.reset()
//            if let conversation {
//                self.conversation = conversation
//                self.messages = conversation.messages
//                ConversationManager.shared.updateConversation(conversation)
//            } else if self.conversation.isEmpty {
//                print("reuse current conversation")
//            } else {
//                let conversation = Conversation()
//                self.conversation = conversation
//                self.messages = conversation.messages
//            }
//            self.loadingState = .transitioning
//            DispatchQueue.main.asyncAfter(deadline: .now() + 0.25) {
//                withAnimation {
//                    self.isRefreshNeeded = true
//                    self.loadingState = .loaded
//                    self.showDynamicProblem = true
//                }
//            }
//        }
    }
    
    
    func reset() {
        messages = []
        state = .idle
        text = ""
        response = ""
        ChatAppService.shared.reset()
    }
    
    func getKeyboardAutoShow()-> Bool {
        let data = QData.cache.string(forKey: QKeys.aiKeyboardShow.rawValue)
        if data.isEmpty || data == "true" {
            return true
        } else {
            return false
        }
    }
    
    func updateKeyboardAutoShow(_ show: Bool) {
        QData.cache.set(string: show ? "true" : "false", forKey: QKeys.aiKeyboardShow.rawValue)
    }
    
    deinit {
        print("ChatViewModel deinit")
        ChatAppService.shared.reset()
    }
}
