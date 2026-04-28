//
//  ApplyComfirmModal.swift
//  SISYPHE
//
//  Created by Link on 2021/9/10.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import HandyJSON
import UIKit

/// 问题类型枚举
enum QuestionType: String, HandyJSONEnum, CustomStringConvertible {
    case single = "SINGLE" // 单选题
    case multiple = "MULTIPLE" // 多选题
    case subjective = "SUBJECTIVE" // 简答题
    
    var description: String {
        switch self {
        case .single:
            return "单选"
        case .multiple:
            return "多选"
        case .subjective:
            return "简答"
        }
    }
}

/// 报名人证件枚举
enum IdCardType: String, HandyJSONEnum {
    case idcard = "ID_CARD" // 身份证
    case hk_card = "MTP_HK_MACAO" // 港澳证
    case tw_card = "MTP_TW" // 台湾证
    case passport = "PASSPORT" // 护照
}

class ApplyComfirmModel: HandyJSON {
    /// 【文化活动-IOS-活动报名确认页】非实名活动，且不支持多人报名的活动，点击立即报名后传参要至少为1
    var applicantNumber: Int = 1
    /// 最大同时报名人数
    var singleMaxApplyPeopleNum: Int = 1
    /// 报名人信息列表
    var applicantInfoList: [ApplierModel] = []
    /// 问卷信息列表
    var questionList: [QuestionModel] = []
    
    //=============本地字段
    /// 错误code
    var code = QResp.success
    /// 错误提示
    var message = ""
    /// 是否需要实名报名[true：需要；false：不需要]
    var isRealNameApply = false
    
    required init() {
    }
}

/// 报名人模型
class ApplierModel: HandyJSON {
    /// 报名人编号
    var applicantId: String = ""
    /// 报名人姓名
    var name: String = ""
    /// 证件号码
    var credentialsNo: String = ""
    /// 证件类型,可用值:ID_CARD,MTP_HK_MACAO,MTP_TW,PASSPORT
    var credentialsType: IdCardType = .idcard
    /// 是否选中
    var selected: Bool = false
    
    required init() {
    }
    
    var infoDic: [String: Any] {
        [
            "applicantId": applicantId,
            "name": name,
        ]
    }
}

/// 问题模型
class QuestionModel: HandyJSON, Equatable {
    static func == (lhs: QuestionModel, rhs: QuestionModel) -> Bool {
        return lhs.questionId == rhs.questionId
    }
    
    
    /// 问题编号
    var questionId: String = ""
    /// 问题题目
    var questionTitle: String = ""
    /// 问题类型,可用值:SINGLE,MULTIPLE,SUBJECTIVE
    var questionType: QuestionType = .single
    /// 问卷信息列表
    var questionContentList: [AnswerModel] = []
    /// 必填 true/false
    var required = true
    // ==================本地字段
    /// 问题序号
    var questionIndex: Int = 0
    
    var isLastQuestion = false
    /// 简答题答案（当问题type为 SUBJECTIVE 才可使用）
    var questionAnswer: String {
        set {
            questionAnswers = [newValue]
        }
        get {
            questionAnswers.first ?? ""
        }
    }
    
    var questionAnswers: [String] = []
    
    
    func mapping(mapper: HelpingMapper) {
        mapper <<< self.questionAnswers <-- "questionAnswer"
    }
    
    required init() {
    }
}

/// 答案模型
class AnswerModel: HandyJSON {
    /// 内容选项编号
    var contentItemId: String = ""
    /// 内容选项值
    var contentItemValue: String = ""
    //==========本地字段
    /// 是否选中当前答案
    var isSelected: Bool = false
    required init() {
    }
}
