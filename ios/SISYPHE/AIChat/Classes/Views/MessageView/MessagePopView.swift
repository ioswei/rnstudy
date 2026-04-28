//
//  MessagePopView.swift
//  SISYPHE
//
//  Created by blank on 2024/11/27.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit
import SwiftUI

struct MessagePopView: View {
    
    var message: Message
    var popPosition: CGFloat = 0.0
    
    @Binding var isShowing: Bool
    
    var body: some View {
        VStack(spacing: 0) {
            HStack(alignment: .center, spacing: .spacing_m) {
                Button(action: {
                    withAnimation {
                        isShowing = false
                        UIPasteboard.general.string = message.content
                        SIToast.makeToast("复制成功！", .success)
                    }
                }) {
                    MessagePopItemView(icon: SIKitIcon(.copy).si.imageWithTintColor(color: .color_text_icon_white_1), title: "复制")
                }
                if message.sender != .user {
                    Button(action: {
                        withAnimation {
                            isShowing = false
                            commonService.displayReportSheet(message.content) {
                            }
                        }
                    }) {
                        MessagePopItemView(icon: SIKitIcon(.report).si.imageWithTintColor(color: .color_text_icon_white_1), title: "举报")
                    }
                }
                Button(action: {
                    withAnimation {
                        isShowing = false
                        if let index = ChatViewModel.shared.messages.firstIndex(where: { $0.id == message.id }) {
                            ChatViewModel.shared.messages.remove(at: index)
                        }
                        ChatViewModel.shared.removeMessage(by: message.id)
                    }
                }) {
                    MessagePopItemView(icon: UIImage(named: "ai_trash_line")?.withTintColor(.color_text_icon_white_1) ?? UIImage(), title: "删除")
                }
            }
            .padding(.horizontal, .spacing_m)
            .padding(.vertical, .spacing_s)
            .frame(alignment: .leading)
            .background(Color(red: 0.13, green: 0.13, blue: 0.13))
            .cornerRadius(.radius_m)
            HStack(alignment: .top, spacing: 0) {
                Color.clear
                    .frame(width: popPosition)
                Image("ai_pop_bottom")
                    .resizable()
                    .frame(width: 18.sfit, height: 12.sfit)
            }
            .frame(maxWidth: .infinity, maxHeight: 12.sfit, alignment: .leading)
            .padding(0)
        }
        .frame(width: message.sender == .user ? 120.sfit : 168.sfit)
    }
}

struct MessagePopItemView: View {
    var icon: UIImage
    
    var title: String
    
    var body: some View {
        VStack(alignment: .center, spacing: .spacing_xxs) {
            Image(uiImage: icon)
                .resizable()
                .frame(width: 20.sfit, height: 20.sfit)
            Text(title)
                .font(Font(UIFont.font_label_03_400()))
                .foregroundColor(Color(.color_text_icon_white_1))
                .frame(height: 18.sfit)
        }
        .padding(0)
        .frame(maxWidth: .infinity, alignment: .top)
    }
}

#Preview {
    MessagePopView(message: Message(sender: .user, content: "", time: Date()), isShowing: .constant(true))
}
