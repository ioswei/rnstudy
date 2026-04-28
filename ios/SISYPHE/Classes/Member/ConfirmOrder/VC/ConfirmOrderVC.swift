//
//  ConfirmOrderVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import UIKit
import RxCocoa
import SnapKit
import SwifterSwift
import Then


class ConfirmOrderVC: SBaseViewController {
    
    lazy var tableView = UITableView(frame: .zero, style: .grouped).then { tableView in

        tableView.delegate = self
        tableView.dataSource = self
        tableView.separatorStyle = .none
        tableView.si.tableViewDefault(false)
        tableView.showsVerticalScrollIndicator = false
        tableView.tableHeaderView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 4))
        tableView.tableFooterView = self.footerView
        tableView.register(cellWithClass: ConfirmOrderAddressCell.self)
        tableView.register(cellWithClass: ConfirmOrderGoodsCell.self)
        tableView.register(cellWithClass: ConfirmOrderInvoiceCell.self)
        tableView.register(cellWithClass: ConfirmOrderAmountCell.self)
        tableView.register(cellWithClass: ComfirmOrderRedemptionCell.self)
        tableView.register(cellWithClass: CashierItemCell.self)
        tableView.register(cellWithClass: ConfirmOrderDiscountDetailsCell.self)
        tableView.backgroundColor = .xFAFAFA

    }

    lazy var footerView = UIView(frame: CGRect(x: 0, y: 0, width: QWidthScreen, height: 43)).then { view in
        let tipLabel = UILabel()
        tipLabel.textColor = .xCCCCCC
        tipLabel.font = .xRegular(12)
        tipLabel.text = "温馨提示：商品由重庆仓库统一分配后发货"
        view.addSubview(tipLabel)
        tipLabel.snp.makeConstraints { maker in
            maker.centerX.equalToSuperview().offset(8)
            maker.centerY.equalToSuperview().offset(-5)
        }
        let icon = UIImageView.init(image: R.image.ic_order_warn_gray())
        view.addSubview(icon)
        icon.snp.makeConstraints { make in
            make.width.height.equalTo(13)
            make.centerY.equalTo(tipLabel)
            make.right.equalTo(tipLabel.snp.left).offset(-3.5)
        }
    }

    lazy var bottomBar = UIView().then { view in
        view.backgroundColor = .white
        view.addSubviews([self.submitButton, self.totalAmountLabel, self.totalFeeLabel])
        self.submitButton.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 88, height: 44))
            maker.top.equalToSuperview().offset(8)
            maker.trailing.equalToSuperview().offset(-16)
        }
        self.totalAmountLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalToSuperview().offset(10)
        }
        self.totalFeeLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.totalAmountLabel)
            maker.top.equalTo(self.totalAmountLabel.snp.bottom)
        }
    }

    lazy var totalAmountLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.text = ""
    }

    lazy var totalFeeLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .xC50000
    }

    lazy var submitButton = UIButton().then { button in
        button.si.backgroundColor(UIColor.x046626, for: .normal)
        button.cornerRadius = 4
        button.titleLabel?.font = .xSemibold(14)
        button.setTitleColor(.white, for: .normal)
        button.setTitle("付款", for: .normal)
        button.rx.tap.throttle(RxTimeInterval.milliseconds(500), scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                if AuthShield.behaviors.contains(.order) {
                    QToast(message: "当前账号已被禁止下单")
                    return
                }
                self.viewModel.createOrder()
            }).disposed(by: self.rx.disposeBag)
    }
    
    lazy var invoiceView = InvoicePopView().then { view in
        view.orderCode = ""
        view.popType = .addTicket
        view.whetherNeedInvoice.accept(true)
        view.resultBlock = { [weak self] invoice, _ in
            guard let self = self else { return }
            let invoice = invoice ?? InvoiceModel()
            self.viewModel.invoiceRelay.accept(invoice)
        }
    }
    
    lazy var remarkView = ConfirmOrderRemarkView().then { view in
        view.resultClosure = { [weak self] remark in
            self?.viewModel.remarkRelay.accept(remark)
        }
    }
    
    let limitedView = RegionLimitedView().then { view in
        view.isHidden = true
    }
    
    var source = ConfirmOrderSource.cart {
        didSet {
            self.viewModel.source = self.source
        }
    }
    
    let viewModel = ConfirmOrderViewModel()

    var receiveVouchersView: ConfirmOrderReceiveVouchersView = ConfirmOrderReceiveVouchersView().then {
        $0.linkPage = .dailyTopic
    }
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = R.string.localizable.orderConfirmNavigationTitle()
        self.view.addSubview(self.limitedView)
        self.limitedView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.top.equalTo(self.customNavBarView.snp.bottom)
            make.height.equalTo(0)
        }
        self.view.addSubview(self.tableView)
        self.tableView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.limitedView.snp.bottom)
            maker.bottom.equalTo(-(QHeightBottom + 60))
        }

        self.view.addSubview(self.bottomBar)
        self.bottomBar.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.height.equalTo(QHeightBottom + 60)
        }
        self.bottomBar.si.addTopShadow(color: UIColor.adapterColor("#808080", 0.2), shadowPathRect: CGRect(x: 0, y: -2, width: QWidthScreen, height: 8), shadowRadius: 8, shadowOpacity: 1)

        QNotification.addObserver(self, selector: #selector(changeSwapCount(_:)), name: QNotificationKey.sureSwapChangeCount.name, object: nil)
        
        self.bind()
    }

    func bind() {
        
        self.viewModel.addressRelay.skip(1).subscribe(onNext: { [weak self] address in
            guard let self = self else { return }
            if address.addressId > 0 {
                let confirmAddress = OrderConfirmAdressModel.createFrom(addressModel: address)
                self.viewModel.calculatorInput.orderConsigneeInfo = confirmAddress
            } else {
                self.viewModel.calculatorInput.orderConsigneeInfo = nil
            }
            self.updatePrice()
            self.reloadSectionWithType(type: ConfirmOrderSectionType.address)

        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.invoiceRelay.skip(1).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.reloadSectionWithType(type: ConfirmOrderSectionType.invoice)
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.calculateResult.skip(2).subscribe(onNext: { [weak self] result in
            guard let self = self else { return }
            self.updateTotalAmount(count: result.totalCountContainSingleReachGift, price: result.tradeAmount)
            self.updateTotalFee(price: result.totalDiscountAmount)
//            self.tableView.reloadSections(IndexSet([1, 2, 3, 4]), with: .none)
            ///防止顺手买 刷新时 左右横跳 替换刷新方式为reloaddata
            self.tableView.reloadData()
            self.receiveVouchersView.vouchers = result.couponDetail
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case .next(let response):
                if let prePayModel = response as? OrderPrePayModel {
                    let statusVC = PayStatusVC()
                    statusVC.viewModel.infoModel = self.viewModel.cashierViewModel?.orderInfo
                    statusVC.viewModel.infoModel.orderType =  self.viewModel.cashierViewModel?.orderInfo.orderType ?? .ONLINE_RETAIL
                    statusVC.viewModel.payType = self.viewModel.payType
                    statusVC.viewModel.prePayModel = prePayModel
                    statusVC.entranceType = PayEntranceType.cart
                    self.navigationController?.pushViewController(statusVC, animated: false)
                    guard var viewControllers = self.si.getCurrentVC()?.navigationController?.viewControllers ,let index = viewControllers.firstIndex(of: self) else { return }
                    viewControllers.remove(at: index)
                    self.navigationController?.viewControllers = viewControllers
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)
        
//        #warning("锚点定位-待后台确认后实现")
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
        }).disposed(by: self.rx.disposeBag)
        
        // true不可以下单，false可以下单
        self.viewModel.limitedRelay.subscribe(onNext: { [weak self] isExist in
            guard let self = self else { return }
            self.submitButton.isEnabled = !isExist
        }).disposed(by: self.rx.disposeBag)
        
        
        self.viewModel.remarkRelay.skip(1).subscribe(onNext: { [weak self] remark in
            guard let self = self else { return }
            self.reloadSectionWithType(type: ConfirmOrderSectionType.remark)
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.calculateErrorObject.subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            //计价失败返回上一个页面
            self.navigationController?.popViewController()
            self.receiveVouchersView.removeFromSuperview()
        }).disposed(by: self.rx.disposeBag)
        
        self.viewModel.refreshObject.subscribe(onNext: {[weak self] _ in
            self?.view.dismissHud()
        }).disposed(by: self.rx.disposeBag)
        
        self.view.addHud()

        if self.viewModel.addressRelay.value.addressId == 0 {
            self.viewModel.loadDefaultAddress()
        } else {
            let address = self.viewModel.addressRelay.value
            if address.addressId > 0 {
                let confirmAddress = OrderConfirmAdressModel.createFrom(addressModel: address)
                self.viewModel.calculatorInput.orderConsigneeInfo = confirmAddress
            } else {
                self.viewModel.calculatorInput.orderConsigneeInfo = nil
            }
            self.updatePrice()
            self.reloadSectionWithType(type: ConfirmOrderSectionType.address)
        }
    }
    
    private func reloadSectionWithType(type: ConfirmOrderSectionType) {
        self.viewModel.sectionModel.enumerated().forEach({ index, sectionModel in
            if sectionModel.model == type {
                self.tableView.reloadRows(at: [IndexPath(row: 0, section: index)], with: .automatic)
                return
            }
        })
    }
    
    /// 营销换购选择 请求
    @objc func changeSwapCount(_ noti: Notification) {
        let skuDic = noti.object as? Dictionary<String, Any>
        let skuModel = ReplacementChoiceGoodModel()
        skuModel.skuCode = skuDic?["skuCode"] as! String
        skuModel.activityCode = skuDic?["activityCode"] as! String
        skuModel.quantity = skuDic?["quantity"] as! Int
        var choiceGoods = self.viewModel.calculatorInput.replacementChoiceGood ?? [ReplacementChoiceGoodModel]()
        choiceGoods = choiceGoods.filter({$0.skuCode != skuModel.skuCode})
        choiceGoods.append(skuModel)
        choiceGoods.removeAll(where: { $0.quantity == 0 })
        self.viewModel.calculatorInput.replacementChoiceGood = choiceGoods
        updatePrice()
    }
    
    /// 更新计价数据
    func updatePrice() {
        self.viewModel.preCaculateAmount()
    }
    
    /// 更新底部价格和总价显示
    /// - Parameters:
    ///   - count: 总件数
    ///   - price: 价格
    private func updateTotalAmount(count: Int, price: String) {
        let attributedAmount = NSMutableAttributedString()
        let count = NSAttributedString(string: "共\(count)件",
                                       attributes: [.foregroundColor: UIColor.adapterColor("#999999"),
                                                   .font: UIFont.xRegular(14)])
        let priceTitle = NSAttributedString(string: " 合计：",
                                      attributes: [.foregroundColor: UIColor.black,
                                                   .font: UIFont.xMedium(14)])
        let other = NSAttributedString(string: "¥ ",
                                      attributes: [.foregroundColor: UIColor.black,
                                                   .font: UIFont.sBold12])
        let price = NSAttributedString(string: "\((price.double() ?? 0).priceString)",
                                      attributes: [.foregroundColor: UIColor.black,
                                                   .font: UIFont.sBold18])
        attributedAmount.append(count)
        attributedAmount.append(priceTitle)
        attributedAmount.append(other)
        attributedAmount.append(price)
        
        self.totalAmountLabel.attributedText = attributedAmount
    }
    
    /// 更新底部优惠金额
    /// - Parameter price: 优惠金额
    private func updateTotalFee(price: String) {
        if price.isEmpty || price.double() == 0.0 {
            self.totalFeeLabel.text = ""
            return
        }
        let attributedAmount = NSMutableAttributedString()
        let title = NSAttributedString(string: "已优惠：",
                                       attributes: [.foregroundColor: UIColor.xC50000,
                                                   .font: UIFont.xRegular(12)])
        let other = NSAttributedString(string: "¥ ",
                                      attributes: [.foregroundColor: UIColor.xC50000,
                                                   .font: UIFont.xRegular(10)])
        let price = NSAttributedString(string: "\((price.double() ?? 0).priceString)",
                                      attributes: [.foregroundColor: UIColor.xC50000,
                                                   .font: UIFont.xRegular(12)])
        attributedAmount.append(title)
        attributedAmount.append(other)
        attributedAmount.append(price)
        
        self.totalFeeLabel.attributedText = attributedAmount
    }
    
    deinit {
        QNotification.removeObserver(self)
    }
    
}

extension ConfirmOrderVC: UITableViewDataSource, UITableViewDelegate {

    func numberOfSections(in tableView: UITableView) -> Int {
        return self.viewModel.sectionModel.count
    }

    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return self.viewModel.sectionModel[section].items.count
    }

    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let sectionModel =  self.viewModel.sectionModel[indexPath.section]

        switch  sectionModel.model {
        case .address:
            let cell = tableView.dequeueReusableCell(withClass: ConfirmOrderAddressCell.self)
            cell.config(self.viewModel.addressRelay.value)
            return cell
        case .goods:
            let cell = tableView.dequeueReusableCell(withClass: ConfirmOrderGoodsCell.self)
            let result = self.viewModel.calculateResult.value
            cell.titleLabel.text = sectionModel.model.rawValue
            cell.type = .normal
            cell.goodsList = result.normalGoodsList + result.redeemGoodsList
            return cell
        case .gifts:
            let cell = tableView.dequeueReusableCell(withClass: ConfirmOrderGoodsCell.self)
            let result = self.viewModel.calculateResult.value
            cell.titleLabel.text = sectionModel.model.rawValue
            cell.type = .gift
            cell.goodsList = result.giftGoodsList + result.singleReachGiftProductList
            return cell
        case .redemption:
            let cell = tableView.dequeueReusableCell(withClass: ComfirmOrderRedemptionCell.self)
            cell.replacementGoods = self.viewModel.calculateResult.value.replacementGoods ?? [ReplacementGoodsModel]()
            return cell
        case .invoice:
            let cell = tableView.dequeueReusableCell(withClass: ConfirmOrderInvoiceCell.self)
            cell.separator.isHidden = false
            cell.titleLabel.text = sectionModel.model.rawValue
            let invoice = self.viewModel.invoiceRelay.value
            if invoice.buyerProperty == .none {
                cell.stateLabel.textColor = .x7A7A7A
                cell.stateLabel.text = R.string.localizable.invoiceNone()
            } else {
                cell.stateLabel.textColor = .black
                cell.stateLabel.text = invoice.buyerName
            }
            return cell
        case .remark:
            let cell = tableView.dequeueReusableCell(withClass: ConfirmOrderInvoiceCell.self)
            cell.separator.isHidden = true
            cell.titleLabel.text = sectionModel.model.rawValue
            if self.viewModel.remarkRelay.value.isEmpty {
                cell.stateLabel.textColor = .x7A7A7A
                cell.stateLabel.text = R.string.localizable.orderRemarkNone()
            } else {
                cell.stateLabel.textColor = .black
                cell.stateLabel.text = self.viewModel.remarkRelay.value
            }
            return cell
        case .price:
            let sectionModel =  self.viewModel.sectionModel[indexPath.section]
            guard let rowModel:ConfirmOrderPriceModel = sectionModel.items[indexPath.row] as? ConfirmOrderPriceModel else { return UITableViewCell() }
            if rowModel.type == .discountDetails {
                let cell = self.tableView.dequeueReusableCell(withClass: ConfirmOrderDiscountDetailsCell.self)
                return cell
            }
            let cell = self.tableView.dequeueReusableCell(withClass: ConfirmOrderAmountCell.self)
            cell.showDataWith(data: self.viewModel.calculateResult.value, rowTypeModel: rowModel)
            return cell
        case .modeOfPayment:
            let cell = tableView.dequeueReusableCell(withClass: CashierItemCell.self)
            if let payType =  sectionModel.items[indexPath.row] as? PayType {
                switch payType {
                case .alipay:
                    cell.topMargin = 0
                    cell.iconImageView.image = R.image.ic_pay_alipay()
                    cell.titleLabel.text = "支付宝支付"
                    cell.selectionButton.isSelected = self.viewModel.payType == .alipay ? true : false
                case .wechat:
                    cell.topMargin = 16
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
        }
        
    }

    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        let sectionModel =  self.viewModel.sectionModel[indexPath.section]
        
        switch sectionModel.model {
        case .address:
            return UITableView.automaticDimension
        case .goods:
            return UITableView.automaticDimension
        case .gifts:
            return UITableView.automaticDimension
        case .redemption:
            return UITableView.automaticDimension
        case .invoice:
            return ConfirmOrderInvoiceCell.height
        case .remark:
            return ConfirmOrderInvoiceCell.height
        case .price:
            return UITableView.automaticDimension
        case .modeOfPayment:
            return 48
        }
    }

    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        let sectionModel =  self.viewModel.sectionModel[section]
        if sectionModel.model == ConfirmOrderSectionType.remark || sectionModel.model == ConfirmOrderSectionType.gifts  {
            return 0.01
        }
        return 4.0
    }

    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        let sectionModel =  self.viewModel.sectionModel[section]
        if sectionModel.model == ConfirmOrderSectionType.invoice {
            return 0.01
        }
        if self.viewModel.calculateResult.value.giftGoodsList.count > 0 &&  sectionModel.model == ConfirmOrderSectionType.goods {
            return 0.01
        }
        return 4.0
    }

    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        return UIView()
    }

    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return UIView()
    }

    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let sectionModel =  self.viewModel.sectionModel[indexPath.section]
        switch sectionModel.model {
        case .address:
            let address = self.viewModel.addressRelay.value
            if address.addressId > 0 {
                let addressListVC = QAddressListVC()
                addressListVC.needsSelection = true
                addressListVC.viewModel.addressModel.accept(address)
                addressListVC.result = { [weak self] selectedAddress in
                    guard let self = self else { return }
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
            let itemListVC = CartItemListVC()
            let result = self.viewModel.calculateResult.value
            itemListVC.source = .normal
            itemListVC.normalList = result.normalGoodsList
            itemListVC.redeemList = result.redeemGoodsList
            self.navigationController?.pushViewController(itemListVC, animated: true)
        case .gifts:
            let itemListVC = CartItemListVC()
            let result = self.viewModel.calculateResult.value
            itemListVC.source = .gift
            itemListVC.giftList = result.giftGoodsList + result.singleReachGiftProductList
            self.navigationController?.pushViewController(itemListVC, animated: true)
        case .redemption:
            break
        case .invoice:
            self.invoiceView.show()
        case .remark:
            self.remarkView.show()
        case .price:
            let result = self.viewModel.calculateResult.value
            guard let rowModel:ConfirmOrderPriceModel = sectionModel.items[indexPath.row] as? ConfirmOrderPriceModel else { return }
            switch rowModel.type {
            case .group://组合
                let discountView = ConfirmOrderDiscountView()
                discountView.linkPage = .dailyTopic
                discountView.showData(dataArray: result.comboDiscountInfos, discountAmount: result.comboTotalDiscountAmount, title: rowModel.type.rawValue)
                discountView.show()
            case .productDiscountAmount://优惠金额
                let discountView = ConfirmOrderDiscountView()
                discountView.linkPage = .dailyTopic
                discountView.showData(dataArray: result.discountGoodsDetailList, discountAmount: result.activityTotalDiscountAmount, title: rowModel.type.rawValue)
                discountView.show()
            case .couponUse://优惠券
                self.receiveVouchersView.vouchers = result.couponDetail
                self.receiveVouchersView.show()
                self.receiveVouchersView.dismissBlock = { [weak self] (isConfirm) in
                    guard let self = self else { return }
                    if !isConfirm {
                        self.viewModel.preCouponsCaculateAmount(selectedCoupons: result.userCoupons)
                    }
                }
                self.receiveVouchersView.refreshActivityBlock = { [weak self] coupons in
                    guard let self = self else { return }
                    let selectedCoupons = coupons.filter({ $0.check == true})
                    self.viewModel.preCouponsCaculateAmount(selectedCoupons: selectedCoupons)
                }
                result.userCoupons = result.couponDetail.filter({($0.check == true)})
            case .tradeFreightDiscountAmount://运费优惠
                let discountView = ConfirmOrderDiscountView()
                discountView.linkPage = .dailyTopic
                discountView.showData(dataArray: result.freightDiscountDetailList, discountAmount: result.freightDiscountAmount, title: rowModel.type.rawValue)
                discountView.show()
            default:
                break
            }
        case .modeOfPayment:
            if let payType =  sectionModel.items[indexPath.row] as? PayType {
                self.viewModel.payType = payType
                self.viewModel.sectionModel.enumerated().forEach({ index, sectionModel in
                    if sectionModel.model == .modeOfPayment {
                        self.tableView.reloadSections(IndexSet([index]), with: .none)
                    }
                })
            }
        }
    }
}
