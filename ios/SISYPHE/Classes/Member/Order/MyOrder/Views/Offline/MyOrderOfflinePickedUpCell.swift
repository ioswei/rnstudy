//
//  MyOrderOfflinePickedUpCell.swift
//  SISYPHE
//
//  Created by blank on 2023/7/7.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import typealias SiSYPHEBase.FunctionParam
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit


/// 线下订单 初音门店自提Cell
class MyOrderOfflinePickedUpCell: MyOrderOfflineBaseCell {
    var deliveryCodeBlock: FunctionParam?
    var payBlock: FunctionParam?

    // MARK: - lazy setUpUI

    override func setUpUI() {
        QNotification.addObserver(self, selector: #selector(refreshPayTimeNotification), name: QNotificationKey.OfflineOrderListRefrsh.name, object: nil)
        super.setUpUI()
        contentView.addSubview(explainLabel)
        contentView.addSubview(depositLabel)
        contentView.addSubview(deliveryCodeButton)
        contentView.addSubview(payButton)

        explainLabel.snp.makeConstraints { make in
            make.right.equalTo(-kMargin)
            make.bottom.equalTo(priceLabel.snp.top).offset(-4)
        }

        depositLabel.snp.makeConstraints { make in
            make.right.equalTo(priceLabel.snp.left).offset(-4)
            make.centerY.equalTo(priceLabel)
        }

        payButton.snp.makeConstraints { make in
            make.right.equalTo(orderNoButton.snp.right)
            make.centerY.equalTo(orderNoButton)
            make.size.equalTo(CGSize(width: 80, height: 30))
        }

        deliveryCodeButton.snp.makeConstraints { make in
            make.right.equalTo(orderNoButton.snp.left).offset(-8)
            make.centerY.equalTo(orderNoButton)
            make.size.equalTo(CGSize(width: 66, height: 30))
        }
    }

    // MARK: - Func

    override func showData(data: MyOrderOfflineModel) {
        super.showData(data: data)
        if Thread.isMainThread {
            showOtherData()
        } else {
            DispatchQueue.main.async { [weak self] in
                guard let self = self else { return }
                self.showOtherData()
            }
        }
    }

    private func showOtherData() {
        if model.orderStatus == .WAIT_PAY {
            explainLabel.text = model.payTimeDisplayString
        } else if model.orderStatus == .WAIT_PAY_BALANCE {
            explainLabel.text = model.tailPaymentPayShowMark
        } else if model.orderStatus == .WAIT_DELIVER {
            explainLabel.text = "请前往指定门店进行提货"
        } else {
            explainLabel.text = ""
        }

        if model.orderStatus == .WAIT_PAY {
            depositLabel.text = "订金待付款"
        } else if model.orderStatus == .WAIT_PAY_BALANCE {
            depositLabel.text = "订金已付款"
        } else {
            depositLabel.text = ""
        }

        var price: Double = 0.0
        if model.orderStatus == .WAIT_PAY || model.orderStatus == .TRADE_CANCELED {
            // 订金应付款
            price = model.depositAmount
        } else if model.orderStatus == .WAIT_PAY_BALANCE {
            price = model.depositRealAmount
        } else {
            price = model.tradeAmount
        }
        let attr = NSMutableAttributedString(string: "￥\(String(format: "%.2f", price))")
        attr.addAttribute(.font, value: UIFont.sBold12, range: NSRange(location: 0, length: 1))
        attr.addAttribute(.font, value: UIFont.sBold14, range: NSRange(location: 1, length: attr.length - 1))
        priceLabel.attributedText = attr
        priceLabel.textColor = model.orderStatus == .WAIT_PAY ? .adapterColor("#C50000") : .black

        if model.orderStatus == .WAIT_PAY {
            // 待付款
            orderNoButton.isHidden = true
            deliveryCodeButton.isHidden = true
            payButton.isHidden = false
        } else if model.orderStatus == .TRADE_SUCCEED || model.orderStatus == .TRADE_CANCELED {
            // 交易成功 交易取消
            orderNoButton.isHidden = false
            deliveryCodeButton.isHidden = true
            payButton.isHidden = true
        } else {
            orderNoButton.isHidden = false
            deliveryCodeButton.isHidden = false
            payButton.isHidden = true
        }
    }

    @objc func refreshPayTimeNotification() {
        if Thread.isMainThread {
            refreshPayTime()
        } else {
            DispatchQueue.main.async { [weak self] in
                guard let self = self else { return }
                self.refreshPayTime()
            }
        }
    }

    private func refreshPayTime() {
        if model.orderStatus == .WAIT_PAY {
            orderStateLabel.text = model.orderStatusMark
            explainLabel.text = model.payTimeDisplayString
            depositLabel.text = "订金待付款"
            orderNoButton.isHidden = true
            deliveryCodeButton.isHidden = true
            payButton.isHidden = false
        } else if model.orderStatus == .TRADE_CANCELED {
            orderStateLabel.text = model.orderStatusMark
//                self.orderStateLabel.text = "已取消"
            explainLabel.text = ""
            depositLabel.text = ""
            orderNoButton.isHidden = false
            deliveryCodeButton.isHidden = true
            payButton.isHidden = true
        }
    }

    // MARK: - lazy properties

    private lazy var explainLabel: UILabel = {
        let label = UILabel()
        label.textColor = .adapterColor("#D7A462")
        label.font = .xRegular(12)
        label.textAlignment = .right
        label.text = "请前往指定门店进行提货"
        return label
    }()

    private lazy var depositLabel: UILabel = {
        let label = UILabel()
        label.textColor = .black
        label.font = .xMedium(14)
        label.text = "订金已付款"
        return label
    }()

    /// 提货码
    lazy var deliveryCodeButton: UIButton = {
        let button = UIButton()
        button.layer.cornerRadius = 4
        button.setTitle("提货码", for: .normal)
        button.setTitleColor(.black, for: .normal)
        button.setTitleColor(.black, for: .selected)
        button.titleLabel?.font = .xRegular(14)
        button.layer.borderColor = UIColor(red: 0.75, green: 0.75, blue: 0.75, alpha: 1.00).cgColor
        button.borderWidth = 0.5
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.deliveryCodeBlock?(self.model)
        }).disposed(by: self.rx.disposeBag)
        return button
    }()

    /// 支付
    lazy var payButton: UIButton = {
        let button = UIButton()
        button.layer.cornerRadius = 4
        button.setTitle("立即支付", for: .normal)
        button.setTitleColor(.white, for: .normal)
        button.setTitleColor(.white, for: .selected)
        button.titleLabel?.font = .xRegular(14)
        button.si.backgroundColor(UIColor.x046626, for: .normal)
        button.si.backgroundColor(UIColor.x046626, for: .highlighted)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.payBlock?(self.model)
        }).disposed(by: self.rx.disposeBag)
        return button
    }()
}
