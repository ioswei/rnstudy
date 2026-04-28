//
//  QModedifyPasswordVModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible

import UIKit
import RxCocoa

import GT3Captcha

class QModedifyPasswordVModel: SiSYPHEAuthViewModel {
    struct Input {
        let password: Observable<String>
        let repetPassword: Observable<String>
        let code: Observable<String>
        let codeButtonTap: Observable<Void>
        let registButtonTap: Observable<Void>
    }

    let password = BehaviorRelay<String>(value: "")
    let repetPassword = BehaviorRelay<String>(value: "")
    let code = BehaviorRelay<String>(value: "")

    let codeButtonTitle = BehaviorRelay<String>(value: (R.string.localizable.commonCodeButtonTitle()))

    struct Output {
        let codeButtonEnable: Observable<Bool>
        let registButtonEnable: Observable<Bool>
        let passwordEqual: Observable<Bool>
    }

    func transform(_ input: Input) -> Output {
        let passwordEqual = BehaviorRelay<Bool>(value: false)
        let codeEnable = BehaviorRelay<Bool>(value: true)

        let passwordText = input.password.map { (text) -> String in
            var temp = text.withoutSpacesAndNewLines
            if temp.count > 24 {//长度不能超过24位
                temp = String(text.prefix(24))
            }
            return temp
        }.share(replay: 1)
        //反馈给UI
        passwordText.bind(to: self.password).disposed(by: self.rx.disposeBag)
        //证有效
        let passwordVerify = passwordText.map { $0.count >= 6 && $0.count <= 24 }.share(replay: 1)

        ///验证码码限制
        let codeText = input.code.map { (text) -> String in
            var temp = text.withoutSpacesAndNewLines
            if !temp.isDigits && temp.count > 0 {//不能为非数值
                temp = String(temp.prefix(temp.count-1))
            }
            if temp.count > 6 {//长度不能超过11位
                temp = String(temp.prefix(6))
            }
            return temp
        }.share(replay: 1)
        //反馈给UI
        codeText.bind(to: self.code).disposed(by: rx.disposeBag)
        //验证码验证有效
        let codeVerify = codeText.map { $0.count == 6 }.share(replay: 1)

        let repetPasswordText = input.repetPassword.map { (text) -> String in
            var temp = text.withoutSpacesAndNewLines
            if temp.count > 24 {//长度不能超过24位
                temp = String(text.prefix(24))
            }
            return temp
        }.share(replay: 1)
        //反馈给UI
        repetPasswordText.bind(to: self.repetPassword).disposed(by: rx.disposeBag)
        repetPasswordText.map { $0 == self.password.value }.bind(to: passwordEqual).disposed(by: rx.disposeBag)

        //验证有效
        let repetPasswordVerify = repetPasswordText.map { $0.count >= 6 && $0.count <= 24 }.share(replay: 1)

        self.codeButtonTitle.map({ !$0.contains("s") }).bind(to: codeEnable).disposed(by: self.rx.disposeBag)

        //验证码请求
        input.codeButtonTap.subscribe { (_) in
            self.checkPhone()
        }.disposed(by: rx.disposeBag)

        //注册按钮点击密码不相同提示
        let passwordShowTip = input.registButtonTap.map { passwordEqual.value }.share(replay: 1)
        //注册按钮点击请求接口
        input.registButtonTap.subscribe { [weak self] (_) in
            guard let self = self, passwordEqual.value else { return }
            self.updatePassword(code: self.code.value, password: self.password.value)
        }.disposed(by: rx.disposeBag)

        //注册按钮可点击
        let registEnable = Observable.combineLatest(
            passwordVerify,
            repetPasswordVerify,
            codeVerify
        ) { $0 && $1 && $2 }.share(replay: 1)

        return Output(
            codeButtonEnable: codeEnable.asObservable(),
            registButtonEnable: registEnable,
            passwordEqual: passwordShowTip
        )
    }
    
    ///重写父类方法
    @discardableResult
    override func handleCaptchaValidation(scene: SiSYPHEAuth.SMSCodeType,
                                          parameters: GT3ValidationParam,
                                          complation: (Bool, GT3Error?) -> Void) -> [String : Any]? {
        let result = super.handleCaptchaValidation(scene: scene, parameters: parameters, complation: complation)
        if parameters.code == "1" {
            let mobile = (SiSYPHEAuth.userModel?.accountResponse?.phone ?? "").withoutSpacesAndNewLines
            self.getCode(mobile: mobile, type: scene, validation: result)
        } else {
            QToast(message: parameters.message ?? "验证失败")
        }
        complation(parameters.code == "1", nil)
        return result
    }
}

extension QModedifyPasswordVModel {

    func checkPhone() {
        self.registerCaptcha(scene: .changePassword)
    }

    func getCode(mobile: String, type: SiSYPHEAuth.SMSCodeType, validation: [String: Any]?) {
        QLoadActivity.share.loading()
        let areaCode = SiSYPHEAuth.userModel?.accountResponse?.phoneAreaCode ?? .mainland

        SiSYPHEAuth.sendSMSCode(phone: mobile, phoneAreaCode: areaCode, type: .changePassword, validationParameters: validation, completion: { (result, message) in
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

    func updatePassword(code: String, password: String) {
        QLoadActivity.share.loading()
        SiSYPHEAuth.modifyPassword(password: password, smsCode: code, completion: { (result, message) in
            QLoadActivity.share.dismiss()
            if result {
                self.refreshObject.onNext(nil)
                QToast(message: "密码修改成功，请重新登录")
            } else {
                QToast(message: message)
            }
        })
    }
}
