//
//  ChatWelcomeScreenView.swift
//  SISYPHE
//
//  Created by blank on 2024/11/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import Kingfisher
import SiSYPHEUIKit
import let SiSYPHEBase.QWidthScreen

struct ChatWelcomeScreenView: View {
    
    var onClickPrompt: ((String) -> Void)?

    var model: UserGuideModel
    
    @State var questions: [DefaultQuestionModel] = []
    
    var body: some View {
        let titleHeight = model.welcomeGreeting.si.heightForComment(font: UIFont.font_body_02_400(), width: QWidthScreen - .spacing_xs * 2 - .spacing_m * 2)
        VStack(alignment: .leading, spacing: .spacing_s) {
            Text(model.welcomeGreeting)
                .font(Font(UIFont.font_body_02_400()))
                .foregroundColor(Color(.color_text_icon_black_1))
                .frame(maxWidth: .infinity, minHeight: titleHeight, maxHeight: .infinity, alignment: .topLeading)
                .padding(.horizontal, .spacing_xs)
            ForEach(0..<questions.count, id: \.self) { index in
                Button(action: {
                    Tracker.track(properties: ["EventType": "Click", "Page": "AI助手", "Component": "AI助手_顶部引导词", "SortNo": "\(index + 1)", "EntityName": questions[index].text])
                    onClickPrompt?(questions[index].text)
                }) {
                    ChatWelcomeScreenItemView(icon: questions[index].icon, title: questions[index].text)
                }
                .padding(.horizontal, .spacing_xs)
                .transition(.move(edge: .bottom).combined(with: .opacity))
            }
        }
        .animation(.default, value: questions)
        .padding(.horizontal, .spacing_m)
        .padding(.bottom, .spacing_m)
        .frame(maxWidth: .infinity, alignment: .topLeading)
        .cornerRadius(.radius_m)
        .onAppear() {
            if ChatViewModel.shared.isRefreshNeeded {
                ChatViewModel.shared.isRefreshNeeded = false
                startDelayedInsertion()
            }
        }
    }
    
    func startDelayedInsertion() {
        Task { @MainActor in
            questions = []
            for item in model.defaultQuestion {
                await addItemWithDelay(item)
            }
        }
    }
    
    func addItemWithDelay(_ item: DefaultQuestionModel) async {
        withAnimation {
            guard questions.count < model.defaultQuestion.count else { return }
            questions.append(item)
        }
        try? await Task.sleep(nanoseconds: 150_000_000)
    }
}

struct ChatWelcomeScreenItemView: View {
    var icon: String
    
    var title: String
    
    var body: some View {
        HStack(alignment: .center, spacing: .spacing_xs) {
            if !icon.isEmpty {
                KFImage(URL(string: icon))
                    .resizable()
                    .aspectRatio(contentMode: .fill)
                    .frame(width: 16.sfit, height: 16.sfit)
                    .clipped()
            }
            Text(title)
                .font(Font(UIFont.font_body_02_400()))
                .foregroundColor(Color(.color_text_icon_black_1))
        }
        .padding(.horizontal, .spacing_s)
        .padding(.vertical, .spacing_xs)
        .background(Color(.color_background_white))
        .cornerRadius(.radius_m)
        .overlay(
            RoundedRectangle(cornerRadius: .radius_m)
                .inset(by: 0.5)
                .stroke(Color(.color_line_gray_2), lineWidth: 1)
        )
    }
}
