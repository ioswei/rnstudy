//
//  AppliedInfoViewModel.swift
//  SISYPHE
//
//  Created by Link on 2021/9/15.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

class AppliedInfoViewModel: QViewModel {
    var appliedInfoRelay: BehaviorRelay = BehaviorRelay(value: AppliedInfoModel())

    /// 获取报名成功信息
    func applySuccessInfo(activityId: String) {
        QNetworking.request(CulturalActivityApi.applySuccessInfo(params: [
            "activityId": activityId, "showsLoading": true,
        ]).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: AppliedInfoModel.self) {
                    self.appliedInfoRelay.accept(tempModel)
                }
            } else {
                QToast(message: model.message ?? "请求失败，请稍后再试")
                self.resultObject.onNext(.failed)
            }
        }
    }

    var qrcodeStringRelay: BehaviorRelay = BehaviorRelay(value: String())
    /// 刷新二维码
    func refreshQrCode(activityId: String, actionBlock: ((QResp) -> Void)?) {
        QNetworking.request(CulturalActivityApi.refreshQrCode(params: [
            "activityId": activityId]).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                self.qrcodeStringRelay.accept(model.data as? String ?? "")
            } else {
                if model.code == .culturalOver || model.code == .culturalVerify || model.code == .culturalLost || model.code == .culturalCancelRelease{
                    if actionBlock != nil {
                        actionBlock!(model.code)
                    }
                }else{
                    if model.message != nil {
                        QToast(message: model.message ?? "请求失败，请稍后再试")
                    }
                    self.resultObject.onNext(.failed)
                }
            }
        }
    }
    /// 获取二维码对应信息核销状态 1- 未核销 2-已取消 3-已核销
    func loadVerifyQrCodeStatus(code: String, actionBlock: ((Int)-> Void)?) {
        QNetworking.request(CulturalActivityApi.loadVerifyQrCodeStatus(params: [
            "code": code]).mapi) { model in
            if model.code == .success {
                if let statusCode = model.data as? Int {
                    actionBlock?(statusCode)
                }
            }
        }
    }
    

    /// 取消报名
    func cancelApplied(activityId: String, actionBlock: ((QResp) -> Void)?) {
        QNetworking.request(CulturalActivityApi.cancelApplied(params: [
            "activityId": activityId]).mapi) { model in
            if actionBlock != nil {
                actionBlock!(model.code)
            }
        }
    }
}
