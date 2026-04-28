//
//  ChatWelcomeIconScreenView.swift
//  SISYPHE
//
//  Created by blank on 2025/2/26.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import SiSYPHEUIKit

struct ChatWelcomeIconScreenView: View {
    
    /// 键盘监听
    @ObservedObject private var keyboardObserver = KeyboardObserver()
    
    @State private var iconWidth: CGFloat = 68.sfit
    
    @State private var topSpace: CGFloat = 240.sfit
    
    @State private var status: KeyboardStatus = .didHide
    
    var body: some View {
        ZStack {
            VStack(alignment: .center, spacing: 0) {
                HStack(alignment: .center, spacing: 0) {
                    Image("welcome_icon")
                        .resizable()
                        .frame(width: iconWidth, height: iconWidth)
                }
                .padding(.bottom, 13.sfit)
                // 系统字体/title_02_500
                Text("我是西西弗AI助手 小西")
                    .font(
                        Font(UIFont.font_title_02_500())
                    )
                    .foregroundColor(Color(.color_text_icon_black_1))
                // 系统字体/label_02_400
                Text("需要图书推荐或门店找书？快来问我吧～")
                    .font(
                        Font(UIFont.font_label_02_400())
                    )
                    .foregroundColor(Color(.color_text_icon_black_4))
            }
            .padding(0)
        }
//        .background(
//            GeometryReader { geometry in
//                Color.clear.onAppear {
//                }.onChange(of: keyboardObserver.status) { _ in
//                    if (keyboardObserver.status == .willShow || keyboardObserver.status == .didShow) && iconWidth == 48.sfit {
//                        return
//                    } else if (keyboardObserver.status == .willHide || keyboardObserver.status == .didHide) && iconWidth == 68.sfit {
//                        return
//                    }
//                    withAnimation(.easeOut(duration: 0.2)) {
//                        if keyboardObserver.status == .willShow || keyboardObserver.status == .didShow {
//                            iconWidth = 48.sfit
//                            topSpace = 0.sfit
//                        } else {
//                            iconWidth = 68.sfit
//                            topSpace = 240.sfit
//                        }
//                    }
//                }
//            }
//        )
        .padding(.top, topSpace)
        .frame(maxWidth: .infinity)
        .onAppear() {
            if ChatViewModel.shared.isRefreshNeeded {
                ChatViewModel.shared.isRefreshNeeded = false
            }
        }
        .onReceive(NotificationCenter.default.publisher(for: UIResponder.keyboardWillShowNotification)) { notification in
            status = .willShow
            update()
        }
        .onReceive(NotificationCenter.default.publisher(for: UIResponder.keyboardDidShowNotification)) { notification in
            status = .didShow
            update()
        }
        .onReceive(NotificationCenter.default.publisher(for: UIResponder.keyboardWillHideNotification)) { notification in
            status = .willHide
            update()
        }
        .onReceive(NotificationCenter.default.publisher(for: UIResponder.keyboardDidHideNotification)) { notification in
            status = .didHide
            update()
        }
    }
    
    private func update() {
        if (status == .willShow || status == .didShow) && iconWidth == 48.sfit {
            return
        } else if (status == .willHide || status == .didHide) && iconWidth == 68.sfit {
            return
        }
        withAnimation(.easeOut(duration: 0.2)) {
            if status == .willShow || status == .didShow {
                iconWidth = 48.sfit
                topSpace = 0.sfit
            } else {
                iconWidth = 68.sfit
                topSpace = 240.sfit
            }
        }
    }
}
