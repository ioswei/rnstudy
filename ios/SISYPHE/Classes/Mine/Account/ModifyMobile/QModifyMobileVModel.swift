//
//  QModedifyMobileVModel.swift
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


class QModedifyMobileVModel: QViewModel {

    var areaCode = SiSYPHEAuth.PhoneAreaCode.mainland
    /// 验证码验证签名
    var codeSign: String?

    struct Input {
        let mobile: Observable<String>
        let code: Observable<String>
        let codeButtonTap: Observable<Void>
        let registButtonTap: Observable<Void>
    }

    let codeButtonTitle = BehaviorRelay<String>(value: (R.string.localizable.commonCodeButtonTitle()))

    let mobile = BehaviorRelay<String>(value: "")
    let code = BehaviorRelay<String>(value: "")
    var isNew = false

    struct Output {
        let codeButtonEnable: Observable<Bool>
        let registButtonEnable: Observable<Bool>
    }

    func transform(_ input: Input) -> Output {
        let codeEnable = BehaviorRelay<Bool>(value: true)

        //手机号验证有效
        let mobileVerify = self.mobile.map { $0.withoutSpacesAndNewLines.count > 0 }.share(replay: 1)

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

        //验证码按钮可点击
        if self.isNew {
            Observable.combineLatest(
                mobileVerify,
                self.codeButtonTitle.map({ !$0.contains("s") })
            ).map({ $0 && $1 }).bind(to: codeEnable).disposed(by: self.rx.disposeBag)
        } else {
            self.codeButtonTitle.map({ !$0.contains("s") }).bind(to: codeEnable).disposed(by: rx.disposeBag)
        }

        //验证码请求
        input.codeButtonTap.subscribe { [weak self] (_) in
            guard let self = self else { return }
            if self.isNew {
                // 新手机获取验证码
                self.checkPhone()
            } else {
                // 原手机获取验证码
                self.sendCodeToOldPhone()
            }
        }.disposed(by: rx.disposeBag)

        //按钮点击请求接口
        input.registButtonTap.subscribe { [weak self] (_) in
            guard let self = self else { return }
            if self.isNew {
                self.verifyNewPhone(with: self.code.value)
            } else {
                // 验证原手机
                self.verifyOldPhone(with: self.code.value)
            }
        }.disposed(by: rx.disposeBag)

        //注册按钮可点击
        let registEnable = Observable.combineLatest(
            mobileVerify,
            codeVerify
        ) { $0 && $1 }.share(replay: 1)

        return Output(
            codeButtonEnable: codeEnable.asObservable(),
            registButtonEnable: registEnable
        )
    }
}

extension QModedifyMobileVModel {

    /// 发送验证码到原手机
    func sendCodeToOldPhone() {
        QLoadActivity.share.loading()
        SiSYPHEAuth.sendSMSCodeToOrigin(completion: { (result, message) in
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

    func verifyOldPhone(with code: String) {
        QLoadActivity.share.loading()
        SiSYPHEAuth.verifyOriginPhone(code: self.code.value, completion: { (result, sign, message) in
            QLoadActivity.share.dismiss()
            if result {
                if let sign = sign {
                    self.codeSign = sign
                    self.refreshObject.onNext(nil)
                } else {
                    QToast(message: "数据解析出错")
                }
            } else {
                QToast(message: message)
            }
        })
    }

    func checkPhone() {
        SiSYPHEAuth.checkPhone(phone: self.mobile.value.withoutSpacesAndNewLines,
                               phoneAreaCode: self.areaCode,
                               completion: { (success, message) in
                                if success {
                                    self.sendCodeToNewPhone()
                                } else {
                                    QToast(message: message)
                                }
                               })
    }

    func sendCodeToNewPhone() {
        guard let sign = self.codeSign else {
            QToast(message: "参数错误")
            return
        }
        QLoadActivity.share.loading()
        SiSYPHEAuth.sendSMSCodeToNew(phone: self.mobile.value.withoutSpacesAndNewLines,
                                     phoneAreaCode: self.areaCode,
                                     sign: sign,
                                     completion: { (result, message) in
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

    func verifyNewPhone(with code: String) {
        QLoadActivity.share.loading()
        SiSYPHEAuth.changePhone(phone: self.mobile.value.withoutSpacesAndNewLines,
                                phoneAreaCode: self.areaCode,
                                smsCode: code,
                                completion: { (result, message) in
                                    QLoadActivity.share.dismiss()
                                    if result {
                                        self.refreshObject.onNext(nil)
                                        QToast(message: "手机号修改成功")
                                    } else {
                                        QToast(message: message)
                                    }
                                })
    }
}
