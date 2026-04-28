//
//  KeyboardAvoidance.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import Combine

struct KeyboardAvoidance: ViewModifier {
    
    var basePadding: CGFloat = 0
    
    @State private var keyboardHeight: CGFloat = 0
    @State var cancellables = Set<AnyCancellable>()

    func body(content: Content) -> some View {
        content
            .padding(.bottom, keyboardHeight > 0 ? 0 : basePadding)
            .onAppear(perform: setupKeyboardListeners)
            .onDisappear(perform: removeKeyboardListeners)
    }

    private func setupKeyboardListeners() {
        NotificationCenter.default.publisher(for: UIResponder.keyboardWillShowNotification)
            .compactMap { $0.userInfo?[UIResponder.keyboardFrameEndUserInfoKey] as? CGRect }
            .map { $0.height }
            .sink { height in
                withAnimation(.easeOut(duration: 0.3)) {
                    keyboardHeight = height
                }
            }
            .store(in: &cancellables)

        NotificationCenter.default.publisher(for: UIResponder.keyboardWillHideNotification)
            .map { _ in CGFloat(0) }
            .sink { _ in
                withAnimation(.easeOut(duration: 0.3)) {
                    keyboardHeight = 0
                }
            }
            .store(in: &cancellables)
    }

    private func removeKeyboardListeners() {
        cancellables.removeAll()
    }
}

extension View {
    func keyboardAvoidance(_ basePadding: CGFloat = 0) -> some View {
        self.modifier(KeyboardAvoidance(basePadding: basePadding))
    }
}

public enum KeyboardStatus: Int {
    case willShow
    case didShow
    case willHide
    case didHide
}

// 用于监听键盘状态变化的视图
class KeyboardObserver: ObservableObject {
    @Published var status: KeyboardStatus = .didHide
    private var cancellables = Set<AnyCancellable>()
    
    init() {
        // 监听键盘弹出和收回的通知
        NotificationCenter.default.publisher(for: UIResponder.keyboardDidShowNotification)
            .sink { _ in
                DispatchQueue.main.async {
                    self.status = .didShow
                }
            }
            .store(in: &cancellables)
        
        NotificationCenter.default.publisher(for: UIResponder.keyboardWillShowNotification)
            .sink { _ in
                DispatchQueue.main.async {
                    self.status = .willShow
                }
            }
            .store(in: &cancellables)
        
        NotificationCenter.default.publisher(for: UIResponder.keyboardWillHideNotification)
            .sink { _ in
                DispatchQueue.main.async {
                    self.status = .willHide
                }
            }
            .store(in: &cancellables)
        NotificationCenter.default.publisher(for: UIResponder.keyboardDidHideNotification)
            .sink { _ in
                DispatchQueue.main.async {
                    self.status = .didHide
                }
            }
            .store(in: &cancellables)
    }
}
