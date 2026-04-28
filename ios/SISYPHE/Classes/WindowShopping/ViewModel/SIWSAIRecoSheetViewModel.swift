//
//  SIWSAIRecoSheetViewModel.swift
//  SISYPHE
//
//  Created by yh on 2025/5/12.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import enum SiSYPHEBase.SEmptyState
import UIKit

class SIWSAIRecoSheetViewModel: QViewModel {
    
    /// 骨架屏
    let skeletonViewSubject = PublishSubject<Any?>()
        
    /// hud
    let hudSubject = PublishSubject<Any?>()
    
    var tagCodeList: [String]?

    /// 获取数据
    func getData() {
        QNetworking.request(SIWSApi.aiRecommendBookTag.mapi) { response in
            self.skeletonViewSubject.onNext(nil)
            if response.code == .success {
                if let responseList = SIConversionTool<SIWSAIRecoTagModel>().parseArray(response.data as? [[String: Any]]) {
                    self.resultObject.onNext(.refresh(responseList))
                } else {
                    self.resultObject.onNext(.failed)
                }
            } else {
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
            }
        }
    }
    
    func save(_ array: [String]) {
        QNetworking.request(SIWSApi.aiRecommendBookTagSave(parameters: ["tagCodeList": array]).mapi) { response in
            self.skeletonViewSubject.onNext(nil)
            if response.code == .success {
                self.tagCodeList = array
                self.resultObject.onNext(.next(array))
            } else {
                self.resultObject.onNext(.toast(response.message ?? "保存失败"))
            }
            self.hudSubject.onNext(nil)
        }
    }
    
    func getTagCodeList(_ array: [SIWSAIRecoTagModel], level: Int = 0) -> [String] {
        var tagCodeList: [String] = []
        array.forEach { model in
            if level == 0 || level == 2 {
                tagCodeList.append(contentsOf: getTagCodeList(model.children, level: level + 1))
            } else {
                if model.checked {
                    tagCodeList.append(model.code)
                    if model.children.count > 0 {
                        tagCodeList.append(contentsOf: getTagCodeList(model.children, level: level + 1)) 
                    }
                }
            }
        }
        return tagCodeList
    }

}
