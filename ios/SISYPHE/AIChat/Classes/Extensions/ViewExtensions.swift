//
//  ViewExtensions.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI


let lightFeedbackImpactor = UIImpactFeedbackGenerator(style: .light)
let mediumFeedbackImpactor = UIImpactFeedbackGenerator(style: .medium)
let heavyFeedbackImpactor = UIImpactFeedbackGenerator(style: .heavy)
let softFeedbackImpactor = UIImpactFeedbackGenerator(style: .soft)
let rigidFeedbackImpactor = UIImpactFeedbackGenerator(style: .rigid)
let selectionFeedbackImpactor = UISelectionFeedbackGenerator()

extension View {
    
    func cornerRadius(_ radius: CGFloat, corners: UIRectCorner) -> some View {
        clipShape(RoundedCorner(radius: radius, corners: corners))
    }

    @ViewBuilder
    func materialBackground(on condition: Bool = true) -> some View {
        if condition {
            if #available(iOS 15.0, *) {
                self.background(.ultraThinMaterial)
            } else {
                background(
                    VisualEffectView(effect: UIBlurEffect(style: .systemUltraThinMaterialLight))
                        .ignoresSafeArea()
                )
            }
        } else {
            self
        }
    }

    func `if`<Content: View>(
        _ condition: Bool,
        transform: (Self) -> Content
    ) -> some View {
        if condition {
            return AnyView(transform(self))
        } else {
            return AnyView(self)
        }
    }
}

struct RoundedCorner: Shape {
    let radius: CGFloat
    let corners: UIRectCorner

    init(radius: CGFloat = .infinity, corners: UIRectCorner = .allCorners) {
        self.radius = radius
        self.corners = corners
    }

    func path(in rect: CGRect) -> Path {
        let path = UIBezierPath(roundedRect: rect, byRoundingCorners: corners, cornerRadii: CGSize(width: radius, height: radius))
        return Path(path.cgPath)
    }
}

public extension View {
    func onFirstAppear(_ action: @escaping () -> (), _ onAppearAction: (() -> Void)? = nil) -> some View {
        modifier(FirstAppear(action: action, onAppearAction: onAppearAction))
    }
}

private struct FirstAppear: ViewModifier {
    let action: () -> ()
    let onAppearAction: (() -> Void)?

    @State private var hasAppeared = false
    
    func body(content: Content) -> some View {
        content.onAppear {
            onAppearAction?()
            guard !hasAppeared else { return }
            hasAppeared = true
            action()
        }
    }
}
