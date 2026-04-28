//
//  MyOrderDetailTopCell.swift
//  SISYPHE
//
//  Created by AWL on 2020/7/13.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import typealias SiSYPHEBase.FunctionParam
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QNotification
import typealias SiSYPHEBase.Function
import let SiSYPHEBase.kMargin
import UIKit


let kOrderDetailBottom: CGFloat = 25.0

class MyOrderDetailTopCell: UITableViewCell {
    let kdaikukuanpriceTag = 101
    var tapHandler: FunctionParam?
    var model: OrderInfoModel = OrderInfoModel() {
        didSet {
            self.state(model)
        }
    }

    // MARK: - lazy properties
    var unPayTimer: DispatchSourceTimer?//待收货
    var codeTimer: DispatchSourceTimer?//待支付

    let titleLabel = UILabel().then { label in
        label.font = .xMedium(20)
        label.textColor = .white
        label.textAlignment = .left
    }

    let backGroundIMG = UIImageView.init(image: R.image.ic_orderdetail_bg_blue()).then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
    }

    let detailLabel = UILabel().then { label in
        label.font = .xLight(12)
        label.textColor = .white
        label.textAlignment = .left
        label.numberOfLines = 0
    }

    let subDetailLabel = UILabel().then { label in
        label.font = .xLight(12)
        label.textColor = .white
        label.textAlignment = .left
        label.numberOfLines = 0
    }

    lazy var detailPayButton: UIButton = {
        let view = UIButton()
        view.titleLabel?.font = .xRegular(14)
        view.cornerRadius = 4.fit
        view.setTitleColor(.x046626, for: .normal)
        view.backgroundColor = UIColor.white
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        view.tag = MyOrderActionType.detailPay.rawValue
        view.setTitle("立即支付", for: .normal)
        return view
    }()

//    lazy var afterSalesButton: UIButton = {
//        let view = UIButton()
//        view.titleLabel?.font = .xRegular(14)
//        view.cornerRadius = 4.fit
//        view.setTitleColor(UIColor.adapterColor("#447448"), for: .normal)
//        view.backgroundColor = UIColor.white
//        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
//        view.tag = MyOrderActionType.afterSales.rawValue
//        view.setTitle("申请售后", for: .normal)
//        return view
//    }()

    lazy var unPayView: UIView = {
        let view = UIView()
        let leftLbl = UILabel.label(.xLight(12), textColor: UIColor.white, text: "需支付")
        leftLbl.textAlignment = .left
        let priceLbl = UILabel()
        priceLbl.tag = kdaikukuanpriceTag
        priceLbl.textColor = UIColor.white
        priceLbl.font = .sBold14
        priceLbl.textAlignment = .left
        let rightLbl = UILabel.label(.xLight(12), textColor: UIColor.white, text: "")
        rightLbl.textAlignment = .left
        rightLbl.tag = kdaikukuanpriceTag + 1
        view.addSubview(priceLbl)
        view.addSubview(leftLbl)
        view.addSubview(rightLbl)

        leftLbl.setContentHuggingPriority(.required, for: .vertical)

        leftLbl.snp.makeConstraints { (make) in
            make.left.equalTo(kMargin)
            make.centerY.equalToSuperview()
            make.top.bottom.equalToSuperview()
        }

        priceLbl.snp.makeConstraints { (make) in
            make.left.equalTo(leftLbl.snp.right).offset(4)
            make.centerY.equalToSuperview().offset(-1)
        }

        rightLbl.snp.makeConstraints { (make) in
            make.left.equalTo(priceLbl.snp.right).offset(16)
            make.centerY.equalToSuperview()
        }

        return view

    }()

    func viewLayout() {
        self.selectionStyle = .none

        self.contentView.addSubview(backGroundIMG)
        self.contentView.addSubview(self.titleLabel)
        self.titleLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(NavBarHeight + 8)
            maker.leading.equalToSuperview().offset(16)
            maker.trailing.equalToSuperview().offset(-16)
        }
        self.contentView.addSubviews([self.detailLabel, self.subDetailLabel,
                                      self.unPayView, self.detailPayButton])
        self.subDetailLabel.isHidden = true
        self.unPayView.isHidden = true
    }

    func state(_ order: OrderInfoModel) {

        detailLabel.isHidden = false
        unPayView.isHidden = true
        detailPayButton.isHidden = true
//        self.titleLabel.setContentHuggingPriority(.required, for: .vertical)
//        self.detailLabel.setContentHuggingPriority(.required, for: .vertical)
//        self.subDetailLabel.setContentHuggingPriority(.required, for: .vertical)
        //处理颜色
        switch order.orderStatus {
            case .unpay://待付款//已取消
                self.backGroundIMG.image = R.image.ic_orderdetail_bg_red()
            case .unsend, .partSend, .unrecive, .refund:
                self.backGroundIMG.image = R.image.ic_orderdetail_bg_yellow()
            case .success:
                self.backGroundIMG.image = R.image.ic_orderdetail_bg_blue()
            case .cancel:
                self.backGroundIMG.image = R.image.ic_orderdetail_bg_gray()
            default:
                break

        }
                
        self.titleLabel.text = order.orderStatusMark
        self.detailLabel.text = order.orderStatusShowMark
        //处理按钮
        switch order.orderStatus {
            case .unpay://待付款
//                self.titleLabel.text = R.string.localizable.orderTitleUnpay()
                self.detailPayButton.isHidden = false

                self.subDetailLabel.isHidden = true
                detailLabel.isHidden = true
                unPayView.isHidden = false
                let priceLbl = unPayView.viewWithTag(kdaikukuanpriceTag) as! UILabel // swiftlint:disable:this force_cast
                priceLbl.attributedText = model.tradeAmount.priceString.si.price(.sBold12)
                self.sysPayRemainingTimeDisplay()
                self.unPayView.snp.remakeConstraints { (make) in
                    make.left.right.equalToSuperview()
                    make.top.equalTo(titleLabel.snp.bottom).offset(10)
                    make.bottom.equalTo(-kOrderDetailBottom)
                }

                self.detailPayButton.snp.remakeConstraints { (make) in
                    make.width.equalTo(80)
                    make.height.equalTo(30)
                    make.centerY.equalTo(unPayView)
                    make.right.equalTo(-kMargin)
                }
                delayToMainThread(1) {
                    if order.sysPayRemainingTime > 0 {
                        self.upPayTimeChange()
                    }
                }

            case .unsend:////待发货
//                self.titleLabel.text = "待发货"
//                self.detailLabel.text = "请耐心等待我们正在为您加速备货"
                self.detailLabel.isHidden = false
                self.subDetailLabel.isHidden = true
                detailLabel.snp.remakeConstraints { (make) in
                    make.top.equalTo(titleLabel.snp.bottom).offset(12)
                    make.left.right.equalTo(titleLabel)
                    make.bottom.equalTo(-kOrderDetailBottom)
                }
            case .partSend:/// 已部分发货
//                self.titleLabel.text = "部分发货"
//                self.detailLabel.text = "您的订单将分成多个包裹进行发货，请关注订单详情中各个包裹的物流追踪。抱歉给您带来不便，如有疑问请咨询客服。"
                self.subDetailLabel.isHidden = true
                self.detailLabel.isHidden = false
                detailLabel.snp.remakeConstraints { (make) in
                    make.top.equalTo(titleLabel.snp.bottom).offset(12)
                    make.left.right.equalTo(titleLabel)
                    make.bottom.equalTo(-kOrderDetailBottom)
                }

            case .unrecive:///待收货
//                self.titleLabel.text = "待收货"
//                self.detailLabel.text = "订单已发货，等待签收，如有疑问请联系客服"
                self.detailLabel.isHidden = false
                self.subDetailLabel.isHidden = false

                self.detailLabel.snp.remakeConstraints { (make) in
                    make.left.right.equalTo(titleLabel)
                    make.top.equalTo(titleLabel.snp.bottom).offset(12)
                    make.height.equalTo(17)
                }

                subDetailLabel.snp.remakeConstraints { (make) in
                    make.left.right.equalTo(titleLabel)
                    make.top.equalTo(detailLabel.snp.bottom).offset(3)
                    make.height.equalTo(17)
                    make.bottom.equalTo(-kOrderDetailBottom)
                }

                //判断一下倒计时是不是大于零的
                if order.sysReceiptRemainingTime > 0 {
                    self.timeChange()
                }

            case .success:///交易成功

//                self.titleLabel.text = "已完成"
//                if order.orderType == .PAY_DIFFERENCE {
//                    self.detailLabel.text = "订单已完成，15日内可申请售后"
//                }else{
//                    self.detailLabel.text = "订单已完成，全部包裹确认收货后15日内可申请售后。"
//                }
                self.subDetailLabel.isHidden = true
                self.detailLabel.isHidden = false
                detailLabel.snp.remakeConstraints { (make) in
                    make.top.equalTo(titleLabel.snp.bottom).offset(12)
                    make.left.right.equalTo(titleLabel)
                    make.bottom.equalTo(-kOrderDetailBottom)
                }

            case .cancel:///已取消(分两种情况，一种是付款以后，一种是未付款)
                self.subDetailLabel.isHidden = true
//                self.titleLabel.text = "已取消"
//                self.detailLabel.text = "原因: \(order.cancelReason ?? "")"
                self.detailLabel.isHidden = false
                detailLabel.snp.remakeConstraints { (make) in
                    make.top.equalTo(titleLabel.snp.bottom).offset(12)
                    make.left.right.equalTo(titleLabel)
                    make.bottom.equalTo(-kOrderDetailBottom)
                }

            case .refund:///退款中

//                self.titleLabel.text = "退款中"
//                self.detailLabel.text = "您的订单已取消，系统正在为您进行退款，请耐心等待，如有疑问请咨询客服。谢谢。"
                self.detailLabel.isHidden = false
                self.subDetailLabel.isHidden = true
                detailLabel.snp.remakeConstraints { (make) in
                    make.top.equalTo(titleLabel.snp.bottom).offset(12)
                    make.left.right.equalTo(titleLabel)
                    make.bottom.equalTo(-kOrderDetailBottom)

                }
            default:
                break
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        viewLayout()
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        self.backGroundIMG.frame = self.contentView.frame
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    // MARK: - action
    @objc func btnClick(_ button: UIButton) {
        var model = MyActionModel()
        model.orderActionType = (MyOrderActionType(rawValue: button.tag))!
        model.orderNo = self.model.orderCode ?? ""
        model.createTime = self.model.createTime
        self.tapHandler!(model)
    }
    ///待支付倒计时-时间加粗
    func sysPayRemainingTimeDisplay() {
        if let timeLbl = unPayView.viewWithTag(kdaikukuanpriceTag + 1) as? UILabel {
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
            let displayTimeString = "剩余：\(kernString)"
            let attTimeString = NSMutableAttributedString.init(string: displayTimeString)
            if let titleRange = displayTimeString.range(of: kernString) {
                attTimeString.addAttribute(.kern, value: 1, range:displayTimeString.si.nsRange(from: titleRange))
            }
            let boldStrs = [hourString, minuteString, secondsString]
            boldStrs.forEach { string in
                if let stringRange = displayTimeString.range(of: string) {
                    let nsRang = displayTimeString.si.nsRange(from: stringRange)
                    let newRang = NSRange.init(location: nsRang.location, length: nsRang.length - 1)
                    attTimeString.addAttribute(.font, value: UIFont.xMedium(16), range: newRang)
                }
            }
            timeLbl.attributedText = attTimeString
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
    //待收货倒计时
    func timeChange() {

        if codeTimer == nil {

            codeTimer = DispatchSource.makeTimerSource(flags: .init(rawValue: 0), queue: DispatchQueue.global())
            codeTimer?.schedule(deadline: .now(), repeating: .milliseconds(1000))  //此处方法与Swift 3.0 不同
            codeTimer?.setEventHandler {[weak self] in

                guard let self = self else { return }
                self.model.sysReceiptRemainingTime -= 1
                if self.model.sysReceiptRemainingTime < 0 {
                    self.codeTimer?.cancel()
                    DispatchQueue.main.async {
                        QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
                    }
                    return
                }
                DispatchQueue.main.async {
                    self.subDetailLabel.attributedText = self.secondsToTimeString(seconds: self.model.sysReceiptRemainingTime)
                }
            }

            if #available(iOS 10.0, *) {
                codeTimer?.activate()
            }
        }
    }
    /// 秒数转化为时间字符串
    func secondsToTimeString(seconds: Int) -> NSMutableAttributedString {
        //天数计算
        let days = ((seconds) / (24 * 3600)).string + "天"
        //小时计算
        let hours = ((seconds) % (24 * 3600) / 3600).string + "小时"
        //分钟计算
        let minutes = ((seconds) % 3600 / 60).string + "分"
        let kernString = "\(days)\(hours)\(minutes)"
        let displayTimeString = "还剩\(kernString)自动确认"
        let attTimeString = NSMutableAttributedString.init(string: displayTimeString)
        if let titleRange = displayTimeString.range(of: kernString) {
            attTimeString.addAttribute(.kern, value: 1, range:displayTimeString.si.nsRange(from: titleRange))
        }
        let boldStrs = [days, hours, minutes]
        boldStrs.forEach { string in
            if let stringRange = displayTimeString.range(of: string) {
                let nsRang = displayTimeString.si.nsRange(from: stringRange)
                var reductionLength = 1
                if string.suffix(2) == "小时" {
                    reductionLength = 2
                }
                let newRang = NSRange.init(location: nsRang.location, length: nsRang.length - reductionLength)
                attTimeString.addAttribute(.font, value: UIFont.xMedium(16), range: newRang)
            }
        }
        return  attTimeString
    }

}
