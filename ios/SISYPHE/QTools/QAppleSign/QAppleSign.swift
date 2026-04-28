//
//  QAppleSign.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/12/17.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.DebugLogTool
import UIKit
import AuthenticationServices


@available(iOS 13.0, *)
class QAppleSign: NSObject, ASAuthorizationControllerDelegate, ASAuthorizationControllerPresentationContextProviding {
    static let share = QAppleSign()
    private var signHandler:((ASAuthorizationAppleIDCredential)->())!

    //检测苹果授权登录状态
//    func exp_appleAuthState () {
//        guard let appleId = QUserModel.user.appleId else {
//            return
//        }
//        let appleIDProvider = ASAuthorizationAppleIDProvider()
//        appleIDProvider.getCredentialState(forUserID: appleId) { (credentialState, error) in
//            switch credentialState {
//            case .authorized:
//                // The Apple ID credential is valid.
//                break
//            case .revoked:
//                // The Apple ID credential is revoked.
//                break
//            case .notFound:
//                // No credential was found, so show the sign-in UI.
//                QLink.changeRootVC()
//                break
//            default:
//                break
//            }
//        }
//    }
    
    func request(_ callBack:@escaping (ASAuthorizationAppleIDCredential) -> ()) {
        self.signHandler = callBack
        
        let appleIDProvider = ASAuthorizationAppleIDProvider()
        let request = appleIDProvider.createRequest()
        request.requestedScopes = [.fullName, .email]
        
        let authorizationController = ASAuthorizationController(authorizationRequests: [request])
        authorizationController.delegate = self
        authorizationController.presentationContextProvider = self
        authorizationController.performRequests()
    }
    
    func authorizationController(controller: ASAuthorizationController, didCompleteWithAuthorization authorization: ASAuthorization) {
        if let appleIDCredential = authorization.credential as? ASAuthorizationAppleIDCredential {
            self.signHandler(appleIDCredential)
             DebugLogTool.sprint("user = \(appleIDCredential.user)")
             DebugLogTool.sprint("authorizationCode = \(String(data: appleIDCredential.authorizationCode!, encoding: .utf8)!)")
             DebugLogTool.sprint("identityToken = \(String(data: appleIDCredential.identityToken!, encoding: .utf8)!)")
        }
    }
    
    func authorizationController(controller: ASAuthorizationController, didCompleteWithError error: Error) {
        // Handle error.
         DebugLogTool.sprint("error \(error.localizedDescription)")
    }
    
    func presentationAnchor(for controller: ASAuthorizationController) -> ASPresentationAnchor {
        return self.si.getCurrentVC()!.view.window!
    }
    
}
