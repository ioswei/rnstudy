//
//  NewIndexViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/3/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import Foundation


class NewIndexViewModel: QViewModel {

    /// 评论总条数
    let indexCardCommentCountPublishSubject = PublishSubject<Int>()

    func getCommentTotalCount(refId: String, refType: String, refreshBlock: ((Int) -> Void)? = nil) {
        QNetworking.request(QCommentApi.getAppMainCommentCount(params: ["refId": refId, "refType": refType], isVerificationRule: false).mapi) { model in
            if model.code == .success {
                if let count = model.data as? Int {
                    self.indexCardCommentCountPublishSubject.onNext(count)
                    refreshBlock?(count)
                }
            }
        }
    }
    
}
