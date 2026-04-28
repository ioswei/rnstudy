//
//  ReceiveVouchersCartViewChildCell.swift
//  SISYPHE
//
//  Created by awl on 2022/9/29.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import enum SiSYPHEBase.VerticalAlignment
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell

import UIKit


enum ReceiveVouchersCartViewEvent {
    case receive, jump
}
class ReceiveVouchersCartViewChildCell: BaseCell {
    var moreButtonBlock: ((MostDiscuontCouponModel, ReceiveVouchersCartViewEvent) -> Void)?
    var checkButtonBlock: ((MostDiscountGoodsModel) -> Void)?
    
    override func viewLayout() {
        self.selectionStyle = .none
        self.backgroundColor = .white
        self.clipsToBounds = true
        self.contentView.addSubview(self.bgImageView)
        
        self.bgImageView.addSubviews([self.bgView, self.receiveRuleView])
        
        self.bgView.addSubviews([self.discountbgView,
                                 self.receiveButton,
                                 self.rightContentView,
                                 self.rightImageView])
        
        self.bgImageView.snp.makeConstraints { make in
            make.bottom.equalToSuperview()
            make.left.equalTo(26)
            make.right.equalTo(-26)
            make.top.equalTo(12)
        }
        
        self.bgView.snp.makeConstraints { make in
            make.top.left.right.equalToSuperview()
            make.height.equalTo(80)
        }
        
        self.receiveRuleView.snp.makeConstraints { maker in
            maker.left.equalTo(13)
            maker.right.equalTo(-13)
            maker.top.equalTo(self.bgView.snp.bottom).offset(-1)
            maker.bottom.equalTo(-8)
        }
        
        self.discountbgView.snp.makeConstraints { make in
            make.left.top.bottom.equalToSuperview()
            make.width.equalTo(80)
        }
        
        self.receiveButton.snp.makeConstraints { maker in
            maker.right.equalTo(-12)
            maker.height.equalTo(26)
            maker.width.equalTo(66)
            maker.centerY.equalToSuperview()
        }
        
        self.rightContentView.snp.makeConstraints { make in
            make.left.equalTo(self.discountbgView.snp.right).offset(12)
            make.right.equalTo(self.receiveButton.snp.left).offset(-2)
            make.centerY.equalToSuperview()
        }
        
        self.rightImageView.snp.makeConstraints { make in
            make.top.right.equalToSuperview()
        }
    }
    
    var couponActivityModel: MostDiscuontCouponModel = MostDiscuontCouponModel() {
        didSet {
            self.partLabel.isHidden = true
            if self.couponActivityModel.isExpand {
                bgImageView.si.setOSSImage("cart_counpon_cellbg_expland")
            } else {
                bgImageView.si.setOSSImage("cart_counpon_cellbg_unexpland")
            }
            
            self.receiveRuleView.isExpand = self.couponActivityModel.isExpand
            self.receiveRuleView.model = self.couponActivityModel
            
            self.taggingDateLable.textColor = self.couponActivityModel.showReceiveColor
            self.taggingTitleLable.textColor = self.couponActivityModel.showDisplayColor
            self.discountLable.textColor = self.couponActivityModel.showDiscountColor
            self.taggingTitleLable.text = self.couponActivityModel.visibleName
            self.rightImageView.isHidden = !self.couponActivityModel.receive
            self.receiveButton.isHidden = self.couponActivityModel.receive
            self.taggingDateLable.text = "有效期：\(self.couponActivityModel.timeText)"
            self.discountLable.font = QCouponsDiscountDisplayRule.discountFontDisplayRule(by: .middle, disCount: self.couponActivityModel.discount)
            
            if self.couponActivityModel.conditionActivityType == .FULL_PRICE_MINUS_CASH ||
                self.couponActivityModel.conditionActivityType == .CASH_VOUCHER {
                let disCountStr = "¥\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .middle, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 1, length: self.couponActivityModel.discount.count))
                attText.addAttribute(.font, value: QCouponsDiscountDisplayRule.moneyFontDisplayRule(by: .middle, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: 1))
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
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .middle, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: self.couponActivityModel.discount.count))
                let spacing = NSTextAttachment()
                spacing.image = UIImage.init()
                spacing.bounds = CGRect(x: 0, y: 0, width: 3, height: 6)
                let spacingattText = NSAttributedString(attachment: spacing)
                attText.append(spacingattText)
                let salesStringattText = NSMutableAttributedString(string: "折",
                                                                attributes: [
                                                                    .font:QCouponsDiscountDisplayRule.textFontDisplayRule(by: .middle, disCount: self.couponActivityModel.discount),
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
//                self.discountLable.snp.updateConstraints { make in
//                    make.centerY.equalToSuperview().offset(-3)
//                }
            } else if self.couponActivityModel.conditionActivityType == .FULL_QUANTITY_FREE {
                // 满免券
                discountLable.text = self.couponActivityModel.discount
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            } else {
                let disCountStr = "¥\(self.couponActivityModel.discount)"
                let attText = NSMutableAttributedString.init(string: disCountStr)
                attText.addAttribute(.kern, value: QCouponsDiscountDisplayRule.textSpaceDisplayRule(by: .middle, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 1, length: self.couponActivityModel.discount.count))
                attText.addAttribute(.font, value: QCouponsDiscountDisplayRule.moneyFontDisplayRule(by: .middle, disCount: self.couponActivityModel.discount), range: NSRange.init(location: 0, length: 1))
                attText.addAttribute(.baselineOffset, value: 6, range: NSRange.init(location: 0, length: 1))
                self.discountLable.attributedText = attText
                self.discountLable.snp.updateConstraints { make in
                    make.centerY.equalToSuperview()
                }
            }
        }
    }
    
    lazy var bgView: UIView = {
        let view = UIView()
        return view
    }()
    
    
    lazy var bgImageView: UIImageView = {
        let view = UIImageView(ossImageName: "cart_counpon_cellbg_unexpland")
        view.isUserInteractionEnabled = true
        view.contentMode = .scaleToFill
        return view
    }()
    
    lazy var rightImageView = UIImageView().then { markImageView in
        markImageView.image = R.image.coupon_receive()
        markImageView.isHidden = true
    }
    
    lazy var  discountbgView: UIView = {
        let view = UIImageView()
        view.backgroundColor = .clear
        view.addSubview(self.discountLable)
        view.addSubview(self.dashLine)
        self.discountLable.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.centerY.equalToSuperview()
            make.left.equalTo(10)
            make.right.equalTo(-10)
        }
        view.addSubview(partLabel)
        partLabel.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(self.discountLable.snp.bottom).offset(-1.5)
        }
        self.dashLine.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.height.equalTo(58)
            make.centerY.equalToSuperview()
        }
        return view
    }()
    
    lazy var receiveRuleView: ReceiveVouchersSubView = {
        let view = ReceiveVouchersSubView()
        view.expandBlock = { [weak self] in
            guard let self = self else { return }
            self.delegate?.actionCell?(cell: self, model: nil)
        }
        view.goBlock = { [weak self] in
            guard let self = self else { return }
            self.moreButtonBlock?(self.couponActivityModel, .jump)
            
        }
        
        view.checkBlock = { [weak self] (row) in
            guard let self = self, let row = row as? Int else { return }
            if self.couponActivityModel.goodsAdaptations.count - 1 >= row {
                self.checkButtonBlock?(self.couponActivityModel.goodsAdaptations[row])
            }
            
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
            make.top.equalTo(self.taggingTitleLable.snp.bottom).offset(2)
            make.bottom.equalToSuperview()
        }
    }
    
    lazy var discountLable: UILabel = {
        let view = UILabel()
        view.font = .xbarlowBoldItalic(38)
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
    
    lazy var dashLine: UIImageView = {
        let dashLine: UIImageView = UIImageView(frame: CGRect(x: 0, y: 0, width: 0.5, height: 58))
        UIGraphicsBeginImageContext(dashLine.frame.size) // 位图上下文绘制区域
        dashLine.image?.draw(in: dashLine.bounds)

        let context: CGContext = UIGraphicsGetCurrentContext()!

        context.setLineCap(CGLineCap.square)

        let lengths: [CGFloat] = [2, 2]

        context.setStrokeColor(UIColor.adapterColor("#979797", 1).cgColor)
        context.setLineWidth(0.5)
        context.setLineDash(phase: 0, lengths: lengths)
        context.move(to: CGPoint(x: 0, y: 0))
        context.addLine(to: CGPoint(x: 1, y: 58))
        context.strokePath()

        dashLine.image = UIGraphicsGetImageFromCurrentImageContext()
        dashLine.alpha = 0.5
        
        return dashLine
    }()
    
    lazy var taggingDesLable: SISLabel = {
        let view = SISLabel()
        view.font = .xRegular(10)
        view.textAlignment = .left
        view.textColor = .x7A7A7A
        view.numberOfLines = 3
        view.verticalAlignment = .VerticalAlignmentMiddle
        view.text = "1.仅限部分商品可用仅限部分商品可用；\n2.分商品可用仅限部分，仅限部分商品可用； \n3.仅限部分商品可用品可用，仅限部分商品可用"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    lazy var taggingDateLable: UILabel = {
        let view = UILabel()
        view.font = .xRegular(10)
        view.textAlignment = .left
        view.textColor = .x7A7A7A
        view.numberOfLines = 2
        view.text = "领用后30天内有效"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    lazy var taggingTitleLable: UILabel = {
        let view = UILabel()
        view.font = .xMedium(14)
        view.textAlignment = .left
        view.textColor = .x046626
        view.numberOfLines = 2
        view.text = "满200元可用"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    private lazy var receiveButton = UIButton().then { (button) in
        button.isHidden = true
        button.addTarget(self, action: #selector(click(button:)), for: .touchUpInside)
        button.backgroundColor = .x046626
        button.titleLabel?.font = .xRegular(11)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("点击领取", for: .normal)
        button.cornerRadius = 13
        button.layer.borderColor = UIColor.x046626.cgColor
        button.layer.borderWidth = 0.5
        button.contentHorizontalAlignment = .center
        button.isHidden = true
    }
    
    @objc func click(button: UIButton) {
        self.moreButtonBlock?(self.couponActivityModel, .receive)
    }

}

//头部
class LifeDetailActivityReceiveCartHeaderView: UIView {
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    var section: Int = 0 {
        didSet {
            if self.section == 0 {
                self.taggingDesLable.text = "可领取优惠券"
                self.taggingDesLable.snp.remakeConstraints { maker in
                    maker.left.equalTo(28)
                    maker.bottom.equalToSuperview()
                }
            } else {
                self.taggingDesLable.text = "已领取优惠券"
                self.taggingDesLable.snp.remakeConstraints { maker in
                    maker.bottom.equalToSuperview()
                    maker.left.equalTo(28)
                }
            }
        }
    }
    var onlyReceive: Bool = false {
        didSet {
            if self.onlyReceive {
                self.taggingDesLable.snp.remakeConstraints { maker in
                    maker.left.equalTo(28)
                    maker.bottom.equalToSuperview()
                }
            }
        }
    }
    
    func viewLayout() {
        self.clipsToBounds = true
        self.addSubviews([self.taggingDesLable])
        self.taggingDesLable.snp.makeConstraints { maker in
            maker.left.equalTo(16)
            maker.bottom.equalToSuperview()
        }
    }
    
    let taggingDesLable = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.text = "满300元减30元"
        label.numberOfLines = 1
    }
}
