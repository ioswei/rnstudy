//
//  QNewCouponCell.swift
//  SISYPHE
//
//  Created by sy.best on 2022/8/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import UIKit


class QNewCouponCell: BaseCell {
    
    /// 去使用
    var useBlock:((QCouponModel) -> Void)?
    
    override func viewLayout() {
        self.selectionStyle = .none
        self.backgroundColor = .xFAFAFA
        self.clipsToBounds = true
        self.contentView.addSubview(self.bgView)
        self.contentView.addSubview(self.receiveRuleView)
        self.bgView.addSubviews([self.discountbgView,
                                 self.rightContentView,
                                 self.tagView,
                                 self.useButton])
        
        self.bgView.snp.makeConstraints { make in
            make.top.equalTo(0)
            make.left.equalTo(16)
            make.height.equalTo(84.fit)
            make.right.equalTo(-16)
        }
        
        self.receiveRuleView.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.bgView)
            maker.top.equalTo(self.bgView.snp.bottom).offset(-1)
            maker.bottom.equalTo(-12)
        }
        
        self.tagView.snp.makeConstraints { (make) in
            make.centerY.equalToSuperview()
            make.right.equalTo(-24)
            make.height.width.equalTo(50.fit)
        }
        
        self.discountbgView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(82.fit)
        }
        
        self.rightContentView.snp.makeConstraints { make in
            make.left.equalTo(self.discountbgView.snp.right).offset(12)
            make.right.equalTo(-12)
            make.centerY.equalToSuperview()
        }
        
        self.useButton.snp.makeConstraints { make in
            make.size.equalTo(CGSize(width: 66, height: 26))
            make.right.equalTo(-12)
            make.centerY.equalTo(self.discountbgView.snp.centerY)
        }
    }
    
    var isOnline: Bool = false
    
    var isOverdue: Bool = false {
        didSet {
            self.tagView.isHidden = !self.isOverdue
            if self.isOverdue {
                self.discountbgView.alpha = 0.75
                self.receiveRuleView.alpha = 0.75
                self.rightContentView.alpha = 0.75
                self.rightContentView.snp.remakeConstraints { make in
                    make.left.equalTo(self.discountbgView.snp.right).offset(12)
                    make.right.equalTo(self.tagView.snp.left).offset(-6)
                    make.centerY.equalToSuperview()
                }
            } else {
                self.discountbgView.alpha = 1
                self.receiveRuleView.alpha = 1
                self.rightContentView.alpha = 1
            }
        }
    }
    var couponActivityModel: QCouponModel = QCouponModel() {
        didSet {
            self.partLabel.isHidden = true
            self.taggingDateLable.textColor = self.couponActivityModel.showReceiveColor
            self.taggingTitleLable.textColor = self.couponActivityModel.showDisplayColor
            self.discountLable.textColor = self.couponActivityModel.showDiscountColor
            self.discountAlternativeLable.textColor = self.couponActivityModel.showDiscountColor
            self.bgView.si.loadImagePath(path: self.couponActivityModel.pictureUrl, placeholder: R.image.coupon_pic_big(), true)
            self.taggingTitleLable.text = self.couponActivityModel.visibleName
            self.receiveRuleView.titleDesLable.text = self.couponActivityModel.couponMemo
            self.receiveRuleView.isExpand = self.couponActivityModel.isExpand
            self.taggingDateLable.text = self.couponActivityModel.validityTime
            self.discountLable.font = QCouponsDiscountDisplayRule.discountFontDisplayRule(by: .strong, disCount: self.couponActivityModel.discount)
            self.discountAlternativeLable.isHidden = true
            self.discountLable.isHidden = false
            self.useButton.isHidden = !self.couponActivityModel.hasShowUse
            
            if self.couponActivityModel.hasShowUse {
                self.rightContentView.snp.remakeConstraints { make in
                    make.left.equalTo(self.discountbgView.snp.right).offset(12)
                    make.right.equalTo(self.useButton.snp.left).offset(-7)
                    make.centerY.equalToSuperview()
                }
            } else {
                self.rightContentView.snp.remakeConstraints { make in
                    make.left.equalTo(self.discountbgView.snp.right).offset(12)
                    make.right.equalTo(self.tagView.snp.left).offset(-6)
                    make.centerY.equalToSuperview()
                }
            }
            
            if self.couponActivityModel.conditionActivityType == .FULL_PRICE_MINUS_CASH ||
                self.couponActivityModel.conditionActivityType == .CASH_VOUCHER {
                let disCountStr = "¥\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .strong, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 1, length: self.couponActivityModel.discount.count))
                attText.addAttribute(.font, value: QCouponsDiscountDisplayRule.moneyFontDisplayRule(by: .strong, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: 1))
                attText.addAttribute(.baselineOffset, value: 6, range: NSRange.init(location: 0, length: 1))
                self.discountLable.attributedText = attText
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            } else if self.couponActivityModel.conditionActivityType == .NORMAL_DISCOUNT ||
                        self.couponActivityModel.conditionActivityType == .FULL_QUANTITY_DISCOUNT ||
                        self.couponActivityModel.conditionActivityType == .FIXED_QUANTITY_DISCOUNT {
                let disCountStr = "\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .strong, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: self.couponActivityModel.discount.count))
                let spacing = NSTextAttachment()
                spacing.image = UIImage.init()
                spacing.bounds = CGRect(x: 0, y: 0, width: 3, height: 6)
                let spacingattText = NSAttributedString(attachment: spacing)
                attText.append(spacingattText)
                let salesStringattText = NSMutableAttributedString(string: "折",
                                                                   attributes: [
                                                                    .font:QCouponsDiscountDisplayRule.textFontDisplayRule(by: .strong, disCount: self.couponActivityModel.discount),
                                                                    .foregroundColor: self.couponActivityModel.showDiscountColor])
                salesStringattText.addAttribute(.baselineOffset, value: 2, range: NSRange.init(location: 0, length: 1))
                attText.append(salesStringattText)
                self.discountLable.attributedText = attText
                /// 是否是部分折扣
                var isPart = false
                if let ruleConditionModel = self.couponActivityModel.activityRuleConditionDTO, let ruleResultModel = self.couponActivityModel.activityRuleResultItemDTO,self.couponActivityModel.conditionActivityType == .FULL_QUANTITY_DISCOUNT {
                    if ruleResultModel.type == "PRODUCT_PRICE_ASC" || ruleResultModel.type == "PRODUCT_PRICE_DESC" {
                        if ruleResultModel.amountLimit < ruleConditionModel.compareValue {
                            isPart = true
                        }
                    }
                }
                
                if isPart {
                    self.partLabel.textColor = self.couponActivityModel.showDiscountColor
                    self.partLabel.isHidden = false
                    self.discountLable.snp.updateConstraints { make in
                        make.centerY.equalToSuperview().offset(-6)
                    }
                } else {
                    self.discountLable.snp.updateConstraints { make in
                        make.centerY.equalToSuperview().offset(-3)
                    }
                }
            } else if self.couponActivityModel.conditionActivityType == .FULL_QUANTITY_FREE {
                // 满免券
                self.discountAlternativeLable.isHidden = false
                self.discountLable.isHidden = true
                self.discountAlternativeLable.text = self.couponActivityModel.discount
            } else if self.couponActivityModel.conditionActivityType == .EXCHANGE {
                self.discountAlternativeLable.isHidden = false
                self.discountLable.isHidden = true
                self.discountAlternativeLable.text = "兑换券"
            } else {
                let disCountStr = "¥\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .strong, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 1, length: self.couponActivityModel.discount.count))
                attText.addAttribute(.font, value: QCouponsDiscountDisplayRule.moneyFontDisplayRule(by: .strong, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: 1))
                attText.addAttribute(.baselineOffset, value: 6, range: NSRange.init(location: 0, length: 1))
                self.discountLable.attributedText = attText
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            }
        }
    }
    
    @objc func useAction(_ sender: UIButton) {
        self.useBlock?(self.couponActivityModel)
    }
    
    lazy var tagView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.isHidden = true
        return view
    }()
    
    lazy var bgView: UIImageView = {
        let view = UIImageView()
        view.isUserInteractionEnabled = true
        view.image = R.image.goodsDetail_vouchers()
        return view
    }()
    
    lazy var  discountbgView: UIView = {
        let view = UIImageView()
        view.backgroundColor = .clear
        view.addSubview(self.discountLable)
        view.addSubview(self.discountAlternativeLable)
        self.discountLable.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview().offset(0)
            make.left.equalTo(10)
            make.right.equalTo(-10)
        }
        view.addSubview(partLabel)
        partLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.discountLable.snp.bottom).offset(-1.5)
        }
        self.discountAlternativeLable.isHidden = true
        self.discountAlternativeLable.snp.makeConstraints { make in
            make.centerY.equalToSuperview()
            make.left.equalTo(10)
            make.right.equalTo(-10)
        }
        return view
    }()
    
    lazy var discountLable: UILabel = {
        let view = UILabel()
        view.font = .xbarlowBoldItalic(34)
        view.textAlignment = .center
        view.textColor = .x046626
        view.lineBreakMode = .byTruncatingTail
        view.minimumScaleFactor = 0.6
        view.adjustsFontSizeToFitWidth = true
        return view
    }()
    
    lazy var partLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(11), title: "（部分）", fontColor: .x046626)
    }
    
    lazy var discountAlternativeLable: UILabel = {
        let view = UILabel()
        view.font = .xJiangXieTi(16)
        view.textAlignment = .center
        view.textColor = .x046626
        view.lineBreakMode = .byTruncatingTail
        view.minimumScaleFactor = 0.6
        view.adjustsFontSizeToFitWidth = true
        return view
    }()
    
    lazy var receiveRuleView: ActivityReceiveRuleView = {
        let view = ActivityReceiveRuleView()
        view.expandBlock = { [weak self] in
            guard let self = self else { return }
            self.delegate?.actionCell?(cell: self, model: nil)
        }
        return view
    }()
    
    lazy var rightContentView = UIView().then { view in
        view.addSubview(taggingTitleLable)
        view.addSubview(taggingDateLable)
        self.taggingTitleLable.snp.makeConstraints { make in
            make.top.equalToSuperview()
            make.left.equalToSuperview()
            make.right.equalTo(0)
        }
        self.taggingDateLable.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo(self.taggingTitleLable.snp.bottom).offset(2)
            make.bottom.equalToSuperview()
            make.right.equalTo(0)
        }
    }
    
//    private lazy var detailButton = UIButton().then { (button) in
//        button.setImage(R.image.ic_detail_arrow_yellow()?.si.imageWithTintColor(color: .x046626), for: .normal)
//        button.addTarget(self, action: #selector(click(button:)), for: .touchUpInside)
//        button.backgroundColor = UIColor.clear
//        button.titleLabel?.font = .xRegular(11)
//        button.setTitleColor(.x046626, for: .normal)
//        button.setTitle("适用商品", for: .normal)
//        button.cornerRadius = 13
//        button.contentHorizontalAlignment = .center
//        button.isHidden = true
//    }
    
    lazy var taggingDateLable: UILabel = {
        let view = UILabel()
        view.font = .xRegular(11)
        view.textAlignment = .left
        view.textColor = .x7A7A7A
        view.numberOfLines = 2
        view.text = "领用后30天内有效"
        view.lineBreakMode = .byTruncatingTail
        view.adjustsFontSizeToFitWidth = true
        return view
    }()
    
    lazy var taggingTitleLable: UILabel = {
        let view = UILabel()
        view.font = .xMedium(15)
        view.textAlignment = .left
        view.textColor = .x046626
        view.numberOfLines = 2
        view.text = "满200元可用"
        view.lineBreakMode = .byTruncatingTail
        view.adjustsFontSizeToFitWidth = true
        return view
    }()
    
    lazy var useButton: UIButton = {
        let button = UIButton()
        button.titleLabel?.font = .xRegular(11)
        button.setTitle("去使用", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.cornerRadius = 13
        button.si.backgroundColor(.x046626, for: .normal)
        button.si.backgroundColor(.x046626, for: .disabled)
        button.isHidden = true
        button.addTarget(self, action: #selector(useAction(_:)), for: .touchUpInside)
        return button
    }()
}

