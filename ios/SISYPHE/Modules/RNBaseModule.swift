//
//  RNBaseModule.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/4/25.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import Foundation
import SiSYPHEUrlRoutes
import React

@objc(RNBaseModule)
class RNBaseModule: NSObject {
    
    @objc(navigate:query:)
    func navigate(_ path: String, query: [String: Any]) -> Bool {
        routeToURL(path, query) != nil
    }
    
    @objc 
    func push(_ module: String, initialProperties: [AnyHashable:Any]?) {
        let viewController = RNBaseViewController(module: module, initialProperties: initialProperties)
        UIViewController.topMost?.navigationController?.pushViewController(viewController)
    }
    
    @objc
    func present(_ module: String, initialProperties: [AnyHashable:Any]?) {
        let viewController = RNBaseViewController(module: module, initialProperties: initialProperties)
        UIViewController.topMost?.present(viewController, animated: true)
    }
    
    @objc
    func integer(forKey key: String) -> NSNumber {
        NSNumber(value: UserDefaults.standard.integer(forKey: key))
    }
    
    @objc
    func set(_ value: Any?, forKey key: String) {
        UserDefaults.standard.set(value, forKey: key)
    }
    
    @objc
    func login() -> Bool {
        if SiSYPHEAuth.isSignIn {
            return true
        }
        QLink.linkLogin()
        return false
    }
    
    @objc
    func constantsToExport() -> [String: Any]! {
        return ["someKey": "someValue"]
    }
    
    @objc
    static func requiresMainQueueSetup() -> Bool {
      return true
    }
    
    
}
