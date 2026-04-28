//
//  CardDetailHeaderView.swift
//  SISYPHE
//
//  Created by AWL on 2022/4/18.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
import let SiSYPHEBase.kMargin
import SnapKit
import Kingfisher


class CardDetailHeaderView: UITableViewCell {
    var jumpSubCardBlcok: ((String) -> Void)?
    var sendGiftCardBlock: Function?
    
    static let imageHight: CGFloat = 217.fit
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        backgroundColor = .clear
        layoutUI ()
    }
    
    func layoutUI () {
        contentView.addSubviews([limitContentView,familyContentView,backImageView, defaultImageView,familyCardImgView])
        backImageView.addSubview(self.subLayerView)
        backImageView.addSubview(self.topView)
        backImageView.addSubview(self.virtualTagLabel)
        backImageView.addSubviews([currentTextLabel,currentUnitLabel,currentMoneyLabel,cradNumberLabel,dispalyCardNumberBtn])
        
        backImageView.snp.makeConstraints { make in
            make.top.equalTo(8)
            make.left.equalTo(kMargin)
            make.right.equalTo(-kMargin)
            make.height.equalTo(CardDetailHeaderView.imageHight)
            make.bottom.equalTo(-18)
        }
        
        familyCardImgView.snp.makeConstraints { make in
            make.right.equalTo(backImageView).offset(8.fit)
            make.top.equalTo(backImageView).offset(11.fit)
            make.size.equalTo(CGSize(width: 71, height: 38).fit)
        }
        
        defaultImageView.snp.makeConstraints { make in
            make.edges.equalTo(backImageView)
        }
        
        topView.snp.makeConstraints { make in
            make.top.left.right.equalTo(backImageView)
            make.height.equalTo(28)
        }
        
        currentTextLabel.snp.makeConstraints { make in
            make.left.equalTo(kMargin)
            make.bottom.equalTo(-18)
        }
        
        currentMoneyLabel.snp.makeConstraints { make in
            make.left.equalTo(currentTextLabel.snp.right).offset(6)
            make.bottom.equalTo(currentTextLabel).offset(2)
        }
        
        currentUnitLabel.snp.makeConstraints { make in
            make.left.equalTo(currentMoneyLabel.snp.right).offset(6)
            make.bottom.equalTo(currentTextLabel)
        }
        
        dispalyCardNumberBtn.snp.makeConstraints { make in
            make.right.equalTo(-16)
            make.width.equalTo(18)
            make.height.equalTo(14)
            make.centerY.equalTo(currentTextLabel)
        }
        dispalyCardNumberBtn.si.setEnlargeEdge(top: 8, bottom: 8, left: 8, right: 8)
        
        cradNumberLabel.snp.makeConstraints { make in
            make.right.equalTo(dispalyCardNumberBtn.snp.left).offset(-8)
            make.centerY.equalTo(dispalyCardNumberBtn)
        }
        
        let more = (QWidthScreen - 29*2 - 94.fit*3)*0.5
        let margin = more * (8.0/19.0)
        let pading = more * (11.0/19.0)
        for i in 0..<3 {
            let cell = FamilySubCardCell.init(frame: CGRect.init(x: pading+(margin+94.fit)*CGFloat(i), y: 32, width: 94.fit, height: 58.fit))
            cell.tag = i
            cardContenView.addSubview(cell)
            familyCardArrayViews.append(cell)
            cell.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(clickSubCard)))
        }
    }
    
    lazy var headerModel = CardDetailModel(){
        didSet {
            if headerModel.certificateCode.count > 0 {
                self.subLayerView.isHidden = false
                self.defaultImageView.isHidden = true
            }
            currentMoneyLabel.text = headerModel.balance.priceString
            
            self.limitContentView.isHidden = true
            familyCardImgView.isHidden = true
            familyContentView.isHidden = true
            self.limitContentView.snp.removeConstraints()
            self.familyContentView.snp.removeConstraints()
            currentTextLabel.text = "当前余额"
            
            /// 储值卡
            if headerModel.cardType == .PREPAID_CARD && headerModel.isFamilyOpen {
                backImageView.snp.remakeConstraints { make in
                    make.top.equalTo(12)
                    make.left.equalTo(kMargin)
                    make.right.equalTo(-kMargin)
                    make.height.equalTo(CardDetailHeaderView.imageHight)
                }
                /// 亲情卡
                if headerModel.accountLevel == .familyCard {
                    familyCardImgView.isHidden = false
                    self.limitContentView.isHidden = false
                    self.limitContentView.snp.makeConstraints { make in
                        make.left.right.equalTo(backImageView)
                        make.top.equalTo(backImageView.snp.bottom).offset(-20)
                        make.height.equalTo(50)
                        make.bottom.equalTo(-12)
                    }
                    if headerModel.subAccountLimit > 0 {
                        limitMoneyLabel.text = "每日消费限额：\(headerModel.subAccountLimit)元"
                    } else {
                        limitMoneyLabel.text = "每日消费限额：无限制"
                    }
                    if headerModel.detailQueryMode == .PRIMARY_QUERY_SUB {
                        limitUserLabel.text = "持卡人：\(headerModel.subAccountRealName)"
                    } else if headerModel.detailQueryMode == .SUB_QUERY_SUB {
                        limitUserLabel.text = "赠卡人：\(headerModel.primaryAccountRealName)"
                    }
                    if headerModel.subAccountLimit <= 0 {
                        currentTextLabel.isHidden = true
                        currentMoneyLabel.isHidden = true
                        currentUnitLabel.isHidden = true
                    } else {
                        currentTextLabel.isHidden = false
                        currentMoneyLabel.isHidden = false
                        currentUnitLabel.isHidden = false
                        currentTextLabel.text = "今日可用余额"
                        currentMoneyLabel.text = headerModel.remainderBalance.priceString
                    }
                } else { /// 主卡
                    familyContentView.isHidden = false
                    self.familyContentView.snp.makeConstraints { make in
                        make.left.equalTo(backImageView).offset(13)
                        make.right.equalTo(backImageView).offset(-13)
                        make.top.equalTo(backImageView.snp.bottom).offset(-20)
                        make.height.equalTo(115-58+58.fit)
                        make.bottom.equalTo(-12)
                    }
                    if headerModel.cardDetailDTOList.count > 0 {
                        familyTitleLabel.text = "已赠送 \(headerModel.cardDetailDTOList.count) 张亲情卡"
                    } else {
                        familyTitleLabel.text = "还未赠送亲情卡"
                    }
                    setupSubCardUI()
                }
            } else {
                backImageView.snp.remakeConstraints { make in
                    make.top.equalTo(12)
                    make.left.equalTo(kMargin)
                    make.right.equalTo(-kMargin)
                    make.height.equalTo(CardDetailHeaderView.imageHight)
                    make.bottom.equalTo(-18)
                }
            }
            
            topView.isHidden = true
            backImageView.si.loadImagePath(path: headerModel.frontImgAddr, placeholder: R.image.card_detail_header_background())
            if headerModel.controlDetails.contains(.BLOCK) {
                topView.noticeLabel.text = "该卡已被冻结，如需解冻请联系客服或前往门店联系工作人员。"
                topView.isHidden = false
            } else if headerModel.controlDetails.contains(.LOCK) {
                topView.noticeLabel.text = "该卡已被锁定，如需解锁请点击下方功能按钮进行操作。"
                topView.isHidden = false
            } else if headerModel.controlDetails.contains(.LOSS) {
                topView.noticeLabel.text = "该卡已挂失，如需解除挂失请点击下方功能按钮进行操作。"
                topView.isHidden = false
            }
            
            if topView.isHidden {
                virtualTagLabel.snp.remakeConstraints { make in
                    make.width.equalTo(52)
                    make.height.equalTo(18)
                    make.top.equalTo(12)
                    make.left.equalTo(16)
                }
            } else {
                virtualTagLabel.snp.remakeConstraints { make in
                    make.width.equalTo(52)
                    make.height.equalTo(18)
                    make.top.equalTo(topView.snp.bottom).offset(12)
                    make.left.equalTo(16)
                }
            }
            
            if headerModel.certificateType == .ENTITY_CARD {
                self.virtualTagLabel.text = "实体卡"
            } else {
                self.virtualTagLabel.text = "电子卡"
            }
            
            var cardCode = headerModel.certificateCode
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
            cradNumberLabel.text = cardCode
            
            if headerModel.isDispalyCard {
                dispalyCardNumberBtn.isSelected = true
                cradNumberLabel.text = headerModel.certificateCode
            } else {
                dispalyCardNumberBtn.isSelected = false
            }
        }
    }
    
    func setupSubCardUI() {
        for view in familyCardArrayViews {
            view.cardModel = nil
        }
        for (i, item) in self.headerModel.cardDetailDTOList.enumerated() {
            if i >= 3 {
                break
            }
            let cell = self.familyCardArrayViews[i]
            cell.cardModel = item
        }
    }
    
    @objc func clickSubCard(tapges: UITapGestureRecognizer) {
        let index: Int = tapges.view?.tag ?? 0
        if index >= self.headerModel.subValueCardDetailDTOList.count {
            if index >= self.headerModel.cardDetailDTOList.count { /// 添加
                self.sendGiftCardBlock?()
            }
        } else { // 查看
            self.jumpSubCardBlcok?(self.headerModel.cardDetailDTOList[index].certificateCode)
        }
    }
    
    @objc func dispalyCard() {
        if self.dispalyCardNumberBtn.isSelected {
            DispatchQueue.global().async {
                if self.headerModel.certificateCode.count > 0 {
                    let pasteBoard = UIPasteboard.general
                    pasteBoard.string = self.headerModel.certificateCode
                    QToast(message: "复制卡号成功")
                }
            }
        }else{
            let smsAlert = SMSCodeActionAlert()
            smsAlert.cardDetailPopType = .checkNumber
            smsAlert.cardNumber = self.headerModel.certificateCode
            smsAlert.show()
        }
    }
    
    func updateDisplayCardSuccess() {
        dispalyCardNumberBtn.isSelected = true
        cradNumberLabel.text = headerModel.certificateCode
    }
    
    lazy var subLayerView = UIView().then { layerView in
        layerView.frame = CGRect(x: 0, y: 0, width: QWidthScreen - kMargin * 2, height: CardDetailHeaderView.imageHight)
        layerView.alpha = 1
        // fillCode
        let bglayer1 = CAGradientLayer()
        bglayer1.colors = [UIColor(red: 0, green: 0, blue: 0, alpha: 0.00).cgColor, UIColor(red: 0, green: 0, blue: 0, alpha: 0.00).cgColor, UIColor(red: 0, green: 0, blue: 0, alpha: 0.30).cgColor, UIColor(red: 0, green: 0, blue: 0, alpha: 0.60).cgColor]
        bglayer1.locations = [0, 0.63, 0.87, 1]
        bglayer1.frame = layerView.bounds
        layerView.layer.addSublayer(bglayer1)
        bglayer1.startPoint = CGPoint(x: 0.50, y: 0.02)
        bglayer1.endPoint = CGPoint(x: 0.50, y: 0.97)
        layerView.isHidden = true
    }
    
    lazy var topView = RegionLimitedView().then { view in
        view.backgroundColor = UIColor.adapterColor("#FAF2F2", 0.95)
        view.noticeLabel.text = "该卡已被冻结，如需解冻请联系客服或到店联系工作人员。"
        view.noticeLabel.font = .xRegular(11)
    }
    
    lazy var virtualTagLabel = UILabel.label(.xRegular(10), textColor: .white, text: "实体卡").then { label in
        label.backgroundColor = UIColor.adapterColor("#000000", 0.35)
        label.cornerRadius = 9.0
        label.textAlignment = .center
    }
    
    lazy var backImageView = UIImageView(image: R.image.card_detail_header_background()).then { imageView in
        imageView.isUserInteractionEnabled = true
        imageView.layer.cornerRadius = 8.0
        imageView.clipsToBounds = true
        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var defaultImageView = UIImageView(image: R.image.card_detail_header_background()).then { imageView in
        imageView.isUserInteractionEnabled = false
        imageView.layer.cornerRadius = 8.0
        imageView.clipsToBounds = true
        imageView.contentMode = .scaleAspectFill
    }
    
    lazy var familyCardImgView = UIImageView().then { view in
        view.image = UIImage.init(named: "receive_success_card")
    }
    
    lazy var currentTextLabel = UILabel.label(.xRegular(14), textColor:.white , text: "当前余额")
    lazy var currentUnitLabel = UILabel.label(.xRegular(14), textColor:.white , text: "元")
    lazy var currentMoneyLabel = UILabel.label(.sBold20, textColor:.white , text: "")
    lazy var cradNumberLabel = UILabel.label(.xRegular(12), textColor: .white, text: "")
    lazy var dispalyCardNumberBtn = UIButton().then { btn in
        btn.setImage(R.image.card_detail_display(), for: .normal)
        btn.setImage(R.image.card_detail_copy(), for: .selected)
        btn.addTarget(self, action: #selector(dispalyCard), for: .touchUpInside)
    }
    
    lazy var limitContentView = UIView().then { view in
        view.isHidden = true
        view.cornerRadius = 8
        view.addSubview(limitMoneyLabel)
        view.addSubview(limitUserLabel)
        limitMoneyLabel.snp.makeConstraints { make in
            make.left.equalTo(9)
            make.bottom.equalTo(-7)
            make.height.equalTo(16)
        }
        limitUserLabel.snp.makeConstraints { make in
            make.right.equalTo(-10)
            make.bottom.equalTo(-7)
            make.height.equalTo(16)
        }
        view.backgroundColor = .adapterColor("#E2E2E2")
    }
    
    lazy var limitMoneyLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(11), title: "", fontColor: .x333333)
    }
    
    lazy var limitUserLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(11), title: "", fontColor: .x333333)
    }
    
    lazy var familyContentView = UIView().then { view in
        view.backgroundColor = .white
        view.isHidden = true
        view.layer.masksToBounds = false
        view.layer.shadowColor = UIColor.xBlack(0.02).cgColor
        view.layer.shadowOffset = CGSize(width: 0, height: 2)
        view.layer.shadowRadius = 4
        view.layer.shadowOpacity = 1.0
        view.layer.cornerRadius = 8
        view.addSubview(cardContenView)
        cardContenView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
        view.addSubview(infoContenView)
        infoContenView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.right.equalToSuperview()
            make.bottom.equalToSuperview()
            make.height.equalTo(47)
        }
        view.addSubview(familyTitleLabel)
        familyTitleLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.height.equalTo(18)
            make.bottom.equalTo(-10)
        }
    }
    
    var familyCardArrayViews:[FamilySubCardCell] = [FamilySubCardCell]()
    
    lazy var cardContenView = UIView().then { view in
    }
    
    lazy var infoContenView = UIImageView().then { view in
        view.image = UIImage.init(named: "card_info_footer_backView")
    }
    
    lazy var familyTitleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(14), title: "", fontColor: .x046626)
    }
}


class FamilySubCardCell: UIImageView {
    
    lazy var cardLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(9), title: "", fontColor: .white)
        label.backgroundColor = .xBlack(0.5)
        label.isHidden = true
        label.textAlignment = .center
    }
    
    lazy var addIcon = UIImageView().then { view in
        view.image = UIImage.init(named: "card_addSub_card")
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        isUserInteractionEnabled = true
        layoutUI()
    }
    
    var cardModel: CardDetailModel? {
        didSet {
            if let cardModel = cardModel {
                self.borderWidth = 0
                self.addIcon.isHidden = true
                self.cardLabel.isHidden = false
                self.si.loadImagePath(path: cardModel.frontImgAddr, placeholder: R.image.card_detail_header_background())
                var titleString = cardModel.subAccountRealName
                if cardModel.subAccountRealName.isEmpty {
                    titleString = FamilySubCardCell.maskSensitiveNumber(cardModel.certificateCode)
                }
                cardLabel.text = titleString
                let wordWidth = titleString.si.widthForComment(font: .xRegular(9))
                cardLabel.snp.updateConstraints { make in
                    make.width.equalTo(wordWidth+12)
                }
                self.layoutIfNeeded()
                cardLabel.si.roundCorners(.bottomLeft, radius: 8)
            } else {
                self.borderWidth = 1
                self.addIcon.isHidden = false
                self.image = nil
                self.cardLabel.isHidden = true
            }
        }
    }
    
    /// 脱敏
    class func maskSensitiveNumber(_ originalNumber: String) -> String {
        let length = originalNumber.count
        let visibleDigits = min(length, 4)
        let maskedPart = "****"
        let visiblePart = String(originalNumber.suffix(visibleDigits))
        let maskedNumber = maskedPart + visiblePart
        return maskedNumber
    }
    
    func layoutUI() {
        addSubviews([cardLabel, addIcon])
        cardLabel.snp.makeConstraints { make in
            make.right.top.equalToSuperview()
            make.height.equalTo(15)
            make.width.equalTo(20)
        }
        
        addIcon.snp.makeConstraints { make in
            make.center.equalToSuperview()
            make.width.height.equalTo(19)
        }
        self.cornerRadius = 4
        self.borderColor = .x048726
        self.borderWidth = 1
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
