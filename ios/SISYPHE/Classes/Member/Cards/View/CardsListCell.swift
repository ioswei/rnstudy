//
//  CardsListCell.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2022/4/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.kMargin
import UIKit


enum CardsType: Int {
    case normal,freeze,loss,locked
}
class CardsListCell: UITableViewCell {
    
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
    
    override func layoutSubviews() {
        super.layoutSubviews()
        self.totalAmountLabel.cornerRadius = 13.5
    }
    
    
    
    func viewLayout() {
        contentView.addSubview(containerView)
        contentView.addSubview(familyCardImgView)
        contentView.addSubview(subFamilyCardImgView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalTo(12)
            maker.height.equalTo(217.fit)
            maker.bottom.equalToSuperview()
        }
        
        familyCardImgView.snp.makeConstraints { make in
            make.right.equalTo(containerView).offset(8)
            make.top.equalTo(containerView).offset(11)
            make.size.equalTo(CGSize(width: 71, height: 38))
        }
        
        subFamilyCardImgView.snp.makeConstraints { make in
            make.right.equalTo(containerView).offset(6)
            make.top.equalTo(containerView).offset(10)
            make.height.equalTo(40)
        }
        subFamilyCardImgView.addSubview(familyCardCountLabel)
        familyCardCountLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.right.equalTo(-28)
            make.top.equalTo(2)
            make.bottom.equalToSuperview()
        }
        
        self.containerView.addSubview(self.totalAmountLabel)
        self.totalAmountLabel.snp.makeConstraints { make in
            make.left.top.equalTo(12)
            make.height.equalTo(27)
            make.width.equalTo(80)
        }
        
        self.containerView.addSubview(self.lockedImageView)
        self.lockedImageView.snp.makeConstraints { make in
            make.left.equalTo(23)
            make.bottom.equalTo(-38)
        }
        
        self.containerView.addSubview(self.lockedTitleLabel)
        self.lockedTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(self.lockedImageView.snp.right).offset(6)
            make.centerY.equalTo(self.lockedImageView.snp.centerY)
        }
        
        self.containerView.addSubview(cardNumberLabel)
        cardNumberLabel.snp.makeConstraints { make in
            make.left.equalTo(self.totalAmountLabel.snp.left)
            make.height.equalTo(26)
            make.bottom.equalTo(-15)
        }
        
        self.containerView.addSubview(self.statementButton)
        self.statementButton.snp.makeConstraints { make in
            make.right.bottom.equalTo(-12)
            make.height.equalTo(27)
            make.size.equalTo(CGSize.init(width: 95, height: 27))
        }
        self.total = 0.00
    }
    
    private var isNoUse: Bool = false {
        didSet {
            self.bgLayerView.isHidden = self.isNoUse
            self.bgMaskView.isHidden = !self.isNoUse
            self.lockedImageView.isHidden = !self.isNoUse
            self.lockedTitleLabel.isHidden = !self.isNoUse
        }
    }
    
    private var cardStatusStr: String = "" {
        didSet {
            let attrString = NSMutableAttributedString.init(string: self.cardStatusStr, attributes: [.kern: 0.89])
            self.lockedTitleLabel.attributedText = attrString
        }
    }
    
    var cardListModel: CardListModel = CardListModel() {
        didSet {
            self.total = cardListModel.balance
            self.cardType = cardListModel.certificateControlStatusEnum ?? .PAUSE_ACTIVE
            self.containerView.si.loadImagePath(path: cardListModel.frontImgAddr, placeholder: R.image.cards_list_preload())
            
            if cardListModel.familyQuantity > 0 {
                subFamilyCardImgView.isHidden = false
                familyCardCountLabel.text = "含 \(cardListModel.familyQuantity) 张亲情卡"
            } else {
                subFamilyCardImgView.isHidden = true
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
            
            
            let cardCodeType = (cardListModel.isECard ? "电子卡" : "实体卡")
            let cardCodeLeftAttachSpacing = NSTextAttachment()
            cardCodeLeftAttachSpacing.image = UIImage.init()
            cardCodeLeftAttachSpacing.bounds = CGRect(x: 0, y: 0, width: 10, height: 6)
            let cardCodeLeftSpacing = NSAttributedString(attachment: cardCodeLeftAttachSpacing)
            
            let cardCodeMidAttachSpacing = NSTextAttachment()
            cardCodeMidAttachSpacing.image = UIImage.init()
            cardCodeMidAttachSpacing.bounds = CGRect(x: 0, y: 0, width: 10, height: 6)
            let cardCodeMidSpacing = NSAttributedString(attachment: cardCodeMidAttachSpacing)
            
            let cardCodeRightAttachSpacing = NSTextAttachment()
            cardCodeRightAttachSpacing.image = UIImage.init()
            cardCodeRightAttachSpacing.bounds = CGRect(x: 0, y: 0, width: 10, height: 6)
            let cardCodeRightSpacing = NSAttributedString(attachment: cardCodeRightAttachSpacing)
            
            let cardNumberttributeString = NSMutableAttributedString()
            let cardCodeAttributeString = NSMutableAttributedString(string: cardCode,
                                                                    attributes: [
                                                                        .font: UIFont.xRegular(12),
                                                                        .foregroundColor: UIColor.white])
            let cardCodeTypeAttributeString = NSMutableAttributedString(string: cardCodeType,
                                                                        attributes: [
                                                                            .font: UIFont.xRegular(10),
                                                                            .foregroundColor: UIColor.white])
            cardNumberttributeString.append(cardCodeLeftSpacing)
            cardNumberttributeString.append(cardCodeAttributeString)
            cardNumberttributeString.append(cardCodeMidSpacing)
            cardNumberttributeString.append(cardCodeTypeAttributeString)
            cardNumberttributeString.append(cardCodeRightSpacing)
            if let rang = cardNumberttributeString.string.range(of: cardCodeType) {
                let typeRange = cardNumberttributeString.string.si.nsRange(from: rang)
                cardNumberttributeString.addAttribute(.baselineOffset, value: 0.5 * (12 - 10), range: typeRange)
            }
            self.cardNumberLabel.attributedText = cardNumberttributeString
        }
    }
    
    private var cardType : CardControlDetailsType = .PAUSE_ACTIVE {
        didSet {
            switch self.cardType {
            case .BLOCK:
                self.isNoUse = true
                self.lockedImageView.image = R.image.freeze_icon()
                self.cardStatusStr = "已冻结"
            case .LOCK:
                self.isNoUse = true
                self.lockedImageView.image = R.image.locked_icon()
                self.cardStatusStr = "已锁定"
            case .LOSS:
                self.isNoUse = true
                self.lockedImageView.image = R.image.loss_icon()
                self.cardStatusStr = "已挂失"
            default:
                self.isNoUse = false
            }
        }
    }
    
    private var total: Double = 0.00 {
        didSet {
            totalAmountLabel.isHidden = false
            if cardListModel.accountLevel == .familyCard { // 副卡亲情卡
                if self.cardListModel.subAccountLimit <= 0 {
                    totalAmountLabel.isHidden = true
                } else {
                    let totalAmountStr = String(format: "%.2f", self.cardListModel.remainderBalance)
                    let totalStr = "今日可用余额: \(totalAmountStr) 元"
                    let attText = totalStr.masString(masString: totalAmountStr, color: UIColor.white, font: UIFont.sBold(14))
                    self.totalAmountLabel.attributedText = attText
                    let sizeWidth = attText.size().width
                    self.totalAmountLabel.snp.remakeConstraints { make in
                        make.left.top.equalTo(12)
                        make.height.equalTo(27)
                        make.width.equalTo(sizeWidth + 12 + 20)
                    }
                }
                familyCardImgView.isHidden = false
            } else {
                familyCardImgView.isHidden = true
                let totalAmountStr = String(format: "%.2f", self.total)
                let totalStr = "当前余额: \(totalAmountStr) 元"
                let attText = totalStr.masString(masString: totalAmountStr, color: UIColor.white, font: UIFont.sBold(14))
                self.totalAmountLabel.attributedText = attText
                let sizeWidth = attText.size().width
                self.totalAmountLabel.snp.remakeConstraints { make in
                    make.left.top.equalTo(12)
                    make.height.equalTo(27)
                    make.width.equalTo(sizeWidth + 12 + 20)
                }
            }
        }
    }
    
    // MARK: Properties
    lazy var containerView = UIImageView().then { (view) in
        view.cornerRadius = 8
        view.addSubview(self.bgLayerView)
        self.bgLayerView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        
        view.addSubview(self.bgMaskView)
        self.bgMaskView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    lazy var totalAmountLabel = PaddingLabel().then { label in
        label.font = .xMedium(12)
        label.textColor = .white
        label.textAlignment = .left
        label.backgroundColor = UIColor.black.withAlphaComponent(0.4)
        label.textInsets = UIEdgeInsets(top: 0, left: 12, bottom: 2, right: 0)
    }
    
    lazy var lockedImageView = UIImageView().then { (view) in
        view.image = R.image.freeze_icon()
        view.cornerRadius = 8
    }
    
    lazy var lockedTitleLabel = UILabel().then { (view) in
        view.font = .xRegular(16)
        view.textColor = .white
    }
    
    lazy var cardNumberLabel = SISLabel().then { (view) in
        view.qk.setProperty(font: .xRegular(12), title: "", fontColor: .white)
        view.cornerRadius = 13
        view.backgroundColor = UIColor.black.withAlphaComponent(0.4)
        view.verticalAlignment = .VerticalAlignmentMiddle
    }
    
    lazy var statementButton = UIButton().then { (view) in
        view.titleLabel?.font = .xRegular(12)
        view.isUserInteractionEnabled = false
        view.layer.borderColor = UIColor.white.cgColor
        view.layer.borderWidth = 0.5
        view.cornerRadius = 13.5
        
        let imageView = UIImageView.init(image: R.image.statement_list_icon())
        view.addSubview(imageView)
        imageView.snp.makeConstraints { make in
            make.centerY.equalToSuperview().offset(-1)
            make.left.equalTo(11)
        }
        
        let titleLabel = UILabel().then { (view) in
            view.font = .xRegular(12)
            view.textColor = .white
            view.text = "消费明细"
        }
        view.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(imageView.snp.right).offset(2.0)
            make.centerY.equalToSuperview()
        }
    }
    
    lazy var familyCardImgView = UIImageView().then { view in
        view.image = UIImage.init(named: "receive_success_card")
    }
    
    lazy var subFamilyCardImgView = UIImageView().then { view in
        view.image = UIImage.init(named: "family_card_back")
    }
    
    lazy var familyCardCountLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(10), title: "", fontColor: .white)
    }
    
    //渐变遮罩2
    lazy var bgLayerView: UIImageView = {
        let bgLayerView = UIImageView()
        bgLayerView.image = R.image.cardListMask()
        bgLayerView.isHidden = true
        return bgLayerView
    }()
    //透明层遮罩
    lazy var bgMaskView: UIView = {
        let view = UIView()
        view.backgroundColor = UIColor.black.withAlphaComponent(0.6)
        view.isHidden = true
        return view
    }()
}
