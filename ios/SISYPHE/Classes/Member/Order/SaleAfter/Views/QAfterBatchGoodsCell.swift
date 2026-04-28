//
//  QAfterBatchGoodsCell.swift
//  SISYPHE
//
//  Created by 何文学 on 2022/5/5.
//  Copyright © 2022 西西弗文化传播有限公司. All rights reserved.
//

import let SiSYPHEBase.QWidthScreen
import UIKit


class QAfterBatchGoodsCell: UITableViewCell {
    lazy var collectionView: UICollectionView = {
        let layout = HorizontalLeftAlignmentLayout()
        layout.scrollDirection = .horizontal
//        layout.minimumLineSpacing = 12
//        layout.itemSize = AfterBatchGoodsCell.size
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .clear
//        collectionView.isUserInteractionEnabled = false
        collectionView.contentInset = UIEdgeInsets.init(top: 8, left: 16, bottom: 16, right: 16)
        collectionView.register(cellWithClass: AfterBatchGoodsCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    lazy var amountLabel = UILabel().then { label in
        label.font = .xRegular(14)
        label.textColor = .x7A7A7A
        label.textAlignment = .right
        label.text = "共3件"
    }
    
    var goodsList: [MyOrderGoodsModel]? {
        didSet {
            var totalCount = 0
            self.goodsList?.forEach({ childGoods in
                totalCount += childGoods.userSelectAmount
            })
            self.amountLabel.text = "共\(totalCount)件"
            self.collectionView.reloadData()
        }
    }
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        self.contentView.addSubview(self.collectionView)
        let arrow = UIImageView(image: R.image.ic_mine_more_gray()?.si.imageWithTintColor(color: .x999999))
        self.contentView.addSubview(arrow)
        self.contentView.addSubview(self.amountLabel)
        arrow.snp.makeConstraints { maker in
            maker.trailing.equalToSuperview().offset(-12)
            maker.top.equalTo(60)
        }
        self.amountLabel.snp.makeConstraints { maker in
            maker.centerY.equalTo(arrow)
            maker.right.equalTo(arrow.snp.left).offset(-4)
        }
        self.collectionView.snp.makeConstraints { maker in
            maker.left.bottom.top.equalToSuperview()
            maker.height.equalTo(AfterBatchGoodsCell.height+8+16)
            maker.right.equalTo(self.amountLabel.snp.left).offset(-8)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
}

extension QAfterBatchGoodsCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.goodsList?.count ?? 0
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: AfterBatchGoodsCell.self, for: indexPath)
        if let goods = self.goodsList?[indexPath.item] {
            cell.config(goods)
        }
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, minimumInteritemSpacingForSectionAt section: Int) -> CGFloat {
        return 12
    }
    
    func collectionView(_ collectionView: UICollectionView, layout collectionViewLayout: UICollectionViewLayout, sizeForItemAt indexPath: IndexPath) -> CGSize {
        if let goods = self.goodsList?[indexPath.item] {
            let size = AfterBatchGoodsCell.size
            if goods.skuType == 3 {
                return CGSize(width: size.height, height: size.height)
            }else {
                return size
            }
        }
        return CGSize.zero
    }
}


internal class AfterBatchGoodsCell: UICollectionViewCell {
    
    static let width = (QWidthScreen - 40 - 95) / 3
    static let height = width * (120.0 / 80.0) + 20
    static let size = CGSize(width: width, height: height)
    
    lazy var coverImageView = ImageShadowBaseView().then { shadowBaseView in
        shadowBaseView.style = ImageShadowBaseViewStyle.high.shadowLayerType
        shadowBaseView.addSubview(self.preSaleFlag)
    }
    
    lazy var priceLabel: UILabel = {
        let view = UILabel()
        view.font = .sMedium(12).fit
        view.textColor = .xC50000
        view.numberOfLines  = 1
        return view
    }()
    
    let preSaleFlag = UILabel.advanceBuyLabel()
    
    override init(frame: CGRect) {
        super.init(frame: frame)
        self.contentView.addSubview(self.coverImageView)
        self.coverImageView.snp.makeConstraints { maker in
            maker.left.width.top.equalToSuperview()
            maker.bottom.equalTo(-20)
        }
        self.contentView.addSubview(self.priceLabel)
        self.priceLabel.snp.makeConstraints { make in
            make.left.equalToSuperview()
            make.top.equalTo(self.coverImageView.snp.bottom).offset(8)
        }
    }
    
    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }
    
    func config(_ goods: MyOrderGoodsModel) {
        if goods.skuType == 1 || goods.skuType == 4{
            self.coverImageView.exp_loadImagePath(path: goods.skuImageUrl, placeholder: R.image.store_goods_pld(), true)
        } else {
            self.coverImageView.exp_loadImagePath(path: goods.skuImageUrl)
        }
        let priceText = "¥ \(String(format: "%.2f", goods.originalPrice))"
        let attr = NSMutableAttributedString(string: priceText)
        attr.addAttribute(NSAttributedString.Key.font, value: UIFont.sMedium(10).fit, range: NSMakeRange(0, 1))
        self.priceLabel.attributedText = attr
    }
}
