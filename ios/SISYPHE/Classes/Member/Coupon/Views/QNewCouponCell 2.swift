//
//  QNewCouponCell.swift
//  SISYPHE
//
//  Created by sy.best on 2022/8/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import class SiSYPHEBase.BaseCell
import SiSYPHEBase
import UIKit

class QNewCouponCell: BaseCell {
    var moreButtonBlock: ((ProductCouponActivityModel) -> Void)?
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        self.selectionStyle = .none
        self.backgroundColor = .xFAFAFA
        self.clipsToBounds = true
        self.contentView.addSubview(self.bgView)
        self.contentView.addSubview(self.receiveRuleView)
        self.bgView.addSubviews([self.discountbgView,
                                 self.rightContentView,
                                 self.tagView])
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
    }
    
    var isOverdue: Bool = false {
        didSet {
            self.tagView.isHidden = !self.isOverdue
            if self.isOverdue {
                self.discountbgView.alpha = 0.75
                self.receiveRuleView.alpha = 0.75
                self.rightContentView.alpha = 0.75
                self.rightContentView.snp.remakeConstraints { make in
                    make.left.equalTo(self.discountbgView.snp.right).offset(12)
                    make.right.equalTo(self.tagView.snp.left).offset(-12)
                    make.centerY.equalToSuperview()
                }
            } else {
                self.discountbgView.alpha = 1
                self.receiveRuleView.alpha = 1
                self.rightContentView.alpha = 1
                self.rightContentView.snp.remakeConstraints { make in
                    make.left.equalTo(self.discountbgView.snp.right).offset(12)
                    make.right.equalTo(-12)
                    make.centerY.equalToSuperview()
                }
            }
        }
    }
    var couponActivityModel: QCouponModel = QCouponModel() {
        didSet {
            self.bgView.loadImagePath(path: self.couponActivityModel.pictureUrl)
            self.taggingTitleLable.text = self.couponActivityModel.activityName
            self.receiveRuleView.titleDesLable.text = self.couponActivityModel.couponMemo
            self.receiveRuleView.isExpand = self.couponActivityModel.isExpand
            self.taggingDateLable.text = self.couponActivityModel.validityTime
            self.discountLable.font = QCouponsDiscountDisplayRule.discountFontDisplayRule(by: .strong, disCount: self.couponActivityModel.discount)
            self.discountImageView.isHidden = true
            self.discountLable.isHidden = false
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
                                                                    .foregroundColor: UIColor.x046626])
                salesStringattText.addAttribute(.baselineOffset, value: 2, range: NSRange.init(location: 0, length: 1))
                attText.append(salesStringattText)
                self.discountLable.attributedText = attText
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview().offset(-3)
                }
            } else if self.couponActivityModel.conditionActivityType == .FULL_QUANTITY_FREE {
                self.discountImageView.isHidden = true
                self.discountLable.isHidden = false
                self.discountImageView.image = R.image.coupons_free_icon()
            } else if self.couponActivityModel.conditionActivityType == .EXCHANGE {
                self.discountImageView.isHidden = true
                self.discountLable.isHidden = false
                self.discountImageView.image = R.image.coupons_exchange_icon()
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
        view.addSubview(self.discountImageView)
        self.discountLable.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview()
            make.left.equalTo(10)
            make.right.equalTo(-10)
        }
        self.discountImageView.isHidden = true
        self.discountImageView.snp.makeConstraints { make in
            make.center.equalToSuperview()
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
    
    lazy var discountImageView: UIImageView = UIImageView()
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
            make.left.right.equalToSuperview()
        }
        self.taggingDateLable.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(self.taggingTitleLable.snp.bottom).offset(6)
            make.bottom.equalToSuperview()
        }
    }
    
    lazy var taggingDateLable: UILabel = {
        let view = UILabel()
        view.font = .xRegular(11)
        view.textAlignment = .left
        view.textColor = .x7A7A7A
        view.numberOfLines = 1
        view.text = "领用后30天内有效"
        view.lineBreakMode = .byTruncatingTail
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
        return view
    }()
}

