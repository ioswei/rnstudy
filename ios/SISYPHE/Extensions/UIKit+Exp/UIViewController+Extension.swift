//
//  UIViewController+Exp.swift
//  framework
//
//  Created by liyuanbo on 2019/7/25.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import UIKit

extension UIViewController {
    
    var isVisibleOnScreen: Bool {
        return self.isViewLoaded &&
               self.view.window != nil &&
               self.presentedViewController == nil &&
               self.isBeingDismissed == false &&
               self.isMovingFromParent == false
    }
    
    /// banner跳转
    /// - Parameter banner: banner
    func skipBanner(banner: Banner, pageName: String) {
        if banner.linkType == .EXTERNAL_LINK {
            banner.linkType.linkJump(name: banner.name, skipValue: banner.skipValue, subSkipValue: banner.subSkipValue, subSkipType: banner.subSkipType, pageName: pageName)
        } else {
            banner.linkType.linkJump(name: banner.skipName, skipValue: banner.skipValue, subSkipValue: banner.subSkipValue, subSkipType: banner.subSkipType, pageName: pageName)
        }
    }
}
