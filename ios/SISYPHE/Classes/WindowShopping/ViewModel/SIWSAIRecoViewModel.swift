//
//  SIWSAIRecoViewModel.swift
//  SISYPHE
//
//  Created by yh on 2025/5/12.
//  Copyright © 2025 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import enum SiSYPHEBase.SEmptyState
import UIKit

class SIWSAIRecoViewModel: QViewModel {
        
    /// loadingSubject
    let loadingSubject = PublishSubject<Any?>()
    
    /// hud
    let hudSubject = PublishSubject<Any?>()
    
    /// 加载更多数据
    let appendSubject = PublishSubject<SIWSAIRecoVC.SIWSAIRecoType>()
    
    var stationCode: String?

    var rcmndReqId: String?
    
    var rcmndId: String?
    
    private var curatedPage: Int = 1
    
    private var childrenPage: Int = 1
    
    var dataModel: SIWSAIRecoModel?

    /// 获取数据
    func getData(_ type: SIWSAIRecoVC.SIWSAIRecoType? = nil,
                 _ reset: Bool = true) {
        if reset {
            rcmndReqId = nil
            rcmndId = nil
            curatedPage = 1
            childrenPage = 1
        }
        var requestParams: [String: Any] = [:]
        if let stationCode = stationCode {
            requestParams["stationCode"] = stationCode
        }
        if let type = type {
            requestParams["rcmndType"] = type.rawValue
        }
        if let rcmndReqId = rcmndReqId {
            requestParams["rcmndReqId"] = rcmndReqId
        }
        if let rcmndId = rcmndId {
            requestParams["rcmndId"] = rcmndId
        }
        if reset {
            requrest(type, reset, requestParams)
        } else {
            QNetworking.verificationRequest(token: SIWSApi.aiRecommendBookRecommend(parameters: requestParams).mapi) { [weak self] request in
                guard let self = self else { return }
                if request != nil {
                    debugPrint("AI荐书已经包含请求")
                } else {
                    self.requrest(type, reset, requestParams)
                }
            }
        }
    }
    
    private func requrest(_ type: SIWSAIRecoVC.SIWSAIRecoType? = nil,
                          _ reset: Bool = true,
                          _ requestParams: [String: Any]) {
        let startTime = Date()
        QNetworking.request(SIWSApi.aiRecommendBookRecommend(parameters: requestParams).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let responseModel = SIConversionTool<SIWSAIRecoModel>().parseDic(response.data as? [String: Any]) {
                    self.rcmndReqId = responseModel.rcmndReqId
                    self.rcmndId = responseModel.rcmndId
                    _ = responseModel.curatedRcmndResult.rcmndBookList.map { $0.page = self.curatedPage}
                    _ = responseModel.childrenRcmndResult.rcmndBookList.map { $0.page = self.childrenPage}
                    if reset {
                        // 重置 延迟一下 有动画
                        let elapsed = Date().timeIntervalSince(startTime)
                        let delay = max(0, 2.0 - elapsed)  // 距离2秒还差多少
                        DispatchQueue.main.asyncAfter (deadline: .now() + delay) {
                            self.setModelsRefreshTag(type,
                                                     responseModel.curatedRcmndResult.rcmndBookList,
                                                     lastRequest: responseModel.curatedRcmndResult.lastRequest)
                            self.setModelsRefreshTag(type,
                                                     responseModel.childrenRcmndResult.rcmndBookList,
                                                     lastRequest: responseModel.childrenRcmndResult.lastRequest)
                            self.dataModel = responseModel
                            self.loadingSubject.onNext(nil)
                            self.resultObject.onNext(.refresh(responseModel))
                        }
                        self.curatedPage = self.curatedPage + 1
                        self.childrenPage = self.childrenPage + 1
                    } else {
                        if let type = type {
                            if type == .curated {
                                self.dataModel?.curatedRcmndResult.lastRequest = responseModel.curatedRcmndResult.lastRequest
                                _ = self.dataModel?.curatedRcmndResult.rcmndBookList.map { $0.refresh = false }
                                self.setModelsRefreshTag(type,
                                                         responseModel.curatedRcmndResult.rcmndBookList,
                                                         lastRequest: responseModel.curatedRcmndResult.lastRequest)
                                self.dataModel?.curatedRcmndResult.rcmndBookList.append(contentsOf: responseModel.curatedRcmndResult.rcmndBookList)
                                self.curatedPage = self.curatedPage + 1
                            } else {
                                self.dataModel?.childrenRcmndResult.lastRequest = responseModel.childrenRcmndResult.lastRequest
                                _ = self.dataModel?.childrenRcmndResult.rcmndBookList.map { $0.refresh = false }
                                self.setModelsRefreshTag(type,
                                                         responseModel.childrenRcmndResult.rcmndBookList,
                                                         lastRequest: responseModel.childrenRcmndResult.lastRequest)
                                self.dataModel?.childrenRcmndResult.rcmndBookList.append(contentsOf: responseModel.childrenRcmndResult.rcmndBookList)
                                self.childrenPage = self.childrenPage + 1
                            }
                            self.appendSubject.onNext(type)
                        }
                    }
                } else {
                    self.loadingSubject.onNext(nil)
                    self.resultObject.onNext(.failed)
                }
            } else {
                self.loadingSubject.onNext(nil)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
                self.resultObject.onNext(response.code == .netLost ? .lost : .failed)
            }
        }
    }
    
    /// 设置数据源 刷新标识符
    private func setModelsRefreshTag(_ type: SIWSAIRecoVC.SIWSAIRecoType?, _ list: [SIWSAIRecoGoodsModel], lastRequest: Bool) {
        if let type = type, list.count == 0 {
            switch type {
            case .curated:
                self.dataModel?.curatedRcmndResult.lastRequest = true
            case .children:
                self.dataModel?.childrenRcmndResult.lastRequest = true
            }
        }
        if lastRequest || list.count == 0 {
            return
        }
        if list.count > 5 {
            list[list.count - 5 - 1].refresh = true
        } else {
            list[0].refresh = true
        }
    }
    
    /// 不感兴趣（可取消）
    /// - Parameters:
    ///   - spuCode: spuCode
    ///   - cancel: 取消不感兴趣
    func uninterested(_ spuCode: String, _ cancel: Bool) {
        var requestParams: [String: Any] = [:]
        requestParams["spuCode"] = spuCode
        QNetworking.request(SIWSApi.aiRecommendBookUninterested(parameters: requestParams).mapi) { response in
            if response.code == .success {
                self.resultObject.onNext(.refresh((spuCode, cancel)))
                self.hudSubject.onNext(nil)
            } else {
                self.hudSubject.onNext(nil)
                self.resultObject.onNext(.toast(response.message ?? "获取数据失败"))
            }
        }
    }
}
