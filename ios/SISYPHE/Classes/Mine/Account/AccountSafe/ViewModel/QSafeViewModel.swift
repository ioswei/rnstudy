//
//  QSafeViewModel.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/9/24.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//


import Foundation
import RxCocoa

class QSafeViewModel: QViewModel {

    /// 绑定苹果ID
    func bindApple() {
        if #available(iOS 13.0, *) {
            QAppleSign.share.request { (auth) in
                if let tokenData = auth.identityToken,
                   let token = String(data: tokenData, encoding: .utf8) {
                    let user = auth.user
                    QLoadActivity.share.loading()
                    SiSYPHEAuth.bindAppleID(identityToken: token, userId: user, completion: { (result, bindOther, message) in
                        if result {
                            self.loadUserInfo()
                        } else {
                            QLoadActivity.share.dismiss()
                            if bindOther {
                                let alertView = CommonAlertView(title: "提示", message: "该AppleID已绑定其他账号")
                                var attributes = alertView.messageAttributes
                                let paragraphStyle = NSMutableParagraphStyle()
                                paragraphStyle.alignment = .center
                                attributes[.paragraphStyle] = paragraphStyle
                                alertView.messageAttributes = attributes
                                alertView.actions = [CommonAlertAction(title: "关闭")]
                                alertView.show()
                            } else {
                                QToast(message: message)
                            }
                        }
                    })
                } else {
                    QToast(message: "授权失败")
                }
            }
        }
    }

    /// 解绑苹果ID
    func unbindApple() {
        QLoadActivity.share.loading()
        SiSYPHEAuth.unbinding(thirdParty: .apple, completion: { (result, message) in
            QLoadActivity.share.dismiss()
            if result {
                self.refreshObject.onNext(nil)
                QToast(message: "解绑苹果成功")
            } else {
                QToast(message: message)
            }
        })
    }

    /// 绑定微信
    func bindWechat() {
        SiSYPHEAuth.loadWechatParameters(completion: { (result, message) in
            QLoadActivity.share.dismiss()
            if result {
                QWeixin.exp_registerApp(appId: SiSYPHEAuth.wechatAppId)
                QWeixin.share.exp_authInfoResult(scope: SiSYPHEAuth.wechatScope, codeResult: { (wechatResult, resultCode) in
                    if wechatResult {
                        QLoadActivity.share.loading()
                        SiSYPHEAuth.bindWechat(code: resultCode, state: SiSYPHEAuth.wechatState, completion: { (result, bindOther, message) in
                            if result {
                                self.loadUserInfo()
                            } else {
                                QLoadActivity.share.dismiss()
                                if bindOther {
                                    let alertView = CommonAlertView(title: "提示", message: "该微信号已绑定其他账号")
                                    var attributes = alertView.messageAttributes
                                    let paragraphStyle = NSMutableParagraphStyle()
                                    paragraphStyle.alignment = .center
                                    attributes[.paragraphStyle] = paragraphStyle
                                    alertView.messageAttributes = attributes
                                    alertView.actions = [CommonAlertAction(title: "关闭")]
                                    alertView.show()
                                } else {
                                    QToast(message: message)
                                }
                            }
                        })
                    }
                })
            } else {
                QToast(message: "获取微信登录参数失败，请重试")
            }
        })
    }

    /// 解绑微信
    func unbindWechat() {
        QLoadActivity.share.loading()
        SiSYPHEAuth.unbinding(thirdParty: .wechat, completion: { (result, message) in
            QLoadActivity.share.dismiss()
            if result {
                self.refreshObject.onNext(nil)
                QToast(message: "解绑微信成功")
            } else {
                QToast(message: message)
            }
        })
    }

    private func loadUserInfo() {
        SiSYPHEAuth.loadUserInfo(completion: { (result, message) in
            if result {
                if SiSYPHEAuth.userModel != nil {
                    self.refreshObject.onNext(nil)
                } else {
                    QToast(message: "数据解析出错")
                }
            } else {
                QToast(message: message)
            }
            QLoadActivity.share.dismiss()
        })
    }
}
