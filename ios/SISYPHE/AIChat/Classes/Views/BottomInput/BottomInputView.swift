//
//  BottomInputView.swift
//  AIChat
//
//  Created by LuoHuanyu on 2024/11/1.
//

import Combine
import SiSYPHEUIKit
import SwiftUI
import SwiftUIIntrospect

struct BottomInputView: View {
    
    enum InputMode {
        case text
        case voice
    }
    
    // MARK: - Property

    @Binding var source: ChatSourceType
    @Binding var text: String
    @Binding var placeholderText: String
    @Binding var state: ChatViewModel.ChatState
    @Binding var isTextViewFocused: Bool
    
    /// 顶部提示词
    @Binding var prompModel: [[DynamicProblemModel]]?
    
    /// 是否显示提示词
    @Binding var showPrompView: Bool
    
    /// 发送
    var onSend: (() -> Void)?
//    var onSendShortcut: ((UserIntent.AppFunction) -> Void)?
    
    /// 停止回答
    var onStop: (() -> Void)?

    @Environment(\.scrollToBottom) private var scrollToBottom
    
    /// 输入类型
    @State private var inputMode: InputMode = .text
    
    /// 是否在录音
    @State private var isRecording = false
    
    @State private var isRecordingGestureOutside: Bool = false
    
    @State private var isOutSideCopy: Bool = false
    
    private var recordingBackgroundColor: Color {
        if isRecordingGestureOutside {
            return Color(.color_background_error_6)
        } else {
            return isRecording ? Color(red: 0.22, green: 0.55, blue: 0.33) : Color(.color_background_white)
        }
    }
    
    @State private var inputVolume: CGFloat = 0.0
    
    /// 输入框显示最大高度
    @State private var textViewShowMaxHeight: CGFloat = 48
    
    /// 输入框高度
    @State private var textViewHeight: CGFloat = 48
    
    /// 键盘监听
    @ObservedObject private var keyboardObserver = KeyboardObserver()
//    /// 当前顶部菜单显示隐藏是否动画
//    @State private var chatSuggestionIsAnimating = false
    
    private let impactor = UIImpactFeedbackGenerator(style: .medium)
    
//    @State var chatSuggestion: ChatSuggestionsView.Suggestion?

    // MARK: - View

    private var voiceView: some View {
        GeometryReader { geometry in
            ZStack {
                if isRecording {
#if targetEnvironment(simulator)
                    RecordingBarWaveViewPreviewView(volumeLevel: .constant(0.5))
#else
                    RecordingBarWaveViewPreviewView(volumeLevel: $inputVolume)
#endif
                } else {
                    Text("按住说话")
                        .font(.system(size: 16, weight: .medium))
                }
            }
            .frame(maxWidth: .infinity, minHeight: 48, maxHeight: 48)
            .background(recordingBackgroundColor)
            .contentShape(Rectangle())
            .onLongPressGesture(minimumDuration: 0.3) {
                if !isRecording {
                    startRecording()
                    impactor.impactOccurred()
                }
            }
            .simultaneousGesture(
                DragGesture(minimumDistance: 0, coordinateSpace: .global)
                    .onChanged { value in
                        print(geometry.frame(in: .global))
                        let touchPoint = value.location
                        let outside = !geometry.frame(in: .global).contains(touchPoint)
                        if outside != isRecordingGestureOutside {
                            isOutSideCopy = outside
                            isRecordingGestureOutside = outside
                            debugPrint("isOutside: \(isRecordingGestureOutside)")
                            impactor.impactOccurred()
                        }
                    }
                    .onEnded { _ in
                        isRecordingGestureOutside = false
                        if isRecording {
                            stopRecording()
                            impactor.impactOccurred()
                        }
                    }
            )
            .disabled(state.isResponding)
        }
    }
    
    private var textInputView: some View {
        ZStack {
            ResizableTextField(
                text: $text,
                dynamicHeight: $textViewHeight,
                maxHeight: $textViewShowMaxHeight,
                focued: $isTextViewFocused,
                placeholder: placeholderText.isEmpty ? "阅读相关的都可以问我..." : placeholderText,
                onSubmit: {
                    send()
                }
            )
            .frame(minHeight: 48, maxHeight: textViewHeight)
            .animation(.easeInOut, value: textViewHeight)
            .padding(.vertical, 0)
        }
        .background(
            GeometryReader { geometry in
                Color.clear.onAppear {
                    self.textViewShowMaxHeight = geometry.size.height
                }.onChange(of: keyboardObserver.status) { _ in
                    self.textViewShowMaxHeight = geometry.size.height
                }.onChange(of: geometry.size.height) { newHeight in
                    self.textViewShowMaxHeight = newHeight
                }
//                .onChange(of: chatSuggestionIsAnimating) { _ in
//                    self.textViewShowMaxHeight = geometry.size.height - 24
//                }
            }
        )
        .frame(minHeight: 48)
    }
    
    var body: some View {
        composeInputView
            .background(
                VisualEffectView(effect: nil)
                    .ignoresSafeArea()
            )
            .cornerRadius(SpacingMacro.radius_m, corners: [.topLeft, .topRight])
            .shadow(color: .clear, radius: 4, x: 0, y: -4)
//        if #available(iOS 15.0, *) {
//            composeInputView
//                .background(
//                    chatSuggestion != nil ? AnyShapeStyle(.ultraThinMaterial) : AnyShapeStyle(Color.clear)
//                )
//                .cornerRadius(SpacingMacro.radius_m, corners: [.topLeft, .topRight])
//                .shadow(color: chatSuggestion == nil ? .clear : .black.opacity(0.06), radius: 4, x: 0, y: -4)
//        } else {
//            composeInputView
//                .background(
//                    VisualEffectView(effect: chatSuggestion == nil ? nil : UIBlurEffect(style: .systemUltraThinMaterialLight))
//                        .ignoresSafeArea()
//                )
//                .cornerRadius(SpacingMacro.radius_m, corners: [.topLeft, .topRight])
//                .shadow(color: chatSuggestion == nil ? .clear : .black.opacity(0.06), radius: 4, x: 0, y: -4)
//        }
    }
    
    private var composeInputView: some View {
        VStack(alignment: .leading, spacing: 0) {
//            if let chatSuggestion {
//                expandedChatSuggestionView(chatSuggestion)
//            } else {
//                if isRecording {
//                    Text(isRecordingGestureOutside ? "松手取消" : "松开发送，上滑取消")
//                        .font(.system(size: 12))
//                        .multilineTextAlignment(.center)
//                        .foregroundColor(Color(.color_text_icon_black_4))
//                        .frame(maxWidth: .infinity, alignment: .top)
//                        .padding(.bottom, .spacing_s)
//                } else {
//                    ChatSuggestionsView { suggestion in
//                        withAnimation {
//                            DispatchQueue.main.async {
//                                scrollToBottom?()
//                            }
//                            updateChatSuggestion(suggestion)
//                        }
//                    }
//                    .padding(.vertical, .spacing_s)
//                }
//            }
            if let prompModel = prompModel, showPrompView, prompModel.count > 0 {
                ChatBottomPromptView.init(source: source,
                                          model: prompModel,
                                          onClickPrompt: { string in
                    sendPromp(string)
                })
                .padding(.bottom, SpacingMacro.spacing_s)
//
//                ChatBottomPromptView(onClickPrompt: { string in
//                    sendPromp(string)
//                }, model: prompModel)
            }
            if isRecording {
                Text(isRecordingGestureOutside ? "松手取消" : "松开发送，上滑取消")
                    .font(.system(size: 12))
                    .multilineTextAlignment(.center)
                    .foregroundColor(Color(.color_text_icon_black_4))
                    .frame(maxWidth: .infinity, alignment: .top)
                    .padding(.bottom, .spacing_s)
            }
            ZStack(alignment: .bottomTrailing) {
                if inputMode == .voice {
                    voiceView
                        .frame(height: 48)
                } else {
                    textInputView
                        .padding(.trailing, 24)
                        .padding(.leading, 6)
                }
                if !isRecording {
                    actionButton
                }
            }
            .frame(maxWidth: .infinity, minHeight: 48)
            .background(Color(.color_background_white))
            .cornerRadius(SpacingMacro.radius_m)
        }
        .padding([.horizontal, .bottom], .spacing_m)
        .frame(alignment: .topLeading)
#if !targetEnvironment(simulator)
        .if(inputMode == .voice) {
            $0.onReceive(SpeechRecognizer.shared.$transcribedText) { text in
                if isRecording {
                    self.text = text
                }
            }
            .onReceive(SpeechRecognizer.shared.$inputVolume) { volume in
                if isRecording {
                    self.inputVolume = CGFloat(volume)
                }
            }
        }
#endif
    }
    
    var actionButton: some View {
        Button(action: sendButtonTapped) {
            switch state {
            case .loading, .responding:
                Image("pause_filled")
                    .renderingMode(.template)
                    .foregroundColor(Color(.color_line_brand_primary))
                    .frame(width: 24)
            case .idle, .failed:
                if text.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
                    if inputMode == .text {
                        Image("voice_default")
                            .renderingMode(.template)
                            .foregroundColor(Color(.color_text_icon_black_1))
                            .frame(width: 24)
                    } else {
                        Image("keyboard_default")
                            .renderingMode(.template)
                            .foregroundColor(Color(.color_text_icon_black_1))
                            .frame(width: 24)
                    }
                } else {
                    if inputMode == .voice {
                        Image("keyboard_default")
                            .renderingMode(.template)
                            .foregroundColor(Color(.color_text_icon_black_1))
                            .frame(width: 24)
                    } else {
                        Image(uiImage: SIKitIcon(.friends).si.imageWithTintColor(color: .color_text_icon_brand_primary))
                            .resizable()
                            .frame(width: 24, height: 24)
                    }
                }
            }
        }
        .padding(.trailing, 12)
        .padding(.bottom, 12)
    }
    
    // MARK: - Method

//    private func expandedChatSuggestionView(_ chatSuggestion: ChatSuggestionsView.Suggestion) -> some View {
//        ZStack {
//            switch chatSuggestion {
//            case .bookRecommend:
//                BookRecommendSuggestionView(type: .book,
//                                            onClickSuggestions: { suggestion in
//    text = suggestion
//    send()
//                    updateChatSuggestion(nil)
//                    
//                }, onClickClose: {
//                    updateChatSuggestion(nil)
//                })
//            case .storeSearch:
//                BookRecommendSuggestionView(type: .store,
//                                            onClickSuggestions: { suggestion in
//                    text = suggestion
//                    send()
//                    updateChatSuggestion(nil)
//                }, onClickClose: {
//                    updateChatSuggestion(nil)
//                })
//            case .shortcuts:
//                ChatShortcutsView(onClickSuggestions: { shortcuts in
//                    onSendShortcut?(shortcuts)
//                    text = ""
//                    isTextViewFocused = false
//                    DispatchQueue.main.async {
//                        scrollToBottom?()
//                    }
//                    updateChatSuggestion(nil)
//                }, onClickClose: {
//                    updateChatSuggestion(nil)
//                })
//            }
//        }
//        .padding(.vertical, .spacing_m)
//    }
    
    
    //    private func updateChatSuggestion(_ suggestion: ChatSuggestionsView.Suggestion?) {
    //        switch suggestion {
    //        case .bookRecommend:
    //            Tracker.track(properties: ["EventType": "Click", "Page": "AI助手", "Component": "AI助手_底部图书推荐"])
    //        case .storeSearch:
    //            Tracker.track(properties: ["EventType": "Click", "Page": "AI助手", "Component": "AI助手_底部门店找书"])
    //        case .shortcuts:
    //            Tracker.track(properties: ["EventType": "Click", "Page": "AI助手", "Component": "AI助手_底部快捷功能"])
    //        case nil:
    //            break
    //        }
//            withAnimation(.easeInOut(duration: 0.2)) {
//                chatSuggestion = suggestion
//                chatSuggestionIsAnimating = true
//            }
//            DispatchQueue.main.asyncAfter(deadline: .now() + 0.2) {
//                chatSuggestionIsAnimating = false
//            }
    //    }
    
    /// 发送提示词
    private func sendPromp(_ promp: String) {
        text = promp
        send()
    }
    
    private func sendButtonTapped() {
        impactor.impactOccurred()
        switch state {
        case .loading, .responding:
            onStop?()
        case .idle, .failed:
            if !text.isEmpty {
                send()
                return
            }
            if inputMode == .text {
                withAnimation {
                    inputMode = .voice
                }
            } else {
                withAnimation {
                    inputMode = .text
                }
            }
        }
    }
    
    func send() {
        Tracker.track(properties: ["EventType": "Click", "Page": "AI助手", "Component": "AI助手_发起聊天对话"])
        onSend?()
        text = ""
        isTextViewFocused = false
        DispatchQueue.main.async {
            scrollToBottom?()
        }
    }
    
    func startRecording() {
        print("startRecording")
        withAnimation {
            isRecording = true
        }
#if !targetEnvironment(simulator)
        SpeechRecognizer.shared.startRecording()
#endif
    }
    
    func stopRecording() {
        debugPrint("stopRecording")
        withAnimation {
            isRecording = false
        }
#if !targetEnvironment(simulator)
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.5) {
            SpeechRecognizer.shared.stopRecording()
            if !isOutSideCopy {
                send()
            } else {
                text = ""
                isTextViewFocused = false
            }
            
            isOutSideCopy = false
        }
#endif
    }
}

@available(iOS 17.0, *)
#Preview {
    @Previewable @State var source: ChatSourceType = .AI
    @Previewable @State var text = ""
    @Previewable @State var placeholderText = ""
    @Previewable @State var bookSuggestions = []
    @Previewable @State var prompModel:[[DynamicProblemModel]]? = nil
    ZStack {
        BottomInputView(source: $source,
                        text: $text,
                        placeholderText: $placeholderText,
                        state: .constant(.idle),
                        isTextViewFocused: .constant(false),
                        prompModel: $prompModel,
                        showPrompView: .constant(true),
                        onSend: {},
                        onStop: {})
    }
    .background(Color.gray.opacity(0.1))
}
