//
//  RealNameViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/4/22.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import Foundation

import GT3Captcha

class RealNameViewModel: SiSYPHEAuthViewModel {
    
    static let instance = RealNameViewModel()
    
    lazy var realNameRelay = BehaviorRelay<SiSYPHEAuth.RealName>(value: SiSYPHEAuth.RealName())
    
    var method = SiSYPHEAuth.RealName.Method.identity
    var name = ""
    var number = ""
    
    func loadAuthenticationInfo() {
        SiSYPHEAuth.loadRealNameInfo { realName, message in
            if let info = realName {
                self.realNameRelay.accept(info)
            } else {
                QToast(message: message)
            }
            QLoadActivity.share.dismiss()
        }
    }

    func authenticate(method: SiSYPHEAuth.RealName.Method, name: String, number: String) {
        self.method = method
        self.name = name
        self.number = number
        self.registerCaptcha(scene: .realName)
    }
    
    func successAuthenticate(validation: [String: Any]?) {

        QLoadActivity.share.loading()
        SiSYPHEAuth.realNameAuthentication(by: method, name: name, number: number, validationParameters: validation) { success, message in
            if success {
                self.loadAuthenticationInfo()
                QToast(message: "认证成功")
            } else {
                QLoadActivity.share.dismiss()
                QToast(message: message)
            }
        }
    }
    
    func modifyAuthentication(method: SiSYPHEAuth.RealName.Method, name: String, number: String) {
        self.method = method
        self.name = name
        self.number = number
        self.registerCaptcha(scene: .modifyRealName)
    }
    
    func successModifyAuthentication(validation: [String: Any]?) {
        QLoadActivity.share.loading()
        SiSYPHEAuth.realNameModification(by: method, name: name, number: number, validationParameters: validation) { success, message in
            if success {
                self.loadAuthenticationInfo()
            } else {
                QLoadActivity.share.dismiss()
                QToast(message: message)
            }
        }
    }
    
    func deleteRealName() {
        SiSYPHEAuth.realNameDelete { success, message in
            if success {
                self.realNameRelay.accept(SiSYPHEAuth.RealName())
            } else {
                QToast(message: message)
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
            if scene == .realName {
                self.successAuthenticate(validation: result)
            } else if scene == .modifyRealName {
                self.successModifyAuthentication(validation: result)
            }
            
        } else {
            QToast(message: parameters.message ?? "验证失败")
        }
        complation(parameters.code == "1", nil)
        return result
    }
}
