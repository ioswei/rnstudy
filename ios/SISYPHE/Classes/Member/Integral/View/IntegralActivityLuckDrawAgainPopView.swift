//
//  IntegralActivityLuckDrawAgainPopView.swift
//  SISYPHE
//
//  Created by 张晨曦 on 2022/11/3.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//  再抽一次弹窗

import typealias SiSYPHEBase.Function
import Foundation
import UIKit


class IntegralActivityLuckDrawAgainPopView: UIView {
    
    var abandonBlock: Function?
    var againBlock: Function?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
                
        backgroundColor = .clear

        addSubview(maskBgView)
        addSubview(contentBgImgView)
        addSubview(headerBgImgView)
        addSubview(footerBgImgView)
        
        headerBgImgView.addSubview(titleImgView)
        headerBgImgView.addSubview(titleLabel)
        
        contentBgImgView.addSubview(textBgImgView)
        contentBgImgView.addSubview(againTextLabel)
        contentBgImgView.addSubview(tipLabel)
        contentBgImgView.addSubview(bookImgView)
        contentBgImgView.addSubview(middleLineView)
        contentBgImgView.addSubview(leftBtn)
        contentBgImgView.addSubview(rightBtn)
        
        setUI()
        
        let str = "但您获得免费再抽一次的机会"
        let attributedString = NSMutableAttributedString(string: str)
        attributedString.addAttribute(.foregroundColor, value: UIColor.adapterColor("#046626"), range: NSRange(location: 4, length: 6))
        attributedString.addAttribute(.font, value: UIFont.xMedium(20).fit, range: NSRange(location: 4, length: 6))
        againTextLabel.attributedText = attributedString
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    private func setUI() {
        maskBgView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        headerBgImgView.snp.makeConstraints { (make) in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(38)
            make.top.equalToSuperview().offset(140)
            make.height.equalTo(150)
        }
        
        contentBgImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(38)
            make.top.equalTo(headerBgImgView.snp.bottom).offset(-3)
            make.height.equalTo(385)
        }
        
        footerBgImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.equalToSuperview().offset(38)
            make.top.equalTo(contentBgImgView.snp.bottom).offset(-2)
        }
        
        titleImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(titleLabel)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.bottom.equalToSuperview().offset(-1)
        }
        
        textBgImgView.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(24)
            make.right.equalToSuperview().offset(-15)
            make.top.equalToSuperview().offset(24)
            make.height.equalTo(28)
        }
        
        againTextLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalTo(textBgImgView)
        }
        
        tipLabel.snp.makeConstraints { make in
            make.top.equalTo(againTextLabel.snp.bottom).offset(10)
            make.centerX.equalToSuperview()
        }
        
        bookImgView.snp.makeConstraints { make in
            make.centerX.equalToSuperview().offset(-10)
            make.top.equalTo(tipLabel.snp.bottom).offset(15)
        }
        
        middleLineView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.width.equalTo(0.5)
            make.height.equalTo(1)
            make.bottom.equalToSuperview().offset(-20)
        }
        
        leftBtn.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.top.equalTo(bookImgView.snp.bottom).offset(15)
            make.right.equalTo(middleLineView.snp.left).offset(-8)
            make.height.equalTo(44)
        }
        
        rightBtn.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(bookImgView.snp.bottom).offset(15)
            make.left.equalTo(middleLineView.snp.right).offset(8)
            make.height.equalTo(44)
        }
    }
    
    @objc func abandonEvents() {
        dismiss()
        self.abandonBlock?()
    }
    
    @objc func againEvents() {
        dismiss()
        self.againBlock?()
    }
    
    // MARK: 控件
    lazy var maskBgView: UIView = {
        let view = UIView()
        view.backgroundColor = .xBlack(0.2)
        view.isUserInteractionEnabled = true
        return view
    }()
    
    // 三段式背景图片
    let headerBgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.greenBgHead()
        return imgView
    }()
    
    let contentBgImgView: UIImageView = {
        let imgView = UIImageView(ossImageName: "greenBgContent")
        imgView.isUserInteractionEnabled = true
        return imgView
    }()
    
    let footerBgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.greenBgFoot()
        return imgView
    }()
    
    private let titleImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.againTwoLine()
        return imgView
    }()
    
    private let titleLabel: UILabel = {
        let label = UILabel()
        label.text = "很遗憾没有中奖"
        label.font = .sBold18
        label.textColor = UIColor.init(hexString: "#053C25")
        return label
    }()
    
    // 内容
    private let textBgImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.luckDrawAgainTitleIconBg()
        return imgView
    }()
    
    private let againTextLabel: UILabel = {
        let label = UILabel()
        label.font = .xRegular(16).fit
        label.textColor = .x7A7A7A
        label.textAlignment = .center
        return label
    }()
    
    private let tipLabel: UILabel = {
        let label = UILabel()
        label.text = "本次抽奖不扣除抽奖次数，再来试试手气吧～"
        label.font = .xRegular(12).fit
        label.textColor = .x7A7A7A
        label.textAlignment = .center
        return label
    }()
    
    private let bookImgView: UIImageView = {
        let imgView = UIImageView()
        imgView.image = R.image.prepareReadBook()
        return imgView
    }()
    
    lazy var leftBtn: UIButton = {
        let button = UIButton()
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(UIColor(hex: 0x046626), for: .normal)
        button.borderWidth = 0.5
        button.borderColor = .adapterColor("#046626")
        button.setTitle("放弃机会", for: .normal)
        button.addTarget(self, action: #selector(abandonEvents), for: .touchUpInside)
        return button
    }()
    
    lazy var rightBtn: UIButton = {
        let button = UIButton()
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("再抽一次", for: .normal)
        button.addTarget(self, action: #selector(againEvents), for: .touchUpInside)
        return button
    }()
 
    private let middleLineView: UIView = {
        let view = UIView()
        view.backgroundColor = .clear
        return view
    }()
}

extension IntegralActivityLuckDrawAgainPopView {
    
    private func dismiss() {
        UIView.animate(withDuration: 0.2) {
            self.backgroundColor = .clear
            self.alpha = 0
        } completion: { _ in
            self.removeFromSuperview()
        }
    }

    func show() {
        backgroundColor = UIColor.init(white: 0, alpha: 0.5)
        self.alpha = 0
        UIView.animate(withDuration: 0.2) {
            self.alpha = 1
        }
    }
}
