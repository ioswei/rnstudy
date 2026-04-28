//
//  OfflineOrderSubDetailCell.swift
//  SISYPHE
//
//  Created by Link on 2023/2/24.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import typealias SiSYPHEBase.Function
import UIKit


/// 订单详情的字行支付信息等
class OfflineOrderSubDetailCell: UITableViewCell {
//    var orderNoAction: Function?

    let kTopBottomMagin: CGFloat = 12
    var subItemModel = SubMyOrderDetailCellItem()
    var model: OfflineOrderModel = OfflineOrderModel() {
        didSet {
            let type = subItemModel.subIdentifyType
            if subItemModel.title.isEmpty {
                self.titleLabel.text = fetchTitle(type: type)
            } else {
                self.titleLabel.text = subItemModel.title
            }
            self.topMargin = 0
            self.bottomMargin = 0
            self.infoLabel.font = .xRegular(14)
            self.infoLabel.textColor = .x7A7A7A
            self.offlineOrderNo.isHidden = true
            self.subTitleLabel.isHidden = true

            switch type {
            case .orderNo, .orderNoCode, .orderTime, .card, .payTime:
                self.separatorLine.isHidden = true
                self.infoLabel.isHidden = false
                self.infoLabel.textColor = .x7A7A7A
                if type == .orderNo {
                    self.infoLabel.text = model.orderCode
                    if subItemModel.isFirst {
                        self.topMargin = kTopBottomMagin
                    }
                } else if type == .orderNoCode {
                    self.infoLabel.isHidden = true
                    if subItemModel.isFirst {
                        self.topMargin = kTopBottomMagin
                    }
                    self.offlineOrderNo.isHidden = false
                } else if type == .orderTime {
                    self.infoLabel.text = model.createTime
                    self.bottomMargin = model.payTime.isEmpty ? kTopBottomMagin : 0
                } else if type == .card {
                    self.infoLabel.text = model.askCardList.first?.askCardTypeName
                    if subItemModel.isFirst {
                        self.topMargin = kTopBottomMagin
                    }
                } else if type == .payTime {
                    self.infoLabel.text = model.payTime
                    self.bottomMargin = kTopBottomMagin
                }
                
            case .goodsPrice, .tradeAccount, .cutPrice, .discountPrice, .couponsiscountPrice, .payPrice:
                self.separatorLine.isHidden = true
                self.infoLabel.isHidden = false
                self.iconButton.isHidden = true
                self.desLabel.isHidden = true
                
                if type == .goodsPrice {
                    self.infoLabel.font = .sMedium14
                    var goodPriceStr = "¥ \(model.tradeAmount.priceString)"
                    if !subItemModel.content.isEmpty {
                        goodPriceStr = "¥ \(subItemModel.content)"
                    }
                    self.addAttributed(location: 0, text: goodPriceStr)
                    if subItemModel.isFirst {
                        self.topMargin = kTopBottomMagin
                    }
                    
                    if subItemModel.isLine {
                        titleLabel.snp.updateConstraints { maker in
                            maker.top.equalTo(kTopBottomMagin)
                            maker.bottom.equalTo(-kTopBottomMagin)
                        }
                    }
                } else if type == .tradeAccount {
                    self.infoLabel.font = .sMedium14
                    self.infoLabel.textColor = .xC50000
                    if model.orderStatus == .TRADE_CANCELED {
                        self.subInfoLabel.isHidden = false
                        self.subInfoLabel.textColor = .black
                        self.subInfoLabel.text = "已退款"
                    }
                    let tradeStr = "¥ \(String(format: "%.2f", model.realAmount))"
                    self.addAttributed(location: 0, text: tradeStr, font: .sBold14)
                } else if type == .cutPrice { // 抹零  找零
                    self.infoLabel.font = .sMedium14
                    var trade = "¥ \(model.smallChangeAmount.priceString)"
                    if !subItemModel.content.isEmpty { //找零
                        trade = "¥ \(subItemModel.content)"
                    }
                    self.addAttributed(location: 1, text: trade)
                } else if type == .discountPrice {
                    self.infoLabel.font = .sMedium14
                    let trade = "-¥ \(model.preferentialAmount.priceString)"
                    self.addAttributed(location: 1, text: trade)
                    self.iconButton.isHidden = false
                } else if type == .couponsiscountPrice {
                    self.infoLabel.font = .sMedium14
                    let trade = "-¥ \(model.preferentialCouponAmount.priceString)"
                    self.addAttributed(location: 1, text: trade)
                } else if type == .payPrice {
                    self.infoLabel.font = .sMedium14
                    self.infoLabel.textColor = .xC50000
                    if model.orderStatus == .TRADE_CANCELED {
                        self.subInfoLabel.isHidden = false
                        self.subInfoLabel.textColor = .x7A7A7A
                        self.subInfoLabel.text = "已退款"
                    }
                    let tradeStr = "¥ \(subItemModel.content)"
                    self.addAttributed(location: 1, text: tradeStr)
                }
                
                if subItemModel.isLast {
                    self.bottomMargin = kTopBottomMagin
                }
            case .preMoney,.leftMoney:
                self.separatorLine.isHidden = true
                self.infoLabel.isHidden = false
                self.iconButton.isHidden = true
                self.desLabel.isHidden = true
                self.subTitleLabel.isHidden = false
                if model.orderFlowType == .cancel {
                    self.subTitleLabel.isHidden = true
                }
                
                self.infoLabel.font = .sMedium14
                let goodPriceStr = "¥ \(subItemModel.content)"
                self.addAttributed(location: 0, text: goodPriceStr)
                if type == .preMoney {
                    self.topMargin = kTopBottomMagin
                    if model.depositRealAmount > 0 {
                        self.subTitleLabel.textColor = .x7A7A7A
                        self.subTitleLabel.text = "已付款"
                    } else {
                        self.subTitleLabel.textColor = .adapterColor("#D7A462")
                        self.subTitleLabel.text = "待付款"
                    }
                } else {
                    if model.tailRealAmount > 0 {
                        self.subTitleLabel.textColor = .x7A7A7A
                        self.subTitleLabel.text = "已付款"
                    } else {
                        self.subTitleLabel.textColor = .adapterColor("#D7A462")
                        self.subTitleLabel.text = model.tailPaymentPayShowMark
                    }
                }
                if model.orderFlowType == .orderCreate || model.orderFlowType == .waitPay {
                    self.subTitleLabel.isHidden = false
                } else {
                    self.subTitleLabel.isHidden = true
                }
            case .moneyNeedPay:
                titleLabel.snp.updateConstraints { maker in
                    maker.top.equalTo(kTopBottomMagin)
                    maker.bottom.equalTo(-kTopBottomMagin)
                }
                self.separatorLine.isHidden = false
                self.infoLabel.isHidden = false
                self.iconButton.isHidden = true
                self.desLabel.isHidden = true
                self.infoLabel.font = .sMedium14
                self.infoLabel.textColor = .xC50000
                let tradeStr = "¥ \(subItemModel.content)"
                self.addAttributed(location: 0, text: tradeStr)
            case .subScore:
                self.infoLabel.isHidden = false
                self.iconButton.isHidden = true
                self.desLabel.isHidden = true
                self.subInfoLabel.isHidden = true
                self.separatorLine.isHidden = true
                // 实际积分 有值展示 实际积分 无值 展示预计积分
                self.desLabel.isHidden = false
                let integral = String(format: "+%.02f", model.predictIntegral)
                self.infoLabel.text = integral
                self.desLabel.text = model.integralShowMark
                self.titleLabel.snp.updateConstraints { maker in
                    maker.bottom.equalTo(-kTopBottomMagin)
                    maker.top.equalTo(kTopBottomMagin)
                }
            default:
                break
            }
        }
    }
    
    func fetchTitle(type: SubDetailCellIdentify) -> String {
        var title = ""
        switch type {
        case .orderNo,.orderNoCode:
            title = "订单编号"
        case .orderTime:
            title = "下单时间"
        case .payType:
            title = "支付方式"
        case .goodsPrice:
            title = "应付金额"
        case .discountPrice:
            title = "优惠金额"
        case .tradeAccount:
            title = "实收金额"
        case .subScore:
            title = "积分"
        case .couponsiscountPrice:
            title = "优惠券"
        case .cutPrice:
            title = "抹零"
        case .card:
            title = "卡类型"
        case .payTime:
            title = "支付时间"
        default:
            break
        }
        return title
    }

    var topMargin: CGFloat = 0 {
        willSet {
            titleLabel.snp.updateConstraints { maker in
                maker.top.equalTo(newValue)
                maker.bottom.equalTo(0)
            }
        }
    }

    var bottomMargin: CGFloat = 0 {
        willSet {
            self.titleLabel.snp.updateConstraints { maker in
                maker.bottom.equalTo(-newValue)
                maker.top.equalTo(0)
            }
        }
    }

    lazy var separatorLine = UIView().then { view in
        view.backgroundColor = .xF0F0F0
        view.isHidden = true
    }

    lazy var titleLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(14)
    }

    lazy var infoLabel = UILabel().then { label in
        label.font = .xRegular(14)
    }

    lazy var subInfoLabel = UILabel().then { label in
        label.textColor = .black
        label.font = .xRegular(12)
        label.isHidden = true
    }
    
    lazy var subTitleLabel = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        label.isHidden = true
    }

    let desLabel = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(12)
        label.text = "确认收货7天后到账"
        label.isHidden = true
    }

    // 线下订单
    lazy var offlineOrderNo = NoHighlightButton().then { button in
        button.qk.setProperty(font: .xRegular(14), title: "查看订单编码", fontColor: .x046626)
        button.setImage(EFIconFontSisypheTool.imageArrowRight(color: .x046626, size: 12), for: .normal)
        button.isHidden = true
        button.isUserInteractionEnabled = false
//        button.addTarget(self, action: #selector(orderNoShowClick), for: .touchUpInside)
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
        contentView.addSubview(subTitleLabel)
        separatorLine.snp.makeConstraints { maker in
            maker.left.equalTo(kMargin)
            maker.right.equalTo(-kMargin)
            maker.top.equalToSuperview()
            maker.height.equalTo(0.5)
        }

        titleLabel.snp.makeConstraints { maker in
            maker.left.equalTo(kMargin)
            maker.top.equalTo(0)
            maker.bottom.equalTo(0)
            maker.height.equalTo(32).priority(.high)
        }

        subTitleLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel.snp.right).offset(8)
            make.centerY.equalTo(titleLabel)
        }
        
        contentView.addSubview(offlineOrderNo)
        offlineOrderNo.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel)
            make.right.equalToSuperview().offset(-kMargin)
        }
        offlineOrderNo.si.setEnlargeEdge(top: 10, bottom: 10, left: 10, right: 10)
        offlineOrderNo.si.imagePosition(at: .right, space: 2)

        contentView.addSubview(infoLabel)
        infoLabel.snp.makeConstraints { maker in
            maker.right.equalToSuperview().offset(-kMargin)
            maker.centerY.equalTo(titleLabel)
        }

        contentView.addSubview(subInfoLabel)
        subInfoLabel.snp.makeConstraints { maker in
            maker.right.equalTo(infoLabel.snp.left).offset(-8)
            maker.centerY.equalTo(titleLabel)
        }
        contentView.addSubview(desLabel)
        desLabel.snp.makeConstraints { make in
            make.centerY.equalTo(titleLabel.snp.centerY)
            make.left.equalTo(titleLabel.snp.right).offset(8)
        }
        contentView.addSubview(iconButton)
        iconButton.snp.makeConstraints { maker in
            maker.centerY.equalTo(titleLabel)
            maker.left.equalTo(titleLabel.snp.right).offset(4)
        }
    }

    func addAttributed(location: Int, text: String, font: UIFont = .sMedium12) {
        let attributedInfo = NSMutableAttributedString(string: text)
        let range = NSRange(location: location, length: 1)
        attributedInfo.addAttribute(.font, value: font, range: range)
        infoLabel.attributedText = attributedInfo
    }

//    // 点击订单编号
//    @objc func orderNoShowClick() {
//        orderNoAction?()
//    }
}
