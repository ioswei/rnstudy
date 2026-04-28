//
//  ProtocolContentView.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/12/31.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import UIKit
import SnapKit
import SwifterSwift
import SwiftyFitsize
import Then
import WebKit


class ProtocolBaseContentView: UIView {
    
    lazy var leftButton = UIButton().then { button in
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(UIColor(hex: 0x046626), for: .normal)
        button.borderWidth = 0.5
        button.borderColor = .adapterColor("#046626")
    }
    lazy var rightButton = UIButton().then { button in
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.white, for: .normal)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = .white
        self.cornerRadius = 12
        self.addSubviews([self.leftButton, self.rightButton])
        self.leftButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.bottom.equalToSuperview().offset(-24)
            make.height.equalTo(44)
        }
        self.rightButton.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16)
            make.centerY.size.equalTo(self.leftButton)
            make.left.equalTo(self.leftButton.snp.right).offset(16)
        }
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {}
}

class ProtocolContentView: ProtocolBaseContentView, WKScriptMessageHandler {
    
    let titleView = UIView().then { view in
        let background = UIImageView(image: R.image.protocolTitleBackground())
        let label = UILabel()
        label.font = .xMedium(16)
        label.textAlignment = .center
        label.text = "用户协议及隐私政策提示"
        view.addSubviews([background, label])
        background.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        label.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(4)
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
        self.webView.si.loadSisypheURLString(urlString: QWebUrl.protocolAlert)
        NetwrokMonitor.shared.status.skip(1).subscribe(onNext: { [weak self] status in
            guard let self = self else { return }
            if status == .reachable {
                DispatchQueue.main.async {
                    self.webView.si.loadSisypheURLString(urlString: QWebUrl.protocolAlert)
                }
            }
        }).disposed(by: self.rx.disposeBag)
        
        self.leftButton.setTitle("不同意", for: .normal)
        self.rightButton.setTitle("同意", for: .normal)
        self.addSubviews([self.titleView, self.webView, self.gradientView])
 
        self.titleView.snp.makeConstraints { make in
            make.leading.top.trailing.equalToSuperview()
            make.height.equalTo(48)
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
    }
    
    func userContentController(
        _ userContentController: WKUserContentController, didReceive message: WKScriptMessage
    ) {
        self.webView.showHyperlinks(message: message)
    }
    
    // MARK: deinit

    deinit {
        self.webView.si.removeAllScriptMessageHandlers()
        QKitHelper.removeWebView(self.webView)
    }
}
