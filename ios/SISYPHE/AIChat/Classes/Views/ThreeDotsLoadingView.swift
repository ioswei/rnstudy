//
//  ThreeDotsLoadingView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/21.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import SiSYPHEUIKit

struct ThreeDotsLoadingView: View {
    @State private var opacities: [Double] = [1, 0.3, 0.3]
    
    var body: some View {
        HStack(spacing: 10) {
            ForEach(0..<3, id: \.self) { index in
                Circle()
                    .frame(width: 12, height: 12)
                    .opacity(opacities[index])
                    .animation(
                        Animation.easeInOut(duration: 0.6)
                            .repeatForever()
                            .delay(Double(index) * 0.2),
                        value: opacities[index]
                    )
                    .foregroundColor(Color(.color_line_brand_primary))
            }
        }
        .onAppear {
            startAnimation()
        }
    }
    
    private func startAnimation() {
        Timer.scheduledTimer(withTimeInterval: 0.6, repeats: true) { _ in
            // 让数组的元素轮流变化
            opacities.append(opacities.removeFirst())
        }
    }
}


#Preview {
    ThreeDotsLoadingView()
}
