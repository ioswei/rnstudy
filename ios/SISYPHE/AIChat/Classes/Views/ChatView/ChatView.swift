//
//  ChatView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/1.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import Combine
import SiSYPHEUIKit
import SwiftUI

class SIAIViewController: UIViewController {
    private var source: ChatSourceType = .AI
    private var station: Station?
    private var spuCode: String = ""
    private var placeholderText: String = ""
    init(_ source: ChatSourceType = .AI,
         _ station: Station? = nil,
         _ spuCode: String = "",
         _ placeholderText: String = "") {
        self.source = source
        self.station = station
        self.spuCode = spuCode
        self.placeholderText = placeholderText
        super.init(nibName: nil, bundle: nil)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        view.backgroundColor = .clear
        // 创建 SwiftUI View 的 UIHostingController
        let hostingController = makeChatViewController(source,
                                                       station,
                                                       spuCode,
                                                       placeholderText)
        
        // 添加为子控制器
        addChild(hostingController)
        hostingController.view.translatesAutoresizingMaskIntoConstraints = false
        view.addSubview(hostingController.view)
        
        hostingController.view.snp.makeConstraints { make in
            make.edges.equalTo(UIEdgeInsets(top: source == .AI ? 0 : 51.sfit, left: 0, bottom: 0, right: 0))
        }
        
        if source != .AI {
            let maskPath = UIBezierPath(
                roundedRect: CGRect(x: 0, y: 0, width: self.view.bounds.size.width, height: self.view.bounds.size.height - 51.sfit),
                byRoundingCorners: [.topLeft, .topRight],
                cornerRadii: CGSize(width: SpacingMacro.radius_m, height: SpacingMacro.radius_m))
            let shape = CAShapeLayer()
            shape.path = maskPath.cgPath
            hostingController.view.layer.mask = shape
        }

        hostingController.didMove(toParent: self)
    }
}

open class ChatViewController<Content: View>: UIHostingController<Content> {
    override open func viewDidLoad() {
        super.viewDidLoad()
    }
    
    open override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        Tracker.track(properties: ["EventType":"View", "Page":"AI助手"])
    }
    
    open override func viewDidDisappear(_ animated: Bool) {
        super.viewDidDisappear(animated)
        ChatAppService.shared.openAI.cancelAllStreamingSessions()
    }
    
    deinit {
        Task { @MainActor in
            ChatViewModel.shared.startNewConversation()
        }
    }
}

public enum ChatSourceType: String {
    case AI
    case STORE_VISIT
    /// 逛店首页商品详情
    case STORE_VISIT_GOODSINFO
}

/// AI ViewController
/// - Parameters:
///   - source: 来源
///   - station: 站点编码
///   - spuCode: 商品spuCode
///   - placeholderText: 输入框文本占位文字
/// - Returns: AI ViewController
@MainActor
public func makeChatViewController(_ source: ChatSourceType = .AI,
                                   _ station: Station? = nil,
                                   _ spuCode: String = "",
                                   _ placeholderText: String = "") -> ChatViewController<ChatView> {
    ChatViewModel.shared.dynamicProblemArray = []
    let view = ChatView(sourceType: source,
                        station: station,
                        spuCode: spuCode,
                        placeholderText: placeholderText)
    switch source {
    case .AI:
        ChatAppService.shared.appParams = ["sceneCode": "01"]
    case .STORE_VISIT:
        ChatAppService.shared.appParams = ["sceneCode": "02"]
    case .STORE_VISIT_GOODSINFO:
        ChatAppService.shared.appParams = ["sceneCode": "03",
                                           "spuCode": spuCode]
    }
    ChatAppService.shared.currentStation = station
    let hostingController = ChatViewController(rootView: view)
    hostingController.isModalInPresentation = true
//    hostingController.isModalInPresentation = source == .AI ? true : false // 关键代码，禁用手势取消返回
    return hostingController
}

public struct ChatView: View {
    
    /// 打开来源
    @State var sourceType: ChatSourceType = .AI
    
    /// 站点
    @State var station: Station?
    
    @State var spuCode: String = ""

    @State var placeholderText: String = ""
    
    /// 获取到顶部的距离
    @State private var topOffset: CGFloat = 0
    
    /// 定位状态
    @State private var locationStatus: LocationManager.Status?
    
    /// 开启定位按钮位置
    @State private var locationButtonPoint: CGPoint?
    
    /// 是否显示定位提示
    @State private var isShowLocationTips: Bool = false
    
    private let locationManager: LocationManager = .init()

    @State private var currentStation: Station?
    @State private var nearStations: [Station]?

    @State private var scrollViewContentOffset: CGPoint = .zero
    @State private var scrollViewContentSize: CGSize = .zero
    @State private var stopScrolling = false
    /// 是否滚动到底部。有偏移量，这个状态用于显示到底部的按钮。
    @State private var isScrollToBottom: Bool = false
    /// 是否滚动到底部。不带偏移量。
    @State private var isScrollToBottomWithoutOffset: Bool = false
    /// scrollview 用户是否处于触摸状态
    @State private var isTouching: Bool = false
    /// 是否显示长按的pop
    @State private var isShowPop = false
    /// pop Point
    @State private var popPoint: CGPoint = .zero
    @State private var popMessage: Message?
    @State private var popPosition: CGFloat = 0.0

    @StateObject var viewModel: ChatViewModel = .shared
    
    /// 输入框是否聚焦，弹起键盘
    @State private var isTextViewFocused: Bool = false

    @State private var cancellable: AnyCancellable? = nil
    private let scrollToBottomThrottle = PassthroughSubject<(id: String, animated: Bool), Never>()
    
    public var body: some View {
        GeometryReader { geometry in
            ZStack(alignment: .top) {
                switch viewModel.loadingState {
                case .loaded:
                    contentView
                        .padding(.top, 44)
                        .padding(.bottom, 0)
                case .transitioning, .reloading:
                    if viewModel.loadingState == .transitioning {
                        contentView
                            .padding(.top, 44)
                            .padding(.bottom, 0)
                    }
                    ChatReloadingView()
                }
                Image("ai_bg")
                    .resizable()
                    .scaledToFill()
                    .frame(height: 273.sfit)
                    .ignoresSafeArea()
                    .allowsHitTesting(false)
                ChatNavigationView(sourceType: sourceType,
                                   locationStatus: $locationStatus,
                                   locationManager: locationManager,
                                   currentStation: $currentStation,
                                   nearStations: $nearStations,
                                   locationButtonPoint: $locationButtonPoint,
                                   isTextViewFocused: $isTextViewFocused)
                    .padding(.top, geometry.safeAreaInsets.top)
                    .ignoresSafeArea()
                if let locationButtonPoint = locationButtonPoint, isShowLocationTips, viewModel.hasShowLocationTips == false {
                    ChatPositioningPromptView(point: $locationButtonPoint, dissmissBlock: {
                        isShowLocationTips = false
                        viewModel.hasShowLocationTips = true
                    })
                    .padding(.horizontal, .spacing_m)
                    .padding(.top, locationButtonPoint.y - 14)
                }
            }
            .disabled(isShowPop)
            .onAppear {
                // 异步读取 frame.origin.y
                DispatchQueue.main.async {
                    let frame = geometry.frame(in: .global)
                    topOffset = frame.origin.y
                    debugPrint("📐 Present VC 距离顶部距离: \(frame.origin.y) pt")
                }
            }
            if #available(iOS 18.0, *) {
                if let popMessage = popMessage, isShowPop {
                    ZStack {
                        Rectangle()
                            .fill(Color.clear)
                            .contentShape(Rectangle())
                            .gesture(
                                TapGesture()
                                    .onEnded {
                                        withAnimation {
                                            isShowPop = false
                                        }
                                    }
                            )
                            .simultaneousGesture(
                                DragGesture().onChanged { _ in
                                    withAnimation {
                                        isShowPop = false
                                    }
                                }
                            )
                        MessagePopView(message: popMessage, popPosition: popPosition, isShowing: $isShowPop)
                            .position(popPoint)
                            .transition(.opacity)
                    }
                    .edgesIgnoringSafeArea(.all)
                }
            }
            
//            if isShowLocationTips {
//                LocationTipDialogView(isShowLocationTips: $isShowLocationTips) {
//                    if locationManager.status != .located {
//                        locationManager.start()
//                        if locationManager.status == .unauthorized {
//                            if let url = URL(string: UIApplication.openSettingsURLString), UIApplication.shared.canOpenURL(url) {
//                                UIApplication.shared.open(url)
//                            }
//                        }
//                    }
//                    isShowLocationTips = false
//                }
//            }
            
        }
        .navigationBarHidden(true)
        .environment(\.hideKeyboard) { value in
            if value {
                /// 关闭键盘
                isTextViewFocused = false
            }
        }
        .onReceive(NotificationCenter.default.publisher(for: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name)) { _ in
            ChatViewModel.shared.startNewConversation()
        }
        .onReceive(NotificationCenter.default.publisher(for: SiSYPHEAuth.UserCenterNotificationKey.userLogout.name)) { _ in
            ChatViewModel.shared.startNewConversation()
        }
        .onFirstAppear({
//            if station == nil {
                if (locationManager.locationManager.authorizationStatus != .notDetermined && locationManager.locationManager.authorizationStatus != .denied && locationManager.locationManager.authorizationStatus != .restricted) {
                } else {
                    isShowLocationTips = true
                }
                locationManager.start()
//            }
            viewModel.getDynamicProblem(sourceType, spuCode)
        }, {
            if sourceType == .AI {
                let show = viewModel.getKeyboardAutoShow()
                if show != isTextViewFocused && viewModel.isRefreshNeeded {
                    withAnimation(.easeInOut(duration: 0.6)) {
                        isTextViewFocused = show
                    }
                }
            }
        })
        .onDisappear {
            isTextViewFocused = false
            viewModel.stopResponding()
        }
        .onReceive(NotificationCenter.default.publisher(for: UIApplication.willEnterForegroundNotification)) { _ in
            if locationManager.status != .located && station == nil {
                locationManager.start()
            }
        }
    }
    
    private var toBottomView: some View {
        VStack(alignment: .center, spacing: 0) {
            Image(uiImage: SIKitIcon(.to_down))
                .frame(width: 24.sfit, height: 24.sfit)
        }
        .padding(0)
        .frame(width: 40.sfit, height: 40.sfit, alignment: .center)
        .background(Color(.color_background_white))
        .cornerRadius(40.sfit/2.0)
        .shadow(color: .black.opacity(0.06), radius: 4, x: 0, y: 1)
        .overlay(
            RoundedRectangle(cornerRadius: 40.sfit/2.0)
                .inset(by: 0.5)
                .stroke(Color(.color_line_gray_2), lineWidth: 1)
        )
    }

    func bookView(message: Message) -> some View {
        
        return ZStack {
            let state = viewModel.messages.last?.id == message.id ? $viewModel.state : .constant(.idle)
            if let line = message.line, line.event == .struct_message, let intent = line.type, intent == .APP_FUNCTION {
                
                if let function = line.appFunction {
                    AppFunctionMessageView(
                        message: message,
                        function: function
                    )
                } else {
                    EmptyView()
                }
                
            } else {
                MessageView(message: message, state: state) {
                    VStack {
                        if let line = message.line, let cardId = line.payload?.cardID {
                            switch cardId {
                            case .currentStation:
                                /// 门店位置
                                SingleBookPositionInfoView(message: message, currentStation: $currentStation, locationManager: locationManager, subject: cardId)
                            case .otherStation:
                                /// 门店有货情况
                                StationStockListView(sourceType: sourceType,
                                                     message: message,
                                                     locationManager: locationManager,
                                                     subject: cardId)
                            case .online,
                                    .saleOut:
                                /// 线上有货 售罄
                                VStack(spacing: 0) {
                                    /// 线条显示处理
                                    if !message.contents.isEmpty && !message.content.isEmpty {
                                        CustomDivider()
                                            .padding(EdgeInsets(top: .spacing_xs, leading: -.spacing_m, bottom: .spacing_s, trailing: -.spacing_m))
                                    }
                                    if let book = line.payload?.info?.goodsInfo {
                                        SingleBookElementView(sourceType: sourceType,
                                                              book: book,
                                                              productStationInfo: nil,
                                                              subject: cardId,
                                                              taskId: message.line?.taskId,
                                                              conversationId: message.line?.conversationId)
                                            .padding(.top, !message.contents.isEmpty && !message.content.isEmpty ? 4.sfit : .spacing_xs)
                                            .padding(.bottom, .spacing_xs)
                                    }
                                }
                            default:
                                /// 多本书推荐
                                AsyncManyBooksView(sourceType: sourceType,
                                                   message: message,
                                                   currentStation: $currentStation,
                                                   locationManager: locationManager,
                                                   subject: cardId)
                            }
                        }
                    }
                }
                
            }
        }
        
    }
    
    private func scrollView(_ proxy: ScrollViewProxy) -> some View {
        OffsettableScrollView(
            contentOffset: $scrollViewContentOffset,
            contentSize: $scrollViewContentSize,
            isUserTouching: $isTouching,
            isScrollToBottom: $isScrollToBottom,
            isScrollToBottomWithoutOffset: $isScrollToBottomWithoutOffset,
            stopScrolling: $stopScrolling,
            content: {
                VStack(spacing: 0) {
                    ForEach(viewModel.messages, id: \.id) { message in
                        ZStack {
                            switch message.sender {
                            case .user:
                                MessageView(message: message, state: .constant(.idle))
                                    .padding(.top, .spacing_m)
                            case .assistant:
                                bookView(message: message)
                                    .padding(.top, .spacing_m)
                            }
                        }
                        .onLongPressGesture(coordinateSpace: .global) { point in
                            if (viewModel.state == .responding || viewModel.state == .loading) {
                                return
                            }
                            if let intent = message.intent, intent.subject == .appFunction || intent.subject == .customerService  {
                                return
                            }
                            heavyFeedbackImpactor.impactOccurred()
                            let (point, position) = calculatePopViewPonit(point: point, sender: message.sender)
                            showPopView(point: point ?? .zero, message: message, position: position)
                        }
                    }
                    HStack {}
                        .frame(height: 0)
                        .padding(.top, -16)
                        .id(bottomID)
                }
                .padding(.top, 0)
            }
        )
        .frame(maxHeight: .infinity)
        .onChange(of: viewModel.response) { newValue in
            if !newValue.isEmpty {
                scrollToBottomThrottle.send((id: bottomID, animated: true))
            }
        }
        .onReceive(viewModel.$loadingState) { state in
            if state == .loaded {
                scrollToBottom(proxy)
            }
        }
        .environment(\.scrollToBottom) {
            scrollToBottomThrottle.send((id: bottomID, animated: true))
        }
        .onChange(of: viewModel.shouldScrollToBottom) { newValue in
            if newValue {
                scrollToBottomThrottle.send((id: bottomID, animated: true))
            }
        }
        .onChange(of: isScrollToBottomWithoutOffset) { newValue in
            if !isTouching {
                if viewModel.state == .loading && !newValue {
                    scrollToBottomThrottle.send((id: bottomID, animated: true))

                    DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                        scrollToBottomThrottle.send((id: bottomID, animated: true))
                    }
                }
            }
            if newValue && userHasTouchedScreenInCurrentResponse {
                userHasTouchedScreenInCurrentResponse = false
            }
        }
        .onChange(of: isTouching) { newValue in
            if newValue {
                if viewModel.state.isResponding {
                    userHasTouchedScreenInCurrentResponse = true
                }
            }
        }
        .onChange(of: scrollViewContentSize) { _ in
            if isShowPop {
                withAnimation {
                    isShowPop = false
                }
            }
            if viewModel.shouldScrollToBottomOnContentSizeChanged {
                viewModel.shouldScrollToBottomOnContentSizeChanged = false
                scrollToBottomThrottle.send((id: bottomID, animated: true))
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                    scrollToBottomThrottle.send((id: bottomID, animated: true))
                }
            }
        }
        .onChange(of: isTextViewFocused) { isTextViewFocused in
            if isTextViewFocused {
                scrollToBottomThrottle.send((id: bottomID, animated: true))
                DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
                    scrollToBottomThrottle.send((id: bottomID, animated: true))
                }
            }
        }
        .onChange(of: viewModel.state) { newValue in
            if newValue == .idle {
                userHasTouchedScreenInCurrentResponse = false
            }
        }
        .onAppear {
            cancellable = scrollToBottomThrottle
                .throttle(for: .milliseconds(300), scheduler: RunLoop.main, latest: true)
                .sink { target in
                    if userHasTouchedScreenInCurrentResponse {
                        return
                    }
                    if target.animated {
                        withAnimation {
                            proxy.scrollTo(target.id, anchor: .top)
                            proxy.scrollTo(target.id, anchor: .bottom)
                            logger.debug("throttle: scroll to bottom")
                        }
                    } else {
                        proxy.scrollTo(target.id, anchor: .top)
                        proxy.scrollTo(target.id, anchor: .bottom)
                        logger.debug("throttle: scroll to bottom")
                    }
                }
        }
    }

    private var contentView: some View {
        VStack(spacing: 0) {
            ScrollViewReader { proxy in
                ZStack {
                    if viewModel.messages.isEmpty && sourceType == .AI {
                        if viewModel.messages.isEmpty {
                            VStack {
                                ChatWelcomeIconScreenView()
                                    .padding(.top, .spacing_m)
                                Spacer()
                            }
                        }
                    } else {
                        scrollView(proxy)
                    }
                    if !viewModel.messages.isEmpty {
                        VStack {
                            Spacer()
                            Button(action: {
                                stopScrolling = true
                                /// iOS 18以下，如果直接停了滚动，后面的scrollToBottom会失效，所以延迟一下
                                if #available(iOS 18.0, *) {
                                    withAnimation {
                                        scrollToBottom(proxy, true)
                                    }
                                } else {
                                    DispatchQueue.main.async {
                                        withAnimation {
                                            scrollToBottom(proxy, true)
                                        }
                                    }
                                }
                            }) {
                                toBottomView.padding(.bottom, 20.sfit)
                            }
                            .offset(y: isScrollToBottom ? 50 : 0)
                            .opacity(isScrollToBottom ? 0 : 1)
                        }
                    }
                }
                .padding(.bottom, 16)
                BottomInputView(source: $sourceType,
                                text: $viewModel.text,
                                placeholderText: $placeholderText,
                                state: $viewModel.state,
                                isTextViewFocused: $isTextViewFocused,
                                prompModel: $viewModel.dynamicProblemArray,
                                showPrompView: $viewModel.showDynamicProblem)
                {
                    isShowLocationTips = false
                    viewModel.send(text: viewModel.text)
                    scrollToBottom(proxy)
                } onStop: {
                    viewModel.stopResponding()
                }
                .keyboardAvoidance(.spacing_xxl)
                .environment(\.scrollToBottom) {
                    scrollToBottomThrottle.send((id: bottomID, animated: true))
                }
                .padding(.top, -8)
            }
        }
        .background(
            LinearGradient(
                stops: [
                    Gradient.Stop(color: .white, location: 0.00),
                    Gradient.Stop(color: Color(red: 0.96, green: 0.96, blue: 0.96), location: 0.37),
                    Gradient.Stop(color: Color(red: 0.96, green: 0.96, blue: 0.96), location: 1.00),
                ],
                startPoint: UnitPoint(x: 0.5, y: 0),
                endPoint: UnitPoint(x: 0.5, y: 1)
            )
        )
        .ignoresSafeArea(.container, edges: .bottom)
        .onReceive(locationManager.$status) { status in
            switch status {
            case .notDetermined:
                /// 清空赋值
                break
            case .unauthorized: // 用户取消授权
                if self.locationStatus == nil {
                    // 只有第一次弹窗
                    let altert = SIDialog(title: "定位服务", content: "开启定位后，AI阅读助手会识别你附近的门店，当你附近有店或正在逛店时，会优先推荐门店的中的图书，提升您的逛店体验", true)
                    let cancleAction = SiDialogAction(title: "暂不开启", style: .cancle) {}
                    let comfirmAction = SiDialogAction(title: "开启定位", style: .confirm) {
                        if let url = URL(string: UIApplication.openSettingsURLString), UIApplication.shared.canOpenURL(url) {
                            UIApplication.shared.open(url)
                        }
                    }
                    altert.alertActions = [cancleAction, comfirmAction]
                    altert.showAlert()
                }
            case .failed: // 用户有授权,但定位失败
                break
            case .located: // 定位成功
                isShowLocationTips = false
                break
            default:
                break
            }
//            self.locationStatus = .unauthorized
            withAnimation(.easeInOut(duration: 0.2)) {
                self.locationStatus = status
            }
        }
    }

    private func showPopView(point: CGPoint, message: Message, position: CGFloat) {
        popMessage = message
        popPoint = point
        popPosition = position
        withAnimation {
            isShowPop = true
        }
    }

    private func calculatePopViewPonit(point: CGPoint?, sender: Sender) -> (CGPoint?, CGFloat) {
        let contentSize = UIScreen.main.bounds.size
        // h 78.sfit w 168.sfit
        let width = sender == .user ? 120.sfit : 168.sfit
        var position = width/2.0 - 9.sfit
        if let longPressGesturePonit = point {
            var x: CGFloat = longPressGesturePonit.x
            let top: CGFloat = -topOffset + 30
            let y: CGFloat = sourceType == .AI ? longPressGesturePonit.y - 78.sfit + 30 : max(topOffset - 20, longPressGesturePonit.y - 78.sfit + top) 
            // 16.sfit 内容边距
            if longPressGesturePonit.x + width/2.0 > contentSize.width - 16.sfit {
                if sender == .assistant {
                    x = contentSize.width - width/2.0
                } else {
                    x = contentSize.width - width/2.0 - 16.sfit
                    position = width - .spacing_xs - 18.sfit
                }
            } else if (longPressGesturePonit.x - 16.sfit) - width/2.0 < 0 {
                x = width/2.0 + 16.sfit
            }
            return (CGPoint(x: x, y: y), position)
        }
        return (nil, position)
    }

    /// 回复过程中，用户是否有触摸到屏幕。如果有，暂时停止自动滚动，除非用户主动将屏幕滚到底部。
    @State private var userHasTouchedScreenInCurrentResponse = false

    private func scrollToBottom(_ proxy: ScrollViewProxy, _ force: Bool = false) {
        if viewModel.messages.isEmpty ||
            viewModel.loadingState.isReloading ||
            (isTouching && !force) ||
            (userHasTouchedScreenInCurrentResponse && !force)
        {
            return
        }

        /// 以下代码寰宇解决 iOS滚动期间点击滚动到底的按钮不生效的问题 处理方式，由于测试机csl手机点击历史消息回显，滚到到底部异常，修改滚动方案
//        proxy.scrollTo(bottomID, anchor: .top)
//        proxy.scrollTo(bottomID, anchor: .bottom)
        DispatchQueue.main.asyncAfter(deadline: .now() + 0.1) {
            withAnimation {
                proxy.scrollTo(bottomID, anchor: .bottom)
            }
        }
        logger.debug("scroll to bottom")
    }

    private let bottomID = "bottom"
}

struct ScrollToBottomKey: EnvironmentKey {
    static let defaultValue: (() -> Void)? = nil
}

struct hideKeyboardKey: EnvironmentKey {
    static let defaultValue: ((Bool) -> Void)? = nil
}

extension EnvironmentValues {
    var scrollToBottom: (() -> Void)? {
        get { self[ScrollToBottomKey.self] }
        set { self[ScrollToBottomKey.self] = newValue }
    }
    
    var hideKeyboard: ((Bool) -> Void)? {
        get { self[hideKeyboardKey.self] }
        set { self[hideKeyboardKey.self] = newValue }
    }
    
}

extension Notification.Name {
    static let dismissPopView = Notification.Name("dismissPopView")
    static let promptToLogInAgain = Notification.Name("promptToLogInAgain")
}

#Preview {
    ChatView()
}
