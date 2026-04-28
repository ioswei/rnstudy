//
//  PromotionGroupCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/14.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.DisposeBag
import class RxSwift.MainScheduler
import class RxSwift.Observable
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import let SiSYPHEBase.QWidthScreen
import SiSYPHEUIKit
import SnapKit
import SwifterSwift
import Then
import UIKit

class PromotionGroupCell: UICollectionViewCell {
    var disposeBag = DisposeBag()
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
        self.bind()
    }
    
    /// 顶部营销活动已享:XXXXX
    lazy var promotionView = UIView().then { view in
        view.addSubview(self.checkButton)
        view.addSubview(self.typeButton)
        
        self.checkButton.snp.makeConstraints { maker in
            maker.left.equalTo(12)
            maker.height.width.equalTo(20)
            maker.centerY.equalTo(self.typeButton.snp.centerY)
        }
        self.typeButton.snp.makeConstraints { maker in
            maker.left.equalTo(self.checkButton.snp.right).offset(12)
            maker.top.equalToSuperview().offset(12)
            maker.size.equalTo(CGSize(width: 28, height: 16))
        }
        view.addSubview(self.actionButton)
        self.actionButton.setContentHuggingPriority(.required, for: .horizontal)
        self.actionButton.snp.makeConstraints { maker in
            maker.top.trailing.equalToSuperview()
            maker.width.equalTo(84)
        }
        view.addSubview(self.promotionLabel)
        self.promotionLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.typeButton.snp.right).offset(4)
            maker.right.equalTo(self.actionButton.snp.left).offset(-8)
            maker.centerY.equalTo(self.typeButton).offset(1)
        }
    }
    
    lazy var checkButton = NoHighlightButton().then { button in
        button.setImage(R.image.checkBoxNormal(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setImage(R.image.checkBoxDisable(), for: .disabled)
    }
    
    lazy var typeButton = UIButton.createActivityTaggingButton(at: .redBackground).then { button in
        button.setTitle("满赠", for: .normal)
    }
    
    lazy var promotionLabel = UILabel().then { label in
        label.textColor = .x333333
        label.font = .xRegular(12)
    }
    
    lazy var actionButton = UIButton().then { button in
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.color_text_icon_brand_primary, for: .normal)
        button.setTitle("选满赠商品", for: .normal)
        button.contentHorizontalAlignment = .right
        button.titleEdgeInsets = UIEdgeInsets(top: 4.5, left: 0, bottom: -4.5, right: 24)
        let arrow = UIImageView(image: EFIconFontSisypheTool.imageArrowRight(color: .color_text_icon_brand_primary, size: 12))
        button.addSubview(arrow)
        arrow.snp.makeConstraints { maker in
            maker.width.height.equalTo(12)
            maker.centerY.equalToSuperview().offset(4.5)
            maker.trailing.equalToSuperview().offset(-8)
        }
        button.addTarget(self, action: #selector(showActivityDetail), for: .touchUpInside)
    }
    
    lazy var primaryTableView = UITableView().then { tableView in
        tableView.isScrollEnabled = false
        tableView.separatorStyle = .none
        tableView.register(cellWithClass: PrimaryGoodsCell.self)
        tableView.register(cellWithClass: PromotionGroupPriceCell.self)
        tableView.register(cellWithClass: PromotionCombineCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    /// 底部活动赠品包括view
    lazy var activityView = UIView().then { view in
        let separator = UIView()
        separator.backgroundColor = UIColor.color_line_gray_2
        view.addSubviews([self.activityLabel, self.activityTableView, separator])
        separator.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(16)
            maker.top.equalToSuperview()
            maker.trailing.equalToSuperview().offset(-12)
            maker.height.equalTo(0.5).priority(.high)
        }
        self.activityLabel.snp.makeConstraints { maker in
            maker.leading.equalToSuperview().offset(12)
            maker.top.equalToSuperview().offset(14)
        }
        self.activityTableView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }
    
    lazy var activityLabel = UILabel().then { label in
        label.font = .xRegular(10)
        label.textColor = .x333333
        label.text = "满赠商品"
        label.isHidden = true
    }
    
    lazy var activityTableView = UITableView().then { tableView in
        tableView.isScrollEnabled = false
        tableView.separatorStyle = .none
        tableView.contentInset = UIEdgeInsets(top: 8, left: 0, bottom: 8, right: 0)
        tableView.register(cellWithClass: PromotionGoodsCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    var activity: CartPromotionModel? {
        didSet {
            guard let activity = self.activity else { return }
            if activity.isActivity {
                self.promotionView.isHidden = false
                self.promotionView.snp.updateConstraints { maker in
                    maker.height.equalTo(PromotionCombineCell.topPromotionViewH)
                }
                
                self.actionButton.isHidden = false
                self.checkButton.isHidden = false
                self.checkButton.isEnabled = true
                let actionWidth = activity.cartGroupDispayActionTitle.si.widthForComment(font: .xRegular(12))
                self.actionButton.snp.updateConstraints { maker in
                    maker.width.equalTo(actionWidth + 24)
                }
                self.actionButton.setTitle(activity.cartGroupDispayActionTitle, for: .normal)
                let type = activity.activityType == .COUPON ? "优惠劵" : activity.activityCategory.displayText
                self.typeButton.setTitle(type, for: .normal)
                self.typeButton.snp.remakeConstraints { maker in
                    let width = min(type.si.widthForComment(font: (self.typeButton.titleLabel?.font)!) + 8.0, 92.0)
                    maker.left.equalTo(self.checkButton.snp.right).offset(12)
                    maker.top.equalToSuperview().offset(12)
                    maker.size.equalTo(CGSize(width: max(width, 48), height: 16))
                }
                
                /// 处理整组选择逻辑
                var allSel = true
                for item in activity.cartSkus {
                    if item.chooseStatus == 0 {
                        allSel = false
                        break
                    }
                }
                self.checkButton.isSelected = allSel
                
                self.activityView.isHidden = true
                self.promotionLabel.text = activity.displayActivityName
                
                if activity.isComboGoods {
                    // 组合商品
                    var cHeight: CGFloat = 0
                    for cartSku in activity.cartSkus {
                        self.checkButton.isSelected = cartSku.chooseStatus == 1
                        if cartSku.isExpire || cartSku.isSoldOut || cartSku.isComboDisplayTips {
                            self.checkButton.isEnabled = false
                        } else {
                            self.checkButton.isEnabled = true
                        }
                        
                        cHeight = cHeight + cartSku.getCombineHeight()
                        
                        cHeight += PromotionCombineCell.topPromotionViewH + PromotionGroupPriceCell.getCellHeight(cartSku.giftInfo != nil)
                    }
                    self.primaryTableView.snp.updateConstraints { maker in
                        maker.height.equalTo(cHeight)
                    }
                    self.promotionLabel.snp.remakeConstraints { maker in
                        maker.left.equalTo(self.typeButton.snp.right).offset(4)
                        maker.right.equalTo(self.actionButton.snp.left).offset(-8)
                        maker.centerY.equalTo(self.typeButton).offset(1)
                    }
                } else {
                    let cHeight: CGFloat = CartSku.getCombineHeight(array: activity.cartSkus)
                    
                    self.primaryTableView.snp.updateConstraints { maker in
                        maker.height.equalTo(cHeight)
                    }
                }
                switch activity.activityCategory {
                case .EXCHANGE_PURCHASE:
                    // 换购商品
                    self.activityView.isHidden = activity.redeemCartSkus.isEmpty
                    self.activityLabel.text = "换购商品"
                case .REACH_GIFT, .EACH_REACH_GIFT:
                    self.activityView.isHidden = activity.giftCartSkus.isEmpty
                    self.activityLabel.text = "满赠商品"
                default:
                    break
                }
            } else {
                /// promotionView隐藏代表actionButton也隐藏了
                self.promotionView.isHidden = true
                self.promotionView.snp.updateConstraints { maker in
                    maker.height.equalTo(8)
                }
                /// 底部赠品列表view隐藏
                self.activityView.isHidden = true
                if activity.isComboGoods {
                    var cHeight: CGFloat = 0
                    for cartSku in activity.cartSkus {
                        self.checkButton.isSelected = cartSku.chooseStatus == 1
                        if cartSku.isExpire || cartSku.isSoldOut || cartSku.isComboDisplayTips {
                            self.checkButton.isEnabled = false
                        } else {
                            self.checkButton.isEnabled = true
                        }
                        
                        cHeight = cHeight + cartSku.getCombineHeight()
                        /// 外部tableview的高度 = PromotionCombineCell = 内部32 + 内部tableview(36+pricell*个数)
                        /// 32 顶部组合商品(换活动)
                        /// 36 底部组合商品高(组合价/已失效)
                        cHeight += PromotionCombineCell.topPromotionViewH + PromotionGroupPriceCell.getCellHeight(cartSku.giftInfo != nil)
                    }
                    self.primaryTableView.snp.updateConstraints { maker in
                        maker.height.equalTo(cHeight)
                    }
                    // 可屏蔽
                    //                    self.promotionLabel.snp.remakeConstraints { maker in
                    //                        maker.left.equalTo(self.typeButton.snp.right).offset(4)
                    //                        maker.right.equalTo(-20)
                    //                        maker.centerY.equalTo(self.typeButton).offset(1)
                    //                    }
                } else {
                    let cHeight: CGFloat = CartSku.getCombineHeight(array: activity.cartSkus)
                    
                    self.primaryTableView.snp.updateConstraints { maker in
                        maker.height.equalTo(cHeight)
                    }
                }
            }
            
            self.primaryTableView.reloadData()
            self.activityTableView.reloadData()
        }
    }
    
    /// 活动更改
    var changeActivity: ((PromotionGroupCell, Int) -> Void)?
    var deleteGoods: ((([String], [String])) -> Void)?
    var collectGoods: ((CartSku, [String]) -> Void)?
    var updated: (((CartSku, Bool)) -> Void)?
    var chooseUpdated: ((CartSku) -> Void)?
    var allChoseUpdated: (([CartSku], Bool) -> Void)?
    var activityClosure: ((PromotionGroupCell) -> Void)?
    /// 更换赠品 (sku , 是否为组合)
    var changeGiftClosure: ((CartSku, Bool) -> Void)?
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.backgroundColor = .white
        self.contentView.cornerRadius = 6
        self.contentView.addSubviews([self.promotionView, self.primaryTableView, self.activityView])
        self.promotionView.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(PromotionCombineCell.topPromotionViewH)
        }
        self.primaryTableView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.promotionView.snp.bottom)
            maker.height.equalTo(PrimaryGoodsCell.getCellHeight(1))
        }
        self.activityView.snp.makeConstraints { maker in
            maker.leading.trailing.equalToSuperview()
            maker.top.equalTo(self.primaryTableView.snp.bottom).offset(4)
            maker.bottom.equalToSuperview().priority(.high)
        }
        self.bind()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func cellSize(_ activity: CartPromotionModel) -> CGSize {
        let width = QWidthScreen - 32
        var height: CGFloat = 0
        if activity.isComboGoods {
            for group in activity.cartSkus {
                height = height + group.getCombineHeight()
                height += PromotionGroupPriceCell.getCellHeight(group.giftInfo != nil) + PromotionCombineCell.topPromotionViewH
            }
        } else {
            height = CartSku.getCombineHeight(array: activity.cartSkus)
        }
        if activity.isActivity {
            /// 1 非组合,32是活动已享高度 2 如果是组合,32是赠品上下留白的距离
            if !activity.isComboGoods || activity.redeemCartSkus.count > 0 || activity.giftCartSkus.count > 0 {
                height += 32
            } else { // 组合,activity.redeemCartSkus.count == 0 || activity.giftCartSkus.count == 0
                height += 8
            }
            
            switch activity.activityCategory {
            case .EXCHANGE_PURCHASE:
                
                height += CartSku.getCombineHeight(array: activity.redeemCartSkus)
                
                height += 16
                
            case .REACH_GIFT,
                    .EACH_REACH_GIFT:
                
                height += CartSku.getCombineHeight(array: activity.giftCartSkus)
                
                height += 16
                
            default:
                break
            }
            
        } else {
            height += 8 // 底部8间距
        }
        height += 8 // 顶部8间距
        return CGSize(width: width, height: height)
    }
    
    func bind() {
        self.checkButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            //            if let tempSku = self.activity?.cartSkus.first, self.activity?.isComboGoods == true {
            //                tempSku.chooseStatus = abs(tempSku.chooseStatus - 1)
            //                self.chooseUpdated?(tempSku)
            //            }
            //            if self.activity?.isComboGoods == false {
            let skus = self.activity?.cartSkus ?? [CartSku]()
            for item in skus {
                if self.checkButton.isSelected {
                    item.chooseStatus = 0
                } else {
                    item.chooseStatus = 1
                }
            }
            self.allChoseUpdated?(skus, !self.checkButton.isSelected)
            //            }
        }).disposed(by: self.disposeBag)
    }
    
    @objc func showActivityDetail() {
        self.activityClosure?(self)
    }
}

extension PromotionGroupCell: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        guard let activity = self.activity else { return 0 }
        if tableView == self.primaryTableView {
            return activity.cartSkus.count
        } else {
            switch activity.activityCategory {
            case .EXCHANGE_PURCHASE:
                // 换购
                return activity.redeemCartSkus.count
            case .REACH_GIFT,
                    .EACH_REACH_GIFT:
                // 满赠
                return activity.giftCartSkus.count
            default:
                return 0
            }
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        if tableView == self.primaryTableView {
            if self.activity?.isComboGoods == true {
                let cell = tableView.dequeueReusableCell(withClass: PromotionCombineCell.self)
                cell.config(self.activity?.cartSkus[indexPath.row], category: self.activity?.activityCategory ?? .UNKOWN, indexRow: indexPath.row)
                /// 数量更改
                cell.updated = { [weak self] updatedSku in
                    self?.updated?((updatedSku.0, updatedSku.1))
                }
                /// 活动更改
                cell.changeActivity = { [weak self] in
                    guard let self = self else { return }
                    self.changeActivity?(self, indexPath.row)
                }
                /// 是否勾选中
                cell.chooseUpdated = { [weak self] sku in
                    guard let self = self else { return }
                    self.chooseUpdated?(sku)
                }
                cell.changeGiftClosure = { [weak self] skuModel in
                    self?.changeGiftClosure?(skuModel, true)
                }
                return cell
            } else {
                let cell = tableView.dequeueReusableCell(withClass: PrimaryGoodsCell.self)
                cell.isComboGoods = false
                cell.unsaleLayoutCombo = false
                if let sku = self.activity?.cartSkus[indexPath.row] {
                    cell.config(sku, category: self.activity?.activityCategory ?? .UNKOWN)
                    cell.selectGiftBlock = { [weak self] skuModel in
                        self?.changeGiftClosure?(skuModel, false)
                    }
                    cell.checkButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
                        guard let self = self else { return }
                        sku.chooseStatus = abs(sku.chooseStatus - 1)
                        self.chooseUpdated?(sku)
                    }).disposed(by: cell.disposeBag)
                    cell.changeButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
                        guard let self = self else { return }
                        self.changeActivity?(self, indexPath.row)
                    }).disposed(by: cell.disposeBag)
                    cell.counter.countObject
                        .debounce(RxTimeInterval.milliseconds(700), scheduler: MainScheduler.instance)
                        .subscribe(onNext: { [weak self] count in
                            guard let self = self else { return }
                            if count > sku.stockAmount {
                                // QToast(message: R.string.localizable.cartMaxTitle())
                            }
                            sku.quantity = min(count, sku.stockAmount)
                            self.updated?((sku, false))
                        }).disposed(by: cell.disposeBag)
                    Observable.merge(
                        cell.skuButton.rx.tap.asObservable(),
                        cell.reselectButton.rx.tap.asObservable()
                    ).throttle(RxTimeInterval.milliseconds(500), latest: false, scheduler: MainScheduler.instance)
                        .subscribe(onNext: { [weak self] _ in
                            guard let self = self else { return }
                            var fromCurrentVC = self.si.getCurrentVC()
                            if let controller = UIApplication.shared.windows.first(where: { $0.isKeyWindow })?.rootViewController {
                                if let navigationController = controller as? UINavigationController, let tabBarController = navigationController.topViewController as? UITabBarController, tabBarController.selectedIndex == TabbarEnum.cart.rawValue {
                                    fromCurrentVC = tabBarController
                                }
                            }
                            guard let fromCurrentVC = fromCurrentVC else { return }
                            let skuCode = (!sku.isExpire || sku.onSale != 0) ? sku.skuId : nil
                            let snapshotModel = SKUInfoModel()
                            snapshotModel.spuName = sku.appShowName
                            snapshotModel.imgUrl = sku.imgUrl
                            snapshotModel.salePrice = sku.price
                            snapshotModel.authorName = sku.displayAuthorText
                            snapshotModel.pressName = sku.displayPressName
                            snapshotModel.spuType = sku.spuType
                            let skuSheet = SKUSheet.show(from: fromCurrentVC,
                                                         spuCode: sku.spuCode,
                                                         skuCode: skuCode,
                                                         quantity: sku.quantity,
                                                         usageChannel: .CART_CHANGE_SPEC,
                                                         snapshotModel: snapshotModel)
                            skuSheet?.modifySkuUpdated = {[weak self] skuModel, quantity in
                                guard let self = self else { return }
                                if let skuModel = skuModel {
                                    sku.skuId = skuModel.skuCode
                                    if sku.isAssociatedSPU {
                                        sku.spuCode = skuModel.spuCode
                                    }
                                }
                                sku.quantity = quantity
                                self.updated?((sku, true))
                            }
                            //                            SKUComponent.show(from: fromCurrentVC,
                            //                                              spuCode: sku.spuCode,
                            //                                              lifeModel: sku.lifeModel,
                            //                                              amount: sku.quantity,
                            //                                              actionStyle: .modify,
                            //                                              selectedSkuCode: skuCode,
                            //                                              skuUpdated: { [weak self] lifeSku, count in
                            //                                sku.skuId = lifeSku.skuCode
                            //                                if sku.isAssociatedSPU {
                            //                                    sku.spuCode = lifeSku.spuCode
                            //                                }
                            //                                sku.quantity = count
                            //                                self?.updated?((sku, true))
                            //                            },
                            //                                              lifeModelLoaded: { lifeModel in
                            //                                sku.lifeModel = lifeModel
                            //                            })
                        }).disposed(by: cell.disposeBag)
                }
                return cell
            }
            
        } else {
            let cell = tableView.dequeueReusableCell(withClass: PromotionGoodsCell.self)
            if let activity = self.activity {
                var sku: CartSku?
                if activity.activityCategory == .EXCHANGE_PURCHASE {
                    // 换购
                    cell.isGift = false
                    sku = activity.redeemCartSkus[indexPath.row]
                } else if activity.activityCategory == .REACH_GIFT ||
                            activity.activityCategory == .EACH_REACH_GIFT {
                    // 满赠
                    cell.isGift = true
                    sku = activity.giftCartSkus[indexPath.row]
                }
                if let sku = sku {
                    cell.config(sku, category: self.activity?.activityCategory ?? .UNKOWN)
                }
            }
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if tableView == self.primaryTableView {
            if self.activity?.isComboGoods == true {
                if let sku = self.activity?.cartSkus[indexPath.row] {
                    var height: CGFloat = sku.getCombineHeight()
                    height += PromotionCombineCell.topPromotionViewH + PromotionGroupPriceCell.getCellHeight(sku.giftInfo != nil)
                    //                    height += PromotionCombineCell.topPromotionViewH + PromotionGroupPriceCell.getCellHeight(self.activity?.giftInfo != nil)
                    return height
                }
                
            } else {
                if let sku = self.activity?.cartSkus[indexPath.row] {
                    return PrimaryGoodsCell.getCellHeight(sku.spuType, sku.giftInfo != nil)
                }
            }
        } else {
            if let activity = self.activity {
                var sku: CartSku?
                if activity.activityCategory == .EXCHANGE_PURCHASE {
                    // 换购
                    sku = activity.redeemCartSkus[indexPath.row]
                } else if activity.activityCategory == .REACH_GIFT ||
                            activity.activityCategory == .EACH_REACH_GIFT {
                    // 满赠
                    sku = activity.giftCartSkus[indexPath.row]
                }
                if let sku = sku {
                    return PrimaryGoodsCell.getCellHeight(sku.spuType, sku.giftInfo != nil)
                }
            }
        }
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        guard let activity = self.activity else { return }
        var sku: CartSku?
        if tableView == self.primaryTableView {
            if self.activity?.isComboGoods == true {
                //                if indexPath.row != self.activity?.cartSkus.first?.comboDetail.count {
                //                    sku = self.activity?.cartSkus.first?.comboDetail[indexPath.row]
                //                }
                /// 组合商品头部和组合价不需要响应点击
                return
            } else {
                if activity.cartSkus.count > indexPath.row {
                    sku = activity.cartSkus[indexPath.row]
                }
            }
        } else {
            if activity.activityCategory == .EXCHANGE_PURCHASE {
                if activity.redeemCartSkus.count > indexPath.row {
                    sku = activity.redeemCartSkus[indexPath.row]
                }
            } else if activity.activityCategory == .REACH_GIFT ||
                        activity.activityCategory == .EACH_REACH_GIFT {
                if activity.giftCartSkus.count > indexPath.row {
                    sku = activity.giftCartSkus[indexPath.row]
                }
            }
        }
        if let sku = sku, sku.giftTypeEnum != .COUPON {
            let vcModel = GoodsLinkModel(spuType: sku.spuType, spuCode: sku.spuCode, sourcePage: "购物车页")
            QLink.linkGoodsVC(from: vcModel)
        }
    }
    
    func tableView(_ tableView: UITableView, canEditRowAt indexPath: IndexPath) -> Bool {
        if tableView == activityTableView {
            if let activity = self.activity {
                if activity.activityCategory == .REACH_GIFT ||
                    activity.activityCategory == .EACH_REACH_GIFT {
                    return false
                }
            }
        }
        return true
    }
    
    func tableView(_ tableView: UITableView, willBeginEditingRowAt indexPath: IndexPath) {
        QTools.shared.lastEditingCartTableView?.setEditing(false, animated: true)
        QTools.shared.lastEditingCartTableView = tableView
    }
    
    func tableView(_ tableView: UITableView, trailingSwipeActionsConfigurationForRowAt indexPath: IndexPath) -> UISwipeActionsConfiguration? {
        if tableView.cellForRow(at: indexPath) as? PromotionGroupPriceCell != nil {
            return nil
        }
        if let cell = tableView.cellForRow(at: indexPath) as? PromotionGoodsCell,
           cell.isGift == true {
            return nil
        }
        let addCollectAction = UIContextualAction(style: .normal, title: "移入\n收藏夹") { _, _, _ in
            tableView.dataSource?.tableView?(tableView, commit: .insert, forRowAt: indexPath)
        }
        addCollectAction.backgroundColor = .xD7A462
        let deleteAction = UIContextualAction(style: .normal, title: "删除") { _, _, _ in
            guard let activity = self.activity else { return }
            if activity.isComboGoods {
                CommonAlertView.exp_show("是否删除该组合？", nil, "取消", "删除") { confirm in
                    if confirm {
                        tableView.dataSource?.tableView?(tableView, commit: .delete, forRowAt: indexPath)
                    }
                }
            } else {
                tableView.dataSource?.tableView?(tableView, commit: .delete, forRowAt: indexPath)
            }
        }
        deleteAction.backgroundColor = .xE91331
        if let activity = self.activity,
           activity.isComboGoods == true {
            return UISwipeActionsConfiguration(actions: [deleteAction])
        } else {
            return UISwipeActionsConfiguration(actions: [deleteAction, addCollectAction])
        }
    }
    
    func tableView(_ tableView: UITableView,
                   commit editingStyle: UITableViewCell.EditingStyle,
                   forRowAt indexPath: IndexPath) {
        guard let activity = self.activity else { return }
        if tableView == self.primaryTableView {
            var sku = CartSku()
            if activity.isComboGoods {
                if let tempSku = activity.cartSkus.first {
                    sku = tempSku
                }
            } else {
                sku = activity.cartSkus[indexPath.row]
            }
            if editingStyle == .delete {
                // 删除商品
                var cardIds = [sku.cartId]
                var skuIds = [sku.skuId]
                if activity.activityCategory == .EXCHANGE_PURCHASE {
                    cardIds.append(contentsOf: activity.redeemCartSkus.map({ $0.cartId }))
                    skuIds.append(contentsOf: activity.redeemCartSkus.map({ $0.skuId }))
                } else if activity.activityCategory == .REACH_GIFT ||
                            activity.activityCategory == .EACH_REACH_GIFT {
                    // 系统自动删除赠品
                    // cardIds.append(contentsOf: activity.giftCartSkus.map({ $0.cartId }))
                    // skuIds.append(contentsOf: activity.giftCartSkus.map({ $0.skuId }))
                }
                self.deleteGoods?((cardIds, skuIds))
            } else {
                // 收藏商品
                var cardIds = [sku.cartId]
                if activity.activityCategory == .EXCHANGE_PURCHASE {
                    cardIds.append(contentsOf: activity.redeemCartSkus.map({ $0.cartId }))
                } else if activity.activityCategory == .REACH_GIFT ||
                            activity.activityCategory == .EACH_REACH_GIFT {
                    // 赠品无需收藏
                    // cardIds.append(contentsOf: activity.giftCartSkus.map({ $0.cartId }))
                }
                self.collectGoods?(sku, cardIds)
            }
        } else {
            guard let activity = self.activity else { return }
            if activity.activityCategory == .REACH_GIFT ||
                activity.activityCategory == .EACH_REACH_GIFT {
                // 满赠
                let sku = activity.giftCartSkus[indexPath.row]
                if editingStyle == .delete {
                    self.deleteGoods?(([sku.cartId], [sku.skuId]))
                } else {
                    self.collectGoods?(sku, [sku.cartId])
                }
            } else if activity.activityCategory == .EXCHANGE_PURCHASE {
                // 换购
                let sku = activity.redeemCartSkus[indexPath.row]
                if editingStyle == .delete {
                    self.deleteGoods?(([sku.cartId], [sku.skuId]))
                } else {
                    self.collectGoods?(sku, [sku.cartId])
                }
            }
        }
    }
}

class CartGoodsInfoCell: UITableViewCell {
    lazy var coverImageView = ImageShadowBaseView().then { imageView in
        imageView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        imageView.addSubview(self.preSaleFlag)
    }
    
    lazy var preSaleFlag = UILabel.advanceBuyLabel()
    lazy var nameLabel = UILabel().then { label in
        label.font = .sMedium(14.fit)
        label.textColor = .black
        label.numberOfLines = 2
        label.text = "我是这本书的名字我有一点我是这本书的名字我有一点"
    }
    
    lazy var authorLabel = UILabel().then { label in
        label.font = .sRegular(12)
        label.textColor = .x7A7A7A
        label.text = "[英]柯律格"
    }
    
    lazy var skuButton = SKUButton().then { button in
        button.cornerRadius = 2
    }
    
    lazy var stateLabel = UILabel().then { label in
        label.backgroundColor = .xF0F0F0
        label.cornerRadius = 12
        label.font = .xRegular(12)
        label.textColor = .xCCCCCC
        label.textAlignment = .center
        label.isHidden = true
        label.si.viewRadius(2)
        label.text = "缺货"
    }
    
    lazy var advanceSaleDescribeButton: UIButton = {
        var button = UIButton()
        button = button.advanceBuyButton()
        button.isUserInteractionEnabled = false
        button.isHidden = true
        return button
    }()
    
    lazy var priceLabel = UILabel().then { label in
        label.font = .sBold(14)
        label.textColor = .xC50000
        //        let attributedText = NSMutableAttributedString(string: "")
        //        attributedText.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 1))
        //        label.attributedText = attributedText
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func viewLayout() {
        let subviews = [self.coverImageView, self.nameLabel, self.nameLabel,
                        self.authorLabel, self.skuButton, self.priceLabel,
                        self.stateLabel]
        self.contentView.addSubviews(subviews)
    }
    
    func config(_ sku: CartSku, category: ActivityCategory) {
        self.nameLabel.numberOfLines = (sku.available || !sku.skuProperty.isEmpty || sku.goodsActivityCount > 1) ? 1 : 2
        //        if sku.spuType == 1 || sku.spuType == 4{
        //            self.nameLabel.numberOfLines = (sku.available || !sku.skuProperty.isEmpty) ? 1 : 2
        //        } else {
        //            self.nameLabel.numberOfLines = 2
        //        }
        
        if sku.isSingletonFreeShipping {
            let attachment = NSTextAttachment()
            attachment.image = ImageFromViewManager.instance.postageImage
            attachment.bounds = CGRect(x: 0, y: -1.5, width: 22, height: 13)
            let padding = NSTextAttachment()
            padding.image = UIImage()
            padding.bounds = CGRect(x: 0, y: 0, width: 4, height: 4)
            
            let postageString = NSAttributedString(attachment: attachment)
            let spaceString = NSAttributedString(attachment: padding)
            let attr = NSMutableAttributedString(string: "")
            attr.append(postageString)
            attr.append(spaceString)
            attr.append(NSAttributedString(string: "\(sku.appShowName)"))
            self.nameLabel.attributedText = attr
        } else {
            self.nameLabel.text = sku.appShowName
        }
        
        self.preSaleFlag.isHidden = !sku.isAdvanceSale
        if sku.isExpire || sku.onSale == 2 {
            // 失效商品（下架）
            self.stateLabel.isHidden = false
            if (sku.onSale == 2 && sku.tempIsExpire == false) || sku.appChannelOpen == 0 {
                self.stateLabel.text = "停售"
            } else {
                self.stateLabel.text = "已失效"
            }
        } else {
            self.stateLabel.text = "缺货"
            if sku.stockAmount <= 0 && !sku.isAdvanceSale {
                self.stateLabel.isHidden = false
            } else {
                self.stateLabel.isHidden = true
            }
        }
        self.stateLabel.snp.updateConstraints { maker in
            let showState = sku.isExpire || (sku.stockAmount <= 0 && !sku.isAdvanceSale) || sku.onSale == 2
            
            maker.width.equalTo(showState ? 60 : 0)
        }
        debugPrint("#####\(sku.appShowName)")
        
        if sku.isAdvanceSale || sku.onSale == 0 {
            if sku.isAdvanceSale {
                self.preSaleFlag.isHidden = sku.tempIsExpire
            } else {
                self.preSaleFlag.isHidden = true
            }
            if sku.tempIsExpire || sku.onSale == 2 || sku.appChannelOpen == 0 {
                self.stateLabel.isHidden = false
                self.advanceSaleDescribeButton.isHidden = true
            } else {
                self.stateLabel.isHidden = true
                if sku.onSale == 0 {
                    self.advanceSaleDescribeButton.setTitle("即将开售", for: .normal)
                    advanceSaleDescribeButton.setTitleColor(.color_text_icon_brand_primary, for: .normal)
                    self.advanceSaleDescribeButton.setImage(EFIconFontSisypheTool.imageArrowRight(color: .color_text_icon_brand_primary, size: 16), for: .normal)
                    self.advanceSaleDescribeButton.isHidden = false
                } else {
                    if sku.cartAdvanceSaleState == .noStock {
                        self.stateLabel.snp.updateConstraints { make in
                            make.width.equalTo(48)
                        }
                        self.stateLabel.isHidden = false
                        self.advanceSaleDescribeButton.isHidden = true
                    } else {
                        self.advanceSaleDescribeButton.setTitle(sku.cartAdvanceSaleState.description, for: .normal)
                        advanceSaleDescribeButton.setTitleColor(.color_text_icon_brand_primary, for: .normal)
                        self.advanceSaleDescribeButton.setImage(EFIconFontSisypheTool.imageArrowRight(color: .color_text_icon_brand_primary, size: 16), for: .normal)
                        self.advanceSaleDescribeButton.isHidden = sku.cartAdvanceSaleState == .normal
                    }
                }
                self.advanceSaleDescribeButton.si.imagePosition(at: .right, space: -1)
            }
        } else {
            self.advanceSaleDescribeButton.isHidden = true
        }
        
        if sku.spuType != 3 {
            // 图书
            if sku.tempIsExpire { // tempIsExpire
                self.coverImageView.coverImageView.image = R.image.store_goods_pld()
            } else {
                self.coverImageView.exp_loadImagePath(path: sku.imgUrl.resizeImage(80), placeholder: R.image.store_goods_pld(), true)
            }
            self.authorLabel.isHidden = false
            self.authorLabel.text = sku.displayAuthorText
            self.coverImageView.snp.updateConstraints { maker in
                maker.size.equalTo(CGSize(width: 80, height: 121))
            }
        } else {
            // 文创
            if sku.tempIsExpire { // tempIsExpire
                self.coverImageView.coverImageView.image = R.image.store_goods_pld()
            } else {
                self.coverImageView.exp_loadImagePath(path: sku.imgUrl.resizeImage(80))
            }
            self.authorLabel.isHidden = true
            self.coverImageView.snp.updateConstraints { maker in
                maker.size.equalTo(CGSize(width: 80, height: 80))
            }
        }
        self.skuButton.isHidden = sku.skuProperty.isEmpty
        self.skuButton.setTitle(sku.skuProperty, for: .normal)
    }
}

class PrimaryGoodsCell: CartGoodsInfoCell {
    /// 组合样式只送不买单独设置
    var unsaleLayoutCombo = false
    
    var selectGiftBlock: ((CartSku) -> Void)?
    
    class func getCellHeight(_ spuType: Int, _ showGift: Bool = false) -> CGFloat {
        // 上间距 8 下间距 8 书本高 121 文创高 80
        // 显示赠品区域 赠品顶部 12
        let otherHeight = showGift ? 12+SICartProductGiftsView.height : 0.0
        if spuType == 3 {
            // 8 + 8 + 80
            return 96 + otherHeight
        } else{
            // 8 + 8 + 121
            return 137 + otherHeight
        }
    }
    
    lazy var pressLabel = UILabel().then { label in
        label.font = .sRegular(12)
        label.textColor = .x7A7A7A
        label.text = "中国出版社"
    }
    
    lazy var descriptionLabel = UILabel().then { label in
        label.font = .sRegular(12)
        label.textColor = .x7A7A7A
        label.text = "当前规格暂无库存"
    }
    
    lazy var changeButton = UIButton().then { button in
        button.cornerRadius = 10
        button.borderColor = UIColor(hex: 0x979797)
        button.borderWidth = 0.5
        button.titleLabel?.font = .xRegular(10)
        button.setTitleColor(.x333333, for: .normal)
        button.setTitle("换活动", for: .normal)
    }
    
    lazy var checkButton = NoHighlightButton().then { button in
        button.setImage(R.image.checkBoxNormal(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setImage(R.image.checkBoxDisable(), for: .disabled)
    }
    
    lazy var counter = QCountView().then { countView in
        countView.counterPage = .cart
    }
    
    lazy var reselectButton = UIButton().then { button in
        button.borderColor = UIColor(hex: 0x979797)
        button.borderWidth = 0.5
        button.cornerRadius = 12
        button.titleLabel?.font = .xRegular(12)
        button.setTitleColor(.x333333, for: .normal)
        button.setTitle("重选规格", for: .normal)
    }
    
    lazy var quanityLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
        label.isHidden = true
    }
    
    lazy var giftsView = SICartProductGiftsView().then { view in
        view.isHidden = true
    }
    
    var disposeBag = DisposeBag()
    
    private var cartSku: CartSku?
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
        self.bind()
    }
    
    override func viewLayout() {
        super.viewLayout()
        self.contentView.addSubviews([self.pressLabel, self.descriptionLabel,
                                      self.changeButton, self.checkButton,
                                      self.counter, self.reselectButton,
                                      self.advanceSaleDescribeButton, self.quanityLabel, giftsView])
        self.checkButton.snp.makeConstraints { maker in
            maker.leading.top.bottom.equalToSuperview()
            maker.width.equalTo(44)
        }
        self.coverImageView.snp.makeConstraints { maker in
            maker.left.equalTo(self.checkButton.snp.right)
            maker.size.equalTo(CGSize(width: 80, height: 121))
            maker.top.equalTo(8)
        }
        self.nameLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.trailing.equalToSuperview().offset(-6)
            maker.top.equalTo(self.coverImageView)
        }
        self.changeButton.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 46, height: 20))
            maker.trailing.equalToSuperview().offset(-12)
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(4)
        }
        self.authorLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.nameLabel)
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(4)
            maker.right.equalTo(self.changeButton.snp.left).offset(-20)
        }
        self.pressLabel.snp.makeConstraints { maker in
            maker.left.right.equalTo(self.authorLabel)
            maker.top.equalTo(self.authorLabel.snp.bottom).offset(4)
        }
        self.counter.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-10)
            maker.bottom.equalTo(self.coverImageView).offset(2)
            maker.width.equalTo(72)
        }
        self.priceLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.nameLabel)
            maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-1)
        }
        
        self.quanityLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.priceLabel)
            maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-1)
        }
        
        self.skuButton.snp.makeConstraints { maker in
            maker.left.equalTo(self.nameLabel)
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(4)
            maker.right.lessThanOrEqualTo(self.changeButton.snp.left).offset(-8)
            maker.height.equalTo(22)
            maker.width.equalTo(86).priority(.high)
        }
        self.stateLabel.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 60, height: 24))
            maker.trailing.equalToSuperview().offset(-12)
            maker.bottom.equalTo(self.coverImageView.snp.bottom)
        }
        self.descriptionLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.skuButton)
            maker.top.equalTo(self.skuButton.snp.bottom).offset(8)
        }
        self.reselectButton.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 64, height: 24))
            maker.trailing.equalToSuperview().offset(-12)
            maker.centerY.equalTo(skuButton.snp.centerY)
        }
        self.advanceSaleDescribeButton.snp.makeConstraints { make in
            make.right.equalTo(self.reselectButton.snp.right)
            make.width.equalTo(120)
            make.bottom.equalTo(self.coverImageView.snp.bottom)
        }
        self.advanceSaleDescribeButton.si.imagePosition(at: .right, space: -1)
        
        self.giftsView.snp.makeConstraints { make in
            make.top.equalTo(coverImageView.snp.bottom).offset(12)
            make.left.equalTo(coverImageView.snp.left)
            make.right.equalTo(counter.snp.right)
        }
        self.bind()
    }
    
    var isComboGoods: Bool = false {
        didSet {
            self.quanityLabel.isHidden = !self.isComboGoods
            self.priceLabel.isHidden = self.isComboGoods
            self.counter.isHidden = self.isComboGoods
            self.checkButton.isHidden = self.isComboGoods
            
            if self.stateLabel.text == "已失效" {
                self.quanityLabel.isHidden = true
            }
        }
    }
    
    func bind() {
        self.counter.countObject.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            let countWidth = "\(count)".si.widthForComment(font: .xRegular(14))
            self.counter.snp.updateConstraints { maker in
                maker.width.equalTo(max(72, countWidth + 44))
            }
        }).disposed(by: self.disposeBag)
        giftsView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self, let cartSku = self.cartSku, cartSku.giftInfo?.status != 3 else { return }
            self.selectGiftBlock?(cartSku)
        }).disposed(by: self.disposeBag)
    }
    
    override func config(_ sku: CartSku, category: ActivityCategory) {
        super.config(sku, category: category)
        self.cartSku = sku
        if let giftInfo = sku.giftInfo {
            giftsView.giftInfo = giftInfo
            giftsView.isHidden = false
        } else {
            giftsView.isHidden = true
        }
        if sku.isExpire || sku.isSoldOut {
            self.checkButton.isEnabled = false
        } else {
            self.checkButton.isEnabled = true
        }
        self.checkButton.isSelected = sku.chooseStatus == 1
        self.counter.number = max(0, sku.quantity)
        var maxNumber = sku.stockAmount
        if sku.quantityLimit > 0 {
            maxNumber = min(sku.quantityLimit, sku.stockAmount)
        }
        self.counter.cartStockAmount = maxNumber
        self.counter.maxNumber = max(0, max(sku.quantity, maxNumber))
        self.priceLabel.isHidden = false
        if sku.isExpire {
            self.descriptionLabel.text = "当前规格已失效"
            self.descriptionLabel.isHidden = !sku.available
            self.counter.isHidden = true
            self.reselectButton.isHidden = !sku.available
            self.skuButton.skuState = sku.available || sku.goodsAggAvailable ? .normal : .disable
            // 隐藏价格
            if sku.onSale != 2 && sku.appChannelOpen == 1 {
                self.priceLabel.isHidden = true
                //            self.stateLabel.isHidden = false
                self.stateLabel.text = "已失效"
            }
        } else {
            if sku.stockAmount > 0 {
                self.descriptionLabel.isHidden = true
                self.counter.isHidden = false
                self.reselectButton.isHidden = true
                self.skuButton.skuState = sku.available || sku.goodsAggAvailable ? .normal : .disable
            } else {
                self.descriptionLabel.text = "当前规格暂无库存"
                self.descriptionLabel.isHidden = !sku.available
                self.counter.isHidden = true
                self.reselectButton.isHidden = !sku.available
                self.skuButton.skuState = sku.available || sku.goodsAggAvailable ? .normal : .disable
            }
            // 价格
            //            let priceString = "¥ \((sku.price.double() ?? 0).priceString)"
            //            let attributedPrice = NSMutableAttributedString(string: priceString)
            //            attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 2))
            //            self.priceLabel.attributedText = attributedPrice
        }
        let skuWidth = SKUButton.buttonWidth(sku.skuProperty, skuState: self.skuButton.skuState, available: sku.available)
        if sku.spuType == 1 || sku.spuType == 4 {
            self.skuButton.snp.remakeConstraints { maker in
                maker.top.equalTo(self.pressLabel.snp.bottom).offset(4)
                maker.width.equalTo(skuWidth).priority(.high)
                maker.left.equalTo(self.nameLabel)
                maker.height.equalTo(20)
                maker.right.lessThanOrEqualTo(self.stateLabel.snp.left).offset(-4)
            }
        } else {
            self.skuButton.snp.remakeConstraints { maker in
                maker.top.equalTo(self.nameLabel.snp.bottom).offset(4)
                maker.width.equalTo(skuWidth).priority(.high)
                maker.left.equalTo(self.nameLabel)
                maker.height.equalTo(20)
                maker.right.lessThanOrEqualTo(self.stateLabel.snp.left).offset(-4)
            }
        }
        self.pressLabel.text = sku.displayPressName
        self.pressLabel.isHidden = sku.spuType == 3
        self.descriptionLabel.isHidden = true // (文创和图书都隐藏，占时先隐藏没有直接移除标签，需求变化太快不确定因素太多)
        
        // 价格，因为要实现 已失效 效果，所以移到上面
        let priceString = "¥ \((sku.price.double() ?? 0).priceString)"
        let attributedPrice = NSMutableAttributedString(string: priceString)
        attributedPrice.addAttribute(.font, value: UIFont.sBold(12), range: NSRange(location: 0, length: 2))
        self.priceLabel.attributedText = attributedPrice
        
        if sku.goodsActivityCount > 1 {
            self.changeButton.isHidden = false
            self.changeButton.snp.updateConstraints { maker in
                let offset: CGFloat = sku.spuType == 3 ? 5 : 4
                maker.top.equalTo(self.nameLabel.snp.bottom).offset(offset)
                maker.width.equalTo(46)
                maker.trailing.equalToSuperview().offset(-12)
            }
        } else {
            self.changeButton.isHidden = true
            self.changeButton.snp.updateConstraints { maker in
                maker.width.equalTo((sku.isSoldOut || sku.isExpire) ? 40 : 8)
                maker.trailing.equalToSuperview()
            }
        }
        self.quanityLabel.text = "x\(sku.optionalNum)"
        if sku.tempIsExpire { // tempIsExpire
            self.authorLabel.isHidden = true
            self.skuButton.isHidden = true
            self.pressLabel.isHidden = true
            self.quanityLabel.isHidden = true
        }
        
        if self.unsaleLayoutCombo {
            if sku.cartAdvanceSaleState == .noStart {
                self.advanceSaleDescribeButton.isHidden = true
            }
            if sku.unSale == 1 {
                self.authorLabel.isHidden = true
                self.skuButton.isHidden = true
                self.pressLabel.isHidden = true
                self.quanityLabel.isHidden = true
                
                self.descriptionLabel.isHidden = true
                self.counter.isHidden = true
                self.reselectButton.isHidden = true
                self.preSaleFlag.isHidden = true
                self.coverImageView.coverImageView.image = UIImage(named: "store_goods_pld")
                self.stateLabel.text = "已失效"
                self.stateLabel.isHidden = false
                self.stateLabel.snp.updateConstraints { make in
                    make.width.equalTo(60)
                }
            }
        }
    }
}

class PromotionGoodsCell: CartGoodsInfoCell {
    static let height: CGFloat = 137
    /// 是否是满赠 true 满赠 false 换购
    var isGift: Bool = false
    lazy var standardPriceLabel = UILabel().then { label in
        label.font = .sMedium(12)
        label.textColor = .xBlack(0.2)
    }
    
    let countLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
    }
    
    lazy var redeemLabel = UILabel().then { label in
        label.font = .sBold(10)
        label.textColor = .xE91331
        label.text = "换购价"
        label.isHidden = true
    }
    
    override func viewLayout() {
        super.viewLayout()
        self.contentView.addSubviews([self.standardPriceLabel,
                                      self.countLabel, self.redeemLabel])
        self.preSaleFlag.snp.remakeConstraints { maker in
            maker.leading.top.equalToSuperview().offset(4)
            maker.size.equalTo(CGSize(width: 30, height: 11))
        }
        self.preSaleFlag.font = .xRegular(7)
        self.coverImageView.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 80, height: 121))
            maker.centerY.equalToSuperview()
            maker.leading.equalToSuperview().offset(44)
        }
        
        self.countLabel.snp.makeConstraints { maker in
            maker.right.equalTo(-12)
            maker.width.equalTo(40)
            maker.top.equalTo(self.coverImageView.snp.top)
        }
        
        self.nameLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.coverImageView.snp.right).offset(12)
            maker.trailing.equalTo(-(12 + 40))
            maker.top.equalTo(self.coverImageView).offset(-2)
        }
        
        self.stateLabel.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 48, height: 24))
            maker.centerY.equalTo(self.coverImageView).offset(7.5)
            maker.trailing.equalToSuperview().offset(-16)
        }
        self.authorLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.nameLabel)
            maker.right.equalTo(self.stateLabel.snp.left).offset(-20)
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(4)
        }
        self.skuButton.snp.makeConstraints { maker in
            maker.left.equalTo(self.nameLabel)
            maker.height.equalTo(20)
            maker.width.equalTo(76).priority(.high)
            maker.top.equalTo(self.nameLabel.snp.bottom).offset(4)
            maker.right.lessThanOrEqualTo(self.stateLabel.snp.left).offset(-4)
        }
        self.priceLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.nameLabel)
            maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-1)
        }
        self.standardPriceLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.priceLabel.snp.right).offset(4)
            maker.firstBaseline.equalTo(self.priceLabel)
        }
        
        self.redeemLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.nameLabel)
            maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-1)
        }
    }
    
    override func config(_ sku: CartSku, category: ActivityCategory) {
        super.config(sku, category: category)
        self.skuButton.skuState = .disable
        let standardPriceString = "¥ \((sku.price.double() ?? 0).priceString)"
        let attributes: [NSAttributedString.Key: Any] = [.strikethroughStyle: NSUnderlineStyle.single.rawValue,
                                                         .font: UIFont.sMedium(12)]
        let standardAttributedPrice = NSAttributedString(string: standardPriceString, attributes: attributes)
        self.standardPriceLabel.attributedText = standardAttributedPrice
        if category == .EXCHANGE_PURCHASE {
            // 换购
            self.redeemLabel.isHidden = false
            let priceString = "¥ \((sku.redeemPrice.double() ?? 0).priceString)"
            let attributedPrice = NSMutableAttributedString(string: priceString)
            attributedPrice.addAttribute(.font, value: UIFont.sBold(12),
                                         range: NSRange(location: 0, length: 2))
            attributedPrice.addAttribute(.font, value: UIFont.sBold(14),
                                         range: NSRange(location: 2, length: priceString.count - 2))
            self.priceLabel.attributedText = attributedPrice
            let redeemWidth = "换购价".si.widthForComment(font: .sBold(10))
            let priceWidth = attributedPrice.size().width
            let standardPriceWidth = standardAttributedPrice.size().width
            let constrainedWidth = QWidthScreen - 234
            if redeemWidth + priceWidth + standardPriceWidth > constrainedWidth {
                // 长度超限
                self.redeemLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(self.nameLabel)
                    maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-10)
                }
                self.priceLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(self.redeemLabel)
                    maker.top.equalTo(self.redeemLabel.snp.bottom).offset(-4)
                }
            } else {
                self.redeemLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(self.nameLabel)
                    maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-1)
                }
                self.priceLabel.snp.remakeConstraints { maker in
                    maker.left.equalTo(self.redeemLabel.snp.right).offset(2)
                    maker.firstBaseline.equalTo(self.redeemLabel)
                }
            }
            self.countLabel.text = "x\(sku.quantity)"
        } else if category == .REACH_GIFT ||
                    category == .EACH_REACH_GIFT {
            self.redeemLabel.isHidden = true
            self.priceLabel.isHidden = true
            self.standardPriceLabel.isHidden = true
            self.priceLabel.snp.remakeConstraints { maker in
                maker.left.equalTo(self.nameLabel)
                maker.firstBaseline.equalTo(self.coverImageView.snp.bottom).offset(-1)
            }
            self.countLabel.text = "x\(sku.recommendAmount)"
            if sku.giftTypeEnum != .REAL_GIFT {
                self.stateLabel.isHidden = true
                self.coverImageView.exp_loadImagePath(path: sku.imgUrl, placeholder: R.image.virtual_incentive_list(), true)
            }
        }
        if sku.spuType == 3 {
            // 文创
            self.authorLabel.isHidden = true
        } else {
            // 图书
            self.authorLabel.isHidden = false
            self.authorLabel.text = sku.displayAuthorText
        }
        let skuWidth = SKUButton.buttonWidth(sku.skuProperty, skuState: .disable, available: sku.available)
        self.skuButton.snp.updateConstraints { maker in
            maker.width.equalTo(skuWidth).priority(.high)
        }
        self.skuButton.isHidden = sku.skuProperty.isEmpty
        if sku.isExpire {
            self.authorLabel.isHidden = true
            self.skuButton.isHidden = true
        }
    }
}

class PromotionGroupPriceCell: UITableViewCell {
    
    class func getCellHeight(_ showGift: Bool) -> CGFloat {
        if showGift {
            // 赠品底部 12
            return 36.0 + SICartProductGiftsView.height + 12
        }
        return 36.0
    }
    
    var selectGiftBlock: ((CartSku) -> Void)?
    
    var disposeBag = DisposeBag()
    
    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
        self.bind()
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func bind() {
        self.counter.countObject.subscribe(onNext: { [weak self] count in
            guard let self = self else { return }
            let countWidth = "\(count)".si.widthForComment(font: .xRegular(14))
            self.counter.snp.updateConstraints { maker in
                maker.width.equalTo(max(72, countWidth + 44))
            }
        }).disposed(by: self.disposeBag)
        
        giftsView.rx.tap().subscribe(onNext: { [weak self] _ in
            guard let `self` = self, let cartSku = self.cartSku, cartSku.giftInfo?.status != 3 else { return }
            self.selectGiftBlock?(cartSku)
        }).disposed(by: self.disposeBag)
    }
    
    func viewLayout() {
        self.contentView.backgroundColor = .white
        self.contentView.addSubviews([self.priceContentView, self.tipsContentView, self.giftsView])
        self.priceContentView.snp.makeConstraints { make in
            make.height.equalTo(36.0)
            make.top.right.left.equalToSuperview()
        }
        self.tipsContentView.snp.makeConstraints { make in
            make.height.equalTo(36.0)
            make.top.right.left.equalToSuperview()
        }
        self.giftsView.snp.makeConstraints { make in
            make.top.equalTo(self.priceContentView.snp.bottom)
            make.left.equalTo(self.titleLabel.snp.left)
            make.right.equalTo(counter.snp.right)
            make.height.equalTo(SICartProductGiftsView.height)
        }
        self.bind()
    }
    
    var cartSku: CartSku? {
        didSet {
            if let cartSku = cartSku {
                if let giftInfo = cartSku.giftInfo {
                    giftsView.giftInfo = giftInfo
                    giftsView.isHidden = false
                } else {
                    giftsView.isHidden = true
                }
                self.totalPrice = cartSku.price
                self.priceContentView.isHidden = cartSku.isComboDisplayTips
                self.tipsContentView.isHidden = !cartSku.isComboDisplayTips
                if cartSku.isExpire && cartSku.comboDetail.filter({ $0.unSale == 1 }).count <= 0 {
                    self.tipsLabel.text = "组合已失效"
                } else if cartSku.isComboUpdate == true {
                    self.tipsLabel.text = "组合中商品已变更，不支持购买"
                } else if cartSku.comboDetail.filter({ $0.isExpire == true }).count > 0 {
                    self.tipsLabel.text = "组合中含失效商品，不支持成组购买"
                } else if cartSku.comboDetail.filter({ $0.unSale == 1 }).count > 0 {
                    self.tipsLabel.text = "组合中含失效商品，不支持成组购买"
                } else if cartSku.comboDetail.filter({ $0.onSale == 2 }).count > 0 {
                    self.tipsLabel.text = "组合中含未开售商品，不支持成组购买"
                } else if cartSku.comboDetail.filter({ $0.onSale == 0 }).count > 0 {
                    self.tipsLabel.text = "组合中含未开售商品，不支持成组购买"
                } else if cartSku.comboDetail.filter({ $0.isAdvanceSale == true && $0.cartAdvanceSaleState != .normal }).count > 0 {
                    if cartSku.comboDetail.filter({ $0.isAdvanceSale == true && $0.cartAdvanceSaleState == .noStart }).count > 0 {
                        self.tipsLabel.text = "组合中含预售未开始商品，不支持成组购买"
                    } else if cartSku.comboDetail.filter({ $0.isAdvanceSale == true && $0.cartAdvanceSaleState == .end }).count > 0 {
                        self.tipsLabel.text = "组合中预售商品已结束，不支持成组购买"
                    } else if cartSku.comboDetail.filter({ $0.isAdvanceSale == true && $0.cartAdvanceSaleState == .noStock }).count > 0 {
                        self.tipsLabel.text = "组合中含缺货商品，不支持成组购买"
                    }
                } else if cartSku.comboDetail.filter({ $0.isSoldOut == true }).count > 0 || cartSku.isSoldOut == true {
                    self.tipsLabel.text = "组合中含缺货商品，不支持成组购买"
                }
                self.counter.number = max(0, cartSku.quantity)
                var maxNumber = cartSku.stockAmount
                if cartSku.quantityLimit > 0 {
                    maxNumber = min(cartSku.quantityLimit, cartSku.stockAmount)
                }
                self.counter.cartStockAmount = maxNumber
                self.counter.maxNumber = max(0, max(cartSku.quantity, maxNumber))
            }
        }
    }
    
    private var totalPrice: String = "" {
        didSet {
            let total = "¥ " + (self.totalPrice.double() ?? 0).priceString
            let attributedTotalPrice = NSMutableAttributedString(string: total, attributes: [.foregroundColor: UIColor.xC50000, .font: UIFont.sBold(14)])
            attributedTotalPrice.addAttributes([.font: UIFont.sBold(12)], range: NSRange(location: 0, length: 1))
            self.totalPriceLabel.attributedText = attributedTotalPrice
        }
    }
    
    /// price
    lazy var priceContentView = UIView().then { priceContentView in
        priceContentView.addSubviews([self.titleLabel, self.totalPriceLabel, self.counter])
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalTo(44)
            make.width.equalTo(50)
            make.centerY.equalTo(self.totalPriceLabel.snp.centerY).offset(2)
        }
        
        self.totalPriceLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right)
            make.bottom.equalTo(-12)
        }
        
        self.counter.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-10)
            maker.centerY.equalTo(self.totalPriceLabel.snp.centerY)
            maker.width.equalTo(72)
        }
    }
    
    lazy var titleLabel = UILabel().then { label in
        label.font = .xRegular(12)
        label.textColor = .black
        label.textAlignment = .left
        label.numberOfLines = 1
        label.text = "组合价："
    }
    
    lazy var totalPriceLabel = UILabel().then { label in
        label.textColor = .xC50000
        label.textAlignment = .left
    }
    
    lazy var counter = QCountView().then { countView in
        countView.counterPage = .cart
    }
    
    /// tips
    lazy var tipsContentView = UIView().then { tipsContentView in
        tipsContentView.isHidden = true
        tipsContentView.addSubviews([self.iconView, self.tipsLabel])
        self.iconView.snp.makeConstraints { make in
            make.left.equalTo(44)
            make.width.height.equalTo(13)
            make.centerY.equalTo(self.tipsLabel.snp.centerY)
        }
        
        self.tipsLabel.snp.makeConstraints { make in
            make.left.equalTo(self.iconView.snp.right).offset(3)
            make.bottom.equalTo(-12)
        }
    }
    
    lazy var iconView: UIImageView = {
        let view = UIImageView()
        view.contentMode = .scaleAspectFill
        view.image = R.image.after_tips_icon()?.si.imageWithTintColor(color: .xE91331)
        return view
    }()
    
    lazy var tipsLabel: UILabel = {
        let view = UILabel()
        view.font = .xRegular(11)
        view.textColor = .xE91331
        view.text = "组合已失效"
        return view
    }()
    
    lazy var giftsView = SICartProductGiftsView().then { view in
        view.isHidden = true
    }
}
