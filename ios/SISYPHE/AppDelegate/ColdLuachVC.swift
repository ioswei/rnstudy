//
//  ColdLuachVC.swift
//  SISYPHE
//
//  Created by sy.best on 2023/5/6.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.SZHNavigationVC
import UIKit

public class ColdLuachVC: UIViewController {
    override public func viewDidLoad() {
        view.backgroundColor = .adapterColor("#1A6625")

        let launchStoryboard = UIStoryboard(name: "LaunchScreen", bundle: nil)
        guard let launchView = launchStoryboard.instantiateInitialViewController()?.view else { return }
        view.addSubview(launchView)

        // 禁用滑动返回上一页的手势
        if let nav = navigationController as? SZHNavigationVC {
            nav.popGestureRecognizerEnabled = false
        }
    }
}
