//
//  ComfirmOrderRedemptionPopView.swift
//  SISYPHE
//
//  Created by blank on 2023/3/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import UIKit
import WebKit


class ComfirmOrderRedemptionPopView: UIView {
    var spuCode = ""
    var skuCode = ""

    override init(frame: CGRect) {
        super.init(frame: frame)
        setUpUI()
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    @objc func dismiss() {
        DispatchQueue.main.async {
            UIWindow.key?.endEditing(true)
        }
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.backgroundColor = .xBlack(0)
            self.contentView.alpha = 0
        }) { _ in
            self.removeFromSuperview()
        }
    }

    func show() {
        si.getCurrentVC()?.view.addSubview(self)
        snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        UIView.animateKeyframes(withDuration: 0.3, delay: 0, options: [.calculationModeLinear], animations: {
            self.backgroundColor = .xBlack(0.5)
            self.contentView.alpha = 1
        })

        var string = String("\(QWebUrl.eplacementUrl)?")
        if !skuCode.isEmpty {
            string.append(String("skuCode=\(skuCode)"))
            string.append("&")
        }
        if !spuCode.isEmpty {
            string.append(String("spuCode=\(spuCode)"))
        }
        
        self.webView.si.loadSisypheURLString(urlString: string, false)
    }

    private func setUpUI() {
        backgroundColor = .xBlack(0)
        addSubview(contentView)
        addSubview(closeButton)

        contentView.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(NavBarHeight + 28)
            make.left.equalToSuperview().offset(24)
            make.right.equalToSuperview().offset(-24)
            make.bottom.equalToSuperview().offset(-135)
        }
        closeButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.contentView.snp.bottom).offset(10)
            make.size.equalTo(CGSize(width: 40, height: 40))
        }

        contentView.addSubview(webView)
        webView.snp.makeConstraints { make in
            make.left.top.bottom.right.equalTo(contentView)
        }
    }

    private lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
        view.layer.cornerRadius = 8
        view.clipsToBounds = true
        view.alpha = 0
    }

    private lazy var closeButton = UIButton().then { button in
        button.setImage(R.image.redemption_pop_close(), for: .normal)
        button.setImage(R.image.redemption_pop_close(), for: .selected)
        button.setImage(R.image.redemption_pop_close(), for: .highlighted)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            self?.dismiss()
        }).disposed(by: self.rx.disposeBag)
    }

    lazy var webView: WKWebView = {
        let view = QKitHelper.loadWebView()
        view.scrollView.showsHorizontalScrollIndicator = false
        view.scrollView.showsVerticalScrollIndicator = false
        if #available(iOS 11.0, *) {
            view.scrollView.contentInsetAdjustmentBehavior = .never
        }
        return view
    }()
    
    deinit {
        QKitHelper.removeWebView(self.webView)
    }
}
