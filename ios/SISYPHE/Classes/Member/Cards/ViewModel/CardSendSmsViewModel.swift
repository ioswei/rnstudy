//
//  CardSendSmsViewModel.swift
//  SISYPHE
//
//  Created by Link on 2022/4/24.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import class RxRelay.BehaviorRelay
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible

import UIKit

/// 发送验证码类型
enum SendSMSType: String{
    case MODIFY_PASSWORD // 验证码业务类型修改密码
    case CANCEL_LOCK // 解锁
    case LOSS // 挂失
    case CANCEL_LOSS // 解挂
    case UNBIND_CERTIFICATE // 解绑卡
    case EXCHANGE_CERTIFICATE // 换卡
    case CHECK_NUMBER // 自定义查看完成卡号
    case FAMILY_CANCEL_VERIFICATION_SMS // 副卡注销
    var storeKey: String{
        return "cardSMSCodeTime_\(self.rawValue)"
    }
}

class CardSendSmsViewModel: QViewModel {
    var countDownTitle = BehaviorRelay<String>(value: R.string.localizable.commonCodeButtonTitle())
    
    func getLatestSMSCodeTime(type: SendSMSType) -> Date {
        return UserDefaults.standard.value(forKey: type.storeKey) as? Date ?? Date(timeIntervalSince1970: 0)
    }
    
    func setLatestSMSCodeTime(type: SendSMSType) {
        UserDefaults.standard.setValue(Date(), forKey: type.storeKey)
    }
    
    /// 发送验证码
    func valueCardSendSMS(businessType:SendSMSType) {
        let parameters = ["businessType": businessType.rawValue, "phone": SiSYPHEAuth.mobile, "phoneAreaCode":SiSYPHEAuth.areaCode.displayText]
        QNetworking.request(CardsApi.valueCardSendSMS(parameters: parameters).mapi) { (response) in
            if response.code == .netLost { return }
            if response.code == .success {
                self.setLatestSMSCodeTime(type: businessType)
                self.startTimer(type: businessType)
                QToast(message: "发送成功")
            }else{
                QToast(message: response.message ?? "发送失败，请稍后再试")
            }
        }
    }
    
    /// 验证短信
    func valueCardVerifyVerificationCode(verificationCode:String, businessType: String, resultBlock: (() -> Void)? = nil) {
        let parameters = ["phone": SiSYPHEAuth.mobile, "phoneAreaCode":SiSYPHEAuth.areaCode.displayText,"verificationCode":verificationCode,"businessType":businessType]
        QNetworking.request(CardsApi.valueCardVerifyVerificationCode(parameters: parameters).mapi) { response in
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
    
    /// 查看完成储值卡验证码
    func getFullCardNumberSendSMS() {
        let parameters = ["phone": SiSYPHEAuth.mobile, "phoneAreaCode":SiSYPHEAuth.areaCode.displayText]
        QNetworking.request(CardsApi.getFullCardNumberSendSMS(parameters: parameters).mapi) { (response) in
            if response.code == .netLost { return }
            if response.code == .success {
                self.setLatestSMSCodeTime(type: .CHECK_NUMBER)
                if response.code == .success {
                    self.startTimer(type: .CHECK_NUMBER)
                    QToast(message: "发送成功")
                }else{
                    QToast(message: response.message ?? "发送失败，请稍后再试")
                }
            } else {
                QToast(message: response.message ?? "发送失败，请稍后再试")
            }
        }
    }
    
    func startTimer(type: SendSMSType) {
        let latestSMSCodeTime = self.getLatestSMSCodeTime(type: type)
        let passedSeconds: Int = Date().timeIntervalSince(latestSMSCodeTime).int
        if passedSeconds > 60 { return }
        Observable<Int>.timer(RxTimeInterval.seconds(0), period: RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
            .map({ 60 - passedSeconds - $0 })
            .filter({ $0 >= 0 })
            .subscribe(onNext: { [weak self] (leftSeconds) in
                guard let self = self else { return }
                self.countDownTitle.accept("\(leftSeconds)")
            }).disposed(by: self.rx.disposeBag)
    }
}
