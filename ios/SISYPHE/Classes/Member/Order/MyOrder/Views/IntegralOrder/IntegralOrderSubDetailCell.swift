//
//  IntegralOrderSubDetailCell.swift
//  SISYPHE
//
//  Created by blank on 2024/7/29.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import SiSYPHEUIKit

import UIKit
/// 订单详情的字行支付信息等
class IntegralOrderSubDetailCell: UITableViewCell {
    var subItemModel = SubMyOrderDetailCellItem()
    var model: MyOrderModel = MyOrderModel() {
        didSet {
            let type = subItemModel.subIdentifyType
            titleLabel.text = fetchDisplayName(type: type)
            infoLabel.font = .font_body_02_400()
            infoLabel.textColor = .color_text_icon_black_4
            separatorLine.isHidden = true
            infoLabel.isHidden = false
            var totalCouponsDiscountAmount = 0.0
            model.orderCouponInfoDTO.forEach({
                totalCouponsDiscountAmount += $0.discountAmount
            })
            switch type {
            case .orderNo:
                    infoLabel.text = model.orderMainInfoDTO.orderCode
            case .orderTime :
                    infoLabel.text = model.orderMainInfoDTO.createTime
            case .payTime:
                    infoLabel.text = model.orderMainInfoDTO.payTime
            case .payType:
                infoLabel.text = model.orderMainInfoDTO.payMethodName
            case .goodsPrice:
                infoLabel.font = .font_price_04_600()
                let goodPriceStr = "¥ \(model.orderMainInfoDTO.totalAmount.priceString)"
                addAttributed(location: 0, text: goodPriceStr)
            case .express:
                infoLabel.font = .font_price_04_600()
                let expressStr = "¥ \(model.orderMainInfoDTO.freightAmount.priceString)"
                addAttributed(location: 0, text: expressStr)
            case .needPay:
                infoLabel.font = .font_price_04_600()
                separatorLine.isHidden = false
                let needPayStr = "¥ \(model.orderMainInfoDTO.tradeAmount.priceString)"
                addAttributed(location: 0, text: needPayStr)
            case .integralConsumePoints:
                // 积分订单 - 消耗积分
                titleLabel.text = subItemModel.subIdentifyType.getTitleString()
                infoLabel.text = "\(model.orderMainInfoDTO.consumeIntegralAmount.handlingDecimalPoints())积分"
            case .integralExpress:
                // 积分订单 - 运费
                titleLabel.text = subItemModel.subIdentifyType.getTitleString()
                infoLabel.font = .font_price_04_600()
                infoLabel.textColor = .color_text_icon_black_2
                let expressStr = "¥ \(model.orderMainInfoDTO.freightAmount.priceString)"
                addAttributed(location: 0, text: expressStr)
            case .integralActualPayment:
                // 积分订单 - 实际支付
                separatorLine.isHidden = false
                titleLabel.text = subItemModel.subIdentifyType.getTitleString()
                infoLabel.textColor = .color_text_icon_brand_tertiary
                infoLabel.font = .font_price_04_600()
                let goodPriceStr = "¥ \(model.orderMainInfoDTO.tradeAmount.priceString)"
                addAttributed(location: 0, text: goodPriceStr)
            case .integralReturn:
                // 积分订单 - 实际退回积分
                titleLabel.text = subItemModel.subIdentifyType.getTitleString()
                // 实际退回积分 =  消耗积分数量
                infoLabel.text = "\(model.orderMainInfoDTO.consumeIntegralAmount.handlingDecimalPoints())积分"
            case .integralReturnPrice:
                // 积分订单 - 实际退回金额
                titleLabel.text = subItemModel.subIdentifyType.getTitleString()
                infoLabel.textColor = .color_text_icon_brand_tertiary
                infoLabel.font = .font_price_04_600()
                let goodPriceStr = "¥ \(model.orderMainInfoDTO.afterSaleRefundAmount.priceString)"
                addAttributed(location: 0, text: goodPriceStr)
            case .integralExpire:
                // 积分订单 - 积分到期时间
                titleLabel.text = subItemModel.subIdentifyType.getTitleString()
                infoLabel.text = model.orderMainInfoDTO.expireTime
            case .integralOpen:
                // 积分订单 - 展开收起
                titleLabel.text = ""
                infoLabel.textColor = .color_text_icon_black_1
                infoLabel.font = .font_body_02_400()
                let attachment = NSTextAttachment()
                attachment.image = model.orderMainInfoDTO.isOpen ? UIImage.kitIcon(.chevron_up) : UIImage.kitIcon(.chevron_down)
                attachment.bounds = CGRect(x: 0, y: -4, width: 16.sfit, height: 16.sfit)
                let attributedString = NSMutableAttributedString(string: "")
                attributedString.append(NSAttributedString(string: model.orderMainInfoDTO.isOpen ? "收起" : "展开"))
                attributedString.append(NSAttributedString(attachment: attachment))
                infoLabel.attributedText = attributedString
            default:
                break
            }
        }
    }

    func fetchDisplayName(type: SubDetailCellIdentify) -> String {
        switch type {
        case .orderNo:
            return "订单编号"
        case .orderTime:
            return "下单时间"
        case .payType:
            return "支付方式"
        case .goodsPrice:
            return "商品原价"
        case .express:
            return "运费原价"
        case .needPay:
            return "需支付"
        case .subScore:
            return "积分"
        case .payTime:
            return "支付时间"
        default:
            return ""
        }
    }

    lazy var separatorLine = UIView().then { view in
        view.backgroundColor = .color_line_gray_2
        view.isHidden = true
    }

    lazy var titleLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_1
        label.font = .font_body_02_400()
    }

    lazy var infoLabel = UILabel().then { label in
        label.font = .font_body_02_400()
    }

    lazy var iconButton = QButton().then { button in
        button.setImage(R.image.ic_order_integral(), for: .normal)
        button.isUserInteractionEnabled = false
        button.isHidden = true
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        viewLayout()
    }

    required init?(coder: NSCoder) {
        super.init(coder: coder)
        viewLayout()
    }

    func viewLayout() {
        selectionStyle = .none
        contentView.addSubview(titleLabel)
        contentView.addSubview(separatorLine)
        separatorLine.snp.makeConstraints { maker in
            maker.left.equalTo(SpacingMacro.spacing_m)
            maker.right.equalTo(-SpacingMacro.spacing_m)
            maker.top.equalToSuperview()
            maker.height.equalTo(0.5)
        }

        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(SpacingMacro.spacing_m)
            maker.top.equalTo(SpacingMacro.spacing_s)
            maker.bottom.equalTo(-SpacingMacro.spacing_s)
            maker.height.equalTo(22.sfit).priority(.high)
        }

        contentView.addSubview(infoLabel)
        infoLabel.snp.makeConstraints { maker in
            maker.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            maker.centerY.equalTo(titleLabel)
        }
    }

    func addAttributed(location: Int, text: String, font: UIFont = UIFont.font_price_05_400()) {
        let attributedInfo = NSMutableAttributedString(string: text)
        let range = NSRange(location: location, length: 1)
        attributedInfo.addAttribute(.font, value: font, range: range)
        infoLabel.attributedText = attributedInfo
    }
}
