//
//  ChatReloadingView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/27.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import Lottie

struct ChatReloadingView: View {
    var body: some View {
        VStack {
            Color.clear
                .frame(height: 200)
            LottieView(animation: LottieAnimation.named("ai_loading"))
                .looping()
                .resizable()
                .frame(width: 48, height: 48)
            Spacer()
        }
        .frame(maxWidth: .infinity, maxHeight: .infinity)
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
    }
}

#Preview {
    ChatReloadingView()
}
