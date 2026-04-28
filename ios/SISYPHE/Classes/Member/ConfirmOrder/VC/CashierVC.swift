//
//  CashierVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2020/9/1.
//  Copyright © 2020 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import UIKit


class CashierVC: SBaseViewController {
    var viewModel: CashierViewModel!
    /// 进入类型
    var entranceType: PayEntranceType = .cart
//    /// 返回挽留文案
//    var backInfoModel: FailedInfoItem?
    var payType: PayType = PayType.wechat {
        didSet {
            self.viewModel.payType = payType
            if payType == .noChose {
                confirmButton.si.backgroundColor(.adapterColor("#CCCCCC"), for: .normal)
            } else {
                confirmButton.si.backgroundColor(.x046626, for: .normal)
            }
        }
    }

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bindViewModel()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        QNotification.addObserver(self,
                                  selector: #selector(applicationWillEnterForeground),
                                  name: UIApplication.didBecomeActiveNotification,
                                  object: nil)
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        QNotification.removeObserver(self)
    }

    // MARK: viewLayout

    private func viewLayout() {
        customTitle = "收银台"
        view.backgroundColor = .xFAFAFA
        view.addSubview(cashierTableView)
        cashierTableView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(NavBarHeight)
        }

        view.addSubview(confirmButton)
        confirmButton.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(20)
            maker.trailing.equalToSuperview().offset(-20)
            maker.height.equalTo(44)
            maker.bottom.equalToSuperview().offset(QiPhoneX ? -40 : -20)
        }
        // 导航栏堆栈去除祝福页面
        if var viewControllers = navigationController?.viewControllers {
            if let index = viewControllers.firstIndex(where: { $0.isKind(of: BlessViewController.self) }) {
                viewControllers.remove(at: index)
                navigationController?.viewControllers = viewControllers
            }
        }
    }

    // MARK: bindViewModel

    private func bindViewModel() {
        cashierInfoView.priceLabel.attributedText = viewModel.attributedPrice

        // 支付时间倒计时
        viewModel.countDownSubject.subscribe(onNext: { [weak self] hour, minutes, seconds in
            self?.cashierInfoView.showCountDown(hour: hour, minutes: minutes, seconds: seconds)
        }).disposed(by: rx.disposeBag)

        // 支付时间倒计时结束
        viewModel.expireSubject.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            // 订单详情进入收银台，刷新订单详情页面
            self.backAction()
        }).disposed(by: rx.disposeBag)

        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .next(response):
                if let orderDetail = response as? MyOrderModel {
                    self.viewModel.orderInfo.payRemainingTime = orderDetail.orderMainInfoDTO.payRemainingTime
                    self.viewModel.orderInfo.systemCancelDuration = orderDetail.orderMainInfoDTO.systemCancelDuration
                    self.viewModel.refreshTimer()
                    var tradeAmount = 0.00
                    if self.viewModel.orderInfo.orderType == .PRE_SALE_SELF_PICKUP && orderDetail.orderMainInfoDTO.tradeModel == "RETAIL" && orderDetail.orderMainInfoDTO.preSaleType == "DEPOSIT" {
                        // 取订金应付
                        tradeAmount = orderDetail.orderMainInfoDTO.depositTotalAmount
                    } else {
                        tradeAmount = orderDetail.orderMainInfoDTO.tradeAmount
                    }
                    if tradeAmount != self.viewModel.orderInfo.tradeAmount {
                        self.viewModel.orderInfo = QOrderInfoModel.transform(from: orderDetail.orderMainInfoDTO)
                        self.viewModel.needPay = self.viewModel.orderInfo.tradeAmount > 0
                        self.cashierTableView.reloadData()
                        let alertView = CommonAlertView(title: "金额变更提示", message: "您的订单应付金额有更新，请刷新当前页面并重新支付")
                        let confirmAction = CommonAlertAction(title: "刷新") { [weak self] in
                            self?.cashierInfoView.priceLabel.attributedText = self?.viewModel.attributedPrice
                        }
                        alertView.actions = [confirmAction]
                        alertView.show()
                        QNotification.post(name: QNotificationKey.orderFresh.name, object: self.viewModel.orderInfo.orderCode)
                    }
                    return
                }

                if let prePayModel = response as? OrderPrePayModel {
                    let statusVC = PayStatusVC()
                    statusVC.viewModel.infoModel = self.viewModel.orderInfo
                    statusVC.viewModel.infoModel.orderType = self.viewModel.orderInfo.orderType
                    statusVC.viewModel.payType = self.viewModel.payType
                    statusVC.viewModel.prePayModel = prePayModel
                    statusVC.entranceType = self.entranceType
                    self.navigationController?.pushViewController(statusVC, animated: false)
                }

            default:
                break
            }
        }).disposed(by: rx.disposeBag)
    }

    // MARK: Action

    override func leftAction() {
        if !viewModel.needPay {
            backAction()
            return
        }
        viewModel.fetchFailedOrderInfo { [weak self] model in
            guard let self = self else { return }
            if let model = model, !model.copywriting.isEmpty {
                let alertView = CommonAlertView(title: model.copywriting, message: "")
                alertView.hightString = model.highlight
                let cancelAction = CommonAlertAction(title: "确认离开", type: .cancel) {
                    self.backAction()
                }
                let confirmAction = CommonAlertAction(title: "继续支付", handler: {})
                alertView.actions = [cancelAction, confirmAction]
                alertView.show()
            } else {
                let alertView = CommonAlertView(title: "确定要离开收银台？", message: "您的订单会保留一段时间，请尽快完成支付")
                let confirmAction = CommonAlertAction(title: "确认离开", type: .cancel) { [weak self] in
                    self?.backAction()
                }
                let contiueAction = CommonAlertAction(title: "继续支付")
                alertView.actions = [confirmAction, contiueAction]
                alertView.show()
            }
        }
    }

    private func backAction() {
        if entranceType == .orderDetail || entranceType == .integralDetail {
            navigationController?.popViewController(animated: true)
            return
        }

        var viewControllers = removeViewController()
        viewControllers.append(getOrderDetail())
        navigationController?.setViewControllers(viewControllers, animated: true)
    }

    // MARK: Method

    /// 根据entranceType获取需要跳转的订单详情（线上订单详情还是线下订单详情）
    /// - Returns: 线上订单详情/线下订单详情
    private func getOrderDetail() -> UIViewController {
        var orderDetailVC: UIViewController?
        if entranceType == .integral {
            let vc = IntegralOrderDetailVC()
            vc.orderNo = viewModel.orderInfo.orderCode
            orderDetailVC = vc
        } else {
            if viewModel.orderInfo.orderType == .PRE_SALE_SELF_PICKUP {
                let vc = StoreOrderDetailVC()
                vc.orderNo = viewModel.orderInfo.orderCode
                orderDetailVC = vc
            } else {
                let vc = MyOrderDetailVC()
                vc.orderNo = viewModel.orderInfo.orderCode
                orderDetailVC = vc
            }
        }
        return orderDetailVC ?? UIViewController()
    }

    private func removeViewController(_ removeSelf: Bool = true) -> [UIViewController] {
        guard var viewControllers = si.getCurrentVC()?.navigationController?.viewControllers else { return [UIViewController]() }
        viewControllers = viewControllers.filter {
            if removeSelf {
                // 收银台、 确定订单、支付状态页面出栈
                return ($0 as? PayStatusVC == nil && $0 as? ConfirmOrderVC == nil && $0 != self)

            } else {
                // 收银台、 支付状态页出栈
                return ($0 as? PayStatusVC == nil && $0 as? ConfirmOrderVC == nil)
            }
        }
        return viewControllers
    }

    // MARK: QNotification

    @objc func applicationWillEnterForeground() {
        viewModel.loadOrderDetailInfo()
    }

    // MARK: Lazy

    lazy var cashierInfoView = CashierInfoView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 130))

    lazy var cashierTableView = UITableView(frame: .zero, style: .plain).then {
        $0.separatorStyle = .none
        $0.si.tableViewDefault()
        $0.tableHeaderView = self.cashierInfoView
        $0.register(cellWithClass: CashierItemCell.self)
        $0.removeEmptyDataSet()
        $0.dataSource = self
        $0.delegate = self
    }

    lazy var confirmButton = UIButton().then {
        $0.cornerRadius = 4
        $0.titleLabel?.font = .xSemibold(14)
        $0.si.backgroundColor(.x046626, for: .normal)
        $0.setTitleColor(.white, for: .normal)
        $0.setTitle("确认付款", for: .normal)
        $0.rx.tap.throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            if self?.payType == .noChose {
                QToast(message: "请选择支付方式")
                return
            }
            self?.viewModel.loadOrderDetailInfo(willPay: true)
        }).disposed(by: self.rx.disposeBag)
    }

    // MARK: deinit

    deinit {
        QNotification.removeObserver(self)
    }
}

// MARK: UITableViewDataSource, UITableViewDelegate

extension CashierVC: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return viewModel.needPay ? viewModel.payTypeArray.count : 0
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: CashierItemCell.self)
        if indexPath.row == 0 {
            cell.topMargin = 16
        } else {
            cell.topMargin = 0
        }
        cell.selectionButton.isSelected = viewModel.payType == viewModel.payTypeArray[indexPath.row] ? true : false
        cell.iconImageView.image = viewModel.payTypeArray[indexPath.row].showImage
        cell.titleLabel.text = viewModel.payTypeArray[indexPath.row].showText
        return cell
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return indexPath.row == 0 ? 73 : 57
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        payType = viewModel.payTypeArray[indexPath.row]
        tableView.reloadData()
    }
}
