//
//  PayStatusVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/7/9.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

// import GrowingAutoTrackKit
import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import Kingfisher
import UIKit
import SiSYPHEUrlRoutes
import SiSYPHEUIKit

enum PayStatus {
    case waiting, success, failure
}

enum PayEntranceType {
    case cart
    case orderList
    /// 订单详情
    case orderDetail
    /// 积分
    case integral
    /// 积分详情
    case integralDetail
}

class PayStatusVC: SBaseViewController {
    // 好友分享模型
    var shareModel: ShareModel?

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        setupButtonAction()
        bindViewModel()
        
        ///应用内打分
        routeToURL(SiSYPHEURLPathMap.routeAppStoreStar.rawValue)
        
    }

    override func viewDidLayoutSubviews() {
        super.viewDidLayoutSubviews()
        shareBtn.si.imagePosition(at: .right, space: 2)
    }

    // MARK: viewLayout

    func viewLayout() {
        view.backgroundColor = .white
        customTitle = R.string.localizable.payTitleWaiting()
        if entranceType == .integral || entranceType == .integralDetail {
            self.describeLabel.text = "正在等待支付结果返回，如果您已付款成功可以在“我的积分-兑换记录”页面查看订单进度"
        }
        view.addSubviews([
            statusImageView, statusLabel, describeLabel,
            orderButton, payButton, backButton, shareBtn, blessCoverView, seckillLoadLabel,
        ])
        statusImageView.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 130, height: 130))
            maker.centerX.equalToSuperview()
            maker.top.equalTo(NavBarHeight + 40)
        }
        statusLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.top.equalTo(self.statusImageView.snp.bottom).offset(32)
        }
        describeLabel.snp.makeConstraints { maker in
            maker.leading.greaterThanOrEqualToSuperview().offset(32)
            maker.trailing.lessThanOrEqualToSuperview().offset(-32)
            maker.centerX.equalToSuperview()
            maker.top.equalTo(self.statusLabel.snp.bottom).offset(8)
        }
        orderButton.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.size.equalTo(CGSize(width: 80, height: 30))
            maker.top.equalTo(self.describeLabel.snp.bottom).offset(20)
        }

        seckillLoadLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview()
            maker.size.equalTo(CGSize(width: QWidthScreen - 32, height: 30))
            maker.top.equalTo(self.describeLabel.snp.bottom).offset(20)
        }

        payButton.snp.makeConstraints { maker in
            maker.left.equalTo(self.orderButton.snp.right).offset(12)
            maker.centerY.size.equalTo(self.orderButton)
        }
        backButton.snp.makeConstraints { maker in
            maker.right.equalTo(self.orderButton.snp.left).offset(-12)
            maker.centerY.size.equalTo(self.orderButton)
        }

        shareBtn.snp.makeConstraints { make in
            make.top.equalTo(orderButton.snp.bottom).offset(9)
            make.left.right.equalToSuperview()
            make.height.equalTo(22)
        }

        blessCoverView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }

    // MARK: bindUI

    private func setupButtonAction() {
        orderButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.jumpOrderDetail()
        }).disposed(by: rx.disposeBag)

        payButton.rx.tap.subscribe(onNext: { [weak self] _ in
            // 重新支付，重新支付需要进入到收银台，如说从收银台进入则只需要pop，如果说不是从收银台进入就需要跳转到收银台，并且移除本支付状态的页面
            guard let self = self else { return }
            func getsCashierVC() -> CashierVC? {
                var cashierVC: CashierVC?
                guard let viewControllers = self.si.getCurrentVC()?.navigationController?.viewControllers else { return cashierVC }
                viewControllers.forEach { vc in
                    if let vc = vc as? CashierVC {
                        cashierVC = vc
                    }
                }
                return cashierVC
            }
            if let vc = getsCashierVC() {
                self.navigationController?.popToViewController(vc, animated: true)
            } else {
                let cashierVC = CashierVC()
                cashierVC.viewModel = CashierViewModel(orderInfo: self.viewModel.infoModel)
                cashierVC.entranceType = self.entranceType
                QLink.link(cashierVC)

                guard var viewControllers = self.si.getCurrentVC()?.navigationController?.viewControllers, let index = viewControllers.firstIndex(of: self) else { return }
                viewControllers.remove(at: index)
                self.navigationController?.viewControllers = viewControllers
//                self.viewModel.pay()
            }
        }).disposed(by: rx.disposeBag)

        backButton.rx.tap.subscribe(onNext: { _ in
            /// 返回商城
            QLink.linkHome(index: TabbarEnum.mall.rawValue)
        }).disposed(by: rx.disposeBag)
    }

    // MARK: bindViewModel

    private func bindViewModel() {
        viewModel.resultObject.subscribe(onNext: {[weak self] action in
            guard let self = self else { return }
            switch action {
            case let .toast(message):
                QToast(message: message)

            case let .refresh(result):
                if let payModel = result as? OrderPrePayModel {
                    if !payModel.needPay {
                        self.status = .success
                        return
                    }
                }
                self.status = .waiting

            case let .next(result):
                // 支付结果
                if let payResult = result as? PayResult {
                    if payResult == .success {
                        self.status = .success
                        QNotification.post(name: QNotificationKey.payStatus.name, object: true)
                    } else {
                        if payResult == .cancel { // 用户取消支付
//                            self.jumpOrderDetail()
                        }
                        QNotification.post(name: QNotificationKey.payStatus.name, object: false)
                        self.status = .failure
                    }
                    break
                }
                // 订单详情
                if let (detailModel, payAction) = result as? (MyOrderModel, Bool) {
                    if payAction {} else {
                        if detailModel.orderMainInfoDTO.orderStatus == .unpay {
                            self.status = .failure
                        } else {
                            self.status = .success
                        }
                    }
                    break
                }
            default:
                break
            }
        }).disposed(by: viewModel.rx.disposeBag)

        if let prePayModel = viewModel.prePayModel {
            if prePayModel.needPay {
                DispatchQueue.main.asyncAfter(deadline: .now() + .milliseconds(100)) {
                    self.viewModel.callPayApp()
                }
            } else {
                status = .success
            }
        } else {
            viewModel.payOrder()
        }

        // 赠送还有分享信息
        lifeViewModel.lifeSpuMainRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            let shareKit = ImageViewShareKit()
            shareKit.shareViewStyle = .goodsCardShareChannal
            // 隐藏遮罩
            self.blessCoverView.isHidden = true

            self.shareModel = model.shareModel()
            self.shareModel?.blessGreetings = self.viewModel.infoModel.orderExtInfoDTO.greetings

            if let url = URL(string: model.giftPictureShareUrl) {
                KingfisherManager.shared.retrieveImage(with: url) { result in
                    switch result {
                    case let .success(imageResult):
                        self.shareModel?.thumbImage = imageResult.image.compressed(quality: 0.02)
                    default:
                        break
                    }
                }
            } else {
                self.shareModel?.thumbImage = R.image.store_goods_pld()!.compressed(quality: 0.02)
            }
            
            // 弹窗分享
            shareKit.shareModel = self.shareModel
            shareKit.showCardType(cardType: .bless)
            shareKit.shareSuccessBlock = { eventType, _, flag in
                if flag && eventType != .savePhotos {
                    SIToast.makeToast("分享成功")
                }
            }
        }).disposed(by: rx.disposeBag)
        
        QNotification.rx.notification(UIApplication.didBecomeActiveNotification).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if let prePay = self.viewModel.prePayModel {
                if prePay.channelCode == .alipayBank || prePay.channelCode == .wechatBank || prePay.channelCode == .alipayYiBao || prePay.channelCode == .wechatYiBao{
                    DispatchQueue.main.asyncAfter(deadline: .now() + 3) {
                        if self.status == .waiting && self.viewModel.hasPay {
                            self.viewModel.refreshOrderStatus()
                        }
                    }
                }
            }
        }).disposed(by: rx.disposeBag)
        
        ///易宝支付宝回调
        QNotification.rx.notification(QNotificationKey.yiBaoAliPayResultKey.name).subscribe(onNext: { [weak self] noti in
            guard let self = self, let result = noti.object as? String else { return }
            if result == "cancel" {
                viewModel.resultObject.onNext(.next(PayResult.cancel))
            } else if result == "success" {
                viewModel.resultObject.onNext(.next(PayResult.success))
            } else {
                viewModel.resultObject.onNext(.next(PayResult.failure))
            }
        }).disposed(by: rx.disposeBag)
    }

    // MARK: Method

    @objc func shareClick() {
        if let spuCode = viewModel.infoModel.orderExtInfoDTO.spuCode {
            lifeViewModel.blessFetchLifeDetail(spuCode, stationCode: ShareData.instance.stationCode)
        }
    }

    func refreshBlessTimer() {
        blessCoverView.isHidden = false
        blessCoverView.addTimerView()
    }

    /// 跳转到订单详情
    private func jumpOrderDetail() {
        var viewControllers = removeViewController()
        if entranceType == .integral {
            let detailVC = IntegralOrderDetailVC()
            detailVC.orderNo = viewModel.infoModel.orderCode
            viewControllers.append(detailVC)
        } else {
            if entranceType != .orderDetail && entranceType != .integralDetail {
                if viewModel.infoModel.orderType == .PRE_SALE_SELF_PICKUP {
                    let detailVC = StoreOrderDetailVC()
                    detailVC.orderNo = viewModel.infoModel.orderCode
                    viewControllers.append(detailVC)
                }  else {
                    let detailVC = MyOrderDetailVC()
                    detailVC.orderNo = viewModel.infoModel.orderCode
                    viewControllers.append(detailVC)
                }
            }
        }
        navigationController?.setViewControllers(viewControllers, animated: true)
    }

    /// 门店自提货支付成功跳转到预定成功页面
    private func jumpPredetermineSucc() {
        var viewControllers = removeViewController()
        let vc = PredetermineSuccVC()
        vc.orderCode = self.viewModel.infoModel.orderCode
        viewControllers.append(vc)
        navigationController?.setViewControllers(viewControllers, animated: true)
    }

    /// 积分兑换支付成功跳转到积分兑换成功页面
    private func jumpRedemptionSucc() {
        var viewControllers = removeViewController()
        let vc = SIIntegralExchangeResultsVC()
        vc.orderCode = self.viewModel.infoModel.orderCode
        vc.entranceType = entranceType
        viewControllers.append(vc)
        navigationController?.setViewControllers(viewControllers, animated: true)
    }

    private func removeViewController(_ removeSelf: Bool = true) -> [UIViewController] {
        guard var viewControllers = si.getCurrentVC()?.navigationController?.viewControllers else { return [UIViewController]() }
        viewControllers = viewControllers.filter {
            if removeSelf {
                // 收银台、 确定订单、支付状态页面出栈
                return ($0 as? CashierVC == nil && $0 as? ConfirmOrderVC == nil && $0 != self)
            } else {
                // 收银台、 确定订单页面出栈
                return ($0 as? CashierVC == nil && $0 as? ConfirmOrderVC == nil)
            }
        }
        return viewControllers
    }

    // MARK: NavigationBar Action

    /// 返回按钮
    override func leftAction() {
        navigationController?.setViewControllers(removeViewController(), animated: true)
    }

    // MARK: Properties

    var entranceType = PayEntranceType.cart
    var viewModel = PayStatusViewModel()
    let lifeViewModel = LifeViewModel()
    var status: PayStatus = .waiting {
        didSet {
            self.shareBtn.isHidden = true
            QNotification.post(name: QNotificationKey.orderFresh.name, object: self.viewModel.infoModel.orderCode)
            switch self.status {
            case .waiting:
                self.describeLabel.isHidden = false
                self.customTitle = R.string.localizable.payTitleWaiting()
                self.statusImageView.image = R.image.ic_pay_waiting()
                self.statusLabel.text = R.string.localizable.payResultWaiting()
                if entranceType == .integral || entranceType == .integralDetail {
                    self.describeLabel.text = "正在等待支付结果返回，如果您已付款成功可以在“我的积分-兑换记录”页面查看订单进度"
                } else {
                    self.describeLabel.text = R.string.localizable.payWaitingTips()
                }
                self.payButton.isHidden = true
                self.backButton.isHidden = true
                self.orderButton.snp.updateConstraints { maker in
                    maker.centerX.equalToSuperview()
                }
            case .success:
                let arr = ["OrderNo": self.viewModel.infoModel.orderCode, "PayResult": "成功"] as [String: Any]
                Tracker.track(event: "PayResultPageView", properties: arr)
                if self.entranceType == .integral || self.entranceType == .integralDetail {
                    // 积分兑换成功跳转到积分兑换成功页面
                    self.jumpRedemptionSucc()
                    return
                }
                
                if self.viewModel.infoModel.orderType == .PRE_SALE_SELF_PICKUP {
                    // 门店自提货支付成功跳转到预定成功页面
                    self.jumpPredetermineSucc()
                    return
                }
                self.customTitle = R.string.localizable.payResultTitle()
                self.statusImageView.image = R.image.ic_pay_success()
                self.statusLabel.text = R.string.localizable.payResultSuccess()
                if self.viewModel.infoModel.orderType == .PAY_DIFFERENCE {
                    self.describeLabel.text = ""
                } else {
                    if self.viewModel.infoModel.tradeModel == "SECKILL" {
                        self.describeLabel.text = ""
                    } else {
                        let integral = String(format: "%.02f", self.viewModel.infoModel.integral)
                        self.describeLabel.text = R.string.localizable.paySuccessTips("\(integral)")
                    }
                }
                
                /// 秒杀场景倒计时
                if self.viewModel.infoModel.tradeModel == "SECKILL" {
                    self.backButton.isHidden = true
                    self.orderButton.isHidden = true
                    self.seckillLoadLabel.isHidden = false
                    let timer = Observable<Int>.timer(RxTimeInterval.seconds(0), period: RxTimeInterval.seconds(1), scheduler: MainScheduler.instance)
                    timer.subscribe(onNext: { [weak self] passedSeconds in
                        guard let self = self else { return }
                        if passedSeconds == 5 {
                            self.seckillLoadLabel.isHidden = true
                            self.payButton.isHidden = true
                            self.backButton.isHidden = false
                            self.orderButton.isHidden = false
                            self.orderButton.borderColor = .x046626
                            self.orderButton.setTitleColor(.x046626, for: .normal)
                            self.orderButton.snp.updateConstraints { maker in
                                maker.centerX.equalToSuperview().offset(40)
                            }
                        } else {
                            self.seckillLoadLabel.text = "正在为您处理订单信息，请稍等 (\(5 - passedSeconds)s)"
                        }
                    }).disposed(by: self.rx.disposeBag)
                } else {
                    self.seckillLoadLabel.isHidden = true
                    self.payButton.isHidden = true
                    self.backButton.isHidden = false
                    self.orderButton.borderColor = .x046626
                    self.orderButton.setTitleColor(.x046626, for: .normal)
                    self.orderButton.snp.updateConstraints { maker in
                        maker.centerX.equalToSuperview().offset(40)
                    }
                }
                
                self.navigationController?.setViewControllers(self.removeViewController(false), animated: false)
                
                // 是否展现月饼分享按钮
                if self.viewModel.infoModel.orderExtInfoDTO.greetings.count > 0 { // 展示分享
                    self.refreshBlessTimer()
                    self.shareBtn.isHidden = false
                }
                
            case .failure:
                if self.entranceType == .integral || self.entranceType == .integralDetail {
                    // 积分兑换失败跳转到积分订单详情页面
                    self.jumpOrderDetail()
                    return
                }
                self.customTitle = R.string.localizable.payResultTitle()
                self.statusImageView.image = R.image.ic_pay_fail()
                self.statusLabel.text = R.string.localizable.payResultFailed()
                if self.viewModel.infoModel.tradeModel == "SECKILL" {
                    self.describeLabel.text = R.string.localizable.payFailedTips()
                    if self.viewModel.infoModel.systemCancelDuration == 0 {
                        self.describeLabel.text = ""
                    } else {
                        let leftInterval = self.viewModel.infoModel.systemCancelDuration
                        // 时
                        var tempTime = leftInterval / 1000
                        let hour = tempTime / 3600
                        tempTime = tempTime % 3600
                        // 分
                        let minute = tempTime / 60
                        let leftHour = String(format: "%d小时", hour)
                        let leftMinutes = String(format: "%d分钟", minute)

                        var showString = ""
                        if hour != 0 {
                            showString = showString + leftHour
                        }
                        showString = showString + leftMinutes
                        self.describeLabel.text = "请尽快完成付款，否则订单会在\(showString)内取消"
                    }
                } else {
                    self.describeLabel.text = "请尽快完成付款，否则订单会在30分钟内取消"
                }
                self.backButton.isHidden = true
                self.payButton.isHidden = false
                self.payButton.borderColor = UIColor.xC50000
                self.payButton.setTitleColor(UIColor.xC50000, for: .normal)

                self.orderButton.borderColor = .xCCCCCC
                self.orderButton.setTitleColor(.x7A7A7A, for: .normal)
                self.orderButton.snp.updateConstraints { maker in
                    maker.centerX.equalToSuperview().offset(-40)
                }
            }
        }
    }

    // MARK: Properties UI

    lazy var blessCoverView = BlessShareTimerCoverView().then { coverView in
        coverView.closeBlock = { [weak self] () in
            guard let self = self else { return }
            coverView.isHidden = true
        }

        coverView.shareBlock = { [weak self] () in
            guard let self = self else { return }
            self.shareClick()
        }
        coverView.isHidden = true
    }

    lazy var shareBtn = NoHighlightButton().then { btn in
        btn.setImage(EFIconFontSisypheTool.imageArrowRight(color: UIColor.adapterColor("#C19152"), size: 14), for: .normal)
        btn.setTitle("分享给好友", for: .normal)
        btn.setTitleColor(UIColor.adapterColor("#D7A462"), for: .normal)
        btn.titleLabel?.font = .xRegular(14)
        btn.isHidden = true
        btn.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.shareClick()
        }).disposed(by: self.rx.disposeBag)
    }

    let statusImageView = UIImageView().then { imageView in
        imageView.image = R.image.ic_pay_waiting()
        imageView.contentMode = .scaleAspectFill
    }

    let statusLabel = UILabel().then { label in
        label.textColor = .xBlack(0.85)
        label.font = .xMedium(18)
        label.textAlignment = .center
        label.text = R.string.localizable.payResultWaiting()
    }

    let describeLabel = UILabel().then { label in
        label.textColor = .x7A7A7A
        label.font = .xRegular(14)
        label.textAlignment = .left
        label.numberOfLines = 2
        label.text = R.string.localizable.payWaitingTips()
    }

    let orderButton = QButton().then { button in
        button.borderColor = .xCCCCCC
        button.cornerRadius = 4
        button.borderWidth = 0.5
        button.titleLabel?.font = .xRegular(14)
        button.setTitle(R.string.localizable.payResultLook(), for: .normal)
        button.setTitleColor(.x7A7A7A, for: .normal)
    }

    let payButton = QButton().then { button in
        button.borderColor = UIColor.x046626
        button.cornerRadius = 4
        button.borderWidth = 0.5
        button.titleLabel?.font = .xRegular(14)
        button.setTitle(R.string.localizable.payResultReset(), for: .normal)
        button.setTitleColor(UIColor.x046626, for: .normal)
        button.isHidden = true
    }

    let backButton = QButton().then { button in
        button.borderColor = .xCCCCCC
        button.cornerRadius = 4
        button.borderWidth = 0.5
        button.titleLabel?.font = .xRegular(14)
        button.setTitle(R.string.localizable.payResultBack(), for: .normal)
        button.setTitleColor(.x7A7A7A, for: .normal)
        button.isHidden = true
    }

    lazy var seckillLoadLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "正在为您处理订单信息，请稍等 (5s)", fontColor: .x333333)
        label.textAlignment = .center
        label.numberOfLines = 0
        label.isHidden = true
    }
}
