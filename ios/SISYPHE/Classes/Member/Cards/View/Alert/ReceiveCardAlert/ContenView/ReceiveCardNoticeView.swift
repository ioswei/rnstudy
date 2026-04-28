//
//  ReceiveCardNoticeView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/5.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.Function
import UIKit


class ReceiveCardNoticeView: UIView {
    var leftBlock: Function?
    var rightBlock: Function?
    
    lazy var topImageView = UIImageView().then { imageView in
        imageView.image = R.image.top_alert_top_title_bg()
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(16), title: "领取提示", fontColor: .x333333)
    }
    
    lazy var contentLabel = UILabel().then { label in
        label.qk.setProperty(font: .xLight(14), title: "", fontColor: .x333333)
        label.numberOfLines = 0
    }
    
    lazy var leftButton = UIButton().then { button in
        button.cornerRadius = 4
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(UIColor(hex: 0x046626), for: .normal)
        button.borderWidth = 0.5
        button.borderColor = .adapterColor("#046626")
        button.setTitle("取消", for: .normal)
        button.addTarget(self, action: #selector(leftClick), for: .touchUpInside)
    }
    
    lazy var rightButton = UIButton().then { button in
        button.cornerRadius = 4
        button.si.backgroundColor(.x046626, for: .normal)
        button.si.backgroundColor(.xF0F0F0, for: .disabled)
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitleColor(.x999999, for: .disabled)
        button.setTitle("继续领取", for: .normal)
        button.addTarget(self, action: #selector(rightClick), for: .touchUpInside)
        button.isEnabled = false
    }
    
    lazy var agreeView = UIView().then { (view) in
        view.addSubview(self.checkbox)
        self.checkbox.snp.makeConstraints { maker in
            maker.leading.centerY.equalToSuperview()
            maker.width.height.equalTo(20)
        }
        
        let label = UILabel()
        label.font = .xLight(10)
        label.textColor = .black
        label.text = "勾选表示已阅读并同意"
        view.addSubview(label)
        label.snp.makeConstraints { (maker) in
            maker.centerY.equalToSuperview()
            maker.left.equalTo(self.checkbox.snp.right)
        }
        
        let protocolButton = UIButton()
        protocolButton.titleLabel?.font = .xLight(12)
        protocolButton.setTitle("《西西弗亲情卡服务协议》", for: .normal)
        protocolButton.setTitleColor(.adapterColor("#DFA450"), for: .normal)
        protocolButton.rx.tap.subscribe(onNext: { [weak self] (_) in
            let webVC = QWebVC()
            webVC.urlString = QWebUrl.familyUserProtocol
            webVC.naviTitle = "西西弗亲情卡服务协议"
            QLink.link(webVC)
        }).disposed(by: self.rx.disposeBag)
        view.addSubview(protocolButton)
        protocolButton.snp.makeConstraints { (maker) in
            maker.left.equalTo(label.snp.right)
            maker.right.equalToSuperview()
            maker.firstBaseline.equalTo(label)
        }
    }
    
    lazy var checkbox = UIButton().then { button in
        button.setImage(R.image.card_chose_unselected(), for: .normal)
        button.setImage(R.image.card_chose_selected(), for: .selected)
        button.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
    }
    
    func layoutUI() {
        addSubviews([topImageView, titleLabel, contentLabel, leftButton, rightButton,agreeView])
        topImageView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(50)
        }
        
        titleLabel.snp.makeConstraints { make in
            make.centerX.equalTo(topImageView)
            make.top.equalToSuperview().offset(18)
        }
        
        contentLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(16)
            make.right.equalToSuperview().offset(-12)
            make.top.equalToSuperview().offset(65)
        }
        
        leftButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.bottom.equalToSuperview().offset(-50)
            make.height.equalTo(44)
        }
        rightButton.snp.makeConstraints { make in
            make.trailing.equalToSuperview().offset(-16)
            make.centerY.size.equalTo(self.leftButton)
            make.left.equalTo(self.leftButton.snp.right).offset(17)
        }
        
        agreeView.snp.makeConstraints { make in
            make.bottom.equalTo(-13)
            make.centerX.equalToSuperview()
            make.height.equalTo(30)
        }
        
        bind()
    }
    
    func bind() {
        // 将富文本字符串应用到 UILabel
        contentLabel.attributedText = "*领取成功后，主卡用户可以查看您的消费金额，但不能查看具体消费明细；\n*亲情卡卡面暂不支持自选，领取成功后，卡面图案可能与主卡不一致；\n*亲情卡完整使用说明可查看《亲情卡使用说明》\n确认继续领取吗？".masString(masString: "《亲情卡使用说明》", lineSpace: 6, color: .x046626, font: .xLight(14))
        
        
        
        // 添加点击手势
        let tapGesture = UITapGestureRecognizer(target: self, action: #selector(handleTap(_:)))
        contentLabel.isUserInteractionEnabled = true
        contentLabel.addGestureRecognizer(tapGesture)
        
        self.checkbox.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.checkbox.isSelected = !self.checkbox.isSelected
            self.rightButton.isEnabled = self.checkbox.isSelected
        }).disposed(by: self.rx.disposeBag)
    }
    
    @objc func handleTap(_ gesture: UITapGestureRecognizer) {
        let webVC = QWebVC()
        webVC.urlString = QWebUrl.useFamilyProtocol
        webVC.naviTitle = "亲情卡使用说明"
        QLink.link(webVC)
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        backgroundColor = .white
        cornerRadius = 12
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    @objc func leftClick() {
        if leftBlock != nil {
            leftBlock!()
        }
    }
    
    @objc func rightClick() {
        if rightBlock != nil {
            rightBlock!()
        }
    }
    
}
