//
//  QAuthVModel.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/14.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//


import UIKit
import class RxRelay.BehaviorRelay
import class RxSwift.Observable

import Foundation
import GT3Captcha

class QAuthVModel: SiSYPHEAuthViewModel {
    
    /// 三方登录绑定手机号
    var relCode = ""
    /// 三方渠道
    var thirdParty = SiSYPHEAuth.ThirdParty.unknown
    
    var areaCode = SiSYPHEAuth.PhoneAreaCode.mainland
    
    struct Input {
        let password: Observable<String>
        let repeatPassword: Observable<String>
        let confirmButtonTap: Observable<Void>
    }
    
    let token = BehaviorRelay<String>(value: "")
    let mobile = BehaviorRelay<String>(value: "")
    let password = BehaviorRelay<String>(value: "")
    let repeatPassword = BehaviorRelay<String>(value: "")
    let code = BehaviorRelay<String>(value: "")
    /// 找回密码返回结果
    let response = BehaviorRelay<(Bool, String)>(value: (false, ""))
    
    struct Output {
        let confirmButtonEnable: Observable<Bool>
        let passwordEqual: Observable<Bool>
    }
    
    func transform(_ input: Input) -> Output {
        let passwordEqual = BehaviorRelay<Bool>(value: false)
        
//        //验证码验证有效
//        let codeVerify = self.code.map { $0.count == 6 }.share(replay: 1)
//        
//        ///手机号码限制
//        let mobileVerify = self.mobile.map({ $0.withoutSpacesAndNewLines.count > 0 }).share(replay: 1)
        
        let passwordText = input.password.map { (text) -> String in
            var temp = text.withoutSpacesAndNewLines
            if temp.count > 24 {//长度不能超过24位
                temp = String(text.prefix(24))
            }
            return temp
        }.share(replay: 1)
        //反馈给UI
        passwordText.bind(to: self.password).disposed(by: rx.disposeBag)
        
        //证有效
        let passwordVerify = passwordText.map { $0.count >= 6 && $0.count <= 24 }.share(replay: 1)
        
        let repeatPasswordText = input.repeatPassword.map { (text) -> String in
            var temp = text.withoutSpacesAndNewLines
            if temp.count > 24 {//长度不能超过24位
                temp = String(text.prefix(24))
            }
            return temp
        }.share(replay: 1)
        //反馈给UI
        repeatPasswordText.bind(to: self.repeatPassword).disposed(by: rx.disposeBag)
        self.password.map { [weak self] (text) -> Bool in
            guard let self = self else { return false }
            if text == self.repeatPassword.value && text.trimmed.count > 0 {
                return true
            }
            return false
        }.bind(to: passwordEqual).disposed(by: rx.disposeBag)
        self.repeatPassword.map { [weak self] (text) -> Bool in
            guard let self = self else { return false }
            if text == self.password.value && text.trimmed.count > 0 {
                return true
            }
            return false
        }.bind(to: passwordEqual).disposed(by: rx.disposeBag)
        
        //验证有效
        let repeatPasswordVerify = repeatPasswordText.map { $0.count >= 6 && $0.count <= 24 }.share(replay: 1)
        
        //注册按钮点击密码不相同提示
        let passwordShowTip = input.confirmButtonTap.map { passwordEqual.value }.share(replay: 1)
        //注册按钮点击请求接口
        input.confirmButtonTap.subscribe { [weak self] (_) in
            guard passwordEqual.value, let self = self else { return }
            self.forget(token: self.token.value, password: self.password.value)
        }.disposed(by: rx.disposeBag)
        
        // 确定按钮可点击
        let confirmEnable = Observable.combineLatest(
//            mobileVerify,
            passwordVerify,
            repeatPasswordVerify
//            codeVerify
        ) { $0 && $1 }.share(replay: 1)
        
        return Output(
            confirmButtonEnable: confirmEnable,
            passwordEqual: passwordShowTip
        )
    }
    
}

extension QAuthVModel {
    func forget(token: String, password: String) {
        QLoadActivity.share.loading()
        SiSYPHEAuth.resetPassword(token: token, password: password) { (result, message) in
            QLoadActivity.share.dismiss()
            if result {
                self.response.accept((result, message))
            } else {
                QToast(message: message)
            }
        }
    }
}
