//
//  ComfirmOrderRedemptionCell.swift
//  SISYPHE
//
//  Created by Link on 2023/1/30.
//  Copyright © 2023 西西弗文化传播有限公司. All rights reserved.
//
import let SiSYPHEBase.kMargin
import UIKit

class ComfirmOrderRedemptionCell: UITableViewCell {
    
    /// title标签图片
    lazy var tipImgView = UIImageView().then { imgView in
        imgView.image = R.image.mall_mark_tip()
        imgView.contentMode = .scaleAspectFill
    }
    
    lazy var collectionView: UICollectionView = {
        let layout = UICollectionViewFlowLayout()
        layout.scrollDirection = .horizontal
        layout.minimumLineSpacing = 8
        layout.minimumInteritemSpacing = 8
        layout.sectionInset = UIEdgeInsets(top: 0, left: 16, bottom: 0, right: 16)
        let collectionView = UICollectionView(frame: .zero, collectionViewLayout: layout)
        collectionView.backgroundColor = .white
        collectionView.showsHorizontalScrollIndicator = false
        collectionView.contentInsetAdjustmentBehavior = .never
        collectionView.register(cellWithClass: RedemptionSubCell.self)
        collectionView.dataSource = self
        collectionView.delegate = self
        return collectionView
    }()
    
    override init(style: UITableViewCell.CellStyle, reuseIdentifier: String?) {
        super.init(style: style, reuseIdentifier: reuseIdentifier)
        self.selectionStyle = .none
        contentView.clipsToBounds = true
        layoutUI()
    }
    
    var replacementGoods = [ReplacementGoodsModel]() {
        didSet {
            self.collectionView.reloadData()
        }
    }
    
    func layoutUI() {
        contentView.addSubviews([tipImgView, collectionView])

        tipImgView.snp.makeConstraints { make in
            make.top.equalTo(12)
            make.left.equalTo(kMargin)
        }
        
        collectionView.snp.makeConstraints { make in
            make.left.right.equalToSuperview()
            make.top.equalTo(44)
            make.height.equalTo(RedemptionSubCell.cellSize.height)
            make.bottom.equalTo(-16)
        }
    }

    @available(*, unavailable)
    required init?(coder: NSCoder) {
        fatalError("init(coder:) has not been implemented")
    }

}

extension ComfirmOrderRedemptionCell: UICollectionViewDataSource, UICollectionViewDelegateFlowLayout {
    
    func collectionView(_ collectionView: UICollectionView, numberOfItemsInSection section: Int) -> Int {
        return self.replacementGoods.count
    }
    
    func collectionView(_ collectionView: UICollectionView, cellForItemAt indexPath: IndexPath) -> UICollectionViewCell {
        let cell = collectionView.dequeueReusableCell(withClass: RedemptionSubCell.self, for: indexPath)
        cell.config(model: self.replacementGoods[indexPath.row])
        return cell
    }
    
    func collectionView(_ collectionView: UICollectionView, didSelectItemAt indexPath: IndexPath) {
        let model = self.replacementGoods[indexPath.row]
        let popView = ComfirmOrderRedemptionPopView(frame: .zero)
        popView.spuCode =  model.spuCode
        popView.skuCode =  model.skuCode
        popView.show()
    }
    
    func collectionView(_ collectionView: UICollectionView,
                        layout collectionViewLayout: UICollectionViewLayout,
                        sizeForItemAt indexPath: IndexPath) -> CGSize {

        return RedemptionSubCell.cellSize
    }
}
