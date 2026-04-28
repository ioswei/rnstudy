//
//  LaunchScreenAnimator.swift
//  SISYPHE
//
//  Created by trimaximus on 2022/3/15.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QWidthScreen
import UIKit

class LaunchScreenAnimator: NSObject {
    static let userDefaults = UserDefaults(suiteName: "NewUser")!

    private static var animator: LaunchScreenAnimator?

    private static let kLaunchScreenTag = 8080

    class func display() {
        guard let rootView = AppDelegate.instance.window?.rootViewController?.view else { return }
        if rootView.viewWithTag(kLaunchScreenTag) != nil {
            return
        }
        let launchStoryboard = UIStoryboard(name: "LaunchScreen", bundle: nil)
        guard let launchView = launchStoryboard.instantiateInitialViewController()?.view else { return }
        launchView.tag = kLaunchScreenTag
        rootView.addSubview(launchView)
    }

    class func dismiss(animation: Bool = true) {
        DispatchQueue.main.async {
            guard let rootView = AppDelegate.instance.window?.rootViewController?.view,
                  let launchView = rootView.viewWithTag(self.kLaunchScreenTag)
            else { return }

            if !animation {
                launchView.removeFromSuperview()

                return
            }
            
            UIView.animate(withDuration: 1) {
                launchView.alpha = 0
            } completion: { finish in
                launchView.removeFromSuperview()
            }

            
            /*
            self.animator = LaunchScreenAnimator()
            let shapeLayer = CAShapeLayer()
            let fromPath = UIBezierPath(
                arcCenter: CGPoint(
                    x: QWidthScreen / 2.0,
                    y: QHeightScreen - QHeightBottom - QHeightTabbar + 20),
                radius: QHeightScreen,
                startAngle: 0,
                endAngle: 2 * CGFloat.pi,
                clockwise: true)
            let toPath = UIBezierPath(
                arcCenter: CGPoint(
                    x: QWidthScreen / 2.0,
                    y: QHeightScreen - QHeightBottom - QHeightTabbar + 20),
                radius: 1,
                startAngle: 0,
                endAngle: 2 * CGFloat.pi,
                clockwise: true)
            shapeLayer.path = fromPath.cgPath
            launchView.layer.mask = shapeLayer

            let animationd = CABasicAnimation(keyPath: "path")
            animationd.fromValue = fromPath.cgPath
            animationd.toValue = toPath.cgPath
            animationd.duration = 0.5
            animationd.isRemovedOnCompletion = false
            animationd.fillMode = .forwards
            animationd.delegate = self.animator
            shapeLayer.add(animationd, forKey: "animation")
            */
        }
    }

    class func firstLoginActivityNet() {
//            var indexNumber = QData.cache.string(forKey: QKeys.indexNumber.rawValue).int ?? 0
        var indexNumber = Self.userDefaults.string(forKey: QKeys.indexNumber.rawValue)?.int ?? 0

        // 首次登录礼包
        let requestAPI = QOrderApi.loginActivityInfo.mapi
        QNetworking.request(requestAPI) { response in

            if response.code == .success {
                if let model = response.transform(type: LoginActivityInfoModel.self) {
                    ShareData.instance.loginActivityModel = model

                    if LaunchScreenAnimator.getCurrentVC() is SSTakeSweepViewController { // 产品需求:扫一扫优先
                        return
                    }

                    if TabBarViewController.instance.adView != nil {
                        // 有开屏广告
                        return
                    }

                    if !SiSYPHEAuth.isSignIn { // 未登录
                        if model.betweenActivityTime {
                            indexNumber += 1
//                                QData.cache.set(string: "\(indexNumber)", forKey: QKeys.indexNumber.rawValue)
                            Self.userDefaults.set("\(indexNumber)", forKey: QKeys.indexNumber.rawValue)
                            Self.userDefaults.synchronize()
                            ActivityNewUserAlertView().show(formType: .index) {
                                QLink.linkLogin()
                            }
                            TabBarViewController.instance.isNewUser = true
                        } else {
                            TabBarViewController.instance.isNewUser = false
                        }
                    } else {
                        TabBarViewController.instance.isNewUser = false
                    }
                }
            } else {
                QToast(message: response.message ?? "网络错误")
            }
        }
//        }
    }

    class func loginActivityNet() {
//          var indexNumber = QData.cache.string(forKey: QKeys.indexNumber.rawValue).int ?? 0
        var indexNumber = Self.userDefaults.string(forKey: QKeys.indexNumber.rawValue)?.int ?? 0

        // 首次登录礼包
        let requestAPI = QOrderApi.loginActivityInfo.mapi
        QNetworking.request(requestAPI) { response in

            if response.code == .success {
                if let model = response.transform(type: LoginActivityInfoModel.self) {
                    ShareData.instance.loginActivityModel = model

                    if LaunchScreenAnimator.getCurrentVC() is SSTakeSweepViewController { // 产品需求:扫一扫优先
                        return
                    }

                    if TabBarViewController.instance.adView != nil {
                        // 有开屏广告
                        return
                    }

                    if !SiSYPHEAuth.isSignIn { // 未登录
                        // 登录过不再提示
                        if SiSYPHEAuth.mobile.count > 0 { return }

                        if model.betweenActivityTime {
                            indexNumber += 1
//                              QData.cache.set(string: "\(indexNumber)", forKey: QKeys.indexNumber.rawValue)
                            Self.userDefaults.set("\(indexNumber)", forKey: QKeys.indexNumber.rawValue)
                            Self.userDefaults.synchronize()
                            ActivityNewUserAlertView().show(formType: .index) {
                                ShareData.instance.loginFromAlert = true
                                QLink.linkLogin()
                            }
                        }
                    } else { // 已登录
                        if model.betweenActivityTime && model.userCanGet && !model.hadGet {
                            indexNumber += 1
//                              QData.cache.set(string: "\(indexNumber)", forKey: QKeys.indexNumber.rawValue)
                            Self.userDefaults.set("\(indexNumber)", forKey: QKeys.indexNumber.rawValue)
                            Self.userDefaults.synchronize()
                            ShareData.instance.handlyReceiveLoginActivity(model: model)
                        }
                    }
                }
            } else {
                QToast(message: response.message ?? "网络错误")
            }
        }
    }
}

