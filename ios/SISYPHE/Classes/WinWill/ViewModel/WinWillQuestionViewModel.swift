//
//  WinWillQuestionHelp.swift
//  SISYPHE
//
//  Created by AWL on 2021/6/8.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import protocol HandyJSON.HandyJSON
import class HandyJSON.JSONDeserializer
import class RxRelay.BehaviorRelay

import UIKit

class WinWillQuestionViewModel: QViewModel {
    
    static let instance = WinWillQuestionViewModel()
    
    lazy var questionListRelay: BehaviorRelay<[WinWillQuestionModel]> = {
        let result = CommonDao.sharedInstance.queryDB(key: QKeys.winWillListQuestionDataKey.rawValue).first
        if let result = result as? [[String: Any]], let questionList = JSONDeserializer<WinWillQuestionModel>.deserializeModelArrayFrom(array: result) as? [WinWillQuestionModel]{
            return  BehaviorRelay<[WinWillQuestionModel]>(value: questionList)
        } else {
            return BehaviorRelay<[WinWillQuestionModel]>(value: [])
        }
    }()
    
    lazy var currentQuestionRelay: BehaviorRelay<WinWillQuestionModel> = {
        let result = CommonDao.sharedInstance.queryDB(key: QKeys.winWillCurrentQuestionDataKey.rawValue).first
        if let result = result as? [String: Any], let captchaModel = WinWillQuestionModel.deserialize(from: result) {
            return  BehaviorRelay<WinWillQuestionModel>(value: captchaModel)
        } else {
            return  BehaviorRelay<WinWillQuestionModel>(value: WinWillQuestionModel())
        }
    }()
    
    lazy var currentCommentCount = BehaviorRelay<Int>(value: 0)
    
    ///拉取所有
    func fetchQuestionList() {
        ///获取天地千问List
        QNetworking.request(VirtualStoreApi.getAppWorldQuestionList.mapi){ [weak self] (model) in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: WinWillQuestionModel.self, data: model.data as? [Any]) {
                    self.questionListRelay.accept(tempModel)
                    let array = tempModel.toJSON()
                    CommonDao.sharedInstance.saveDB(key: QKeys.winWillListQuestionDataKey.rawValue, value: array)
                }
            }
        }
    }
    ///通过Code获取天地千问
    func fetchCurrentQuestion(code: String) {
        
        let parameters: [String: Any] = ["code": code]
        
        QNetworking.request(VirtualStoreApi.getAppWorldQuestion(params: parameters).mapi) { (model) in
            if model.code == .success {
                if let questionModel = model.transform(type: WinWillQuestionModel.self) {
                    self.currentQuestionRelay.accept(questionModel)
                    if let json = questionModel.toJSON() {
                        CommonDao.sharedInstance.saveDB(key: QKeys.winWillCurrentQuestionDataKey.rawValue, value: json)
                    }
                }
            }
        }
        
    }
    
    func updateQuestion(questionId: String) {
        let questionCode = self.questionListRelay.value.first(where: { $0.id == questionId })?.code ?? "0"
        self.fetchCurrentQuestion(code: questionCode)
    }
    
    func updateQuestion(questionCode: String) {
        self.fetchCurrentQuestion(code: questionCode)
    }
    
    func fetchQuestionCommentTotalCount(questionId: String) {
        /// type类型：1文章；2阅历；3商品；4千闻千问
        let parameters: [String: Any] = ["refId": questionId, "refType": 4]
        QNetworking.request(QCommentApi.getAppMainCommentCount(params: parameters, isVerificationRule: false).mapi) { response in
            if response.code == .success {
                let count = (response.data as? Int) ?? 0
                self.currentCommentCount.accept(count)
            }
        }
    }
    
    func updateCurrentQustion(model: WinWillQuestionModel, updateQuestionRelay: Bool = true) {
        
        if updateQuestionRelay == true {
            self.currentQuestionRelay.accept(model)
        }
        if let json = model.toJSON() {
            CommonDao.sharedInstance.saveDB(key: QKeys.winWillCurrentQuestionDataKey.rawValue, value: json)
        }
        
    }
    
}
