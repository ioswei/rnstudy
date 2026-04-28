//
//  InvoiceCodeNoticeAlertView.swift
//  SISYPHE
//
//  Created by Link on 2022/5/27.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//


import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import UIKit

class InvoiceCodeNoticeAlertView: AlertBackModule {
    
    lazy var contentView = UIView().then { view in
        view.backgroundColor = .white
        view.cornerRadius = 12
    }
    
    lazy var confrimButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(14), title: "我知道了", fontColor: .adapterColor("#1B8649"))
        button.addTarget(self, action: #selector(closePop), for: .touchUpInside)
    }

    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(16), title: "纳税人识别号说明", fontColor: .x333333)
        label.textAlignment = .center
    }
    
    lazy var contentLabel = UILabel().then { label in
        label.qk.setProperty(font: .xLight(14), title: "1. 纳税人识别号仅可输入大写字母\n和数字\r\n2. 税号长度仅可以为15、17、18、\n20位数", fontColor: .x7A7A7A)
        label.numberOfLines = 0
    }
    
    func layoutUI() {
        addSubview(contentView)
        contentView.addSubviews([confrimButton,titleLabel,contentLabel])
        contentView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(52.fit)
            make.right.equalToSuperview().offset(-52.fit)
            make.height.equalTo(217)
            make.center.equalToSuperview()
        }
        currentShowView = contentView
        
        titleLabel.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(16)
            make.left.right.equalToSuperview()
            make.height.equalTo(24)
        }
        
        contentLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(29)
            make.right.equalToSuperview().offset(-20)
            make.top.equalToSuperview().offset(65)
        }
        
        let lineView = UIView()
        lineView.backgroundColor = kLineColor
        contentView.addSubview(lineView)
        lineView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.bottom.equalToSuperview().offset(-43.5)
            maker.height.equalTo(kLineWith)
        }
        
        confrimButton.snp.makeConstraints { make in
            make.bottom.right.left.equalToSuperview()
            make.height.equalTo(44)
        }
    }
    
    @objc func closePop() {
        self.dismiss()
    }
    
    override func show() {
        frame = CGRect(x: 0, y: 0, width: QWidthScreen, height: QHeightScreen)
        guard let window = QMainWindow else { return }
        window.addSubview(self)
        currentShowView.transform = CGAffineTransform(scaleX: 0.5, y: 0.5)
        UIView.animate(withDuration: 0.15) {
            self.backgroundColor = UIColor(white: 0, alpha: 0.4)
            self.currentShowView.transform = .identity
            self.currentShowView.alpha = 1
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
        contentSize = CGSize(width: QWidthScreen, height: QHeightScreen)
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}
