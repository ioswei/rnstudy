//
//  CartItemGoupCell.swift
//  SISYPHE
//
//  Created by sy.best on 2022/9/23.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit
import SnapKit


class CartItemGoupCell: UICollectionViewCell {
    var groupGoods = ConfirmOrderGoodsModel() {
        didSet {
            self.itemCollectionView.reloadData()
        }
    }
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.contentView.cornerRadius = 6
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.itemCollectionView)
        self.itemCollectionView.snp.makeConstraints { make in
            make.edges.equalToSuperview()
        }
    }
    
    lazy var itemCollectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.minimumInteritemSpacing = 0
        layout.minimumLineSpacing = 0
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.isScrollEnabled = false
        collectionView.register(cellWithClass: CartItemCell.self)
        collectionView.register(cellWithClass: CartItemGoupTopViewCell.self)
        collectionView.register(cellWithClass: CartItemGoupBottomViewCell.self)
        return collectionView
    }()
}

extension CartItemGoupCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return 3
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if section == 1 {
            return self.groupGoods.comboDetail?.count ?? 0
        } else {
            return 1
        }
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        if indexPath.section == 0 {
            let cell = collectionView.dequeueReusableCell(withClass: CartItemGoupTopViewCell.self, for: indexPath)
            cell.groupGoods = self.groupGoods
            return cell
        } else if indexPath.section == 2 {
            let cell = collectionView.dequeueReusableCell(withClass: CartItemGoupBottomViewCell.self, for: indexPath)
            cell.groupGoods = self.groupGoods
            return cell
        } else {
            let cell = collectionView.dequeueReusableCell(withClass: CartItemCell.self, for: indexPath)
            cell.isComboGoods = true
            if let goods = self.groupGoods.comboDetail?[indexPath.row] {
                cell.config(type: .normal, modeladditional: goods)
            }
            cell.priceLabel.isHidden = true
            cell.originPriceLabel.isHidden = true
            return cell
        }
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumLineSpacingForSectionAt section: Int) -> CGFloat {
        return 0
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if indexPath.section == 0 {
            return CGSize(width: QWidthScreen, height: CartItemGoupTopViewCell.height)
        } else if indexPath.section == 2 {
            return CGSize(width: QWidthScreen, height: CartItemGoupBottomViewCell.height)
        } else {
            if let goods = self.groupGoods.comboDetail?[indexPath.row] {
                guard let lifeModel = goods.lifeModel else { return CartItemCell.cellSize }
                if lifeModel.spuType == 3 {
                    return CartItemCell.culturalCellSize
                }
            }
            return CartItemCell.cellSize
//            return CGSize(width: QWidthScreen, height: 136)
        }
    }
}

class CartItemGoupTopViewCell: UICollectionViewCell {
    static let height:CGFloat = 32.0
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.taggingButton)
        self.contentView.addSubview(self.quanityLabel)
        self.contentView.addSubview(self.titleLabel)
        self.taggingButton.snp.remakeConstraints { maker in
            maker.height.equalTo(16)
            maker.left.top.equalTo(12)
            maker.width.equalTo(48)
        }
        self.titleLabel.snp.makeConstraints { (maker) in
            maker.left.equalTo(self.taggingButton.snp.right).offset(4)
            maker.centerY.equalTo(self.taggingButton)
        }
        self.quanityLabel.snp.makeConstraints { (maker) in
            maker.trailing.equalToSuperview().offset(-12)
            maker.left.equalTo(self.titleLabel.snp.right).offset(2)
            maker.centerY.equalTo(self.titleLabel)
        }
    }
    var groupGoods = ConfirmOrderGoodsModel() {
        didSet {
            self.titleLabel.text = groupGoods.comboName 
            self.quanityLabel.text = "x\(self.groupGoods.quantity)"
        }
    }
    lazy var taggingButton: UIButton = {
        let view = UIButton.createActivityTaggingButton(at: .redBackground)
        view.setTitle("组合优惠", for: .normal)
        return view
    }()
    
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .x333333
        label.textAlignment = .left
        label.numberOfLines = 1
        label.text = "极夏签名优惠组合"
    }
    
    lazy var quanityLabel = UILabel().then { (label) in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
        label.text = "x1"
    }
}

class CartItemGoupBottomViewCell: UICollectionViewCell {
    static let height:CGFloat = 36.0
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.viewLayout()
    }
    
    required init?(coder: NSCoder) {
        super.init(coder: coder)
        self.viewLayout()
    }
    
    func viewLayout() {
        self.contentView.backgroundColor = .white
        self.contentView.addSubview(self.titleLabel)
        self.contentView.addSubview(self.totalPriceLabel)
        
        self.titleLabel.snp.makeConstraints { make in
            make.left.equalTo(12)
            make.width.equalTo(50)
            make.centerY.equalTo(self.totalPriceLabel.snp.centerY).offset(2)
        }
        
        self.totalPriceLabel.snp.makeConstraints { make in
            make.left.equalTo(self.titleLabel.snp.right)
            make.bottom.equalTo(-12)
        }
    }
    
    var groupGoods = ConfirmOrderGoodsModel() {
        didSet {
            let totalPrice = self.groupGoods.comboPrice ?? ""
            let total = "¥ " + (totalPrice.double() ?? 0).priceString
            let attributedTotalPrice = NSMutableAttributedString(string: total, attributes: [.foregroundColor: UIColor.xC50000, .font: UIFont.sBold(14)])
            attributedTotalPrice.addAttributes([.font: UIFont.sBold(12)], range: NSRange(location: 0, length: 1))
            self.totalPriceLabel.attributedText = attributedTotalPrice
        }
    }
    
    lazy var titleLabel = UILabel().then { (label) in
        label.font = .xRegular(12)
        label.textColor = .black
        label.textAlignment = .left
        label.numberOfLines = 1
        label.text = "组合价："
    }
    
    lazy var totalPriceLabel = UILabel().then { (label) in
        label.textColor = .xC50000
        label.textAlignment = .left
    }
}
