//
//  AppDelegate+ExpUserRegister.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2020/11/16.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import OneLoginSDK
import let SiSYPHEBase.QNotification

extension AppDelegate {
    func registerUserSDK() {
        if QHostConfig.enviroment == 0 {
            // 注册用户中心
            #if DEBUG
                switch DebugSettings.shared.environment {
                case .development:
                    QTools.shared.fetchLocalAdrsss()
                    SiSYPHEAuth.environment = .develop
                case .test:
                    QTools.shared.fetchLocalAdrsss()
                    SiSYPHEAuth.environment = .test
                case .preProduction:
                    QData.cache.removeValue(forKey: QKeys.configurationLocalAdresss.rawValue)
                    SiSYPHEAuth.environment = .preProd
                case .production:
                    QData.cache.removeValue(forKey: QKeys.configurationLocalAdresss.rawValue)
                    SiSYPHEAuth.environment = .product
                }
            #else
                QData.cache.removeValue(forKey: QKeys.configurationLocalAdresss.rawValue)
                SiSYPHEAuth.environment = .product
            #endif

        } else if QHostConfig.enviroment == 1 {
            QTools.shared.fetchLocalAdrsss()
            let enviment = UserDefaults.standard.string(forKey: "environmentDeveopStr") ?? ""
            if enviment.isEmpty == true {
                SiSYPHEAuth.environment = .develop
            } else {
                SiSYPHEAuth.environment = .preProd
            }
        } else if QHostConfig.enviroment == 2 {
            QTools.shared.fetchLocalAdrsss()
            SiSYPHEAuth.environment = .test
        } else if QHostConfig.enviroment == 3 {
            QTools.shared.fetchLocalAdrsss()
            SiSYPHEAuth.environment = .large
        } else if QHostConfig.enviroment == 4 {
            QData.cache.removeValue(forKey: QKeys.configurationLocalAdresss.rawValue)
            SiSYPHEAuth.environment = .preProd
        } else {
            QData.cache.removeValue(forKey: QKeys.configurationLocalAdresss.rawValue)
            SiSYPHEAuth.environment = .product
        }
        registerWXAndOneLogin()
    }

    /// 请求微信参数和一键登录
    private func registerWXAndOneLogin() {
        SiSYPHEAuth.register(xxfAppId: "101", wechatHandler: {
            QWeixin.exp_registerApp(appId: SiSYPHEAuth.wechatAppId)
        }, oneLoginHandler: {
            OneLoginPro.register(withAppID: SiSYPHEAuth.oneLoginAppId)
        })
    }
}
