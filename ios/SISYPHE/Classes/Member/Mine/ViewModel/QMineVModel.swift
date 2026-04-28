//
//  QMineVModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/26.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import typealias SiSYPHEBase.QRespHander
import let SiSYPHEBase.QNotification
import SiSYPHEUrlRoutes

import UIKit
import class SensorsAnalyticsSDK.SensorsAnalyticsSDK
// import GrowingAutoTrackKit

class QMineVModel: QViewModel {
    let refresh = PublishSubject<Bool>()
    let couponModel = BehaviorRelay<QCouponModel?>(value: nil)

    override init() {
        super.init()
        self.refresh.onNext(true)
    }

    func couponsCount(completed: QRespHander?) {
        let cardNumber = SiSYPHEAuth.userModel?.userCode ?? ""
        QNetworking.request(UserApi.couponsCount(params: ["memberCode": cardNumber]).mapi) {(model) in
            completed?(model)
        }
    }

    func loadUserInfo() {
        SiSYPHEAuth.loadUserInfo(completion: { (result, message) in
            if result {
                if SiSYPHEAuth.userModel != nil {
                    
                } else {
                    QToast(message: "数据解析出错")
                }
            }
        })
    }
}
