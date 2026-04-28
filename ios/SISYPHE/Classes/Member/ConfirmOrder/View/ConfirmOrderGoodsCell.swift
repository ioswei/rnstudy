//
//  ConfirmOrderGoodsCell.swift
//  SISYPHE
//
//  Created by trimaximus on 2021/7/16.
//  Copyright © 2021 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import let SiSYPHEBase.kMargin
import UIKit
import SnapKit
import Then
import SwifterSwift


class ConfirmOrderGoodsCell: UITableViewCell {

    let titleLabel = UILabel().then { label in
        label.font = .xMedium(14)
        label.textColor = .black
        label.text = "商品"
    }
    
    let lineView = UIView().then { view in
        view.backgroundColor = .xF0F0F0
        view.isHidden = true
    }

    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.minimumLineSpacing = 8
        layout.minimumInteritemSpacing = 8
        layout.sectionInset = UIEdgeInsets.init(top: 8, left: 8, bottom: 8, right: 0)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .xFAFAFA
        collectionView.layer.cornerRadius = 4
        collectionView.register(cellWithClass: GoodsCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        collectionView.showsHorizontalScrollIndicator = false
        return collectionView
    }()

    let gradualView = UIView().then { view in
        view.frame = CGRect(x: 0, y: 0, width: 21, height: GoodsCell.height + 16*2)
        let bglayer = CAGradientLayer()
        bglayer.colors = [UIColor(red: 1, green: 1, blue: 1, alpha: 0.70).cgColor, UIColor(red: 0.93, green: 0.93, blue: 0.93, alpha: 0.00).cgColor]
        bglayer.locations = [0, 1]
        bglayer.frame = view.bounds
        view.layer.addSublayer(bglayer)
        bglayer.startPoint = CGPoint(x: 1.00, y: 0.50)
        bglayer.endPoint = CGPoint(x: 0.00, y: 0.50)
        view.isUserInteractionEnabled = false
        view.backgroundColor = .clear
    }
    
    let amountLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
        label.text = "共3件"
    }
    
    var type = ConfirmOrderItemSource.normal {
        didSet {
            if type == .normal {
                titleLabel.font = .xMedium(14)
                titleLabel.snp.remakeConstraints { make in
                    make.top.equalToSuperview().offset(12)
                    make.left.equalTo(16)
                }
                lineView.isHidden = true
                self.collectionView.snp.updateConstraints { maker in
                    maker.top.equalTo(titleLabel.snp.bottom).offset(12)
                }
            } else {
                titleLabel.font = .xRegular(14)
                titleLabel.snp.remakeConstraints { make in
                    make.top.equalToSuperview().offset(4)
                    make.left.equalTo(16)
                }
                lineView.isHidden = false
                self.collectionView.snp.updateConstraints { maker in
                    maker.top.equalTo(titleLabel.snp.bottom).offset(4)
                }
            }
        }
    }

    var goodsList: [ConfirmOrderGoodsModel]? {
        didSet {
            guard let goodsList = self.goodsList else { return }
            var count = 0
            goodsList.forEach { model in
                if model.isComboGoods {
                    model.comboDetail?.forEach({ comboGoods in
                        count += (comboGoods.optionalNum.int ?? 1) * model.quantity
                    })
                } else {
                    count += model.quantity
                }
            }
            self.collectionView.backgroundColor = count > 3 ? .xFAFAFA : .white
            self.amountLabel.text = "共\(count)件"
            self.collectionView.reloadData()
        }
    }

    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubviews([self.titleLabel, self.lineView, self.collectionView, self.gradualView])
        self.titleLabel.snp.makeConstraints { maker in
            maker.top.equalToSuperview().offset(12)
            maker.left.equalTo(16)
        }
        self.lineView.snp.makeConstraints { make in
            make.left.equalTo(50)
            make.right.equalTo(-kMargin)
            make.centerY.equalTo(titleLabel)
            make.height.equalTo(0.5)
        }
        
        let arrow = UIImageView(image: R.image.ic_more_gray())
        self.contentView.addSubview(arrow)
        arrow.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-16)
            maker.centerY.equalTo(self.collectionView)
        }
        self.contentView.addSubview(self.amountLabel)
        self.amountLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(arrow)
            maker.right.equalTo(arrow.snp.left).offset(-4)
        }
        self.collectionView.snp.makeConstraints { maker in
            maker.left.equalToSuperview().offset(16)
            maker.right.equalTo(self.amountLabel.snp.left).offset(-2)
            maker.top.equalTo(titleLabel.snp.bottom).offset(12)
            maker.height.equalTo(GoodsCell.height+16)
            maker.bottom.equalTo(-kMargin)
        }
        
        self.gradualView.snp.makeConstraints { maker in
            maker.right.equalTo(self.collectionView.snp.right)
            maker.top.bottom.equalTo(self.collectionView)
            maker.width.equalTo(21)
        }
        
        self.amountLabel.setContentHuggingPriority(.defaultHigh, for: .horizontal)
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension ConfirmOrderGoodsCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    func numberOfSections(in collectionView: UICollectionView) -> Int {
        return self.goodsList?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        if let goods = self.goodsList?[section] {
            if goods.isComboGoods {
                return goods.comboDetail?.count ?? 0
            } else {
                return 1
            }
        }
        return 0
    }

    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: GoodsCell.self, for: indexPath)
        if let goods = self.goodsList?[indexPath.section] {
            cell.config(goods, row: indexPath.row, groupGoods: goods.isComboGoods)
        }
        if self.type == .gift {
            cell.preSaleFlag.isHidden = true
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if let goods = self.goodsList?[indexPath.section] {
            guard let lifeModel = goods.lifeModel else { return GoodsCell.size }
            return lifeModel.spuType == 3  ? GoodsCell.culturalSize : GoodsCell.size
        }
        return GoodsCell.size
    }
}


internal class GoodsCell: UICollectionViewCell {

    static let width = (QWidthScreen - 111 - 24) / 4
    static let height = width * (90.0 / 60.0)
    static let culturalSize = CGSize(width: height, height: height)
    static let size = CGSize(width: width, height: height)
    
    static let giftWidth = (QWidthScreen - 159 - 24) / 4
    static let giftHeight = giftWidth * (72.0 / 48.0)
    static let giftSize = CGSize(width: giftWidth, height: giftHeight)

    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        shadowBaseView.addSubview(self.preSaleFlag)
    }

    let preSaleFlag = UILabel.advanceBuyLabel()

    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { maker in
            maker.edges.equalToSuperview()
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

    func config(_ goods: ConfirmOrderGoodsModel, row: Int = 0, groupGoods: Bool = false) {
        if groupGoods { // 赠品
            guard let childGoods = goods.comboDetail?[row] else { return }
            guard let sku = childGoods.lifeModel?.skus.first(where: {$0.skuCode == childGoods.skuCode}) else { return }
            if childGoods.lifeModel?.spuType == 1 || childGoods.lifeModel?.spuType == 4{
                self.coverImageView.exp_loadImagePath(path: sku.imgUrl, placeholder: R.image.store_goods_pld(), true)
            } else {
                self.coverImageView.exp_loadImagePath(path: sku.imgUrl)
            }
            self.preSaleFlag.isHidden = sku.advanceSale == 0
        } else { // 商品
            if goods.giftTypeEnum != .COUPON {
                guard let sku = goods.lifeModel?.skus.first(where: {$0.skuCode == goods.skuCode}) else { return }
                if goods.lifeModel?.spuType == 1 || goods.lifeModel?.spuType == 4{
                    self.coverImageView.exp_loadImagePath(path: sku.imgUrl, placeholder: R.image.store_goods_pld(), true)
                } else {
                    self.coverImageView.exp_loadImagePath(path: sku.imgUrl)
                }
                self.preSaleFlag.isHidden = sku.advanceSale == 0
            } else {
                self.coverImageView.exp_loadImagePath(path: "", placeholder: R.image.virtual_incentive_order() , true)
            }
        }
    }
}
