//
//  ChatShortcutsView.swift
//  SISYPHE
//
//  Created by blank on 2024/11/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import SiSYPHEUIKit

extension UserIntent.AppFunction {

    var title: String {
        switch self {
        case .memberCode:
            return  "会员码"
        case .rewardPoints:
            return "积分"
        case .cards:
            return "卡包"
        case .order:
            return "订单"
        case .coupon:
            return "优惠券"
        default:
            return ""
        }
    }
    
    var image: UIImage {
        switch self {
        case .memberCode:
            return SIKitIcon(.vip_code)
        case .rewardPoints:
            return SIKitIcon(.points)
        case .cards:
            return SIKitIcon(.card)
        case .order:
            return SIKitIcon(.order)
        case .coupon:
            return SIKitIcon(.coupon)
        default:
            return UIImage()
        }
    }
}

struct ChatShortcutsView: View {
    
    private let functions: [UserIntent.AppFunction] = [
        .memberCode,
        .rewardPoints,
        .cards,
        .order,
        .coupon,
    ]
    
    var onClickSuggestions: ((UserIntent.AppFunction) -> Void)?
    var onClickClose: (() -> Void)?
    private let gridItemLayout = [GridItem.init(.flexible(), spacing: 0, alignment: .center), GridItem.init(.flexible(), spacing: 0, alignment: .center), GridItem.init(.flexible(), spacing: 0, alignment: .center)]
    
    var body: some View {
        VStack(alignment: .leading, spacing: 16.sfit) {
            HStack(alignment: .top, spacing: 16.sfit) {
                Text("快捷功能")
                    .font(Font(UIFont.font_label_02_500()))
                    .multilineTextAlignment(.leading)
                    .foregroundColor(Color(.color_text_icon_black_2))
                Spacer()
                Button(action: {
                    onClickClose?()
                }) {
                    Image(uiImage: SIKitIcon(.close_regular))
                        .foregroundColor(Color(.color_text_icon_black_2))
                        .frame(width: 24.sfit, height: 24.sfit)
                }
            }
            .padding(0)
            .frame(maxWidth: .infinity, alignment: .topLeading)
            VStack(alignment: .leading, spacing: 0) {
                LazyVGrid(columns: [GridItem(.flexible(), spacing: .spacing_s),
                                    GridItem(.flexible(), spacing: .spacing_s),
                                    GridItem(.flexible(), spacing: .spacing_s)],
                          alignment: .leading, spacing: SpacingMacro.spacing_s) {
                    ForEach(0..<functions.count, id: \.self) { index in
                        Button(action: {
                            onClickSuggestions?(functions[index])
                        }) {
                            ChatShortcutsItemView(icon: functions[index].image, title: functions[index].title)
                        }
                        .frame(height: 36.sfit)
                    }
                }
            }
            .frame(maxWidth: .infinity, alignment: .topLeading)
        }
        .frame(maxWidth: .infinity, alignment: .topLeading)
    }
}


struct ChatShortcutsItemView: View {
    
    var icon: UIImage
    
    var title: String
    
    var body: some View {
        
        HStack(alignment: .center, spacing: .spacing_xxs) {
            Image(uiImage: icon)
                .resizable()
                .frame(width: 20.sfit, height: 20.sfit)
            Text(title)
                .font(
                    Font(UIFont.font_label_02_500())
                )
                .foregroundColor(Color(.color_text_icon_black_1))
        }
        .padding(.horizontal, .spacing_s)
        .padding(.vertical, .spacing_xs)
        .frame(maxWidth: .infinity, alignment: .leading)
        .background(Color(.color_background_white))
        .cornerRadius(SpacingMacro.radius_s)
        .overlay(
            RoundedRectangle(cornerRadius: .radius_s)
                .inset(by: 0.5)
                .stroke(Color(.color_line_gray_2), lineWidth: 1)
        )
    }
}
