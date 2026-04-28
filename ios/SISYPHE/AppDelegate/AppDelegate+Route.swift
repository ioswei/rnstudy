//
//  AppDelegate+Route.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/6/2.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import SiSYPHEUrlRoutes
import UIKit

import class SiSYPHEBase.DebugLogTool

#if DEBUG
import PulseUI
import SwiftUI
import UIKit

extension AppDelegate {
    @objc func fastJumpClick() {
        QLink.link(SIWSAIRecoVC(stationCode: "", isAIRecommendedBookTagSelected: true))
    }
    
    // MARK: - H5调试
    
    @objc func jumpH5Test() {
        QLink.link(SIWebviewToolVC())
    }
    
    // MARK: - React Native调试
    
    @objc func jumpReactNativeTest() {
        QLink.link(ReactNativeManger.shared.makeTestViewController())
    }
    
    static let networkConsole = UINavigationController(
        rootViewController: UIHostingController(rootView: ConsoleView()))
    
    // MARK: - Pulse Console
    
    @objc func jumpNetworkConsole() {
        QLink.getCurrentVC()?.present(AppDelegate.networkConsole, animated: true)
    }
}
#endif
