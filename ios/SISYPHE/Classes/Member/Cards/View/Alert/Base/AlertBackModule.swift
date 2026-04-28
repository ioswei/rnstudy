//
//  AlertBackModule.swift
//  SISYPHE
//
//  Created by Link on 2022/4/20.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit


class AlertBackModule: UIScrollView {
    /// 弹窗ViewModel
    lazy var alertViewModel = CardAlertViewModel()
    /// 当前显示的View
    lazy var currentShowView: UIView = UIView()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .xBlack(0.5)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    /// 跳转到某一个弹窗
    /// - Parameter view: 需要跳转的弹窗
    func popToAlert(view: AlertBaseContentModule) {
        currentShowView.isHidden = true
        view.isHidden = false
        currentShowView = view
    }
    
    /// 跳转到某一个弹窗
    /// - Parameter view: 需要跳转的弹窗
    func popToAlertBase(view: UIView) {
        currentShowView.isHidden = true
        view.isHidden = false
        currentShowView = view
    }
    
    func show() {
        frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        si.getCurrentVC()?.view.addSubview(self)
        currentShowView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.15) {
            self.backgroundColor = UIColor(white: 0, alpha: 0.4)
            self.currentShowView.transform = .identity
            self.currentShowView.alpha = 1
        }
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.15) {
            self.backgroundColor = .clear
            self.currentShowView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.currentShowView.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }
}
