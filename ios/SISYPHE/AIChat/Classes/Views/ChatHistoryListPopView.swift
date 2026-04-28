//
//  ChatHistoryListPopView.swift
//  SISYPHE
//
//  Created by blank on 2024/12/3.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI

struct ChatHistoryListPopView: View {
    
    var item: HistoryListModel
    @Binding var isShowing: Bool

    var deleteBlock: ((HistoryListModel) -> Void)?
    
    var body: some View {
        VStack(spacing: 0) {
            HStack(alignment: .center, spacing: .spacing_m) {
                Button(action: {
//                    withAnimation {
                        isShowing = false
                        deleteBlock?(item)
//                    }
                }) {
                    MessagePopItemView(icon: UIImage(named: "ai_trash_line")?.withTintColor(.color_text_icon_white_1) ?? UIImage(), title: "删除")
                }
            }
            .padding(.horizontal, .spacing_m)
            .padding(.vertical, .spacing_s)
            .frame(alignment: .leading)
            .background(Color(red: 0.13, green: 0.13, blue: 0.13))
            .cornerRadius(.radius_m)
            Image("ai_pop_bottom")
                .resizable()
                .frame(width: 18.sfit, height: 12.sfit)
        }
        .frame(width: 80.sfit)
    }
}
