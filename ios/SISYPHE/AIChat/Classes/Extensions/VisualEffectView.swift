//
//  VisualEffectView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/10.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import UIKit

struct VisualEffectView: UIViewRepresentable {
    var effect: UIVisualEffect?
    var opacity: Double = 1 // 透明度参数
    func makeUIView(context: UIViewRepresentableContext<Self>) -> UIVisualEffectView { UIVisualEffectView() }
    func updateUIView(_ uiView: UIVisualEffectView, context: UIViewRepresentableContext<Self>) {
        uiView.effect = effect
        uiView.alpha = CGFloat(opacity)  // 设置透明度
    }
}
