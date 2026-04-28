//
//  LogOnView.swift
//  AIChat
//
//  Created by blank on 2024/11/14.
//

import SwiftUI
import SiSYPHEUIKit

struct LogOnView: View {
    var body: some View {
        ZStack {
            VStack {
                Text("亲爱的西西弗用户，你还没有登录，登录后，小西会更好的服务你")
                    .font(Font(UIFont.font_body_02_400()))
                    .foregroundColor(Color(.color_text_icon_black_2))
                Button(action: {
                    userService.navigateToLogOn()
                }) {
                    HStack(alignment: .center, spacing: .spacing_xs) {
                        Text("点击登录")
                            .font(Font(UIFont.font_label_02_400()))
                            .multilineTextAlignment(.center)
                            .foregroundColor(Color(.color_text_icon_brand_primary))
                            .padding(.vertical, 6.sfit)
                    }
                    .padding(.horizontal, .spacing_m)
                    .padding(.vertical, 0)
                    .frame(maxWidth: .infinity, alignment: .center)
                    .cornerRadius(.radius_s)
                    .overlay(
                        RoundedRectangle(cornerRadius: .radius_s)
                            .inset(by: 0.5)
                            .stroke(Color(.color_line_brand_primary), lineWidth: 1)
                    )
                }
            }
            .padding(.bottom, 8)
            .background(Color(.color_background_white))
            .logOnbubbleStyle()
        }
        .padding(.horizontal, .spacing_m)
        .padding(.top, 1)
    }
}
