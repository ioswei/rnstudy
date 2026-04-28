//
//  QAfterDetailTopCell.swift
//  SISYPHE
//
//  Created by 西西弗文化传播有限公司 on 2019/11/22.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QNotification
import UIKit
import SnapKit


class QAfterDetailTopCell: UITableViewCell {

    var tapHandler: ((QOrderActionType) -> Void)?
    var codeTimer: DispatchSourceTimer?//待支付
    var model: QAfterSalesDetailModel? {
        didSet {
            if model != nil {
                self.afterState(model!)
                self.sevice = model!.afterSaleType
                self.seviceState = model!.orderStatus
                //模拟数据
//                let model = QAfterSalesDetailModel()
//                model.orderStatus = .cancel
//                model.cancelReason = "123"
//                self.afterState(model)
//                self.sevice = .returned //1 款，2货
//                self.seviceState = .cancel
            }
        }
    }
    var sevice = QAfterSalesType.refund

    var seviceState = QAfterSalesState.unknown {
        willSet {
            self.stateView.removeSubviews()
            if let orderNodes = self.model?.orderNodes {
                let stateItems = initStateItems(count: orderNodes.count)
                self.stateView.addArrangedSubviews(stateItems)
                var index = 0
                for nodes in orderNodes {
                    stateItems[index].titleLabel.text = nodes.nodeStr
                    stateItems[index].isHidden = false
                    switch nodes.state {
                    case .unknown:
                        stateItems[index].iconView.setImage(R.image.ic_after_3(), for: .normal)
                        stateItems[index].titleLabel.textColor = .x7A7A7A
                    case .done:
                        stateItems[index].iconView.setImage(R.image.ic_after_2(), for: .normal)
                        stateItems[index].titleLabel.textColor = .x7A7A7A
                    case .current:
                        stateItems[index].iconView.setImage(R.image.ic_after_1(), for: .normal)
                        stateItems[index].titleLabel.textColor = .x048726
                    case .failed:
                        if self.model?.orderStatus == .cancel {
                            stateItems[index].iconView.setImage(R.image.ic_after_2(), for: .normal)
                        } else {
                            stateItems[index].iconView.setImage(R.image.ic_after_4(), for: .normal)
                        }
                        stateItems[index].titleLabel.textColor = .x7A7A7A
                    }
                    index += 1
                }
            }
        }
    }
    
    func checkTime(state: QAfterSalesState) {
        var time = self.model!.custormSystemCancelDuration
        if state == .unrecive {
            time = self.model!.custormReceiptRemainingTime
        }
        //判断一下倒计时是不是大于零的
        if time > 0 {
            self.subTitleLabel.isHidden = false
            tipsLabel.snp.remakeConstraints { (make) in
                make.top.equalTo(titleLabel.snp.bottom).offset(12)
                make.left.right.equalTo(titleLabel)
            }

            subTitleLabel.snp.remakeConstraints { (make) in
                make.top.equalTo(tipsLabel.snp.bottom).offset(8)
                make.left.right.equalTo(titleLabel)
                make.height.equalTo(20)
                make.bottom.equalTo(-20)
            }

            if state == .unrecive {
                self.model!.custormReceiptRemainingTime += 1
                self.minutesTimeChange()
            } else {
                self.model!.custormSystemCancelDuration += 1
                self.timeChange()
            }
           
        }
    }


    func afterState(_ detailModel: QAfterSalesDetailModel) {
        self.subTitleLabel.isHidden = true
        self.filedReasonLable.isHidden = true
        tipsLabel.snp.remakeConstraints { (make) in
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
            make.left.right.equalTo(titleLabel)
            make.bottom.equalTo(-20)
        }

        switch detailModel.orderStatus {
        case .cancel:
            self.backGroundIMG.image = nil
            self.backGroundIMG.backgroundColor = UIColor(hex: 0x8C8C8C)!
            //self.backGroundIMG.image = R.image.ic_orderdetail_bg_red()
            //topBackgoundView.backgroundColor = .xE91331
        case .failed:
            self.backGroundIMG.image = nil
            self.backGroundIMG.backgroundColor = .xC50000
            //self.backGroundIMG.image = R.image.ic_orderdetail_bg_red()
            //topBackgoundView.backgroundColor = .xE91331
        default:
            self.backGroundIMG.image = nil
            self.backGroundIMG.backgroundColor = UIColor.adapterColor("#C59250")
            //self.backGroundIMG.image = R.image.ic_orderdetail_bg_blue()
            //topBackgoundView.backgroundColor = UIColor.adapterColor("#477447")

        }

        self.titleLabel.text = detailModel.orderStatusMark
        self.tipsLabel.text = detailModel.orderStatusShowMark

        switch detailModel.orderStatus {
        case .pendingReviewRefund:// ///待退款审核1
//            self.titleLabel.text = "等待客服审核"
//            self.tipsLabel.text = "您的售后申请已提交，请耐心等待客服审核处理。很抱歉给您带来不便，如有疑问请咨询客服，谢谢。"
            
            var arrayBtn = [UIButton]()
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == QOrderActionType.aftercancel.rawValue {
                    btn.isHidden = false
                    arrayBtn.append(btn)
                }
            }
            self.updateAllBtnCons(array: arrayBtn)
            
        case .pendingReviewReturn:///待退货审核2
//            self.titleLabel.text = "等待客服审核"
//            self.tipsLabel.text = "您的售后申请已提交，请耐心等待客服审核处理。很抱歉给您带来不便，如有疑问请咨询客服，谢谢。"
            
            var arrayBtn = [UIButton]()
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == QOrderActionType.aftercancel.rawValue {
                    btn.isHidden = false
                    arrayBtn.append(btn)
                }
            }
            self.updateAllBtnCons(array: arrayBtn)
        case .courierReturn:///待退货寄回3
//            self.titleLabel.text = "等待客户寄回商品"
//            self.tipsLabel.text = "您的售后申请已通过，请将退货商品按照客服提供的收货地址寄出。若超过寄回时间，售后将自动取消。如有疑问请咨询客服，谢谢。"
//
            var arrayBtn = [UIButton]()
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == QOrderActionType.aftercancel.rawValue || btn.tag == QOrderActionType.returnedLogistics.rawValue {
                    btn.isHidden = false
                    arrayBtn.append(btn)
                }
            }
            self.updateAllBtnCons(array: arrayBtn)

            self.checkTime(state: detailModel.orderStatus)


        case .confirmReturn, .unreciveWarehouse:///待退货确认4 ///待仓库收货状态12
//            self.titleLabel.text = "等待客服确认退货商品"
//            self.tipsLabel.text = "请耐心等待客服确认寄回的商品，如有疑问请咨询客服。谢谢"

            stateView.snp.remakeConstraints { (make) in
                make.top.equalTo(topBackgoundView.snp.bottom)
                make.left.equalTo(16)
                make.right.equalTo(-16)
                make.height.equalTo(60)
                make.bottom.equalTo(-16)
            }
            for btn in btnArray {
                btn.isHidden = true
            }
        case .refunding:///退款中5
//            self.titleLabel.text = "退款中"
//            self.tipsLabel.text = "您的售后已全部审核完毕，系统正在为您进行退款，请耐心等待，如有疑问请咨询客服，谢谢。"

            stateView.snp.remakeConstraints { (make) in
                make.top.equalTo(topBackgoundView.snp.bottom)
                make.left.equalTo(16)
                make.right.equalTo(-16)
                make.height.equalTo(60)
                make.bottom.equalTo(-16)
            }
            for btn in btnArray {
                btn.isHidden = true
            }
        case .sucess:///售后成功6
//            self.titleLabel.text = detailModel.afterSaleType == .replace ? "已完成" : "已退款"
            
//            if detailModel.afterSaleType == .replace {
//                self.tipsLabel.text = "您的换货售后已完成。如有疑问请咨询客服。谢谢。"
//            } else {
//                self.tipsLabel.text = "已完成退款，实际到账时间可能存在延迟，以支付宝或微信实际到账为准。"
//            }
            
            if detailModel.afterSaleType == .replace { //添加物流信息
                
                stateView.snp.remakeConstraints { (make) in
                    make.top.equalTo(topBackgoundView.snp.bottom)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(60)
                }
                
                var arrayBtn = [UIButton]()
                for btn in btnArray {
                    btn.isHidden = true
                    if btn.tag == QOrderActionType.logistics.rawValue {
                        btn.isHidden = false
                        arrayBtn.append(btn)
                    }
                }
                self.updateAllBtnCons(array: arrayBtn)
            } else {
                
                stateView.snp.remakeConstraints { (make) in
                    make.top.equalTo(topBackgoundView.snp.bottom)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(60)
                    make.bottom.equalTo(-16)
                }
                
                for btn in btnArray {
                    btn.isHidden = true
                }
            }
            
        case .failed:///售后成功7
//            self.titleLabel.text = "申请已拒绝"
//            self.tipsLabel.text = "您的售后申请已被客服拒绝，很抱歉给您带来不便，如有疑问请咨询客服，谢谢。"
            if let failReason = detailModel.failReason, failReason.count > 0 {
                stateView.snp.remakeConstraints { (make) in
                    make.top.equalTo(topBackgoundView.snp.bottom)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(60)
                }
                filedReasonLable.isHidden = false
                filedReasonLable.text = "拒绝原因：\(failReason)"
                filedReasonLable.snp.remakeConstraints { (make) in
                    make.top.equalTo(stateView.snp.bottom).offset(12)
                    make.right.equalTo(-16)
                    make.left.equalTo(16)
                    make.bottom.equalTo(-16)
                }
            } else {
                stateView.snp.remakeConstraints { (make) in
                    make.top.equalTo(topBackgoundView.snp.bottom)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(60)
                    make.bottom.equalTo(-16)
                }
            }
            for btn in btnArray {
                btn.isHidden = true
            }
        case .cancel:///售后取消8
//            self.titleLabel.text = "已取消"
//            if detailModel.cancelReason.count > 0 {
//                self.tipsLabel.text = detailModel.cancelReason
//            } else {
//                self.tipsLabel.text = "您的售后申请已取消，很抱歉给您带来不便，如有疑问请咨询客服，谢谢。"
//            }

            if let failReason = detailModel.failReason, failReason.count > 0 {
                stateView.snp.remakeConstraints { (make) in
                    make.top.equalTo(topBackgoundView.snp.bottom)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(60)
                }
                filedReasonLable.isHidden = false
                filedReasonLable.text = "拒绝原因：\(failReason)"
                filedReasonLable.snp.remakeConstraints { (make) in
                    make.top.equalTo(stateView.snp.bottom).offset(12)
                    make.right.equalTo(-16)
                    make.left.equalTo(16)
                    make.bottom.equalTo(-16)
                }
            } else {
                stateView.snp.remakeConstraints { (make) in
                    make.top.equalTo(topBackgoundView.snp.bottom)
                    make.left.equalTo(16)
                    make.right.equalTo(-16)
                    make.height.equalTo(60)
                    make.bottom.equalTo(-16)
                }
            }
            for btn in btnArray {
                btn.isHidden = true
            }

        case .unknown:
            
            break

        case .replaceCheck: //待换货审核15
//            self.titleLabel.text = "等待客服审核"
//            self.tipsLabel.text = "您的售后申请已提交，请耐心等待客服审核处理。很抱歉给您带来不便，如有疑问请咨询客服，谢谢。"
            var arrayBtn = [UIButton]()
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == QOrderActionType.aftercancel.rawValue {
                    btn.isHidden = false
                    arrayBtn.append(btn)
                }
            }
            self.updateAllBtnCons(array: arrayBtn)

        case .replaceSend: //待换货寄回16
//            self.titleLabel.text = "等待客户寄回商品"
//            self.tipsLabel.text = "您的售后申请已通过，请将换货商品按照客服提供的收货地址寄出。如有疑问请咨询客服。谢谢。"
            var arrayBtn = [UIButton]()
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == QOrderActionType.aftercancel.rawValue || btn.tag == QOrderActionType.returnedLogistics.rawValue {
                    btn.isHidden = false
                    arrayBtn.append(btn)
                }
            }
            self.updateAllBtnCons(array: arrayBtn)
            self.checkTime(state: detailModel.orderStatus)

        case .unsend: //待仓库发货17
//            self.titleLabel.text = "待发货"
//            self.tipsLabel.text = "请耐心等待，我们正在为您加速备货。如有疑问请咨询客服。谢谢。"
            stateView.snp.remakeConstraints { (make) in
                make.top.equalTo(topBackgoundView.snp.bottom)
                make.left.equalTo(16)
                make.right.equalTo(-16)
                make.height.equalTo(60)
                make.bottom.equalTo(-16)
            }
            for btn in btnArray {
                btn.isHidden = true
            }

        case .partSend: //已部分发货18
//            self.titleLabel.text = "换货已寄出"
//            self.tipsLabel.text = "部分换货商品已经为您寄出，剩余商品正在准备中。如有疑问请咨询客服。谢谢。"
            var arrayBtn = [UIButton]()
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == QOrderActionType.logistics.rawValue {
                    btn.isHidden = false
                    arrayBtn.append(btn)
                }
            }
            self.updateAllBtnCons(array: arrayBtn)

        case .unrecive: //待用户收货19
//            self.titleLabel.text = "换货已寄出"
//            self.tipsLabel.text = "换货商品已经为您寄出。如有疑问请咨询客服。谢谢。"
            var arrayBtn = [UIButton]()
            for btn in btnArray {
                btn.isHidden = true
                if btn.tag == QOrderActionType.recive.rawValue || btn.tag == QOrderActionType.logistics.rawValue {
                    btn.isHidden = false
                    arrayBtn.append(btn)
                }
            }
            self.updateAllBtnCons(array: arrayBtn)
            self.checkTime(state: detailModel.orderStatus)
        }

    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
//        self.backGroundIMG.frame = CGRect(x: contentView.x, y: contentView.y, width: contentView.width, height: contentView.height - 60)
        self.backGroundIMG.frame = self.topBackgoundView.frame

    }

    @objc func btnClick(_ button: UIButton) {
        self.tapHandler?((QOrderActionType(rawValue: button.tag))!)
    }
    
    func bindVModel() {
//        afterCancelButton.rx.tap.subscribe(onNext: { (_) in
//            if self.tapHandler != nil {
//               self.tapHandler!(true)
//            }
//        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
//        goodsBackButton.rx.tap.subscribe(onNext: { (_) in
//            if self.tapHandler != nil {
//                self.tapHandler!(false)
//            }
//        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
    }
    
    func updateAllBtnCons(array: [UIButton]) {
        var tempBtn: UIButton = UIButton()
        for (index, btn) in array.enumerated() {
            if index == 0 {
                btn.snp.remakeConstraints { (make) in
                    make.right.equalTo(-kMargin)
                    make.width.equalTo(72)
                    make.height.equalTo(28)
                    make.top.equalTo(stateView.snp.bottom).offset(16)
                    make.bottom.equalTo(-16)
                }
            } else {
                btn.snp.remakeConstraints { (make) in
                    make.width.height.centerY.equalTo(tempBtn)
                    make.right.equalTo(tempBtn.snp.left).offset(-16)
                }
            }
            tempBtn = btn
        }
    }

    // MARK: - viewLayout
    func viewLayout() {
        selectionStyle = .none
        topBackgoundView.backgroundColor = UIColor.clear

        contentView.addSubview(topBackgoundView)
        topBackgoundView.snp.makeConstraints { (make) in
            make.top.left.right.equalTo(0)
        }

        topBackgoundView.addSubview(backGroundIMG)

        topBackgoundView.addSubview(titleLabel)
        titleLabel.snp.makeConstraints { (make) in
            make.top.equalTo(NavBarHeight+8)
            make.left.equalTo(16)
            make.right.equalTo(-16)
        }
        topBackgoundView.addSubview(subTitleLabel)

        topBackgoundView.addSubview(tipsLabel)
        tipsLabel.snp.makeConstraints { (make) in
            make.top.equalTo(titleLabel.snp.bottom).offset(12)
            make.left.right.equalTo(titleLabel)
            make.bottom.equalTo(-20)
        }

        contentView.addSubview(stateView)
        stateView.snp.makeConstraints { (make) in
            make.top.equalTo(topBackgoundView.snp.bottom)
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.height.equalTo(60)
        }

        contentView.addSubview(filedReasonLable)
        contentView.addSubviews(self.btnArray)

        goodsBackButton.snp.makeConstraints { (make) in
            make.centerY.width.height.equalTo(afterCancelButton)
            make.right.equalTo(afterCancelButton.snp.left).offset(-16)
            make.bottom.equalTo(afterCancelButton.snp.bottom)
        }
    }

    // MARK: - initStateItems
    func initStateItems(count: Int) -> [QStateView] {
        var views: [QStateView] = []
        for index in 0..<count {
            let view = QStateView()
            view.iconView.setTitle("\(index+1)", for: .normal)
            view.isHidden = true
            if index == 0 {
                view.leftLineView.isHidden = true
                view.titleLabel.snp.remakeConstraints { (make) in
                    make.left.bottom.equalToSuperview()
                }
            }
            if index == (count-1) {
                view.rightLineView.isHidden = true
                view.titleLabel.snp.remakeConstraints { (make) in
                    make.right.bottom.equalToSuperview()
                }
            }
            views.append(view)
        }
        return views
    }

    //待收货倒计时
    func timeChange() {

        if codeTimer == nil {

            codeTimer = DispatchSource.makeTimerSource(flags: .init(rawValue: 0), queue: DispatchQueue.global())
            codeTimer?.schedule(deadline: .now(), repeating: .milliseconds(1000))  //此处方法与Swift 3.0 不同
            codeTimer?.setEventHandler {[weak self] in
                guard let self = self else { return }

                self.model!.custormSystemCancelDuration -= 1

                if self.model!.custormSystemCancelDuration < 0 {
                    self.codeTimer?.cancel()
                    DispatchQueue.main.async {
                        QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
                    }
                    return
                }
                DispatchQueue.main.async {
                    self.subTitleLabel.attributedText = self.secondsToTimeString(seconds: self.model!.custormSystemCancelDuration)
                }
            }
            codeTimer?.activate()
        }
    }
    
    func minutesTimeChange() {

        if codeTimer == nil {

            codeTimer = DispatchSource.makeTimerSource(flags: .init(rawValue: 0), queue: DispatchQueue.global())
            codeTimer?.schedule(deadline: .now(), repeating: .milliseconds(1000))  //此处方法与Swift 3.0 不同
            codeTimer?.setEventHandler {[weak self] in
                guard let self = self else { return }

                self.model!.custormReceiptRemainingTime -= 1

                if self.model!.custormReceiptRemainingTime < 0 {
                    self.codeTimer?.cancel()
                    DispatchQueue.main.async {
                        QNotification.post(name: QNotificationKey.orderFresh.name, object: nil)
                    }
                    return
                }
                DispatchQueue.main.async {
                    self.subTitleLabel.attributedText = self.secondsToMinutesTimeString(seconds: self.model!.custormReceiptRemainingTime)
                }
            }
            codeTimer?.activate()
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
        //秒计算
        let second = ((seconds) % 3600 % 60).string + "秒"
        let kernString = "\(days)\(hours)\(minutes)\(second)"
        let displayTimeString = "待寄回剩余时间: \(kernString)"
        let attTimeString = NSMutableAttributedString.init(string: displayTimeString)
        if let titleRange = displayTimeString.range(of: kernString) {
            attTimeString.addAttribute(.kern, value: 1, range:displayTimeString.si.nsRange(from: titleRange))
        }
        let boldStrs = [days, hours, minutes, second]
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
    
    /// 秒数转化为时间字符串
    func secondsToMinutesTimeString(seconds: Int) -> NSMutableAttributedString {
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


    // MARK: - lazy properties
    lazy var topBackgoundView: UIView = {
        let view = UIView()
        view.clipsToBounds = true
        return view
    }()
    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = .xMedium(20)
        view.textColor = .white
        view.numberOfLines  = 1
        view.textAlignment = .left
        return view
    }()
    lazy var subTitleLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(12)
        view.textColor = UIColor.white
        view.numberOfLines  = 0
        view.textAlignment = .left
        view.isHidden = true
        return view
    }()
    lazy var tipsLabel: UILabel = {
        let view = UILabel()
        view.font = .xLight(12)
        view.textColor = .white
        view.numberOfLines  = 0
        view.textAlignment = .left
        return view
    }()

    lazy var filedReasonLable: PaddingLabel = {
        let view = PaddingLabel()
        view.font = UIFont.xRegular(12)
        view.numberOfLines = 0
        view.textAlignment = .justified
        view.isHidden = true
        view.backgroundColor = UIColor.adapterColor("#FFF8F8")
        //view.text = "拒绝原因：后台审核时填写的拒绝原因，后台审核时填写的拒绝原因，后台审核时填写的拒绝原因"
        view.si.viewRadius(4)
        view.textColor = .xE91331
        view.layer.borderColor = UIColor.xE91331.cgColor
        view.layer.borderWidth = 0.5
        view.textInsets = UIEdgeInsets.init(top: 8, left: 32, bottom: 8, right: 8)

        let tipsIconView = UIImageView()
        tipsIconView.image = R.image.after_tips_icon()?.si.imageWithTintColor(color: .xE91331)
        view.addSubview(tipsIconView)
        tipsIconView.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.top.equalTo(9)
            make.width.height.equalTo(14)
        }

        return view
    }()
    
    lazy var btnArray: [UIButton] = {
        return [afterCancelButton,
                comfirmButton,
                goodsBackButton,
                logisticsButton]
    }()

    lazy var afterCancelButton: UIButton = {
        let view = UIButton()
        view.setTitleColor(.white, for: .normal)
        view.titleLabel?.font = .xRegular(12)
        view.borderColor = .x046626
        view.backgroundColor = .x046626
        view.cornerRadius = 4
        view.borderWidth = 0.6
        view.tag = QOrderActionType.aftercancel.rawValue
        view.setTitle("取消售后", for: .normal)
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        return view
    }()
    
    lazy var comfirmButton: UIButton = {
        let view = UIButton()
        view.setTitleColor(.white, for: .normal)
        view.titleLabel?.font = .xRegular(12)
        view.borderColor = .x046626
        view.backgroundColor = .x046626
        view.cornerRadius = 4
        view.borderWidth = 0.6
        view.tag = QOrderActionType.recive.rawValue
        view.setTitle("确认收货", for: .normal)
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        return view
    }()

    lazy var goodsBackButton: UIButton = {
        let view = UIButton()
        view.setTitleColor(.black, for: .normal)
        view.titleLabel?.font = .xRegular(12)
        view.cornerRadius = 4
        view.borderColor = .xCCCCCC
        view.borderWidth = 0.6
        view.tag = QOrderActionType.returnedLogistics.rawValue
        view.setTitle("寄回商品", for: .normal)
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        return view
    }()
    
    lazy var logisticsButton: UIButton = {
        let view = UIButton()
        view.setTitleColor(.black, for: .normal)
        view.titleLabel?.font = .xRegular(12)
        view.cornerRadius = 4
        view.borderColor = .xCCCCCC
        view.borderWidth = 0.6
        view.tag = QOrderActionType.logistics.rawValue
        view.setTitle("物流信息", for: .normal)
        view.addTarget(self, action: #selector(btnClick(_:)), for: .touchUpInside)
        return view
    }()

    lazy var stateView: UIStackView = {
        let view = UIStackView()
        view.spacing = 0
        view.distribution = .fillEqually
        return view
    }()

    let backGroundIMG = UIImageView.init(image: R.image.ic_orderdetail_bg_blue()).then { imageView in
        imageView.contentMode = .scaleAspectFill
        imageView.clipsToBounds = true
        imageView.isUserInteractionEnabled = true
    }
}

class QStateView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)

        viewLayout()
    }

    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    override func layoutSubviews() {
        super.layoutSubviews()
        DispatchQueue.main.asyncAfter(deadline: .now()) {
            QTools.drawLineDashByCAShapeLayer(self.leftLineView, 1, 2, UIColor.xCCCCCC, true)
            QTools.drawLineDashByCAShapeLayer(self.rightLineView, 1, 2, UIColor.xCCCCCC, true)
        }
    }
    // MARK: - viewLayout
    func viewLayout() {
        addSubview(titleLabel)
        titleLabel.snp.makeConstraints { (make) in
            make.bottom.centerX.equalToSuperview()
        }

        addSubview(iconView)
        iconView.snp.makeConstraints { (make) in
            make.top.equalTo(16)
            make.width.height.equalTo(16)
            make.centerX.equalTo(titleLabel)
            make.bottom.equalTo(titleLabel.snp.top).offset(-9)
        }

        addSubview(leftLineView)
        leftLineView.snp.makeConstraints { (make) in
            make.centerY.equalTo(iconView)
            make.height.equalTo(0.5)
            make.right.equalTo(iconView.snp.left)
            make.left.equalToSuperview()
        }

        addSubview(rightLineView)
        rightLineView.snp.makeConstraints { (make) in
            make.centerY.equalTo(iconView)
            make.left.equalTo(iconView.snp.right)
            make.height.equalTo(0.5)
            make.right.equalToSuperview()
        }

    }

    // MARK: - lazy properties
    lazy var iconView: UIButton = {
        let view = UIButton()
        view.contentMode = .scaleAspectFill
        view.clipsToBounds = true
        view.titleLabel?.font = .sMedium14
        view.contentVerticalAlignment = .center
        view.cornerRadius = 8
        view.setTitleColor(.xWhite(0.9), for: .normal)

        return view
    }()

    lazy var titleLabel: UILabel = {
        let view = UILabel()
        view.font = UIFont.xRegular(12)
        view.numberOfLines  = 1

        return view
    }()

    lazy var leftLineView: UIView = {
        let view = UIView()
        return view
    }()

    lazy var rightLineView: UIView = {
        let view = UIView()
        return view
    }()

}
