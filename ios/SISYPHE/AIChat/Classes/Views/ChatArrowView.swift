//
//  ChatArrowView.swift
//  SISYPHE
//
//  Created by blank on 2025/2/27.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import SwiftUI

struct ChatArrowView: View {
    
    /// 起始位置
    @Binding var point: CGPoint?

    /// 箭头宽度
    @State private var arrowWidth: CGFloat = 16.sfit
    
    /// 箭头高度
    @State private var arrowHeight: CGFloat = 8.sfit
    
    /// 圆角
    @State private var cornerRadius = SpacingMacro.radius_m
    
    var body: some View {
        VStack {
            ZStack {
                // 圆角矩形背景
                RoundedRectangle(cornerRadius: cornerRadius)
                    .fill(Color.white)
                    .shadow(color: Color(red: 0, green: 0, blue: 0).opacity(0.1), radius: 8, x: 2, y: 2) // 添加阴影
                // 上箭头
                Path { path in
                    // 箭头的底边中心位置
                    let startX = point?.x ?? 0.0
                    let startY = 0.0
                    
                    // 箭头的三角形部分
                    path.move(to: CGPoint(x: startX, y: startY + arrowHeight + 1)) // 左侧
                    path.addLine(to: CGPoint(x: startX + arrowWidth, y: startY + arrowHeight + 1)) // 右侧
                    path.addLine(to: CGPoint(x: startX + arrowWidth/2.0, y: startY)) // 顶端
                    path.closeSubpath()
                }
                .fill(Color.white) // 箭头颜色
                .offset(y: -arrowHeight) // 调整箭头位置
            }
        }
    }
}

struct ChatArrowView_Previews: PreviewProvider {
    static var previews: some View {
        ChatArrowView(point: .constant(.zero))
    }
}

