//
//  ActivityNewUserAlertView.swift
//  SISYPHE
//
//  Created by awl on 2022/12/26.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QNotification
import Kingfisher
import UIKit
import SnapKit
import Then


enum NewUserFromType {
    /// 首页
    case index
    /// 我的
    case personal
    ///  图书
    case book
    ///  文创
    case life
    ///  少儿
    case children
}

class ActivityNewUserAlertView: UIView {

    private lazy var contentView = UIView().then { (view) in
        view.backgroundColor = .clear
        view.cornerRadius = 12
    }

    lazy var contentBackIMG = UIImageView(ossImageName: "activity_alert_bg").then { imageView in
        imageView.isUserInteractionEnabled = true
        
        if let model = ShareData.instance.loginActivityModel, model.logoImage.count > 0 {
            imageView.si.loadImagePath(path: model.logoImage, placeholder: R.image.store_goods_pld(), true)
        }
        imageView.rx.tap().subscribe(onNext: {[weak self] in
            guard let self = self else { return }
            self.confirm()
        }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var fromType = NewUserFromType.index

    private lazy var closeButton = UIButton().then { (button) in
        button.setImage(R.image.activity_alert_close(), for: .normal)
        button.addTarget(self, action: #selector(dismiss), for: .touchUpInside)
    }



    private var confirmClosure: (() -> Void)?

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()

        let tapGestureRecognizer = UITapGestureRecognizer(target: self, action: #selector(dismiss))
        tapGestureRecognizer.delegate = self
        self.addGestureRecognizer(tapGestureRecognizer)
        
        QNotification.addObserver(self, selector: #selector(baseLoginSucessDataRefresh),
                                  name: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name,
                                  object: nil)
        QNotification.addObserver(self, selector: #selector(baseLoginSucessDataRefresh),
                                  name: QNotificationKey.showTakeCloseRed.name,
                                  object: nil)
        
        
    }
    @objc func baseLoginSucessDataRefresh() {
        TabBarViewController.instance.isNewUser = false
        self.removeFromSuperview()
    }
    
    deinit {
        NotificationCenter.default.removeObserver(self)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.backgroundColor = .clear

        self.addSubview(self.contentView)
        
        let ratioHeight: CGFloat = 1263 * 300 / 897
        
        self.contentView.snp.makeConstraints { (maker) in

            maker.centerY.equalToSuperview()
            maker.centerX.equalToSuperview()
            //ratioHeight + 26 + 22
            maker.height.equalTo(ratioHeight + 48)
            maker.width.equalTo(300)
        }

        self.contentView.addSubview(self.contentBackIMG)
        self.contentBackIMG.snp.makeConstraints { (maker) in
            maker.top.left.right.equalToSuperview()
            maker.height.equalTo(ratioHeight)
        }
        
        self.contentView.addSubview(self.closeButton)
        self.closeButton.snp.makeConstraints { maker in
            maker.bottom.equalToSuperview()
            maker.width.height.equalTo(26)
            maker.centerX.equalToSuperview()
        }
        
    }
    
    @objc func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.contentView.transform = CGAffineTransform(scaleX: 0.1, y: 0.1)
            self.contentView.alpha = 0
            self.backgroundColor = .clear
        } completion: { (_) in
            TabBarViewController.instance.isNewUser = false
            ShareData.instance.loginFromAlert = false
            self.removeFromSuperview()
        }
    }

    func confirm() {
        ShareData.instance.loginFromAlert = true
        self.confirmClosure?()
    }
    
    func show(formType: NewUserFromType = .index, confirm: (() -> Void)? = nil) {

        if let model = ShareData.instance.loginActivityModel, model.logoImage.count > 0, let url = URL(string: model.logoImage) {
            KingfisherManager.shared.retrieveImage(with: url) { result in
                self.subShow(formType: formType, confirm: confirm)
            }
        } else {
            self.subShow(formType: formType, confirm: confirm)
        }

    }
    
    func subShow(formType: NewUserFromType = .index, confirm: (() -> Void)? = nil) {
        self.confirmClosure = confirm
        self.fromType = fromType
        if formType == .index || formType == .personal {
            TabBarViewController.instance.view.addSubview(self)
        } else {
            if let currentVC = self.si.getCurrentVC() {
                currentVC.view.addSubview(self)
            } else {
                guard let currentWindow = UIWindow.key else { return }
                currentWindow.addSubview(self)
            }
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

extension ActivityNewUserAlertView: UIGestureRecognizerDelegate {
    override func gestureRecognizerShouldBegin(_ gestureRecognizer: UIGestureRecognizer) -> Bool {
        let point = gestureRecognizer.location(in: self)
        return !self.contentView.frame.contains(point)
    }
}
