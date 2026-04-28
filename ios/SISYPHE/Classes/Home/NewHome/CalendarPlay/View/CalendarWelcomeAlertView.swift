//
//  CalendarWelcomeAlertView.swift
//  SISYPHE
//
//  Created by awl on 2023/11/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import UIKit


enum WelcomeAlertType {
    /// 普通
    case normal
    /// 龙版
    case drag
}

class CalendarWelcomeAlertView: UIView {

    lazy var contentView = UIView().then { (view) in
        view.backgroundColor = .clear
        view.cornerRadius = 12
    }
    
    lazy var contentBackIMG = UIImageView(ossImageName: "activity_alert_bg").then { imageView in
        imageView.isUserInteractionEnabled = true
        
    }
    
    var confirmClosure: (() -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        tapGestureRecognizer.delegate = self
        self.addGestureRecognizer(tapGestureRecognizer)
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.backgroundColor = .clear

        self.addSubview(self.contentView)
        
        self.contentView.snp.makeConstraints { (maker) in

            maker.centerY.equalToSuperview()
            maker.centerX.equalToSuperview()
            maker.height.equalTo(283)
            maker.width.equalTo(302)
        }

        self.contentView.addSubview(self.contentBackIMG)
        self.contentBackIMG.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.contentView.alpha = 0
            self.backgroundColor = .clear
            self.confirmClosure?()
        } completion: { (_) in
            self.removeFromSuperview()
        }
    }

    func confirm() {
        self.confirmClosure?()
    }
    
    
    func show(type: WelcomeAlertType = .normal ,confirm: (() -> Void)? = nil) {
        
        if type == .normal {
            contentBackIMG.si.setOSSImage("calendar_welcome_nomal")
        } else {
            contentBackIMG.si.setOSSImage("calendar_welcome_drag")
        }

        self.subShow(confirm: confirm)
        
        ///3s移除
        DispatchQueue.main.asyncAfter(deadline: .now() + 3 ){
            self.dismiss()
        }
    }
    
    func subShow(confirm: (() -> Void)? = nil) {
        self.confirmClosure = confirm


        if let currentVC = self.si.getCurrentVC() {
            currentVC.view.addSubview(self)
        } else {
            guard let currentWindow = UIWindow.key else { return }
            currentWindow.addSubview(self)
        }
   
        self.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
        }
        self.contentView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.2,
                       delay: 0,
                       usingSpringWithDamping: 0.5,
                       initialSpringVelocity: 10,
                       options: .curveEaseOut) {
            self.backgroundColor = UIColor(white: 0, alpha: 0.6)
            self.contentView.transform = .identity
        }
    }

}

extension CalendarWelcomeAlertView: UIGestureRecognizerDelegate {
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        let point = gestureRecognizer.location(in: self)
        return !self.contentView.frame.contains(point)
    }
}
