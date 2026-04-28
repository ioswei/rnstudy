//
//  MyOrderSubDetailCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import UIKit
import let SiSYPHEBase.kMargin

/// 订单详情的字行支付信息等
class MyOrderSubDetailCell: UITableViewCell {

    let kTopBottomMagin: CGFloat = 12
    var subItemModel = SubMyOrderDetailCellItem()
    var model: MyOrderModel = MyOrderModel() {

        didSet {
            let type = subItemModel.subIdentifyType
            self.titleLabel.text = fetchDisplayName(type: type)
            self.topMargin = 0
            self.infoLabel.font = .xRegular(14)
            self.infoLabel.textColor = .x7A7A7A

            switch type {
            case .orderNo, .orderTime, .payTime:
                    self.separatorLine.isHidden = true
                    self.infoLabel.isHidden = false
                    self.infoLabel.textColor = .x7A7A7A
                    if type == .orderNo {
                        self.titleLabel.text = "订单编号"
                        self.infoLabel.text = model.orderMainInfoDTO.orderCode
                        self.topMargin = kTopBottomMagin
                    } else if type == .orderTime {
                        self.titleLabel.text = "下单时间"
                        self.infoLabel.text = model.orderMainInfoDTO.createTime
                        if let payTime = model.orderMainInfoDTO.payTime {
                            self.bottomMargin = payTime.isEmpty ? kTopBottomMagin :0
                        } else {
                            self.bottomMargin = kTopBottomMagin
                        }
                    } else {
                        self.titleLabel.text = "支付时间"
                        self.infoLabel.text = model.orderMainInfoDTO.payTime
                        self.bottomMargin = kTopBottomMagin
                    }

            case .payType, .goodsPrice, .express, .discountPrice, .needPay, .couponsiscountPrice, .expressDiscountPrice:
                    self.separatorLine.isHidden = true
                    self.infoLabel.isHidden = false
                    self.iconButton.isHidden = true
                    self.desLabel.isHidden = true
                    var totalCouponsDiscountAmount = 0.0
                    model.orderCouponInfoDTO.forEach({
                        totalCouponsDiscountAmount += $0.discountAmount
                    })
                    if type == .payType {
                        self.infoLabel.text = model.orderMainInfoDTO.payMethodName
                        self.topMargin = kTopBottomMagin
                    } else if type == .goodsPrice {
                        self.infoLabel.font = .sMedium14
                        let goodPriceStr = "¥ \(model.orderMainInfoDTO.totalAmount.priceString)"
                        self.addAttributed(location: 0, text: goodPriceStr)

                        if model.orderMainInfoDTO.payMethodName == nil {
                            self.topMargin = kTopBottomMagin
                            return
                        }

                    } else if type == .express {
                        self.infoLabel.font = .sMedium14
                        let expressStr = "¥ \(model.orderMainInfoDTO.freightAmount.priceString)"
                        self.addAttributed(location: 0, text: expressStr)
                        if subItemModel.isLast == true {
                            self.bottomMargin = 8
                        } else {
                            self.bottomMargin = 0
                        }
                    }else if type == .expressDiscountPrice {
                        self.infoLabel.font = .sMedium14
                        //运费优惠金额
                        var totalDiscountAmount = 0.0
                        model.orderFreightInfoDTO.forEach({
                            totalDiscountAmount += $0.discountAmount
                        })
                        
                        let trade = "-¥ \(totalDiscountAmount.priceString)"
                        self.addAttributed(location: 1, text: trade)
                        self.iconButton.isHidden = false
                        if totalCouponsDiscountAmount > 0.0 {
                            self.bottomMargin = 0
                        } else {
                            self.bottomMargin = kTopBottomMagin
                        }
                    }  else if type == .discountPrice {
                        self.infoLabel.font = .sMedium14
                        //优惠金额
                        var totalDiscountAmount = 0.0
                        model.orderDiscountInfoDTO.forEach({
                            totalDiscountAmount += $0.discountAmount
                        })
                        model.comboDiscountInfos.forEach({
                            totalDiscountAmount += $0.totalDiscountAmount
                        })
                        totalDiscountAmount += model.orderMainInfoDTO.freightPeculiarDiscount
                        totalDiscountAmount += model.orderMainInfoDTO.productPeculiarDiscount
                        let trade = "-¥ \(totalDiscountAmount.priceString)"
                        self.addAttributed(location: 1, text: trade)
                        self.iconButton.isHidden = false
                        self.bottomMargin = 0
                    } else if type == .couponsiscountPrice {
                        self.infoLabel.font = .sMedium14
                        //券活动优惠金额
                        let trade = "-¥ \(totalCouponsDiscountAmount.priceString)"
                        self.addAttributed(location: 1, text: trade)
                        self.bottomMargin = kTopBottomMagin
                    } else if type == .needPay {
                        self.infoLabel.font = .sBold16
                        self.separatorLine.isHidden = false
                        let needPayStr = "¥ \(model.orderMainInfoDTO.tradeAmount.priceString)"
                        self.addAttributed(location: 0, text: needPayStr, font: .sBold14)
                        self.titleLabel.snp.updateConstraints { (maker) in
                            maker.bottom.equalTo(-10)
                            maker.top.equalTo(10)
                        }
                    }

                case .tradeAccount, .subScore:
                    self.infoLabel.isHidden = false
                    self.iconButton.isHidden = true
                    self.desLabel.isHidden = true
                    self.subInfoLabel.isHidden = true
                    self.separatorLine.isHidden = true
                    if type == .tradeAccount {
                        //取消状态显示已退款标识,取消状态显示取决于是否有付款

                        self.infoLabel.font = .sBold16
                        self.infoLabel.textColor = .xC50000

                        if model.orderMainInfoDTO.orderStatus == .cancel {
                            self.subInfoLabel.isHidden = false
                            self.subInfoLabel.text = "已退款"
                        }
                        self.separatorLine.isHidden = false
                        let tradeStr = "¥ \(String(format: "%.2f", model.orderMainInfoDTO.tradeAmount))"
                        self.addAttributed(location: 0, text: tradeStr, font: .sBold14)
                        self.topMargin = 8

                    } else if type == .subScore {
                        // 实际积分 有值展示 实际积分 无值 展示预计积分
                        self.desLabel.isHidden = false
                        if let actualIntegral = model.orderMainInfoDTO.actualIntegral {
                            let integral = String(format: "+%.02f", actualIntegral.double() ?? 0)
                            self.infoLabel.text = integral
                        } else {
                            let integral = String(format: "+%.02f", model.orderMainInfoDTO.predictIntegral?.double() ?? 0)
                            self.infoLabel.text = integral
                        }
                        self.bottomMargin = kTopBottomMagin
                    }
            default:
                break
            }

        }

    }

    func fetchDisplayName(type: SubDetailCellIdentify) -> String {
        switch type {
        case .orderNo:
            return "订单编号："
        case .orderTime:
            return "下单时间："
        case .payType:
            return "支付方式"
        case .goodsPrice:
            return "商品原价"
        case .express:
            return "运费原价"
        case .discountPrice:
            return "商品优惠"
        case .needPay:
            return "需支付"
        case .tradeAccount:
            return "实际支付"
        case .subScore:
            return "积分"
        case .couponsiscountPrice:
            return "优惠券"
        case .expressDiscountPrice:
            return "运费优惠"
        case .payTime:
            return "支付时间"
        default:
            return ""
        }
    }

    var topMargin: CGFloat = 0 {
        willSet {
            self.titleLabel.snp.updateConstraints { (maker) in
                maker.top.equalTo(newValue)
                maker.bottom.equalTo(0)
            }
        }
    }

    var bottomMargin: CGFloat = 0 {
        willSet {
            self.titleLabel.snp.updateConstraints { (maker) in
                maker.bottom.equalTo(-newValue)
                maker.top.equalTo(0)
            }
        }
    }


    lazy var separatorLine = UIView().then { (view) in
        view.backgroundColor = .xF0F0F0
        view.isHidden = true
    }

    lazy var titleLabel = UILabel().then { (label) in
        label.textColor = .black
        label.font = .xRegular(14)
    }

    lazy var infoLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
    }

    lazy var subInfoLabel = UILabel().then { (label) in
        label.textColor = .black
        label.font = .xRegular(12)
        label.isHidden = true
    }

    let desLabel = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(10)
        label.text = "确认收货7天后到账"
        label.isHidden = true
    }

    lazy var iconButton = QButton().then { (button) in
        button.setImage(R.image.ic_order_integral(), for: .normal)
        button.isUserInteractionEnabled = false
        button.isHidden = true
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }

    func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(titleLabel)
        contentView.addSubview(separatorLine)
        self.separatorLine.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalToSuperview()
            maker.height.equalTo(0.5)
        }

        titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(kMargin)
            maker.top.equalTo(0)
            maker.bottom.equalTo(0)
            maker.height.equalTo(32).priority(.high)
        }

        contentView.addSubview(infoLabel)
        infoLabel.snp.makeConstraints { (maker) in
            maker.right.equalToSuperview().offset(-kMargin)
            maker.centerY.equalTo(titleLabel)
        }

        contentView.addSubview(subInfoLabel)
        subInfoLabel.snp.makeConstraints { (maker) in
            maker.right.equalTo(infoLabel.snp.left).offset(-8)
            maker.centerY.equalTo(titleLabel)
        }
        contentView.addSubview(desLabel)
        desLabel.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel.snp.centerY)
            make.left.equalTo(titleLabel.snp.right).offset(8)
        }
        contentView.addSubview(iconButton)
        iconButton.snp.makeConstraints { (maker) in
            maker.centerY.equalTo(titleLabel)
            maker.left.equalTo(titleLabel.snp.right).offset(4)
        }
    }

    func addAttributed(location: Int, text: String, font: UIFont = .sMedium12) {
        let attributedInfo = NSMutableAttributedString(string: text)
        let range = NSRange(location: location, length: 1)
        attributedInfo.addAttribute(.font, value: font, range: range)
        self.infoLabel.attributedText = attributedInfo
    }

}
