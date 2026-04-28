//
//  SIIntegralConfirmOrderVCViewController.swift
//  SISYPHE
//
//  Created by blank on 2024/7/24.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//
import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval

import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.QHeightStatus
import SiSYPHEUIKit

import RxCocoa

import UIKit

class SIIntegralConfirmOrderVC: SBaseViewController {
    public var viewModel = SIIntegralConfirmOrderViewModel()

    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
        bind()
    }

    // MARK: viewLayout

    private func viewLayout() {
        view.backgroundColor = .white
        customNavBarView.isHidden = true
        view.addSubview(customNav)
        customNav.snp.makeConstraints { make in
            make.top.equalTo(QHeightStatus)
            make.left.right.equalToSuperview()
            make.height.equalTo(SINavigationBar.height)
        }
        
        view.addSubview(limitedView)
        limitedView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(customNav.snp.bottom)
            make.height.equalTo(0)
        }

        view.addSubview(tableView)
        tableView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(limitedView.snp.bottom).offset(0)
        }

        view.addSubview(bottomBar)
        bottomBar.snp.makeConstraints { make in
            make.leading.trailing.bottom.equalToSuperview()
            make.top.equalTo(tableView.snp.bottom)
            make.height.equalTo(QHeightBottom + 76.sfit)
        }
        bottomBar.si.addTopShadow(color: UIColor.adapterColor("#808080", 0.2), shadowPathRect: CGRect(x: 0, y: -2, width: QWidthScreen, height: 8), shadowRadius: 8, shadowOpacity: 1)
    }

    // MARK: bind

    private func bind() {
        self.viewModel.limitedNoticeRelay.subscribe(onNext: { [weak self] content in
            guard let self = self else { return }
            if content.isEmpty {
                self.limitedView.snp.updateConstraints { make in
                    make.height.equalTo(0)
                }
                self.limitedView.isHidden = true
            } else {
                self.limitedView.noticeLabel.text = content
                self.limitedView.snp.updateConstraints { make in
                    make.height.equalTo(RegionLimitedView.height)
                }
                self.limitedView.isHidden = false
            }
            self.tableView.reloadData()
        }).disposed(by: self.rx.disposeBag)

//        // true不可以下单，false可以下单
//        self.viewModel.limitedRelay.subscribe(onNext: { [weak self] isExist in
//            guard let self = self else { return }
//            self.submitButton.isEnabled = !isExist
//        }).disposed(by: self.rx.disposeBag)

        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .next(response):
                if let prePayModel = response as? OrderPrePayModel {
                    var pushVc: UIViewController!
                    if let cashierViewModel = self.viewModel.cashierViewModel, cashierViewModel.needPay == false {
                        let vc = SIIntegralExchangeResultsVC()
                        vc.orderCode = cashierViewModel.orderInfo.orderCode
                        pushVc = vc
                    } else {
                        let statusVC = PayStatusVC()
                        statusVC.viewModel.infoModel = self.viewModel.cashierViewModel?.orderInfo
                        statusVC.viewModel.infoModel.orderType = self.viewModel.cashierViewModel?.orderInfo.orderType ?? .ONLINE_RETAIL
                        statusVC.viewModel.payType = self.viewModel.payType
                        statusVC.viewModel.prePayModel = prePayModel
                        statusVC.entranceType = PayEntranceType.integral
                        pushVc = statusVC
                    }
                    self.navigationController?.pushViewController(pushVc, animated: false)
                    guard var viewControllers = self.si.getCurrentVC()?.navigationController?.viewControllers, let index = viewControllers.firstIndex(of: self) else { return }
                    viewControllers.remove(at: index)
                    self.navigationController?.viewControllers = viewControllers
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.addressRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.viewModel.preCaculateAmount()
            self.tableView.reloadData()
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.calculateResult.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.tableView.reloadData()
            self.reloadBottom()
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.loadCompleteSubject.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.view.si.dismissHud()
            self.submitButton.isEnabled = !self.viewModel.limitedRelay.value
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.createOrderCompleteSubject.subscribe(onNext: { [weak self] success in
            guard let self = self else { return }
            self.view.si.dismissHud()
            if success == true {
            }
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.remarkRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.tableView.reloadSections([3], animationStyle: .none)
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.invoiceRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.tableView.reloadSections([3], animationStyle: .none)
        }).disposed(by: self.rx.disposeBag)

        self.view.si.addHud()
        self.viewModel.loadDefaultAddress()
        reloadBottom()
    }

    // MARK: Action

    private var canTouch: Bool = true
    @objc private func submitAction() {
        if canTouch == false {
            return
        }
        canTouch = false
        if viewModel.addressRelay.value.addressId == 0 {
            SIToast.makeToast("请选择收货地址", .failure, false, .viewController, nil, { [weak self] _ in
                guard let self = self else { return }
                self.canTouch = true
            })
            return
        }
        let addressPopView = SIIntegralConfirmOrderAddressPopView()
        addressPopView.payBlock = { [weak self] in
            self?.createOrder()
        }
        addressPopView.setData(model: viewModel.addressRelay.value)
        addressPopView.show()
        canTouch = true
    }

    private func createOrder() {
        self.view.si.addHud()
        self.viewModel.createOrder()
    }

    private func jumpToGoodsList() {
        let vc = SIIntegralConfirmOrderGoodsVC()
        vc.properties = viewModel.getGoodsInfoDic()
        self.navigationController?.pushViewController(vc, animated: true)
    }
    
    private func reloadBottom() {
        let calculateResult = self.viewModel.calculateResult.value
        if calculateResult.tradeAmount > 0 {
            symbolLabel.isHidden = false
            priceLabel.isHidden = false
            addImageView.isHidden = false
            priceLabel.text = "\(calculateResult.tradeAmount.priceString)"
        } else {
            symbolLabel.isHidden = true
            priceLabel.isHidden = true
            addImageView.isHidden = true
        }
        integralLabel.isHidden = calculateResult.consumeIntegralAmount > 0 ? false : true
        integralLabel.text = "\(calculateResult.consumeIntegralAmount.handlingDecimalPoints())积分"
        var count = 0
        viewModel.inputList.forEach { model in
            count = count + model.number
        }
        totalNumberLabel.text = "共\(count)件"
        totalNumberLabel.isHidden = count > 0 ? false : true
    }
    
    // MARK: Lazy

    /// 导航栏
    private lazy var customNav = SINavigationBar().then { navBar in
        navBar.title = "积分订单确认"
        navBar.titleColor = .adapterColor("#000000")
        navBar.backgroundColor = .white
        navBar.addLeftButton(barButton: leftButton) { [weak self] in
            guard let `self` = self else { return }
            /// 返回上页
            self.leftAction()
        }
    }

    /// 返回按钮
    private lazy var leftButton = SIBarButton(image: UIImage.kitIcon(.arrow_left))
    
    private lazy var tableView = UITableView(frame: .zero, style: .grouped).then { tableView in
        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.si.tableViewDefault(false)
        tableView.showsVerticalScrollIndicator = false
        tableView.tableFooterView = self.footerView
        tableView.register(cellWithClass: SIIntegralConfirmOrderAddressCell.self)
        tableView.register(cellWithClass: SIIntegralPaymentMethodCell.self)
        tableView.register(cellWithClass: SIIntegralConfirmOrderGoodsCell.self)
        tableView.register(cellWithClass: SIIntegralConfirmOrderCell.self)
        tableView.si.registerHeaderFooterClass(UITableViewHeaderFooterView.self)
        tableView.backgroundColor = .xFAFAFA
    }

    private lazy var footerView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 43)).then { view in
        let tipLabel = UILabel()
        tipLabel.textColor = .xCCCCCC
        tipLabel.font = .xRegular(12)
        tipLabel.text = "温馨提示：商品由重庆仓库统一分配后发货"
        view.addSubview(tipLabel)
        tipLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview().offset(8)
            maker.centerY.equalToSuperview().offset(-5)
        }
        let icon = UIImageView(image: R.image.ic_order_warn_gray())
        view.addSubview(icon)
        icon.snp.makeConstraints { make in
            make.width.height.equalTo(13)
            make.centerY.equalTo(tipLabel)
            make.right.equalTo(tipLabel.snp.left).offset(-3.5)
        }
    }

    private lazy var bottomBar = UIView().then { view in
        view.backgroundColor = .white
        view.addSubviews([self.submitButton, self.totalNumberLabel, self.totalAmountLabel, self.integralLabel, addImageView, symbolLabel, priceLabel])
        self.submitButton.snp.makeConstraints { make in
            make.top.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.trailing.equalToSuperview().offset(-SpacingMacro.spacing_m)
        }
        self.totalNumberLabel.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.centerY.equalTo(submitButton.snp.centerY)
         }
        self.totalAmountLabel.snp.makeConstraints { make in
            make.left.equalTo(self.totalNumberLabel.snp.right).offset(SpacingMacro.spacing_xxxs)
            make.centerY.equalTo(submitButton.snp.centerY)
        }
        self.integralLabel.snp.makeConstraints { make in
            make.left.equalTo(self.totalAmountLabel.snp.right)
            make.centerY.equalTo(submitButton.snp.centerY)
        }
        self.addImageView.snp.makeConstraints { make in
            make.left.equalTo(self.integralLabel.snp.right).offset(SpacingMacro.spacing_xxxs)
            make.centerY.equalTo(submitButton.snp.centerY)
        }
        self.symbolLabel.snp.makeConstraints { make in
            make.left.equalTo(self.addImageView.snp.right).offset(SpacingMacro.spacing_xxxs)
            make.centerY.equalTo(submitButton.snp.centerY).offset(1.sfit)
        }
        self.priceLabel.snp.makeConstraints { make in
            make.left.equalTo(self.symbolLabel.snp.right).offset(SpacingMacro.spacing_xxxs)
            make.centerY.equalTo(submitButton.snp.centerY)
        }
    }

    private lazy var totalNumberLabel = UILabel().then { label in
        label.font = .font_body_02_400()
        label.textColor = .color_text_icon_black_4
        label.text = "共1件"
    }

    private lazy var totalAmountLabel = UILabel().then { label in
        label.font = .font_body_02_400()
        label.textColor = .color_text_icon_black_1
        label.text = "合计："
    }

    private lazy var integralLabel = UILabel().then { label in
        label.font = .font_body_02_400()
        label.text = "45000积分"
        label.textColor = .color_background_brand_tertiary_6
    }

    private lazy var addImageView = UIImageView().then { view in
        view.image = UIImage(named: "integral_add")
    }

    private lazy var symbolLabel = UILabel().then { label in
        label.font = .xMedium(10.sfit)
        label.textColor = .color_background_brand_tertiary_6
        label.text = "¥"
    }

    private lazy var priceLabel = UILabel().then { label in
        label.font = .font_body_02_400()
        label.textColor = .color_background_brand_tertiary_6
        label.text = "0.00"
    }

    private lazy var submitButton: SIBoxButton = {
        let button = SIBoxButton(type: .solid, size: .L)
        button.setBorderColor(.color_background_brand_primary_6, .normal)
        button.setTitle("付款", .normal)
        button.setColor(.color_text_icon_white_1, .normal)
        button.addTarget(self, action: #selector(submitAction), for: .touchUpInside)
        button.isEnabled = false
        return button
    }()

    private lazy var invoiceView = InvoicePopView().then { view in
        view.orderCode = ""
        view.popType = .addTicket
        view.whetherNeedInvoice.accept(true)
        view.resultBlock = { [weak self] invoice, _ in
            guard let self = self else { return }
            let invoice = invoice ?? InvoiceModel()
            self.viewModel.invoiceRelay.accept(invoice)
        }
    }

    private lazy var remarkView = ConfirmOrderRemarkView().then { view in
        view.resultClosure = { [weak self] remark in
            self?.viewModel.remarkRelay.accept(remark)
        }
    }

    private let limitedView = RegionLimitedView().then { view in
        view.isHidden = true
    }
}

// MARK: UITableViewDataSource, UITableViewDelegate

extension SIIntegralConfirmOrderVC: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return self.viewModel.sectionModel.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.sectionModel[section].items.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let sectionModel = self.viewModel.sectionModel[indexPath.section]
        switch sectionModel.model {
        case .address:
            let cell = tableView.dequeueReusableCell(withClass: SIIntegralConfirmOrderAddressCell.self)
            cell.config(viewModel.addressRelay.value)
            return cell
        case .goods:
            let cell = tableView.dequeueReusableCell(withClass: SIIntegralConfirmOrderGoodsCell.self)
            cell.titleLabel.text = sectionModel.model.rawValue
            cell.goodsList = viewModel.inputList
            cell.tapHandler = {[weak self] in
                self?.jumpToGoodsList()
            }
            return cell
        case .modeOfPayment:
            let cell = tableView.dequeueReusableCell(withClass: SIIntegralPaymentMethodCell.self)
            if indexPath.row == 0 {
                cell.edges = UIEdgeInsets(top: SpacingMacro.spacing_m, left: 0, bottom: SpacingMacro.spacing_l / 2, right: 0)
            } else {
                cell.edges = UIEdgeInsets(top: SpacingMacro.spacing_l / 2, left: 0, bottom: SpacingMacro.spacing_m, right: 0)
            }
            if let payType = sectionModel.items[indexPath.row] as? PayType {
                switch payType {
                case .alipay:
                    cell.iconImageView.image = R.image.ic_pay_alipay()
                    cell.titleLabel.text = "支付宝支付"
                    cell.selectionButton.isSelected = self.viewModel.payType == .alipay ? true : false
                case .wechat:
                    cell.iconImageView.image = R.image.ic_pay_wechat()
                    cell.titleLabel.text = "微信支付"
                    cell.selectionButton.isSelected = self.viewModel.payType == .wechat ? true : false
                case .noChose:
                    /// 1.14.0秒杀订单新增的类型，此处不存在没有选择支付方式的情况
                    break
                default:
                    break
                }
            }
            return cell
        case .info:
            let cell = tableView.dequeueReusableCell(withClass: SIIntegralConfirmOrderCell.self)
            if let type = sectionModel.items[indexPath.row] as? IntegralConfirmOrdeRowType {
                var string = ""
                if type == .invoice {
                    if self.viewModel.invoiceRelay.value.buyerProperty != .none {
                        string = self.viewModel.invoiceRelay.value.buyerName
                    }
                } else if type == .remark {
                    if !self.viewModel.remarkRelay.value.isEmpty {
                        string = self.viewModel.remarkRelay.value
                    }
                }
                cell.model = (viewModel.calculateResult.value, type, string)
            }
            return cell
        }
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        return UITableView.automaticDimension
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if self.viewModel.sectionModel[section].items.count > 0 {
            if section == 0 && !self.viewModel.limitedNoticeRelay.value.isEmpty {
                return CGFloat.leastNonzeroMagnitude
            }
            return SpacingMacro.spacing_xs
        } else {
            return CGFloat.leastNonzeroMagnitude
        }
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return CGFloat.leastNonzeroMagnitude
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let header = tableView.dequeueReusableHeaderFooterView(withClass: UITableViewHeaderFooterView.self)
        header.contentView.backgroundColor = .xFAFAFA
        return header
    }

    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return nil
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let sectionModel = self.viewModel.sectionModel[indexPath.section]
        switch sectionModel.model {
        case .address:
            let address = self.viewModel.addressRelay.value
            if address.addressId > 0 {
                let addressListVC = QAddressListVC()
                addressListVC.needsSelection = true
                addressListVC.viewModel.addressModel.accept(address)
                addressListVC.result = { [weak self] selectedAddress in
                    guard let self = self else { return }
                    self.view.si.addHud()
                    self.submitButton.isEnabled = false
                    self.viewModel.addressRelay.accept(selectedAddress ?? QAddressModel())
                }
                self.navigationController?.pushViewController(addressListVC, animated: true)
            } else {
                let addressVC = QAddressVC()
                addressVC.isAddAction = true
                addressVC.result = { [weak self] newlyAddress in
                    guard let self = self, let newlyAddress = newlyAddress else { return }
                    self.viewModel.addressRelay.accept(newlyAddress)
                }
                self.navigationController?.pushViewController(addressVC, animated: true)
            }
        case .goods:
            self.jumpToGoodsList()
        case .modeOfPayment:
            if let payType = sectionModel.items[indexPath.row] as? PayType {
                self.viewModel.payType = payType
                self.viewModel.sectionModel.enumerated().forEach({ _, sectionModel in
                    if sectionModel.model == .modeOfPayment {
                        self.tableView.reloadSections([1], animationStyle: .none)
                    }
                })
            }
        case .info:
            if let type = sectionModel.items[indexPath.row] as? IntegralConfirmOrdeRowType {
                switch type {
                case .invoice:
                    invoiceView.show()
                case .remark:
                    remarkView.show()
                case .integral,
                     .freight,
                     .price:
                    break
                }
            }
        }
    }
}
