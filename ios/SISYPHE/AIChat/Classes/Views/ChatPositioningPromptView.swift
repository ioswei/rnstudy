//
//  ChatPositioningPromptView.swift
//  SISYPHE
//
//  Created by blank on 2025/2/27.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUIKit
import SwiftUI

struct ChatPositioningPromptView: View {
    @Binding var point: CGPoint?
    var dissmissBlock: (() -> Void)?

    var body: some View {
        ZStack {
            ChatArrowView(point: $point)
                .frame(height: 56.sfit + 8.sfit)
            HStack(alignment: .center, spacing: 10.sfit) {
                // 系统字体/body_03_400
                Text("小西会识别附近门店，在你靠近或逛店时优先推荐店内图书 让你畅享逛店体验")
                    .font(Font(UIFont.font_body_03_400()))
                    .foregroundColor(Color(UIColor.color_text_icon_black_2))
                  .frame(maxWidth: .infinity, alignment: .topLeading)
                Button(action: {
                    dissmissBlock?()
                }) {
                    HStack(alignment: .center, spacing: SpacingMacro.spacing_xxs) {
                        Text("我知道了")
                            .font(Font(UIFont.font_label_03_400()))
                          .multilineTextAlignment(.center)
                          .foregroundColor(Color(UIColor.color_text_icon_brand_primary))
                    }
                    .padding(.horizontal, .spacing_s)
                    .padding(.vertical, 0)
                    .frame(height: 24.sfit, alignment: .center)
                    .cornerRadius(SpacingMacro.radius_xs)
                    .overlay(
                      RoundedRectangle(cornerRadius: SpacingMacro.radius_xs)
                        .inset(by: 0.5)
                        .stroke(Color(UIColor.color_line_brand_primary), lineWidth: 1)
                    )
                }
            }
            .padding(.horizontal, SpacingMacro.spacing_s)
            .padding(.vertical, 8.sfit)
            .frame(height: 56.sfit, alignment: .center)
            .cornerRadius(SpacingMacro.radius_m)
        }
    }
}
