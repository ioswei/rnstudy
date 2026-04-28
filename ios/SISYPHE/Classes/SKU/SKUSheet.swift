//
//  SKUSheet.swift
//  SISYPHE
//
//  Created by 张传海 on 2024/12/23.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
// - SKU弹窗

import UIKit
import SiSYPHEUIKit
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QWidthScreen
import class RxSwift.DisposeBag

class SKUSheet: QModalView {
    
    private let contentHeight = QHeightScreen - 124.sfit
    
    /// 头部小手柄
    private lazy var handleBar: SISheetHanderView = {
        let handle = SISheetHanderView()
        return handle
    }()
    
    private lazy var bookHead: SKUBookInfoHeader = {
        let head = SKUBookInfoHeader()
        return head
    }()
    
    private lazy var footer: SKUBottomButtonsView = {
        let footer = SKUBottomButtonsView()
        footer.delegate = self
        return footer
    }()
    
    /// 单品赠送
    private lazy var giftView: SKUNewGiveGiftsView = {
        let giftView = SKUNewGiveGiftsView()
        giftView.delegate = self
        return giftView
    }()
    
    private lazy var collectionView: UICollectionView = {
        let layout = VerticalLeftAlignmentFlowLayout()
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.backgroundColor = .white
        collectionView.showsVerticalScrollIndicator = false
        collectionView.allowsMultipleSelection = true
        collectionView.register(cellWithClass: SKUNewCounterCell.self)
        collectionView.register(cellWithClass: SKUNewPromotionCell.self)
        collectionView.register(cellWithClass: SKUNewPropertyCell.self)
        collectionView.register(cellWithClass: SKUNewGoodsGroupCell.self)
        collectionView.register(cellWithClass: UICollectionViewCell.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionHeader,
                                withClass: SKUNewPropertyNameView.self)
        collectionView.register(supplementaryViewOfKind: UICollectionView.elementKindSectionFooter,
                                withClass: UICollectionReusableView.self)
        return collectionView
    }()
    
    private let viewModel = SKUViewModel()
    
    private var sectionTypes: [SkuShowType] = []
    
    private weak var parentVC: UIViewController?
    
    /// 加入购物车成功回调
    var addToCartSucc: ((CartAddModel) -> Void)?
    
    /// 切换sku之后，在弹窗diss回调，skuCode 和、spuCode、数量都没变，不会调用
    var skuUpdated: ((SKUInfoModel?, Int) -> Void)?
    
    /// 修改sku回调完成（一般购物车修改sku，点击确认按钮调用），skuCode 和、spuCode、数量都没变，不会调用
    var modifySkuUpdated: ((SKUInfoModel?, Int) -> Void)?
        
    /// 规格选择器初始化并弹起
    /// - Parameters:
    ///   - viewController: 从哪个视图控制器弹起
    ///   - spuCode: spuCode
    ///   - skuCode: skuCode
    ///   - quantity: 数量
    ///   - usageChannel: 使用场景
    ///   - goodsType: 商品类型
    ///   - exchangeModel: 兑换商品信息
    ///   - activityCode: 活动编码  活动商品列表使用
    ///   - snapshotModel: 快照信息
    ///   - showSheet: 是否弹起弹窗 默认不需要
    convenience init(from viewController: UIViewController? = nil,
                     spuCode: String? = nil,
                     skuCode: String? = nil,
                     quantity: Int = 1,
                     usageChannel: SkuUsageChannel = .CART,
                     goodsType: SkuGoodsType = .SKU,
                     exchangeModel: ProductActivityModel? = nil,
                     activityCode: String? = nil,
                     snapshotModel: SKUInfoModel? = nil,
                     showSheet: Bool = false) {
        self.init(frame: .zero)
        if let snapshotModel = snapshotModel {
            bookHead.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
                make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
                make.height.equalTo(SKUBookInfoHeader.cellHeight(spuType: snapshotModel.spuType))
                make.top.equalTo(handleBar.snp.bottom)
            }
            bookHead.setupSkuModel(snapshotModel)
            bookHead.toggleChooseCurrentHidden(true)
        }
        viewModel.spuCode = spuCode ?? ""
        viewModel.skuCode = skuCode  ?? ""
        viewModel.quantity = quantity
        viewModel.usageChannel = usageChannel
        viewModel.goodsType = goodsType
        viewModel.externalExchangeModel = exchangeModel
        viewModel.externalActivityCode = activityCode
        viewModel.externaQuantity = quantity
        let viewController = viewController == nil ? Self.getCurrentVC() : viewController
        parentVC = viewController
        getDataDealShowSheet(showSheet)
    }
    
    override func viewLayout() {
        super.viewLayout()
        bind()
        backViewHeight = contentHeight
        
        backView.addSubviews([handleBar, bookHead, footer, collectionView])
        handleBar.snp.makeConstraints { make in
            make.left.top.right.equalToSuperview()
            make.height.equalTo(SISheetHanderView.handerHeight())
        }
        
        bookHead.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.height.equalTo(SKUBookInfoHeader.cellHeight(spuType: 1))
            make.top.equalTo(handleBar.snp.bottom)
        }
        
        footer.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
            make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
            make.bottom.equalToSuperview()
            make.height.equalTo(SKUBottomButtonsView.cellHeight())
        }
        
        collectionView.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.right.equalToSuperview()
            make.bottom.equalTo(footer.snp.top)
            make.top.equalTo(bookHead.snp.bottom)
        }
        
    }
    
    private func bind() {
        backView.emptyTapBlock = { [weak self] in
            guard let self = self else { return }
            self.refreshAll()
        }
        
        viewModel.toastStateObject.subscribe(onNext: { string, state in
//            guard let self = self else { return }
            SIToast.makeToast(string, state, false, .window)
        }).disposed(by: rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { [weak self] (action) in
            guard let self = self else { return }
            switch action {
            case .refresh:
                self.backView.si.removeEmptyView()
                self.fetchSectionTypes()
            case .lost:
                self.backView.si.reloadEmptyView(.lost)
            case .failed:
                self.backView.si.reloadEmptyView(.faild)
            case .next(let resp):
                if let actionType = resp as? SkuActionType {
                    switch actionType {
                    case .addToCart(let resp):
                        /// 加入购物车成功
                        self.addToCartSucc?(resp)
                        self.dismiss()
                    case .buy(let input):
                        /// 立即购买
                        /// 立即支付
                        let confirmOrderVC = ConfirmOrderVC()
                        confirmOrderVC.viewModel.calculatorInput = input
                        confirmOrderVC.source = .buy
                        si.getCurrentVC()?.navigationController?.pushViewController(confirmOrderVC, animated: true)
                        self.dismiss()
                    case .dismissSheet:
                        /// 关闭弹窗
                        self.dismiss()
                    case .exchange(input: let input):
                        /// 去兑换
                        let confirmOrderVC = ConfirmOrderVC()
                        confirmOrderVC.viewModel.calculatorInput = input
                        confirmOrderVC.source = .exchange
                        si.getCurrentVC()?.navigationController?.pushViewController(confirmOrderVC, animated: true)
                        self.dismiss()
                    }
                }
            default:
                break
            }
        }).disposed(by: rx.disposeBag)
        
        ///动态信息
        viewModel.dynamicsRelay.subscribe(onNext: { [weak self] model in
            guard let self = self else { return }
            self.fetchSectionTypes()
            DispatchQueue.main.async {
                self.si.dismissHud()
                self.parentVC?.view.si.dismissHud()
            }
        }).disposed(by: rx.disposeBag)
        
        viewModel.dismissHudObject.subscribe(onNext: { [weak self] (action) in
            guard let self = self else { return }
            self.parentVC?.view.si.dismissHud()
            DispatchQueue.main.async {
                self.si.dismissHud()
            }
        }).disposed(by: rx.disposeBag)
        
    }
    
    /// 刷新所有数据
    private func refreshAll() {
        DispatchQueue.main.async {
            self.si.addHud()
        }
        viewModel.getAllData()
    }
    
    /// 仅仅刷新基础信息数据
    private func refreshBaseInfo() {
        DispatchQueue.main.async {
            self.si.addHud()
        }
        viewModel.getSelectorInfo().subscribe(onNext: { [weak self]
            _ in
            guard let self = self else { return }
            DispatchQueue.main.async {
                self.si.dismissHud()
            }
        }).disposed(by: rx.disposeBag)
    }
    
    /// 仅仅刷新动态数据  选择规格调用
    private func refreshDynamics(_ showLaoding: Bool = true) {
        if showLaoding {
            DispatchQueue.main.async {
                self.si.addHud()
            }
        }
        viewModel.getDynamics().subscribe(onNext: { [weak self]
            _ in
            guard let self = self else { return }
            self.fetchSectionTypes()
            DispatchQueue.main.async {
                self.si.dismissHud()
                self.parentVC?.view.si.dismissHud()
            }
        }).disposed(by: rx.disposeBag)
    }
    
    func fetchSectionTypes() {
        sectionTypes.removeAll()
        guard let mainInfo = viewModel.mianRelay.value else { return }
        if !mainInfo.salePropertyList.isEmpty {
            let salePropertyList = mainInfo.salePropertyList
            
            bookHead.toggleChooseCurrentHidden(true)
            
            ///只有一个规格时 不显示
            if mainInfo.skuInfoList.count > 1 || mainInfo.skuInfoList.count == 1 && !(mainInfo.skuInfoList.first?.comboCodeList.isEmpty ?? false) {
                ///规格 销售属性
                for _ in salePropertyList {
                    sectionTypes.append(.sku)
                }
                
                bookHead.toggleChooseCurrentHidden(false)
            }
            
        }
        
        /// 当前展示的组合商品
        if !viewModel.currentCombos.isEmpty {
            ///规格 组合商品属性
            sectionTypes.append(.combo)
        }
        
        ///购买数量
        sectionTypes.append(.counter)
        
        if let dynamicsValue = viewModel.dynamicsRelay.value, !dynamicsValue.activityInfo.activityList.isEmpty {
            ///优惠活动
            sectionTypes.append(.promotion)
        }
        
        /// 头部显示
        if let combo = viewModel.selectCombSku, viewModel.goodsType == .COMBO {
            bookHead.setupComboSkuModel(combo)
        } else {
            bookHead.snp.remakeConstraints { make in
                make.left.equalToSuperview().offset(SpacingMacro.spacing_m)
                make.right.equalToSuperview().offset(-SpacingMacro.spacing_m)
                make.height.equalTo(SKUBookInfoHeader.cellHeight(spuType: viewModel.currentSkuCodeModel?.spuType ?? 1))
                make.top.equalTo(handleBar.snp.bottom)
            }
            bookHead.setupSkuModel(viewModel.currentSkuCodeModel)
        }
        
        ///判断单品活动 展示
        if let dynamicsValue = viewModel.dynamicsRelay.value, let currentSingle = dynamicsValue.activityInfo.singleReachGiftActivityList.first {
            
            ///设置当前选中的单品活动
            if currentSingle.activityJoinStatus == .USABLE {
                viewModel.selectSingleReachGiftActivity = currentSingle
            }
            
            giftView.setupGiftModel(currentSingle)
            updateGift(show: true)
        } else {
            
            viewModel.selectSingleReachGiftActivity = nil
            viewModel.selectedSingleGiftModels = []
            
            updateGift(show: false)
        }
        
        ///按钮
        if let dynamicsValue = viewModel.dynamicsRelay.value, let bottomInfo = dynamicsValue.bottomInfo, !bottomInfo.buttonList.isEmpty {
            collectionView.snp.updateConstraints { make in
                make.bottom.equalTo(footer.snp.top)
            }
            footer.setupButtons(bottomInfo)
        } else {
            collectionView.snp.updateConstraints { make in
                make.bottom.equalTo(footer.snp.top).offset(SKUBottomButtonsView.cellHeight())
            }
        }
        
        collectionView.si.reloadData()
    }
    
    /// 更新显示单品赠送活动
    private func updateGift(show: Bool) {
        if show {
            backView.addSubview(giftView)
            giftView.snp.makeConstraints { make in
                make.height.equalTo(SKUGiveGiftsView.cellHeight())
                make.left.right.equalToSuperview()
                make.top.equalTo(bookHead.snp.bottom).offset(SpacingMacro.spacing_xs)
            }
            
            collectionView.snp.updateConstraints { maker in
                maker.top.equalTo(bookHead.snp.bottom).offset(SKUGiveGiftsView.cellHeight() + SpacingMacro.spacing_xs)
            }
        } else {
            if let _ = giftView.superview {
                giftView.removeFromSuperview()
                collectionView.snp.updateConstraints { maker in
                    maker.top.equalTo(bookHead.snp.bottom).offset(0)
                }
            }
        }
    }
    
    /// 获取数据并且处理是否弹出逻辑
    private func getDataDealShowSheet(_ showSheet: Bool = false) {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return
        }
        if viewModel.usageChannel == .CART {
            parentVC?.view.si.addHud()
            viewModel.shoppingCartSceneGetData(getSelectorInfoHandler: { [weak self] (resp, show) in
                guard let self = self else { return }
                if show {
                    self.refreshDynamics(false)
                    self.linkPage = .custom(self.parentVC)
                    if showSheet || show {
                        self.show()
                    }
                    if let hud = self.parentVC?.view.hudView {
                        self.parentVC?.view.bringSubviewToFront(hud) // 将hudView置于最上层
                    }
                }
            }, addCartHandler: { resp in
                /// 加入购物车回调
                if let resp = resp {
                    self.addToCartSucc?(resp)
                }
                self.parentVC?.view.si.dismissHud()
            }, failHandler: { resp in
                self.parentVC?.view.si.dismissHud()
                SIToast.makeToast(resp.message ?? "获取数据失败", .failure, false, .window)
            })
        } else {
            linkPage = .custom(self.parentVC)
            refreshAll()
            if showSheet {
                self.show()
            }
       }
    }
    
    /// 更换使用场景
    /// - Parameters:
    ///   - usageChannel: 使用场景
    ///   - show: 是否需要弹起( 加入购物车场景，并且可选规格只有一个的时候，强制不会弹起)
    public func changingUsageShow(usageChannel: SkuUsageChannel, showSheet: Bool = true) {
        viewModel.usageChannel = usageChannel
        getDataDealShowSheet(showSheet)
    }
    
    override func dismiss() {
        if let currentSkuCodeModel = viewModel.currentSkuCodeModel,
            currentSkuCodeModel.skuCode != viewModel.skuCode ||
            currentSkuCodeModel.spuCode != viewModel.spuCode ||
            viewModel.quantity != viewModel.externaQuantity {
            skuUpdated?(currentSkuCodeModel, viewModel.quantity)
        } else {
            if viewModel.quantity != viewModel.externaQuantity {
                skuUpdated?(nil, viewModel.quantity)
            }
        }
        super.dismiss()
    }
    
    deinit {
        print("被释放掉")
    }
}

// MARK: - UICollectionViewDataSource, UICollectionViewDelegateFlowLayout, UIScrollViewDelegate

extension SKUSheet: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout, UIScrollViewDelegate {
    
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return sectionTypes.count
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        guard let mianValue = viewModel.mianRelay.value else { return 0 }
        if let key = sectionTypes[safe: section] {
            switch key {
            case .sku:
                return mianValue.salePropertyList[safe: section]?.propertyValues.count ?? 0
            case .combo:
                return 1
            case .counter:
                return 1
            case .promotion:
                return 1
            }
        }
        
        return 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        
        if let key = sectionTypes[safe: indexPath.section] {
            switch key {
            case .sku:
                guard let mianValue = viewModel.mianRelay.value else {
                    return collectionView.dequeueReusableCell(withClass: UICollectionViewCell.self, for: indexPath)
                }

                let skuItems = mianValue.salePropertyList[safe: indexPath.section]?.propertyValues
                let showText = skuItems?[safe: indexPath.row]?.showText ?? ""
                let isEnabel = skuItems?[safe: indexPath.row]?.isEnabel ?? true
                var sku = mianValue.skuInfoList.filter({ $0.saleProperty == showText }).first
                
                let cell = collectionView.dequeueReusableCell(withClass: SKUNewPropertyCell.self, for: indexPath)
                cell.nameButton.setTitle(showText, for: .normal)
                cell.saleStatusLabel.isHidden = true
                
                if mianValue.salePropertyList.count > 1 {
                    ///如果有多属性
                    var currentSkuList = viewModel.currentSelectedSku.isEmpty ? viewModel.currentSkuCodeModel?.salePropertyGroup ?? [] : viewModel.currentSelectedSku
                    if mianValue.salePropertyList.count <= currentSkuList.count {
                        currentSkuList[indexPath.section] = showText
                    } else if currentSkuList.count > 0 {
                        currentSkuList.insert(showText, at: indexPath.section)
                    }
                    
                    let currentSaleProperty = currentSkuList.joined(separator: "-")
                    sku = mianValue.skuInfoList.filter({ $0.saleProperty == currentSaleProperty }).first
                    
                }
                
                if sku?.salePropertyStatus == .STOP_SALE {
                    cell.nameButton.isEnabled = false
                    cell.statusLabel.isHidden = true
                    cell.nameButton.setTitleColor(.color_text_icon_black_4, for: .normal)
                } else if sku?.salePropertyStatus == .TIMED_SALE {
                    cell.nameButton.isEnabled = true
                    cell.nameButton.setTitleColor(.color_text_icon_black_1, for: .normal)
                    cell.statusLabel.isHidden = true
                    cell.saleStatusLabel.isHidden = false
                } else if sku?.salePropertyStatus == .SOLD_OUT {
                    cell.nameButton.isEnabled = true
                    cell.nameButton.setTitleColor(.color_text_icon_black_5, for: .normal)
                    cell.statusLabel.isHidden = false
                    cell.statusLabel.text = "缺货"
                } else {
                    cell.nameButton.isEnabled = true
                    cell.nameButton.setTitleColor(.color_text_icon_black_1, for: .normal)
                    cell.statusLabel.isHidden = true
                }
                
                cell.nameButton.isEnabled = isEnabel
                
                if viewModel.goodsType == .COMBO {
                    cell.isCellSelected = false
                } else {
                    cell.isCellSelected = skuItems?[safe: indexPath.row]?.defaultChecked ?? false
                }
                
                return cell
            case .combo:
                ///优惠组合
                let cell = collectionView.dequeueReusableCell(withClass: SKUNewGoodsGroupCell.self, for: indexPath) as SKUNewGoodsGroupCell
                cell.selectDelegate = self
                cell.selectedGoodsItem = viewModel.selectCombSku
                cell.groupGoodsList = viewModel.currentCombos
                return cell
            case .counter:
                //购买数量设置
                guard let dynamicsValue = viewModel.dynamicsRelay.value else {
                    return collectionView.dequeueReusableCell(withClass: UICollectionViewCell.self, for: indexPath)
                }
                
                let cell = collectionView.dequeueReusableCell(withClass: SKUNewCounterCell.self, for: indexPath) as SKUNewCounterCell
                cell.counterDelegate = self
                cell.counter.number = viewModel.quantity
                cell.setupLimitModel(dynamicsValue.purchaseLimitInfo)
                cell.setupCounterStaute(viewModel.currentSkuCodeModel, viewModel.selectCombSku)
                return cell
            case .promotion:
                //优惠活动
                guard let dynamicsValue = viewModel.dynamicsRelay.value else {
                    return collectionView.dequeueReusableCell(withClass: UICollectionViewCell.self, for: indexPath)
                }
                let cell = collectionView.dequeueReusableCell(withClass: SKUNewPromotionCell.self, for: indexPath) as SKUNewPromotionCell
                cell.activities = dynamicsValue.activityInfo.activityList
                cell.selectedDelegate = self
                return cell
            }
        }
        return collectionView.dequeueReusableCell(withClass: UICollectionViewCell.self, for: indexPath)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {
        
        if let key = sectionTypes[safe: indexPath.section] {
            switch key {
            case .sku:
                guard let mianValue = viewModel.mianRelay.value else { return .zero }
                let skuItems = mianValue.salePropertyList[safe: indexPath.section]?.propertyValues
                return SKUNewPropertyCell.cellSize(by: skuItems?[safe: indexPath.row]?.showText ?? "")
            case .combo:
                ///组合商品
                if !viewModel.currentCombos.isEmpty, let last = viewModel.currentCombos.last {
                    return CGSize(width: SKUNewGoodsGroupCell.cellWidth, height: last.frame.maxY + 12.sfit)
                }
                return CGSize(width: SKUNewGoodsGroupCell.cellWidth, height: 0)
            case .counter:
                guard let dynamicsValue = viewModel.dynamicsRelay.value else { return .zero }
                return SKUNewCounterCell.size(dynamicsValue.purchaseLimitInfo)
            case .promotion:
                //优惠活动
                guard let dynamicsValue = viewModel.dynamicsRelay.value else { return .zero }
                let goodsActivity = dynamicsValue.activityInfo.activityList
                return SKUNewPromotionCell.cellSize(goodsActivity)
            }
        }
        
        return .zero
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
//                if sectionModel.count <= section {
//                    return .zero
//                }
//                if let cellType:SKUComponentSectionType = sectionModel[safe: section]?.model, cellType == .sku {
//                    return 16
//                }
        return SpacingMacro.spacing_s
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        minimumLineSpacingForSectionAt section: Int) -> CGFloat {
//                if sectionModel.count <= section {
//                    return .zero
//                }
//                if let cellType:SKUComponentSectionType = sectionModel[safe: section]?.model, cellType == .sku {
//                    return 12
//                }
        return SpacingMacro.spacing_s
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        insetForSectionAt section: Int) -> UIEdgeInsets {
//                if sectionModel.count <= section {
//                    return .zero
//                }
//                if let cellType:SKUComponentSectionType = sectionModel[safe: section]?.model {
//                    if cellType == .sku {
//                        return UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
//                    } else if cellType == .skuGoodsGroup {
//                        return UIEdgeInsets(top: 8, left: 0, bottom: 0, right: 0)
//                    }
//                }
        if let key = sectionTypes[safe: section], key == .sku {
            return UIEdgeInsets(top: SpacingMacro.spacing_s, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m)
        } else {
            return UIEdgeInsets(top: SpacingMacro.spacing_l, left: SpacingMacro.spacing_m, bottom: 0, right: SpacingMacro.spacing_m)
        }
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        viewForSupplementaryElementOfKind kind: String,
                        at indexPath: IndexPath) -> UICollectionReusableView {
        if let key = sectionTypes[safe: indexPath.section], kind == UICollectionView.elementKindSectionHeader {
            if key == .sku, let mianValue = viewModel.mianRelay.value {
                let nameView = collectionView.dequeueReusableSupplementaryView(ofKind: kind,
                                                                               withClass: SKUNewPropertyNameView.self,
                                                                               for: indexPath)
                let name = mianValue.salePropertyList[safe: indexPath.section]?.propertyName ?? "规格"
                nameView.titleLabel.text = name
                return nameView
            }
        }
        
        return collectionView.dequeueReusableSupplementaryView(ofKind: kind, withClass: UICollectionReusableView.self, for: indexPath)
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForHeaderInSection section: Int) -> CGSize {
        
        if let key = sectionTypes[safe: section] {
            if key == .sku {
                return SKUNewPropertyNameView.size
            }
        }
        return .zero
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        referenceSizeForFooterInSection section: Int) -> CGSize {
        return .zero
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        
        if sectionTypes.count <= indexPath.section {
            return
        }
        
        ///切换规格
        if let key = sectionTypes[safe: indexPath.section], key == .sku, let mianValue = viewModel.mianRelay.value {
            let skuItems = mianValue.salePropertyList[safe: indexPath.section]?.propertyValues
            let skuKey = mianValue.salePropertyList[safe: indexPath.section]?.propertyName ?? ""
            let showText = skuItems?[safe: indexPath.row]?.showText ?? ""
            let isEnabel = skuItems?[safe: indexPath.row]?.isEnabel ?? true
//            let sku = viewModel.mianRelay.value.skuInfoList.filter({ $0.saleProperty == showText }).first
            let defaulCheck = skuItems?[safe: indexPath.row]?.defaultChecked ?? false
            let toggleCombo = viewModel.goodsType == .COMBO
            if isEnabel {
                viewModel.setupSkusStaute(showText, skuKey)
                ///动态信息刷行
                if (!defaulCheck || toggleCombo) && viewModel.currentSkuCodeModel != nil {
                    refreshDynamics(true)
                }
            }
            
        }
        
    }
    
    func scrollViewWillBeginDragging(_ scrollView: UIScrollView) {
        endEditing(true)
    }
    
}

// MARK: - 优惠组合
extension SKUSheet: SKUComboSelectedDelegate {
    
    func selectedGoodsGroup(_ model: SKUComModel) {
        viewModel.goodsType = .COMBO
        viewModel.selectCombSku = model
        ///动态信息刷新
        refreshDynamics(true)
        
//        viewModel.resultObject.onNext(.refresh(nil))
    }
    
    func cancleSelectGoodsGroup() {
        viewModel.goodsType = .SKU
        viewModel.selectCombSku = nil
        ///还需取消所有选中sku
//        viewModel.resetAllSkuProperty("", "")
        ///动态信息刷新
        refreshDynamics(true)
    }
    
    
}

// MARK: - 步进器数量更新
extension SKUSheet: SKUNewCounterCountUpdateDelegate {
    
    func counterCountUpdated(_ count: Int) {
        if count != viewModel.quantity {
            viewModel.quantity = count
            ///动态信息刷新
            refreshDynamics(true)
        }
        
    }
    
}

// MARK: - 单品赠送
extension SKUSheet: SKUNewGiveGiftsDelegate {
    
    /// 选中赠品
    /// - Parameter model: 模型
    func selectedGiftActionDelegate(_ model: SKUActivityDetailModel) {
        
        let activityModel = ProductActivityModel()
        activityModel.activityCategory = model.activityCategory.toggleLifeModelCategory
        activityModel.activityCode = model.activityCode
        if let combo = viewModel.selectCombSku, viewModel.goodsType == .COMBO {
            activityModel.buySkuCode = combo.comboCode
        } else if let sku = viewModel.currentSkuCodeModel {
            activityModel.buySkuCode = sku.skuCode
        }
        activityModel.buyAmount = viewModel.quantity
        
        
        let selectGiftVC = ActivityGiftsVC()
        selectGiftVC.selectedGiftModels = viewModel.selectedSingleGiftModels
        selectGiftVC.userCancelAll = viewModel.selectedSingleGiftModels?.count ?? 0 < 1 ? 1 : 0
        selectGiftVC.isChoseComb = viewModel.goodsType == .COMBO
        selectGiftVC.activityModel = activityModel
        QLink.link(selectGiftVC)
        selectGiftVC.selectedGiftsModelsBlock = { [weak self] giftsModels in
            guard let self = self else { return }
            self.viewModel.selectedSingleGiftModels = giftsModels
        }
        
    }
    
}

// MARK: - 优惠活动切换

extension SKUSheet: SKUNewSelectionClosureDelegate {
    
    /// 切换选中的优惠活动
    /// - Parameter model: 模型
    func selectionClosure(_ model: SKUActivityDetailModel) {
        
        if let dynamics = viewModel.dynamicsRelay.value, model.activityCode != viewModel.selectActivity?.activityCode {
            dynamics.activityInfo.activityList.forEach({
                
                if $0.activityCode == model.activityCode {
                    $0.activityJoinStatus = .SELECTED
                } else if $0.activityJoinStatus == .SELECTED {
                    $0.activityJoinStatus = .USABLE
                }
                
            })
            
            viewModel.dynamicsRelay.accept(dynamics)
            
            viewModel.selectedGiftModels = model.toggleGiftModelToCartAddModel()
            
            viewModel.selectActivity = model
            
//            refreshDynamics(true)
            
            /// 添加loading
            DispatchQueue.main.async {
                self.si.addHud()
            }
            
            viewModel.getCalcActivePrice()
            
            
        }
        
    }
    
    
    /// 切换当前赠品选中
    /// - Parameter model: 活动模型
    func toggleSelectedActivityGifts(_ model: SKUActivityDetailModel?) {
        
        let activityModel = ProductActivityModel()
        activityModel.activityCategory = model?.activityCategory.toggleLifeModelCategory ?? .UNKOWN
        activityModel.activityCode = model?.activityCode ?? ""
        if let combo = viewModel.selectCombSku, viewModel.goodsType == .COMBO {
            activityModel.buySkuCode = combo.comboCode
        } else if let sku = viewModel.currentSkuCodeModel {
            activityModel.buySkuCode = sku.skuCode
        }
        activityModel.buyAmount = viewModel.quantity
        
        let currentGifts = model?.toggleGiftModelToCartAddModel()
        
        let selectGiftVC = ActivityGiftsVC()
        selectGiftVC.selectedGiftModels = currentGifts
        selectGiftVC.userCancelAll = currentGifts?.count ?? 0 < 1 ? 1 : 0
        selectGiftVC.isChoseComb = viewModel.goodsType == .COMBO
        selectGiftVC.activityModel = activityModel
        QLink.link(selectGiftVC)
        selectGiftVC.selectedGiftsModelsBlock = { [weak self] giftsModels in
            guard let self = self else { return }
            self.viewModel.selectedGiftModels = giftsModels
        }
        
    }
    
}

// MARK: - 底部按钮操作
extension SKUSheet: SKUBottomButtonsViewDelegate {
    func buttonAction(buttonType: SKUButtonType) {
        switch buttonType {
        case .CART:
            /// 加入购物车
            si.addHud()
            viewModel.addToCart()
        case .PRESALE_NOT_STARTED:
           /// 预售未开始
            break
        case .BUY_PRESALE:
            /// 预售购买
            si.addHud()
            viewModel.jumpToConfirmOrder()
        case .PRESALE_SOLD_OUT:
            /// 预售售罄
            break
        case .ARRIVAL_REMINDER:
           /// 到货提醒
            si.addHud()
            viewModel.fetchRemindToggle()
        case .BUY_NOW:
            /// 立即购买
            si.addHud()
            viewModel.jumpToConfirmOrder()
        case .SECKILL_IN_PROGRESS:
            /// 商品正在秒杀，去看看
            if let seckillInfo = viewModel.dynamicsRelay.value?.bottomInfo?.seckillInfo {
                seckillInfo.linkType.linkJump(name: "", skipValue: seckillInfo.skipValue, subSkipType: 0, pageName: "规格选择器")
                dismiss()
            }
            break
        case .BUY_NOT_SUPPORTED,
                .SOLD_OUT:
            /// 商品不支持购买
            break
        case .BUY_NOW_DISABLED:
            /// 立即购买禁用
            break
        case .CART_DISABLED:
            /// 加入购物车禁用
            break
        case .TIMED_SALE:
            /// 定时开售
            break
        case .GO_EXCHANGE:
            /// 去兑换
            si.addHud()
            viewModel.jumpToConfirmOrder()
        case .CART_CONFIRM_CHANGE_SPEC:
            /// 选择规格 确认
            if let currentSkuCodeModel = viewModel.currentSkuCodeModel,
                currentSkuCodeModel.skuCode != viewModel.skuCode ||
                currentSkuCodeModel.spuCode != viewModel.spuCode ||
                viewModel.quantity != viewModel.externaQuantity {
                modifySkuUpdated?(currentSkuCodeModel, viewModel.quantity)
            } else {
                if viewModel.quantity != viewModel.externaQuantity {
                    modifySkuUpdated?(nil, viewModel.quantity)
                }
            }
            if  viewModel.currentSkuCodeModel == nil && viewModel.selectCombSku == nil {
                viewModel.toastStateObject.onNext(("请选择规格", .failure))
            } else {
                dismiss()
            }
        }
    }
}

// MARK: - Class Method

extension SKUSheet {
    
    @discardableResult
    /// 规格选择器弹起
    /// - Parameters:
    ///   - viewController: 从哪个视图控制器弹起
    ///   - spuCode: spuCode
    ///   - skuCode: skuCode
    ///   - quantity: 数量
    ///   - usageChannel: 使用场景
    ///   - goodsType: 商品类型
    ///   - exchangeModel: 兑换所需的活动类型
    ///   - activityCode: 活动编码  活动商品列表使用
    ///   - snapshotModel: 快照信息
    class func show(from viewController: UIViewController? = nil,
                    spuCode: String? = nil,
                    skuCode: String? = nil,
                    quantity: Int = 1,
                    usageChannel: SkuUsageChannel = .CART,
                    goodsType: SkuGoodsType = .SKU,
                    exchangeModel: ProductActivityModel? = nil,
                    activityCode: String? = nil,
                    snapshotModel: SKUInfoModel? = nil) -> SKUSheet? {
        if !SiSYPHEAuth.isSignIn {
            QLink.linkLogin()
            return nil
        }
        return SKUSheet(from: viewController,
                        spuCode: spuCode,
                        skuCode: skuCode,
                        quantity: quantity,
                        usageChannel: usageChannel,
                        goodsType: goodsType,
                        exchangeModel: exchangeModel,
                        activityCode: activityCode,
                        snapshotModel: snapshotModel,
                        showSheet: true)
    }
    
}

