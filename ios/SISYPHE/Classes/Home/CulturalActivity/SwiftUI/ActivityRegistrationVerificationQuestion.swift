//
//  ActivityRegistrationVerificationQuestion.swift
//
//
//  Created by LuoHuanyu on 2024/6/24.
//

import Foundation

//{
//    "questionContentList": [
//        {
//            "contentItemId": "",
//            "contentItemValue": ""
//        },
//        {
//            "contentItemId": "",
//            "contentItemValue": ""
//        },
//        {
//            "contentItemId": "",
//            "contentItemValue": ""
//        },
//    ],
//    "questionId": "",
//    "questionTitle": "",
//    "questionType": "",
//    "required": true
//}
/// 活动报名验证问题
struct ActivityRegistrationVerificationQuestion: Codable, Identifiable, Equatable {
    
    var questionContentList: [QuestionContent]
    var questionId: String
    var questionTitle: String
    var questionType: QuestionType
    var required: Bool
    var answer: String = ""
    
    enum CodingKeys: String, CodingKey {
        case questionContentList
        case questionId
        case questionTitle
        case questionType
        case required
    }
    
    var id: String {
        questionId
    }
    
    
    enum QuestionType: String, Codable, CustomStringConvertible, Equatable {
        case single = "SINGLE"
        case multiple = "MULTIPLE"
        case subjective = "SUBJECTIVE"
        
        var description: String {
            switch self {
            case .single:
                return "单选"
            case .multiple:
                return "多选"
            case .subjective:
                return "主观"
            }
        }
    }
    
    var isAnswered: Bool {
        if !required {
            return true
        }
        switch questionType {
        case .single, .multiple:
            return questionContentList.contains(where: { $0.isSelect })
        case .subjective:
            return !answer.isEmpty
        }
    }
    
    var answerDic: [String: Any] {
        //        {
        //          "questionAnswer": [],
        //          "questionId": ""
        //        }
        
        var answer: [String: Any] = [:]
        answer["questionId"] = questionId
        switch questionType {
        case .single, .multiple:
            let selectedItems = questionContentList.filter { $0.isSelect }
            answer["questionAnswer"] = selectedItems.map { $0.contentItemId }
        case .subjective:
            answer["questionAnswer"] = [self.answer]
        }
        return answer
    }
}

/// 活动报名验证问题内容
struct QuestionContent: Codable, Identifiable, Equatable {
    var contentItemId: String
    var contentItemValue: String
    var isSelect: Bool = false
    
    enum CodingKeys: String, CodingKey {
        case contentItemId
        case contentItemValue
    }
    
    var id: String {
        contentItemId
    }
}



