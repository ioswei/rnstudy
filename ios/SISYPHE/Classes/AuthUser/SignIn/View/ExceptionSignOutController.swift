//
//  ExceptionSignOutController.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/10/29.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ExceptionSignOutController: CommonAlertView {
    static let instance = ExceptionSignOutController(title: "登录已失效，请重新登录。",
                                                     message: nil).then { controller in
        let action = CommonAlertAction(title: "我知道了") {
            controller.presentLoginVC()
            controller.presented = false
        }
        controller.actions = [action]
    }

    /// 登录异常弹窗是否已显示
    var presented: Bool = false

    private func presentLoginVC() {
        QLink.linkLogin()
    }

    class func present(from viewController: UIViewController) {
        DispatchQueue.main.async {
            if self.instance.presented {
                return
            }
            self.instance.show()
            self.instance.presented = true
        }
    }
}
