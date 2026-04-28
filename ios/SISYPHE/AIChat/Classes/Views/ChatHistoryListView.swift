//
//  ChatHistoryListView.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/11/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import func SiSYPHEBase.QSafeHeightBottom
import SiSYPHEUIKit
import SwiftUI

struct NoDataView: View {
    var body: some View {
        VStack(alignment: .center, spacing: .spacing_m) {
            Image("no_contentList")
            Text("暂无使用记录")
                .font(Font(UIFont.font_label_03_400()))
                .multilineTextAlignment(.center)
                .foregroundColor(Color(.color_text_icon_black_4))
        }
    }
}

struct ChatHistoryListItemView: View {
    @State var item: HistoryListModel
    var body: some View {
        HStack(spacing: SpacingMacro.spacing_s) {
            Image(uiImage: SIKitIcon(.comment))
                .resizable()
                .frame(width: 16.sfit, height: 16.sfit)
            Text(item.title)
                .font(Font(UIFont.font_label_02_400()))
                .multilineTextAlignment(.leading)
                .lineLimit(1)
                .foregroundColor(Color(.color_text_icon_black_2))
                .frame(maxWidth: .infinity, alignment: .leading)
            Spacer(minLength: 1)
            Text(item.createTime)
                .font(Font(UIFont.font_label_03_400()))
                .lineLimit(1)
                .foregroundColor(Color(.color_text_icon_black_4))
                .fixedSize(horizontal: true, vertical: false) // 防止第二个Text被压缩
                .frame(alignment: .trailing) // 固定居右
        }
        .frame(maxWidth: .infinity, alignment: .leading)
        .padding(SpacingMacro.spacing_s)
        .cornerRadius(SpacingMacro.radius_s)
        .overlay(
            RoundedRectangle(cornerRadius: SpacingMacro.radius_s)
                .inset(by: 0.5)
                .stroke(Color(.color_line_gray_2), lineWidth: 1)
        )
        .padding(.horizontal, SpacingMacro.spacing_m)
        .contentShape(Rectangle())
        .transition(.slide)
    }
}

struct ChatHistoryListView: View {
    @Environment(\.presentationMode) var presentationMode
    
    @StateObject var conversataionManager: ConversationManager = .shared
    
    var isCanNewChat: Bool = false
    
    /// 是否显示长按的pop
    @State private var isShowPop = false
    /// pop Point
    @State private var popPoint: CGPoint?
    @State private var popConversation: HistoryListModel?
    @State private var contentSize: CGSize = .zero
    
    /// 弹起键盘开关
    @State private var isOn: Bool = true
    
    /// 列表数据
    @State private var listArray: [HistoryListModel] = []
    
    /// 列表数据获取错误
    @State private var listCodeError: OpenAIError?
    
    /// 是否显示hud
    @State private var isShowHud = false
    
    var body: some View {
        NavigationView {
            ZStack {
                VStack(spacing: 0) {
                    ChatNavigationBarView(title: "对话列表") {
                        Button(action: {
                            presentationMode.wrappedValue.dismiss()
                        }) {
                            Image(uiImage: SIKitIcon(.arrow_left))
                        }
                    } rightItem: {
#if DEBUG
                        //                        Button {
                        //                            ConversationManager.shared.removeAllConversations()
                        //                            ChatViewModel.shared.startNewConversation(Conversation())
                        //                        } label: {
                        //                            Image(systemName: "trash")
                        //                                .foregroundColor(.black)
                        //                        }
#else
                        EmptyView()
#endif
                    }
                    if listArray.count == 0 {
                        historyListView
                            .onTapGesture {
                                getData()
                            }
                    } else {
                        historyListView
                    }
                }
                .disabled(isShowPop || isShowHud)
                VStack {
                    Spacer()
                    bottomView
                        .frame(height: 108.sfit)
                    //                    Button {
                    //                        if isCanNewChat {
                    //                            ChatViewModel.shared.startNewConversation()
                    //                        }
                    //                        presentationMode.wrappedValue.dismiss()
                    //                    } label: {
                    //                        HStack(alignment: .center, spacing: SpacingMacro.spacing_xs) {
                    //                            Image("icon_comment_default")
                    //                            Text("新建对话")
                    //                                .font(
                    //                                    Font(UIFont.font_label_01_500())
                    //                                )
                    //                                .multilineTextAlignment(.center)
                    //                                .foregroundColor(Color(.color_text_icon_white_1))
                    //                        }
                    //                        .padding(.horizontal, SpacingMacro.spacing_xl)
                    //                        .padding(.vertical, 0)
                    //                        .frame(height: 40.sfit, alignment: .center)
                    //                        .background(Color(.color_background_brand_primary_6))
                    //                        .cornerRadius(SpacingMacro.radius_s)
                    //                        .shadow(color: .black.opacity(0.06), radius: 4, x: 0, y: 1)
                    //                    }
                    //                    .padding(.bottom, 35)
                }
                .ignoresSafeArea(edges: .bottom)
                .disabled(isShowPop || isShowHud)
                if let point = calculatePopViewPonit(), let popConversation = popConversation, isShowPop {
                    ZStack {
                        Rectangle()
                            .fill(Color.clear)
                            .contentShape(Rectangle())
                            .gesture(
                                TapGesture()
                                    .onEnded {
                                        isShowPop = false
                                    }
                            )
                            .simultaneousGesture(
                                DragGesture().onChanged { _ in
                                    isShowPop = false
                                }
                            )
                        ChatHistoryListPopView(item: popConversation, isShowing: $isShowPop, deleteBlock: { item in
                            removeHistory(item)
                        })
                        .position(point)
                        .transition(.opacity)
                    }
                    .edgesIgnoringSafeArea(.all)
                }
            }
            .background(
                GeometryReader { proxy in
                    Color.clear.onAppear {
                        contentSize = proxy.size
                    }.onChange(of: proxy.frame(in: .global)) { newValue in
                        contentSize = newValue.size
                    }
                }
            )
        }
        .navigationBarHidden(true)
        .onFirstAppear {
            getData()
        }
    }
    
    private var historyListView: some View {
        ScrollView(.vertical) {
            if listArray.count == 0 {
                NoDataView()
                    .padding(.top, 80.sfit)
            } else {
                VStack(alignment: .center, spacing: .spacing_s) {
                    ForEach(listArray) { item in
                        if #available(iOS 18.0, *) {
                            ChatHistoryListItemView(item: item)
                                .onTapGesture {
                                    ChatViewModel.shared.startNewConversation(item)
                                    //                                    if ChatViewModel.shared.conversation.id != item.id {
                                    //                                        ChatViewModel.shared.startNewConversation(item)
                                    //                                    }
                                    presentationMode.wrappedValue.dismiss()
                                }
                                .onLongPressGesture(coordinateSpace: .global) { point in
                                    isShowPop = false
                                    popConversation = item
                                    popPoint = point
                                    heavyFeedbackImpactor.impactOccurred()
                                    withAnimation {
                                        isShowPop = true
                                    }
                                }
                        } else {
                            ChatHistoryListItemView(item: item)
                                .onTapGesture {
                                    ChatViewModel.shared.startNewConversation(item)
                                    //                                    if ChatViewModel.shared.conversation.id != item.id {
                                    //                                        ChatViewModel.shared.startNewConversation(item)
                                    //                                    }
                                    presentationMode.wrappedValue.dismiss()
                                }
                                .contextMenu {
                                    Button {
                                        removeHistory(item)
                                        //                                        withAnimation {
                                        //                                            if ChatViewModel.shared.conversation.id == item.id {
                                        //                                                ConversationManager.shared.deleteConversation(by: item.id)
                                        //                                                ChatViewModel.shared.startNewConversation(Conversation())
                                        //                                            } else {
                                        //                                                ConversationManager.shared.deleteConversation(by: item.id)
                                        //                                            }
                                        //                                        }
                                    } label: {
                                        Text("删除")
                                        Image(uiImage: SIKitIcon(.trush_line))
                                    }
                                }
                        }
                    }
                    Text("没有更多了")
                        .font(Font(UIFont.font_label_03_400()))
                        .foregroundColor(Color(.color_text_icon_black_3))
                        .padding(.bottom, 120)
                }
            }
        }
        .coordinateSpace(name: "ScrollViewOrigin")
        .padding(.top, 2)
        .frame(maxWidth: .infinity)
    }
    
    /// 底部
    /// - Returns: 底部设置键盘view
    private var bottomView: some View {
        ZStack() {
            bottomContentView
        }
        .background(
            VisualEffectView(effect:  UIBlurEffect(style: .light), opacity: 1.0)
        )
    }
    
    /// 底部
    /// - Returns: 底部设置键盘view
    private var bottomContentView: some View {
        VStack(alignment: .leading, spacing: 10.sfit) {
            VStack(alignment: .leading, spacing: 12.sfit) {
                // 系统字体/labe_02_500
                Text("设置")
                    .font(
                        Font(UIFont.font_label_02_500())
                    )
                    .foregroundColor(Color(UIColor.color_text_icon_black_2))
                    .frame(maxWidth: .infinity, alignment: .topLeading)
                HStack(alignment: .center, spacing: 0) {
                    HStack(alignment: .center, spacing: 0) {
                        Image("keyboard_default")
                            .resizable()
                            .frame(width: 16.sfit, height: 16.sfit)
                            .foregroundColor(Color(.color_text_icon_black_1))
                            .padding(.trailing, .spacing_xs)
                        // 系统字体/label_02_400
                        Text("启动时自动弹出键盘")
                            .font(
                                Font(UIFont.font_label_02_400())
                            )
                            .foregroundColor(Color(UIColor.color_text_icon_black_2))
                            .frame(maxWidth: .infinity, alignment: .topLeading)
                    }
                    .padding(0)
                    Spacer()
                    CustomSwitch(isOn: $isOn)
                        .onChange(of: isOn) { newValue in
                            updateKeyboardAutoShow(to: newValue)
                        }
                }
                .padding(0)
                .frame(maxWidth: .infinity, minHeight: 20.sfit, maxHeight: 20.sfit)
                .cornerRadius(.radius_s)
            }
            .padding(12.sfit)
            .frame(maxWidth: .infinity, alignment: .topLeading)
            .background(Color(UIColor.color_background_white))
            .cornerRadius(.radius_m)
            .overlay(
                RoundedRectangle(cornerRadius: .radius_m)
                    .inset(by: 0.5)
                    .stroke(Color(UIColor.color_line_gray_2), lineWidth: 1)
            )
        }
        .onFirstAppear({
            isOn = ChatViewModel.shared.getKeyboardAutoShow()
        })
        .background(Color(UIColor.color_background_white))
        .padding(.horizontal, .spacing_m)
        .padding(.top, .spacing_m)
        .padding(.bottom, QSafeHeightBottom() == 0 ? .spacing_m : .spacing_m + 21.sfit)
        .frame(alignment: .topLeading)
        .ignoresSafeArea(edges: .bottom)
    }
    
    /// 获取数据
    private func getData() {
        isShowHud = true
        UIViewController.getCurrentVC()?.view.si.addHud()
        Task {
            debugPrint("searched history page")
            do {
                let dataArray = try await ChatAppService.shared.historyPage(ChatHistoryPageInput(pageNum: 1, pageSize: 100))
                isShowHud = false
                self.listArray = dataArray
                UIViewController.getCurrentVC()?.view.si.dismissHud()
                debugPrint("searched history page succ")
            } catch {
                isShowHud = false
                SIToast.makeToast("获取历史列表失败", .failure)
                UIViewController.getCurrentVC()?.view.si.dismissHud()
                debugPrint("searched history page fail")
            }
        }
    }
    
    /// 删除消息
    /// - Parameter model: 删除的消息
    private func removeHistory(_ model: HistoryListModel) {
        isShowHud = true
        UIViewController.getCurrentVC()?.view.si.addHud()
        Task {
            debugPrint("delete history")
            do {
                _ = try await ChatAppService.shared.historyDelete(ChatHistoryDeleteInput(conversationId: model.conversationId))
                isShowHud = false
                if let index = listArray.firstIndex(of: model) {
                    withAnimation {
                        listArray.remove(at: index)
                    }
                }
                if let conversationId = ChatViewModel.shared.messages.filter({ $0.sender == .assistant}).first?.line?.conversationId, model.conversationId == conversationId {
                    //                    ConversationManager.shared.deleteConversation(by: item.id)
                    ChatViewModel.shared.startNewConversation(HistoryListModel())
                }
                UIViewController.getCurrentVC()?.view.si.dismissHud()
                debugPrint("delete history succ")
            } catch {
                isShowHud = false
                SIToast.makeToast("删除历史列表失败", .failure)
                UIViewController.getCurrentVC()?.view.si.dismissHud()
                debugPrint("delete history fail")
            }
        }
    }
    
    private func updateKeyboardAutoShow(to newValue: Bool) {
        ChatViewModel.shared.updateKeyboardAutoShow(newValue)
    }
    
    private func calculatePopViewPonit() -> CGPoint? {
        // h 78.sfit w 80.sfit
        if let longPressGesturePonit = popPoint {
            var x: CGFloat = longPressGesturePonit.x
            let y: CGFloat = longPressGesturePonit.y - 78.sfit + 30
            if longPressGesturePonit.x + 80.sfit/2.0 > contentSize.width {
                x = contentSize.width - 80.sfit/2.0 - 16.sfit
            } else if (longPressGesturePonit.x) - 80.sfit/2.0 < 0 {
                x = 80.sfit/2.0 + 16.sfit
            }
            return CGPoint(x: x, y: y)
        }
        return nil
    }
}

struct CustomSwitch: View {
    @Binding var isOn: Bool
    
    var onColor: Color = Color(UIColor.color_background_brand_primary_6)
    var offColor: Color = Color(UIColor.color_background_gray_3)
    var thumbColor: Color = Color.white
    
    var body: some View {
        ZStack {
            RoundedRectangle(cornerRadius: 10)
                .fill(isOn ? onColor : offColor)
                .frame(width: 40.sfit, height: 20.sfit)
            
            Circle()
                .fill(thumbColor)
                .frame(width: 16.sfit, height: 16.sfit)
                .offset(x: isOn ? 10.sfit - 2.sfit: -10.sfit + 2.sfit) // **滑块移动范围适配**
        }
        .animation(.easeInOut(duration: 0.2), value: isOn)
        .onTapGesture {
            isOn.toggle()
        }
    }
}

//struct CustomToggleStyle: ToggleStyle {
//    func makeBody(configuration: Configuration) -> some View {
//        HStack {
//            Circle()
//                .frame(width: 40.fit, height: 20.sfit)
//                .foregroundColor(Color(configuration.isOn ? UIColor.color_background_brand_primary_6 : UIColor.color_background_gray_3))
//                .overlay(
//                    Circle()
//                        .frame(width: 14.sfit, height: 14.sfit)
//                        .foregroundColor(.white)
//                        .offset(x: configuration.isOn ? 11.sfit : -11.sfit)
//                        .animation(.easeInOut, value: configuration.isOn)
//                )
//                .onTapGesture {
//                    configuration.isOn.toggle()
//                }
//        }
//        .background(Color(configuration.isOn ? UIColor.color_background_brand_primary_6 : UIColor.color_background_gray_3))
//        .padding()
//    }
//}

#Preview {
    ChatHistoryListView(isCanNewChat: true)
}
