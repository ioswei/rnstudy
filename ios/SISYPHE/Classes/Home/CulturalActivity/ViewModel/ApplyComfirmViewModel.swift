//
//  ApplyComfirmViewModel.swift
//  SISYPHE
//
//  Created by Link on 2021/9/10.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit
import GT3Captcha
import SiSYPHEUIKit

/// 确认页面和报名人页面
class ApplyComfirmViewModel: SiSYPHEAuthViewModel {

    /// 确认报名人页面上传报名人列表
    var applicationListArray: [ApplierModel] = []

    /// 报名人列表
    let applierListRelay: BehaviorRelay = BehaviorRelay(value: [ApplierModel]())

    /// 报名人列表可能删除新增列表
    var applierListArray: [ApplierModel] = []

    /// 中间选中 选择列表
    var applierArray: [ApplierModel] = []

    /// 选择列表 操作列表
    var selectedOperationArray: [ApplierModel] = []
    
    var addApplierParam = [String : Any]()
    var addReturnBlock:((Bool) -> Void)?

    /// 拉取报名人列表
    func fetchApplierList() {
        QNetworking.request(CulturalActivityApi.applierManagerList(params: ["showsLoading": true]).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if let tempModel = model.transform(type: ApplierModel.self, data: model.data as? [Any]) {
                    // 修改请求数据的选择状态
                    self.selectedOperationArray.removeAll()
                    for applier in tempModel {
                        for selectedApplier in self.applierArray {
                            if applier.applicantId == selectedApplier.applicantId && selectedApplier.selected == true {
                                applier.selected = true
                                self.selectedOperationArray.append(applier)
                            }
                        }
                    }
                    self.applierListArray = tempModel
                    self.applierListRelay.accept(tempModel)
                } else {
                    self.refreshObject.onNext(nil)
                }
            } else {
                self.resultObject.onNext(model.code == .netLost ? .lost : .failed)
                self.refreshObject.onNext(nil)
            }
        }
    }

    /// 新增报名人
    func addApplier(params: Dictionary<String, Any>, returnBlock: ((Bool) -> Void)?) {
        self.addApplierParam = params
        self.addReturnBlock = returnBlock
        self.registerCaptcha(scene: .addApplier)
    }
    
    func successAddApplier(validationParameters: [String: Any]?) {
        
        if let validation = validationParameters {
            addApplierParam.updateValue(validation, forKey: "validateTwiceRequest")
        }
        
        QNetworking.request(CulturalActivityApi.addApplier(params: addApplierParam).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                SIToast.makeToast("添加成功", .success, false, .window)
                self.fetchApplierList() // 请求成功刷新列表
                if addReturnBlock != nil {
                    addReturnBlock!(true)
                }
            } else {
                SIToast.makeToast(model.message ?? "添加失败，请稍后再试", .failure, false, .window)
                if addReturnBlock != nil {
                    addReturnBlock!(false)
                }
            }
        }
    }

    /// 删除报名人
    func deleteApplier(applicantId: String) {
        QNetworking.request(CulturalActivityApi.deleteApplier(params: ["applicantId": applicantId]).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                SIToast.makeToast("删除成功", .success, false, .window)
            } else {
                self.resultObject.onNext(.failed)
            }
        }
    }

    /// 确认报名
    func commitApplyInfo(params: Dictionary<String, Any>, actionBlock: (() -> Void)?) {
        QNetworking.request(CulturalActivityApi.commitApplyInfo(params: params).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                if actionBlock != nil {
                    actionBlock!()
                }
            } else {
                QToast(message: model.message ?? "报名失败，请稍后再试")
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    /// 预填报名信息
    func submitPreApplyInfo(params: Dictionary<String, Any>, actionBlock: (() -> Void)?) {
        QNetworking.request(CulturalActivityApi.submitPreApplyInfo(params: params).mapi) { [weak self] model in
            guard let self = self else { return }
            if model.code == .success {
                actionBlock?()
            } else {
                QToast(message: model.message ?? "提交信息失败，请稍后再试")
                self.resultObject.onNext(.failed)
            }
        }
    }
    
    ///重写父类方法
    @discardableResult
    override func handleCaptchaValidation(scene: SiSYPHEAuth.SMSCodeType,
                                          parameters: GT3ValidationParam,
                                          complation: (Bool, GT3Error?) -> Void) -> [String : Any]? {
        let result = super.handleCaptchaValidation(scene: scene, parameters: parameters, complation: complation)
        if parameters.code == "1" {
            self.successAddApplier(validationParameters: result)
            
        } else {
            QToast(message: parameters.message ?? "验证失败")
        }
        complation(parameters.code == "1", nil)
        return result
    }
}
