//
//  CouponViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/12/23.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import class RxRelay.BehaviorRelay

import Foundation

class CouponViewModel: QViewModel {
    var couponCount = CouponCount()
    /// banner
    lazy var bannerListRelay = BehaviorRelay<[Banner]>(value: [Banner]())
    
    func loadCouponCount() {
        guard let userCode = SiSYPHEAuth.userModel?.userCode, !userCode.isEmpty else { return }
        QNetworking.request(UserApi.couponsCount(params: ["memberCode": userCode]).mapi) { response in
            if response.code == .success, let data = response.transform(type: CouponCount.self) {
                self.couponCount = data
                self.resultObject.onNext(.refresh(nil))
            } else {
                QToast(message: response.message ?? "获取优惠券数量失败")
            }
        }
    }

    func changeCouponRequset(textFiled: UITextField) {
        QNetworking.request(UserApi.changeCoupon(parameters: ["redeemCode": textFiled.text ?? ""]).mapi) { response in
            if response.code == .success {
                textFiled.text = ""
                QToast(message: "领取成功")
            } else {
                QToast(message: response.message ?? "获取优惠券数量失败")
            }
        }
    }

    /// banner
    func getBannerRequest() {
        QNetworking.request(MallAPI.banner(parameters: ["page": "S"]).mapi) { model in
            if model.code == .success {
                if let articleListModels = model.transform(type: Banner.self, data: model.data as? [Any]) {
                    self.bannerListRelay.accept(articleListModels)
                }
            }
        }
    }
}
