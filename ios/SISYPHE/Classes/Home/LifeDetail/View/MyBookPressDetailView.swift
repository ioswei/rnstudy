//
//  MyBookPressDetailView.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/27.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//
import SiSYPHEUrlRoutes
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.kMargin
import UIKit
import WebKit
import SiSYPHEUIKit


class MyBookPressDetailView: QModalView {
    let actionAuthorDetailsClick = "authorDetails"
    let actionPressDetailsClick = "pressGoodsList"
    var model: LifeModel?
    var url: String? {
        didSet {
            if oldValue != url, url != nil {
                self.webVC.url = url
            }
        }
    }
    
    private var webVC = SIWebviewToolVC()

    var isRedirecting = false

    // MARK: - sys func

    override func didMoveToSuperview() {
        super.didMoveToSuperview()
        
    }
    
    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.backgroundColor = .xBlack(0.65)
        self.backViewHeight = QHeightScreen * 0.6
        self.titleLabel.isHidden = false
        self.lineView.isHidden = true
        self.titleLabel.font = .xRegular(16)
        self.titleLabel.textColor = .black
        self.titleLabel.text = "出版信息"
        self.closeButton.isHidden = true
        
        
        if let superVC = si.getCurrentVC() {
            superVC.addChild(webVC)
            backView.addSubview(webVC.view)
            webVC.view.snp.makeConstraints { make in
                make.top.equalTo(lineView.snp.bottom).offset(4)
                make.left.equalTo(kMargin)
                make.right.equalTo(-kMargin)
                make.bottom.equalToSuperview()
            }
            
        }
        
        webVC.addScriptMessages()
        
    }

    //MARK: - 2.7.0 新样式
    func updateSnpKit() {
        if let _ = webVC.view.superview {
            let handView = SISheetHanderView()
            backView.addSubview(handView)
            handView.snp.makeConstraints { make in
                make.left.top.right.equalToSuperview()
                make.height.equalTo(SISheetHanderView.handerHeight())
            }
            
            webVC.view.snp.remakeConstraints { (make) in
                make.top.equalTo(handView.snp.bottom)
                make.bottom.right.left.equalToSuperview()
            }
        }
        
    }
    
}
