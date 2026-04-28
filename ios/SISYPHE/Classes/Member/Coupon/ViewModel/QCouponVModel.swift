//
//  QCouponVModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/6.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class QCouponVModel: QViewModel {
    let dataList: BehaviorRelay = BehaviorRelay<[QCouponModel]>(value: [])
    var type = QCouponType.nomarl
    var index: Int = 1
    var pageSize = 10

    func couponList(_ isLoadMore: Bool = false, isGift: Bool = false) {
        var params = [String: Any]()
        if !isLoadMore {
            self.index = 1
        }
        // 状态: 0 已使用，1 未使用，2 已过期
        params["couponStatus"] = type.rawValue
        params["memberCode"] = SiSYPHEAuth.userModel?.userCode ?? ""
        params["pageNum"] = index
        params["pageSize"] = pageSize
        if isGift {
            params["couponStatus"] = QCouponType.nomarl.rawValue
            /// 券赠送状态: 1=“可赠送” 2=“不可赠送” 3=“赠送中”
            params["couponDonateStatus"] = "1"
        } else {
            params["couponDonateStatus"] = "0"
        }
        
        QNetworking.request(UserApi.couponList(params: params).mapi) { (model) in
            if model.code == .success {
                if let array = model.transform(type: QCouponModel.self, data: model.data?["records"] as? [Any]) {
                    if self.index == 1 {
                        self.dataList.accept(array)
                    } else {
                        var items = self.dataList.value
                        items.append(contentsOf: array)
                        self.dataList.accept(items)
                    }
                    if self.index == 1 {
                        self.refreshStatus.accept(.endHeaderRefresh)
                    } else {
                        self.refreshStatus.accept(.endFooterRefresh)
                    }
                    if self.index == model.pages || model.pages == 0 {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
                self.index += 1
            } else {
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
                if self.index == 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
            }
        }
    }
    
    func fentchCouponShareLink(couponInfoCode: String, resultBlock:((CouponGiftShareModel) -> Void)? = nil) {
        QNetworking.request(UserApi.couponsGenerateShareLink(parameters: ["couponInfoCode":couponInfoCode]).mapi) { (model) in
            if model.code == .success {
                if let item = model.transform(type: CouponGiftShareModel.self) {
                    resultBlock?(item)
                }
            } else {
                QToast(message: model.message ?? "赠送失败")
            }
        }
    }
    
    class func shareToGiftCoupon(shareUrl: String, userName: String, resultBlock:((Bool) -> Void)? = nil) {
        QWeixin.share.exp_shareUrl(title: "\(userName)赠送了你西西弗优惠券",
                                   content: "快来领取吧！~",
                                   url: shareUrl,
                                   thumImage: UIImage.init(named: "coupon_gift_share"),
                                   isTimeline: false) { (flag, _) in
                    resultBlock?(flag)
        }
    }
}
