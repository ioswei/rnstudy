//
//  CardAlertViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/4/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay

import UIKit

enum ChangePasswordType: String {
    case OLD_PASSWORD_MODIFY
    case SMS_MODIFY
}

class CardAlertViewModel: QViewModel {
    /// 阅读卡(电子卡)验证失败
    var failedVerify = BehaviorRelay<String>(value: "")
    
    /// 激活码验证失败
    var failedActivateVerify = BehaviorRelay<String>(value: "")
    
    /// 阅读卡、礼品卡验证
    func valueCardVerify(certificateCode: String, successBlock: ((CardActivateType) -> Void)? = nil) {
        QNetworking.request(CardsApi.valueCardVerify(parameters: ["certificateCode": certificateCode]).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                if let model = response.transform(type: CardActivateModel.self) {
                    if let errorModel = model.valueCardErrorEnum { // 错误不为空
                        self.failedVerify.accept(errorModel.errorMsg)
                    } else {
                        if let certificateStatusEnum = model.certificateStatusEnum {
                            successBlock?(certificateStatusEnum)
                        }
                    }
                }
            } else {
                self.failedVerify.accept(response.message ?? "卡号验证异常，请稍后再试")
            }
        }
    }
    
    /// 激活码验证
    func verifyActivationCode(activationCode: String, certificateCode: String, resultBlock: (() -> Void)? = nil) {
        let parameters = ["activationCode": activationCode, "certificateCode": certificateCode]
        QNetworking.request(CardsApi.certificateActivationCodeCheck(parameters: parameters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                let flag: Bool = response.data as? Bool ?? false
                if flag {
                    resultBlock?()
                } else {
                    self.failedActivateVerify.accept("激活码错误，请重新输入")
                }
            } else {
                self.failedActivateVerify.accept(response.message ?? "激活码错误，请重新输入")
            }
        }
    }
    
    /// 阅读卡激活且绑定
    func valueCardActivateAndBind(activationCode: String, certificateCode: String, newPassword: String, resultBlock: ((CardBindResultModel) -> Void)? = nil) {
        let parameters = ["activationCode": activationCode, "certificateCode": certificateCode, "newPassword": newPassword]
        QNetworking.request(CardsApi.valueCardActivateAndBind(parameters: parameters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                if let passwordModel = response.transform(type: CardBindResultModel.self) {
                    resultBlock?(passwordModel)
                }
            } else {
                QToast(message: "激活绑卡失败，请稍后再试")
            }
        }
    }
    
    /// 兑换码有效性
    func validityElectronicsCardCode(exchangeCode: String, resultBlock: (() -> Void)? = nil) {
        QNetworking.request(CardsApi.validityElectronicsCardCode(parameters: ["exchangeCode": exchangeCode]).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                if let model = response.transform(type: ExchangeCodeValidModel.self) {
                    if model.isValid {
                        resultBlock?()
                    }else{
                        self.failedVerify.accept(model.reason)
                    }
                }else{
                    self.failedVerify.accept("系统繁忙，请稍后再试")
                }
            }else if response.code == .exchangeCodeError{
                self.failedVerify.accept(response.message ?? "系统繁忙，请稍后再试")
            } else {
                self.failedVerify.accept("系统繁忙，请稍后再试")
            }
        }
    }
    
    /// 电子卡绑定
    func electronicsCardBind(parameters: Dictionary<String, Any>, resultBlock: ((CardBindResultModel) -> Void)? = nil) {
        QNetworking.request(CardsApi.electronicsCardBind(parameters:parameters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                if let passwordModel = response.transform(type: CardBindResultModel.self) {
                    resultBlock?(passwordModel)
                }
            } else if response.code == .cardLock {
                let passwordModel = CardBindResultModel()
                passwordModel.verifyPassed = false
                passwordModel.leftVerifyTimes = 0
                resultBlock?(passwordModel)
            } else {
                QToast(message: "绑定失败，请稍后再试")
            }
        }
    }
    
    /// 解除绑定
    func valueCardUnbindCertificate(certificateCode: String, resultBlock: (() -> Void)? = nil) {
        QNetworking.request(CardsApi.valueCardUnbindCertificate(parameters: ["certificateCode": certificateCode]).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                let flag: Bool = response.data as? Bool ?? false
                if flag {
                    resultBlock?()
                    QToast(message: "解除绑定成功")
                } else {
                    QToast(message: "解除绑定失败，请稍后再试")
                }
            } else {
                QToast(message: "解除绑定失败，请稍后再试")
            }
        }
    }
    
    /// 储值卡绑定
    func valueCardBinding(certificateCode: String, password: String, resultBlock: ((CardBindResultModel) -> Void)? = nil) {
        let parameters = ["certificateCode": certificateCode, "password": password]
        QNetworking.request(CardsApi.valueCardBinding(parameters: parameters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                if let passwordModel = response.transform(type: CardBindResultModel.self) {
                    resultBlock?(passwordModel)
                }
            } else if response.code == .cardLock {
                let passwordModel = CardBindResultModel()
                passwordModel.verifyPassed = false
                passwordModel.leftVerifyTimes = 0
                resultBlock?(passwordModel)
            } else {
                QToast(message: "绑卡失败")
            }
        }
    }
    
    /// 解除锁定
    func cancelLockCertificate(certificateCode: String, resultBlock: (() -> Void)? = nil) {
        let parameters = ["certificateCode": certificateCode]
        QNetworking.request(CardsApi.cancelLockCertificate(parameters: parameters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                let flag: Bool = response.data as? Bool ?? false
                if flag {
                    resultBlock?()
                    QToast(message: "解除锁定成功")
                } else {
                    QToast(message: "解除锁定失败，请稍后再试")
                }
            } else {
                QToast(message: "解除锁定失败，请稍后再试")
            }
        }
    }
    
    /// 挂失
    func lossCertificate(certificateCode: String, resultBlock: (() -> Void)? = nil) {
        let parameters = ["certificateCode": certificateCode]
        QNetworking.request(CardsApi.lossCertificate(parameters: parameters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                let flag: Bool = response.data as? Bool ?? false
                if flag {
                    resultBlock?()
                    QToast(message: "挂失成功")
                } else {
                    QToast(message: "挂失失败，请稍后再试")
                }
            } else {
                QToast(message: "挂失失败，请稍后再试")
            }
        }
    }
    
    /// 解除挂失
    func cancelLossCertificate(certificateCode: String, resultBlock: (() -> Void)? = nil) {
        let parameters = ["certificateCode": certificateCode]
        QNetworking.request(CardsApi.cancelLossCertificate(parameters: parameters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                let flag: Bool = response.data as? Bool ?? false
                if flag {
                    resultBlock?()
                    QToast(message: "解除挂失成功")
                } else {
                    QToast(message: "解除挂失失败，请稍后再试")
                }
            } else {
                QToast(message: "解除挂失失败，请稍后再试")
            }
        }
    }
    
    /// App查看完整储值卡，验证短信
    func appValueCardVerificationCode(verificationCode: String, resultBlock: (() -> Void)? = nil) {
        let parameters = ["verificationCode": verificationCode, "phone": SiSYPHEAuth.mobile, "phoneAreaCode": SiSYPHEAuth.areaCode.displayText]
        QNetworking.request(CardsApi.appValueCardVerificationCode(parameters: parameters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                let flag: Bool = response.data as? Bool ?? false
                if flag {
                    resultBlock?()
                } else {
                    QToast(message: "验证码错误")
                }
            } else {
                QToast(message: "验证码错误")
            }
        }
    }
    
    func resignCardFamily(certificateCode:String, verificationCode: String, resultBlock: (() -> Void)? = nil) {
        let parameters = ["certificateCode": certificateCode,"verificationCode": verificationCode, "phone": SiSYPHEAuth.mobile, "phoneAreaCode": SiSYPHEAuth.areaCode.displayText]
        QNetworking.request(CardsApi.cancelFamilyCard(parameters: parameters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                resultBlock?()
            } else {
                QToast(message: response.message ?? "注销失败，请稍后再试")
            }
        }
    }
    
    /// 储值卡修改密码、忘记密码
    func modifyPassword(certificateCode: String, newPassword: String, oldPassword: String = "", passwordModifyType: ChangePasswordType, resultBlock: ((CardBindResultModel) -> Void)? = nil) {
        var parameters = ["certificateCode": certificateCode, "newPassword": newPassword, "passwordModifyType":passwordModifyType.rawValue]
        if oldPassword.count != 0 {
            parameters["oldPassword"] = oldPassword
        }
        QNetworking.request(CardsApi.modifyPassword(parameters: parameters).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                if let passwordModel = response.transform(type: CardBindResultModel.self) {
                    resultBlock?(passwordModel)
                }
            } else {
                QToast(message: "密码设置失败，请稍后再试")
            }
        }
    }
    
    /// 卡密校验
    func verifyPassword(certificateCode: String, newPassword: String, successBlock: ((CardBindResultModel) -> Void)? = nil) {
        QNetworking.request(CardsApi.verifyPassword(parameters: ["certificateCode": certificateCode, "newPassword": newPassword]).mapi) { response in
            if response.code == .netLost { return }
            if response.code == .success {
                if let passwordModel = response.transform(type: CardBindResultModel.self) {
                    successBlock?(passwordModel)
                }
            } else if response.code == .cardLock {
                let passwordModel = CardBindResultModel()
                passwordModel.verifyPassed = false
                passwordModel.leftVerifyTimes = 0
                successBlock?(passwordModel)
            } else {
                QToast(message: response.message ?? "密码错误，请稍后再试")
            }
        }
    }
}
