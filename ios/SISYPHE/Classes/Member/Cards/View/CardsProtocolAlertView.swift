//
//  CardsProtocolAlertView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/7.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit
import WebKit


class CardsProtocolAlertView: ProtocolBaseContentView, WKScriptMessageHandler {
    
    let titleView = UIView().then { view in
        let label = UILabel()
        label.font = .xRegular(16)
        label.textAlignment = .center
        label.text = "卡包功能授权协议"
        view.addSubviews([label])
        label.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview().offset(24)
        }
    }
    
    lazy var webView: WKWebView = {
        let view = QKitHelper.loadWebView()
        view.si.addScriptMessageHandlers([H5_Action_toLink, H5_Action_toDetail], self)
        return view
    }()
    
    lazy var gradientView = UIImageView().then { imageView in
        imageView.image = R.image.gradLayer_mask_back()
        imageView.isUserInteractionEnabled = false
    }
    
    override func viewLayout() {
        self.leftButton.setTitle("不同意", for: .normal)
        self.rightButton.setTitle("同意", for: .normal)
        self.addSubviews([self.titleView, self.webView, self.gradientView])
        
        self.titleView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(58)
        }
        self.webView.snp.makeConstraints { make in
            make.leading.equalToSuperview()
            make.trailing.equalToSuperview()
            make.top.equalTo(self.titleView.snp.bottom)
            make.bottom.equalTo(self.leftButton.snp.top).offset(-16)
        }
        self.gradientView.snp.makeConstraints { make in
            make.bottom.equalTo(self.leftButton.snp.top).offset(-8)
            make.height.equalTo(50)
            make.leading.equalToSuperview()
            make.trailing.equalToSuperview()
            make.centerX.equalToSuperview()
        }
        self.webView.si.loadSisypheURLString(urlString: QWebUrl.cardsAlertAgreement)
    }
    
    func userContentController(
        _ userContentController: WKUserContentController, didReceive message: WKScriptMessage
    ) {
        self.webView.showHyperlinks(message: message)
    }
    
    
    static func show(agreeBlock: ((Bool) -> Void)? = nil) {
        let contentView = CardsProtocolAlertView()
        contentView.leftButton.rx.tap.subscribe(onNext: {_ in
            contentView.dismiss()
        }).disposed(by: contentView.rx.disposeBag)
        contentView.rightButton.rx.tap.subscribe(onNext: {_ in
            agreeBlock?(true)
            contentView.dismiss()
        }).disposed(by: contentView.rx.disposeBag)
        
        let backgoundView = UIView()
        ///需要支持搜索跳转
        UIWindow.key?.addSubview(backgoundView)
        backgoundView.backgroundColor =  .xBlack(0.5)
        backgoundView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        backgoundView.addSubview(contentView)
        contentView.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.left.equalTo(52.fit)
            make.right.equalTo(-52.fit)
            make.height.equalTo(456)
        }
        contentView.transform = CGAffineTransform(scaleX: 0.618, y: 0.618)
        contentView.alpha = 0
        UIView.animate(withDuration: 0.1) {
            contentView.transform = .identity
            contentView.alpha = 1
        }
    }
    
    func dismiss() {
        UIView.animate(withDuration: 0.1) {
            self.superview?.backgroundColor = .clear
            self.transform = CGAffineTransform(scaleX: 0.618, y: 0.618)
            self.alpha = 0
        } completion: { _ in
            self.superview?.removeFromSuperview()
        }
    }
    
    // MARK: deinit
    
    deinit {
        self.webView.si.removeAllScriptMessageHandlers()
        QKitHelper.removeWebView(self.webView)
    }
}
