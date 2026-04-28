//
//  ConfirmOrderAmountCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import UIKit

class ConfirmOrderAmountCell: UITableViewCell {
    
    // MARK: property
    
    private var rowModel:ConfirmOrderPriceModel = ConfirmOrderPriceModel(type: ConfirmOrderPriceType.totalAmount) {
        didSet {
            self.titleLabel.font = rowModel.type.titleFont
            self.titleLabel.textColor = rowModel.type.titleColor
            self.titleLabel.text = rowModel.type.rawValue
            self.icon.isHidden = !rowModel.type.isShowIcon
            self.arrow.isHidden = !rowModel.type.isShowArrow
            self.receiveButton.isHidden = !rowModel.type.isShowReceiveButton
            self.couponsLabel.isHidden = !rowModel.type.isShowCouponsLabel
            //            self.couponsPriceLabel.isHidden = !rowModel.type.isShowCouponsPriceLabel
            self.typeImageView.isHidden = !rowModel.type.isShowTypeImageView
            self.typeImageView.image = rowModel.type.typeImageView
            self.integralLabel.isHidden = !rowModel.isShowIntegral
            self.integralImageView.isHidden = !rowModel.isShowIntegral
            self.gradualView.isHidden = !rowModel.type.isShowGradualView
            if rowModel.type.isShowIcon && rowModel.type.isShowReceiveButton {
                self.receiveButton.snp.remakeConstraints { make in
                    make.left.equalTo(self.icon.snp.right).offset(7)
                    make.centerY.equalTo(self.titleLabel.snp.centerY)
                }
            } else if !(rowModel.type.isShowIcon) && rowModel.type.isShowReceiveButton {
                self.receiveButton.snp.remakeConstraints { make in
                    make.left.equalTo(self.titleLabel.snp.right).offset(7)
                    make.centerY.equalTo(self.titleLabel.snp.centerY)
                }
            }
            if rowModel.isShowIntegral {//积分
                self.titleLabel.snp.remakeConstraints { make in
                    if rowModel.type.isShowTypeImageView {
                        make.left.equalTo(typeImageView.snp.right).offset(4)
                    } else {
                        make.left.equalTo(typeImageView.snp.right).offset(0)
                    }
                    make.top.equalTo(6)
                }
                self.integralImageView.snp.remakeConstraints { make in
                    make.centerY.equalTo(integralLabel)
                    make.right.equalTo(self.amountLabel.snp.right)
                }
                self.integralLabel.snp.remakeConstraints { make in
                    make.top.equalTo(titleLabel.snp.bottom).offset(5)
                    make.right.equalTo(integralImageView.snp.left).offset(-2)
                    make.bottom.equalTo(-12)
                }
            } else {
                self.titleLabel.snp.remakeConstraints { make in
                    if rowModel.type.isShowTypeImageView {
                        make.left.equalTo(typeImageView.snp.right).offset(4)
                    } else {
                        make.left.equalTo(typeImageView.snp.right).offset(0)
                    }
                    make.top.equalTo(6)
                    make.bottom.equalTo(rowModel.type == .tradeAmount ? -12 : -6)
                }
                self.integralLabel.snp.removeConstraints()
                self.integralImageView.snp.removeConstraints()
            }
        }
    }
    
    private var model = ConfirmOrderCalculateResult() {
        didSet {
            switch rowModel.type {
            case .totalAmount://商品原价"
                self.updateAmountLabel(price: "¥ " + (model.totalAmount.double() ?? 0).priceString,
                                       length: 2,
                                       foregroundColor: UIColor.x7A7A7A,
                                       leftTextFont: UIFont.sBold(11),
                                       rightTextFont: UIFont.sBold(16))
                let titleAttributedAmount = NSMutableAttributedString(string: "")
                let att1 = NSAttributedString(string: rowModel.type.rawValue,
                                              attributes: [.foregroundColor: UIColor.black,
                                                           .font: UIFont.xRegular(14)])
                titleAttributedAmount.append(att1)
                if model.totalCount > 0 {
                    let att2 = NSAttributedString(string: " 共\(model.totalCount)件",
                                                  attributes: [.foregroundColor: UIColor.x999999,
                                                               .font: UIFont.xRegular(12)])
                    titleAttributedAmount.append(att2)
                }
                self.titleLabel.attributedText = titleAttributedAmount
            case .tradeFreightAmount://运费
                self.updateAmountLabel(price: "¥ " + (model.freightAmount.double() ?? 0).priceString,
                                       length: 2,
                                       foregroundColor: UIColor.x7A7A7A,
                                       leftTextFont: UIFont.sBold(11),
                                       rightTextFont: UIFont.sBold(16))
            case .productDiscountAmount:
                //优惠金额
                self.updateAmountLabel(price: "- ¥ " + (model.activityTotalDiscountAmount.double() ?? 0).priceString,
                                       length: 4,
                                       foregroundColor: UIColor.adapterColor("#C50000"),
                                       leftTextFont: UIFont.sBold(11),
                                       rightTextFont: UIFont.sBold(16))
            case .couponUse:
                //优惠券
                let isReceive = model.couponUse
                self.couponsLabel.isHidden = isReceive
                //                self.couponsPriceLabel.isHidden = !isReceive
                if !isReceive {
                    self.receiveButton.setTitle("选择优惠券", for: .normal)
                    self.receiveButton.setTitleColor(UIColor.xC50000, for: .normal)
                    self.receiveButton.layer.borderColor = UIColor.xC50000.cgColor
                } else {
                    if model.bastCoupon {
                        self.receiveButton.setTitle("已使用最佳优惠", for: .normal)
                        self.receiveButton.setTitleColor(UIColor.xC50000, for: .normal)
                        self.receiveButton.layer.borderColor = UIColor.xC50000.cgColor
                    } else {
                        self.receiveButton.setTitle("已使用优惠", for: .normal)
                        self.receiveButton.setTitleColor(UIColor.x046626, for: .normal)
                        self.receiveButton.layer.borderColor = UIColor.x046626.cgColor
                    }
                }
                if model.couponUse {
                    self.updateAmountLabel(price: "- ¥ " + String(format: "%.2f", NSDecimalNumber(string: model.couponDiscountAmount).floatValue), length: 4, foregroundColor: UIColor.adapterColor("#C50000"), leftTextFont: UIFont.sBold(11), rightTextFont: UIFont.sBold(16))
                } else {
                    self.amountLabel.text = ""
                    self.couponsLabel.text = "\(model.couponDetail.count)张可用"
                }
            case .tradeAmount:
                // 应付金额 合计：
                self.updateAmountLabel(price: "¥ " + (model.tradeAmount.double() ?? 0).priceString, length: 2, foregroundColor: UIColor.black, leftTextFont: UIFont.sBold(12), rightTextFont: UIFont.sBold(16))
                self.integralLabel.text = String(format: "可获得积分 %.2f", model.integral)
            case .group:
                //组合
                self.updateAmountLabel(price: "- ¥ " + (model.comboTotalDiscountAmount.double() ?? 0).priceString, length: 4, foregroundColor: UIColor.adapterColor("#C50000"), leftTextFont: UIFont.sBold(11), rightTextFont: UIFont.sBold(16))
            case .discountDetails:
                break
            case .tradeFreightDiscountAmount://包邮活动
                self.titleLabel.text = "包邮活动"
                self.updateAmountLabel(price: "- ¥ " + (model.freightDiscountAmount.double() ?? 0).priceString, length: 4, foregroundColor: UIColor.adapterColor("#C50000"), leftTextFont: .sBold(11), rightTextFont: .sBold(16))
            }
            
        }
    }
    
    // MARK: lazy
    
    private lazy var container = UIView().then { view in
        view.addSubviews([self.typeImageView, self.titleLabel, self.icon, self.amountLabel, self.desLabel,
                          self.arrow, self.receiveButton, self.couponsLabel, self.couponsPriceLabel, self.integralLabel, self.integralImageView, self.gradualView])
        
        self.typeImageView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalTo(titleLabel.snp.centerY)
        }
        
        self.gradualView.snp.makeConstraints { maker in
            maker.centerY.equalTo(typeImageView.snp.centerY)
            maker.height.equalTo(typeImageView.snp.height)
            maker.left.equalTo(typeImageView.snp.centerX)
            maker.right.equalTo(titleLabel.snp.right)
        }
        
        self.titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(typeImageView.snp.right).offset(4)
            maker.top.equalTo(6)
            maker.bottom.equalTo(-6)
        }
        self.desLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(8)
            make.centerY.equalTo(titleLabel)
        }
        self.icon.snp.makeConstraints { maker in
            maker.left.equalTo(self.titleLabel.snp.right).offset(4)
            maker.centerY.equalTo(self.titleLabel)
        }
        self.arrow.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalTo(self.titleLabel.snp.centerY)
            maker.width.height.equalTo(15)
        }
        self.amountLabel.snp.makeConstraints { maker in
            maker.right.equalTo(self.arrow.snp.left).offset(-4)
            maker.centerY.equalTo(self.titleLabel)
        }
        self.receiveButton.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right).offset(7)
            make.centerY.equalTo(self.titleLabel.snp.centerY)
        }
        
        self.couponsLabel.snp.makeConstraints { make in
            make.right.equalTo(self.arrow.snp.left).offset(-4)
            make.width.equalTo(150)
            make.centerY.equalTo(self.titleLabel.snp.centerY)
        }
        
        self.couponsPriceLabel.snp.makeConstraints { make in
            make.right.equalTo(self.arrow.snp.left).offset(-4)
            make.width.equalTo(150)
            make.centerY.equalTo(self.titleLabel.snp.centerY)
        }
        
    }
    
    private lazy var titleLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(13)
    }
    
    private lazy var desLabel = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(10)
        label.text = "确认收货7天后到账"
        label.isHidden = true
    }
    
    private lazy var icon = UIImageView(image: R.image.ic_order_integral()).then { imageView in
        imageView.isHidden = true
    }
    
    private lazy var amountLabel = UILabel().then { label in
        label.textAlignment = .right
        label.textColor = .x7A7A7A
    }
    
    private lazy var receiveButton = UIButton().then { button in
        button.isHidden = true
        button.titleLabel?.font = .xRegular(9)
        button.setTitle("选择优惠券", for: .normal)
        button.setTitleColor(UIColor.xC50000, for: .normal)
        button.cornerRadius = 2
        button.layer.borderWidth = 0.5
        button.contentEdgeInsets = UIEdgeInsets.init(top: 0, left: 4, bottom: 0, right: 4)
        button.layer.borderColor = UIColor.xC50000.cgColor
    }
    
    private lazy var couponsPriceLabel = UILabel().then { label in
        label.textAlignment = .right
        label.font = .sBold(10)
        label.textColor = .xC50000
        label.isHidden = true
    }
    
    private lazy var couponsLabel = UILabel().then { label in
        label.textAlignment = .right
        label.font = .xRegular(14)
        label.textColor = .x333333
        label.isHidden = true
    }
    
    private lazy var arrow = UIImageView(image: R.image.ic_more_gray()).then { view in
        view.isHidden = true
    }
    
    private lazy var typeImageView = UIImageView(image: R.image.confirm_order_coupon_use()).then { view in
        view.isHidden = true
    }
    
    private lazy var integralLabel = UILabel().then { label in
        label.text = "可获得积分"
        label.textAlignment = .right
        label.font = .xRegular(11)
        label.textColor = .adapterColor("#D7A462")
        label.isHidden = true
    }
    
    private lazy var integralImageView = UIImageView().then { imageView in
        imageView.image = R.image.confirm_order_integral()
        imageView.isHidden = true
    }
    
    private lazy var gradualView = UIView().then { view in
        view.frame = CGRect(x: 24, y: 919, width: 67, height: 16)
        view.alpha = 0.4
        // fillCode
        let bglayer = CAGradientLayer()
        bglayer.colors = [UIColor(red: 0.84, green: 0.64, blue: 0.38, alpha: 1.00).cgColor, UIColor(red: 1, green: 0.89, blue: 0.69, alpha: 0.00).cgColor]
        bglayer.locations = [0, 1]
        bglayer.frame = view.bounds
        view.layer.addSublayer(bglayer)
        bglayer.startPoint = CGPoint(x: -0.34, y: 0.50)
        bglayer.endPoint = CGPoint(x: 0.73, y: 0.50)
        view.isHidden = true
    }
    
    // MARK: init
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.clipsToBounds = true
        self.contentView.addSubviews([self.container])
        self.container.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    // MARK: method
    
    func showDataWith(data: ConfirmOrderCalculateResult, rowTypeModel: ConfirmOrderPriceModel) {
        self.rowModel = rowTypeModel
        self.model =  data
    }
    
    private func updateAmountLabel(price: String, length: Int, foregroundColor: UIColor, leftTextFont: UIFont, rightTextFont: UIFont) {
        let amount = price
        let attributedAmount = NSMutableAttributedString(string: amount, attributes: [.foregroundColor: foregroundColor])
        attributedAmount.addAttributes([.font: leftTextFont],
                                       range: NSRange(location: 0, length: length))
        attributedAmount.addAttributes([.font: rightTextFont],
                                       range: NSRange(location: length, length: amount.count - length))
        self.amountLabel.attributedText = attributedAmount
    }
}
