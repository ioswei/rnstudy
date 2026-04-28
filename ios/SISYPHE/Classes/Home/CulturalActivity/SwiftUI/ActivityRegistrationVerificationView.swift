//
//  ActivityRegistrationVerificationView.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/6/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import SwiftUI
import SiSYPHEUIKit

/// 活动报名验证
struct ActivityRegistrationVerificationView: View {
    
    
    @EnvironmentObject var actionSheetStates: ActionSheetStates
    
    /// 问题列表
    @State var questions: [ActivityRegistrationVerificationQuestion] = []
    
    
    var submitAnswersHandler: ((_ parameters: [[String: Any]], _ completion: ((Bool) -> Void)?) -> Void)?
    
    ///Timer，倒计时三秒，设置标题为“请等待n秒后提交”
    @State var runCount = 4
    let timer = Timer.publish(every: 1, on: .main, in: .common).autoconnect()

    
    var body: some View {
        ScrollView {
            VStack {
                ForEach(0..<questions.count, id: \.self) { index in
                    QuestionView(question: $questions[index], index: index)
                        .padding(.bottom, SpacingMacro.spacing_xl)
                }
            }
            .padding(.horizontal, SpacingMacro.spacing_m)
        }
        .onAppear() {
            actionSheetStates.shouldDismiss = false
        }
        .onChange(of: questions) { value in
            actionSheetStates.isConfirmButtonEnabled = value.all(matching: {
                $0.isAnswered
            }) && runCount == 4
        }
        .onReceive(actionSheetStates.$isSubmitting) { isSubmitting in
            if isSubmitting {
                submitAnswersHandler?(questions.map { $0.answerDic }, { success in
                    if success {
                        actionSheetStates.shouldDismiss = true
                        actionSheetStates.dimissActionSheet?()
                    } else {
                        actionSheetStates.isConfirmButtonEnabled = false
                        runCount = 3
                        actionSheetStates.confirmButtonTitle = "请等待 \(runCount)s 后提交"
                    }
                })
            }
        }
        .onReceive(timer, perform: { _ in
            if runCount == 4 {
                return
            }
            
            if runCount == 0 {
                runCount = 4
                actionSheetStates.isConfirmButtonEnabled = true
                actionSheetStates.confirmButtonTitle = "提交"
                return
            }
            
            runCount -= 1
            actionSheetStates.confirmButtonTitle = "请等待 \(runCount)s 后提交"
        })
        
    }
    
    
    /// 问题视图
    struct QuestionView: View {
        @Binding var question: ActivityRegistrationVerificationQuestion
        var index: Int
        var body: some View {
            VStack {
                HStack {
                    if question.required {
                        Image("question_required")
                          .foregroundColor(Color(.color_text_icon_brand_tertiary))
                          .padding(.trailing, SpacingMacro.spacing_xxs)
                    }
                    Text("\(index+1).")
                        .font(Font.custom("PingFang SC", size: 14))
                        .foregroundColor(Color(.color_text_icon_black_1))
                    HStack(alignment: .center, spacing: 10) {
                        Text(question.questionType.description)
                            .font(Font.custom("PingFang SC", size: 12))
                            .multilineTextAlignment(.center)
                            .foregroundColor(Color(.color_text_icon_black_1))
                    }
                    .padding(.horizontal, SpacingMacro.spacing_xxs)
                    .padding(.vertical, 0)
                    .background(Color(.color_background_gray_2))
                    .cornerRadius(SpacingMacro.spacing_xxxs)
                    
                    Text(question.questionTitle)
                        .font(
                            Font.custom("PingFang SC", size: 14)
                                .weight(.medium)
                        )
                        .foregroundColor(Color(.color_text_icon_black_1))
                    Spacer()
                }
                switch question.questionType {
                case .single, .multiple:
                    optionsView
                case .subjective:
                    subjectView($question.answer)
                }
            }
        }
        
        /// 选项视图
        var optionsView: some View {
            VStack(alignment: .leading, spacing: SpacingMacro.spacing_s) {
                ForEach(0..<question.questionContentList.count, id: \.self) { index in
                    let content = question.questionContentList[index]
                    HStack(alignment: .top, spacing: SpacingMacro.spacing_xs) {
                        HStack(alignment: .center, spacing: 10) {
                            if content.isSelect {
                                Image(systemName: "checkmark.circle.fill")
                                    .foregroundColor(Color(.color_background_brand_primary_6))
                                    .frame(width: 16, height: 16)
                            } else {
                                Image(systemName: "circle")
                                    .foregroundColor(Color(.color_text_icon_black_4))
                                    .frame(width: 16, height: 16)
                            }
                        }
                        .padding(.horizontal, 0)
                        .padding(.vertical, 2)
                        Text(content.contentItemValue)
                            .font(Font.custom("PingFang SC", size: 14))
                            .foregroundColor(Color(.color_text_icon_black_1))
                        Spacer()
                    }
                    .padding(0)
                    .contentShape(Rectangle())
                    .onTapGesture {
                        if question.questionType == .single {
                            let isSelect = question.questionContentList[index].isSelect
                            for i in 0..<question.questionContentList.count {
                                question.questionContentList[i].isSelect = false
                            }
                            question.questionContentList[index].isSelect = !isSelect
                        } else {
                            question.questionContentList[index].isSelect.toggle()
                        }
                    }
                }
            }
            .padding(0)
        }
        
        
        /// 主观题视图
        func subjectView(_ text: Binding<String>) -> some View {
            VStack(alignment: .leading, spacing: SpacingMacro.spacing_s) {
                TextEditor(text: text)
                    .font(Font.custom("PingFang SC", size: 14))
                    .foregroundColor(Color(.color_text_icon_black_1))
                    .frame(minHeight: 100)
                    .background(Color(.color_background_gray_2))
                    .cornerRadius(SpacingMacro.spacing_xxxs)
                    .border(Color(.color_background_gray_2), width: 1)
            }
            .padding(0)
            .frame(maxWidth: .infinity, alignment: .topLeading)
        }
    }
    
}

extension ActivityRegistrationVerificationQuestion {
    static var mockQuestions: [ActivityRegistrationVerificationQuestion] {
#if DEBUG
        return [
            ActivityRegistrationVerificationQuestion(questionContentList: [
                QuestionContent(contentItemId: "1", contentItemValue: "1"),
                QuestionContent(contentItemId: "2", contentItemValue: "1"),
                QuestionContent(contentItemId: "3", contentItemValue: "1"),
            ], questionId: "1", questionTitle: "这是一个问题", questionType: .single, required: true),
            ActivityRegistrationVerificationQuestion(questionContentList: [QuestionContent(contentItemId: "2", contentItemValue: "2")], questionId: "2", questionTitle: "问题2", questionType: .single, required: true),
            ActivityRegistrationVerificationQuestion(questionContentList: [QuestionContent(contentItemId: "3", contentItemValue: "3")], questionId: "3", questionTitle: "问题3", questionType: .multiple, required: false),
            ActivityRegistrationVerificationQuestion(questionContentList: [QuestionContent(contentItemId: "4", contentItemValue: "4")], questionId: "4", questionTitle: "问题4", questionType: .multiple, required: true),
            ActivityRegistrationVerificationQuestion(questionContentList: [QuestionContent(contentItemId: "5", contentItemValue: "5")], questionId: "5", questionTitle: "问题5", questionType: .subjective, required: false),
            ActivityRegistrationVerificationQuestion(questionContentList: [QuestionContent(contentItemId: "6", contentItemValue: "6")], questionId: "6", questionTitle: "问题6", questionType: .subjective, required: false),
            ActivityRegistrationVerificationQuestion(questionContentList: [QuestionContent(contentItemId: "7", contentItemValue: "7")], questionId: "7", questionTitle: "问题7", questionType: .single, required: true),
            ActivityRegistrationVerificationQuestion(questionContentList: [QuestionContent(contentItemId: "8", contentItemValue: "8")], questionId: "8", questionTitle: "问题8", questionType: .multiple, required: true),
            ActivityRegistrationVerificationQuestion(questionContentList: [QuestionContent(contentItemId: "9", contentItemValue: "9")], questionId: "9", questionTitle: "问题9", questionType: .single, required: false),
            ActivityRegistrationVerificationQuestion(questionContentList: [QuestionContent(contentItemId: "10", contentItemValue: "10")], questionId: "10", questionTitle: "问题10", questionType: .multiple, required: false)
        ]
        
#endif
        return []
    }
}

#Preview {
    ActivityRegistrationVerificationView(questions: ActivityRegistrationVerificationQuestion.mockQuestions)
        .environmentObject(ActionSheetStates())
}
