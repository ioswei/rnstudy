//
//  ElectronicCardCell.swift
//  SISYPHE
//
//  Created by sy.best on 2022/6/21.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import RxCocoa


class ElectronicCardCell:  UITableViewCell, WriteOffLblProtocol {
    weak var delegate: BaseCellDelegate?
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.backgroundColor = UIColor.clear
        self.selectionStyle = .none
        self.viewLayout()
    }
    
    func viewLayout() {
        self.contentView.addSubview(containerView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(16)
            maker.height.equalTo(28 + 217.fit)
            maker.bottom.equalToSuperview()
        }
        
        self.containerView.addSubview(self.buyDateLabel)
        self.buyDateLabel.snp.makeConstraints { make in
            make.top.equalTo(2)
            make.left.equalTo(18)
            make.height.equalTo(27)
            make.width.equalTo(180)
        }
        
        self.containerView.addSubview(self.totalAmountLabel)
        self.totalAmountLabel.snp.makeConstraints { make in
            make.top.equalTo(2)
            make.right.equalTo(-18)
            make.height.equalTo(27)
            make.width.equalTo(100)
        }
        
        self.containerView.addSubview(self.eCardTypeLabel)
        self.eCardTypeLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(self.cardCoverImageView.snp.top).offset(12)
            make.height.equalTo(28)
        }
        
        self.containerView.addSubview(self.cardNumberLabel)
        self.cardNumberLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.height.equalTo(18)
            make.bottom.equalTo(self.cardCoverImageView.snp.bottom).offset(-17)
        }
        
        self.containerView.addSubview(self.lockedTitleLabel)
        self.lockedTitleLabel.snp.makeConstraints { make in
            make.right.equalTo(-20)
            make.centerY.equalTo(self.cardNumberLabel.snp.centerY)
        }
        
        self.containerView.addSubview(self.lockedImageView)
        self.lockedImageView.snp.makeConstraints { make in
            make.right.equalTo(self.lockedTitleLabel.snp.left).offset(-8)
            make.centerY.equalTo(self.lockedTitleLabel.snp.centerY)
        }
        
        self.containerView.addSubview(self.giftCardButton)
        self.giftCardButton.snp.makeConstraints { make in
            make.right.equalTo(-14)
            make.height.equalTo(28)
            make.width.equalTo(78)
            make.centerY.equalTo(self.lockedTitleLabel.snp.centerY)
        }
        
        self.containerView.addSubview(self.addCardButton)
        self.addCardButton.snp.makeConstraints { make in
            make.right.equalTo(self.giftCardButton.snp.left).offset(-6)
            make.centerY.width.height.equalTo(self.giftCardButton)
        }
    }
    
    var cardListModel: ElectronicCardModel = ElectronicCardModel() {
        didSet {
            self.totalAmountLabel.text = "充值金额：\(String(format: "%.2f", self.cardListModel.topUpAmount))元"
            self.buyDateLabel.text = "购卡时间：\(self.cardListModel.promiseTime)"
            self.cardType = self.cardListModel.certificateDetailResVo.eCardStatus
            self.cardCoverImageView.si.loadImagePath(path: self.cardListModel.certificateDetailResVo.frontImgAddr, placeholder: R.image.cards_list_preload())
            let gender = PersonalInfo.instance.genderType
            let avatarPlaceholder = gender == .female ? R.image.pld_avatar_female() : R.image.pld_avatar_male()
            self.chumNikeNameLabel.text = "好友 \(self.cardListModel.certificateDetailResVo.chum.nickName) 已收到你赠送的电子卡"
            if self.cardListModel.certificateDetailResVo.chum.status == .writeOff {
                self.chumImageView.image = R.image.ic_writeoff()
                self.chumNikeNameLabel.isHidden = true
                self.writeOffLbl.isHidden = false
                self.writeOffrefixLabel.isHidden = false
                self.writeOffAfterLabel.isHidden = false
            } else {
                self.chumImageView.si.loadImagePath(path: self.cardListModel.certificateDetailResVo.chum.avatarUrl, placeholder: avatarPlaceholder)
                self.chumNikeNameLabel.isHidden = false
                self.writeOffLbl.isHidden = true
                self.writeOffrefixLabel.isHidden = true
                self.writeOffAfterLabel.isHidden = true
            }
            var cardCode = cardListModel.certificateCode
            if cardCode.count > 6 {
                let start = cardCode.index(cardCode.startIndex, offsetBy: 0)
                let end = cardCode.index(cardCode.endIndex, offsetBy: -5)
                cardCode.replaceSubrange(start...end, with: String(repeating: "*", count: cardCode.count - 4))
            } else if cardCode.count >= 3 &&  cardCode.count <= 6 {
                let start = cardCode.index(cardCode.startIndex, offsetBy:0)
                let end = cardCode.index(cardCode.endIndex, offsetBy: -3)
                cardCode.replaceSubrange(start...end, with: String(repeating: "*", count: cardCode.count - 2))
            } else if cardCode.count > 1 {
                let start = cardCode.index(cardCode.startIndex, offsetBy:0)
                let end = cardCode.index(cardCode.endIndex, offsetBy: -2)
                cardCode.replaceSubrange(start...end, with: String(repeating: "*", count: cardCode.count - 1))
            }
            self.cardNumberLabel.text = cardCode
            let cardCodeWidth = cardCode.si.widthForComment(font: UIFont.xRegular(12))
            self.cardNumberLabel.snp.remakeConstraints { make in
                make.left.equalTo(12)
                make.height.equalTo(26)
                make.width.equalTo(cardCodeWidth+30)
                make.bottom.equalTo(self.cardCoverImageView.snp.bottom).offset(-17)
            }
            
            let eCardType = "西西弗\(self.cardListModel.certificateDetailResVo.accountType == .ACCOUNT_GIFT_CARD ? "礼品" : "阅读")卡"
            let eCardTypeWidth = eCardType.si.widthForComment(font: UIFont.xMedium(12))
            self.eCardTypeLabel.text = eCardType
            self.eCardTypeLabel.snp.remakeConstraints { make in
                make.left.equalTo(12)
                make.width.equalTo(eCardTypeWidth+30)
                make.top.equalTo(self.cardCoverImageView.snp.top).offset(12)
                make.height.equalTo(28)
            }
        }
    }
    
    func lableDisplay(isHidden: Bool) {
        self.lockedImageView.isHidden = isHidden
        self.lockedTitleLabel.isHidden = isHidden
        self.giftCardButton.isHidden = !isHidden
        self.addCardButton.isHidden = !isHidden
    }
    
    @objc func buttonAction(button: UIButton) {
        self.delegate?.actionCell?(cell: self, model: button.tag)
    }
    
    private var cardType : ECardStatus = .UN_BOUND {
        didSet {
            self.lockedTitleLabel.text = self.cardType.description
            switch self.cardType {
            case .UN_BOUND:
                self.lableDisplay(isHidden: true)
                self.containerBottomView.isHidden = true
                self.containerView.snp.remakeConstraints { maker in
                    maker.left.equalTo(kMargin)
                    maker.right.equalTo(-kMargin)
                    maker.top.equalTo(16)
                    maker.height.equalTo(28 + 217.fit)
                    maker.bottom.equalToSuperview()
                }
                
            case .BIND_YOUR_SELF:
                self.lableDisplay(isHidden: false)
                self.containerBottomView.isHidden = true
                self.lockedImageView.image = R.image.ecard_binded()
                self.containerView.snp.remakeConstraints { maker in
                    maker.left.equalTo(kMargin)
                    maker.right.equalTo(-kMargin)
                    maker.top.equalTo(16)
                    maker.height.equalTo(28 + 217.fit)
                    maker.bottom.equalToSuperview()
                }
                
            case .PRESENTED:
                self.lableDisplay(isHidden: false)
                self.containerBottomView.isHidden = false
                self.lockedImageView.image = R.image.ecard_giving()
                self.containerView.snp.remakeConstraints { maker in
                    maker.left.equalTo(kMargin)
                    maker.right.equalTo(-kMargin)
                    maker.top.equalTo(16)
                    maker.height.equalTo(38 + 28 + 217.fit)
                    maker.bottom.equalToSuperview()
                }
            }
        }
    }
    
    // MARK: Properties
    lazy var containerView = UIView().then { (view) in
        view.cornerRadius = 8
        view.backgroundColor = .white
        view.addSubview(self.containerTopView)
        view.addSubview(self.cardCoverImageView)
        self.cardCoverImageView.snp.makeConstraints { make in
            make.top.equalTo(28)
            make.left.right.equalToSuperview()
            make.height.equalTo(217.fit)
        }
        
        view.addSubview(self.containerBottomView)
        self.containerBottomView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
            make.height.equalTo(44)
        }
    }
    
    lazy var containerTopView = UIView().then { (view) in
        view.frame = CGRect(x: 0, y: 0, width: QWidthScreen-32, height: 52)
        view.layer.cornerRadius = 8
        view.alpha = 0.8
        // fillCode
        let bglayer1 = CAGradientLayer()
        bglayer1.colors = [UIColor(red: 1, green: 1, blue: 1, alpha: 1.00).cgColor,
                           UIColor(red: 0.93, green: 0.87, blue: 0.83, alpha: 1.00).cgColor]
        bglayer1.locations = [0, 1]
        bglayer1.startPoint = CGPoint(x: 0.57, y: -0.36)
        bglayer1.endPoint = CGPoint(x: 0.57, y: 1.35)
        bglayer1.frame = view.bounds
        view.layer.addSublayer(bglayer1)
    }
    
    lazy var containerBottomView = UIView().then { (view) in
        view.backgroundColor = UIColor(hex: 0xFFFDFA)
        
        let imageView = UIImageView.init(image: R.image.ecard_texture())
        view.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.left.right.bottom.equalToSuperview()
        }
        
        view.addSubview(self.chumImageView)
        self.chumImageView.snp.makeConstraints { make in
            make.left.equalTo(20)
            make.centerY.equalToSuperview()
            make.height.width.equalTo(26)
        }
        
        view.addSubview(self.chumNikeNameLabel)
        self.chumNikeNameLabel.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.left.equalTo(self.chumImageView.snp.right).offset(9)
            make.centerY.equalToSuperview()
        }
    
        view.addSubview(self.writeOffrefixLabel)
        self.writeOffrefixLabel.snp.makeConstraints { make in
            make.left.equalTo(self.chumImageView.snp.right).offset(9)
            make.centerY.equalTo(self.chumImageView.snp.centerY)
        }
        
        view.addSubview(self.writeOffLbl)
        self.writeOffLbl.snp.makeConstraints { make in
            make.left.equalTo(self.writeOffrefixLabel.snp.right)
            make.centerY.equalTo(self.chumImageView.snp.centerY)
        }
        
        view.addSubview(self.writeOffAfterLabel)
        self.writeOffAfterLabel.snp.makeConstraints { make in
            make.left.equalTo(self.writeOffLbl.snp.right)
            make.centerY.equalTo(self.chumImageView.snp.centerY)
        }
    }
    
    lazy var writeOffrefixLabel = SISLabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.textAlignment = .left
        label.text = "好友 "
        label.verticalAlignment = .VerticalAlignmentMiddle
        label.isHidden = true
    }
    
    lazy var writeOffAfterLabel = SISLabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.textAlignment = .left
        label.numberOfLines = 2
        label.text = " 已收到你赠送的电子卡"
        label.verticalAlignment = .VerticalAlignmentMiddle
        label.isHidden = true
    }
    
    lazy var writeOffLbl = self.getWriteOffLbl().then { view in
        view.isHidden = true
    }
    
    lazy var chumImageView = UIImageView().then { (view) in
        view.cornerRadius = 13
    }
    
    lazy var chumNikeNameLabel = SISLabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.textAlignment = .left
        label.numberOfLines = 2
        label.verticalAlignment = .VerticalAlignmentMiddle
    }
    
    lazy var cardCoverImageView = UIImageView().then { (view) in
        view.addSubview(self.bgLayerView)
        view.cornerRadius = 8
        self.bgLayerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    lazy var buyDateLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
        label.textAlignment = .left
    }
    
    lazy var totalAmountLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
    }
    
    lazy var lockedImageView = UIImageView().then { (view) in
        view.image = R.image.freeze_icon()
    }
    
    lazy var lockedTitleLabel = UILabel().then { (view) in
        view.font = .xMedium(16)
        view.textColor = .white
    }
    
    lazy var eCardTypeLabel = SISLabel().then { (view) in
        view.qk.setProperty(font: .xMedium(12), title: "", fontColor: .white)
        view.cornerRadius = 14
        view.backgroundColor = UIColor.black.withAlphaComponent(0.4)
        view.textAlignment = .center
        view.verticalAlignment = .VerticalAlignmentMiddle
    }
    
    lazy var cardNumberLabel = SISLabel().then { (view) in
        view.qk.setProperty(font: .xRegular(12), title: "", fontColor: .white)
        view.cornerRadius = 13
        view.backgroundColor = UIColor.black.withAlphaComponent(0.4)
        view.textAlignment = .center
        view.verticalAlignment = .VerticalAlignmentMiddle
    }
    
    lazy var addCardButton = UIButton().then { button in
        button.setTitle("立即绑定", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = UIFont.xRegular(12)
        button.layer.cornerRadius = 14
        button.layer.borderColor = UIColor.white.withAlphaComponent(0.5).cgColor
        button.layer.borderWidth = 0.5
        button.contentVerticalAlignment = .center
        button.contentHorizontalAlignment = .center
        button.tag = 1
        button.isHidden = true
        button.addTarget(self, action: #selector(buttonAction(button:)), for: .touchUpInside)
    }
    
    lazy var giftCardButton = UIButton().then { button in
        button.setTitle("赠送好友", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.titleLabel?.font = UIFont.xRegular(12)
        button.layer.cornerRadius = 14
        button.layer.borderColor = UIColor.white.withAlphaComponent(0.5).cgColor
        button.layer.borderWidth = 0.5
        button.contentVerticalAlignment = .center
        button.contentHorizontalAlignment = .center
        button.tag = 2
        button.isHidden = true
        button.addTarget(self, action: #selector(buttonAction(button:)), for: .touchUpInside)
    }
    
    //渐变遮罩2
    lazy var bgLayerView: UIImageView = {
        let bgLayerView = UIImageView()
        bgLayerView.image = R.image.cardListMask()
        return bgLayerView
    }()
}
