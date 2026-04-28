//
//  AuthUserUrlNavigator.swift
//  SISYPHE
//
//  Created by sy.best on 2024/3/19.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import URLNavigator
import SiSYPHEUrlRoutes
import UIKit

class AuthUserUrlNavigator: Navigator {

    static func initialize() {
      
        // MARK: - 输入验证码
        addNormalPush(url: URLPathMap.routeSignInCodeVC) { query, values, context in
            let codeVC = SignInCodeVC()
            codeVC.styleType = SignInCodeVC.SignCodeType.init(rawValue: context as? String ?? "signIn") ?? SignInCodeVC.SignCodeType.signIn
            codeVC.viewModel.mobileInput.accept(query?["mobileInput"] as? String ?? "")
            codeVC.viewModel.areaCode = SiSYPHEAuth.PhoneAreaCode.init(rawValue: query?["areaCode"] as? String ?? "") ?? .mainland
            if codeVC.styleType == .bind {
                ///三方登录 手机号绑定
                codeVC.viewModel.relCode = query?["relCode"] as? String ?? ""
                codeVC.viewModel.thirdParty = SiSYPHEAuth.ThirdParty.init(rawValue: query?["thirdParty"] as? String ?? "") ?? .unknown
            }
            return codeVC
        }
        
        // MARK: - 重置密码
        // MARK: - 手机号验证
        addNormalPush(url: URLPathMap.routeForgetPhoneVC) { query, values, context in
            return QForgetPhoneVC()
        }
        
        // MARK: - 重置密码
        addNormalPush(url: URLPathMap.routeForgetPasswordVC) { query, values, context in
            let resertVC = QForgetPasswordVC()
            resertVC.authModel.token.accept(query?["token"] as? String ?? "")
            resertVC.authModel.mobile.accept(query?["mobile"] as? String ?? "")
            resertVC.authModel.code.accept(query?["areaCode"] as? String ?? "")
            return resertVC
        }
        
        // MARK: - 三方 绑定手机号
        addNormalPush(url: URLPathMap.routeBindMobileVC) { query, values, context in
            let bindMobileVC = QBindMobileVC()
            bindMobileVC.viewModel.relCode = query?["relCode"] as? String ?? ""
            bindMobileVC.viewModel.thirdParty = SiSYPHEAuth.ThirdParty.init(rawValue: query?["thirdParty"] as? String ?? "") ?? .unknown
            return bindMobileVC
        }
        
        
   }
    
}
