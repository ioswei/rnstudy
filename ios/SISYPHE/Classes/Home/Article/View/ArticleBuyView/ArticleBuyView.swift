//
//  ThemeBuyView.swift
//  SISYPHE
//
//  Created by liyuanbo on 2019/11/7.
//  Copyright © 2019 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.MainScheduler
import protocol RxSwift.ReactiveCompatible
import typealias RxSwift.RxTimeInterval
import let SiSYPHEBase.QHeightBottom
import let SiSYPHEBase.QHeightScreen
import let SiSYPHEBase.QHeightZero
import let SiSYPHEBase.QiPhoneX

import UIKit

// 弹窗类型
enum BuyViewType: Int {
    case article = 0
    case h5
}

class ArticleBuyView: QModalView {
    var articleId: String?
    
    override func show() {
        super.show()
    }
    
    override func dismiss() {
        super.dismiss()
    }
    
    var type: BuyViewType = .article
    
    // MARK: - viewLayout
    
    override func viewLayout() {
        super.viewLayout()
        linkPage = .dailyTopic
        checkAllButton.isHidden = false
        checkAllButton.isSelected = false
        self.titleLabel.text = ""
        self.backgroundColor = .xBlack(0.65)
        self.backViewHeight = QHeightScreen - 163.fit
        // addSubViews
        backView.addSubview(topLabel)
        backView.addSubview(tableView)
        backView.sendSubviewToBack(tableView)
        backView.addSubview(bottomView)
        backView.addSubview(self.line)
        makeConstraints()
        bind()
        tableView.si.addDelegate(self)
    }
    
    func bind() {
        // 是否显示全选按钮事件
        isShowAllBtn.asDriver()
            .map({ !$0 })
            .drive(checkAllButton.rx.isHidden)
            .disposed(by: rx.disposeBag)
        // 全选按钮是否选中事件
        haveDeselected.asDriver()
            .map({ $0 })
            .drive(checkAllButton.rx.isSelected)
            .disposed(by: rx.disposeBag)
        // 全选按钮点击事件
        checkAllButton.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else { return }
            
            self.checkAllButton.isSelected = !self.checkAllButton.isSelected
            self.checkAllBtnDown(isSelected: self.checkAllButton.isSelected)
        }).disposed(by: rx.disposeBag)
        
        // 底部Label
        deselectedCellNumber.asDriver()
            .map({ [weak self] number, noDefaultSelected -> (Int, Bool) in
                guard let `self` = self else { return (number, noDefaultSelected) }
                if number == 0 && noDefaultSelected == false {
                    // topLabel消失
                    self.topLabel.alpha = 0
                } else {
                    self.topLabel.alpha = 1
                    if number > 0 {
                        self.line.isHidden = false
                        self.checkAllButton.isHidden = false
                        self.tableView.snp.updateConstraints { maker in
                            maker.top.equalTo(52)
                        }
                    } else {
                        self.checkAllButton.isHidden = true
                        self.line.isHidden = true
                        self.tableView.snp.updateConstraints { maker in
                            maker.top.equalTo(6)
                        }
                    }
                }
                return (number, noDefaultSelected)
            })
            .map({ number, noDefaultSelected -> String in
                if noDefaultSelected {
                    // 没有可选的商品
                    return "当前书单没有可加购的商品"
                } else {
                    return "有\(number)件商品尚未选中，请选择商品规格"
                }
            })
            .drive(topLabel.rx.text)
            .disposed(by: rx.disposeBag)
        
        bottomView.cartButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe { [weak self] _ in
            guard let `self` = self else { return }
            
            if !self.isHaveSelected.value {
                QToast(message: "还没有选择商品哦")
            } else {
                let cardAddModels = self.getParams(isBuy: false)
                if cardAddModels.count > 0 {
                    self.viewModel.addPrimaryGoodsToCart(cardAddModels.reversed())
                }
            }
            
        }.disposed(by: self.rx.disposeBag)
        
        viewModel.toastObject.subscribe(onNext: { msg in
            QToast(message: msg)
        }).disposed(by: self.rx.disposeBag)
        
        viewModel.resultObject.subscribe(onNext: { action in
            switch action {
            case let .toast(message):
                QToast(message: message)
            case .refresh:
                self.cartReply.accept(true)
                self.dismiss()
            default:
                break
            }
        }, onError: nil, onCompleted: nil, onDisposed: nil).disposed(by: rx.disposeBag)
        
        NotificationCenter.default.rx.notification(UIResponder.keyboardWillChangeFrameNotification)
            .take(until: self.rx.deallocated)
            .subscribe { notification in
                if let keyWindow = UIWindow.key,
                   keyWindow.subviews.first(where: { $0.isKind(of: SKUComponent.self) }) != nil {
                    return
                }
                let keyRect = (notification.element?.userInfo?[UIResponder.keyboardFrameEndUserInfoKey] as? NSValue)!.cgRectValue
                let offsetY = keyRect.origin.y == QHeightScreen ? 0 : 230.fit
                self.backView.transform = CGAffineTransform(translationX: 0, y: -offsetY)
            }.disposed(by: rx.disposeBag)
    }
    
    // MARK: - makeConstraints
    
    func makeConstraints() {
        self.tableView.snp.makeConstraints {
            $0.top.equalTo(52)
            $0.leading.trailing.bottom.equalToSuperview()
        }
        self.bottomView.snp.makeConstraints {
            $0.left.right.bottom.equalToSuperview()
            if QHeightBottom > 0 {
                $0.height.equalTo(64 + QHeightBottom)
            } else {
                $0.height.equalTo(72 + QHeightBottom)
            }
        }
        self.topLabel.snp.makeConstraints { make in
            make.bottom.equalTo(bottomView.snp.top)
            make.left.right.equalToSuperview()
            make.height.equalTo(28)
        }
        
        self.line.snp.makeConstraints {
            $0.top.equalTo(52)
            $0.leading.trailing.equalToSuperview()
            $0.height.equalTo(0.5)
        }
    }
    
    // MARK: - Properties
    
    private var isShowAllBtn = BehaviorRelay<Bool>(value: false) // 是否显示全选按钮
    private var isHaveSelected = BehaviorRelay<Bool>(value: true) // 是否有选中的商品
    private var deselectedCellNumber = BehaviorRelay<(Int, Bool)>(value: (0, false)) // (未选中商品数量,是否有可选的)
    private var haveDeselected = BehaviorRelay<Bool>(value: false) // 是否有没有选择的
    let cartReply = BehaviorRelay<Bool>(value: false)
    let viewModel = CartViewModel()
    var list: [ArticleGoodsModel]? {
        didSet {
            guard let tempList = list else {
                return
            }
            dealList()
            // 全选按钮
            isShowAllBtn.accept(tempList.contains(where: { $0.defaultChecked == true }))
            if tempList.contains(where: { $0.defaultChecked == true && $0.skuPrimaryProperty.count == 0 }) {
                // 有可以选中的商品，则显示全选按钮，并且选中状态
                checkAllButton.isSelected = true
            }
            if !tempList.contains(where: { $0.selected }) {
                checkAllButton.isSelected = false
                checkAllButton.isEnabled = false
                if !tempList.contains(where: { $0.defaultChecked }) {
                    deselectedCellNumber.accept((0, true))
                } else {
                    deselectedCellNumber.accept((0, false))
                }
            }
        }
    }
    
    // MARK: - - lazy
    
    lazy var tableView: UITableView = {
        let tableView = UITableView(frame: CGRect.zero, style: .plain)
        tableView.si.registerCellClass(ArticleBuyViewCell.self)
        tableView.si.tableViewDefault()
        tableView.sectionFooterHeight = 8
        tableView.sectionHeaderHeight = QHeightZero
        tableView.separatorStyle = .none
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: (QiPhoneX ? 64 : 72) + QHeightBottom + 28, right: 0)
        return tableView
    }()
    
    lazy var bottomView: ArticleBottomView = {
        let view = ArticleBottomView()
        return view
    }()
    
    lazy var topLabel: UILabel = {
        let topLabel = UILabel()
        topLabel.numberOfLines = 1
        topLabel.textColor = .white
        topLabel.font = .xRegular(14)
        topLabel.textAlignment = .center
        topLabel.alpha = 0
        topLabel.backgroundColor = .xD7A462.withAlphaComponent(0.8)
        return topLabel
    }()
    
    lazy var line: UIView = {
        let view = UIView()
        return view
    }()
    
    override func layoutSubviews() {
        super.layoutSubviews()
        DispatchQueue.main.asyncAfter(deadline: .now()) {
            QTools.drawLineDashByCAShapeLayer(self.line, 4, 4, UIColor.xE5E5E5, true)
        }
    }
}

extension ArticleBuyView: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        return list?.count ?? 0
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.si.dequeueReusableCell(ArticleBuyViewCell.self)
        let goodsModel = list![indexPath.row]
        
        var model = goodsModel.exts?.first
        if goodsModel.skuPrimaryProperty.count > 0 {
            model = goodsModel.selectSKUModel
        }
        cell.goodsModel = goodsModel
        /// 停售商品
        if model?.appChannelOpen == 0 { /// app不可购买
            cell.isOnSaleStatus = true
        } else if model?.onSale == 2 {
            if let model = model {
                if model.onSaleCopyrighting.isEmpty {
                    cell.setupStopOnSale(stopOnSale: true, onSaleString: "暂未开售")
                } else {
                    cell.setupStopOnSale(stopOnSale: true, onSaleString: model.onSaleCopyrighting)
                }
            }
        } else if model?.onSale == 0 {
            cell.isOnSaleStatus = true
        } else {
            cell.advanceStatus = (model?.advanceSale == 1 && model?.advanceStatus == 0)
        }
        cell.checkBox.rx.tap().throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self] () in
                guard let `self` = self else { return }
                if goodsModel.skuPrimaryProperty.count > 0 && goodsModel.selectSKUModel == nil && goodsModel.defaultChecked {
                    // 文创商品 && 还没有选中规格
                    self.showSKUSelectionView(at: indexPath)
                } else if goodsModel.defaultChecked {
                    goodsModel.selected = !goodsModel.selected
                    self.tableView.reloadData()
                    self.cal(isAllBtnClick: false)
                }
            })
            .disposed(by: cell.disposeBag)
        cell.checkBox.isHighlighted = goodsModel.selected
        if !goodsModel.defaultChecked {
            cell.checkBox.image = R.image.ic_selected_d()
        } else if !goodsModel.selected {
            cell.checkBox.image = R.image.ic_selected_n()
        } else {
            cell.checkBox.image = R.image.ic_selected_s()
        }
        cell.bookView.model = list![indexPath.row]
        cell.bookView.skuButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] _ in
            guard let self = self else { return }
            if goodsModel.skuAttributeDisPlay {
                self.showSKUSelectionView(at: indexPath)
            }
        }).disposed(by: cell.disposeBag)
        cell.bookView.countView.countObject.subscribe(onNext: { [weak self] count in
            if count == model?.number && model?.number != 1 {
                return
            }
            if goodsModel.skuPrimaryProperty.count > 0 && goodsModel.selectSKUModel == nil {
                // 文创商品、没有选择规格
                QToast(message: "请先选择商品规格")
                return
            }
            if count > model!.stockAmount {
                model!.number = model!.stockAmount
                cell.bookView.countView.number = model!.number
                QToast(message: "商品库存不足")
            } else {
                model!.number = count
                // 数量变更获取活动信息
                self?.viewModel.fetchSkuSpuActivityInfo(skuCode: model!.skuCode, quantity: model!.number) { resultModel in
                    goodsModel.selectSKUModel?.goodsActivityDTOS = resultModel.activity
                    self?.tableView.reloadRows(at: [indexPath], with: .automatic)
                }
            }
            self?.cal(isAllBtnClick: false)
        }).disposed(by: cell.disposeBag)
        
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        let goodsModel = list![indexPath.row]
        if !goodsModel.defaultChecked {
            return
        }
        if goodsModel.skuPrimaryProperty.count > 0 {
            // 文创 && 还没有规格
            if goodsModel.selectSKUModel == nil {
                QToast(message: "请先选择规格")
            } else {
                goodsModel.selected = !goodsModel.selected
                tableView.reloadData()
                cal(isAllBtnClick: false)
            }
        } else {
            goodsModel.selected = !goodsModel.selected
            tableView.reloadData()
            cal(isAllBtnClick: false)
        }
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return UIView()
    }
}

extension ArticleBuyView {
    //    func selectSKUComplete(model: ArticleGoodsModel, lifeSkuModel: LifeSkuModel, indexPath: IndexPath) {
    //        lifeSkuModel.advanceStatus = model.exts?.filter({ $0.skuCode == lifeSkuModel.skuCode }).first?.advanceStatus ?? 1
    //        model.selectSKUModel = lifeSkuModel
    //        model.selected = model.defaultChecked
    func selectSKUComplete(model: ArticleGoodsModel, lifeSkuModel: SKUInfoModel?, quantity:Int, indexPath: IndexPath) {
        //        lifeSkuModel.advanceStatus = model.exts?.filter({ $0.skuCode == lifeSkuModel.skuCode }).first?.advanceStatus ?? 1
        guard let skuModel = model.exts?.filter({ $0.skuCode == lifeSkuModel?.skuCode ?? ""}).first else { return }
        //        let skuModel = model.exts?.filter({ $0.skuCode == lifeSkuModel.skuCode }).first?.advanceStatus ?? 1
        model.selectSKUModel = skuModel
        model.selected = model.defaultChecked
        self.tableView.reloadData()
        self.cal(isAllBtnClick: false)
        if model.selectSKUModel?.goodsActivityDTOS == nil {
            //            self.viewModel.fetchSkuSpuActivityInfo(skuCode: lifeSkuModel.skuCode, quantity: lifeSkuModel.number) { resultModel in
            //                model.selectSKUModel?.goodsActivityDTOS = resultModel.activity
            //                self.tableView.reloadRows(at: [indexPath], with: .automatic)
            //            }
            self.viewModel.fetchSkuSpuActivityInfo(skuCode: skuModel.skuCode,
                                                   quantity: quantity) { resultModel in
                model.selectSKUModel?.goodsActivityDTOS = resultModel.activity
                self.tableView.reloadRows(at: [indexPath], with: .automatic)
            }
        }
    }
    
    func showSKUSelectionView(at indexPath: IndexPath) {
        guard let model = self.list?[indexPath.item] else { return }
        let snapshotModel = SKUInfoModel()
        snapshotModel.spuName = model.appShowName
        snapshotModel.imgUrl = model.appImgUrl
        snapshotModel.salePrice = "\(model.salePrice)"
        snapshotModel.authorName = model.authorDisplayText
        snapshotModel.pressName = model.pressName
        snapshotModel.spuType = model.spuType
        var spuCode = model.spuCode
        var skuCode: String?
        if let selectSKUModel = model.selectSKUModel {
            spuCode = selectSKUModel.spuCode
            skuCode = selectSKUModel.skuCode
        }
        let skuSheet = SKUSheet.show(spuCode: spuCode,
                                     skuCode: skuCode,
                                     usageChannel: .CART_CHANGE_SPEC,
                                     snapshotModel: snapshotModel)
        skuSheet?.modifySkuUpdated = {[weak self] skuModel, quantity in
            guard let self = self else { return }
            self.selectSKUComplete(model: model,
                                   lifeSkuModel: skuModel,
                                   quantity: quantity,
                                   indexPath: indexPath)
        }
        //        if let lifeModel = model.lifeModel {
        //            SKUComponent.show(from: self.si.getCurrentVC()!,
        //                              lifeModel: lifeModel,
        //                              amount: model.selectSKUModel?.number ?? 1,
        //                              actionStyle: .articleModify,
        //                              selectedSku: model.selectSKUModel,
        //                              selectionUpdated: { skuUpdateModel in
        //                                  if let lifeSkuModel = skuUpdateModel.selectedSku,
        //                                     lifeSkuModel.stockAmount > 0,
        //                                     lifeSkuModel.publishStatus == 2,
        //                                     lifeSkuModel.onSale == 1,
        //                                     lifeSkuModel.appChannelOpen == 1 {
        //                                      self.selectSKUComplete(model: model, lifeSkuModel: lifeSkuModel, indexPath: indexPath)
        //                                  }
        //                              })
        //        } else {
        //            SKUComponent.show(from: self.si.getCurrentVC()!,
        //                              spuCode: model.spuCode,
        //                              actionStyle: .articleModify) { skuUpdateModel in
        //                if let lifeSkuModel = skuUpdateModel.selectedSku,
        //                   lifeSkuModel.stockAmount > 0,
        //                   lifeSkuModel.publishStatus == 2,
        //                   lifeSkuModel.onSale == 1,
        //                   lifeSkuModel.appChannelOpen == 1 {
        //                    self.selectSKUComplete(model: model, lifeSkuModel: lifeSkuModel, indexPath: indexPath)
        //                }
        //            } lifeModelLoaded: { loadLifeModel in
        //                model.lifeModel = loadLifeModel
        //            }
        //        }
    }
}

extension ArticleBuyView {
    // MARK: - action isAllBtnClick :代表是否点击了全选按钮
    
    func cal(isAllBtnClick: Bool) {
        guard list != nil else {
            return
        }
        var aSelected = false
        var total: NSDecimalNumber = 0
        var totalNumber: Int = 0
        var allSelected = true
        var deselectedNumber = 0
        if list!.contains(where: { $0.selected }) {
            checkAllButton.isEnabled = true
        }
        list?.forEach({ model in
            // 重置全选按钮是否选中
            if model.selected || (model.selectSKUModel == nil && model.skuPrimaryProperty.count > 0) || model.defaultChecked == false {
            } else {
                allSelected = false
                deselectedNumber = 0
            }
            
            checkAllButton.isSelected = allSelected
            
            // 是否显示顶部Label以及统计未选规格的文创商品数量
            if checkAllButton.isSelected && model.skuPrimaryProperty.count > 0 && model.selectSKUModel == nil && model.defaultChecked {
                deselectedNumber += 1
            }
            
            // 计算总价格
            if model.selected {
                var tempModel = model.exts?.first
                if model.skuPrimaryProperty.count > 0 {
                    tempModel = model.selectSKUModel
                }
                let price = NSDecimalNumber(value: tempModel!.salePrice)
                let number = NSDecimalNumber(value: tempModel!.number)
                if price != 0 && number.intValue != 0 {
                    total = total.adding(price.multiplying(by: number))
                    totalNumber += number.intValue
                    aSelected = true
                }
            }
        })
        if !isAllBtnClick {
            // 只有不是点击全选按钮的时候才发出事件
            haveDeselected.accept(allSelected)
        }
        deselectedCellNumber.accept((deselectedNumber, !list!.contains(where: { $0.defaultChecked == true })))
        bottomView.total = total.stringValue
        bottomView.totalNumber = totalNumber
        isHaveSelected.accept(aSelected)
    }
    
    func getParams(isBuy: Bool) -> [CartAddModel] {
        var cartAddModels = [CartAddModel]()
        for goodsModel in list! {
            var model = goodsModel.exts?.first
            if goodsModel.skuPrimaryProperty.count > 0 {
                model = goodsModel.selectSKUModel
            }
            if model != nil {
                if goodsModel.selected && !goodsModel.ifSoldOut {
                    let cartAddModel = CartAddModel(spuId: goodsModel.spuCode as String, skuId: model!.skuCode, quantity: model!.number)
                    cartAddModels.append(cartAddModel)
                }
            }
        }
        if cartAddModels.count == 0 {
            QToast(message: "请选择商品")
        }
        return cartAddModels
    }
    
    // MARK: - Action
    
    func checkAllBtnDown(isSelected: Bool) {
        guard let list = self.list else {
            return
        }
        if !isSelected {
            // 全部取消选中
            list.forEach({ $0.selected = false })
            tableView.reloadData()
            cal(isAllBtnClick: true)
        } else {
            // 全部选中
            list.forEach { model in
                if (model.defaultChecked && model.skuPrimaryProperty.count == 0) || (model.skuPrimaryProperty.count > 0 && model.selectSKUModel != nil && model.defaultChecked) {
                    model.selected = true
                } else {
                    model.selected = false
                }
            }
            tableView.reloadData()
            cal(isAllBtnClick: true)
        }
    }
    
    func dealList() {
        if let list = self.list {
            for goodModel in list {
                var model = goodModel.exts?.first
                if goodModel.skuPrimaryProperty.count > 0 {
                    model = goodModel.selectSKUModel
                }
                if goodModel.defaultChecked {
                    goodModel.selected = true
                    if goodModel.skuPrimaryProperty.count > 0 && goodModel.selectSKUModel == nil {
                        goodModel.selected = false
                    }
                    if model != nil {
                        if model!.number <= 1 {
                            model!.number = 1
                        }
                    } else {
                    }
                }
            }
        }
        self.cal(isAllBtnClick: true)
        self.tableView.reloadData()
    }
}
