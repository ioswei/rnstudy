//
//  UIView+Exp.swift
//  framework
//
//  Created by liyuanbo on 2019/7/25.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import Foundation
import JXSegmentedView
import enum SiSYPHEBase.QLoadingType
import UIKit

extension UIView {
    private enum AssociatedKeys {
        static var hudView = malloc(1)!
    }
    
    private var hudView: QLoadActivity? {
        set {
            objc_setAssociatedObject(self, &AssociatedKeys.hudView, newValue, .OBJC_ASSOCIATION_RETAIN_NONATOMIC)
        }
        get {
            return objc_getAssociatedObject(self, &AssociatedKeys.hudView) as? QLoadActivity
        }
    }
    
    /// hud单例可能在其他地方操控，单独建立hud
    func addHud(_ type: QLoadingType = .white) {
        let hudView = QLoadActivity(frame: .zero)
        addSubview(hudView)
        hudView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        hudView.loading(self, type)
        self.hudView = hudView
    }
    
    /// hud单例可能在其他地方操控
    func dismissHud() {
        guard let hud = hudView else { return }
        hud.dismiss()
    }
}

extension UIView: JXSegmentedListContainerViewListDelegate {
    public func listView() -> UIView {
        return self
    }
}
