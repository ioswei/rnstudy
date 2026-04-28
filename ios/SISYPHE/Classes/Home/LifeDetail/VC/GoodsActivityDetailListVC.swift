//
//  GoodsActivityDetailListVC.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/13.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import protocol HandyJSON.HandyJSON
import class HandyJSON.JSONDeserializer
import class RxSwift.Observable
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QNotification
import let SiSYPHEBase.QWidthScreen

import RxCocoa
import UIKit

import SnapKit
import SwifterSwift
import Then

class GoodsActivityDetailListVC: SBaseViewController {
    private let lifeViewModel = LifeViewModel()
    private var activityCode: String?
    private var couponInfoCode: String?
    private var categoryAmountMaxLimit = 0
    private var addeGiftsCartModel: [CartAddModel] = [CartAddModel]()
    
    // 用于礼物第一次展示（由2个接口控制）
    var requsetCount: Int = 0
    
    /// 营销活动详情来源
    enum GoodsActivityDetailSource {
        /// 我的-优惠券 兑换券
        case exchange
        /// 常规
        case nomal
    }
    
    // 营销活动详情来源类型
    var source = GoodsActivityDetailSource.nomal
    
    // MARK: - Setter
    
    var cartPromotionModel: CartPromotionModel? {
        didSet {
            if activityCode == nil {
                activityCode = cartPromotionModel?.activityCode
            }
        }
    }
    
    var activityModel: ProductActivityModel? {
        didSet {
            if activityCode == nil {
                activityCode = activityModel?.activityCode
                couponInfoCode = activityModel?.couponInfoCode
            }
            if activityModel != oldValue {
                headerView.model = activityModel
            }
        }
    }
    
    var viewModel: SearchViewModel? {
        didSet {
            self.bind()
            self.loadData()
        }
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        viewLayout()
    }
    
    override func baseLoginSucessDataRefresh() {
        super.baseLoginSucessDataRefresh()
        if SiSYPHEAuth.isSignIn {
            lifeViewModel.fetchActivitySubtotal()
        }
    }
    
    func viewLayout() {
        isHiddenCustomNavBarView = true
        view.isSkeletonable = true
        view.backgroundColor = .xFAFAFA
        view.addSubview(headerView)
        headerView.snp.makeConstraints { maker in
            maker.top.leading.trailing.equalToSuperview()
        }
        view.addSubview(sortView)
        sortView.snp.remakeConstraints { maker in
            maker.leading.right.equalToSuperview()
            maker.top.equalTo(headerView.snp.bottom)
            maker.height.equalTo(54).priority(.high)
        }
        
        view.addSubview(goodsCollectionView)
        goodsCollectionView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.sortView.snp.bottom)
        }
        
        if self.source != .exchange {
            view.addSubview(bottomView)
            bottomView.snp.makeConstraints { maker in
                if QHeightBottom > 0 {
                    maker.height.equalTo(64 + QHeightBottom)
                } else {
                    maker.height.equalTo(72 + QHeightBottom)
                }
                maker.leading.trailing.bottom.equalToSuperview()
            }
            
            DispatchQueue.main.async {
                self.view.showSkeleton(usingColor: UIColor.adapterColor("#F2F2F2"), transition: .none)
            }
        }
    }
    
    func loadData() {
        if let activityCode = activityCode {
            QViewModel.instanceViewModel.globalActivityCode = activityCode
            /// 需要接口调用多次,requsetCount == 2 需要结合2个接口,才能弹窗
            lifeViewModel.fetchGoodsActivityInfo(activityCode: activityCode, couponCode: couponInfoCode)
            if SiSYPHEAuth.isSignIn {
                lifeViewModel.fetchActivitySubtotal()
            }
            viewModel?.searchActivityGoods(firstPage: true,
                                           activityCode: activityCode,
                                           couponCode: couponInfoCode,
                                           goodsSourceCategory: .all)
        }
    }
    
    func bind() {
        giftView.addCartBlock = { [weak self] params in
            guard let self = self else { return }
            if self.giftView.giftStatus != -1 {
                self.addeGiftsCartModel.removeAll()
                self.lifeViewModel.changeGiftsCommand(params,
                                                      type: self.giftView.goodsType,
                                                      activityCode: self.activityCode ?? "") { [weak self] success in
                    if success {
                        self?.addeGiftsCartModel = params
                    }
                }
            }
        }
        
        lifeViewModel.goodsActivityDetailRelay.skip(1).subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.giftView.activityModel = model
            if model.activityStatus != .VALID {
                self.addToCartActivityExpired()
            }
            //            self.bottomView.priceDesLabel.isHidden = model.activityType == .COUPON //没有推优 暂时隐藏
            self.activityModel = model
            self.initializeGiftBuyView()
        }).disposed(by: rx.disposeBag)
        
        lifeViewModel.goodsActivityGiftsListVariable.skip(0).subscribe(onNext: { [weak self] giftsListModel in
            guard let self = self else { return }
            self.giftView.categoryAmountMaxLimit = giftsListModel.categoryAmount
            if self.giftView.goodsType == 3 {
                if giftsListModel.incentiveGoods.count > 0 && giftsListModel.giftGoods.count <= 0 {
                    self.giftView.onlyIncentive = true
                } else {
                    self.giftView.onlyIncentive = false
                }
                self.giftView.incentiveModels = giftsListModel.incentiveGoods
                self.giftView.giftModels = giftsListModel.giftGoods
            } else {
                self.giftView.giftModels = self.giftGoodsChanged(giftSkus: giftsListModel.gifts, cartSkus: self.cartPromotionModel?.redeemCartSkus)
            }
        }).disposed(by: rx.disposeBag)
        
        goodsCollectionView.si.addInfiniteScrolling { [weak self] in
            guard let self = self else { return }
            self.viewModel?.searchActivityGoods(firstPage: false,
                                                activityCode: self.activityCode ?? "",
                                                couponCode: self.couponInfoCode,
                                                goodsSourceCategory: .all)
        }
        
        goodsCollectionView.si.addPullToRefresh { [weak self] in
            guard let self = self else { return }
            self.viewModel?.searchActivityGoods(firstPage: true,
                                                activityCode: self.activityCode ?? "",
                                                couponCode: self.couponInfoCode,
                                                goodsSourceCategory: .all)
        }
        
        viewModel?.refreshStatus.asObservable().subscribe(onNext: { [weak self] status in
            switch status {
            case .endHeaderRefresh:
                self?.goodsCollectionView.si.closeLoading()
                if self?.headerView.activityExpired == false {
                    self?.goodsCollectionView.si.closeLoading(false, false)
                    self?.goodsCollectionView.setContentOffset(CGPoint(x: 0, y: 0), animated: false)
                }
            case .endFooterRefresh:
                self?.goodsCollectionView.si.closeLoading()
            case .noMoreData:
                self?.goodsCollectionView.si.closeLoading(true, false)
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel?.dataGoodsActivityVariable.asDriver().skip(1).drive(onNext: { [weak self] item in
            guard let self = self else { return }
            self.headerView.backgroundColor = UIColor.xDFA450.withAlphaComponent(0.1)
            self.headerView.bottomView.backgroundColor = UIColor.xDFA450.withAlphaComponent(0.16)
            self.view.hideSkeleton()
            if item.list?.first?.isCombo == true {
                self.sortView.volumeButton.isHidden = true
                self.sortView.updateComboUI()
            } else {
                self.sortView.volumeButton.isHidden = false
            }
            self.goodsCollectionView.si.reloadDataWithStyle(.empty, "暂无内容，先看看别的吧")
        }).disposed(by: rx.disposeBag)
        
        if let sortType = viewModel?.sortGoodsType {
            sortView.sortType.asObservable().bind(to: sortType).disposed(by: rx.disposeBag)
            viewModel?.sortGoodsType.asObservable().skip(1).subscribe(onNext: { [weak self] _ in
                self?.goodsCollectionView.showSkeleton(usingColor: UIColor.adapterColor("#F2F2F2"), transition: .none)
                self?.viewModel?.searchActivityGoods(firstPage: true,
                                                     activityCode: self?.activityModel?.activityCode ?? "",
                                                     couponCode: self?.couponInfoCode,
                                                     goodsSourceCategory: .all)
            }).disposed(by: rx.disposeBag)
        }
        viewModel?.toastObject.subscribe(onNext: { msg in
            QToast(message: msg)
        }).disposed(by: rx.disposeBag)
        
        QNotification.addObserver(self, selector: #selector(addToCartActivityExpired), name: QNotificationKey.activityExpired.name, object: nil)
        QNotification.addObserver(self, selector: #selector(addCartActivityPriceTotalRefresh(notification:)), name: QNotificationKey.addCartActivityPriceTotalRefresh.name, object: nil)
    }
    
    func initializeGiftBuyView() {
        if activityModel?.activityCategory == .EXCHANGE_PURCHASE ||
            activityModel?.activityCategory == .REACH_GIFT ||
            activityModel?.activityCategory == .EACH_REACH_GIFT {
            bottomView.isGoodspoPop = true
            bottomView.otherButton.isHidden = false
            bottomView.otherButton.isEnabled = !bottomView.activityExpired
            
            // 弹出礼品
            var popGiftView = false
            if activityModel?.activityCategory == .EXCHANGE_PURCHASE {
                giftView.titleLabel.text = "换购商品"
                bottomView.otherButton.setTitle("换购商品", for: .normal)
                giftView.goodsType = 2
            } else {
                giftView.titleLabel.text = "查看赠品"
                bottomView.otherButton.setTitle("查看赠品", for: .normal)
                giftView.goodsType = 3
                popGiftView = true
            }
            
            if cartPromotionModel?.isGoodspoPop == true || popGiftView {
                firstPopGift()
            }
        }
    }
    
    // 第一次进来加载礼物弹窗
    func firstPopGift() {
        requsetCount = requsetCount + 1
        debugPrint("firstPopGift:\(requsetCount)")
        // 用于礼物第一次展示（由2个接口控制）
        if requsetCount == 2 {
            giftView.show()
            lifeViewModel.fetchActivityGifts(activityCode: activityCode ?? "",
                                             source: giftView.giftStatus == -1 ? .nomal : .cart)
        }
    }
    
    func giftGoodsChanged(giftSkus: [ActivityGiftsModel], cartSkus: [CartSku]?) -> [ActivityGiftsModel] {
        var newGiftSkus = giftSkus
        cartSkus?.forEach { cartSku in
            if let modelSkuIndex = newGiftSkus.firstIndex(where: { $0.skuCode == cartSku.skuId && $0.spuCode == cartSku.spuCode }) {
                let tempModelSku = newGiftSkus[modelSkuIndex]
                tempModelSku.number = cartSku.quantity
                tempModelSku.selectedState = true
                tempModelSku.isSelect = true
                newGiftSkus[modelSkuIndex] = tempModelSku
            }
        }
        // 保留操作选中状态(未执行加入购物车)
        if cartSkus == nil && addeGiftsCartModel.count <= 0 {
            newGiftSkus.forEach { [weak self] itemGiftsModel in
                guard let self = self else { return }
                if let oldGiftsModel = self.giftView.giftModels?.first(where: { itemGiftsModel.skuCode == $0.skuCode }) {
                    itemGiftsModel.isSelect = oldGiftsModel.isSelect
                    itemGiftsModel.selectedState = oldGiftsModel.selectedState
                    itemGiftsModel.number = oldGiftsModel.number
                }
            }
        }
        // 保留操作选中状态(已执行执行加入购物车)
        if addeGiftsCartModel.count > 0 {
            newGiftSkus.forEach { [weak self] itemGiftsModel in
                guard let self = self else { return }
                itemGiftsModel.isSelect = false
                itemGiftsModel.selectedState = false
                if let cardAddModel = self.addeGiftsCartModel.first(where: { itemGiftsModel.skuCode == $0.skuCode }) {
                    itemGiftsModel.isSelect = true
                    itemGiftsModel.selectedState = true
                    itemGiftsModel.number = cardAddModel.quantity?.int ?? 1
                }
            }
        }
        /// 无库存状态
        newGiftSkus.forEach { itemGiftsModel in
            itemGiftsModel.isSelect = (itemGiftsModel.stockAmount <= 0 ? false : itemGiftsModel.isSelect)
            itemGiftsModel.selectedState = (itemGiftsModel.stockAmount <= 0 ? false : itemGiftsModel.selectedState)
        }
        
        return newGiftSkus
    }
    
    func showSKUSelectionView(at indexPath: IndexPath, usageChannel: SkuUsageChannel = SkuUsageChannel.CART) { // .activityPageToCart
        if let activityCode = activityCode {
            lifeViewModel.fetchGoodsActivityInfo(activityCode: activityCode, couponCode: couponInfoCode) { [weak self] activityModel in
                guard let self = self else { return }
                let tempActivityCode = self.activityCode
                if activityModel.activityStatus == .VALID {
                    guard let model = self.viewModel?.dataGoodsActivityVariable.value.list?[safe: indexPath.item] else { return }
                    // 优惠券-兑换券换购处理
                    if usageChannel == .EXCHANGE {
                        //                        if let lifeModel = model.lifeModel {
                        //                            SKUComponent.show(from: self.si.getCurrentVC(), lifeModel: lifeModel, actionStyle: actionStyle, coupon: activityModel)
                        //                        } else {
                        //                            SKUComponent.show(from: self.si.getCurrentVC(), spuCode: model.spuCode, actionStyle: actionStyle, lifeModelLoaded: { loadLifeModel in
                        //                                model.lifeModel = loadLifeModel
                        //                            }, coupon: activityModel)
                        //                        }
                        let snapshotModel = SKUInfoModel()
                        snapshotModel.spuName = model.appShowName
                        snapshotModel.imgUrl = model.appImgUrl ?? ""
                        snapshotModel.salePrice = "\(model.salePrice)"
                        snapshotModel.authorName = model.authorDisplayText
                        snapshotModel.pressName = model.pressDisplayText
                        snapshotModel.spuType = model.spuType
                        SKUSheet.show(spuCode: model.spuCode,
                                      usageChannel: usageChannel,
                                      exchangeModel: activityModel,
                                      snapshotModel: snapshotModel)
                    } else {
                        //                        if let lifeModel = model.lifeModel {
                        //                        SKUComponent.show(from: self.si.getCurrentVC(), lifeModel: lifeModel, actionStyle: .activityPageToCart, activityPageCode: tempActivityCode)
                        //                        } else {
                        //                            SKUComponent.show(from: self.si.getCurrentVC(), spuCode: model.spuCode, actionStyle: actionStyle, lifeModelLoaded: { loadLifeModel in
                        //                                model.lifeModel = loadLifeModel
                        //                            }, activityPageCode: tempActivityCode)
                        //                        }
                        let snapshotModel = SKUInfoModel()
                        snapshotModel.spuName = model.appShowName
                        snapshotModel.imgUrl = model.appImgUrl ?? ""
                        snapshotModel.salePrice = "\(model.salePrice)"
                        snapshotModel.authorName = model.authorDisplayText
                        snapshotModel.pressName = model.pressDisplayText
                        snapshotModel.spuType = model.spuType
                        SKUSheet.show(spuCode: model.spuCode,
                                      usageChannel: usageChannel,
                                      activityCode: tempActivityCode,
                                      snapshotModel: snapshotModel)
                    }
                } else {
                    self.addToCartActivityExpired()
                }
            }
        }
    }
    
    func resetButtomViewDisplayTextStyle() {
        bottomView.totalPrice = 0.00
        bottomView.totalQuantity = 0
        bottomView.priceDesLabel.text = "快去选购商品参加活动吧"
    }
    
    @objc func addToCartActivityExpired() {
        resetButtomViewDisplayTextStyle()
        headerView.activityExpired = true
        bottomView.activityExpired = true
        viewModel?.dataGoodsActivityVariable.value.list?.removeAll()
        //        goodsCollectionView.emptyMessage = "活动已结束,先看看别的吧"
        //        goodsCollectionView.reloadData()
        goodsCollectionView.si.reloadDataWithStyle(.empty, "活动已结束,先看看别的吧")
        goodsCollectionView.emptyDataSetView { _ in }
    }
    
    @objc func addCartActivityPriceTotalRefresh(notification: Notification) {
        guard let activityModel = activityModel else { return }
        if let activitySubtotal = JSONDeserializer<CartActivityDetailSubtotal>.deserializeFrom(dict: notification.object as? [String: Any]) {
            bottomView.totalPrice = activitySubtotal.afterDiscountPrice
            bottomView.totalQuantity = activitySubtotal.choseAmount
            
            if giftView.goodsType == 3 {
                if activitySubtotal.activityJoinStatus == .usable {
                    giftView.giftStatus = activitySubtotal.giftStatus
                    if activitySubtotal.giftStatus == 0 {
                        bottomView.otherButton.setTitle("领取赠品", for: .normal)
                    } else if activitySubtotal.giftStatus == 1 {
                        bottomView.otherButton.setTitle("更换赠品", for: .normal)
                    }
                } else {
                    giftView.giftStatus = -1
                    bottomView.otherButton.setTitle("查看赠品", for: .normal)
                }
            }
            
            if self.activityModel?.activityCategory == .REACH_GIFT || self.activityModel?.activityCategory == .EACH_REACH_GIFT {
                firstPopGift()
            }
            
            if bottomView.activityExpired == false {
                if activityModel.activityType == .CONDITION {
                    if activitySubtotal.activityJoinStatus == .selectable {
                        if activitySubtotal.afterDiscountPrice <= 0 {
                            bottomView.priceDesLabel.text = "快去选购商品参加活动吧"
                        } else {
                            if giftView.goodsType == 3 {
                                if activitySubtotal.deficiencyType == 1 {
                                    bottomView.priceDesLabel.text = "再买\(String(format: "¥ %.2f", activitySubtotal.insufficientPrice))元，可领取赠品"
                                } else if activitySubtotal.deficiencyType == 2 {
                                    bottomView.priceDesLabel.text = "再买\(activitySubtotal.insufficientAmount)件，可领取赠品"
                                } else if activitySubtotal.deficiencyType == 3 {
                                    if self.activityModel?.activityCategory == .REACH_GIFT {
                                        bottomView.priceDesLabel.text = "再买\(activitySubtotal.insufficientCategory)种，可领取赠品"
                                    }
                                }
                            } else {
                                if activitySubtotal.deficiencyType == 1 {
                                    bottomView.priceDesLabel.text = "再买\(String(format: "¥ %.2f", activitySubtotal.insufficientPrice))元，可享受满减优惠"
                                } else if activitySubtotal.deficiencyType == 2 {
                                    bottomView.priceDesLabel.text = "再买\(activitySubtotal.insufficientAmount)件，可享受满减优惠"
                                }
                            }
                        }
                    } else if activitySubtotal.activityJoinStatus == .usable {
                        if giftView.goodsType == 3 {
                            if self.activityModel?.activityCategory == .EACH_REACH_GIFT {
                                if activitySubtotal.giftDiscount > 0 {
                                    if activitySubtotal.deficiencyType == 1 && activitySubtotal.insufficientPrice > 0.0 {
                                        bottomView.priceDesLabel.text = "已领\(activitySubtotal.giftDiscount)件，" + "再买\(String(format: "¥ %.2f", activitySubtotal.insufficientPrice))元，可继续领取赠品"
                                    } else if activitySubtotal.deficiencyType == 2 && activitySubtotal.insufficientAmount > 0 {
                                        bottomView.priceDesLabel.text = "已领\(activitySubtotal.giftDiscount)件，" + "再买\(activitySubtotal.insufficientAmount)件，可继续领取赠品"
                                    } else {
                                        bottomView.priceDesLabel.text = "已满足领取赠品条件"
                                    }
                                } else {
                                    bottomView.priceDesLabel.text = "已满足领取赠品条件"
                                }
                            } else {
                                if activitySubtotal.giftDiscount > 0 {
                                    bottomView.priceDesLabel.text = "已领\(activitySubtotal.giftDiscount)件"
                                } else {
                                    bottomView.priceDesLabel.text = "已满足领取赠品条件"
                                }
                            }
                        } else {
                            if activitySubtotal.deficiencyType == 1 && activitySubtotal.insufficientPrice > 0.0 {
                                bottomView.priceDesLabel.text = "已优惠\(String(format: "¥ %.2f", activitySubtotal.discountPrice))元，" + "再买\(String(format: "¥ %.2f", activitySubtotal.insufficientPrice))元，可享受满减优惠"
                            } else if activitySubtotal.deficiencyType == 2 && activitySubtotal.insufficientAmount > 0 {
                                bottomView.priceDesLabel.text = "已优惠\(String(format: "¥ %.2f", activitySubtotal.discountPrice))元，" + "再买\(activitySubtotal.insufficientAmount)件，可享受满减优惠"
                            } else {
                                bottomView.priceDesLabel.text = "已优惠\(String(format: "¥ %.2f", activitySubtotal.discountPrice))元"
                            }
                        }
                    } else {
                        bottomView.priceDesLabel.text = "快去选购商品参加活动吧"
                    }
                } else if activityModel.activityType == .COUPON {
                    if activitySubtotal.activityJoinStatus == .selectable {
                        if activitySubtotal.afterDiscountPrice <= 0 {
                            bottomView.priceDesLabel.text = "快去选购商品参加活动吧"
                        } else {
                            if activitySubtotal.deficiencyType == 1 {
                                bottomView.priceDesLabel.text = "再买\(String(format: "¥ %.2f", activitySubtotal.insufficientPrice))元，可享受优惠"
                            } else if activitySubtotal.deficiencyType == 2 {
                                bottomView.priceDesLabel.text = "再买\(activitySubtotal.insufficientAmount)件，可享受优惠"
                            }
                        }
                    } else if activitySubtotal.activityJoinStatus == .usable {
                        bottomView.priceDesLabel.text = "已满足优惠条件，下单可使用该券"
                    } else {
                        bottomView.priceDesLabel.text = "快去选购商品参加活动吧"
                    }
                } else {
                    resetButtomViewDisplayTextStyle()
                }
            } else {
                resetButtomViewDisplayTextStyle()
            }
        }
    }
    
    // MARK: - Properties
    
    lazy var headerView = ActivityDetailHeaderView()
    lazy var giftView = ActivityGiftBuyView().then {
        $0.linkPage = .dailyTopic
    }
    
    lazy var bottomView = ActivityDetailBottom().then { bottom in
        bottom.si.addTopShadow(color: UIColor.adapterColor("#808080", 0.2), shadowPathRect: CGRect(x: 0, y: -2, width: QWidthScreen, height: 8), shadowRadius: 8, shadowOpacity: 1)
        bottom.isGoodspoPop = false
        bottom.jumpCartBlock = { [weak self] in
            guard let self = self else { return }
            if QLink.hasJumpLogin() {
                if let cartVC = self.navigationController?.viewControllers.first(where: { $0.self.isKind(of: CartVC.self) }) {
                    self.navigationController?.popToViewController(cartVC, animated: true)
                } else {
                    let cartVC = CartVC()
                    QLink.link(cartVC)
                }
            }
        }
        bottom.buyBlock = { [weak self] in
            guard let self = self else { return }
            if QLink.hasJumpLogin() {
                if self.giftView.goodsType != 1 {
                    self.lifeViewModel.fetchActivityGifts(activityCode: self.activityCode ?? "",
                                                          source: self.giftView.giftStatus == -1 ? .nomal : .cart)
                }
                self.giftView.show()
            }
        }
    }
    
    lazy var sortView: ResultGoodsSortView = {
        let sortView = ResultGoodsSortView()
        sortView.sortViewType = SortViewType.goods
        sortView.backgroundColor = .xFAFAFA
        return sortView
    }()
    
    lazy var goodsCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        //        layout.estimatedItemSize = GoodsResultItemCell.cellSize()
        layout.minimumLineSpacing = 0
        let bottom: CGFloat = self.source == .exchange ? QHeightBottom + 20 : QHeightBottom + 64 + 20
        layout.sectionInset = UIEdgeInsets(top: 0, left: 0, bottom: bottom, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.si.collectionViewDefault()
        collectionView.backgroundColor = UIColor(hex: 0xFAFAFA)
        collectionView.alwaysBounceVertical = true
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.register(cellWithClass: GoodsResultItemCell.self)
        collectionView.accessibilityValue = kContentListValue
        //        collectionView.emptyMessage = "暂无内容，先看看别的吧"
        collectionView.isSkeletonable = true
        return collectionView
    }()
    
    deinit {
        QNotification.removeObserver(self)
        QViewModel.instanceViewModel.globalActivityCode = ""
    }
}

extension GoodsActivityDetailListVC: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return viewModel?.dataGoodsActivityVariable.value.list?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: GoodsResultItemCell.self, for: indexPath)
        cell.containerView.activityDisplayAndAdvanceLableView.isShowActivity = false
        cell.containerView.isOperatorAdvertise = true
        if let goods = viewModel?.dataGoodsActivityVariable.value.list {
            cell.config(model: goods[indexPath.row])
            cell.cartClosure = { [weak self] actionCell in
                if QLink.hasJumpLogin() {
                    guard let `self` = self,
                          let actionIndexPath = self.goodsCollectionView.indexPath(
                            for: actionCell
                          )
                    else { return }
                    /// 活动中的组合商品加购
                    if goods[actionIndexPath.row].isCombo, let code = activityCode {
                        self.lifeViewModel.comboAddToCart(combSku: goods[actionIndexPath.row], activityCode: code)
                    } else {
                        self.showSKUSelectionView(at: actionIndexPath)
                    }
                }
            }
            cell.redeemClosure = { [weak self] actionCell in
                if QLink.hasJumpLogin() {
                    guard let `self` = self,
                          let actionIndexPath = self.goodsCollectionView.indexPath(
                            for: actionCell
                          )
                    else { return }
                    self.showSKUSelectionView(at: actionIndexPath, usageChannel: .EXCHANGE)
                }
            }
            // 兑换按钮
            cell.hiddenRedeemButtonView = source == GoodsActivityDetailSource.exchange ? false : true
            //            cell.hiddenRedeemButtonView = self.source == GoodsActivityDetailSource.coupon ? false : true
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if let goods = viewModel?.dataGoodsActivityVariable.value.list, indexPath.row < goods.count {
            if let model = goods[safe: indexPath.row] {
                return GoodsResultItemCell.cellCombinedSize(spuType: model.spuType)
            } else {
                return .zero
            }
        }
        return GoodsResultItemCell.cellSize()
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        guard let item = viewModel?.dataGoodsActivityVariable.value.list?[safe: indexPath.item] else { return }
        if item.isCombo {
        } else {
            let vcModel = GoodsLinkModel(spuType: item.spuType, spuCode: item.spuCode, sourcePage: "优惠活动商品列表页")
            QLink.linkGoodsVC(from: vcModel)
        }
    }
}

extension GoodsActivityDetailListVC: SkeletonCollectionViewDataSource {
    func collectionSkeletonView(_ skeletonView: UICollectionView, cellIdentifierForItemAt indexPath: IndexPath) -> ReusableCellIdentifier {
        return String(describing: GoodsResultItemCell.self)
    }
    
    func collectionSkeletonView(_ skeletonView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return 5
    }
    
    func collectionSkeletonView(_ skeletonView: UICollectionView, skeletonCellForItemAt indexPath: IndexPath) -> UICollectionViewCell? {
        return skeletonView.dequeueReusableCell(withClass: GoodsResultItemCell.self, for: indexPath)
    }
}
