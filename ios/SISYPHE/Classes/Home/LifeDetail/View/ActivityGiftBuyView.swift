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

import UIKit



class ActivityGiftBuyView: QModalView {
    let cartReply = BehaviorRelay<Bool>(value: false)
    let viewModel = CartViewModel()
    var addCartBlock: (([CartAddModel]) -> Void)?
    ///类型，1普通商品，2换购商品，3满赠商品
    var goodsType: Int = 1
    /// 当前活动
    var activityModel: ProductActivityModel?
    ///sku种类数量最大限制
    var categoryAmountMaxLimit = 0
    var onlyIncentive: Bool = false
    /// -1:查看赠品，0:领取赠品 1：更换赠品
    var giftStatus: Int = -1 {
        didSet  {
            if self.goodsType == 3 {
                if self.giftStatus == -1 || self.onlyIncentive {
                    self.selectNumberLable.isHidden = true
                    if self.giftStatus == -1 {
                        self.titleLabel.text = "查看赠品"
                    }
                    self.tableView.snp.remakeConstraints {
                        $0.top.equalTo(self.selectNumberLable.snp.top)
                        $0.leading.equalToSuperview().offset(16)
                        $0.trailing.equalToSuperview().offset(-16)
                        $0.bottom.equalToSuperview()
                    }
                } else {
                    self.selectNumberLable.isHidden = false
                    self.titleLabel.text = "选择赠品"
                    self.tableView.snp.remakeConstraints {
                        $0.top.equalTo(self.selectNumberLable.snp.bottom)
                        $0.leading.equalToSuperview().offset(16)
                        $0.trailing.equalToSuperview().offset(-16)
                        $0.bottom.equalToSuperview()
                    }
                }
            }
        }
    }
    var incentiveModels: [ActivityGiftsModel]?
    var giftModels: [ActivityGiftsModel]? {
        didSet {
            self.tableView.si.reloadDataWithStyle()
            self.refresh()
        }
    }
    // MARK: - viewLayout
    override func viewLayout() {
        super.viewLayout()
        self.titleLabel.text = "换购商品"
        self.backgroundColor = .xBlack(0.65)
        self.backViewHeight = QHeightScreen - 163.fit
        self.backView.addSubview(self.selectNumberLable)
        self.backView.addSubview(self.tableView)
        self.backView.sendSubviewToBack(self.tableView)
        self.backView.addSubview(self.bottomView)
        self.makeConstraints()
        self.bind()
        self.tableView.si.addDelegate(self)
    }
    
    func bind() {
        self.viewModel.toastObject.subscribe(onNext: {(msg) in
            QToast(message: msg)
        }).disposed(by: self.rx.disposeBag)
        self.bottomView.confirmButton.rx.tap.debounce(RxTimeInterval.milliseconds(300), scheduler: MainScheduler.instance)
            .subscribe(onNext: { [weak self](_) in
                guard let `self` = self else {return}
                self.addCartBlock?(ActivityGiftsVC.giftModelsConversionCartAddModels(activityCode: self.activityModel?.activityCode, models: self.giftModels))
                self.dismiss()
            }).disposed(by: rx.disposeBag)
        
        NotificationCenter.default.rx
            .notification(UIResponder.keyboardWillChangeFrameNotification)
            .take(until: self.rx.deallocated)
            .subscribe { [weak self] (notification) in
                guard let self = self else { return }
                let keyRect = (notification.element?.userInfo?[UIResponder.keyboardFrameEndUserInfoKey] as? NSValue)!.cgRectValue
                let offsetY = keyRect.origin.y==QHeightScreen ? 0:230.fit
                self.backView.transform = CGAffineTransform(translationX: 0, y: -offsetY)
            }.disposed(by: self.rx.disposeBag)
    }
    // MARK: - makeConstraints
    func makeConstraints() {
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
    lazy var tableView: UITableView = {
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
    
    lazy var selectNumberLable: SISLabel = {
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
    
    lazy var bottomView: ActivityGiftBottomView = {
        let view = ActivityGiftBottomView()
        return view
    }()
}

extension ActivityGiftBuyView: UITableViewDataSource, UITableViewDelegate {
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
        cell.bookView.exchangePriceL.isHidden =  !(self.goodsType == 2)
        if indexPath.section == 0 {
            if self.incentiveModels?.count ?? 0 > 0  {
                if self.giftModels?.count ?? 0 > 1 {
                    if indexPath.row == 0 {
                        cell.activityGiftCellType = .frist
                    } else if indexPath.row == (self.giftModels?.count ?? 0) - 1 {
                        cell.activityGiftCellType = .last
                    } else {
                        cell.activityGiftCellType = .nomal
                    }
                } else {
                    cell.activityGiftCellType = .fristAndLast
                }
            } else {
                cell.activityGiftCellType = .nomal
            }
        } else {
            if self.giftModels?.count ?? 0 > 0 {
                cell.activityGiftCellType = (indexPath.row == 0 ? .frist : .nomal)
            } else {
                cell.activityGiftCellType = .nomal
            }
        }
        cell.pageType = (self.giftStatus == -1 ? .nomal : .cart)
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
                        if self.goodsType == 3 &&
                            self.giftStatus != -1 &&
                            self.categoryAmountMaxLimit > 0 &&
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
        headerView.giftStatus = self.giftStatus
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
            if self.giftStatus == -1 {
                self.selectNumberLable.text = "已领取0件，还可以领取0件"
                self.giftModels?.forEach({ goods in
                    goods.isSelect = false
                    goods.selectedState = false
                })
            } else {
                let selectedAddModelArray = ActivityGiftsVC.giftModelsConversionCartAddModels(activityCode: self.activityModel?.activityCode, models: self.giftModels)
                let selectCount = selectedAddModelArray.count//+(self.incentiveModels?.filter({$0.stockAmount > 0}).count ?? 0)
                if self.activityModel?.activityCategory == .REACH_GIFT {
                    self.selectNumberLable.text = "已领取\(selectCount)件，还可以领取\(max(0, (self.categoryAmountMaxLimit-selectCount)))件"
                } else if self.activityModel?.activityCategory == .EACH_REACH_GIFT {
                    self.selectNumberLable.text = "可领取以下所有商品"
                    self.bottomView.confirmButton.isEnabled = (selectCount == 0 ||
                                                               selectCount == self.categoryAmountMaxLimit)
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
        }
        self.tableView.si.reloadDataWithStyle()
    }
}

extension ActivityGiftBuyView: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let giftCell = cell as? ActivityGiftBuyViewCell,
           let indexPath = self.tableView.indexPath(for: giftCell), indexPath.section == 0 {
            if let goodsModel = self.giftModels?[indexPath.row] {
                goodsModel.selectedState = !goodsModel.selectedState
                self.refresh()
            }
        }
    }
}

class ActivityGiftSectionHeaderView: UIView {

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func viewLayout() {
        self.clipsToBounds = true
        self.addSubview(self.titleLable)
        self.titleLable.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(48)
            maker.top.equalTo(16)
        }
    }
    var giftStatus: Int = -1 {
        didSet {
            if self.giftStatus == -1 {
                self.titleLable.snp.remakeConstraints { maker in
                    maker.left.equalToSuperview().offset(12)
                    maker.bottom.equalTo(-12)
                }
            } else {
                self.titleLable.snp.remakeConstraints { maker in
                    maker.left.equalToSuperview().offset(30)
                    maker.bottom.equalTo(-12)
                }
            }
        }
    }
    let titleLable = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .black
        label.text = "可选赠品："
        label.numberOfLines = 1
    }
}

