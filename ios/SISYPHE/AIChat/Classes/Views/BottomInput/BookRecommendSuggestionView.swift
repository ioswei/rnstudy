//
//  BookRecommendSuggestionView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/11/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SwiftUI
import SiSYPHEUIKit

struct BookRecommendSuggestionView: View {
    
    private static var bookSuggestions: [String]?
    
    private static var storeSuggestions: [String]?
    
    @State private var suggestions: [String] = []
    
    enum BookRecommendSuggestionType {
        case book
        case store
        var title: String {
            switch self {
            case .book:
                return "图书推荐"
            case .store:
                return "门店找书"
            }
        }
    }
    
    var type: BookRecommendSuggestionType
    var onClickSuggestions: ((String) -> Void)?
    var onClickClose: (() -> Void)?

    var body: some View {
        VStack(alignment: .leading, spacing: 16.sfit) {
            HStack(alignment: .top, spacing: 16.sfit) {
                Text(type.title)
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
            if suggestions.count > 0 {
                VStack(alignment: .leading, spacing: 0) {
                    Text("✨️ 你可以这样问")
                        .font(Font(UIFont.font_label_02_400()))
                        .foregroundColor(Color(.color_text_icon_black_3))
                        .frame(maxWidth: .infinity, alignment: .topLeading)
                    ForEach(suggestions, id: \.self) { suggestion in
                        HStack {
                            Text(suggestion)
                                .font(Font(UIFont.font_label_02_400()))
                                .foregroundColor(Color(.color_text_icon_black_1))
                            Spacer()
                        }
                        .frame(height: 52.sfit)
                        .frame(maxWidth: .infinity)
                        .contentShape(Rectangle())
                        .onTapGesture {
                            onClickSuggestions?(suggestion)
                        }
                        if suggestion != suggestions.last {
                            CustomDivider()
                                .padding(0)
                        }
                    }
                }
                .padding(EdgeInsets(top: SpacingMacro.spacing_s, leading: SpacingMacro.spacing_s, bottom: -4.sfit, trailing: SpacingMacro.spacing_s))
                .frame(maxWidth: .infinity, alignment: .topLeading)
                .background(Color.white)
                .cornerRadius(SpacingMacro.radius_m)
            }
        }
        .frame(maxWidth: .infinity, alignment: .topLeading)
        .onAppear() {
            switch type {
            case .book:
                suggestions = ["《百年孤独》这本书适合什么年龄段的读者？",
                               "有哪些书可以作为《追风筝的人》的替代选择？",
                               "推荐一些关于人工智能的非技术类书籍"]
                getBookQuestion()
            case .store:
                suggestions = [ "《白夜行》这本书在北京的哪些门店有售？",
                                "上海的哪家门店可以找到《百年孤独》？",
                                "深圳，我可以在哪些门店买到《挪威的森林》？"]
                getStoreQuestion()
            }
        }
    }
    
    private func getBookQuestion() {
        if let bookSuggestions = BookRecommendSuggestionView.bookSuggestions {
            suggestions = bookSuggestions
            return
        }
        Task {
            print("get question")
            do {
//                let dataModel = try await ChatAppService.shared.classifyQuestion("3个图书推荐的问题")
//                suggestions = dataModel
//                BookRecommendSuggestionView.bookSuggestions = dataModel
                print("get question succ")
            } catch {
                print("get question fail")
            }
        }
    }
    
    private func getStoreQuestion() {
        if let storeSuggestions = BookRecommendSuggestionView.storeSuggestions {
            suggestions = storeSuggestions
            return
        }
        Task {
            print("get question")
            do {
//                let dataModel = try await ChatAppService.shared.classifyQuestion("3个门店找书问题")
//                suggestions = dataModel
//                BookRecommendSuggestionView.storeSuggestions = dataModel
                print("get question succ")
            } catch {
                print("get question fail")
            }
        }
    }
}

#Preview {
    BookRecommendSuggestionView(type: .book)
}
