//
//  MessageView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/1.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import SwiftUI

struct MessageView<AttachmentView: View>: View {
    @State var message: Message
    
    @Binding var state: ChatViewModel.ChatState
    
    @State var isFetchingBooksInfo = false
    
    @Environment(\.scrollToBottom) private var scrollToBottom
    
    @State private var contentSize: CGSize = .zero
    
    @State private var animationDidFinish: Bool?
    
    var attachment: (() -> AttachmentView)?
    
    init(message: Message, state: Binding<ChatViewModel.ChatState>) where AttachmentView == EmptyView {
        self.message = message
        self._state = state
    }
    
    init(message: Message, state: Binding<ChatViewModel.ChatState>, attachment: @escaping () -> AttachmentView) {
        self.message = message
        self._state = state
        self.attachment = attachment
    }
    
    private var loadingView: some View {
        LottieAILoadingView(message: $message,
                            state: $state,
                            animationDidFinish: {
            animationDidFinish = true
        })
        .padding(.leading, -.spacing_xxs)
        .id("MessageViewloadingView") // **固定 ID，确保不会被重建**
    }
    
    private var assistantContentView: some View {
        VStack(alignment: .leading, spacing: 0) {
            if let message = message.contents.first, message == "已停止回答" {
                Text(message)
                    .font(Font(UIFont.font_body_02_400()))
                    .frame(alignment: .leading)
            } else {
                switch self.state {
                case .loading:
                    loadingView
                case .failed:
                    HStack(spacing: SpacingMacro.spacing_xs) {
                        Text(message.content.isEmpty ? "系统异常" : message.content.toMarkdown())
                            .font(Font.custom("PingFang SC", size: 14))
                            .foregroundColor(Color(.color_text_icon_black_2))
                        if message.content.isEmpty {
                            Image(uiImage: SIKitIcon(.refresh))
                                .renderingMode(.template)
                                .resizable()
                                .foregroundColor(Color(.color_line_brand_primary))
                                .frame(width: 16.sfit, height: 16.sfit)
                        }
                    }
                    .contentShape(Rectangle())
                    .onTapGesture {
                        if message.content.isEmpty {
                            withAnimation {
                                ChatViewModel.shared.resend()
                            }
                        }
                    }
                case .responding, .idle:
                    if animationDidFinish == true {
                        VStack(alignment: .leading, spacing: 0) {
                            ForEach(Array(message.contents.enumerated()), id: \.offset) { _, content in
                                if !content.isEmpty {
                                    Text(content.toMarkdown(state == .idle))
                                        .font(Font(UIFont.font_body_02_400()))
                                        .lineSpacing(24 - UIFont.font_body_02_400().lineHeight)
                                        .frame(minWidth: 196.sfit, alignment: .leading)
                                }
                                if let line = message.line, line.event == .struct_message, line.type == .CARD {
                                    
                                    if let attachment = attachment {
                                        attachment()
                                    }
                                }
                            }
                        }
                        //                    .padding(.top, message.contents.isEmpty && message.contents.isEmpty ? 0 : 4)
                        //                    if self.state == .idle, let attachment = attachment {
                        //                        attachment()
                        //                    }
                    } else {
                        loadingView
                    }
                }
            }
        }
        .frame(minWidth: 24.sfit, minHeight: 24.sfit)
        .bubbleStyle(isSender: false)
        .padding(.leading, SpacingMacro.spacing_m)
    }
    
    var userConetntView: some View {
        VStack(spacing: 0) {
            HStack {
                Spacer(minLength: SpacingMacro.spacing_m)
                Text(self.message.content)
                    .font(Font(UIFont.font_body_02_400()))
                    .frame(minWidth: 24.sfit, minHeight: 24.sfit)
                    .bubbleStyle(isSender: true)
                    .padding(.trailing, SpacingMacro.spacing_m)
            }
        }
    }
    
    var body: some View {
        ZStack {
            if self.message.sender == .user {
                if #available(iOS 18.0, *) {
                    userConetntView
                } else {
                    self.userConetntView
                        .if(self.state == .idle || self.state == .failed) { view in
                            view.contextMenu {
                                Button {
                                    UIPasteboard.general.string = self.message.content
                                    SIToast.makeToast("复制成功！", .success)
                                } label: {
                                    Text("复制")
                                    Image(uiImage: SIKitIcon(.copy))
                                }
                                
                                Button {
                                    ConversationManager.shared.deleteConversation(by: self.message.id)
                                    if let index = ChatViewModel.shared.messages.firstIndex(where: { $0.id == message.id }) {
                                        ChatViewModel.shared.messages.remove(at: index)
                                    }
                                } label: {
                                    Text("删除")
                                    Image(uiImage: SIKitIcon(.trush_line))
                                }
                            }
                        }
                }
            } else {
                HStack {
                    if #available(iOS 18.0, *) {
                        assistantContentView
                    } else {
                        self.assistantContentView
                            .if(self.state == .idle || self.state == .failed) { view in
                                view.contextMenu {
                                    Button {
                                        UIPasteboard.general.string = self.message.content
                                        SIToast.makeToast("复制成功！", .success)
                                    } label: {
                                        Text("复制")
                                        Image(uiImage: SIKitIcon(.copy))
                                    }
                                    
                                    Button {
                                        commonService.displayReportSheet(self.message.content) {
                                        }
                                    } label: {
                                        Text("举报")
                                        Image(uiImage: SIKitIcon(.report))
                                    }
                                    
                                    Button {
                                        ConversationManager.shared.deleteConversation(by: self.message.id)
                                        if let index = ChatViewModel.shared.messages.firstIndex(where: { $0.id == message.id }) {
                                            ChatViewModel.shared.messages.remove(at: index)
                                        }
                                    } label: {
                                        Text("删除")
                                        Image(uiImage: SIKitIcon(.trush_line))
                                    }
                                }
                            }
                    }
                    Spacer(minLength: SpacingMacro.spacing_m)
                }
            }
        }
        .onChange(of: self.state) { newValue in
            if newValue == .idle {
                self.scrollToBottom?()
            }
        }
        .onFirstAppear {
            animationDidFinish = message.animationEnd
        }
    }
}

extension String {
    func toMarkdown(_ enableBookAndAuthorLinks: Bool = false) -> LocalizedStringKey {
        return LocalizedStringKey(stringLiteral: self)
        //        if enableBookAndAuthorLinks {
        //            return LocalizedStringKey(stringLiteral: self.convertMarkdownToLinks())
        //        } else {
        //            return LocalizedStringKey(stringLiteral: self)
        //        }
    }
    
    func convertMarkdownToLinks() -> String {
        // 正则匹配 ** 余华 ** 或 ** 《活着》 **
        let pattern = #"\*\*\s*(.*?)\s*\*\*"#
        
        // 创建正则表达式
        guard let regex = try? NSRegularExpression(pattern: pattern, options: []) else {
            return self
        }
        
        // 遍历匹配到的内容，手动生成替换结果
        var modifiedText = self
        let matches = regex.matches(in: self, options: [], range: NSRange(location: 0, length: self.utf16.count))
        
        // 倒序替换，避免索引位移
        for match in matches.reversed() {
            guard let range = Range(match.range(at: 1), in: modifiedText) else {
                continue
            }
            
            let keyword = String(modifiedText[range])
            
            // 去除首尾的《》以生成搜索关键字
            let searchKeyword = keyword.trimmingCharacters(in: CharacterSet(charactersIn: "《》"))
            let encodedKeyword = searchKeyword.addingPercentEncoding(withAllowedCharacters: .urlQueryAllowed) ?? searchKeyword
            
            // 生成链接的格式
            let replacement = " **[\(keyword)](sisyphe://v1/search/searchNew?keywords=\(encodedKeyword))** "
            
            // 替换原有的内容
            if let fullRange = Range(match.range, in: modifiedText) {
                modifiedText.replaceSubrange(fullRange, with: replacement)
            }
        }
        
        return modifiedText
    }
}

#Preview {
    VStack(spacing: 16) {
        MessageView(message: Message(sender: .user, content: "Hello", time: Date()), state: .constant(.idle))
        MessageView(message: Message(sender: .assistant, content: "Hello", time: Date()), state: .constant(.loading))
        MessageView(message: Message(sender: .assistant, content: "Hello, My name is Sisyphus.", time: Date()), state: .constant(.idle))
    }
    .background(Color.gray.opacity(0.1))
}
