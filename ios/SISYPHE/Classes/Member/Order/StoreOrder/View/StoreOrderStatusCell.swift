//
//  StoreOrderStatusCell.swift
//  SISYPHE
//
//  Created by Link on 2023/7/10.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then


enum StoreOrderFlowType: Int {
    case orderCreate = 0
    case waitPay
    case waitDelivery
    case completed
    case cancel
    case refund
    
    case offline// 线下订单
}

class StoreOrderStatusCell: UITableViewCell {
    var cancelOrderBlock: Function?
    
    let titleArr = ["已下单", "待付尾款", "待提货", "已完成"]
    let iconNormal = ["store_order_create", "store_order_payLast_normal", "store_order_delever_normal", "store_order_finsh_normal"]
    let iconSelected = ["store_order_create", "store_order_payLast_selected", "store_order_delever_selected", "store_order_finsh_selected"]
    let statusHeight = 88
    
    var orderCreatedButton: OrderTitleView? // 已下单
    var waitPayButton: OrderTitleView? // 待付款
    var waitDeliveryButton: OrderTitleView? // 带提货
    var completedButton: OrderTitleView? // 已完成
    var flowButtonArray: [OrderTitleView] = [OrderTitleView]()
    
    var unPayTimer: DispatchSourceTimer?//待收货
    
    /// 状态信息
    lazy var statusBackView = UIView().then { view in
        view.backgroundColor = .xC50000
    }
    
    /// 流程信息
    lazy var progressBackView = UIView().then { view in
        view.clipsToBounds = true
        view.backgroundColor = .adapterColor("#FBF5EF")
    }
    
    lazy var statusLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(14), title: "待付尾款，请在 2023年10月2日 11:00:00 前支付尾款并提货", fontColor: .white)
        label.textAlignment = .center
        label.numberOfLines = 2
    }
    
    lazy var noticeLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(11.fit), title: "", fontColor: .x333333)
        label.textAlignment = .center
        label.numberOfLines = 2
        label.si.lineHeight(16,.center)
    }
    
    /// 提货码内容view
    lazy var codeContentView = UIView()
    
    /// 取消  线下订单已完成
    lazy var normalBackView = UIView().then { view in
        view.addSubviews([normalStatusLabel, normalStatusDescripLabel])
        view.isHidden = true
        normalStatusLabel.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.centerX.equalToSuperview()
            make.height.equalTo(24)
        }
        normalStatusDescripLabel.snp.makeConstraints { make in
            make.top.equalTo(normalStatusLabel.snp.bottom).offset(4)
            make.centerX.equalToSuperview()
            make.left.equalTo(50)
            make.right.equalTo(-50)
            make.bottom.equalToSuperview().offset(-14)
        }
    }
    lazy var normalStatusLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(14.fit), title: "订单已取消", fontColor: .white)
        label.textAlignment = .center
    }
    lazy var normalStatusDescripLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "原因：", fontColor: .white)
        label.textAlignment = .center
        label.numberOfLines = 2
    }
    
    lazy var cancelReserveButton = UIButton().then { button in
        button.cornerRadius = 2
        button.borderColor = .x7A7A7A
        button.borderWidth = 0.6
        button.qk.setProperty(font: .xRegular(11.fit), title: "取消预订", fontColor: .x7A7A7A)
        button.addTarget(self, action: #selector(cancleReserveClick), for: .touchUpInside)
    }
    
    lazy var deliveryCodeView = DeliveryCodeView()
    
    var model: OfflineOrderModel = OfflineOrderModel() {
        didSet {
            flowType = model.orderFlowType
        }
    }
    
    // 订单状态
    var flowType: StoreOrderFlowType = .orderCreate {
        didSet {
            for (index, button) in flowButtonArray.enumerated() {
                button.isChosed = true
                if index == flowType.rawValue {
                    break
                } else if index < flowType.rawValue {
                    button.isHighlightDashLine = true
                }
            }
            noticeLabel.text = model.selfPickupFetchNumberShowMark
            deliveryCodeView.codeString = model.selfPickupFetchNumber
            progressBackView.isHidden = false
            switch flowType {
            case .orderCreate:
                sysPayRemainingTimeDisplay()
                progressBackView.snp.updateConstraints { make in
                    make.height.equalTo(self.statusHeight)
                }
                statusBackView.backgroundColor = .xC50000
                progressBackView.backgroundColor = .adapterColor("#FAF2F2")
                codeContentView.isHidden = true
                delayToMainThread(1) {
                    if self.model.sysPayRemainingTime > 0 {
                        self.upPayTimeChange()
                    }
                }
            case .waitPay:
                progressBackView.snp.updateConstraints { make in
                    make.height.equalTo(360-171+(171.fit))
                }
                statusBackView.backgroundColor = .adapterColor("#CE974F")
                progressBackView.backgroundColor = .adapterColor("#FBF5EF")
                codeContentView.isHidden = false
                let timeString = model.pickupEndTime
                let statusString = "待付尾款，请在 \(timeString) 前至指定门店支付尾款并提货".masString(masString: timeString, color: .white, font: .xSemibold(14))
                statusLabel.attributedText = statusString
            case .waitDelivery:
                progressBackView.snp.updateConstraints { make in
                    make.height.equalTo(329-148+148.fit)
                }
                cancelReserveButton.isHidden = true
                deliveryCodeView.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.left.right.equalToSuperview()
                    make.top.equalTo(statusBackView.snp.bottom).offset(76)
                }
                statusBackView.backgroundColor = .adapterColor("#CE974F")
                progressBackView.backgroundColor = .adapterColor("#FBF5EF")
                codeContentView.isHidden = false
                let timeString = model.pickupEndTime
                let statusString = "待提货，请在 \(timeString) 前至指定门店提货".masString(masString: timeString, color: .white, font: .xSemibold(14))
                statusLabel.attributedText = statusString
            case .completed:
                deliveryCodeView.isCompleted = true
                noticeLabel.isHidden = true
                statusLabel.text = "您已完成取货，欢迎再次下单"
                cancelReserveButton.isHidden = true
                deliveryCodeView.snp.remakeConstraints { make in
                    make.centerX.equalToSuperview()
                    make.left.right.equalToSuperview()
                    make.top.equalTo(statusBackView.snp.bottom).offset(76)
                }
                progressBackView.snp.updateConstraints { make in
                    make.height.equalTo(282-148+148.fit)
                }
                progressBackView.backgroundColor = .adapterColor("#046626",0.05)
                statusBackView.backgroundColor = .x046626
                codeContentView.isHidden = false
            case .refund:
                statusLabel.text = "退款中，您的订单已取消，系统正在为您进行退款，请耐心等待"
                progressBackView.snp.updateConstraints { make in
                    make.height.equalTo(0)
                }
                cancelReserveButton.isHidden = true
                statusBackView.backgroundColor = .adapterColor("#CE974F")
                codeContentView.isHidden = true
            case .cancel:
                normalStatusLabel.text = "订单已取消"
                normalStatusDescripLabel.text = "原因：\(model.orderCancelReason)"
                normalStatusDescripLabel.si.lineHeight(18, .center)
                statusLabel.removeFromSuperview()
                normalBackView.backgroundColor = .x999999
                
                progressBackView.snp.updateConstraints { make in
                    make.height.equalTo(0)
                }
                normalBackView.isHidden = false
                normalBackView.snp.remakeConstraints { make in
                    make.edges.equalToSuperview()
                }
                codeContentView.isHidden = true
                progressBackView.isHidden = true
            case .offline:
                normalStatusLabel.text = model.orderStatusMark
                normalStatusDescripLabel.text = model.orderStatusFinishedShowMark
                normalStatusDescripLabel.si.lineHeight(18, .center)
                statusLabel.removeFromSuperview()
                if model.orderStatus == .WAIT_DELIVER {
                    normalBackView.backgroundColor = .adapterColor("#B8892B")
                } else if model.orderStatus == .TRADE_CANCELED {
                    normalBackView.backgroundColor = .x999999
                } else if model.orderStatus == .WAIT_PAY {
                    normalBackView.backgroundColor = .adapterColor("#CE974F")
                } else {
                    normalBackView.backgroundColor = .x046626
                }
                
                progressBackView.snp.updateConstraints { make in
                    make.height.equalTo(0)
                }
                normalBackView.isHidden = false
                normalBackView.snp.remakeConstraints { make in
                    make.edges.equalToSuperview()
                }
                codeContentView.isHidden = true
                progressBackView.isHidden = true
                
                if model.orderStatusFinishedShowMark.isEmpty {
                    normalStatusDescripLabel.snp.removeConstraints()
                    normalStatusLabel.snp.remakeConstraints { make in
                        make.top.equalTo(12)
                        make.centerX.equalToSuperview()
                        make.height.equalTo(24)
                        make.bottom.equalTo(-12)
                    }
                } else {
                    normalStatusLabel.snp.remakeConstraints { make in
                        make.top.equalTo(12)
                        make.centerX.equalToSuperview()
                        make.height.equalTo(24)
                    }
                    normalStatusDescripLabel.snp.makeConstraints { make in
                        make.top.equalTo(normalStatusLabel.snp.bottom).offset(4)
                        make.centerX.equalToSuperview()
                        make.left.equalTo(50)
                        make.right.equalTo(-50)
                        make.bottom.equalToSuperview().offset(-14)
                    }
                }
            }
            statusLabel.textAlignment = .center
        }
    }
    
    //待支付倒计时
    func upPayTimeChange() {

        if unPayTimer == nil {
            unPayTimer = DispatchSource.makeTimerSource(flags: .init(rawValue: 0), queue: DispatchQueue.global())
            unPayTimer?.schedule(deadline: .now(), repeating: .milliseconds(1000))  //此处方法与Swift 3.0 不同
            unPayTimer?.setEventHandler {[weak self] in
                guard let self = self else { return }
                self.model.sysPayRemainingTime -= 1

                if self.model.sysPayRemainingTime < 0 {
                    self.unPayTimer?.cancel()
                    DispatchQueue.main.async {
                        QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
                    }
                    return
                }
                DispatchQueue.main.async {
                    self.sysPayRemainingTimeDisplay()
                }
            }

            if #available(iOS 10.0, *) {
                unPayTimer?.activate()
            }
        }
    }
    
    ///待支付倒计时-时间加粗
    func sysPayRemainingTimeDisplay() {
        let timeLbl = statusLabel
        // 时
        var tempTime = self.model.sysPayRemainingTime
        let hour = tempTime / 3600
        tempTime = tempTime % 3600
        // 分
        let minute = tempTime / 60
        tempTime = tempTime % 60
        // 秒
        let second = tempTime
        var hourString = hour.string + "时"
        if hour == 0 {
            hourString = ""
        }
        let minuteString = (minute).string + "分"
        let secondsString = (second).string + "秒"
        let kernString = "\(hourString)\(minuteString)\(secondsString)"
        let displayTimeString = "待付款，请在 \(kernString) 内支付订金"
        let attTimeString = NSMutableAttributedString.init(string: displayTimeString)
        if let titleRange = displayTimeString.range(of: kernString) {
            attTimeString.addAttribute(.kern, value: 1, range:displayTimeString.si.nsRange(from: titleRange))
        }
        let boldStrs = [hourString, minuteString, secondsString]
        boldStrs.forEach { string in
            if let stringRange = displayTimeString.range(of: string) {
                let nsRang = displayTimeString.si.nsRange(from: stringRange)
                let newRang = NSRange.init(location: nsRang.location, length: nsRang.length - 1)
                attTimeString.addAttribute(.font, value: UIFont.xMedium(18), range: newRang)
            }
        }
        timeLbl.attributedText = attTimeString
    }
    
    func layoutUI() {
        contentView.clipsToBounds = true
        contentView.addSubviews([statusBackView, progressBackView, codeContentView, normalBackView])
        statusBackView.addSubview(statusLabel)
        
        statusBackView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
        }
        
        normalBackView.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
        }
        
        statusLabel.snp.makeConstraints { make in
            make.left.equalTo(48)
            make.right.equalTo(-48)
            make.top.equalTo(11)
            make.bottom.equalTo(-11)
        }
        
        progressBackView.snp.makeConstraints { make in
            make.top.equalTo(statusBackView.snp.bottom)
            make.left.bottom.right.equalToSuperview()
            make.height.equalTo(88)
        }
        
        codeContentView.snp.makeConstraints { make in
            make.top.equalTo(statusBackView.snp.bottom).offset(76)
            make.height.equalTo(200)
            make.left.right.equalToSuperview()
        }
        
        codeContentView.addSubviews([cancelReserveButton, deliveryCodeView, noticeLabel])
        cancelReserveButton.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalToSuperview()
            make.size.equalTo(CGSize(width: 72, height: 23).fit)
        }
        
        deliveryCodeView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.left.right.equalToSuperview()
            make.top.equalTo(cancelReserveButton.snp.bottom).offset(8)
        }
        
        noticeLabel.snp.makeConstraints { make in
            make.top.equalTo(deliveryCodeView.snp.bottom).offset(9)
            make.width.equalTo(260)
            make.centerX.equalToSuperview()
        }
        
        let width: CGFloat = 60
        let height: CGFloat = 68
        let margin: CGFloat = (QWidthScreen - width*4) / 4
        for (index, title) in titleArr.enumerated() {
            let titleButton = OrderTitleView.init(frame: CGRect(x: margin*0.5 + CGFloat(index) * (margin+width), y: 6, width: width, height: height))
            titleButton.textLabel.text = title
            titleButton.normalImage = UIImage.init(named: iconNormal[index])
            titleButton.selectedImage = UIImage.init(named: iconSelected[index])
            titleButton.isChosed = false
            progressBackView.addSubview(titleButton)
            
            switch index {
            case 0:
                titleButton.isChosed = true
                orderCreatedButton = titleButton
            case 1:
                waitPayButton = titleButton
            case 2:
                waitDeliveryButton = titleButton
            case 3:
                completedButton = titleButton
                titleButton.dashLineView.isHidden = true
            default:
                break
            }
            flowButtonArray.append(titleButton)
        }
        
    }
    
    @objc func cancleReserveClick() {
        self.cancelOrderBlock?()
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        selectionStyle = .none
        layoutUI()
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
}


class OrderTitleView: UIButton {
    lazy var iconImageView = UIImageView()
    
    lazy var dashLineView = UIImageView().then { imageView in
        imageView.image = normalDashImage
    }

    var normalDashImage = R.image.order_dashline_normal()
    var selectedDashImage = R.image.order_dashline_selected()
    
    lazy var textLabel = UILabel().then { label in
        label.qk.setProperty(font: .xMedium(12), title: "", fontColor: .x333333)
    }

    var normalImage: UIImage?
    
    var selectedImage: UIImage?
    
    var isHighlightDashLine: Bool = false {
        didSet {
            if isHighlightDashLine {
                dashLineView.image = selectedDashImage
            } else {
                dashLineView.image = normalDashImage
            }
        }
    }
    
    var isChosed: Bool = false {
        didSet {
            if isChosed {
                iconImageView.image = selectedImage
                textLabel.textColor = .x046626
                textLabel.font = .xMedium(12)
            } else {
                iconImageView.image = normalImage
                textLabel.textColor = .x7A7A7A
                textLabel.font = .xRegular(12)
            }
        }
    }

    override init(frame: CGRect) {
        super.init(frame: frame)
        isUserInteractionEnabled = false
        addSubviews([iconImageView, textLabel, dashLineView])
        iconImageView.snp.makeConstraints { make in
            make.centerX.equalToSuperview()
            make.top.equalTo(10)
            make.width.height.equalTo(24)
        }
        
        textLabel.snp.makeConstraints { make in
            make.centerX.equalTo(iconImageView)
            make.top.equalTo(iconImageView.snp.bottom).offset(4.fit)
        }
        
        let width: CGFloat = 60
        let margin: CGFloat = (QWidthScreen - width*4) / 4
        
        dashLineView.snp.makeConstraints { make in
            make.left.equalTo(iconImageView.snp.right).offset(12)
            make.top.equalTo(iconImageView).offset(12)
            make.height.equalTo(1.fit)
            make.width.equalTo(margin+12)
        }
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}
