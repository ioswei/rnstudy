//
//  ThirdPartSignInViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/22.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.PublishSubject
import SiSYPHEUrlRoutes

import UIKit

class ThirdPartSignInViewModel: SignInViewModel {
    let bindMobile = PublishSubject<(SiSYPHEAuth.ThirdParty, String)>()

    let errorAgreeBlock = BehaviorRelay<Bool>(value: false)

    /// 是否使用toast提示错误
    var isToastError = false

    /// 是否账号密码登陆
    var isPasswordLogin = false

    func callWechatApp() {
        if isPasswordLogin {
            if !self.passwordAgreement.value {
                self.errorAgreeBlock.accept(true)
                return
            }
        } else {
            if !self.agreement.value {
                if isToastError {
                    QToast(message: "请同意服务条款")
                } else {
                    self.errorAgreeBlock.accept(true)
                }
                return
            }
        }

        QLoadActivity.share.loading()
        SiSYPHEAuth.loadWechatParameters(completion: { result, _ in
            QLoadActivity.share.dismiss()
            if result {
                QWeixin.exp_registerApp(appId: SiSYPHEAuth.wechatAppId)
                QWeixin.share.exp_authInfoResult(scope: SiSYPHEAuth.wechatScope,
                                                 codeResult: { wechatResult, resultCode in
                                                     if wechatResult {
                                                         self.wechatSignIn(with: resultCode, state: SiSYPHEAuth.wechatState)
                                                     }
                                                 })
            } else {
                QToast(message: "获取微信登录参数失败，请重试")
            }
        })
    }

    func wechatSignIn(with code: String, state: String) {
        QLoadActivity.share.loading()
        SiSYPHEAuth.wechatSignIn(code: code, state: state, completion: { result, noneMobile, message in
            if result {
                self.loadUserInfo()
            } else {
                QLoadActivity.share.dismiss()
                if let none = noneMobile {
                    /// 绑定手机号
                    routeToURL(URLPathMap.routeBindMobileVC, ["relCode": none, "thirdParty": SiSYPHEAuth.ThirdParty.wechat])
                } else {
                    QToast(message: message)
                }
            }
        })
    }

    func callAplleSignIn() {
        if #available(iOS 13.0, *) {
            if isPasswordLogin {
                if !self.passwordAgreement.value {
                    self.errorAgreeBlock.accept(true)
                    return
                }
            } else {
                if !self.agreement.value {
                    if isToastError {
                        QToast(message: "请同意服务条款")
                    } else {
                        self.errorAgreeBlock.accept(true)
                    }
                    return
                }
            }

            QAppleSign.share.request { auth in
                if let tokenData = auth.identityToken,
                   let token = String(data: tokenData, encoding: .utf8) {
                    let user = auth.user
                    self.appleSignIn(code: user, token: token)
                } else {
                    QToast(message: "授权失败")
                }
            }
        }
    }

    func appleSignIn(code: String, token: String) {
        QLoadActivity.share.loading()
        SiSYPHEAuth.appleSignIn(identityToken: token, userID: code, completion: { result, noneMobile, message in
            if result {
                self.loadUserInfo()
            } else {
                QLoadActivity.share.dismiss()
                if let none = noneMobile {
                    /// 绑定手机号
                    routeToURL(URLPathMap.routeBindMobileVC, ["relCode": none, "thirdParty": SiSYPHEAuth.ThirdParty.apple])
                } else {
                    QToast(message: message)
                }
            }
        })
    }
}
