//
//  PromotionCombineCell.swift
//  SISYPHE
//
//  Created by alw on 2024/6/20.
//  Copyright © 2024 西西弗文化传播有限公司. All rights reserved.
//

import class RxSwift.MainScheduler
import class RxSwift.Observable
import typealias RxSwift.RxTimeInterval
import class RxSwift.DisposeBag
import protocol RxSwift.ReactiveCompatible
import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit
import SwifterSwift
import Then
import SiSYPHEUIKit

///仿照PromotionGroupCell 组合商品
class PromotionCombineCell: UITableViewCell {
    static let topPromotionViewH: CGFloat = 32.0
    
    var disposeBag = DisposeBag()
    /// 更换赠品
    var changeGiftClosure: ((CartSku) -> Void)?

    override func prepareForReuse() {
        super.prepareForReuse()
        self.disposeBag = DisposeBag()
        self.bind()
    }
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
        view.addSubview(self.changeButton)
        self.changeButton.snp.makeConstraints { maker in
            maker.size.equalTo(CGSize(width: 46, height: 20))
            maker.trailing.equalToSuperview().offset(-12)
            maker.centerY.equalTo(self.typeButton)
        }
        
        view.addSubview(self.promotionLabel)
        self.promotionLabel.snp.makeConstraints { maker in
            maker.left.equalTo(self.typeButton.snp.right).offset(4)
            maker.right.equalTo(self.changeButton.snp.left).offset(-20)
            maker.centerY.equalTo(self.typeButton).offset(1)
        }
    }
    
    lazy var checkButton = NoHighlightButton().then { button in
        button.setImage(R.image.checkBoxNormal(), for: .normal)
        button.setImage(R.image.ic_selected_s(), for: .selected)
        button.setImage(R.image.checkBoxDisable(), for: .disabled)
    }
    
    lazy var typeButton = UIButton.createActivityTaggingButton(at: .transparentRedBackground).then { button in
        button.setTitle("组合商品", for: .normal)
        button.backgroundColor = UIColor.adapterColor("#FFE5E5")
        button.setTitleColor(UIColor.adapterColor("#D90000"), for: .normal)
    }
    
    lazy var changeButton = UIButton().then { button in
        button.cornerRadius = 10
        button.borderColor = UIColor(hex: 0x979797)
        button.borderWidth = 0.5
        button.titleLabel?.font = .xRegular(10)
        button.setTitleColor(.x333333, for: .normal)
        button.setTitle("换活动", for: .normal)
    }
    
    lazy var promotionLabel = UILabel().then { label in
        label.textColor = .color_text_icon_black_3
        label.font = .xRegular(12)
    }
    
    lazy var primaryTableView = UITableView().then { tableView in
        tableView.isScrollEnabled = false
        tableView.separatorStyle = .none
        tableView.register(cellWithClass: PrimaryGoodsCell.self)
        tableView.register(cellWithClass: PromotionGroupPriceCell.self)
        tableView.dataSource = self
        tableView.delegate = self
    }
    
    lazy var separatorView = UIView().then { view in
        view.backgroundColor = UIColor.color_line_gray_2
        view.isHidden = true
    }
    
    ///条件活动类型
    private var activityCategory = ActivityCategory.UNKOWN
    private var cartSku: CartSku? {
        didSet {
            guard let cartSku = self.cartSku else { return }
            self.checkButton.isHidden = false
            let type = "组合商品"
            self.typeButton.setTitle(type, for: .normal)
            self.typeButton.snp.remakeConstraints { maker in
                let width = min(type.si.widthForComment(font: (self.typeButton.titleLabel?.font)!) + 8.0, 92.0)
                maker.left.equalTo(self.checkButton.snp.right).offset(12)
                maker.top.equalToSuperview().offset(12)
                maker.size.equalTo(CGSize(width: max(width, 48), height: 16))
            }
            
            self.checkButton.isSelected = cartSku.chooseStatus == 1
            if cartSku.isExpire || cartSku.isSoldOut || cartSku.isComboDisplayTips {
                self.checkButton.isEnabled = false
            } else {
                self.checkButton.isEnabled = true
            }
            self.promotionLabel.text = cartSku.skuName
            self.promotionLabel.snp.remakeConstraints { maker in
                maker.left.equalTo(self.typeButton.snp.right).offset(4)
                maker.right.equalTo(-20)
                maker.centerY.equalTo(self.typeButton).offset(1)
            }
            
            if cartSku.goodsActivityCount > 1 {
                self.changeButton.isHidden = false
            } else {
                self.changeButton.isHidden = true
            }
            
            self.primaryTableView.reloadData()
        }
    }
    
    
    func config(_ sku: CartSku?, category: ActivityCategory, indexRow: Int) {
        self.activityCategory = category
        self.cartSku = sku
        if indexRow > 0 {
            separatorView.isHidden = false
        } else {
            separatorView.isHidden = true
        }
    }
    ///活动更改
    var changeActivity: (() -> Void)?
    ///数量更改
    var updated: (((CartSku,Bool)) -> Void)?
    ///是否勾选中
    var chooseUpdated: ((CartSku) -> Void)?
    var activityClosure: ((PromotionCombineCell) -> Void)?
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubviews([self.promotionView, self.primaryTableView, self.separatorView])
        self.promotionView.snp.makeConstraints { maker in
            maker.leading.top.trailing.equalToSuperview()
            maker.height.equalTo(PromotionCombineCell.topPromotionViewH)
        }
        self.primaryTableView.snp.makeConstraints { maker in
            maker.leading.trailing.bottom.equalToSuperview()
            maker.top.equalTo(self.promotionView.snp.bottom)
        }
        self.separatorView.snp.makeConstraints { maker in
            maker.left.right.top.equalToSuperview()
            maker.height.equalTo(0.5)
        }
        self.bind()
        
        changeButton.addTarget(self, action: #selector(changeActivityDetail), for: .touchUpInside)
    }
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    class func cellSize(_ cartSku: CartSku) -> CGSize {
        let width = QWidthScreen - 32
        let height: CGFloat = cartSku.getCombineHeight()+PromotionGroupPriceCell.getCellHeight(cartSku.giftInfo !=   nil)+PromotionCombineCell.topPromotionViewH
        return CGSize(width: width, height: height)
    }
    
    func bind() {
        self.checkButton.rx.tap.throttle(RxTimeInterval.seconds(1), latest: false, scheduler: MainScheduler.instance).subscribe(onNext: { [weak self] (_) in
            guard let self = self else { return }
            if let tempSku = self.cartSku {
                tempSku.chooseStatus = abs(tempSku.chooseStatus - 1)
                self.chooseUpdated?(tempSku)
            }
        }).disposed(by: self.disposeBag)
    }
    
    @objc func changeActivityDetail() {
        self.changeActivity?()
    }
}

extension PromotionCombineCell: UITableViewDataSource, UITableViewDelegate {
    func tableView(_ tableView: UITableView, numberOfRowsInSection section: Int) -> Int {
        guard let cartSku = self.cartSku else { return 0 }
        return cartSku.comboDetail.count + 1
    }
    
    func tableView(_ tableView: UITableView, cellForRowAt indexPath: IndexPath) -> UITableViewCell {
        guard let cartSku = self.cartSku else { return UITableViewCell() }
        if indexPath.row == cartSku.comboDetail.count {
            // 组合商品价格
            let cell = tableView.dequeueReusableCell(withClass: PromotionGroupPriceCell.self)
            cell.cartSku = cartSku
            cell.counter.countObject
                .debounce(RxTimeInterval.milliseconds(700), scheduler: MainScheduler.instance)
                .subscribe(onNext: { [weak self] count in
                    guard let self = self else { return }
                    if count > cartSku.stockAmount {
                        //QToast(message: R.string.localizable.cartMaxTitle())
                    }
                    cartSku.quantity = min(count, cartSku.stockAmount)
                    self.updated?((cartSku, false))
                }).disposed(by: cell.disposeBag)
            cell.selectGiftBlock = { [weak self] sku in
                guard let self = self , let comnbineSku = self.cartSku else { return }
                self.changeGiftClosure?(comnbineSku)
            }
            return cell
        } else {
            let cell = tableView.dequeueReusableCell(withClass: PrimaryGoodsCell.self)
            cell.unsaleLayoutCombo = true
            let sku = cartSku.comboDetail[indexPath.row]
            cell.config(sku, category: self.activityCategory)
            if sku.isComboUpdate {
                cell.stateLabel.isHidden = true
                cell.advanceSaleDescribeButton.isHidden = true
            }
            cell.isComboGoods = true
            cell.skuButton.skuState = .disable
            cell.selectGiftBlock = { sku in
                
            }
            return cell
        }
    }
    
    func tableView(_ tableView: UITableView, heightForRowAt indexPath: IndexPath) -> CGFloat {
        if indexPath.row == self.cartSku?.comboDetail.count {
            if let cartSku = self.cartSku {
                return PromotionGroupPriceCell.getCellHeight(cartSku.giftInfo != nil)
            }
            return PromotionGroupPriceCell.getCellHeight(false)
        } else {
            if let sku = self.cartSku?.comboDetail[indexPath.row] {
                //2.4.0 是否是 141 - 41
                return PrimaryGoodsCell.getCellHeight(sku.spuType, sku.giftInfo != nil)
            }
        }
        return 0.01
    }
    
    func tableView(_ tableView: UITableView, didSelectRowAt indexPath: IndexPath) {
        /// 最后一个是组合价
        guard let cartSku = self.cartSku, indexPath.row < cartSku.comboDetail.count else { return }
        
        if let sku = self.cartSku?.comboDetail[indexPath.row] {
            let vcModel = GoodsLinkModel(spuType: sku.spuType, spuCode: sku.spuCode, sourcePage: "购物车页")
            QLink.linkGoodsVC(from: vcModel)
       }
    }
}

