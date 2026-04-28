//
//  ChatNavigationView.swift
//  SISYPHE
//
//  Created by blank on 2024/11/18.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import SiSYPHEUIKit
import let SiSYPHEBase.QHeightStatus
import let SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightNavigation
import let SiSYPHEBase.QWidthScreen
import class SiSYPHEBase.NSObject

import CoreLocation

struct ChatNavigationView: View {
    
    /// 打开来源
    @State var sourceType: ChatSourceType = .AI
    
    /// 定位状态
    @Binding var locationStatus: LocationManager.Status?
    
    /// 定位
    var locationManager: LocationManager
    
    /// 当前坐标
    @Binding var currentStation: Station?
    
    /// 附近坐标
    @Binding var nearStations: [Station]?
    
    @StateObject var chatViewModel: ChatViewModel = .shared
    
    @StateObject var conversationManager: ConversationManager = .shared
    
    @State private var oldCoor: CLLocationCoordinate2D = CLLocationCoordinate2D(latitude: 0, longitude: 0)
    
    @State private var isSignIn: Bool = false
    //    /// 底部显示的字重
    //    @State private var bottomFont = Font(UIFont.font_label_02_400())
    
    /// 显示收起状态
    @State private var isContract: Bool = true
    
    /// 开启定位按钮位置
    @Binding var locationButtonPoint: CGPoint?
    
    @Binding var isTextViewFocused: Bool
    
    private var logView: some View {
        Image("ai_cion")
            .resizable()
            .scaledToFit()
    }
    
    private var topView: some View {
        Text("西西弗AI助手小西")
            .font(
                Font( UIFont.font_title_04_500())
            )
            .foregroundColor(Color(.color_text_icon_black_1))
    }
    
    private var bottomView: some View {
        Button(action: {
            isTextViewFocused = false
            selectStation()
        }) {
            HStack(alignment: .center, spacing: 4) {
                if let locationStatus = locationStatus {
                    if locationStatus == .unauthorized || locationStatus == .notDetermined {
                        Text("授权位置，发现附近西西弗")
                            .font(bottomFont())
                            .foregroundColor(Color(.color_text_icon_black_2))
                            .alignmentGuide(.leading) { d in
                                d[.leading] // 保持左对齐
                            }
                            .alignmentGuide(.bottom) { d in
                                d[.top] // 保持底部对齐
                            }
                            .animation(.easeInOut(duration: 0.3), value: isContract) // 添加动画
                        Button(action: {
                            if let url = URL(string: UIApplication.openSettingsURLString), UIApplication.shared.canOpenURL(url) {
                                UIApplication.shared.open(url)
                            }
                        }) {
                            Text("开启定位")
                                .font(bottomFont())
                                .foregroundColor(Color(.color_text_icon_brand_primary))
                                .padding(0)
                                .alignmentGuide(.leading) { d in
                                    d[.leading] // 保持左对齐
                                }
                                .alignmentGuide(.bottom) { d in
                                    d[.top] // 保持底部对齐
                                }
                                .animation(.easeInOut(duration: 0.3), value: isContract) // 添加动画
                                .background(GeometryReader { geometry in
                                    Color.clear
                                        .onAppear {
                                            // 获取按钮的位置
                                            let buttonFrame = geometry.frame(in: .global)
                                            locationButtonPoint = CGPointMake(buttonFrame.origin.x, buttonFrame.origin.y)
                                            print("Button Position 屏幕坐标: \(buttonFrame.origin)")
                                        }
                                        .onChange(of: geometry.frame(in: .global)) { newFrame in
                                            // 当位置发生变化时，更新坐标
                                            locationButtonPoint = CGPointMake(newFrame.origin.x, newFrame.origin.y)
                                            print("Button Position 屏幕坐标: 变更\(newFrame.origin)")
                                        }
                                })
                        }
                    } else if locationStatus == .failed {
                        Text("定位失败，需重新获取位置")
                            .font(bottomFont())
                            .foregroundColor(Color(.color_text_icon_black_2))
                            .alignmentGuide(.leading) { d in
                                d[.leading] // 保持左对齐
                            }
                            .alignmentGuide(.bottom) { d in
                                d[.top] // 保持底部对齐
                            }
                            .animation(.easeInOut(duration: 0.3), value: isContract) // 添加动画
                        Button(action: {
                            locationManager.start()
                        }) {
                            Text("重启定位")
                                .font(bottomFont())
                                .foregroundColor(Color(.color_text_icon_brand_primary))
                                .padding(0)
                                .alignmentGuide(.leading) { d in
                                    d[.leading] // 保持左对齐
                                }
                                .alignmentGuide(.bottom) { d in
                                    d[.top] // 保持底部对齐
                                }
                                .animation(.easeInOut(duration: 0.3), value: isContract) // 添加动画
                                .background(GeometryReader { geometry in
                                    Color.clear
                                        .onAppear {
                                            // 获取按钮的位置
                                            let buttonFrame = geometry.frame(in: .global)
                                            locationButtonPoint = CGPointMake(buttonFrame.origin.x, buttonFrame.origin.y)
                                            print("Button Position 屏幕坐标: \(buttonFrame.origin)")
                                        }
                                        .onChange(of: geometry.frame(in: .global)) { newFrame in
                                            // 当位置发生变化时，更新坐标
                                            locationButtonPoint = CGPointMake(newFrame.origin.x, newFrame.origin.y)
                                            print("Button Position 屏幕坐标: 变更\(newFrame.origin)")
                                        }
                                })
                        }
                    } else if locationStatus == .located {
                        Text(currentStation?.showName ?? "获取门店中...")
                            .font(bottomFont())
                            .foregroundColor(Color(.color_text_icon_black_2))
                            .alignmentGuide(.leading) { d in
                                d[.leading] // 保持左对齐
                            }
                            .alignmentGuide(.bottom) { d in
                                d[.top] // 保持底部对齐
                            }
                            .animation(.easeInOut(duration: 0.3), value: isContract) // 添加动画
                        Image(uiImage: SIKitIcon(.chevron_down).si.imageWithTintColor(color: UIColor.color_text_icon_black_2))
                            .resizable()
                            .frame(width: 12, height: 12)
                    }
                }
            }
            //            .frame(height: chatViewModel.showDynamicProblem ? 44 : 20)
            .padding(0)
        }
    }
    
    var body: some View {
        
        HStack(alignment: .center, spacing: 8) {
            Button(action: {
                UIViewController.getCurrentVC()?.dismiss(animated: true, completion: nil)
                ChatViewModel.shared.startNewConversation()
            }) {
                Image(uiImage: SIKitIcon(.close_regular).si.imageWithTintColor(color: UIColor.color_text_icon_black_2))
                    .resizable()
                    .frame(width: 24, height: 24)
            }
            
            if sourceType == .AI {
                HStack {
                    logView
                        .scaleEffect(isContract ? 0.0 : 1.0)
                        .opacity(isContract ? 0 : 1)
                        .frame(width: isContract ? 0.0 : 28, height: isContract ? 0.0 : 28)
                        .animation(.easeInOut(duration: 0.3), value: isContract) // 添加动画
                        .id("ChatNavigationViewLog")
                    VStack(alignment: .leading, spacing: 0) {
                        topView
                            .scaleEffect(isContract ? 0.9 : 1.0)
                            .opacity(isContract ? 0 : 1)
                            .offset(x: isContract ? -10 : 0, y: isContract ? 15 : 0)
                            .frame(height: isContract ? 0.0 : UIFont.font_title_04_500().slineHeight)
                            .animation(.easeInOut(duration: 0.3), value: isContract)
                            .id("ChatNavigationViewTop")
                        bottomView
                            .id("ChatNavigationViewBottom")
                        
                    }
                    Spacer()
                }
            } else {
                HStack {
                    Spacer()
                    Image("ai_cion")
                        .resizable()
                        .scaledToFit()
                        .frame(width: 24, height: 24)
                    Text("西西弗AI助手小西")
                        .font(
                            Font( UIFont.font_title_04_500())
                        )
                        .foregroundColor(Color(.color_text_icon_black_1))
                    Spacer()
                }
            }
            
            Spacer(minLength: 0)
            
            if sourceType == .AI {
                HStack(alignment: .center, spacing: 16) {
                    
                    if chatViewModel.messages.count > 0 {
                        Button(action: {
                            withAnimation {
                                ChatViewModel.shared.startNewConversation()
                            }
                            
                        }) {
                            Image("newcomment_default")
                                .resizable()
                                .scaledToFit()
                                .frame(width: 24, height: 24)
                        }
                        .disabled(chatViewModel.state.isResponding)
                    }
                    if isSignIn {
                        NavigationLink(destination: ChatHistoryListView(isCanNewChat: chatViewModel.messages.count > 0)) {
                            //                    if !conversationManager.conversations.isEmpty {
                            Image(uiImage: UIImage.kitIcon(.hamburger))
                                .renderingMode(.template)
                                .resizable()
                                .scaledToFit()
                                .foregroundColor(Color(.color_text_icon_black_2))
                                .frame(width: 24, height: 24)
                            //                    }
                        }
                        .disabled(chatViewModel.state.isResponding)
                    }
                }
                .padding(0)
            }
        }
        .padding(.horizontal, 16)
        .frame(width: QWidthScreen, height: QHeightNavigation, alignment: .center)
        .onReceive(NotificationCenter.default.publisher(for: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name)) { _ in
            isSignIn = true
        }
        .onReceive(NotificationCenter.default.publisher(for: SiSYPHEAuth.UserCenterNotificationKey.userLogout.name)) { _ in
            isSignIn = false
        }
        .onReceive(chatViewModel.$showDynamicProblem) { newValue in
            if (newValue && isContract) || (!newValue && !isContract) {
                return
            }
            withAnimation(.easeInOut(duration: 0.3)) {
                isContract = newValue
            }
        }
        .onReceive(locationManager.$status) { state in
            if state == .located, oldCoor.latitude != locationManager.latitude && oldCoor.longitude != locationManager.longitude {
                oldCoor = CLLocationCoordinate2D(latitude: locationManager.latitude, longitude: locationManager.longitude)
                Task {
                    let stations = try await commonService.fetchNearByStation(glongitude: locationManager.longitude, glatitude: locationManager.latitude)
                    nearStations = stations
                    if stations.count > 1 {
                        currentStation = stations[safe: 1]
                    } else {
                        currentStation = stations.first
                    }
                    ChatAppService.shared.locationManager = locationManager
                    if sourceType == .AI {
                        ChatAppService.shared.currentStation = currentStation
                    }
                }
            }
        }
        .onAppear() {
            isSignIn = SiSYPHEAuth.isSignIn
        }
    }
    
    private func bottomFont() ->Font {
        return isContract ? Font(UIFont.font_label_02_400()) : Font(UIFont.font_label_03_400())
    }
    
    private func selectStation() {
        Tracker.track(properties: ["EventType": "Click", "Page": "AI助手", "Component": "AI助手_顶部切换门店"])
        if let current = currentStation, let stations = nearStations {
            Task {
                let data = try await commonService.selectStationSheet(current, stations, ChatAppService.shared.intelligentRecom)
                currentStation = data.0
                ChatAppService.shared.currentStation = data.0
                ChatAppService.shared.intelligentRecom = data.1
            }
        }
    }
}

struct SizePreferenceKey: PreferenceKey {
    static var defaultValue: CGSize = .zero
    static func reduce(value: inout CGSize, nextValue: () -> CGSize) {
        value = nextValue()
    }
}

@available(iOS 17.0, *)
#Preview {
    ChatNavigationView(locationStatus: .constant(.failed),
                       locationManager: LocationManager(),
                       currentStation: .constant(Station(from: Data())),
                       nearStations: .constant(nil),
                       locationButtonPoint: .constant(.zero),
                       isTextViewFocused: .constant(false))
}
