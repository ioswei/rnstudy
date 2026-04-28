//
//  CartVC.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/14.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import var SiSYPHEBase.NavBarHeight
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightTabbar
import let SiSYPHEBase.QNotification
import SiSYPHEUIKit
import UIKit

class CartVC: SBaseViewController {
    var showTabBar: Bool = false

    private var isFirstRequst = true
    private var isRequstAll = false

    let viewModel = CartViewModel()

    /// 购物车是否滚动到顶部
    static var cartFlag = false

    override func viewDidLoad() {
        super.viewDidLoad()
        
        QNotification.addObserver(forName: SiSYPHEAuth.UserCenterNotificationKey.userLogin.name, object: nil, queue: OperationQueue.main) { [weak self] _ in
            guard let self = self else { return }
            self.isRequstAll = true
        }
        viewLayout()
        bind()
    }

    override func viewWillAppear(_ animated: Bool) {
        super.viewWillAppear(animated)
        if  self.viewModel.cartModel.activeList.count <= 0 {
            self.editButton.isSelected = false
        }
        if Self.cartFlag {
            self.collectionView.safeScrollToItem(at: IndexPath(item: 0, section: 0),
                                                 at: .top, animated: false)
            Self.cartFlag = false
        }

        if isRequstAll {
            self.collectionView.safeScrollToItem(at: IndexPath(item: 0, section: 0),
                                                 at: .top, animated: false)
            self.view.si.addHud()
            viewModel.firstRequest()
        } else {
            if !isFirstRequst {
                self.viewModel.refreshData()
            }
        }
        isRequstAll = false
        isFirstRequst = false
        Tracker.track(event: "CartPageView")
    }

    override func viewWillDisappear(_ animated: Bool) {
        super.viewWillDisappear(animated)
        self.mostDiscountView.closeBlock?()
    }

    // MARK: - viewLayout

    private func viewLayout() {
        self.view.backgroundColor = .xFAFAFA

        let count = CartCountRefreshManager.instance.cartCountVariable.value
        self.customTitle = count == 0 ? "购物车" : "购物车(\(count))"
        self.customNavBarView.addSubview(self.editButton)
        self.editButton.snp.makeConstraints { maker in
            maker.bottom.equalToSuperview()
            maker.right.equalTo(-16)
            maker.size.equalTo(CGSize(width: 28, height: 44))
        }
        self.editButton.si.setEnlargeEdge(top: 0, bottom: 0, left: 7, right: 16)

        self.view.addSubviews([self.contentView, self.freightBar, addressView, self.cartToolBar])
        addressView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(NavBarHeight)
        }

        customNavBarView.leftButtonHidden = showTabBar

        self.cartToolBar.snp.makeConstraints { maker in
            if showTabBar {
                maker.bottom.equalTo(-(QHeightBottom + QHeightTabbar))
                maker.height.equalTo(62)
            } else {
                maker.bottom.equalToSuperview()
                maker.height.equalTo(CartToolBar.height)
            }
            maker.leading.trailing.equalToSuperview()
        }
        self.freightBar.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.height.equalTo(28)
            maker.bottom.equalTo(self.cartToolBar.snp.top)
        }
        self.contentView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.addressView.snp.bottom)
            maker.bottom.equalTo(self.cartToolBar.snp.top)
        }
        self.view.addSubview(self.bubbleView)
        self.bubbleView.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(12)
            maker.bottom.equalTo(self.cartToolBar.snp.top).offset(14)
            maker.size.equalTo(CGSize(width: 234, height: 77))
        }

        self.collectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel.refreshData()
        }

        self.collectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel.loadSystemRecommendGoods().subscribe(onNext: {
                _ in
            }).disposed(by: rx.disposeBag)
        }

        self.collectionView.emptyView.backgroundColor = self.collectionView.backgroundColor
        self.collectionView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.viewModel.refreshData()
        }
        
        self.cartToolBar.discountButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), latest: true, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                if self.discountComponent.displayed {
                    self.discountComponent.dismiss()
                } else {
                    self.discountComponent.calculator = self.viewModel.cartModel.calculator
                    self.discountComponent.show(in: self.view, belowSubview: self.cartToolBar)
                }
            }).disposed(by: self.rx.disposeBag)

        self.cartToolBar.allButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                var skus = [CartSku]()
                let activities = self.viewModel.cartModel.activities
                activities.forEach { activity in
                    skus.append(contentsOf: activity.cartSkus.filter({ !$0.isExpire && $0.stockAmount > 0 }))
                }
                if !skus.isEmpty {
                    self.viewModel.updateCheckBox(for: skus, selected: !self.cartToolBar.allButton.isSelected)
                }
            }).disposed(by: self.rx.disposeBag)

        self.cartToolBar.settlementButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                self.view.si.addHud()
                if self.viewModel.cartModel.bastActivity.couponHadGet == 2 { // 领取最优解优惠劵
                    QNetworking.request(BookDetailApi.tipReceiveActivitycoupon(parameters: ["activityCode": self.viewModel.cartModel.bastActivity.bastCouponCodes]).mapi) { model in
                        if model.code == .success {
                            QToast(message: "已成功为您领取优惠券")
                            self.goSettlement()
                        } else {
                            self.view.si.dismissHud()
                            QToast(message: model.message ?? "领取优惠券失败")
                        }
                    }
                } else {
                    self.goSettlement()
                }

            }).disposed(by: self.rx.disposeBag)

        self.cartToolBar.deleteButton.rx.tap
            .throttle(RxTimeInterval.milliseconds(500), scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] _ in
                guard let self = self else { return }
                let activities = self.viewModel.cartModel.activities
                var cartIds = [String]()
                var skuIds = [String]()
                activities.forEach { activity in
                    let primaryIds = activity.cartSkus.filter({ $0.chooseStatus == 1 }).map({ $0.cartId })
                    let skus = activity.cartSkus.filter({ $0.chooseStatus == 1 }).map({ $0.skuId })
                    cartIds.append(contentsOf: primaryIds)
                    skuIds.append(contentsOf: skus)
                    if !primaryIds.isEmpty {
                        if activity.activityCategory == .EXCHANGE_PURCHASE {
                            cartIds.append(contentsOf: activity.redeemCartSkus.map({ $0.cartId }))
                            skuIds.append(contentsOf: activity.redeemCartSkus.map({ $0.skuId }))
                        } else if activity.activityCategory == .REACH_GIFT ||
                            activity.activityCategory == .EACH_REACH_GIFT {
                            // cartIds.append(contentsOf: activity.giftCartSkus.map({ $0.cartId }))
                            // skuIds.append(contentsOf: activity.redeemCartSkus.map({ $0.skuId }))
                        }
                    }
                }
                if cartIds.isEmpty {
                    QToast(message: "请先选择商品吧")
                    return
                }

                let message = "确认将\(cartIds.count)个商品删除？"
                let alertController = CommonAlertView(title: message, message: nil)
                let cancelAction = CommonAlertAction(title: "再想想", type: .cancel)
                let confirmAction = CommonAlertAction(title: "确认") {
                    self.viewModel.delete(by: cartIds, whithSkus: skuIds)
                }
                alertController.actions = [cancelAction, confirmAction]
                alertController.show()
            }).disposed(by: self.rx.disposeBag)
    }

    // MARK: - bind

    private func bind() {
        /// 购物车
        CartCountRefreshManager.instance.cartCountVariable.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            self.customTitle = "购物车(\(count))"
        }).disposed(by: rx.disposeBag)

        self.viewModel.loadDataCompletedSubject.subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            self.view.si.dismissHud()
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .refresh(sender):
                if self.viewModel.showNetworkState == .success {
                    self.collectionView.si.reloadData(.empty, R.image.no_shopOrderList(), "购物车是空的，再去逛逛吧")
                } else if self.viewModel.showNetworkState == .netLost {
                    self.collectionView.si.reloadData(.lost)
                } else {
                    self.collectionView.si.reloadData(.faild)
                }
                let cartCount = self.viewModel.cartModel.activities.count + self.viewModel.cartModel.invalidList.count
                self.editButton.isHidden = !(cartCount > 0)
                if cartCount <= 0 {
                    self.cartToolBar.isEditing = false
                }
                /// 运费相关
                if self.viewModel.cartModel.freightTips.isEmpty {
                    self.freightBar.isHidden = true
                } else {
                    self.freightBar.isHidden = false
                    self.freightTitleLabel.text = self.viewModel.cartModel.freightTips
                }

                if let section = sender as? Int, section == 0 {
                    self.updatePriceAndDiscount()
                    var existValidSku = false
                    let activities = self.viewModel.cartModel.activities
                    for activity in activities {
                        for sku in activity.cartSkus {
                            if !sku.isExpire && sku.stockAmount > 0 {
                                existValidSku = true
                                break
                            }
                        }
                        if existValidSku {
                            break
                        }
                    }
                    if !existValidSku {
                        DispatchQueue.main.async {
                            self.collectionView.safeScrollToItem(at: IndexPath(item: 0, section: 0),
                                                                 at: .top, animated: false)
                        }
                    }
                }
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.mostDiscountRelay.skip(1).subscribe(onNext: { [weak self] isRferesh in
            guard let self = self else { return }
            if isRferesh {
                self.handleMostDiscount()
            }
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.refreshStatus.asDriver().drive(onNext: { [weak self] status in
            guard let self = self else { return }
            switch status {
            case .endHeaderRefresh:
                self.collectionView.mj_header?.endRefreshing()
            case .endFooterRefresh:
                self.collectionView.mj_footer?.endRefreshing()
            case .noMoreData:
                self.collectionView.mj_footer?.endRefreshingWithNoMoreData()
            case .none:
                self.collectionView.si.reloadData(.empty, R.image.no_shopOrderList(), "购物车是空的，再去逛逛吧")
            default:
                break
            }
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.anchorRelay.skip(1).subscribe(onNext: { [weak self] cartId in
            guard let self = self else { return }
            DispatchQueue.global(qos: .userInteractive).async {
                let activities = self.viewModel.cartModel.activities
                let index = activities.firstIndex { activity in
                    activity.cartSkus.contains(where: { $0.cartId == cartId })
                }
                guard let activityItem = index,
                      let skuRow = activities[activityItem].cartSkus.firstIndex(where: { $0.cartId == cartId })
                else { return }
                let activityIndexPath = IndexPath(item: activityItem, section: 0)
                let skuIndexPath = IndexPath(row: skuRow, section: 0)
                DispatchQueue.main.async {
                    if let activityCell = self.collectionView.cellForItem(at: activityIndexPath) as? PromotionGroupCell {
                        if let skuCell = activityCell.primaryTableView.cellForRow(at: skuIndexPath) {
                            let rect = activityCell.primaryTableView.convert(skuCell.frame, to: self.contentView)
                            if self.contentView.frame.intersects(rect) {
                                return
                            }
                        }
                    }
                    self.scrollToCartSku(activityIndexPath: activityIndexPath, skuIndexPath: skuIndexPath)
                }
            }
        }).disposed(by: self.rx.disposeBag)

        self.viewModel.addressRelay.skip(1).subscribe(onNext: { [weak self] address in
            guard let self = self else { return }
            self.setCurrentAddress(address: address, isRefresh: false)
        }).disposed(by: self.rx.disposeBag)

        self.view.si.addHud()
        viewModel.firstRequest()
    }

    // MARK: - Action

    public func refresh() {
        self.collectionView.si.autoHeaderFresh()
    }

    /// 点击地址区域
    @objc private func choseAddressClick() {
        addressPopView.show()
    }

    @objc private func editingChanged(_ sender: UIButton) {
        sender.isSelected = !sender.isSelected
        if sender.isSelected {
            self.bubbleView.close()
            self.updateToolBarWhileEditing()
        } else {
            self.updatePriceAndDiscount()
        }
        self.cartToolBar.isEditing = sender.isSelected
        self.collectionView.si.reloadData(.empty, R.image.no_shopOrderList(), "购物车是空的，再去逛逛吧")
    }

    // MARK: - Method

    private func setCurrentAddress(address: QAddressModel, isRefresh: Bool = false) {
        let allAddress = address.allAddress
        if allAddress.isEmpty {
            self.addressView.titleLabel.text = "配送至：请点击选择地址"
            self.view.si.dismissHud()
            return
        }
        self.addressView.titleLabel.text = "配送至：\(address.allAddress)"
        self.addressPopView.viewModel.addressModel.accept(address)
        self.viewModel.selAddressModel = address
        if isRefresh {
            self.viewModel.reloadCartGoodsData().subscribe(onNext: {
                _ in
            }).disposed(by: rx.disposeBag)
        }
    }

    private func goSettlement() {
        self.viewModel.reloadCartGoodsData(mostDiscountRefresh: false).subscribe(onNext: {[weak self] _ in
            guard let self = self else { return }
            self.view.si.dismissHud()
            let calculatorInput = self.viewModel.cartModel.assembleConfirmOrderInput()

            var queryStockAmountGoods = [ConfirmOrderPurchasingGoodsListModel]()
            var queryStockAmountCombo = [ConfirmOrderPurchasingComboListModel]()
            calculatorInput.orderGoodsDetailList?.filter({ !$0.isComboGoods }).forEach({ queryStockAmountGoods.append($0.conversionPurchasingGoodsListModel(baseGoods: true)) })
            calculatorInput.orderGoodsDetailList?.filter({ $0.isComboGoods }).forEach({ queryStockAmountCombo.append($0.conversionPurchasingComboListModel()) })
            calculatorInput.giftGoodsList?.forEach({
                if $0.giftTypeEnum == .REAL_GIFT {
                    queryStockAmountGoods.append($0.conversionPurchasingGoodsListModel(baseGoods: false))
                }
            })
            calculatorInput.redeemGoodsList?.forEach({ queryStockAmountGoods.append($0.conversionPurchasingGoodsListModel(baseGoods: true)) })

            if queryStockAmountGoods.count > 0 {
                self.viewModel.queryPurchasingAmountGoods(goodsSkuList: queryStockAmountGoods, comboDetailDTOS: queryStockAmountCombo) { orderPurchasingGoodsModel in
                    if orderPurchasingGoodsModel.stockOutOfLimitList.count > 0 || orderPurchasingGoodsModel.quantityOutOfLimitList.count > 0 {
                        let cartView = CartStockAmountTipsView()
                        cartView.stockAmountGoods = orderPurchasingGoodsModel.stockOutOfLimitList
                        cartView.purchasingAmountGoods = orderPurchasingGoodsModel.quantityOutOfLimitList
                        cartView.present()
                    } else {
                        if calculatorInput.skusList.count > 0 {
                            self.viewModel.queryControlsGoods(goodsSkuList: calculatorInput.skusList) { message in
                                if message.count <= 0 {
                                    let confirmVC = ConfirmOrderVC()
                                    confirmVC.viewModel.addressRelay.accept(self.viewModel.selAddressModel)
                                    confirmVC.source = .cart
                                    confirmVC.viewModel.calculatorInput = calculatorInput

                                    // 埋点 - 购物车页去结算按钮点击
                                    var allCount = 0
                                    var skucodes = [String]()
                                    var skunames = [String]()
                                    for model in queryStockAmountGoods {
                                        allCount += model.amount
                                        skucodes.append(model.skuCode)
                                        skunames.append(model.spuName)
                                    }

                                    let arr = ["GoodsSkuCode": skucodes,
                                               "GoodsSkuName": skunames,
                                               "GoodsSkuQty": allCount,
                                               "GoodsTotalAmt": Double(self.viewModel.cartModel.calculator.totalPrice) ?? 0.00,
                                               "GoodsDiscountedAmt": self.viewModel.cartModel.calculator.totalDiscountPrice,
                                               "GoodsToPayAmt": Double(self.viewModel.cartModel.calculator.afterDiscountPrice) ?? 0.00] as [String: Any]
                                    Tracker.track(event: "CartPageToBuyButtonClick", properties: arr)
                                    // 处理活动次数
                                    let checkList = self.viewModel.cartModel.calculator.activityInfoCheckResponses
                                    if checkList.count > 0 {
                                        ActivityNumberAlertView().show(modelList: checkList) { [weak self] in
                                            // 点击确认后处理
                                            guard let self = self else { return }
                                            self.navigationController?.pushViewController(confirmVC, animated: true)
                                        }
                                    } else {
                                        self.navigationController?.pushViewController(confirmVC, animated: true)
                                    }

                                } else {
                                    QToast(message: message)
                                }
                            }
                        }
                    }
                }
            } else {
                let confirmVC = ConfirmOrderVC()
                confirmVC.viewModel.addressRelay.accept(self.viewModel.selAddressModel)
                confirmVC.source = .cart
                confirmVC.viewModel.calculatorInput = calculatorInput

                // GIO事件埋点 - 购物车页去结算按钮点击
                var allCount = 0
                var skucodes = [String]()
                var skunames = [String]()
                for model in queryStockAmountGoods {
                    allCount += model.amount
                    skucodes.append(model.skuCode)
                    skunames.append(model.spuName)
                }

                let arr = ["GoodsSkuCode": skucodes,
                           "GoodsSkuName": skunames,
                           "GoodsSkuQty": allCount,
                           "GoodsTotalAmt": Double(self.viewModel.cartModel.calculator.totalPrice) ?? 0.00,
                           "GoodsDiscountedAmt": self.viewModel.cartModel.calculator.totalDiscountPrice,
                           "GoodsToPayAmt": Double(self.viewModel.cartModel.calculator.afterDiscountPrice) ?? 0.00] as [String: Any]
                Tracker.track(event: "CartPageToBuyButtonClick", properties: arr)
                self.navigationController?.pushViewController(confirmVC, animated: true)
            }
        }).disposed(by: rx.disposeBag)
    }

    private func updateToolBarWhileEditing() {
        let activities = self.viewModel.cartModel.activities
        var allSelected = true
        var totalCount = self.viewModel.cartModel.invalidList.count
        var invalidCount = self.viewModel.cartModel.invalidList.count
        for activity in activities {
            for sku in activity.cartSkus {
                if !sku.isExpire && sku.stockAmount > 0 {
                    if sku.chooseStatus != 1 {
                        allSelected = false
                    }
                } else {
                    invalidCount += 1
                }
            }
            totalCount += activity.cartSkus.count + activity.redeemCartSkus.count
        }
        self.cartToolBar.allButton.isSelected = allSelected && !activities.isEmpty && totalCount != invalidCount
        self.freightBar.isHidden = true
    }

    private func handleMostDiscount() {
        // 处理劵
        if self.viewModel.cartModel.bastActivity.couponHadGet == 2 {
            self.cartToolBar.settlementButton.setTitle("领券结算", for: .normal)
        } else {
            self.cartToolBar.settlementButton.setTitle("去结算", for: .normal)
        }
        // 处理活动
        if self.viewModel.cartModel.bastActivity.hasBastActivity {
            mostDiscountView.isHidden = false
            mostDiscountView.addTimerView()
            mostDiscountView.updateSaveBtn(price: self.viewModel.cartModel.bastActivity.baseConditionDiscount)

            if self.bubbleView.isHidden == true {
                mostDiscountView.snp.updateConstraints { make in
                    make.bottom.equalTo(self.cartToolBar.snp.top).offset(-6)
                }
            } else {
                mostDiscountView.snp.updateConstraints { make in
                    make.bottom.equalTo(self.cartToolBar.snp.top).offset(-23)
                }
            }
        }
    }

    private func updatePriceAndDiscount() {
        let activities = self.viewModel.cartModel.activities
        var allSelected = true
        var totalCount = self.viewModel.cartModel.invalidList.count
        var disPlayTotalCount = 0
        self.viewModel.cartModel.invalidList.forEach { activity in
            if activity.isComboGoods {
                disPlayTotalCount += (activity.cartSkus.first?.comboDetail.count ?? 0)
            } else {
                disPlayTotalCount += 1
            }
        }
        var selectedCount = 0
        var invalidCount = self.viewModel.cartModel.invalidList.count
        var availableCount = 0
        for activity in activities {
            for sku in activity.cartSkus {
                if sku.isExpire || sku.isSoldOut {
                    invalidCount += 1
                    if sku.available {
                        availableCount += 1
                    }
                    continue
                } else {
                    if sku.chooseStatus == 1 {
                        selectedCount += 1
                    } else {
                        allSelected = false
                    }
                }
            }
            totalCount += activity.cartSkus.count + activity.redeemCartSkus.count
            if activity.isComboGoods {
                disPlayTotalCount += (activity.cartSkus.first?.comboDetail.count ?? 0) + activity.redeemCartSkus.count
            } else {
                disPlayTotalCount += activity.cartSkus.count + activity.redeemCartSkus.count
            }
        }

        // 更新购物车显示数量
        if disPlayTotalCount != CartCountRefreshManager.instance.cartCountVariable.value && self.viewModel.showNetworkState == .success {
            CartCountRefreshManager.instance.cartCountVariable.accept(disPlayTotalCount)
        }

        for activity in self.viewModel.cartModel.invalidList {
            for sku in activity.cartSkus {
                if sku.isExpire || sku.isSoldOut {
                    if sku.available {
                        availableCount += 1
                    }
                }
            }
        }

        self.cartToolBar.settlementButton.isEnabled = selectedCount > 0
        let allButtonSelected = allSelected && activities.count > 0
            && invalidCount != totalCount
        if allButtonSelected {
            if !self.editButton.isSelected && availableCount > 0 {
                self.bubbleView.show(availableCount)
            } else {
                self.bubbleView.close()
            }
        } else {
            self.bubbleView.close()
        }

        self.cartToolBar.allButton.isSelected = allButtonSelected
        let calculator = self.viewModel.cartModel.calculator
        self.cartToolBar.update(calculator)
    }

    private func scrollToCartSku(activityIndexPath: IndexPath, skuIndexPath: IndexPath) {
        DispatchQueue.global(qos: .userInteractive).async {
            var offsetY: CGFloat = -16
            let activities = self.viewModel.cartModel.activities
            for activityIndex in 0 ..< activityIndexPath.item {
                let activity = activities[activityIndex]
                offsetY += PromotionGroupCell.cellSize(activity).height + 16
            }
            let activity = activities[activityIndexPath.item]
            offsetY += (activity.isActivity ? 32 : 8)
            // 之前改动了购物车显示区分文创和书本，但是这里的高度还是按照书本计算，有问题！！！！！暂时还是按照书本高度处理，未解决
            offsetY += PrimaryGoodsCell.getCellHeight(1) * skuIndexPath.row.cgFloat
            DispatchQueue.main.async {
                let threshold = (self.contentView.frame.height - PrimaryGoodsCell.getCellHeight(1)) * 0.5
                if offsetY <= threshold {
                    offsetY = -16
                } else {
                    offsetY -= threshold
                }
                self.collectionView.setContentOffset(CGPoint(x: 0, y: offsetY), animated: true)
            }
        }
    }
    
    /// 单商品更换赠品弹窗
    private func showChangeGiftPopView(_ sku: CartSku, _ isChoseComb: Bool) {
        let view = SIGoodsDetailGiftBuyView()
        if showTabBar {
            view.linkPage = .takeSweep
        } else {
            view.linkPage = .dailyTopic
        }
        if let giftInfo = sku.giftInfo {
            view.activityCode = giftInfo.activityCode
            view.amount = sku.quantity
            view.activityCategory = giftInfo.conditionActivityType
            view.productCode = sku.skuCode
            view.isChoseComb = isChoseComb
            view.addGiftBlock = { [weak self] (params, type) in
                guard let self = self else { return }
                if !SiSYPHEAuth.isSignIn {
                    QLink.linkLogin(from: self)
                    return
                }
                if type == 1 {
                    /// 购物车已经存在 调用换赠品逻辑
                    self.viewModel.changeGiftsCommand(params,
                                                      type: 1,
                                                      activityCode: giftInfo.activityCode,
                                                      giftMainSkuCode: sku.skuCode) { [weak self] success in
                        guard let self = self else { return }
                        if success {
                            self.viewModel.refreshData()
                        }
                    }
                }
            }
        }
        view.refreshData()
        view.show()
    }
    
    // MARK: - UI Lazy

    lazy var contentView = UIView().then { view in
        view.addSubview(self.collectionView)
        self.collectionView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }

    private lazy var collectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = .xFAFAFA
        collectionView.alwaysBounceVertical = true
        collectionView.showsVerticalScrollIndicator = false
        collectionView.contentInset = UIEdgeInsets(top: 16, left: 0, bottom: 44, right: 0)
        collectionView.register(cellWithClass: CartEmptyCell.self)
        collectionView.register(cellWithClass: PromotionGroupCell.self)
        collectionView.register(cellWithClass: MallGoodsCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
                                withClass: RecommendHeaderView.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
                                withClass: InvalidSubtotalHeaderView.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()

    lazy var freightBar = UIView().then { view in
        view.backgroundColor = .white
        let backgroundView = UIView()
        backgroundView.backgroundColor = UIColor(hex: 0xFEF4F4)
        view.addSubview(backgroundView)
        backgroundView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
        let label = UILabel()
        label.font = .xLight(14)
        label.textColor = .black
        view.addSubview(label)
        label.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.centerY.equalToSuperview()
        }
        self.freightTitleLabel = label
        view.isHidden = true
    }

    lazy var freightTitleLabel = UILabel()

    let cartToolBar = CartToolBar()
    lazy var mostDiscountView = MostDiscountCoverView().then { coveView in
        coveView.isHidden = true
        coveView.closeBlock = { [weak self] () in
            guard let self = self else { return }
            coveView.isHidden = true
        }
        coveView.saveBlock = { [weak self] () in
            guard let self = self else { return }
            coveView.isHidden = true
            self.viewModel.updateMostDiscountActivity()
        }
        self.view.addSubview(coveView)
        coveView.snp.makeConstraints { make in
            make.left.equalTo(28)
            make.right.equalTo(-28)
            make.height.equalTo(30)
            make.bottom.equalTo(self.cartToolBar.snp.top).offset(-23)
        }
    }

    lazy var bubbleView = CartBubbleView()
    lazy var discountComponent = DiscountComponent()
    lazy var editButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(14)
        button.setTitleColor(.black, for: .normal)
        button.setTitle("管理", for: .normal)
        button.setTitle("完成", for: .selected)
        button.addTarget(self, action: #selector(editingChanged(_:)), for: .touchUpInside)
        button.isHidden = true
    }

    /// 配送地址
    lazy var addressView = CartAddressShowView().then { view in
        view.backgroundColor = .white
        view.addGestureRecognizer(UITapGestureRecognizer(target: self, action: #selector(choseAddressClick)))
    }

    /// 地址选择器
    lazy var addressPopView = CartChoseAddressPopView().then { popView in
        popView.linkPage = .dailyTopic
        if let controller = UIApplication.shared.windows.first(where: { $0.isKeyWindow })?.rootViewController {
            if let navigationController = controller as? UINavigationController, let tabBarController = navigationController.topViewController as? UITabBarController, tabBarController.selectedIndex == TabbarEnum.cart.rawValue  {
                popView.linkPage = .takeSweep
            }
        }
        popView.result = { [weak self] address in
            if let address = address {
                self?.setCurrentAddress(address: address, isRefresh: true)
            }
        }
    }
}

// MARK: - UICollectionViewDataSource, UICollectionViewDelegateFlowLayout

extension CartVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return self.viewModel.showNetworkState == .success ? 3 : 0
    }

    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        let cartModel = self.viewModel.cartModel
        if section == 0 {
            if cartModel.activities.isEmpty && cartModel.invalidList.isEmpty {
                return 1
            } else {
                return cartModel.activeList.count
            }
        } else if section == 1 {
            return cartModel.invalidList.count
        } else {
            return self.viewModel.recommendList.count
        }
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if indexPath.section < 2 {
            let cartModel = self.viewModel.cartModel
            if indexPath.section == 0 && cartModel.activities.isEmpty && cartModel.invalidList.isEmpty {
                let cell = collectionView.dequeueReusableCell(withClass: CartEmptyCell.self, for: indexPath)
                cell.state = self.viewModel.cartGoodsServerState
                return cell
            }
            let activities = indexPath.section == 0 ? cartModel.activeList : cartModel.invalidList
            let cell = collectionView.dequeueReusableCell(withClass: PromotionGroupCell.self, for: indexPath)
            cell.activity = activities[indexPath.item]
            cell.activityClosure = { [weak self] actionCell in
                guard let self = self,
                      let actionIndexPath = self.collectionView.indexPath(for: actionCell)
                else { return }
                let activity = actionIndexPath.section == 0 ?
                    self.viewModel.cartModel.activeList[actionIndexPath.item] :
                    self.viewModel.cartModel.invalidList[actionIndexPath.item]
                let activityDetailVC = GoodsActivityDetailVC()
                activityDetailVC.activityModel = activity.productActivityModel()
                activityDetailVC.cartPromotionModel = activity
                self.navigationController?.pushViewController(activityDetailVC)
            }
            /// 单品满赠更换赠品
            cell.changeGiftClosure  = { [weak self] (cartSku, isChoseComb) in
                self?.showChangeGiftPopView(cartSku, isChoseComb)
            }
            cell.deleteGoods = { [weak self] cartSkuIds in
                self?.viewModel.delete(by: cartSkuIds.0, whithSkus: cartSkuIds.1)
            }
            cell.collectGoods = { [weak self] sku, cartIds in
                self?.viewModel.moveToCollection(skus: [sku], cartIds: cartIds)
            }
            cell.changeActivity = { [weak self] actionCell, index in
                guard let self = self,
                      let actionIndexPath = self.collectionView.indexPath(for: actionCell) else { return }
                let activity = actionIndexPath.section == 0 ?
                    self.viewModel.cartModel.activeList[actionIndexPath.item] :
                    self.viewModel.cartModel.invalidList[actionIndexPath.item]
                let sku = activity.cartSkus[index]
                PromotionComponent.show(with: sku) { [weak self] currentSku, activityCode in
                    self?.viewModel.updateActivity(by: currentSku, activityCode: activityCode)
                }
            }
            cell.chooseUpdated = { [weak self] updatedSku in
                self?.viewModel.updateCheckBox(for: [updatedSku], selected: updatedSku.chooseStatus == 1)
            }
            cell.allChoseUpdated = { [weak self] skus, selected in
                self?.viewModel.updateCheckBox(for: skus, selected: selected)
            }
            cell.updated = { [weak self] updatedSku in
                self?.viewModel.update(sku: updatedSku.0, executeCommand: updatedSku.1 == false ? .CHANGE_GOODS_QUANTITY_COMMAND : .CHANGE_SKU_CODE_COMMAND)
            }
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: MallGoodsCell.self, for: indexPath)
            if let goods = self.viewModel.recommendList[safe: indexPath.item] {
                cell.config(model: goods)
            }
            return cell
        }
    }

    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.section < 2 {
            let cartModel = self.viewModel.cartModel
            if indexPath.section == 0 && cartModel.activities.isEmpty {
                return CartEmptyCell.size
            }
            let activities = indexPath.section == 0 ? cartModel.activeList : cartModel.invalidList
            return PromotionGroupCell.cellSize(activities[indexPath.item])
        } else {
            guard viewModel.recommendList.endIndex > indexPath.item else {
                return .zero
            }
            if let goods = self.viewModel.recommendList[safe: indexPath.item] {
                return MallGoodsCell.cellSize(model: goods)
            }
            return .zero
        }
    }

    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        if indexPath.section == 2, let goods = self.viewModel.recommendList[safe: indexPath.item] {
            let vcModel = GoodsLinkModel(spuType: goods.spuType, spuCode: goods.spuCode, sourcePage: "购物车页")
            QLink.linkGoodsVC(from: vcModel)
        }
    }

    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 8
    }

    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 28
    }

    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        insetForSectionAt section: Int) -> UIEdgeInsets {
        return UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
    }

    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if indexPath.section > 0 && kind == UICollectionView.elementKindSectionHeader {
            if indexPath.section == 1 {
                let header = collectionView.dequeueReusableSupplementaryView(ofKind: kind,
                                                                             withClass: InvalidSubtotalHeaderView.self,
                                                                             for: indexPath)

                header.subtotalLabel.text = "以下商品暂不可购买"
                header.collectClosure = { [weak self] in
                    guard let self = self else { return }
                    let invalidList = self.viewModel.cartModel.invalidList
                    let skus = invalidList.flatMap({ $0.cartSkus })
                    let cartIds = invalidList.flatMap({ $0.cartSkus.map({ $0.cartId }) })
                    if skus.isEmpty || cartIds.isEmpty { return }
                    self.viewModel.moveToCollection(skus: skus, cartIds: cartIds)
                }
                header.deleteClosure = { [weak self] in
                    guard let self = self else { return }
                    let invalidList = self.viewModel.cartModel.invalidList
                    let cartIds = invalidList.flatMap({ $0.cartSkus.map({ $0.cartId }) })
                    let skuIds = invalidList.flatMap({ $0.cartSkus.map({ $0.skuId }) })
                    if cartIds.isEmpty { return }
                    let message = "是否删除所有不可购买商品？"
                    let alertController = CommonAlertView(title: message, message: nil)
                    let cancelAction = CommonAlertAction(title: "再想想", type: .cancel)
                    let confirmAction = CommonAlertAction(title: "删除") {
                        self.viewModel.delete(by: cartIds, whithSkus: skuIds)
                    }
                    alertController.actions = [cancelAction, confirmAction]
                    alertController.show()
                }
                return header
            } else {
                if !self.viewModel.recommendList.isEmpty {
                    return collectionView.dequeueReusableSupplementaryView(ofKind: kind,
                                                                           withClass: RecommendHeaderView.self,
                                                                           for: indexPath)
                }
            }
        }
        return UICollectionReusableView()
    }

    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForHeaderInSection section: Int) -> CGSize {
        if section > 0 {
            if section == 1 {
                if !self.viewModel.cartModel.invalidList.isEmpty {
                    return InvalidSubtotalHeaderView.size
                }
            } else {
                if !self.viewModel.recommendList.isEmpty {
                    return RecommendHeaderView.size
                }
            }
        }
        return .zero
    }
}
