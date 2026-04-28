//
//  ChoseCardListModuleView.swift
//  SISYPHE
//
//  Created by 王科茗 on 2023/12/1.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEUIKit.FSPagerViewDataSource
import class SiSYPHEUIKit.FSPagerViewCell
import protocol SiSYPHEUIKit.FSPagerViewDelegate
import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import UIKit
import class SiSYPHEUIKit.FSPagerView


class ChoseCardListModuleView: UIView {
    var sendFamilyAction: ((CardListModel) -> Void)?
    var reGiftFamilyAction: ((CardListModel,CardGiftRecordModel) -> Void)?
    var cards: [CardListModel] = [CardListModel]() {
        didSet {
            bannerView.reloadData()
            DispatchQueue.main.asyncAfter(deadline: DispatchTime.now() + 0.1) {[weak self] () -> Void in
                guard let self = self else { return }
                self.setupData()
                for (index, cardItem) in self.cards.enumerated() {
                    if cardItem.availableFamilyQuantity != 0 {
                        self.bannerView.selectItem(at: index, animated: true)
                        break
                    }
                }
            }
        }
    }
    
    lazy var infoLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(11), title: "该卡还能赠送 1 张亲情卡", fontColor: .x999999)
    }
    
    lazy var sendFamilyButton = UIButton().then { button in
        button.qk.setProperty(font: .xSemibold(16), title: "赠送这张卡", fontColor: .white)
        button.cornerRadius = 4
        button.addTarget(self, action: #selector(sendFamilyButtonClick), for: .touchUpInside)
        button.si.backgroundColor(.x046626, for: .normal)
        button.si.backgroundColor(.adapterColor("#C1C1C1"), for: .disabled)
    }
    
    lazy var giftRecordButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(11), title: "赠送记录", fontColor: .x999999)
        button.setImage(UIImage.init(named: "card_gift_arrow"), for: .normal)
        button.addTarget(self, action: #selector(giftRecordClick), for: .touchUpInside)
    }
    
    lazy var bannerView = FSPagerView().then { pagerView in
        pagerView.removesInfiniteLoopForSingleItem = true
        pagerView.isInfinite = false
        pagerView.interitemSpacing = 16.fit
        let transformer = CustomTransLinearFormer(type: .linear)
        transformer.minimumAlpha = 1
        transformer.minimumScale = 0.86
        pagerView.itemSize = CGSize(width: 311.fit, height: 197.fit)
        pagerView.register(FamilyCardListCell.self, forCellWithReuseIdentifier: FamilyCardListCell.description())
        pagerView.dataSource = self
        pagerView.delegate = self
        pagerView.transformer = transformer
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        layoutUI()
    }
    
    func layoutUI() {
        addSubview(bannerView)
        bannerView.snp.makeConstraints { make in
            make.left.right.top.equalToSuperview()
            make.height.equalTo(198.fit+32)
        }
        
        addSubview(infoLabel)
        infoLabel.snp.makeConstraints { make in
            make.left.equalTo(32.fit)
            make.top.equalTo(bannerView.snp.bottom).offset(-8)
        }
        
        addSubview(sendFamilyButton)
        sendFamilyButton.snp.makeConstraints { make in
            make.left.equalTo(32)
            make.right.equalTo(-32)
            make.top.equalTo(infoLabel.snp.bottom).offset(32)
            make.height.equalTo(48)
        }
        
        addSubview(giftRecordButton)
        giftRecordButton.snp.makeConstraints { make in
            make.right.equalTo(-30)
            make.centerY.equalTo(infoLabel)
            make.height.equalTo(26)
        }
        giftRecordButton.si.imagePosition(at: .right, space: 0)
    }
    
    @objc func sendFamilyButtonClick() {
        let currentIndex = bannerView.currentIndex
        let item = cards[currentIndex]
        if item.availableFamilyQuantity != 0 {
            self.sendFamilyAction?(cards[self.bannerView.currentIndex])
        } else {
            QToast(message: "每张阅读卡最多赠送 3 张亲情卡")
        }
    }
    
    @objc func giftRecordClick() {
        let recordVc = CardGiftRecordVC()
        let model = cards[self.bannerView.currentIndex]
        recordVc.certificateCode = model.certificateCode
        recordVc.reGiftBlock = {[weak self] item in
            guard let self = self else { return }
            self.reGiftFamilyAction?(model,item)
        }
        QLink.link(recordVc)
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func setupData() {
        let currentIndex = bannerView.currentIndex
        let item = cards[currentIndex]
        infoLabel.attributedText = "该卡还能赠送 \(item.availableFamilyQuantity) 张亲情卡".masString(masString: "\(item.availableFamilyQuantity)", color: .x046626, font: .xSemibold(11))
//        sendFamilyButton.isEnabled = item.availableFamilyQuantity != 0
    }
}

extension ChoseCardListModuleView: FSPagerViewDataSource, FSPagerViewDelegate {
    func numberOfItems(in pagerView: FSPagerView) -> Int {
        return cards.count
    }

    func pagerView(_ pagerView: FSPagerView, cellForItemAt index: Int) -> FSPagerViewCell {
        let cell: FamilyCardListCell = pagerView.dequeueReusableCell(withReuseIdentifier: FamilyCardListCell.description(), at: index) as! FamilyCardListCell
        cell.cardListModel = cards[index]
        return cell
    }

    func pagerViewDidScroll(_ pagerView: FSPagerView) {
        setupData()
    }

    func pagerView(_ pagerView: FSPagerView, didSelectItemAt index: Int) {
        pagerView.deselectItem(at: index, animated: false)
    }
}


class FamilyCardListCell: FSPagerViewCell {

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.backgroundColor = UIColor.white
        self.viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        self.totalAmountLabel.cornerRadius = 13.5
        contentView.backgroundColor = UIColor.clear
        contentView.layer.shadowColor = UIColor.adapterColor("#707070",0.2).cgColor
        contentView.layer.shadowRadius = 7
        contentView.layer.shadowOpacity = 1.0
        contentView.layer.shadowOffset = CGSize.init(width: 0, height: 2)
    }

    func viewLayout() {
        contentView.addSubview(containerView)
        self.containerView.snp.makeConstraints { (maker) in
            maker.edges.equalToSuperview()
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
            self.total = self.cardListModel.balance
            self.cardType = self.cardListModel.certificateControlStatusEnum ?? .PAUSE_ACTIVE
            self.containerView.si.loadImagePath(path: self.cardListModel.frontImgAddr, placeholder: R.image.cards_list_preload())
            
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
            let totalAmountStr = String(format: "%.2f", self.total)
            let totalStr = "当前余额: \(totalAmountStr) 元"
            let attText = NSMutableAttributedString.init(string: totalStr)
            if let rang = totalStr.range(of: totalAmountStr) {
                let nsRang = totalStr.si.nsRange(from: rang)
                attText.addAttribute(.foregroundColor, value: UIColor.white, range: nsRang)
                attText.addAttributes([.font: UIFont.sBold(14)], range: nsRang)
                
                let frontStrRang = totalStr.range(of: "当前余额:")
                let behindStrRang = totalStr.range(of: "元")
                let nsfrontRang = totalStr.si.nsRange(from: frontStrRang!)
                let nsbehindRang = totalStr.si.nsRange(from: behindStrRang!)
                attText.addAttribute(.baselineOffset, value: 0.15 * (14 - 12), range: nsfrontRang)
                attText.addAttribute(.baselineOffset, value: 0.15 * (14 - 12), range: nsbehindRang)
            }
            self.totalAmountLabel.attributedText = attText
            let sizeWidth = attText.size().width
            self.totalAmountLabel.snp.remakeConstraints { make in
                make.left.top.equalTo(12)
                make.height.equalTo(27)
                make.width.equalTo(sizeWidth + 12 + 20)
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
