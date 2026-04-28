//
//  CouponGiftRecordVC.swift
//  SISYPHE
//
//  Created by blank on 2024/3/15.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import UIKit


enum CouponGiftRecordViewModelAction {
    case dismissHud
    case reload(index: Int)
}

class CouponGiftRecordViewModel: QViewModel {
    let dataList: BehaviorRelay = BehaviorRelay<[CouponGiftRecordModel]>(value: [])
    private var index: Int = 1
    private var pageSize = 10

    func couponList(_ isLoadMore: Bool = false) {
        var params = [String: Any]()
        if !isLoadMore {
            index = 1
        }
        params["pageNum"] = index
        params["pageSize"] = pageSize
        QNetworking.request(UserApi.getGiftRecord(parameters: params).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                if let array = response.transform(type: CouponGiftRecordModel.self, data: response.data?["records"] as? [Any]) {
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
                    if self.index == response.pages || response.pages == 0 {
                        self.refreshStatus.accept(.noMoreData)
                    }
                }
                self.index += 1
            } else {
                if self.index == 1 {
                    self.refreshStatus.accept(.endHeaderRefresh)
                } else {
                    self.refreshStatus.accept(.endFooterRefresh)
                }
                if response.code == .netLost {
                    self.resultObject.onNext(.lost)
                } else {
                    self.resultObject.onNext(.failed)
                }
            }
            self.refreshObject.onNext(CouponGiftRecordViewModelAction.dismissHud)
        }
    }

    /// 取消转增
    /// - Parameter model: 领取记录
    func cancelGift(model: CouponGiftRecordModel) {
        var params = [String: Any]()
        params["donateId"] = model.donateId
        QNetworking.request(UserApi.couponsCancelGift(parameters: params).mapi) { [weak self] response in
            guard let self = self else { return }
            if response.code == .success {
                model.donateStatus = .DONATE_CANCEL
                if let index = self.dataList.value.firstIndex(of: model) {
                    self.refreshObject.onNext(CouponGiftRecordViewModelAction.reload(index: index))
                }
                QToast(message: response.message ?? "取消转赠成功")
            } else {
                QToast(message: response.message ?? "取消转赠失败")
            }
            self.refreshObject.onNext(CouponGiftRecordViewModelAction.dismissHud)
        }
    }

    func shareToWX(model: CouponGiftRecordModel) {
        QCouponVModel.shareToGiftCoupon(shareUrl: model.shareLink, userName: model.sendUserName) { flag in
            if flag {
                QToast(message: "分享成功!")
            } else {
                QToast(message: "分享失败!")
            }
        }
    }
}
