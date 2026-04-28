//
//  ActivityGiftsVC.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/5/30.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.SISLabel
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QiPhoneX

import UIKit
import RxDataSources
import SnapKit
import SwifterSwift
import Then


class ActivityGiftsVC: SBaseViewController {
    ///类型，1普通商品，2换购商品，3满赠商品
    var goodsType: Int = 3
    var selectedGiftsModelsBlock: ((([CartAddModel]) -> Void))?
    var activityModel: ProductActivityModel?
    var selectedGiftModels: [CartAddModel]?
    var userCancelAll: Int = 0
    ///2.4.0增加
    var isChoseComb = false
    var giftModels: [ActivityGiftsModel]? {
        didSet {
            self.refresh()
            self.tableView.emptyDataSetView { emptyDataSetView in emptyDataSetView.isHidden = false}
        }
    }
    
    // 虚拟激励
    var incentiveGoods = [ActivityGiftsModel]() {
        didSet {
            self.tableView.si.reloadDataWithStyle()
        }
    }
    
    private var categoryAmountMaxLimit = 0
    private let lifeViewModel = LifeViewModel()
    private lazy var selectNumberLable: SISLabel = {
        let view = SISLabel()
        view.font =  .xRegular(14)
        view.textAlignment = .center
        view.textColor = .xC50000
        view.verticalAlignment = .VerticalAlignmentMiddle
        view.backgroundColor = UIColor.xDFA450.withAlphaComponent(0.1)
        view.text = "已领取0件，还可以领取0件"
        view.lineBreakMode = .byTruncatingTail
        return view
    }()
    
    //    private lazy var tableView = UITableView().then { tableView in
    //        tableView.si.tableViewDefault()
    //        tableView.accessibilityValue = kContentListValue
    //        tableView.backgroundColor = .xFAFAFA
    //        tableView.separatorStyle = .none
    //        tableView.tableFooterView = UIView()
    //        tableView.contentInset = UIEdgeInsets(top: 12, left: 0, bottom: 0, right: 0)
    //        tableView.si.registerCellClass(ActivityGiftBuyViewCell.self)
    //        tableView.si.registerHeaderFooterClass(ActivityGiftBuyHeaderView.self)
    //        tableView.dataSource = self
    //        tableView.delegate = self
    //    }
    
    private lazy var tableView: UITableView = {
        let tableView = UITableView.init(frame: .zero, style: .grouped)
        tableView.si.tableViewDefault()
        tableView.accessibilityValue = kContentListValue
        tableView.backgroundColor = .xFAFAFA
        tableView.separatorStyle = .none
        tableView.contentInsetAdjustmentBehavior = .never
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: 0, right: 0)
        tableView.si.registerCellClass(ActivityGiftBuyViewCell.self)
        tableView.si.registerHeaderFooterClass(ActivityGiftBuyHeaderView.self)
        tableView.dataSource = self
        tableView.delegate = self
        return tableView
    }()
    
    lazy var confirmButton = UIButton().then { button in
        button.setTitle("完成", for: .normal)
        button.titleLabel?.font = .xMedium(14)
        button.cornerRadius = 4
        button.si.backgroundColor(UIColor(hex: 0x046626)!, for: .normal)
        button.rx.tap.subscribe(onNext: { [weak self] _ in
            guard let `self` = self else {return}
            var giftModels = [CartAddModel]()
            giftModels.append(contentsOf: ActivityGiftsVC.giftModelsConversionCartAddModels(activityCode: self.activityModel?.activityCode, models: self.giftModels))
            giftModels.append(contentsOf: ActivityGiftsVC.giftModelsConversionCartAddModels(activityCode: self.activityModel?.activityCode, models: self.incentiveGoods))
            self.selectedGiftsModelsBlock?(giftModels)
            self.leftAction()
        }).disposed(by: self.rx.disposeBag)
    }
    
    override func viewDidLoad() {
        super.viewDidLoad()
        self.customTitle = "选择赠品"
        self.view.backgroundColor = .white
        self.view.addSubviews([self.selectNumberLable, self.tableView, self.confirmButton])
        self.selectNumberLable.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(30)
            make.top.equalTo(self.customNavBarView.snp.bottom)
        }
        
        self.tableView.snp.makeConstraints { make in
            make.leading.trailing.equalToSuperview()
            make.bottom.equalTo(self.confirmButton.snp.top).offset(-16)
            make.top.equalTo(self.selectNumberLable.snp.bottom)
        }
        
        self.confirmButton.snp.makeConstraints { make in
            make.leading.equalToSuperview().offset(16)
            make.trailing.equalToSuperview().offset(-16)
            make.height.equalTo(44)
            make.bottom.equalToSuperview().offset(QiPhoneX ? -40 : -16)
        }
        self.bind()
    }
    
    func bind() {
        self.lifeViewModel.goodsActivityGiftsListVariable.skip(1).subscribe(onNext: { [weak self] giftsListModel in
            guard let self = self else { return }
            self.categoryAmountMaxLimit = giftsListModel.categoryAmount
            // 激励
            self.incentiveGoods = giftsListModel.incentiveGoods
            // 赠品
            if let seletedGifts = self.selectedGiftModels, !seletedGifts.isEmpty {
                giftsListModel.giftGoods.forEach { item in
                    if seletedGifts.contains(where: { $0.skuCode == item.skuCode }) {
                        item.selectedState = true
                    } else {
                        item.selectedState = false
                    }
                }
                
            }
            self.giftModels = giftsListModel.giftGoods
        }).disposed(by: self.rx.disposeBag)
        
        self.baseLoginSucessDataRefresh()
    }
    
    override func baseLoginSucessDataRefresh() {
        if let activityModel = self.activityModel {
            self.lifeViewModel.fetchActivityGifts(activityCode: activityModel.activityCode,
                                                  source: .buy,
                                                  skuCode: activityModel.buySkuCode,
                                                  amount: activityModel.buyAmount,
                                                  cancelAll: self.userCancelAll,
                                                  selectGifts: self.selectedGiftModels,
                                                  isChoseComb: isChoseComb)
        }
    }
}

extension ActivityGiftsVC: UITableViewDataSource, UITableViewDelegate {
    
    func numberOfSections(in tableView: UITableView) -> Int {
        if self.incentiveGoods.count > 0 && self.giftModels?.count ?? 0 > 0 {
            return 2
        } else if self.incentiveGoods.count == 0 && self.giftModels?.count ?? 0 > 0 {
            return 1
        } else if self.incentiveGoods.count > 0 && self.giftModels?.count ?? 0 == 0 {
            return 1
        } else {
            return 0
        }
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if self.incentiveGoods.count > 0 && self.giftModels?.count ?? 0 > 0 {
            if section == 0 {
                return self.giftModels?.count ?? 0
            } else {
                return self.incentiveGoods.count
            }
        } else if self.incentiveGoods.count == 0 && self.giftModels?.count ?? 0 > 0 {
            return self.giftModels?.count ?? 0
        } else if self.incentiveGoods.count > 0 && self.giftModels?.count ?? 0 == 0 {
            return self.incentiveGoods.count
        } else {
            return 0
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ActivityGiftBuyViewCell.self)
        cell.delegate = self
        cell.pageType = .buy
        cell.checkBox.isHidden = false
        if self.incentiveGoods.count > 0 && self.giftModels?.count ?? 0 > 0 {
            if indexPath.section == 0 {
                if self.goodsType == 2 {
                    cell.bookView.exchangePriceL.isHidden = false
                } else {
                    cell.bookView.exchangePriceL.isHidden = true
                }
                if let goodsModel = self.giftModels?[indexPath.row] {
                    cell.checkBoxEventView.isUserInteractionEnabled = goodsModel.isSelect
                    cell.bookView.giftModel = goodsModel
                    cell.checkBox.isHighlighted = goodsModel.selectedState
                    if !goodsModel.selectedState {
                        if goodsModel.isSelect {
                            cell.checkBox.image = R.image.ic_selected_n()
                        } else {
                            cell.checkBox.image = R.image.ic_selected_d()
                        }
                    } else {
                        cell.checkBox.image = R.image.ic_selected_s()
                    }
                    cell.checkBox.rx.tap()
                        .subscribe(onNext: {[weak self] () in
                            guard let `self` = self else { return }
                            if self.categoryAmountMaxLimit > 0 &&
                                goodsModel.stockAmount > 0 {
                                QToast(message: "最多可领\(self.categoryAmountMaxLimit)件，请取消已选赠品后再选择其他赠品")
                            }
                        })
                        .disposed(by: cell.disposeBag)
                    cell.bookView.countView.countObject.subscribe(onNext: { [weak self] (count) in
                        if count > goodsModel.stockAmount {
                            goodsModel.number = goodsModel.stockAmount
                            cell.bookView.countView.number = goodsModel.number
                        } else {
                            if goodsModel.number == count {
                                if count == goodsModel.singleCategoryAmountMaxLimit &&
                                    goodsModel.tempSingleCategoryAmountMaxLimit != -1 {
                                    if self?.goodsType == 2 {
                                        QToast(message: "此商品数量超过换购上限")
                                    } else {
                                        QToast(message: "此满赠商品数量超过赠送上限")
                                    }
                                } else if count == goodsModel.stockAmount {
                                    QToast(message: "商品库存不足")
                                } else if count == 1 {
                                    QToast(message: "数量不能再少啦")
                                }
                            }
                            goodsModel.number = count
                        }
                    }).disposed(by: cell.disposeBag)
                }
            } else {
                let goodsModel = self.incentiveGoods[indexPath.row]
                cell.bookView.giftModel = goodsModel
                cell.checkBox.isHidden = true
            }
        } else if self.incentiveGoods.count == 0 && self.giftModels?.count ?? 0 > 0 {
            if self.goodsType == 2 {
                cell.bookView.exchangePriceL.isHidden = false
            } else {
                cell.bookView.exchangePriceL.isHidden = true
            }
            if let goodsModel = self.giftModels?[indexPath.row] {
                cell.checkBoxEventView.isUserInteractionEnabled = goodsModel.isSelect
                cell.bookView.giftModel = goodsModel
                cell.checkBox.isHighlighted = goodsModel.selectedState
                if !goodsModel.selectedState {
                    if goodsModel.isSelect {
                        cell.checkBox.image = R.image.ic_selected_n()
                    } else {
                        cell.checkBox.image = R.image.ic_selected_d()
                    }
                } else {
                    cell.checkBox.image = R.image.ic_selected_s()
                }
                cell.checkBox.rx.tap()
                    .subscribe(onNext: {[weak self] () in
                        guard let `self` = self else { return }
                        if self.categoryAmountMaxLimit > 0 &&
                            goodsModel.stockAmount > 0 {
                            QToast(message: "最多可领\(self.categoryAmountMaxLimit)件，请取消已选赠品后再选择其他赠品")
                        }
                    })
                    .disposed(by: cell.disposeBag)
                cell.bookView.countView.countObject.subscribe(onNext: { [weak self] (count) in
                    if count > goodsModel.stockAmount {
                        goodsModel.number = goodsModel.stockAmount
                        cell.bookView.countView.number = goodsModel.number
                    } else {
                        if goodsModel.number == count {
                            if count == goodsModel.singleCategoryAmountMaxLimit &&
                                goodsModel.tempSingleCategoryAmountMaxLimit != -1 {
                                if self?.goodsType == 2 {
                                    QToast(message: "此商品数量超过换购上限")
                                } else {
                                    QToast(message: "此满赠商品数量超过赠送上限")
                                }
                            } else if count == goodsModel.stockAmount {
                                QToast(message: "商品库存不足")
                            } else if count == 1 {
                                QToast(message: "数量不能再少啦")
                            }
                        }
                        goodsModel.number = count
                    }
                }).disposed(by: cell.disposeBag)
            }
        } else if self.incentiveGoods.count > 0 && self.giftModels?.count ?? 0 == 0 {
            let goodsModel = self.incentiveGoods[indexPath.row]
            cell.bookView.giftModel = goodsModel
            cell.checkBox.isHidden = true
            cell.bookView.snp.remakeConstraints {
                $0.left.equalToSuperview().offset(12)
                $0.right.equalToSuperview().offset(-12)
                $0.top.equalTo(12)
                $0.bottom.equalTo(-12)
            }
        } else {
            return UITableViewCell()
        }
        
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if self.incentiveGoods.count > 0 && self.giftModels?.count ?? 0 > 0 {
            if indexPath.section == 0 {
                if let goodsModel = self.giftModels?[indexPath.row] {
                    let vcModel = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode)
                    QLink.linkGoodsVC(from: vcModel)
                }
            }
        } else if self.incentiveGoods.count == 0 && self.giftModels?.count ?? 0 > 0 {
            if let goodsModel = self.giftModels?[indexPath.row] {
                let vcModel = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode)
                QLink.linkGoodsVC(from: vcModel)
            }
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        if self.incentiveGoods.count > 0 && self.giftModels?.count ?? 0 > 0 {
            let view = tableView.dequeueReusableHeaderFooterView(withClass: ActivityGiftBuyHeaderView.self)
            if section == 0 {
                view.titleLabel.text = "可选赠品:"
                view.titleLabel.snp.remakeConstraints { make in
                    make.centerY.equalToSuperview()
                    make.left.equalToSuperview().offset(16)
                }
            } else {
                view.titleLabel.text = "附赠:"
                view.titleLabel.snp.remakeConstraints { make in
                    make.top.equalToSuperview()
                    make.left.equalToSuperview().offset(16)
                }
            }
            return view
        } else {
            return UIView()
        }
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if self.incentiveGoods.count > 0 && self.giftModels?.count ?? 0 > 0 {
            if section == 0 {
                return 50
            }
            return 34
        }
        return 0.01
    }
    
    func refresh() {
        if self.categoryAmountMaxLimit <= 0 {
            self.giftModels?.forEach({ goods in
                goods.isSelect = false
            })
            if self.activityModel?.activityCategory == .REACH_GIFT {
                self.selectNumberLable.text = "已领取0件，还可以领取0件"
            } else if self.activityModel?.activityCategory == .EACH_REACH_GIFT {
                self.selectNumberLable.text = "可领取以下所有商品"
            }
        } else {
            let selectedAddModelArray = ActivityGiftsVC.giftModelsConversionCartAddModels(activityCode: self.activityModel?.activityCode, models: self.giftModels)
            let selectCount = selectedAddModelArray.count//+self.incentiveGoods.filter({$0.stockAmount>0}).count
            if self.activityModel?.activityCategory == .REACH_GIFT {
                self.selectNumberLable.text = "已领取\(selectCount)件，还可以领取\(max(0, (self.categoryAmountMaxLimit-selectCount)))件"
                self.confirmButton.isEnabled = (selectCount > 0)
            } else if self.activityModel?.activityCategory == .EACH_REACH_GIFT {
                self.selectNumberLable.text = "可领取以下所有商品"
//                self.confirmButton.isEnabled = (selectCount == 0 ||
//                                                selectCount == self.categoryAmountMaxLimit)
                self.confirmButton.isEnabled = (selectCount == self.categoryAmountMaxLimit)
            }
            if selectCount >= self.categoryAmountMaxLimit {
                self.giftModels?.forEach(where: {$0.selectedState == false}, body: { goods in
                    goods.isSelect = false
                })
                self.giftModels?.forEach(where: {$0.selectedState == true}, body: { goods in
                    goods.isSelect = true
                })
            } else {
                self.giftModels?.forEach({ goods in
                    goods.isSelect = goods.stockAmount > 0 && goods.disable != true
                })
            }
        }
        self.tableView.si.reloadDataWithStyle()
    }
}

extension ActivityGiftsVC: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let giftCell = cell as? ActivityGiftBuyViewCell,
           let indexPath = self.tableView.indexPath(for: giftCell) {
            if !giftCell.checkBox.isHidden { // 图片左边：只有赠品可以点，激励不能点
                if let goodsModel = self.giftModels?[indexPath.row] {
                    goodsModel.selectedState = !goodsModel.selectedState
                    self.refresh()
                }
            }
        }
    }
}

extension ActivityGiftsVC {
    
    /// 赠品模型转购物车模型
    /// - Parameter activityCode: 活动code
    /// - Parameter models: 赠品模型
    /// - Returns: 购物车模型
    class func giftModelsConversionCartAddModels(activityCode: String? = nil,
                                                 models: [ActivityGiftsModel]? = nil) -> [CartAddModel] {
        var cartAddModels = [CartAddModel]()
        if let giftModels = models {
            for goods in giftModels where
            goods.selectedState == true &&
            goods.stockAmount > 0 &&
            goods.stockAmount >= goods.number {
                let cartAddModel = CartAddModel(spuId: goods.spuCode,
                                                skuId: goods.skuCode,
                                                quantity: goods.number,
                                                activityCode: activityCode,
                                                redeemPrice: goods.discount,
                                                giftTypeEnum: goods.giftTypeEnum)
                cartAddModels.append(cartAddModel)
            }
        }
        return cartAddModels
    }
}
