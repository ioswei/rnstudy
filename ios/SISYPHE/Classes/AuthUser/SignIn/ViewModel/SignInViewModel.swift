//
//  SignInViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/14.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.MainScheduler
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import let SiSYPHEBase.QNotification

import Foundation
import GT3Captcha
import RxCocoa

enum SignInAction {
    case smsCode(result: Bool, message: String)
    case codeSignIn(result: Bool, message: String)
    case passwordSignIn(result: Bool, message: String)
    case userInfo(result: Bool, firstTime: Bool, message: String)
}

/// 验证码/ 密码/忘记密码
enum PhoneCheckScene {
    case codeSignIn
    case passwordSignIn
    case forgetCode
    case bindPhone
}

class SignInViewModel: SiSYPHEAuthViewModel {
    var agreement = BehaviorRelay<Bool>(value: false)
    /// 新增密码用户协议，需要单独同意
    var passwordAgreement = BehaviorRelay<Bool>(value: false)
    var mobileInput = BehaviorRelay<String>(value: "")
    var codeInput = BehaviorRelay<String>(value: "")
    var passwordInput = BehaviorRelay<String>(value: "")
    var areaCode = SiSYPHEAuth.PhoneAreaCode.mainland

    var newSearchViewModel = NewSearchViewModel()

    var countDownTitle = BehaviorRelay<String>(value: R.string.localizable.commonCodeButtonTitle())

    /// 手机号绑定
    var relCode = ""
    var thirdParty = SiSYPHEAuth.ThirdParty.unknown

    private var codeSignLoading = false

    /// 检测手机号
    /// - Parameter scene: 登录类型
    func checkPhone(scene: PhoneCheckScene) {
        SiSYPHEAuth.checkPhone(phone: self.mobileInput.value.withoutSpacesAndNewLines,
                               phoneAreaCode: self.areaCode,
                               completion: { success, message in
                                   if success {
                                       switch scene {
                                       case .codeSignIn:
                                           self.registerCaptcha(scene: .signIn)
                                       case .passwordSignIn:
                                           self.passwordSignIn()
                                       case .forgetCode:
                                           self.registerCaptcha(scene: .retrievePassword)
                                       case .bindPhone:
                                           self.registerCaptcha(scene: .bind)
                                       }
                                   } else {
                                       if scene == .passwordSignIn {
                                           self.resultObject.onNext(.next(SignInAction.passwordSignIn(result: false, message: message)))
                                       } else {
                                           self.resultObject.onNext(.toast(message))
                                       }
                                   }
                               })
    }

    /// 验证码登录/忘记密码 手机号验证/三方登录绑定手机号
    func loadSMSCode(validation: [String: Any]?, type: SiSYPHEAuth.SMSCodeType) {
        QLoadActivity.share.loading()
        SiSYPHEAuth.sendSMSCode(phone: self.mobileInput.value.withoutSpacesAndNewLines,
                                phoneAreaCode: self.areaCode,
                                type: type,
                                validationParameters: validation,
                                completion: { result, message in
                                    QLoadActivity.share.dismiss()
                                    if result {
                                        self.startTimer()
                                    } else {
                                        self.resultObject.onNext(.toast(message))
                                    }
                                    self.resultObject.onNext(.next(SignInAction.smsCode(result: result, message: message)))
                                })
    }

    func startTimer() {
        let latestSMSCodeTime = SiSYPHEAuth.latestSMSCodeTime
        let passedSeconds: Int = Date().timeIntervalSince(latestSMSCodeTime).int
        if passedSeconds > 60 { return }
        Observable<Int>.timer(RxTimeInterval.seconds(0), period: RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
            .map({ 60 - passedSeconds - $0 })
            .filter({ $0 >= 0 })
            .subscribe(onNext: { [weak self] leftSeconds in
                guard let self = self else { return }
                self.countDownTitle.accept(leftSeconds == 0 ? R.string.localizable.commonCodeButtonResendTitle() : "\(leftSeconds)秒后重新获取")
            }).disposed(by: self.rx.disposeBag)
    }

//    #warning("概率要改/重置密码中使用 ")
    /// 忘记密码 验证码验证
    func forgetCodeValidation() {
        QLoadActivity.share.loading()

        SiSYPHEAuth.verifySMSCode(phone: self.mobileInput.value.withoutSpacesAndNewLines, phoneAreaCode: self.areaCode, type: .retrievePassword, code: self.codeInput.value) { result, message in
            QLoadActivity.share.dismiss()
            self.resultObject.onNext(.next(SignInAction.smsCode(result: result, message: message)))
        }
//        SiSYPHEAuth.signIn(phone: self.mobileInput.value.withoutSpacesAndNewLines,
//                           phoneAreaCode: self.areaCode,
//                           smsCode: self.codeInput.value,
//                           completion: { (result, _, message) in
//            if result {
        ////                self.uploadLocalSearchHistory()
//                QLoadActivity.share.dismiss()
//                self.resultObject.onNext(.next(SignInAction.smsCode(result: result, message: message)))
//            } else {
//                QLoadActivity.share.dismiss()
//                self.resultObject.onNext(.next(SignInAction.smsCode(result: result, message: message)))
//            }
//        })
    }

    /// 验证码登录
    func codeSignIn() {
        if self.codeSignLoading {
            return
        }

        self.codeSignLoading = true
        QLoadActivity.share.loading()
        SiSYPHEAuth.signIn(phone: self.mobileInput.value.withoutSpacesAndNewLines,
                           phoneAreaCode: self.areaCode,
                           smsCode: self.codeInput.value,
                           completion: { result, _, message in
                               if result {
//                self.uploadLocalSearchHistory()
                                   self.loadUserInfo()
                               } else {
                                   QLoadActivity.share.dismiss()
                                   self.resultObject.onNext(.next(SignInAction.codeSignIn(result: result, message: message)))
                               }
                               self.codeSignLoading = false
                           })
    }

    /// 账号密码登录
    func passwordSignIn(validation: [String: Any]? = nil) {
        QLoadActivity.share.loading()
        SiSYPHEAuth.signIn(phone: self.mobileInput.value.withoutSpacesAndNewLines,
                           phoneAreaCode: self.areaCode,
                           password: self.passwordInput.value,
                           validationParameters: validation,
                           completion: { result, needCaptch, message in
                               if needCaptch {
                                   self.registerCaptcha(scene: .passwordSignIn)
                                   QLoadActivity.share.dismiss()
                                   return
                               }
                               if result {
//                self.uploadLocalSearchHistory()
                                   self.resultObject.onNext(.next(SignInAction.passwordSignIn(result: true, message: message)))
                                   self.loadUserInfo()
                               } else {
                                   QLoadActivity.share.dismiss()
                                   self.resultObject.onNext(.next(SignInAction.passwordSignIn(result: false, message: message)))
                               }
                           })
    }

    /// 三方登录绑定手机号
    func bindPhone() {
        QLoadActivity.share.loading()
        SiSYPHEAuth.signIn(phone: self.mobileInput.value.withoutSpacesAndNewLines,
                           phoneAreaCode: self.areaCode,
                           smsCode: self.codeInput.value,
                           relCode: self.relCode,
                           completion: { result, bindOther, message in
                               if result {
                                   self.loadUserInfo()
                               } else {
                                   QLoadActivity.share.dismiss()
                                   if bindOther {
                                       var third = ""
                                       if self.thirdParty == .wechat {
                                           third = "微信"
                                       } else if self.thirdParty == .apple {
                                           third = "AppleID"
                                       }
                                       let alertView = CommonAlertView(title: "提示", message: "该手机号已绑定其他\(third)账号")
                                       var attributes = alertView.messageAttributes
                                       let paragraphStyle = NSMutableParagraphStyle()
                                       paragraphStyle.alignment = .center
                                       attributes[.paragraphStyle] = paragraphStyle
                                       alertView.messageAttributes = attributes
                                       alertView.actions = [CommonAlertAction(title: "关闭", handler: { [weak self] in
                                           self?.resultObject.onNext(.failed)
                                       })]
                                       alertView.show()
                                       self.resultObject.onNext(.next(""))
                                   } else {
                                       QToast(message: message)
                                       self.resultObject.onNext(.next(""))
                                   }
                               }
                           })
    }

    func loadUserInfo() {
        QLoadActivity.share.loading()
        var userInfoFetched = false
        var firstTime = false
        var failReason = ""
        let group = DispatchGroup()
        group.enter()
        SiSYPHEAuth.loadUserInfo(completion: { result, message in
            if !result {
                failReason = message
            } else {
                userInfoFetched = true
            }
            group.leave()
        })
        group.enter()
        SiSYPHEAuth.fetchSignInInfo { result in
            firstTime = result
            group.leave()
        }
        group.notify(queue: .main) {
            QLoadActivity.share.dismiss()
            if userInfoFetched {
                QLoadUserConfiguration.loadConfiguration()
            } else {
                SiSYPHEAuth.clear()
            }
            self.resultObject.onNext(.next(SignInAction.userInfo(
                result: userInfoFetched, firstTime: firstTime, message: failReason
            )))
        }
    }

    @discardableResult
    override func handleCaptchaValidation(scene: SiSYPHEAuth.SMSCodeType,
                                          parameters: GT3ValidationParam,
                                          complation: (Bool, GT3Error?) -> Void) -> [String: Any]? {
        let result = super.handleCaptchaValidation(scene: scene, parameters: parameters, complation: complation)
        if parameters.code == "1" {
            switch scene {
            case .signIn:
                self.loadSMSCode(validation: result, type: SiSYPHEAuth.SMSCodeType.signIn)
            case .passwordSignIn:
                self.passwordSignIn(validation: result)
            case .retrievePassword:
                self.loadSMSCode(validation: result, type: SiSYPHEAuth.SMSCodeType.retrievePassword)
            case .bind:
                self.loadSMSCode(validation: result, type: SiSYPHEAuth.SMSCodeType.signIn)
            default:
                break
            }
        } else {
            self.resultObject.onNext(.toast(parameters.message ?? "验证失败"))
        }
        complation(parameters.code == "1", nil)
        return result
    }
}

extension SignInViewModel {
    /// 是否显示三方登录信息（默认不显示三方登录）
    static var thirdPartVisible = false
}
