//
//  GoodsGroupPopCell.swift
//  SISYPHE
//
//  Created by Link on 2022/9/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import protocol SiSYPHEBase.BaseCellDelegate
import class SiSYPHEBase.BaseCell
import typealias SiSYPHEBase.Function
import UIKit


class GoodsGroupPopCell: BaseCell {
    let viewModel = QViewModel()
    let collectionHeight = 231
    var displaySkuCode = ""
    
    var dissmissBlock: Function?
    private lazy var backContentView = UIView().then { view in
        view.backgroundColor = .xFAFAFA
    }

    private lazy var titleLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(14), title: "优惠组合名称1", fontColor: .black)
    }

    private lazy var totalGoodsLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(12), title: "共3件，组合价：", fontColor: .black)
    }

    private lazy var totalPriceLabel = UILabel().then { label in
        label.qk.setProperty(font: .sBold(14), title: "￥52,300.00", fontColor: .adapterColor("#C50000"))
    }

    private lazy var cutMoneyLabel = UILabel().then { label in
        label.qk.setProperty(font: .xRegular(10), title: "立减 600.00", fontColor: .adapterColor("#D19E58"))
    }

    private lazy var addCartButton = UIButton().then { button in
        button.qk.setProperty(font: .xRegular(14), title: "加入购物车", fontColor: .white)
        button.cornerRadius = 4
        button.backgroundColor = .x046626
        button.addTarget(self, action: #selector(addCartAction), for: .touchUpInside)
    }
    
    var groupGoodsItem = GroupGoodsModel() {
        didSet{
            titleLabel.text = groupGoodsItem.comboName
            totalGoodsLabel.attributedText = "共 \(groupGoodsItem.displayGroupAmount) 件，组合价：".masString(masString: "\(groupGoodsItem.displayGroupAmount)", color: .black, font: .xMedium(12))
            totalPriceLabel.attributedText = "￥\((groupGoodsItem.comboPrice.double() ?? 0).priceString)".masString(masString: "￥", color: totalPriceLabel.textColor, font: .sBold(12))
            cutMoneyLabel.isHidden = fabs(groupGoodsItem.discountAmount.double() ?? 0) <= 0
            cutMoneyLabel.text = "立减 \(fabs(groupGoodsItem.discountAmount.double() ?? 0).priceString)"
            self.collectionView.reloadData()
            
//            #warning("锚点-待后台确认，需求待梳理，新增预售未开始状态")
            switch groupGoodsItem.comboPreSaleControl {
            case .ADD_COMBO:
                self.addCartButton.si.backgroundColor(UIColor.x046626, for: .normal)
                self.addCartButton.isEnabled = true
                self.addCartButton.setTitle("加入购物车", for: .normal)
            case .STOCK_NOT_ENOUGH:
                self.addCartButton.si.backgroundColor(UIColor.adapterColor("CCCCCC"), for: .disabled)
                self.addCartButton.setTitle("库存不足", for: .normal)
                self.addCartButton.isEnabled = false
            case .PRESALE:
                self.addCartButton.si.backgroundColor(UIColor.x046626, for: .normal)
                self.addCartButton.setTitle("预售购买", for: .normal)
                self.addCartButton.isEnabled = true
            case .ADVANCE_NOT_STARTED: //预售未开始状态
                self.addCartButton.si.backgroundColor(UIColor.adapterColor("CCCCCC"), for: .disabled)
                self.addCartButton.setTitle("预售未开始", for: .normal)
                self.addCartButton.isEnabled = false
            }
        }
    }
    
    lazy var changeGroupView = GoodsGroupChangeGoodsView()
    
    lazy var coverView = UIView().then { view in
        view.alpha = 0.9
        view.frame = CGRect(x: 0, y: 0, width: 32, height: 145)
        view.si.addGradientColor(colors: [UIColor.xWhite(0).cgColor,UIColor.xWhite(1).cgColor], locations: [0,1], start: CGPoint(x: 0, y: 0.46), end: CGPoint(x: 1, y: 0.46))
    }
    
    private lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.itemSize = CGSize(width: 104 + 4, height: collectionHeight)
        layout.scrollDirection = .horizontal
        layout.minimumLineSpacing = 20
        let collectionView = UICollectionView(frame: CGRect.zero, collectionViewLayout: layout)
        collectionView.register(cellWithClass: GoodsGroupSingleCell.self)
        collectionView.contentInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        collectionView.delegate = self
        collectionView.dataSource = self
        collectionView.bounces = true
        collectionView.backgroundColor = .clear
        collectionView.showsHorizontalScrollIndicator = false
        return collectionView
    }()

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        layoutUI()
    }

    func layoutUI() {
        contentView.addSubview(backContentView)
        backContentView.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.right.equalTo(-16)
            make.top.equalTo(6)
            make.bottom.equalTo(-6)
        }

        backContentView.addSubviews([collectionView, coverView])
        collectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(42)
            make.height.equalTo(collectionHeight)
        }
        
        coverView.snp.makeConstraints { make in
            make.right.equalToSuperview()
            make.height.equalTo(145)
            make.width.equalTo(32)
            make.top.equalTo(collectionView)
        }

        backContentView.addSubviews([titleLabel, totalGoodsLabel, totalPriceLabel, addCartButton])
        
        titleLabel.snp.makeConstraints { make in
            make.left.equalTo(16)
            make.top.equalTo(12)
            make.height.equalTo(22)
            make.right.equalTo(-16)
        }
        
        totalGoodsLabel.snp.makeConstraints { make in
            make.left.equalTo(titleLabel)
            make.top.equalTo(collectionView.snp.bottom)
            make.height.equalTo(14)
        }
        
        totalPriceLabel.snp.makeConstraints { make in
            make.left.equalTo(totalGoodsLabel.snp.right)
            make.centerY.equalTo(totalGoodsLabel)
        }
        
        let cutMoneyContentView = UIView().then { view in
            view.backgroundColor = .adapterColor("#D7A462", 0.1)
            view.cornerRadius = 8
        }
        backContentView.addSubview(cutMoneyContentView)
        cutMoneyContentView.addSubview(cutMoneyLabel)
        cutMoneyContentView.snp.makeConstraints { make in
            make.left.equalTo(totalPriceLabel)
            make.top.equalTo(totalGoodsLabel.snp.bottom).offset(6)
            make.height.equalTo(16)
        }
        cutMoneyLabel.snp.makeConstraints { make in
            make.left.equalToSuperview().offset(8)
            make.top.bottom.equalToSuperview()
            make.right.equalToSuperview().offset(-8)
        }
        
        addCartButton.snp.makeConstraints { make in
            make.right.equalToSuperview().offset(-16)
            make.top.equalTo(collectionView.snp.bottom).offset(2)
            make.size.equalTo(CGSize(width: 94, height: 32))
        }
        
    }
    
    @objc func addCartAction() {
        if QLink.hasJumpLogin() {
            if self.groupGoodsItem.publishStatus == 1 {
                if self.groupGoodsItem.comboPreSaleControl == .PRESALE {
                    self.viewModel.fetchPreSalesInspect(skuCode: self.groupGoodsItem.comboCode, preSalesId: self.groupGoodsItem.presaleId, amount: 1, isCombo: true) { type in
                        if type == .success {
                            let input = self.groupGoodsItem.assembleComboConfirmOrderInput(quantity: 1, advanceId: self.groupGoodsItem.presaleId )
                            let confirmOrderVC = ConfirmOrderVC()
                            confirmOrderVC.viewModel.calculatorInput = input
                            confirmOrderVC.source = .buy
                            QLink.link(confirmOrderVC)
                            self.dissmissBlock?()
                        }
                    }
                }else if self.groupGoodsItem.comboPreSaleControl == .ADD_COMBO {
                    let cardAddModel = CartAddModel(spuId: self.groupGoodsItem.comboCode,
                                                    skuId: self.groupGoodsItem.comboCode,
                                                    quantity: 1,
                                                    skuActivityTypeEnum: .COMBO_GOODS,
                                                    comboDetail: self.groupGoodsItem.conversionCartAddComboDetailModels())
                    self.viewModel.addPrimaryGoodsToCart([cardAddModel])
                }
            } else {
                QToast(message: "商品组合已失效")
            }
        }
    }
    
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension GoodsGroupPopCell: UICollectionViewDataSource, UICollectionViewDelegate {
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.groupGoodsItem.comboGroupList.count
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: GoodsGroupSingleCell.self, for: indexPath)
        cell.delegate = self
        let goodsItem = self.groupGoodsItem.comboGroupList[indexPath.row]
        goodsItem.displaySkuCode = self.displaySkuCode
        cell.groupGoodItem = goodsItem
        cell.joinImageView.isHidden = indexPath.row == self.groupGoodsItem.comboGroupList.count-1
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let goodsItem = self.groupGoodsItem.comboGroupList[indexPath.row]
        if let item = goodsItem.currentSKU {
            
            
            let vcModel = GoodsLinkModel(spuType: item.skuType, spuCode: item.spuCode, sourcePage: "商品页")
            QLink.linkGoodsVC(from: vcModel)
            
        }
    }
}

extension GoodsGroupPopCell: BaseCellDelegate {
    func actionCell(cell: Any?, model: Any?) {
        if let cell = cell as? GoodsGroupSingleCell,
           let indexPath = self.collectionView.indexPath(for: cell) {
            if let superview = self.si.getCurrentVC()?.view {
                superview.addSubview(self.changeGroupView)
                self.changeGroupView.groupGoodItem = self.groupGoodsItem.comboGroupList[indexPath.item]
                self.changeGroupView.popView()
            }
        }
    }
}
