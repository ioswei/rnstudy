//
//  ChatSuggestionsView.swift
//  SISYPHE
//
//  Created by blank on 2024/11/18.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import SiSYPHEUIKit

struct ChatSuggestionsView: View {
    
    enum Suggestion: Int {
        case bookRecommend
        case storeSearch
        case shortcuts
    }
    
    
    var didSelect: ((Suggestion) -> Void)?
    var body: some View {
        ScrollView(.horizontal, showsIndicators: false) {
            HStack(alignment: .center, spacing: SpacingMacro.spacing_s) {
                ChatBottomItemView(icon: "book_recommend", title: "图书推荐")
                    .onTapGesture {
                        didSelect?(.bookRecommend)
                    }
                ChatBottomItemView(icon: "store_search", title: "门店找书")
                    .onTapGesture {
                        didSelect?(.storeSearch)
                    }
                ChatBottomItemView(icon: "shortcuts", title: "快捷功能")
                    .onTapGesture {
                        didSelect?(.shortcuts)
                    }
            }
            .frame(alignment: .leading)
            .cornerRadius(SpacingMacro.radius_s)
        }
    }
}

struct ChatBottomItemView: View {
    
    var icon: String
    
    var title: String
    
    var body: some View {
        
        HStack(alignment: .center, spacing: SpacingMacro.spacing_xxs) {
            Image(icon)
                .resizable()
                .frame(width: 16.sfit, height: 16.sfit)
            Text(title)
                .font(
                    Font(UIFont.font_label_02_500())
                )
                .multilineTextAlignment(.center)
                .foregroundColor(Color(.color_text_icon_black_2))
        }
        .padding(.horizontal, SpacingMacro.spacing_xs)
        .padding(.vertical, SpacingMacro.spacing_xxs)
        .background(Color(.color_background_white))
        .contentShape(Rectangle())
        .cornerRadius(SpacingMacro.radius_s)
    }
}
