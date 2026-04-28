//
//  ActivityGiftBuyView.swift
//  SISYPHE
//
//  Created by sisyphe.cn on 2021/7/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import class RxRelay.BehaviorRelay
import class RxSwift.MainScheduler
import typealias RxSwift.RxTimeInterval
import protocol RxSwift.ReactiveCompatible
import enum SiSYPHEBase.VerticalAlignment
import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.SISLabel
import let SiSYPHEBase.QHeightBottom
import class SiSYPHEBase.BaseCell
import let SiSYPHEBase.QiPhoneX
import let SiSYPHEBase.QHeightScreen
import SiSYPHEUIKit
import UIKit

class SIGoodsDetailGiftBuyView: QModalView {
    /// 加入赠品回调 1、[CartAddModel] 赠品数量 2、Int 0 加入购物车 1 更换赠品
    var addGiftBlock: (([CartAddModel], Int) -> Void)?
    /// 活动编码
    var activityCode: String = ""
    /// 赠品所属商品的编码
    var productCode: String = ""
    /// 数量
    var amount: Int = 0
    /// 是否为组合
    var isChoseComb: Bool = false
    /// 活动类型
    var activityCategory: ActivityCategory = .UNKOWN {
        didSet {
            if activityCategory == .EACH_REACH_GIFT {
                /// 每满赠：默认是满足条件的最小数量 商品不可点击选择
                self.titleLabel.text = "查看赠品"
            } else if activityCategory == .REACH_GIFT {
                /// 满赠：默认是满足条件的最小数量
                self.titleLabel.text = "选择赠品"
            }
        }
    }
    
    private let viewModel = SIGoodsDetailGiftBuyViewModel()
    ///sku种类数量最大限制
    private var categoryAmountMaxLimit = 0
    /// 唯一激励 （只有激励商品）
    private var onlyIncentive: Bool = false {
        didSet {
            if self.onlyIncentive {
                self.selectNumberLable.isHidden = true
                self.titleLabel.text = "查看赠品"
                self.tableView.snp.remakeConstraints {
                    $0.top.equalTo(54)
                    $0.leading.equalToSuperview().offset(16)
                    $0.trailing.equalToSuperview().offset(-16)
                    $0.bottom.equalToSuperview()
                }
            } else {
                self.selectNumberLable.isHidden = false
                self.tableView.snp.remakeConstraints {
                    $0.top.equalTo(self.selectNumberLable.snp.bottom)
                    $0.leading.equalToSuperview().offset(16)
                    $0.trailing.equalToSuperview().offset(-16)
                    $0.bottom.equalToSuperview()
                }
            }
        }
    }
    
    private var selectedSkuCodeList: [String]?
    
    /// 激励商品（附赠商品！！）（接口获取的数据筛选出的）
    private var incentiveModels: [ActivityGiftsModel]?
    /// 赠品 （接口获取的数据筛选出的）
    private var giftModels: [ActivityGiftsModel]?
    
    // MARK: - viewLayout
    
    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.text = "选择赠品"
        self.backgroundColor = .xBlack(0.65)
        self.backViewHeight = QHeightScreen - 163.fit
        self.backView.addSubview(self.selectNumberLable)
        self.backView.addSubview(self.tableView)
        self.backView.sendSubviewToBack(self.tableView)
        self.backView.addSubview(self.bottomView)
        self.makeConstraints()
        self.bind()
        self.tableView.si.addDelegate(self)
        tableView.emptyTapBlock = { [weak self]  in
            guard let self = self else { return }
            self.refreshData()
        }
    }
    
    // MARK: - bind
    
    private func bind() {
        viewModel.resultObject.subscribe(onNext: { [weak self] action in
            guard let self = self else { return }
            switch action {
            case let .refresh(resp):
                if let resp = resp as? ActivityGiftsListModel {
                    self.bottomView.confirmButton.isEnabled = true
                    self.categoryAmountMaxLimit = resp.categoryAmount
                    /// 已选择的sku集合
                    self.selectedSkuCodeList = resp.selectedSkuCodeList
                    ///  激励
                    self.incentiveModels = resp.incentiveGoods
                    ///  赠品
                    self.giftModels = resp.giftGoods
                    self.onlyIncentive = resp.incentiveGoods.count > 0 && resp.giftGoods.count <= 0 ? true : false
                    /// 不可选择
                    let notSelectableArray = resp.giftGoods.filter({ $0.stockAmount == 0 || $0.stockAmount < $0.number || $0.disable == true })
                    notSelectableArray.forEach { goods in
                        goods.selectedState = false
                        goods.isSelect = false
                    }
                    if (notSelectableArray.count == resp.giftGoods.count) && self.onlyIncentive == false {
                        refreshWithHasBeenCollectedCompletely()
                    } else {
                        self.refreshWithSelectSkus(resp.selectedSkuCodeList)
                    }
                }
            case .failed:
                self.tableView.si.reloadData(.faild)
            case .lost:
                self.tableView.si.reloadData(.lost)
            default:
                break
            }
            self.si.dismissHud()
        }).disposed(by: rx.disposeBag)
        
        
        viewModel.toastStateObject.subscribe(onNext: { string, state in
            SIToast.makeToast(string, state, false, .viewController)
        }).disposed(by: rx.disposeBag)
        
        self.bottomView.confirmButton.rx.tap.debounce(RxTimeInterval.milliseconds(300), scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self](_) in
                guard let `self` = self else { return }
                if self.categoryAmountMaxLimit == 0 && !self.onlyIncentive {
                    /// 可选择数量等于0
                    self.addGiftBlock?([], 0)
                    self.dismiss()
                    return
                }
                /// 根据已选择的sku集合判断 为加购还是修改购物车赠品 type 0 加购 1 修改赠品
                let type =  self.selectedSkuCodeList?.count ?? 0 > 0 ? 1 : 0
                if self.onlyIncentive {
                    /// 只有激励附赠商品
                    self.addGiftBlock?([], type)
                    self.dismiss()
                    return
                }
                /// 判断已经选择的数量是否大于1
                let array = ActivityGiftsVC.giftModelsConversionCartAddModels(activityCode: self.activityCode, models: self.giftModels)
                if array.count > 0 {
                    self.addGiftBlock?(array, type)
                    self.dismiss()
                } else {
                    SIToast.makeToast("请至少选择1个赠品", .warning)
                }
            }).disposed(by: rx.disposeBag)
        
    }
    
    // MARK: - Method
    
    func refreshData() {
        self.si.addHud()
        self.bottomView.confirmButton.isEnabled = false
        viewModel.fetchActivityGifts(activityCode: activityCode, skuCode: productCode, amount: amount, selectGifts: [], isChoseComb: isChoseComb)
    }
    
    /// 赠品已经领完
    private func refreshWithHasBeenCollectedCompletely() {
        self.selectNumberLable.text = "赠品已领完"
        self.bottomView.confirmButton.setTitle("关闭", for: .normal)
        self.tableView.si.reloadData(.empty)
    }
    
    /// 根据选中的sku集合设置勾选状态
    /// - Parameter selectedSkuCodeList: 选中的sku集合
    private func refreshWithSelectSkus(_ selectedSkuCodeList: [String]) {
        self.bottomView.confirmButton.setTitle("完成", for: .normal)
        if self.categoryAmountMaxLimit <= 0 {
            self.giftModels?.forEach({ goods in
                goods.isSelect = false
                goods.selectedState = false
            })
            if self.activityCategory == .REACH_GIFT {
                self.selectNumberLable.text = "已领取0件，还可以领取0件"
            } else if self.activityCategory == .EACH_REACH_GIFT {
                self.selectNumberLable.text = "可领取以下所有未领光的赠品"
            }
        } else {
            if self.onlyIncentive {
                ///  仅仅查看 只有激励商品
                //                self.selectNumberLable.text = "已领取0件，还可以领取0件"
                self.giftModels?.forEach({ goods in
                    goods.isSelect = false
                    goods.selectedState = false
                })
            } else {
                /// 可以选择的数据
                guard let optionalArray = self.giftModels?.filter({ $0.stockAmount > 0 && $0.stockAmount >= $0.number && $0.disable != true }) else { return }
                if self.activityCategory == .REACH_GIFT {
                    /// 满赠
                    var selectCount = selectedSkuCodeList.count
                    if selectedSkuCodeList.count == 0 {
                        selectCount = self.categoryAmountMaxLimit
                    }
                    for i in 0..<optionalArray.count {
                        let goods = optionalArray[i]
                        if selectedSkuCodeList.count == 0 {
                            // 默认勾选住最大可选数量
                            if i < self.categoryAmountMaxLimit {
                                goods.selectedState = true
                                goods.isSelect = true
                            } else {
                                goods.selectedState = false
                                goods.isSelect = false
                            }
                        } else {
                            if selectedSkuCodeList.contains(goods.skuCode) {
                                goods.isSelect = true
                                goods.selectedState = true
                            } else {
                                goods.isSelect = selectedSkuCodeList.count >= self.categoryAmountMaxLimit ? false : true
                                goods.selectedState = false
                            }
                        }
                    }
                    self.selectNumberLable.text = "已领取\(selectCount)件，还可以领取\(max(0, (self.categoryAmountMaxLimit-selectCount)))件"
                } else if self.activityCategory == .EACH_REACH_GIFT {
                    /// 每满赠：默认全部勾选
                    optionalArray.forEach { goods in
                        goods.isSelect = true
                        goods.selectedState = true
                    }
                    self.selectNumberLable.text = "可领取以下所有未领光的赠品"
                }
            }
        }
        self.tableView.si.reloadData(.empty)
    }
    
    /// 刷新选择状态
    private func updateSelectState() {
        if self.activityCategory == .REACH_GIFT {
            /// 满赠
            let selectedAddModelArray = ActivityGiftsVC.giftModelsConversionCartAddModels(activityCode: self.activityCode, models: self.giftModels)
            let selectCount = selectedAddModelArray.count
            self.selectNumberLable.text = "已领取\(selectCount)件，还可以领取\(max(0, (self.categoryAmountMaxLimit-selectCount)))件"
            if selectCount >= self.categoryAmountMaxLimit {
                self.giftModels?.forEach(where: {$0.selectedState == false}, body: { goods in
                    goods.isSelect = false
                })
                self.giftModels?.forEach(where: {$0.selectedState == true}, body: { goods in
                    goods.isSelect = true
                })
            } else {
                self.giftModels?.forEach({ goods in
                    goods.isSelect = goods.stockAmount > 0 && goods.disable != true && goods.stockAmount >= goods.number
                })
            }
        }
        self.tableView.si.reloadData(.empty)
    }
    
    // MARK: - makeConstraints
    
    private func makeConstraints() {
        self.selectNumberLable.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.height.equalTo(30)
            make.top.equalTo(54)
        }
        
        self.tableView.snp.makeConstraints {
            $0.top.equalTo(self.selectNumberLable.snp.bottom)
            $0.leading.equalToSuperview().offset(16)
            $0.trailing.equalToSuperview().offset(-16)
            $0.bottom.equalToSuperview()
        }
        
        self.bottomView.snp.makeConstraints {
            $0.left.right.bottom.equalToSuperview()
            if QHeightBottom > 0 {
                $0.height.equalTo(64 + QHeightBottom)
            } else {
                $0.height.equalTo(72 + QHeightBottom)
            }
        }
    }
    
    // MARK: - lazy Properties
    
    private lazy var tableView: UITableView = {
        let tableView = UITableView.init(frame: CGRect.zero, style: .grouped)
        tableView.si.registerCellClass(ActivityGiftBuyViewCell.self)
        tableView.si.tableViewDefault()
        tableView.separatorStyle = .none
        tableView.accessibilityValue = kContentListValue
        tableView.contentInset = UIEdgeInsets(top: 0, left: 0, bottom: (QiPhoneX ? 64 : 72) + QHeightBottom + 28, right: 0)
        tableView.emptyDataSetView { emptyDataSetView in emptyDataSetView.isHidden = false}
        if #available(iOS 11.0, *) {
            tableView.contentInsetAdjustmentBehavior = .never
        }
        return tableView
    }()
    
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
    
    private lazy var bottomView: ActivityGiftBottomView = {
        let view = ActivityGiftBottomView()
        return view
    }()
}

// MARK: - UITableViewDataSource, UITableViewDelegate

extension SIGoodsDetailGiftBuyView: UITableViewDataSource, UITableViewDelegate {
    func numberOfSections(in tableView: UITableView) -> Int {
        return 2
    }
    
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        if section == 0 {
            return self.giftModels?.count ?? 0
        } else {
            return self.incentiveModels?.count ?? 0
        }
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        let cell = tableView.dequeueReusableCell(withClass: ActivityGiftBuyViewCell.self)
        cell.delegate = self
        /// 设置换购价格隐藏
        cell.bookView.exchangePriceL.isHidden =  true
        /// 根据行数设置布局 行间距
        if indexPath.section == 0 {
            if self.incentiveModels?.count ?? 0 > 0  {
                cell.activityGiftCellType = getCellType(self.giftModels, indexPath.row)
            } else {
                cell.activityGiftCellType = .nomal
            }
        } else {
            if self.giftModels?.count ?? 0 > 0 {
                cell.activityGiftCellType = getCellType(self.incentiveModels, indexPath.row)
            } else {
                cell.activityGiftCellType = .nomal
            }
        }
        cell.pageType = .cart
        if indexPath.section == 0 {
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
                        if self.activityCategory == .REACH_GIFT {
                            /// 满赠
                            if self.categoryAmountMaxLimit > 0 &&
                                goodsModel.stockAmount > 0 && goodsModel.stockAmount >= goodsModel.number {
                                SIToast.makeToast("最多可领\(self.categoryAmountMaxLimit)件，请取消已选赠品后再选择其他赠品", .warning)
                            }
                        }
                    })
                    .disposed(by: cell.disposeBag)
            }
        } else {
            if let incentiveModel = self.incentiveModels?[indexPath.row] {
                cell.checkBox.isHidden = true
                cell.bookView.giftModel = incentiveModel
            }
        }
        return cell
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        if indexPath.section == 0 {
            if let goodsModel = self.giftModels?[indexPath.row] {
                let vcModel = GoodsLinkModel(spuType: goodsModel.spuType, spuCode: goodsModel.spuCode, sourcePage: "商品页")
                QLink.linkGoodsVC(from: vcModel)
            }
        }
    }
    
    func tableView(_ tableView: UITableView, viewForHeaderInSection section: Int) -> UIView? {
        let headerView = ActivityGiftSectionHeaderView()
        headerView.giftStatus = 0
        if section == 0 {
            headerView.titleLable.text = "可选赠品："
        } else {
            headerView.titleLable.text = "附赠："
        }
        return headerView
    }
    
    func tableView(_ tableView: UITableView, viewForFooterInSection section: Int) -> UIView? {
        return nil
    }
    
    func tableView(_ tableView: UITableView, heightForFooterInSection section: Int) -> CGFloat {
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, heightForHeaderInSection section: Int) -> CGFloat {
        if section == 0 {
            if (self.giftModels?.count ?? 0) <= 0 {
                return 0.01
            } else if (self.giftModels?.count ?? 0) > 0 && (self.incentiveModels?.count ?? 0) <= 0 {
                return 0.01
            }
        } else {
            if (self.incentiveModels?.count ?? 0) <= 0 || (self.giftModels?.count ?? 0) <= 0 {
                return 0.01
            }
        }
        return 50
    }
    
    private func getCellType(_ array: [Any]?, _ row: Int) -> ActivityGiftBuyCellType {
        guard let array = array else { return .nomal }
        if array.count > 1 {
            if row == 0 {
                return .frist
            } else if row == array.count - 1 {
                return .last
            } else {
                return .nomal
            }
        } else {
            return .fristAndLast
        }
    }
}

// MARK: - BaseCellDelegate

extension SIGoodsDetailGiftBuyView: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if self.activityCategory == .EACH_REACH_GIFT {
            return
        }
        if let giftCell = cell as? ActivityGiftBuyViewCell,
           let indexPath = self.tableView.indexPath(for: giftCell), indexPath.section == 0 {
            if let goodsModel = self.giftModels?[indexPath.row] {
                goodsModel.selectedState = !goodsModel.selectedState
                self.updateSelectState()
            }
        }
    }
}
