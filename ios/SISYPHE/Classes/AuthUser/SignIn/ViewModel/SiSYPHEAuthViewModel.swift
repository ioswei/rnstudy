//
//  SiSYPHEAuthViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/1/7.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import GT3Captcha

class SiSYPHEAuthViewModel: QViewModel {
    var captchaManager: GT3CaptchaManager?

    private var task: CaptchaAsyncTask?

    func registerCaptcha(scene: SiSYPHEAuth.SMSCodeType) {
        let asyncTask = CaptchaAsyncTask(scene: scene)
        asyncTask.delegate = self
        let manager = GT3CaptchaManager()
        manager.useGTView(withCornerRadius: 8)
        manager.delegate = self
        captchaManager = manager
        task = asyncTask
        captchaManager?.registerCaptcha(withCustomAsyncTask: asyncTask, completion: nil)
        captchaManager?.startGTCaptchaWith(animated: true)
    }

    @discardableResult
    func handleCaptchaValidation(scene: SiSYPHEAuth.SMSCodeType,
                                 parameters: GT3ValidationParam,
                                 complation: (Bool, GT3Error?) -> Void) -> [String: Any]? {
        var result: [String: Any]?
        if parameters.code == "1" {
            result = ["app": "iOS",
                      "scene": scene.rawValue,
                      "clientType": "APP"]
            if let captchaModel = CaptchaValidationModel.deserialize(from: parameters.result as? [String: Any]) {
                result?.updateValue(captchaModel.geetest_challenge, forKey: "challenge")
                result?.updateValue(captchaModel.geetest_seccode, forKey: "seccode")
                result?.updateValue(captchaModel.geetest_validate, forKey: "validate")
            }
        }
        return result
    }
}

extension SiSYPHEAuthViewModel: GT3CaptchaManagerDelegate, GT3CaptchaManagerViewDelegate {
    func gtCaptcha(_ manager: GT3CaptchaManager, errorHandler error: GT3Error) {
    }

    func gtCaptcha(_ manager: GT3CaptchaManager,
                   didReceiveSecondaryCaptchaData data: Data?,
                   response: URLResponse?, error: GT3Error?,
                   decisionHandler: (GT3SecondaryCaptchaPolicy) -> Void) {
    }
}

extension SiSYPHEAuthViewModel: CaptchaAsyncTaskDelegate {
    func asyncTaskValidation(scene: SiSYPHEAuth.SMSCodeType,
                             parameters: GT3ValidationParam,
                             complation: (Bool, GT3Error?) -> Void) {
        handleCaptchaValidation(scene: scene, parameters: parameters, complation: complation)
    }
}

class CaptchaAsyncTask: NSObject, GT3AsyncTaskProtocol {
    var scene: SiSYPHEAuth.SMSCodeType!

    weak var delegate: CaptchaAsyncTaskDelegate?

    init(scene: SiSYPHEAuth.SMSCodeType) {
        super.init()
        self.scene = scene
    }

    func executeRegisterTask(completion: @escaping (GT3RegisterParameter?, GT3Error?) -> Void) {
        SiSYPHEAuth.registerCaptcha(scene: scene, completion: { success, parameters, message in
            if success {
                if let captchaModel = CaptchaRegisterModel.deserialize(from: parameters) {
                    let registerParameters = GT3RegisterParameter()
                    registerParameters.challenge = captchaModel.challenge
                    registerParameters.gt = captchaModel.gt
                    registerParameters.success = NSNumber(value: captchaModel.success)
                    completion(registerParameters, nil)
                } else {
                    QToast(message: "返回参数错误")
                }
            } else {
                QToast(message: message)
            }
        })
    }

    func executeValidationTask(withValidate param: GT3ValidationParam, completion: @escaping (Bool, GT3Error?) -> Void) {
        delegate?.asyncTaskValidation(scene: scene, parameters: param, complation: completion)
    }

    func cancel() {
    }
}

protocol CaptchaAsyncTaskDelegate: NSObjectProtocol {
    func asyncTaskValidation(scene: SiSYPHEAuth.SMSCodeType,
                             parameters: GT3ValidationParam,
                             complation: (Bool, GT3Error?) -> Void)
}
