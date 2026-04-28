//
//  UserProtocoAlertViewl.swift
//  SISYPHE
//
//  Created by 李西 on 2020/3/12.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QNotification

import UIKit
import RxCocoa
import SnapKit
import Then


class UserProtocolAlertView: UIView {
    static let storeAgreeName = "storeAgreeName"
    private static var displayed = false
    private static var onLaunched = false
    
    private lazy var contentView = ProtocolContentView().then { view in
        view.leftButton.rx.tap.subscribe(onNext: { [weak self] _ in
//            self?.showDisagreeView()
            if !ShareData.instance.isCurrentNoProticolWeb {
                //TODO: - 需要判断是否在 H5中同意协议 如果是需要更改root为无协议的H5
                QTools.switchTabBarRootViewH5VC()
            }
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
        view.rightButton.rx.tap.subscribe(onNext: { [weak self] _ in
            if ShareData.instance.isCurrentNoProticolWeb {
                //TODO: - 需要判断是否在 H5中同意协议 如果是需要更改root 为正常tabbar
                QTools.switchTabBarRootViewVC()
            }
            //保存协议状态
            self?.userProtocolToHome()
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }
//    private lazy var disagreeView = ProtocolDisagreeView().then { view in
//        view.leftButton.rx.tap.subscribe(onNext: { _ in
//            exit(0)
//        }).disposed(by: self.rx.disposeBag)
//        view.rightButton.rx.tap.subscribe(onNext: { [weak self] _ in
//            self?.showContentView(animated: true)
//        }).disposed(by: self.rx.disposeBag)
//    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .xBlack(0.4)
//        QNotification.addObserver(
//            forName: UIApplication.willEnterForegroundNotification, object: nil, queue: OperationQueue.main
//        ) { [weak self] _ in
//            guard let self = self, let currentVC = self.si.getCurrentVC() else { return }
//            if Self.displayed && !currentVC.isKind(of: QWebVC.self) {
//                self.dismiss(animated: false, remoteNotificationEnable: false)
//            }
//        }
    }
    
    /// 完成协议后 调转下一步
    private func userProtocolToHome() {
        UserProtocolManager.instance.updateProtocolVersion()
        Self.onLaunched = true
        if let launchOptions = SILuanchGetConfiguration.instance.launchOptions {
            QGetui.shared.handleLaunchOptions(launchOptions)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func show() {
        if Self.displayed || Self.onLaunched {
            return
        }
        Self.displayed = true
  
        if let windwow = UIWindow.key {
            windwow.addSubview(self)
        } else {
            guard let window = QMainWindow else { return }
            window.rootViewController?.view.addSubview(self)
        }
        
        self.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        self.showContentView(animated: false)
    }
    
    private func showContentView(animated: Bool = false) {
        if self.contentView.superview != nil {
            self.contentView.removeFromSuperview()
        }
        self.addSubview(self.contentView)
        self.contentView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.size.equalTo(CGSize(width: 300, height: 428).fit)
        }
        if animated {
            self.contentView.transform = CGAffineTransform(scaleX: 0.618, y: 0.618)
            self.contentView.alpha = 0
            UIView.animate(withDuration: 0.1) {
                self.contentView.transform = .identity
                self.contentView.alpha = 1
//                if self.disagreeView.superview != nil {
//                    self.disagreeView.alpha = 0
//                    self.disagreeView.transform = CGAffineTransform(scaleX: 0.618, y: 0.618)
//                }
            } completion: { _ in
//                if self.disagreeView.superview != nil {
//                    self.disagreeView.removeFromSuperview()
//                }
            }
        } else {
            self.contentView.transform = .identity
            self.contentView.alpha = 1
        }
    }
    
    private func showDisagreeView() {
//        if self.disagreeView.superview != nil {
//            self.disagreeView.removeFromSuperview()
//        }
//        self.addSubview(self.disagreeView)
//        self.disagreeView.snp.makeConstraints { make in
//            make.center.equalToSuperview()
//            make.size.equalTo(CGSize(width: 300, height: 224).fit)
//        }
//        self.disagreeView.transform = CGAffineTransform(scaleX: 0.618, y: 0.618)
//        self.disagreeView.alpha = 0
        UIView.animate(withDuration: 0.1) {
        } completion: { _ in
            self.contentView.removeFromSuperview()
        }
        
        let alertView = CommonAlertView.init(title: "您需要同意《用户协议》及《隐私政策》才能使用西西弗APP的全部服务", message: "如果您不同意，很遗憾我们将无法为您提供服务")
        let cancelAction = CommonAlertAction(title: "退出",type: .cancel) { [weak self] in
            self?.removeFromSuperview()
            Self.displayed = false
//            if !ShareData.instance.isCurrentNoProticolWeb {
//                //TODO: - 需要判断是否在 H5中同意协议 如果是需要更改root为无协议的H5
//                QTools.switchTabBarRootViewH5VC()
//            }
            
        }

        let confirmAction = CommonAlertAction(title: "查看协议", handler: {[weak self] in
            self?.showContentView(animated: true)
        })
        alertView.actions = [cancelAction, confirmAction]
        alertView.show()
    }
    
    func dismiss(animated: Bool = true) {
        // 检查是否有启动广告
        if !ShareData.instance.isCurrentNoProticolWeb {
            LuanchAdvertisementViewModel.instance.checkAdvertisement()
        }
        
        DispatchQueue.main.async {
            if animated {
                UIView.animate(withDuration: 0.1) {
                    self.backgroundColor = .clear
                    self.contentView.transform = CGAffineTransform(scaleX: 0.618, y: 0.618)
                    self.contentView.alpha = 0
                } completion: { _ in
                    self.removeFromSuperview()
                    Self.displayed = false
                }
            } else {
                self.removeFromSuperview()
                Self.displayed = false
            }
        }
    }
    
    class func display() {
        UserProtocolAlertView().show()
    }
}
