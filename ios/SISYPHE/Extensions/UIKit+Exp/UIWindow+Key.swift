//
//  UIWindow+Key.swift
//  SISYPHE
//
//  Created by LuoHuanyu on 2024/5/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

extension UIWindow {
    static var key: UIWindow? {
        UIApplication.shared.windows.first { $0.isKeyWindow }
    }

    static var isLandScape: Bool {
        if let windowScene = UIApplication.shared.connectedScenes.first as? UIWindowScene {
            let isLandscape = windowScene.interfaceOrientation.isLandscape
            return isLandscape
        }
        return false
    }
}
