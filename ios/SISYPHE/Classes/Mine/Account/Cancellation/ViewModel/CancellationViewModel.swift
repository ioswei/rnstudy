//
//  CancellationViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/1/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import class RxSwift.PublishSubject
import protocol RxSwift.ReactiveCompatible

import Foundation
import RxCocoa
import GT3Captcha

/// 账号注销申请状态
enum CancellationStatus: String {
    /// 未申请
    case none = "NONE"
    /// 待审核
    case waiting = "WAIT_PROCESS"
    /// 审核通过
    case success = "PASS"
    /// 审核驳回
    case reject = "NOT_PASS"
    /// 已撤销
    case revoke = "CANCEL"
}

class CancellationViewModel: SiSYPHEAuthViewModel {
    
    lazy var agreementConfirmed = BehaviorRelay<Bool>(value: false)
    lazy var manualConfirmed = BehaviorRelay<Bool>(value: false)
    lazy var checklist = BehaviorRelay<CancellationChecklist>(value: CancellationChecklist())
    lazy var status = PublishSubject<CancellationStatus>()
    lazy var retainItems = BehaviorRelay<RetainItems>(value: RetainItems())
    lazy var codeButtonTitle = BehaviorRelay<String>(value: (R.string.localizable.commonCodeButtonTitle()))
    
    private lazy var userDefaults = UserDefaults(suiteName: "CancellationRejection")!
    
    var rejectionPresented: Bool {
        get {
            return self.userDefaults.bool(forKey: "kPresented\(SiSYPHEAuth.mobile)")
        }
        set {
            if newValue {
                self.userDefaults.set(newValue, forKey: "kPresented\(SiSYPHEAuth.mobile)")
            } else {
                self.userDefaults.removeObject(forKey: "kPresented\(SiSYPHEAuth.mobile)")
            }
        }
    }
    
    func fetchCancellationStatus() {
        QLoadActivity.share.loading()
        SiSYPHEAuth.fetchCancellationStatus { success, dictionary, message in
            QLoadActivity.share.dismiss()
            if success {
                let statusValue = dictionary?["applyStatus"] as? String ?? "NONE"
                let status = CancellationStatus(rawValue: statusValue) ?? .none
                self.status.onNext(status)
            } else {
                QToast(message: message)
            }
        }
    }
    
    func fetchCancellationChecklist() {
        SiSYPHEAuth.cancellationChecklist { success, dictionary, message in
            if success {
                if let dictionary = dictionary, let checklist = CancellationChecklist.deserialize(from: dictionary) {
                    self.checklist.accept(checklist)
                } else {
                    QToast(message: "获取注销预览信息失败")
                }
            } else {
                QToast(message: message)
            }
        }
    }
    
    func fetchRetainItems() {
        QNetworking.request(UserApi.retainItems.mapi) { response in
            if response.code == .success {
                if let retainItems = response.transform(type: RetainItems.self) {
                    self.retainItems.accept(retainItems)
                } else {
                    QToast(message: "解析用户权益信息失败")
                }
            } else {
                QToast(message: response.message ?? "获取用户权益信息失败")
            }
        }
    }
    
    func requestSMSCode() {
        self.registerCaptcha(scene: .writeOff)
    }
    
    func getCode(mobile: String, type: SiSYPHEAuth.SMSCodeType, validation: [String: Any]?) {
        let areaCode = SiSYPHEAuth.areaCode

        QLoadActivity.share.loading()
        SiSYPHEAuth.sendSMSCode(phone: mobile, phoneAreaCode: areaCode, type: .writeOff, validationParameters: validation, completion: { (result, message) in
            QLoadActivity.share.dismiss()
            if result {
                // 发送成功开始倒计时
                Observable<Int>.timer(RxTimeInterval.seconds(0), period: RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
                    .map({ 60 - $0 })
                    .filter({ $0 >= 0 })
                    .subscribe(onNext: { [weak self] (second) in
                        guard let self = self else { return }
                        self.codeButtonTitle.accept(second == 0 ? R.string.localizable.commonCodeButtonResendTitle() : "(\(second)s后重新发送)")
                    }).disposed(by: self.rx.disposeBag)
            }
            QToast(message: result ? "验证码发送成功" : message)
        })
    }
    
    func submitCancellation(reason: String, smsCode: String) {
        SiSYPHEAuth.cancellationApply(reason: reason, smsCode: smsCode) { success, message in
            if success {
                self.resultObject.onNext(.next(nil))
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
            let phone = SiSYPHEAuth.mobile
            self.getCode(mobile: phone.withoutSpacesAndNewLines, type: scene, validation: result)
        } else {
            QToast(message: parameters.message ?? "验证失败")
        }
        complation(parameters.code == "1", nil)
        return result
    }
}
